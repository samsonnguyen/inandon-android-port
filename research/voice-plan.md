# Voice search and controls for ARM64

**Proposal for the next prototype.** Offer on-device recognition and an optional server chosen by the user. Both produce plain text. The app decides what to search for or which control to use. No iFLYTEK account, vendor speech libraries or player voice support should be required.

## What leaves the tablet

| Setting | Destination of microphone audio | What reaches the karaoke player |
| --- | --- | --- |
| Off (initial setting) | No recording | Nothing from voice |
| On device | Stays in memory on the tablet | Search fields or a playback command |
| My server | One clip per completed press goes to the configured HTTPS endpoint | The same search fields or playback command |

On-device recognition should work without internet after model installation. Catalog searches and controls still need the player's local network. A self-hosted server can work without internet if it already has its models and runs inference locally. Its operator controls storage and any onward transmission. A user-specified URL alone cannot guarantee privacy.

## User experience

1. Open **Service → Voice settings** or double-tap the microphone to change modes, models and recognition language independently of the Chinese or English app interface. Show where audio goes before recording.
2. Hold to speak. Show recording status and the selected destination. Release to transcribe. Sliding away, losing focus or leaving the screen cancels. Stop at eight seconds and offer **Use clip** or **Discard**. Never listen in the background.
3. Show the transcript and interpreted action. Run read-only searches immediately. Show artist and title matches with an explicit **Add** button. Preview playback actions with a confirmation tap in the first build. Never enqueue the first match implicitly.
4. Offer **Edit text** and **Try again** for mistakes. Keep typed and handwriting search available. Never switch providers automatically, even after a timeout.

## Search and controls

The [stock 2.32 experiment](player-api.md#live-recognition-with-stock-232) showed that the player receives even misheard text. The [2.36 button](player-api.md#what-a-spoken-request-can-do) forwards a transcript. For the new feature, use a small local parser and the same catalog and playback methods as the touch UI. This also supports players without the speech capability bit. Do not send a second `client:voice` message.

| Example speech | Proposed behavior |
| --- | --- |
| “Find singer Jay Chou” / “找歌星周杰伦” | Search singer names with `singer_query`. |
| “Songs by 周杰伦” / “周杰伦的歌” | Filter `song_query` by singer. |
| “Find 晴天” / “找歌晴天” | Filter songs by title. |
| “Play 晴天 by 周杰伦” / “点周杰伦的晴天” | Search with both fields. Let the user pick a recording. |
| “Next song” / “下一首” / “切歌” | Preview skip, then send one `next` on confirmation. |
| “Volume up” / “大声” or “volume down” / “小声” | Offer a single volume step in the requested direction. |
| “Pause”, “resume”, “mute”, “unmute”, “original vocals”, “accompaniment” | Compare the desired state to current player state before using a toggle. If state is unknown, show manual controls. |

Match complete control phrases only. Prioritize explicit searches so “play Next Song by …” cannot skip a track. Normalize punctuation for matching and preserve the original spelling for display. A bare name should offer **Songs** and **Singers**. Use the player's catalog for matching. Do not assume it has transliterations or English aliases. Reject control characters and protocol delimiters in query fields. Build requests through the existing [catalog](player-api.md#catalog) and [playback](player-api.md#queue-and-playback-controls) code. Queue only an ID from a current player result.

## Recognition providers

Capture mono 16 kHz signed 16-bit PCM once per press with `AudioRecord`. Eight seconds needs 256,000 bytes before framing. Hold it in memory, run recognition off the UI thread and release buffers promptly. Associate each request with the current press, player connection and settings. Ignore canceled, late or duplicate results. A transcription provider has no access to player commands.

### On device

Benchmark [whisper.cpp](https://github.com/ggml-org/whisper.cpp) with a quantized multilingual Tiny model on the Android 11 Lenovo before choosing a default. Compare Base if names are unreliable and memory permits. Use a separate ARM64 JNI library. Offer a versioned model download or offline file import with size, license and SHA-256 verification against a pinned manifest. Include model removal. Keep model weights out of the base APK. Android's [on-device recognizer](https://developer.android.com/reference/android/speech/SpeechRecognizer#createOnDeviceSpeechRecognizer(android.content.Context)) requires API 31 and device support, so it cannot cover the Lenovo on Android 11.

### My server

Start with a small subset of the [OpenAI-compatible transcription API](https://developers.openai.com/api/reference/resources/audio/subresources/transcriptions/methods/create). No OpenAI account is required for self-hosting. Test against [Speaches](https://speaches.ai/usage/speech-to-text/) with a multilingual model. Other servers can implement the same contract.

- Configure the full endpoint, for example `https://voice.home.example/v1/audio/transcriptions`, a model ID, optional bearer token and language (Auto, Mandarin or English). Omit the language field for Auto.
- Send one multipart POST after release with `file` (PCM WAV), `model`, `response_format=json` and optional `language` (`zh` or `en`). Accept a 200 JSON response such as `{"text":"周杰伦的歌"}`. Read only a bounded, nonempty `text` string. Ignore server-supplied actions and URLs.
- Validate certificate and hostname using [Android trust settings](https://developer.android.com/privacy-and-security/security-config). Reject HTTP and redirects. Bind the token to the approved endpoint, protect it with Android Keystore and clear it when the destination changes. Never send pairing data, catalog contents or player identifiers.
- Provide **Test server** using a bundled synthetic clip. Display the transcript and latency without controlling the player. Show distinct errors for connectivity, certificates, authorization, unavailable models and malformed responses. No automatic upload retries. Keep audio, transcripts and tokens out of app logs.

## Delivery and acceptance

1. **Text-only prototype.** Feed typed phrases through the parser and a simulated player. Verify exact search fields and no unintended queue operations. Test silence, ambiguous names, titles that resemble commands, duplicate results and stale connections.
2. **Server prototype.** Add push-to-talk and test against a mock endpoint, then a real self-hosted model. Check canceled presses send nothing, malformed responses do nothing and server failures never trigger cloud fallback.
3. **Offline prototype.** Run identical Mandarin and English clips on the Lenovo and Android 17 emulator. Compare correct actions, singer and title matches, cold start, peak memory and median and 95th-percentile time from release to results. Include background music. Verify local mode with internet blocked and inspect traffic for audio uploads. Start with a two-second warm-response target on the tablet and publish measurements before choosing a model.
4. **Port integration.** Keep [the vendor SDK probe](../arm64-voice/README.md) separate. Add a small bridge in [the button patch](../tools/voice_scanner_text.py) before vendor initialization. Preserve permission checks and require a connected player for player actions. Package the new code and JNI library through [the existing builder](../tools/build_arm64.py). Extend DEX verification, package tests and microphone instrumentation. Test an upgrade from .4 with settings preserved, then verify actual search results and confirmed commands on the physical player before release.
