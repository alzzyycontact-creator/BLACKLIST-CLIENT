/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.item.ItemModelManager
 *  net.minecraft.client.render.item.ItemRenderState
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemDisplayContext
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={ItemModelManager.class})
public abstract class ItemModelManagerMixin {
    @ModifyVariable(method={"updateForLivingEntity(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/entity/LivingEntity;)V"}, at={@At(value="HEAD")}, argsOnly=true)
    private ItemStack blacklistRig$applyPaperLivingVisual(ItemStack itemStack, ItemRenderState itemRenderState, ItemStack itemStack2, ItemDisplayContext itemDisplayContext, LivingEntity livingEntity) {
        return RigHooks.livingVisual(livingEntity, itemStack);
    }

    @ModifyVariable(method={"updateForNonLivingEntity(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/entity/Entity;)V"}, at={@At(value="HEAD")}, argsOnly=true)
    private ItemStack blacklistRig$applyPaperNonLivingVisual(ItemStack itemStack, ItemRenderState itemRenderState, ItemStack itemStack2, ItemDisplayContext itemDisplayContext, Entity entity) {
        return RigHooks.nonLivingVisual(entity, itemStack);
    }
}

