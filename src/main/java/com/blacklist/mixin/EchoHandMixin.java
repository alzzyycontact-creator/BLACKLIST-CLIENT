/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.render.GameRenderer
 *  org.joml.Matrix4f
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.EchoHand;
import com.blacklist.module.modules.render.HandChams;
import com.blacklist.render.HandOutlineRenderer;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={GameRenderer.class})
public abstract class EchoHandMixin {
    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapOperation(method={"renderWorld"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/GameRenderer;renderHand(FZLorg/joml/Matrix4f;)V")})
    private void O(GameRenderer gameRenderer, float f, boolean bl, Matrix4f matrix4f, Operation<Void> operation) {
        boolean bl2;
        if (gameRenderer.isRenderingPanorama()) {
            EchoHand.closeHands();
            HandChams.closeHand();
            HandOutlineRenderer.close();
        }
        boolean bl3 = bl2 = !gameRenderer.isRenderingPanorama() && StreamProofRuntime.splitsHand();
        if (bl2) {
            StreamProofRuntime.beforeVanillaHand();
            try {
                operation.call(new Object[]{gameRenderer, Float.valueOf(f), bl, matrix4f});
            }
            finally {
                StreamProofRuntime.afterVanillaHand();
            }
        }
        boolean glass = false;
        try {
            glass = !gameRenderer.isRenderingPanorama() && com.blacklist.module.modules.render.Glass.beginCapture();
        } catch (RuntimeException failure) {
            com.blacklist.module.modules.render.Glass.failSafe(failure);
        }
        boolean bl4 = !glass && !gameRenderer.isRenderingPanorama() && HandChams.beforeHand();
        boolean bl5 = !glass && !gameRenderer.isRenderingPanorama() && EchoHand.beforeHand();
        boolean bl6 = !glass && !gameRenderer.isRenderingPanorama() && HandOutlineRenderer.beforeHand();
        boolean bl7 = false;
        try {
            if (bl2) {
                StreamProofRuntime.moddedHand(() -> operation.call(new Object[]{gameRenderer, Float.valueOf(f), bl, matrix4f}));
            } else {
                operation.call(new Object[]{gameRenderer, Float.valueOf(f), bl, matrix4f});
            }
            bl7 = true;
        }
        finally {
            if(glass) {
                try { com.blacklist.module.modules.render.Glass.endCapture(bl7); }
                catch (RuntimeException failure) { com.blacklist.module.modules.render.Glass.failSafe(failure); }
            }
            if (bl4) {
                if (bl7) {
                    HandChams.afterHand();
                } else {
                    HandChams.closeHand();
                }
            }
            if (bl5) {
                if (bl7) {
                    EchoHand.afterHand();
                } else {
                    EchoHand.abortHand();
                }
            }
            if (bl6) {
                if (bl7) {
                    HandOutlineRenderer.afterHand();
                } else {
                    HandOutlineRenderer.close();
                }
            }
            if (bl2) {
                StreamProofRuntime.endHand();
            }
        }
    }
}

