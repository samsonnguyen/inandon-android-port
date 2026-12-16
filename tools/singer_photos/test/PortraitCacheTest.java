package com.ktv.phone.vod.adapter.myPageAdapter.singer.baseAdapter;

import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/** Host checks for byte accounting, restart order, and concurrent Picasso workers. */
public final class PortraitCacheTest {
    private static File file(File dir, String name, long size, long time) throws Exception {
        File f = new File(dir, name);
        try (RandomAccessFile out = new RandomAccessFile(f, "rw")) {
            out.setLength(size);
        }
        require(f.setLastModified(time));
        return f;
    }

    private static void require(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    public static void main(String[] args) throws Exception {
        require(PortraitCache.LIMIT == 536870912L);
        File dir = Files.createTempDirectory("portrait-cache-").toFile();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            File a = file(dir, "a.jpg", 4, 10000);
            File b = file(dir, "b.JPG", 3, 20000);
            File c = file(dir, "c.jpeg", 3, 20000);
            File other = file(dir, "notes.txt", 100, 1000);
            File tmp = file(dir, "portrait-1.tmp", 6, 1000);
            new PortraitCache(10).access(dir, a);
            require(a.exists() && b.exists() && c.exists());
            PortraitCache cache = new PortraitCache(10);
            File d = new File(dir, "d.jpg");
            cache.commit(tmp, d);
            require(!b.exists() && !c.exists() && a.exists() && d.length() == 6);
            cache.commit(file(dir, "replace.tmp", 1, 30000), d);
            cache.commit(file(dir, "new.tmp", 5, 30000), b);
            require(a.exists() && b.exists() && d.length() == 1);
            File large = file(dir, "large.tmp", 11, 30000);
            cache.commit(large, d);
            require(large.exists() && d.length() == 1);
            new PortraitCache(4).access(dir, a);
            require(a.exists() && !b.exists() && !d.exists());

            PortraitCache parallel = new PortraitCache(12);
            Future<?>[] tasks = new Future<?>[64];
            for (int i = 0; i < tasks.length; i++) {
                int id = i;
                tasks[i] = pool.submit(() -> {
                    parallel.commit(file(dir, id + ".tmp", 3, 1000), new File(dir, id + ".jpg"));
                    return null;
                });
            }
            for (Future<?> f : tasks) f.get();
            require(dir.listFiles((parent, name) -> name.endsWith(".jpg")).length == 4);
            require(large.exists() && other.exists());
            System.out.println("Portrait LRU checks passed");
        } finally {
            pool.shutdownNow();
            for (File f : dir.listFiles()) f.delete();
            dir.delete();
        }
    }
}
