/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.smp;

import java.lang.Double;
import java.lang.MatchException;
import java.lang.Math;
import java.lang.Object;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.nobleclient.upstream.smp.Host;

public final class Aim {
    private final Host host;
    private final Random rng = new Random();
    private Kind kind = Kind.NONE;
    private Entity entity;
    private Vec3d point = Vec3d.ZERO;
    private float wantYaw;
    private float wantPitch;
    private double spinTotal;
    private double spinDone;
    private double spinPeak;
    private double vYaw;
    private double vPitch;
    private double restX;
    private double restY;
    private double driftX;
    private double driftY;
    private double driftZ;
    private double driftTX;
    private double driftTY;
    private double driftTZ;
    private double tremorYaw;
    private double tremorPitch;
    private long lastNanos;
    private long nextDrift;
    boolean enabled;
    float maxSpeed = 950.0f;
    boolean flick;
    private Vec3d lastPoint = Vec3d.ZERO;
    private Vec3d seenMove = Vec3d.ZERO;
    private static final double REACTION = 0.15;
    private static final double[] VISIBLE_TRIES = new double[]{0.9, 0.78, 0.45, 0.3, 0.15};

    Aim(Host host) {
        this.host = host;
    }

    public void entity(Entity e) {
        this.kind = Kind.ENTITY;
        this.entity = e;
    }

    public void point(Vec3d p) {
        this.kind = Kind.POINT;
        this.point = p;
    }

    public void rotation(float yaw, float pitch) {
        this.kind = Kind.ROTATION;
        this.wantYaw = yaw;
        this.wantPitch = pitch;
    }

    public void none() {
        this.kind = Kind.NONE;
    }

    public void spin(float degrees, float seconds) {
        this.spinTotal = degrees;
        this.spinDone = 0.0;
        this.spinPeak = (double)(Math.abs((float)degrees) / seconds) / 0.727;
    }

    public boolean spinning() {
        return this.spinTotal != 0.0;
    }

    public float error() {
        PlayerEntity p = this.host.player();
        if (p == null || this.kind == Kind.NONE) {
            return 0.0f;
        }
        float[] w = this.wanted(p, 1.0f);
        return Math.max((float)Math.abs((float)MathHelper.wrapDegrees((float)(w[0] - p.getYaw()))), (float)Math.abs((float)(w[1] - p.getPitch())));
    }

