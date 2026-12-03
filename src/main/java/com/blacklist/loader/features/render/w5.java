/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.roblox.KorbloxLook
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.k;
import com.blacklist.render.roblox.KorbloxLook;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.model.ModelPart;

public final class w5 {
    private w5() {
    }

    public static boolean prepare() {
        return k.p();
    }

    public static void submit(MatrixStack matrixStack, RenderCommandQueue renderCommandQueue, ModelPart modelPart, KorbloxLook korbloxLook, int n2, int n3, boolean bl) {
        k.f(matrixStack, renderCommandQueue, modelPart, korbloxLook, n2, n3, bl);
    }

    public static void render(MatrixStack matrixStack, VertexConsumerProvider.Immediate immediate, ModelPart modelPart, KorbloxLook korbloxLook, int n2, int n3, boolean bl) {
        k.C(matrixStack, immediate, modelPart, korbloxLook, n2, n3, bl);
    }

    public static void U(MatrixStack.Entry entry, VertexConsumer vertexConsumer, KorbloxLook korbloxLook, int n2, int n3, boolean bl, boolean bl2) {
        k.o(entry, vertexConsumer, korbloxLook, n2, n3, bl, bl2);
    }
}

