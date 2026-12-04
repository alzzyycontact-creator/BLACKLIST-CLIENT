/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix3x2f
 */
package com.blacklist.gui.menu;

import com.blacklist.render.Animation;
import org.joml.Matrix3x2f;

public final class MenuMotion {
    private MenuMotion() {
    }

    public static double reveal(double d, double d2, double d3, boolean bl) {
        return bl ? Animation.Ease.CUBIC_OUT.apply((d - d2) / d3) : 1.0;
    }

    public static Pose control(double d, double d2, double d3, boolean bl, boolean bl2) {
        if (!bl) {
            return new Pose(1.0, 0.0);
        }
        double d4 = Math.clamp(d, 0.0, 1.0);
        double d5 = Math.clamp(d2, 0.0, 1.0);
        return new Pose(bl2 ? 1.0 + 0.035 * d4 - 0.025 * d5 : 1.0 - 0.015 * d5, d3 - (bl2 ? 2.5 * d4 : 0.0) + d5);
    }

    public record Pose(double scale, double offsetY) {
        public static final Pose REST = new Pose(1.0, 0.0);

        public double localX(double d, double d2) {
            return d2 + (d - d2) / this.scale;
        }

        public double localY(double d, double d2) {
            return d2 + (d - d2 - this.offsetY) / this.scale;
        }

        public double screenX(double d, double d2) {
            return d2 + (d - d2) * this.scale;
        }

        public double screenY(double d, double d2) {
            return d2 + (d - d2) * this.scale + this.offsetY;
        }

        public Matrix3x2f matrix(double d, double d2) {
            return new Matrix3x2f().translate((float)d, (float)(d2 + this.offsetY)).scale((float)this.scale).translate((float)(-d), (float)(-d2));
        }
    }
}

