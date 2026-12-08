/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 *  org.joml.Matrix3f
 *  org.joml.Matrix3fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.render.emote;

import com.blacklist.render.Poses;
import com.blacklist.render.emote.PropMesh;
import java.util.Arrays;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class Rifle {
    public static final String MODEL = "ak47";
    public static final double GRIP_X = -1.0;
    public static final double GRIP_Y = 8.0;
    public static final double GRIP_Z = -1.5;
    public static final double SLING_X = -2.0;
    public static final double SLING_Y = 1.2;
    public static final double SLING_Z = 3.3;
    public static final double SLING_TILT = 0.64;
    public static final float MUZZLE_Y = -0.11886f;
    public static final float MUZZLE_Z = -0.77511f;
    public static final float PORT_X = -0.04688f;
    public static final float PORT_Y = -0.11886f;
    public static final float PORT_Z = -0.19011f;
    public static final int LOOP_TICKS = 32;
    public static final int SHOT_TICKS = 2;
    public static final int BURST = 12;
    public static final int FLOATS = 8;
    static final float FLASH_TICKS = 1.0f;
    static final float TRACER_SPEED = 4.5f;
    static final float TRACER_LENGTH = 1.6f;
    static final float TRACER_RANGE = 14.0f;
    static final int CASINGS = 4;
    static final float CASING_LIFE = 7.0f;
    static final float GRAVITY = 0.035f;
    private static final float H = 0.03125f;
    private static final float z = 0.0625f;
    private static final int G = 2;
    private static final int f = 4;

    private Rifle() {
    }

    public static float[] quads(PropMesh.Data data) {
        if (data.parts().size() != 1) {
            throw new IllegalArgumentException("The rifle mesh has one part");
        }
        float[] fArray = data.parts().getFirst().vertices();
        int n = fArray.length / 15;
        float[] fArray2 = new float[n * 4 * 8];
        int n2 = 0;
        for (int i = 0; i < n; ++i) {
            int n3 = i * 15;
            int[] nArray = null;
            if (i + 1 < n) {
                int n4 = n3 + 15;
                if (Rifle.F(fArray, n3, n4) && Rifle.F(fArray, n3 + 10, n4 + 5)) {
                    nArray = new int[]{n3, n3 + 5, n3 + 10, n4 + 10};
                } else if (Rifle.F(fArray, n3, n4) && Rifle.F(fArray, n3 + 5, n4 + 10)) {
                    nArray = new int[]{n4, n4 + 5, n4 + 10, n3 + 10};
                }
            }
            if (nArray == null) {
                nArray = new int[]{n3, n3 + 5, n3 + 10, n3 + 10};
            } else {
                ++i;
            }
            float[] fArray3 = Rifle.z(fArray, (int)nArray[0], (int)nArray[1], (int)nArray[2]);
            for (int n5 : nArray) {
                int n6 = n2++ * 8;
                System.arraycopy(fArray, n5, fArray2, n6, 5);
                System.arraycopy(fArray3, 0, fArray2, n6 + 5, 3);
            }
        }
        return Arrays.copyOf(fArray2, n2 * 8);
    }

    private static boolean F(float[] fArray, int n, int n2) {
        return fArray[n] == fArray[n2] && fArray[n + 1] == fArray[n2 + 1] && fArray[n + 2] == fArray[n2 + 2];
    }

    private static float[] z(float[] fArray, int n, int n2, int n3) {
        Vector3f vector3f = new Vector3f(fArray[n2] - fArray[n], fArray[n2 + 1] - fArray[n + 1], fArray[n2 + 2] - fArray[n + 2]).cross(fArray[n3] - fArray[n], fArray[n3 + 1] - fArray[n + 1], fArray[n3 + 2] - fArray[n + 2]);
        if (vector3f.lengthSquared() < 1.0E-20f) {
            return new float[]{0.0f, -1.0f, 0.0f};
        }
        vector3f.normalize();
        return new float[]{vector3f.x, vector3f.y, vector3f.z};
    }

    public static void place(MatrixStack matrixStack, boolean bl, double d, double d2, double d3, double d4) {
        if (bl) {
            matrixStack.translate(-0.0625, 0.5, -0.09375);
            Poses.rotate(matrixStack, (Quaternionfc)new Quaternionf().rotationZYX((float)d3, (float)d2, (float)d));
        } else {
            matrixStack.translate(-0.125, 0.075, 0.20625);
            Poses.rotate(matrixStack, (Quaternionfc)Rifle.sling());
        }
        matrixStack.scale((float)d4, (float)d4, (float)d4);
    }

    public static Quaternionf sling() {
        float f = (float)Math.sin(0.64);
        float f2 = (float)Math.cos(0.64);
        return new Quaternionf().setFromNormalized((Matrix3fc)new Matrix3f(0.0f, 0.0f, 1.0f, -f2, f, 0.0f, -f, -f2, 0.0f));
    }

    public static int round(float f, int n) {
        if (!(f >= 0.0f)) {
            return -1;
        }
        int n2 = (int)Math.floor(f * 32.0f / 2.0f) - n;
        return n2 >= 0 && n2 < 12 ? n2 : -1;
    }

    public static float age(float f, int n) {
        return f * 32.0f - (float)(n * 2);
    }

    public static float[] glow(float f) {
        float f2;
        float f3;
        float f4;
        float f5;
        float f6;
        float f7;
        float f8;
        Quads quads = new Quads();
        int n = Rifle.round(f, 0);
        if (n >= 0 && (f8 = Rifle.age(f, n)) < 1.0f) {
            float f9 = (float)Math.sqrt(1.0f - f8 / 1.0f);
            f7 = 0.3f * f9;
            f6 = 0.085f * f9;
            f5 = 0.5f;
            f4 = 1.0f;
            float f10 = -0.78511f;
            f3 = f10 - f7;
            quads.both(new float[]{-f6, -0.11886f, f10, f5, 0.0f}, new float[]{f6, -0.11886f, f10, f5, 1.0f}, new float[]{f6, -0.11886f, f3, f4, 1.0f}, new float[]{-f6, -0.11886f, f3, f4, 0.0f});
            quads.both(new float[]{0.0f, -0.11886f - f6, f10, f5, 0.0f}, new float[]{0.0f, -0.11886f + f6, f10, f5, 1.0f}, new float[]{0.0f, -0.11886f + f6, f3, f4, 1.0f}, new float[]{0.0f, -0.11886f - f6, f3, f4, 0.0f});
            double d = (double)n * 1.1;
            f2 = f6 * 1.5f;
            float f11 = (float)Math.cos(d) * f2;
            float f12 = (float)Math.sin(d) * f2;
            float f13 = f10 - 0.02f;
            quads.both(new float[]{-f11 + f12, -0.11886f - f12 - f11, f13, f5, 0.0f}, new float[]{f11 + f12, -0.11886f + f12 - f11, f13, f4, 0.0f}, new float[]{f11 - f12, -0.11886f + f12 + f11, f13, f4, 1.0f}, new float[]{-f11 - f12, -0.11886f - f12 + f11, f13, f5, 1.0f});
        }
        for (int i = 0; i < 2; ++i) {
            int n2 = Rifle.round(f, i);
            if (n2 < 0 || (f6 = Math.max(0.0f, (f7 = Rifle.age(f, n2) * 4.5f) - 1.6f)) >= 14.0f) continue;
            f5 = (float)Math.sin((double)n2 * 2.39) * 0.022f;
            f4 = (float)Math.sin((double)n2 * 1.71 + 1.0) * 0.018f;
            Vector3f vector3f = new Vector3f(f5, f4, -1.0f).normalize();
            f3 = 0.018f;
            float f14 = 0.15625f;
            float f15 = 0.015625f;
            f2 = 0.484375f;
            float[] fArray = Rifle.h(vector3f, f6);
            float[] fArray2 = Rifle.h(vector3f, Math.min(f7, 14.0f));
            quads.both(new float[]{fArray[0] - f3, fArray[1], fArray[2], f15, f14}, new float[]{fArray[0] + f3, fArray[1], fArray[2], f15, f14}, new float[]{fArray2[0] + f3, fArray2[1], fArray2[2], f2, f14}, new float[]{fArray2[0] - f3, fArray2[1], fArray2[2], f2, f14});
            quads.both(new float[]{fArray[0], fArray[1] - f3, fArray[2], f15, f14}, new float[]{fArray[0], fArray[1] + f3, fArray[2], f15, f14}, new float[]{fArray2[0], fArray2[1] + f3, fArray2[2], f2, f14}, new float[]{fArray2[0], fArray2[1] - f3, fArray2[2], f2, f14});
        }
        return quads.toArray();
    }

    private static float[] h(Vector3f vector3f, float f) {
        return new float[]{vector3f.x * f, -0.11886f + vector3f.y * f, -0.77511f + vector3f.z * f};
    }

    public static float[] casings(float f, Vector3f vector3f) {
        Quads quads = new Quads();
        for (int i = 0; i < 4; ++i) {
            float f2;
            int n = Rifle.round(f, i);
            if (n < 0 || (f2 = Rifle.age(f, n)) >= 7.0f) continue;
            float f3 = (float)Math.sin((double)n * 3.7) * 0.008f;
            Vector3f vector3f2 = new Vector3f(-0.04688f, -0.11886f, -0.19011f).add((Vector3fc)new Vector3f(-0.055f + f3, -0.045f, 0.012f).mul(f2)).add((Vector3fc)new Vector3f((Vector3fc)vector3f).mul(0.0175f * f2 * f2));
            Quaternionf quaternionf = new Quaternionf().rotationXYZ(f2 * 0.9f + (float)n, f2 * 1.3f, (float)n * 0.7f);
            Rifle.p(quads, vector3f2, quaternionf, 0.011f, 0.011f, 0.028f, 0.28125f);
        }
        return quads.toArray();
    }

    private static void p(Quads quads, Vector3f vector3f, Quaternionf quaternionf, float f, float f2, float f3, float f4) {
        float[][] fArrayArray = new float[][]{{1.0f, 0.0f, 0.0f}, {-1.0f, 0.0f, 0.0f}, {0.0f, 1.0f, 0.0f}, {0.0f, -1.0f, 0.0f}, {0.0f, 0.0f, 1.0f}, {0.0f, 0.0f, -1.0f}};
        float[] fArray = new float[]{f, f2, f3};
        for (float[] fArray2 : fArrayArray) {
            int n = fArray2[0] != 0.0f ? 0 : (fArray2[1] != 0.0f ? 1 : 2);
            int n2 = (n + 1) % 3;
            int n3 = (n + 2) % 3;
            float f5 = fArray2[n];
            float f6 = (n == 2 ? 1.5f : 0.5f) * 0.03125f;
            float[][] fArrayArray2 = new float[4][];
            float[][] fArrayArray3 = new float[][]{{-1.0f, -1.0f}, {1.0f, -1.0f}, {1.0f, 1.0f}, {-1.0f, 1.0f}};
            for (int i = 0; i < 4; ++i) {
                float[] fArray3 = fArrayArray3[f5 > 0.0f ? i : 3 - i];
                Vector3f vector3f2 = new Vector3f();
                vector3f2.setComponent(n, f5 * fArray[n]);
                vector3f2.setComponent(n2, fArray3[0] * fArray[n2]);
                vector3f2.setComponent(n3, fArray3[1] * fArray[n3]);
                quaternionf.transform(vector3f2).add((Vector3fc)vector3f);
                fArrayArray2[i] = new float[]{vector3f2.x, vector3f2.y, vector3f2.z, f6, f4};
            }
            Vector3f vector3f3 = quaternionf.transform(new Vector3f(fArray2[0], fArray2[1], fArray2[2]));
            quads.add(fArrayArray2, vector3f3);
        }
    }

    private static final class Quads {
        private float[] k = new float[512];
        private int d;

        private Quads() {
        }

        void both(float[] fArray, float[] fArray2, float[] fArray3, float[] fArray4) {
            this.add(new float[][]{fArray, fArray2, fArray3, fArray4}, null);
            this.add(new float[][]{fArray4, fArray3, fArray2, fArray}, null);
        }

        void add(float[][] fArray, Vector3f vector3f) {
            if (vector3f == null) {
                Vector3f object = new Vector3f(fArray[1][0] - fArray[0][0], fArray[1][1] - fArray[0][1], fArray[1][2] - fArray[0][2]).cross(fArray[2][0] - fArray[0][0], fArray[2][1] - fArray[0][1], fArray[2][2] - fArray[0][2]);
                Vector3f vector3f2 = vector3f = object.lengthSquared() < 1.0E-20f ? new Vector3f(0.0f, -1.0f, 0.0f) : object.normalize();
            }
            if (this.d + 32 > this.k.length) {
                this.k = Arrays.copyOf(this.k, this.k.length * 2);
            }
            for (float[] fArray2 : fArray) {
                System.arraycopy(fArray2, 0, this.k, this.d, 5);
                this.k[this.d + 5] = vector3f.x;
                this.k[this.d + 6] = vector3f.y;
                this.k[this.d + 7] = vector3f.z;
                this.d += 8;
            }
        }

        float[] toArray() {
            return Arrays.copyOf(this.k, this.d);
        }
    }
}

