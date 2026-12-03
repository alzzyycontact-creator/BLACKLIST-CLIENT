/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.PlayerEntityRenderer
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.client.util.math.MatrixStack
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.player.FakeGirlfriend;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.modules.render.YartHit;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.emote.EmoteAnimation;
import com.blacklist.render.emote.EmotePose;
import com.blacklist.render.emote.EmoteRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntityRenderer.class})
public abstract class EmoteAvatarMixin {
    @Inject(method={"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void blacklist$extractEmote(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo callbackInfo) {
        try {
            Emotes.extract(playerLikeEntity, playerEntityRenderState, f);
        }
        catch (RuntimeException runtimeException) {
            ((EmoteRenderState)playerEntityRenderState).blacklist$setEmoteWeight(0.0f);
            BlacklistLog.once("Emotes", "Emote sampling failed; native pose kept", runtimeException);
        }
        if (((EmoteRenderState)playerEntityRenderState).blacklist$emoteWeight() > 0.0f) {
            return;
        }
        try {
            YartHit.extract(playerLikeEntity, playerEntityRenderState, f);
        }
        catch (RuntimeException runtimeException) {
            ((EmoteRenderState)playerEntityRenderState).blacklist$setEmoteWeight(0.0f);
            ((EmoteRenderState)playerEntityRenderState).blacklist$setEmoteProp(null, 0.0f);
            BlacklistLog.once("Yart", "Hit sampling failed; native pose kept", runtimeException);
        }
        if (((EmoteRenderState)playerEntityRenderState).blacklist$emoteWeight() > 0.0f) {
            return;
        }
        try {
            FakeGirlfriend.extract(playerLikeEntity, playerEntityRenderState, f);
        }
        catch (RuntimeException runtimeException) {
            ((EmoteRenderState)playerEntityRenderState).blacklist$setEmoteWeight(0.0f);
            ((EmoteRenderState)playerEntityRenderState).blacklist$setEmoteProp(null, 0.0f);
            BlacklistLog.once("FakeGirlfriend", "Hug sampling failed; native pose kept", runtimeException);
        }
    }

    @Inject(method={"setupTransforms(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;FF)V"}, at={@At(value="RETURN")})
    private void blacklist$emoteBody(PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, float f, float f2, CallbackInfo callbackInfo) {
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        if (emoteRenderState.blacklist$emoteWeight() > 0.0f) {
            EmotePose.body(matrixStack, emoteRenderState.blacklist$emoteSample(), emoteRenderState.blacklist$emoteWeight());
        }
    }

    @Mixin(value={PlayerEntityRenderState.class})
    public static abstract class State
    implements EmoteRenderState {
        @Unique
        private final float[] G = new float[EmoteAnimation.VALUES];
        @Unique
        private float R;
        @Unique
        private float E;
        @Unique
        private String M;

        @Override
        public float[] blacklist$emoteSample() {
            return this.G;
        }

        @Override
        public float blacklist$emoteWeight() {
            return this.R;
        }

        @Override
        public void blacklist$setEmoteWeight(float f) {
            this.R = f;
        }

        @Override
        public String blacklist$emoteProp() {
            return this.M;
        }

        @Override
        public float blacklist$emoteCycle() {
            return this.E;
        }

        @Override
        public void blacklist$setEmoteProp(String string, float f) {
            this.M = string;
            this.E = f;
        }
    }
}

