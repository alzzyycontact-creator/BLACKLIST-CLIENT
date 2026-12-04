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
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.Theme;
import com.blacklist.render.TrailEngine;
import com.blacklist.render.TrailGeometry;
import com.blacklist.render.VisualClock;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.util.math.Vec3d;

public final class BodyTrailEngine {
    static final int POINTS = 128;
    static final int SOURCES = 16;
    static final int STRANDS = 8;
    static final int SUBDIVISIONS = 3;
    static final int CAPACITY = 382;
    private final Map<Integer, Source> N = new LinkedHashMap<Integer, Source>();
    private long W;
    private boolean A;
    private ParticleEmitter.Blend i = ParticleEmitter.Blend.ADDITIVE;
    public Style style = Style.AURA;
    public TrailEngine.WidthCurve widthCurve = TrailEngine.WidthCurve.TAPER_TAIL;
    public EffectCurve.Alpha alphaCurve = EffectCurve.Alpha.LINEAR;
    public double lifetime = 1.2;
    public double width = 0.12;
    public boolean glow = true;
    public boolean smoothing = true;
    public int from = Theme.accent;
    public int to = Theme.secondary;

    public BodyTrailEngine() {
        BlacklistLog.info("Trails", "Body trail engine initialized: {} sources, {} points per source", 16, 128);
    }

    public boolean isEmpty() {
        return this.N.isEmpty();
    }

    public int sourceCount() {
        return this.N.size();
    }

    public int pointCount() {
        return this.N.values().stream().mapToInt(source -> source.size).sum();
    }

    public boolean preparedGlowing() {
        return this.A;
    }

    public void clear() {
        this.N.clear();
        this.W = 0L;
        this.A = false;
    }

    public void tick() {
        ++this.W;
        this.N.values().removeIf(source -> {
            while (source.size > 0 && (double)(this.W - source.time[source.head]) > this.lifetime * 20.0) {
                source.head = (source.head + 1) % 128;
                --source.size;
            }
            return source.size == 0;
        });
    }

    public void sample(int n, Vec3d vec3d, double d, double d2) {
        int n2;
        if (!(Double.isFinite(vec3d.x) && Double.isFinite(vec3d.y) && Double.isFinite(vec3d.z) && Double.isFinite(d) && Double.isFinite(d2))) {
            return;
        }
        d = Math.clamp(d, 0.1, 6.0);
        d2 = Math.clamp(d2, 0.1, 4.0);
        Source source = this.N.get(n);
        if (source == null) {
            if (this.N.size() >= 16) {
                return;
            }
            source = new Source();
            this.N.put(n, source);
        }
        double d3 = source.travelled;
        if (source.size > 0) {
            n2 = (source.head + source.size - 1) % 128;
            double d4 = source.points[n2].squaredDistanceTo(vec3d);
            if (d4 > 64.0) {
                source.size = 0;
                source.head = 0;
            } else {
                if (d4 < 4.0E-4 && Math.abs(source.heights[n2] - d) < 0.02) {
                    return;
                }
                d3 += Math.sqrt(d4);
            }
        }
        if (source.size == 128) {
            source.head = (source.head + 1) % 128;
            --source.size;
        }
        n2 = (source.head + source.size++) % 128;
        source.points[n2] = vec3d;
        source.heights[n2] = d;
        source.widths[n2] = d2;
        source.distances[n2] = source.travelled = d3;
        source.time[n2] = this.W;
    }

    public void prepare(Vec3d vec3d, float f) {
        this.A = false;
        this.i = this.style == Style.SILK ? ParticleEmitter.Blend.ALPHA : ParticleEmitter.Blend.ADDITIVE;
        double d = VisualClock.time();
        for (Source source : this.N.values()) {
            source.visible = false;
            source.flares = 0;
            source.strands = 0;
            this.U(source, f);
            if (source.count < 2) continue;
            switch (this.style.ordinal()) {
                case 0: {
                    this.j(source, vec3d, d);
                    break;
                }
                case 1: {
                    this.o(source, vec3d, d);
                    break;
                }
                case 2: {
                    this.X(source, vec3d, d);
                    break;
                }
                case 3: {
                    this.h(source, vec3d, d);
                    break;
                }
                case 4: {
                    this.x(source, vec3d, d);
                }
            }
            for (int i = 0; i < source.strands; ++i) {
                TrailGeometry.Path path = source.paths[i];
                if (this.widthCurve != TrailEngine.WidthCurve.CONSTANT) {
                    path.taperTail();
                }
                path.join(vec3d);
                source.strandVisible[i] = BodyTrailEngine.E(path, vec3d);
                source.visible |= source.strandVisible[i];
            }
            if (!this.glow || !source.visible) continue;
            this.A = true;
        }
    }

