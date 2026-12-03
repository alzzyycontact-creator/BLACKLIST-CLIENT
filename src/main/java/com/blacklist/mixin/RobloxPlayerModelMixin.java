/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.render.roblox.RobloxAvatar;
import com.blacklist.render.roblox.RobloxCosmetics;
import com.blacklist.render.roblox.RobloxModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntityModel.class})
public abstract class RobloxPlayerModelMixin
implements RobloxModel {
    private static final String q = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V";
    @Unique
    private boolean u;
    @Unique
    private boolean H;

    @Override
    public void blacklist$markSkin() {
        this.u = true;
    }

    @Inject(method={"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"}, at={@At(value="HEAD")})
    private void blacklist$restoreHead(PlayerEntityRenderState playerEntityRenderState, CallbackInfo callbackInfo) {
        if (!this.H) {
            return;
        }
        ((PlayerEntityModel)(Object)this).head.visible = true;
        this.H = false;
    }

    @Inject(method={"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"}, at={@At(value="TAIL")})
    private void blacklist$roblox(PlayerEntityRenderState playerEntityRenderState, CallbackInfo callbackInfo) {
        RobloxAvatar robloxAvatar = (RobloxAvatar)playerEntityRenderState;
        if (RobloxCosmetics.hideParts((PlayerEntityModel)(Object)this, this.u, robloxAvatar.blacklist$headless(), robloxAvatar.blacklist$korblox())) {
            this.H = true;
        }
    }
}

