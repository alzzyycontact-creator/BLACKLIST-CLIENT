/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.RenderLayer
 *  net.minecraft.client.util.math.MatrixStack$Entry
 *  net.minecraft.client.render.VertexConsumer
 *  org.joml.Matrix4f
 */
package com.blacklist.loader;

import com.blacklist.render.GeometrySink;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4f;

public interface MenuPicture
extends GeometrySink {
    public void submit(Stage var1, Native var2);

    public void coin(int var1, Matrix4f var2);

    public record Native(RenderLayer type, Emitter emitter) {
    }

    @FunctionalInterface
    public static interface Emitter {
        public void emit(MatrixStack.Entry var1, VertexConsumer var2);
    }

    public static enum Stage {

        OPAQUE,
        LAST;

    }
}

