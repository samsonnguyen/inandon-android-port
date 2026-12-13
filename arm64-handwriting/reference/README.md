# Reference for the original handwriting engine

Stock 2.32 and 2.36 ship the identical 3,956,192-byte ARM32 library, SHA-256 `819b1ff7d8fdc065769e7453646c33b545cf3dd4963c5f3b93ed0a395b534fb5`. Its symbols identify the JNI bridge, `CHandWriteOperator` and the `WW` recognition functions. The port target is the original ranked candidate string, including order and empty results, for the same input events.

## Byte-exact reference data

The two embedded tables below are the addresses passed by `CHandWriteOperator::Init(int)` to `WWInitRecognition` in the shipped binary. The nonzero-mode table also has an identical copy elsewhere in the binary. The exported symbol with the same name as the mode-zero table has a different length and digest. The extractor follows the addresses in the actual instructions.

| Input mode | Table address | Bytes | SHA-256 |
| --- | --- | ---: | --- |
| 0 | `0x101b48` | 721380 | `d72a7ec389559c420255ade2be180df7cf9b1ee16b81fe97e908ef74cb495ecb` |
| 1 | `0x016da8` | 961952 | `aa3999b17e0bc0cab64c2c809c363d22abab63a1993dde06f618a471f24cee7e` |

Run `python3 arm64-handwriting/reference/extract_tables.py apks/Phone_VODSK_V2.36_20260402.apk /tmp/inandon-tables` from the project root. The script verifies both the ELF and the selected table bytes.

## Behavioral reference

[ScHw.java](ScHw.java) calls all five original JNI methods on Android. [stock.tsv](stock.tsv) records 24 cases covering empty input, a horizontal line, a cross and two strokes shaped like 人. Each runs in both modes requesting 1, 5 and 10 candidates. UTF-16 code units are written in order as four hexadecimal digits each. The labels `empty` and `null` distinguish an empty Java string from a null reference. Two fresh ARM32 VM runs produced identical results. A request for one candidate returned an empty string for all four inputs in both modes.

Compile the harness with `javac --release 8`, convert its class to a DEX jar with `d8 --min-api 24`, and push that jar and the stock ARM32 library to the dedicated ARM32 guest. The command below starts a fresh VM so global engine state begins at the same point each time.

```sh
adb -s emulator-5586 shell dalvikvm -cp /data/local/tmp/inandon-handwriting-ref.jar sc.common.lib.ScHw /data/local/tmp/inandon-original-ScHw.so
```

The input wrapper allocates 4,096 16-bit values. Each movement appends the low 16 bits of x and y while the current index is less than 4,093. Pen-up uses the same bound and appends `ffff 0000`. Reset sets the index to zero. Recognition works on a copy terminated with `ffff ffff`. These observations and the exact tables provide a starting point for porting the scoring code. The ARM64 stub still returns an empty string.
