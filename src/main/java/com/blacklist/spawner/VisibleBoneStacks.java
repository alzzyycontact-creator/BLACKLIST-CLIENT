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
        return itemStack != null && (Object)itemStack instanceof Flag && ((Flag)(Object)itemStack).fakeSpawner$isWithdrawnBone();
    }

    public static void mark(ItemStack itemStack, boolean bl) {
        if (itemStack != null && !itemStack.isEmpty() && (Object)itemStack instanceof Flag) {
            Flag flag = (Flag)(Object)itemStack;
            flag.fakeSpawner$setWithdrawnBone(bl);
        }
    }

    public static interface Flag {
        public boolean fakeSpawner$isWithdrawnBone();

        public void fakeSpawner$setWithdrawnBone(boolean var1);
    }
}

