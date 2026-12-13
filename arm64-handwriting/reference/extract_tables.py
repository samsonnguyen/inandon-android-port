"""Extract and verify the two read-only tables selected by the stock hwInit."""
import argparse
import hashlib
from pathlib import Path
from zipfile import ZipFile


LIBRARY = "lib/armeabi/libScHw.so"
LIBRARY_SHA256 = "819b1ff7d8fdc065769e7453646c33b545cf3dd4963c5f3b93ed0a395b534fb5"
# The first ELF LOAD segment begins at file offset and virtual address zero.
# These offsets follow the actual PC-relative loads at Init+0x3c and +0x68.
TABLES = [
    ("mode-0.bin", 0x101B48, 0xB01E4, "d72a7ec389559c420255ade2be180df7cf9b1ee16b81fe97e908ef74cb495ecb"),
    ("mode-1.bin", 0x016DA8, 0xEADA0, "aa3999b17e0bc0cab64c2c809c363d22abab63a1993dde06f618a471f24cee7e"),
]


def extract(apk, destination):
    with ZipFile(apk) as archive:
        lib = archive.read(LIBRARY)
    if hashlib.sha256(lib).hexdigest() != LIBRARY_SHA256:
        raise ValueError("unknown handwriting library")
    destination.mkdir(parents=True, exist_ok=True)
    for name, offset, size, digest in TABLES:
        data = lib[offset:offset + size]
        if hashlib.sha256(data).hexdigest() != digest:
            raise ValueError(f"table mismatch: {name}")
        (destination / name).write_bytes(data)
        print(name, size, digest)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("apk", type=Path)
    parser.add_argument("destination", type=Path)
    args = parser.parse_args()
    extract(args.apk, args.destination)
