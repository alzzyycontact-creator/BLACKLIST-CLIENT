package com.blacklist.mixin;

import net.minecraft.client.network.ClientPlayerLikeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.blacklist.module.modules.render.GlassBodyFeatureRenderer;
import com.blacklist.module.modules.render.Glass;

/** Lets Glass Hands restyle your own body in third person (F5). */
@Mixin({PlayerEntityRenderer.class})
public abstract class PlayerEntityRendererGlassBodyMixin<T extends PlayerLikeEntity & ClientPlayerLikeEntity> extends LivingEntityRenderer<T, PlayerEntityRenderState, PlayerEntityModel> {
   protected PlayerEntityRendererGlassBodyMixin(Context context, PlayerEntityModel model, float shadowRadius) {
      super(context, model, shadowRadius);
   }

   @Inject(method = {"<init>"}, at = {@At("TAIL")})
   private void blacklist$addGlassBodyLayer(Context context, boolean slim, CallbackInfo ci) {
      this.addFeature(new GlassBodyFeatureRenderer(this, this::getTexture));
   }

   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void blacklist$markGlassBody(PlayerLikeEntity entity, PlayerEntityRenderState state, float tickProgress, CallbackInfo ci) {
      Glass.applyBodyGlass(entity, state);
   }
}
