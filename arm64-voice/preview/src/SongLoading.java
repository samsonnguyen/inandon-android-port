package org.inandon.voice;

import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import java.lang.ref.WeakReference;

/** Main-thread only. The song pager survives navigation between singers. */
public final class SongLoading implements Runnable, View.OnLayoutChangeListener {
    private static WeakReference<SongLoading> active = new WeakReference<>(null);
    private final ViewGroup pager;
    private final ProgressBar spinner;
    private Object firstPage;
    private View content;

    private SongLoading(ViewGroup pager) {
        this.pager = pager;
        spinner = new ProgressBar(pager.getContext());
        spinner.setIndeterminate(true);
        pager.getOverlay().add(spinner);
        pager.addOnLayoutChangeListener(this);
        center();
        pager.postDelayed(this, 15000);
    }

    public static void begin(ViewGroup pager) {
        SongLoading previous = active.get();
        if (previous != null) previous.run();
        active = new WeakReference<>(new SongLoading(pager));
    }

    public static void watch(ViewGroup pager, Object rows, int page, View content) {
        SongLoading load = active.get();
        if (load == null || load.pager != pager || page != 0) return;
        load.firstPage = rows;
        load.content = content;
        content.setVisibility(View.INVISIBLE);
    }

    public static void bound(Object rows) {
        SongLoading load = active.get();
        if (load != null && load.firstPage == rows) load.run();
    }

    public static void cancel(ViewGroup pager) {
        SongLoading load = active.get();
        if (load != null && load.pager == pager) load.run();
    }

    private void center() {
        int size = Math.round(48 * pager.getResources().getDisplayMetrics().density);
        int spec = View.MeasureSpec.makeMeasureSpec(size, View.MeasureSpec.EXACTLY);
        spinner.measure(spec, spec);
        int x = (pager.getWidth() - size) / 2;
        int y = (pager.getHeight() - size) / 2;
        spinner.layout(x, y, x + size, y + size);
    }

    @Override public void onLayoutChange(View v, int l, int t, int r, int b,
            int oldL, int oldT, int oldR, int oldB) {
        center();
    }

    @Override public void run() {
        if (content != null) content.setVisibility(View.VISIBLE);
        pager.removeCallbacks(this);
        pager.removeOnLayoutChangeListener(this);
        pager.getOverlay().remove(spinner);
        if (active.get() == this) active.clear();
    }
}
