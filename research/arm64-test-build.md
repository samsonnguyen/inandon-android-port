# ARM64 test build for InAndOn 2.36

The [signed APK](../apks/InAndOn-2.36-arm64-test.apk) preserves the stock package name, version, resources and launcher. It starts `MyApplication` directly, selects the Android framework component factory and packages the ARM64 handwriting stub. The stock support-library component factory's constructor had no recovered instructions and produced a verifier error on the first build.

The working application's DEX contains 4,551 class definitions. Of 33,327 code items, 6,748 had nonzero instruction bytes in the stock app's mapped DEX and 26,579 remained zero-filled. The build uses those original instructions and recomputes the DEX header integrity fields. An unexercised feature can still fail verification or crash when invoked.

## Tested on Android 17

The test guest ran Google APIs API 37.0 on x86-64 with ARM64 translation. Installation succeeded with the ABI explicitly set to `arm64-v8a`; Android's package manager confirmed the selected ABI. The app reached the runtime permission request. After granting the declared permissions on the test guest, a subsequent cold launch resumed the original `MainActivity`. The manual connection screen paired with a physical InAndOn. Opening the singer catalog produced actual entries including 周杰伦, 陈奕迅 and 卓依婷. Testing covered the home screen, pairing and singer browsing. Testing on a physical Android 17 device, playback controls and handwriting recognition remain open. [Catalog screenshot](arm64-catalog.png)

## Rebuild

Use Python 3, `zipalign`, `apksigner` and a signing keystore. The included APK contains the exact application DEX used for this build. A complete future DEX can be supplied through the same argument. The build rejects the zero-filled on-disk DEX from the stock app.

```sh
unzip -p apks/InAndOn-2.36-arm64-test.apk classes.dex > application-236.dex
read -rs -p 'Keystore password: ' INANDON_KS_PASS
export INANDON_KS_PASS
python3 tools/build_arm64.py --dex application-236.dex --keystore /path/to/test.p12 --out /tmp/inandon-arm64.apk
unset INANDON_KS_PASS
```
