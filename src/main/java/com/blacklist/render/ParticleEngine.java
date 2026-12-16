/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.render.Frustum
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleContact;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.ShardMesh;
import com.blacklist.render.VisualClock;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Random;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.Frustum;

public final class ParticleEngine {
    private static final int A = 2048;
    private final Particle[] B = new Particle[2048];
    private final Random N = new Random();
    private Int2IntOpenHashMap u;
    private int J;
    private int T;
    private int z;
    private int o;
    private final Prepared[] e = new Prepared[2048];
    private final Prepared[] q = new Prepared[2048];
    private boolean b;
    private static final Comparator<Prepared> C = Comparator.comparingDouble((Prepared prepared) -> prepared.depth).reversed();
    public int maximum = 2048;
    public double distance = 64.0;

    public ParticleEngine() {
        for (int i = 0; i < 2048; ++i) {
            this.B[i] = new Particle();
            this.e[i] = new Prepared();
        }
        BlacklistLog.info("Particles", "Emitter engine initialized; capacity={}", 2048);
    }

    public int count() {
        return this.J;
    }

    public void clear() {
        this.J = 0;
        if (this.u != null) {
            this.u.clear();
        }
        this.T = 0;
        this.o = 0;
        this.z = 0;
        this.b = false;
    }

    public void clear(int n) {
        for (int i = this.J - 1; i >= 0; --i) {
            if (this.B[i].owner != n) continue;
            this.C(i);
        }
    }

    private void C(int n) {
        Particle particle = this.B[n];
        if (this.u != null) {
            int n2 = this.u.get(particle.owner) - 1;
            if (n2 == 0) {
                this.u.remove(particle.owner);
            } else {
                this.u.put(particle.owner, n2);
            }
        }
        if (particle.bloom) {
            --this.T;
        }
        this.B[n] = this.B[--this.J];
        this.B[this.J] = particle;
    }

    public boolean hasGlow() {
        return this.T > 0;
    }

    private double p(double d, double d2) {
        return d + this.N.nextDouble() * (d2 - d);
    }

