"""Localize the stock voice and QR widgets in the verified pairing-toast build."""
from pathlib import Path
import subprocess
import tempfile

from connection_toasts import ENGLISH_TOAST_DEX_SIGNATURE, LOG, VOD

VOICE_SCANNER_DEX_SIGNATURE = bytes.fromhex("1a40a47a03539cc5ac4d537ef7db7de0d972e124")
VIEWFINDER = "Lcom/ktv/phone/vod/zxing/view/ViewfinderView;"
SPEECH = "Lcom/ktv/phone/vod/activity/mainActivityView/MainSpeechViewManager;"
VOICE = "Lcom/ktv/phone/vod/view/voice/VoiceButtonView;"
USES_ENGLISH = f"{LOG}->usesEnglish(Landroid/content/Context;)Z"


def replace_once(text, old, new):
    if text.count(old) != 1:
        raise ValueError(f"unexpected instruction count for {old!r}")
    return text.replace(old, new)


def patch_microphone(text):
    chinese = "请去设置界面设置app录音权限".encode("unicode_escape").decode("ascii")
    return replace_once(text, f'    const-string v4, "{chinese}"', f"""    invoke-direct {{p0}}, {VOICE}->microphonePermissionMessage()Ljava/lang/String;
    move-result-object v4""") + f"""
.method private microphonePermissionMessage()Ljava/lang/String;
    .locals 1
    invoke-virtual {{p0}}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    invoke-static {{v0}}, {USES_ENGLISH}
    move-result v0
    if-eqz v0, :original
    const-string v0, "Allow microphone access in Settings to use voice search."
    return-object v0
    :original
    const-string v0, "{chinese}"
    return-object v0
.end method
"""


def patch_scanner(text):
    # The scanner redraws continuously. Read the language once when its activity opens.
    text = replace_once(text, "# instance fields", "# instance fields\n.field private englishHints:Z")
    constructor = "    invoke-direct {p0, p1, p2}, Landroid/view/View;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V"
    text = replace_once(text, constructor, constructor + f"""
    invoke-static {{p1}}, {USES_ENGLISH}
    move-result v0
    iput-boolean v0, p0, {VIEWFINDER}->englishHints:Z""")
    marker = "    .line 238"
    text = replace_once(text, marker, f"""    iget-boolean v0, p0, {VIEWFINDER}->englishHints:Z
    if-eqz v0, :resource_hints
    const-string v0, "Frame the QR code"
    const-string v1, "to scan it automatically."
    goto :draw_hints
    :resource_hints
{marker}""")
    return replace_once(text, "    .line 245", "    :draw_hints\n    .line 245")


def patch_voice_examples(text):
    # Save the layout title so the same view can switch back to its original language.
    title = f"{SPEECH}->mTitleTv:Landroid/widget/TextView;"
    original_title = f"{SPEECH}->originalTitle:Ljava/lang/CharSequence;"
    text = replace_once(text, "# instance fields",
                        "# instance fields\n.field private originalTitle:Ljava/lang/CharSequence;")
    bind = f"    iput-object v0, p0, {title}"
    text = replace_once(text, bind, bind + f"""
    invoke-virtual {{v0}}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;
    move-result-object v0
    iput-object v0, p0, {original_title}""")
    signature = ".method public init()V\n    .registers 2"
    text = replace_once(text, signature, ".method public init()V\n    .locals 4")
    marker = "    .line 143"
    render = f"""    iget-object v0, p0, {title}
    invoke-virtual {{v0}}, Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v1
    invoke-static {{v1}}, {USES_ENGLISH}
    move-result v1
    if-eqz v1, :original_examples
    const-string v1, "Hold the mic and speak Mandarin"
    invoke-virtual {{v0, v1}}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
    iget-object v0, p0, {SPEECH}->mSongTvArr:[Landroid/widget/TextView;
"""
    # Both recognizer paths select the Mandarin accent. Keep the stock utterances
    # speakable using pinyin and give the English meaning on the same line.
    examples = ("Next song (qiē gē)", "Volume up (dà shēng)",
                "Mute (jìng yīn)", "Replay (chóng bō)")
    for index, example in enumerate(examples):
        render += f"""    const/4 v1, {index}
    aget-object v2, v0, v1
    const-string v3, "{example}"
    invoke-virtual {{v2, v3}}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
"""
    return replace_once(text, marker, render + f"""    return-void
    :original_examples
    iget-object v1, p0, {original_title}
    invoke-virtual {{v0, v1}}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V
{marker}""")


def fix_voice_scanner_text(dex):
    if dex[12:32] != ENGLISH_TOAST_DEX_SIGNATURE:
        raise ValueError("expected the verified pairing-toast DEX")
    with tempfile.TemporaryDirectory() as directory:
        temp = Path(directory)
        source = temp / "app.dex"
        source.write_bytes(dex)
        smali = temp / "smali"
        subprocess.run(["baksmali", "d", "-j", "1", "-o", smali, source], check=True)
        for path, patch in (("view/voice/VoiceButtonView.smali", patch_microphone),
                            ("zxing/view/ViewfinderView.smali", patch_scanner),
                            ("activity/mainActivityView/MainSpeechViewManager.smali", patch_voice_examples)):
            file = smali / VOD / path
            file.write_text(patch(file.read_text(encoding="utf-8")), encoding="utf-8")
        output = temp / "localized.dex"
        subprocess.run(["smali", "a", "--api", "25", "-j", "1", "-o", output, smali], check=True)
        patched = output.read_bytes()
        if patched[12:32] != VOICE_SCANNER_DEX_SIGNATURE:
            raise ValueError("voice and scanner localization produced an unexpected DEX")
        return patched
