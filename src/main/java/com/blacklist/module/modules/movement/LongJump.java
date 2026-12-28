package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.LongJumpKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * A running jump that carries you further than vanilla, along the way your keys point.
 */
public final class LongJump
extends AirJumpFamilyModule {
    public LongJump() {
        super("Long Jump", "A running jump that carries you further than vanilla, along the way your keys point.", -1, new LongJumpKernel(), 1.25, 0.3, 4.0);
    }

    @Override
    protected NumberSetting verticalSetting() {
        return this.addVertical("Jump Height", 1.5, 0.2, 4.0);
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return jumpPressed && (player.isOnGround() || this.wasOnGround);
    }
}
