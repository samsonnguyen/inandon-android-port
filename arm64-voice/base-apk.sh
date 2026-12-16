#!/usr/bin/env bash
# Both the vendor probe and the Whisper build require the pre-Whisper DEX.
set -euo pipefail
apk=${INANDON_BASE_APK:-"$1/base-arm64.4.apk"}
if [[ -z "${INANDON_BASE_APK:-}" && ! -s "$apk" ]]; then
    git -C "$(dirname "$0")/.." show v2.36-arm64.4:apks/InAndOn-2.36-arm64-test.apk > "$apk.tmp"
    mv "$apk.tmp" "$apk"
fi
if [[ $(sha256sum "$apk" | cut -d' ' -f1) != 2f9c2991f049481031c3b3188650907a23a82ae78ae0ba525bcf7d55a0699f0f ]]; then
    echo "Expected the original v2.36-arm64.4 APK" >&2
    exit 1
fi
printf '%s\n' "$apk"
