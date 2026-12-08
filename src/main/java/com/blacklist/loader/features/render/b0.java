/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.GlyphField
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.Theme
 *  com.blacklist.render.VisualClock
 *  com.blacklist.render.BlacklistVisualGeometry
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.GlyphField;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.blacklist.render.BlacklistVisualGeometry;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;

public final class b0
implements GlyphField {
    private final ArrayList<t> j = new ArrayList();
    private final Random P = new Random(40506L);
    private Object q;
    private Object Y;
    private Vec3d Z;

    public void clear() {
        this.j.clear();
        this.Y = null;
        this.q = null;
        this.Z = null;
    }

    public void tick(Entity entity, Object object, int n2, boolean bl, double d2) {
        Vec3d vec3d = entity.getEntityPos();
        if (this.q != object || this.Y != entity || this.Z != null && vec3d.squaredDistanceTo(this.Z) > 256.0) {
            this.clear();
        }
        this.q = object;
        this.Y = entity;
        this.Z = vec3d;
        double d3 = VisualClock.tickTime();
        this.j.removeIf(t2 -> t2.y(d3));
        int n3 = n2;
        while (this.j.size() > n3) {
            this.j.removeFirst();
        }
        for (int i2 = 0; i2 < 8 && this.j.size() < n3; ++i2) {
            double d4 = Math.toRadians((double)entity.getYaw() + (this.P.nextDouble() - 0.5) * d2 * 1.5);
            int n4 = this.P.nextInt(6, 24);
            Vec3d vec3d2 = new Vec3d((int)vec3d.x - (int)(Math.sin(d4) * (double)n4), (int)vec3d.y + this.P.nextInt(12), (int)vec3d.z + (int)(Math.cos(d4) * (double)n4));
            this.j.add(new t(vec3d2, this.P.nextInt(7, 13), d3, this.P));
        }
        for (t t3 : this.j) {
            t3.M(d3, bl, this.P);
        }
    }

    public boolean glowing(Object object, double d2, boolean bl, String string) {
        if (this.q != object) {
            return false;
        }
        int n2 = 0;
        for (t t2 : this.j) {
            double d3 = t2.Z(d2);
            for (int i2 = 1; i2 < t2.V.size() && d3 > 0.0; ++i2) {
                int n3;
                int n4 = b0.v(string, n2 + i2 * 180, d2, d3 * (0.25 + ((double)i2 - 1.0) / (double)t2.V.size() / 1.75));
                if ((n4 | (n3 = b0.v(string, n2 + (i2 + 1) * 180, d2, d3 * (0.25 + (double)i2 / (double)t2.V.size() / 1.75)))) >>> 24 == 0 || !(t2.V.get(i2 - 1).squaredDistanceTo(b0.d(t2, i2, bl)) >= 1.0E-10)) continue;
                return true;
            }
            ++n2;
        }
        return false;
    }

    private static Vec3d d(t t2, int n2, boolean bl) {
        Vec3d vec3d = t2.V.get(n2);
        return n2 == t2.V.size() - 1 ? t2.V.get(n2 - 1).lerp(vec3d, Math.clamp(1.0 - (double)((float)t2.n - VisualClock.partial() * (float)(bl ? 1 : 2)) / Math.max(1.0, (double)t2.D), 0.0, 1.0)) : vec3d;
    }

    public void render(MatrixStack matrixStack, RenderBatch renderBatch, CameraRenderState cameraRenderState, Object object, double d2, boolean bl, boolean bl2, String string) {
        if (this.q != object) {
            return;
        }
        BlacklistVisualGeometry blacklistVisualGeometry = new BlacklistVisualGeometry(matrixStack, renderBatch, cameraRenderState);
        int n2 = 0;
        for (t t2 : this.j) {
            double d3 = t2.Z(d2);
            double d4 = (0.15 + 2.85 * Math.clamp(1.0 - t2.q.distanceTo(cameraRenderState.pos) / 20.0, 0.0, 1.0)) * 0.008;
            for (int i2 = 1; i2 < t2.V.size(); ++i2) {
                Vec3d vec3d = t2.V.get(i2 - 1);
                Vec3d vec3d2 = b0.d(t2, i2, bl2);
                int n3 = b0.v(string, n2 + i2 * 180, d2, d3 * (0.25 + ((double)i2 - 1.0) / (double)t2.V.size() / 1.75));
                int n4 = b0.v(string, n2 + (i2 + 1) * 180, d2, d3 * (0.25 + (double)i2 / (double)t2.V.size() / 1.75));
                if (!bl) {
                    blacklistVisualGeometry.ribbon(vec3d, vec3d2, d4 * 3.0, ColorUtil.fade((int)n3, (double)0.35), ColorUtil.fade((int)n4, (double)0.35));
                }
                blacklistVisualGeometry.ribbon(vec3d, vec3d2, d4, n3, n4);
                int n5 = ColorUtil.mix((int)n3, (int)(n3 & 0xFF000000 | 0xFFFFFF), (double)0.28);
                int n6 = ColorUtil.mix((int)n4, (int)(n4 & 0xFF000000 | 0xFFFFFF), (double)(i2 == t2.V.size() - 1 ? 0.6 : 0.35));
                blacklistVisualGeometry.ribbon(vec3d, vec3d2, d4 * 0.42, n5, n6);
            }
            ++n2;
        }
    }

    private static int v(String string, int n2, double d2, double d3) {
        int n3 = string.equals("Rainbow") ? ColorUtil.hsv((float)((float)((d2 * 0.1 + (double)n2 / 360.0) % 1.0)), (float)1.0f, (float)1.0f) : (string.equals("Single") ? Theme.accent : ColorUtil.mix((int)Theme.accent, (int)Theme.secondary, (double)(0.5 + 0.5 * Math.sin(d2 * 2.0 + (double)n2 * 0.02))));
        return ColorUtil.alpha((int)n3, (double)d3);
    }

    private static final class t {
        final Vec3d q;
        final ArrayList<Vec3d> V = new ArrayList();
        final double K;
        int M;
        int n;
        int D;
        int B;
        int W;
        double w = Double.NaN;

        t(Vec3d vec3d, int n2, double d2, Random random) {
            this.q = vec3d;
            this.M = n2;
            this.K = d2;
            this.V.add(vec3d);
            this.B = random.nextInt(4) * 90;
            this.W = random.nextInt(-1, 2) * 90;
        }

        void M(double d2, boolean bl, Random random) {
            int n2;
            if (this.M == 0) {
                if (Double.isNaN(this.w)) {
                    this.w = d2;
                }
                return;
            }
            if (this.n > 0) {
                this.n = Math.max(0, this.n - (bl ? 1 : 2));
                return;
            }
            int n3 = this.B;
            int n4 = this.W;
            for (n2 = 0; n2 < 150 && Math.abs(this.W - n4) != 90; ++n2) {
                this.W = random.nextInt(-2, 2) * 90;
            }
            for (n2 = 0; n2 < 5 && Math.abs(this.B - n3) != 90; ++n2) {
                this.B = random.nextInt(4) * 90;
            }
            this.n = this.D = random.nextInt(3);
            n2 = Math.max(1, this.n);
            Vec3d vec3d = this.V.getLast();
            this.V.add(vec3d.add(this.W == 0 ? (double)Math.round(-Math.sin(Math.toRadians(this.B)) * (double)n2) : 0.0, Math.round(Math.sin(Math.toRadians(this.W)) * (double)n2), this.W == 0 ? (double)Math.round(Math.cos(Math.toRadians(this.B)) * (double)n2) : 0.0));
            --this.M;
        }

        double Z(double d2) {
            return Double.isNaN(this.w) ? Math.clamp((d2 - this.K) / 0.6, 0.0, 1.0) : Math.clamp(1.0 - (d2 - this.w) / 0.4, 0.0, 1.0);
        }

        boolean y(double d2) {
            return !Double.isNaN(this.w) && d2 - this.w >= 0.4 || d2 - this.K > 5.0;
        }
    }
}

