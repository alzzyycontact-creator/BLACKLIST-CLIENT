/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.control;

import com.blacklist.control.CameraReturn;
import com.blacklist.control.CrystalAim;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.GcdFilter;
import com.blacklist.module.modules.combat.aura.HumanMotion;
import com.blacklist.module.modules.combat.aura.RotationMath;
import java.util.Locale;
import java.util.SplittableRandom;
import net.minecraft.util.math.MathHelper;

public final class SilentAim
implements CameraReturn {
    public static final double INSTANT = 180.0;
    public static final float ACCELERATION = 0.55f;
    public static final float SETTLE = 0.8f;
    public static final float FINISH = 1.0f;
    public static final float OVERSHOOT_FROM = 30.0f;
    public static final float DRIFT = 0.5f;
    private static final double d = 0.3;
    private static final float y = 6.0f;
    private static final int a = 16;
    private final SplittableRandom J;
    private final HumanMotion W;
    private final GcdFilter n = new GcdFilter();
    private float e;
    private float k;
    private float I;
    private boolean M;
    private final StringBuilder S = new StringBuilder();
    private int i;
    private float f;
    private float z;

    public SilentAim() {
        this(new SplittableRandom());
    }

    public SilentAim(SplittableRandom splittableRandom) {
        this.J = splittableRandom;
        this.W = new HumanMotion(HumanMotion.LEGIT, splittableRandom.split());
    }

    public float[] step(float f, float f2, float f3, float f4, double d, boolean bl) {
        return this.step(f, f2, f3, f4, d, bl, RotationMath.gcd());
    }

    @Override
    public float[] step(float f, float f2, float f3, float f4, double d, boolean bl, float f5) {
        float f6 = MathHelper.clamp((float)f4, (float)-90.0f, (float)90.0f);
        float[] fArray = bl ? this.l(f, f2, f3, f6, (float)Math.clamp(d, 1.0, 180.0), f5) : SilentAim.linear(f, f2, f3, f6, d);
        this.S(f, f2, fArray);
        return fArray;
    }

    public static float[] linear(float f, float f2, float f3, float f4, double d) {
        float f5 = MathHelper.clamp((float)f4, (float)-90.0f, (float)90.0f);
        if (d >= 180.0) {
            return new float[]{f + MathHelper.wrapDegrees((float)(f3 - f)), f5};
        }
        return CrystalAim.step(f, f2, f3, f5, d);
    }

    private float[] l(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7;
        float f8;
        float f9;
        float f10;
        float f11;
        float f12;
        float f13 = MathHelper.wrapDegrees((float)(f3 - f));
        float f14 = (float)Math.hypot(f13, f12 = f4 - f2);
        if (f14 < 1.0E-4f) {
            this.e = 0.0f;
            this.M = false;
            return new float[]{f, f2};
        }
        if (this.e == 0.0f && !this.M && f14 > 30.0f && this.J.nextDouble() < 0.3) {
            f11 = (float)(0.02 + this.J.nextDouble() * 0.04);
            this.k = f13 * f11;
            this.I = f12 * f11;
            this.M = true;
        }
        if (this.M) {
            f11 = f13 + this.k;
            f10 = MathHelper.clamp((float)(f4 + this.I), (float)-90.0f, (float)90.0f) - f2;
            f9 = (float)Math.hypot(f11, f10);
            if (f9 <= 1.5f) {
                this.M = false;
            } else {
                f13 = f11;
                f12 = f10;
                f14 = f9;
            }
        }
        boolean bl = f14 < 6.0f;
        this.W.updateWrist();
        f10 = this.W.subMovement(f14, bl);
        f9 = this.W.gain(HumanMotion.Axis.YAW, bl) + this.W.noise(HumanMotion.Axis.YAW) * 0.05f;
        float f15 = this.W.gain(HumanMotion.Axis.PITCH, bl) + this.W.noise(HumanMotion.Axis.PITCH) * 0.05f;
        if (f14 <= 1.0f) {
            f8 = f13;
            f7 = f12;
        } else {
            float f16;
            float f17 = Math.min(f5, this.e + f5 * 0.55f);
            f17 = Math.min(f17, Math.max(1.0f, f14 * 0.8f)) * f10;
            f8 = f13 / f14 * f17 * f9;
            f7 = f12 / f14 * f17 * f15;
            if (!bl) {
                f7 += this.W.wristPitch(f8);
            }
            if ((f16 = (float)Math.hypot(f8 = SilentAim.j(f8, f13), f7 = SilentAim.j(f7, f12))) > f5) {
                f8 *= f5 / f16;
                f7 *= f5 / f16;
            }
        }
        AuraRotation auraRotation = this.n.apply(new AuraRotation(f, f2), new AuraRotation(f + f8, MathHelper.clamp((float)(f2 + f7), (float)-90.0f, (float)90.0f)), f6);
        this.e = (float)Math.hypot(auraRotation.yaw - f, auraRotation.pitch - f2);
        return new float[]{auraRotation.yaw, auraRotation.pitch};
    }

    private static float j(float f, float f2) {
        return f2 >= 0.0f ? MathHelper.clamp((float)f, (float)-0.5f, (float)f2) : MathHelper.clamp((float)f, (float)f2, (float)0.5f);
    }

    public static boolean settled(float f, float f2, float f3, float f4, float f5) {
        return CameraReturn.settled(f, f2, f3, f4, f5);
    }

    public static float tolerance(boolean bl, float f, float f2) {
        return bl ? Math.max(f, f2 * 0.6f) : f;
    }

    public void reset() {
        this.W.reset();
        this.n.reset();
        this.I = 0.0f;
        this.k = 0.0f;
        this.e = 0.0f;
        this.M = false;
    }

    @Override
    public void mark() {
        this.S.setLength(0);
        this.i = 0;
        this.z = 0.0f;
        this.f = 0.0f;
    }

    public int steps() {
        return this.i;
    }

    @Override
    public String summary() {
        return String.format(Locale.ROOT, "%d ticks, %.1f degrees, fastest %.1f/tick: %s", this.i, Float.valueOf(this.f), Float.valueOf(this.z), this.S.length() == 0 ? "no turn" : this.S);
    }

    private void S(float f, float f2, float[] fArray) {
        float f3 = (float)Math.hypot(MathHelper.wrapDegrees((float)(fArray[0] - f)), fArray[1] - f2);
        if (f3 <= 0.0f) {
            return;
        }
        ++this.i;
        this.f += f3;
        this.z = Math.max(this.z, f3);
        if (this.i <= 16) {
            if (this.S.length() > 0) {
                this.S.append(" > ");
            }
            this.S.append(String.format(Locale.ROOT, "%.1f/%.1f", Float.valueOf(MathHelper.wrapDegrees((float)fArray[0])), Float.valueOf(fArray[1])));
        } else if (this.i == 17) {
            this.S.append(" > ...");
        }
    }
}

