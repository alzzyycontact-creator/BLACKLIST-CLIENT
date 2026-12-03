/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.l_;
import com.blacklist.loader.features.donut.mz;
import com.blacklist.rig.RigTable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

@Environment(value=EnvType.CLIENT)
public final class lm {
    private static final lm s = new lm();
    public boolean G;

    private lm() {
    }

    public static lm o() {
        return s;
    }

    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient != null && minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                if (!(entity instanceof ItemEntity)) continue;
                ItemEntity itemEntity = (ItemEntity)entity;
                ItemStack itemStack = itemEntity.getStack();
                MapIdComponent mapIdComponent = itemStack.get(DataComponentTypes.field_49646);
                int n2 = mz.Us().y(mapIdComponent);
                if (this.G || n2 <= 0) continue;
                String string = Integer.toString(n2);
                l_.c(minecraftClient, RigTable.HIGHER_LOWER, "HigherLower", itemEntity, string, string, this.G);
            }
        }
        if (!this.G) {
            mz.Us().U();
        }
        mz.Us().tick(minecraftClient);
    }
}

