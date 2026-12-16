# InAndOn 2.36 player API

This reference describes the local connection between Music Sing 2.36 on an Android 17 emulator and one physical InAndOn player. The [command index](protocol-commands.tsv) has one row per direction and verb. Of 146 entries, 41 appeared in the app log and 39 of those were also decoded from packets. Two cloud notifications preceded the packet capture. The remaining entries come from the recovered application code. Firmware support for those entries is open. External services, including the destination advertised by `phone_url`, were outside the player-filtered capture.

## Connection and framing

| Connection | Evidence and purpose |
| --- | --- |
| `ws://<player>:8765/ws` | The phone sent HTTP `GET /ws`, received `101 Switching Protocols`, then exchanged WebSocket text frames for session setup, catalog queries, queue updates and playback controls. |
| `ws://<player>:1100/ws` | The same upgrade succeeded. No application text payload was decoded on this port during these actions. In the code, `WebManager2` connects to the remote-control URL, sends keyboard-style commands and recognizes `server:remote`. A keypress/reply exchange on this socket remains unverified. |

The envelope is `client:<verb>[:<arg>...]` or `server:<verb>[:<arg>...]`. A colon delimits outer arguments and often separates successive result rows. A vertical bar separates fields inside a row. Preserve leading zeros in catalog IDs, Unicode titles, and empty fields including the final one. An empty current-song field is valid during a transition. The app's Java split drops trailing empty strings, so a compatible reader should accept both absent and empty optional tails.

In `CommandUtil`, the generic outbound outer-field builder strips colons from individual arguments. The nested builder encodes a literal vertical bar as U+001F and its reader decodes it after splitting. Individual schemas can add escaping. For example, YouTube metadata encodes a literal colon as U+001E. QM catalog code can join filter groups with `&&`. The ordinary catalog traffic below used one filter group.

`WebManager.handlerMsg` gives the incoming message to `WebSend.handlerMsg` first. The latter matches a pending callback by verb. `WebRecv.handlerMsg` processes unsolicited messages such as `select_change`. No request ID appeared in these ordinary queries. A single tap can produce multiple asynchronous updates, and a reconnect can republish state. For toggles, use the reported state when updating the control.

## Session and background messages

| Exchange | Observed shape and interpretation |
| --- | --- |
| Hello and keepalive | `client:0_<connection-key>` at sync and `client:99\|<connection-key>` about every 10 seconds during steady state. Connection keys are omitted here. |
| Initialization | The app issued `sync_data`, `get_config`, `get_logo`, `setting_info`, `device_qm`, `collect_get_allsong_qm`, `cloud_list`, `record_list` and `usbsong_get` without arguments. Independent requests can arrive in different orders. |
| `get_config` | Response contained two pipe-delimited groups (20 and 18 fields in this capture). The client parser also accepts an optional third outer argument. |
| `setting_info` | Captured layout was `server:setting_info:<play>:<sound>:<vocal>:<private QR data>:<number>:<capabilities>`. The ordinary firmware branch reads the last field here as a bitmask. Declared bits are 1 shutdown, 2 remote control, 4 speech, 16 Taiwan spelling, and 32 microphone control. Other layouts exist. The stock parser reads optional indexes 7 and 8 with off-by-one length checks. One short response produced a caught bounds error during testing. |
| `phone_url` | Unsolicited `server:phone_url:0:<private URL>`. The capture establishes advertisement only. |
| Cloud list and progress | `server:cloud_list:` or repeated rows of `songId\|title\|singer\|playFlag[\|language]`. The app also logged `server:cloud_progress` with positional fields and `server:cloud_change` without arguments. The receive handler forwards fields three and four of the full frame (zero-based) to its progress event. |
| Recordings and USB | Empty `server:record_list:` and `server:usbsong_get:` were observed. The static recording parser expects nonempty rows of `instanceId\|songId\|title\|singer`. |
| Requests with no matched reply in this run | The client sent `get_logo`, `device_qm`, `collect_get_allsong_qm` and `sync_data`. No same-verb response appeared in the observed traffic. Startup also yielded separate state pushes. |

## Catalog

