/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.world;

import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.GcdFilter;
import com.blacklist.module.modules.combat.aura.HumanMotion;
import java.util.SplittableRandom;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;

public final class TunnelMotion {
    static final double GROUND_KEEP = 0.546;
    static final double START_DISTANCE = 0.4;
    static final double LOOKAHEAD = 1.5;
    private static final float t = 6.0f;
    private static final int b = Integer.MIN_VALUE;
    static final double UNDERSHOOT_SHARE = 0.85;
    static final float UNDERSHOOT_MAX = 6.0f;
    static final float OVERSHOOT_MAX = 1.2f;
    static final float DRIFT_RADIUS = 1.4f;
    static final float DRIFT_SPEED = 0.35f;
    static final float PRECISE_DRIFT = 0.3f;
    private final Pace w;
    private final HumanMotion f = new HumanMotion(HumanMotion.LEGIT);
    private final GcdFilter B = new GcdFilter();
    private final SplittableRandom D = new SplittableRandom();
    private float c;
    private float e;
    private float U;
    private boolean O;
    private boolean r;
    private float h;
    private float m = 1.0f;
    private float N;
    private float P;
    private float p;
    private float E;
    private float X = Float.NaN;
    private float o = Float.NaN;
    private float y;
    private float a;
    private float g;
    private float J;
    private int j;
    private int K;
    private boolean Z;
    private boolean i;
    private float v;
    private float T;
    static final float ANCHOR_MAX = 4.0f;
    private int A = -1;
    private int G = Integer.MIN_VALUE;

    public TunnelMotion() {
        this(Pace.STEADY);
    }

    public TunnelMotion(Pace pace) {
        this.w = pace;
        this.reset();
    }

    public void reset() {
        this.e = 0.0f;
        this.c = 0.0f;
        this.r = false;
        this.O = false;
        this.A = -1;
        this.G = Integer.MIN_VALUE;
        this.U = this.f();
        this.f.reset();
        this.B.reset();
        this.h = 0.0f;
        this.m = 1.0f;
        this.E = 0.0f;
        this.p = 0.0f;
        this.P = 0.0f;
        this.N = 0.0f;
        this.o = Float.NaN;
        this.X = Float.NaN;
        this.J = 0.0f;
        this.g = 0.0f;
        this.a = 0.0f;
        this.y = 0.0f;
        this.K = 0;
        this.j = 0;
        this.Z = false;
        this.T = 0.0f;
        this.v = 0.0f;
    }

    public float[] turn(float f, float f2, float f3, float f4, boolean bl) {
        return this.turn(f, f2, f3, f4, bl, false);
    }

    public float[] turn(float f, float f2, float f3, float f4, boolean bl, boolean bl2) {
        this.i = bl2;
        if (this.w.glide()) {
            return this.E(f, f2, f3, f4, bl);
        }
        float f5 = MathHelper.wrapDegrees((float)(f3 - f));
        float f6 = MathHelper.clamp((float)f4, (float)-90.0f, (float)90.0f) - f2;
        float f7 = (float)Math.hypot(f5, f6);
        if (bl && (f7 <= this.U || this.O && f7 <= 3.5f)) {
            if (!this.O) {
                this.U = this.f();
            }
            this.O = true;
            this.e = 0.0f;
            this.c = 0.0f;
            return new float[]{f, f2};
        }
        this.O = false;
        boolean bl3 = f7 < 6.0f;
        this.f.updateWrist();
        float f8 = this.f.subMovement(f7, bl3);
        this.c = TunnelMotion.F(f5, this.c, 12.0f * this.f.gain(HumanMotion.Axis.YAW, bl3) * f8, 3.0f, 0.32f, this.f.noise(HumanMotion.Axis.YAW) * 0.08f);
        this.e = TunnelMotion.F(f6, this.e, 9.0f * this.f.gain(HumanMotion.Axis.PITCH, bl3) * f8, 2.25f, 0.32f, this.f.noise(HumanMotion.Axis.PITCH) * 0.06f);
        this.e = TunnelMotion.A(this.e + this.f.wristPitch(this.c), f6);
        AuraRotation auraRotation = this.B.apply(new AuraRotation(f, f2), new AuraRotation(f + this.c, f2 + this.e));
        return new float[]{auraRotation.yaw, auraRotation.pitch};
    }

