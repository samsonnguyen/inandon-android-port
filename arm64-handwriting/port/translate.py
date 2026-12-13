"""Statically translate the fixed 2.36 Thumb recognition core into AArch64 assembly."""
import argparse
import hashlib
import re
import struct
import subprocess
from pathlib import Path

STOCK = "819b1ff7d8fdc065769e7453646c33b545cf3dd4963c5f3b93ed0a395b534fb5"
FIRST, END = 0x6688, 0x9250
# Thumb-to-ARM veneers in this build, resolved through the stock PLT/libgcc.
SERVICES = {0x15e10: 0, 0x15e20: 1, 0x15e30: 2, 0x15e40: 3, 0x15e70: 4}


def reg(name):
    if name == "sp":
        return "w13"
    if name == "lr":
        return "w14"
    if re.fullmatch(r"r(?:[0-9]|1[0-2])", name):
        return "w" + name[1:]
    raise ValueError(f"unexpected register {name}")


def operand(value):
    return value if value.startswith("#") else reg(value)


def constant(register, value):
    lines = [f"movz {register}, #{value & 0xffff}"]
    if value >> 16:
        lines.append(f"movk {register}, #{value >> 16}, lsl #16")
    return lines


def checked_address(write=False):
    # w16 is a byte offset, never a host pointer. The image has four extra
    # bytes at the end for a final unaligned word. These tests preserve NZCV.
    lines = ["lsr w17, w16, #22", "cbnz w17, .Lfault"]
    if write:
        lines += ["sub w17, w16, w22", "lsr w17, w17, #22", "cbnz w17, .Lfault"]
    return lines


def nz(result, carry=None):
    # Thumb logical operations update N/Z but preserve V, and preserve C
    # unless a nonzero shift produced a carry bit (already in w15).
    mask = "0x30000000" if carry is None else "0x10000000"
    lines = ["mrs x16, nzcv", f"and w16, w16, #{mask}"]
    if carry is not None:
        lines.append("orr w16, w16, w15, lsl #29")
    return lines + [f"tst {result}, {result}", "mrs x17, nzcv",
                    "orr w16, w16, w17", "msr nzcv, x16"]


