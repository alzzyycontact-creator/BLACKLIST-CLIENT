/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.world.LevelLoadingScreen
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.Screen
 *  org.joml.Matrix3x2fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.config.MenuPreferences;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.MainMenu;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.DashboardScreen;
import com.blacklist.gui.menu.MenuPopupState;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.MenuBackground;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.world.LevelLoadingScreen;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import org.joml.Matrix3x2fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={Screen.class})
public abstract class MenuBackgroundMixin {
    @Unique
    private boolean I;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Redirect(method={"renderWithTooltip"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/gui/screen/Screen;renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V")})
    private void blacklistBackground(Screen screen, DrawContext drawContext, int n, int n2, float f) {
        Object object;
        boolean bl;
        boolean bl2 = screen instanceof LevelLoadingScreen;
        if (MinecraftClient.getInstance().world != null && !bl2 || screen instanceof ChatScreen || !MenuBackgroundMixin.x(screen)) {
            screen.renderBackground(drawContext, n, n2, f);
            return;
        }
        if (bl2 && !this.I) {
            this.I = true;
            BlacklistLog.debug("Menu", "Terrain loading uses the shared custom menu background", new Object[0]);
        }
        boolean bl3 = bl = screen instanceof MenuPopupState && (object = (MenuPopupState)screen).blacklistDrawingMenuPopup();
        if (bl) {
            drawContext.getMatrices().pushMatrix();
            drawContext.getMatrices().mul((Matrix3x2fc)MenuPopupState.drawn(screen).matrix((double)screen.width / 2.0, (double)screen.height / 2.0).invert());
        }
        try {
            object = MenuServices.preferences();
            if (screen instanceof DashboardScreen) {
                DashboardScreen dashboardScreen = (DashboardScreen)screen;
                MenuBackground.drawDashboard(drawContext, screen.width, screen.height, dashboardScreen.atmosphere(), dashboardScreen.dimAtmosphere(), ((MenuPreferences)object).motion);
            } else {
                MenuBackground.drawDashboard(drawContext, screen.width, screen.height, ((MenuPreferences)object).background, screen.deferSubtitles(), ((MenuPreferences)object).motion);
            }
            MinecraftClient.getInstance().inGameHud.renderDeferredSubtitles();
        }
        finally {
            if (bl) {
                drawContext.getMatrices().popMatrix();
            }
        }
    }

    @Unique
    private static boolean x(Screen screen) {
        if (MainMenu.enabled()) {
            return true;
        }
        return screen.getClass().getName().startsWith("com.blacklist.") && !(screen instanceof ClickGui);
    }

    @Inject(method={"renderBackgroundTexture"}, at={@At(value="HEAD")}, cancellable=true)
    private static void blacklistMenuRegion(DrawContext drawContext, Identifier identifier, int n, int n2, float f, float f2, int n3, int n4, CallbackInfo callbackInfo) {
        if (MinecraftClient.getInstance().world != null || !MainMenu.enabled()) {
            return;
        }
        Render2D.rect(drawContext, n, n2, n3, n4, Theme.RECESS);
        callbackInfo.cancel();
    }
}

