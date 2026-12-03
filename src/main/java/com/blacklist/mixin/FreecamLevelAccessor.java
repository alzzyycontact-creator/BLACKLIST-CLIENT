/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.WorldRenderer
 *  net.minecraft.client.render.ChunkRenderingDataPreparer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Accessor
 */
package com.blacklist.mixin;

import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.render.ChunkRenderingDataPreparer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={WorldRenderer.class})
public interface FreecamLevelAccessor {
    @Accessor(value="chunkRenderingDataPreparer")
    public ChunkRenderingDataPreparer blacklistOcclusionGraph();
}

