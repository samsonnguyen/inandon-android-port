#!/usr/bin/env bash
# build.sh SDK RESOURCE_DIR KEYSTORE OUTPUT_DIR
set -eu
src=$(cd "$(dirname "$0")" && pwd)
sdk=$1
res=$2
key=$3
out=$4
api="$sdk/platforms/android-30/android.jar"
mkdir -p "$out"/{classes,stubs,dex,api}
apk=$(bash "$src/../base-apk.sh" "$out")
tools="$src/../../tools"
for input in "$src/bridge.py" "$src/song_loading.py" "$tools/activity_restore.py" "$tools/singer_photos.py" "$tools"/singer_photos/lru/*.smali \
             "$tools/panels.py" "$tools/panels/PanelLayout.smali" "$apk"; do
    if [[ ! -s "$out/classes.dex" || "$input" -nt "$out/classes.dex" ]]; then
        python3 "$src/bridge.py" patch "$apk" "$out"
        break
    fi
done
javac --release 8 -cp "$api" -d "$out/api" $(find "$out/stubs" -name '*.java')
javac --release 8 -encoding UTF-8 -cp "$api:$out/api" -d "$out/classes" "$src"/src/*.java
jar cf "$out/voice.jar" -C "$out/classes" .
jar cf "$out/api.jar" -C "$out/api" .
java -cp "$sdk"/bootstrap/cmdline-tools/lib/external/com/android/tools/r8/*/*.jar \
  com.android.tools.r8.D8 --min-api 24 --lib "$api" --classpath "$out/api.jar" --output "$out/dex" "$out/voice.jar"
"$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip" \
  -o "$out/libinandon_voice.so" "$res/build/libinandon_voice.so"
python3 "$src/bridge.py" package "$apk" "$out" "$res"
zipalign -f 4 "$out/unsigned.apk" "$out/voice-preview.apk"
apksigner sign --ks "$key" --ks-pass env:INANDON_KS_PASS "$out/voice-preview.apk"
apksigner verify "$out/voice-preview.apk"
sha256sum "$out/voice-preview.apk"
