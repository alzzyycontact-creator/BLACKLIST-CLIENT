/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.BipedEntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.model.BipedEntityModel
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.cosmetic.WalkModelState;
import com.blacklist.render.emote.EmotePose;
import com.blacklist.render.emote.EmoteRenderState;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={BipedEntityModel.class})
public abstract class EmoteModelMixin {
    @Inject(method={"setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V"}, at={@At(value="TAIL")})
    private void blacklist$emotePose(BipedEntityRenderState bipedEntityRenderState, CallbackInfo callbackInfo) {
        if (!(bipedEntityRenderState instanceof EmoteRenderState)) {
            return;
        }
        EmoteRenderState emoteRenderState = (EmoteRenderState)bipedEntityRenderState;
        float f = emoteRenderState.blacklist$emoteWeight();
        if (f <= 0.0f) {
            return;
        }
        EmotePose.apply((BipedEntityModel)(Object)this, emoteRenderState.blacklist$emoteSample(), f);
        if ((Object)this instanceof PlayerEntityModel && bipedEntityRenderState instanceof PlayerEntityRenderState) {
            PlayerEntityRenderState playerEntityRenderState = (PlayerEntityRenderState)bipedEntityRenderState;
            float[] fArray = EmotePose.bends(emoteRenderState.blacklist$emoteSample(), f);
            if (fArray != null) {
                ((WalkModelState)((Object)this)).blacklistApplyJoints(fArray, playerEntityRenderState);
            }
        }
    }
}

