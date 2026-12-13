"""Summarize method bodies in the stock app's on-disk DEX for port feasibility."""
import hashlib
import sys
from pathlib import Path

from inspect_startup import ACTIVITY, APPLICATION, DEX_MAGIC, defined_classes, word


def uleb(data, offset):
    value = 0
    for shift in range(0, 35, 7):
        byte = data[offset]
        offset += 1
        value |= (byte & 127) << shift
        if byte < 128:
            return value, offset
    raise ValueError("invalid DEX ULEB128")


def methods(data, offset):
    counts = []
    for _ in range(4):
        count, offset = uleb(data, offset)
        counts.append(count)
    for _ in range(2 * (counts[0] + counts[1])):
        _, offset = uleb(data, offset)
    for count in counts[2:]:
        index = 0
        for _ in range(count):
            delta, offset = uleb(data, offset)
            flags, offset = uleb(data, offset)
            code, offset = uleb(data, offset)
            index += delta
            yield index, flags, code


def inspect(path):
    data = Path(path).read_bytes()
    if not DEX_MAGIC.match(data) or word(data, 32) != len(data):
        raise ValueError("expected a standalone standard DEX with matching file size")
    names = list(defined_classes(data))
    definitions = word(data, 100)
    code_items = {}
    print(f"{Path(path).name}: {len(names)} classes, SHA-256 {hashlib.sha256(data).hexdigest()}")
    for ordinal, name in enumerate(names):
        offset = word(data, definitions + 32 * ordinal + 24)
        if not offset:
            continue
        for method, _, code in methods(data, offset):
            if not code or code in code_items:
                continue
            size = word(data, code + 12)
            end = code + 16 + size * 2
            if end > len(data):
                raise ValueError("instruction array extends beyond the file")
            has_instructions = any(memoryview(data)[code + 16:end])
            code_items[code] = has_instructions
            if name in (ACTIVITY, APPLICATION):
                name_index = word(data, word(data, 92) + method * 8 + 4)
                string_offset = word(data, word(data, 60) + name_index * 4)
                _, start = uleb(data, string_offset)
                method_name = data[start:data.index(0, start)].decode("ascii", "replace")
                if method_name in ("<init>", "onCreate", "onStart"):
                    print(f"  {name} {method_name}: {size} code units, nonzero={has_instructions}")
    print(f"  unique code items: {len(code_items)}, entirely zero: "
          f"{len(code_items) - sum(code_items.values())}")


if __name__ == "__main__":
    for argument in sys.argv[1:]:
        inspect(argument)
