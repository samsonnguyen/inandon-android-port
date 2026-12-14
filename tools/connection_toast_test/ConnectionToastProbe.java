package lab.inandon.toasts;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Exercise the pairing window's real button listeners with no player connected. */
public final class ConnectionToastProbe extends Instrumentation {
    private boolean baseline;
    private static final String APP = "com.ktv.phone.vod";

    @Override public void onCreate(Bundle args) {
        baseline = args != null && "true".equals(args.getString("baseline"));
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
                    report.putString("result", "Both buttons passed for en_us, zh_cn, en_us");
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
