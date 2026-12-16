package org.inandon.voice;

import android.content.Context;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.security.*;
import java.util.concurrent.*;

final class Offline implements Transcriber {
    private static final String SHA256 = "818710568da3ca15689e31a743197b520007872ff9576237bda97bd1b469c3d7";
    private static final ScheduledExecutorService CLEANUP = Executors.newSingleThreadScheduledExecutor();
    private static Future<?> idle;
    private static native byte[] decode(String path, short[] pcm, int language);
    private static native void unload();
    private final Context app;
    private volatile boolean canceled;

    Offline(Context context) { app = context.getApplicationContext(); }
    @Override public void cancel() { canceled = true; }

    private File model() throws IOException {
        File path = new File(app.getNoBackupFilesDir(), "tiny-" + SHA256 + ".bin");
        if (path.length() == 32152673L) return path;
        File tmp = File.createTempFile("model", ".tmp", app.getNoBackupFilesDir());
        try {
            MessageDigest hash = MessageDigest.getInstance("SHA-256");
            try (InputStream in = app.getAssets().open("voice/tiny.bin");
                 OutputStream out = new FileOutputStream(tmp)) {
                byte[] bytes = new byte[65536];
                for (int n; (n = in.read(bytes)) != -1;) {
                    hash.update(bytes, 0, n);
                    out.write(bytes, 0, n);
                }
            }
            StringBuilder digest = new StringBuilder();
            for (byte b : hash.digest()) digest.append(String.format("%02x", b & 255));
            if (!SHA256.contentEquals(digest) || !tmp.renameTo(path)) throw new IOException("model");
            return path;
        } catch (NoSuchAlgorithmException e) {
            throw new IOException("model");
        } finally { tmp.delete(); }
    }

    @Override public String transcribe(short[] pcm, int language) throws IOException {
        synchronized (Offline.class) {
            if (canceled) throw new InterruptedIOException();
            System.loadLibrary("inandon_voice");
            if (idle != null) idle.cancel(false);
            try {
                byte[] text = decode(model().getPath(), pcm, language);
                if (text == null) throw new IOException("model");
                return new String(text, StandardCharsets.UTF_8).trim();
            } finally {
                idle = CLEANUP.schedule(() -> {
                    synchronized (Offline.class) { unload(); }
                }, 60, TimeUnit.SECONDS);
            }
        }
    }
}
