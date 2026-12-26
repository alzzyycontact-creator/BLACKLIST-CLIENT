/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui;

import com.blacklist.control.ControlServices;
import com.blacklist.gui.ClickGui;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.BlacklistHudLoadout;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.NotificationManager;
import com.blacklist.gui.TargetCard;
import com.blacklist.appearance.SkinOverrides;
import com.blacklist.loader.HudLoader;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.module.LegitMode;
import com.blacklist.module.Module;
import com.blacklist.module.ModuleRegistry;
import com.blacklist.module.modules.casino.CasinoGameModule;
import com.blacklist.module.modules.player.FakeFps;
import com.blacklist.module.modules.render.CustomCrosshair;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.IslandLyrics;
import com.blacklist.module.modules.render.StaffList;
import com.blacklist.module.modules.render.TargetHUD;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import com.blacklist.render.VisualRuntime;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;

public final class HudServices {
    private static final Set<String> y = Set.of("watermark", "info", "modules", "armor", "keybinds", "casino", "effects", "speed", "cooldowns", "inventory", "keystrokes", "notifications", "crosshair", "island", "staffs", "target", "miner", "builder", "pilot", "hunter");

    private HudServices() {
    }

    public static ModuleRegistry registry() {
        return LoaderWorkspace.get();
    }

    public static List<Module> interfaceModules() {
        return HudServices.registry().getModules();
    }

    public static List<Module> displayedModules() {
        return HudServices.interfaceModules();
    }

    public static boolean saveProfile() {
        try {
            LoaderWorkspace.get().profiles().save();
            return true;
        }
        catch (IOException iOException) {
            BlacklistLog.error("Config", "HUD profile save failed", iOException);
            return false;
        }
    }

    public static void suspend() {
        HudLoader.suspend();
    }

    public static void saveFailure() {
        NotificationManager.getInstance().pushStandard("HUD save failed", "Edits remain in memory. Reopen the editor to retry.", NotificationManager.NotifType.WARNING, 6000L);
    }

    public static String activeProfile() {
        return LoaderWorkspace.get().profiles().activeProfile();
    }

    public static boolean locked(String string) {
        return LoaderWorkspace.get().profiles().hudLocked(string);
    }

    public static void locked(String string, boolean bl) {
        LoaderWorkspace.get().profiles().hudLocked(string, bl);
    }

    public static boolean saveLocal() {
        try {
            LoaderWorkspace.get().profiles().saveMenuPreferences();
            return true;
        }
        catch (IOException iOException) {
            BlacklistLog.error("Config", "HUD lock save failed", iOException);
            return false;
        }
    }

    public static boolean motion() {
        return MenuServices.preferences().motion;
    }

    public static boolean light() {
        return MenuServices.preferences().clickGuiLight;
    }

    public static double opacity() {
        return MenuServices.preferences().clickGuiOpacity;
    }

    public static boolean gradient() {
        return MenuServices.preferences().clickGuiGradient;
    }

    public static Theme.Look look() {
        return MenuServices.preferences().clickGuiLook();
    }

    public static boolean available(String string) {
        return y.contains(string);
    }

    public static List<Setting<?>> appearance(String string) {
        HudModule hudModule = HudModule.getInstance();
        if (!HudServices.available(string)) {
            return List.of();
        }
        if (string.equals("target") || string.equals("staffs")) {
            Module module = string.equals("target") ? ControlServices.module(TargetHUD.class) : ControlServices.module(StaffList.class);
            ArrayList arrayList = new ArrayList();
            if (module != null) {
                arrayList.addAll(module.getSettings());
            }
            if (hudModule != null) {
                arrayList.addAll(hudModule.appearance(string));
            }
            return List.copyOf(arrayList);
        }
        return hudModule == null ? List.of() : hudModule.appearance(string);
    }

