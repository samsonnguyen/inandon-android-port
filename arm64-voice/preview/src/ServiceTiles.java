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
            // QM has a single row. Make space below it for both settings.
            int extra = height * 2;
            menu.setHeight(menu.getHeight() + extra);
            View bg = grid.findViewById(0x7f0701b7);
            if (bg != null && bg.getLayoutParams().height > 0) bg.getLayoutParams().height += extra;
        }
        boolean en = LogUtil.usesEnglish(activity);
        for (int i = 0; i < 2; i++) {
            boolean voice = i == 0;
            String title = voice ? (en ? "Voice settings" : "语音设置") : (en ? "Display settings" : "显示设置");
            LinearLayout tile = new LinearLayout(activity);
            tile.setOrientation(LinearLayout.VERTICAL);
            tile.setTag(voice ? "voice.settings" : "display.settings");
            tile.setContentDescription(title);
            tile.setFocusable(true);
            tile.setOnClickListener(v -> {
                menu.dismiss();
                if (voice) Voice.settings(activity);
                else Standby.settings(activity);
            });
            ImageView icon = voice ? new ImageView(activity) : new DisplayIcon(activity);
            if (voice) {
                Drawable source = record.getDrawable();
                if (source != null && source.getConstantState() != null)
                    icon.setImageDrawable(source.getConstantState().newDrawable(activity.getResources()));
                else icon.setImageResource(0x7f0600be);
                icon.setScaleType(record.getScaleType());
            }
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

    /** White monitor outline in the same style as the adjacent Service icons. */
    private static final class DisplayIcon extends ImageView {
        private final Paint pen = new Paint(Paint.ANTI_ALIAS_FLAG);
        DisplayIcon(Activity host) {
            super(host);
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
            canvas.drawRoundRect(-12, -9, 12, 6, 1.5f, 1.5f, pen);
            canvas.drawLine(0, 6, 0, 10, pen);
            canvas.drawLine(-5, 10, 5, 10, pen);
            canvas.restore();
        }
    }
}
