/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.entity.EquipmentSlot
 *  net.minecraft.entity.attribute.EntityAttributeInstance
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.hud.InGameHud
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.entity.attribute.EntityAttributes
 *  net.minecraft.registry.entry.RegistryEntry
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.render.RenderTickCounter
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={InGameHud.class})
public class InGameHudMixin {
    @Shadow
    private ItemStack currentStack;
    private ItemStack q;

    @WrapOperation(method={"renderCrosshair", "renderHotbar"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;getAttackCooldownProgress(F)F")})
    private float M(ClientPlayerEntity clientPlayerEntity, float f, Operation<Float> operation) {
        return RigHooks.swapFreezing() ? 1.0f : ((Float)operation.call(new Object[]{clientPlayerEntity, Float.valueOf(f)})).floatValue();
    }

    @WrapOperation(method={"renderArmor"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerEntity;getArmor()I")})
    private static int a(PlayerEntity playerEntity, Operation<Integer> operation) {
        EquipmentSlot[] EquipmentSlotArray;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (playerEntity != minecraftClient.player) {
            return (Integer)operation.call(new Object[]{playerEntity});
        }
        ItemStack[] ItemStackArray = RigHooks.playerArmor();
        if (ItemStackArray == null) {
            return (Integer)operation.call(new Object[]{playerEntity});
        }
        RegistryEntry registryEntry = EntityAttributes.field_23724;
        EntityAttributeInstance entityAttributeInstance2 = playerEntity.getAttributeInstance(registryEntry);
        if (entityAttributeInstance2 == null) {
            return (Integer)operation.call(new Object[]{playerEntity});
        }
        EntityAttributeInstance entityAttributeInstance3 = new EntityAttributeInstance(registryEntry, entityAttributeInstance -> {});
        entityAttributeInstance3.setFrom(entityAttributeInstance2);
        for (EquipmentSlot equipmentSlot : EquipmentSlotArray = new EquipmentSlot[]{EquipmentSlot.field_6169, EquipmentSlot.field_6174, EquipmentSlot.field_6172, EquipmentSlot.field_6166}) {
            playerEntity.getEquippedStack(equipmentSlot).applyAttributeModifiers(equipmentSlot, (value3, value2) -> {
                if (value3.equals((Object)registryEntry)) {
                    entityAttributeInstance3.removeModifier(value2.comp_2447());
                }
            });
        }
        for (int i = 0; i < EquipmentSlotArray.length; ++i) {
            ItemStackArray[i + 1].applyAttributeModifiers(EquipmentSlotArray[i], (value3, value2) -> {
                if (value3.equals((Object)registryEntry)) {
                    entityAttributeInstance3.updateModifier(value2);
                }
            });
        }
        return MathHelper.floor((double)entityAttributeInstance3.getValue());
    }

    @WrapOperation(method={"tick()V"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerInventory;getSelectedStack()Lnet/minecraft/item/ItemStack;")})
    private ItemStack J(PlayerInventory playerInventory, Operation<ItemStack> operation) {
        return RigHooks.selectedItemVisual((ItemStack)operation.call(new Object[]{playerInventory}));
    }

    @ModifyVariable(method={"renderHotbarItem"}, at={@At(value="HEAD")}, argsOnly=true)
    private ItemStack blacklistRig$spoofHotbarItemStack(ItemStack itemStack, DrawContext drawContext, int n, int n2, RenderTickCounter renderTickCounter, PlayerEntity playerEntity, ItemStack itemStack2, int n3) {
        return RigHooks.hotbarVisual(itemStack, playerEntity, n3);
    }

    @WrapOperation(method={"renderHotbarItem"}, at={@At(value="INVOKE", target="Lnet/minecraft/item/ItemStack;getBobbingAnimationTime()I")}, require=1)
    private int R(ItemStack itemStack, Operation<Integer> operation) {
        return RigHooks.hotbarBobAllowed(itemStack) ? (Integer)operation.call(new Object[]{itemStack}) : 0;
    }

    @WrapOperation(method={"renderHotbar"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerInventory;getSelectedSlot()I")})
    private int X(PlayerInventory playerInventory, Operation<Integer> operation) {
        Integer n = RigHooks.hotbarSelection();
        return n == null ? (Integer)operation.call(new Object[]{playerInventory}) : n;
    }

    @Inject(method={"renderHeldItemTooltip"}, at={@At(value="HEAD")})
    private void blacklistRig$spoofHeldItemTooltipName(DrawContext drawContext, CallbackInfo callbackInfo) {
        if (this.currentStack == null) {
            return;
        }
        ItemStack itemStack = RigHooks.heldNameVisual(this.currentStack);
        if (itemStack == null) {
            return;
        }
        this.q = this.currentStack;
        this.currentStack = itemStack;
    }

    @Inject(method={"renderHeldItemTooltip"}, at={@At(value="RETURN")})
    private void blacklistRig$restoreHeldItemTooltipStack(DrawContext drawContext, CallbackInfo callbackInfo) {
        if (this.q == null) {
            return;
        }
        this.currentStack = this.q;
        this.q = null;
    }
}

