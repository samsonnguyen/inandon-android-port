package org.inandon.ui;

import android.graphics.Rect;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.PopupWindow;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

/** Dimensions and resource IDs refer to the pinned 2.36 layouts. */
public final class PanelLayout {
    private PanelLayout() {}

    public static void service(PopupWindow popup) {
        View root = popup.getContentView();
        for (int id = 0x7f070364; id <= 0x7f070374; id += 2) {
            TextView label = root.findViewById(id);
            if (label == null) continue;
            ViewGroup.LayoutParams lp = label.getLayoutParams();
            if (lp.width <= 0) continue;
            // The stock skin scales WRAP_CONTENT into MATCH_PARENT on narrow screens.
            lp.height = Math.max(lp.width / 3, label.getLineHeight() + 2);
            label.setGravity(Gravity.CENTER);
            label.setLayoutParams(lp);
            fit(label, lp.width, label.getTextSize());
        }
    }

    private static void fit(TextView label, int width, float size) {
        label.setSingleLine();
        label.setTextSize(TypedValue.COMPLEX_UNIT_PX, size);
        float measured = label.getPaint().measureText(label.getText().toString());
        if (measured > width - 6 && width > 6)
            label.setTextSize(TypedValue.COMPLEX_UNIT_PX, size * (width - 6) / measured);
    }

    public static void control(PopupWindow popup, View anchor) {
        ViewGroup root = (ViewGroup)popup.getContentView();
        if (root instanceof FrameLayout) return;
        // pop_control is an absolute pixel layout. The close icon ends at x=1380,
        // beyond the 1362px background. Keep all child hit targets in this space.
        Rect bounds = new Rect();
        anchor.getWindowVisibleDisplayFrame(bounds);
        int width = Math.min(anchor.getWidth(), bounds.width());
        int height = Math.min(anchor.getHeight(), bounds.height());
        if (width <= 0 || height <= 0) return;
        float scale = Math.min(width * .97f / 1380f, height * .95f / 700f);
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (!(child instanceof TextView)) continue;
            int id = child.getId();
            if (id == 0x7f070088) continue;
            ViewGroup.LayoutParams lp = child.getLayoutParams();
            // Center the heading and both column labels in the original pixel grid.
            if (id == 0x7f0700a8) lp.width = 1282;
            if (id == 0x7f0700a3 || id == 0x7f07008a) {
                ((ViewGroup.MarginLayoutParams)lp).leftMargin = id == 0x7f0700a3 ? 240 : 915;
                ((TextView)child).setGravity(Gravity.CENTER);
            }
            int size = id == 0x7f0700a8 ? 40 : (id == 0x7f07008a || id == 0x7f0700a3 ? 30 : 28);
            fit((TextView)child, lp.width, size);
        }
        RadioGroup lights = root.findViewById(0x7f070089);
        // Preserve the original eight buttons, IDs and listeners. Their XML uses
        // negative margins that depend on the drawable density of the device.
        for (int i = 0; i < lights.getChildCount(); i++) {
            View child = lights.getChildAt(i);
            boolean icon = child instanceof RadioButton;
            RadioGroup.LayoutParams lp = (RadioGroup.LayoutParams)child.getLayoutParams();
            lp.width = icon ? 110 : 150;
            lp.height = icon ? 110 : 50;
            int col = i / 4;
            int row = i / 2 % 2;
            lp.leftMargin = col * 150 + (icon ? 20 : 0);
            lp.topMargin = !icon ? 0 : row == 1 ? 30 : col == 0 ? 0 : -350;
            child.setLayoutParams(lp);
            if (!icon) fit((TextView)child, lp.width, 28);
        }
        FrameLayout frame = new FrameLayout(root.getContext());
        frame.addView(root, new FrameLayout.LayoutParams(1380, 700, Gravity.TOP | Gravity.LEFT));
        root.setPivotX(0);
        root.setPivotY(0);
        root.setScaleX(scale);
        root.setScaleY(scale);
        popup.setContentView(frame);
        popup.setWidth((int)Math.ceil(1380 * scale));
        popup.setHeight((int)Math.ceil(700 * scale));
    }
}
