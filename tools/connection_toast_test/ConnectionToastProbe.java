package lab.inandon.toasts;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Bundle;
import android.util.AttributeSet;
import android.view.View;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Exercise the pairing window's real button listeners with no player connected. */
public final class ConnectionToastProbe extends Instrumentation {
    private boolean baseline;
    private boolean prompts;
    private static final String APP = "com.ktv.phone.vod";

    @Override public void onCreate(Bundle args) {
        baseline = args != null && "true".equals(args.getString("baseline"));
        prompts = args != null && "true".equals(args.getString("prompts"));
        start();
    }

    private Class<?> target(String name) throws Exception {
        return getTargetContext().getClassLoader().loadClass(APP + "." + name);
    }

    private void checkClick(PopupWindow popup, String button, String expected) throws Exception {
        int id = getTargetContext().getResources().getIdentifier(button, "id", APP);
        View view = popup.getContentView().findViewById(id);
        if (!view.performClick()) throw new AssertionError("Missing click listener for " + button);
        Field toast = target("util.LogUtil").getDeclaredField("toast");
        toast.setAccessible(true);
        View toastView = ((Toast) toast.get(null)).getView();
        TextView message = toastView.findViewById(android.R.id.message);
        if (!expected.contentEquals(message.getText()))
            throw new AssertionError(button + " displayed " + message.getText());
    }

    private void checkPrompts(Activity activity, boolean english) throws Exception {
        Class<?> button = target("view.voice.VoiceButtonView");
        Method permission = button.getDeclaredMethod("microphonePermissionMessage");
        permission.setAccessible(true);
        Object message = permission.invoke(button.getConstructor(Context.class).newInstance(activity));
        String expected = english ? "Allow microphone access in Settings to use voice search."
                : "请去设置界面设置app录音权限";
        if (!expected.equals(message)) throw new AssertionError(message);

        Class<?> scanner = target("zxing.view.ViewfinderView");
        Object view = scanner.getConstructor(Context.class, AttributeSet.class).newInstance(activity, null);
        List<String> lines = new ArrayList<>();
        Canvas canvas = new Canvas() {
            @Override public void drawText(String text, float x, float y, Paint paint) {
                if (x < 0) throw new AssertionError("Clipped scanner hint: " + text);
                lines.add(text);
            }
        };
        Method draw = scanner.getDeclaredMethod("drawStatusText", Canvas.class, Rect.class, int.class);
        draw.setAccessible(true);
        draw.invoke(view, canvas, new Rect(0, 250, 480, 730), 480);
        List<String> hints = english ? Arrays.asList("Frame the QR code", "to scan it automatically.")
                : Arrays.asList("将二维码放入取景框内", "即可自动扫描");
        if (!hints.equals(lines)) throw new AssertionError(lines);

        Class<?> speech = target("activity.mainActivityView.MainSpeechViewManager");
        Object panel = speech.getMethod("getInstance").invoke(null);
        speech.getMethod("init").invoke(panel);
        String[] ids = {"speech_title", "speech_song1", "speech_song2", "speech_song3", "speech_song4"};
        String[] examples = {"Hold the mic and speak Mandarin", "Next song (qiē gē)",
                "Volume up (dà shēng)", "Mute (jìng yīn)", "Replay (chóng bō)"};
        for (int i = 0; i < ids.length; i++) {
            int id = activity.getResources().getIdentifier(ids[i], "id", APP);
            String text = ((TextView) activity.findViewById(id)).getText().toString();
            if (english ? !examples[i].equals(text) : !text.matches(".*[\\u4e00-\\u9fff].*"))
                throw new AssertionError(ids[i] + " displayed " + text);
        }
    }

    private void checkLanguages(Activity activity) throws Exception {
        PopupWindow popup = (PopupWindow) target("pop.popScanLink.PopupwindowScanLink")
                .getConstructor(Context.class).newInstance(activity);
        int input = activity.getResources().getIdentifier("scan_connectCode_et", "id", APP);
        ((TextView) popup.getContentView().findViewById(input)).setText("");
        Class<?> prefs = target("util.SharedPreferencesUtil");
        Method set = prefs.getMethod("setLangage_key", Context.class, String.class);
        Object saved = prefs.getMethod("getLangage_key", Context.class).invoke(null, activity);
        try {
            for (String language : new String[]{"en_us", "zh_cn", "en_us"}) {
                set.invoke(null, activity, language);
                boolean english = !baseline && "en_us".equals(language);
                if (prompts) checkPrompts(activity, english);
                checkClick(popup, "scan_syncData", english
                        ? "Scan the QR code on your karaoke machine to connect." : "请扫码连接点歌机");
                checkClick(popup, "scan_connectCode", english
                        ? "Invalid pairing code. Check the code and try again." : "连接码输入错误");
            }
        } finally {
            set.invoke(null, activity, saved);
        }
    }

    @Override public void onStart() {
        Bundle report = new Bundle();
        try {
            Activity activity = startActivitySync(new Intent().setClassName(APP, APP + ".activity.MainActivity")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            waitForIdleSync();
            runOnMainSync(() -> {
                try {
                    checkLanguages(activity);
                    report.putString("result", (prompts ? "Pairing, microphone, scanner and voice prompts" :
                            "Pairing buttons") + " passed for en_us, zh_cn, en_us");
                } catch (Throwable e) {
                    report.putString("error", android.util.Log.getStackTraceString(e));
                }
            });
        } catch (Throwable e) {
            report.putString("error", android.util.Log.getStackTraceString(e));
        }
        finish(report.containsKey("error") ? Activity.RESULT_CANCELED : Activity.RESULT_OK, report);
    }
}
