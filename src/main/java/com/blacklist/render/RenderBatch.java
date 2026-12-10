/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.client.render.VertexConsumer
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.render.Gpu;
import com.blacklist.render.PreparedRenderType;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.SoftParticles;
import com.blacklist.render.StagedVertexBuffer;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;

public final class RenderBatch
implements AutoCloseable {
    private final StagedVertexBuffer v = new StagedVertexBuffer(() -> "Blacklist effects", 524288);
    private final LinkedHashMap<RenderLayer, StagedVertexBuffer.Draw> V = new LinkedHashMap();
    private RenderLayer D;
    private VertexConsumer A;

    public VertexConsumer getBuffer(RenderLayer renderLayer2) {
        if (renderLayer2 == this.D && this.A != null) {
            return this.A;
        }
        this.D = renderLayer2;
        this.A = this.v.getVertexBuilder(this.V.computeIfAbsent(renderLayer2, renderLayer -> this.v.appendDraw(renderLayer.getVertexFormat(), renderLayer.getDrawMode(), renderLayer.isTranslucent() ? RenderSystem.getProjectionType().getVertexSorter() : null)));
        return this.A;
    }

    public void draw() {
        this.draw(UnaryOperator.identity());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void draw(UnaryOperator<PreparedRenderType> unaryOperator) {
        if (this.V.isEmpty()) {
            return;
        }
        this.D = null;
        this.A = null;
        try {
            PreparedRenderType preparedRenderType;
            StagedVertexBuffer.ExecuteInfo executeInfo;
            this.v.upload();
            for (Map.Entry<RenderLayer, StagedVertexBuffer.Draw> entry : this.V.entrySet()) {
                if (RenderBatch.isOverlay(entry.getKey()) || (executeInfo = this.v.getExecuteInfo(entry.getValue())) == null) continue;
                preparedRenderType = (PreparedRenderType)unaryOperator.apply(PreparedRenderType.prepare(entry.getKey()));
                if (!JumpFX.drawCircle(preparedRenderType, executeInfo) && !SoftParticles.draw(preparedRenderType, executeInfo)) {
                    Gpu.draw(preparedRenderType, executeInfo);
                }
                RenderProfiler.add("Effect draw groups", 1L);
            }
            for (Map.Entry<RenderLayer, StagedVertexBuffer.Draw> entry : this.V.entrySet()) {
                if (!RenderBatch.isOverlay(entry.getKey()) || (executeInfo = this.v.getExecuteInfo(entry.getValue())) == null) continue;
                preparedRenderType = (PreparedRenderType)unaryOperator.apply(PreparedRenderType.prepare(entry.getKey()));
                if (!JumpFX.drawCircle(preparedRenderType, executeInfo) && !SoftParticles.draw(preparedRenderType, executeInfo)) {
                    Gpu.draw(preparedRenderType, executeInfo);
                }
                RenderProfiler.add("Effect draw groups", 1L);
            }
        }
        finally {
            this.V.clear();
            this.v.endDraw();
        }
    }

    static boolean isOverlay(RenderLayer renderLayer) {
        return renderLayer.getRenderPipeline() == RenderPipelines.GLINT;
    }

    public void discard() {
        this.D = null;
        this.A = null;
        this.V.clear();
        this.v.endDraw();
    }

    public void endFrame() {
        this.V.clear();
        this.D = null;
        this.A = null;
        this.v.endFrame();
    }

    @Override
    public void close() {
        this.v.close();
    }
}

