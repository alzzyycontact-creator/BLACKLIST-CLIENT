/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.SelectionOverlay
 *  com.blacklist.loader.SelectionOverlay$Settings
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.PostEffects
 *  com.blacklist.render.Render3D
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.Theme
 *  com.blacklist.render.VisualClock
 *  com.blacklist.render.VisualRuntime
 *  com.blacklist.render.block.BlockHighlightRenderer
 *  com.blacklist.render.block.BlockOverlayGeometry
 *  com.blacklist.render.block.BlockOverlayMotion
 *  net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.SelectionOverlay;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render3D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualClock;
import com.blacklist.render.VisualRuntime;
import com.blacklist.render.block.BlockHighlightRenderer;
import com.blacklist.render.block.BlockOverlayGeometry;
import com.blacklist.render.block.BlockOverlayMotion;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import net.fabricmc.fabric.api.client.rendering.v1.RenderStateDataKey;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.render.state.OutlineRenderState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.client.MinecraftClient;

public final class rm
implements SelectionOverlay {
    private final BlockOverlayMotion U = new BlockOverlayMotion();
    private Object c;
    private Object G;
    private Vec3d w;
    private VoxelShape A;
    private BlockOverlayGeometry g;
    private BlockPos k;
    private int i = -1;
    private boolean x;
    private boolean q;
    private static final RenderStateDataKey<o> r = RenderStateDataKey.create(() -> "Blacklist block overlay");

    public void clear() {
        this.U.clear();
        this.g = null;
        this.A = null;
        this.k = null;
        this.G = null;
        this.c = null;
        this.w = null;
        this.q = false;
        this.x = false;
    }

    public void extract(SelectionOverlay.Settings settings, WorldExtractionContext worldExtractionContext, HitResult hitResult, boolean bl) {
        WorldRenderState worldRenderState = worldExtractionContext.worldState();
        worldRenderState.setData(r, null);
        if (!bl) {
            this.clear();
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Vec3d vec3d = worldExtractionContext.camera().getCameraPos();
        if (this.c != worldExtractionContext.world() || this.G != minecraftClient.player || this.i != PostEffects.resourceGeneration || this.w != null && this.w.distanceTo(vec3d) > 8.0) {
            this.clear();
            this.c = worldExtractionContext.world();
            this.G = minecraftClient.player;
            this.i = PostEffects.resourceGeneration;
        }
        this.w = vec3d;
        if (this.x) {
            return;
        }
        try {
            VoxelShape voxelShape;
            OutlineRenderState outlineRenderState = worldExtractionContext.worldState().outlineRenderState;
            Box box = null;
            this.k = null;
            if (outlineRenderState != null && hitResult != null && hitResult.getType() == HitResult.Type.field_1332) {
                voxelShape = outlineRenderState.comp_4935();
                this.g = this.v(voxelShape);
                if (this.g != null) {
                    this.k = outlineRenderState.comp_4932();
                    box = this.g.bounds().offset(this.k);
                } else if (!this.q) {
                    this.q = true;
                    BlacklistLog.info((String)"BlockOverlay", (String)"Empty or complex selection shape; keeping native outline (limits: {} edges, {} boxes)", (Object[])new Object[]{128, 32});
                }
            }
            voxelShape = this.U.update(box, VisualClock.time(), (Double)settings.transition().getValue() / 1000.0);
            o o2 = this.g == null || voxelShape.bounds() == null ? null : new o(this.k, this.g, voxelShape.bounds().expand(0.002), voxelShape.alpha(), settings.colorMode().is("Theme") ? Theme.accent : (Integer)settings.color().getValue(), (Double)settings.opacity().getValue(), (Double)settings.width().getValue(), (Boolean)settings.fill().getValue() != false ? (Double)settings.fillOpacity().getValue() : 0.0, (Double)settings.glow().getValue());
            worldRenderState.setData(r, o2);
        }
        catch (RuntimeException runtimeException) {
            this.x = true;
            this.k = null;
            BlacklistLog.error((String)"BlockOverlay", (String)"Selection extraction failed; native outline retained, retry on resource reload", (Throwable)runtimeException);
        }
    }

    private BlockOverlayGeometry v(VoxelShape voxelShape) {
        if (voxelShape != this.A) {
            this.g = BlockOverlayGeometry.build((VoxelShape)voxelShape);
            this.A = voxelShape;
        }
        return this.g;
    }

    private static o c(WorldRenderState worldRenderState) {
        return (o)worldRenderState.getData(r);
    }

    public boolean replaces(BlockPos blockPos, WorldRenderState worldRenderState) {
        o o2 = rm.c(worldRenderState);
        return !this.x && VisualRuntime.available() && o2 != null && blockPos.equals(o2.t);
    }

    public boolean glowing(WorldRenderState worldRenderState) {
        o o2 = rm.c(worldRenderState);
        return o2 != null && o2.B > 0.001 && o2.Z > 0.0;
    }

    public void render(Render3D render3D, boolean bl, WorldRenderState worldRenderState) {
        o o2 = rm.c(worldRenderState);
        if (o2 == null || o2.B < 0.001 || bl && o2.Z <= 0.0) {
            return;
        }
        long l5 = RenderProfiler.begin();
        BlockHighlightRenderer.draw((Render3D)render3D, (boolean)bl, (BlockOverlayGeometry)o2.C, (Box)o2.A, (double)o2.B, (int)o2.n, (double)o2.e, (double)o2.k, (double)o2.r, (double)o2.Z);
        RenderProfiler.end((String)(bl ? "BlockOverlay glow" : "BlockOverlay base"), (long)l5);
    }

    private static final class o {
        private final BlockPos t;
        private final BlockOverlayGeometry C;
        private final Box A;
        private final double B;
        private final int n;
        private final double e;
        private final double k;
        private final double r;
        private final double Z;

        private o(BlockPos blockPos, BlockOverlayGeometry blockOverlayGeometry, Box box, double d2, int n2, double d3, double d4, double d5, double d6) {
            this.t = blockPos;
            this.C = blockOverlayGeometry;
            this.A = box;
            this.B = d2;
            this.n = n2;
            this.e = d3;
            this.k = d4;
            this.r = d5;
            this.Z = d6;
        }




        public BlockPos X() {
            return this.t;
        }

        public BlockOverlayGeometry c() {
            return this.C;
        }

        public Box a() {
            return this.A;
        }

        public double f() {
            return this.B;
        }

        public int x() {
            return this.n;
        }

        public double o() {
            return this.e;
        }

        public double B() {
            return this.k;
        }

        public double w() {
            return this.r;
        }

        public double K() {
            return this.Z;
        }
    }
}

