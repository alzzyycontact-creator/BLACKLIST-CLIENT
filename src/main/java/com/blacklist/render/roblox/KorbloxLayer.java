/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.client.render.command.RenderCommandQueue
 *  net.minecraft.client.render.entity.feature.FeatureRendererContext
 *  net.minecraft.client.render.entity.feature.FeatureRenderer
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 *  net.minecraft.client.render.entity.LivingEntityRenderer
 */
package com.blacklist.render.roblox;

import com.blacklist.module.modules.render.HeadlessKorblox;
import com.blacklist.render.roblox.KorbloxLook;
import com.blacklist.render.roblox.RobloxAvatar;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.LivingEntityRenderer;

public final class KorbloxLayer
extends FeatureRenderer<PlayerEntityRenderState, PlayerEntityModel> {
    public KorbloxLayer(FeatureRendererContext<PlayerEntityRenderState, PlayerEntityModel> featureRendererContext) {
        super(featureRendererContext);
    }

    public void submit(MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n, PlayerEntityRenderState playerEntityRenderState, float f, float f2) {
        KorbloxLook korbloxLook = ((RobloxAvatar)playerEntityRenderState).blacklist$korblox();
        if (korbloxLook == null || playerEntityRenderState.invisible || playerEntityRenderState.spectator) {
            return;
        }
        int n2 = LivingEntityRenderer.getOverlay((LivingEntityRenderState)playerEntityRenderState, (float)0.0f);
        PlayerEntityModel playerEntityModel = (PlayerEntityModel)this.getContextModel();
        if (korbloxLook.right()) {
            HeadlessKorblox.submitLeg(matrixStack, (RenderCommandQueue)orderedRenderCommandQueue, playerEntityModel.rightLeg, korbloxLook, n, n2, false);
        }
        if (korbloxLook.left()) {
            HeadlessKorblox.submitLeg(matrixStack, (RenderCommandQueue)orderedRenderCommandQueue, playerEntityModel.leftLeg, korbloxLook, n, n2, true);
        }
    }
}

