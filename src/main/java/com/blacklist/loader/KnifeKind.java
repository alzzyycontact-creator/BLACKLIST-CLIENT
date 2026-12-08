/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

public enum KnifeKind {

        BAYONET("Bayonet", "bayonet", 1.0, 6.2, 0.85, 0.0f, 0.0f, 0.0f),
        M9("M9 Bayonet", "m9", 1.0, 6.2, 0.85, 0.0f, 0.0f, 0.0f),
        STILETTO("Stiletto", "stiletto", 1.0, 3.933333333333333, 1.0, 0.0f, 0.0f, 0.0f),
        BUTTERFLY("Butterfly", "butterfly", 0.7666666666666667, 4.1, 1.0, -0.021f, 0.0f, 0.0f),
        KARAMBIT("Karambit", "karambit", 1.0, 4.833333333333333, 1.0, 0.0f, 0.0f, 0.0f),
        WATCH("Luxury Watch", "dress_watch", 0.3, 5.2, 1.0, 0.0f, 0.0f, 0.0f),
        LEDGER("Ledger Nano S", "ledger_nano_s", 1.0, 1.0, 1.0, 0.0f, 0.0f, 0.0f),
        SILICONE("Purple Silicone", "purple_silicone", 1.0, 1.0, 1.0, 0.0f, 0.0f, 0.0f);
    public final String label;
    public final String asset;
    public final double equipSeconds;
    public final double inspectSeconds;
    public final double inspectTempo;
    public final float gripX;
    public final float gripY;
    public final float gripZ;

    private KnifeKind(String string2, String string3, double d, double d2, double d3, float f, float f2, float f3) {
        this.label = string2;
        this.asset = string3;
        this.equipSeconds = d;
        this.inspectSeconds = d2;
        this.inspectTempo = d3;
        this.gripX = f;
        this.gripY = f2;
        this.gripZ = f3;
    }

    public static KnifeKind named(String string) {
        for (KnifeKind knifeKind : KnifeKind.values()) {
            if (!knifeKind.label.equals(string)) continue;
            return knifeKind;
        }
        return BAYONET;
    }

    public boolean nativeSwing() {
        return this == WATCH || this == LEDGER || this == SILICONE;
    }

    public boolean inspects() {
        return !this.nativeSwing() || this == WATCH;
    }
    }

