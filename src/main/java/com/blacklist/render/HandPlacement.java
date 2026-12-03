/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.util.Window
 *  net.minecraft.client.render.item.ItemRenderState
 *  net.minecraft.util.Hand
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.model.ModelPart
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  org.joml.Vector3fc
 */
package com.blacklist.render;

import com.blacklist.module.modules.render.ViewModel;
import com.blacklist.render.Poses;
import com.blacklist.render.RenderFrameContext;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.util.Window;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.util.Hand;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.model.ModelPart;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class HandPlacement {
    private static final long w = 250000000L;
    private static final Accumulator[] k = new Accumulator[]{new Accumulator(), new Accumulator()};
    private static float Z;
    private static float r;
    private static int D;
    private static int T;
    private static long g;

    public static boolean capturing() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ViewModel viewModel = ViewModel.getInstance();
        return viewModel != null && viewModel.isRuntimeActive() && minecraftClient.player != null && minecraftClient.currentScreen != null && minecraftClient.currentScreen.getClass() == ChatScreen.class;
    }

    public static void beginFrame() {
        if (!HandPlacement.capturing()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Window window = minecraftClient.getWindow();
        float f = RenderFrameContext.hudFov();
        if (f <= 0.0f || window.getFramebufferHeight() <= 0) {
            return;
        }
        float f2 = (float)Math.tan(Math.toRadians(f) / 2.0);
        r = 1.0f / f2;
        Z = r * (float)window.getFramebufferHeight() / (float)window.getFramebufferWidth();
        D = window.getScaledWidth();
        T = window.getScaledHeight();
        ++g;
    }

    public static void captureItem(Hand hand2, boolean bl, MatrixStack matrixStack, ItemRenderState itemRenderState) {
        if (!HandPlacement.capturing() || r == 0.0f) {
            return;
        }
        Matrix4f matrix4f = new Matrix4f((Matrix4fc)RenderSystem.getModelViewStack()).mul((Matrix4fc)matrixStack.peek().getPositionMatrix());
        Accumulator accumulator = HandPlacement.K(hand2, bl);
        Vector3f vector3f = new Vector3f();
        itemRenderState.load(vector3fc -> accumulator.add((Vector3fc)matrix4f.transformPosition(vector3fc, vector3f)));
    }

    public static void captureArm(Hand hand2, boolean bl, MatrixStack matrixStack, ModelPart modelPart) {
        if (!HandPlacement.capturing() || r == 0.0f) {
            return;
        }
        Matrix4f matrix4f = new Matrix4f((Matrix4fc)RenderSystem.getModelViewStack());
        Accumulator accumulator = HandPlacement.K(hand2, bl);
        MatrixStack matrixStack2 = new MatrixStack();
        Poses.rotate(matrixStack2, (Matrix4fc)matrixStack.peek().getPositionMatrix());
        Vector3f vector3f = new Vector3f();
        modelPart.collectVertices(matrixStack2, vector3fc -> accumulator.add((Vector3fc)matrix4f.transformPosition(vector3fc, vector3f)));
    }

    public static void captureMesh(Hand hand2, boolean bl, MatrixStack matrixStack, float[] fArray, int n) {
        if (!HandPlacement.capturing() || r == 0.0f) {
            return;
        }
        Matrix4f matrix4f = new Matrix4f((Matrix4fc)RenderSystem.getModelViewStack()).mul((Matrix4fc)matrixStack.peek().getPositionMatrix());
        Accumulator accumulator = HandPlacement.K(hand2, bl);
        Vector3f vector3f = new Vector3f();
        for (int i = 0; i < fArray.length; i += 8) {
            accumulator.add((Vector3fc)matrix4f.transformPosition((float)n * fArray[i], fArray[i + 1], fArray[i + 2], vector3f));
        }
    }

    public static Bounds bounds(Hand hand2) {
        Accumulator accumulator = k[hand2.ordinal()];
        if (accumulator.count == 0 || System.nanoTime() - accumulator.time > 250000000L) {
            return null;
        }
        double d = accumulator.depth / (double)accumulator.count;
        int n = (int)Math.floor(accumulator.minX);
        int n2 = (int)Math.floor(accumulator.minY);
        return new Bounds(hand2, accumulator.left, n, n2, Math.max(1, (int)Math.ceil(accumulator.maxX) - n), Math.max(1, (int)Math.ceil(accumulator.maxY) - n2), 2.0 * d / (double)(Z * (float)D), 2.0 * d / (double)(r * (float)T));
    }

    private static Accumulator K(Hand hand2, boolean bl) {
        Accumulator accumulator = k[hand2.ordinal()];
        if (accumulator.frame != g) {
            accumulator.reset(g, bl);
        }
        accumulator.time = System.nanoTime();
        return accumulator;
    }

    private HandPlacement() {
    }

    private static final class Accumulator {
        long frame = -1L;
        long time;
        boolean left;
        int count;
        double minX;
        double minY;
        double maxX;
        double maxY;
        double depth;

        private Accumulator() {
        }

        void reset(long l, boolean bl) {
            this.frame = l;
            this.left = bl;
            this.count = 0;
            this.depth = 0.0;
            this.minY = Double.MAX_VALUE;
            this.minX = Double.MAX_VALUE;
            this.maxY = -1.7976931348623157E308;
            this.maxX = -1.7976931348623157E308;
        }

        void add(Vector3fc vector3fc) {
            if (vector3fc.z() > -0.01f) {
                return;
            }
            float f = -vector3fc.z();
            double d = (Z * vector3fc.x() / f + 1.0f) / 2.0f * (float)D;
            double d2 = (1.0f - r * vector3fc.y() / f) / 2.0f * (float)T;
            this.minX = Math.min(this.minX, d);
            this.maxX = Math.max(this.maxX, d);
            this.minY = Math.min(this.minY, d2);
            this.maxY = Math.max(this.maxY, d2);
            this.depth += (double)f;
            ++this.count;
        }
    }

    public record Bounds(Hand hand, boolean left, int x, int y, int width, int height, double unitsPerPixelX, double unitsPerPixelY) {
        public boolean contains(double d, double d2) {
            return d >= (double)this.x && d2 >= (double)this.y && d < (double)(this.x + this.width) && d2 < (double)(this.y + this.height);
        }
    }
}

