.class public final Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;
.super Lcom/squareup/picasso/RequestHandler;


# static fields
.field static final CACHE:Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;

.field private static final SCHEME:Ljava/lang/String; = "inandon-portrait"


# direct methods
.method static constructor <clinit>()V
    .registers 3

    new-instance v0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;

    const-wide/32 v1, 0x20000000

    invoke-direct {v0, v1, v2}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;-><init>(J)V

    sput-object v0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->CACHE:Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;

    return-void
.end method

.method public constructor <init>()V
    .registers 1

    invoke-direct {p0}, Lcom/squareup/picasso/RequestHandler;-><init>()V

    return-void
.end method

.method public static bind(Landroid/widget/ImageView;Lcom/ktv/phone/vod/entity/Ksinger;I)V
    .registers 9

    if-nez p0, :cond_3

    return-void

    :cond_3
    invoke-virtual {p1}, Lcom/ktv/phone/vod/entity/Ksinger;->getPicture()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/BundledSingers;->bundledPhoto(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v1

    invoke-virtual {p0}, Landroid/widget/ImageView;->getContext()Landroid/content/Context;

    move-result-object v2

    invoke-static {v2}, Lcom/squareup/picasso/Picasso;->with(Landroid/content/Context;)Lcom/squareup/picasso/Picasso;

    move-result-object v2

    const/4 v3, 0x0

    invoke-virtual {p0, v3}, Landroid/widget/ImageView;->setVisibility(I)V

    if-eqz v1, :cond_29

    invoke-virtual {v2, v1}, Lcom/squareup/picasso/Picasso;->load(Ljava/lang/String;)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p2}, Lcom/squareup/picasso/RequestCreator;->placeholder(I)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p2}, Lcom/squareup/picasso/RequestCreator;->error(I)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p0}, Lcom/squareup/picasso/RequestCreator;->into(Landroid/widget/ImageView;)V

    return-void

    :cond_29
    new-instance v1, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;

    new-instance v4, Ljava/io/File;

    sget-object v5, Lcom/ktv/phone/vod/MyApplication;->SINGER_PICTURE_PATH:Ljava/lang/String;

    invoke-direct {v4, v5}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    invoke-virtual {p1}, Lcom/ktv/phone/vod/entity/Ksinger;->getID()Ljava/lang/String;

    move-result-object v5

    invoke-direct {v1, v4, v5, v0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;-><init>(Ljava/io/File;Ljava/lang/String;Ljava/lang/String;)V

    sget-boolean v4, Lcom/ktv/phone/vod/MyApplication;->isDownloadRes:Z

    if-nez v4, :cond_61

    invoke-virtual {v1}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->localFile()Ljava/io/File;

    move-result-object p1

    if-eqz p1, :cond_59

    invoke-virtual {p1}, Ljava/io/File;->isFile()Z

    move-result v0

    if-eqz v0, :cond_59

    invoke-virtual {v2, p1}, Lcom/squareup/picasso/Picasso;->load(Ljava/io/File;)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p2}, Lcom/squareup/picasso/RequestCreator;->placeholder(I)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p2}, Lcom/squareup/picasso/RequestCreator;->error(I)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p0, v1}, Lcom/squareup/picasso/RequestCreator;->into(Landroid/widget/ImageView;Lcom/squareup/picasso/Callback;)V

    goto :goto_60

    :cond_59
    invoke-virtual {v2, p2}, Lcom/squareup/picasso/Picasso;->load(I)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p0}, Lcom/squareup/picasso/RequestCreator;->into(Landroid/widget/ImageView;)V

    :goto_60
    return-void

    :cond_61
    invoke-virtual {p1}, Lcom/ktv/phone/vod/entity/Ksinger;->getID()Ljava/lang/String;

    move-result-object p1

    invoke-static {p1, v0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->key(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;

    move-result-object p1

    invoke-virtual {v2, p1}, Lcom/squareup/picasso/Picasso;->load(Landroid/net/Uri;)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p2}, Lcom/squareup/picasso/RequestCreator;->placeholder(I)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p2}, Lcom/squareup/picasso/RequestCreator;->error(I)Lcom/squareup/picasso/RequestCreator;

    move-result-object p1

    invoke-virtual {p1, p0, v1}, Lcom/squareup/picasso/RequestCreator;->into(Landroid/widget/ImageView;Lcom/squareup/picasso/Callback;)V

    iput-boolean v3, v1, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->binding:Z

    return-void
.end method

