/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.gameplay.ArmorFactory
 *  net.minecraft.component.type.EquippableComponent
 *  net.minecraft.entity.EquipmentSlot
 *  net.minecraft.entity.attribute.EntityAttributeModifier$Operation
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.entity.attribute.EntityAttributes
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.ArmorSwap;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.Setting;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.component.DataComponentTypes;

public class AutoArmor
extends Module {
    private final BooleanSetting O = new BooleanSetting("Diamond", "Equip diamond armor upgrades", true);
    private final BooleanSetting U = new BooleanSetting("Netherite", "Equip netherite armor upgrades", true);
    private final BooleanSetting Q = new BooleanSetting("Gold", "Equip gold armor upgrades", true);
    private final BooleanSetting W = new BooleanSetting("Iron", "Equip iron armor upgrades", true);
    private static final Set<Item> o = Set.of(Items.field_8805, Items.field_8058, Items.field_8348, Items.field_8285);
    private static final Set<Item> x = Set.of(Items.field_22027, Items.field_22028, Items.field_22029, Items.field_22030);
    private static final Set<Item> i = Set.of(Items.field_8862, Items.field_8678, Items.field_8416, Items.field_8753);
    private static final Set<Item> s = Set.of(Items.field_8743, Items.field_8523, Items.field_8396, Items.field_8660);
    private static final Set<Item> v = Set.of(Items.field_8283, Items.field_8873, Items.field_8218, Items.field_8313, Items.field_61343, Items.field_61344, Items.field_61345, Items.field_61346, Items.field_8090);
    private static final boolean u = AutoArmor.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<ArmorSwap> Y;
    private static Supplier<ArmorSwap> A;
    private final ArmorSwap k = u ? null : null;
    private final ArmorSwap.Host b = new ArmorSwap.Host(){

        @Override
        public boolean canEquip(ItemStack itemStack, EquipmentSlot equipmentSlot) {
            return AutoArmor.this.canEquip(itemStack, equipmentSlot);
        }

        @Override
        public int protection(ItemStack itemStack, EquipmentSlot equipmentSlot) {
            return AutoArmor.v(itemStack, equipmentSlot);
        }
    };

    public AutoArmor() {
        super("AutoArmor", "Puts on better armor for you, only from the types you allow", Category.PLAYER, -1);
        this.addSetting(this.O);
        this.addSetting(this.U);
        this.addSetting(this.Q);
        this.addSetting(this.W);
    }

    public List<Setting<?>> materialSettings() {
        return List.of(this.O, this.U, this.Q, this.W);
    }

    public boolean canEquip(ItemStack itemStack, EquipmentSlot equipmentSlot) {
        if (!AutoArmor.R(itemStack, equipmentSlot)) {
            return false;
        }
        Item item = itemStack.getItem();
        if (o.contains(item)) {
            return (Boolean)this.O.getValue();
        }
        if (x.contains(item)) {
            return (Boolean)this.U.getValue();
        }
        if (i.contains(item)) {
            return (Boolean)this.Q.getValue();
        }
        if (s.contains(item)) {
            return (Boolean)this.W.getValue();
        }
        return v.contains(item);
    }

    @Override
    public void onDisable() {
        ArmorSwap armorSwap;
        Object object = u ? (A == null ? null : A.get()) : (armorSwap = this.k);
        if (armorSwap != null) {
            armorSwap.reset();
        }
    }

    @Override
    public void onTick() {
        ArmorSwap armorSwap;
        if (!this.isInGame()) {
            return;
        }
        if (AutoArmor.mc.currentScreen != null) {
            return;
        }
        Object object = u ? (Y == null ? null : Y.get()) : (armorSwap = this.k);
        if (armorSwap != null) {
            armorSwap.tick(this.b);
        }
    }

    public static void useStreamedSwap(Supplier<ArmorSwap> supplier, Supplier<ArmorSwap> supplier2) {
        if (!u) {
            throw new IllegalStateException("The streamed AutoArmor host requires its bootstrap marker");
        }
        Y = Objects.requireNonNull(supplier);
        A = Objects.requireNonNull(supplier2);
    }

    private static boolean R(ItemStack itemStack, EquipmentSlot equipmentSlot) {
        if (itemStack.isEmpty()) {
            return false;
        }
        Item item = itemStack.getItem();
        if (!(o.contains(item) || x.contains(item) || i.contains(item) || s.contains(item) || v.contains(item))) {
            return false;
        }
        EquippableComponent equippableComponent = (EquippableComponent)itemStack.get(DataComponentTypes.field_54196);
        return equippableComponent != null && equippableComponent.comp_3174() == equipmentSlot;
    }

    private static int v(ItemStack itemStack, EquipmentSlot equipmentSlot) {
        if (itemStack.isEmpty() || !AutoArmor.R(itemStack, equipmentSlot)) {
            return -1;
        }
        double[] dArray = new double[]{0.0};
        itemStack.applyAttributeModifiers(equipmentSlot, (registryEntry, value) -> {
            if (registryEntry.matches(EntityAttributes.field_23724) && value.comp_2450() == EntityAttributeModifier.Operation.field_6328) {
                dArray[0] = dArray[0] + value.value();
            }
        });
        return (int)Math.round(dArray[0]);
    }
}

