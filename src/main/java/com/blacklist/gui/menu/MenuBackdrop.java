package com.blacklist.gui.menu;


public final class MenuBackdrop {
    public static final int LAYERS = 6;
    public static final int SEGMENTS = 96;
    public static final int LOGOS = 18;
    public static final int BANDS = 4;
    private static final double[] CROSS_SECTION = new double[]{0.0, 0.67, 0.9, 0.975, 1.0};
    private static final double[] FOLD_BRIGHTNESS = new double[]{0.0, 0.08, 0.5, 1.0, 0.35};
    public static final int BACKGROUND = -16185079;
    private final CinematicParticles clock = new CinematicParticles();
    private double elapsedSeconds;

    public void update(long l, boolean bl, double d) {
        double d2 = this.clock.seconds();
        this.clock.update(l, bl && d > 0.0);
        this.elapsedSeconds += (this.clock.seconds() - d2) * Math.clamp(d, 0.0, 1.0);
    }

    public double seconds() {
        return this.elapsedSeconds;
    }

    public static double sideWidth(int n, int n2) {
        return Math.max(0.0, Math.min((double)n * 0.34, (double)(n - CinematicLayout.calculate(n, n2).menuWidth()) / 2.0 - 18.0));
    }

    public static double edge(double d, double d2, int n, boolean bl) {
        double d3 = bl ? 1.8 : 0.0;
        double d4 = 0.7 + 0.15 * Math.sin(d * 4.5 + d2 * 0.075 + d3) + 0.08 * Math.sin(d * 8.2 - d2 * 0.045 + d3 * 0.6 + (double)n * 0.19);
        return d4 * (1.0 - (double)n * 0.133);
    }

    public static int shade(double d, int n, boolean bl) {
        return MenuBackdrop.shade(d, n, bl, 1.0);
    }

    public static double crossSection(int n) {
        return CROSS_SECTION[n];
    }

    public static int shade(double d, int n, boolean bl, double d2) {
        double d3 = 0.5 + 0.5 * Math.cos(d * 3.8 + (bl ? 1.5 : -0.6));
        double d4 = 0.0;
        for (int i = 1; i < MenuBackdrop.CROSS_SECTION.length; ++i) {
            if (!(d2 <= MenuBackdrop.CROSS_SECTION[i])) continue;
            double d5 = Math.clamp((d2 - MenuBackdrop.CROSS_SECTION[i - 1]) / (MenuBackdrop.CROSS_SECTION[i] - MenuBackdrop.CROSS_SECTION[i - 1]), 0.0, 1.0);
            d4 = FOLD_BRIGHTNESS[i - 1] + (FOLD_BRIGHTNESS[i] - FOLD_BRIGHTNESS[i - 1]) * d5;
            break;
        }
        double d6 = 8.0 + (double)n * 0.65 + d3 * 2.0;
        double d7 = 17.0 + (double)n * 2.4 + d3 * (9.0 + (double)n * 0.6);
        int n2 = (int)Math.round(d6 + (d7 - d6) * d4);
        int red = Math.min(255, n2 + 6);
        int blue = Math.max(0, n2 - 2);
        return 0xFF000000 | red << 16 | n2 << 8 | blue;
    }

    public Logo logo(int n, int n2, int n3) {
        return MenuBackdrop.logo(n, n2, n3, this.elapsedSeconds);
    }

    public static Logo logo(int n, int n2, int n3, double d) {
        double d2;
        boolean bl = n % 2 != 0;
        double d3 = 0.25 + MenuBackdrop.deterministicUnit(n, 3) * 0.75;
        double d4 = 8.0 + d3 * 15.0;
        double d5 = MenuBackdrop.sideWidth(n2, n3);
        if (d5 < (d2 = d4 * 0.72) * 2.0 + 6.0) {
            return new Logo(0.0, 0.0, d4, 0.0, 0.0);
        }
        double d6 = CinematicParticles.wrap(((double)(n / 2) + MenuBackdrop.deterministicUnit(n, 7) * 0.45) / 9.0 + d * (0.008 + d3 * 0.009));
        double d7 = -d2 + d6 * ((double)n3 + d2 * 2.0);
        double d8 = 0.12 + MenuBackdrop.deterministicUnit(n, 11) * 0.68;
        double d9 = Math.sin(d * 0.13 + (double)n * 1.7) * d5 * 0.035;
        double d10 = Math.clamp(d5 * d8 + d9, d2 + 2.0, d5 - d2 - 2.0);
        if (bl) {
            d10 = (double)n2 - d10;
        }
        double d11 = Math.clamp(d6 * 12.0, 0.0, 1.0) * Math.clamp((1.0 - d6) * 12.0, 0.0, 1.0);
        double d12 = (double)(n % 3 == 0 ? -1 : 1) * (0.1 + MenuBackdrop.deterministicUnit(n, 17) * 0.12);
        return new Logo(d10, d7, d4, MenuBackdrop.deterministicUnit(n, 19) * Math.PI * 2.0 + d * d12, (0.09 + d3 * 0.17) * d11);
    }

    private static double deterministicUnit(int n, int n2) {
        long l = ((long)n + 1L) * 1103515245L + (long)n2 * 12345L;
        l = (l ^ l >>> 16) * 73244475L;
        return (double)(l & 0xFFFFFFL) / 1.6777216E7;
    }

    public record Logo(double x, double y, double size, double rotation, double alpha) {
    }
}

