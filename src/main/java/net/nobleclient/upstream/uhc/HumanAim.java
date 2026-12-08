/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.lang.Math;
import java.lang.Object;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class HumanAim {
    private final Random rnd = new Random();
    public int reaction = 2;
    public double gain = 0.42;
    public double maxSpeed = 42.0;
    public double accel = 14.0;
    public double jitter = 0.18;
    public double pursuit = 0.85;
    private double sensitivity;
    private double gcd;
    private double countYaw;
    private double countPitch;
    private double tremorYaw;
    private double tremorPitch;
    private double driftYaw;
    private double driftPitch;
    private double yawLead;
    private double pitchLead;
    private int planTicks;
    private int planTick;
    private double planYaw;
    private double planPitch;
    private double[] planWeights;
    private int pauseTicks;
    private int latencyTicks;
    private int latencyRoll;
    private final List<double[]> history = new ArrayList();
    private double[] offset = new double[]{0.0, 1.25, 0.0};
    private double[] offsetTarget = new double[]{0.0, 1.25, 0.0};
    private double[] lastWant;
    private double omegaYaw;
    private double omegaPitch;

    public HumanAim() {
        this.rerollHand();
    }

    private void rerollHand() {
        this.sensitivity = 0.45 + this.rnd.nextDouble() * 0.27;
        double f = this.sensitivity * 0.6 + 0.2;
        this.gcd = f * f * f * 8.0 * 0.15;
        this.yawLead = 0.9 + this.rnd.nextDouble() * 0.25;
        this.pitchLead = 0.6 + this.rnd.nextDouble() * 0.3;
        this.countYaw = this.rnd.nextDouble() - 0.5;
        this.countPitch = this.rnd.nextDouble() - 0.5;
    }

    public static double wrap(double a) {
        if ((a %= 360.0) > 180.0) {
            a -= 360.0;
        }
        if (a < -180.0) {
            a += 360.0;
        }
        return a;
    }

    static double[] lookAngles(Vec3d from, double x, double y, double z) {
        double dx = x - from.x;
        double dy = y - from.y;
        double dz = z - from.z;
        double yaw = Math.toDegrees((double)Math.atan2((double)(-dx), (double)dz));
        double pitch = -Math.toDegrees((double)Math.atan2((double)dy, (double)Math.hypot((double)dx, (double)dz)));
        return new double[]{yaw, pitch};
    }

    public void reset() {
        this.history.clear();
        this.lastWant = null;
        this.omegaPitch = 0.0;
        this.omegaYaw = 0.0;
        this.tremorPitch = 0.0;
        this.tremorYaw = 0.0;
        this.driftPitch = 0.0;
        this.driftYaw = 0.0;
        this.planTick = 0;
        this.planTicks = 0;
        this.pauseTicks = 0;
        this.latencyTicks = 0;
        this.latencyRoll = 0;
        this.countPitch = 0.0;
        this.countYaw = 0.0;
        this.offset = new double[]{0.0, 1.25, 0.0};
        this.offsetTarget = new double[]{0.0, 1.25, 0.0};
        this.rerollHand();
    }

    public double[] update(ClientPlayerEntity p, Vec3d eye, Entity target, double speedMul) {
        this.history.add((Object)new double[]{target.getX(), target.getY(), target.getZ(), target.getX() - target.lastX, target.getZ() - target.lastZ});
        if (this.history.size() > 12) {
            this.history.remove(0);
        }
        if (this.latencyRoll-- <= 0) {
            this.latencyTicks = Math.max((int)1, (int)(this.reaction + (this.rnd.nextDouble() < 0.3 ? 1 : 0)));
            this.latencyRoll = 8 + this.rnd.nextInt(8);
        }
        int lag = Math.max((int)0, (int)(this.history.size() - 1 - this.latencyTicks));
        double[] seen = (double[])this.history.get(lag);
        if (this.rnd.nextDouble() < 0.05) {
            this.offsetTarget = new double[]{(this.rnd.nextDouble() - 0.5) * 0.35, 0.95 + this.rnd.nextDouble() * 0.6, (this.rnd.nextDouble() - 0.5) * 0.35};
        }
        for (int k = 0; k < 3; ++k) {
            int n = k;
            this.offset[n] = this.offset[n] + (this.offsetTarget[k] - this.offset[k]) * 0.15;
        }
        double lead = (double)this.latencyTicks * 0.8;
        return this.lookAt(p, eye, seen[0] + seen[3] * lead + this.offset[0], seen[1] + this.offset[1], seen[2] + seen[4] * lead + this.offset[2], speedMul, true);
    }

    public double[] lookAt(ClientPlayerEntity p, Vec3d eye, double x, double y, double z, double speedMul, boolean track) {
        double[] want = HumanAim.lookAngles(eye, x, y, z);
        double yaw = p.getYaw();
        double pitch = p.getPitch();
        double dYaw = HumanAim.wrap(want[0] - yaw);
        double dPitch = want[1] - pitch;
        if (track && this.lastWant != null) {
            this.omegaYaw += (HumanAim.wrap(want[0] - this.lastWant[0]) - this.omegaYaw) * 0.45;
            this.omegaPitch += (want[1] - this.lastWant[1] - this.omegaPitch) * 0.45;
        } else {
            this.omegaYaw = 0.0;
            this.omegaPitch = 0.0;
        }
        this.lastWant = (double[])(track ? want : null);
        this.driftYaw = this.driftYaw * 0.85 + this.rnd.nextGaussian() * 0.05;
        this.driftPitch = this.driftPitch * 0.85 + this.rnd.nextGaussian() * 0.04;
        this.tremorYaw = this.tremorYaw * 0.65 + this.rnd.nextGaussian() * this.jitter * 0.12;
        this.tremorPitch = this.tremorPitch * 0.65 + this.rnd.nextGaussian() * this.jitter * 0.09;
        double sm = HumanAim.clamp(speedMul, 0.35, 2.0);
        double vYaw = 0.0;
        double vPitch = 0.0;
        boolean resting = false;
        if (track && this.pauseTicks > 0) {
            --this.pauseTicks;
            resting = true;
        } else if (track && Math.abs((double)dYaw) < 2.5 && Math.abs((double)dPitch) < 2.5 && this.rnd.nextDouble() < 0.18) {
            this.pauseTicks = 1 + this.rnd.nextInt(3);
            resting = true;
        }
        if (!resting) {
            if (this.planTicks > 0) {
                vYaw = this.planYaw * this.planWeights[this.planTick];
                vPitch = this.planPitch * this.planWeights[this.planTick];
                if (++this.planTick >= this.planTicks) {
                    this.planTicks = 0;
                }
            } else if (track && (Math.abs((double)dYaw) > 16.0 || Math.abs((double)dPitch) > 10.0) && this.rnd.nextDouble() < 0.55) {
                this.startPlan(dYaw, dPitch);
            } else {
                double gy = this.gain * sm * this.yawLead * Math.exp((double)(this.rnd.nextGaussian() * 0.25));
                double gp = this.gain * sm * this.pitchLead * Math.exp((double)(this.rnd.nextGaussian() * 0.3));
                vYaw = dYaw * HumanAim.clamp(gy, 0.04, 0.9);
                vPitch = dPitch * HumanAim.clamp(gp, 0.03, 0.8);
            }
            vYaw += this.omegaYaw * this.pursuit * (0.7 + this.rnd.nextDouble() * 0.6);
            vPitch += this.omegaPitch * this.pursuit * (0.6 + this.rnd.nextDouble() * 0.6) * 0.8;
        }
        double capYaw = this.maxSpeed * sm * (0.55 + this.rnd.nextDouble() * 0.9);
        double capPitch = this.maxSpeed * sm * 0.6 * (0.5 + this.rnd.nextDouble() * 0.8);
        vYaw = capYaw * Math.tanh((double)(vYaw / capYaw));
        vPitch = capPitch * Math.tanh((double)(vPitch / capPitch));
        double cY = this.countYaw + (vYaw += this.tremorYaw + this.driftYaw) / this.gcd;
        double rY = Math.rint((double)cY);
        this.countYaw = cY - rY;
        double cX = this.countPitch + (vPitch += this.tremorPitch + this.driftPitch) / this.gcd;
        double rX = Math.rint((double)cX);
        this.countPitch = cX - rX;
        double newYaw = yaw + rY * this.gcd;
        double newPitch = HumanAim.clamp(pitch + rX * this.gcd, -90.0, 90.0);
        if (newPitch <= -90.0 || newPitch >= 90.0) {
            this.countPitch = 0.0;
        }
        p.setYaw((float)newYaw);
        p.setPitch((float)newPitch);
        return new double[]{HumanAim.wrap(want[0] - newYaw), want[1] - newPitch};
    }

    private void startPlan(double dYaw, double dPitch) {
        int i;
        int n = this.rnd.nextDouble() < 0.25 ? 2 : 3 + this.rnd.nextInt(5);
        double cover = 0.7 + this.rnd.nextDouble() * 0.25;
        this.planYaw = dYaw * cover;
        this.planPitch = dPitch * (0.55 + this.rnd.nextDouble() * 0.4);
        this.planTicks = n;
        this.planTick = 0;
        this.planWeights = new double[n];
        double sum = 0.0;
        for (i = 0; i < n; ++i) {
            double w;
            double t = ((double)i + 0.5) / (double)n;
            this.planWeights[i] = w = 30.0 * t * t * (1.0 - t) * (1.0 - t) * (0.85 + this.rnd.nextDouble() * 0.3);
            sum += w;
        }
        i = 0;
        while (i < n) {
            int n2 = i++;
            this.planWeights[n2] = this.planWeights[n2] / sum;
        }
    }

    static double clamp(double v, double lo, double hi) {
        return Math.max((double)lo, (double)Math.min((double)hi, (double)v));
    }
}
