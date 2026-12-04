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
 *  com.mojang.blaze3d.vertex.VertexFormat$DrawMode
 *  net.minecraft.client.texture.NativeImage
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
 *  net.minecraft.resource.Resource
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gl.SimpleFramebuffer
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 *  org.joml.Vector4f
 *  org.joml.Vector4fc
 *  org.lwjgl.system.MemoryStack
 */
package com.blacklist.render;

import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.AtmosphereScreen;
import com.blacklist.gui.menu.MenuAtmosphere;
import com.blacklist.gui.menu.MenuParallax;
import com.blacklist.gui.menu.WallpaperCrop;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.Gpu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.MenuScene;
import com.blacklist.render.PostEffects;
import com.blacklist.render.Render2D;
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
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.EnumMap;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Random;
import net.minecraft.client.texture.NativeImage;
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
import net.minecraft.resource.Resource;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.SimpleFramebuffer;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;
import org.joml.Vector4f;
import org.joml.Vector4fc;
import org.lwjgl.system.MemoryStack;

public final class MenuBackground {
    private static final RenderPipeline c = RenderPipeline.builder((RenderPipeline.Snippet[])new RenderPipeline.Snippet[0]).withLocation(Identifier.of((String)"blacklist-client", (String)"menu_nebula")).withVertexShader(Identifier.of((String)"blacklist-client", (String)"post/fullscreen")).withFragmentShader(Identifier.of((String)"blacklist-client", (String)"menu/nebula")).withUniform("MenuParameters", UniformType.UNIFORM_BUFFER).withVertexFormat(VertexFormats.EMPTY, VertexFormat.DrawMode.TRIANGLES).withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST).withDepthWrite(false).withCull(false).build();
    private static final long g = System.nanoTime();
    private static final double[][] J = new double[140][4];
    private static SimpleFramebuffer W;
    private static GpuBuffer h;
    private static int b;
    private static boolean T;
    private static long F;
    private static float P;
    private static float G;
    private static final Map<MenuAtmosphere, Boolean> L;
    private static int R;
    private static MenuAtmosphere a;
    private static MenuAtmosphere H;
    private static final Animation D;
    private static final MenuParallax j;

    private MenuBackground() {
    }

    public static void draw(DrawContext drawContext, int n, int n2, boolean bl) {
        MenuBackground.T(drawContext, n, n2, bl ? 0.8 : 1.0, true);
    }

    private static void T(DrawContext drawContext, int n, int n2, double d, boolean bl) {
        int n3;
        double d2;
        if (n <= 0 || n2 <= 0) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d3 = d2 = bl ? (double)(System.nanoTime() - g) / 1.0E9 : 0.0;
        if (b != PostEffects.resourceGeneration) {
            MenuBackground.close();
            b = PostEffects.resourceGeneration;
            T = false;
        }
        boolean bl2 = false;
        if (!T) {
            try {
                Window window = minecraftClient.getWindow();
                int n4 = window.getFramebufferWidth();
                n3 = window.getFramebufferHeight();
                double d4 = Math.min(1.0, 900.0 / (double)Math.max(1, n4));
                int n5 = Math.max(1, (int)Math.round((double)n4 * d4));
                int n6 = Math.max(1, (int)Math.round((double)n3 * d4));
                if (W == null || MenuBackground.W.textureWidth != n5 || MenuBackground.W.textureHeight != n6) {
                    MenuBackground.close();
                    ShaderManager.check(c);
                    W = new SimpleFramebuffer("Blacklist website nebula", n5, n6, false);
                    h = RenderSystem.getDevice().createBuffer(() -> "Blacklist menu parameters", 136, 32L);
                }
                long l = System.nanoTime();
                if (F == 0L || l - F >= 33000000L) {
                    float f;
                    float f2 = bl ? (float)(minecraftClient.mouse.getX() / (double)Math.max(1, window.getWidth()) - 0.5) : 0.0f;
                    float f3 = f = bl ? (float)(0.5 - minecraftClient.mouse.getY() / (double)Math.max(1, window.getHeight())) : 0.0f;
                    if (bl) {
                        P += (f2 - P) * 0.025f;
                        G += (f - G) * 0.025f;
                    } else {
                        G = 0.0f;
                        P = 0.0f;
                    }
                    CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();
                    try (MemoryStack memoryStack = MemoryStack.stackPush();){
                        ByteBuffer byteBuffer = Std140Builder.onStack((MemoryStack)memoryStack, (int)32).putVec4((Vector4fc)new Vector4f((float)n5, (float)n6, (float)d2, 0.0f)).putVec4((Vector4fc)new Vector4f(P, G, 0.0f, 0.0f)).get();
                        commandEncoder.writeToBuffer(h.slice(), byteBuffer);
                    }
                    RenderPass memoryStack = commandEncoder.createRenderPass(() -> "Blacklist menu nebula", W.getColorAttachmentView(), OptionalInt.empty());
                    try {
                        Gpu.setPipeline((RenderPass)memoryStack, c);
                        memoryStack.setUniform("MenuParameters", h.slice());
                        memoryStack.draw(0, 3);
                    }
                    finally {
                        if (memoryStack != null) {
                            memoryStack.close();
                        }
                    }
                    F = l;
                }
                drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new TexturedQuadGuiElementRenderState(RenderPipelines.GUI_TEXTURED, TextureSetup.of((GpuTextureView)W.getColorAttachmentView(), (GpuSampler)RenderSystem.getSamplerCache().get(FilterMode.LINEAR)), new Matrix3x2f((Matrix3x2fc)drawContext.getMatrices()), 0, 0, n, n2, 0.0f, 1.0f, 1.0f, 0.0f, ColorUtil.alpha(-1, d), null));
                bl2 = true;
            }
            catch (RuntimeException runtimeException) {
                T = true;
                MenuBackground.close();
                BlacklistLog.error("Menu", "Nebula unavailable; using dark blue fallback until resource reload", runtimeException);
            }
        }
        if (!bl2) {
            Render2D.gradient(drawContext, 0, 0, n, n2, ColorUtil.alpha(-16116958, d), ColorUtil.alpha(-16118252, d));
        }
        double d5 = Math.max(1, minecraftClient.getWindow().getScaleFactor());
        n3 = Math.min(140, Math.max(1, (int)Math.round((double)(n * n2) * d5 * d5 / 10000.0)));
        for (int i = 0; i < n3; ++i) {
            double[] dArray = J[i];
            double d6 = (0.2 + (1.0 + Math.sin(d2 * 0.6 + dArray[3])) * 0.18) * 0.26;
            int n7 = Math.max(1, (int)Math.round(dArray[2] * 2.0 / d5));
            Render2D.rect(drawContext, (int)(dArray[0] * (double)n), (int)(dArray[1] * (double)n2), n7, n7, ColorUtil.alpha(-4201985, d6 * d));
        }
    }

    public static double parallaxX() {
        return j.x();
    }

    public static double parallaxY() {
        return j.y();
    }

    public static void drawDashboard(DrawContext drawContext, int n, int n2, MenuAtmosphere menuAtmosphere, boolean bl, boolean bl2) {
        double d;
        if (!(MinecraftClient.getInstance().currentScreen instanceof AtmosphereScreen)) {
            MenuScene.draw(drawContext, n, n2);
            if (bl) {
                Render2D.rect(drawContext, 0, 0, n, n2, -2012607472);
            }
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Window window = minecraftClient.getWindow();
        j.update(minecraftClient.mouse.getX() / (double)Math.max(1, window.getWidth()) * 2.0 - 1.0, minecraftClient.mouse.getY() / (double)Math.max(1, window.getHeight()) * 2.0 - 1.0, System.nanoTime(), bl2);
        if (a != menuAtmosphere) {
            H = a;
            a = menuAtmosphere;
            D.reset(H == null || !bl2 ? 1.0 : 0.0);
        }
        double d2 = d = bl2 ? D.to(1.0, 260) : 1.0;
        if (d < 0.999 && H != null) {
            MenuBackground.drawTheme(drawContext, H, 0, 0, n, n2, 1.0, bl2);
        }
        MenuBackground.drawTheme(drawContext, menuAtmosphere, 0, 0, n, n2, d, bl2);
        if (d >= 0.999) {
            H = null;
        }
        if (bl) {
            Render2D.rect(drawContext, 0, 0, n, n2, -2012607472);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void drawTheme(DrawContext drawContext, MenuAtmosphere menuAtmosphere, int n, int n2, int n3, int n4, double d, boolean bl) {
        Identifier identifier = null;
        boolean bl2;
        if (n3 <= 0 || n4 <= 0 || d <= 0.0) {
            return;
        }
        if (menuAtmosphere == MenuAtmosphere.NEBULA) {
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate((float)n, (float)n2);
                if (bl) {
                    drawContext.getMatrices().translate((float)((double)n3 * 0.0225 * (j.x() - 1.0)), (float)((double)n4 * 0.0225 * (j.y() - 1.0)));
                    drawContext.getMatrices().scale(1.045f, 1.045f);
                }
                MenuBackground.T(drawContext, n3, n4, d, MenuServices.preferences().motion);
            }
            finally {
                drawContext.getMatrices().popMatrix();
            }
            return;
        }
        if (R != PostEffects.resourceGeneration) {
            R = PostEffects.resourceGeneration;
            L.clear();
        }
        identifier = Identifier.of((String)"blacklist-client", (String)("textures/menu/" + menuAtmosphere.id + ".png"));
        Identifier textureIdentifier = identifier;
        if (!(bl2 = L.computeIfAbsent(menuAtmosphere, arg_0 -> MenuBackground.D(textureIdentifier, menuAtmosphere, arg_0)).booleanValue())) {
            MenuBackground.drawTheme(drawContext, MenuAtmosphere.NEBULA, n, n2, n3, n4, d, bl);
            return;
        }
        try {
            WallpaperCrop wallpaperCrop = WallpaperCrop.cover(n3, n4, bl ? 1.045 : 1.0, bl ? j.x() : 0.0, bl ? j.y() : 0.0);
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, n, n2, wallpaperCrop.u(), wallpaperCrop.v(), n3, n4, wallpaperCrop.width(), wallpaperCrop.height(), 1672, 941, ColorUtil.alpha(-1, d));
        }
        catch (RuntimeException runtimeException) {
            L.put(menuAtmosphere, false);
            BlacklistLog.error("Menu", "Wallpaper unavailable; using nebula fallback until reload", runtimeException);
            MenuBackground.drawTheme(drawContext, MenuAtmosphere.NEBULA, n, n2, n3, n4, d, bl);
        }
    }

    public static void close() {
        MenuScene.close();
        if (W != null) {
            W.delete();
            W = null;
        }
        if (h != null) {
            h.close();
            h = null;
        }
        F = 0L;
    }

    private static /* synthetic */ Boolean D(Identifier identifier, MenuAtmosphere menuAtmosphere, MenuAtmosphere menuAtmosphere2) {
        try {
            Resource resource2 = (Resource)MinecraftClient.getInstance().getResourceManager().getResource(identifier).orElseThrow();
            try (InputStream inputStream = resource2.getInputStream();
                 NativeImage nativeImage = NativeImage.read((InputStream)inputStream);){
                if (nativeImage.getWidth() != 1672 || nativeImage.getHeight() != 941) {
                    throw new IOException("Wallpaper dimensions changed");
                }
            }
            return true;
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.warn("Menu", "Missing/invalid {} artwork; using nebula fallback: {}", menuAtmosphere.title, exception.toString());
            return false;
        }
    }

    static {
        b = -1;
        Random random = new Random(10842L);
        for (double[] dArray : J) {
            dArray[0] = random.nextDouble();
            dArray[1] = random.nextDouble();
            dArray[2] = 0.3 + random.nextDouble() * 0.8;
            dArray[3] = random.nextDouble() * Math.PI * 2.0;
        }
        L = new EnumMap<MenuAtmosphere, Boolean>(MenuAtmosphere.class);
        R = -1;
        D = new Animation(1.0);
        j = new MenuParallax();
    }
}

