/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

public final class EffectCurve {
    public static double smooth(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return d * d * (3.0 - 2.0 * d);
    }

    private EffectCurve() {
    }

    public static enum Scale {

        CONSTANT,
        SHRINK,
        GROW,
        POP,
        PULSE;

        public double at(double d) {
            d = Math.clamp(d, 0.0, 1.0);
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> 1.0;
                case 1 -> 1.0 - d;
                case 2 -> 0.15 + 0.85 * EffectCurve.smooth(d);
                case 3 -> (d < 0.16 ? 1.18 * EffectCurve.smooth(d / 0.16) : 1.0 + 0.18 * Math.exp(-(d - 0.16) * 15.0)) * Math.min(1.0, (1.0 - d) / 0.25);
                case 4 -> (0.8 + 0.2 * Math.sin(d * Math.PI * 6.0)) * Math.min(1.0, d / 0.08);
            };
        }

    }

    public static enum Alpha {

        LINEAR,
        SMOOTH,
        FADE_IN_OUT,
        HOLD_FADE,
        QUICK_FADE;

        public double at(double d) {
            d = Math.clamp(d, 0.0, 1.0);
            return switch (this.ordinal()) {
                default -> throw new MatchException(null, null);
                case 0 -> 1.0 - d;
                case 1 -> EffectCurve.smooth(Math.min(d / 0.08, 1.0)) * EffectCurve.smooth(1.0 - d);
                case 2 -> EffectCurve.smooth(Math.min(d / 0.15, 1.0)) * EffectCurve.smooth(Math.min((1.0 - d) / 0.55, 1.0));
                case 3 -> EffectCurve.smooth(Math.min(d / 0.06, 1.0)) * EffectCurve.smooth(Math.min((1.0 - d) / 0.3, 1.0));
                case 4 -> EffectCurve.smooth(Math.min(d / 0.04, 1.0)) * Math.pow(1.0 - d, 3.0);
            };
        }

    }
}

