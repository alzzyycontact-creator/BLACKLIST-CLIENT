/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.Theme;
import com.blacklist.render.TrailGeometry;
import com.blacklist.render.VisualClock;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.util.math.Vec3d;

public final class TrailEngine {
    private static final int q = 128;
    private static final int A = 32;
    private final Map<Integer, Trail> T = new LinkedHashMap<Integer, Trail>();
    private long L;
    public WidthCurve widthCurve = WidthCurve.TAPER_TAIL;
    public EffectCurve.Alpha alphaCurve = EffectCurve.Alpha.LINEAR;
    public ParticleEmitter.Blend blend = ParticleEmitter.Blend.ALPHA;
    public double lifetime = 1.2;
    public double width = 0.12;
    public boolean glow = true;
    public boolean smoothing = true;
    public boolean core;
    private boolean d;
    public int from = Theme.accent;
    public int to = Theme.secondary;

    public TrailEngine() {
        BlacklistLog.info("Trails", "Ribbon engine initialized: 32 sources, 128 points per source", new Object[0]);
    }

    public boolean hasGlow() {
        for (Trail trail : this.T.values()) {
            if (!(trail.profile == null ? this.glow : trail.profile.glow())) continue;
            return true;
        }
        return false;
    }

    public boolean preparedGlowing() {
        return this.d;
    }

    public boolean isEmpty() {
        return this.T.isEmpty();
    }

    public int sourceCount() {
        return this.T.size();
    }

    public int pointCount() {
        return this.T.values().stream().mapToInt(trail -> trail.size).sum();
    }

    public void clear() {
        this.T.clear();
        this.L = 0L;
        this.d = false;
    }

    public void clear(int n) {
        this.T.remove(n);
    }

    public void tick() {
        ++this.L;
        this.T.values().removeIf(trail -> {
            while (trail.size > 0) {
                double d = this.L - trail.time[trail.head];
                double d2 = trail.profile == null ? this.lifetime : trail.profile.lifetime();
                if (!(d > d2 * 20.0)) break;
                trail.head = (trail.head + 1) % 128;
                --trail.size;
            }
            return trail.size == 0;
        });
    }

    public void sample(int n, Vec3d vec3d) {
        Trail trail = this.T.get(n);
        if (trail == null) {
            if (this.T.size() >= 32) {
                return;
            }
            trail = new Trail();
            this.T.put(n, trail);
        }
        if (trail.size > 0) {
            Vec3d vec3d2 = trail.points[(trail.head + trail.size - 1) % 128];
            double d = vec3d2.squaredDistanceTo(vec3d);
            if (d > 64.0) {
                trail.size = 0;
                trail.head = 0;
            } else if (d < 4.0E-4) {
                return;
            }
        }
        if (trail.size == 128) {
            trail.head = (trail.head + 1) % 128;
            --trail.size;
        }
        int n2 = (trail.head + trail.size++) % 128;
        trail.points[n2] = vec3d;
        trail.time[n2] = this.L;
    }

    public void sample(int n, Vec3d vec3d, Profile profile) {
        this.sample(n, vec3d);
        Trail trail = this.T.get(n);
        if (trail != null) {
            trail.profile = profile;
        }
    }

