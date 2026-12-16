# Building and verifying InAndOn 2.36 for ARM64

For v2.36-arm64.5, use the [voice and standby build instructions](../arm64-voice/preview/README.md#build-locally). This build starts with the verified .4 APK. The base packager below remains available for builds without Whisper.

## Service and Control

The Control panel uses a 1380 × 700 pixel layout including the close button. The development build centers the panel and scales its contents and touch targets together. To verify, open **Service → Control**, check that all eight lighting options and the bottom pitch row fit, then close the panel. The [voice preview](../arm64-voice/preview/README.md) also adds **Voice settings** and **Display settings** to the Service grid.

To regenerate the panel helper with the same Java and D8 tools as the portrait handler, run these commands from the project root with `ANDROID_JAR` and `R8_JAR` set.

```sh
work=$(mktemp -d)
javac --release 8 -g:none -cp "$ANDROID_JAR" -d "$work" tools/panels/PanelLayout.java
java -cp "$R8_JAR" com.android.tools.r8.D8 --min-api 24 --lib "$ANDROID_JAR" --output "$work" "$work/org/inandon/ui/PanelLayout.class"
baksmali d -o "$work/smali" "$work/classes.dex"
cp "$work/smali/org/inandon/ui/PanelLayout.smali" tools/panels/
```

## Testing the portrait cache

The host checks exercise replacement, restart ordering, multiple evictions, oversized entries and concurrent writers.

```sh
work=$(mktemp -d)
javac -d "$work" tools/singer_photos/PortraitCache.java tools/singer_photos/test/PortraitCacheTest.java
java -cp "$work" com.ktv.phone.vod.adapter.myPageAdapter.singer.baseAdapter.PortraitCacheTest
```

With the signed Android portrait probe installed, run `tools/singer_photos/test/remote_fixture.py` with Python and forward port 18766 using `adb reverse tcp:18766 tcp:18766`. Run `adb shell am instrument -w -e remote lru lab.inandon.photos/.PortraitProbe`. The probe fills an isolated directory to the 512 MiB boundary using a sparse file and checks eviction and memory hits.

## Restoring MainActivity

In v2.36-arm64.4 the support library tries to recreate `FragMain` with a no-argument constructor when Android restores a saved task. The vendor fragments require a `MainCallback`. Both builders now remove only `android:support:fragments` before calling the parent `onCreate`. The existing `initFragment()` creates a fresh set bound to the current activity. A recreated activity returns to the home screen and can lose navigation within a tab.

To test a new build, open the home screen on an unlocked test device, then run `python3 tools/check_activity_restore.py SERIAL`. This backgrounds the app, asks Android to kill its process, then checks that the same task resumes in a new process. It leaves app storage intact.

## Microphone startup

On a Lenovo tablet running `v2.36-arm64.3`, touching the microphone triggered an `UnsatisfiedLinkError` in `sc.common.lib.Enc` while `SpeechCfg` initialized. Version .4 guarded the missing vendor library. Version .5 handles microphone presses with the bundled Whisper engine or a user-configured HTTPS transcription server.

Run the signed instrumentation probe on a test emulator with `adb shell am instrument -w -e prompts true -e microphone true lab.inandon.toasts/.ConnectionToastProbe`. It dispatches touches to the main microphone view with simulated connection and capability states, including repeated presses and cancellation, then restores those states. It also checks that pairing controls still work.

## Release history

The [v2.36-arm64.3 release](https://github.com/samsonnguyen/inandon-android-port/releases/tag/v2.36-arm64.3) translated the microphone permission prompt and both QR scanner instructions. The voice panel pairs four English actions with Mandarin pronunciation. The stock recognizer selects Mandarin independently of the interface language. The Android 17 instrumentation check exercises the scanner's drawing method, microphone message, voice panel and pairing buttons while switching between English and Simplified Chinese. Pass `-e prompts true` to the [instrumentation test](../tools/connection_toast_test/ConnectionToastProbe.java) to include these checks.

The development APK fixes two pairing messages that appeared in Chinese when the app language was English. On Android 17, the pairing-window test reproduced both messages on `v2.36-arm64.2` by tapping Sync while disconnected and Connect with an empty code. The same test verified the corrected English text, the original Simplified Chinese text, and a switch back to English in one session. [Android instrumentation test](../tools/connection_toast_test/ConnectionToastProbe.java)

The [v2.36-arm64.2 release](https://github.com/samsonnguyen/inandon-android-port/releases/tag/v2.36-arm64.2) adds concurrent singer photo loading and reuses downloaded portraits on later visits. The signed APK has SHA-256 `9c0ffd666c581c9d930196f9888bd7d8d3a45b611c0875b002947915c5b9d7a9`. [Portrait source and performance tests](player-api.md#singer-photos)

The [v2.36-arm64.1 release APK](https://github.com/samsonnguyen/inandon-android-port/releases/tag/v2.36-arm64.1) preserves the stock package name, version, launcher and support-library component factory. It starts `MyApplication` directly and packages the translated ARM64 handwriting engine. The handwriting panel uses its parent’s design width so both views scale together. APK SHA-256 is `65dafa72391c60a9327642cf93736b692e5ad199c1e548208c96093cd2746db3`. APK Signature Schemes v2 and v3 verify.

## Application recovery

The first port at commit `1307de0` contained 6,748 populated code items. Static analysis found 26,579 zero-filled bodies and 349 distinct explicit caller/callee pairs into missing code, including constructors reached by the queue popup and search. A 32-bit x86 Android 11 emulator running the original 2.36 x86 startup loader with a handwriting stub supplied the remaining bodies from the runtime DEX mapping. Existing populated instructions and DEX metadata agreed. Before the queue fix, the SHA-1 over bytes 32 through EOF matched the original runtime DEX header, `35463fe8cabdf97dced3ab2489102efb7d9c8729`. This comparison covers the application DEX, including previously unexercised paths. Native libraries and packaging are separate build inputs.

| Method inventory | Earlier build | Recovered baseline |
| --- | ---: | ---: |
| Populated bytecode bodies | 6,748 | 33,327 |
| Zero-filled bodies | 26,579 | 0 |
| Abstract declarations | 1,798 | 1,798 |
| Native declarations | 140 | 140 |
| Explicit caller/callee pairs into zero bodies | 349 | 0 |

The recovered baseline has 35,265 declarations across 4,551 classes. The queue correction adds one private method. Completeness of the bytecode leaves native implementations, UI rendering and firmware behavior to verify at runtime.

## Device verification

On a physical Lenovo TB-8505F running Android 11, Android installed the release APK, selected `arm64-v8a` and launched the app through its first permission prompt. The tablet owner subsequently reported it working.

### Android 17 emulator

The test guest ran Google APIs API 37 on x86-64 with ARM64 translation. Android selected `arm64-v8a` and ran the original `MainActivity`. The app paired with a physical InAndOn, displayed singer and song results, appended and prioritized songs, skipped tracks and toggled pause, mute and vocal mode. Volume up, volume down and replay were observed on the wire. Speaker loudness and a playback restart at time zero were unverified. With the queue fix, the emulator displayed pending and historical songs from recorded player replies. Priority and deletion updated the list through a local test server. The physical player refused connections during this verification. On the final APK, a two-stroke input displayed ranked characters. Selecting 人 issued the catalog requests through a local replay server. The installed JNI library matched the original ARM32 responses on 200 additional cases across both recognition modes. A physical Android 17 handset remains untested. [Handwriting results](../arm64-handwriting/reference/README.md) · [Player protocol and action results](player-api.md) · [Catalog screenshot](arm64-catalog.png)

## Rebuild

Run the commands below in Bash from the repository root on Linux or WSL. The packager reads the vendor APK for resources, the recovered DEX for the application and `arm64-handwriting/libScHw.so` for recognition. For an APK-only rebuild, use the committed native library. To rebuild the library as well, install the Linux Android NDK and GNU ARM binutils (`binutils-arm-linux-gnueabi`). The optional smoke test uses `gcc-aarch64-linux-gnu`, the ARM64 C development headers and `qemu-user`.

```sh
python3 arm64-handwriting/port/build.py --ndk "$ANDROID_NDK_HOME" --smoke
```

The alternative Linux cross-build accepts `--android-libc /path/to/arm64/bionic/libc.so` and uses Clang, LLD and the AArch64 cross headers. [Handwriting implementation and parity tests](../arm64-handwriting/reference/README.md)

### Package and sign an APK

The current packager also fixes bundled and remote singer portrait loading. It accepts the verified queue-corrected DEX or the first bundled-portrait DEX. Install GNU `patch` and smali/baksmali 2.5.2 (`libsmali-java` on Debian/Ubuntu) for this step. An already patched DEX can be repackaged directly. To regenerate the portrait handler's smali after editing its Java source, run `python3 tools/singer_photos/compile_handler.py /path/to/android.jar /path/to/r8.jar` with JDK, D8 (tested with R8 9.6.0-alpha15) and baksmali installed. To test a rebuilt APK, set `INANDON_TEST_APK` to its absolute path before running the regression suite. [Singer photo cache and verification](player-api.md#singer-photos)

Use Python 3, `zipalign`, `apksigner` and a signing keystore. The current APK contains the corrected application DEX. To regenerate the fix from the recovered stock DEX, use the APK at commit `2f6872a` as the extraction source and install smali/baksmali 2.5.2 (Debian/Ubuntu `libsmali-java`). The packager accepts either input. The corrected DEX header signature is `0865a463d41eab422702c5917ed1d948562cdd52`.

```sh
unzip -p apks/InAndOn-2.36-arm64-test.apk classes.dex > application-236.dex
read -rs -p 'Keystore password: ' INANDON_KS_PASS
export INANDON_KS_PASS
python3 tools/build_arm64.py --dex application-236.dex --keystore /path/to/test.p12 --out /tmp/inandon-arm64.apk
unset INANDON_KS_PASS
```

### Run the tests

```sh
python3 -m unittest discover -s tools -p 'test_*.py'
```

To repeat the inventory, install Java 17 or newer and the Debian/Ubuntu packages `libsmali-java` and `libguava-java`. The tool writes a method inventory and the explicit calls into zero bodies. Reflection, native resolution and runtime dispatch require separate analysis.

```sh
mkdir -p /tmp/inandon-audit
deps=/usr/share/java/dexlib2.jar:/usr/share/java/guava.jar
javac -cp "$deps" -d /tmp/inandon-audit tools/DexCoverage.java
java -cp "/tmp/inandon-audit:$deps" DexCoverage apks/InAndOn-2.36-arm64-test.apk /tmp/inandon-audit
```

## Publish a release

Commit the signed, device-tested APK at `apks/InAndOn-2.36-arm64-test.apk` alongside the corresponding source. Publish a GitHub release or prerelease for that commit. GitHub Actions checks out the tagged code, runs the regression tests, and verifies APK alignment, the signature, and the project certificate fingerprint. It attaches the tested bytes as `InAndOn-arm64.apk` together with `InAndOn-arm64.apk.sha256`. To retry an existing release, run **Publish Android APK** from the Actions tab and enter its tag. [Release workflow](../.github/workflows/release-apk.yml)
