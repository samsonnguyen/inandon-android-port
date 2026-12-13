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
import java.util.ArrayList;
import java.util.List;

/** Exercise the installed singer adapter and compare each tile with its expected JPEG. */
public final class PortraitProbe extends Instrumentation {
    private static final String[] IDS = {
        "500335", "300021", "600411", "300091", "300155", "106045", "901897", "900021"
    };
    private static final String APP = "com.ktv.phone.vod";
    private final Bitmap[] expected = new Bitmap[IDS.length];
    private final ImageView[] images = new ImageView[IDS.length];
    private final List<Object> singers = new ArrayList<>();
    private boolean baseline;
    private boolean httpFixture;
    private Class<?> app;
    private File directory;

    @Override public void onCreate(Bundle args) {
        baseline = args != null && "true".equals(args.getString("baseline"));
        httpFixture = args != null && "true".equals(args.getString("httpFixture"));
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
        View grid = LayoutInflater.from(context).inflate(id("layout", "page_singer_grid"), null);
        Class<?> adapter = target("adapter.myPageAdapter.singer.baseAdapter.SingerBaseAdapterClock");
        Object instance = adapter.getConstructor(Context.class, View.class).newInstance(context, grid);
        for (int i = 0; i < images.length; i++)
            images[i] = grid.findViewById(id("id", "singer_img" + i));
        adapter.getMethod("updateData", List.class).invoke(instance, singers);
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

    private String check(boolean kjb, int goal) throws Exception {
        Throwable[] error = {null};
        long start = SystemClock.elapsedRealtime();
        runOnMainSync(() -> {
            try { bind(kjb); } catch (Throwable e) { error[0] = e; }
        });
        if (error[0] != null) throw new RuntimeException(error[0]);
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

    @Override public void onStart() {
        Bundle result = new Bundle();
        try {
            Context ctx = getTargetContext();
            Class<?> picasso = ctx.getClassLoader().loadClass("com.squareup.picasso.Picasso");
            Object loader = picasso.getMethod("with", Context.class).invoke(null, ctx);
            picasso.getMethod("setLoggingEnabled", boolean.class).invoke(loader, true);
            File portraitRoot = new File((String) target("MyApplication").getField("SINGER_PICTURE_PATH").get(null));
            directory = new File(portraitRoot.getParentFile(), "portrait-probe-" + System.nanoTime());
            if (!directory.mkdir()) throw new IllegalStateException("test directory creation failed");
            app = target("MyApplication");
            app.getField("SINGER_PICTURE_PATH").set(null, directory.getPath() + "/");
            app.getField("KARAOKETYPEQM").setBoolean(null, false);
            app.getField("isDownloadRes").setBoolean(null, false);
            Class<?> singer = target("entity.Ksinger");
            for (int i = 0; i < IDS.length; i++) {
                Object row = singer.getConstructor().newInstance();
                singer.getMethod("setID", String.class).invoke(row, IDS[i]);
                singer.getMethod("setName", String.class).invoke(row, IDS[i]);
                singer.getMethod("setPicture", String.class).invoke(row, IDS[i] + ".jpg");
                singer.getMethod("setNationality", String.class).invoke(row, "1");
                singers.add(row);
                // Tile six has no bundled portrait. Give it a known disk fixture in the second pass.
                String asset = i == 6 ? IDS[0] : IDS[i];
                try (InputStream in = ctx.getAssets().open("singers/" + asset + ".jpg")) {
                    expected[i] = BitmapFactory.decodeStream(in);
                }
            }
            String cold = check(false, baseline ? 0 : 7);
            if (directory.list().length != 0) throw new AssertionError("unexpected file in empty cache");
            File fixture = new File(directory, IDS[6] + ".jpg");
            if (httpFixture) {
                app.getField("DATA_URL").set(null, "http://127.0.0.1:18766/");
                app.getField("isDownloadRes").setBoolean(null, true);
                check(false, 7);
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
            finish(-1, result);
        } catch (Throwable failure) {
            result.putString("stream", android.util.Log.getStackTraceString(failure));
            finish(0, result);
        } finally {
            if (directory != null) {
                new File(directory, IDS[6] + ".jpg").delete();
                directory.delete();
            }
        }
    }
}