.method private static cached(Ljava/io/File;)Landroid/graphics/Bitmap;
    .registers 2

    invoke-virtual {p0}, Ljava/io/File;->isFile()Z

    move-result v0

    if-eqz v0, :cond_f

    invoke-virtual {p0}, Ljava/io/File;->toString()Ljava/lang/String;

    move-result-object p0

    invoke-static {p0}, Landroid/graphics/BitmapFactory;->decodeFile(Ljava/lang/String;)Landroid/graphics/Bitmap;

    move-result-object p0

    goto :goto_10

    :cond_f
    const/4 p0, 0x0

    :goto_10
    return-object p0
.end method

.method static filename(Ljava/lang/String;)Z
    .registers 3

    const/4 v0, 0x0

    if-eqz p0, :cond_30

    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    move-result v1

    if-nez v1, :cond_30

    const-string v1, "."

    invoke-virtual {p0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_30

    const-string v1, ".."

    invoke-virtual {p0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result v1

    if-nez v1, :cond_30

    const/16 v1, 0x2f

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(I)I

    move-result v1

    if-gez v1, :cond_30

    const/16 v1, 0x5c

    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(I)I

    move-result v1

    if-gez v1, :cond_30

    invoke-virtual {p0, v0}, Ljava/lang/String;->indexOf(I)I

    move-result p0

    if-gez p0, :cond_30

    const/4 v0, 0x1

    :cond_30
    return v0
.end method

.method private static key(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri;
    .registers 4

    new-instance v0, Landroid/net/Uri$Builder;

    invoke-direct {v0}, Landroid/net/Uri$Builder;-><init>()V

    const-string v1, "inandon-portrait"

    invoke-virtual {v0, v1}, Landroid/net/Uri$Builder;->scheme(Ljava/lang/String;)Landroid/net/Uri$Builder;

    move-result-object v0

    const-string v1, "catalog"

    invoke-virtual {v0, v1}, Landroid/net/Uri$Builder;->authority(Ljava/lang/String;)Landroid/net/Uri$Builder;

    move-result-object v0

    const-string v1, ""

    if-nez p0, :cond_16

    move-object p0, v1

    :cond_16
    invoke-virtual {v0, p0}, Landroid/net/Uri$Builder;->appendPath(Ljava/lang/String;)Landroid/net/Uri$Builder;

    move-result-object p0

    if-nez p1, :cond_1d

    move-object p1, v1

    :cond_1d
    const-string v0, "picture"

    invoke-virtual {p0, v0, p1}, Landroid/net/Uri$Builder;->appendQueryParameter(Ljava/lang/String;Ljava/lang/String;)Landroid/net/Uri$Builder;

    move-result-object p0

    invoke-virtual {p0}, Landroid/net/Uri$Builder;->build()Landroid/net/Uri;

    move-result-object p0

    return-object p0
.end method


# virtual methods
.method public canHandleRequest(Lcom/squareup/picasso/Request;)Z
    .registers 3

    iget-object p1, p1, Lcom/squareup/picasso/Request;->uri:Landroid/net/Uri;

    invoke-virtual {p1}, Landroid/net/Uri;->getScheme()Ljava/lang/String;

    move-result-object p1

    const-string v0, "inandon-portrait"

    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    move-result p1

    return p1
.end method

.method public load(Lcom/squareup/picasso/Request;I)Lcom/squareup/picasso/RequestHandler$Result;
    .registers 10
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/io/IOException;
        }
    .end annotation

    new-instance p2, Ljava/io/File;

    sget-object v0, Lcom/ktv/phone/vod/MyApplication;->SINGER_PICTURE_PATH:Ljava/lang/String;

    invoke-direct {p2, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    iget-object v0, p1, Lcom/squareup/picasso/Request;->uri:Landroid/net/Uri;

    const-string v1, "picture"

    invoke-virtual {v0, v1}, Landroid/net/Uri;->getQueryParameter(Ljava/lang/String;)Ljava/lang/String;

    move-result-object v0

    iget-object p1, p1, Lcom/squareup/picasso/Request;->uri:Landroid/net/Uri;

    invoke-virtual {p1}, Landroid/net/Uri;->getPathSegments()Ljava/util/List;

    move-result-object p1

    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    move-result v1

    const/4 v2, 0x0

    if-eqz v1, :cond_1f

    const-string p1, ""

    goto :goto_25

    :cond_1f
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/String;

    :goto_25
    invoke-static {v0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->filename(Ljava/lang/String;)Z

    move-result v1

    const/4 v3, 0x0

    if-eqz v1, :cond_32

    new-instance v1, Ljava/io/File;

    invoke-direct {v1, p2, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    goto :goto_33

    :cond_32
    move-object v1, v3

    :goto_33
    if-nez v1, :cond_37

    move-object v0, v3

    goto :goto_3b

    :cond_37
    invoke-static {v1}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->cached(Ljava/io/File;)Landroid/graphics/Bitmap;

    move-result-object v0

    :goto_3b
    invoke-static {p1}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->filename(Ljava/lang/String;)Z

    move-result v4

    const-string v5, ".jpg"

    if-eqz v4, :cond_5a

    new-instance v4, Ljava/io/File;

    new-instance v6, Ljava/lang/StringBuilder;

    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    invoke-virtual {v6, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v6

    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v6

    invoke-direct {v4, p2, v6}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    goto :goto_5b

    :cond_5a
    move-object v4, v3

    :goto_5b
    if-nez v0, :cond_6a

    if-eqz v4, :cond_6a

    invoke-virtual {v4, v1}, Ljava/io/File;->equals(Ljava/lang/Object;)Z

    move-result v6

    if-nez v6, :cond_6a

    invoke-static {v4}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->cached(Ljava/io/File;)Landroid/graphics/Bitmap;

    move-result-object v0

    move-object v1, v4

    :cond_6a
    sget-object v6, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->CACHE:Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;

    if-eqz v0, :cond_6f

    move-object v3, v1

    :cond_6f
    invoke-virtual {v6, p2, v3}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->access(Ljava/io/File;Ljava/io/File;)V

    if-eqz v0, :cond_7c

    new-instance p1, Lcom/squareup/picasso/RequestHandler$Result;

    sget-object p2, Lcom/squareup/picasso/Picasso$LoadedFrom;->DISK:Lcom/squareup/picasso/Picasso$LoadedFrom;

    invoke-direct {p1, v0, p2}, Lcom/squareup/picasso/RequestHandler$Result;-><init>(Landroid/graphics/Bitmap;Lcom/squareup/picasso/Picasso$LoadedFrom;)V

    return-object p1

    :cond_7c
    if-eqz v4, :cond_168

    sget-boolean v0, Lcom/ktv/phone/vod/MyApplication;->isDownloadRes:Z

    if-eqz v0, :cond_160

    invoke-virtual {p2}, Ljava/io/File;->isDirectory()Z

    move-result v0

    if-nez v0, :cond_9c

    invoke-virtual {p2}, Ljava/io/File;->mkdirs()Z

    move-result v0

    if-nez v0, :cond_9c

    invoke-virtual {p2}, Ljava/io/File;->isDirectory()Z

    move-result v0

    if-nez v0, :cond_9c

    new-instance p1, Ljava/io/IOException;

    const-string p2, "Cannot create portrait directory"

    invoke-direct {p1, p2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw p1

    :cond_9c
    new-instance v0, Ljava/net/URL;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    sget-object v3, Lcom/ktv/phone/vod/MyApplication;->DATA_URL:Ljava/lang/String;

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    const-string v3, "picture/singer/"

    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-static {p1}, Landroid/net/Uri;->encode(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    invoke-virtual {v1, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object p1

    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object p1

    invoke-direct {v0, p1}, Ljava/net/URL;-><init>(Ljava/lang/String;)V

    invoke-virtual {v0}, Ljava/net/URL;->openConnection()Ljava/net/URLConnection;

    move-result-object p1

    check-cast p1, Ljava/net/HttpURLConnection;

    const/16 v0, 0x2710

    invoke-virtual {p1, v0}, Ljava/net/HttpURLConnection;->setConnectTimeout(I)V

    invoke-virtual {p1, v0}, Ljava/net/HttpURLConnection;->setReadTimeout(I)V

    const-string v0, "portrait-"

    const-string v1, ".tmp"

    invoke-static {v0, v1, p2}, Ljava/io/File;->createTempFile(Ljava/lang/String;Ljava/lang/String;Ljava/io/File;)Ljava/io/File;

    move-result-object p2

    :try_start_d8
    invoke-virtual {p1}, Ljava/net/HttpURLConnection;->getResponseCode()I

    move-result v0

    const/16 v1, 0xc8

    if-ne v0, v1, :cond_13b

    invoke-virtual {p1}, Ljava/net/HttpURLConnection;->getInputStream()Ljava/io/InputStream;

    move-result-object v0
    :try_end_e4
    .catchall {:try_start_d8 .. :try_end_e4} :catchall_158

    :try_start_e4
    new-instance v1, Ljava/io/FileOutputStream;

    invoke-direct {v1, p2}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_e9
    .catchall {:try_start_e4 .. :try_end_e9} :catchall_12f

    const/16 v3, 0x2000

    :try_start_eb
    new-array v3, v3, [B

    :goto_ed
    invoke-virtual {v0, v3}, Ljava/io/InputStream;->read([B)I

    move-result v5

    const/4 v6, -0x1

    if-eq v5, v6, :cond_f8

    invoke-virtual {v1, v3, v2, v5}, Ljava/io/FileOutputStream;->write([BII)V
    :try_end_f7
    .catchall {:try_start_eb .. :try_end_f7} :catchall_125

    goto :goto_ed

    :cond_f8
    :try_start_f8
    invoke-virtual {v1}, Ljava/io/FileOutputStream;->close()V
    :try_end_fb
    .catchall {:try_start_f8 .. :try_end_fb} :catchall_12f

    if-eqz v0, :cond_100

    :try_start_fd
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V

    :cond_100
    invoke-virtual {p2}, Ljava/io/File;->toString()Ljava/lang/String;

    move-result-object v0

    invoke-static {v0}, Landroid/graphics/BitmapFactory;->decodeFile(Ljava/lang/String;)Landroid/graphics/Bitmap;

    move-result-object v0

    if-eqz v0, :cond_11d

    sget-object v1, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->CACHE:Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;

    invoke-virtual {v1, p2, v4}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->commit(Ljava/io/File;Ljava/io/File;)V

    new-instance v1, Lcom/squareup/picasso/RequestHandler$Result;

    sget-object v2, Lcom/squareup/picasso/Picasso$LoadedFrom;->NETWORK:Lcom/squareup/picasso/Picasso$LoadedFrom;

    invoke-direct {v1, v0, v2}, Lcom/squareup/picasso/RequestHandler$Result;-><init>(Landroid/graphics/Bitmap;Lcom/squareup/picasso/Picasso$LoadedFrom;)V
    :try_end_116
    .catchall {:try_start_fd .. :try_end_116} :catchall_158

    invoke-virtual {p1}, Ljava/net/HttpURLConnection;->disconnect()V

    invoke-virtual {p2}, Ljava/io/File;->delete()Z

    return-object v1

    :cond_11d
    :try_start_11d
    new-instance v0, Ljava/io/IOException;

    const-string v1, "Invalid portrait image"

    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_125
    .catchall {:try_start_11d .. :try_end_125} :catchall_158

    :catchall_125
    move-exception v2

    :try_start_126
    invoke-virtual {v1}, Ljava/io/FileOutputStream;->close()V
    :try_end_129
    .catchall {:try_start_126 .. :try_end_129} :catchall_12a

    goto :goto_12e

    :catchall_12a
    move-exception v1

    :try_start_12b
    invoke-virtual {v2, v1}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :goto_12e
    throw v2
    :try_end_12f
    .catchall {:try_start_12b .. :try_end_12f} :catchall_12f

    :catchall_12f
    move-exception v1

    if-eqz v0, :cond_13a

    :try_start_132
    invoke-virtual {v0}, Ljava/io/InputStream;->close()V
    :try_end_135
    .catchall {:try_start_132 .. :try_end_135} :catchall_136

    goto :goto_13a

    :catchall_136
    move-exception v0

    :try_start_137
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    :cond_13a
    :goto_13a
    throw v1

    :cond_13b
    new-instance v0, Ljava/io/IOException;

    new-instance v1, Ljava/lang/StringBuilder;

    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    const-string v2, "Portrait HTTP status "

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {p1}, Ljava/net/HttpURLConnection;->getResponseCode()I

    move-result v2

    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    move-result-object v1

    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v1

    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw v0
    :try_end_158
    .catchall {:try_start_137 .. :try_end_158} :catchall_158

    :catchall_158
    move-exception v0

    invoke-virtual {p1}, Ljava/net/HttpURLConnection;->disconnect()V

    invoke-virtual {p2}, Ljava/io/File;->delete()Z

    throw v0

    :cond_160
    new-instance p1, Ljava/io/IOException;

    const-string p2, "Portrait downloads disabled"

    invoke-direct {p1, p2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw p1

    :cond_168
    new-instance p1, Ljava/io/IOException;

    const-string p2, "Missing singer ID"

    invoke-direct {p1, p2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw p1
.end method
