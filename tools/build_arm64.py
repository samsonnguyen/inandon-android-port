"""Package the 2.36 resources, application DEX, and ARM64 handwriting engine."""
import argparse
import hashlib
import os
import re
import struct
import subprocess
import tempfile
import zlib
from pathlib import Path
from zipfile import ZIP_DEFLATED, ZipFile

from inspect_startup import ACTIVITY, APPLICATION, defined_classes, word
from inspect_runtime_dex import methods, uleb
from queue_layout import fix_queue_layout
from singer_photos import (CATALOG_PHOTO_DEX_SIGNATURE, PORTRAIT_DEX_SIGNATURE, QUEUE_DEX_SIGNATURE,
                           LRU_DEX_SIGNATURE, install_portrait_cache, patch_singer_photos)
from connection_toasts import ENGLISH_TOAST_DEX_SIGNATURE, fix_connection_toasts
from voice_scanner_text import (VOICE_GUARD_DEX_SIGNATURE, VOICE_SCANNER_DEX_SIGNATURE,
                                fix_voice_scanner_text, fix_voice_startup, patch_widgets)
from activity_restore import MAIN_ACTIVITY, RESTORE_DEX_SIGNATURE, patch_activity_restore
from panels import install_panels, PANEL_DEX_SIGNATURE


ROOT = Path(__file__).resolve().parents[1]
STOCK = ROOT / "apks/Phone_VODSK_V2.36_20260402.apk"
STOCK_SHA256 = "2cc923d1ecfde30a96dcf80038ddee10c265ef2e199e2f7657d62b1c05f71a5e"
# Signature from the stock runtime DEX header, covering bytes from offset 32.
STOCK_DEX_SIGNATURE = bytes.fromhex("35463fe8cabdf97dced3ab2489102efb7d9c8729")
SHELL_ASSETS = {
    "assets/t86", "assets/t86_64", "assets/tosversion",
    "assets/o0oooOO0ooOo.dat", "assets/0OO00l111l1l",
}


def application_manifest(manifest, complete):
    # This stock AXML uses a UTF-16 string pool. Keep all pool offsets and
    # resource IDs intact by replacing just the shorter application name.
    def entry(name):
        return struct.pack("<H", len(name)) + name.encode("utf-16le") + b"\0\0"

    replacements = [("MyWrapperProxyApplication", "MyApplication")]
    if not complete:
        replacements.append(("android.support.v4.app.CoreComponentFactory", "android.app.AppComponentFactory"))
    for original, replacement in replacements:
        old = entry(original)
        new = entry(replacement)
        if manifest.count(old) != 1:
            raise ValueError(f"unexpected stock manifest entry: {original}")
        manifest = manifest.replace(old, new.ljust(len(old), b"\0"))
    return manifest


def handwriting_panel(layout):
    # In the pinned include_search AXML, width is two 20-byte attributes
    # after android:id on both search_root and hw_ll. Their width must agree
    # before the stock skin scaler runs (scaling MATCH_PARENT can produce 0).
    def width_offset(view_id):
        typed_id = struct.pack("<HBBI", 8, 0, 1, view_id)
        if layout.count(typed_id) != 1:
            raise ValueError("unexpected search layout ID")
        return layout.index(typed_id) + 40

    parent = width_offset(0x7F07035D)
    pad = width_offset(0x7F0700F5)
    if (layout[parent-8:parent] != layout[pad-8:pad]
            or layout[parent:parent+8] != struct.pack("<HBBI", 8, 0, 5, 465 << 8)
            or layout[pad:pad+8] != struct.pack("<HBBI", 8, 0, 16, 0xffffffff)):
        raise ValueError("unexpected handwriting panel width")
    return layout[:pad] + layout[parent:parent+8] + layout[pad+8:]


def application_dex(path):
    dex = bytearray(path.read_bytes())
    if dex[:8] != b"dex\n037\0" or word(dex, 32) != len(dex):
        raise ValueError("expected a standalone 2.36 application DEX")
    verified = set()
    factory = "Landroid/support/v4/app/CoreComponentFactory;"
    entry_points = {ACTIVITY: b"onCreate\0", APPLICATION: b"onCreate\0", factory: b"<init>\0"}
    for index, name in enumerate(defined_classes(bytes(dex))):
        if name not in entry_points:
            continue
        offset = word(dex, word(dex, 100) + 32 * index + 24)
        for method, _, code in methods(dex, offset):
            name_index = word(dex, word(dex, 92) + 8 * method + 4)
            _, start = uleb(dex, word(dex, word(dex, 60) + 4 * name_index))
            if dex.startswith(entry_points[name], start) and code:
                size = 2 * word(dex, code + 12)
                if any(dex[code + 16:code + 16 + size]):
                    verified.add(name)
    if not {ACTIVITY, APPLICATION}.issubset(verified):
        raise ValueError("both startup classes need an executable onCreate body")
    dex[12:32] = hashlib.sha1(dex[32:]).digest()
    struct.pack_into("<I", dex, 8, zlib.adler32(dex[12:]))
    return dex, factory in verified


