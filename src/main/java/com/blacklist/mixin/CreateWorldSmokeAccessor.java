package com.blacklist.mixin;

import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CreateWorldScreen.class)
public interface CreateWorldSmokeAccessor {
    @Invoker("createLevel") void blacklist$createSmokeWorld();
}
