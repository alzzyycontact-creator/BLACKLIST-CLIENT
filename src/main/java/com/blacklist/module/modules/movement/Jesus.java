package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.JesusKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * Walks on the surface of water instead of sinking into it.
 */
public final class Jesus
extends AirJumpFamilyModule {
    public Jesus() {
        super("Jesus", "Walks on the surface of water instead of sinking into it.", -1, new JesusKernel(), 1.5, 0.1, 4.0);
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return player.isTouchingWater() && !player.isSubmergedInWater() && !input.sneak();
    }
}
