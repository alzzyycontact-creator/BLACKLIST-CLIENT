/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.MathHelper
 */
package com.blacklist.module.modules.combat.aura;

import java.util.SplittableRandom;
import net.minecraft.util.math.MathHelper;

public final class HumanMotion {
    public static final Profile LEGIT = new Profile(5, 0.68f, 1.1f, 2, 5, 0.09f, 0.56f, 0.04f, 18.0f, 0.34, 0.78f, 0.12f, 0.48f, 0.19f, 0.23f, 0.1, 0.07f, 0.042f, 0.32f, 0.062f);
    public static final Profile ERRATIC = new Profile(9, 0.74f, 1.14f, 1, 4, 0.125f, 0.66f, 0.048f, 24.0f, 0.28, 0.72f, 0.15f, 0.54f, 0.24f, 0.27f, 0.28, 0.055f, 0.055f, 0.35f, 0.078f);
    private final SplittableRandom j;
    private final Profile t;
    private final Channel u;
    private final Channel C;
    private float e;
    private boolean G;
    private float f;
    private float y;

    public HumanMotion(Profile profile) {
        this(profile, new SplittableRandom());
    }

    public HumanMotion(Profile profile, SplittableRandom splittableRandom) {
        this.j = splittableRandom;
        this.t = profile;
        this.u = new Channel(profile.noiseSources());
        this.C = new Channel(profile.noiseSources());
        this.reset();
    }

    public void reset() {
        this.x(this.u, 1.0f);
        this.x(this.C, 0.86f);
        this.e = this.B(-this.t.wristLimit(), this.t.wristLimit());
        this.G = false;
        this.f = 0.0f;
        this.y = 1.0f;
    }

    public float noise(Axis axis) {
        Channel channel = this.t(axis);
        this.I(channel);
        if (this.j.nextDouble() < this.t.additionalNoiseRefreshChance()) {
            this.I(channel);
        }
        float f = 0.0f;
        for (float f2 : channel.noise) {
            f += f2;
        }
        return MathHelper.clamp((float)(f / (float)channel.noise.length), (float)-1.0f, (float)1.0f);
    }

    public float gain(Axis axis, boolean bl) {
        float f;
        Channel channel = this.t(axis);
        if (channel.remaining <= 0) {
            f = axis == Axis.PITCH ? 0.86f : 1.0f;
            channel.targetGain = 1.0f + (this.B(this.t.minimumGain(), this.t.maximumGain()) - 1.0f) * f;
            channel.remaining = this.j.nextInt(this.t.minimumGainDuration(), this.t.maximumGainDuration() + 1);
        }
        --channel.remaining;
        f = this.t.gainAdjustmentPerTick();
        channel.gain += MathHelper.clamp((float)(channel.targetGain - channel.gain), (float)(-f), (float)f);
        if (!bl) {
            return channel.gain;
        }
        float f2 = (channel.gain - 1.0f) * this.t.precisionGainCompression();
        return 1.0f + MathHelper.clamp((float)f2, (float)(-this.t.maximumPrecisionGainDeviation()), (float)this.t.maximumPrecisionGainDeviation());
    }

    public float subMovement(float f, boolean bl) {
        if (bl || !Float.isFinite(f)) {
            this.H();
            return 1.0f;
        }
        if (f > this.t.subMovementThreshold() && !this.G && this.j.nextDouble() < this.t.subMovementProbability()) {
            this.G = true;
            this.f = 0.0f;
            this.y = this.t.ballisticMinimum() + (float)this.j.nextDouble() * this.t.ballisticRange();
        }
        if (!this.G) {
            return 1.0f;
        }
        this.f += this.t.subMovementProgressPerTick();
        if (this.f < 1.0f) {
            return this.y;
        }
        if (this.f < 1.75f) {
            return this.t.correctionMinimum() + (float)this.j.nextDouble() * this.t.correctionRange();
        }
        this.H();
        return 1.0f;
    }

    public float wristPitch(float f) {
        return f * this.t.wristPitchCoupling() * MathHelper.sin((double)this.e);
    }

    public void updateWrist() {
        if (this.j.nextDouble() < (double)this.t.wristUpdateChance()) {
            this.e = MathHelper.clamp((float)(this.e + this.B(-this.t.wristAngleChange(), this.t.wristAngleChange())), (float)(-this.t.wristLimit()), (float)this.t.wristLimit());
        }
    }

    private void x(Channel channel, float f) {
        for (int i = 0; i < channel.noise.length; ++i) {
            channel.noise[i] = this.s();
        }
        channel.gain = 1.0f;
        channel.targetGain = 1.0f + (this.B(this.t.minimumGain(), this.t.maximumGain()) - 1.0f) * f;
        channel.remaining = this.j.nextInt(this.t.minimumGainDuration(), this.t.maximumGainDuration() + 1);
    }

    private void I(Channel channel) {
        channel.noise[this.j.nextInt((int)channel.noise.length)] = this.s();
    }

    private Channel t(Axis axis) {
        return axis == Axis.YAW ? this.u : this.C;
    }

    private void H() {
        this.G = false;
        this.f = 0.0f;
        this.y = 1.0f;
    }

    private float s() {
        return (float)(this.j.nextDouble() * 2.0 - 1.0);
    }

    private float B(float f, float f2) {
        return f + (float)this.j.nextDouble() * (f2 - f);
    }

    public record Profile(int noiseSources, float minimumGain, float maximumGain, int minimumGainDuration, int maximumGainDuration, float gainAdjustmentPerTick, float precisionGainCompression, float maximumPrecisionGainDeviation, float subMovementThreshold, double subMovementProbability, float ballisticMinimum, float ballisticRange, float correctionMinimum, float correctionRange, float subMovementProgressPerTick, double additionalNoiseRefreshChance, float wristUpdateChance, float wristAngleChange, float wristLimit, float wristPitchCoupling) {
    }

    private static final class Channel {
        final float[] noise;
        float gain;
        float targetGain;
        int remaining;

        Channel(int n) {
            this.noise = new float[n];
        }
    }

    public static enum Axis {

        YAW,
        PITCH;

    }
}

