/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import java.awt.Color;

public final class ColorUtil {
    public static int alpha(int n, double d) {
        return n & 0xFFFFFF | (int)(Math.clamp(d, 0.0, 1.0) * 255.0) << 24;
    }

    public static int fade(int n, double d) {
        return ColorUtil.alpha(n, (double)(n >>> 24) / 255.0 * d);
    }

    public static int mix(int n, int n2, double d) {
        d = Math.clamp(d, 0.0, 1.0);
        int n3 = 0;
        for (int i = 0; i <= 24; i += 8) {
            n3 |= (int)((double)(n >>> i & 0xFF) * (1.0 - d) + (double)(n2 >>> i & 0xFF) * d) << i;
        }
        return n3;
    }

    public static int hsv(float f, float f2, float f3) {
        return Color.HSBtoRGB(f, f2, f3);
    }
}

