.class final Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;
.super Ljava/lang/Object;

# interfaces
.implements Lcom/squareup/picasso/Callback;
.implements Ljava/lang/Runnable;


# instance fields
.field binding:Z

.field private final directory:Ljava/io/File;

.field private final id:Ljava/lang/String;

.field private final picture:Ljava/lang/String;


# direct methods
.method constructor <init>(Ljava/io/File;Ljava/lang/String;Ljava/lang/String;)V
    .registers 5

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x1

    iput-boolean v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->binding:Z

    iput-object p1, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->directory:Ljava/io/File;

    iput-object p2, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->id:Ljava/lang/String;

    iput-object p3, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->picture:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method localFile()Ljava/io/File;
    .registers 5

    iget-object v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->picture:Ljava/lang/String;

    invoke-static {v0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->filename(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_12

    new-instance v0, Ljava/io/File;

    iget-object v1, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->directory:Ljava/io/File;

    iget-object v2, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->picture:Ljava/lang/String;

    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    goto :goto_13

    :cond_12
    const/4 v0, 0x0

    :goto_13
    if-eqz v0, :cond_1b

    invoke-virtual {v0}, Ljava/io/File;->isFile()Z

    move-result v1

    if-nez v1, :cond_3f

    :cond_1b
    iget-object v1, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->id:Ljava/lang/String;

    invoke-static {v1}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->filename(Ljava/lang/String;)Z

    move-result v1

    if-eqz v1, :cond_3f

    new-instance v0, Ljava/io/File;

    iget-object v1, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->directory:Ljava/io/File;

    new-instance v2, Ljava/lang/StringBuilder;

    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    iget-object v3, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->id:Ljava/lang/String;

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    const-string v3, ".jpg"

    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    move-result-object v2

    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    move-result-object v2

    invoke-direct {v0, v1, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    :cond_3f
    return-object v0
.end method

.method public onError()V
    .registers 1

    return-void
.end method

.method public onSuccess()V
    .registers 2

    iget-boolean v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->binding:Z

    if-eqz v0, :cond_9

    sget-object v0, Landroid/os/AsyncTask;->SERIAL_EXECUTOR:Ljava/util/concurrent/Executor;

    invoke-interface {v0, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    :cond_9
    return-void
.end method

.method public run()V
    .registers 4

    sget-object v0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/CatalogPortrait;->CACHE:Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;

    iget-object v1, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->directory:Ljava/io/File;

    invoke-virtual {p0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitTouch;->localFile()Ljava/io/File;

    move-result-object v2

    invoke-virtual {v0, v1, v2}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->access(Ljava/io/File;Ljava/io/File;)V

    return-void
.end method