    public void emit(Vec3d vec3d, ParticleEmitter particleEmitter) {
        int n = Math.clamp((long)this.maximum, 0, com.blacklist.module.modules.player.Performance.crowded() ? 512 : 2048);
        int n2 = particleEmitter.maximum < 2048 ? this.count(particleEmitter.owner) : 0;
        int n3 = Math.clamp((long)particleEmitter.maximum, 0, 2048);
        int n4 = particleEmitter.referenceMotion ? this.count(particleEmitter.owner) : 0;
        double d = Math.cos(particleEmitter.orbit * 0.05);
        double d2 = Math.sin(particleEmitter.orbit * 0.05);
        for (int i = 0; i < Math.clamp((long)particleEmitter.count, 0, 2048) && this.J < n && n2++ < n3; ++i) {
            Particle particle = this.B[this.J++];
            particle.colorIndex = n4++;
            double d3 = this.p(0.0, Math.PI * 2);
            double d4 = Math.sqrt(this.N.nextDouble());
            double d5 = this.p(-0.5, 0.5);
            double d6 = 0.0;
            double d7 = 0.0;
            switch (particleEmitter.shape) {
                case BOX: {
                    d6 = this.p(-0.5, 0.5);
                    d7 = this.p(-0.5, 0.5);
                    break;
                }
                case SPHERE: {
                    double d8 = this.p(-1.0, 1.0);
                    double d9 = Math.cbrt(this.N.nextDouble()) * 0.5;
                    double d10 = Math.sqrt(1.0 - d8 * d8) * d9;
                    d6 = Math.cos(d3) * d10;
                    d7 = Math.sin(d3) * d10;
                    d5 = d8 * d9;
                    break;
                }
                case CYLINDER: {
                    d6 = Math.cos(d3) * d4 * 0.5;
                    d7 = Math.sin(d3) * d4 * 0.5;
                    break;
                }
                case RING: {
                    d6 = Math.cos(d3) * 0.5;
                    d7 = Math.sin(d3) * 0.5;
                    d5 = 0.0;
                    break;
                }
                case POINT: {
                    d5 = 0.0;
                }
            }
            particle.x = particle.px = vec3d.x + d6 * particleEmitter.width;
            particle.y = particle.py = vec3d.y + d5 * particleEmitter.height;
            particle.z = particle.pz = vec3d.z + d7 * particleEmitter.depth;
            particle.vx = this.p(-1.0, 1.0) * particleEmitter.speed * particleEmitter.spread + particleEmitter.drift + particleEmitter.biasX;
            particle.vz = this.p(-1.0, 1.0) * particleEmitter.speed * particleEmitter.spread + particleEmitter.biasZ;
            particle.vy = this.p(particleEmitter.referenceMotion ? -1.0 : -0.4, 1.0) * particleEmitter.speed + particleEmitter.upward + particleEmitter.biasY;
            particle.age = -Math.max(0.0, particleEmitter.delay);
            particle.life = Math.max(0.05, this.p(particleEmitter.minLife, particleEmitter.maxLife));
            particle.size = Math.max(0.001, this.p(particleEmitter.minSize, particleEmitter.maxSize));
            if (particleEmitter.contact != ParticleEmitter.Contact.NONE && Double.isFinite(particleEmitter.groundY)) {
                particle.y = particle.py = Math.max(particle.y, particleEmitter.groundY + particle.size * 1.2 + 0.002);
            }
            particle.angle = d3;
            particle.rotation = this.p(Double.isFinite(particleEmitter.rotationMin) ? particleEmitter.rotationMin : -particleEmitter.rotation, particleEmitter.rotation);
            particle.referenceMotion = particleEmitter.referenceMotion;
            particle.animatedColor = particleEmitter.animatedColor;
            particle.alphaPower = particleEmitter.alphaPower;
            particle.motionPhase = particle.phase = this.p(0.0, Math.PI * 2);
            particle.verticalAmplitude = particleEmitter.verticalAmplitude;
            particle.sidewaysAmplitude = particleEmitter.sidewaysAmplitude;
            particle.motionRate = Math.PI * 2 / Math.max(0.05, particleEmitter.motionPeriod);
            particle.motionZ = 0.0;
            particle.motionY = 0.0;
            particle.motionX = 0.0;
            if (particle.verticalAmplitude != 0.0 || particle.sidewaysAmplitude != 0.0) {
                particle.motionX = Math.sin(particle.motionPhase * 0.83) * particle.sidewaysAmplitude;
                particle.motionY = Math.sin(particle.motionPhase) * particle.verticalAmplitude;
                particle.motionZ = Math.cos(particle.motionPhase * 0.67) * particle.sidewaysAmplitude;
                particle.x = particle.px += particle.motionX;
                particle.y = particle.py += particle.motionY;
                particle.z = particle.pz += particle.motionZ;
            }
            particle.gravity = particleEmitter.gravity;
            particle.drag = Math.exp(-Math.max(0.0, particleEmitter.drag) * 0.05);
            particle.turbulence = particleEmitter.turbulence;
            particle.orbit = particleEmitter.orbit;
            particle.orbitCos = d;
            particle.orbitSin = d2;
            particle.alpha = particleEmitter.alpha;
            particle.scale = particleEmitter.scale;
            particle.blend = particleEmitter.blend;
            particle.from = (particleEmitter.sprite == Style.Cash || particleEmitter.sprite == Style.Paper) ? particleEmitter.from : ColorUtil.mix(particleEmitter.from, particleEmitter.to, this.N.nextDouble() * 0.35);
            particle.to = particleEmitter.to;
            particle.bloom = particleEmitter.bloom;
            if (particle.bloom) {
                ++this.T;
            }
            particle.style = particleEmitter.sprite;
            particle.contact = particleEmitter.contact;
            particle.resting = false;
            particle.nx = particleEmitter.ringNormal.x;
            particle.ny = particleEmitter.ringNormal.y;
            particle.nz = particleEmitter.ringNormal.z;
            particle.rollSpeed = 0.0;
            particle.pitchSpeed = 0.0;
            particle.roll = 0.0;
            particle.pitch = 0.0;
            if (particle.style == Style.Cash || particle.style == Style.Paper || particle.style == Style.Shard) {
                particle.pitch = this.p(0.0, Math.PI * 2);
                particle.roll = this.p(0.0, Math.PI * 2);
                particle.pitchSpeed = this.p(-2.4, 2.4);
                particle.rollSpeed = this.p(-1.8, 1.8);
            }
            particle.spriteSet = particleEmitter.spriteSet;
            particle.radius = particleEmitter.radius;
            particle.thickness = particleEmitter.thickness;
            particle.owner = particleEmitter.owner;
            if (this.u != null) {
                this.u.addTo(particle.owner, 1);
            }
            particle.distance = Double.isFinite(particleEmitter.distance) ? Math.max(0.0, particleEmitter.distance) : Math.max(0.0, this.distance);
        }
    }

