package com.blacklist.mixin;

import net.minecraft.client.network.ClientPlayNetworkHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={ClientPlayNetworkHandler.class})
public interface FreecamConnectionAccessor {
    @Accessor(value="chunkLoadDistance")
    public int blacklistServerChunkRadius();
}

