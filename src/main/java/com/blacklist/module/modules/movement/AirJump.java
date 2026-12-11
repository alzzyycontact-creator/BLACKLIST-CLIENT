package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.AirJumpKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * Lets you jump again in mid-air; each press restarts the jump from where you are.
 */
public final class AirJump
extends AirJumpFamilyModule {
    public AirJump() {
        super("Air Jump", "Lets you jump again in mid-air; each press restarts the jump from where you are.", -1, new AirJumpKernel(), 1.5, 0.2, 4.0);
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return jumpPressed && !player.isOnGround();
    }
}
