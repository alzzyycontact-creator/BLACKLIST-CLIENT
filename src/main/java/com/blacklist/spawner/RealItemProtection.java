/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.spawner;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.stream.Collectors;
import net.minecraft.item.ItemStack;
import net.minecraft.component.DataComponentTypes;

public final class RealItemProtection {
    public static void mark(ItemStack itemStack, boolean bl) {
        ItemStack itemStack2;
        if (!itemStack.isEmpty() && (itemStack2 = itemStack) instanceof StackFlag) {
            StackFlag stackFlag = (StackFlag)itemStack2;
            stackFlag.fakeElytra$setRealPurchase(bl);
        }
    }

    private RealItemProtection() {
    }

    public static ItemStack preview(ItemStack itemStack) {
        ItemStack itemStack2;
        if (!itemStack.isEmpty() && (itemStack2 = itemStack) instanceof StackFlag) {
            StackFlag stackFlag = (StackFlag)itemStack2;
            stackFlag.fakeSpawner$setPreview(true);
        }
        return itemStack;
    }

    public static boolean isPreview(ItemStack itemStack) {
        StackFlag stackFlag;
        ItemStack itemStack2;
        return itemStack != null && !itemStack.isEmpty() && (itemStack2 = itemStack) instanceof StackFlag && (stackFlag = (StackFlag)itemStack2).fakeSpawner$isPreview();
    }

    public static String signature(ItemStack itemStack) {
        String string = itemStack.getComponents().stream().filter(value -> value.comp_2443() != DataComponentTypes.field_49632 && value.comp_2443() != DataComponentTypes.field_49631 && value.comp_2443() != DataComponentTypes.field_50239 && value.comp_2443() != DataComponentTypes.field_49629 && value.comp_2443() != DataComponentTypes.field_49639).map(Object::toString).sorted().collect(Collectors.joining("\n"));
        return RealItemProtection.hash(String.valueOf(itemStack.getItem().getRegistryEntry().registryKey().getValue()) + "\n" + string);
    }

    public static String hash(String string) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(string.getBytes(StandardCharsets.UTF_8)));
        }
        catch (NoSuchAlgorithmException noSuchAlgorithmException) {
            throw new IllegalStateException(noSuchAlgorithmException);
        }
    }

    public static boolean isProtected(ItemStack itemStack) {
        StackFlag stackFlag;
        ItemStack itemStack2;
        return itemStack != null && !itemStack.isEmpty() && (itemStack2 = itemStack) instanceof StackFlag && (stackFlag = (StackFlag)itemStack2).fakeElytra$isRealPurchase();
    }

    public static interface StackFlag {
        public boolean fakeElytra$isRealPurchase();

        public void fakeElytra$setRealPurchase(boolean var1);

        public boolean fakeSpawner$isPreview();

        public void fakeSpawner$setPreview(boolean var1);
    }
}

