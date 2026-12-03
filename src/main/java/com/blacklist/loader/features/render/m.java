/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.mapart.MapartImage$Fit
 */
package com.blacklist.loader.features.render;

import com.blacklist.mapart.MapartImage;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.Arrays;

public final class m {
    public static final int X = 128;
    public static final long j = 0x2000000L;
    static final int o = 8192;

    private m() {
    }

    /*
     * Exception decompiling
     */
    public static w g(byte[] var0) throws IOException {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.util.ConfusedCFRException: Started 2 blocks at once
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.getStartingBlocks(Op04StructuredStatement.java:412)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op04StructuredStatement.buildNestedBlocks(Op04StructuredStatement.java:487)
         *     at org.benf.cfr.reader.bytecode.analysis.opgraph.Op03SimpleStatement.createInitialStructuredBlock(Op03SimpleStatement.java:736)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisInner(CodeAnalyser.java:850)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysisOrWrapFail(CodeAnalyser.java:278)
         *     at org.benf.cfr.reader.bytecode.CodeAnalyser.getAnalysis(CodeAnalyser.java:201)
         *     at org.benf.cfr.reader.entities.attributes.AttributeCode.analyse(AttributeCode.java:94)
         *     at org.benf.cfr.reader.entities.Method.analyse(Method.java:531)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseMid(ClassFile.java:1055)
         *     at org.benf.cfr.reader.entities.ClassFile.analyseTop(ClassFile.java:942)
         *     at org.benf.cfr.reader.Driver.doJarVersionTypes(Driver.java:257)
         *     at org.benf.cfr.reader.Driver.doJar(Driver.java:139)
         *     at org.benf.cfr.reader.CfrDriverImpl.analyse(CfrDriverImpl.java:76)
         *     at org.benf.cfr.reader.Main.main(Main.java:54)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public static int[] K(w w10, MapartImage.Fit fit) {
        double d2 = w10.V();
        double d3 = w10.H();
        double d4 = 0.0;
        double d5 = 0.0;
        double d6 = d2;
        double d7 = d3;
        double d8 = 0.0;
        double d9 = 0.0;
        double d10 = 128.0;
        double d11 = 128.0;
        if (fit == MapartImage.Fit.FILL) {
            if (d2 / d3 > 1.0) {
                d6 = d3;
                d4 = (d2 - d6) / 2.0;
            } else {
                d7 = d2;
                d5 = (d3 - d7) / 2.0;
            }
        } else if (fit == MapartImage.Fit.FIT) {
            if (d2 / d3 > 1.0) {
                d11 = 128.0 * d3 / d2;
                d9 = (128.0 - d11) / 2.0;
            } else {
                d10 = 128.0 * d2 / d3;
                d8 = (128.0 - d10) / 2.0;
            }
        }
        int[] nArray = new int[16384];
        int[] nArray2 = w10.n();
        int n2 = w10.V();
        int n3 = w10.H();
        for (int i2 = 0; i2 < 128; ++i2) {
            double d12 = ((double)i2 - d9) / d11;
            double d13 = ((double)(i2 + 1) - d9) / d11;
            if (d13 <= 0.0 || d12 >= 1.0) continue;
            double d14 = d5 + Math.max(0.0, d12) * d7;
            double d15 = d5 + Math.min(1.0, d13) * d7;
            for (int i3 = 0; i3 < 128; ++i3) {
                double d16 = ((double)i3 - d8) / d10;
                double d17 = ((double)(i3 + 1) - d8) / d10;
                if (d17 <= 0.0 || d16 >= 1.0) continue;
                double d18 = d4 + Math.max(0.0, d16) * d6;
                double d19 = d4 + Math.min(1.0, d17) * d6;
                nArray[i2 * 128 + i3] = m.v(nArray2, n2, n3, d18, d14, d19, d15);
            }
        }
        return nArray;
    }

    private static int v(int[] nArray, int n2, int n3, double d2, double d3, double d4, double d5) {
        int n4;
        double d6 = 0.0;
        double d7 = 0.0;
        double d8 = 0.0;
        double d9 = 0.0;
        double d10 = 0.0;
        int n5 = (int)Math.floor(d2);
        int n6 = Math.min(n2, (int)Math.ceil(d4));
        int n7 = (int)Math.floor(d3);
        int n8 = Math.min(n3, (int)Math.ceil(d5));
        for (n4 = Math.max(0, n7); n4 < Math.max(n7 + 1, n8); ++n4) {
            double d11 = Math.min((double)(n4 + 1), d5) - Math.max((double)n4, d3);
            if (d11 <= 0.0) {
                d11 = 1.0E-6;
            }
            int n9 = Math.min(n3 - 1, n4) * n2;
            for (int i2 = Math.max(0, n5); i2 < Math.max(n5 + 1, n6); ++i2) {
                double d12 = Math.min((double)(i2 + 1), d4) - Math.max((double)i2, d2);
                if (d12 <= 0.0) {
                    d12 = 1.0E-6;
                }
                int n10 = nArray[n9 + Math.min(n2 - 1, i2)];
                double d13 = d12 * d11;
                double d14 = (double)(n10 >>> 24) / 255.0;
                d6 += d14 * d13;
                d7 += (double)(n10 >> 16 & 0xFF) * d14 * d13;
                d8 += (double)(n10 >> 8 & 0xFF) * d14 * d13;
                d9 += (double)(n10 & 0xFF) * d14 * d13;
                d10 += d13;
            }
        }
        if (d10 <= 0.0 || d6 <= 0.0) {
            return 0;
        }
        n4 = (int)Math.round(d6 / d10 * 255.0);
        return n4 << 24 | m.C(d7 / d6) << 16 | m.C(d8 / d6) << 8 | m.C(d9 / d6);
    }

    private static int C(double d2) {
        return Math.clamp(Math.round(d2), 0, 255);
    }

    public static int[] L(int[] nArray, int[] nArray2, boolean bl) {
        int[] nArray3 = new int[nArray.length];
        float[] fArray = bl ? new float[780] : null;
        for (int i2 = 0; i2 < 128; ++i2) {
            if (bl) {
                System.arraycopy(fArray, 390, fArray, 0, 390);
                Arrays.fill(fArray, 390, fArray.length, 0.0f);
            }
            for (int i3 = 0; i3 < 128; ++i3) {
                int n2 = nArray[i2 * 128 + i3];
                if (n2 >>> 24 < 128) continue;
                float f2 = n2 >> 16 & 0xFF;
                float f3 = n2 >> 8 & 0xFF;
                float f4 = n2 & 0xFF;
                int n3 = (i3 + 1) * 3;
                if (bl) {
                    f2 += fArray[n3];
                    f3 += fArray[n3 + 1];
                    f4 += fArray[n3 + 2];
                }
                int n4 = m.L(nArray2, f2, f3, f4);
                nArray3[i2 * 128 + i3] = n4 | 0xFF000000;
                if (!bl) continue;
                float f5 = f2 - (float)(n4 >> 16 & 0xFF);
                float f6 = f3 - (float)(n4 >> 8 & 0xFF);
                float f7 = f4 - (float)(n4 & 0xFF);
                m.b(fArray, n3 + 3, f5, f6, f7, 0.4375f);
                int n5 = 390 + n3;
                m.b(fArray, n5 - 3, f5, f6, f7, 0.1875f);
                m.b(fArray, n5, f5, f6, f7, 0.3125f);
                m.b(fArray, n5 + 3, f5, f6, f7, 0.0625f);
            }
        }
        return nArray3;
    }

    private static void b(float[] fArray, int n2, float f2, float f3, float f4, float f5) {
        int n3 = n2;
        fArray[n3] = fArray[n3] + f2 * f5;
        int n4 = n2 + 1;
        fArray[n4] = fArray[n4] + f3 * f5;
        int n5 = n2 + 2;
        fArray[n5] = fArray[n5] + f4 * f5;
    }

    static int L(int[] nArray, float f2, float f3, float f4) {
        int n2 = nArray[0];
        double d2 = Double.MAX_VALUE;
        for (int n3 : nArray) {
            float f5 = n3 >> 16 & 0xFF;
            double d3 = (f2 + f5) / 2.0f;
            double d4 = f2 - f5;
            float f6 = n3 >> 8 & 0xFF;
            double d5 = f3 - f6;
            float f7 = n3 & 0xFF;
            double d6 = f4 - f7;
            double d7 = (2.0 + d3 / 256.0) * d4 * d4 + 4.0 * d5 * d5 + (2.0 + (255.0 - d3) / 256.0) * d6 * d6;
            if (!(d7 < d2)) continue;
            d2 = d7;
            n2 = n3;
        }
        return n2;
    }

    public static final class w {
        private final int v;
        private final int z;
        private final int[] K;

        public w(int n2, int n3, int[] nArray) {
            this.v = n2;
            this.z = n3;
            this.K = nArray;
        }




        public int V() {
            return this.v;
        }

        public int H() {
            return this.z;
        }

        public int[] n() {
            return this.K;
        }
    }
}

