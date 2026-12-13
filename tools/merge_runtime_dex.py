"""Combine populated method bodies from matching InAndOn 2.36 DEX images."""
import argparse
import hashlib
import struct
import zlib
from pathlib import Path
from zipfile import ZipFile, is_zipfile

from inspect_runtime_dex import methods
from inspect_startup import DEX_MAGIC, word


def read_image(path):
    if is_zipfile(path):
        with ZipFile(path) as archive:
            return archive.read("classes.dex")
    return path.read_bytes()


def instruction_spans(dex):
    if not DEX_MAGIC.match(dex) or word(dex, 32) != len(dex):
        raise ValueError("unexpected DEX header or length")
    offsets = set()
    for index in range(word(dex, 96)):
        data = word(dex, word(dex, 100) + index * 32 + 24)
        if data:
            offsets.update(code for _, _, code in methods(dex, data) if code)
    return [(code + 16, code + 16 + 2 * word(dex, code + 12)) for code in sorted(offsets)]


def combine(original, candidate, spans):
    if len(original) != len(candidate):
        raise ValueError("DEX sizes differ")
    result = bytearray(original)
    previous = 32
    gained = 0
    if original[:8] != candidate[:8]:
        raise ValueError("DEX versions differ")
    for start, end in spans:
        if not previous <= start <= end <= len(original):
            raise ValueError("invalid instruction span")
        if original[previous:start] != candidate[previous:start]:
            raise ValueError(f"DEX metadata differs before {start:#x}")
        old, new = original[start:end], candidate[start:end]
        if old != new and any(new):
            if any(old):
                raise ValueError(f"conflicting nonzero body at {start:#x}")
            result[start:end] = new
            gained += 1
        previous = end
    if original[previous:] != candidate[previous:]:
        raise ValueError("DEX trailing metadata differs")
    result[12:32] = hashlib.sha1(result[32:]).digest()
    struct.pack_into("<I", result, 8, zlib.adler32(result[12:]))
    return result, gained


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("baseline", type=Path)
    parser.add_argument("candidate", type=Path)
    parser.add_argument("output", type=Path)
    args = parser.parse_args()
    original = read_image(args.baseline)
    result, gained = combine(original, read_image(args.candidate), instruction_spans(original))
    if args.output.resolve() in {args.baseline.resolve(), args.candidate.resolve()}:
        parser.error("choose a separate output file")
    args.output.write_bytes(result)
    print(f"Added {gained} previously zero-filled method bodies")