`song_count` and `song_query` carry one nested filter. The ordinary 19 fields in order are offset, limit, song ID, spelling, character count (`zs`), title, singer, type, language, new-song filter, cloud filter, dance type, score filter, HD filter, sort type, three rank flags, and Taiwan spelling. The `isKjb` branch inserts an additional time filter. Singer requests use ten fields in order: offset, limit, singer ID, name, type, nationality, pinyin, character count, cloud filter and Taiwan spelling.

```text
client:song_count:0|8|||0|||||-1|-1|-1|-1|-1|1|0|0|0|
client:song_query:0|56|||0|||||-1|-1|-1|-1|-1|4|0|0|0|
client:singer_query:0|56|-1|||||0|-1|
```

Both song and singer count replies contain the total. Their query replies start with the total, followed by colon-separated result rows. Eight song entries appeared on the first screen. The app requested batches of 56, including a request starting at offset 8. The machine reported 680,025 songs and 58,984 singers during testing. These counts describe this player's catalog at the time.

| Row | Fields in wire order |
| --- | --- |
| Song result | `songId\|title\|singer\|language\|type\|cloud\|new\|danceType\|score[\|filename]` |
| Singer result | `singerId\|name\|type\|picture\|nationality\|cloud` |
| Selected song | `instanceId\|songId\|title\|singer\|language\|type[\|playFlag]` |

### Singer photos

