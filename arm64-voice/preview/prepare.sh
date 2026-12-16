#!/usr/bin/env bash
# Prepare a separate build directory on Linux, with no change to the release APK.
set -eu
src=$(cd "$(dirname "$0")" && pwd)
: "${ANDROID_NDK_HOME:?Set ANDROID_NDK_HOME to the NDK r27c directory}"
mkdir -p "$1"
cd "$1"
fetch() {
    if [[ ! -f "$1" ]]; then
        curl --proto '=https' --proto-redir '=https' -fLsS --retry 2 "$2" -o "$1.part"
        mv "$1.part" "$1"
    fi
    echo "$3  $1" | sha256sum --check
}
fetch whisper.tar.gz https://codeload.github.com/ggml-org/whisper.cpp/tar.gz/refs/tags/v1.7.6 \
  166140e9a6d8a36f787a2bd77f8f44dd64874f12dd8359ff7c1f4f9acb86202e
fetch ggml-tiny-q5_1.bin https://huggingface.co/ggerganov/whisper.cpp/resolve/main/ggml-tiny-q5_1.bin \
  818710568da3ca15689e31a743197b520007872ff9576237bda97bd1b469c3d7
fetch whisper-model-license.txt https://raw.githubusercontent.com/openai/whisper/main/LICENSE \
  b5d65a59060e68c4ff940e1eddfa6f94b2d68fdf58ed7f4dd57721c997e35e9d
tar -xzf whisper.tar.gz
espeak-ng -v en-us -s 138 -w test.wav "Next song"
python3 - <<'PY'
from pathlib import Path
import audioop
import wave
with wave.open('test.wav') as wav:
    assert wav.getnchannels() == 1 and wav.getsampwidth() == 2
    pcm, _ = audioop.ratecv(wav.readframes(wav.getnframes()), 2, 1, wav.getframerate(), 16000, None)
    Path('test.pcm').write_bytes(pcm)
PY
cmake -S "$src" -B build -G Ninja \
  -DCMAKE_TOOLCHAIN_FILE="$ANDROID_NDK_HOME/build/cmake/android.toolchain.cmake" \
  -DANDROID_ABI=arm64-v8a -DANDROID_PLATFORM=android-24 -DANDROID_STL=c++_static \
  -DWHISPER_SRC="$PWD/whisper.cpp-1.7.6" -DCMAKE_BUILD_TYPE=Release \
  -DBUILD_SHARED_LIBS=OFF -DGGML_OPENMP=OFF -DGGML_NATIVE=OFF -DGGML_CPU_ARM_ARCH=armv8-a \
  -DWHISPER_BUILD_EXAMPLES=OFF -DWHISPER_BUILD_TESTS=OFF -DWHISPER_BUILD_SERVER=OFF
cmake --build build --target inandon_voice -j3
