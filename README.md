# InAndOn Music Sing for ARM64 Android

An unofficial ARM64 port of Music Sing (音乐唱) 2.36, the Android remote for InAndOn karaoke players. Use a phone or tablet to browse songs and singers, search by Chinese handwriting, manage the queue, and control playback. The app sends search and playback commands to the player over your local network.

**[Download the latest ARM64 APK](https://github.com/samsonnguyen/inandon-android-port/releases/latest/download/InAndOn-arm64.apk)** · [Release notes and SHA-256 checksum](https://github.com/samsonnguyen/inandon-android-port/releases/latest)

![Music Sing landing page with tiles for singers, songs, rankings, and new releases above the playback controls](research/arm64-home.png)

## Install and connect

1. On an ARM64 Android device, open the downloaded `InAndOn-arm64.apk` and follow the Android installer prompts.
2. Connect the phone or tablet to the same local network as the InAndOn player. Open **Music Sing** and tap **扫一扫** (Scan) in the lower-right corner.
3. Scan the pairing QR shown by your player, or use **手动输入连接码** (enter connection code). Tap **连接** (Connect) for manual entry. When the app shows **已连接** (Connected), tap **歌名** for songs or **歌星** for singers. [Pairing screen and tested manual code format](research/paired-arm-baseline.md#paired-catalog-test)

**If Android reports a package conflict**, the vendor app and this port both use `com.ktv.phone.vod` with different signing certificates. Android requires matching signatures for an in-place update. A device with no existing installation can install the port directly. [Android signing documentation](https://developer.android.com/studio/publish/app-signing#considerations)

## Voice and display settings

Open **Service → Voice settings** (服务 → 语音设置) or double-tap the red microphone. Voice starts off. Choose **On device · Whisper Tiny** to keep microphone audio on your device, or **My HTTPS server** to send recordings to a transcription endpoint you configure. Hold the mic to speak and release to search for songs or singers. Playback changes require confirmation. [Voice setup, commands and privacy](arm64-voice/preview/README.md)

**Service → Display settings** controls standby. The main player screen goes black after one minute of inactivity. The first tap restores it without pressing the control underneath. This keeps the screen powered and uses more battery than sleep. Select **Off** for Android’s normal screen timeout.

## Tested compatibility

| Setup | What was verified |
| --- | --- |
| Lenovo TB-8505F tablet, Android 11 | The release APK installed, launched, and used its ARM64 library. The owner reported it working. |
| Android 17 (API 37) emulator with ARM64 translation and a physical InAndOn player | Pairing, catalog browsing, adding and prioritizing songs, skipping, and toggling pause, mute, and vocals. Volume commands were captured. |
| Android 17 emulator with a local test server | The corrected queue displayed pending songs and history. Selecting a handwritten candidate sent the expected song-title search. |

The port preserves the original Simplified and Traditional Chinese handwriting tables. Its candidate lists matched the stock recognizer in all 224 comparisons, including ranking. Physical Android 17 handset compatibility and audible volume changes remain unverified. [Handwriting results](arm64-handwriting/reference/README.md) · [Playback test details](research/player-api.md#queue-and-playback-controls)

## Development and device reports

- **Build or verify the APK** with the packaging instructions, regression tests, and release workflow. [Build guide](research/arm64-test-build.md)
- **Explore the player protocol** with recorded request and response examples for catalog searches, queue edits, and playback. [Player API](research/player-api.md) · [Command index](research/protocol-commands.tsv)
- **Trace the port** from the original ARM32 startup wrapper to the recovered application and native ARM64 handwriting engine. [Startup research](research/startup.md) · [Recognition implementation](arm64-handwriting/port/)
- **Report a result** with the Android device model, Android version, release tag, player model if known, and the action you tried. Omit pairing codes and private device URLs from screenshots or logs. [GitHub Issues](https://github.com/samsonnguyen/inandon-android-port/issues)
