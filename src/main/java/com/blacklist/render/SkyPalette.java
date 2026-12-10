/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.Theme;

public record SkyPalette(int zenith, int horizon) {
    public static SkyPalette of(String string, int n, float f) {
        return switch (string) {
            case "Theme" -> new SkyPalette(ColorUtil.mix(-16315882, Theme.accent, 0.16), ColorUtil.mix(-15263703, Theme.secondary, 0.48));
            case "Sunset" -> new SkyPalette(-14609097, -3245717);
            case "Ocean" -> new SkyPalette(-16378327, -12349780);
            case "Purple" -> new SkyPalette(-15725786, -8955221);
            case "Red" -> new SkyPalette(-14678256, -5486497);
            case "Black" -> new SkyPalette(-16645368, -15460316);
            case "Rainbow" -> new SkyPalette(ColorUtil.hsv(f, 0.65f, 0.13f), ColorUtil.hsv(f, 0.42f, 0.58f));
            case "Custom" -> new SkyPalette(ColorUtil.mix(-16579055, n | 0xFF000000, 0.2), n | 0xFF000000);
            default -> new SkyPalette(-16446431, -12758401);
        };
    }
}