def build(dex_path, output, keystore):
    if hashlib.sha256(STOCK.read_bytes()).hexdigest() != STOCK_SHA256:
        raise ValueError("unexpected stock APK")
    if output.resolve() in {STOCK.resolve(), dex_path.resolve(), keystore.resolve()}:
        raise ValueError("output must be separate from the build inputs")
    dex, has_factory = application_dex(dex_path)
    if dex[12:32] == STOCK_DEX_SIGNATURE:
        dex = fix_queue_layout(dex)
    if dex[12:32] in (QUEUE_DEX_SIGNATURE, PORTRAIT_DEX_SIGNATURE):
        dex = patch_singer_photos(dex)
    if dex[12:32] == CATALOG_PHOTO_DEX_SIGNATURE:
        dex = fix_connection_toasts(dex)
    if dex[12:32] == ENGLISH_TOAST_DEX_SIGNATURE:
        dex = fix_voice_scanner_text(dex)
    if dex[12:32] == VOICE_SCANNER_DEX_SIGNATURE:
        dex = fix_voice_startup(dex)
    if dex[12:32] in (VOICE_GUARD_DEX_SIGNATURE, RESTORE_DEX_SIGNATURE):
        patches = [] if dex[12:32] == RESTORE_DEX_SIGNATURE else [(MAIN_ACTIVITY, patch_activity_restore)]
        dex = patch_widgets(dex, patches, patch_tree=install_portrait_cache)
        if dex[12:32] != LRU_DEX_SIGNATURE:
            raise ValueError("MainActivity and portrait cache patches produced an unexpected DEX")
    if dex[12:32] == LRU_DEX_SIGNATURE:
        dex = patch_widgets(dex, [], patch_tree=install_panels)
        if dex[12:32] != PANEL_DEX_SIGNATURE:
            raise ValueError("unexpected Service and Control layout DEX")
    recognizer = (ROOT / "arm64-handwriting/libScHw.so").read_bytes()
    if recognizer[:6] != b"\x7fELF\x02\x01" or struct.unpack_from("<H", recognizer, 18)[0] != 183:
        raise ValueError("expected an AArch64 ELF shared library")
    output.parent.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory(dir=output.parent) as directory:
        temp = Path(directory)
        raw = temp / "unsigned.apk"
        with ZipFile(STOCK) as source, ZipFile(raw, "w") as target:
            for item in source.infolist():
                name = item.filename
                if name == "classes.dex" or name.startswith("lib/") or name in SHELL_ASSETS:
                    continue
                if re.fullmatch(r"META-INF/(MANIFEST\.MF|[^/]+\.(SF|RSA|DSA|EC))", name, re.I):
                    continue
                data = source.read(item)
                if name == "AndroidManifest.xml":
                    data = application_manifest(data, has_factory)
                if name == "res/tA.xml":
                    data = handwriting_panel(data)
                target.writestr(item, data)
            target.writestr("classes.dex", dex, ZIP_DEFLATED)
            # The stock manifest requests extraction. Compression ensures the
            # dynamic linker uses an extracted ELF on both 4K and 16K devices.
            target.writestr("lib/arm64-v8a/libScHw.so", recognizer, ZIP_DEFLATED)
        aligned = temp / "aligned.apk"
        signed = temp / "signed.apk"
        subprocess.run(["zipalign", "4", raw, aligned], check=True)
        subprocess.run(["apksigner", "sign", "--ks", keystore, "--ks-pass",
                        "env:INANDON_KS_PASS", "--out", signed, aligned], check=True)
        subprocess.run(["apksigner", "verify", "--verbose", signed], check=True)
        os.replace(signed, output)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dex", required=True, type=Path)
    parser.add_argument("--keystore", required=True, type=Path)
    parser.add_argument("--out", required=True, type=Path)
    args = parser.parse_args()
    build(args.dex, args.out, args.keystore)
