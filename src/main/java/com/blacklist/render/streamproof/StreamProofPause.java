/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render.streamproof;

import com.blacklist.module.Module;
import com.blacklist.render.RenderServices;

public final class StreamProofPause {
    private static volatile boolean A;
    private static volatile boolean y;

    private StreamProofPause() {
    }

    public static boolean pauses(Module module) {
        if (y && RenderServices.streamProofHandVisual(module)) {
            return true;
        }
        return A && RenderServices.streamProofPausesInHideEverything(module);
    }

    public static boolean vanillaHandPass() {
        return y;
    }

    static void setVanillaHand(boolean bl) {
        y = bl;
    }

    static boolean active() {
        return A;
    }

    static void set(boolean bl) {
        A = bl;
    }
}

