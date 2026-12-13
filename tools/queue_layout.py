"""Apply the 2.36 queue layout change to the original application DEX."""
import subprocess
import tempfile
from pathlib import Path


ADAPTER = Path("com/ktv/phone/vod/adapter/myPageAdapter/select/SelectPageAdapter_SK.smali")
PAGE = "Lcom/ktv/phone/vod/view/slideView/LtViewPager$PageView;"
ROW_CLASS = "com/ktv/phone/vod/adapter/myPageAdapter/select/baseAdapter/SelectedMusicBaseAdapter_SK"


def fix_queue_layout(dex):
    # Keep the queue-specific changes isolated to its page and row adapters.
    with tempfile.TemporaryDirectory() as tmp:
        folder = Path(tmp)
        source = folder / "application.dex"
        source.write_bytes(dex)
        smali = folder / "smali"
        subprocess.run(["baksmali", "d", "-j", "1",
                        "-o", smali, source], check=True)
        adapter = smali / ADAPTER
        text = adapter.read_text(encoding="utf-8")
        # The enclosing PageView is an AbsoluteLayout. addView(child) supplies
        # WRAP_CONTENT and the match-parent rows provide no intrinsic width.
        # v4 is a dead local at the final attachment, immediately before return.
        before = f"invoke-virtual {{v0, v1}}, {PAGE}->addView(Landroid/view/View;)V"
        after = ("const/4 v4, -0x1\n\n"
                 "    invoke-virtual {v0, v1, v4, v4}, "
                 "Landroid/view/ViewGroup;->addView(Landroid/view/View;II)V")
        if text.count(before) != 1:
            raise ValueError("unexpected 2.36 queue page attachment")
        adapter.write_text(text.replace(before, after), encoding="utf-8")
        row = smali / (ROW_CLASS + ".smali")
        source_text = row.read_text(encoding="utf-8")
        scale_call = "Lcom/ktv/phone/vod/util/ViewUtil;->setLayoutParams(Landroid/view/View;)V"
        if source_text.count(scale_call) != 7:
            raise ValueError("unexpected 2.36 queue row layout calls")
        replacement = f"L{ROW_CLASS};->scaleQueueView(Landroid/view/View;)V"
        helper = Path(__file__).with_name("queue_layout") / "scaleQueueView.smali"
        row.write_text(source_text.replace(scale_call, replacement) + "\n" + helper.read_text(encoding="utf-8"),
                       encoding="utf-8")
        output = folder / "queue-fixed.dex"
        subprocess.run(["smali", "a", "--api", "25", "-j", "1", "-o", output, smali], check=True)
        return output.read_bytes()
