"""Keep MainActivity's callback-bound fragments under its own factory's control."""

MAIN_ACTIVITY = "activity/MainActivity.smali"
RESTORE_DEX_SIGNATURE = bytes.fromhex("e7145b2b7997c65ea636db16c14fb4b7994872c8")
SUPER_CREATE = ("    invoke-super {p0, p1}, Landroid/support/v4/app/FragmentActivity;"
                "->onCreate(Landroid/os/Bundle;)V")
ENTRY = """.method protected onCreate(Landroid/os/Bundle;)V
    .registers 6

    .line 253
"""


def patch_activity_restore(text):
    # Support v4's restoreAllState expects public zero-argument constructors.
    # initFragment() always builds the full set with a fresh MainCallback.
    # Only drop the duplicate fragment graph, keeping all other bundle keys.
    if (text.count(ENTRY + SUPER_CREATE) != 1 or
            text.count("Lcom/ktv/phone/vod/activity/MainActivity;->initFragment()V") != 1):
        raise ValueError("unexpected 2.36 MainActivity initialization")
    return text.replace(ENTRY + SUPER_CREATE, ENTRY + """    if-eqz p1, :create_main
    const-string v0, "android:support:fragments"
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->remove(Ljava/lang/String;)V

    :create_main
""" + SUPER_CREATE)
