/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.pipeline.RenderPipeline
 *  net.minecraft.client.texture.ReloadableTexture
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.texture.TextureSetup
 *  net.minecraft.client.gui.render.state.SimpleGuiElementRenderState
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.render.VertexConsumer
 *  net.minecraft.client.gui.ScreenRect
 *  org.joml.Matrix3x2f
 *  org.joml.Matrix3x2fc
 */
package com.blacklist.render;

import com.blacklist.config.MenuPreferences;
import com.blacklist.gui.MainMenu;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.CinematicSettings;
import com.blacklist.gui.menu.MenuBackdrop;
import com.blacklist.module.modules.render.MenuWallpaper;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.MipmappedTexture;
import com.blacklist.render.PostEffects;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.gui.ScreenRect;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

public final class MenuScene {
    private static final Identifier L = Identifier.of((String)"blacklist-client", (String)"textures/gui/logo.png");
    private static final Identifier K = Identifier.of((String)"blacklist-client", (String)"textures/gui/logo-hd.png");
    private static final MenuBackdrop F = new MenuBackdrop();
    private static int g = -1;
    private static boolean Z;
    private static boolean e;
    private static boolean W;
    private static final Set<Identifier> j;
    private static Identifier B;

    private MenuScene() {
    }

    public static Identifier logo() {
        Identifier identifier;
        if (g != PostEffects.resourceGeneration) {
            g = PostEffects.resourceGeneration;
            var resources = MinecraftClient.getInstance().getResourceManager();
            Z = resources.getResource(L).isPresent();
            e = resources.getResource(K).isPresent();
            if (!Z) {
                BlacklistLog.warn("Menu", "Logo texture missing; monochrome waves remain available, retry after resource reload", new Object[0]);
            }
            if (!e) {
                BlacklistLog.warn("Menu", "High-resolution logo missing; using the 64px logo, retry after resource reload", new Object[0]);
            }
            if (e) {
                MenuScene.h(K);
            }
            B = null;
            W = false;
        }
        Identifier identifier2 = identifier = e ? K : L;
        if (!identifier.equals((Object)B)) {
            B = identifier;
            BlacklistLog.info("Menu", "Menu logo: {}; standard backdrop and navigation retained", identifier);
        }
        return identifier;
    }

