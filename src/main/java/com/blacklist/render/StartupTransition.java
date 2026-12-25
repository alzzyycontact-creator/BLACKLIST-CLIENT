/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

public final class StartupTransition {
    public static final StartupTransition INSTANCE = new StartupTransition();
    public static final int SPIN_MS = 900;
    public static final int TYPE_START_MS = 1350;
    public static final int CHARACTER_MS = 75;
    public static final int HOLD_UNTIL_MS = TYPE_START_MS + "Blacklist Client".length() * 75 + 425;
    public static final int BRAND_FADE_MS = 400;
    public static final int MENU_FADE_MS = 500;
    public final Clock clock = new Clock();
    private long P = -1L;
    private long y = -1L;

    public void begin(long l) {
        if (this.P < 0L) {
            this.P = l;
        }
    }

    public void resourcesReady(long l) {
        if (this.y < 0L) {
            this.y = l;
        }
    }

    public boolean revealing() {
        return this.y >= 0L;
    }

    public double elapsed(long l) {
        return this.P < 0L ? 0.0 : (double)Math.max(0L, l - this.P) / 1000000.0;
    }

    public double revealElapsed(long l) {
        return this.P < 0L || this.y < 0L ? 0.0 : (double)Math.max(0L, l - Math.max(this.y, this.P + (long)HOLD_UNTIL_MS * 1000000L)) / 1000000.0;
    }

    public double logoAlpha(long l, boolean bl) {
        return bl ? StartupTransition.smooth(this.elapsed(l) / 450.0) : 1.0;
    }

    /** Approach, touch, spring apart, then settle. Non-negative offsets keep
     * the two disjoint logo masks from crossing through one another. */
    public double letterOffset(long l, boolean motion) {
        if (!motion) return 0;
        double ms = elapsed(l);
        if (ms < 260) return 1 - B(ms / 260);
        if (ms < 420) return .10 * smooth((ms - 260) / 160);
        if (ms < 680) return .10 * (1 - smooth((ms - 420) / 260));
        return 0;
    }

    /** A brief shine sweeps the assembled mark before the title appears. */
    public double shineProgress(long l, boolean motion) {
        if (!motion) return -1.0;
        double progress = (elapsed(l) - 650.0) / 450.0;
        return progress < 0.0 || progress > 1.0 ? -1.0 : progress;
    }

    public double logoScale(long l, boolean bl) {
        return bl ? 0.82 + 0.18 * StartupTransition.B(this.elapsed(l) / 900.0) : 1.0;
    }

    public double rotation(long l, boolean bl) {
        return 0.0; // The owner's split-letter intro never rotates the mark.
    }

    public int characters(long l, boolean bl) {
        return bl ? Math.clamp((long)((int)((this.elapsed(l) - TYPE_START_MS) / 75.0)), 0, "Blacklist Client".length()) : "Blacklist Client".length();
    }

    public double brandAlpha(long l, boolean bl) {
        return this.y < 0L ? 1.0 : (bl ? 1.0 - StartupTransition.smooth(this.revealElapsed(l) / 400.0) : 0.0);
    }

    public double world(long l, boolean bl) {
        if (this.y < 0L) {
            return 0.0;
        }
        return bl ? StartupTransition.smooth((this.revealElapsed(l) - 400.0) / 500.0) : 1.0;
    }

    public boolean finished(long l, boolean bl) {
        return this.world(l, bl) >= 1.0;
    }

    public State state(long l, boolean bl) {
        if (this.P < 0L) {
            return State.STARTUP;
        }
        if (this.y < 0L || bl && this.elapsed(l) < (double)HOLD_UNTIL_MS) {
            return State.LOADING;
        }
        if (this.brandAlpha(l, bl) > 0.0) {
            return State.BRAND_FADE;
        }
        return this.finished(l, bl) ? State.MENU_ACTIVE : State.BACKGROUND_REVEAL;
    }

    public static double smooth(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return d * d * (3.0 - 2.0 * d);
    }

    private static double B(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return 1.0 - Math.pow(1.0 - d, 3.0);
    }

    public static final class Clock {
        public static final long MAX_STEP_NS = 50000000L;
        private long p = -1L;
        private long o;
        private long Y;
        private long F = -1L;

        public long frame(long l) {
            if (this.p >= 0L) {
                long l2 = (l = Math.max(l, this.p)) - this.p;
                if (l2 > 50000000L) {
                    this.o += l2 - 50000000L;
                }
                if (l2 > this.Y) {
                    this.Y = l2;
                    this.F = l - this.o;
                }
            }
            this.p = l;
            return l - this.o;
        }

        public long at(long l) {
            return this.p < 0L ? l : Math.clamp(l, this.p, this.p + 50000000L) - this.o;
        }

        public long heldMs() {
            return this.o / 1000000L;
        }

        public long longestFrameMs() {
            return this.Y / 1000000L;
        }

        public long longestAt() {
            return this.F;
        }
    }

    public static enum State {

        STARTUP,
        LOADING,
        BRAND_FADE,
        BACKGROUND_REVEAL,
        MENU_ACTIVE;

    }
}

