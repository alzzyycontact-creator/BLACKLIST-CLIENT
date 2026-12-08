/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.EatingControl
 *  com.blacklist.control.EatingSession$Owner
 *  com.blacklist.loader.AppleChoice
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.EatingControl;
import com.blacklist.control.EatingSession;
import com.blacklist.loader.AppleChoice;
import java.util.function.BooleanSupplier;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.client.network.ClientPlayerEntity;

public final class i
implements AppleChoice {
    public static final AppleChoice p = new i();

    public void eat(ClientPlayerEntity clientPlayerEntity, BooleanSupplier booleanSupplier, BooleanSupplier booleanSupplier2) {
        int n2;
        int n3 = n2 = booleanSupplier2.getAsBoolean() ? i.N(clientPlayerEntity, Items.ENCHANTED_GOLDEN_APPLE) : -1;
        if (n2 == -1 && booleanSupplier.getAsBoolean()) {
            n2 = i.N(clientPlayerEntity, Items.GOLDEN_APPLE);
        }
        EatingControl.tick((EatingSession.Owner)EatingSession.Owner.GOLDEN_APPLE, (int)n2, itemStack -> booleanSupplier.getAsBoolean() && itemStack.isOf(Items.GOLDEN_APPLE) || booleanSupplier2.getAsBoolean() && itemStack.isOf(Items.ENCHANTED_GOLDEN_APPLE));
    }

    public void release() {
        EatingControl.release((EatingSession.Owner)EatingSession.Owner.GOLDEN_APPLE);
    }

    private static int N(ClientPlayerEntity clientPlayerEntity, Item item) {
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!clientPlayerEntity.getInventory().getStack(i2).isOf(item)) continue;
            return i2;
        }
        return -1;
    }
}

