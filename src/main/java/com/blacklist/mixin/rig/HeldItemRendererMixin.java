/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.client.render.item.HeldItemRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.HeldMapRendererAccess;
import com.blacklist.rig.RigHooks;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.item.ItemStack;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.item.HeldItemRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={HeldItemRenderer.class})
public abstract class HeldItemRendererMixin
implements HeldMapRendererAccess {
    @Shadow
    private ItemStack mainHand;
    @Unique
    private Object z;

    @Override
    public Object blacklistRig$dealInput() {
        return this.z;
    }

    @Override
    public void blacklistRig$dealInput(Object object) {
        this.z = object;
    }

    @Inject(method={"renderItem(FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/network/ClientPlayerEntity;I)V"}, at={@At(value="HEAD")})
    private void blacklistRig$captureDealInput(float f, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, ClientPlayerEntity clientPlayerEntity, int n, CallbackInfo callbackInfo) {
        RigHooks.beforeHandsDraw(this, this.mainHand);
    }

    @ModifyVariable(method={"renderItem(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"}, at={@At(value="HEAD")}, argsOnly=true)
    private ItemStack blacklistRig$projectItem(ItemStack itemStack) {
        return this.G(itemStack);
    }

    @ModifyVariable(method={"renderFirstPersonMap"}, at={@At(value="HEAD")}, argsOnly=true)
    private ItemStack blacklistRig$projectMap(ItemStack itemStack) {
        return this.G(itemStack);
    }

    @Unique
    private ItemStack G(ItemStack itemStack) {
        if (itemStack != this.mainHand) {
            return itemStack;
        }
        return RigHooks.heldVisual(itemStack);
    }
}

