"""Generate compile-only vendor declarations and patch the preview's primary DEX."""
from pathlib import Path
import hashlib
import sys
import subprocess
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parents[2] / "tools"))
from activity_restore import MAIN_ACTIVITY, patch_activity_restore
from singer_photos import install_portrait_cache
from panels import install_panels
import song_loading

VOD = "com.ktv.phone.vod"
WS = VOD + ".websocket.WebSend"
DB = "sc.ktv.external.db."
APP_HASH = "2f9c2991f049481031c3b3188650907a23a82ae78ae0ba525bcf7d55a0699f0f"


def declarations(root):
    def stub(name, body):
        pkg, cls = name.rsplit(".", 1)
        path = root / (name.replace(".", "/") + ".java")
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(f"package {pkg}; public class {cls} {{ {body} }}\n")

    stub(VOD + ".util.LogUtil", "public static native boolean usesEnglish(android.content.Context c);")
    stub(VOD + ".MyApplication", "public static boolean KARAOKETYPEQM;")
    stub(DB + "SongQuery", "public int startIndex, number, sortType; public String singer, songName;")
    stub(DB + "SingerQuery", "public int startIndex, num; public String name;")
    stub(VOD + ".entity.Ksinger", "public native String getName();")
    stub(VOD + ".entity.Ksong", """
        public native String getSONGBM();
        public native String getSONGNAME();
        public native String getSINGER();
    """)
    stub(WS, """
        public interface MsgCb { void cb(Object[] result); }
        public static native WebSend getInstance();
        public native boolean checkConnection();
        public native void querySong(sc.ktv.external.db.SongQuery q, MsgCb cb);
        public native void querySinger(sc.ktv.external.db.SingerQuery q, MsgCb cb);
        public native void selectAdd(String id, int mode);
        public native void sendPause();
        public native void sendNext();
        public native void sendReplay();
        public native void sendMute();
        public native void sendYcBc();
        public native void sendVolUp();
        public native void sendVolDn();
    """)


def patch(apk, out):
    if hashlib.sha256(apk.read_bytes()).hexdigest() != APP_HASH:
        raise ValueError("Preview requires the v2.36-arm64.4 APK")
    declarations(out / "stubs")
    source = out / "base.dex"
    with zipfile.ZipFile(apk) as z:
        source.write_bytes(z.read("classes.dex"))
    tree = out / "smali"
    subprocess.run(["baksmali", "d", "-j", "3", "-o", tree, source], check=True)
    vod = tree / VOD.replace(".", "/")
    install_portrait_cache(tree)
    install_panels(tree)
    activity = vod / MAIN_ACTIVITY
    activity.write_text(patch_activity_restore(activity.read_text(encoding="utf-8")), encoding="utf-8")

    def hook(name, before, insert):
        file = vod / (name + ".smali")
        body = file.read_text()
        if body.count(before) != 1:
            raise ValueError("Missing or ambiguous hook in " + name)
        file.write_text(body.replace(before, insert + before))

    hook("activity/MainActivity",
         "    invoke-direct {p0}, Lcom/ktv/phone/vod/activity/MainActivity;->checkPermissions()V\n\n    return-void",
         "    invoke-static {p0}, Lorg/inandon/voice/Standby;->install(Landroid/app/Activity;)V\n"
         "    invoke-static {p0}, Lorg/inandon/voice/Voice;->install(Landroid/app/Activity;)V\n")
    if ".method public onUserInteraction()V" in activity.read_text():
        raise ValueError("Unexpected interaction handler")
    hook("activity/MainActivity", ".method public onWindowFocusChanged(Z)V", """.method public onUserInteraction()V
    .locals 0
    invoke-super {p0}, Landroid/support/v4/app/FragmentActivity;->onUserInteraction()V
    invoke-static {p0}, Lorg/inandon/voice/Standby;->interaction(Landroid/app/Activity;)V
    return-void
.end method

""")
    for menu in ("PopupWindowService", "PopupWindowQmService"):
        hook("activity/MainActivity",
             "    invoke-virtual {p1, v0}, Lcom/ktv/phone/vod/pop/popService/"
             + menu + ";->show(Landroid/view/View;)V",
             "    invoke-static {p1, p0}, Lorg/inandon/voice/ServiceTiles;->add(Landroid/widget/PopupWindow;Landroid/app/Activity;)V\n")
    song_loading.install(hook)
    button = vod / "view/voice/VoiceButtonView.smali"
    text = button.read_text()
    start = text.index(".method public onTouchEvent(Landroid/view/MotionEvent;)Z")
    end = text.index(".end method", start)
    button.write_text(text[:start] + """.method public onTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 1
    invoke-static {p0, p1}, Lorg/inandon/voice/Voice;->touch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    move-result v0
    return v0
""" + text[end:])
    hook("websocket/WebManager", "    iput-object p1, p0, Lcom/ktv/phone/vod/websocket/WebManager;->mState:",
         "    invoke-static {}, Lorg/inandon/voice/PlayerState;->reset()V\n")
    marker = ".method public handlerMsg([Ljava/lang/String;)V\n    .registers 11\n"
    file = vod / "websocket/WebRecv.smali"
    body = file.read_text()
    if body.count(marker) != 1:
        raise ValueError("WebRecv handler changed")
    file.write_text(body.replace(marker, marker + "    invoke-static {p1}, Lorg/inandon/voice/PlayerState;->observe([Ljava/lang/String;)V\n"))
    subprocess.run(["smali", "a", "-j", "3", "--api", "25", "-o", out / "classes.dex", tree], check=True)


def package(apk, out, resources):
    if hashlib.sha256(apk.read_bytes()).hexdigest() != APP_HASH:
        raise ValueError("Unexpected input")
    model = resources / "ggml-tiny-q5_1.bin"
    if hashlib.sha256(model.read_bytes()).hexdigest() != "818710568da3ca15689e31a743197b520007872ff9576237bda97bd1b469c3d7":
        raise ValueError("Unexpected model")
    with zipfile.ZipFile(apk) as src, zipfile.ZipFile(out / "unsigned.apk", "w", zipfile.ZIP_DEFLATED) as dest:
        for info in src.infolist():
            name = info.filename
            if name == "classes.dex" or (name.startswith("META-INF/") and name.endswith((".RSA", ".SF", ".MF", ".EC"))):
                continue
            dest.writestr(info, src.read(info))
        dest.write(out / "classes.dex", "classes.dex")
        dest.write(out / "dex/classes.dex", "classes2.dex")
        dest.write(out / "libinandon_voice.so", "lib/arm64-v8a/libinandon_voice.so")
        dest.write(model, "assets/voice/tiny.bin", zipfile.ZIP_STORED)
        dest.write(resources / "test.pcm", "assets/voice/test.pcm")
        dest.write(resources / "whisper.cpp-1.7.6/LICENSE", "assets/voice/whisper.cpp-LICENSE")
        dest.write(resources / "whisper-model-license.txt", "assets/voice/model-LICENSE")


if __name__ == "__main__":
    if sys.argv[1] == "patch":
        patch(Path(sys.argv[2]), Path(sys.argv[3]))
    elif sys.argv[1] == "package":
        package(*map(Path, sys.argv[2:]))
    else:
        raise SystemExit("Expected patch or package")
