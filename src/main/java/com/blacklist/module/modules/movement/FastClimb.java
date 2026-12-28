package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.FastClimbKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * Climbs ladders and vines faster; the kernel keeps the sign of your sneak key so you can still descend.
 */
public final class FastClimb
extends AirJumpFamilyModule {
    public FastClimb() {
        super("Fast Climb", "Climbs ladders and vines faster; the kernel keeps the sign of your sneak key so you can still descend.", -1, new FastClimbKernel(), 1.5, 0.1, 4.0);
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return player.isClimbing() && (moving || input.sneak() || input.jump());
    }
}
