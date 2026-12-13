"""Verify the published build keeps the recovered code and intended startup path."""
import hashlib
import unittest
import zlib
from zipfile import ZipFile

from build_arm64 import ROOT, STOCK, STOCK_DEX_SIGNATURE, application_manifest


class PublishedBuildTests(unittest.TestCase):
    def test_packaged_dex_matches_stock_runtime_signature(self):
        with ZipFile(ROOT / "apks/InAndOn-2.36-arm64-test.apk") as archive:
            dex = archive.read("classes.dex")
        self.assertEqual(hashlib.sha1(dex[32:]).digest(), STOCK_DEX_SIGNATURE)
        self.assertEqual(dex[12:32], STOCK_DEX_SIGNATURE)
        self.assertEqual(int.from_bytes(dex[8:12], "little"), zlib.adler32(dex[12:]))

    def test_published_manifest_and_handwriting_library(self):
        with ZipFile(STOCK) as stock, ZipFile(ROOT / "apks/InAndOn-2.36-arm64-test.apk") as built:
            manifest = application_manifest(stock.read("AndroidManifest.xml"), complete=True)
            self.assertEqual(built.read("AndroidManifest.xml"), manifest)
            self.assertIn("android.support.v4.app.CoreComponentFactory".encode("utf-16le"), manifest)
            native = [name for name in built.namelist() if name.startswith("lib/")]
            self.assertEqual(native, ["lib/arm64-v8a/libScHw.so"])
            self.assertEqual(built.read(native[0]), (ROOT / "arm64-handwriting/libScHw.so").read_bytes())