    public void emit(Vec3d vec3d, Style style, int n, double d, double d2, int n2, int n3, boolean bl, double d3) {
        ParticleEmitter particleEmitter = new ParticleEmitter();
        particleEmitter.sprite = style;
        particleEmitter.count = n;
        particleEmitter.minSize = particleEmitter.maxSize = d;
        particleEmitter.minLife = particleEmitter.maxLife = d2;
        particleEmitter.from = n2;
        particleEmitter.to = n3;
        particleEmitter.bloom = bl;
        particleEmitter.radius = d * d3;
        this.emit(vec3d, particleEmitter);
    }

    public void tick() {
        this.tick(1.0);
    }

    public void tick(double d) {
        this.tick(d, null);
    }

    public void tick(double d, ParticleContact.Trace trace) {
        if (!Double.isFinite(d) || d < 0.0) {
            throw new IllegalArgumentException("Invalid motion speed");
        }
        int n = 0;
        while (n < this.J) {
            Particle particle = this.B[n];
            particle.age += 0.05;
            if (particle.age >= particle.life) {
                this.C(n);
                continue;
            }
            particle.px = particle.x;
            particle.py = particle.y;
            particle.pz = particle.z;
            if (particle.age >= 0.0 && particle.style != Style.Ring && !particle.resting) {
                if (particle.referenceMotion) {
                    particle.x += particle.vx * 0.05 * d;
                    particle.y += particle.vy * 0.05 * d;
                    particle.z += particle.vz * 0.05 * d;
                    particle.vx *= particle.drag;
                    particle.vz *= particle.drag;
                    particle.vy = (particle.vy - particle.gravity * 0.05) * particle.drag;
                    ++n;
                    continue;
                }
                double d2 = particle.phase + particle.age * 3.0;
                double d3 = particle.vx;
                double d4 = particle.vz;
                particle.vx = (d3 * particle.orbitCos - d4 * particle.orbitSin) * particle.drag;
                particle.vz = (d3 * particle.orbitSin + d4 * particle.orbitCos) * particle.drag;
                particle.vy = (particle.vy - particle.gravity * 0.05) * particle.drag;
                if (particle.turbulence != 0.0 || particle.vx != 0.0 || particle.vy != 0.0 || particle.vz != 0.0) {
                    particle.x += (particle.vx + Math.sin(d2) * particle.turbulence) * 0.05 * d;
                    particle.y += (particle.vy + Math.cos(d2 * 1.3) * particle.turbulence * 0.4) * 0.05 * d;
                    particle.z += (particle.vz + Math.cos(d2 * 0.83) * particle.turbulence) * 0.05 * d;
                }
                if (particle.verticalAmplitude != 0.0 || particle.sidewaysAmplitude != 0.0) {
                    ParticleEngine.z(particle, d);
                }
                if (trace != null && particle.contact != ParticleEmitter.Contact.NONE) {
                    ParticleEngine.q(particle, trace);
                }
            }
            ++n;
        }
    }

