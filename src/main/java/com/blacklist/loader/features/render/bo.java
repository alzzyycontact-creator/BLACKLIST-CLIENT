/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.PearlField
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.EffectCurve
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.Theme
 *  com.blacklist.render.VisualClock
 *  com.blacklist.render.BlacklistVisualGeometry
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.PearlField;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.EffectCurve;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.blacklist.render.BlacklistVisualGeometry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;

public final class bo
implements PearlField {
    private final HashMap<Integer, EnderPearlEntity> I = new HashMap();
    private final ArrayList<f> o = new ArrayList();
    private final Random W = new Random();
    private Object O;
    private Object u;
    private Vec3d A;
    private int w;

    public void clear() {
        this.I.clear();
        this.o.clear();
        this.u = null;
        this.O = null;
        this.A = null;
        this.w = 0;
    }

    public void tick(Entity entity, ClientWorld clientWorld, int n2, double d2, double d3, double d4) {
        Vec3d vec3d = entity.getEntityPos();
        if (this.O != clientWorld || this.u != entity || this.A != null && vec3d.squaredDistanceTo(this.A) > 256.0) {
            this.clear();
        }
        this.O = clientWorld;
        this.u = entity;
        this.A = vec3d;
        double d5 = VisualClock.tickTime();
        this.I.entrySet().removeIf(entry -> clientWorld.getEntityById((Integer)entry.getKey()) != entry.getValue() || ((EnderPearlEntity)entry.getValue()).isRemoved());
        HashSet<Integer> hashSet = new HashSet<Integer>();
        int n3 = 0;
        for (Entity entity2 : clientWorld.getEntities()) {
            EnderPearlEntity enderPearlEntity;
            if (!(entity2 instanceof EnderPearlEntity) || (enderPearlEntity = (EnderPearlEntity)entity2).isRemoved() || enderPearlEntity.squaredDistanceTo(entity) > 16384.0) continue;
            if (++n3 > 32) break;
            hashSet.add(enderPearlEntity.getId());
            if (this.I.get(enderPearlEntity.getId()) == enderPearlEntity) {
                for (int i2 = 0; i2 < n2 && this.o.size() < 4096; ++i2) {
                    this.o.add(new f(enderPearlEntity.getEntityPos(), new Vec3d((this.W.nextDouble() * 2.0 - 1.0) * d2, (this.W.nextDouble() * 2.0 - 1.0) * d2 * 0.25, (this.W.nextDouble() * 2.0 - 1.0) * d2), d3, d5, this.w++));
                }
            }
            if (this.I.size() >= 32 && !this.I.containsKey(enderPearlEntity.getId())) continue;
            this.I.put(enderPearlEntity.getId(), enderPearlEntity);
        }
        this.I.keySet().retainAll(hashSet);
        this.o.removeIf(f2 -> f2.T(d5, d4));
    }

    public boolean glowing(Object object, double d2, double d3, double d4, boolean bl, int n2) {
        if (this.O != object) {
            return false;
        }
        for (f f2 : this.o) {
            double d5 = bo.W(f2, d2, d3, d4);
            if (!(d5 >= 0.001) || ColorUtil.fade((int)bo.g(f2, d2, bl, n2), (double)d5) >>> 24 == 0) continue;
            return true;
        }
        return false;
    }

    private static double W(f f2, double d2, double d3, double d4) {
        double d5 = Math.clamp((d2 - f2.x) / d3, 0.0, 1.0);
        return Math.pow(1.0 - d5, d4);
    }

    private static int g(f f2, double d2, boolean bl, int n2) {
        return bl ? ColorUtil.mix((int)Theme.accent, (int)Theme.secondary, (double)(0.5 + 0.5 * Math.sin(d2 * 2.0 + (double)f2.b * 0.04))) : n2;
    }

    public void render(MatrixStack matrixStack, RenderBatch renderBatch, CameraRenderState cameraRenderState, Object object, double d2, double d3, double d4, double d5, boolean bl, int n2) {
        if (this.O != object) {
            return;
        }
        BlacklistVisualGeometry blacklistVisualGeometry = new BlacklistVisualGeometry(matrixStack, renderBatch, cameraRenderState);
        for (f f2 : this.o) {
            double d6 = bo.W(f2, d2, d4, d5);
            if (d6 < 0.001) continue;
            Vec3d vec3d = f2.Y.lerp(f2.T, VisualClock.partial());
            int n3 = bo.g(f2, d2, bl, n2);
            double d7 = Math.clamp((d2 - f2.x) / d4, 0.0, 1.0);
            n3 = ColorUtil.mix((int)n3, (int)(n3 & 0xFF000000 | 0xFFFFFF), (double)(0.22 * Math.pow(1.0 - d7, 4.0)));
            blacklistVisualGeometry.pearl(vec3d, bo.Q(d3, d7, f2.b), ColorUtil.fade((int)n3, (double)d6));
        }
    }

    public static double Q(double d2, double d3, int n2) {
        int n3 = n2 * -1640531527;
        n3 ^= n3 >>> 16;
        double d4 = 0.74 + 0.26 * (double)(n3 >>> 8 & 0xFFFF) / 65535.0;
        return d2 * d4 * (1.0 - 0.55 * EffectCurve.smooth((double)d3));
    }

    private static final class f {
        Vec3d T;
        Vec3d Y;
        Vec3d t;
        final double C;
        final double x;
        final int b;

        f(Vec3d vec3d, Vec3d vec3d2, double d2, double d3, int n2) {
            this.T = this.Y = vec3d;
            this.t = vec3d2;
            this.C = d2;
            this.x = d3;
            this.b = n2;
        }

        boolean T(double d2, double d3) {
            this.Y = this.T;
            this.T = this.T.add(this.t);
            this.t = this.t.add(0.0, -this.C, 0.0).multiply(0.96);
            return d2 - this.x >= d3;
        }
    }
}

