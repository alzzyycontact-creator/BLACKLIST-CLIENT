/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 */
package com.blacklist.render.emote;

import com.blacklist.render.emote.EmoteCatalog;
import com.blacklist.render.emote.Vape;
import com.blacklist.render.emote.Yart;
import net.minecraft.client.util.math.MatrixStack;

public enum HitProp {

        YART("Yart", "yart", "yart_hit.json", 2.2f, new Style(48.0f, 26.0f, 0.065f, 0.012f, 0.45f, 0.5f, 1, 0.085f, 0.35f, true, -2696997)),
        VAPE("Vape", "vape", "vape_hit.json", 4.7f, new Style(62.0f, 30.0f, 0.085f, 0.02f, 0.7f, 0.55f, 2, 0.12f, 0.5f, false, -1907222));
    public final String label;
    public final String model;
    public final float back;
    public final Style style;
    private final EmoteCatalog.Entry J;

    private HitProp(String string2, String string3, String string4, float f, Style style) {
        this.label = string2;
        this.model = string3;
        this.back = f;
        this.style = style;
        this.J = new EmoteCatalog.Entry(string2 + " Hit", string4, null, string3);
    }

    public EmoteCatalog.Entry entry() {
        return this.J;
    }

    public void place(MatrixStack matrixStack, double d, double d2, double d3, double d4) {
        if (this == YART) {
            Yart.place(matrixStack, d, d2, d3, d4);
        } else {
            Vape.place(matrixStack, d, d2, d3, d4);
        }
    }

    public float glow(float f) {
        return this == YART ? Yart.glow(f) : Vape.glow(f);
    }

    public static HitProp of(String string) {
        for (HitProp hitProp : HitProp.values()) {
            if (!hitProp.model.equals(string)) continue;
            return hitProp;
        }
        return null;
    }

    public static HitProp byLabel(String string) {
        for (HitProp hitProp : HitProp.values()) {
            if (!hitProp.label.equals(string)) continue;
            return hitProp;
        }
        return YART;
    }

    public static String[] labels() {
        String[] stringArray = new String[HitProp.values().length];
        for (int i = 0; i < stringArray.length; ++i) {
            stringArray[i] = HitProp.values()[i].label;
        }
        return stringArray;
    }


    public record Style(float life, float leakLife, float size, float grow, float maxSize, float alpha, int perTick, float speed, float leak, boolean wisp, int color) {
    }
    }

