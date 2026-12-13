/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.bot.BotPanel;
import com.blacklist.config.MenuPreferences;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.ModuleSearch;
import com.blacklist.gui.SkyControls;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.bot.NobleBotModule;
import com.blacklist.module.modules.player.FakeScoreboard;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public enum ModuleCategory {

        ACTIVE("Active", "signal"),
        FAVORITES("Favorites", "star"),
        COMBAT("Combat", "swords"),
        MOVEMENT("Movement", "footprints"),
        PLAYER("Player", "user"),
        VISUALS("Visuals", "eye"),
        COSMETICS("Cosmetics", "paintbrush"),
        // The rail reads top to bottom in order of how often it is opened: the fight
        // pages first, then the automation and the shops, with the utility pages last.
        // Bots shared the Combat swords icon, which made the two pages read as one
        // section twice. A shield marks it as the automation page instead.
        BOTS("Bots", "shield"),
        // BlockESP is the only finder left, and its icon is the scanner it really is.
        BASE_FINDING("Base Finding", "scan"),
        // The pameska base-finding set, ported whole and kept on its own page because the
        // owner asked for it under this exact name rather than mixed into Base Finding.
        ORIGINAL_TWO("Original 2", "sparkles"),
        // The donutsmp texture has shipped all along and was never wired to the page.
        DONUTSMP("DonutSmp", "donutsmp"),
        MISC("Misc", "list");
    public final String label;
    public final String icon;
    private static final Set<String> G;
    private static final Set<String> H;
    private static final Set<String> J;
    private static final Set<String> x;
    private static final Set<String> V;

    private ModuleCategory(String string2, String string3) {
        this.label = string2;
        this.icon = string3;
    }

    public static List<ModuleCategory> shown() {
        if (MenuServices.legitModeActive()) {
            return List.of(ACTIVE, FAVORITES, VISUALS, COSMETICS, MISC);
        }
        return List.of(ModuleCategory.values());
    }

    public boolean selectFrom(ModuleCategory moduleCategory, Runnable runnable) {
        if (this == moduleCategory) {
            return false;
        }
        runnable.run();
        return true;
    }

    public static ModuleCategory of(Module module) {
        if (module.getName().equals("Mimic") || module.getName().equals("Name Changer") || module.getName().equals("Name Protect") || module.getName().equals("Anti Inv Leak") || module.getName().equals("Weather Notifier") || module.getName().equals("Death Waypoint") || module.getName().equals("Fake Rank") || module.getName().equals("Fake FPS") || module.getName().equals("Bass Booster") || module.getName().equals("Blacklist Linux Terminal") || MenuServices.modulePages().clientTool(module)) {
            return MISC;
        }
        if (G.contains(module.getName())) {
            return COMBAT;
        }
        if (H.contains(module.getName())) {
            return PLAYER;
        }
        if (J.contains(module.getName())) {
            return VISUALS;
        }
        if (V.contains(module.getName())) {
            return COSMETICS;
        }
        // The ported pameska finders sit together under their own name. They are all
        // chunk and base hunters, so the page reads as one subject instead of five
        // unrelated entries scattered through Base Finding.
        if (module instanceof com.blacklist.module.modules.finding.BaseFinder
                || module instanceof com.blacklist.module.modules.finding.NewChunks
                || module instanceof com.blacklist.module.modules.finding.GeodeBasePredictor
                || module instanceof com.blacklist.module.modules.finding.MediaFinder
                || module instanceof com.blacklist.module.modules.finding.PlayerActivity
                || module instanceof com.blacklist.basefinding.BaseModule) {
            return ORIGINAL_TWO;
        }
        // Base Finding is now just BlockESP plus the storage overlay: the chunk, sus chunk
        // and tunnel finders were removed because none of them were reliable enough to
        // justify a page of their own.
        if (module instanceof com.blacklist.module.modules.finding.BlockEsp
                || module instanceof com.blacklist.module.modules.render.StorageESP) {
            return BASE_FINDING;
        }
        // DonutSmp rigs and the bot panel now live in One Bots tab; the owner asked
        // for a single Bots page, not a separate DonutSmp section.
        // The DonutSmp rigs get their own page: selling, order dropping, the fake pay
        // screen, the fake spawner and the home macro are one workflow and the owner asked
        // for them to be reachable without wading through Bots.
        if (MenuServices.modulePages().donutRig(module)) {
            return DONUTSMP;
        }
        // The Bots page is Noble's bot set plus our own Anchor Hunter, exactly as the
        // owner asked: the Noble bots stay here, the gambling rigs do not.
        if (module instanceof NobleBotModule) {
            return BOTS;
        }
        if (module instanceof BotPanel || module instanceof FakeScoreboard) {
            return BOTS;
        }
        // The casino/gambling rigs used to reach Bots through donutRig. They are not
        // bots, so they land in Misc now.
        if (module instanceof com.blacklist.module.modules.casino.CasinoGameModule) {
            return MISC;
        }
        if (MenuServices.modulePages().companion(module)) {
            return MISC;
        }
        return switch (module.getCategory()) {
            default -> throw new MatchException(null, null);
            case COMBAT -> COMBAT;
            case MOVEMENT -> MOVEMENT;
            case PLAYER -> PLAYER;
            case RENDER, VISUALS -> VISUALS;
        };
    }

    public static String section(Module module) {
        // One Bots page, no sub-sections. The Bots category used to split into
        // "BlackList Bots" and "Server Bots", which the owner read as two different
        // bot systems and asked to merge. Every bot now lands in a single list.
        return MenuServices.modulePages().section(module);
    }

    public boolean sectioned(String string) {
        return string.isBlank() && this != FAVORITES && this != ACTIVE;
    }

    /**
     * How many modules in this category are switched on right now.
     *
     * <p>The owner asked for this to sit beside each category name as a small
     * pill ("Visuals 2"), so a glance at the rail shows where the work is without
     * opening every page. Favorites counts starred modules that are active.
     */
    public int activeCount(java.util.Collection<Module> modules, MenuPreferences menuPreferences) {
        int n = 0;
        for (Module module : modules) {
            if (!module.isEnabled()) {
                continue;
            }
            boolean inCategory;
            if (this == ACTIVE) {
                inCategory = true;
            } else if (this == FAVORITES) {
                inCategory = menuPreferences.moduleFavorite(module.getName());
            } else {
                inCategory = ModuleCategory.of(module) == this;
            }
            if (inCategory) {
                ++n;
            }
        }
        return n;
    }

    public boolean matches(Module module, String string, MenuPreferences menuPreferences) {
        if (!string.isBlank()) {
            return ModuleSearch.rank(module, string) != Integer.MAX_VALUE;
        }
        if (this == ACTIVE) {
            return module.isEnabled();
        }
        return this == FAVORITES ? menuPreferences.moduleFavorite(module.getName()) : ModuleCategory.of(module) == this;
    }

    public List<Module> modules(List<Module> list, String string, MenuPreferences menuPreferences) {
        return SkyControls.present(list, menuPreferences).stream().filter(module -> this.matches((Module)module, string, menuPreferences)).sorted(Comparator.comparing((Module module) -> this.sectioned(string) ? ModuleCategory.section(module) : "").thenComparing(module -> !menuPreferences.moduleFavorite(module.getName())).thenComparing(Module::getDisplayName, String.CASE_INSENSITIVE_ORDER).thenComparing(Module::getName)).toList();
    }

    public static ModuleCategory restore(String string) {
        if (string == null) {
            return VISUALS;
        }
        if (string.equals("RENDER") || string.equals("WORLD")) {
            return VISUALS;
        }
        try {
            return ModuleCategory.valueOf(string);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return VISUALS;
        }
    }

    static {
        G = Set.of("AutoArmor", "AutoGap", "Fake Lag");
        H = Set.of("IgnoreEntity");
        J = Set.of("Freecam", "SmoothCamera", "TargetHUD", "CustomCrosshair", "Damage Markers", "Stretched Res");
        x = Set.of("BlockESP");
        V = Set.of("Animations", "ViewModel", "Sword Models", "Player Trail", "HitFX", "Hit Sounds", "Click Pulse", "JumpFX", "TargetAura", "SelfVisuals", "CustomSky", "Sky Shader", "China Hat", "Wings", "Headless Korblox", "Hide Armour", "Ambient Particles", "Item Physic", "EchoHand", "Hand Chams", "Flame Hands", "Player Model", "Skin Changer", "Skin Protect", "Creamy Keys", "Capes", "Crystal Chams", "Walk Style", "Emotes", "Idle Emote", "Yart", "Pets", "Crypto Pets", "Boobs", "Astral Weapon Trails", "Celestial Weather", "Fog", "WorldLyrics", "KillFX", "GUI Animation", "3D UI", "World Menu", "Line Glyphs", "Pearl Particles", "No Block Rotation", "TimeChanger", "WorldColor", "Motion Blur", "Realistic Water", "Waving Foliage", "Wet Ground", "Snow Ground");
    }
    }

