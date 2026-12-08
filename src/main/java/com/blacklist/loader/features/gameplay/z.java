/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.MotionHold
 */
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

