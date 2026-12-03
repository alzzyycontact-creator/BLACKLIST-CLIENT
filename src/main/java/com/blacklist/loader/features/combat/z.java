/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.TotemSwap
 */
package com.blacklist.loader.features.combat;

import com.blacklist.loader.TotemSwap;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.network.ClientPlayerEntity;

public final class z
implements TotemSwap {
    public static final TotemSwap q = new z();

    public int sword(ClientPlayerEntity clientPlayerEntity) {
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!clientPlayerEntity.getInventory().getStack(i2).isIn(ItemTags.field_42611)) continue;
            return i2;
        }
        return -1;
    }

    public boolean due(long l5, long l9, double d2) {
        return l9 - l5 >= (long)(d2 * 1000000.0);
    }
}

