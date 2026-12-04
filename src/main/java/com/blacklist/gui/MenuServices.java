/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Util
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.gui;

import com.blacklist.auth.AuthManager;
import com.blacklist.auth.AuthScreen;
import com.blacklist.config.LoaderProfiles;
import com.blacklist.config.MenuPreferences;
import com.blacklist.discord.DiscordLink;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.ClickGuiAccount;
import com.blacklist.gui.ClickGuiClientPages;
import com.blacklist.gui.ClickGuiModulePages;
import com.blacklist.gui.HatCatalogSlot;
import com.blacklist.gui.MainMenu;
import com.blacklist.gui.WorkspaceLayout;
import com.blacklist.gui.menu.DiscordAvatar;
import com.blacklist.gui.menu.HatCatalogPicture;
import com.blacklist.gui.menu.MenuPopupState;
import com.blacklist.appearance.SkinOverrides;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.LegitMode;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.WorldMenu;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.MenuScene;
import com.blacklist.render.PostEffects;
import com.blacklist.render.SoftParticles;
import com.blacklist.render.effect.EffectBudgets;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.util.Util;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.entity.player.SkinTextures;

public final class MenuServices {
    private static final MenuPreferences w = new MenuPreferences();
    private static volatile boolean o;
    private static volatile String k;
    private static final String M = "Updates are unavailable. Use the official downloads page.";

    private MenuServices() {
    }

    public static MenuPreferences preferences() {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        return loaderWorkspace == null ? w : loaderWorkspace.profiles().menuPreferences();
    }

    public static boolean savePreferences() {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        if (loaderWorkspace == null) {
            return false;
        }
        try {
            loaderWorkspace.profiles().saveMenuPreferences();
            return true;
        }
        catch (IOException | RuntimeException exception) {
            BlacklistLog.error("Config", "Loader interface preferences could not be saved", exception);
            return false;
        }
    }

    public static void savePreferencesLater() {
        o = true;
    }

    public static void flushPreferences() {
        if (!o) {
            return;
        }
        o = false;
        MenuServices.savePreferences();
    }

    public static boolean startupMotion() {
        return MenuServices.preferences().motion;
    }

    public static void openUpdates(Screen screen) {
        BlacklistLog.info("Updates", "The Loader has no in-game updater; opening the official downloads page", new Object[0]);
        BlacklistLog.info("Updates", "No download page is configured for this build", new Object[0]);
    }

    public static boolean customMenu() {
        return MenuServices.preferences().customMenu;
    }

    public static SkinTextures localAppearance(UUID uUID, SkinTextures skinTextures) {
        return SkinOverrides.apply(uUID, skinTextures);
    }

    public static boolean updateNotice() {
        return false;
    }

    public static void updateNoticeShown() {
    }

    public static String updateNoticeTitle() {
        return "Updates";
    }

    public static String updateNoticeAction() {
        return "View update";
    }

    public static String updateNoticeDetail() {
        return "Client updates";
    }

    public static void updateLater() {
    }

    static ClickGuiModulePages modulePages() {
        return ClickGuiClientPages.INSTANCE;
    }

    public static List<Module> getModules() {
        return LoaderWorkspace.get().getModules();
    }

    public static List<Module> getInterfaceModules() {
        return LoaderWorkspace.get().interfaceModules();
    }

    public static Module getModule(String string) {
        return LoaderWorkspace.get().getModule(string);
    }

    public static String getActiveProfile() {
        return LoaderWorkspace.get().profiles().activeProfile();
    }

    public static String pendingSaveError() {
        return k;
    }

    public static void saveCurrentProfileLater() {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        if (loaderWorkspace == null) {
            return;
        }
        LoaderProfiles loaderProfiles = loaderWorkspace.profiles();
        try {
            loaderProfiles.save();
            k = "";
        }
        catch (IOException | RuntimeException exception) {
            k = "Save failed. Changes are retained for retry; see the Config log.";
            BlacklistLog.error("Config", "Loader profile " + loaderProfiles.activeProfile() + " could not be saved", exception);
        }
        MenuServices.savePreferencesLater();
    }

    public static boolean setSignatureMode(boolean bl) {
        MenuPreferences menuPreferences = MenuServices.preferences();
        List<Module> list = MenuServices.getModules();
        String string = MenuServices.getActiveProfile();
        if (bl && menuPreferences.blacklistPreset.enabled() && !menuPreferences.blacklistPreset.setEnabled(false, list, string, MenuServices::savePreferences)) {
            return false;
        }
        return menuPreferences.signatureMode.setEnabled(bl, list, string, MenuServices::savePreferences);
    }

    public static boolean setBlacklistPreset(boolean bl) {
        MenuPreferences menuPreferences = MenuServices.preferences();
        List<Module> list = MenuServices.getModules();
        String string = MenuServices.getActiveProfile();
        if (bl && menuPreferences.signatureMode.enabled() && !menuPreferences.signatureMode.setEnabled(false, list, string, MenuServices::savePreferences)) {
            return false;
        }
        return menuPreferences.blacklistPreset.setEnabled(bl, list, string, MenuServices::savePreferences);
    }

    public static int getClickUiKey() {
        return LoaderWorkspace.clickUiKey();
    }

    public static void setClickUiKey(int n) {
        LoaderWorkspace.setClickUiKey(n);
    }

    public static String blacklistAccountName() {
        return AuthManager.getUsername();
    }

    public static boolean licenseChangeAvailable() {
        return true;
    }

    public static void changeLicense(Screen screen) {
        BlacklistLog.info("Auth", "License change requested from Settings > Account", new Object[0]);
        AuthManager.beginReauthentication();
        MinecraftClient.getInstance().setScreen((Screen)new AuthScreen(screen));
    }

