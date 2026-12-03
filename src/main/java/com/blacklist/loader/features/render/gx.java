/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.JumpEffects
 *  com.blacklist.loader.JumpEffects$Options
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.PreparedRenderType
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.StagedVertexBuffer$ExecuteInfo
 *  com.blacklist.render.Theme
 *  com.blacklist.render.VisualClock
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.JumpEffects;
import com.blacklist.loader.features.render.bg;
import com.blacklist.loader.features.render.gz;
import com.blacklist.loader.features.render.ri;
import com.blacklist.loader.features.render.w0;
import com.blacklist.loader.features.render.wa;
import com.blacklist.loader.features.render.we;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.Render3D;
import com.blacklist.render.StagedVertexBuffer;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.network.ClientPlayerEntity;

public final class gx
implements JumpEffects {
    private final wa.v R = new wa.v();
    private final ArrayList<Particle> g = new ArrayList();
    private p A;
    private final ri p = new ri();
    private final w0 n = new w0();
    private Object y;
    private Object b;

    private static boolean p(JumpEffects.Options options) {
        return options.mode().equals("Terrain") || options.mode().equals("Star of David");
    }

    public void clearEffects() {
        this.n.clear();
        this.R.clear();
        this.A = null;
        for (Particle particle : this.g) {
            particle.markDead();
        }
        this.g.clear();
        bg.close();
    }

    public void clear() {
        this.p.clear();
        this.clearEffects();
        this.b = null;
        this.y = null;
    }

    public void prepare(JumpEffects.Options options, boolean bl) {
        this.A = null;
        int n2 = wa.r(options.mode());
        if (!bl || n2 < 0 || this.R.g().isEmpty()) {
            return;
        }
        this.A = new p(n2, options.circleColor(), options.circleSize(), options.circleDuration(), options.circleWalls(), (float)options.glow(), VisualClock.time());
        bg.y(options.circleColor2());
    }

    private ri.h u(ClientWorld clientWorld, ClientPlayerEntity clientPlayerEntity, boolean bl) {
        if (this.y != clientWorld || this.b != clientPlayerEntity) {
            this.clear();
            this.y = clientWorld;
            this.b = clientPlayerEntity;
        }
        return new ri.h(this.y, clientPlayerEntity, clientPlayerEntity.getEntityPos(), clientPlayerEntity.isOnGround(), bl);
    }

    public void groundJump(JumpEffects.Options options, ClientWorld clientWorld, ClientPlayerEntity clientPlayerEntity, boolean bl) {
        this.m(options, clientPlayerEntity, this.p.D(this.u(clientWorld, clientPlayerEntity, bl)));
    }

    public void afterMovement(JumpEffects.Options options, ClientWorld clientWorld, ClientPlayerEntity clientPlayerEntity, boolean bl) {
        this.n.n(VisualClock.tickTime());
        this.R.Z(VisualClock.tickTime(), options.circleDuration());
        this.g.removeIf(particle -> !particle.isAlive());
        this.m(options, clientPlayerEntity, this.p.g(this.u(clientWorld, clientPlayerEntity, bl)));
    }

    private void m(JumpEffects.Options options, ClientPlayerEntity clientPlayerEntity, ri.e e2) {
        if (!ri.g(options.trigger(), e2.d())) {
            return;
        }
        if (!gx.p(options)) {
            if (options.sprinting() && !clientPlayerEntity.isSprinting()) {
                return;
            }
            int n2 = wa.r(options.mode());
            if (n2 >= 0) {
                this.R.C(new wa.e(e2.m(), VisualClock.tickTime(), ThreadLocalRandom.current().nextFloat()));
            } else {
                ParticleEffect particleEffect = wa.E(options.mode());
                if (particleEffect == null) {
                    return;
                }
                for (Vec3d vec3d : wa.F(e2.m(), options.particleRadius(), options.points())) {
                    Particle particle;
                    if (this.g.size() == 384) {
                        this.g.removeFirst().markDead();
                    }
                    if ((particle = MinecraftClient.getInstance().particleManager.addParticle(particleEffect, vec3d.x, vec3d.y, vec3d.z, 0.0, 0.02, 0.0)) == null) continue;
                    this.g.add(particle);
                }
            }
            return;
        }
        w0.h h2 = this.U(options, e2.m(), VisualClock.tickTime(), options.mode().equals("Terrain") ? gx.w(clientPlayerEntity, e2.m().y) : null);
        if (h2 != null) {
            this.n.g(h2);
        }
    }

    public w0.h U(JumpEffects.Options options, Vec3d vec3d, double d2, gz.d d3) {
        List<gz.r> list;
        if (!gx.p(options)) {
            return null;
        }
        boolean bl = options.mode().equals("Star of David");
        List<gz.r> list2 = list = bl ? we.i : gz.z(vec3d, options.radius(), d3);
        if (list.isEmpty()) {
            return null;
        }
        int n2 = options.theme().equals("Theme") ? Theme.accent : (options.theme().equals("White") ? -1 : options.color());
        int n3 = options.theme().equals("Theme") ? Theme.secondary : n2;
        return new w0.h(vec3d, d2, options.radius(), options.duration(), options.wave(), options.thickness(), n2, n3, options.opacity(), options.glow(), list, bl ? w0.z.g : w0.z.m);
    }

    private static gz.d w(ClientPlayerEntity clientPlayerEntity, double d2) {
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        ShapeContext shapeContext = ShapeContext.of(clientPlayerEntity);
        return (n2, n3) -> {
            ArrayList<Box> arrayList = new ArrayList<Box>();
            int n4 = (int)Math.floor(d2);
            for (int i2 = n4 - 3; i2 <= n4 + 3; ++i2) {
                BlockState blockState;
                BlockPos blockPos = new BlockPos(n2, i2, n3);
                if (!clientWorld.isChunkLoaded(blockPos) || !(blockState = clientWorld.getBlockState(blockPos)).getFluidState().isEmpty()) continue;
                for (Box box : blockState.getCollisionShape(clientWorld, blockPos, shapeContext).getBoundingBoxes()) {
                    arrayList.add(box.offset(n2, i2, n3));
                    if (arrayList.size() <= 32) continue;
                    return arrayList;
                }
            }
            return arrayList;
        };
    }

    public boolean glowing() {
        return this.A != null && this.A.K() > 0.0f || this.n.C().stream().anyMatch(h2 -> h2.Q() > 0.0);
    }

    public void render(Render3D render3D, boolean bl) {
        if (this.A != null) {
            float f2;
            p p2 = this.A;
            float f3 = f2 = bl ? Math.clamp(p2.K() * 0.2f, 0.0f, 1.0f) : 1.0f;
            if (f2 > 0.0f) {
                for (wa.e record : this.R.g()) {
                    float f4 = (float)((p2.p() - record.k()) / p2.S());
                    if (!(f4 >= 0.0f) || !(f4 < 1.0f)) continue;
                    render3D.jumpCircle(record.Y(), p2.size(), f4, record.W(), p2.b(), p2.v(), p2.I(), f2);
                }
            }
        }
        render3D.blend(ParticleEmitter.Blend.ADDITIVE);
        double d2 = VisualClock.time();
        for (w0.h h2 : this.n.C()) {
            if (bl && h2.Q() <= 0.0) continue;
            double d3 = Math.clamp((d2 - h2.t()) / h2.e(), 0.0, 1.0);
            int n2 = ColorUtil.mix((int)h2.i(), (int)h2.M(), (double)d3);
            boolean bl2 = h2.V() == w0.z.g;
            double d4 = bl2 ? w0.m(h2, d2) : 1.0;
            for (gz.r r10 : h2.n()) {
                double d5 = (bl2 ? w0.Z(h2, d2) : w0.r(h2, r10.C(), d2)) * h2.d();
                if (d5 < 0.003) continue;
                Vec3d vec3d = r10.U();
                Vec3d vec3d2 = r10.e();
                double d6 = vec3d.x;
                double d7 = vec3d.y;
                double d8 = vec3d.z;
                double d9 = vec3d2.x;
                double d10 = vec3d2.y;
                double d11 = vec3d2.z;
                if (bl2) {
                    d6 = we.g(h2.g().x, d6, d4);
                    d8 = we.g(h2.g().z, d8, d4);
                    d9 = we.g(h2.g().x, d9, d4);
                    d11 = we.g(h2.g().z, d11, d4);
                    d7 = d10 = h2.g().y + 0.012;
                }
                gx.t(render3D, h2, bl, n2, d5, d6, d7, d8, d9, d10, d11);
            }
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
    }

    private static void t(Render3D render3D, w0.h h2, boolean bl, int n2, double d2, double d3, double d4, double d5, double d6, double d7, double d8) {
        if (bl) {
            int n3 = ColorUtil.fade((int)n2, (double)(d2 * h2.Q() * 0.2));
            render3D.ribbon(d3, d4, d5, d6, d7, d8, h2.R() * 2.0, h2.R() * 2.0, n3, n3);
        } else {
            int n4;
            for (n4 = 0; n4 < 3 && h2.Q() > 0.0; ++n4) {
                double d9 = h2.R() * (2.0 + (double)n4 * 1.5);
                int n5 = ColorUtil.fade((int)n2, (double)(d2 * h2.Q() * 0.065 / (double)(n4 + 1)));
                render3D.ribbon(d3, d4, d5, d6, d7, d8, d9, d9, n5, n5);
            }
            n4 = ColorUtil.fade((int)ColorUtil.mix((int)n2, (int)(n2 & 0xFF000000 | 0xFFFFFF), (double)0.4), (double)d2);
            render3D.ribbon(d3, d4, d5, d6, d7, d8, h2.R(), h2.R(), n4, n4);
        }
    }

    public RenderLayer circleType(int n2, boolean bl) {
        return bg.G(n2, bl);
    }

    public boolean drawCircle(PreparedRenderType preparedRenderType, StagedVertexBuffer.ExecuteInfo executeInfo) {
        return bg.F(preparedRenderType, executeInfo);
    }

    private static final class p {
        private final int K;
        private final int L;
        private final double z;
        private final double Z;
        private final boolean I;
        private final float j;
        private final double M;

        private p(int n2, int n3, double d2, double d3, boolean bl, float f2, double d4) {
            this.K = n2;
            this.L = n3;
            this.z = d2;
            this.Z = d3;
            this.I = bl;
            this.j = f2;
            this.M = d4;
        }




        public int v() {
            return this.K;
        }

        public int b() {
            return this.L;
        }

        public double size() {
            return this.z;
        }

        public double S() {
            return this.Z;
        }

        public boolean I() {
            return this.I;
        }

        public float K() {
            return this.j;
        }

        public double p() {
            return this.M;
        }
    }
}

