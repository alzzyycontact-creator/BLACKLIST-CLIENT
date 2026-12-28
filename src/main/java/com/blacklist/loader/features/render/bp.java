/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.Headwear
 *  com.blacklist.loader.Headwear$Accessory
 *  com.blacklist.loader.Headwear$Band
 *  com.blacklist.loader.Headwear$HornStyle
 *  com.blacklist.loader.Headwear$MenuWearer
 *  com.blacklist.loader.Headwear$Model
 *  com.blacklist.loader.Headwear$Wardrobe
 *  com.blacklist.loader.MenuPicture
 *  com.blacklist.loader.MenuPicture$Native
 *  com.blacklist.loader.MenuPicture$Stage
 *  com.blacklist.module.modules.render.ChinaHat$HornLook
 *  com.blacklist.module.modules.render.ChinaHat$Preview
 *  com.blacklist.render.BitcoinRenderer
 *  com.blacklist.render.BitcoinRenderer$Coin
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.GeometrySink
 *  com.blacklist.render.ModelVisualRenderer
 *  com.blacklist.render.ParticleEmitter$Blend
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.VisualClock
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.Headwear;
import com.blacklist.loader.MenuPicture;
import com.blacklist.loader.features.render.g7;
import com.blacklist.loader.features.render.g8;
import com.blacklist.loader.features.render.gg;
import com.blacklist.loader.features.render.gh;
import com.blacklist.loader.features.render.gi;
import com.blacklist.loader.features.render.gs;
import com.blacklist.loader.features.render.wb;
import com.blacklist.loader.features.render.wf;
import com.blacklist.loader.features.render.wq;
import com.blacklist.loader.features.render.z;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.render.BitcoinRenderer;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.GeometrySink;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.ParticleEmitter;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.VisualClock;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class bp
implements Headwear {
    private final List<g> U = new ArrayList<g>();
    private List<f> t = List.of();
    private ClientWorld d;
    private final Map<Integer, wf> W = new HashMap<Integer, wf>();
    private final Map<Integer, g7> Z = new HashMap<Integer, g7>();
    private final Set<Integer> k = new HashSet<Integer>();
    private long p;
    private long K = -1L;
    private static final double[] M = new double[65];
    private static final double[] F = new double[65];

    public void clear() {
        this.t = List.of();
        this.d = null;
        this.W.clear();
        this.Z.clear();
        this.K = -1L;
        this.k.clear();
        this.U.clear();
    }

    public boolean hooded(int n2) {
        return this.k.contains(n2);
    }

    public void prepare(Headwear.Wardrobe wardrobe, float f2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.d != null && this.d != minecraftClient.world) {
            this.W.clear();
            this.Z.clear();
        }
        this.t = List.of();
        this.d = null;
        this.K = -1L;
        this.k.clear();
        if (wardrobe == null) {
            this.W.clear();
            this.Z.clear();
            return;
        }
        ArrayList<f> arrayList = new ArrayList<f>();
        List<Headwear.Accessory> list = wardrobe.accessories();
        wq.r r10 = wardrobe.horns() != null ? wq.y() : null;
        ChinaHat.HornLook hornLook = r10 == null ? null : wardrobe.horns();
        boolean bl = wardrobe.dominus() && wb.V() != null;
        ArrayList<g8> arrayList2 = new ArrayList<g8>(wardrobe.models().size());
        for (Headwear.Model model : wardrobe.models()) {
            g8 g82 = g8.W(model);
            if (g82.C() == null) continue;
            arrayList2.add(g82);
        }
        Headwear.Band band = wardrobe.headband();
        int n3 = list.size() + (r10 != null ? 1 : 0) + (bl ? 1 : 0) + arrayList2.size() + (wardrobe.cap() ? 1 : 0) + (band != null ? 1 : 0);
        int n4 = 0;
        for (AbstractClientPlayerEntity abstractClientPlayerEntity : minecraftClient.world.getPlayers()) {
            Object object;
            boolean bl2;
            if (abstractClientPlayerEntity != minecraftClient.player ? !wardrobe.operational() || !wardrobe.others() : !wardrobe.operational() || !wardrobe.self() || minecraftClient.options.getPerspective().isFirstPerson()) continue;
            if (!wardrobe.enabled()) continue;
            int n5 = ColorUtil.alpha((int)wardrobe.coneTop(), (double)wardrobe.coneOpacity());
            int n6 = ColorUtil.alpha((int)wardrobe.coneRim(), (double)wardrobe.coneOpacity());
            if (!abstractClientPlayerEntity.isAlive() || abstractClientPlayerEntity.isInvisible() || abstractClientPlayerEntity.isSpectator() || abstractClientPlayerEntity.isSwimming() || abstractClientPlayerEntity.isGliding() || abstractClientPlayerEntity.isCrawling() || abstractClientPlayerEntity.isSleeping() || abstractClientPlayerEntity.squaredDistanceTo(minecraftClient.player) > 2304.0) continue;
            boolean bl3 = bl2 = n3 > 0 && (abstractClientPlayerEntity == minecraftClient.player || n4 + n3 <= 16);
            if (!bl2 && !wardrobe.cone()) continue;
            if (bl2 && abstractClientPlayerEntity != minecraftClient.player) {
                n4 += n3;
            }
            EntityRenderState entityRenderState = ModelVisualRenderer.snapshot((Entity)abstractClientPlayerEntity, (float)f2);
            double d2 = 0.28 + 0.72 * (double)minecraftClient.world.getBaseLightLevel(BlockPos.ofFloored(abstractClientPlayerEntity.getCameraPosVec(f2)), minecraftClient.world.getAmbientDarkness()) / 15.0;
            if (bl2) {
                if (r10 != null) {
                    object = this.W.computeIfAbsent(abstractClientPlayerEntity.getId(), n2 -> new wf(n2.intValue()));
                    arrayList.add(new f(false, null, entityRenderState, wardrobe.accessorySize(), 0.0, 0.0, -1, 0, false, null, hornLook, (wf)object, false, d2));
                }
                if (bl) {
                    arrayList.add(new f(false, null, entityRenderState, wardrobe.accessorySize(), 0.0, 0.0, wardrobe.dominusTint(), 0, false, null, null, null, true, d2));
                    this.k.add(abstractClientPlayerEntity.getId());
                }
                for (g8 g83 : arrayList2) {
                    arrayList.add(new f(false, null, entityRenderState, wardrobe.accessorySize(), 0.0, 0.0, -1, 0, false, null, null, null, false, d2, g83));
                    if (!g83.C.hood) continue;
                    this.k.add(abstractClientPlayerEntity.getId());
                }
                if (band != null) {
                    object = this.Z.computeIfAbsent(abstractClientPlayerEntity.getId(), n2 -> new g7());
                    arrayList.add(new f(false, null, entityRenderState, gs.V, 0.0, 0.0, -1, 0, false, null, null, null, false, d2, null, band, (g7)object));
                }
                for (Headwear.Accessory accessory : list) {
                    arrayList.add(new f(false, null, entityRenderState, wardrobe.accessorySize(), 0.0, 0.0, wardrobe.accessoryColor(), 0, false, accessory, null, null, false, d2));
                }
                if (wardrobe.cap()) {
                    arrayList.add(new f(true, null, entityRenderState, wardrobe.capRadius(), wardrobe.capHeight(), wardrobe.capOffset(), wardrobe.capColor(), wardrobe.capStar(), wardrobe.outline(), d2));
                }
            }
            if (!wardrobe.cone()) continue;
            object = abstractClientPlayerEntity.getLerpedPos(f2).add(0.0, (double)abstractClientPlayerEntity.getHeight() + wardrobe.coneOffset(), 0.0);
            arrayList.add(new f(false, (Vec3d)object, entityRenderState, wardrobe.coneRadius(), wardrobe.coneHeight(), wardrobe.coneOffset(), n5, n6, wardrobe.outline(), d2));
        }
        this.d = minecraftClient.world;
        this.t = List.copyOf(arrayList);
        this.W.values().removeIf(wf2 -> arrayList.stream().noneMatch(f22d -> f22d.H == wf2));
        this.Z.values().removeIf(g72 -> arrayList.stream().noneMatch(f22d -> f22d.Z == g72));
    }

    public void render(Render3D render3D, Object object) {
        ++this.p;
        this.U.clear();
        if (this.d != object) {
            return;
        }
        render3D.blend(ParticleEmitter.Blend.ALPHA);
        double d2 = VisualClock.time();
        for (f f2 : this.t) {
            if (f2.S != null) {
                if (f2.f == null) continue;
                bp.e(render3D, f2.f, f2.S, f2.Z, f2.z, d2);
                continue;
            }
            if (f2.L) {
                if (f2.f == null) continue;
                bp.i(render3D, f2.f, f2.N, f2.l);
                continue;
            }
            if (f2.t != null) {
                if (f2.f == null) continue;
                bp.G(render3D, f2.f, f2.t, f2.N);
                continue;
            }
            if (f2.R != null) {
                Matrix4f matrix4f;
                if (!wq.k(f2.R.style(), f2.R.horn(), f2.R.fire(), f2.R.core())) continue;
                Matrix4f matrix4f2 = matrix4f = f2.f == null ? null : bp.g(render3D, f2.f, f2.R.style(), f2.N);
                if (matrix4f == null) continue;
                f2.H.n.set((Matrix4fc)matrix4f);
                f2.H.C = this.K = this.p;
                continue;
            }
            if (f2.Y != null) {
                double d3;
                Matrix4f matrix4f;
                if (f2.f == null || (matrix4f = bp.z(render3D, f2.f, f2.Y, f2.N, d3 = (double)(f2.l >>> 24) / 255.0, f2.z, d2)) == null || f2.Y != Headwear.Accessory.HALO) continue;
                this.U.add(new g(matrix4f, f2.N, d3));
                this.K = this.p;
                continue;
            }
            if (f2.m && f2.f != null) {
                bp.b(render3D, f2.f, f2.N, f2.B, f2.y, f2.l, f2.n, f2.K, f2.z);
                continue;
            }
            if (f2.m) continue;
            bp.u(render3D, f2.f, f2.v, f2.N, f2.B, f2.y, f2.l, f2.n, f2.K);
        }
        for (f f2 : this.t) {
            if (f2.H == null || f2.H.C != this.p) continue;
            bp.C(render3D, f2.H, f2.H.n, f2.N, f2.R, d2);
        }
    }

    public boolean glowing(Object object) {
        return this.d == object && this.K == this.p;
    }

    public void renderGlow(Render3D render3D) {
        double d2 = VisualClock.time();
        for (g record : this.U) {
            gg.M((GeometrySink)render3D, record.A, record.i, record.D, d2);
        }
        for (f f2 : this.t) {
            if (f2.H == null || f2.H.C != this.p) continue;
            bp.f(render3D, f2.H.n, f2.R.style(), f2.N);
        }
        for (f f3 : this.t) {
            if (f3.H == null || f3.H.C != this.p) continue;
            bp.q(render3D, f3.H, true, f3.R, 0.6);
        }
    }

    public double hornsRise(double d2, double d3, double d4) {
        double d5 = ((double)0.24f + wf.d(1.0, d4) * d3) * d2;
        return Math.max(wq.y(d2), d5);
    }

    public double hoodRise(double d2) {
        return wb.X(d2);
    }

    public double modelRise(Headwear.Model model, double d2) {
        return g8.W(model).l(d2);
    }

    public double accessoryRise(Headwear.Accessory accessory, double d2) {
        return z.w(accessory, d2);
    }

    public double bandReach() {
        return gs.V;
    }

    private static void b(Render3D render3D, EntityRenderState entityRenderState, double d2, double d3, double d4, int n2, int n3, boolean bl, double d5) {
        Matrix4f matrix4f = ModelVisualRenderer.headTransform((EntityRenderState)entityRenderState, (MatrixStack)render3D.poses());
        if (matrix4f != null) {
            gh.N((GeometrySink)render3D, matrix4f, d2, d3, d4, n2, n3, bl, d5);
        }
    }

    private static void e(Render3D render3D, EntityRenderState entityRenderState, Headwear.Band band, g7 g72, double d2, double d3) {
        Matrix4f matrix4f = ModelVisualRenderer.headTransform((EntityRenderState)entityRenderState, (MatrixStack)render3D.poses());
        if (matrix4f == null) {
            return;
        }
        Vec3d vec3d = render3D.cameraPosition();
        g72.X(d3, render3D.cameraRelative(matrix4f), vec3d.x, vec3d.y, vec3d.z, 0.0, -1.0, 0.0, band.tails());
        gs.n((GeometrySink)render3D, matrix4f, band, g72, d2, d3);
    }

    private static Matrix4f z(Render3D render3D, EntityRenderState entityRenderState, Headwear.Accessory accessory, double d2, double d3, double d4, double d5) {
        boolean bl;
        Matrix4f matrix4f = ModelVisualRenderer.headTransform((EntityRenderState)entityRenderState, (MatrixStack)render3D.poses());
        if (matrix4f == null) {
            // Wearer body is replaced (Player Model): no native head matrix is submitted.
            // Crown/Halo are radially symmetric, so an upright pivot at the head works.
            Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
            matrix4f = new Matrix4f(render3D.poses().peek().getPositionMatrix()).translate(
                    (float) (entityRenderState.x - cam.x), (float) (entityRenderState.y - cam.y) + 1.39f,
                    (float) (entityRenderState.z - cam.z)).rotateX((float) Math.PI).scale(0.55f);
        }
        List<z.c> list = z.z(accessory);
        boolean bl2 = bl = !list.isEmpty() && BitcoinRenderer.tryPrepare((String)"ChinaHat");
        if (bl) {
            Matrix4f matrix4f2 = new Matrix4f();
            for (z.c c2 : list) {
                BitcoinRenderer.render((Render3D)render3D, (BitcoinRenderer.Coin)((BitcoinRenderer.Coin)BitcoinRenderer.COINS.get(c2.N())), (Matrix4f)z.B(matrix4f, c2, d2, matrix4f2));
            }
        }
        z.c((GeometrySink)render3D, matrix4f, accessory, d2, d3, bl, d4, d5);
        return matrix4f;
    }

    private static Matrix4f g(Render3D render3D, EntityRenderState entityRenderState, Headwear.HornStyle hornStyle, double d2) {
        wq.r r10 = wq.y();
        if (r10 == null) {
            return null;
        }
        Matrix4f matrix4f = ModelVisualRenderer.headTransform((EntityRenderState)entityRenderState, (MatrixStack)render3D.poses());
        if (matrix4f == null) {
            Vec3d cam = MinecraftClient.getInstance().gameRenderer.getCamera().getCameraPos();
            matrix4f = new Matrix4f(render3D.poses().peek().getPositionMatrix()).translate(
                    (float) (entityRenderState.x - cam.x), (float) (entityRenderState.y - cam.y) + 1.39f,
                    (float) (entityRenderState.z - cam.z)).rotateX((float) Math.PI).scale(0.55f);
        }
        wq.R(render3D.batch().getBuffer(wq.Q(hornStyle)), matrix4f, r10, d2);
        return matrix4f;
    }

    private static void i(Render3D render3D, EntityRenderState entityRenderState, double d2, int n2) {
        wq.r r10 = wb.V();
        if (r10 == null) {
            return;
        }
        Matrix4f matrix4f = ModelVisualRenderer.headTransform((EntityRenderState)entityRenderState, (MatrixStack)render3D.poses());
        if (matrix4f != null) {
            wb.P(render3D.batch().getBuffer(wb.B()), matrix4f, r10, d2, n2);
        }
    }

    private static void G(Render3D render3D, EntityRenderState entityRenderState, g8 g82, double d2) {
        wq.r r10 = g82.C();
        if (r10 == null) {
            return;
        }
        Matrix4f matrix4f = ModelVisualRenderer.headTransform((EntityRenderState)entityRenderState, (MatrixStack)render3D.poses());
        if (matrix4f != null) {
            g82.w(render3D.batch().getBuffer(g82.y()), matrix4f, r10, d2);
        }
    }

    private static void f(Render3D render3D, Matrix4f matrix4f, Headwear.HornStyle hornStyle, double d2) {
        wq.r r10 = wq.y();
        if (r10 != null) {
            wq.T(render3D.batch().getBuffer(wq.Q(hornStyle)), matrix4f, r10, d2);
        }
    }

    private static void C(Render3D render3D, wf wf2, Matrix4f matrix4f, double d8, ChinaHat.HornLook hornLook, double d9) {
        double d10 = hornLook.size();
        double d11 = hornLook.heat();
        wq.r r10 = wq.y();
        if (r10 == null) {
            return;
        }
        Vector3f vector3f = render3D.cameraRelative(matrix4f).transformPosition(0.0f, -0.5f, r10.L() * (float)d8, new Vector3f());
        Vec3d vec3d = render3D.cameraPosition();
        wf2.x(d9, vec3d.x + (double)vector3f.x, vec3d.y + (double)vector3f.y + (double)0.24f * d8, vec3d.z + (double)vector3f.z, 0.0, 1.0, 0.0, d8 * d10, d11);
        bp.q(render3D, wf2, false, hornLook, 1.0);
        bp.q(render3D, wf2, true, hornLook, 1.0);
        RenderLayer renderLayer = wf.O();
        for (boolean bl : new boolean[]{false, true}) {
            wf2.d((d2, d3, d4, d5, d6, d7, n2) -> render3D.flame(renderLayer, d2, d3, d4, d5, d6, d7, n2), bl, hornLook.fire(), hornLook.core(), hornLook.style().ember, 1.0);
        }
        RenderProfiler.count((String)"China Hat fire particles", (long)wf2.R());
    }

    private static void q(Render3D render3D, wf wf2, boolean bl, ChinaHat.HornLook hornLook, double d8) {
        RenderLayer renderLayer = wf.x(bl);
        wf2.d((d2, d3, d4, d5, d6, d7, n2) -> render3D.flame(renderLayer, d2, d3, d4, d5, d6, d7, n2), bl, hornLook.fire(), hornLook.core(), hornLook.style().ember, d8);
    }

    private static void u(Render3D render3D, EntityRenderState entityRenderState, Vec3d vec3d, double d2, double d3, double d4, int n2, int n3, boolean bl) {
        Matrix4f matrix4f = ModelVisualRenderer.headTransform((EntityRenderState)entityRenderState, (MatrixStack)render3D.poses());
        if (matrix4f != null) {
            gi.J((GeometrySink)render3D, matrix4f, d2, d3, d4, n2, n3, bl);
        } else {
            bp.N(render3D, vec3d, d2, d3, n2, n3, bl);
        }
    }

    private static void N(Render3D render3D, Vec3d vec3d, double d2, double d3, int n2, int n3, boolean bl) {
        for (int i2 = 0; i2 < 64; ++i2) {
            render3D.vertex(vec3d.x, vec3d.y + d3, vec3d.z, n2);
            render3D.vertex(vec3d.x + M[i2 + 1] * d2, vec3d.y, vec3d.z + F[i2 + 1] * d2, n3);
            render3D.vertex(vec3d.x + M[i2] * d2, vec3d.y, vec3d.z + F[i2] * d2, n3);
            render3D.vertex(vec3d.x, vec3d.y + d3, vec3d.z, n2);
        }
        if (bl) {
            render3D.softRing(vec3d, d2, 0.009, ColorUtil.mix((int)n3, (int)(n3 & 0xFF000000 | 0xFFFFFF), (double)0.4));
        }
    }

    public Headwear.MenuWearer menuWearer(Headwear.MenuWearer menuWearer, int n2) {
        d d2;
        return menuWearer instanceof d && (d2 = (d)menuWearer).C() == this ? menuWearer : new d(this, new wf(n2), new g7());
    }

    public double menuHalfWidth(ChinaHat.Preview preview) {
        if (preview.dominus()) {
            return bp.j(wb.V()) * preview.radius();
        }
        if (preview.model() != null) {
            return bp.j(g8.W(preview.model()).C()) * preview.radius();
        }
        if (preview.horns() != null) {
            return bp.j(wq.y()) * preview.radius();
        }
        if (preview.accessory() != null) {
            return (double)(preview.accessory() == Headwear.Accessory.CROWN ? 0.303f : 0.2735f) * preview.radius();
        }
        return preview.radius();
    }

    private static double j(wq.r r10) {
        if (r10 == null) {
            return 0.3;
        }
        float f2 = 0.0f;
        float[] fArray = r10.V();
        for (int i2 = 0; i2 < fArray.length; i2 += 3) {
            f2 = Math.max(f2, (float)Math.hypot(fArray[i2], fArray[i2 + 2]));
        }
        return f2;
    }

    public void drawMenu(MenuPicture menuPicture, Matrix4f matrix4f, Matrix4f matrix4f2, List<ChinaHat.Preview> list, double d2, Headwear.MenuWearer menuWearer) {
        if (!(menuWearer instanceof d wearer) || wearer.C() != this) return;
        wf particles = wearer.L();
        menuPicture.blend(ParticleEmitter.Blend.ALPHA);
        ChinaHat.Preview hornPreview = null;
        ChinaHat.Preview dominusPreview = null;
        double hornRadius = 0.0;
        Matrix4f hornMatrix = null;
        Matrix4f dominusMatrix = null;
        ArrayList<ChinaHat.Preview> models = new ArrayList<>();
        ArrayList<Matrix4f> modelMatrices = new ArrayList<>();
        for (ChinaHat.Preview preview : list) {
            if (preview.headband() != null) {
                Vector3f direction = matrix4f.transformDirection(0.0f, 1.0f, 0.0f, new Vector3f());
                wearer.s().X(d2, matrix4f2, 0.0, 0.0, 0.0, direction.x, direction.y, direction.z, preview.headband().tails());
                gs.n(menuPicture, matrix4f2, preview.headband(), wearer.s(), 1.0, d2);
            } else if (preview.dominus()) {
                dominusPreview = preview;
                dominusMatrix = new Matrix4f((Matrix4fc)matrix4f2);
            } else if (preview.model() != null) {
                models.add(preview);
                modelMatrices.add(new Matrix4f((Matrix4fc)matrix4f2));
            } else if (preview.horns() != null) {
                wq.r mesh = wq.y();
                if (mesh == null) continue;
                Vector3f direction = matrix4f.transformDirection(0.0f, -1.0f, 0.0f, new Vector3f());
                float scale = (float)preview.radius() * direction.length();
                direction.normalize();
                Vector3f position = matrix4f2.transformPosition(0.0f, -0.5f, mesh.L() * (float)preview.radius(), new Vector3f()).add(new Vector3f(direction).mul(0.24f * scale));
                particles.x(d2, position.x, position.y, position.z, direction.x, direction.y, direction.z, (double)scale * preview.horns().size(), preview.horns().heat());
                hornPreview = preview;
                hornRadius = preview.radius();
                hornMatrix = new Matrix4f((Matrix4fc)matrix4f2);
            } else if (preview.accessory() != null) {
                List<z.c> coins = z.z(preview.accessory());
                boolean prepared = !coins.isEmpty() && BitcoinRenderer.tryPrepare("Menu");
                z.c(menuPicture, matrix4f2, preview.accessory(), preview.radius(), (double)(preview.top() >>> 24) / 255.0, prepared, 1.0, d2);
                if (prepared) for (z.c coin : coins) menuPicture.coin(coin.N(), z.B(matrix4f2, coin, preview.radius(), new Matrix4f()));
            } else if (preview.cap()) {
                gh.N(menuPicture, matrix4f2, preview.radius(), preview.height(), preview.offset(), preview.top(), preview.rim(), preview.outline(), 1.0);
            } else {
                gi.J(menuPicture, matrix4f2, preview.radius(), preview.height(), preview.offset(), preview.top(), preview.rim(), preview.outline());
            }
        }
        wq.r hornMesh = wq.y();
        ChinaHat.HornLook horn = hornPreview == null ? null : hornPreview.horns();
        boolean hornReady = horn != null && hornMesh != null && wq.k(horn.style(), horn.horn(), horn.fire(), horn.core());
        if (hornReady) {
            Matrix4f transform = hornMatrix;
            double radius = hornRadius;
            menuPicture.submit(MenuPicture.Stage.OPAQUE, new MenuPicture.Native(wq.Q(horn.style()), (entry, consumer) -> bp.p(transform, hornMesh, radius, entry, consumer)));
        }
        wq.r dominusMesh = wb.V();
        if (dominusPreview != null && dominusMesh != null) {
            Matrix4f transform = dominusMatrix;
            double radius = dominusPreview.radius();
            int color = dominusPreview.top();
            menuPicture.submit(MenuPicture.Stage.OPAQUE, new MenuPicture.Native(wb.B(), (entry, consumer) -> wb.P(consumer, new Matrix4f((Matrix4fc)entry.getPositionMatrix()).mul((Matrix4fc)transform), dominusMesh, radius, color)));
        }
        for (int i = 0; i < models.size(); ++i) {
            ChinaHat.Preview preview = models.get(i);
            g8 model = g8.W(preview.model());
            wq.r mesh = model.C();
            if (mesh == null) continue;
            Matrix4f transform = modelMatrices.get(i);
            double radius = preview.radius();
            menuPicture.submit(MenuPicture.Stage.OPAQUE, new MenuPicture.Native(model.y(), (entry, consumer) -> model.w(consumer, new Matrix4f((Matrix4fc)entry.getPositionMatrix()).mul((Matrix4fc)transform), mesh, radius)));
        }
        if (hornReady) {
            for (boolean glow : new boolean[]{false, true}) {
                menuPicture.submit(MenuPicture.Stage.LAST, new MenuPicture.Native(wf.x(glow), (entry, consumer) -> bp.T(particles, horn, glow, entry, consumer)));
            }
        }
    }

    private static void w(MatrixStack.Entry entry, VertexConsumer vertexConsumer, wf wf2, ChinaHat.HornLook hornLook, boolean bl) {
        wf2.d((d2, d3, d4, d5, d6, d7, n2) -> {
            float f2 = (float)Math.cos(d7);
            float f3 = (float)Math.sin(d7);
            float f4 = (float)d5;
            float f5 = (float)(d5 * d6);
            float f6 = (float)d2;
            float f7 = (float)d3;
            float f8 = (float)d4;
            for (int i2 = 0; i2 < 4; ++i2) {
                float f9 = i2 == 0 || i2 == 3 ? -1.0f : 1.0f;
                float f10 = i2 < 2 ? -1.0f : 1.0f;
                vertexConsumer.vertex(entry, f6 + f9 * f4 * f2 - f10 * f5 * f3, f7 + f9 * f4 * f3 + f10 * f5 * f2, f8).texture((f9 + 1.0f) * 0.5f, (f10 + 1.0f) * 0.5f).color(n2);
            }
        }, bl, hornLook.fire(), hornLook.core(), hornLook.style().ember, 1.0);
    }

    private static /* synthetic */ void T(wf wf2, ChinaHat.HornLook hornLook, boolean bl, MatrixStack.Entry entry, VertexConsumer vertexConsumer) {
        bp.w(entry, vertexConsumer, wf2, hornLook, bl);
    }

    private static /* synthetic */ void p(Matrix4f matrix4f, wq.r r10, double d2, MatrixStack.Entry entry, VertexConsumer vertexConsumer) {
        wq.R(vertexConsumer, new Matrix4f((Matrix4fc)entry.getPositionMatrix()).mul((Matrix4fc)matrix4f), r10, d2);
    }

    static {
        for (int i2 = 0; i2 <= 64; ++i2) {
            bp.M[i2] = Math.cos((double)i2 * Math.PI / 32.0);
            bp.F[i2] = Math.sin((double)i2 * Math.PI / 32.0);
        }
    }

    private static final class f {
        private final boolean m;
        private final Vec3d v;
        private final EntityRenderState f;
        private final double N;
        private final double B;
        private final double y;
        private final int l;
        private final int n;
        private final boolean K;
        private final Headwear.Accessory Y;
        private final ChinaHat.HornLook R;
        private final wf H;
        private final boolean L;
        private final double z;
        private final g8 t;
        private final Headwear.Band S;
        private final g7 Z;

        f(boolean bl, Vec3d vec3d, EntityRenderState entityRenderState, double d2, double d3, double d4, int n2, int n3, boolean bl2, Headwear.Accessory accessory, ChinaHat.HornLook hornLook, wf wf2, boolean bl3, double d5, g8 g82) {
            this(bl, vec3d, entityRenderState, d2, d3, d4, n2, n3, bl2, accessory, hornLook, wf2, bl3, d5, g82, null, null);
        }

        f(boolean bl, Vec3d vec3d, EntityRenderState entityRenderState, double d2, double d3, double d4, int n2, int n3, boolean bl2, Headwear.Accessory accessory, ChinaHat.HornLook hornLook, wf wf2, boolean bl3, double d5) {
            this(bl, vec3d, entityRenderState, d2, d3, d4, n2, n3, bl2, accessory, hornLook, wf2, bl3, d5, null);
        }

        f(boolean bl, Vec3d vec3d, EntityRenderState entityRenderState, double d2, double d3, double d4, int n2, int n3, boolean bl2, double d5) {
            this(bl, vec3d, entityRenderState, d2, d3, d4, n2, n3, bl2, null, null, null, false, d5);
        }

        private f(boolean bl, Vec3d vec3d, EntityRenderState entityRenderState, double d2, double d3, double d4, int n2, int n3, boolean bl2, Headwear.Accessory accessory, ChinaHat.HornLook hornLook, wf wf2, boolean bl3, double d5, g8 g82, Headwear.Band band, g7 g72) {
            this.m = bl;
            this.v = vec3d;
            this.f = entityRenderState;
            this.N = d2;
            this.B = d3;
            this.y = d4;
            this.l = n2;
            this.n = n3;
            this.K = bl2;
            this.Y = accessory;
            this.R = hornLook;
            this.H = wf2;
            this.L = bl3;
            this.z = d5;
            this.t = g82;
            this.S = band;
            this.Z = g72;
        }




        public boolean j() {
            return this.m;
        }

        public Vec3d G() {
            return this.v;
        }

        public EntityRenderState b() {
            return this.f;
        }

        public double z() {
            return this.N;
        }

        public double N() {
            return this.B;
        }

        public double w() {
            return this.y;
        }

        public int A() {
            return this.l;
        }

        public int F() {
            return this.n;
        }

        public boolean e() {
            return this.K;
        }

        public Headwear.Accessory C() {
            return this.Y;
        }

        public ChinaHat.HornLook r() {
            return this.R;
        }

        public wf c() {
            return this.H;
        }

        public boolean x() {
            return this.L;
        }

        public double l() {
            return this.z;
        }

        public g8 a() {
            return this.t;
        }

        public Headwear.Band d() {
            return this.S;
        }

        public g7 Y() {
            return this.Z;
        }
    }

    private static final class g {
        private final Matrix4f A;
        private final double i;
        private final double D;

        private g(Matrix4f matrix4f, double d2, double d3) {
            this.A = matrix4f;
            this.i = d2;
            this.D = d3;
        }




        public Matrix4f B() {
            return this.A;
        }

        public double Z() {
            return this.i;
        }

        public double J() {
            return this.D;
        }
    }

    private static final class d
   
    implements Headwear.MenuWearer {
        private final bp b;
        private final wf P;
        private final g7 T;

        private d(bp bp2, wf wf2, g7 g72) {
            this.b = bp2;
            this.P = wf2;
            this.T = g72;
        }




        public bp C() {
            return this.b;
        }

        public wf L() {
            return this.P;
        }

        public g7 s() {
            return this.T;
        }
    }
}

