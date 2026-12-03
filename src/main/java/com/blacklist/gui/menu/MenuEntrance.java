/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.menu.CinematicLayout;
import java.util.HashSet;
import java.util.Set;
import java.util.function.IntPredicate;

public final class MenuEntrance {
    public static final double DURATION_MS = 1420.0;
    private static final double W = 150.0;
    private static final double S = 610.0;
    private static final double u = 720.0;
    private static final double H = 600.0;
    private static final double n = 0.28;
    public static final int SPARKS = 12;
    private static final double T = 1.4;
    private final Session w;
    private State p;
    private long c = -1L;
    private double R;
    private double K;
    private boolean P;
    private final Set<Integer> L = new HashSet<Integer>();

    private MenuEntrance(Session session, boolean bl) {
        this.w = session;
        this.p = bl ? State.WAITING : State.ACTIVE;
    }

    public State state() {
        return this.p;
    }

    public boolean waiting() {
        return this.p == State.WAITING;
    }

    public boolean active() {
        return this.p == State.ACTIVE;
    }

    public double elapsed() {
        return this.K;
    }

    public void update(long l, boolean bl, boolean bl2) {
        double d = this.c < 0L || l < this.c || l - this.c > 500000000L ? 0.0 : (double)(l - this.c) / 1000000.0;
        this.c = l;
        if (bl && this.P) {
            if (this.waiting()) {
                this.R += d;
            } else if (this.p == State.REVEAL) {
                this.K += d;
            } else if (this.p == State.RETURN) {
                this.K -= d * 1.4;
            }
        }
        this.P = bl;
        if (this.p == State.REVEAL && (!bl2 || this.K >= 1420.0)) {
            this.finish();
        }
        if (this.p == State.RETURN && (!bl2 || this.K <= 0.0)) {
            this.finish();
        }
    }

    public boolean enter(boolean bl) {
        if (!this.P || !this.waiting()) {
            return false;
        }
        this.w.e = true;
        this.p = bl ? State.REVEAL : State.ACTIVE;
        this.K = 0.0;
        return true;
    }

    public boolean replay(boolean bl) {
        if (!this.P || !this.active()) {
            return false;
        }
        this.p = bl ? State.RETURN : State.WAITING;
        this.K = bl ? 1420.0 : 0.0;
        return true;
    }

    public void finish() {
        if (this.p == State.RETURN) {
            this.p = State.WAITING;
            this.K = 0.0;
        } else if (!this.waiting()) {
            this.p = State.ACTIVE;
            this.K = 1420.0;
        }
    }

    public void bypass() {
        this.w.e = true;
        this.p = State.ACTIVE;
        this.K = 1420.0;
    }

    public boolean latch(int n) {
        return this.L.add(n);
    }

    public boolean held(int n) {
        return this.L.contains(n);
    }

    public boolean release(int n) {
        return this.L.remove(n);
    }

    public void reconcileKeys(IntPredicate intPredicate) {
        this.L.removeIf(n -> !intPredicate.test((int)n));
    }

    public static MainMenuLayout.Box prompt(int n, int n2) {
        int n3 = Math.min(188, n - 32);
        return new MainMenuLayout.Box((n - n3) / 2, (int)((double)n2 * 0.48) + MenuEntrance.k(n2) / 2 + 42, n3, 28);
    }

    private static int k(int n) {
        return (int)Math.clamp((double)n * 0.16, 30.0, 86.0);
    }

    public Mark mark(CinematicLayout cinematicLayout, boolean bl) {
        double d;
        MainMenuLayout.Box box = cinematicLayout.logo();
        double d2 = (double)cinematicLayout.width() / 2.0;
        double d3 = (double)cinematicLayout.height() * 0.48;
        double d4 = (double)box.x() + (double)box.width() / 2.0;
        double d5 = (double)box.y() + (double)box.height() / 2.0;
        double d6 = MenuEntrance.k(cinematicLayout.height());
        if (this.active()) {
            return new Mark(d4, d5, box.width(), 1.0, 0.0);
        }
        double d7 = d = bl ? Math.sin(this.R / 1800.0) * 0.025 : 0.0;
        if (this.waiting()) {
            return new Mark(d2, d3, d6, 1.0, d);
        }
        double d8 = Math.pow(Math.sin(Math.PI * MenuEntrance.unit(this.K / 150.0)), 2.0);
        if (this.K < 150.0) {
            return new Mark(d2, d3 + 5.0 * d8, d6 * (1.0 + 0.06 * d8), 1.0 - 0.15 * d8, d - 0.055 * d8);
        }
        double d9 = MenuEntrance.unit((this.K - 150.0) / 610.0);
        double d10 = MenuEntrance.y(d9);
        double d11 = Math.sin(Math.PI * d10);
        double d12 = Math.sin(Math.PI * 2 * d9) * Math.pow(1.0 - d9, 2.0);
        return new Mark(d2 + (d4 - d2) * d10 + Math.min(42.0, (double)cinematicLayout.width() * 0.06) * d11, d3 + (d5 - d3) * d10 - 24.0 * d11, d6 + ((double)box.width() - d6) * d10, 1.0 + 0.13 * d12, d * (1.0 - d10) - 0.28 * d11 + 0.1 * d12);
    }

