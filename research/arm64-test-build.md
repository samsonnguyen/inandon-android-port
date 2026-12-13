# ARM64 test build for InAndOn 2.36

The [signed APK](../apks/InAndOn-2.36-arm64-test.apk) preserves the stock package name, version, resources, launcher and support-library component factory. It starts `MyApplication` directly and packages the ARM64 handwriting stub. APK SHA-256 is `3e2aa5b7932f5481e76c73518296873f755a4512aaa32e079d3244850a6e078e`. APK Signature Schemes v2 and v3 verify.

The first port at commit `1307de0` contained 6,748 populated code items. Static analysis found 26,579 zero-filled bodies and 349 distinct explicit caller/callee pairs into missing code, including constructors reached by the queue popup and search. A 32-bit x86 Android 11 emulator running the original 2.36 x86 startup loader with a handwriting stub supplied the remaining bodies from the runtime DEX mapping. Existing populated instructions and DEX metadata agreed. The SHA-1 over bytes 32 through EOF matches the original runtime DEX header, `35463fe8cabdf97dced3ab2489102efb7d9c8729`. This comparison covers the application DEX, including previously unexercised paths. Native libraries and packaging are separate build inputs.

| Method inventory | Earlier build | Current build |
| --- | ---: | ---: |
| Populated bytecode bodies | 6,748 | 33,327 |
| Zero-filled bodies | 26,579 | 0 |
| Abstract declarations | 1,798 | 1,798 |
| Native declarations | 140 | 140 |
| Explicit caller/callee pairs into zero bodies | 349 | 0 |

The 35,265 declarations span 4,551 classes. Completeness of the bytecode leaves native implementations, UI rendering and firmware behavior to verify at runtime.

## Tested on Android 17

The test guest ran Google APIs API 37 on x86-64 with ARM64 translation. Android selected `arm64-v8a` and ran the original `MainActivity`. The app paired with a physical InAndOn, displayed singer and song results, appended and prioritized songs, skipped tracks and toggled pause, mute and vocal mode. Volume up, volume down and replay were observed on the wire. Speaker loudness and a playback restart at time zero were unverified. The queue popup's current-song label updated, but its list remained visually blank with nonempty player replies. Hardware installation on a physical Android 17 handset and native handwriting recognition remain open. [Player protocol and action results](player-api.md) · [Catalog screenshot](arm64-catalog.png)

## Rebuild

Use Python 3, `zipalign`, `apksigner` and a signing keystore. The included APK contains the recovered application DEX used for this build.

```sh
unzip -p apks/InAndOn-2.36-arm64-test.apk classes.dex > application-236.dex
read -rs -p 'Keystore password: ' INANDON_KS_PASS
export INANDON_KS_PASS
python3 tools/build_arm64.py --dex application-236.dex --keystore /path/to/test.p12 --out /tmp/inandon-arm64.apk
unset INANDON_KS_PASS
```

To repeat the inventory, install Java 17 or newer and the Debian/Ubuntu packages `libsmali-java` and `libguava-java`. The tool writes a method inventory and the explicit calls into zero bodies. Reflection, native resolution and runtime dispatch require separate analysis.

```sh
mkdir -p /tmp/inandon-audit
deps=/usr/share/java/dexlib2.jar:/usr/share/java/guava.jar
javac -cp "$deps" -d /tmp/inandon-audit tools/DexCoverage.java
java -cp "/tmp/inandon-audit:$deps" DexCoverage apks/InAndOn-2.36-arm64-test.apk /tmp/inandon-audit
python3 -m unittest discover -s tools -p 'test_*.py'
```
