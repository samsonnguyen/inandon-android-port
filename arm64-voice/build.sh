#!/bin/bash
# Usage: bash build.sh sdk-root android-libc.so libmsc.so signing.p12 output-directory
# INANDON_KS_PASS is read by apksigner. Output is an isolated, offline lab APK.
set -euo pipefail
src="$(cd "$(dirname "$0")" && pwd)"
repo="$(dirname "$src")"
api="$1/platforms/android-30/android.jar"
libc="$2"
msc="$3"
key="$4"
out="$5"
mkdir -p "$out"/{classes,dex,lib/arm64-v8a}
test "$(sha256sum "$msc" | cut -d' ' -f1)" = 48c63d04b2250d54fad75adc96fb993b87ac03e97fc6610f5fcd9612364804a0
cp "$msc" "$out/lib/arm64-v8a/libmsc.so"
clang --target=aarch64-linux-android24 -ffreestanding -fPIC -fvisibility=hidden \
    -fno-stack-protector -Wall -Wextra -Werror -O2 -I "$repo/tools/include" \
    -c "$src/sclib.c" -o "$out/sclib.o"
ld.lld -shared -soname libsclib.so -z max-page-size=16384 -z relro -z now --no-undefined \
    "$out/sclib.o" "$libc" -o "$out/lib/arm64-v8a/libsclib.so"
if [[ ! -f "$out/classes2.dex" || "$src/fixture.py" -nt "$out/classes2.dex" || "$repo/apks/InAndOn-2.36-arm64-test.apk" -nt "$out/classes2.dex" ]]; then
    python3 "$src/fixture.py" "$repo/apks/InAndOn-2.36-arm64-test.apk" "$out"
fi
javac --release 8 -encoding UTF-8 -cp "$api" -d "$out/classes" "$src"/*.java
jar cf "$out/probe.jar" -C "$out/classes" .
java -cp "$1"/bootstrap/cmdline-tools/lib/external/com/android/tools/r8/*/*.jar \
    com.android.tools.r8.D8 --min-api 24 --lib "$api" --output "$out/dex" "$out/probe.jar"
cp "$out/dex/classes.dex" "$out/classes.dex"
aapt package -f -M "$src/AndroidManifest.xml" -I "$api" -F "$out/probe.apk"
(cd "$out" && aapt add probe.apk classes.dex classes2.dex lib/arm64-v8a/*.so)
zipalign -f 4 "$out/probe.apk" "$out/voice.apk"
apksigner sign --ks "$key" --ks-pass env:INANDON_KS_PASS "$out/voice.apk"
apksigner verify "$out/voice.apk"