    private static void q(Particle particle, ParticleContact.Trace trace) {
        boolean bl;
        Vec3d vec3d = new Vec3d(particle.px, particle.py, particle.pz);
        Vec3d vec3d2 = new Vec3d(particle.x, particle.y, particle.z);
        if (vec3d.squaredDistanceTo(vec3d2) < 1.0E-12) {
            return;
        }
        double d = particle.style == Style.Shard ? particle.size * 1.2 : 0.015;
        RenderProfiler.add("Particle surface queries", 1L);
        ParticleContact.Hit hit = trace.trace(vec3d.add(0.0, -d, 0.0), vec3d2.add(0.0, -d, 0.0));
        if (hit == null) {
            return;
        }
        Vec3d vec3d3 = hit.normal();
        particle.x = hit.point().x + vec3d3.x * 0.002;
        particle.y = hit.point().y + d + vec3d3.y * 0.002;
        particle.z = hit.point().z + vec3d3.z * 0.002;
        double d2 = particle.vx * vec3d3.x + particle.vy * vec3d3.y + particle.vz * vec3d3.z;
        if (d2 >= 0.0) {
            return;
        }
        boolean bl2 = bl = vec3d3.y > 0.5 && (particle.contact == ParticleEmitter.Contact.SETTLE || -d2 < 0.55);
        if (bl) {
            particle.resting = true;
            particle.vz = 0.0;
            particle.vy = 0.0;
            particle.vx = 0.0;
            particle.angle += particle.age * particle.rotation;
            particle.pitch += particle.age * particle.pitchSpeed;
            particle.roll += particle.age * particle.rollSpeed;
            particle.rollSpeed = 0.0;
            particle.pitchSpeed = 0.0;
            particle.rotation = 0.0;
            if (particle.style == Style.Shard) {
                particle.y = hit.point().y + ShardMesh.supportHeight(particle.size, particle.pitch, particle.roll) + 0.002;
            }
        } else {
            double d3 = particle.contact == ParticleEmitter.Contact.BOUNCE ? 0.38 : 0.08;
            particle.vx = (particle.vx - (1.0 + d3) * d2 * vec3d3.x) * 0.72;
            particle.vy = (particle.vy - (1.0 + d3) * d2 * vec3d3.y) * 0.72;
            particle.vz = (particle.vz - (1.0 + d3) * d2 * vec3d3.z) * 0.72;
        }
    }

    private static void z(Particle particle, double d) {
        particle.motionPhase += 0.05 * d * particle.motionRate;
        double d2 = Math.sin(particle.motionPhase * 0.83) * particle.sidewaysAmplitude;
        double d3 = Math.sin(particle.motionPhase) * particle.verticalAmplitude;
        double d4 = Math.cos(particle.motionPhase * 0.67) * particle.sidewaysAmplitude;
        particle.x += d2 - particle.motionX;
        particle.y += d3 - particle.motionY;
        particle.z += d4 - particle.motionZ;
        particle.motionX = d2;
        particle.motionY = d3;
        particle.motionZ = d4;
    }

    public int count(int n) {
        if (this.u == null) {
            this.e();
        }
        return this.u.get(n);
    }

    private void e() {
        this.u = new Int2IntOpenHashMap();
        for (int i = 0; i < this.J; ++i) {
            this.u.addTo(this.B[i].owner, 1);
        }
    }

    public boolean preparedGlowing() {
        return this.o > 0;
    }

    public boolean preparedSoft() {
        return this.b;
    }

    public int preparedCount() {
        return this.z;
    }

    public static int referenceRainbow(double d, int n) {
        long l = ((long)(d * 1000.0) / 12L + (long)n * 14L) % 360L;
        return ColorUtil.hsv((float)l / 360.0f, 0.7f, 1.0f);
    }

