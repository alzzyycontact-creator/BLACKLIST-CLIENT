/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.l_;
import com.blacklist.loader.features.donut.md;
import com.blacklist.rig.RigTable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

@Environment(value=EnvType.CLIENT)
public class d {
    private static final d x = new d();
    public boolean V;

    private d() {
    }

    public static d K() {
        return x;
    }

    public void F() {
        md.XL().Xf();
    }

    public void R() {
        md.XL().X4();
    }

    public void S() {
        md.XL().U();
    }

    public String pendingLabel() {
        return md.XL().pendingLabel();
    }

    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient != null && minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                if (!(entity instanceof ItemEntity)) continue;
                ItemEntity itemEntity = (ItemEntity)entity;
                ItemStack itemStack = itemEntity.getStack();
                MapIdComponent mapIdComponent = itemStack.get(DataComponentTypes.field_49646);
                int n2 = md.XL().y(mapIdComponent);
                boolean bl = itemStack.isOf(Items.WITHER_SKELETON_SKULL);
                if ((this.V || n2 <= 0) && !bl) continue;
                String string = bl ? "Wither Skull (Lose)" : Integer.toString(n2);
                l_.c(minecraftClient, RigTable.ODD_EVEN, "Odd/Even", itemEntity, string, string, this.V);
            }
        }
        if (!this.V) {
            md.XL().U();
            return;
        }
        md.XL().tick(minecraftClient);
    }
}

