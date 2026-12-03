/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui.menu;

import com.blacklist.config.MenuPreferences;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.menu.CinematicSettings;
import com.blacklist.gui.menu.MenuMotion;
import com.blacklist.gui.menu.MenuPopupMotion;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;

public interface MenuPopupState {
    public void blacklistOpenMenuPopup();

    public MenuPopupMotion blacklistMenuPopup();

    public boolean blacklistDrawingMenuPopup();

    public static MenuPopupMotion motion(Screen screen) {
        MenuPopupMotion menuPopupMotion;
        if (screen instanceof MenuPopupState) {
            MenuPopupState menuPopupState = (MenuPopupState)screen;
            menuPopupMotion = menuPopupState.blacklistMenuPopup();
        } else {
            menuPopupMotion = null;
        }
        return menuPopupMotion;
    }

    public static MenuMotion.Pose drawn(Screen screen) {
        if (MinecraftClient.getInstance().world != null) {
            return MenuMotion.Pose.REST;
        }
        MenuPopupMotion menuPopupMotion = MenuPopupState.motion(screen);
        return menuPopupMotion == null ? MenuMotion.Pose.REST : menuPopupMotion.drawn();
    }

    public static boolean allowed() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        MenuPreferences menuPreferences = MenuServices.preferences();
        return menuPreferences.motion && menuPreferences.menuQuality != CinematicSettings.Quality.STATIC && (Double)minecraftClient.options.getPanoramaSpeed().getValue() > 0.0;
    }
}

