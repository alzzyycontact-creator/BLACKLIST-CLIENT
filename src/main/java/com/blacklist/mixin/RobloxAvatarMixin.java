/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.PlayerEntityRenderer
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.client.render.entity.feature.FeatureRendererContext
 *  net.minecraft.client.render.entity.EntityRendererFactory$Context
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.mixin.RobloxLayerAccessor;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.roblox.KorbloxLayer;
import com.blacklist.render.roblox.KorbloxLook;
import com.blacklist.render.roblox.RobloxAvatar;
import com.blacklist.render.roblox.RobloxCosmetics;
import com.blacklist.render.roblox.RobloxModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntityRenderer.class})
public abstract class RobloxAvatarMixin {
    @Inject(method={"<init>(Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;Z)V"}, at={@At(value="TAIL")})
    private void blacklist$korbloxLayer(EntityRendererFactory.Context context, boolean bl, CallbackInfo callbackInfo) {
        PlayerEntityRenderer playerEntityRenderer = (PlayerEntityRenderer)(Object)this;
        ((RobloxModel)playerEntityRenderer.getModel()).blacklist$markSkin();
        ((RobloxLayerAccessor)((Object)this)).blacklist$addLayer(new KorbloxLayer((FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel>)playerEntityRenderer));
    }

    @Inject(method={"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void blacklist$extractRoblox(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo callbackInfo) {
        try {
            RobloxCosmetics.extract(playerLikeEntity, playerEntityRenderState);
        }
        catch (RuntimeException runtimeException) {
            RobloxCosmetics.reset(playerEntityRenderState);
            BlacklistLog.once("Roblox", "Headless/Korblox extraction failed; native head and legs kept", runtimeException);
        }
    }

    @Mixin(value={PlayerEntityRenderState.class})
    public static abstract class State
    implements RobloxAvatar {
        @Unique
        private int k;
        @Unique
        private KorbloxLook L;

        @Override
        public int blacklist$headless() {
            return this.k;
        }

        @Override
        public KorbloxLook blacklist$korblox() {
            return this.L;
        }

        @Override
        public void blacklist$roblox(int n, KorbloxLook korbloxLook) {
            this.k = n;
            this.L = korbloxLook;
        }
    }
}

