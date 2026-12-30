/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.texture.ReloadableTexture
 *  net.minecraft.client.texture.TextureManager
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.SplashOverlay
 *  net.minecraft.client.gui.screen.Screen
 *  org.slf4j.LoggerFactory
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.gui.MenuServices;
import com.blacklist.gui.StartupState;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.StartupBrandTexture;
import com.blacklist.render.StartupIntro;
import com.blacklist.render.StartupTransition;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.gui.screen.Screen;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={SplashOverlay.class})
public class SplashOverlayMixin {
    @Shadow
    @Final
    private MinecraftClient client;
    @Shadow
    @Final
    private boolean reloading;
    @Shadow
    private long reloadCompleteTime;
    @Unique
    private boolean M;
    @Unique
    private boolean i;
    @Unique
    private static boolean N;
    @Unique
    private static boolean y;

    @Inject(method={"init"}, at={@At(value="TAIL")})
    private static void blacklist$register(TextureManager textureManager, CallbackInfo callbackInfo) {
        try {
            textureManager.registerTexture(StartupBrandTexture.ID, (ReloadableTexture)new StartupBrandTexture());
            textureManager.registerTexture(StartupBrandTexture.TITLE_ID, (ReloadableTexture)new StartupBrandTexture(StartupBrandTexture.TITLE_ID, "textures/gui/startup-brand.png"));
            textureManager.registerTexture(StartupBrandTexture.LEFT_ID, new StartupBrandTexture(StartupBrandTexture.LEFT_ID, "textures/gui/startup-b.png"));
            textureManager.registerTexture(StartupBrandTexture.RIGHT_ID, new StartupBrandTexture(StartupBrandTexture.RIGHT_ID, "textures/gui/startup-l.png"));
            textureManager.registerTexture(StartupBrandTexture.WAIT_ID, new StartupBrandTexture(StartupBrandTexture.WAIT_ID, "textures/gui/startup-wait.png"));
            N = true;
        }
        catch (RuntimeException runtimeException) {
            textureManager.destroyTexture(StartupBrandTexture.ID);
            textureManager.destroyTexture(StartupBrandTexture.TITLE_ID);
            textureManager.destroyTexture(StartupBrandTexture.LEFT_ID);
            textureManager.destroyTexture(StartupBrandTexture.RIGHT_ID);
            textureManager.destroyTexture(StartupBrandTexture.WAIT_ID);
            N = false;
            LoggerFactory.getLogger((String)"Blacklist/Startup").warn("Intro assets unavailable; vanilla startup fallback retained", (Throwable)runtimeException);
        }
        y = MenuServices.startupMotion();
    }

    @Inject(method={"<init>"}, at={@At(value="RETURN")})
    private void blacklist$captureStartup(CallbackInfo callbackInfo) {
        boolean bl = this.M = !this.reloading && !StartupState.firstSplashDone;
        if (!this.M) {
            BlacklistLog.debug("Loading", "Resource reload overlay hidden; vanilla completion retained", new Object[0]);
        }
    }

    @Inject(method={"isInGracePeriod"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$skipHiddenFade(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (!this.M) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }

    @Inject(method={"tick"}, at={@At(value="TAIL")})
    private void blacklist$finishReload(CallbackInfo callbackInfo) {
        if (this.reloadCompleteTime >= 0L && this.client.getOverlay() == (Object)this && (!this.M || N)) {
            if (this.M) {
                StartupTransition.Clock clock = StartupTransition.INSTANCE.clock;
                long l = clock.at(System.nanoTime());
                if (!this.i) {
                    this.i = true;
                    StartupTransition.INSTANCE.resourcesReady(l);
                    BlacklistLog.info("Startup", "Resources ready; finishing logo/title intro before menu reveal", new Object[0]);
                }
                if (!StartupTransition.INSTANCE.finished(l, y)) {
                    return;
                }
                this.client.getTextureManager().destroyTexture(StartupBrandTexture.ID);
                this.client.getTextureManager().destroyTexture(StartupBrandTexture.TITLE_ID);
                this.client.getTextureManager().destroyTexture(StartupBrandTexture.LEFT_ID);
                this.client.getTextureManager().destroyTexture(StartupBrandTexture.RIGHT_ID);
                this.client.getTextureManager().destroyTexture(StartupBrandTexture.WAIT_ID);
                StartupState.firstSplashDone = true;
                long l2 = clock.longestAt();
                BlacklistLog.info("Startup", "Black intro complete; destination visible and input released. Longest frame {} ms at {} ms into the intro; {} ms of stalls paused the animation instead of skipping it", clock.longestFrameMs(), l2 < 0L ? 0L : Math.round(StartupTransition.INSTANCE.elapsed(l2)), clock.heldMs());
            }
            this.client.setOverlay(null);
        }
    }

    @Inject(method={"render"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklist$render(DrawContext drawContext, int n, int n2, float f, CallbackInfo callbackInfo) {
        if (!this.M) {
            callbackInfo.cancel();
            Screen screen = this.client.currentScreen;
            if (screen != null) {
                screen.renderWithTooltip(drawContext, n, n2, f);
            } else {
                this.client.inGameHud.renderDeferredSubtitles();
            }
            return;
        }
        if (!N) {
            return;
        }
        callbackInfo.cancel();
        StartupTransition startupTransition = StartupTransition.INSTANCE;
        long l = startupTransition.clock.frame(System.nanoTime());
        if (startupTransition.state(l, y) == StartupTransition.State.STARTUP) {
            BlacklistLog.info("Startup", "Selected A intro started; complete BL logo, subtle lift and loading title", new Object[0]);
        }
        startupTransition.begin(l);
        if (startupTransition.revealing()) {
            Screen screen2 = this.client.currentScreen;
            if (screen2 != null) {
                screen2.renderWithTooltip(drawContext, -1, -1, f);
            } else {
                this.client.inGameHud.renderDeferredSubtitles();
            }
            drawContext.createNewRootLayer();
        }
        StartupIntro.draw(drawContext, l, y);
    }

    static {
        y = true;
    }
}

