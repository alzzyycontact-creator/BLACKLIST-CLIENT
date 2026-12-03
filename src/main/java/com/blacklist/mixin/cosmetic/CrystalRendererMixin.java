/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.client.render.entity.state.EndCrystalEntityRenderState
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.render.command.ModelCommandRenderer$CrumblingOverlayCommand
 *  net.minecraft.client.render.RenderLayers
 *  net.minecraft.entity.decoration.EndCrystalEntity
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.EndCrystalEntityRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.cosmetic;

import com.blacklist.cosmetic.CrystalChams;
import com.blacklist.cosmetic.CrystalIdentity;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.ModelCommandRenderer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;
import net.minecraft.client.model.Model;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={EndCrystalEntityRenderer.class})
public class CrystalRendererMixin {
    @WrapOperation(method={"method_3908(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V")})
    private void v(MatrixStack matrixStack, float f, float f2, float f3, Operation<Void> operation) {
        CrystalChams crystalChams = CrystalChams.getInstance();
        float f4 = crystalChams == null ? 1.0f : crystalChams.scale();
        operation.call(new Object[]{matrixStack, Float.valueOf(f * f4), Float.valueOf(f2 * f4), Float.valueOf(f3 * f4)});
    }

    @WrapOperation(method={"method_3908(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V")})
    private <S> void n(OrderedRenderCommandQueue orderedRenderCommandQueue, Model<S> model, S s, MatrixStack matrixStack, RenderLayer renderLayer, int n, int n2, int n3, ModelCommandRenderer.CrumblingOverlayCommand crumblingOverlayCommand, Operation<Void> operation) {
        int n4;
        RenderLayer renderLayer2;
        CrystalChams crystalChams = CrystalChams.getInstance();
        if (crystalChams != null && crystalChams.replaces(s)) {
            return;
        }
        if (crystalChams == null || !crystalChams.changesMaterial()) {
            operation.call(new Object[]{orderedRenderCommandQueue, model, s, matrixStack, renderLayer, n, n2, n3, crumblingOverlayCommand});
            return;
        }
        Identifier identifier = Identifier.ofVanilla((String)"textures/entity/end_crystal/end_crystal.png");
        RenderLayer renderLayer3 = crystalChams.fullBright() ? RenderLayers.entityTranslucentEmissive((Identifier)identifier) : (renderLayer2 = crystalChams.translucent() ? RenderLayers.entityTranslucent((Identifier)identifier) : model.getLayer(identifier));
        if (s instanceof EndCrystalEntityRenderState) {
            EndCrystalEntityRenderState endCrystalEntityRenderState = (EndCrystalEntityRenderState)s;
            n4 = (int)(endCrystalEntityRenderState.x * 7.0 + endCrystalEntityRenderState.z * 13.0);
        } else {
            n4 = 0;
        }
        int n5 = n4;
        orderedRenderCommandQueue.submitModel(model, s, matrixStack, renderLayer2, crystalChams.fullBright() ? 0xF000F0 : n, n2, crystalChams.tint(n5), null, n3, crumblingOverlayCommand);
    }

    @Inject(method={"getYOffset"}, at={@At(value="RETURN")}, cancellable=true)
    private static void blacklistCrystalBob(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        CrystalChams crystalChams = CrystalChams.getInstance();
        if (crystalChams != null) {
            callbackInfoReturnable.setReturnValue((Object)Float.valueOf(callbackInfoReturnable.getReturnValueF() * crystalChams.bounce()));
        }
    }

    @Inject(method={"method_62417(Lnet/minecraft/entity/decoration/EndCrystalEntity;Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;F)V"}, at={@At(value="TAIL")})
    private void blacklistCrystalBase(EndCrystalEntity endCrystalEntity, EndCrystalEntityRenderState endCrystalEntityRenderState, float f, CallbackInfo callbackInfo) {
        Boolean bl;
        ((CrystalIdentity)endCrystalEntityRenderState).blacklistCrystalId(endCrystalEntity.getId());
        CrystalChams crystalChams = CrystalChams.getInstance();
        Boolean bl2 = bl = crystalChams == null ? null : crystalChams.baseOverride();
        if (bl != null) {
            endCrystalEntityRenderState.baseVisible = bl;
        }
    }
}

