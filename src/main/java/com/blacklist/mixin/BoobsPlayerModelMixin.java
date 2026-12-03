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

import com.blacklist.loader.BodyCurves;
import com.blacklist.module.modules.render.Boobs;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerEntityModel.class})
public abstract class BoobsPlayerModelMixin
implements BodyCurves.Target {
    @Unique
    private int m;
    @Unique
    private Object j;

    @Override
    public void blacklist$boobsKind(int n) {
        this.m = n;
    }

    @Inject(method={"setAngles(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;)V"}, at={@At(value="TAIL")})
    private void blacklist$boobs(PlayerEntityRenderState playerEntityRenderState, CallbackInfo callbackInfo) {
        if (this.m == 0) {
            return;
        }
        BodyCurves.Wearer wearer = (BodyCurves.Wearer)playerEntityRenderState;
        this.j = Boobs.apply((PlayerEntityModel)(Object)this, this.j, this.m, wearer.blacklist$boobs(), wearer.blacklist$butt(), wearer.blacklist$motion());
    }
}

