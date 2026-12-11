package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.WaterSpeedKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * Swims faster than vanilla; the kernel rewrites only the horizontal velocity, so buoyancy stays with the game.
 */
public final class WaterSpeed
extends AirJumpFamilyModule {
    public WaterSpeed() {
        super("Water Speed", "Swims faster than vanilla; the kernel rewrites only the horizontal velocity, so buoyancy stays with the game.", -1, new WaterSpeedKernel(), 1.5, 0.1, 4.0);
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return player.isTouchingWater() && moving;
    }
}