    public void prepare(Vec3d vec3d, float f, Frustum frustum) {
        long l = RenderProfiler.begin();
        this.o = 0;
        this.z = 0;
        this.b = false;
        boolean bl = false;
        for (int i = 0; i < this.J; ++i) {
            double d;
            int n;
            double d2;
            double d3;
            double d4;
            double d5;
            double d6;
            double d7;
            Particle particle = this.B[i];
            double d8 = particle.age + (double)f * 0.05;
            if (d8 < 0.0 || (d7 = (d6 = particle.px + (particle.x - particle.px) * (double)f) - vec3d.x) * d7 + (d5 = (d4 = particle.py + (particle.y - particle.py) * (double)f) - vec3d.y) * d5 + (d3 = (d2 = particle.pz + (particle.z - particle.pz) * (double)f) - vec3d.z) * d3 > particle.distance * particle.distance) continue;
            double d9 = Math.clamp(d8 / particle.life, 0.0, 1.0);
            double d10 = particle.size * particle.scale.at(d9);
            int n2 = particle.animatedColor ? ParticleEngine.referenceRainbow(VisualClock.time(), particle.colorIndex) : ColorUtil.mix(particle.from, particle.to, d9);
            double d11 = particle.alphaPower == 1.0 ? particle.alpha.at(d9) : Math.pow(particle.alpha.at(d9), particle.alphaPower);
            int n3 = n = particle.referenceMotion ? n2 & 0xFFFFFF | Math.clamp(Math.round((double)(n2 >>> 24) * d11), 0, 255) << 24 : ColorUtil.fade(n2, d11);
            if (n >>> 24 == 0) continue;
            double d12 = particle.style == Style.Ring ? particle.radius * (1.0 - Math.pow(1.0 - d9, 3.0)) : d10;
            double d13 = d = particle.style == Style.Ring ? d12 + Math.abs(particle.thickness) : Math.abs(d10) * 5.0;
            if (frustum != null && !frustum.isVisible(new Box(d6 - d, d4 - d, d2 - d, d6 + d, d4 + d, d2 + d))) continue;
            Prepared prepared = this.e[this.z];
            prepared.x = d6;
            prepared.y = d4;
            prepared.z = d2;
            prepared.size = d10;
            prepared.radius = d12;
            prepared.angle = particle.angle + d8 * particle.rotation;
            prepared.pitch = particle.pitch + d8 * particle.pitchSpeed;
            prepared.roll = particle.roll + d8 * particle.rollSpeed;
            prepared.flutter = particle.phase + d8 * 4.0;
            prepared.vx = particle.vx;
            prepared.vy = particle.vy;
            prepared.vz = particle.vz;
            prepared.thickness = particle.thickness;
            prepared.nx = particle.nx;
            prepared.ny = particle.ny;
            prepared.nz = particle.nz;
            prepared.color = n;
            prepared.bloom = particle.bloom;
            prepared.style = particle.style;
            prepared.blend = particle.blend;
            prepared.spriteSet = particle.spriteSet;
            prepared.soft = particle.style == Style.Smoke || particle.style == Style.Glow;
            prepared.depth = d7 * d7 + d5 * d5 + d3 * d3;
            bl |= prepared.blend != ParticleEmitter.Blend.ADDITIVE;
            this.q[this.z++] = prepared;
            if (prepared.bloom) {
                ++this.o;
            }
            this.b |= prepared.soft;
        }
        if (bl) {
            Arrays.sort(this.q, 0, this.z, C);
        }
        RenderProfiler.add("Particles prepared", this.z);
        RenderProfiler.end("Particles prepare", l);
    }

