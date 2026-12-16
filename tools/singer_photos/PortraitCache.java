package com.ktv.phone.vod.adapter.myPageAdapter.singer.baseAdapter;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

/** One index per active private portrait directory. All calls run off the UI thread. */
final class PortraitCache {
    static final long LIMIT = 512L * 1024 * 1024;
    private final long limit;
    private final LinkedHashMap<File, Long> sizes = new LinkedHashMap<>(64, 0.75f, true);
    private File directory;
    private long bytes;
    private long stamp;

    PortraitCache(long limit) {
        this.limit = limit;
    }

    private static boolean portrait(File file) {
        String name = file.getName().toLowerCase(Locale.ROOT);
        return (name.endsWith(".jpg") || name.endsWith(".jpeg") || name.endsWith(".png")
                || name.endsWith(".webp")) && file.isFile();
    }

    private void index(File dir) {
        if (dir.equals(directory)) return;
        sizes.clear();
        bytes = 0;
        directory = null;
        File[] files = dir.listFiles();
        if (files == null) return;
        // Read each timestamp once. Preserve distinct entries with identical legacy mtimes.
        TreeMap<Long, ArrayList<File>> ordered = new TreeMap<>();
        for (File file : files) {
            if (!portrait(file)) continue;
            long time = file.lastModified();
            ArrayList<File> group = ordered.get(time);
            if (group == null) ordered.put(time, group = new ArrayList<>());
            group.add(file);
        }
        for (ArrayList<File> group : ordered.values())
            for (File file : group) record(file);
        directory = dir;
    }

    private void record(File file) {
        long size = file.length();
        Long old = sizes.put(file, size);
        bytes += size - (old == null ? 0 : old);
    }

    private void promote(File file) {
        record(file);
        // Persist access order for the next process. In-memory order also works on
        // filesystems with coarse timestamps or when setLastModified fails.
        stamp = Math.max(stamp + 1, System.currentTimeMillis());
        file.setLastModified(stamp);
    }

    private void trim() {
        Iterator<Map.Entry<File, Long>> oldest = sizes.entrySet().iterator();
        while (bytes > limit && oldest.hasNext()) {
            Map.Entry<File, Long> entry = oldest.next();
            File file = entry.getKey();
            if (file.delete() || !file.exists()) {
                bytes -= entry.getValue();
                oldest.remove();
            }
        }
    }

    synchronized void access(File dir, File file) {
        index(dir);
        if (file != null && dir.equals(file.getParentFile()) && portrait(file)) promote(file);
        trim();
    }

    synchronized void commit(File tmp, File target) throws IOException {
        if (tmp.length() > limit) return;
        index(target.getParentFile());
        // Serialize only publication and accounting, never the download or decode.
        if (!tmp.renameTo(target)) throw new IOException("Cannot cache portrait");
        promote(target);
        trim();
    }
}
