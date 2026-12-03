/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Direction
 *  net.minecraft.client.render.chunk.ChunkBuilder$BuiltChunk
 *  net.minecraft.client.render.ChunkRenderingDataPreparer$ChunkInfo
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.gen.Invoker
 */
package com.blacklist.mixin;

import net.minecraft.util.math.Direction;
import net.minecraft.client.render.chunk.ChunkBuilder;
import net.minecraft.client.render.ChunkRenderingDataPreparer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={ChunkRenderingDataPreparer$ChunkInfo.class})
public interface FreecamGraphNodeInvoker {
    @Invoker(value="<init>")
    public static ChunkRenderingDataPreparer$ChunkInfo blacklistCreateNode(ChunkBuilder$BuiltChunk builtChunk, Direction direction, int n) {
        throw new AssertionError((Object)"Freecam graph constructor invoker was not applied");
    }
}

