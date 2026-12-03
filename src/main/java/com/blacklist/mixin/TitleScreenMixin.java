/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.Element
 *  net.minecraft.client.gui.widget.ButtonWidget
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.TitleScreen
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.auth.AuthManager;
import com.blacklist.auth.AuthScreen;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.MainMenu;
import com.blacklist.gui.StartupState;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={TitleScreen.class})
public abstract class TitleScreenMixin
extends Screen {
    protected TitleScreenMixin(Text text) {
        super(text);
    }

    @Inject(method={"init"}, at={@At(value="TAIL")})
    private void blacklistMenu(CallbackInfo callbackInfo) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        StartupState.firstSplashDone = true;
        if (AuthManager.isAuthenticated() && !MainMenu.enabled()) {
            Screen screen = this;
            this.addDrawableChild((Element)ButtonWidget.builder((Text)Text.literal((String)"Blacklist client"), buttonWidget -> minecraftClient.setScreen((Screen)new ClickGui(screen))).dimensions(4, 4, 90, 20).build());
            return;
        }
        minecraftClient.execute(() -> {
            if (!(minecraftClient.currentScreen instanceof TitleScreen)) {
                return;
            }
            if (!AuthManager.isAuthenticated()) {
                minecraftClient.setScreen((Screen)new AuthScreen());
            } else if (MainMenu.enabled()) {
                minecraftClient.setScreen((Screen)new MainMenu());
            }
        });
    }
}

