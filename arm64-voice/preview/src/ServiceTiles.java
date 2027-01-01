package org.inandon.voice;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Drawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import com.ktv.phone.vod.util.LogUtil;

/** Extend the vendor Service grid using its own scaled row and column measurements. */
public final class ServiceTiles {
    private static final int RECORD = 0x7f07036b, CLOUD = 0x7f070373;

    public static void add(PopupWindow menu, Activity activity) {
        View content = menu.getContentView();
        if (!(content instanceof RelativeLayout) || content.findViewWithTag("voice.settings") != null) return;
        RelativeLayout grid = (RelativeLayout)content;
        ImageView record = grid.findViewById(RECORD);
        TextView label = grid.findViewById(RECORD + 1);
        if (record == null || label == null) return;
        View cloud = grid.findViewById(CLOUD);
        int width = record.getLayoutParams().width;
        int height = record.getLayoutParams().height;
        if (width <= 0 || height <= 0) return;
        if (cloud == null) {
            // QM has a single row. Make space below it for the additional tiles.
            int extra = height * 2;
            menu.setHeight(menu.getHeight() + extra);
            View bg = grid.findViewById(0x7f0701b7);
            if (bg != null && bg.getLayoutParams().height > 0) bg.getLayoutParams().height += extra;
        }
        boolean en = LogUtil.usesEnglish(activity);
        String[] titles = en ? new String[]{"Voice settings", "Display settings", "Exit"}
                : new String[]{"语音设置", "显示设置", "退出"};
        String[] tags = {"voice.settings", "display.settings", "app.exit"};
        Runnable[] actions = {() -> Voice.settings(activity), () -> Standby.settings(activity), () -> {
            Voice.endSession();
            activity.finishAndRemoveTask();
        }};
        for (int i = 0; i < titles.length; i++) {
            String title = titles[i];
            Runnable action = actions[i];
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setTag(tags[i]);
            tile.setContentDescription(title);
            tile.setFocusable(true);
            tile.setOnClickListener(v -> {
                menu.dismiss();
                action.run();
            });
            ImageView icon;
            if (i == 0) {
                icon = new ImageView(activity);
                Drawable source = record.getDrawable();
                if (source != null && source.getConstantState() != null)
                    icon.setImageDrawable(source.getConstantState().newDrawable(activity.getResources()));
                else icon.setImageResource(0x7f0600be);
                icon.setScaleType(record.getScaleType());
            } else icon = new ServiceIcon(activity, i == 2);
            tile.addView(icon, width, height);
            TextView text = new TextView(activity);
            text.setText(title);
            text.setGravity(Gravity.CENTER);
            text.setTypeface(label.getTypeface());
            text.setTextColor(label.getTextColors());
            text.setTextSize(TypedValue.COMPLEX_UNIT_PX, label.getTextSize());
            text.setSingleLine();
            float measured = text.getPaint().measureText(title);
            if (measured > width - 4) text.setTextScaleX((width - 4) / measured);
            LinearLayout.LayoutParams caption = new LinearLayout.LayoutParams(width,
                    Math.max(width / 3, label.getLineHeight() + 2));
            caption.topMargin = ((RelativeLayout.LayoutParams)label.getLayoutParams()).topMargin;
            tile.addView(text, caption);
            RelativeLayout.LayoutParams position = new RelativeLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT);
            if (cloud != null) {
                position.addRule(RelativeLayout.ALIGN_TOP, CLOUD);
                position.addRule(RelativeLayout.RIGHT_OF, CLOUD);
                position.leftMargin = width * i;
            } else {
                position.addRule(RelativeLayout.BELOW, RECORD);
                position.addRule(RelativeLayout.ALIGN_LEFT, RECORD + 2 * i);
                position.topMargin = height;
            }
            grid.addView(tile, position);
        }
    }

    /** White outlines in the same style as the adjacent Service icons. */
    private static final class ServiceIcon extends ImageView {
        private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final boolean exit;
        ServiceIcon(Activity host, boolean exit) {
            super(host);
            this.exit = exit;
            pen.setColor(Color.WHITE);
            pen.setStyle(Paint.Style.STROKE);
            pen.setStrokeJoin(Paint.Join.ROUND);
            pen.setStrokeCap(Paint.Cap.ROUND);
            pen.setStrokeWidth(2);
        }
        @Override protected void onDraw(Canvas canvas) {
            float scale = getHeight() / 26f;
            canvas.save();
            canvas.translate(getWidth() / 2f, getHeight() / 2f);
            canvas.scale(scale, scale);
            if (exit) {
                canvas.drawLine(1, -10, -9, -10, pen);
                canvas.drawLine(-9, -10, -9, 10, pen);
                canvas.drawLine(-9, 10, 1, 10, pen);
                canvas.drawLine(-2, 0, 11, 0, pen);
                canvas.drawLine(6, -5, 11, 0, pen);
                canvas.drawLine(6, 5, 11, 0, pen);
            } else {
                canvas.drawRoundRect(-12, -9, 12, 6, 1.5f, 1.5f, pen);
                canvas.drawLine(0, 6, 0, 10, pen);
                canvas.drawLine(-5, 10, 5, 10, pen);
            }
            canvas.restore();
        }
    }
}
