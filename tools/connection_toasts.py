"""Localize the two hardcoded pairing toasts in the verified ARM64 2.36 DEX."""
from pathlib import Path
import subprocess
import tempfile

from singer_photos import CATALOG_PHOTO_DEX_SIGNATURE

ENGLISH_TOAST_DEX_SIGNATURE = bytes.fromhex("bdc1e2ea577d47f2ebacef161d0f90deb6a1c79e")
VOD = Path("com/ktv/phone/vod")
LOG = "Lcom/ktv/phone/vod/util/LogUtil;"
IS_ENGLISH = """
.method public static usesEnglish(Landroid/content/Context;)Z
    .locals 1
    invoke-static {p0}, Lcom/ktv/phone/vod/util/SharedPreferencesUtil;->getLangage_key(Landroid/content/Context;)Ljava/lang/String;
    move-result-object p0
    invoke-static {p0}, Lcom/ktv/phone/vod/util/ktv/KtvLanguageUtil;->getLocale(Ljava/lang/String;)Ljava/util/Locale;
    move-result-object p0
    invoke-virtual {p0}, Ljava/util/Locale;->getLanguage()Ljava/lang/String;
    move-result-object p0
    const-string v0, "en"
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v0
    return v0
.end method
"""


def localize(file, context, message, original, english, helper=""):
    text = file.read_text(encoding="utf-8")
    escaped = original.encode("unicode_escape").decode("ascii")
    literal = f'    const-string {message}, "{escaped}"'
    if text.count(literal) != 1:
        raise ValueError(f"unexpected pairing toast in {file.name}")
    localized = f"""    invoke-static {{{context}}}, {LOG}->usesEnglish(Landroid/content/Context;)Z
    move-result {message}
    if-eqz {message}, :original_pairing_toast
    const-string {message}, "{english}"
    goto :show_pairing_toast

    :original_pairing_toast
{literal}
    :show_pairing_toast"""
    file.write_text(text.replace(literal, localized) + helper, encoding="utf-8")


def fix_connection_toasts(dex):
    if dex[12:32] != CATALOG_PHOTO_DEX_SIGNATURE:
        raise ValueError("expected the verified v2.36-arm64.2 application DEX")
    with tempfile.TemporaryDirectory() as directory:
        temp = Path(directory)
        source = temp / "app.dex"
        source.write_bytes(dex)
        smali = temp / "smali"
        subprocess.run(["baksmali", "d", "-j", "1", "-o", smali, source], check=True)
        localize(smali / VOD / "util/LogUtil.smali", "v0", "v1", "请扫码连接点歌机",
                 "Scan the QR code on your karaoke machine to connect.", IS_ENGLISH)
        localize(smali / VOD / "pop/popScanLink/PopupwindowScanLink.smali", "p1", "v0",
                 "连接码输入错误", "Invalid pairing code. Check the code and try again.")
        output = temp / "english-toasts.dex"
        subprocess.run(["smali", "a", "--api", "25", "-j", "1", "-o", output, smali], check=True)
        patched = output.read_bytes()
        if patched[12:32] != ENGLISH_TOAST_DEX_SIGNATURE:
            raise ValueError("connection toast patch produced an unexpected DEX")
        return patched
