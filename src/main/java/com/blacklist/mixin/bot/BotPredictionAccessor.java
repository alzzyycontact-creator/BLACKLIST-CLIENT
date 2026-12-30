package com.blacklist.mixin.bot;

import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.client.network.PendingUpdateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={PendingUpdateManager.class})
public interface BotPredictionAccessor {
    @Accessor(value="blockPosToPendingUpdate")
    public Long2ObjectOpenHashMap<?> blacklist$unconfirmed();
}

