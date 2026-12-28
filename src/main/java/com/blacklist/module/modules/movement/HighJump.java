package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.HighJumpKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * Jumps higher than vanilla; one boost per press while you are on the ground.
 */
public final class HighJump
extends AirJumpFamilyModule {
    public HighJump() {
        super("High Jump", "Jumps higher than vanilla; one boost per press while you are on the ground.", -1, new HighJumpKernel(), 2.5, 0.42, 5.0);
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return jumpPressed && (player.isOnGround() || this.wasOnGround);
    }
}
