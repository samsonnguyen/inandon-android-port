import hashlib
import struct
import unittest
import zlib

from merge_runtime_dex import combine


class MergeTests(unittest.TestCase):
    def setUp(self):
        self.base = bytearray(96)
        self.base[:8] = b"dex\n037\0"
        self.base[48:52] = b"ABCD"
        self.spans = [(48, 52), (64, 68)]

    def test_union_preserves_original_and_repairs_checksums(self):
        later = self.base.copy()
        later[48:52] = bytes(4)
        later[64:68] = b"WXYZ"
        result, count = combine(self.base, later, self.spans)
        self.assertEqual(count, 1)
        self.assertEqual(result[48:52], b"ABCD")
        self.assertEqual(result[64:68], b"WXYZ")
        self.assertEqual(result[12:32], hashlib.sha1(result[32:]).digest())
        self.assertEqual(struct.unpack_from("<I", result, 8)[0], zlib.adler32(result[12:]))
        self.assertEqual(combine(result, later, self.spans), (result, 0))

    def test_conflicting_nonzero_method_is_rejected(self):
        candidate = self.base.copy()
        candidate[48] = 1
        with self.assertRaisesRegex(ValueError, "conflicting"):
            combine(self.base, candidate, self.spans)

    def test_metadata_mismatch_is_rejected(self):
        for i in [0, 33, 56, 95]:
            with self.subTest(offset=i):
                candidate = self.base.copy()
                candidate[i] ^= 1
                with self.assertRaises(ValueError):
                    combine(self.base, candidate, self.spans)

    def test_overlapping_ranges_are_rejected(self):
        with self.assertRaisesRegex(ValueError, "span"):
            combine(self.base, self.base, [(48, 55), (54, 60)])


if __name__ == "__main__":
    unittest.main()
