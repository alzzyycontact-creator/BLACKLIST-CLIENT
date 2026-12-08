/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.gui.render.state.GuiRenderState
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.render.GuiWarp;
import com.blacklist.render.BlacklistLog;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={GuiRenderState.class})
public abstract class Ui3DRenderStateMixin
implements GuiWarp.Strata {
    @Unique
    private static final int L = 4;
    @Shadow
    @Final
    private List<?> rootLayers;
    @Unique
    private final int[] c = new int[4];
    @Unique
    private final int[] B = new int[4];
    @Unique
    private final GuiWarp.Projection[] G = new GuiWarp.Projection[4];
    @Unique
    private final boolean[] s = new boolean[4];
    @Unique
    private int i;
    @Unique
    private int y;
    @Unique
    private static boolean C;

    @Override
    public void blacklistWarpBegin(GuiWarp.Projection projection, boolean bl) {
        if (this.i == 4) {
            ++this.y;
            if (!C) {
                C = true;
                BlacklistLog.warn("GUI", "More than {} projected GUI ranges in one frame; extra content stays flat", 4);
            }
            return;
        }
        int n = this.i++;
        this.c[n] = this.rootLayers.size();
        this.B[n] = Integer.MAX_VALUE;
        this.G[n] = projection;
        this.s[n] = bl;
    }

    @Override
    public void blacklistWarpEnd() {
        if (this.y > 0) {
            --this.y;
            return;
        }
        if (this.i > 0) {
            this.B[this.i - 1] = this.rootLayers.size();
        }
    }

    @Inject(method={"clear"}, at={@At(value="HEAD")})
    private void blacklist$clearWarp(CallbackInfo callbackInfo) {
        Arrays.fill(this.G, null);
        this.y = 0;
        this.i = 0;
    }

    @WrapOperation(method={"forEachLayer(Ljava/util/function/Consumer;Lnet/minecraft/client/gui/render/state/GuiRenderState$LayerFilter;)V"}, at={@At(value="INVOKE", target="Ljava/util/List;get(I)Ljava/lang/Object;")})
    private Object F(List<?> list, int n, Operation<Object> operation) {
        int n2 = -1;
        for (int i = 0; i < this.i; ++i) {
            if (n < this.c[i] || n >= this.B[i]) continue;
            n2 = i;
            break;
        }
        if (n2 < 0) {
            GuiWarp.stratum(-1, null, false);
        } else {
            GuiWarp.stratum(n - this.c[n2], this.G[n2], this.s[n2]);
        }
        return operation.call(new Object[]{list, n});
    }

    @Inject(method={"forEachLayer(Ljava/util/function/Consumer;Lnet/minecraft/client/gui/render/state/GuiRenderState$LayerFilter;)V"}, at={@At(value="RETURN")})
    private void blacklist$leaveStrata(CallbackInfo callbackInfo) {
        GuiWarp.stratum(-1, null, false);
    }
}

