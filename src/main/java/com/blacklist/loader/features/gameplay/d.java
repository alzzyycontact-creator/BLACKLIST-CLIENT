package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.JumpRearm;

public final class d
implements JumpRearm {
    public static final JumpRearm c = new d();
    private static final int n = 10;

    public int delay(double d2) {
        return Math.clamp((long)((int)d2), 0, 10);
    }
}