    public void render(Render3D render3D, Vec3d vec3d, float f, boolean bl) {
        long l = RenderProfiler.begin();
        Prepared prepared = null;
        for (int i = 0; i < this.z; ++i) {
            Prepared prepared2 = this.q[i];
            if (bl && !prepared2.bloom) continue;
            if (!(prepared == null || prepared2.blend == ParticleEmitter.Blend.ADDITIVE && prepared.blend == ParticleEmitter.Blend.ADDITIVE || ParticleEngine.U(prepared, prepared2))) {
                render3D.flush();
            }
            render3D.blend(prepared2.blend);
            render3D.softParticles(prepared2.soft);
            if (prepared2.style == Style.Ring) {
                render3D.softRing(prepared2.x, prepared2.y, prepared2.z, prepared2.radius, prepared2.thickness, prepared2.color, prepared2.nx, prepared2.ny, prepared2.nz);
            } else if (prepared2.style == Style.Cash || prepared2.style == Style.Paper) {
                render3D.paperMesh(prepared2.x, prepared2.y, prepared2.z, prepared2.size, prepared2.angle, prepared2.pitch, prepared2.roll, prepared2.flutter, prepared2.color, prepared2.style == Style.Paper);
                if (prepared2.style == Style.Paper && !bl) com.blacklist.loader.WorldSmoke.paperRendered();
            } else if (prepared2.style == Style.Shard) {
                render3D.shard(prepared2.x, prepared2.y, prepared2.z, prepared2.size, prepared2.angle, prepared2.pitch, prepared2.roll, prepared2.color);
            } else {
                render3D.particle(prepared2.x, prepared2.y, prepared2.z, prepared2.size, prepared2.angle, prepared2.color, prepared2.style, prepared2.vx, prepared2.vy, prepared2.vz, prepared2.spriteSet);
            }
            prepared = prepared2;
        }
        render3D.softParticles(false);
        render3D.blend(ParticleEmitter.Blend.ALPHA);
        RenderProfiler.end("Particles", l);
    }

    private static boolean U(Prepared prepared, Prepared prepared2) {
        return prepared.blend == prepared2.blend && prepared.soft == prepared2.soft && prepared.spriteSet == prepared2.spriteSet && prepared.style == Style.Cash == (prepared2.style == Style.Cash) && prepared.style == Style.Paper == (prepared2.style == Style.Paper) && prepared.style == Style.Shard == (prepared2.style == Style.Shard) && prepared.style == Style.Ring == (prepared2.style == Style.Ring);
    }

    private static final class Particle {
        double x;
        double y;
        double z;
        double px;
        double py;
        double pz;
        double vx;
        double vy;
        double vz;
        double age;
        double life;
        double size;
        double angle;
        double rotation;
        double phase;
        double pitch;
        double roll;
        double pitchSpeed;
        double rollSpeed;
        double gravity;
        double drag;
        double turbulence;
        double orbit;
        double orbitCos;
        double orbitSin;
        double radius;
        double thickness;
        double distance;
        double verticalAmplitude;
        double sidewaysAmplitude;
        double motionPhase;
        double motionRate;
        double motionX;
        double motionY;
        double motionZ;
        double nx;
        double ny;
        double nz;
        ParticleEmitter.Contact contact;
        boolean resting;
        int from;
        int to;
        int owner;
        int colorIndex;
        boolean bloom;
        boolean referenceMotion;
        boolean animatedColor;
        double alphaPower;
        Style style;
        ParticleEmitter.SpriteSet spriteSet;
        EffectCurve.Alpha alpha;
        EffectCurve.Scale scale;
        ParticleEmitter.Blend blend;

        private Particle() {
        }
    }

    private static final class Prepared {
        double x;
        double y;
        double z;
        double size;
        double radius;
        double thickness;
        double angle;
        double pitch;
        double roll;
        double flutter;
        double vx;
        double vy;
        double vz;
        double depth;
        double nx;
        double ny;
        double nz;
        int color;
        boolean bloom;
        boolean soft;
        Style style;
        ParticleEmitter.SpriteSet spriteSet;
        ParticleEmitter.Blend blend;

        private Prepared() {
        }
    }

    public static enum Style {

        Spark,
        Glow,
        Circle,
        Star,
        Triangle,
        Streak,
        Textured,
        Ring,
        Diamond,
        Shard,
        Petal,
        Smoke,
        Cash,
        Paper;

    }
}

