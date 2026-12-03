/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.EatingControl
 *  com.blacklist.control.EatingSession$Owner
 *  com.blacklist.loader.FoodChoice
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.EatingControl;
import com.blacklist.control.EatingSession;
import com.blacklist.loader.FoodChoice;
import net.minecraft.item.ItemStack;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;

public final class m9
implements FoodChoice {
    public static final FoodChoice L = new m9();

    public void eat(ClientPlayerEntity clientPlayerEntity) {
        int n2 = -1;
        int n3 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack2 = clientPlayerEntity.getInventory().getStack(i2);
            FoodComponent foodComponent = itemStack2.get(DataComponentTypes.field_50075);
            if (itemStack2.isEmpty() || foodComponent == null || foodComponent.comp_2491() <= n3) continue;
            n3 = foodComponent.comp_2491();
            n2 = i2;
        }
        EatingControl.tick((EatingSession.Owner)EatingSession.Owner.FOOD, (int)n2, itemStack -> itemStack.get(DataComponentTypes.field_50075) != null);
    }

    public void release() {
        EatingControl.release((EatingSession.Owner)EatingSession.Owner.FOOD);
    }
}

