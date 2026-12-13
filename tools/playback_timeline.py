"""Extract playback evidence in log order from epoch-formatted Android logcat."""
import argparse
import csv
import re
import sys
from decimal import Decimal
from pathlib import Path

from protocol_inventory import message_key


def playback_events(lines):
    start = None
    for line in lines:
        match = re.match(r"\s*(\d+\.\d+)\s+.*?(?:send=|messages:)((?:server|client):.*)", line)
        if not match:
            continue
        timestamp = Decimal(match[1])
        if start is None:
            start = timestamp
        frame = match[2].rstrip()
        key = message_key(frame)
        if not key:
            continue
        direction, verb = key
        fields = frame.split(":")[2:]
        details = ""
        if key == ("server", "select_change"):
            if len(fields) < 2 or not all(field.isdecimal() for field in fields[:2]):
                continue
            current = fields[2].split("|") if len(fields) > 2 else []
            song = current[1] if len(current) >= 2 and current[1].isdecimal() else ""
            pending = fields[3].split("|") if len(fields) > 3 and fields[3] else []
            details = (f"pending={fields[0]} played={fields[1]} current={song} "
                       f"pending_ids={','.join(i for i in pending if i.isdecimal())}")
        elif key == ("client", "select_add"):
            if len(fields) != 2 or not all(field.isdecimal() for field in fields):
                continue
            details = f"song={fields[0]} mode={fields[1]}"
        elif direction == "server" and verb in {"mute", "pause", "yc_bc"}:
            if not fields or fields[0] not in {"0", "1"}:
                continue
            details = f"flag={fields[0]}"
        elif direction != "client" or verb not in {"0", "next", "replay", "pause", "mute",
                                                    "yc_bc", "vol_dn", "vol_up"}:
            continue
        yield timestamp - start, direction, verb, details


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("log", type=Path)
    args = parser.parse_args()
    writer = csv.writer(sys.stdout, delimiter="\t", lineterminator="\n")
    writer.writerow(["seconds", "direction", "verb", "details"])
    with args.log.open(encoding="utf-8", errors="replace") as stream:
        for elapsed, direction, verb, details in playback_events(stream):
            writer.writerow([elapsed, direction, verb, details or "-"])
