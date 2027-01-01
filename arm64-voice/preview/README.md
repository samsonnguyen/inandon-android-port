# ARM64 voice and display settings

These features ship in v2.36-arm64.5. The [vendor SDK experiment](../README.md) is separate. The signed release updates earlier versions of the ARM64 port in place.

## Exit the app

In v2.36-arm64.6, open **Service → Exit** (服务 → 退出). The last tile after **Display settings** closes Music Sing and removes it from Android's recent apps. Your saved preferences stay in place. If you use an HTTPS speech server with a session token, enter the token again when you reopen the app.

## Display and standby

Open **Service → Display settings** (服务 → 显示设置). Choose 30 seconds, 1 minute (default), 2 minutes, 5 minutes or **Off** to use Android's own timeout. Tap **Save**. The setting is local to this app.

While the main player window has focus, standby keeps the display awake and covers it with a black screen at low brightness after inactivity. The first tap dismisses the cover without activating the control underneath. The next tap works normally. Leaving the app or opening a separate dialog or popup releases the keep-awake request. The timer starts again when the player regains focus.

Standby uses more power than locking the device. It does not unlock Android, wake the device after pressing the power button or change global brightness and sleep settings.

## Try voice

1. Open **Service → Voice settings** or double-tap the red microphone. Voice starts off. Select **On device · Whisper Tiny** or **My HTTPS server**. Choose English for the included English test, Mandarin for Chinese, or Auto. This setting is independent of the app display language.
2. **Save & test with sample audio** transcribes the bundled synthetic English phrase “Next song” and shows elapsed time. It sends no player command. In server mode the sample goes to the configured endpoint. Testing works without pairing.
3. Connect to a karaoke player for actual searches or controls. Hold the main mic for more than a quarter second and speak. Release to transcribe. Slide outside the mic to cancel. At eight seconds, explicitly choose whether to use the clip. Android may request microphone permission on first use. Hold again after granting it.
4. For text input, double-tap the main mic and choose **Type instead**. Try “Find singer Jay Chou”, “Songs by Jay Chou”, “Play Sunny Day by Jay Chou”, “找歌晴天”, “周杰伦的歌” or “点周杰伦的晴天”. Bare names offer Songs or Singers. Selecting a singer lists songs. Select a recording and confirm **Add** to append it.
5. Try “next song”, “下一首”, “replay”, “volume up”, “pause”, “resume”, “mute”, “unmute”, “original vocals” or “accompaniment”. Playback changes require confirmation. When toggle state is unknown, use the manual controls. Singer and song queries currently target the ordinary player protocol. Use manual search on QM firmware.

## Audio and network behavior

The preview bypasses iFLYTEK. On-device mode uses the bundled multilingual Whisper Tiny Q5_1 model through whisper.cpp. The preview includes the 32,152,673-byte model to avoid a separate download during testing. The first transcription extracts a verified copy into private app storage. Model weights stay on disk after switching modes. The native context is released after 60 seconds of inactivity. Canceling after inference begins discards the result but local computation may continue.

In server mode the user chooses where audio goes. Use a full HTTPS endpoint such as `https://voice.example.org/v1/audio/transcriptions` and the exact ID of a model already installed on that server. [Speaches setup and model listing](https://speaches.ai/usage/speech-to-text/) describes a compatible API. The endpoint must have a certificate trusted by the tablet for that hostname. A local HTTPS reverse proxy can terminate TLS for an inference service. HTTP, redirects, credentials embedded in URLs, query strings and fragments are rejected.

The app sends a multipart POST with `file` (16 kHz mono PCM16 WAV), `model`, `response_format=json` and optional `language` (`en` or `zh`). Auto omits the language field. The optional bearer token stays in process memory and must be entered again after process exit. Changing the URL clears the token field. The server should return status 200 and JSON such as `{"text":"下一首。"}`. Only the text field is used. There is no automatic fallback to a cloud service. Canceling after transmission starts cannot recall bytes already sent. The server operator controls retention.

Both modes use the same local parser and existing [player methods](../../research/player-api.md#catalog). Search terms and playback commands go to the paired player. Other app features can still use the network. The preview does not make the entire app offline.

## Build locally

Use a fresh, absolute working directory on Linux or WSL with JDK 21, Python 3.12, CMake, Ninja, NDK r27c, curl, eSpeak NG, baksmali/smali 2.5.2, zipalign and apksigner. The SDK layout is the same as the vendor probe, including `platforms/android-30/android.jar` and the R8 JAR under `bootstrap/cmdline-tools/lib/external/com/android/tools/r8/`. Supply your own keystore and set `INANDON_KS_PASS` in the environment. The script expects a single signing identity. Run from the project root.

```sh
work=$(mktemp -d)
export ANDROID_NDK_HOME=/path/to/android-ndk-r27c
bash arm64-voice/preview/prepare.sh "$work"
bash arm64-voice/preview/build.sh "$sdk" "$work" "$keystore" "$work/out"
```

The output is `$work/out/voice-preview.apk`. The builder extracts the base APK from Git tag `v2.36-arm64.4` and checks its SHA-256 before patching. For a shallow checkout, fetch that tag or set `INANDON_BASE_APK` to the absolute path of the [original .4 APK](https://github.com/samsonnguyen/inandon-android-port/releases/download/v2.36-arm64.4/InAndOn-arm64.apk). The new Java implementation lives in a second DEX. Vendor declarations generated for javac stay out of the APK. Use a fresh output directory when changing classes.

## Tests

The host suite uses the Android JSON JAR (Debian/Ubuntu package `libandroid-json-java`), OpenSSL and keytool. It creates a temporary localhost certificate and a test-only Java trust store. No system trust settings change. Supply a host build of whisper-cli, the model and PCM sample to run the additional live inference check.

```sh
python3 arm64-voice/preview/test/server.py /usr/share/java/com.android.json.jar
python3 arm64-voice/preview/test/server.py /usr/share/java/com.android.json.jar \
  "$cli" "$work/ggml-tiny-q5_1.bin" "$work/test.pcm"
```

For the player fixture, install the Node package `ws` in an isolated directory and run `node arm64-voice/preview/test/player.cjs` with that directory's `node_modules` on `NODE_PATH`. Reverse TCP ports 8765 and 1100 through adb on a dedicated emulator and enter manual code `7F000001`. The fixture logs test search fields and actions. Use synthetic data only.

### Preview observations

- 52 host checks passed with real local Whisper inference over the HTTPS test adapter. The app client received “next song.” The Android server settings screen has not been tested against a deployed server.
- On an Android 17 x86_64 emulator with ARM64 translation, the built-in English sample transcribed as “next song.” in 25.4 seconds on the first run. This is not a tablet benchmark. Virtual microphone injection was unreliable, giving silence or “(sad music)” instead of the test phrase. Neither resulted in playback.
- With the player speech bit off, typed singer lookup sent `singer_query`. Selecting that singer sent `song_query` with the singer filter. Confirming the selection sent `select_add:00008507:0`. Confirming a typed skip sent one `next`. Sliding off the button canceled the press.
- Physical microphone capture, Mandarin transcription quality, tablet performance, player firmware behavior and network isolation still need device tests. The [design plan](../../research/voice-plan.md) covers future changes including optional model installation.
