/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.component.DataComponentTypes;

final class j {
    private j() {
    }

    static ItemStack U(Item item, ItemStack itemStack) {
        Text text;
        int n2 = itemStack == null || itemStack.isEmpty() ? 1 : Math.max(1, itemStack.getCount());
        ItemStack itemStack2 = new ItemStack(item, n2);
        Text text2 = text = itemStack == null ? null : itemStack.get(DataComponentTypes.CUSTOM_NAME);
        if (text != null) {
            itemStack2.set(DataComponentTypes.CUSTOM_NAME, text);
        }
        return itemStack2;
    }

    static boolean j(ItemStack itemStack) {
        String string = itemStack.getName().getString().toLowerCase();
        if (string.contains("[host]") || string.contains("[viewer]")) {
            return true;
        }
        String string2 = string.replaceAll("[^0-9]", "");
        if (!string2.isEmpty()) {
            try {
                int n2 = Integer.parseInt(string2);
                return n2 >= 1 && n2 <= 10 || n2 == 11;
            }
            catch (NumberFormatException numberFormatException) {
                return false;
            }
        }
        return false;
    }

    static boolean C(ItemStack itemStack, Item item, Item item2) {
        return !itemStack.isEmpty() && itemStack.isOf(item) && !j.j(itemStack) && item2 != item;
    }
}