    private float[] E(float f, float f2, float f3, float f4, boolean bl) {
        float f5;
        float f6;
        f4 = MathHelper.clamp((float)f4, (float)-90.0f, (float)90.0f);
        if (Float.isNaN(this.X) || Math.hypot(MathHelper.wrapDegrees((float)(f3 - this.X)), f4 - this.o) > 3.0) {
            this.g(f, f2, f3, f4);
        }
        this.X = f3;
        this.o = f4;
        this.f.updateWrist();
        float var8_6;
        if (bl) {
            if (!this.Z) {
                this.Z = true;
                var8_6 = this.i ? 0.0f : 4.0f;
                this.v = MathHelper.clamp((float)MathHelper.wrapDegrees((float)(f - f3)), (float)(-var8_6), (float)var8_6);
                this.T = MathHelper.clamp((float)(f2 - f4), (float)(-var8_6), (float)var8_6);
            }
            f3 += this.v;
            f4 = MathHelper.clamp((float)(f4 + this.T), (float)-90.0f, (float)90.0f);
            if (--this.j <= 0) {
                double d = this.D.nextDouble() * Math.PI * 2.0;
                double d2 = Math.sqrt(this.D.nextDouble()) * (double)1.4f * (double)(this.i ? 0.3f : 1.0f);
                this.g = (float)(Math.cos(d) * d2);
                this.J = (float)(Math.sin(d) * d2 * 0.7);
                this.j = 12 + this.D.nextInt(20);
            }
            this.y += (this.g - this.y) * 0.12f;
            this.a += (this.J - this.a) * 0.12f;
            var8_6 = MathHelper.wrapDegrees((float)(f3 + this.y - f));
            float f7 = MathHelper.clamp((float)(f4 + this.a), (float)-90.0f, (float)90.0f) - f2;
            float f8 = (float)Math.hypot(var8_6, f7);
            this.h *= 0.45f;
            float f9 = Math.max(this.h, Math.min(0.35f, f8 * 0.15f));
            float f10 = Math.min(f9, f8);
            f6 = f8 < 1.0E-4f ? 0.0f : var8_6 / f8 * f10;
            f5 = f8 < 1.0E-4f ? 0.0f : f7 / f8 * f10;
        } else {
            float f11;
            this.Z = false;
            if (this.K > 0) {
                --this.K;
                return new float[]{f, f2};
            }
            var8_6 = MathHelper.wrapDegrees((float)(f3 + this.P - f));
            float f12 = (float)Math.hypot(var8_6, f11 = MathHelper.clamp((float)(f4 + this.p), (float)-90.0f, (float)90.0f) - f2);
            if (f12 < 1.5f && (this.P != 0.0f || this.p != 0.0f)) {
                this.p = 0.0f;
                this.P = 0.0f;
                var8_6 = MathHelper.wrapDegrees((float)(f3 - f));
                f11 = f4 - f2;
                f12 = (float)Math.hypot(var8_6, f11);
                if (this.w == Pace.QUICK && f12 > 1.5f && !this.i) {
                    this.h *= 0.35f;
                    this.K = this.D.nextInt(2);
                    this.E = f12;
                }
            }
            if (f12 < 1.0E-4f) {
                return new float[]{f, f2};
            }
            float f13 = this.w.speed() * this.m * (0.9f + 0.1f * this.f.gain(HumanMotion.Axis.YAW, f12 < 6.0f));
            float f14 = (float)Math.sqrt(2.0f * this.w.braking() * f12) - this.w.braking() * 0.5f;
            float f15 = Math.max(0.3f, Math.min(f13, Math.min(f14, f12 * this.w.share())));
            this.h = Math.min(f12, this.h + MathHelper.clamp((float)(f15 - this.h), (float)(-this.w.braking() * 1.5f), (float)this.w.acceleration()));
            float f16 = this.E > 0.0f ? MathHelper.clamp((float)(1.0f - f12 / this.E), (float)0.0f, (float)1.0f) : 1.0f;
            float f17 = this.N * MathHelper.sin((double)((float)Math.PI * f16));
            float f18 = var8_6 / f12;
            float f19 = f11 / f12;
            float f20 = f18 - f19 * f17;
            float f21 = f19 + f18 * f17;
            float f22 = (float)Math.hypot(f20, f21);
            f6 = f20 / f22 * this.h + this.f.noise(HumanMotion.Axis.YAW) * 0.04f * this.h;
            f5 = f21 / f22 * this.h + this.f.noise(HumanMotion.Axis.PITCH) * 0.03f * this.h + this.f.wristPitch(f20 / f22 * this.h) * 0.5f;
            f6 = TunnelMotion.A(f6, var8_6);
            f5 = TunnelMotion.A(f5, f11);
        }
        AuraRotation auraRotation = this.B.apply(new AuraRotation(f, f2), new AuraRotation(f + f6, f2 + f5));
        return new float[]{auraRotation.yaw, auraRotation.pitch};
    }