    public static boolean discordActivityAvailable() {
        return true;
    }

    public static boolean setDiscordPresence(boolean bl) {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        if (loaderWorkspace == null) {
            return false;
        }
        MenuPreferences menuPreferences = MenuServices.preferences();
        boolean bl2 = menuPreferences.discordPresence;
        if (bl2 == bl) {
            return true;
        }
        menuPreferences.discordPresence = bl;
        if (!MenuServices.savePreferences()) {
            menuPreferences.discordPresence = bl2;
            return false;
        }
        loaderWorkspace.discordPresence().setEnabled(bl);
        return true;
    }

    public static ClickGuiAccount linkedAccount() {
        DiscordLink discordLink = DiscordLink.current();
        return new ClickGuiAccount(discordLink.account() != null ? discordLink.account().name() : null, discordLink.state().label(), discordLink.state().dot());
    }

    public static boolean drawLinkedAvatar(DrawContext drawContext, int n, int n2, int n3) {
        return LinkedAvatar.SLOT.draw(drawContext, n, n2, n3);
    }

    public static boolean drawHatCatalog(DrawContext drawContext, int n, int n2, int n3, int n4, int n5, int n6, int n7, int n8, float f, List<ChinaHat.Preview> list, List<HatCatalogSlot> list2) {
        LoaderWorkspace loaderWorkspace = LoaderWorkspace.get();
        if (loaderWorkspace != null) {
            loaderWorkspace.hatCatalogDrawing();
        }
        return HatPicture.PICTURE.draw(drawContext, n, n2, n3, n4, n5, n6, n7, n8, f, list, list2);
    }

    public static boolean legitModeActive() {
        return LegitMode.active();
    }

    public static boolean legitModePauses(Module module) {
        return LegitMode.pauses(module);
    }

    public static boolean legitModeAvailable() {
        return true;
    }

    public static void setLegitMode(boolean bl) {
        LoaderWorkspace.get().setLegitMode(bl);
    }

    public static boolean worldMenuCloses(ClickGui clickGui) {
        return WorldMenu.closes(clickGui);
    }

    public static boolean worldMenuPresents(ClickGui clickGui) {
        return WorldMenu.presents(clickGui);
    }

    public static boolean worldMenuGrab(ClickGui clickGui, double d, double d2, int n, WorkspaceLayout workspaceLayout) {
        return WorldMenu.grab(clickGui, d, d2, n, workspaceLayout);
    }

    public static boolean worldMenuControls(WorkspaceLayout workspaceLayout, double d, double d2) {
        return WorldMenu.controls(workspaceLayout, d, d2);
    }

    public static void worldMenuBar(DrawContext drawContext, ClickGui clickGui, WorkspaceLayout workspaceLayout, int n, int n2) {
        WorldMenu.extractBar(drawContext, clickGui, workspaceLayout, n, n2);
    }

    public static boolean isMainMenu(Screen screen) {
        return screen instanceof MainMenu;
    }

    public static Identifier logo() {
        return MenuScene.logo();
    }

    public static boolean menuPopupAllowed() {
        return MenuPopupState.allowed();
    }

    private static void j() {
        BlacklistLog.info("Updates", "No download page is configured for this build", new Object[0]);
    }

    public static String updateOfferedVersion() {
        return "";
    }

    public static String updateStatus() {
        return "Unavailable";
    }

    public static String updateStatusDetail() {
        return M;
    }

    public static String updateReleaseNotes() {
        return "";
    }

    public static boolean updateAutomatic(boolean bl) {
        MenuPreferences menuPreferences = MenuServices.preferences();
        boolean bl2 = menuPreferences.updateAutoCheck;
        menuPreferences.updateAutoCheck = bl;
        if (!MenuServices.savePreferences()) {
            menuPreferences.updateAutoCheck = bl2;
            return false;
        }
        return true;
    }

    public static void updatePrimary() {
        MenuServices.j();
    }

    public static String updatePrimaryLabel() {
        return "Official downloads";
    }

    public static boolean updatePrimaryEnabled() {
        return true;
    }

    public static void updateSecondary() {
        MenuServices.j();
    }

    public static String updateSecondaryLabel() {
        return "Official downloads";
    }

    public static boolean updateSecondaryEnabled() {
        return true;
    }

    public static boolean updateSkip() {
        return false;
    }

    public static boolean updateSkippable() {
        return false;
    }

    public static boolean setEffectsQuality(PostEffects.Quality quality) {
        Objects.requireNonNull(quality);
        MenuPreferences menuPreferences = MenuServices.preferences();
        PostEffects.Quality quality2 = menuPreferences.effectsQuality;
        if (quality == quality2) {
            return true;
        }
        menuPreferences.effectsQuality = quality;
        if (!MenuServices.savePreferences()) {
            menuPreferences.effectsQuality = quality2;
            return false;
        }
        EffectBudgets.quality = quality;
        return true;
    }

    public static boolean setSoftParticles(boolean bl) {
        MenuPreferences menuPreferences = MenuServices.preferences();
        if (menuPreferences.softParticles == bl) {
            return true;
        }
        boolean bl2 = menuPreferences.softParticles;
        menuPreferences.softParticles = bl;
        if (!MenuServices.savePreferences()) {
            menuPreferences.softParticles = bl2;
            return false;
        }
        SoftParticles.enabled = bl;
        return true;
    }

    static {
        k = "";
    }

    private static final class LinkedAvatar {
        static final DiscordAvatar SLOT = new DiscordAvatar();

        private LinkedAvatar() {
        }
    }

    private static final class HatPicture {
        static final HatCatalogPicture PICTURE = new HatCatalogPicture();

        private HatPicture() {
        }
    }
}

