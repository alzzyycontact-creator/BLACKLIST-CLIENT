package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.MotionHold;
import net.minecraft.client.network.ClientPlayerEntity;

public final class z
implements MotionHold {
    public static final MotionHold R = new z();

    public boolean holds(ClientPlayerEntity clientPlayerEntity) {
        return !clientPlayerEntity.hasVehicle();
    }
}

