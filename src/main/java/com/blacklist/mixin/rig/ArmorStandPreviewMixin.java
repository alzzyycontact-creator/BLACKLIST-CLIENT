/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.decoration.ArmorStandEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.render.entity.ArmorStandEntityRenderer
 *  net.minecraft.client.render.entity.state.ArmorStandEntityRenderState
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.entity.ArmorStandEntityRenderer;
import net.minecraft.client.render.entity.state.ArmorStandEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ArmorStandEntityRenderer.class})
public class ArmorStandPreviewMixin {
    @Inject(method={"updateRenderState(Lnet/minecraft/entity/decoration/ArmorStandEntity;Lnet/minecraft/client/render/entity/state/ArmorStandEntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void blacklistRig$armor(ArmorStandEntity armorStandEntity, ArmorStandEntityRenderState armorStandEntityRenderState, float f, CallbackInfo callbackInfo) {
        ItemStack[] ItemStackArray = RigHooks.standArmor(armorStandEntity);
        if (ItemStackArray == null) {
            return;
        }
        armorStandEntityRenderState.equippedHeadStack = ItemStackArray[1];
        armorStandEntityRenderState.equippedChestStack = ItemStackArray[2];
        armorStandEntityRenderState.equippedLegsStack = ItemStackArray[3];
        armorStandEntityRenderState.equippedFeetStack = ItemStackArray[4];
    }
}

