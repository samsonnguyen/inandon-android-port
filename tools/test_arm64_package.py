"""Verify the published build keeps the recovered code and intended startup path."""
import hashlib
import os
import unittest
import zlib
from pathlib import Path
from zipfile import ZipFile

from build_arm64 import ROOT, STOCK, application_manifest, handwriting_panel
from activity_restore import RESTORE_DEX_SIGNATURE
from panels import PANEL_DEX_SIGNATURE
from connection_toasts import ENGLISH_TOAST_DEX_SIGNATURE
from voice_scanner_text import VOICE_GUARD_DEX_SIGNATURE, VOICE_SCANNER_DEX_SIGNATURE
from singer_photos import CATALOG_PHOTO_DEX_SIGNATURE, QUEUE_DEX_SIGNATURE, PORTRAIT_DEX_SIGNATURE, LRU_DEX_SIGNATURE


APK = Path(os.environ.get("INANDON_TEST_APK", ROOT / "apks/InAndOn-2.36-arm64-test.apk"))
VOICE_DEX_SIGNATURE = bytes.fromhex("2005fcfca6008cd2db055734cb95e01dc674505d")
SONG_LOADING_SIGNATURE = bytes.fromhex("c0ce39c69b3bc29f1ea360f9bb505a444562857d")
VOICE_CLIENTS = {
    VOICE_DEX_SIGNATURE: "2afba7eb41f54ec5042e12a8444d803dca920d0f73f31ff534cf8bece7e624c9",
    SONG_LOADING_SIGNATURE: "9e35fc82da2a7356424d41f6347ee2db2a219fe9bf8b5676676e112a1b87281d",
}
VOICE_LIB = "lib/arm64-v8a/libinandon_voice.so"


class PublishedBuildTests(unittest.TestCase):
    def test_packaged_dex_matches_a_verified_build(self):
        with ZipFile(APK) as archive:
            dex = archive.read("classes.dex")
        self.assertEqual(hashlib.sha1(dex[32:]).digest(), dex[12:32])
        self.assertIn(dex[12:32], (QUEUE_DEX_SIGNATURE, PORTRAIT_DEX_SIGNATURE,
                                  CATALOG_PHOTO_DEX_SIGNATURE, ENGLISH_TOAST_DEX_SIGNATURE,
                                  VOICE_SCANNER_DEX_SIGNATURE, VOICE_GUARD_DEX_SIGNATURE,
                                  RESTORE_DEX_SIGNATURE, LRU_DEX_SIGNATURE, PANEL_DEX_SIGNATURE,
                                  *VOICE_CLIENTS))
        self.assertEqual(int.from_bytes(dex[8:12], "little"), zlib.adler32(dex[12:]))

    def test_published_manifest_and_handwriting_library(self):
        with ZipFile(STOCK) as stock, ZipFile(APK) as built:
            manifest = application_manifest(stock.read("AndroidManifest.xml"), complete=True)
            self.assertEqual(built.read("AndroidManifest.xml"), manifest)
            self.assertIn("android.support.v4.app.CoreComponentFactory".encode("utf-16le"), manifest)
            native = [name for name in built.namelist() if name.startswith("lib/")]
            handwriting = "lib/arm64-v8a/libScHw.so"
            expected = [handwriting]
            if built.read("classes.dex")[12:32] in VOICE_CLIENTS:
                expected.append(VOICE_LIB)
            self.assertCountEqual(native, expected)
            self.assertEqual(built.read(handwriting), (ROOT / "arm64-handwriting/libScHw.so").read_bytes())

    def test_public_voice_package(self):
        with ZipFile(APK) as built:
            signature = built.read("classes.dex")[12:32]
            if signature not in VOICE_CLIENTS:
                if "INANDON_TEST_APK" in os.environ:
                    self.skipTest("Testing a pre-voice build")
                self.fail("The release requires the voice and standby hooks")
            # Pin the tested public client. The temporary USB test variant has
            # a different secondary DEX with a local certificate.
            for name, digest in {
                "classes2.dex": VOICE_CLIENTS[signature],
                VOICE_LIB: "8acbd677b7fad82c174d6dd2e90c2dec7ac8d5d0dae1b38579ddb9d383284ae4",
                "assets/voice/tiny.bin": "818710568da3ca15689e31a743197b520007872ff9576237bda97bd1b469c3d7",
                "assets/voice/test.pcm": "21005bad0b1d8e70e4045b779781f8c7effbb0c3c566e8d59e7a4a03965d2117",
            }.items():
                with self.subTest(name=name):
                    self.assertEqual(hashlib.sha256(built.read(name)).hexdigest(), digest)
            for license_file in ("whisper.cpp-LICENSE", "model-LICENSE"):
                self.assertTrue(built.read("assets/voice/" + license_file))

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
