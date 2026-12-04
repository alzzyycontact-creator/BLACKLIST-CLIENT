/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render.roblox;

import com.blacklist.render.roblox.KorbloxLook;

public interface RobloxAvatar {
    public static final int HEAD_SHOWN = 0;
    public static final int HEADLESS = 1;
    public static final int HEADLESS_BARE = 2;

    public int blacklist$headless();

    public KorbloxLook blacklist$korblox();

    public void blacklist$roblox(int var1, KorbloxLook var2);
}

