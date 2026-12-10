/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.SwingPose
 *  com.blacklist.loader.SwingPose$Parameters
 *  com.blacklist.render.Poses
 *  org.joml.Quaternionfc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.SwingPose;
import com.blacklist.render.Poses;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionfc;

public final class rf {
    public static final String[] o = SwingPose.MODES;

    private rf() {
    }

    public static float w(float f2) {
        return Float.isFinite(f2) ? Math.clamp(f2, 0.0f, 1.0f) : 0.0f;
    }

    public static int K(int n2, double d2) {
        double d3 = Double.isFinite(d2) ? Math.clamp(d2, 0.25, 3.0) : 1.0;
        return Math.max(1, (int)Math.round((double)n2 * d3));
    }

    public static float T(float f2, boolean bl, float f3, float f4) {
        float f5 = rf.w(f2);
        if (Math.abs(f4 - 1.0f) > 0.001f) {
            f5 = (float)Math.pow(f5, f4);
        }
        if (!bl) {
            return f5;
        }
        float f6 = f5 < 0.5f ? 4.0f * f5 * f5 * f5 : 1.0f - (float)Math.pow(-2.0f * f5 + 2.0f, 3.0) / 2.0f;
        return f5 + (f6 - f5) * Math.clamp(f3, 0.0f, 1.0f);
    }

