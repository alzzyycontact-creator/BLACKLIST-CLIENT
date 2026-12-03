/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.gui.ScreenRect
 */
package com.blacklist.render;

import com.blacklist.mixin.Ui3DExtractorAccessor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;

public final class GuiWarp {
    public static final ScreenRect OFF_SCREEN = new ScreenRect(0, 0, 1, 1);
    private static final double n = -10000.0;
    private static Projection L;
    private static Object i;
    private static Projection G;
    private static boolean o;
    private static int H;
    private static int m;
    private static final double[] k;
    private static final double[] v;
    private static boolean j;
    private static boolean Y;
    private static Object l;
    private static double S;
    private static double Z;
    private static double F;
    private static final Vertices K;

    private GuiWarp() {
    }

    private static int R(double d, int n) {
        return (int)Math.clamp(d, 0.0, (double)Math.max(1, n));
    }

    public static void extracted(Object object, Projection projection) {
        if (j && i != null) {
            System.arraycopy(k, 0, v, 0, 4);
            l = i;
            Y = true;
        }
        j = false;
        if (object != l) {
            Y = false;
        }
        i = projection == null ? null : object;
        L = projection;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void extract(DrawContext drawContext, Projection projection, boolean bl, Runnable runnable) {
        Strata strata = (Strata)((Ui3DExtractorAccessor)drawContext).blacklistGuiRenderState();
        strata.blacklistWarpBegin(projection, bl);
        ++H;
        try {
            runnable.run();
        }
        finally {
            --H;
            strata.blacklistWarpEnd();
        }
    }

    public static boolean extracting() {
        return H > 0;
    }

    public static void contentPose(double d, double d2, double d3) {
        S = Math.max(0.01, d);
        Z = d2;
        F = d3;
    }

    public static double[] content(Object object) {
        return Y && object == l ? (double[])v.clone() : null;
    }

    public static Projection input(Object object) {
        return object != null && object == i ? L : null;
    }

    public static void stratum(int n, Projection projection, boolean bl) {
        m = projection == null ? -1 : n;
        G = projection;
        o = bl;
    }

    public static Projection drawing() {
        return m >= 0 ? G : null;
    }

    private static void e(float f, float f2) {
        if (!o || m < 0 || m > 1) {
            return;
        }
        double d = Z + ((double)f - Z) / S;
        double d2 = F + ((double)f2 - F) / S;
        if (!j) {
            GuiWarp.k[0] = GuiWarp.k[2] = d;
            GuiWarp.k[1] = GuiWarp.k[3] = d2;
            j = true;
            return;
        }
        GuiWarp.k[0] = Math.min(k[0], d);
        GuiWarp.k[1] = Math.min(k[1], d2);
        GuiWarp.k[2] = Math.max(k[2], d);
        GuiWarp.k[3] = Math.max(k[3], d2);
    }

    public static Vertices vertices(VertexConsumer vertexConsumer, Projection projection, boolean bl) {
        return GuiWarp.vertices(vertexConsumer, projection, bl, null, Shape.PLAIN);
    }

    public static Vertices vertices(VertexConsumer vertexConsumer, Projection projection, boolean bl, ScreenRect screenRect, Shape shape) {
        return K.y(vertexConsumer, projection, bl, projection.clipsFlat() && shape != Shape.CORNERS ? screenRect : null, shape);
    }

    static {
        m = -1;
        k = new double[4];
        v = new double[4];
        S = 1.0;
        K = new Vertices();
    }

    public static interface Projection {
        public double[] forward(double var1, double var3);

        public double[] inverse(double var1, double var3);

        public double[] bounds(double var1, double var3, double var5, double var7);

        default public boolean front(double d, double d2) {
            return true;
        }

        default public boolean clipsFlat() {
            return false;
        }

        default public ScreenRect scissor(ScreenRect screenRect, int n, int n2) {
            if (screenRect == null) {
                return null;
            }
            double[] dArray = this.bounds(screenRect.getLeft(), screenRect.getTop(), screenRect.getRight(), screenRect.getBottom());
            int n3 = GuiWarp.R(Math.floor(dArray[0]), n);
            int n4 = GuiWarp.R(Math.floor(dArray[1]), n2);
            int n5 = GuiWarp.R(Math.ceil(dArray[2]), n);
            int n6 = GuiWarp.R(Math.ceil(dArray[3]), n2);
            return n5 > n3 && n6 > n4 ? new ScreenRect(n3, n4, n5 - n3, n6 - n4) : OFF_SCREEN;
        }
    }

    public static interface Strata {
        public void blacklistWarpBegin(Projection var1, boolean var2);

        public void blacklistWarpEnd();
    }

    public static enum Shape {

        PLAIN,
        CORNERS,
        SIZED;

    }

    public static final class Vertices
    implements VertexConsumer {
        private static final float i = 12.0f;
        private static final int Q = 1;
        private static final int A = 2;
        private static final int N = 4;
        private static final int F = 8;
        private static final int m = 16;
        private static final int W = 32;
        private VertexConsumer a;
        private Projection X;
        private ScreenRect h;
        private boolean V;
        private boolean g;
        private boolean C;
        private int J = -1;
        private int z;
        private int O;
        private int I;
        private final float[] L = new float[4];
        private final float[] x = new float[4];
        private final float[] D = new float[4];
        private final float[] Y = new float[4];
        private final float[] e = new float[4];
        private final int[] v = new int[4];
        private final int[] K = new int[4];
        private final int[] p = new int[4];
        private final int[] s = new int[4];
        private final int[] r = new int[4];
        private float d;
        private float U;
        private float l;
        private float M;

        private Vertices y(VertexConsumer vertexConsumer, Projection projection, boolean bl, ScreenRect screenRect, Shape shape) {
            this.a = vertexConsumer;
            this.X = projection;
            this.V = bl;
            this.h = screenRect;
            this.g = shape == Shape.CORNERS;
            this.C = shape == Shape.SIZED;
            this.J = -1;
            this.z = 0;
            return this;
        }

        public void finish() {
            if (this.J == 3) {
                this.C();
            } else {
                for (int i = 0; i <= this.J; ++i) {
                    this.P(i);
                }
            }
            this.J = -1;
            this.z = 0;
            this.a = null;
        }

        public VertexConsumer vertex(float f, float f2, float f3) {
            GuiWarp.e(f, f2);
            if (!this.V) {
                double[] dArray = this.X.forward(f, f2);
                this.a.vertex((float)dArray[0], (float)dArray[1], f3);
                return this;
            }
            if (this.J == 3) {
                this.C();
                this.J = -1;
                this.z = 0;
            }
            ++this.J;
            this.L[this.J] = f;
            this.x[this.J] = f2;
            this.D[this.J] = f3;
            return this;
        }

        public VertexConsumer color(int n, int n2, int n3, int n4) {
            return this.color((n4 & 0xFF) << 24 | (n & 0xFF) << 16 | (n2 & 0xFF) << 8 | n3 & 0xFF);
        }

        public VertexConsumer color(int n) {
            if (!this.V) {
                this.a.color(n);
                return this;
            }
            this.v[this.J] = n;
            this.z |= 1;
            return this;
        }

        public VertexConsumer texture(float f, float f2) {
            if (!this.V) {
                this.a.texture(f, f2);
                return this;
            }
            this.Y[this.J] = f;
            this.e[this.J] = f2;
            this.z |= 2;
            return this;
        }

        public VertexConsumer overlay(int n, int n2) {
            if (!this.V) {
                this.a.overlay(n, n2);
                return this;
            }
            this.K[this.J] = n;
            this.p[this.J] = n2;
            this.z |= 4;
            return this;
        }

        public VertexConsumer light(int n, int n2) {
            if (!this.V) {
                this.a.light(n, n2);
                return this;
            }
            this.s[this.J] = n;
            this.r[this.J] = n2;
            this.z |= 8;
            return this;
        }

        public VertexConsumer normal(float f, float f2, float f3) {
            if (!this.V) {
                this.a.normal(f, f2, f3);
                return this;
            }
            this.d = f;
            this.U = f2;
            this.l = f3;
            this.z |= 0x10;
            return this;
        }

        public VertexConsumer lineWidth(float f) {
            if (!this.V) {
                this.a.lineWidth(f);
                return this;
            }
            this.M = f;
            this.z |= 0x20;
            return this;
        }

        private void P(int n) {
            double[] dArray = this.X.forward(this.L[n], this.x[n]);
            this.a.vertex((float)dArray[0], (float)dArray[1], this.D[n]);
            if ((this.z & 1) != 0) {
                this.a.color(this.v[n]);
            }
            if ((this.z & 2) != 0) {
                this.a.texture(this.Y[n], this.e[n]);
            }
            if ((this.z & 4) != 0) {
                this.a.overlay(this.K[n], this.p[n]);
            }
            if ((this.z & 8) != 0) {
                this.a.light(this.s[n], this.r[n]);
            }
            if ((this.z & 0x10) != 0) {
                this.a.normal(this.d, this.U, this.l);
            }
            if ((this.z & 0x20) != 0) {
                this.a.lineWidth(this.M);
            }
            if (this.C) {
                this.a.overlay(this.O, this.I);
            }
        }

        private void C() {
            int n;
            int n2;
            if (this.C) {
                this.O = Math.clamp((long)Math.round((Math.abs(this.Y[0]) - this.D[0]) * 64.0f), 0, Short.MAX_VALUE);
                this.I = Math.clamp((long)Math.round((Math.abs(this.e[0]) - this.D[0]) * 64.0f), 0, Short.MAX_VALUE);
            }
            if (this.g) {
                int n3;
                for (n3 = 0; n3 < 4; ++n3) {
                    if (this.X.front(this.L[n3], this.x[n3])) continue;
                    return;
                }
                for (n3 = 0; n3 < 4; ++n3) {
                    this.P(n3);
                }
                return;
            }
            float f = 0.0f;
            float f2 = 1.0f;
            float f3 = 0.0f;
            float f4 = 1.0f;
            if (this.h != null) {
                float[] fArray;
                float[] fArray2;
                if (this.L[0] == this.L[1] && this.L[3] == this.L[2] && this.x[0] == this.x[3] && this.x[1] == this.x[2]) {
                    fArray2 = Vertices.g(this.L[0], this.L[3], this.h.getLeft(), this.h.getRight());
                    fArray = Vertices.g(this.x[0], this.x[1], this.h.getTop(), this.h.getBottom());
                } else if (this.x[0] == this.x[1] && this.x[3] == this.x[2] && this.L[0] == this.L[3] && this.L[1] == this.L[2]) {
                    fArray2 = Vertices.g(this.x[0], this.x[3], this.h.getTop(), this.h.getBottom());
                    fArray = Vertices.g(this.L[0], this.L[1], this.h.getLeft(), this.h.getRight());
                } else {
                    fArray = new float[]{0.0f, 1.0f};
                    fArray2 = fArray;
                }
                if (fArray2 == null || fArray == null) {
                    return;
                }
                f = fArray2[0];
                f2 = fArray2[1];
                f3 = fArray[0];
                f4 = fArray[1];
            }
            boolean bl = f == 0.0f && f2 == 1.0f && f3 == 0.0f && f4 == 1.0f;
            float f5 = 0.0f;
            for (n2 = 0; n2 < 4; ++n2) {
                n = n2 + 1 & 3;
                f5 = Math.max(f5, (float)Math.hypot(this.L[n] - this.L[n2], this.x[n] - this.x[n2]));
            }
            n2 = Math.clamp((long)((int)Math.ceil((f5 *= Math.max(f2 - f, f4 - f3)) / 12.0f)), 1, 24);
            if (n2 == 1 && bl) {
                for (n = 0; n < 4; ++n) {
                    if (this.X.front(this.L[n], this.x[n])) continue;
                    return;
                }
                for (n = 0; n < 4; ++n) {
                    this.P(n);
                }
                return;
            }
            for (n = 0; n < n2; ++n) {
                float f6 = f + (f2 - f) * (float)n / (float)n2;
                float f7 = f + (f2 - f) * (float)(n + 1) / (float)n2;
                for (int i = 0; i < n2; ++i) {
                    float f8 = f3 + (f4 - f3) * (float)i / (float)n2;
                    float f9 = f3 + (f4 - f3) * (float)(i + 1) / (float)n2;
                    if (!this.q(f6, f8) || !this.q(f6, f9) || !this.q(f7, f9) || !this.q(f7, f8)) continue;
                    this.j(f6, f8);
                    this.j(f6, f9);
                    this.j(f7, f9);
                    this.j(f7, f8);
                }
            }
        }

        private static float[] g(float f, float f2, int n, int n2) {
            float[] fArray;
            if (f == f2) {
                float[] fArray2;
                if (f >= (float)n && f <= (float)n2) {
                    float[] fArray3 = new float[2];
                    fArray3[0] = 0.0f;
                    fArray2 = fArray3;
                    fArray3[1] = 1.0f;
                } else {
                    fArray2 = null;
                }
                return fArray2;
            }
            float f3 = ((float)n - f) / (f2 - f);
            float f4 = ((float)n2 - f) / (f2 - f);
            float f5 = Math.max(0.0f, Math.min(f3, f4));
            float f6 = Math.min(1.0f, Math.max(f3, f4));
            if (f6 > f5) {
                float[] fArray4 = new float[2];
                fArray4[0] = f5;
                fArray = fArray4;
                fArray4[1] = f6;
            } else {
                fArray = null;
            }
            return fArray;
        }

        private boolean q(float f, float f2) {
            float f3 = (1.0f - f) * (1.0f - f2);
            float f4 = (1.0f - f) * f2;
            float f5 = f * f2;
            float f6 = f * (1.0f - f2);
            return this.X.front(Vertices.v(this.L, f3, f4, f5, f6), Vertices.v(this.x, f3, f4, f5, f6));
        }

        private void j(float f, float f2) {
            float f3 = (1.0f - f) * (1.0f - f2);
            float f4 = (1.0f - f) * f2;
            float f5 = f * f2;
            float f6 = f * (1.0f - f2);
            double[] dArray = this.X.forward(Vertices.v(this.L, f3, f4, f5, f6), Vertices.v(this.x, f3, f4, f5, f6));
            this.a.vertex((float)dArray[0], (float)dArray[1], Vertices.v(this.D, f3, f4, f5, f6));
            if ((this.z & 1) != 0) {
                this.a.color(this.J(f3, f4, f5, f6));
            }
            if ((this.z & 2) != 0) {
                this.a.texture(Vertices.v(this.Y, f3, f4, f5, f6), Vertices.v(this.e, f3, f4, f5, f6));
            }
            if ((this.z & 4) != 0) {
                this.a.overlay(Math.round(Vertices.K(this.K, f3, f4, f5, f6)), Math.round(Vertices.K(this.p, f3, f4, f5, f6)));
            }
            if ((this.z & 8) != 0) {
                this.a.light(Math.round(Vertices.K(this.s, f3, f4, f5, f6)), Math.round(Vertices.K(this.r, f3, f4, f5, f6)));
            }
            if ((this.z & 0x10) != 0) {
                this.a.normal(this.d, this.U, this.l);
            }
            if ((this.z & 0x20) != 0) {
                this.a.lineWidth(this.M);
            }
            if (this.C) {
                this.a.overlay(this.O, this.I);
            }
        }

        private static float v(float[] fArray, float f, float f2, float f3, float f4) {
            return fArray[0] * f + fArray[1] * f2 + fArray[2] * f3 + fArray[3] * f4;
        }

        private static float K(int[] nArray, float f, float f2, float f3, float f4) {
            return (float)nArray[0] * f + (float)nArray[1] * f2 + (float)nArray[2] * f3 + (float)nArray[3] * f4;
        }

        private int J(float f, float f2, float f3, float f4) {
            int n = 0;
            for (int i = 0; i < 32; i += 8) {
                float f5 = (float)(this.v[0] >>> i & 0xFF) * f + (float)(this.v[1] >>> i & 0xFF) * f2 + (float)(this.v[2] >>> i & 0xFF) * f3 + (float)(this.v[3] >>> i & 0xFF) * f4;
                n |= Math.clamp((long)Math.round(f5), 0, 255) << i;
            }
            return n;
        }
    }

    public static final class Plane
    implements Projection {
        public static final double NEAR = 0.02;
        private final double o;
        private final double M;
        private final double a;
        private final double J;
        private final double T;
        private final double N;
        private final double i;
        private final double O;
        private final double G;
        private final double Y;
        private final double j;
        private final double E;
        private final double F;
        private final double S;
        private final double U;
        private final double x;
        private final double k;
        private final double A;

        public Plane(double d, double d2, double d3, double d4, double d5, double d6, double d7, double d8, double d9) {
            this.o = d;
            this.M = d2;
            this.a = d3;
            this.J = d4;
            this.T = d5;
            this.N = d6;
            this.i = d7;
            this.O = d8;
            this.G = d9;
            this.Y = d5 * d9 - d6 * d8;
            this.j = d3 * d8 - d2 * d9;
            this.E = d2 * d6 - d3 * d5;
            this.F = d6 * d7 - d4 * d9;
            this.S = d * d9 - d3 * d7;
            this.U = d3 * d4 - d * d6;
            this.x = d4 * d8 - d5 * d7;
            this.k = d2 * d7 - d * d8;
            this.A = d * d5 - d2 * d4;
        }

        public double depth(double d, double d2) {
            return this.i * d + this.O * d2 + this.G;
        }

        @Override
        public boolean front(double d, double d2) {
            return this.depth(d, d2) >= 0.02;
        }

        @Override
        public boolean clipsFlat() {
            return true;
        }

        @Override
        public double[] forward(double d, double d2) {
            double d3 = Math.max(0.02, this.depth(d, d2));
            return new double[]{(this.o * d + this.M * d2 + this.a) / d3, (this.J * d + this.T * d2 + this.N) / d3};
        }

        @Override
        public double[] inverse(double d, double d2) {
            double[] dArray;
            double d3 = this.Y * d + this.j * d2 + this.E;
            double d4 = this.F * d + this.S * d2 + this.U;
            double d5 = this.x * d + this.k * d2 + this.A;
            if (Math.abs(d5) < 1.0E-12) {
                return new double[]{-10000.0, -10000.0};
            }
            double d6 = d3 / d5;
            double d7 = d4 / d5;
            if (Double.isFinite(d6) && Double.isFinite(d7) && this.front(d6, d7)) {
                double[] dArray2 = new double[2];
                dArray2[0] = d6;
                dArray = dArray2;
                dArray2[1] = d7;
            } else {
                double[] dArray3 = new double[2];
                dArray3[0] = -10000.0;
                dArray = dArray3;
                dArray3[1] = -10000.0;
            }
            return dArray;
        }

        @Override
        public double[] bounds(double d, double d2, double d3, double d4) {
            double[] dArray;
            double d5;
            double d6;
            double[][] dArrayArray = new double[][]{{d, d2}, {d, d4}, {d3, d4}, {d3, d2}};
            double d7 = d6 = Double.POSITIVE_INFINITY;
            double d8 = d5 = Double.NEGATIVE_INFINITY;
            boolean bl = false;
            for (int i = 0; i < 4; ++i) {
                double[] dArray2 = dArrayArray[i];
                double[] dArray3 = dArrayArray[i + 1 & 3];
                double d9 = this.depth(dArray2[0], dArray2[1]) - 0.02;
                double d10 = this.depth(dArray3[0], dArray3[1]) - 0.02;
                if (d9 >= 0.0) {
                    double[] dArray4 = this.forward(dArray2[0], dArray2[1]);
                    bl = true;
                    d6 = Math.min(d6, dArray4[0]);
                    d7 = Math.min(d7, dArray4[1]);
                    d5 = Math.max(d5, dArray4[0]);
                    d8 = Math.max(d8, dArray4[1]);
                }
                if (d9 >= 0.0 == d10 >= 0.0) continue;
                double d11 = d9 / (d9 - d10);
                double[] dArray5 = this.forward(dArray2[0] + (dArray3[0] - dArray2[0]) * d11, dArray2[1] + (dArray3[1] - dArray2[1]) * d11);
                bl = true;
                d6 = Math.min(d6, dArray5[0]);
                d7 = Math.min(d7, dArray5[1]);
                d5 = Math.max(d5, dArray5[0]);
                d8 = Math.max(d8, dArray5[1]);
            }
            if (bl) {
                double[] dArray6 = new double[4];
                dArray6[0] = d6;
                dArray6[1] = d7;
                dArray6[2] = d5;
                dArray = dArray6;
                dArray6[3] = d8;
            } else {
                double[] dArray7 = new double[4];
                dArray7[0] = -10000.0;
                dArray7[1] = -10000.0;
                dArray7[2] = -10000.0;
                dArray = dArray7;
                dArray7[3] = -10000.0;
            }
            return dArray;
        }
    }

    public record Frame(double pivotX, double pivotY, double targetX, double targetY, double scale, double sin, double cos, double focal) implements Projection
    {
        public static Frame of(double d, double d2, double d3, double d4, double d5, double d6, double d7) {
            return new Frame(d, d2, d3, d4, d5, Math.sin(d6), Math.cos(d6), d7);
        }

        @Override
        public double[] forward(double d, double d2) {
            double d3 = (d - this.pivotX) * this.scale;
            double d4 = (d2 - this.pivotY) * this.scale;
            double d5 = this.focal / Math.max(this.focal * 0.2, this.focal + d3 * this.sin);
            return new double[]{this.targetX + d3 * this.cos * d5, this.targetY + d4 * d5};
        }

        @Override
        public double[] inverse(double d, double d2) {
            double d3 = d - this.targetX;
            double d4 = d2 - this.targetY;
            double d5 = this.focal * this.cos - d3 * this.sin;
            if (d5 <= this.focal * 0.001) {
                return new double[]{-10000.0, -10000.0};
            }
            double d6 = d3 * this.focal / d5;
            double d7 = this.focal / Math.max(this.focal * 0.2, this.focal + d6 * this.sin);
            return new double[]{this.pivotX + d6 / this.scale, this.pivotY + d4 / d7 / this.scale};
        }

        @Override
        public double[] bounds(double d, double d2, double d3, double d4) {
            double[] dArray = this.forward(d, d2);
            double[] dArray2 = this.forward(d, d4);
            double[] dArray3 = this.forward(d3, d4);
            double[] dArray4 = this.forward(d3, d2);
            return new double[]{Math.min(Math.min(dArray[0], dArray2[0]), Math.min(dArray3[0], dArray4[0])), Math.min(Math.min(dArray[1], dArray2[1]), Math.min(dArray3[1], dArray4[1])), Math.max(Math.max(dArray[0], dArray2[0]), Math.max(dArray3[0], dArray4[0])), Math.max(Math.max(dArray[1], dArray2[1]), Math.max(dArray3[1], dArray4[1]))};
        }
    }
}

