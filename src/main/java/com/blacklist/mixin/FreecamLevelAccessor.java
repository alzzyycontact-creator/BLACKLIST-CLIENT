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

