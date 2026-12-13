"""Report packaged DEX class definitions and ARM64 ELF images for an InAndOn APK."""
import re
import struct
import sys
from pathlib import Path
from zipfile import ZipFile

ACTIVITY = "Lcom/ktv/phone/vod/activity/MainActivity;"
APPLICATION = "Lcom/ktv/phone/vod/MyApplication;"
DEX_MAGIC = re.compile(rb"dex\n[0-9]{3}\x00")


def word(data, offset):
    return struct.unpack_from("<I", data, offset)[0]


def defined_classes(dex):
    strings, types = word(dex, 60), word(dex, 68)
    count, definitions = struct.unpack_from("<II", dex, 96)
    for index in range(count):
        class_index = word(dex, definitions + 32 * index)
        name_index = word(dex, types + 4 * class_index)
        start = word(dex, strings + 4 * name_index)
        while dex[start] & 0x80:
            start += 1
        start += 1
        yield dex[start:dex.index(0, start)].decode("ascii", errors="replace")


def inspect(apk):
    print(Path(apk).name)
    with ZipFile(apk) as archive:
        for member in archive.infolist():
            data = archive.read(member)
            for match in DEX_MAGIC.finditer(data):
                dex = memoryview(data)[match.start():]
                if len(dex) < 112 or word(dex, 36) != 112:
                    continue
                size = word(dex, 32)
                if not 112 <= size <= len(dex) or word(dex, 40) != 0x12345678:
                    continue
                classes = set(defined_classes(bytes(dex[:size])))
                print(f"  DEX {member.filename}@{match.start()} | {len(classes)} classes"
                      f" | MainActivity={ACTIVITY in classes} | MyApplication={APPLICATION in classes}")
            if data.startswith(b"\x7fELF") and len(data) >= 20 and data[5] == 1:
                print(f"  ELF {member.filename} | class={data[4]} machine={struct.unpack_from('<H', data, 18)[0]}")
            if member.filename == "assets/0OO00l111l1l":
                offset = data.find(b"dex\n")
                print(f"  Payload marker at {offset}: {data[offset:offset+12].hex(' ')}" if offset >= 0
                      else "  No DEX prefix in payload")


if __name__ == "__main__":
    for apk in sys.argv[1:]:
        inspect(apk)
