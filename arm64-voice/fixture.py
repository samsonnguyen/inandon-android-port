"""Prepare an offline, synthetic SpeechCfg for the 2.36 ARM64.4 test DEX."""
import hashlib
from pathlib import Path
import subprocess
import sys
from zipfile import ZipFile

apk, out = map(Path, sys.argv[1:])
with ZipFile(apk) as archive:
    dex = archive.read("classes.dex")
if hashlib.sha1(dex[32:]).hexdigest() != "c839990ee2506c3f4c916863977f74b4981997b8":
    raise ValueError("expected the v2.36-arm64.4 DEX")
source = out / "source.dex"
source.write_bytes(dex)
smali = out / "smali"
subprocess.run(["baksmali", "d", "-j", "4", "-o", smali, source], check=True)
config = smali / "com/ktv/phone/vod/speech/SpeechCfg.smali"
text = config.read_text()
start = text.index("    const-string v0,", text.index(".method static constructor <clinit>"))
end = text.index("    invoke-static {v0}, Lsc/common/lib/Enc;->dec", start)
config.write_text(text[:start] + """    const-string v0, "00000000"
    invoke-static {v0}, Lsc/common/lib/Enc;->enc(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
""" + text[end:])
# Register the simulated player without querying the network or creating sockets.
web = smali / "com/ktv/phone/vod/websocket/WebManager.smali"
text = web.read_text()
start = text.index("\n", text.index("WebSend;->init("))
end = text.index(".end method", start)
web.write_text(text[:start] + "\n    return-void\n" + text[end:])
subprocess.run(["smali", "a", "--api", "25", "-j", "4", "-o", out / "lab.dex", smali], check=True)
(out / "lab.dex").replace(out / "classes2.dex")
