# Pairing the original ARM32 app on Android 7.1.1

Version 2.36 paired with a physical InAndOn and displayed its singer catalog. This baseline records how the original app initializes song input and displays a singer list from the player. [Connected screen](emulator-connected.png) · [Startup samples](arm-sampled.trace) · [Paired catalog samples](paired-browse.trace)

## What the installed DEX contains

The paired app mapped `files/prodexdir/00O000ll111l_0.dex`. The file was 6,608,168 bytes and declared 4,551 classes, including `MyApplication` and `MainActivity`. All **33,327 distinct code items** had entirely zero-filled instruction arrays. For example, `MainActivity.onCreate` declared 527 16-bit code units and `MyApplication.onCreate` declared 56. Every byte in both arrays was zero.

The corresponding file under `prodexdir/odexdir` contained a DEX at offset 5,396 with the identical SHA-256, `e5ac5b52fb693953f01fca76f0843aeef8adc977189e5ce5b6077c1d47c334d8`. Either copy supplies class and JNI metadata. Packaging either copy as the application DEX would leave the method implementations missing. Later runtime recovery supplied the method bodies used by the ARM64 port. [Recovery results](arm64-test-build.md#application-recovery) The SDK method trace records method names and call stacks only.

Reproduce the count with `python3 tools/inspect_runtime_dex.py <standalone-dex>` using a copy of the generated file. The original package DEX and runtime DEX are different artifacts. [Package census](startup.md) · [Startup trace and emulator setup](emulator-startup.md)

## Native dependencies

One process-map snapshot taken while paired contained the 32-bit startup shell and `libScHw.so`. The third packaged library, `libshella-4.6.2.2.so`, had no named mapping in that snapshot. A single snapshot cannot rule out temporary use earlier in startup.

At 21.778 s in the startup trace, `FragSong.onCreateView` led through `IMEBase.initView`, `WordpadView.hw_init` and `ScHw.hwInit`. The app needs the handwriting library to load and its initializer to return even when the user only browses songs. The runtime DEX declares the following five static native methods on `sc.common.lib.ScHw`.

| Method | JNI descriptor |
| --- | --- |
| hwInit | `(I)V` |
| hwTouchMove | `(II)V` |
| hwTouchUp | `()V` |
| hwResetTouch | `()V` |
| hwRecognize | `(I)Ljava/lang/String;` |

The paired session used the original ARM32 library. The ARM64 release implements these same methods and reproduces the recorded candidate rankings in both handwriting modes. [Handwriting verification](../arm64-handwriting/reference/README.md)

## Paired catalog test

Entering the machine's IPv4 address as eight lowercase hexadecimal digits in the app's manual connection field changed the status to **已连接** (connected). For example, the documentation address `192.0.2.10` encodes as `c000020a`. Use the address of your own player. The emulator process held TCP connections to the machine on ports **1100** and **8765**. The capture did not attribute an individual socket to a specific port function. The [pairing guide](https://aimg8.dlssyht.cn/u/2036629/ueditor/file/1019/2036629/1686653601701248.pdf#page=8) illustrates the code format.

Opening **歌星** (singers) produced these sampled stacks and populated the visible singer tiles. Playback and queue operations were outside this test.

| Time in paired trace | Sampled behavior |
| ---: | --- |
| 8.198 s | `SingerPageAdapterClock.querySingerData` → `KsingerDao.getAllKsinger` → `KsingerDao.addAllKsinger` → `WebSend.querySinger` |
| 8.310 s | `WebManager.handlerMsg` → `WebSend.handlerMsg` → `CommandUtil.strToSinger` |

The paired trace covers the working client path from a catalog query to its response parser. The ARM64 tests later recorded the matching request and response frames. [Catalog protocol](player-api.md#catalog)