def instruction(address, op, args, image):
    parts = [part.strip() for part in args.split(",")]
    if op.endswith(".n"):
        target = int(args.split()[0], 16)
        condition = op[1:-2]
        if condition == "cc":
            condition = "lo"
        if condition == "cs":
            condition = "hs"
        branch = "b." + condition if condition else "b"
        lines = []
        if target < address:
            lines = ["sub x23, x23, #1", "cbz x23, .Lfault"]
        return lines + [f"{branch} .Li{target:x}"]
    if op == "bl":
        target = int(args.split()[0], 16)
        if target in (0x15e50, 0x15e60):  # __aeabi_idivmod, __aeabi_idiv
            lines = ["cbz w1, .Lfault", "sdiv w16, w0, w1"]
            if target == 0x15e50:
                lines.append("msub w1, w16, w1, w0")
            return lines + ["mov w0, w16"]
        lines = ["str x30, [sp, #-16]!"]
        if target in SERVICES:
            lines += [f"mov w15, #{SERVICES[target]}", "bl .Lservice"]
        elif FIRST <= target < END:
            lines += constant("w14", (address + 4) | 1) + [f"bl .Li{target:x}"]
        else:
            raise ValueError(f"unknown call target {target:x}")
        return lines + ["ldr x30, [sp], #16"]
    if op == "bx" and args == "lr":
        return ["ret"]
    if op in ("push", "pop", "ldmia", "stmia"):
        regs = re.search(r"\{([^}]+)\}", args)[1].split(", ")
        base = "w13" if op in ("push", "pop") else reg(parts[0].rstrip("!"))
        writing = op in ("push", "stmia")
        lines = [f"sub {base}, {base}, #{4*len(regs)}"] if op == "push" else []
        for index, name in enumerate(regs):
            if name == "pc" and op == "pop":
                continue  # native call stack supplies this verified return
            lines += [f"add w16, {base}, #{4*index}"] + checked_address(writing)
            lines += [f"{'str' if writing else 'ldr'} {reg(name)}, [x19, w16, uxtw]"]
        if op != "push":
            lines.append(f"add {base}, {base}, #{4*len(regs)}")
        if "pc" in regs:
            lines.append("ret")
        return lines
    if op.startswith(("ldr", "str")):
        dest, base, offset = re.fullmatch(r"(\w+), \[(\w+)(?:, ([\w#]+))?\]", args).groups()
        if base == "pc":
            assert op == "ldr"
            location = ((address + 4) & ~3) + int(offset[1:])
            return constant(reg(dest), struct.unpack_from("<I", image, location)[0])
        return [f"add w16, {reg(base)}, {operand(offset or '#0')}"] + checked_address(
            op.startswith("str")) + [f"{op} {reg(dest)}, [x19, w16, uxtw]"]
    if op == "nop":
        return []
    dest = reg(parts[0])
    if op == "add" and parts[-1] == "pc":
        return constant("w16", address + 4) + [f"add {dest}, {dest}, w16"]
    if op in ("add", "adds", "sub", "subs", "adcs", "sbcs", "muls", "eors"):
        lhs = dest if len(parts) == 2 else reg(parts[1])
        opcode = {"muls": "mul", "eors": "eor"}.get(op, op)
        return [f"{opcode} {dest}, {lhs}, {operand(parts[-1])}"] + (
            nz(dest) if op in ("muls", "eors") else [])
    if op in ("lsls", "lsrs", "asrs"):
        src, shift = reg(parts[1]), int(parts[2][1:])
        assert 0 < shift <= 32
        bit = 32 - shift if op == "lsls" else shift - 1
        lines = [f"ubfx w15, {src}, #{bit}, #1"]
        if shift == 32 and op != "asrs":
            lines.append(f"mov {dest}, wzr")
        else:
            lines.append(f"{op[:-1]} {dest}, {src}, #{min(shift,31)}")
        return lines + nz(dest, carry=True)
    if op in ("mov", "movs", "mvns"):
        return [f"{'mvn' if op == 'mvns' else 'mov'} {dest}, {operand(parts[1])}"] + (
            nz(dest) if op != "mov" else [])
    if op == "negs":
        return [f"negs {dest}, {reg(parts[1])}"]
    if op in ("cmp", "cmn"):
        return [f"{op} {dest}, {operand(parts[1])}"]
    if op == "tst":
        return [f"and w15, {dest}, {reg(parts[1])}"] + nz("w15")
    raise ValueError(f"unsupported instruction {op} {args}")


def translate(library, out):
    image = library.read_bytes()
    if hashlib.sha256(image).hexdigest() != STOCK:
        raise ValueError("expected the original InAndOn 2.36 handwriting ELF")
    listing = subprocess.check_output([
        "arm-linux-gnueabi-objdump", "-d", "--no-show-raw-insn", "-M", "reg-names-std",
        f"--start-address={FIRST}", f"--stop-address={END}", library], text=True)
    assembly = []
    for line in listing.splitlines():
        item = re.match(r"^\s*([a-f0-9]+):\s+(\S+)\s*(.*?)\s*$", line)
        if not item:
            continue
        address, op, args = item.groups()
        if op == ".word":
            continue
        args = args.partition("@")[0].strip()
        try:
            code = instruction(int(address, 16), op, args, image)
        except Exception as exc:
            raise RuntimeError(line) from exc
        assembly += [f".Li{address}:"] + ["    " + instruction for instruction in code]
    out.mkdir(parents=True, exist_ok=True)
    (out / "recognition.inc").write_text("\n".join(assembly) + "\n")
    # Only data, including the original relative-offset tables, is embedded.
    # Relative relocations already contain their correct zero-base addends.
    data = bytearray(0x353014 - 0x16da8)
    data[:0x35105c-0x16da8] = image[0x16da8:0x35105c]
    data[0x352188-0x16da8:] = image[0x351188:0x352014]
    (out / "recognition.bin").write_bytes(data)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("library", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    translate(args.library, args.output)
