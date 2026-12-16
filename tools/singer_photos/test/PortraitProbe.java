package lab.inandon.photos;

import android.app.Instrumentation;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

/** Exercise the installed singer adapter and compare each tile with its expected JPEG. */
public final class PortraitProbe extends Instrumentation {
    private static final String[] IDS = {
        "500335", "300021", "600411", "300091", "300155", "106045", "901897", "900021"
    };
    private static final String APP = "com.ktv.phone.vod";
    // Optional live run compares the new downloads with independent photos saved by the
    // stock app in a previous player session. The automated fixture has no such dependency.
    private static final String[] LIVE_IDS = {
        "901897", "102926", "95053515", "95000645", "903154", "903158", "901888", "107755"
    };
    private final Bitmap[] expected = new Bitmap[IDS.length];
    private final ImageView[] images = new ImageView[IDS.length];
    private final List<Object> singers = new ArrayList<>();
    private boolean baseline;
    private boolean httpFixture;
    private String remoteCase;
    private Object adapterInstance;
    private Class<?> app;
    private File directory;

    @Override public void onCreate(Bundle args) {
        baseline = args != null && "true".equals(args.getString("baseline"));
        httpFixture = args != null && "true".equals(args.getString("httpFixture"));
        remoteCase = args == null ? null : args.getString("remote");
        start();
    }

    private Class<?> target(String name) throws ClassNotFoundException {
        return getTargetContext().getClassLoader().loadClass(APP + "." + name);
    }

    private int id(String type, String name) {
        return getTargetContext().getResources().getIdentifier(name, type, APP);
    }

    private void bind(boolean kjb) throws Exception {
        Context context = getTargetContext();
        app.getField("isKjb").setBoolean(null, kjb);
        Class<?> adapter = target("adapter.myPageAdapter.singer.baseAdapter.SingerBaseAdapterClock");
        if (adapterInstance == null || remoteCase == null) {
            View grid = LayoutInflater.from(context).inflate(id("layout", "page_singer_grid"), null);
            adapterInstance = adapter.getConstructor(Context.class, View.class).newInstance(context, grid);
            for (int i = 0; i < images.length; i++)
                images[i] = grid.findViewById(id("id", "singer_img" + i));
        }
        adapter.getMethod("updateData", List.class).invoke(adapterInstance, singers);
    }

    private int visible() {
        int count = 0;
        for (int i = 0; i < images.length; i++) {
            Drawable drawable = images[i].getDrawable();
            if (drawable instanceof BitmapDrawable &&
                    expected[i].sameAs(((BitmapDrawable) drawable).getBitmap())) count++;
        }
        return count;
    }

    private long startPage(boolean kjb) throws Exception {
        Throwable[] error = {null};
        long start = SystemClock.elapsedRealtime();
        runOnMainSync(() -> {
            try { bind(kjb); } catch (Throwable e) { error[0] = e; }
        });
        if (error[0] != null) throw new RuntimeException(error[0]);
        return start;
    }

    private String check(boolean kjb, int goal) throws Exception {
        long start = startPage(kjb);
        int[] count = {0};
        do {
            runOnMainSync(() -> count[0] = visible());
            if (count[0] == goal && goal > 0) break;
            SystemClock.sleep(35);
        } while (SystemClock.elapsedRealtime() - start < 2000);
        if (count[0] != goal) {
            StringBuilder missing = new StringBuilder();
            runOnMainSync(() -> {
                for (int i = 0; i < images.length; i++) {
                    Drawable tile = images[i].getDrawable();
                    if (!(tile instanceof BitmapDrawable) ||
                            !expected[i].sameAs(((BitmapDrawable) tile).getBitmap()))
                        missing.append(" ").append(IDS[i]).append("=").append(tile);
                }
            });
            throw new AssertionError("expected " + goal + " matching tiles, saw " + count[0] + missing.toString());
        }
        return count[0] + "/8 at " + (SystemClock.elapsedRealtime() - start) + " ms";
    }

    private String remotePage() throws Exception {
        boolean offline = "offline".equals(remoteCase);
        if (!"vendor".equals(remoteCase)) app.getField("DATA_URL").set(null, "http://127.0.0.1:18766/");
        app.getField("isDownloadRes").setBoolean(null, !offline);
        if (!offline && directory.list().length != 0) throw new AssertionError("expected empty test cache");
        boolean lru = "lru".equals(remoteCase);
        File recent = new File(directory, "probe-0.jpg");
        File cold = new File(directory, "old.jpg");
        long limit = 512L * 1024 * 1024;
        if (lru) {
            // Fill a private fixture directory with two entries exactly at the cap.
            // Loading tile zero should save the older entry from eviction.
            try (InputStream in = getTargetContext().getAssets().open("singers/" + IDS[0] + ".jpg");
                 FileOutputStream out = new FileOutputStream(recent)) {
                byte[] buf = new byte[8192];
                for (int n; (n = in.read(buf)) != -1;) out.write(buf, 0, n);
            }
            try (RandomAccessFile sparse = new RandomAccessFile(cold, "rw")) {
                sparse.setLength(limit - recent.length());
            }
            if (!recent.setLastModified(1000000) || !cold.setLastModified(2000000))
                throw new AssertionError("could not seed access order");
        }
        long start = startPage(false);
        long first = -1;
        int[] shown = {0};
        boolean recycled = "recycle".equals(remoteCase);
        if (recycled) {
            SystemClock.sleep(80);
            java.util.Collections.reverse(singers);
            java.util.Collections.reverse(java.util.Arrays.asList(expected));
            startPage(false);
        }
        do {
            runOnMainSync(() -> shown[0] = visible());
            long elapsed = SystemClock.elapsedRealtime() - start;
            if (shown[0] > 0 && first < 0) first = elapsed;
            if (shown[0] == 8 && !baseline) {
                String times = "first " + first + " ms, all eight " + elapsed + " ms";
                if (!lru) return times;
                long total = 0;
                for (File file : directory.listFiles()) total += file.length();
                if (cold.exists() || !recent.isFile() || total > limit || directory.list().length != 8)
                    throw new AssertionError("LRU eviction failed");
                long before = recent.lastModified();
                startPage(false);
                long deadline = SystemClock.elapsedRealtime() + 3000;
                while (recent.lastModified() <= before && SystemClock.elapsedRealtime() < deadline)
                    SystemClock.sleep(30);
                if (recent.lastModified() <= before) throw new AssertionError("memory hit did not touch disk");
                return times + ", LRU eviction and memory hit OK, " + total + " bytes";
            }
            if (baseline && directory.listFiles((dir, name) -> name.endsWith(".jpg")).length == 8) {
                return "all downloaded " + elapsed + " ms; visible before rebind " + shown[0] + "; rebind " + check(false, 8);
            }
            SystemClock.sleep(20);
        } while (SystemClock.elapsedRealtime() - start < ("vendor".equals(remoteCase) ? 60000 : 12000));
        throw new AssertionError("remote tiles displayed " + shown[0] + ", files " + directory.list().length);
    }