    public static boolean visible(String string) {
        HudModule hudModule = HudModule.getInstance();
        if (hudModule == null || !HudServices.available(string)) {
            return false;
        }
        return switch (string) {
            case "watermark" -> hudModule.showWatermark();
            case "info" -> hudModule.showInfo();
            case "modules" -> hudModule.showModuleList();
            case "armor" -> hudModule.showArmor();
            case "keybinds" -> hudModule.showKeybinds();
            case "effects" -> hudModule.showPotions();
            case "casino" -> casinoActive();
            case "speed" -> hudModule.showSpeed();
            case "crosshair" -> CustomCrosshair.isActive();
            case "staffs" -> StaffList.active();
            case "notifications" -> true;
            case "island" -> IslandLyrics.active() || WyvernHud.obsidian();
            case "target" -> {
                TargetHUD var4_4 = ControlServices.module(TargetHUD.class);
                if (var4_4 != null && var4_4.isOperational()) {
                    yield true;
                }
                yield false;
            }
            case "cooldowns", "inventory", "keystrokes" -> hudModule.showExtra(string);
            case "miner", "builder", "pilot", "hunter" -> {
                if (HudOverlay.botCard(string).live() != null) {
                    yield true;
                }
                yield false;
            }
            default -> hudModule.isOperational();
        };
    }

    public static boolean interfaceOpen() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.currentScreen instanceof ClickGui;
    }

    public static void openAppearance(HudOverlay.Element element) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        minecraftClient.setScreen((Screen)ClickGui.hud(minecraftClient.currentScreen, element));
    }

    public static boolean legit() {
        return LegitMode.active();
    }

    public static String displayedName(UUID uUID, String string) {
        return SkinOverrides.name(uUID, string);
    }

    public static int displayedFps(int n) {
        return FakeFps.displayed(n);
    }

    public static DrawContext route(DrawContext drawContext) {
        return StreamProofRuntime.route(drawContext, false, false);
    }

    public static boolean islandActive() {
        return IslandLyrics.active();
    }

    public static boolean islandContent() {
        return IslandLyrics.content() || WyvernHud.obsidian();
    }

    public static boolean crosshairActive() {
        return CustomCrosshair.isActive();
    }

    public static int crosshairRadius() {
        return CustomCrosshair.previewRadius();
    }

    public static void crosshair(DrawContext drawContext, int n, int n2) {
        CustomCrosshair.preview(drawContext, n, n2);
    }

    public static void island(DrawContext drawContext, int n, int n2, int n3, boolean bl) {
        if (WyvernHud.obsidian()) {
            ObsidianIsland.draw(drawContext, n, n2, n3, 42, bl);
            return;
        }
        IslandLyrics islandLyrics = IslandLyrics.getInstance();
        if (islandLyrics != null) {
            islandLyrics.draw(drawContext, n, n2, n3, bl);
        }
    }

    public static void notifications(DrawContext drawContext, int n, int n2) {
        NotificationManager.preview(drawContext, n, n2);
    }

    public static boolean targetSample() {
        return VisualRuntime.target() == null && TargetCard.waiting();
    }

    public static boolean staffActive() {
        return StaffList.active();
    }

    public static boolean staffHeads() {
        return StaffList.showHeads();
    }

    public static List<BlacklistHudLoadout.Row> staffRows() {
        return StaffList.snapshot().stream().map(staff -> new BlacklistHudLoadout.Row(staff.name(), staff.status().label, ItemStack.EMPTY, staff.info(), staff.status().tint)).toList();
    }

    public static boolean casinoActive() {
        return CasinoGameModule.activeModule() != null;
    }

    public static String casinoTitle() {
        CasinoGameModule casinoGameModule = CasinoGameModule.activeModule();
        return casinoGameModule == null ? "Blackjack" : casinoGameModule.getDisplayName();
    }

    public static List<String[]> casinoRows() {
        CasinoGameModule casinoGameModule = CasinoGameModule.activeModule();
        return casinoGameModule == null ? List.of(new String[]{"Drawing", "Dealer"}, new String[]{"Player", "18"}, new String[]{"Dealer", "6"}, new String[]{"Dealer plan", "A"}) : casinoGameModule.hudRows();
    }

    public static List<HudOverlay.BotCard> botCards() {
        return HudOverlay.botCards();
    }

    public static void target(DrawContext drawContext, int n, int n2, boolean bl) {
        TargetCard.draw(drawContext, n, n2, bl);
    }
}

