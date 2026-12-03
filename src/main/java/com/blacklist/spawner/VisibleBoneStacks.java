/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 */
package com.blacklist.spawner;

import net.minecraft.item.ItemStack;

public final class VisibleBoneStacks {
    private VisibleBoneStacks() {
    }

    public static boolean isVisible(ItemStack itemStack) {
        Flag flag;
        ItemStack itemStack2;
        return itemStack != null && (itemStack2 = itemStack) instanceof Flag && (flag = (Flag)itemStack2).fakeSpawner$isWithdrawnBone();
    }

    public static void mark(ItemStack itemStack, boolean bl) {
        ItemStack itemStack2;
        if (itemStack != null && !itemStack.isEmpty() && (itemStack2 = itemStack) instanceof Flag) {
            Flag flag = (Flag)itemStack2;
            flag.fakeSpawner$setWithdrawnBone(bl);
        }
    }

    public static interface Flag {
        public boolean fakeSpawner$isWithdrawnBone();

        public void fakeSpawner$setWithdrawnBone(boolean var1);
    }
}

