/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CometTrails
 *  com.blacklist.loader.CometTrails$Comets
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.ParticleEngine$Style
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.TrailGeometry$Path
 *  com.blacklist.render.VisualClock
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.CometTrails;
import com.blacklist.loader.features.render.ga;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.ParticleEngine;
import com.blacklist.render.Render3D;
import com.blacklist.render.TrailGeometry;
import com.blacklist.render.VisualClock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class rp
implements CometTrails {
    private final ga J = new ga();
    private final TrailGeometry.Path[] g = new TrailGeometry.Path[3];
    private final Vec3d[] H = new Vec3d[3];
    private Object C;
    private Object h;
    private Vec3d V;
    private Vec3d U;
    private double y;
    private double n;
    private double c;
    private double r;
    private double Z;
    private double p;
    private int P;
    private int m;
    private boolean W;
    private boolean B;

    public rp() {
        for (int i2 = 0; i2 < this.g.length; ++i2) {
            this.g[i2] = new TrailGeometry.Path(257);
        }
    }

    public void clear() {
        this.J.clear();
        this.h = null;
        this.C = null;
        this.U = null;
        this.V = null;
        this.W = false;
    }

    public void prepare(CometTrails.Comets comets, float f2) {
        boolean bl;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (comets == null || clientPlayerEntity == null || !clientPlayerEntity.isAlive() || clientPlayerEntity.isInvisible() || clientPlayerEntity.isSpectator()) {
            this.clear();
            return;
        }
        Vec3d vec3d = clientPlayerEntity.getEntityPos();
        boolean bl2 = bl = this.C != clientPlayerEntity || this.h != minecraftClient.world || this.V != null && this.V.squaredDistanceTo(vec3d) > 64.0;
        if (bl) {
            this.clear();
        }
        this.C = clientPlayerEntity;
        this.h = minecraftClient.world;
        this.V = vec3d;
        this.U = clientPlayerEntity.getLerpedPos(f2).squaredDistanceTo(vec3d) > 64.0 ? vec3d : clientPlayerEntity.getLerpedPos(f2);
        this.n = clientPlayerEntity.getHeight();
        this.c = ga.y(comets.size(), this.n);
        this.r = comets.trail();
        this.Z = comets.glow();
        this.B = comets.bloom();
        this.P = comets.head();
        this.m = comets.tail();
        this.y = VisualClock.time();
        double d2 = Math.max(comets.radius(), (double)clientPlayerEntity.getWidth() * 0.71 + this.c);
        this.J.U(this.y, comets.speed(), d2, this.r);
        this.p = this.J.I(this.y);
        Vec3d vec3d2 = minecraftClient.gameRenderer.getCamera().getCameraPos();
        for (int i2 = 0; i2 < 3; ++i2) {
            TrailGeometry.Path path = this.g[i2];
            path.clear();
            Vec3d vec3d3 = this.H[i2] = ga.H(this.J.j(i2), this.U, this.n, this.c);
            for (int i3 = 0; i3 <= this.J.size(); ++i3) {
                Vec3d vec3d4 = i3 == this.J.size() ? vec3d3 : ga.H(this.J.I(i2, i3), this.U, this.n, this.c);
                double d3 = i3 == this.J.size() ? 1.0 : Math.clamp(1.0 - (this.y - this.J.C(i3)) / this.r, 0.0, 1.0);
                path.add(vec3d4, this.c * 1.4 * d3 * d3, ColorUtil.fade((int)ColorUtil.mix((int)this.m, (int)this.P, (double)d3), (double)(d3 * d3 * this.Z * this.p)));
            }
            path.taperTail();
            path.join(vec3d2);
        }
        this.W = true;
    }

    public boolean glowing() {
        return this.W && this.B;
    }

    public void render(Render3D render3D, boolean bl) {
        if (!this.W || bl && !this.B) {
            return;
        }
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        for (int i2 = 0; i2 < 3; ++i2) {
            Vec3d vec3d = this.H[i2];
            render3D.joinedRibbon(this.g[i2], true);
            render3D.particle(vec3d.x, vec3d.y, vec3d.z, this.c * 2.2, 0.0, ColorUtil.fade((int)this.P, (double)(0.35 * this.Z * this.p)), ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
            render3D.particle(vec3d.x, vec3d.y, vec3d.z, this.c, 0.0, ColorUtil.fade((int)this.P, (double)(0.9 * this.p)), ParticleEngine.Style.Circle, 0.0, 0.0, 0.0);
            render3D.particle(vec3d.x, vec3d.y, vec3d.z, this.c * 0.55, 0.0, ColorUtil.fade((int)ColorUtil.mix((int)this.P, (int)(this.P & 0xFF000000 | 0xFFFFFF), (double)0.8), (double)this.p), ParticleEngine.Style.Glow, 0.0, 0.0, 0.0);
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
    }
}