    public void frame() {
        double stepYaw;
        long now = this.host.nanos();
        double dt = this.lastNanos == 0L ? 0.0 : Math.min((double)((double)(now - this.lastNanos) / 1.0E9), (double)0.05);
        this.lastNanos = now;
        PlayerEntity p = this.host.player();
        if (!this.enabled || p == null || this.host.menuOpen() || this.kind == Kind.NONE && this.spinTotal == 0.0) {
            this.vPitch = 0.0;
            this.vYaw = 0.0;
            this.spinTotal = 0.0;
            return;
        }
        if (dt <= 0.0) {
            return;
        }
        if (now > this.nextDrift) {
            this.driftTX = (this.rng.nextDouble() - 0.5) * 0.36;
            this.driftTY = (this.rng.nextDouble() - 0.5) * 0.6;
            this.driftTZ = (this.rng.nextDouble() - 0.5) * 0.36;
            this.nextDrift = now + (long)((0.25 + this.rng.nextDouble() * 0.5) * 1.0E9);
        }
        double k = 1.0 - Math.exp((double)(-5.0 * dt));
        this.driftX += (this.driftTX - this.driftX) * k;
        this.driftY += (this.driftTY - this.driftY) * k;
        this.driftZ += (this.driftTZ - this.driftZ) * k;
        if (this.kind == Kind.ENTITY && this.entity != null) {
            Vec3d real = new Vec3d(this.entity.getX() - this.entity.lastX, this.entity.getY() - this.entity.lastY, this.entity.getZ() - this.entity.lastZ);
            this.seenMove = this.seenMove.add(real.subtract(this.seenMove).multiply(1.0 - Math.exp((double)(-dt / 0.15))));
        }
        double kt = 1.0 - Math.exp((double)(-25.0 * dt));
        this.tremorYaw += (this.rng.nextGaussian() * 0.25 - this.tremorYaw) * kt;
        this.tremorPitch += (this.rng.nextGaussian() * 0.18 - this.tremorPitch) * kt;
        float pt = this.host.partialTick();
        float[] w = this.wanted(p, pt);
        if (this.kind == Kind.ENTITY || this.kind == Kind.POINT) {
            w[0] = w[0] + (float)this.tremorYaw;
            w[1] = w[1] + (float)this.tremorPitch;
        }
        float[] rate = this.rate(p, pt, w);
        double omega = MathHelper.clamp((double)((double)this.maxSpeed / 45.0), (double)9.0, (double)(this.flick ? 34.0 : 22.0));
        if (this.spinTotal != 0.0) {
            double progress = Math.abs((double)(this.spinDone / this.spinTotal));
            double speed = this.spinPeak * (0.25 + 0.75 * Math.sin((double)(Math.PI * progress)));
            stepYaw = Math.copySign((double)Math.min((double)Math.abs((double)(this.spinTotal - this.spinDone)), (double)(speed * dt)), (double)this.spinTotal);
            this.spinDone += stepYaw;
            this.vYaw = stepYaw / dt;
            if (Math.abs((double)(this.spinTotal - this.spinDone)) < 0.001) {
                this.spinTotal = 0.0;
            }
        } else {
            double[] y = this.follow(MathHelper.wrapDegrees((float)(w[0] - p.getYaw())), this.vYaw, rate[0], omega, dt);
            stepYaw = y[0];
            this.vYaw = y[1];
        }
        double[] x = this.follow(w[1] - p.getPitch(), this.vPitch, rate[1], omega, dt);
        this.vPitch = x[1];
        this.turn(p, stepYaw, x[0]);
    }

    private double[] follow(double error, double velocity, double rate, double omega, double dt) {
        double[] r = Aim.spring(error, velocity - rate, omega, dt, Double.MAX_VALUE);
        double cap = (double)this.maxSpeed * dt;
        return new double[]{MathHelper.clamp((double)(r[0] + rate * dt), (double)(-cap), (double)cap), MathHelper.clamp((double)(r[1] + rate), (double)(-this.maxSpeed), (double)this.maxSpeed)};
    }

    private float[] rate(PlayerEntity p, float pt, float[] now) {
        if (this.kind != Kind.ENTITY && this.kind != Kind.POINT || this.spinTotal != 0.0) {
            return new float[2];
        }
        Vec3d eye = p.getCameraPosVec(pt);
        Vec3d self = new Vec3d(p.getX() - p.lastX, p.getY() - p.lastY, p.getZ() - p.lastZ).multiply(0.75);
        Vec3d at = this.kind == Kind.POINT ? this.point : this.lastPoint;
        Vec3d move = this.kind == Kind.ENTITY ? this.seenMove.multiply(0.85) : Vec3d.ZERO;
        float[] next = Aim.angles(eye.add(self), at.add(move));
        return new float[]{(float)MathHelper.clamp((double)((double)MathHelper.wrapDegrees((float)(next[0] - now[0])) * 20.0), (double)(-this.maxSpeed), (double)this.maxSpeed), (float)MathHelper.clamp((double)((double)(next[1] - now[1]) * 20.0), (double)(-this.maxSpeed), (double)this.maxSpeed)};
    }

