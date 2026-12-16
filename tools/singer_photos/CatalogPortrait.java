package com.ktv.phone.vod.adapter.myPageAdapter.singer.baseAdapter;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.view.View;
import android.widget.ImageView;
import com.ktv.phone.vod.MyApplication;
import com.ktv.phone.vod.entity.Ksinger;
import com.squareup.picasso.Picasso;
import com.squareup.picasso.Picasso.LoadedFrom;
import com.squareup.picasso.Request;
import com.squareup.picasso.RequestHandler;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/** Picasso runs this handler on its bounded image worker pool. */
public final class CatalogPortrait extends RequestHandler {
    private static final String SCHEME = "inandon-portrait";
    static final PortraitCache CACHE = new PortraitCache(PortraitCache.LIMIT);

    private static Uri key(String id, String picture) {
        return new Uri.Builder().scheme(SCHEME).authority("catalog")
                .appendPath(id == null ? "" : id)
                .appendQueryParameter("picture", picture == null ? "" : picture).build();
    }

    public static void bind(ImageView tile, Ksinger singer, int fallback) {
        if (tile == null) return;
        String picture = singer.getPicture();
        String asset = BundledSingers.bundledPhoto(picture);
        Picasso loader = Picasso.with(tile.getContext());
        tile.setVisibility(View.VISIBLE);
        if (asset != null) {
            loader.load(asset).placeholder(fallback).error(fallback).into(tile);
            return;
        }
        PortraitTouch touch = new PortraitTouch(new File(MyApplication.SINGER_PICTURE_PATH),
                singer.getID(), picture);
        // Never join a stale download or a pending offline miss when the mode changes.
        if (!MyApplication.isDownloadRes) {
            File local = touch.localFile();
            if (local != null && local.isFile())
                loader.load(local).placeholder(fallback).error(fallback).into(tile, touch);
            else
                loader.load(fallback).into(tile);
            return;
        }
        loader.load(key(singer.getID(), picture)).placeholder(fallback).error(fallback).into(tile, touch);
        touch.binding = false;
    }

    @Override public boolean canHandleRequest(Request request) {
        return SCHEME.equals(request.uri.getScheme());
    }

    static boolean filename(String name) {
        return name != null && !name.isEmpty() && !name.equals(".") && !name.equals("..")
                && name.indexOf('/') < 0 && name.indexOf('\\') < 0 && name.indexOf(0) < 0;
    }

    private static Bitmap cached(File path) {
        return path.isFile() ? BitmapFactory.decodeFile(path.toString()) : null;
    }

    @Override public Result load(Request request, int networkPolicy) throws IOException {
        File directory = new File(MyApplication.SINGER_PICTURE_PATH);
        String picture = request.uri.getQueryParameter("picture");
        List<String> parts = request.uri.getPathSegments();
        String id = parts.isEmpty() ? "" : parts.get(0);
        File legacy = filename(picture) ? new File(directory, picture) : null;
        Bitmap bitmap = legacy == null ? null : cached(legacy);
        File target = filename(id) ? new File(directory, id + ".jpg") : null;
        File hit = legacy;
        if (bitmap == null && target != null && !target.equals(legacy)) {
            bitmap = cached(target);
            hit = target;
        }
        CACHE.access(directory, bitmap == null ? null : hit);
        if (bitmap != null) return new Result(bitmap, LoadedFrom.DISK);
        if (target == null) throw new IOException("Missing singer ID");
        if (!MyApplication.isDownloadRes) throw new IOException("Portrait downloads disabled");
        if (!directory.isDirectory() && !directory.mkdirs() && !directory.isDirectory())
            throw new IOException("Cannot create portrait directory");

        URL url = new URL(MyApplication.DATA_URL + "picture/singer/" + Uri.encode(id) + ".jpg");
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setConnectTimeout(10000);
        connection.setReadTimeout(10000);
        File tmp = File.createTempFile("portrait-", ".tmp", directory);
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK)
                throw new IOException("Portrait HTTP status " + connection.getResponseCode());
            try (InputStream in = connection.getInputStream(); FileOutputStream out = new FileOutputStream(tmp)) {
                byte[] buffer = new byte[8192];
                for (int n; (n = in.read(buffer)) != -1; ) out.write(buffer, 0, n);
            }
            bitmap = BitmapFactory.decodeFile(tmp.toString());
            if (bitmap == null) throw new IOException("Invalid portrait image");
            // The temporary file is in the same directory. Readers see only a complete JPEG.
            CACHE.commit(tmp, target);
            return new Result(bitmap, LoadedFrom.NETWORK);
        } finally {
            connection.disconnect();
            tmp.delete();
        }
    }
}
