"""Hooks for the verified 2.36 singer -> song navigation path."""


def install(hook):
    vod = "Lcom/ktv/phone/vod/"
    frag = vod + "fragment/song/FragSong"
    pager = vod + "view/slideView/SingerListView;"
    adapter = vod + "adapter/myPageAdapter/song/"
    loading = "Lorg/inandon/voice/SongLoading;"
    song = "fragment/song/FragSong"
    group = "Landroid/view/ViewGroup;"
    query = "Lsc/ktv/external/db/SongQuery;"
    pending = f"{frag};->pendingCount:{frag}$10;"

    hook(song, ".field private isInit:Z", f".field pendingCount:{frag}$10;\n\n")
    # The pager normally rebinds its three existing pages in place. Reset it
    # before the count request so old callbacks can only bind detached rows.
    hook(song, f"    iput-object v3, v2, {query}->singer:Ljava/lang/String;", f"""
    const/4 v4, 0x0
    iput-object v4, v0, {pending}
    iget-object v4, v0, {frag};->mSingerListView:{pager}
    if-eqz v4, :no_song_pager
    iget-object v5, v0, {frag};->viewPagerAdapter:{adapter}SongPageAdapter;
    if-eqz v5, :no_song_pager
    invoke-virtual {{v4, v5}}, {pager}->setAdapter({vod}view/slideView/LtViewPager$Adapter;)V
    invoke-static {{v4}}, {loading}->begin({group})V
    :no_song_pager
""")
    hook(song, f"    invoke-virtual {{v0, v1, v2}}, {vod}dao/KsongDao;->getKsongNum(",
         f"    iput-object v2, p0, {pending}\n")
    hook(song + "$10$1", f"    iget-object v0, v0, {frag}$10;->this$0:{frag};", f"""
    iget-object v1, v0, {frag}$10;->this$0:{frag};
    iget-object v1, v1, {pending}
    if-eq v1, v0, :current_count
    return-void
    :current_count
""")
    hook(song, f"    invoke-direct {{p0, p1}}, {frag};->setSongViewVisible(I)V",
         f"    iget-object v0, p0, {frag};->mSingerListView:{pager}\n"
         f"    invoke-static {{v0}}, {loading}->cancel({group})V\n"
         "    const/4 v0, 0x0\n"
         f"    iput-object v0, p0, {pending}\n")
    # Even zero-count searches create a page. Watch its own binder, not a
    # neighboring page's prefetch, and cover synchronous cache hits too.
    path = "adapter/myPageAdapter/song/"
    hook(path + "SongPageAdapterClock",
         f"    invoke-direct {{p0, v2, p1}}, {adapter}SongPageAdapterClock;->updateSongData(",
         f"    iget-object v3, p0, {adapter}SongPageAdapterClock;->mSingerListView:{pager}\n"
         f"    invoke-static {{v3, v2, p1, v1}}, {loading}->watch({group}Ljava/lang/Object;ILandroid/view/View;)V\n")
    hook(path + "baseAdapter/SongMusicBaseAdapterClock", '    const-string p1, "updateSongData end"',
         f"    invoke-static {{p0}}, {loading}->bound(Ljava/lang/Object;)V\n")

    # A prefetch from the previous singer must not populate the shared cache.
    hook("dao/KsongDao$6", f"    iget v3, v3, {query}->startIndex:I\n\n    invoke-virtual {{p1, v3, v4}},", f"""
    invoke-virtual {{p1, v3}}, {vod}entity/EntityCache;->isSameQuery(Lsc/ktv/external/db/BaseQuery;)Z
    move-result v5
    if-nez v5, :current_songs
    return-void
    :current_songs
""")
