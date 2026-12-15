/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui.menu;

import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.menu.CinematicLayout;
import com.blacklist.gui.menu.MenuPlayerToy;

public final class MenuPlayerPresentation {
    public static final double WAIT_SECONDS = 0.12;
    public static final double TURN_SECONDS = 0.48;
    private static final double c = 3.8;
    private static final double j = 0.14;
    private static final double F = 0.22;
    private final Session J;
    private long t = -1L;
    private boolean M;
    private boolean B;
    private boolean h;
    private double u;
    private double V;
    private double p;
    private double q;
    private double m;
    private double seconds;
    private MenuPlayerToy Q;
    private Layout a;
    private Stage e = Stage.HIDDEN;
    private float D = -16.0f;
    static final double HEAD_TOP = 2.101;
    static final double HEAD_CLEARANCE = 0.15963829787234074;

    public MenuPlayerPresentation() {
        this(new Session());
    }

    private MenuPlayerPresentation(Session session) {
        this.J = session;
    }

    public static Layout layout(CinematicLayout cinematicLayout) {
        return MenuPlayerPresentation.layout(cinematicLayout, 0.0);
    }

    public static Layout layout(CinematicLayout cinematicLayout, double d) {
        int n;
        int n2 = cinematicLayout.width();
        int n3 = cinematicLayout.height();
        int n4 = cinematicLayout.navigation(0).x() + cinematicLayout.menuWidth() + 18;
        int n5 = Math.max(0, n2 - 16 - n4);
        if (n5 < 64 || n3 < 180) {
            return new Layout(new MainMenuLayout.Box(n2, 0, 0, 0), new MainMenuLayout.Box(n2, 0, 0, 0), 0.0f, 0, false);
        }
        int n6 = Math.min(240, n5);
        int n7 = (int)Math.min(360.0, Math.min((double)n3 * 0.59, (double)n6 * 1.5));
        int n8 = Math.clamp((long)((int)((double)n2 * 0.738 - (double)n6 / 2.0)), n4, n2 - 16 - n6);
        int n9 = Math.min(n3 - 18, (n3 + n7) / 2);
        int n10 = Math.max(58, n9 - n7);
        n7 = n9 - n10;
        float f = 0.94f * (float)n7 / 2.125f;
        if (d > 0.15963829787234074) {
            n = (int)Math.ceil((2.101 + d) * (double)f - (double)n7);
            int n11 = Math.min(n, Math.max(0, n3 - 18 - n9));
            n10 -= Math.min(n - n11, Math.max(0, n10 - 58));
            n7 = (n9 += n11) - n10;
        }
        n = Math.round((float)n9 - 0.101f * f);
        return new Layout(new MainMenuLayout.Box(n8, n10, n6, n7), new MainMenuLayout.Box(n8, n10 - 24, n6, 18), f, n, true);
    }

    public static int pictureTop(Layout layout, double d) {
        MainMenuLayout.Box box = layout.model();
        return Math.clamp((long)(box.y() + box.height() - (int)Math.ceil((2.101 + d) * (double)layout.scale())), 0, box.y());
    }

    public static double offscreenOffset(Layout layout, int n) {
        return (float)n + layout.scale() + 8.0f - layout.centerX();
    }

    public static double walkDuration(double d) {
        return d / 3.8 + 0.18;
    }

    public Frame update(long l, boolean bl, boolean bl2, boolean bl3, boolean bl4, Layout layout, int n, int n2, int n3) {
        Frame frame = this.F(l, bl, bl2, bl3, bl4, layout, n, n2, n3);
        this.e = frame.stage();
        this.a = layout;
        this.h = bl2;
        this.D = frame.pose().bodyYaw();
        return frame;
    }