    public void render(Render3D render3D, boolean bl) {
        int n;
        if (bl && !this.glow) {
            return;
        }
        long l = RenderProfiler.begin();
        render3D.blend(this.i);
        for (Source source : this.N.values()) {
            if (!source.visible) continue;
            for (n = 0; n < source.strands; ++n) {
                if (!source.strandVisible[n]) continue;
                if (source.soft[n] >= 0.0) {
                    render3D.softRibbon(source.paths[n], source.soft[n]);
                    continue;
                }
                render3D.joinedRibbon(source.paths[n], source.layered[n]);
            }
        }
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        for (Source source : this.N.values()) {
            if (!source.visible) continue;
            for (n = 0; n < source.flares; ++n) {
                Vec3d vec3d = source.flarePoints[n];
                int n2 = source.flareColors[n];
                double d = source.flareSizes[n];
                render3D.particle(vec3d.x, vec3d.y, vec3d.z, d, 0.0, ColorUtil.fade(n2, 0.32), ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
                render3D.particle(vec3d.x, vec3d.y, vec3d.z, d * 0.32, 0.0, ColorUtil.mix(n2, n2 & 0xFF000000 | 0xFFFFFF, 0.7), ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
            }
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
        RenderProfiler.end("Body Trails", l);
    }

    private void U(Source source, float f) {
        int n;
        source.count = 0;
        if (source.size == 0) {
            return;
        }
        int n2 = this.smoothing ? 3 : 1;
        for (int i = 1; i < source.size; ++i) {
            n = (source.head + i - 1) % 128;
            int n3 = (source.head + i) % 128;
            Vec3d vec3d = source.points[n];
            Vec3d vec3d2 = source.points[n3];
            double d = source.heights[n3];
            double d2 = source.widths[n3];
            double d3 = source.distances[n3];
            if (i == source.size - 1 && source.time[n3] == this.W) {
                vec3d2 = vec3d.lerp(vec3d2, (double)f);
                d = source.heights[n] + (d - source.heights[n]) * (double)f;
                d2 = source.widths[n] + (d2 - source.widths[n]) * (double)f;
                d3 = source.distances[n] + (d3 - source.distances[n]) * (double)f;
            }
            double d4 = this.L(source.time[n], f);
            double d5 = this.L(source.time[n3], f);
            if (i == 1) {
                this.w(source, vec3d, source.heights[n], source.widths[n], d4, source.distances[n]);
            }
            if (n2 > 1) {
                Vec3d vec3d3 = i > 1 ? source.points[(source.head + i - 2) % 128] : vec3d.add(vec3d.subtract(vec3d2));
                Vec3d vec3d4 = i < source.size - 1 ? source.points[(source.head + i + 1) % 128] : vec3d2.add(vec3d2.subtract(vec3d));
                source.segment.set(vec3d3, vec3d, vec3d2, vec3d4);
            }
            for (int j = 1; j <= n2; ++j) {
                double d6 = (double)j / (double)n2;
                this.w(source, n2 == 1 ? vec3d2 : source.segment.at(d6), source.heights[n] + (d - source.heights[n]) * d6, source.widths[n] + (d2 - source.widths[n]) * d6, d4 + (d5 - d4) * d6, source.distances[n] + (d3 - source.distances[n]) * d6);
            }
        }
        Vec3d vec3d5 = null;
        for (n = 0; n < source.count; ++n) {
            Vec3d vec3d6 = null;
            Vec3d vec3d7 = source.spine[Math.min(n + 1, source.count - 1)].subtract(source.spine[Math.max(n - 1, 0)]);
            double d = Math.sqrt(vec3d7.x * vec3d7.x + vec3d7.z * vec3d7.z);
            Vec3d vec3d8 = d < 1.0E-6 ? (vec3d5 != null ? vec3d5 : new Vec3d(1.0, 0.0, 0.0)) : (vec3d6 = new Vec3d(-vec3d7.z / d, 0.0, vec3d7.x / d));
            if (vec3d5 != null && vec3d6.dotProduct(vec3d5) < 0.0) {
                vec3d6 = vec3d6.multiply(-1.0);
            }
            source.sides[n] = vec3d5 = vec3d6;
        }
    }

    private void w(Source source, Vec3d vec3d, double d, double d2, double d3, double d4) {
        int n = source.count++;
        source.spine[n] = vec3d;
        source.spineHeights[n] = d;
        source.spineWidths[n] = d2;
        source.fades[n] = d3;
        source.spineDistances[n] = d4;
    }

    private double L(long l, float f) {
        return Math.clamp(1.0 - (double)((float)this.W + f - (float)l) / (this.lifetime * 20.0), 0.0, 1.0);
    }

    private void j(Source source, Vec3d vec3d, double d) {
        this.y(source, vec3d, 4, 0.1, 0.0, 0.0, d, false);
        double[] dArray = new double[]{0.16, 0.52, 0.88};
        for (int i = 0; i < dArray.length; ++i) {
            TrailGeometry.Path path = this.e(source, 0.55, false);
            for (int j = 0; j < source.count; ++j) {
                double d2 = source.fades[j];
                double d3 = source.spineHeights[j];
                double d4 = source.spineDistances[j];
                double d5 = 1.0 - d2;
                double d6 = d3 * dArray[i] + Math.sin(d4 * 2.4 + (double)i * 2.1 - d * 1.6) * 0.09 * d3 * d5;
                double d7 = Math.cos(d4 * 1.8 + (double)i * 1.7 - d * 1.2) * 0.16 * d5;
                int n = ColorUtil.mix(this.Q(d2), ColorUtil.mix(this.from, this.to, 0.5), (double)i * 0.18);
                this.e(path, source, j, d6, d7, this.width * 1.15 * this.M(d2), n, 0.9 * this.alphaCurve.at(1.0 - d2), vec3d);
            }
        }
    }

    private void o(Source source, Vec3d vec3d, double d) {
        this.y(source, vec3d, 6, 0.24, 3.2, 5.0, d, true);
        for (int i = 0; i < 2; ++i) {
            TrailGeometry.Path path = this.e(source, -1.0, true);
            for (int j = 0; j < source.count; ++j) {
                double d2 = source.fades[j];
                double d3 = source.spineHeights[j];
                double d4 = Math.min(1.0, this.M(d2));
                double d5 = i == 0 ? d3 * 0.97 : d3 * 0.04;
                double d6 = d3 * 0.5;
                double d7 = d6 + (d5 - d6) * (0.25 + 0.75 * d4);
                this.e(path, source, j, d7, 0.0, this.width * 0.55 * this.M(d2), this.Q(d2), this.alphaCurve.at(1.0 - d2), vec3d);
            }
        }
    }

    private void X(Source source, Vec3d vec3d, double d) {
        double d2;
        double d3;
        double d4;
        double d5;
        int n;
        double[] dArray;
        double[] dArray2 = dArray = new double[]{-1.0, 0.0, 1.0};
        int n2 = dArray2.length;
        for (n = 0; n < n2; ++n) {
            d5 = dArray2[n];
            TrailGeometry.Path path = this.e(source, 0.0, false);
            for (int i = 0; i < source.count; ++i) {
                d4 = source.fades[i];
                d3 = source.spineHeights[i];
                d2 = d4 * d4;
                this.e(path, source, i, d3 * (0.55 + d5 * 0.32 * d2), 0.0, d3 * 0.42 * d2, this.Q(d4), 0.13 * this.alphaCurve.at(1.0 - d4), vec3d);
            }
        }
        for (int i = 0; i < 2; ++i) {
            TrailGeometry.Path path = this.e(source, -1.0, true);
            for (n = 0; n < source.count; ++n) {
                d5 = source.fades[n];
                double d6 = source.spineHeights[n];
                d4 = source.spineDistances[n];
                d3 = 1.0 - d5;
                d2 = d4 * 3.0 + (double)i * Math.PI - d * 3.0;
                this.e(path, source, n, d6 * 0.55 + Math.cos(d2) * 0.22 * d6 * d3, Math.sin(d2) * 0.3 * d3, this.width * 0.4 * this.M(d5), ColorUtil.mix(this.Q(d5), this.to, 0.3), 0.8 * this.alphaCurve.at(1.0 - d5), vec3d);
            }
        }
        TrailGeometry.Path path = this.e(source, -1.0, true);
        for (n2 = 0; n2 < source.count; ++n2) {
            double d7 = source.fades[n2];
            this.e(path, source, n2, source.spineHeights[n2] * 0.55, 0.0, this.width * 2.2 * this.M(d7), this.Q(d7), (0.4 + 0.6 * d7) * this.alphaCurve.at(1.0 - d7), vec3d);
        }
        n2 = source.count - 1;
        this.L(source, source.spine[n2].add(0.0, source.spineHeights[n2] * 0.55, 0.0), this.from, source.spineHeights[n2] * 0.3, vec3d);
    }

    private void h(Source source, Vec3d vec3d, double d) {
        int n;
        TrailGeometry.Path path = this.e(source, 0.0, false);
        for (n = 0; n < source.count; ++n) {
            double d2 = source.fades[n];
            this.e(path, source, n, source.spineHeights[n] * 0.5, 0.0, source.spineHeights[n] * 0.3 * Math.min(1.0, this.M(d2) + 0.2), this.Q(d2), 0.12 * this.alphaCurve.at(1.0 - d2), vec3d);
        }
        for (n = 0; n < 2; ++n) {
            TrailGeometry.Path path2 = this.e(source, -1.0, true);
            Vec3d vec3d2 = null;
            for (int i = 0; i < source.count; ++i) {
                double d3 = source.fades[i];
                double d4 = source.spineHeights[i];
                double d5 = source.spineDistances[i];
                double d6 = 0.6 + 0.4 * d3;
                double d7 = d5 * 2.4 + (double)n * Math.PI - d * 2.4;
                double d8 = 0.46 * d4 * d6;
                double d9 = Math.max(source.spineWidths[i] * 0.8, 0.45) * d6;
                int n2 = n == 0 ? this.Q(d3) : ColorUtil.mix(this.from, this.to, d3);
                this.e(path2, source, i, d4 * 0.5 + Math.cos(d7) * d8, Math.sin(d7) * d9, this.width * 0.75 * this.M(d3), n2, this.alphaCurve.at(1.0 - d3), vec3d);
                vec3d2 = path2.points[path2.size - 1];
            }
            if (vec3d2 == null) continue;
            this.L(source, vec3d2, n == 0 ? this.from : this.to, 0.16, vec3d);
        }
    }

    private void x(Source source, Vec3d vec3d, double d) {
        this.y(source, vec3d, 4, 0.07, 7.0, 3.0, d, true);
    }

    private void y(Source source, Vec3d vec3d, int n, double d, double d2, double d3, double d4, boolean bl) {
        for (int i = 0; i < n; ++i) {
            TrailGeometry.Path path = this.e(source, 0.0, false);
            double d5 = ((double)i + 0.5) / (double)n;
            double d6 = Math.abs(d5 * 2.0 - 1.0);
            double d7 = bl ? 0.55 + 0.45 * d6 * d6 : 1.0;
            for (int j = 0; j < source.count; ++j) {
                double d8 = source.fades[j];
                double d9 = source.spineHeights[j];
                double d10 = source.spineDistances[j];
                double d11 = 0.3 + 0.7 * Math.min(1.0, this.M(d8));
                double d12 = d9 * 0.5 + (d5 - 0.5) * d9 * d11;
                double d13 = d2 == 0.0 ? 1.0 : 0.7 + 0.3 * Math.sin(d10 * d2 - d4 * d3 + (double)i * 0.9);
                this.e(path, source, j, d12, 0.0, 2.0 * d9 / (double)n * d11, this.Q(d8), d * d7 * d13 * this.alphaCurve.at(1.0 - d8), vec3d);
            }
        }
    }

    private TrailGeometry.Path e(Source source, double d, boolean bl) {
        int n;
        if (source.paths[n = source.strands++] == null) {
            source.paths[n] = new TrailGeometry.Path(382);
        }
        TrailGeometry.Path path = source.paths[n];
        path.clear();
        path.maximumDistanceSquared = 4096.0;
        source.soft[n] = d;
        source.layered[n] = bl;
        return path;
    }

    private void e(TrailGeometry.Path path, Source source, int n, double d, double d2, double d3, int n2, double d4, Vec3d vec3d) {
        Vec3d vec3d2 = source.sides[n];
        Vec3d vec3d3 = source.spine[n];
        Vec3d vec3d4 = new Vec3d(vec3d3.x + vec3d2.x * d2, vec3d3.y + d, vec3d3.z + vec3d2.z * d2);
        path.add(vec3d4, Math.max(0.0, d3), ColorUtil.fade(n2, Math.clamp(d4, 0.0, 1.0) * BodyTrailEngine.nearCamera(vec3d4, vec3d)));
    }

    private void L(Source source, Vec3d vec3d, int n, double d, Vec3d vec3d2) {
        double d2 = BodyTrailEngine.nearCamera(vec3d, vec3d2);
        if (d2 <= 0.0 || source.flares >= source.flarePoints.length) {
            return;
        }
        int n2 = source.flares++;
        source.flarePoints[n2] = vec3d;
        source.flareColors[n2] = ColorUtil.fade(n, d2);
        source.flareSizes[n2] = d;
    }

    static double nearCamera(Vec3d vec3d, Vec3d vec3d2) {
        return EffectCurve.smooth((vec3d.distanceTo(vec3d2) - 0.6) / 1.4);
    }

    private int Q(double d) {
        return ColorUtil.mix(this.to, this.from, d);
    }

    private double M(double d) {
        return switch (this.widthCurve) {
            default -> throw new MatchException(null, null);
            case CONSTANT -> 1.0;
            case TAPER_TAIL -> d * d;
            case TAPER_BOTH -> Math.sin(Math.PI * d);
            case HEAD_HEAVY -> Math.pow(d, 3.0) * 1.4;
        };
    }

    private static boolean E(TrailGeometry.Path path, Vec3d vec3d) {
        for (int i = 1; i < path.size; ++i) {
            if (!(path.points[i - 1].squaredDistanceTo(vec3d) <= path.maximumDistanceSquared) || !(path.points[i - 1].squaredDistanceTo(path.points[i]) >= 1.0E-10) || !(path.widths[i - 1] > 0.0) && !(path.widths[i] > 0.0) || path.colors[i - 1] >>> 24 <= 0 && path.colors[i] >>> 24 <= 0) continue;
            return true;
        }
        return false;
    }

    TrailGeometry.Path preparedStrand(int n, int n2) {
        Source source = this.N.get(n);
        return source == null || n2 >= source.strands ? null : source.paths[n2];
    }

    int preparedStrands(int n) {
        Source source = this.N.get(n);
        return source == null ? 0 : source.strands;
    }

    public static enum Style {

        SILK,
        AURA,
        COMET,
        HELIX,
        STARDUST;

    }

    private static final class Source {
        final Vec3d[] points = new Vec3d[128];
        final double[] heights = new double[128];
        final double[] widths = new double[128];
        final double[] distances = new double[128];
        final long[] time = new long[128];
        int head;
        int size;
        double travelled;
        final Vec3d[] spine = new Vec3d[382];
        final Vec3d[] sides = new Vec3d[382];
        final double[] spineHeights = new double[382];
        final double[] spineWidths = new double[382];
        final double[] fades = new double[382];
        final double[] spineDistances = new double[382];
        int count;
        final TrailGeometry.Segment segment = new TrailGeometry.Segment();
        final TrailGeometry.Path[] paths = new TrailGeometry.Path[8];
        final double[] soft = new double[8];
        final boolean[] layered = new boolean[8];
        final boolean[] strandVisible = new boolean[8];
        int strands;
        final Vec3d[] flarePoints = new Vec3d[2];
        final int[] flareColors = new int[2];
        final double[] flareSizes = new double[2];
        int flares;
        boolean visible;

        private Source() {
        }
    }
}

