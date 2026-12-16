"""Install the 2.36 Service and Control popup layout fixes."""
from pathlib import Path
import shutil

PANEL_DEX_SIGNATURE = bytes.fromhex("61466dc621be872bfe35fb761f15cd2c3db998d9")


def install_panels(tree):
    source = Path(__file__).with_suffix("") / "PanelLayout.smali"
    dest = tree / "org/inandon/ui/PanelLayout.smali"
    dest.parent.mkdir(parents=True, exist_ok=True)
    shutil.copyfile(source, dest)
    pop = tree / "com/ktv/phone/vod/pop"
    for name in ("popService/PopupWindowService", "popService/PopupWindowQmService",
                 "PopControl/PopupWindowControl"):
        file = pop / (name + ".smali")
        text = file.read_text(encoding="utf-8")
        control = name.endswith("Control")
        before = "    const/16 v0, 0x11\n\n    " + ("const/16 v1, 0x3c" if control else "const/4 v1, 0x0")
        if text.count(before) != 1:
            raise ValueError(f"unexpected popup position in {name}")
        call = ("{p0, p1}, Lorg/inandon/ui/PanelLayout;->control(Landroid/widget/PopupWindow;Landroid/view/View;)V"
                if control else "{p0}, Lorg/inandon/ui/PanelLayout;->service(Landroid/widget/PopupWindow;)V")
        file.write_text(text.replace(before, f"    invoke-static {call}\n    const/16 v0, 0x11\n    const/4 v1, 0x0"),
                        encoding="utf-8")
