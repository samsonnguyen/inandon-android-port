"""Patch bundled and remote singer portrait loading in the verified 2.36 DEX."""
import shutil
import subprocess
import tempfile
from pathlib import Path

QUEUE_DEX_SIGNATURE = bytes.fromhex("0865a463d41eab422702c5917ed1d948562cdd52")
PORTRAIT_DEX_SIGNATURE = bytes.fromhex("5d4e44ecd42269858c36f2943612e31fd18fddcb")
CATALOG_PHOTO_DEX_SIGNATURE = bytes.fromhex("4e5569fd511b0eaf428a54a994fd15c3ad90d211")
LRU_DEX_SIGNATURE = bytes.fromhex("cd4176d036b4e482bfe7458514c54decd1d82eab")
GRID = Path("com/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter")
PATCHES = Path(__file__).with_suffix("")


def install_portrait_cache(smali):
    for name in ("CatalogPortrait.smali", "PortraitCache.smali", "PortraitTouch.smali"):
        shutil.copyfile(PATCHES / "lru" / name, smali / GRID / name)


def patch_singer_photos(dex):
    if dex[12:32] not in (QUEUE_DEX_SIGNATURE, PORTRAIT_DEX_SIGNATURE):
        raise ValueError("expected a verified 2.36 port DEX")
    with tempfile.TemporaryDirectory() as directory:
        tmp = Path(directory)
        source = tmp / "application.dex"
        source.write_bytes(dex)
        smali = tmp / "smali"
        subprocess.run(["baksmali", "d", "-j", "1", "-o", smali, source], check=True)
        grid = smali / GRID
        patch = ["patch", "--batch", "--forward", "--fuzz=0", "-p1", "-i"]
        if dex[12:32] == QUEUE_DEX_SIGNATURE:
            subprocess.run(patch + [PATCHES / "grid.patch"], cwd=grid, check=True)
            shutil.copyfile(PATCHES / "BundledSingers.smali", grid / "BundledSingers.smali")
        subprocess.run(patch + [PATCHES / "remote.patch"], cwd=smali, check=True)
        shutil.copyfile(PATCHES / "CatalogPortrait.smali", grid / "CatalogPortrait.smali")
        output = tmp / "portraits.dex"
        subprocess.run(["smali", "a", "--api", "25", "-j", "1", "-o", output, smali], check=True)
        result = output.read_bytes()
        if result[12:32] != CATALOG_PHOTO_DEX_SIGNATURE:
            raise ValueError("unexpected catalog photo DEX (use smali/baksmali 2.5.2)")
        return result
