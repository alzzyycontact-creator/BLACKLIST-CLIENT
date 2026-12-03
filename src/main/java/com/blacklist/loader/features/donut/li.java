/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

final class li {
    li() {
    }

    static boolean X(ItemStack itemStack, ItemStack itemStack2) {
        return li.d(li.G(itemStack), itemStack.isEmpty() ? 0 : 1, li.G(itemStack2), itemStack2.isEmpty() ? 0 : 1, ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2));
    }

    static boolean N(ItemStack itemStack, ItemStack itemStack2) {
        return li.d(li.G(itemStack), itemStack.getCount(), li.G(itemStack2), itemStack2.getCount(), ItemStack.areItemsAndComponentsEqual(itemStack, itemStack2));
    }

    static boolean d(int n2, int n3, int n4, int n5, boolean bl) {
        if (n3 <= 0 || n5 <= 0) {
            return n3 <= 0 && n5 <= 0;
        }
        if (n3 != n5) {
            return false;
        }
        return n2 >= 0 ? n2 == n4 : n4 < 0 && bl;
    }

    private static int G(ItemStack itemStack) {
        MapIdComponent mapIdComponent = itemStack.isOf(Items.field_8204) ? itemStack.get(DataComponentTypes.field_49646) : null;
        return mapIdComponent == null ? -1 : mapIdComponent.comp_2315();
    }
}