    public void prepare(Vec3d vec3d, float f) {
        this.d = false;
        double d = VisualClock.time();
        for (Trail trail : this.T.values()) {
            trail.path.clear();
            trail.path.maximumDistanceSquared = 4096.0;
            Profile profile = trail.profile;
            double d2 = profile == null ? this.lifetime : profile.lifetime();
            double d3 = profile == null ? this.width : profile.width();
            int n = profile == null ? this.from : profile.from();
            int n2 = profile == null ? this.to : profile.to();
            boolean bl = profile == null ? this.smoothing : profile.smoothing();
            WidthCurve widthCurve = profile == null ? this.widthCurve : profile.widthCurve();
            EffectCurve.Alpha alpha = profile == null ? this.alphaCurve : profile.alphaCurve();
            trail.preparedBlend = profile == null ? this.blend : profile.blend();
            trail.preparedGlow = profile == null ? this.glow : profile.glow();
            trail.preparedCore = this.core;
            for (int i = 1; i < trail.size; ++i) {
                int n3;
                int n4 = (trail.head + i - 1) % 128;
                int n5 = (trail.head + i) % 128;
                Vec3d vec3d2 = trail.points[n4];
                Vec3d vec3d3 = trail.points[n5];
                if (i == trail.size - 1 && trail.time[n5] == this.L) {
                    vec3d3 = vec3d2.lerp(vec3d3, (double)f);
                }
                double d4 = Math.clamp(1.0 - (double)((float)this.L + f - (float)trail.time[n4]) / (d2 * 20.0), 0.0, 1.0);
                double d5 = Math.clamp(1.0 - (double)((float)this.L + f - (float)trail.time[n5]) / (d2 * 20.0), 0.0, 1.0);
                if (i == 1) {
                    this.x(trail.path, vec3d2, d4, n, n2, alpha, widthCurve, d3, d);
                }
                int n6 = n3 = bl ? 4 : 1;
                if (n3 > 1) {
                    Vec3d vec3d4 = i > 1 ? trail.points[(trail.head + i - 2) % 128] : vec3d2.add(vec3d2.subtract(vec3d3));
                    Vec3d vec3d5 = i < trail.size - 1 ? trail.points[(trail.head + i + 1) % 128] : vec3d3.add(vec3d3.subtract(vec3d2));
                    trail.segment.set(vec3d4, vec3d2, vec3d3, vec3d5);
                }
                for (int j = 1; j <= n3; ++j) {
                    double d6 = (double)j / (double)n3;
                    Vec3d vec3d6 = n3 == 1 ? vec3d3 : trail.segment.at(d6);
                    this.x(trail.path, vec3d6, d4 + (d5 - d4) * d6, n, n2, alpha, widthCurve, d3, d);
                }
            }
            if (widthCurve != WidthCurve.CONSTANT) {
                trail.path.taperTail();
            }
            trail.path.join(vec3d);
            trail.visible = TrailEngine.w(trail.path, vec3d);
            if (!trail.preparedGlow || !trail.visible) continue;
            this.d = true;
        }
    }

    private static boolean w(TrailGeometry.Path path, Vec3d vec3d) {
        for (int i = 1; i < path.size; ++i) {
            if (!(path.points[i - 1].squaredDistanceTo(vec3d) <= 4096.0) || !(path.points[i - 1].squaredDistanceTo(path.points[i]) >= 1.0E-10) || !(path.widths[i - 1] > 0.0) && !(path.widths[i] > 0.0) || path.colors[i - 1] >>> 24 <= 0 && path.colors[i] >>> 24 <= 0) continue;
            return true;
        }
        return false;
    }

    private void x(TrailGeometry.Path path, Vec3d vec3d, double d, int n, int n2, EffectCurve.Alpha alpha, WidthCurve widthCurve, double d2, double d3) {
        int n3 = ColorUtil.fade(ColorUtil.mix(n2, n, d), alpha.at(1.0 - d));
        double d4 = d2 * this.S(d, widthCurve);
        if (this.core) {
            d4 *= (1.0 + 0.075 * Math.sin(vec3d.x * 7.0 + vec3d.y * 3.0 + vec3d.z * 5.0 - d3 * 1.7)) * (1.0 + 0.3 * d);
            n3 = ColorUtil.fade(n3, d * d);
        }
        path.add(vec3d, d4, n3);
    }

    public void render(Render3D render3D, float f, boolean bl) {
        long l = RenderProfiler.begin();
        for (Trail trail : this.T.values()) {
            if (!trail.visible || bl && !trail.preparedGlow) continue;
            render3D.blend(trail.preparedBlend);
            render3D.joinedRibbon(trail.path, trail.preparedCore);
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
        RenderProfiler.end("Trails", l);
    }

    private double S(double d, WidthCurve widthCurve) {
        return switch (widthCurve.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> 1.0;
            case 1 -> d * d;
            case 2 -> Math.sin(Math.PI * d);
            case 3 -> Math.pow(d, 3.0) * 1.4;
        };
    }

    public static enum WidthCurve {

        CONSTANT,
        TAPER_TAIL,
        TAPER_BOTH,
        HEAD_HEAVY;

    }

    private static final class Trail {
        final Vec3d[] points = new Vec3d[128];
        final long[] time = new long[128];
        int head;
        int size;
        Profile profile;
        final TrailGeometry.Path path = new TrailGeometry.Path(512);
        final TrailGeometry.Segment segment = new TrailGeometry.Segment();
        ParticleEmitter.Blend preparedBlend;
        boolean preparedGlow;
        boolean preparedCore;
        boolean visible;

        private Trail() {
        }
    }

    public record Profile(double lifetime, double width, int from, int to, boolean glow, boolean smoothing, ParticleEmitter.Blend blend, WidthCurve widthCurve, EffectCurve.Alpha alphaCurve) {
        public Profile {
            if (!Double.isFinite(lifetime) || lifetime <= 0.0 || !Double.isFinite(width) || width <= 0.0) {
                throw new IllegalArgumentException("Trail lifetime and width must be finite and positive");
            }
            Objects.requireNonNull(blend);
            Objects.requireNonNull(widthCurve);
            Objects.requireNonNull(alphaCurve);
        }
    }
}

