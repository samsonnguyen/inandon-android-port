"""Regenerate CatalogPortrait.smali using android.jar, D8, javac and baksmali."""
import argparse
from pathlib import Path
import shutil
import subprocess
import tempfile

HERE = Path(__file__).resolve().parent
GRID = "com.ktv.phone.vod.adapter.myPageAdapter.singer.baseAdapter"
# Compile-only declarations mirror the methods in 2.36.
HANDLERS = ("CatalogPortrait", "PortraitCache", "PortraitTouch")
STUBS = {
    "com.ktv.phone.vod.MyApplication": "public static String DATA_URL, SINGER_PICTURE_PATH; public static boolean isDownloadRes;",
    "com.ktv.phone.vod.entity.Ksinger": "public native String getID(); public native String getPicture();",
    GRID + ".BundledSingers": "static native String bundledPhoto(String picture);",
    "com.squareup.picasso.Request": "public android.net.Uri uri;",
    "com.squareup.picasso.Callback": "public abstract void onSuccess(); public abstract void onError();",
    "com.squareup.picasso.Picasso": """public enum LoadedFrom { MEMORY, DISK, NETWORK }
        public static native Picasso with(android.content.Context c);
        public native RequestCreator load(String s); public native RequestCreator load(android.net.Uri u);
        public native RequestCreator load(java.io.File f); public native RequestCreator load(int resource);""",
    "com.squareup.picasso.RequestCreator": """public native RequestCreator placeholder(int id);
        public native RequestCreator error(int id); public native void into(android.widget.ImageView v);
        public native void into(android.widget.ImageView v, Callback callback);""",
    "com.squareup.picasso.RequestHandler": """public static class Result {
        public Result(android.graphics.Bitmap b, Picasso.LoadedFrom from) {} }
        public abstract boolean canHandleRequest(Request r);
        public abstract Result load(Request r, int policy) throws java.io.IOException;""",
}


def compile_handler(android, d8, tmp):
    sources = [HERE / (name + ".java") for name in HANDLERS]
    for name, fields in STUBS.items():
        package, cls = name.rsplit(".", 1)
        file = tmp / (cls + ".java")
        kind = "interface" if cls == "Callback" else "abstract class"
        file.write_text(f"package {package}; public {kind} {cls} {{ {fields} }}")
        sources.append(file)
    classes = tmp / "classes"
    classes.mkdir()
    subprocess.run(["javac", "--release", "8", "-g:none", "-cp", android, "-d", classes, *sources], check=True)
    subprocess.run(["java", "-cp", d8, "com.android.tools.r8.D8", "--min-api", "24", "--lib", android,
                    "--classpath", classes, "--output", tmp,
                    *(classes / GRID.replace(".", "/") / (name + ".class") for name in HANDLERS)], check=True)
    out = tmp / "smali"
    subprocess.run(["baksmali", "d", "-o", out, tmp / "classes.dex"], check=True)
    # Keep the original .2 handler intact for the verified DEX patch chain.
    (HERE / "lru").mkdir(exist_ok=True)
    for name in HANDLERS:
        path = name + ".smali"
        shutil.copyfile(out / GRID.replace(".", "/") / path, HERE / "lru" / path)


if __name__ == "__main__":
    args = argparse.ArgumentParser(description=__doc__)
    args.add_argument("android_jar", type=Path)
    args.add_argument("d8_jar", type=Path)
    options = args.parse_args()
    with tempfile.TemporaryDirectory() as temp:
        compile_handler(options.android_jar.resolve(), options.d8_jar.resolve(), Path(temp))