    private Frame F(long l, boolean bl, boolean bl2, boolean bl3, boolean bl4, Layout layout, int n, int n2, int n3) {
        double d;
        double d2;
        double d3 = this.t < 0L || l < this.t || l - this.t > 500000000L ? 0.0 : (double)(l - this.t) / 1.0E9;
        this.t = l;
        if (!(bl && this.M && bl4)) {
            d3 = 0.0;
        }
        if (bl && bl2 && bl4 && d3 > 0.0) {
            this.seconds += d3;
        }
        boolean bl5 = this.M = bl && bl4;
        if (!bl4 || !layout.visible()) {
            this.Q = null;
        }
        if (!bl4 || !layout.visible()) {
            return new Frame(Stage.HIDDEN, 0.0, 0.0, new Pose(-90.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        }
        if (!bl2) {
            this.Q = null;
        }
        if (!bl2 || !bl3) {
            this.J.N = true;
        }
        if (!this.B && bl) {
            this.B = true;
            this.p = MenuPlayerPresentation.offscreenOffset(layout, n) / (double)layout.scale();
            d3 = 0.0;
        }
        if (bl2) {
            this.V += d3;
            boolean bl6 = n2 >= 0 && n3 >= 0 && com.blacklist.gui.MenuServices.preferences().homeFollowMouse;
            double d4 = bl6 ? Math.clamp((double)((float)n2 - layout.centerX()) / Math.max(80.0, (double)layout.model().height() * 0.8), -1.0, 1.0) : 0.0;
            d2 = bl6 ? Math.clamp(((double)(n3 - layout.model().y()) - (double)layout.model().height() * 0.15) / Math.max(60.0, (double)layout.model().height() * 0.7), -1.0, 1.0) : 0.0;
            d = -Math.expm1(-d3 * 9.0);
            this.q += (d4 - this.q) * d;
            this.m += (d2 - this.m) * d;
        } else {
            this.m = 0.0;
            this.q = 0.0;
            this.V = 0.0;
        }
        float f = (float)(-16.0 - this.q * 4.0);
        float f2 = bl2 && com.blacklist.gui.MenuServices.preferences().homeFollowMouse ? PreviewLook.yaw(this.q * 140, f) : 0.0f;
        float f3 = (float)(this.m * 0.2);
        if (this.J.N && this.Q != null) {
            Frame frame = this.Q.step(d3, layout.scale(), layout.floorY(), n, layout.centerX(), f, f2, f3, (float)(this.V * 20.0));
            if (frame != null) {
                return frame;
            }
            this.Q = null;
        }
        if (this.J.N) {
            return new Frame(Stage.IDLE, 0.0, 1.0, new Pose(f, f2, f3, 0.0f, 0.0f, (float)(this.V * 20.0)));
        }
        if (!this.B) {
            return new Frame(Stage.HIDDEN, 0.0, 0.0, new Pose(-90.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f));
        }
        d2 = 0.12 + MenuPlayerPresentation.walkDuration(this.p) + 0.48;
        this.u = Math.min(this.u + d3, d2);
        d = this.u - 0.12;
        if (d < 0.0) {
            return new Frame(Stage.HIDDEN, 0.0, 0.0, new Pose(-90.0f, 0.0f, 0.0f, 0.0f, 0.0f, (float)(this.V * 20.0)));
        }
        Step step = MenuPlayerPresentation.Q(d, this.p);
        float f4 = (float)(step.distance * 4.0);
        if (d < MenuPlayerPresentation.walkDuration(this.p)) {
            return new Frame(Stage.WALKING, MenuPlayerPresentation.offscreenOffset(layout, n) * (1.0 - step.distance / this.p), 0.0, new Pose(-90.0f, 0.0f, 0.0f, f4, (float)(step.speed / 5.0), (float)(this.V * 20.0)));
        }
        if (this.u >= d2) {
            this.J.N = true;
            return new Frame(Stage.IDLE, 0.0, 1.0, new Pose(f, f2, f3, 0.0f, 0.0f, (float)(this.V * 20.0)));
        }
        double d5 = d - MenuPlayerPresentation.walkDuration(this.p);
        double d6 = MenuPlayerPresentation.K(d5 / 0.48);
        double d7 = MenuPlayerPresentation.K(d5 / 0.33599999999999997);
        float f5 = (float)(-90.0 + (double)(f + 90.0f) * d6);
        float f6 = (float)(Math.clamp(Math.toRadians(f5 - f) + (double)f2, -0.75, 0.75) * d7);
        return new Frame(Stage.TURNING, 0.0, 0.0, new Pose(f5, f6, (float)((double)f3 * d7), f4, 0.0f, (float)(this.V * 20.0)));
    }

    private static Step Q(double d, double d2) {
        double d3 = Math.max(0.0, d2 / 3.8 - 0.18);
        if (d >= MenuPlayerPresentation.walkDuration(d2)) {
            return new Step(d2, 0.0);
        }
        if (d < 0.14) {
            double d4 = Math.max(0.0, d);
            return new Step(3.8 * (d4 / 2.0 - 0.02228169203286535 * Math.sin(Math.PI * d4 / 0.14)), 3.8 * (0.5 - 0.5 * Math.cos(Math.PI * d4 / 0.14)));
        }
        if (d < 0.14 + d3) {
            return new Step(3.8 * (0.07 + d - 0.14), 3.8);
        }
        double d5 = d - 0.14 - d3;
        return new Step(3.8 * (0.07 + d3 + d5 / 2.0 + 0.03501408748021698 * Math.sin(Math.PI * d5 / 0.22)), 3.8 * (0.5 + 0.5 * Math.cos(Math.PI * d5 / 0.22)));
    }

    private static double K(double d) {
        d = Math.clamp(d, 0.0, 1.0);
        return d * d * d * (d * (d * 6.0 - 15.0) + 10.0);
    }

    public double presentationSeconds() {
        return this.seconds;
    }

    public boolean grabbable(double d, double d2) {
        if (!(this.a != null && this.a.visible() && this.h && this.J.N)) {
            return false;
        }
        if (this.Q != null) {
            return this.Q.held() || this.Q.contains(d, d2, this.a.scale());
        }
        if (this.e != Stage.IDLE) {
            return false;
        }
        return MenuPlayerToy.hit((d - (double)this.a.centerX()) / (double)this.a.scale(), (d2 - (double)this.a.floorY()) / (double)this.a.scale() + 1.15, false);
    }

    public boolean grab(double d, double d2) {
        if (!this.grabbable(d, d2) || this.Q != null && this.Q.held()) {
            return false;
        }
        if (this.Q == null) {
            this.Q = new MenuPlayerToy(this.a.centerX(), (double)this.a.floorY() - 1.15 * (double)this.a.scale(), this.D);
        }
        this.Q.grab(d, d2, this.a.scale());
        return true;
    }

    public void pointer(double d, double d2) {
        if (this.Q != null) {
            this.Q.pointer(d, d2);
        }
    }

    public boolean held() {
        return this.Q != null && this.Q.held();
    }

    public boolean release() {
        return this.Q != null && this.Q.release();
    }

    public double[][] hull() {
        return this.Q == null || this.a == null ? null : this.Q.hull(this.a.scale());
    }

    public void dismiss(boolean bl) {
        if (bl) {
            this.J.N = true;
        }
        this.Q = null;
        this.pause();
    }

    public void replay() {
        this.B = false;
        this.J.N = false;
        this.u = 0.0;
        this.Q = null;
        this.pause();
    }

    public void pause() {
        this.t = -1L;
        this.M = false;
    }

    public static final class Session {
        private boolean N;

        public MenuPlayerPresentation menu() {
            return new MenuPlayerPresentation(this);
        }
    }

    public static enum Stage {

        HIDDEN,
        WALKING,
        TURNING,
        IDLE,
        HELD,
        THROWN,
        DOWN,
        RISING,
        STEADYING,
        RUNNING,
        SETTLING;

    }

    public record Layout(MainMenuLayout.Box model, MainMenuLayout.Box name, float scale, int floorY, boolean visible) {
        public float centerX() {
            return (float)this.model.x() + (float)this.model.width() / 2.0f;
        }

        public int renderWidth() {
            return Math.max(this.model.width(), (int)Math.ceil((double)this.scale * 2.3));
        }
    }

    public record Frame(Stage stage, double xOffset, double nameOpacity, Pose pose, Toy toy) {
        public Frame(Stage stage, double d, double d2, Pose pose) {
            this(stage, d, d2, pose, null);
        }
    }

    public record Pose(float bodyYaw, float headYaw, float headPitch, float walkPosition, float walkSpeed, float ageInTicks) {
    }

    private record Step(double distance, double speed) {
    }

    public record Picture(int left, int top, int side, float shiftX, float shiftY) {
        public static Picture of(Toy toy, float f, double d) {
            int n = (int)Math.ceil(2.0 * d * (double)f) + 2;
            int n2 = (int)Math.floor(toy.x() - (double)n / 2.0);
            int n3 = (int)Math.floor(toy.y() - (double)n / 2.0);
            float f2 = -1.251f;
            return new Picture(n2, n3, n, (float)((toy.x() - (double)n2 - (double)n / 2.0) / (double)f), (float)((toy.y() - (double)n3 - (double)n) / (double)f) - f2);
        }
    }

    public record Toy(double x, double y, float roll, double lift, Limbs limbs, float dizzy, float impact, double vx, double vy, float spin) {
    }

    public record Limbs(float rightArmX, float rightArmZ, float leftArmX, float leftArmZ, float rightLegX, float rightLegZ, float leftLegX, float leftLegZ, float headRoll, float weight, boolean crouch) {
    }
}

