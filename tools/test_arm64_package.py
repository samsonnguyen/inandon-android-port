"""Verify the published build keeps the recovered code and intended startup path."""
import hashlib
import os
import unittest
import zlib
from pathlib import Path
from zipfile import ZipFile

from build_arm64 import ROOT, STOCK, application_manifest, handwriting_panel
from connection_toasts import ENGLISH_TOAST_DEX_SIGNATURE
from voice_scanner_text import VOICE_GUARD_DEX_SIGNATURE, VOICE_SCANNER_DEX_SIGNATURE
from singer_photos import CATALOG_PHOTO_DEX_SIGNATURE, QUEUE_DEX_SIGNATURE, PORTRAIT_DEX_SIGNATURE


APK = Path(os.environ.get("INANDON_TEST_APK", ROOT / "apks/InAndOn-2.36-arm64-test.apk"))


class PublishedBuildTests(unittest.TestCase):
    def test_packaged_dex_matches_a_verified_build(self):
        with ZipFile(APK) as archive:
            dex = archive.read("classes.dex")
        self.assertEqual(hashlib.sha1(dex[32:]).digest(), dex[12:32])
        self.assertIn(dex[12:32], (QUEUE_DEX_SIGNATURE, PORTRAIT_DEX_SIGNATURE,
                                  CATALOG_PHOTO_DEX_SIGNATURE, ENGLISH_TOAST_DEX_SIGNATURE,
                                  VOICE_SCANNER_DEX_SIGNATURE, VOICE_GUARD_DEX_SIGNATURE))
        self.assertEqual(int.from_bytes(dex[8:12], "little"), zlib.adler32(dex[12:]))

    def test_published_manifest_and_handwriting_library(self):
        with ZipFile(STOCK) as stock, ZipFile(APK) as built:
            manifest = application_manifest(stock.read("AndroidManifest.xml"), complete=True)
            self.assertEqual(built.read("AndroidManifest.xml"), manifest)
            self.assertIn("android.support.v4.app.CoreComponentFactory".encode("utf-16le"), manifest)
            native = [name for name in built.namelist() if name.startswith("lib/")]
            self.assertEqual(native, ["lib/arm64-v8a/libScHw.so"])
            self.assertEqual(built.read(native[0]), (ROOT / "arm64-handwriting/libScHw.so").read_bytes())

    def test_original_handwriting_tables_are_packaged_intact(self):
        with ZipFile(STOCK) as stock, ZipFile(APK) as built:
            old = stock.read("lib/armeabi/libScHw.so")
            new = built.read("lib/arm64-v8a/libScHw.so")
        for start, size in [(0x101B48, 0xB01E4), (0x16DA8, 0xEADA0)]:
            with self.subTest(start=start):
                self.assertGreaterEqual(new.find(old[start:start + size]), 0)

    def test_handwriting_panel_uses_search_root_width(self):
        with ZipFile(STOCK) as stock, ZipFile(APK) as built:
            original = stock.read("res/tA.xml")
            published = built.read("res/tA.xml")
        self.assertNotEqual(original, published)
        self.assertEqual(handwriting_panel(original), published)
        # The typed width follows the pad ID by two attributes in this resource.
        pad_width = published.index(bytes.fromhex("08000001f500077f")) + 40
        self.assertEqual(published[pad_width:pad_width + 8], bytes.fromhex("0800000500d10100"))
