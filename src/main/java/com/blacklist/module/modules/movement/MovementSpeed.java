package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.MovementSpeedKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * Runs faster on land, staying out of water, lava, ladders and gliding where the other modules here take over.
 */
public final class MovementSpeed
extends AirJumpFamilyModule {
    public MovementSpeed() {
        super("Movement Speed", "Runs faster on land, staying out of water, lava, ladders and gliding where the other modules here take over.", -1, new MovementSpeedKernel(), 1.5, 0.1, 4.0);
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return !player.isTouchingWater() && !player.isInLava() && !player.isClimbing() && !player.isGliding();
    }
}
