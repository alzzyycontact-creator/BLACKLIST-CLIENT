/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix3x2f
 */
package com.blacklist.gui;

import com.blacklist.render.Animation;
import java.util.List;
import org.joml.Matrix3x2f;

public final class ClickGuiMotion {
    public static final List<String> OPEN = List.of("Fade", "Tilt", "Slide", "Pop", "Zoom", "CRT");

    private ClickGuiMotion() {
    }

    public static Matrix3x2f transform(String string, double d, double d2, double d3) {
        float f = (float)Math.clamp(d, 0.0, 1.0);
        Matrix3x2f matrix3x2f = new Matrix3x2f();
        if (string.equals("Eclipse")) {
            float settle = (float)Animation.Ease.CUBIC_OUT.apply(f);
            return matrix3x2f.translate((float)d2, (float)d3)
                    .translate((1 - settle) * -26f, 0).scale(.96f + .04f * settle)
                    .translate((float)-d2, (float)-d3);
        }
        if (string.equals("Slide")) {
            return matrix3x2f;
        }
        matrix3x2f.translate((float)d2, (float)d3);
        switch (string) {
            case "Pop": {
                matrix3x2f.translate(0.0f, (1.0f - f) * 13.0f).scale(0.9f + 0.1f * (float)Animation.Ease.BACK_OUT.apply(f));
                break;
            }
            case "Zoom": {
                matrix3x2f.scale(0.55f + 0.45f * f);
                break;
            }
            case "CRT": {
                matrix3x2f.scale(Math.max(0.003f, ClickGuiMotion.A(f)), 0.01f + 0.99f * ClickGuiMotion.V(f));
                break;
            }
            case "Tilt": {
                matrix3x2f.rotate((float)Math.toRadians((1.0f - f) * -22.0f));
                matrix3x2f.scale(1.0f, (float)Math.cos(Math.toRadians((1.0f - f) * 12.0f)));
                matrix3x2f.scale(0.5f + f * 0.5f);
                break;
            }
            default: {
                matrix3x2f.scale(0.5f + f * 0.5f);
            }
        }
        return matrix3x2f.translate((float)(-d2), (float)(-d3));
    }

    public static double opacity(String string, double d) {
        double d2 = Math.clamp(d, 0.0, 1.0);
        return string.equals("CRT") ? Math.min(1.0, d2 * 4.0) : d2;
    }

    public static double flash(String string, double d) {
        return string.equals("CRT") ? (double)(1.0f - ClickGuiMotion.V((float)Math.clamp(d, 0.0, 1.0))) * 0.85 : 0.0;
    }

    private static float A(float f) {
        return (float)Animation.Ease.CUBIC_OUT.apply(Math.min(1.0f, f / 0.4f));
    }

    private static float V(float f) {
        return (float)Animation.Ease.CUBIC_OUT.apply(Math.max(0.0f, (f - 0.35f) / 0.65f));
    }
}

