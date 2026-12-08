/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.TimeTransform
 */
package com.blacklist.loader.features.time;

import com.blacklist.loader.TimeTransform;

public final class l
implements TimeTransform {
    public static final TimeTransform j = new l();

    public long transform(long l5, long l9) {
        return Math.floorDiv(l5, 24000L) * 24000L + Math.floorMod(l9, 24000L);
    }
}

