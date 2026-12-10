/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.spawner;

public final class ShulkerPreviewContext {
    private static boolean f;

    private ShulkerPreviewContext() {
    }

    public static void set(boolean bl) {
        f = bl;
    }

    public static boolean isRenderingPreviewTooltip() {
        return f;
    }
}

