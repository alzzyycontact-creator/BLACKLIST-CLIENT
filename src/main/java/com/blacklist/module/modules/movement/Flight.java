package com.blacklist.module.modules.movement;

import com.blacklist.features.kernels.FlightKernel;
import com.blacklist.module.setting.NumberSetting;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.PlayerInput;

/**
 * Holds you in the air and flies where your keys point; needs a server that allows flying. Jump rises, sneak sinks.
 */
public final class Flight
extends AirJumpFamilyModule {
    public Flight() {
        super("Flight", "Holds you in the air and flies where your keys point; needs a server that allows flying. Jump rises, sneak sinks.", -1, new FlightKernel(), 2.0, 0.1, 4.0);
    }

    @Override
    protected NumberSetting verticalSetting() {
        return this.addVertical("Vertical Speed", 1.5, 0.1, 4.0);
    }

    @Override
    protected boolean grantsFlight() {
        return true;
    }

    @Override
    protected boolean shouldApply(MinecraftClient client, ClientPlayerEntity player,
            PlayerInput input, boolean jumpPressed, boolean moving) {
        return true;
    }
}