    @Override public void onStart() {
        Bundle result = new Bundle();
        int status = 0;
        try {
            Context ctx = getTargetContext();
            Class<?> picasso = ctx.getClassLoader().loadClass("com.squareup.picasso.Picasso");
            Object loader = picasso.getMethod("with", Context.class).invoke(null, ctx);
            picasso.getMethod("setLoggingEnabled", boolean.class).invoke(loader, true);
            File portraitRoot = new File((String) target("MyApplication").getField("SINGER_PICTURE_PATH").get(null));
            directory = new File(portraitRoot.getParentFile(), remoteCase == null ? "portrait-probe-" + System.nanoTime()
                    : "portrait-test-" + ("offline".equals(remoteCase) ? "cold" : remoteCase));
            if (!directory.isDirectory() && !directory.mkdir()) throw new IllegalStateException("test directory creation failed");
            app = target("MyApplication");
            app.getField("SINGER_PICTURE_PATH").set(null, directory.getPath() + "/");
            app.getField("KARAOKETYPEQM").setBoolean(null, false);
            app.getField("isDownloadRes").setBoolean(null, false);
            Class<?> singer = target("entity.Ksinger");
            for (int i = 0; i < IDS.length; i++) {
                Object row = singer.getConstructor().newInstance();
                String rowId = remoteCase == null ? IDS[i] : ("vendor".equals(remoteCase) ? LIVE_IDS[i] : "probe-" + i);
                singer.getMethod("setID", String.class).invoke(row, rowId);
                singer.getMethod("setName", String.class).invoke(row, IDS[i]);
                singer.getMethod("setPicture", String.class).invoke(row, rowId + ".jpg");
                singer.getMethod("setNationality", String.class).invoke(row, "1");
                singers.add(row);
                // Tile six has no bundled portrait. Give it a known disk fixture in the second pass.
                String asset = i == 6 ? (remoteCase == null ? IDS[0] : "100021") : IDS[i];
                try (InputStream in = "vendor".equals(remoteCase)
                        ? new java.io.FileInputStream(new File(portraitRoot, rowId + ".jpg"))
                        : ctx.getAssets().open("singers/" + asset + ".jpg")) {
                    expected[i] = BitmapFactory.decodeStream(in);
                }
            }
            if (remoteCase != null) {
                result.putString("stream", remotePage());
                status = -1;
                return;
            }
            String cold = check(false, baseline ? 0 : 7);
            if (directory.list().length != 0) throw new AssertionError("unexpected file in empty cache");
            File fixture = new File(directory, IDS[6] + ".jpg");
            if (httpFixture) {
                app.getField("DATA_URL").set(null, "http://127.0.0.1:18766/");
                app.getField("isDownloadRes").setBoolean(null, true);
                check(false, 8);
                long deadline = SystemClock.elapsedRealtime() + 10000;
                while (!fixture.isFile() && SystemClock.elapsedRealtime() < deadline) SystemClock.sleep(50);
                if (!fixture.isFile()) throw new AssertionError("download did not reach the portrait directory");
            } else try (InputStream in = ctx.getAssets().open("singers/" + IDS[0] + ".jpg");
                 FileOutputStream out = new FileOutputStream(fixture)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            }
            String disk = check(false, baseline ? 1 : 8);
            String kjb = baseline ? "skipped" : check(true, 8);
            result.putString("stream", "Empty cache " + cold + "; disk fallback " + disk + "; KJB " + kjb);
            status = -1;
        } catch (Throwable failure) {
            result.putString("stream", android.util.Log.getStackTraceString(failure));
        } finally {
            if (directory != null && !("cold".equals(remoteCase) && status == -1)) {
                for (int i = 0; i < IDS.length; i++) new File(directory, "probe-" + i + ".jpg").delete();
                if ("lru".equals(remoteCase)) new File(directory, "old.jpg").delete();
                if ("vendor".equals(remoteCase))
                    for (String id : LIVE_IDS) new File(directory, id + ".jpg").delete();
                new File(directory, IDS[6] + ".jpg").delete();
                directory.delete();
            }
            finish(status, result);
        }
    }
}
