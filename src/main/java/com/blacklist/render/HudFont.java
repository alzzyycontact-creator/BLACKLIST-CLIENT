/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.FontManager;

public final class HudFont {
    public static FontManager.Weight weight(String string) {
        return switch (string) {
            case "SF Pro" -> FontManager.Weight.HUD_SF_PRO;
            case "Minecraft" -> FontManager.Weight.MINECRAFT;
            default -> FontManager.Weight.MEDIUM;
        };
    }

    public static FontManager.Weight weight() {
        HudModule hudModule = HudModule.getInstance();
        return HudFont.weight(hudModule == null ? "Inter" : (String)hudModule.font.getValue());
    }

    public static double em() {
        return HudFont.weight() == FontManager.Weight.MINECRAFT ? 9.0 : 11.0;
    }

    public static int width(String string, double d) {
        return (int)Math.ceil((double)FontManager.width(string, HudFont.weight()) * d / HudFont.em());
    }

    public static String ellipsis(String string, double d, double d2) {
        return FontManager.ellipsis(string, Math.max(0, (int)Math.floor(d * HudFont.em() / d2)), HudFont.weight());
    }

    public static double glyphCenter(String string) {
        return switch (string) {
            case "SF Pro" -> 5.25;
            case "Minecraft" -> 4.5;
            default -> 5.125;
        };
    }

    public static double centeredY(double d, double d2, double d3) {
        HudModule hudModule = HudModule.getInstance();
        String string = hudModule == null ? "Inter" : (String)hudModule.font.getValue();
        return d + d2 / 2.0 - HudFont.glyphCenter(string) * d3 / HudFont.em();
    }

    private HudFont() {
    }
}