    public Wordmark wordmark(CinematicLayout cinematicLayout, boolean bl) {
        MainMenuLayout.Box box = cinematicLayout.logo();
        MainMenuLayout.Box box2 = cinematicLayout.title();
        Mark mark = this.mark(cinematicLayout, bl);
        double d = mark.x() + mark.size() * 0.28;
        if (this.active()) {
            return new Wordmark(box2.x(), 0.0, d, 1.0);
        }
        double d2 = this.waiting() ? 0.0 : MenuEntrance.unit((this.K - 720.0) / 600.0);
        double d3 = 1.0 - Math.pow(1.0 - d2, 3.0);
        double d4 = (double)box.width() * 0.28 - (double)box2.width() - 2.0;
        double d5 = (double)box2.x() - ((double)box.x() + (double)box.width() / 2.0);
        double d6 = mark.y() - ((double)box.y() + (double)box.height() / 2.0);
        return new Wordmark(mark.x() + d4 + (d5 - d4) * d3, d6, d, MenuEntrance.J(d2 / 0.25));
    }

    public Pose welcomeTitle(boolean bl) {
        double d = this.waiting() ? 1.0 : 1.0 - MenuEntrance.J(this.K / 150.0);
        return new Pose(0.0, 0.0, 1.0, 1.0, 0.0, d);
    }

    public Pose prompt(boolean bl) {
        double d = this.waiting() ? (bl ? 0.78 + 0.12 * Math.sin(this.R / 900.0) : 1.0) : 1.0 - MenuEntrance.J(this.K / 110.0);
        return new Pose(0.0, 0.0, 1.0, 1.0, 0.0, d);
    }

    public Pose row(int n) {
        boolean bl = n == 5;
        boolean bl2 = n < 3;
        return this.Z(bl ? (double)(700 + n * 70 + 50) : (double)(700 + n * 70), 440.0, bl2 ? 27.0 : 16.0, bl ? -10.0 : (double)(n % 2 == 0 ? -7 : 7), bl2 ? 0.78 : 0.9);
    }

    private Pose Z(double d, double d2, double d3, double d4, double d5) {
        if (this.active()) {
            return Pose.REST;
        }
        double d6 = this.waiting() ? 0.0 : MenuEntrance.unit((this.K - d) / d2);
        double d7 = MenuEntrance.J(d6 / 0.42);
        double d8 = MenuEntrance.d(d6);
        double d9 = Math.sin(Math.PI * d6) * (1.0 - d6);
        return new Pose(d4 * d9, d3 * (1.0 - d8), d5 + (1.0 - d5) * d8, d5 + (1.0 - d5) * d8, 0.022 * d4 / 10.0 * d9, d7);
    }

    public double backdrop() {
        return this.active() ? 1.0 : (this.waiting() ? 0.12 : 0.12 + 0.88 * MenuEntrance.y((this.K - 110.0) / 820.0));
    }

    public Spark spark(int n, CinematicLayout cinematicLayout) {
        double d = this.waiting() || this.active() ? 0.0 : MenuEntrance.unit((this.K - 180.0 - (double)(n % 3 * 20)) / 660.0);
        double d2 = n % 2 == 0 ? -1.0 : 1.0;
        double d3 = -0.9 + (double)n / 2.0 * 0.29;
        double d4 = Math.min((double)cinematicLayout.width() * 0.43, 270.0) * (1.0 - Math.pow(1.0 - d, 3.0));
        double d5 = (double)cinematicLayout.width() / 2.0 + d2 * (20.0 + d4 * Math.cos(d3));
        double d6 = (double)cinematicLayout.height() * 0.48 + d4 * 0.35 * Math.sin(d3) - 44.0 * Math.sin(Math.PI * d) + 35.0 * d * d;
        return new Spark(d5, d6, (double)(3 + n % 3 * 2) * (1.0 - 0.6 * d), d2 * d * 2.3, 0.32 * MenuEntrance.J(d / 0.15) * (1.0 - MenuEntrance.J((d - 0.35) / 0.65)));
    }

    public static double unit(double d) {
        return Math.clamp(d, 0.0, 1.0);
    }

    private static double J(double d) {
        d = MenuEntrance.unit(d);
        return d * d * (3.0 - 2.0 * d);
    }

    private static double y(double d) {
        d = MenuEntrance.unit(d);
        return d * d * d * (d * (d * 6.0 - 15.0) + 10.0);
    }

    private static double d(double d) {
        d = MenuEntrance.unit(d);
        double d2 = d - 1.0;
        return 1.0 + 2.4 * d2 * d2 * d2 + 1.4 * d2 * d2;
    }

    public static final class Session {
        private boolean e;

        public MenuEntrance menu() {
            return new MenuEntrance(this, !this.e);
        }
    }

    public static enum State {

        WAITING,
        REVEAL,
        RETURN,
        ACTIVE;

    }

    public record Mark(double x, double y, double size, double stretch, double rotation) {
    }

    public record Wordmark(double x, double lift, double clip, double alpha) {
    }

    public record Pose(double x, double y, double scaleX, double scaleY, double rotation, double alpha) {
        public static final Pose REST = new Pose(0.0, 0.0, 1.0, 1.0, 0.0, 1.0);
    }

    public record Spark(double x, double y, double size, double rotation, double alpha) {
    }
}