On the tested player the singer list and the portraits come from two different places. The player returns the singer ID, name and picture filename in its local WebSocket `server:singer_query` response. On a cache miss the ordinary 2.36 client sends an HTTPS GET to the data host configured in the app. For singer `901897`, that host returned a 25,311-byte JPEG whose SHA-256 matched the file saved by the released app in an earlier player session. [Example vendor portrait](https://android.978clouds.com/picture/singer/901897.jpg)

```text
GET /picture/singer/901897.jpg
Host: android.978clouds.com
```

The filename-based grid can display one of 347 bundled portraits or a JPEG the app has already saved in its private `KTV_VOD/singer/` directory. Downloaded files survive process restarts. The emulator retained 24 JPEGs (about 1.2 MiB) from earlier sessions. The ordinary loader has no observed expiry, disk quota or user-facing portrait cache control. Android’s **Clear cache** targets a different directory. **Clear storage** removes the app’s portraits and settings. Firmware modes can use other sources. The QM grid loads the picture URL supplied in the catalog and the KJB grid has a signed-cloud-URL path.

The released `v2.36-arm64.1` downloader fetches one image at a time into private storage. A tile showing a placeholder can stay that way until the app binds the page again. Version `v2.36-arm64.2` binds each ordinary tile directly to Picasso, which coalesces identical in-flight requests and reassigns the target when the tile is reused. Its workers check the existing filename and ID-based caches, fetch missing portraits concurrently, and display each as soon as it is ready. Downloads are decoded and renamed into place in the portrait directory. The cache stores the original JPEG bytes.

The development builds cap the ordinary singer grid's downloaded portraits at **512 MiB** of image data. The first disk lookup indexes existing JPEG, PNG and WebP files in the private singer directory. The app trims excess entries in least-recently-used order and checks the byte total after each completed download. Reads and Picasso memory hits refresh modification times so the ordering survives restarts. Temporary downloads can use additional space. Bundled portraits, playback data, settings and other directories are outside this limit. The app allocates storage as it downloads photos.

| Android 17 emulator test with eight initially uncached portraits | v2.36-arm64.1 | v2.36-arm64.2 |
| --- | --- | --- |
| Local HTTP fixture, 350 ms delay per image | Eight downloads finished in 3.04 s, zero portraits visible until the grid rebound | First portrait in 0.71 s, all eight in 1.10 s, four concurrent requests observed |
| Live data host, eight singer IDs from the physical player | Eight downloads finished in 10.58 s, zero visible until rebind | First visible in 1.17 s, all eight in 1.65 s |

The live runs were separate samples. One earlier attempt timed out, so CDN availability and elapsed time can vary. The live checks compared each displayed bitmap with the corresponding portrait previously saved by the stock app. The fixture also verified all eight after reversing tile order during in-flight requests and after restarting the app with downloads disabled. [Android regression probe](../tools/singer_photos/test/PortraitProbe.java) · [HTTP test fixture](../tools/singer_photos/test/remote_fixture.py) · [Remote portrait handler](../tools/singer_photos/CatalogPortrait.java)

### Handwritten title search

The final ARM64 APK recognized pen strokes locally. In a session with a local WebSocket replay server, the app used its first candidate 丶 as a title filter for a count and a query. Tapping the displayed candidate 人 produced these frames. The pen coordinates did not appear in the captured requests.

```text
client:song_count:0|8|||0|*丶||||-1|-1|-1|-1|-1|1|0|0|0|
client:song_query:0|56|||0|*丶||||-1|-1|-1|-1|-1|3|0|0|0|
client:song_name:0|8|||0|*人||||-1|-1|-1|-1|-1|4|0|0|0|
client:song_count:0|8|||0|*人||||-1|-1|-1|-1|-1|1|0|0|0|
client:song_query:0|56|||0|*人||||-1|-1|-1|-1|-1|3|0|0|0|
```

The replay server supplied `server:song_name:人`, `server:song_count:1` and the fixed example row `server:song_query:1:00016487|大海|张雨生|1|65|0|0|0|0`. Actual catalog matches for handwritten filters remain unverified on the physical player, which refused the connection during this session.

## Queue and playback controls

| Action | Request and player response |
| --- | --- |
| Append or priority add | `client:select_add:<songId>:0` appends. Mode `1` inserted the new song at the head of the pending queue while the current song stayed the same. The player pushed `select_change`. |
| Read current state | `server:select_change:<pendingCount>:<playedCount>:<currentRow>:<pendingIds>`. Pending IDs are pipe-delimited catalog IDs. The instance ID in the current row identifies a queue entry and differs from its catalog ID. An idle example is `server:select_change:0:4::`. |
| List pending songs or history | `client:select_query:<offset>:<limit>:<kind>`. The popup requested `0:7:1` for pending songs and `0:7:3` for history. The response is `server:select_query:<selectedRow>:...`, with no total before the rows. The original physical-player session supplied pending and history records. The corrected popup displayed both in the emulator replay. Row actions used queue-entry IDs. |
| Skip | `client:next` was followed by a transitional empty current song, an incremented played count, and a new current song. One change reached the new current row in about 66 ms. |
| Pause and resume | Each press sent `client:pause`. The player reported `server:pause:0` for pause and `server:pause:1` for resume. It can also report `1` while idle. Use the current row for song identity. |
| Mute and unmute | Each press sent `client:mute`. Responses included `server:mute:0:0` and `server:mute:1:50`. The stock handler uses the first value as the sound-enabled flag. |
| Vocal mode | Each press sent `client:yc_bc`. The player reported both `server:yc_bc:0` and `server:yc_bc:1`, and the original/accompaniment control updated. |
| Volume | Both `client:vol_dn` and `client:vol_up` appeared on the wire. The capture had no same-verb response or measured loudness for either action. The trailing value on a mute response does not establish the effect of a volume press. |
| Replay | `client:replay` appeared on the wire and the player subsequently reported the same song. A restart at time zero requires playhead or audio evidence. |

These selected frames show the difference between the queue snapshot and a row query. The current song was 大海 and two other catalog IDs were pending.

```text
server:select_change:2:0:1073741824|00016487|大海|张雨生|1|65|2:00008507|34013649
client:next
server:select_change:2:1::00008507|34013649
server:select_change:1:1:1073741825|00008507|西海情歌-HD|刀郎|1|1|2:34013649
```

A queue row for 朋友别哭-HD contained the text `其他` in the type field. Treating the type or catalog ID as an integer would lose valid data. The stock selected-song parser accepts both.

### Queue rendering regression and fix

Start with a current song and at least one pending selection. Open 已点 (selected songs), then switch between pending and history. Compare the now-playing label with `select_change`, and compare the rows with the response to `select_query:0:7:1` or `select_query:0:7:3`. The label matched, while rows remained blank with populated replies. The static path is `PopupWindowSelect` → `SelectPageAdapter_SK` → `SelectedDao.getAllSelected` → `WebSend.selectQuery`. On the way back, `CommandUtil.strToSelect` constructs the list and the adapter posts `updateData` to the list view. At a horizontal scale of 0.625 the stock row adapter scaled Android’s `MATCH_PARENT` value (−1) to zero pixels. The hierarchy showed a 393-pixel-wide viewport containing a zero-width row container. The fix attaches that container with explicit match-parent dimensions and preserves negative layout modes when scaling row views.

During the repeat run, the player returned `1073741836|00008507|西海情歌-HD|刀郎|1|1|1` for the single pending row. At the same time the popup showed 大海 playing, a 1/1 page indicator and blank rows. [Queue popup screenshot](arm64-queue-popup.png)

The regression test used a local WebSocket server and recorded player rows on an 800 × 480 Android 17 emulator. The corrected APK displayed 刀郎 – 西海情歌-HD and 吕方 – 朋友别哭-HD, with IDs `00008507` and `00015952`. The history tab displayed Beyond – 海阔天空-HD with ID `00035962`. The physical player refused connections during this test. [Corrected queue screenshot](arm64-queue-fixed.png)

| Row action | Emulator-to-fixture traffic and visible result |
| --- | --- |
| Move second song first | `client:select_update_xh:1073741829`. After the test server updated the queue and answered the next query, 朋友别哭-HD became row one. |
| Delete first song | `client:select_delete:1073741829`. The remaining song moved to row one with its original catalog ID. |
| Delete last song | `client:select_delete:1073741836`. Both title and catalog ID cleared when the queue reply contained no rows. The current-song label continued to display 大海. |

### Unattended playback

In the first run, a `client:next` preceded each of the first two song changes. In the repeat run, 大海 was current and 西海情歌-HD was pending. The app sent no skip, pause or replay for 9 minutes 48 seconds. During that interval two new session handshakes each produced an empty current song and then restored the same 大海 queue entry. The history count reset on the first resync. A later queue read still returned 西海情歌-HD as pending. Automatic advance and uninterrupted audio playback remain unverified. Manual Skip then selected 西海情歌-HD in 66 ms. A final Skip left no current song and zero pending entries.

## Voice search

Static analysis of 2.36 shows that the speech callback passes recognized text to `WebSend.sendVoiceMessage("0", text)`. The player WebSocket message is `client:voice:0:<text>`. The formatter removes embedded colons from arguments. The meaning of the `0` field and the player's response remain unverified on hardware.

The stock 2.36 APK lacks the native libraries for voice startup. The earlier vendor downloads [2.2](https://android.978clouds.com/android-app/Phone_VODSK_V2.2.apk), [2.8](https://android.978clouds.com/android-app/Phone_VODSK_V2.8.apk), [2.8.1](https://android.978clouds.com/android-app/Phone_VODSK_V2.8.1.apk) and [2.23](https://android.978clouds.com/android-app/Phone_VODSK_V2.23.apk) all contain the same ARM64 iFLYTEK binary under `lib/armeabi/libmsc.so`. Its ELF header identifies AArch64 and its SHA-256 is `48c63d04b2250d54fad75adc96fb993b87ac03e97fc6610f5fcd9612364804a0`. Its exported JNI names match the 32-bit MSC library in [2.32](https://android.978clouds.com/android-app/Phone_VODSK_V2.32_20250214.apk). Runtime compatibility with 2.36 remains unverified. All five older downloads contain only 32-bit versions of `libsclib.so`, which the speech configuration uses at startup.

### Live recognition with stock 2.32

The vendor-signed 2.32 APK ran on a 32-bit ARM Android 7.1.1 emulator. Its installed APK matched the vendor download by SHA-256 (`ffa4367384857e48b49d115e49045f2547b128b5e20f7f3b866bd43e56389d75`). A test audio driver supplied generated speech to Android's built-in microphone input. The host microphone stayed off. The app used its original online recognition settings.

1. The app connected to a simulated player on WebSocket ports 8765 and 1100. The simulator answered `sync_data` and `setting_info` with `server:setting_info:1:1:0:<test code>:0:4:0`. The capability mask was 4.
2. Holding the microphone button started 16 kHz PCM recording. iFLYTEK reported `QISRSessionBegin` status 0. Releasing the button stopped recording and the app received a recognition response.
3. The simulated player received `client:voice:0:<text>` on port 8765. The app kept the final Chinese full stop and forwarded even incorrect transcripts. The recognizer's separate conversational answer was absent from the player message.

The first press after launch captured about 0.7 seconds and produced no player message. Six subsequent presses of about two seconds each produced these results with two alternating synthesized Mandarin samples.

| Spoken command | WebSocket messages |
| --- | --- |
| 下一首 (next song) | `client:voice:0:下一首。` three times |
| 切歌 (skip) | `client:voice:0:切歌。` once and `client:voice:0:天哥。` twice |

The simulator did not execute commands or send a voice acknowledgment. This test does not establish the behavior of physical players, tablet microphones or the ARM64 port.

### What a spoken request can do

In 2.36, `VoiceButtonView` uses `SpeechManager` and `SpeechServiceManager2`. The callback in `SpeechManager$2.notifySpeechFinish` reads the recognizer's `text` field and sends it to the player. It does not issue a separate `singer_query`, `song_query` or queue command. The player decides how to interpret the words.

A separate path through `SpeechServiceManager` contains a command parser. `Music.Parser` reads `artist` and `song` into `QUERY_SONG`. The `sendQuerySong` callback accepts title, singer, type, language and speech text. `SongRecognize` has routines for a singer, a title and both together. A singer request may therefore mean a list of that singer's songs. Opening a singer profile is unverified.

| Intended action | Mandarin examples to test on the player | Evidence |
| --- | --- | --- |
| Request a singer's songs | 周杰伦的歌 | Singer suffix in `User` |
| Request a title or a specific recording | 我要唱晴天 / 帮我点周杰伦的晴天 | Separate artist and title fields and the 的 separator |
| Navigate results | 上一页 / 下一页 / 选一 | `ParserM` selection phrases |
| Control playback | 暂停 / 播放 / 重唱 / 快进 / 快退 / 下一首 | `Ktv` playback phrases |
| Adjust sound | 大声 / 小声 / 静音 / 取消静音 | `Ktv` volume phrases |

These are candidates for a hardware test. Check the player screen and queue before and after each request to distinguish a search from immediate selection.

The [ARM64 voice plan](voice-plan.md) describes how on-device and self-hosted transcription could use the existing catalog and playback commands.

## Updating the reference

For each new path, record the UI action, request arguments, reply or unsolicited update, resulting player state, and which parts were observable. Keep packet captures, connection keys, QR values and returned device URLs local. Add redacted frame examples here when a field or behavior becomes established. The index includes all verb constants from the two command namespaces, explicit outgoing calls and reply comparisons recognized by the extractor, and verbs observed in the supplied logs and packet data. Dynamic and firmware-specific verbs may extend it.

Extract the current APK's `classes.dex`, decompile the five websocket classes `Command`, `WebSend`, `WebRecv`, `WebManager` and `WebManager2` with JADX, and use their containing directory below. Use a local capture filtered to the player. The PDML and logs contain private data. Supply all retained evidence files for cumulative results or merge new corroboration into the committed table.

```sh
tshark -r player.pcap -d tcp.port==8765,http -d tcp.port==1100,http \
  -Y websocket -T pdml > player.private.pdml
python3 tools/protocol_inventory.py /path/to/decompiled/websocket /tmp/commands.tsv \
  --log session.private.log --pdml player.private.pdml --ledger /tmp/session-frames.tsv
python3 tools/playback_timeline.py session.private.log > /tmp/playback-events.tsv
```

A dash in the index means the corresponding input did not establish that observation. The indexed port refers to decoded WebSocket text. The [session frame ledger](session-frames.tsv) preserves the order, direction and relative timestamp of each recognized app-log message. The [playback timeline](playback-events.tsv) adds catalog IDs, queue counts and control-state changes for the same session. Both omit private session arguments. [Emulator home screen](arm64-home.png)
