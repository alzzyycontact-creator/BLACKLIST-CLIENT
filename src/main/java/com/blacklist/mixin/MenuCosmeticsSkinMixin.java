/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.render.PlayerSkinGuiElementRenderer
 *  net.minecraft.client.gui.render.SpecialGuiElementRenderer
 *  net.minecraft.client.gui.render.state.special.PlayerSkinGuiElementRenderState
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumerProvider$Immediate
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.gui.menu.MenuCosmetics;
import com.blacklist.gui.menu.MenuPlayerModel;
import net.minecraft.client.gui.render.PlayerSkinGuiElementRenderer;
import net.minecraft.client.gui.render.SpecialGuiElementRenderer;
import net.minecraft.client.gui.render.state.special.PlayerSkinGuiElementRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerSkinGuiElementRenderer.class})
public abstract class MenuCosmeticsSkinMixin
extends SpecialGuiElementRenderer<PlayerSkinGuiElementRenderState> {
    private static final String N = "renderToTexture(Lnet/minecraft/client/gui/render/state/pip/GuiSkinRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V";
    @Unique
    private final Matrix4f c = new Matrix4f();
    @Unique
    private final Matrix4f blacklist$beforeEmoteBody = new Matrix4f();

    protected MenuCosmeticsSkinMixin(VertexConsumerProvider.Immediate immediate) {
        super(immediate);
    }

    @Inject(method={"render(Lnet/minecraft/client/gui/render/state/special/PlayerSkinGuiElementRenderState;Lnet/minecraft/client/util/math/MatrixStack;)V"}, at={@At(value="HEAD")})
    private void blacklist$picture(PlayerSkinGuiElementRenderState playerSkinGuiElementRenderState, MatrixStack matrixStack, CallbackInfo callbackInfo) {
        this.blacklist$beforeEmoteBody.set(matrixStack.peek().getPositionMatrix());
        PlayerEntityModel playerEntityModel = playerSkinGuiElementRenderState.playerModel();
        if (playerEntityModel instanceof MenuPlayerModel) {
            MenuPlayerModel menuPlayerModel = (MenuPlayerModel)playerEntityModel;
            menuPlayerModel.carry(matrixStack);
        }
        this.c.set((Matrix4fc)matrixStack.peek().getPositionMatrix());
    }

    @Inject(method={"render(Lnet/minecraft/client/gui/render/state/special/PlayerSkinGuiElementRenderState;Lnet/minecraft/client/util/math/MatrixStack;)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;draw()V", shift=At.Shift.AFTER)})
    private void blacklist$cosmetics(PlayerSkinGuiElementRenderState playerSkinGuiElementRenderState, MatrixStack matrixStack, CallbackInfo callbackInfo) {
        MenuCosmetics.submit(playerSkinGuiElementRenderState, (Matrix4fc)this.c, matrixStack, this.vertexConsumers);
        if (playerSkinGuiElementRenderState.playerModel() instanceof MenuPlayerModel model && model.hasMenuEmote()) {
            MatrixStack worldPropStack = new MatrixStack();
            worldPropStack.peek().getPositionMatrix().set(new Matrix4f(this.blacklist$beforeEmoteBody)
                    .mul(new Matrix4f(this.c).invert()).mul(matrixStack.peek().getPositionMatrix()));
            com.blacklist.gui.menu.MenuEmoteProps.render(model, matrixStack, worldPropStack, this.vertexConsumers);
        }
    }
}

