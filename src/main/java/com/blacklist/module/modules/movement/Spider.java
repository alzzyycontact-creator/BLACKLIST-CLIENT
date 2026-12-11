package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.SpiderKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * Climbs walls by holding a movement key while pushed into one.
 */
public final class Spider
extends AirJumpFamilyModule {
    public Spider() {
        super("Spider", "Climbs walls by holding a movement key while pushed into one.", -1, new SpiderKernel(), 1.0, 0.05, 3.0);
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return player.horizontalCollision && moving;
    }
}
