/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.decoration.ItemFrameEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.entity.data.TrackedData
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.rig;

import com.blacklist.rig.RigHooks;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.data.TrackedData;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ItemFrameEntity.class})
public class ArrowFrameVisualMixin {
    @Shadow
    @Final
    private static TrackedData<ItemStack> ITEM_STACK;

    @Inject(method={"onTrackedDataSet(Lnet/minecraft/entity/data/TrackedData;)V"}, at={@At(value="HEAD")})
    private void arrow$realItemChanged(TrackedData<?> trackedData, CallbackInfo callbackInfo) {
        ItemFrameEntity itemFrameEntity = (ItemFrameEntity)(Object)this;
        if (itemFrameEntity.getEntityWorld().isClient() && ITEM_STACK.equals(trackedData)) {
            RigHooks.frameItemChanged(itemFrameEntity);
        }
    }

    @Inject(method={"getHeldItemStack"}, at={@At(value="RETURN")}, cancellable=true)
    private void arrow$frame(CallbackInfoReturnable<ItemStack> callbackInfoReturnable) {
        ItemFrameEntity itemFrameEntity = (ItemFrameEntity)(Object)this;
        if (!itemFrameEntity.getEntityWorld().isClient()) {
            return;
        }
        ItemStack itemStack = RigHooks.frameVisual(itemFrameEntity);
        if (itemStack != null) {
            callbackInfoReturnable.setReturnValue(itemStack);
        }
    }
}

