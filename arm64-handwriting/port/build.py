"""Build the ARM64 recognizer from the pinned original APK on Linux or WSL."""
import argparse
import os
import subprocess
import tempfile
from pathlib import Path
from zipfile import ZipFile

from translate import translate

HERE = Path(__file__).resolve().parent
ROOT = HERE.parent.parent


def run(args, cwd):
    subprocess.run(args, cwd=cwd, check=True)


def build(args, tmp):
    with ZipFile(args.apk) as archive:
        original = tmp / "original.so"
        original.write_bytes(archive.read("lib/armeabi/libScHw.so"))
    translate(original, tmp)
    linker_flags = ["-shared", "-soname", "libScHw.so", "-z", "max-page-size=16384",
                    "-z", "relro", "-z", "now", "--no-undefined"]
    if args.ndk:
        toolchain = args.ndk.resolve() / "toolchains/llvm/prebuilt/linux-x86_64"
        cc = [toolchain / "bin/aarch64-linux-android24-clang"]
        engine_cc = cc
        ld = toolchain / "bin/ld.lld"
        libc = toolchain / "sysroot/usr/lib/aarch64-linux-android/24/libc.so"
    else:
        # Alternate Linux build uses the cross toolchain's POSIX headers for
        # engine.c and links only to the Android ARM64 libc ABI.
        cc = ["clang", "--target=aarch64-linux-android24", "-ffreestanding"]
        engine_cc = ["clang", "--target=aarch64-linux-gnu",
                     "--sysroot=" + str(args.cross_sysroot.resolve())]
        ld = "ld.lld"
        libc = args.android_libc.resolve()
    common = ["-O2", "-fPIC", "-fvisibility=hidden", "-fno-stack-protector"]
    run(cc + ["-I", tmp, "-c", HERE / "core.S", "-o", "core.o"], tmp)
    run(engine_cc + common + ["-mno-outline-atomics", "-std=gnu11", "-c", HERE / "engine.c",
                              "-o", "engine.o"], tmp)
    run(cc + common + ["-I", ROOT / "tools/include", "-c", HERE.parent / "ScHw.c",
                       "-o", "jni.o"], tmp)
    run([ld, *linker_flags, "core.o", "engine.o", "jni.o", libc, "-o", "libScHw.so"], tmp)
    if args.smoke:
        run(["aarch64-linux-gnu-gcc", "-O2", "-mno-outline-atomics", "-I", ROOT / "tools/include",
             HERE.parent / "smoke.c", HERE.parent / "ScHw.c", HERE / "engine.c",
             "core.o", "-o", "smoke"], tmp)
        run(["qemu-aarch64", "-L", args.cross_sysroot.resolve(), "./smoke"], tmp)
    os.replace(tmp / "libScHw.so", args.out)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    group = parser.add_mutually_exclusive_group(required=True)
    group.add_argument("--ndk", type=Path)
    group.add_argument("--android-libc", type=Path, help="ARM64 Android libc.so for the Linux cross build")
    parser.add_argument("--cross-sysroot", type=Path, default=Path("/usr/aarch64-linux-gnu"))
    parser.add_argument("--smoke", action="store_true", help="run the AArch64 JNI smoke test under QEMU")
    parser.add_argument("--apk", type=Path, default=ROOT / "apks/Phone_VODSK_V2.36_20260402.apk")
    parser.add_argument("--out", type=Path, default=HERE.parent / "libScHw.so")
    args = parser.parse_args()
    args.out = args.out.resolve()
    args.out.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=args.out.parent) as directory:
        build(args, Path(directory))