    static double[] spring(double error, double velocity, double omega, double dt, double maxSpeed) {
        double x0 = -error;
        double decay = Math.exp((double)(-omega * dt));
        double c = velocity + omega * x0;
        double x1 = (x0 + c * dt) * decay;
        double v1 = (velocity - omega * c * dt) * decay;
        double step = x1 - x0;
        double cap = maxSpeed * dt;
        if (Math.abs((double)step) > cap) {
            step = Math.copySign((double)cap, (double)step);
        }
        if (Math.abs((double)v1) > maxSpeed) {
            v1 = Math.copySign((double)maxSpeed, (double)v1);
        }
        return new double[]{step, v1};
    }

    static double degreesPerCount(double sensitivity) {
        double s = sensitivity * 0.6 + 0.2;
        return s * s * s * 8.0 * 0.15;
    }

    private void turn(PlayerEntity p, double dYaw, double dPitch) {
        double step = Aim.degreesPerCount(this.host.sensitivity());
        double cx = dYaw / step + this.restX;
        double cy = dPitch / step + this.restY;
        long ix = Math.round((double)cx);
        long iy = Math.round((double)cy);
        this.restX = cx - (double)ix;
        this.restY = cy - (double)iy;
        if (ix != 0L || iy != 0L) {
            p.changeLookDirection((double)ix * step / 0.15, (double)iy * step / 0.15);
        }
    }

    private float[] wanted(PlayerEntity p, float pt) {
        float[] fArray;
        switch (this.kind.ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 3: {
                float[] fArray2 = new float[2];
                fArray2[0] = this.wantYaw;
                fArray = fArray2;
                fArray2[1] = this.wantPitch;
                break;
            }
            case 2: {
                fArray = Aim.angles(p.getCameraPosVec(pt), this.point);
                break;
            }
            case 1: {
                if (this.entity == null || this.entity.isRemoved()) {
                    float[] fArray3 = new float[2];
                    fArray3[0] = p.getYaw();
                    fArray = fArray3;
                    fArray3[1] = p.getPitch();
                    break;
                }
                fArray = Aim.angles(p.getCameraPosVec(pt), this.entityPoint(p, pt));
                break;
            }
            case 0: {
                float[] fArray4 = new float[2];
                fArray4[0] = p.getYaw();
                fArray = fArray4;
                fArray4[1] = p.getPitch();
            }
        }
        return fArray;
    }

    private Vec3d entityPoint(PlayerEntity p, float pt) {
        Vec3d center;
        Vec3d aim;
        double frac;
        Vec3d eye = p.getCameraPosVec(pt);
        Vec3d pos = this.entity.getLerpedPos(pt);
        double h = this.entity.getHeight();
        if (Aim.blocked(p, eye, new Vec3d(pos.x, pos.y + h * (frac = 0.62), pos.z))) {
            for (double f : VISIBLE_TRIES) {
                if (Aim.blocked(p, eye, new Vec3d(pos.x, pos.y + h * f, pos.z))) continue;
                frac = f;
                break;
            }
        }
        this.lastPoint = Aim.blocked(p, eye, aim = (center = new Vec3d(pos.x, pos.y + h * frac, pos.z)).add(this.driftX, this.driftY, this.driftZ)) ? center : aim;
        return this.lastPoint;
    }

    private static boolean blocked(PlayerEntity p, Vec3d eye, Vec3d to) {
        return p.getEntityWorld().raycast(new RaycastContext(eye, to, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, (Entity)p)).getType() == HitResult.Type.BLOCK;
    }

    public static float[] angles(Vec3d from, Vec3d to) {
        double dx = to.x - from.x;
        double dy = to.y - from.y;
        double dz = to.z - from.z;
        double flat = Math.sqrt((double)(dx * dx + dz * dz));
        float yaw = (float)(MathHelper.atan2((double)dz, (double)dx) * 57.2957763671875) - 90.0f;
        float pitch = (float)(-(MathHelper.atan2((double)dy, (double)flat) * 57.2957763671875));
        return new float[]{yaw, pitch};
    }

    private static enum Kind {
        NONE,
        ENTITY,
        POINT,
        ROTATION;

    }
}
