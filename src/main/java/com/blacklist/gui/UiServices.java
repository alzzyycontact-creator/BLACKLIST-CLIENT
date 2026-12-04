/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.ChatScreen
 */
package com.blacklist.gui;

import com.blacklist.config.SettingBinds;
import com.blacklist.gui.ClickGui;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.Module;
import com.blacklist.module.modules.player.FakeSpawner;
import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.module.modules.render.WorldMenu;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.Animation;
import com.blacklist.render.GuiWarp;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.PostEffects;
import com.blacklist.spawner.SpawnerFeedback;
import java.io.IOException;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;

public final class UiServices {
    private UiServices() {
    }

    public static Module settingOwner(Setting<?> setting) {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        return loaderWorkspace == null || !SettingBinds.bindable(setting) ? null : SettingBinds.owner(loaderWorkspace.getModules(), setting);
    }

    public static int shortcut(Module module, Setting<?> setting) {
        return module == null ? -1 : LoaderWorkspace.get().profiles().settingBinds().get(module, setting);
    }

    public static boolean setShortcut(Module module, Setting<?> setting, int n) {
        if (module == null) {
            return false;
        }
        try {
            LoaderWorkspace.get().profiles().setSettingBind(module, setting, n);
            return true;
        }
        catch (IOException iOException) {
            BlacklistLog.error("Config", "Could not save the setting shortcut", iOException);
            return false;
        }
    }

    public static void setMode(ModeSetting modeSetting, String string) {
        try {
            modeSetting.setValue(string);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            FakeSpawner fakeSpawner = FakeSpawner.getInstance();
            if (fakeSpawner == null || !fakeSpawner.blockSettings().contains(modeSetting)) {
                throw illegalArgumentException;
            }
            SpawnerFeedback.show((Text)Text.literal((String)illegalArgumentException.getMessage()), true);
        }
    }

    public static boolean motion() {
        return LoaderWorkspace.get() == null || LoaderWorkspace.get().profiles().motion();
    }

    public static double animateControl(Animation animation, double d, int n) {
        return animation.to(d, n);
    }

    public static boolean controlMotion() {
        return true;
    }

    public static boolean typingMotion() {
        GuiAnimation guiAnimation = GuiAnimation.getInstance();
        return guiAnimation != null && guiAnimation.chat();
    }

    public static boolean clickTypography() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && minecraftClient.inGameHud != null && minecraftClient.currentScreen instanceof ClickGui;
    }

    public static boolean soundsActive() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && minecraftClient.inGameHud != null && (minecraftClient.currentScreen instanceof ClickGui || minecraftClient.currentScreen instanceof ChatScreen || WorldMenu.showing());
    }

    public static int resourceGeneration() {
        return PostEffects.resourceGeneration;
    }

    public static boolean bloomActive() {
        return PostEffects.bloom != PostEffects.Quality.Off;
    }

    public static boolean blurActive() {
        return PostEffects.blurActive();
    }

    public static boolean extractingWarp() {
        return GuiWarp.extracting();
    }

    public static void blurPanel(int n, int n2, int n3, int n4) {
        PostEffects.blurPanel(n, n2, n3, n4);
    }

    public static void blurPanel(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9) {
        PostEffects.blurPanel(f, f2, f3, f4, f5, f6, f7, f8, f9);
    }
}

