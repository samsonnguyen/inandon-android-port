.class final Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;
.super Ljava/lang/Object;


# static fields
.field static final LIMIT:J = 0x20000000L


# instance fields
.field private bytes:J

.field private directory:Ljava/io/File;

.field private final limit:J

.field private final sizes:Ljava/util/LinkedHashMap;
    .annotation system Ldalvik/annotation/Signature;
        value = {
            "Ljava/util/LinkedHashMap<",
            "Ljava/io/File;",
            "Ljava/lang/Long;",
            ">;"
        }
    .end annotation
.end field

.field private stamp:J


# direct methods
.method constructor <init>(J)V
    .registers 7

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/LinkedHashMap;

    const/high16 v1, 0x3f400000    # 0.75f

    const/4 v2, 0x1

    const/16 v3, 0x40

    invoke-direct {v0, v3, v1, v2}, Ljava/util/LinkedHashMap;-><init>(IFZ)V

    iput-object v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->sizes:Ljava/util/LinkedHashMap;

    iput-wide p1, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->limit:J

    return-void
.end method

.method private index(Ljava/io/File;)V
    .registers 10

    iget-object v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->directory:Ljava/io/File;

    invoke-virtual {p1, v0}, Ljava/io/File;->equals(Ljava/lang/Object;)Z

    move-result v0

    if-eqz v0, :cond_9

    return-void

    :cond_9
    iget-object v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->sizes:Ljava/util/LinkedHashMap;

    invoke-virtual {v0}, Ljava/util/LinkedHashMap;->clear()V

    const-wide/16 v0, 0x0

    iput-wide v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->bytes:J

    const/4 v0, 0x0

    iput-object v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->directory:Ljava/io/File;

    invoke-virtual {p1}, Ljava/io/File;->listFiles()[Ljava/io/File;

    move-result-object v0

    if-nez v0, :cond_1c

    return-void

    :cond_1c
    new-instance v1, Ljava/util/TreeMap;

    invoke-direct {v1}, Ljava/util/TreeMap;-><init>()V

    array-length v2, v0

    const/4 v3, 0x0

    :goto_23
    if-ge v3, v2, :cond_4f

    aget-object v4, v0, v3

    invoke-static {v4}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->portrait(Ljava/io/File;)Z

    move-result v5

    if-eqz v5, :cond_4c

    invoke-virtual {v4}, Ljava/io/File;->lastModified()J

    move-result-wide v5

    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v7

    invoke-virtual {v1, v7}, Ljava/util/TreeMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v7

    check-cast v7, Ljava/util/ArrayList;

    if-nez v7, :cond_49

    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v5

    new-instance v7, Ljava/util/ArrayList;

    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    invoke-virtual {v1, v5, v7}, Ljava/util/TreeMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    :cond_49
    invoke-virtual {v7, v4}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    :cond_4c
    add-int/lit8 v3, v3, 0x1

    goto :goto_23

    :cond_4f
    invoke-virtual {v1}, Ljava/util/TreeMap;->values()Ljava/util/Collection;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_57
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_78

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/util/ArrayList;

    invoke-virtual {v1}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    move-result-object v1

    :goto_67
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v2

    if-eqz v2, :cond_77

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/io/File;

    invoke-direct {p0, v2}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->record(Ljava/io/File;)V

    goto :goto_67

    :cond_77
    goto :goto_57

    :cond_78
    iput-object p1, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->directory:Ljava/io/File;

    return-void
.end method

.method private static portrait(Ljava/io/File;)Z
    .registers 3

    invoke-virtual {p0}, Ljava/io/File;->getName()Ljava/lang/String;

    move-result-object v0

    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    invoke-virtual {v0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    move-result-object v0

    const-string v1, ".jpg"

    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_2a

    const-string v1, ".jpeg"

    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_2a

    const-string v1, ".png"

    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v1

    if-nez v1, :cond_2a

    const-string v1, ".webp"

    invoke-virtual {v0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    move-result v0

    if-eqz v0, :cond_32

    :cond_2a
    invoke-virtual {p0}, Ljava/io/File;->isFile()Z

    move-result p0

    if-eqz p0, :cond_32

    const/4 p0, 0x1

    goto :goto_33

    :cond_32
    const/4 p0, 0x0

    :goto_33
    return p0
.end method

.method private promote(Ljava/io/File;)V
    .registers 6

    invoke-direct {p0, p1}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->record(Ljava/io/File;)V

    iget-wide v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->stamp:J

    const-wide/16 v2, 0x1

    add-long/2addr v0, v2

    invoke-static {}, Ljava/lang/System;->currentTimeMillis()J

    move-result-wide v2

    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->max(JJ)J

    move-result-wide v0

    iput-wide v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->stamp:J

    iget-wide v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->stamp:J

    invoke-virtual {p1, v0, v1}, Ljava/io/File;->setLastModified(J)Z

    return-void
.end method

.method private record(Ljava/io/File;)V
    .registers 8

    invoke-virtual {p1}, Ljava/io/File;->length()J

    move-result-wide v0

    iget-object v2, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->sizes:Ljava/util/LinkedHashMap;

    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    move-result-object v3

    invoke-virtual {v2, p1, v3}, Ljava/util/LinkedHashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object p1

    check-cast p1, Ljava/lang/Long;

    iget-wide v2, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->bytes:J

    if-nez p1, :cond_17

    const-wide/16 v4, 0x0

    goto :goto_1b

    :cond_17
    invoke-virtual {p1}, Ljava/lang/Long;->longValue()J

    move-result-wide v4

    :goto_1b
    sub-long/2addr v0, v4

    add-long/2addr v2, v0

    iput-wide v2, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->bytes:J

    return-void
.end method

.method private trim()V
    .registers 7

    iget-object v0, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->sizes:Ljava/util/LinkedHashMap;

    invoke-virtual {v0}, Ljava/util/LinkedHashMap;->entrySet()Ljava/util/Set;

    move-result-object v0

    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :goto_a
    iget-wide v1, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->bytes:J

    iget-wide v3, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->limit:J

    cmp-long v1, v1, v3

    if-lez v1, :cond_43

    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-eqz v1, :cond_43

    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/util/Map$Entry;

    invoke-interface {v1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    move-result-object v2

    check-cast v2, Ljava/io/File;

    invoke-virtual {v2}, Ljava/io/File;->delete()Z

    move-result v3

    if-nez v3, :cond_30

    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    move-result v2

    if-nez v2, :cond_42

    :cond_30
    iget-wide v2, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->bytes:J

    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    move-result-object v1

    check-cast v1, Ljava/lang/Long;

    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    move-result-wide v4

    sub-long/2addr v2, v4

    iput-wide v2, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->bytes:J

    invoke-interface {v0}, Ljava/util/Iterator;->remove()V

    :cond_42
    goto :goto_a

    :cond_43
    return-void
.end method


# virtual methods
.method declared-synchronized access(Ljava/io/File;Ljava/io/File;)V
    .registers 4

    monitor-enter p0

    :try_start_1
    invoke-direct {p0, p1}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->index(Ljava/io/File;)V

    if-eqz p2, :cond_19

    invoke-virtual {p2}, Ljava/io/File;->getParentFile()Ljava/io/File;

    move-result-object v0

    invoke-virtual {p1, v0}, Ljava/io/File;->equals(Ljava/lang/Object;)Z

    move-result p1

    if-eqz p1, :cond_19

    invoke-static {p2}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->portrait(Ljava/io/File;)Z

    move-result p1

    if-eqz p1, :cond_19

    invoke-direct {p0, p2}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->promote(Ljava/io/File;)V

    :cond_19
    invoke-direct {p0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->trim()V
    :try_end_1c
    .catchall {:try_start_1 .. :try_end_1c} :catchall_20

    monitor-exit p0

    return-void

    :goto_1e
    :try_start_1e
    monitor-exit p0
    :try_end_1f
    .catchall {:try_start_1e .. :try_end_1f} :catchall_20

    throw p1

    :catchall_20
    move-exception p1

    goto :goto_1e
.end method

.method declared-synchronized commit(Ljava/io/File;Ljava/io/File;)V
    .registers 7
    .annotation system Ldalvik/annotation/Throws;
        value = {
            Ljava/io/IOException;
        }
    .end annotation

    monitor-enter p0

    :try_start_1
    invoke-virtual {p1}, Ljava/io/File;->length()J

    move-result-wide v0

    iget-wide v2, p0, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->limit:J

    cmp-long v0, v0, v2

    if-gtz v0, :cond_1e

    invoke-virtual {p2}, Ljava/io/File;->getParentFile()Ljava/io/File;

    move-result-object v0

    invoke-direct {p0, v0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->index(Ljava/io/File;)V

    invoke-virtual {p1, p2}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    move-result p1

    if-eqz p1, :cond_20

    invoke-direct {p0, p2}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->promote(Ljava/io/File;)V

    invoke-direct {p0}, Lcom/ktv/phone/vod/adapter/myPageAdapter/singer/baseAdapter/PortraitCache;->trim()V
    :try_end_1e
    .catchall {:try_start_1 .. :try_end_1e} :catchall_2a

    :cond_1e
    monitor-exit p0

    return-void

    :cond_20
    :try_start_20
    new-instance p1, Ljava/io/IOException;

    const-string p2, "Cannot cache portrait"

    invoke-direct {p1, p2}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    throw p1

    :goto_28
    monitor-exit p0
    :try_end_29
    .catchall {:try_start_20 .. :try_end_29} :catchall_2a

    throw p1

    :catchall_2a
    move-exception p1

    goto :goto_28
.end method
