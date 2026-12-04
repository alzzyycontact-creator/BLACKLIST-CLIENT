/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.PickMargin
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.PickMargin;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class sc
implements PickMargin {
    public static final PickMargin d = new sc();

    public float margin(Entity entity, ClientPlayerEntity clientPlayerEntity, ClientWorld clientWorld, boolean bl, boolean bl2, float f2) {
        if (!(entity instanceof LivingEntity) || entity == clientPlayerEntity || entity.getEntityWorld() != clientWorld || entity.getRootVehicle() == clientPlayerEntity.getRootVehicle()) {
            return 0.0f;
        }
        return (entity instanceof PlayerEntity ? bl : bl2) ? f2 : 0.0f;
    }
}

