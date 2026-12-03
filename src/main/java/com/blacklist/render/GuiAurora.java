/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.buffers.GpuBuffer
 *  com.mojang.blaze3d.buffers.Std140Builder
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  com.mojang.blaze3d.pipeline.RenderPipeline$Snippet
 *  com.mojang.blaze3d.platform.DepthTestFunction
 *  com.mojang.blaze3d.systems.CommandEncoder
 *  com.mojang.blaze3d.systems.RenderPass
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.FilterMode
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  com.mojang.blaze3d.vertex.VertexFormat$class_5596
 *  net.minecraft.client.util.Window
 *  net.minecraft.client.gl.UniformType
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.texture.TextureSetup
 *  net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState
 *  net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
 *  net.minecraft.client.gl.GpuSampler
 *  net.minecraft.client.render.VertexFormats
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gl.SimpleFramebuffer
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.render.ColorUtil;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.render.ShaderManager;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.OptionalInt;
import net.minecraft.client.util.Window;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.TexturedQuadGuiElementRenderState;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;

public final class GuiAurora {
    private static final RenderPipeline p = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Identifier.of((String)"blacklist-client", (String)"gui_aurora")).withVertexShader(Identifier.of((String)"blacklist-client", (String)"post/fullscreen")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"gui/aurora")).withUniform("AuroraParameters", UniformType.field_60031).withVertexFormat(VertexFormats.EMPTY, VertexFormat.class_5596.field_27379).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    public static final int PARAMETER_BYTES = 112;
    private static final long F = System.nanoTime();
    private static SimpleFramebuffer I;
    private static GpuBuffer a;
    private static int j;
    private static boolean l;
    private static long S;

    private GuiAurora() {
    }

    public static boolean draw(DrawContext drawContext, int n, int n2, double d, int n3, int n4, boolean bl, boolean bl2, Style style, double d2) {
        if (n <= 0 || n2 <= 0 || d <= 0.0) {
            return true;
        }
        if (j != PostEffects.resourceGeneration) {
            GuiAurora.close();
            j = PostEffects.resourceGeneration;
            l = false;
        }
        if (l) {
            return false;
        }
        try {
            Window window = MinecraftClient.getInstance().getWindow();
            double d3 = Math.min(1.0, 640.0 / (double)Math.max(1, window.getFramebufferWidth()));
            int n5 = Math.max(1, (int)Math.round((double)window.getFramebufferWidth() * d3));
            int n6 = Math.max(1, (int)Math.round((double)window.getFramebufferHeight() * d3));
            if (I == null || GuiAurora.I.textureWidth != n5 || GuiAurora.I.textureHeight != n6) {
                GuiAurora.close();
                ShaderManager.check(p);
                I = new SimpleFramebuffer("Blacklist ClickGUI aurora", n5, n6, false);
                a = RenderSystem.getDevice().createBuffer(() -> "Blacklist aurora parameters", 136, 112L);
                BlacklistLog.debug("GUI", "Aurora backdrop target {}x{}", n5, n6);
            }
            long l = System.nanoTime();
            if (S == 0L || l - S >= 33000000L) {
                float f = bl2 ? (float)((double)(l - F) / 1.0E9 % 20000.0) : 0.0f;
                CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                try (MemoryStack memoryStack = MemoryStack.stackPush();){
                    Std140Builder std140Builder = Std140Builder.onStack((MemoryStack)memoryStack, (int)112);
                    for (Vector4f vector4f : GuiAurora.parameters(n5, n6, f, n3, n4, bl, style, d2)) {
                        std140Builder.putVec4((Vector4fc)vector4f);
                    }
                    commandEncoder.writeToBuffer(a.slice(), std140Builder.get());
                }
                RenderPass memoryStack = commandEncoder.createRenderPass(() -> "Blacklist ClickGUI aurora", I.getColorAttachmentView(), OptionalInt.empty());
                try {
                    Gpu.setPipeline((RenderPass)memoryStack, p);
                    memoryStack.setUniform("AuroraParameters", a.slice());
                    memoryStack.draw(0, 3);
                }
                finally {
                    if (memoryStack != null) {
                        memoryStack.close();
                    }
                }
                S = l;
            }
            drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new TexturedQuadGuiElementRenderState(RenderPipelines.GUI_TEXTURED, TextureSetup.of((GpuTextureView)I.getColorAttachmentView(), (GpuSampler)RenderSystem.getSamplerCache().get(FilterMode.LINEAR)), new Matrix3x2f((Matrix3x2fc)drawContext.getMatrices()), 0, 0, n, n2, 0.0f, 1.0f, 1.0f, 0.0f, ColorUtil.alpha(-1, d), drawContext.scissorStack.peekLast()));
            return true;
        }
        catch (RuntimeException runtimeException) {
            l = true;
            GuiAurora.close();
            BlacklistLog.error("GUI", String.valueOf((Object)style) + " backdrop unavailable; using the plain dim until resource reload", runtimeException);
            return false;
        }
    }

    public static Vector4f[] parameters(int n, int n2, float f, int n3, int n4, boolean bl) {
        return GuiAurora.parameters(n, n2, f, n3, n4, bl, Style.AURORA, 0.55);
    }

    public static Vector4f[] parameters(int n, int n2, float f, int n3, int n4, boolean bl, Style style, double d) {
        float f2 = (float)Math.clamp(d, 0.0, 1.0) * (bl ? 0.73f : 1.0f);
        int n5 = ColorUtil.mix(n3, n4, 0.5);
        int n6 = ColorUtil.mix(n3, -1, 0.35);
        float f3 = (float)Math.clamp(Math.max(GuiAurora.chroma(n3), GuiAurora.chroma(n4)) / 0.5, 0.0, 1.0);
        float f4 = bl ? 0.12f + 0.14f * f3 : 0.14f + 0.18f * f3;
        return new Vector4f[]{new Vector4f((float)n, (float)n2, f, 0.0f), GuiAurora.b(n3, 0.95f), GuiAurora.b(n4, 0.85f), GuiAurora.b(n5, 0.7f), GuiAurora.b(n6, 0.55f), bl ? new Vector4f(0.086f, 0.086f, 0.1f, f2) : new Vector4f(0.03f, 0.03f, 0.04f, f2), new Vector4f(f4, 0.6f, (float)style.ordinal(), 0.0f)};
    }

    static double chroma(int n) {
        int n2 = n >> 16 & 0xFF;
        int n3 = n >> 8 & 0xFF;
        int n4 = n & 0xFF;
        return (double)(Math.max(n2, Math.max(n3, n4)) - Math.min(n2, Math.min(n3, n4))) / 255.0;
    }

    private static Vector4f b(int n, float f) {
        return new Vector4f((float)(n >> 16 & 0xFF) / 255.0f, (float)(n >> 8 & 0xFF) / 255.0f, (float)(n & 0xFF) / 255.0f, f);
    }

    public static void close() {
        if (I != null) {
            I.delete();
            I = null;
        }
        if (a != null) {
            a.close();
            a = null;
        }
        S = 0L;
    }

    static {
        j = -1;
    }

    public static enum Style {

        AURORA,
        NEBULA,
        WAVES;

    }
}

