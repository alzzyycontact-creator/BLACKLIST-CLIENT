/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.PlayerEntityRenderer
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.client.render.entity.EntityRendererFactory$Context
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.loader.BodyCurves;
import com.blacklist.module.modules.render.Boobs;
import com.blacklist.render.BlacklistLog;
import java.util.Arrays;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntityRenderer.class})
public abstract class BoobsAvatarMixin {
    @Inject(method={"<init>(Lnet/minecraft/client/render/entity/EntityRendererFactory$Context;Z)V"}, at={@At(value="TAIL")})
    private void blacklist$boobsSkin(EntityRendererFactory.Context context, boolean bl, CallbackInfo callbackInfo) {
        Boobs.mark(((PlayerEntityRenderer)(Object)this).getModel(), 1);
    }

    @Inject(method={"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void blacklist$extractBoobs(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo callbackInfo) {
        try {
            Boobs.extract(playerLikeEntity, playerEntityRenderState, f);
        }
        catch (RuntimeException runtimeException) {
            BodyCurves.Wearer wearer = (BodyCurves.Wearer)playerEntityRenderState;
            wearer.blacklist$boobs(0.0f);
            wearer.blacklist$butt(0.0f);
            Arrays.fill(wearer.blacklist$motion(), 0.0f);
            BlacklistLog.once("Boobs", "Boobs extraction failed; the native flat chest and back are kept", runtimeException);
        }
    }

    @Mixin(value={PlayerEntityRenderState.class})
    public static abstract class State
    implements BodyCurves.Wearer {
        @Unique
        private float g;
        @Unique
        private float I;
        @Unique
        private final float[] z = new float[5];

        @Override
        public float blacklist$boobs() {
            return this.g;
        }

        @Override
        public void blacklist$boobs(float f) {
            this.g = f;
        }

        @Override
        public float blacklist$butt() {
            return this.I;
        }

        @Override
        public void blacklist$butt(float f) {
            this.I = f;
        }

        @Override
        public float[] blacklist$motion() {
            return this.z;
        }
    }
}

