/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.Theme;

public record ModuleRowStyle(int background, int title, int subtitle, int accent, boolean light) {
    private static double luminance(int n) {
        double d = 0.0;
        for (int i = 0; i < 3; ++i) {
            double d2 = (double)(n >>> 16 - i * 8 & 0xFF) / 255.0;
            d += (d2 <= 0.04045 ? d2 / 12.92 : Math.pow((d2 + 0.055) / 1.055, 2.4)) * (i == 0 ? 0.2126 : (i == 1 ? 0.7152 : 0.0722));
        }
        return d;
    }

    public static double contrast(int n, int n2) {
        double d = ModuleRowStyle.luminance(n);
        double d2 = ModuleRowStyle.luminance(n2);
        return (Math.max(d, d2) + 0.05) / (Math.min(d, d2) + 0.05);
    }

    public static int controlInk(int n) {
        return ModuleRowStyle.contrast(-1, n) > ModuleRowStyle.contrast(-15132391, n) ? -1 : -15132391;
    }

    public static ModuleRowStyle at(double d, double d2, int n) {
        int n2 = ColorUtil.mix(Theme.PANEL, Theme.HOVER, Math.clamp(d2, 0.0, 1.0)) | 0xFF000000;
        return new ModuleRowStyle(n2, Theme.TEXT, Theme.MUTED, ModuleRowStyle.readableAccent(n, n2), ModuleRowStyle.controlInk(n2) == -15132391);
    }

    public static int readableAccent(int n, int n2) {
        int n3 = n | 0xFF000000;
        if (ModuleRowStyle.contrast(n3, n2) >= 3.0) {
            return n3;
        }
        for (int i = 1; i <= 20; ++i) {
            int n4 = ColorUtil.mix(n3, Theme.TEXT, (double)i / 20.0);
            if (!(ModuleRowStyle.contrast(n4, n2) >= 3.0)) continue;
            return n4;
        }
        return Theme.TEXT;
    }
}

