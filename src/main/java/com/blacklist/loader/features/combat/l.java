/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.combat;

public final class l {
    public static final double t = 0.05;
    public static final double z = 0.35;
    private static final double a = 720.0;

    public static double s(double d2) {
        return d2 - Math.floor((d2 + 180.0) / 360.0) * 360.0;
    }

    public static double p(double d2, double d3, boolean bl) {
        return Math.hypot(l.s(d2), bl ? d3 : 0.0);
    }

    public static boolean h(double d2, double d3) {
        return Double.isFinite(d2) && d2 <= Math.clamp(d3, 0.0, 180.0) / 2.0;
    }

    public static boolean i(double d2, int n2, double d3, int n3, boolean bl) {
        double d4 = bl ? Math.max(2.0, d3 * 0.15) : 0.0;
        return d2 < d3 - d4 - 1.0E-7 || !bl && Math.abs(d2 - d3) <= 1.0E-7 && n2 < n3;
    }

    public static boolean N(double d2, double d3, double d4, double d5, boolean bl) {
        return d2 * d4 < -1.0E-5 || bl && d3 * d5 < -1.0E-5;
    }

    private l() {
    }

    public static final class y {
        private long O;
        private boolean J;

        public double d(long l5) {
            long l9 = this.O == 0L ? 0L : l5 - this.O;
            this.J = this.O != 0L && (l9 <= 0L || l9 > 250000000L);
            this.O = l5;
            return l9 <= 0L ? 0.0 : Math.min((double)l9 / 1.0E9, 0.05);
        }

        public boolean c() {
            return this.J;
        }

        public void clear() {
            this.O = 0L;
            this.J = false;
        }
    }

    public static final class k {
        private double C;
        private double A;

        public double M(double d2, double d3, double d4) {
            if (!Double.isFinite(d2) || !Double.isFinite(d3) || !Double.isFinite(d4) || d3 <= 0.0 || d4 <= 0.0) {
                this.clear();
                return 0.0;
            }
            double d5 = Math.min(d3, 0.05);
            if (Math.abs(d2) <= 0.35) {
                this.clear();
                return 0.0;
            }
            double d6 = Math.clamp(d2 * 8.0, -d4, d4);
            if (this.C * d2 < 0.0) {
                this.C = 0.0;
            }
            double d7 = this.C = Math.clamp(this.C, -d4, d4);
            this.C += Math.clamp(d6 - this.C, -720.0 * d5, 720.0 * d5);
            double d8 = (d7 + this.C) * 0.5 * d5;
            return Math.copySign(Math.min(Math.min(Math.abs(d8), d4 * d5), Math.max(0.0, Math.abs(d2) - 0.35)), d2);
        }

        public float w(float f2, double d2, boolean bl) {
            double d3 = (double)f2 + d2 + this.A;
            if (bl) {
                d3 = Math.clamp(d3, -90.0, 90.0);
            }
            float f3 = (float)d3;
            this.A = d3 - (double)f3;
            return f3;
        }

        public void clear() {
            this.A = 0.0;
            this.C = 0.0;
        }

        public double z() {
            return this.C;
        }
    }
}

