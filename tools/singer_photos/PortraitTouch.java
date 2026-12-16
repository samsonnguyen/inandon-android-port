package com.ktv.phone.vod.adapter.myPageAdapter.singer.baseAdapter;

import android.os.AsyncTask;
import com.squareup.picasso.Callback;
import java.io.File;

/** Picasso delivers memory hits synchronously, bypassing RequestHandler.load. */
final class PortraitTouch implements Callback, Runnable {
    private final File directory;
    private final String id, picture;
    boolean binding = true;

    PortraitTouch(File directory, String id, String picture) {
        this.directory = directory;
        this.id = id;
        this.picture = picture;
    }

    @Override public void onSuccess() {
        if (binding) AsyncTask.SERIAL_EXECUTOR.execute(this);
    }

    @Override public void onError() {}

    File localFile() {
        File file = CatalogPortrait.filename(picture) ? new File(directory, picture) : null;
        if ((file == null || !file.isFile()) && CatalogPortrait.filename(id))
            file = new File(directory, id + ".jpg");
        return file;
    }

    @Override public void run() {
        CatalogPortrait.CACHE.access(directory, localFile());
    }
}
