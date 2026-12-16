# ARM64 voice startup experiment

For on-device Whisper or a user-configured transcription server, see the [release voice settings](preview/README.md). The experiment below covers the vendor SDK only.

The standalone `lab.inandon.voice` probe uses the microphone button, speech manager and iFLYTEK Java classes from the ARM64.4 DEX. It supplies a synthetic application ID and a simulated connected player. It has no Internet or audio recording permission. It runs through Android instrumentation and has no launcher icon.

## Scope and results

The original `sc.common.lib.Enc` declares two native string methods. The ARM64 experiment translates their modified UTF-8 and uppercase hexadecimal conversions and the byte transform shared by both. The reference library checks the caller's signature in its JNI wrappers. The comparison covers the exported byte transform on generated data. It excludes the vendor signing and licensing path, other native entry points, and actual service credentials.

The ARM32 reference is the `lib/armeabi/libsclib.so` in the stock 2.32 APK, SHA-256 `f7ee533a2d88e5c80d102480a7a8adc3561ae44bc17b40eba2c5eaf69cbcd49d`. The Thumb function at 0x7658 initializes two 256-byte tables, mixes 255 entries and then processes the input. The byte generator uses integer arithmetic equivalent to the original double calculations. The original signed 16-bit loop counter limits the supported input to 32,767 bytes. The port rejects oversized or malformed hexadecimal input.

The original ARM64 `libmsc.so` comes from `lib/armeabi/libmsc.so` in [2.23](https://android.978clouds.com/android-app/Phone_VODSK_V2.23.apk). The build verifies its SHA-256. The actual ELF header indicates AArch64. The engine reports version `5.0.44.1290`.

| Check | Android 17 emulator with ARM64 translation | Lenovo ARM64 tablet on Android 11 |
| --- | --- | --- |
| ARM32 reference match, lengths 1 through 4096 in powers of two | 8,191 of 8,191 bytes | 8,191 of 8,191 bytes |
| JNI round trips including Chinese, NUL and emoji | 17 passed | 17 passed |
| Simulated player with speech support, real button ACTION_DOWN | Speech manager, utility and understander created | Same |
| Direct SDK start and write of 3,200 zero bytes | Both returned 0 | Both returned 0 |
| Offline completion | SDK timeout 10114 within 30 seconds | No callback in the original 4-second window |

Successful submission indicates that the local SDK accepted the calls. No transcription or player command was verified. The production APK retains its missing-library handling. The [player API reference](../research/player-api.md#voice-search) describes how the original app uses a result.

## Reproduction

Use Linux or WSL with Clang, LLD, JDK, smali/baksmali, aapt, zipalign and apksigner. The build expects the local Android SDK layout used by the port, an ARM64 Android libc for linking, the original 2.23 MSC binary and the port's signing environment variable `INANDON_KS_PASS`. Run from this directory. Use a fresh output directory.

```sh
bash build.sh "$sdk" "$android_libc" "$msc" "$keystore" "$out"
adb -s "$arm64_device" install -r --abi arm64-v8a "$out/voice.apk"
adb -s "$arm64_device" shell am instrument -w lab.inandon.voice/.VoiceProbe
```

The fixture pins the v2.36-arm64.4 DEX. Android instrumentation reports the SDK callback separately from the assertions on the local codec and initialization. To regenerate the comparison digest on an ARM32 test emulator, use the original 2.32 APK and the emulator's Android libraries.

```sh
adb -s "$arm32_device" pull /system/lib/libc.so "$out/libc.so"
adb -s "$arm32_device" pull /system/lib/libdl.so "$out/libdl.so"
unzip -p ../apks/Phone_VODSK_V2.32_20250214.apk lib/armeabi/libsclib.so > "$out/original.so"
clang -target armv7a-linux-androideabi24 -marm -fPIC -ffreestanding -fno-stack-protector -O2 -c reference.c -o "$out/reference.o"
ld.lld -pie --dynamic-linker /system/bin/linker -e _start -o "$out/reference" "$out/reference.o" "$out/libc.so" "$out/libdl.so"
adb -s "$arm32_device" shell mkdir -p /data/local/tmp/inandon-ref
adb -s "$arm32_device" push "$out/reference" /data/local/tmp/inandon-ref/reference
adb -s "$arm32_device" push "$out/original.so" /data/local/tmp/inandon-ref/libsclib.so
adb -s "$arm32_device" shell chmod 755 /data/local/tmp/inandon-ref/reference
adb -s "$arm32_device" exec-out /data/local/tmp/inandon-ref/reference | sha256sum
```

The expected digest in `VoiceProbe.java` is for the concatenated binary output with no diagnostic text. On devices that merge stderr, redirect the executable's stdout to a file on the device, then pull and hash that file.
