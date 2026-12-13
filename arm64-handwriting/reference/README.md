# Reference for the original handwriting engine

Stock 2.32 and 2.36 ship the identical 3,956,192-byte ARM32 library, SHA-256 `819b1ff7d8fdc065769e7453646c33b545cf3dd4963c5f3b93ed0a395b534fb5`. Its symbols identify the JNI bridge, `CHandWriteOperator` and the `WW` recognition functions. The ARM64 port uses the original ranking routines and model tables. Its reference tests compare the UTF-16 candidate string for identical pen events, including order and empty results.

## Byte-exact reference data

The two embedded tables below are the addresses passed by `CHandWriteOperator::Init(int)` to `WWInitRecognition` in the shipped binary. The nonzero-mode table also has an identical copy elsewhere in the binary. The exported symbol with the same name as the mode-zero table has a different length and digest. The extractor follows the addresses in the actual instructions.

| Input mode | Table address | Bytes | SHA-256 |
| --- | --- | ---: | --- |
| 0 | `0x101b48` | 721380 | `d72a7ec389559c420255ade2be180df7cf9b1ee16b81fe97e908ef74cb495ecb` |
| 1 | `0x016da8` | 961952 | `aa3999b17e0bc0cab64c2c809c363d22abab63a1993dde06f618a471f24cee7e` |

Run `python3 arm64-handwriting/reference/extract_tables.py apks/Phone_VODSK_V2.36_20260402.apk /tmp/inandon-tables` from the project root. The script verifies both the ELF and the selected table bytes.

## Behavioral reference

[ScHw.java](ScHw.java) calls all five original JNI methods on Android. [stock.tsv](stock.tsv) records 24 cases covering empty input, a horizontal line, a cross and two strokes shaped like 人. Each runs in both modes requesting 1, 5 and 10 candidates. UTF-16 code units are written in order as four hexadecimal digits each. The labels `empty` and `null` distinguish an empty Java string from a null reference. Two fresh ARM32 VM runs produced identical results. A request for one candidate returned an empty string for all four inputs in both modes.

Compile the harness with `javac --release 8`, convert its class to a DEX jar with `d8 --min-api 24`, and push that jar and the stock ARM32 library to the dedicated ARM32 guest. Set `ARM32_SERIAL` to the guest serial from `adb devices`. The command below starts a fresh VM so global engine state begins at the same point each time.

```sh
adb -s "$ARM32_SERIAL" shell dalvikvm -cp /data/local/tmp/inandon-handwriting-ref.jar sc.common.lib.ScHw /data/local/tmp/inandon-original-ScHw.so
```

The input wrapper allocates 4,096 16-bit values. Each movement appends the low 16 bits of x and y while the current index is less than 4,093. Pen-up uses the same bound and appends `ffff 0000`. Reset sets the index to zero. Recognition works on a copy terminated with `ffff ffff`.

## ARM64 implementation and verification

The port translates the shipped Thumb recognition routines at `0x6688` through `0x924f` to AArch64 instructions during the build. The entry points cover initialization, teardown and recognition, including feature scoring and candidate ranking. The translator verifies the complete input ELF hash before using any code or data. Register arithmetic, flags and table offsets keep their 32-bit meaning. The bridge bounds-checks image accesses and supplies the time and memory functions used by the original code. Both model tables are included byte for byte. [Translator and build](../port/) · [JNI bridge](../ScHw.c)

The AArch64 core under QEMU matched all 24 recorded reference outputs, including candidate order. For the two strokes shaped like 人, requesting five candidates in either mode returned `人个会全今`. A separate Android comparison matched all 200 cases from the stock ARM32 library against the final APK installed on an Android 17 API 37 emulator with ARM64 translation. The suite alternates modes, draws one to twelve strokes, repeats recognition, requests up to 32 candidates, and exercises pen-up and buffer limits. The recorded outputs support parity on these inputs. [Vectors](HandwritingVectors.java) · [Stock outputs](extended-stock.tsv)

To repeat the Android comparison, compile the Java files in this directory against the Android SDK with `javac --release 8`. For the stock guest, use D8 to package `ScHw.class` and `HandwritingVectors.class` together, then run `sc.common.lib.HandwritingVectors` with the original shared library path as its argument in the ARM32 VM. For the ARM64 guest, put only `HandwritingProbe.class` and `HandwritingVectors.class` in the probe DEX so calls resolve to the app’s own JNI class. Package the DEX using the [instrumentation manifest](AndroidManifest.xml), sign it with the same key as the target app and install both APKs. Run the command below and compare its tab-separated rows to `extended-stock.tsv` in order.

```sh
adb shell am instrument -w lab.inandon.hwprobe/sc.common.lib.HandwritingProbe
```

The original song-search skin on the 800 × 480 emulator scaled the handwriting panel’s match-parent sentinel to zero pixels. Giving the panel the same design width as its parent restored the writing surface and candidate buttons. Drawing two strokes and tapping 人 exercised the path from the Android touch view through native recognition to the catalog protocol. [Screenshot](../../research/arm64-handwriting.png) · [Catalog messages](../../research/player-api.md#handwritten-title-search)
