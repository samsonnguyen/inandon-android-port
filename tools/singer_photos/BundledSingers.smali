.class final Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/BundledSingers;
.super Ljava/lang/Object;

.field static final names:Ljava/util/Set;

.method static constructor <clinit>()V
    .locals 2

    :try_start
    invoke-static {}, Lcom/ktv/phone/vod/MyApplication;->getInstance()Lcom/ktv/phone/vod/MyApplication;
    move-result-object v0
    invoke-virtual {v0}, Landroid/content/Context;->getAssets()Landroid/content/res/AssetManager;
    move-result-object v0
    const-string v1, "singers"
    invoke-virtual {v0, v1}, Landroid/content/res/AssetManager;->list(Ljava/lang/String;)[Ljava/lang/String;
    move-result-object v0
    invoke-static {v0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;
    move-result-object v0
    new-instance v1, Ljava/util/HashSet;
    invoke-direct {v1, v0}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V
    :try_end
    .catch Ljava/io/IOException; {:try_start .. :try_end} :unavailable
    goto :ready

    :unavailable
    move-exception v0
    invoke-static {}, Ljava/util/Collections;->emptySet()Ljava/util/Set;
    move-result-object v1
    :ready
    sput-object v1, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/BundledSingers;->names:Ljava/util/Set;
    return-void
.end method


.method static bundledPhoto(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    sget-object v0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/BundledSingers;->names:Ljava/util/Set;
    invoke-interface {v0, p0}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z
    move-result v0
    if-eqz v0, :missing
    const-string v0, "file:///android_asset/singers/"
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    return-object v0

    :missing
    const/4 v0, 0x0
    return-object v0
.end method
