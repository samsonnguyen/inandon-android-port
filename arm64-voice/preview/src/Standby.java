package org.inandon.voice;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager.LayoutParams;
import com.ktv.phone.vod.util.LogUtil;

/** A window-local, tap-to-resume curtain. Never changes Android's display settings. */
public final class Standby extends View {
    private static final String TAG = "inandon.display.standby";
    private static final int[] SECONDS = {0, 30, 60, 120, 300};
    private final Activity activity;
    private final SharedPreferences prefs;
    private final Runnable timeout = this::dim;
    private final ViewTreeObserver.OnWindowFocusChangeListener focusListener = this::focus;
    private int seconds;
    private float previousBrightness;
    private boolean keepingAwake;

    private Standby(Activity host) {
        super(host);
        activity = host;
        prefs = host.getSharedPreferences("display", Context.MODE_PRIVATE);
        seconds = prefs.getInt("standbySeconds", 60);
        setTag(TAG);
        setBackgroundColor(Color.BLACK);
        setVisibility(GONE);
        setClickable(true);
        setContentDescription(LogUtil.usesEnglish(host) ? "Tap to resume" : "轻触唤醒");
        setOnClickListener(v -> resumeDisplay());
    }

    public static void install(Activity host) {
        ViewGroup decor = (ViewGroup)host.getWindow().getDecorView();
        decor.addView(new Standby(host), ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
    }

    private static Standby find(Activity host) {
        return host.getWindow().getDecorView().findViewWithTag(TAG);
    }

    public static void interaction(Activity host) {
        Standby curtain = find(host);
        if (curtain != null && curtain.getVisibility() != VISIBLE) curtain.schedule();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        getViewTreeObserver().addOnWindowFocusChangeListener(focusListener);
        focus(hasWindowFocus());
    }

    @Override protected void onDetachedFromWindow() {
        getViewTreeObserver().removeOnWindowFocusChangeListener(focusListener);
        stop();
        super.onDetachedFromWindow();
    }

    private void focus(boolean active) {
        if (!active || seconds == 0) {
            stop();
            return;
        }
        Window window = activity.getWindow();
        if ((window.getAttributes().flags & LayoutParams.FLAG_KEEP_SCREEN_ON) == 0) {
            keepingAwake = true;
            window.addFlags(LayoutParams.FLAG_KEEP_SCREEN_ON);
        }
        schedule();
    }

    private void schedule() {
        removeCallbacks(timeout);
        if (seconds > 0 && hasWindowFocus() && isAttachedToWindow() && getVisibility() != VISIBLE)
            postDelayed(timeout, seconds * 1000L);
    }

    private void stop() {
        removeCallbacks(timeout);
        if (keepingAwake) {
            activity.getWindow().clearFlags(LayoutParams.FLAG_KEEP_SCREEN_ON);
            keepingAwake = false;
        }
        restore();
    }

    private void dim() {
        if (!isAttachedToWindow() || !hasWindowFocus() || seconds == 0 || activity.isFinishing()) return;
        Window window = activity.getWindow();
        LayoutParams params = window.getAttributes();
        previousBrightness = params.screenBrightness;
        bringToFront();
        setVisibility(VISIBLE);
        params.screenBrightness = 0.01f;
        window.setAttributes(params);
    }

    private void restore() {
        if (getVisibility() != VISIBLE) return;
        Window window = activity.getWindow();
        LayoutParams params = window.getAttributes();
        params.screenBrightness = previousBrightness;
        window.setAttributes(params);
        setVisibility(GONE);
    }

    private void resumeDisplay() {
        restore();
        schedule();
    }

    @Override public boolean onTouchEvent(MotionEvent event) {
        // Own the complete gesture, including a second pointer or a swipe.
        if (event.getActionMasked() == MotionEvent.ACTION_UP) performClick();
        return true;
    }

    static void settings(Activity host) {
        Standby curtain = find(host);
        if (curtain == null) return;
        boolean en = LogUtil.usesEnglish(host);
        String[] choices = en ? new String[]{"Off · Android timeout", "30 seconds", "1 minute", "2 minutes", "5 minutes"}
                : new String[]{"关闭 · 使用系统超时", "30 秒", "1 分钟", "2 分钟", "5 分钟"};
        int selected = 2;
        for (int i = 0; i < SECONDS.length; ++i) if (SECONDS[i] == curtain.seconds) selected = i;
        new AlertDialog.Builder(host)
            .setTitle(en ? "Standby · Tap to resume" : "待机时间 · 轻触唤醒")
            .setSingleChoiceItems(choices, selected, null)
            .setPositiveButton(en ? "Save" : "保存", (dialog, which) -> {
                int index = ((AlertDialog)dialog).getListView().getCheckedItemPosition();
                curtain.seconds = SECONDS[index];
                curtain.prefs.edit().putInt("standbySeconds", curtain.seconds).apply();
            })
            .setNegativeButton(en ? "Cancel" : "取消", null)
            .show();
    }
}
