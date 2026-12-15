package lab.inandon.voice;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.View;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

public final class VoiceProbe extends Instrumentation {
    private final Bundle results = new Bundle();
    private final CountDownLatch finished = new CountDownLatch(1);
    private volatile int sdkError = -1;
    private Object recognizer;
    private static final String VOD = "com.ktv.phone.vod.";

    @Override public void onCreate(Bundle args) {
        start();
    }

    private static void require(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }

    private static Object read(Object owner, String field) throws Exception {
        Field f = owner.getClass().getDeclaredField(field);
        f.setAccessible(true);
        return f.get(owner);
    }

    private void testCodec() throws Exception {
        Class<?> codec = Class.forName("sc.common.lib.Enc");
        Method enc = codec.getMethod("enc", String.class);
        Method dec = codec.getMethod("dec", String.class);
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        for (int length = 1; length <= 4096; length *= 2) {
            StringBuilder sample = new StringBuilder(length);
            for (int i = 0; i < length; ++i) sample.append((char)('!' + i * 37 % 90));
            String text = sample.toString();
            String hex = (String) enc.invoke(null, text);
            require(hex.length() == length * 2, "encoded length");
            require(text.equals(dec.invoke(null, hex)), "round trip " + length);
            for (int i = 0; i < hex.length(); i += 2)
                digest.update((byte) Integer.parseInt(hex.substring(i, i + 2), 16));
        }
        StringBuilder hash = new StringBuilder();
        for (byte b : digest.digest()) hash.append(String.format("%02x", b & 255));
        require(hash.toString().equals("1ed2c1b6b3b276fbe4a214d705effb26203c7ce64121a0af07cda683c537266d"),
                "ARM32 reference mismatch");
        for (String value : new String[]{"", "中文語音", "A\u0000B", "🎤"}) {
            require(value.equals(dec.invoke(null, enc.invoke(null, value))), "UTF round trip");
        }
        results.putString("codec", "8191 bytes matched ARM32, 17 round trips");
    }

    private void testSdk() throws Exception {
        Class<?> msc = Class.forName("com.iflytek.msc.MSC");
        require((Boolean) msc.getMethod("loadLibrary", String.class).invoke(null, "msc"), "MSC load");
        Class<?> info = Class.forName("com.iflytek.msc.MSCSessionInfo");
        Object session = info.getConstructor().newInstance();
        byte[] version = (byte[]) msc.getMethod("QMSPGetVersion", byte[].class, info)
                .invoke(null, "ver_msc".getBytes(StandardCharsets.US_ASCII), session);
        int error = info.getField("errorcode").getInt(session);
        require(error == 0 && version != null && version.length > 0, "MSC version error " + error);
        results.putString("mscVersion", new String(version, StandardCharsets.US_ASCII).trim());
    }

    private void testButton(Activity activity) throws Exception {
        Class<?> cfg = Class.forName(VOD + "speech.SpeechCfg");
        require("00000000".equals(cfg.getField("APP_ID").get(null)), "expected lab ID");
        Class<?> web = Class.forName(VOD + "websocket.WebManager");
        Object player = web.getConstructor(Context.class).newInstance(activity);
        Field status = web.getDeclaredField("mState");
        status.setAccessible(true);
        status.set(player, Class.forName(VOD + "websocket.Status").getField("CONNECTED").get(null));
        Class.forName(VOD + "MyApplication").getField("SUPPORT_SPEECH").setBoolean(null, true);
        Class<?> voice = Class.forName(VOD + "view.voice.VoiceButtonView");
        View button = (View) voice.getConstructor(Context.class).newInstance(activity);
        voice.getMethod("setActivity", Activity.class).invoke(button, activity);
        long now = SystemClock.uptimeMillis();
        MotionEvent press = MotionEvent.obtain(now, now, MotionEvent.ACTION_DOWN, 1, 1, 0);
        try {
            require(button.dispatchTouchEvent(press), "touch ignored");
        } finally {
            press.recycle();
        }
        Object manager = read(button, "mSpeechManager");
        require(manager != null, "manager unavailable");
        Object service = read(manager, "mSpeechSrv");
        require(read(service, "mSpeechUtility") != null, "MSC utility unavailable");
        Object wrapper = read(service, "mUnderstanderSpeech");
        recognizer = read(wrapper, "mUnderstander");
        require(recognizer != null, "speech instance unavailable");
        results.putString("mic", "ACTION_DOWN created speech manager, utility and understander");
    }

    private void testSession() throws Exception {
        Class<?> api = recognizer.getClass();
        Class<?> callback = Class.forName("com.iflytek.cloud.SpeechUnderstanderListener");
        Object listener = Proxy.newProxyInstance(callback.getClassLoader(), new Class<?>[]{callback},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "onError":
                            sdkError = (Integer) args[0].getClass().getMethod("getErrorCode").invoke(args[0]);
                            finished.countDown();
                            break;
                        case "onResult":
                            sdkError = 0;
                            finished.countDown();
                            break;
                        case "hashCode": return System.identityHashCode(proxy);
                        case "equals": return proxy == args[0];
                        case "toString": return "Offline speech probe";
                    }
                    return null;
                });
        Method parameter = api.getMethod("setParameter", String.class, String.class);
        require((Boolean) parameter.invoke(recognizer, "audio_source", "-1"), "external audio unavailable");
        int start = (Integer) api.getMethod("startUnderstanding", callback).invoke(recognizer, listener);
        results.putInt("sessionStart", start);
        if (start == 0) {
            try {
                byte[] silence = new byte[3200];
                int write = (Integer) api.getMethod("writeAudio", byte[].class, int.class, int.class)
                        .invoke(recognizer, silence, 0, silence.length);
                results.putInt("writeSilence", write);
                api.getMethod("stopUnderstanding").invoke(recognizer);
                if (finished.await(30, TimeUnit.SECONDS)) results.putInt("callbackCode", sdkError);
                else results.putString("callback", "timed out");
            } finally {
                api.getMethod("cancel").invoke(recognizer);
            }
        }
    }

    @Override public void onStart() {
        try {
            require(android.os.Process.is64Bit(), "expected ARM64 process");
            testCodec();
            testSdk();
            Activity activity = startActivitySync(new Intent(getTargetContext(), TestActivity.class)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            runOnMainSync(() -> {
                try { testButton(activity); }
                catch (Throwable e) { results.putString("error", android.util.Log.getStackTraceString(e)); }
            });
            SystemClock.sleep(1000);
            if (!results.containsKey("error")) testSession();
        } catch (Throwable e) {
            results.putString("error", android.util.Log.getStackTraceString(e));
        }
        finish(results.containsKey("error") ? Activity.RESULT_CANCELED : Activity.RESULT_OK, results);
    }
}
