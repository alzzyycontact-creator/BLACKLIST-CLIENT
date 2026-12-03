/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.client.render.entity.state.ItemEntityRenderState
 *  net.minecraft.entity.ItemEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.render.entity.ItemEntityRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.SpawnerHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ItemEntityRenderer.class})
public abstract class ItemEntityRendererSpawnerMixin {
    @ModifyExpressionValue(method={"updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/ItemEntity;getStack()Lnet/minecraft/item/ItemStack;")})
    private ItemStack w(ItemStack itemStack, ItemEntity itemEntity) {
        SpawnerHooks.protectRealDrop(itemEntity);
        if (!SpawnerHooks.active()) {
            return itemStack;
        }
        return SpawnerHooks.suppressesGroundItem(itemEntity) ? ItemStack.EMPTY : SpawnerHooks.displayStack(itemStack);
    }

    @Inject(method={"updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void fakeSpawner$hideMinedDrop(ItemEntity itemEntity, ItemEntityRenderState itemEntityRenderState, float f, CallbackInfo callbackInfo) {
        if (SpawnerHooks.active() && SpawnerHooks.hidesItemDrop(itemEntity)) {
            itemEntityRenderState.invisible = true;
            itemEntityRenderState.itemRenderState.clear();
            itemEntityRenderState.renderedAmount = 0;
        }
    }
}

