/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.util.math.MatrixStack
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 */
package com.blacklist.render;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public final class Poses {
    public static void rotate(MatrixStack matrixStack, Quaternionfc quaternionfc) {
        matrixStack.multiply(quaternionfc);
    }

    public static void rotate(MatrixStack matrixStack, Matrix4fc matrix4fc) {
        matrixStack.multiplyPositionMatrix(matrix4fc);
    }

    private Poses() {
    }
}

