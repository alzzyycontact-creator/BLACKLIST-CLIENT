/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render.effect;

import com.blacklist.render.PostEffects;

public final class EffectBudgets {
    public static PostEffects.Quality quality = PostEffects.Quality.Medium;
    private static PostEffects.Quality m;
    private static PostEffects.Quality l;

    public static int detailLimit(int n) {
        if (n <= 0) {
            return 0;
        }
        double d = switch (quality) {
            default -> throw new MatchException(null, null);
            case Off, Medium -> 0.7;
            case Low -> 0.45;
            case High -> 0.9;
            case Ultra -> 1.0;
        };
        return Math.max(1, (int)Math.ceil((double)n * d));
    }

    public static boolean enhanced() {
        return quality.ordinal() >= PostEffects.Quality.Medium.ordinal();
    }

    public static void applyCap(PostEffects.Quality quality) {
        if (m != null && EffectBudgets.quality != l) {
            m = EffectBudgets.quality;
        }
        if (quality == null) {
            if (m != null) {
                EffectBudgets.quality = m;
                l = null;
                m = null;
            }
            return;
        }
        if (m == null) {
            m = EffectBudgets.quality;
        }
        l = EffectBudgets.quality = quality.ordinal() < m.ordinal() ? quality : m;
    }

    public static PostEffects.Quality preference() {
        return m != null && quality == l ? m : quality;
    }

    private EffectBudgets() {
    }
}

