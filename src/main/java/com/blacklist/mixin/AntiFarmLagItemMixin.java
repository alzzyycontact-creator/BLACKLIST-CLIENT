package com.blacklist.mixin;

import com.blacklist.module.modules.player.AntiFarmLag;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.entity.ItemEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class AntiFarmLagItemMixin {
    @Inject(method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V", at = @At("TAIL"))
    private void blacklist$farmItemDetail(ItemEntity entity, ItemEntityRenderState state, float tickProgress, CallbackInfo ci) {
        state.renderedAmount = AntiFarmLag.itemCopies(state.renderedAmount, entity.getX(), entity.getY(), entity.getZ());
    }
}
