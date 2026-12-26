/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.modules.render;

import com.blacklist.gui.HudServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.FontManager;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

public class HudModule
extends Module {
    public final ModeSetting style = this.addSetting(new ModeSetting("HUD Style", "Blacklist or Wyvern-inspired panels; placement and visibility stay unchanged", "Blacklist", "Blacklist", "Wyvern Modern", "Wyvern Nurik", "Wyvern Velka", "Obsidian Island"));
    public final ModeSetting font = this.addSetting(new ModeSetting("HUD Font", "Font used by every HUD overlay", "Inter", "Inter", "SF Pro", "Minecraft"));
    public final StringSetting staffNames = this.addSetting(new StringSetting("Staff Names", "Donut account names, comma separated; blank uses the reference list", ""));
    private final BooleanSetting w = this.addSetting(new BooleanSetting("Watermark", "Show Blacklist watermark", true));
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Module List", "Show active modules", true));
    private final BooleanSetting m = this.addSetting(new BooleanSetting("Info Panel", "Show coords/fps/ping etc", true));
    private final BooleanSetting d = this.addSetting(new BooleanSetting("Keybinds", "Show active module keybinds", true));
    private final BooleanSetting b = this.addSetting(new BooleanSetting("Potions", "Show active potion effects", false));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("Armor", "Show armor display", true));
    public final BooleanSetting speed = this.addSetting(new BooleanSetting("Speed", "Show the speed graph", false));
    public final BooleanSetting inventory = this.addSetting(new BooleanSetting("Inventory", "Show the Blacklist inventory widget", false));
    public final BooleanSetting cooldowns = this.addSetting(new BooleanSetting("Cooldowns", "Show item cooldowns", false));
    public final BooleanSetting radar = this.addSetting(new BooleanSetting("Radar", "Retired radar-widget preference", false));
    public final BooleanSetting keystrokes = this.addSetting(new BooleanSetting("Keystrokes", "Show movement keys and mouse buttons as they are pressed", false));
    public final BooleanSetting music = this.addSetting(new BooleanSetting("Music Bar", "Retired music-widget preference", false));
    public final BooleanSetting watermarkUser = this.addSetting(new BooleanSetting("Watermark User", "Show player name", true));
    public final BooleanSetting watermarkServer = this.addSetting(new BooleanSetting("Watermark IP", "Show server address", true));
    public final BooleanSetting watermarkFps = this.addSetting(new BooleanSetting("Watermark FPS", "Show frame rate", true));
    public final BooleanSetting watermarkTime = this.addSetting(new BooleanSetting("Watermark Time", "Show local time", true));
    public final ModeSetting watermarkLogo = this.addSetting(new ModeSetting("Watermark Logo Side", "Logo tile position", "Left", "Left", "Right"));
    public final ModeSetting keyDisplay = this.addSetting(new ModeSetting("Keybind Display", "Show every bound module or only enabled modules", "Always", "Always", "Active Only"));
    public final ModeSetting cooldownItems = this.addSetting(new ModeSetting("Cooldown Items", "Which cooldown items to display", "Combat", "Combat", "All"));
    public final BooleanSetting inventoryHeader = this.addSetting(new BooleanSetting("Inventory Header", "Show inventory title", true));
    public final NumberSetting radarRange = this.addSetting(new NumberSetting("Radar Range", "Retired radar-widget preference", 47.0, 20.0, 80.0, 5.0));
    public final BooleanSetting radarMobs = this.addSetting(new BooleanSetting("Radar Mobs", "Retired radar-widget preference", false));
    public final BooleanSetting keystrokesMouse = this.addSetting(new BooleanSetting("Keystrokes Mouse", "Show the left and right mouse buttons", true));
    public final BooleanSetting keystrokesSpace = this.addSetting(new BooleanSetting("Keystrokes Space", "Show the jump key", true));
    public final BooleanSetting keystrokesCps = this.addSetting(new BooleanSetting("Keystrokes CPS", "Clicks per second under each mouse button", true));
    public final BooleanSetting keystrokesArrows = this.addSetting(new BooleanSetting("Keystrokes Arrows", "Label the movement keys with arrows instead of WASD", false));
    public final NumberSetting keystrokesPadding = this.addSetting(new NumberSetting("Keystrokes Padding", "Space between the keys and the card edge", 5.0, 1.0, 10.0, 1.0));
    public final NumberSetting keystrokesBackground = this.addSetting(new NumberSetting("Keystrokes BG Alpha", "Card background opacity, from 0 to 255", 150.0, 0.0, 255.0, 5.0));
    public final BooleanSetting keystrokesShadow = this.addSetting(new BooleanSetting("Keystrokes Shadow", "Soft shadow under the card", true));
    public final ModeSetting musicLayout = this.addSetting(new ModeSetting("Music Layout", "Music card layout", "Bottom", "Bottom", "Compact"));
    public final BooleanSetting musicProgress = this.addSetting(new BooleanSetting("Music Progress", "Show track progress", true));
    public final BooleanSetting musicTime = this.addSetting(new BooleanSetting("Music Time", "Show track position and duration", true));
    public final ModeSetting armorLayout = this.addSetting(new ModeSetting("Armor Layout", "Equipment arrangement", "Horizontal", "Horizontal", "Vertical"));
    public final NumberSetting armorSpacing = this.addSetting(new NumberSetting("Armor Spacing", "Space between equipment slots", 5.0, 0.0, 20.0, 1.0));
    public final ModeSetting armorDurability = this.addSetting(new ModeSetting("Armor Durability", "Durability labels", "Percent", "Off", "Percent", "Remaining"));
    public final BooleanSetting armorBars = this.addSetting(new BooleanSetting("Armor Bars", "Color-coded durability bars", true));
    public final BooleanSetting armorBackground = this.addSetting(new BooleanSetting("Armor Background", "Draw equipment panel", false));
    public final BooleanSetting armorEmpty = this.addSetting(new BooleanSetting("Armor Empty Slots", "Reserve spacing for empty slots without drawing placeholders", true));
    public final BooleanSetting armorReverse = this.addSetting(new BooleanSetting("Armor Reverse", "Reverse equipment order", false));
    public final BooleanSetting armorHands = this.addSetting(new BooleanSetting("Armor Held Items", "Include main hand and offhand", false));
    public final BooleanSetting armorLowHealth = this.addSetting(new BooleanSetting("Armor Low Health Warning", "Show a warning icon when your health is low", true));
    public final NumberSetting armorLowHealthHearts = this.addSetting(new NumberSetting("Armor Low Health Hearts", "Warn at or below this many hearts, absorption included", 4.0, 0.5, 10.0, 0.5));
    public final ColorSetting speedHeader = this.addSetting(new ColorSetting("Speed Header", "Speed graph header color and opacity", -1291845632));
    public final ColorSetting speedBackground = this.addSetting(new ColorSetting("Speed Background", "Speed graph body color and opacity", -1291845632));
    public final ColorSetting speedLine = this.addSetting(new ColorSetting("Speed Line", "Speed graph curve color", -1841171));
    public final BooleanSetting speedCardBackground = this.addSetting(new BooleanSetting("Speed Card Background", "Use the same dark background as the other HUD cards", true));
    private final BooleanSetting J = this.addSetting(new BooleanSetting("Blur Panels", "Blur the world behind each HUD panel, clipped to its rounded shape", true));
    private final BooleanSetting s = this.addSetting(new BooleanSetting("Light Sweep", "Faint light band crossing every HUD panel", true));
    private final BooleanSetting L = this.addSetting(new BooleanSetting("Panel Glow", "Accent gradient and edge light inside HUD panels", true));
    public final ModeSetting moduleListStyle = this.addSetting(new ModeSetting("Module List Style", "Card lists active modules in a titled panel; Rows keeps the stepped list", "Card", "Card", "Rows"));
    private static HudModule p;

    public List<Setting<?>> speedSettings() {
        return List.of(this.speedCardBackground, this.speedHeader, this.speedBackground, this.speedLine);
    }

    public List<Setting<?>> keystrokesSettings() {
        return List.of(this.keystrokesMouse, this.keystrokesSpace, this.keystrokesCps, this.keystrokesArrows, this.keystrokesPadding, this.keystrokesBackground);
    }

    public List<Setting<?>> widgetSettings() {
        return List.of(this.w, this.j, this.m, this.d, this.b, this.i, this.speed, this.inventory, this.cooldowns, this.keystrokes);
    }

    public List<Setting<?>> retiredSettings() {
        ArrayList<Setting<?>> arrayList = new ArrayList<>(List.of(this.music, this.musicLayout, this.musicProgress, this.musicTime));
        arrayList.addAll(List.of(this.radar, this.radarRange, this.radarMobs));
        arrayList.add(this.staffNames);
        arrayList.add(this.keystrokesShadow);
        return List.copyOf(arrayList);
    }

    public List<Setting<?>> sharedSettings() {
        return List.of(this.style, this.font, this.J, this.s, this.L);
    }

    public List<Setting<?>> appearance(String string) {
        List<Setting<?>> list = switch (string) {
            case "speed" -> this.speedSettings();
            case "keybinds" -> List.of(this.keyDisplay, this.J);
            case "inventory" -> List.of(this.inventoryHeader, this.J);
            case "cooldowns" -> List.of(this.cooldownItems, this.J);
            case "staffs" -> List.of(this.J);
            case "keystrokes" -> {
                ArrayList<Setting<?>> var5_4 = new ArrayList<>(this.keystrokesSettings());
                var5_4.add(this.J);
                yield List.copyOf(var5_4);
            }
            case "armor" -> List.of(this.armorLayout, this.armorSpacing, this.armorDurability, this.armorBars, this.armorBackground, this.armorEmpty, this.armorReverse, this.armorHands, this.armorLowHealth, this.armorLowHealthHearts, this.J);
            case "watermark" -> List.of(this.watermarkUser, this.watermarkServer, this.watermarkFps, this.watermarkTime, this.watermarkLogo, this.J);
            case "modules" -> List.of(this.moduleListStyle, this.J);
            case "info", "effects", "target", "miner", "builder", "pilot", "hunter" -> List.of(this.J);
            default -> List.of();
        };
        return Stream.concat(Stream.of(this.style, this.font), list.stream()).distinct().toList();
    }

    public boolean showSpeed() {
        return this.isOperational() && (Boolean)this.speed.getValue() != false;
    }

    public boolean showExtra(String string) {
        boolean bl;
        block14: {
            block13: {
                if (!this.isOperational()) break block13;
                switch (string) {
                    case "inventory": {
                        if (((Boolean)this.inventory.getValue()).booleanValue()) {
                            break;
                        }
                        break block13;
                    }
                    case "cooldowns": {
                        if (((Boolean)this.cooldowns.getValue()).booleanValue()) {
                            break;
                        }
                        break block13;
                    }
                    case "keystrokes": {
                        if (((Boolean)this.keystrokes.getValue()).booleanValue()) {
                            break;
                        }
                        break block13;
                    }
                    default: {
                        break block13;
                    }
                }
                bl = true;
                break block14;
            }
            bl = false;
        }
        return bl;
    }

    public boolean blurPanels() {
        return this.isOperational() && (Boolean)this.J.getValue() != false;
    }

    public boolean lightSweep() {
        return (Boolean)this.s.getValue();
    }

    public boolean panelGlow() {
        return (Boolean)this.L.getValue();
    }

    public boolean moduleCard() {
        return this.moduleListStyle.is("Card");
    }

    public HudModule() {
        super("HUD", "Pick what info shows on your screen", Category.RENDER, -1);
        p = this;
        this.font.onChange(string -> {
            FontManager.invalidateLayout();
            BlacklistLog.info("HUD", "HUD font changed to {}", string);
        });
        for (Setting setting : List.of(this.watermarkUser, this.watermarkServer, this.watermarkFps, this.watermarkTime, this.watermarkLogo)) {
            setting.visibleWhen(this.w::getValue);
        }
        this.keyDisplay.visibleWhen(this.d::getValue);
        this.moduleListStyle.visibleWhen(this.j::getValue);
        this.cooldownItems.visibleWhen(this.cooldowns::getValue);
        this.inventoryHeader.visibleWhen(this.inventory::getValue);
        for (Setting setting : this.keystrokesSettings()) {
            setting.visibleWhen(this.keystrokes::getValue);
        }
        this.keystrokesCps.visibleWhen(() -> (Boolean)this.keystrokes.getValue() != false && (Boolean)this.keystrokesMouse.getValue() != false);
        for (Setting setting : this.retiredSettings()) {
            setting.visibleWhen(() -> false);
        }
        this.speedCardBackground.visibleWhen(this.speed::getValue);
        this.speedLine.visibleWhen(this.speed::getValue);
        for (ColorSetting colorSetting : List.of(this.speedHeader, this.speedBackground)) {
            colorSetting.visibleWhen(() -> (Boolean)this.speed.getValue() != false && (Boolean)this.speedCardBackground.getValue() == false);
        }
        for (Setting<?> setting : new Setting[]{this.armorLayout, this.armorSpacing, this.armorDurability, this.armorBars, this.armorBackground, this.armorEmpty, this.armorReverse, this.armorHands, this.armorLowHealth}) {
            setting.visibleWhen(this.i::getValue);
        }
        this.armorLowHealthHearts.visibleWhen(() -> (Boolean)this.i.getValue() != false && (Boolean)this.armorLowHealth.getValue() != false);
    }

    @Override
    public void onEnable() {
    }

    @Override
    public void onDisable() {
        HudServices.suspend();
    }

    public static HudModule getInstance() {
        return p;
    }

    public boolean showWatermark() {
        return this.isOperational() && (Boolean)this.w.getValue() != false;
    }

    public boolean showModuleList() {
        return this.isOperational() && (Boolean)this.j.getValue() != false;
    }

    public boolean showInfo() {
        return this.isOperational() && (Boolean)this.m.getValue() != false;
    }

    public boolean showKeybinds() {
        return this.isOperational() && (Boolean)this.d.getValue() != false;
    }

    public boolean showPotions() {
        return this.isOperational() && (Boolean)this.b.getValue() != false;
    }

    public boolean showArmor() {
        return this.isOperational() && (Boolean)this.i.getValue() != false;
    }
}