    private static void h(Identifier identifier) {
        if (!j.add(identifier)) {
            return;
        }
        long l = System.nanoTime();
        try {
            MinecraftClient.getInstance().getTextureManager().registerTexture(identifier, (ReloadableTexture)new MipmappedTexture(identifier));
            BlacklistLog.info("Menu", "Mipmapped {} in {} ms", identifier, (System.nanoTime() - l) / 1000000L);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.warn("Menu", "Mipmapped {} unavailable; Minecraft loads it with single-level sampling", identifier, runtimeException);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void draw(DrawContext drawContext, int n, int n2) {
        int n3;
        double d;
        if (n <= 0 || n2 <= 0) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        MenuPreferences menuPreferences = MenuServices.preferences();
        boolean bl = menuPreferences.motion && menuPreferences.menuQuality != CinematicSettings.Quality.STATIC;
        Identifier identifier = MenuScene.logo();
        Screen screen = minecraftClient.currentScreen;
        if (screen instanceof MainMenu) {
            MainMenu mainMenu = (MainMenu)screen;
            d = mainMenu.entranceFrame().backdrop();
        } else {
            d = 1.0;
        }
        double d2 = d;
        F.update(System.nanoTime(), bl, (Double)minecraftClient.options.getPanoramaSpeed().getValue());
        drawContext.fill(0, 0, n, n2, ColorUtil.mix(-16777216, -16185079, d2));
        boolean bl2 = MenuWallpaper.draw(drawContext, n, n2, d2);
        if (!bl2) {
            // Restrained diagonal red light gives Blacklist its own backdrop;
            // user-provided wallpapers remain completely untouched.
            drawContext.createNewRootLayer();
            drawContext.getMatrices().pushMatrix();
            try {
                drawContext.getMatrices().translate(n * 0.5f, n2 * 0.5f);
                drawContext.getMatrices().rotate(-0.34f);
                int span = n + n2;
                for (int x = -span; x <= span; x += 48) {
                    drawContext.fill(x, -span, x + 1, span, ColorUtil.alpha(0xffc44850, 0.075 * d2));
                }
            } finally {
                drawContext.getMatrices().popMatrix();
            }
        }
        drawContext.createNewRootLayer();
        float f = 1 / Math.max(1, minecraftClient.getWindow().getScaleFactor());
        for (n3 = 0; n3 < 2 && (!bl2 || MenuWallpaper.keepsWaves()); ++n3) {
            boolean bl3 = n3 == 1;
            float f2 = (float)((1.0 - d2) * MenuBackdrop.sideWidth(n, n2) * (double)(bl3 ? 1 : -1));
            Matrix3x2f matrix3x2f = new Matrix3x2f((Matrix3x2fc)drawContext.getMatrices()).translate(f2, 0.0f);
            int n4 = (int)Math.ceil(MenuBackdrop.sideWidth(n, n2) + (double)f);
            ScreenRect screenRect = new ScreenRect(bl3 ? n - n4 : 0, 0, n4, n2).transformEachVertex((Matrix3x2fc)matrix3x2f);
            if (drawContext.scissorStack.peekLast() != null) {
                screenRect = drawContext.scissorStack.peekLast().intersection(screenRect);
            }
            drawContext.state.addSimpleElement((SimpleGuiElementRenderState)new Waves((Matrix3x2fc)matrix3x2f, n, n2, bl3, F.seconds(), f, drawContext.scissorStack.peekLast(), screenRect));
        }
        if ((!identifier.equals((Object)L) || Z) && menuPreferences.softParticles) {
            drawContext.createNewRootLayer();
            for (n3 = 0; n3 < 18; ++n3) {
                MenuBackdrop.Logo logo = F.logo(n3, n, n2);
                if (logo.alpha() < 0.001) continue;
                int n5 = (int)Math.round(logo.size());
                drawContext.getMatrices().pushMatrix();
                try {
                    double d3 = (1.0 - d2) * MenuBackdrop.sideWidth(n, n2) * (double)(n3 % 2 == 0 ? -1 : 1);
                    drawContext.getMatrices().translate((float)(logo.x() + d3), (float)logo.y());
                    drawContext.getMatrices().rotate((float)logo.rotation());
                    drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, identifier, -n5 / 2, -n5 / 2, 0.0f, 0.0f, n5, n5, 64, 64, 64, 64, ColorUtil.alpha(-1, logo.alpha() * d2));
                    continue;
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
            }
        }
        if (!W) {
            W = true;
            BlacklistLog.info("Menu", "Blacklist red-accent backdrop ready; {} logo slots, shaded folds, Minecraft panorama speed controls motion", 18);
        }
    }

    public static void close() {
        g = -1;
        B = null;
        W = false;
    }

    static {
        j = new HashSet<Identifier>();
    }

    static final class Waves
   
    implements SimpleGuiElementRenderState {
        private final Matrix3x2fc pose;
        private final int width;
        private final int height;
        private final boolean right;
        private final double time;
        private final float feather;
        private final ScreenRect scissorArea;
        private final ScreenRect bounds;

        Waves(Matrix3x2fc matrix3x2fc, int n, int n2, boolean bl, double d, float f, ScreenRect screenRect, ScreenRect screenRect2) {
            this.pose = matrix3x2fc;
            this.width = n;
            this.height = n2;
            this.right = bl;
            this.time = d;
            this.feather = f;
            this.scissorArea = screenRect;
            this.bounds = screenRect2;
        }

        public RenderPipeline pipeline() {
            return RenderPipelines.GUI;
        }

        public TextureSetup textureSetup() {
            return TextureSetup.empty();
        }

        public void setupVertices(VertexConsumer vertexConsumer) {
            float f = (float)MenuBackdrop.sideWidth(this.width, this.height);
            float f2 = this.right ? (float)this.width : 0.0f;
            for (int i = 0; i < 6; ++i) {
                for (int j = 0; j < 96; ++j) {
                    double d = (double)j / 96.0;
                    double d2 = ((double)j + 1.0) / 96.0;
                    float f3 = (float)(d * (double)this.height);
                    float f4 = (float)(d2 * (double)this.height);
                    float f5 = (float)((double)f * MenuBackdrop.edge(d, this.time, i, this.right));
                    float f6 = (float)((double)f * MenuBackdrop.edge(d2, this.time, i, this.right));
                    if (this.right) {
                        f5 = (float)this.width - f5;
                        f6 = (float)this.width - f6;
                    }
                    int n = MenuBackdrop.shade(d, i, this.right);
                    int n2 = MenuBackdrop.shade(d2, i, this.right);
                    for (int k = 0; k < 4; ++k) {
                        double d3 = MenuBackdrop.crossSection(k);
                        double d4 = MenuBackdrop.crossSection(k + 1);
                        this.quad(vertexConsumer, (float)((double)f2 + (double)(f5 - f2) * d3), f3, (float)((double)f2 + (double)(f6 - f2) * d3), f4, (float)((double)f2 + (double)(f6 - f2) * d4), f4, (float)((double)f2 + (double)(f5 - f2) * d4), f3, MenuBackdrop.shade(d, i, this.right, d3), MenuBackdrop.shade(d2, i, this.right, d3), MenuBackdrop.shade(d2, i, this.right, d4), MenuBackdrop.shade(d, i, this.right, d4));
                    }
                    float f7 = this.right ? -this.feather : this.feather;
                    this.quad(vertexConsumer, f5, f3, f6, f4, f6 + f7, f4, f5 + f7, f3, n, n2, n2 & 0xFFFFFF, n & 0xFFFFFF);
                }
            }
        }

        private void quad(VertexConsumer vertexConsumer, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, int n, int n2, int n3, int n4) {
            if (this.right) {
                vertexConsumer.vertex(this.pose, f7, f8).color(n4);
                vertexConsumer.vertex(this.pose, f5, f6).color(n3);
                vertexConsumer.vertex(this.pose, f3, f4).color(n2);
                vertexConsumer.vertex(this.pose, f, f2).color(n);
            } else {
                vertexConsumer.vertex(this.pose, f, f2).color(n);
                vertexConsumer.vertex(this.pose, f3, f4).color(n2);
                vertexConsumer.vertex(this.pose, f5, f6).color(n3);
                vertexConsumer.vertex(this.pose, f7, f8).color(n4);
            }
        }




        public Matrix3x2fc pose() {
            return this.pose;
        }

        public int width() {
            return this.width;
        }

        public int height() {
            return this.height;
        }

        public boolean right() {
            return this.right;
        }

        public double time() {
            return this.time;
        }

        public float feather() {
            return this.feather;
        }

        public ScreenRect scissorArea() {
            return this.scissorArea;
        }

        public ScreenRect bounds() {
            return this.bounds;
        }
    }
}

