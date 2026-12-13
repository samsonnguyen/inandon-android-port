"""Use APK portraits directly in the two filename-based singer grids."""
import shutil
import subprocess
import tempfile
from pathlib import Path

QUEUE_DEX_SIGNATURE = bytes.fromhex("0865a463d41eab422702c5917ed1d948562cdd52")
PORTRAIT_DEX_SIGNATURE = bytes.fromhex("5d4e44ecd42269858c36f2943612e31fd18fddcb")
GRID = Path("com/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter")
PATCHES = Path(__file__).with_suffix("")


def use_bundled_singers(dex):
    if dex[12:32] != QUEUE_DEX_SIGNATURE:
        raise ValueError("expected the verified 2.36 queue-corrected application DEX")
    with tempfile.TemporaryDirectory() as directory:
        tmp = Path(directory)
        source = tmp / "application.dex"
        source.write_bytes(dex)
        smali = tmp / "smali"
        subprocess.run(["baksmali", "d", "-j", "1", "-o", smali, source], check=True)
        grid = smali / GRID
        subprocess.run(["patch", "--batch", "--forward", "--fuzz=0", "-p1",
                        "-i", PATCHES / "grid.patch"], cwd=grid, check=True)
        shutil.copyfile(PATCHES / "BundledSingers.smali", grid / "BundledSingers.smali")
        output = tmp / "portraits.dex"
        subprocess.run(["smali", "a", "--api", "25", "-j", "1", "-o", output, smali], check=True)
        result = output.read_bytes()
        if result[12:32] != PORTRAIT_DEX_SIGNATURE:
            raise ValueError(f"unexpected portrait DEX {result[12:32].hex()} (use smali/baksmali 2.5.2)")
        return result
