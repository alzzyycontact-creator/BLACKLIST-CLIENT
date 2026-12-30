package com.blacklist.mixin.rig;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PendingUpdateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={ClientWorld.class})
public interface ClientWorldAccessor {
    @Accessor(value="pendingUpdateManager")
    public PendingUpdateManager BlacklistRig$getPendingUpdateManager();
}

