/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.command.RenderCommandQueue
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.VertexConsumerProvider$Immediate
 *  net.minecraft.client.model.ModelPart
 */
package com.blacklist.loader;

import com.blacklist.render.roblox.KorbloxLook;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.model.ModelPart;

public interface BoneSpike
extends AutoCloseable {
    public static final double MAX_LENGTH = 2.846153974533081;

    public boolean prepare();

    public void submit(MatrixStack var1, RenderCommandQueue var2, ModelPart var3, KorbloxLook var4, int var5, int var6, boolean var7);

    public void render(MatrixStack var1, VertexConsumerProvider$Immediate var2, ModelPart var3, KorbloxLook var4, int var5, int var6, boolean var7);

    @Override
    default public void close() {
    }
}

