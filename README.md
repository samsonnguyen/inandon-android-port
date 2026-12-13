# InAndOn Android port experiment

This project investigates running InAndOn’s Music Sing (音乐唱) karaoke remote, package `com.ktv.phone.vod`, on a 64-bit-only Android device. The version 2.36 APK targets API 28 and bundles three 32-bit ARM libraries. The device’s original installation error has yet to be confirmed.

## What works

For installation on an ARM64 phone, open [GitHub Releases](https://github.com/samsonnguyen/inandon-android-port/releases) and download `InAndOn-arm64.apk` under **Assets**. Each release includes a SHA-256 checksum.

[Download the ARM64 test APK](apks/InAndOn-2.36-arm64-test.apk). On an Android 17 API 37 emulator with ARM64 translation, the app paired with a physical InAndOn, listed songs and singers, queued and prioritized songs, skipped tracks and switched pause, mute and vocal modes. The queue popup displays pending and historical songs, including their singers and catalog IDs. The layout fix was tested with recorded player replies on the emulator. [Fixed queue screenshot](research/arm64-queue-fixed.png) Song search recognizes handwritten characters in Simplified and Traditional modes. The ARM64 engine reproduced the stock ranked candidates in all 224 comparisons. [Handwriting screenshot](research/arm64-handwriting.png) The APK uses the project's test signing key. [Build and test results](research/arm64-test-build.md) · [Player API reference](research/player-api.md) · [Command index](research/protocol-commands.tsv)

## Startup implementation

The test build starts `MyApplication` directly with the original support-library component factory. The recovered DEX at commit `2f6872a` contains all 33,327 stock method bodies and matches the stock runtime signature. The current build corrects the queue layout and handwriting panel width and includes a native ARM64 translation of the original recognition routines. [Stock startup sequence](research/emulator-startup.md) · [Original handwriting reference](arm64-handwriting/reference/README.md)

## Repository contents

| Directory | Contents |
| --- | --- |
| `apks/` | Original 2.36 APK from the user's machine QR download and the 2.32 APK linked by the V5 Max guide |
| `arm64-handwriting/` | ARM64 translation, JNI bridge, binary, reference outputs and smoke test |
| `inandon-re/` | JADX 1.5.7 output for version 2.36, including decoded resources and extracted native libraries |
| `inandon-ghidra/` | REA 7.1.0 and Ghidra 12.2 reports, recovered startup pseudocode, and the small library’s import error |
| `research/` | Download-page snapshots, the manual’s QR image, and the original WSL analysis script with its scratch-workspace paths |
| `tools/include/` | Android Open Source Project JNI header used for the handwriting bridge |

## Rebuild and test

To publish a device build, commit the signed APK at `apks/InAndOn-2.36-arm64-test.apk` with the corresponding source and publish a GitHub release for that commit. The release workflow runs the regression tests, checks ZIP alignment and the project signing certificate, and attaches the APK and its checksum. It also runs for prereleases. Signing happens before the release so the uploaded APK is byte-identical to the tested build.

Build the recognizer on Linux or WSL with the Linux Android NDK and GNU ARM binutils (`binutils-arm-linux-gnueabi`). The optional `--smoke` check also needs `gcc-aarch64-linux-gnu`, its C development headers and `qemu-user`.

```sh
python3 arm64-handwriting/port/build.py --ndk "$ANDROID_NDK_HOME" --smoke
```

For the Linux cross-build used for the published library, pass `--android-libc /path/to/arm64/bionic/libc.so` with Clang, LLD and the AArch64 cross headers installed. The packager uses the resulting library. [APK build instructions](research/arm64-test-build.md) · [Handwriting verification](arm64-handwriting/reference/README.md)

The original research used the [V5 Max setup guide](https://www.aceume.com/inandon_setup_english.html), [JADX](https://github.com/skylot/jadx), [REA](https://github.com/morluto/rea), and [Ghidra](https://github.com/NationalSecurityAgency/ghidra).
