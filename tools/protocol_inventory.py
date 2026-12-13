"""Index 2.36 command names and evidence without retaining message arguments."""
import argparse
import csv
import re
import xml.etree.ElementTree as ET
from collections import defaultdict
from decimal import Decimal
from pathlib import Path


def message_key(frame):
    direction, sep, body = frame.partition(":")
    if not sep or direction not in {"client", "server"}:
        return None
    if direction == "client" and body.startswith("0_"):
        return direction, "0"
    if direction == "client" and body.startswith("99|"):
        return direction, "99"
    verb = body.partition(":")[0]
    if re.fullmatch(r"[a-z][a-z0-9_]{0,63}", verb):
        return direction, verb
    return None


def log_frames(rows):
    for line in rows:
        frame = re.search(r"(?:send=|messages:)((?:client|server):.*)", line)
        if frame:
            key = message_key(frame[1].rstrip())
            if key:
                stamp = re.match(r"\s*(\d+\.\d+)\s", line)
                yield Decimal(stamp[1]) if stamp else None, key


def write_ledger(logs, path):
    with path.open("w", encoding="utf-8", newline="") as output:
        writer = csv.writer(output, delimiter="\t", lineterminator="\n")
        writer.writerow(["log_number", "seconds_from_first_frame", "direction", "verb"])
        for number, log in enumerate(logs, start=1):
            start = None
            with log.open(encoding="utf-8", errors="replace") as rows:
                for stamp, key in log_frames(rows):
                    if start is None and stamp is not None:
                        start = stamp
                    elapsed = stamp - start if stamp is not None else ""
                    writer.writerow([number, elapsed, *key])


def inventory(java_dir, logs, pdmls):
    entries = defaultdict(lambda: {"symbols": set(), "log": False, "ports": set()})
    constants = {}
    direction = None
    for line in (java_dir / "Command.java").read_text(encoding="utf-8").splitlines():
        section = re.search(r"public static class (Client|Server)\b", line)
        if section:
            direction = section[1].lower()
        constant = re.search(r'public static final String (\w+) = "([a-z0-9_]+)";', line)
        if direction and constant:
            name, value = constant.groups()
            constants[direction, name] = value
            entries[direction, value]["symbols"].add(f"Command.{direction.title()}.{name}")

    # Replies can reuse a client constant even when Command.Server omits the name.
    for filename in ["WebRecv", "WebSend"]:
        source = (java_dir / f"{filename}.java").read_text(encoding="utf-8")
        for line in source.splitlines():
            if "this.mWeb.sendMessage(" in line:
                refs = re.findall(r"Command\.(Client|Server)\.(\w+)", line)
                values = [constants[side.lower(), key] for side, key in refs]
                literal = re.search(r'this\.mWeb\.sendMessage\("([a-z0-9_]+)(?::|")', line)
                if literal:
                    values.append("0" if literal[1] == "0_" else literal[1])
                for value in values:
                    entries["client", value]["symbols"].add("WebSend")
            if not re.search(r"\.equals\(str\)|\bstr\.equals\(", line):
                continue
            values = re.findall(r'"([a-z][a-z0-9_]*)"', line)
            for section, name in re.findall(r"Command\.(Server|Client)\.(\w+)", line):
                values.append(constants[section.lower(), name])
            for value in values:
                entries["server", value]["symbols"].add(filename + ".handlerMsg")

    remote = (java_dir / "WebManager2.java").read_text(encoding="utf-8")
    for verb in re.findall(r'str\.equals\("server:([a-z0-9_]+)"\)', remote):
        entries["server", verb]["symbols"].add("WebManager2.onMessage")

    for log in logs:
        with log.open(encoding="utf-8", errors="replace") as rows:
            for _, key in log_frames(rows):
                entries[key]["log"] = True
    for pdml in pdmls:
        for _, packet in ET.iterparse(pdml, events=("end",)):
            if packet.tag != "packet":
                continue
            ports = {node.get("show") for field in ("tcp.srcport", "tcp.dstport")
                     for node in packet.findall(f".//field[@name='{field}']")}
            for node in packet.findall(".//field[@name='websocket.payload.text']"):
                key = message_key(node.get("show", ""))
                if key:
                    entries[key]["ports"].update(ports & {"1100", "8765"})
            packet.clear()
    return entries


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("java_dir", type=Path)
    parser.add_argument("out", type=Path)
    parser.add_argument("--log", type=Path, action="append", default=[])
    parser.add_argument("--pdml", type=Path, action="append", default=[])
    parser.add_argument("--ledger", type=Path, help="write one row per recognized logged frame")
    args = parser.parse_args()
    entries = inventory(args.java_dir, args.log, args.pdml)
    if args.ledger:
        write_ledger(args.log, args.ledger)
    with args.out.open("w", encoding="utf-8", newline="") as stream:
        writer = csv.writer(stream, delimiter="\t", lineterminator="\n")
        writer.writerow(["direction", "verb", "static_reference", "app_log", "captured_ws_ports"])
        for (direction, verb), evidence in sorted(entries.items()):
            writer.writerow([direction, verb, ", ".join(sorted(evidence["symbols"])) or "-",
                             "yes" if evidence["log"] else "-", ",".join(sorted(evidence["ports"])) or "-"])


if __name__ == "__main__":
    main()
