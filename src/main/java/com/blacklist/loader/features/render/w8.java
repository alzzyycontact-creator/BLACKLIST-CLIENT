/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.EffectCurve
 *  com.blacklist.render.ModelVisualRenderer
 *  com.blacklist.render.ModelVisualRenderer$Material
 *  com.blacklist.render.RenderBatch
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.Theme
 *  com.blacklist.render.VisualClock
 */
package com.blacklist.loader.features.render;

import com.blacklist.render.EffectCurve;
import com.blacklist.render.ModelVisualRenderer;
import com.blacklist.render.RenderBatch;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public final class w8 {
    private final ArrayDeque<j> Y = new ArrayDeque();
    private double c = -100.0;
    private Vec3d Z;
    private boolean C;
    private List<h> B = List.of();
    private boolean h;
    public double y = 1.2;
    public double m = 2.4;
    public double j = 0.45;
    public int q = 6;
    public int r = -8798209;
    public boolean k = true;
    public String O = "Original";
    public String H = "Smooth";

    public boolean y() {
        return this.h;
    }

    public void V(Vec3d vec3d) {
        if (this.C) {
            this.C = false;
            this.D();
        }
        ArrayList<h> arrayList = new ArrayList<h>();
        this.h = false;
        for (j j2 : this.Y) {
            EntityRenderState entityRenderState = j2.q;
            double d2 = entityRenderState.x - vec3d.x;
            double d3 = entityRenderState.y - vec3d.y;
            double d4 = entityRenderState.z - vec3d.z;
            if (d2 * d2 + d3 * d3 + d4 * d4 > 2304.0) continue;
            double d5 = Math.clamp((VisualClock.time() - j2.l) / j2.O, 0.0, 1.0);
            double d6 = this.j * (this.H.equals("Linear") ? 1.0 - d5 : EffectCurve.smooth((double)(1.0 - d5)));
            if (d6 <= 0.0) continue;
            ModelVisualRenderer.Material material = switch (this.O) {
                case "Original" -> ModelVisualRenderer.Material.ORIGINAL;
                case "Silhouette" -> ModelVisualRenderer.Material.SILHOUETTE;
                case "Hologram" -> ModelVisualRenderer.Material.HOLOGRAM;
                default -> ModelVisualRenderer.Material.TINT;
            };
            arrayList.add(new h(entityRenderState, material, this.O.equals("Theme Tint") ? Theme.accent : this.r, d6, this.k));
            this.h |= this.k;
        }
        this.B = List.copyOf(arrayList);
    }

    public void tick() {
        while (this.Y.size() > Math.clamp((long)this.q, 1, 12)) {
            this.Y.removeFirst();
        }
        this.Y.removeIf(j2 -> VisualClock.tickTime() - j2.l >= j2.O);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || !minecraftClient.player.isAlive()) {
            this.clear();
        }
    }

    public void e() {
        this.C = true;
    }

    private void D() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || !minecraftClient.player.isAlive()) {
            return;
        }
        double d2 = VisualClock.tickTime();
        Vec3d vec3d = minecraftClient.player.getEntityPos();
        if (d2 - this.c < this.y || this.Z != null && this.Z.squaredDistanceTo(vec3d) < 0.04) {
            return;
        }
        if (this.Z == null) {
            this.Z = vec3d;
            this.c = d2;
            return;
        }
        if (this.Z.squaredDistanceTo(vec3d) > 64.0) {
            this.clear();
            this.Z = vec3d;
            this.c = d2;
            return;
        }
        EntityRenderState entityRenderState = ModelVisualRenderer.snapshot((Entity)minecraftClient.player, (float)1.0f);
        entityRenderState.displayName = null;
        if (entityRenderState instanceof PlayerEntityRenderState) {
            PlayerEntityRenderState playerEntityRenderState = (PlayerEntityRenderState)entityRenderState;
            playerEntityRenderState.playerName = null;
        }
        entityRenderState.shadowPieces.clear();
        entityRenderState.outlineColor = 0;
        while (this.Y.size() >= Math.clamp((long)this.q, 1, 12)) {
            this.Y.removeFirst();
        }
        this.Y.addLast(new j(entityRenderState, d2, this.m));
        this.Z = vec3d;
        this.c = d2;
    }

    public boolean l() {
        return this.Y.isEmpty();
    }

    public void clear() {
        this.Y.clear();
        this.B = List.of();
        this.C = false;
        this.h = false;
        this.Z = null;
        this.c = -100.0;
    }

    public void render(MatrixStack matrixStack, RenderBatch renderBatch, boolean bl) {
        long l5 = RenderProfiler.begin();
        for (h h2 : this.B) {
            if (bl && !h2.f) continue;
            ModelVisualRenderer.draw((EntityRenderState)h2.D, (MatrixStack)matrixStack, (RenderBatch)renderBatch, (ModelVisualRenderer.Material)h2.a, (int)h2.o, (double)(h2.y * (bl ? 0.5 : 1.0)), (boolean)false);
        }
        RenderProfiler.end((String)"GhostEcho", (long)l5);
    }

    private static final class j {
        private final EntityRenderState q;
        private final double l;
        private final double O;

        private j(EntityRenderState entityRenderState, double d2, double d3) {
            this.q = entityRenderState;
            this.l = d2;
            this.O = d3;
        }




        public EntityRenderState D() {
            return this.q;
        }

        public double m() {
            return this.l;
        }

        public double K() {
            return this.O;
        }
    }

    private static final class h {
        private final EntityRenderState D;
        private final ModelVisualRenderer.Material a;
        private final int o;
        private final double y;
        private final boolean f;

        private h(EntityRenderState entityRenderState, ModelVisualRenderer.Material material, int n2, double d2, boolean bl) {
            this.D = entityRenderState;
            this.a = material;
            this.o = n2;
            this.y = d2;
            this.f = bl;
        }




        public EntityRenderState Z() {
            return this.D;
        }

        public ModelVisualRenderer.Material L() {
            return this.a;
        }

        public int C() {
            return this.o;
        }

        public double j() {
            return this.y;
        }

        public boolean d() {
            return this.f;
        }
    }
}

