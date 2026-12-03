/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.spawner.RealItemProtection
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.ma;
import com.blacklist.spawner.RealItemProtection;
import java.util.Locale;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;

public final class lu {
    private lu() {
    }

    public static ItemStack h(ItemStack itemStack) {
        ma ma2 = ma.Q();
        return ma2.C(itemStack) ? ItemStack.EMPTY : ma2.r(itemStack);
    }

    public static boolean e() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && minecraftClient.currentScreen != null && minecraftClient.currentScreen.getTitle().getString().toLowerCase(Locale.ROOT).contains("auction");
    }

    public static boolean r(ItemStack itemStack) {
        if (RealItemProtection.isProtected((ItemStack)itemStack)) {
            return true;
        }
        if (!lu.e()) {
            return false;
        }
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return false;
        }
        for (Slot slot : clientPlayerEntity.currentScreenHandler.slots) {
            if (slot.inventory == clientPlayerEntity.getInventory()) break;
            if (slot.getStack() != itemStack) continue;
            return true;
        }
        return false;
    }

    public static boolean Y(ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!ma.Q().K() || minecraftClient.currentScreen == null || !minecraftClient.currentScreen.getTitle().getString().toLowerCase(Locale.ROOT).contains("sell")) {
            return false;
        }
        LoreComponent loreComponent = itemStack.get(DataComponentTypes.field_49632);
        return loreComponent != null && loreComponent.comp_2400().stream().anyMatch(text -> text.getString().toUpperCase(Locale.ROOT).contains("CLICK TO SELL ITEMS"));
    }

    public static long I() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return 0L;
        }
        return clientPlayerEntity.currentScreenHandler.slots.stream().filter(slot -> slot.inventory != clientPlayerEntity.getInventory()).mapToLong(slot -> ma.Q().L(slot.getStack())).sum();
    }

    public static String t(long l5) {
        if (l5 >= 1000000000L) {
            return lu.T((double)l5 / 1.0E9) + "B";
        }
        if (l5 >= 1000000L) {
            return lu.T((double)l5 / 1000000.0) + "M";
        }
        if (l5 >= 1000L) {
            return lu.T((double)l5 / 1000.0) + "K";
        }
        return Long.toString(l5);
    }

    private static String T(double d2) {
        return String.format(Locale.ROOT, "%.1f", d2).replaceAll("\\.0$", "");
    }
}

