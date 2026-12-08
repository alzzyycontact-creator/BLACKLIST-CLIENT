/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.component.type.PiercingWeaponComponent
 *  net.minecraft.component.type.SwingAnimationComponent
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.network.ClientPlayerInteractionManager
 *  net.minecraft.component.DataComponentTypes
 *  org.jspecify.annotations.Nullable
 */
package com.blacklist.control;

import net.minecraft.component.type.PiercingWeaponComponent;
import net.minecraft.component.type.SwingAnimationComponent;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.component.DataComponentTypes;
import org.jspecify.annotations.Nullable;

public final class Swings {
    public static void attack(LivingEntity livingEntity, Hand hand) {
        livingEntity.swingHand(hand);
    }

    public static void use(LivingEntity livingEntity, Hand hand) {
        livingEntity.swingHand(hand);
    }

    public static boolean swinging(LivingEntity livingEntity) {
        return livingEntity.handSwinging;
    }

    public static @Nullable Hand arm(LivingEntity livingEntity) {
        return livingEntity.handSwinging ? livingEntity.preferredHand : null;
    }

    public static int time(LivingEntity livingEntity) {
        return livingEntity.handSwingTicks;
    }

    public static boolean starting(LivingEntity livingEntity) {
        return livingEntity.handSwinging && livingEntity.handSwingTicks < 0;
    }

    public static SwingAnimationComponent animation(ItemStack itemStack) {
        return itemStack.getSwingAnimation();
    }

    public static void piercingAttack(ClientPlayerInteractionManager clientPlayerInteractionManager, ItemStack itemStack) {
        clientPlayerInteractionManager.attackWithPiercingWeapon((PiercingWeaponComponent)itemStack.get(DataComponentTypes.PIERCING_WEAPON));
    }

    private Swings() {
    }
}

