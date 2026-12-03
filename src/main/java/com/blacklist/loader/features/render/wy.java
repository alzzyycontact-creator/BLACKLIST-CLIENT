/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.module.modules.render.CustomCrosshair
 *  com.blacklist.render.CrosshairDrawing
 */
package com.blacklist.loader.features.render;

import com.blacklist.module.modules.render.CustomCrosshair;
import com.blacklist.render.CrosshairDrawing;
import java.awt.BasicStroke;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.geom.AffineTransform;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.PathIterator;
import java.awt.geom.Rectangle2D;
import java.io.IOException;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class wy {
    public static final String K = "Draw Your Own";
    public static final List<String> h = CustomCrosshair.SHAPES;
    private static final double o = 7.0;
    public static final double B = 0.65;
    public static final double L = 1.0;
    public static final double p = 0.5;
    public static final double m = 8.0;
    private static final int D = 8;
    static final String P = "/assets/blacklist-client/font/semibold.ttf";
    private static Shape t;
    private final x y;
    private final double x;
    private final double F;
    private final double N;
    private final boolean e;
    private final Area a;

    public wy(x x2) {
        this.y = x2;
        double d2 = x2.G;
        long l5 = Math.max(1L, Math.round((double)x2.B * d2));
        this.x = d2 >= 1.0 ? (double)l5 / d2 : (double)x2.B;
        this.F = x2.H ? Math.min(1.0, (double)Math.max(1L, Math.round(0.65 * d2)) / d2) : 0.0;
        double d3 = (double)x2.W / 7.0;
        long l9 = (long)Math.floor(d3 * d2 + 1.0E-9);
        this.N = d2 >= 1.0 && l9 >= 1L ? (double)l9 / d2 : d3;
        this.e = wy.B(x2.D) && l5 % 2L == 1L || K.equals(x2.D) && d2 >= 1.0 && l9 % 2L == 1L;
        this.a = this.p();
    }

    public static boolean B(String string) {
        return CustomCrosshair.STROKED.contains(string);
    }

    public static double q(double d2) {
        return Math.clamp((double)Math.round(d2 * 8.0) / 8.0, 0.5, 8.0);
    }

    public static int b(int n2, int n3, boolean bl) {
        return (int)Math.ceil(Math.max((double)n2 + (double)n3 / 2.0, (double)n2 / 2.0 + (double)n3) + (bl ? 1.0 : 0.0) + 1.0);
    }

    public static int e(String string, int n2, int n3, boolean bl) {
        if (!K.equals(string)) {
            return wy.b(n2, n3, bl);
        }
        return (int)Math.ceil(7.5 * (double)n2 / 7.0 * Math.sqrt(2.0) + (bl ? 1.0 : 0.0) + 1.0);
    }

    public boolean m(double d2, double d3) {
        return this.a.contains(d2, d3);
    }

    private double P(double d2) {
        if (this.y.G < 1.0) {
            return d2;
        }
        double d3 = this.e ? 0.5 : 0.0;
        return ((double)Math.round(d2 * this.y.G - d3) + d3) / this.y.G;
    }

    private Area p() {
        double d2 = this.y.W;
        return switch (this.y.D) {
            case "Star of David" -> {
                double var5_4 = Math.max(d2 - this.x, d2 / 2.0) / 2.0;
                double var7_6 = Math.floor(var5_4 * this.y.G) / this.y.G;
                double var9_8 = this.y.G < 1.0 || var7_6 <= 0.0 ? var5_4 : var7_6;
                double var11_10 = 2.0 * var9_8;
                double var13_12 = var11_10 * Math.sqrt(3.0) / 2.0;
                Path2D.Double var15_13 = new Path2D.Double();
                var15_13.moveTo(0.0, -var11_10);
                var15_13.lineTo(var13_12, var9_8);
                var15_13.lineTo(-var13_12, var9_8);
                var15_13.closePath();
                var15_13.moveTo(0.0, var11_10);
                var15_13.lineTo(-var13_12, -var9_8);
                var15_13.lineTo(var13_12, -var9_8);
                var15_13.closePath();
                yield new Area(new BasicStroke((float)this.x, 0, 0, 10.0f).createStrokedShape(var15_13));
            }
            case "67" -> wy.g(wy.e(), d2);
            case K -> this.Z();
            case "Cross" -> {
                double var5_5 = this.P(Math.max(1.0, d2 * 0.3));
                double var7_7 = this.x / 2.0;
                double var9_9 = this.P(d2);
                Area var11_11 = new Area(new Rectangle2D.Double(-var9_9, -var7_7, var9_9 - var5_5, this.x));
                var11_11.add(new Area(new Rectangle2D.Double(var5_5, -var7_7, var9_9 - var5_5, this.x)));
                var11_11.add(new Area(new Rectangle2D.Double(-var7_7, var5_5, this.x, var9_9 - var5_5)));
                var11_11.add(new Area(new Rectangle2D.Double(-var7_7, -var9_9, this.x, var9_9 - var5_5)));
                yield var11_11;
            }
            case "Dot" -> wy.f(Math.max(1.0, d2 / 3.0));
            case "Heart" -> wy.g(wy.B(), d2);
            case "Star" -> wy.g(wy.x(), d2);
            case "Crown" -> wy.g(wy.L(), d2);
            default -> throw new IllegalStateException(this.y.D);
        };
    }

    private Area Z() {
        Area area = new Area();
        double d2 = -15.0 * this.N / 2.0;
        for (int i2 = 0; i2 < 15; ++i2) {
            for (int i3 = 0; i3 < 15; ++i3) {
                if (!this.y.s.filled(i3, i2)) continue;
                int n2 = i3;
                while (n2 + 1 < 15 && this.y.s.filled(n2 + 1, i2)) {
                    ++n2;
                }
                area.add(new Area(new Rectangle2D.Double(d2 + (double)i3 * this.N, d2 + (double)i2 * this.N, (double)(n2 - i3 + 1) * this.N, this.N)));
                i3 = n2;
            }
        }
        return area;
    }

    private static Area f(double d2) {
        return new Area(new Ellipse2D.Double(-d2, -d2, 2.0 * d2, 2.0 * d2));
    }

    private static Path2D.Double n(double ... dArray) {
        Path2D.Double double_ = new Path2D.Double();
        double_.moveTo(dArray[0], dArray[1]);
        for (int i2 = 2; i2 < dArray.length; i2 += 2) {
            double_.lineTo(dArray[i2], dArray[i2 + 1]);
        }
        double_.closePath();
        return double_;
    }

    private static Area g(Shape shape, double d2) {
        Rectangle2D rectangle2D = shape.getBounds2D();
        Area area = new Area(shape).createTransformedArea(AffineTransform.getTranslateInstance(-rectangle2D.getCenterX(), -rectangle2D.getCenterY()));
        double d3 = 0.0;
        double[] dArray = new double[6];
        PathIterator pathIterator = area.getPathIterator(null, 0.001);
        while (!pathIterator.isDone()) {
            if (pathIterator.currentSegment(dArray) != 4) {
                d3 = Math.max(d3, Math.hypot(dArray[0], dArray[1]));
            }
            pathIterator.next();
        }
        return area.createTransformedArea(AffineTransform.getScaleInstance(d2 / d3, d2 / d3));
    }

    private static Shape B() {
        Path2D.Double double_ = new Path2D.Double();
        for (int i2 = 0; i2 < 160; ++i2) {
            double d2 = (double)(i2 * 2) * Math.PI / 160.0;
            double d3 = Math.sin(d2);
            double d4 = 16.0 * d3 * d3 * d3;
            double d5 = -(13.0 * Math.cos(d2) - 5.0 * Math.cos(2.0 * d2) - 2.0 * Math.cos(3.0 * d2) - Math.cos(4.0 * d2));
            if (i2 == 0) {
                double_.moveTo(d4, d5);
                continue;
            }
            double_.lineTo(d4, d5);
        }
        double_.closePath();
        return double_;
    }

    private static Shape x() {
        double[] dArray = new double[20];
        for (int i2 = 0; i2 < 10; ++i2) {
            double d2 = -1.5707963267948966 + (double)i2 * Math.PI / 5.0;
            double d3 = i2 % 2 == 0 ? 1.0 : 0.46;
            dArray[i2 * 2] = Math.cos(d2) * d3;
            dArray[i2 * 2 + 1] = Math.sin(d2) * d3;
        }
        return wy.n(dArray);
    }

    private static Shape L() {
        Area area = new Area(wy.n(-0.9, 0.45, -0.9, -0.4, -0.45, 0.05, 0.0, -0.62, 0.45, 0.05, 0.9, -0.4, 0.9, 0.45));
        area.add(new Area(new Rectangle2D.Double(-0.9, 0.55, 1.8, 0.32)));
        for (double[] dArray : new double[][]{{-0.9, -0.5}, {0.0, -0.72}, {0.9, -0.5}}) {
            area.add(new Area(new Ellipse2D.Double(dArray[0] - 0.14, dArray[1] - 0.14, 0.28, 0.28)));
        }
        return area;
    }

    static synchronized Shape e() {
        Shape shape;
        block10: {
            if (t != null) {
                return t;
            }
            InputStream inputStream = wy.class.getResourceAsStream(P);
            try {
                if (inputStream == null) {
                    throw new IllegalStateException("Missing /assets/blacklist-client/font/semibold.ttf");
                }
                Font font = Font.createFont(0, inputStream).deriveFont(100.0f);
                shape = t = font.createGlyphVector(new FontRenderContext(null, true, true), "67").getOutline();
                if (inputStream == null) break block10;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream != null) {
                        try {
                            inputStream.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (FontFormatException | IOException exception) {
                    throw new IllegalStateException("Could not read the 67 font", exception);
                }
            }
            inputStream.close();
        }
        return shape;
    }

    public l l() {
        Object object;
        float[] fArray;
        int n2;
        double d2 = this.y.G;
        double d3 = (K.equals(this.y.D) ? 15.0 * this.N / 2.0 : Math.max((double)this.y.W + this.x / 2.0, (double)this.y.W / 2.0 + this.x)) + this.F;
        int n3 = (int)Math.ceil(d3 * d2) + 2;
        int n4 = n2 = 2 * n3 + (this.e ? 1 : 0);
        float[] fArray2 = fArray = this.Z(this.a, n2, n4);
        if (this.F > 0.0) {
            object = new Area(this.a);
            ((Area)object).add(new Area(new BasicStroke((float)(2.0 * this.F), 1, 1).createStrokedShape(this.a)));
            fArray2 = this.Z((Area)object, n2, n4);
        }
        int[] pixels = new int[n2 * n4 * 2];
        for (int i2 = 0; i2 < n2 * n4; ++i2) {
            int n5 = wy.a(fArray[i2]);
            int n6 = Math.max(n5, wy.a(fArray2[i2]));
            pixels[i2] = n5 << 24 | 0xFFFFFF;
            pixels[n2 * n4 + i2] = n6 - n5 << 24 | 0xFFFFFF;
        }
        return new l(n2, n4, d2, pixels);
    }

    private static int a(float f2) {
        return Math.round(Math.clamp(f2, 0.0f, 1.0f) * 255.0f);
    }

    private float[] Z(Area area, int n4, int n5) {
        AffineTransform affineTransform = new AffineTransform();
        affineTransform.translate((double)n4 / 2.0, (double)n5 / 2.0);
        affineTransform.scale(this.y.G, this.y.G);
        PathIterator pathIterator = area.getPathIterator(affineTransform, 0.02);
        boolean bl = pathIterator.getWindingRule() == 0;
        ArrayList<double[]> arrayList = new ArrayList<double[]>();
        double[] dArray = new double[6];
        double d2 = 0.0;
        double d3 = 0.0;
        double d4 = 0.0;
        double d5 = 0.0;
        while (!pathIterator.isDone()) {
            switch (pathIterator.currentSegment(dArray)) {
                case 0: {
                    d2 = d4 = dArray[0];
                    d3 = d5 = dArray[1];
                    break;
                }
                case 1: {
                    wy.R(arrayList, d4, d5, dArray[0], dArray[1]);
                    d4 = dArray[0];
                    d5 = dArray[1];
                    break;
                }
                case 4: {
                    wy.R(arrayList, d4, d5, d2, d3);
                    d4 = d2;
                    d5 = d3;
                    break;
                }
                default: {
                    throw new IllegalStateException("Unflattened crosshair segment");
                }
            }
            pathIterator.next();
        }
        float[] fArray = new float[n4 * n5];
        double[] dArray2 = new double[arrayList.size()];
        int[] nArray = new int[arrayList.size()];
        Integer[] integerArray = new Integer[arrayList.size()];
        for (int i2 = 0; i2 < n5 * 8; ++i2) {
            double d6 = ((double)i2 + 0.5) / 8.0;
            int n6 = 0;
            for (double[] dArray3 : arrayList) {
                if (d6 < dArray3[1] || d6 >= dArray3[3]) continue;
                dArray2[n6] = dArray3[0] + (d6 - dArray3[1]) / (dArray3[3] - dArray3[1]) * (dArray3[2] - dArray3[0]);
                nArray[n6] = (int)dArray3[4];
                integerArray[n6] = n6++;
            }
            if (n6 < 2) continue;
            Arrays.sort(integerArray, 0, n6, (n2, n3) -> Double.compare(dArray2[n2], dArray2[n3]));
            int n7 = 0;
            int n8 = i2 / 8 * n4;
            for (int i3 = 0; i3 < n6 - 1; ++i3) {
                boolean bl2 = false;
                boolean bl3 = bl ? (n7 & 1) != 0 : (bl2 = (n7 += nArray[integerArray[i3]]) != 0);
                if (!bl2) continue;
                wy.Q(fArray, n8, n4, dArray2[integerArray[i3]], dArray2[integerArray[i3 + 1]]);
            }
        }
        return fArray;
    }

    private static void R(List<double[]> list, double d2, double d3, double d4, double d5) {
        double[] dArray;
        if (d3 == d5) {
            return;
        }
        if (d3 < d5) {
            double[] dArray2 = new double[5];
            dArray2[0] = d2;
            dArray2[1] = d3;
            dArray2[2] = d4;
            dArray2[3] = d5;
            dArray = dArray2;
            dArray2[4] = 1.0;
        } else {
            double[] dArray3 = new double[5];
            dArray3[0] = d4;
            dArray3[1] = d5;
            dArray3[2] = d2;
            dArray3[3] = d3;
            dArray = dArray3;
            dArray3[4] = -1.0;
        }
        list.add(dArray);
    }

    private static void Q(float[] fArray, int n2, int n3, double d2, double d3) {
        d2 = Math.max(0.0, d2);
        if ((d3 = Math.min((double)n3, d3)) <= d2) {
            return;
        }
        float f2 = 0.125f;
        int n4 = (int)d2;
        int n5 = Math.min(n3 - 1, (int)Math.ceil(d3) - 1);
        for (int i2 = n4; i2 <= n5; ++i2) {
            int n6 = n2 + i2;
            fArray[n6] = fArray[n6] + (float)(Math.min(d3, (double)(i2 + 1)) - Math.max(d2, (double)i2)) * f2;
        }
    }

    public static final class x {
        private final String D;
        private final int W;
        private final int B;
        private final boolean H;
        private final double G;
        private final CrosshairDrawing s;

        public x(String string, int n2, int n3, boolean bl, double d2, CrosshairDrawing crosshairDrawing) {
            if (!h.contains(string) || n2 < 2 || n2 > 24 || n3 < 1 || n3 > 5 || !(d2 >= 0.5) || !(d2 <= 8.0) || wy.K.equals(string) && crosshairDrawing == null) {
                throw new IllegalArgumentException("Invalid crosshair geometry");
            }
            if (!wy.K.equals(string)) {
                crosshairDrawing = null;
            }
            this.D = string;
            this.W = n2;
            this.B = n3;
            this.H = bl;
            this.G = d2;
            this.s = crosshairDrawing;
        }

        public x(String string, int n2, int n3, boolean bl, double d2) {
            this(string, n2, n3, bl, d2, (CrosshairDrawing)(wy.K.equals(string) ? CrosshairDrawing.DEFAULT : null));
        }




        public String j() {
            return this.D;
        }

        public int size() {
            return this.W;
        }

        public int y() {
            return this.B;
        }

        public boolean P() {
            return this.H;
        }

        public double w() {
            return this.G;
        }

        public CrosshairDrawing S() {
            return this.s;
        }
    }

    public static final class l {
        private final int L;
        private final int h;
        private final double U;
        private final int[] D;

        public l(int n2, int n3, double d2, int[] nArray) {
            this.L = n2;
            this.h = n3;
            this.U = d2;
            this.D = nArray;
        }




        public int m() {
            return this.L;
        }

        public int a() {
            return this.h;
        }

        public double h() {
            return this.U;
        }

        public int[] j() {
            return this.D;
        }
    }
}

