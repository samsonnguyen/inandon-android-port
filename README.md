# InAndOn Android port experiment

This project investigates running InAndOn’s Music Sing (音乐唱) karaoke remote, package `com.ktv.phone.vod`, on a 64-bit-only Android device. The version 2.36 APK targets API 28 and bundles three 32-bit ARM libraries. The device’s original installation error has yet to be confirmed.

## What works

[Download the ARM64 test APK](apks/InAndOn-2.36-arm64-test.apk). On an Android 17 API 37 x86-64 emulator with ARM64 translation, Android selected `arm64-v8a`, the original home screen opened, pairing succeeded, and the singer catalog populated from a physical InAndOn. Handwriting currently returns an empty string. The APK is signed with the port project's test key. [Build inputs and test results](research/arm64-test-build.md) · [Singer catalog screenshot](research/arm64-catalog.png)

## Startup implementation

The test build starts `MyApplication` directly using application bytecode present during a stock ARM32 run. Many method bodies are still missing. The original recognizer's ARM64 port is in progress. [Stock startup sequence](research/emulator-startup.md) · [Original handwriting reference](arm64-handwriting/reference/README.md)

## Repository contents

| Directory | Contents |
| --- | --- |
| `apks/` | Original 2.36 APK from the user's machine QR download and the 2.32 APK linked by the V5 Max guide |
| `arm64-handwriting/` | Stub source, ARM64 binary, and smoke test |
| `inandon-re/` | JADX 1.5.7 output for version 2.36, including decoded resources and extracted native libraries |
| `inandon-ghidra/` | REA 7.1.0 and Ghidra 12.2 reports, recovered startup pseudocode, and the small library’s import error |
| `research/` | Download-page snapshots, the manual’s QR image, and the original WSL analysis script with its scratch-workspace paths |
| `tools/include/` | Android Open Source Project JNI header used for the stub build |

## Rebuild and test

Run these commands from the project root in Linux or WSL with Clang, LLD, the AArch64 cross GCC toolchain and QEMU user-mode installed. The test dynamically loads the compiled shared library.

```sh
clang --target=aarch64-linux-android24 -ffreestanding -fuse-ld=lld -nostdlib \
  -O2 -fPIC -fvisibility=hidden -shared \
  -Wl,-soname,libScHw.so,-z,max-page-size=16384,-z,relro,-z,now,--no-undefined \
  -Itools/include arm64-handwriting/ScHw.c -o arm64-handwriting/libScHw.so
aarch64-linux-gnu-gcc -Itools/include arm64-handwriting/smoke.c \
  -Larm64-handwriting -lScHw -o /tmp/inandon-handwriting-smoke
qemu-aarch64 -L /usr/aarch64-linux-gnu -E LD_LIBRARY_PATH=arm64-handwriting \
  /tmp/inandon-handwriting-smoke
```

The original research used the [V5 Max setup guide](https://www.aceume.com/inandon_setup_english.html), [JADX](https://github.com/skylot/jadx), [REA](https://github.com/morluto/rea), and [Ghidra](https://github.com/NationalSecurityAgency/ghidra).