    private void g(float f, float f2, float f3, float f4) {
        float f5 = MathHelper.wrapDegrees((float)(f3 - f));
        float f6 = f4 - f2;
        this.E = (float)Math.hypot(f5, f6);
        boolean bl = f6 > 0.0f && f6 > Math.abs(f5) * 0.5f;
        this.m = (0.88f + (float)this.D.nextDouble() * 0.24f) * (bl ? 0.92f : 1.0f);
        this.N = (float)(this.D.nextDouble() * 2.0 - 1.0) * 0.16f;
        if (this.w == Pace.QUICK && this.E > 2.0f && !this.i) {
            double d = this.D.nextDouble() < 0.85 ? -(0.02 + this.D.nextDouble() * 0.1) * (bl ? 1.3 : 1.0) : this.D.nextDouble() * 0.03;
            d = MathHelper.clamp((double)(d * (double)this.E), (double)-6.0, (double)1.2f);
            double d2 = (this.D.nextDouble() * 2.0 - 1.0) * Math.abs(d) / 2.25;
            float f7 = f5 / this.E;
            float f8 = f6 / this.E;
            this.P = (float)((double)f7 * d - (double)f8 * d2);
            this.p = (float)((double)f8 * d + (double)f7 * d2);
        } else {
            float f9 = Math.min(1.2f, this.E * 0.03f);
            this.P = (float)(this.D.nextDouble() * 2.0 - 1.0) * f9;
            this.p = (float)(this.D.nextDouble() * 2.0 - 1.0) * f9 * 0.7f;
        }
        this.a = 0.0f;
        this.y = 0.0f;
        this.j = 0;
        this.Z = false;
        this.K = this.E > 8.0f ? this.D.nextInt(3) : 0;
    }

    private static float F(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = MathHelper.clamp((float)(f * f5 * (1.0f + f6)), (float)(-f3), (float)f3);
        return TunnelMotion.A(f2 + MathHelper.clamp((float)(f7 - f2), (float)(-f4), (float)f4), f);
    }

    private static float A(float f, float f2) {
        return Math.signum(f) != Math.signum(f2) ? 0.0f : Math.copySign(Math.min(Math.abs(f), Math.abs(f2)), f2);
    }

    private float f() {
        return 0.8f + (float)this.D.nextDouble() * 1.2f;
    }

    public boolean walk(double d, double d2, boolean bl) {
        if (!bl || d <= 0.0) {
            this.r = false;
            this.A = -1;
            return false;
        }
        if (this.r) {
            if (d <= TunnelMotion.coastDistance(d2) + 0.04) {
                this.r = false;
            }
        } else if (d > 0.4) {
            if (this.A < 0) {
                this.A = this.D.nextInt(1, 5);
            } else if (--this.A <= 0) {
                this.r = true;
                this.A = -1;
            }
        } else {
            this.A = -1;
        }
        return this.r;
    }

    public boolean walking() {
        return this.r;
    }

    public static double coastDistance(double d) {
        return Math.max(0.0, d) * 0.546 / 0.45399999999999996;
    }

    public PlayerInput keys(float f, Vec3d vec3d) {
        double d = Math.toDegrees(Math.atan2(vec3d.z, vec3d.x)) - 90.0;
        double d2 = MathHelper.wrapDegrees((double)(d - (double)f));
        int n = (int)Math.round(d2 / 45.0);
        if (n == -4) {
            n = 4;
        }
        if (this.G != Integer.MIN_VALUE && Math.abs(MathHelper.wrapDegrees((double)(d2 - (double)this.G * 45.0))) < 28.5) {
            n = this.G;
        }
        this.G = n;
        float[] fArray = Aura.correctedKeys((double)f + (double)n * 45.0, f);
        return new PlayerInput(fArray[0] > 0.0f, fArray[0] < 0.0f, fArray[1] > 0.0f, fArray[1] < 0.0f, false, false, false);
    }

    public static Vec2f vector(PlayerInput playerInput) {
        float f;
        float f2 = playerInput.comp_3159() == playerInput.comp_3160() ? 0.0f : (f = playerInput.comp_3159() ? 1.0f : -1.0f);
        float f3 = playerInput.comp_3161() == playerInput.comp_3162() ? 0.0f : (playerInput.comp_3161() ? 1.0f : -1.0f);
        return new Vec2f(f3, f).normalize();
    }

    public static double forwardDistance(Vec3d vec3d, Vec3d vec3d2, Direction direction) {
        return (vec3d2.x - vec3d.x) * (double)direction.getOffsetX() + (vec3d2.z - vec3d.z) * (double)direction.getOffsetZ();
    }

    public static double lateralError(Vec3d vec3d, Vec3d vec3d2, Direction direction) {
        Direction direction2 = direction.rotateYClockwise();
        return (vec3d2.x - vec3d.x) * (double)direction2.getOffsetX() + (vec3d2.z - vec3d.z) * (double)direction2.getOffsetZ();
    }

    public static Vec3d pursuit(Vec3d vec3d, Vec3d vec3d2, Direction direction) {
        Direction direction2 = direction.rotateYClockwise();
        double d = TunnelMotion.lateralError(vec3d, vec3d2, direction);
        return new Vec3d((double)direction.getOffsetX() * 1.5 + (double)direction2.getOffsetX() * d, 0.0, (double)direction.getOffsetZ() * 1.5 + (double)direction2.getOffsetZ() * d);
    }

    public record Pace(float speed, float acceleration, float braking, float share, boolean glide) {
        public static final Pace STEADY = new Pace(12.0f, 3.0f, 3.0f, 0.32f, false);
        public static final Pace QUICK = new Pace(18.0f, 4.5f, 4.0f, 0.45f, true);
    }
}