    private static void H(MatrixStack matrixStack, float f2) {
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)RotationAxis.POSITIVE_X.rotationDegrees(f2));
    }

    private static void K(MatrixStack matrixStack, float f2) {
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Y.rotationDegrees(f2));
    }

    private static void Y(MatrixStack matrixStack, float f2) {
        Poses.rotate((MatrixStack)matrixStack, (Quaternionfc)RotationAxis.POSITIVE_Z.rotationDegrees(f2));
    }

    private static void P(MatrixStack matrixStack, float f2) {
        matrixStack.translate(f2 * 0.56f, -0.52f, -0.72f);
    }

    private static void u(MatrixStack matrixStack, float f2, float f3) {
        matrixStack.translate(f2 * -0.4f * (float)Math.sin(Math.sqrt(f3) * Math.PI), 0.2f * (float)Math.sin(Math.sqrt(f3) * 2.0 * Math.PI), -0.2f * (float)Math.sin((double)f3 * Math.PI));
    }

    private static void G(MatrixStack matrixStack, float f2, float f3) {
        float f4 = (float)Math.sin(Math.sqrt(f3) * Math.PI);
        rf.K(matrixStack, f2 * (45.0f - 20.0f * (float)Math.sin((double)(f3 * f3) * Math.PI)));
        rf.Y(matrixStack, f2 * -20.0f * f4);
        rf.H(matrixStack, -80.0f * f4);
        rf.K(matrixStack, f2 * -45.0f);
    }

    public static void g(MatrixStack matrixStack, String string, boolean bl, float f2, SwingPose.Parameters parameters, z z2) {
        float f3 = rf.T(f2, parameters.smooth(), parameters.smoothAmount(), parameters.curve());
        float f4 = (float)Math.sin(Math.sqrt(f3) * Math.PI);
        float f5 = (float)Math.sin((double)f3 * Math.PI);
        float f6 = bl ? -1.0f : 1.0f;
        float f7 = parameters.strength() * 10.0f;
        if (string.equals("Module 8")) {
            rf.u(matrixStack, f6, f3);
        }
        rf.P(matrixStack, f6);
        if (string.equals("Mode 1") || string.equals("Module 8")) {
            rf.G(matrixStack, f6, f3);
            return;
        }
        switch (string) {
            case "Mode 2": {
                rf.H(matrixStack, 50.0f);
                rf.K(matrixStack, f6 * -60.0f);
                rf.Y(matrixStack, f6 * (110.0f + parameters.legacyStrength() * f4));
                return;
            }
            case "Mode 3": {
                rf.H(matrixStack, 50.0f);
                rf.K(matrixStack, f6 * (-30.0f * (1.0f - f4) - 30.0f + (parameters.legacyStrength() - 20.0f) * f4));
                rf.Y(matrixStack, f6 * 110.0f);
                return;
            }
            case "Mode 4": {
                rf.K(matrixStack, f6 * 90.0f);
                rf.Y(matrixStack, f6 * -30.0f);
                rf.H(matrixStack, -80.0f - parameters.legacyStrength() * f5);
                return;
            }
            case "Mode 5": {
                rf.H(matrixStack, -360.0f * f3);
                return;
            }
        }
        if (parameters.down() > 0.0f) {
            matrixStack.translate(0.0f, -parameters.down() * 0.18f * f5, 0.0f);
        }
        switch (string) {
            case "Module 1": {
                rf.K(matrixStack, f6 * (-45.0f - 20.0f * f4));
                rf.Y(matrixStack, f6 * -20.0f * f4);
                rf.H(matrixStack, -80.0f * f4);
                rf.K(matrixStack, f6 * 45.0f);
                rf.H(matrixStack, -f7 * f5);
                break;
            }
            case "Module 2": {
                matrixStack.translate(0.0f, 0.15f, -0.3f - parameters.distance());
                rf.K(matrixStack, f6 * 90.0f);
                rf.Y(matrixStack, f6 * -60.0f);
                rf.H(matrixStack, -parameters.angle() - f7 * f5);
                break;
            }
            case "Module 3": {
                rf.H(matrixStack, f3 * (float)Math.PI - f7 * f5);
                break;
            }
            case "Module 4": {
                matrixStack.translate(0.0f, 0.15f, -0.3f - parameters.distance());
                rf.K(matrixStack, f6 * 70.0f);
                rf.Y(matrixStack, f6 * -30.0f);
                matrixStack.scale(0.9f, 0.9f, 0.9f);
                rf.H(matrixStack, -parameters.angle() - f7 * f5);
                break;
            }
            case "Module 5": {
                rf.K(matrixStack, f6 * 45.0f);
                rf.H(matrixStack, -20.0f * f5);
                rf.Y(matrixStack, f6 * -20.0f * f5);
                rf.H(matrixStack, -80.0f * f5);
                rf.K(matrixStack, f6 * -45.0f);
                break;
            }
            case "Module 6": {
                rf.K(matrixStack, f6 * (45.0f - 20.0f * f5));
                rf.Y(matrixStack, f6 * -20.0f * f5);
                rf.H(matrixStack, -80.0f * f5);
                rf.K(matrixStack, f6 * -45.0f);
                rf.H(matrixStack, -f7 * f5);
                break;
            }
            case "Module 7": {
                matrixStack.translate(0.0f, 0.0f, -0.1f * parameters.strength() * f5);
                rf.K(matrixStack, f6 * 75.0f);
                rf.Y(matrixStack, f6 * (-37.5f * f5 - 60.0f));
                rf.H(matrixStack, -75.0f);
                break;
            }
            case "360": {
                rf.H(matrixStack, -360.0f * f3);
                break;
            }
            case "Slant": {
                matrixStack.translate(0.0f, 0.0f, -(0.3f + parameters.distance()) * f5);
                rf.H(matrixStack, -35.0f * f5);
                rf.Y(matrixStack, f6 * 35.0f * f5);
                break;
            }
            case "Triangle": {
                float f8 = z2.T(rf.w(f2), f3);
                matrixStack.translate(0.0f, 0.02f * f5, -parameters.distance() * 0.35f * f5);
                rf.K(matrixStack, f6 * 45.0f);
                rf.H(matrixStack, -f8);
                rf.Y(matrixStack, f6 * 10.0f * f5);
                rf.K(matrixStack, f6 * -45.0f);
                break;
            }
            case "Shift": 
            case "Break": {
                matrixStack.translate(f6 * 0.18f, 0.17f, -0.35f - parameters.distance());
                rf.K(matrixStack, f6 * 90.0f);
                rf.Y(matrixStack, f6 * (float)(string.equals("Shift") ? -60 : -30));
                rf.H(matrixStack, -90.0f - f7 * f5 + parameters.turn());
                break;
            }
            case "Lunge": {
                matrixStack.translate(f6 * (0.22f + 0.2f * f5), -0.04f + 0.1f * f5, -0.35f - parameters.distance() - 0.28f * f5);
                rf.K(matrixStack, f6 * (45.0f - f5 * f7 * 0.35f));
                rf.Y(matrixStack, f6 * f5 * -f7 * 0.3f);
                rf.H(matrixStack, -f5 * f7);
                rf.K(matrixStack, f6 * 30.0f);
                break;
            }
            case "Spear": {
                matrixStack.translate(0.0f, 0.07f, -0.18f - parameters.distance() - 0.22f * f5);
                matrixStack.scale(1.0f, 1.0f, 1.0f + f5 * parameters.strength() * 0.03f);
                rf.H(matrixStack, -90.0f);
                rf.K(matrixStack, f6 * 20.0f);
                break;
            }
            case "Down": {
                matrixStack.translate(f6 * -0.18f * f5, 0.05f + 0.18f * f5, -0.22f - parameters.distance());
                rf.K(matrixStack, f6 * 65.0f);
                rf.Y(matrixStack, f6 * 5.0f);
                rf.H(matrixStack, -110.0f - 80.0f * f5);
                break;
            }
            case "Jelly": {
                matrixStack.translate(0.0f, 0.04f, -0.2f - parameters.distance() - 0.2f * f5);
                rf.K(matrixStack, f6 * 35.0f);
                matrixStack.scale(1.0f, 1.0f, 1.0f + f5 * f3 * parameters.strength() * 0.06f);
                rf.H(matrixStack, -90.0f);
                break;
            }
            case "Shake": {
                float f9 = (float)Math.sin((double)f3 * Math.PI * 8.0) * parameters.strength();
                matrixStack.translate(0.0f, 0.04f * f5, -0.2f - parameters.distance() * 0.5f);
                rf.K(matrixStack, f6 * (110.0f + f9));
                rf.H(matrixStack, -110.0f);
                rf.K(matrixStack, f6 * 75.0f);
                rf.H(matrixStack, 35.0f + f9);
                break;
            }
            default: {
                throw new IllegalArgumentException("Unknown swing mode: " + string);
            }
        }
    }

    public static final class z {
        private boolean U = true;
        private int v;
        private int x;

        public float T(float f2, float f3) {
            if (f2 < 0.03f) {
                this.U = true;
                return (float)this.v * 120.0f;
            }
            if (this.U && f2 > 0.08f) {
                this.x = this.v;
                this.v = (this.v + 1) % 3;
                this.U = false;
            }
            return (float)this.x * 120.0f + f3 * 120.0f;
        }

        public void reset() {
            this.U = true;
            this.x = 0;
            this.v = 0;
        }
    }
}

