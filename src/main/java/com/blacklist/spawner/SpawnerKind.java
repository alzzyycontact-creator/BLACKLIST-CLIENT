/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.mojang.serialization.DynamicOps
 *  com.mojang.serialization.JsonOps
 *  net.minecraft.component.type.TooltipDisplayComponent
 *  net.minecraft.entity.EntityType
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.item.ItemConvertible
 *  net.minecraft.component.type.ProfileComponent
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.spawner;

import com.google.gson.JsonObject;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ItemConvertible;
import net.minecraft.component.type.ProfileComponent;
import net.minecraft.component.DataComponentTypes;

public enum SpawnerKind {

        SKELETON("Skeleton", EntityType.field_6137, Items.field_8606, Items.field_8107, null),
        IRON_GOLEM("Iron Golem", EntityType.field_6147, Items.field_8620, Items.AIR, "MHF_Golem"),
        PIGLIN("Zombified Piglin", EntityType.field_6050, Items.field_8511, Items.field_8397, "MHF_PigZombie");
    public final String label;
    public final EntityType<?> entity;
    public final Item primary;
    public final Item secondary;
    private final String O;
    private ProfileComponent W;

    private SpawnerKind(String string2, EntityType<?> entityType, Item item, Item item2, String string3) {
        this.label = string2;
        this.entity = entityType;
        this.primary = item;
        this.secondary = item2;
        this.O = string3;
    }

    public ItemStack head() {
        ItemStack itemStack = new ItemStack((ItemConvertible)(this.O == null ? Items.SKELETON_SKULL : Items.PLAYER_HEAD));
        if (this.O != null) {
            if (this.W == null) {
                JsonObject jsonObject = new JsonObject();
                jsonObject.addProperty("name", this.O);
                this.W = (ProfileComponent)ProfileComponent.CODEC.parse((DynamicOps)JsonOps.INSTANCE, (Object)jsonObject).getOrThrow();
            }
            itemStack.set(DataComponentTypes.field_49617, (Object)this.W);
            itemStack.set(DataComponentTypes.field_56400, (Object)TooltipDisplayComponent.DEFAULT.with(DataComponentTypes.field_49617, true));
        }
        return itemStack;
    }

    public static boolean isLoot(Item item) {
        for (SpawnerKind spawnerKind : SpawnerKind.values()) {
            if (item != spawnerKind.primary && (item == Items.AIR || item != spawnerKind.secondary)) continue;
            return true;
        }
        return false;
    }
    }

