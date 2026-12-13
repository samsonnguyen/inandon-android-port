# InAndOn Android port experiment

This project investigates running InAndOn’s Music Sing (音乐唱) karaoke remote, package `com.ktv.phone.vod`, on a 64-bit-only Android device. The version 2.36 APK targets API 28 and bundles three 32-bit ARM libraries. The device’s original installation error has yet to be confirmed.

## What works

[Download the ARM64 test APK](apks/InAndOn-2.36-arm64-test.apk). On an Android 17 API 37 emulator with ARM64 translation, the app paired with a physical InAndOn, listed songs and singers, queued and prioritized songs, skipped tracks and switched pause, mute and vocal modes. The queue popup displays pending and historical songs, including their singers and catalog IDs. The layout fix was tested with recorded player replies on the emulator. [Fixed queue screenshot](research/arm64-queue-fixed.png) Handwriting returns an empty string. The APK uses the project's test signing key. [Build and test results](research/arm64-test-build.md) · [Player API reference](research/player-api.md) · [Command index](research/protocol-commands.tsv)

## Startup implementation

The test build starts `MyApplication` directly with the original support-library component factory. The recovered DEX at commit `2f6872a` contains all 33,327 stock method bodies and matches the stock runtime signature. The current build adds a queue-specific layout fix. Native handwriting recognition remains open. [Stock startup sequence](research/emulator-startup.md) · [Original handwriting reference](arm64-handwriting/reference/README.md)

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
