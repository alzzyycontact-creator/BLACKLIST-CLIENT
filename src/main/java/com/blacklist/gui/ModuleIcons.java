package com.blacklist.gui;

import com.blacklist.module.Module;

import java.util.Locale;
import java.util.Map;

/**
 * Picks the little picture that sits to the left of a module name.
 *
 * <p>The list is a wall of text, so the owner asked for the weapon or tool each
 * module actually works with to be visible at a glance: Crystal PvP Bot gets a
 * crystal, Mace PvP Bot a mace, Anchor Hunter an anchor, the base finders a
 * compass. Only icon names that already ship in textures/gui/icons are used, so
 * this adds no asset weight; anything unmapped falls back to its category icon.
 */
public final class ModuleIcons {
    private ModuleIcons() {
    }

    /** Exact-name matches win; they are the ones the owner called out by name. */
    private static final Map<String, String> EXACT = Map.ofEntries(
            Map.entry("crystal pvp bot", "sparkles"),
            Map.entry("mace pvp bot", "swords"),
            Map.entry("sword pvp bot", "swords"),
            Map.entry("smp bot", "shield"),
            Map.entry("uhc bot", "shield"),
            Map.entry("anchor macro", "map-pin"),
            Map.entry("anchortap", "map-pin"),
            Map.entry("autoanchor", "map-pin"),
            Map.entry("autocrystal", "sparkles"),
            Map.entry("crystal optimizer", "sparkles"),
            Map.entry("crystal tap", "sparkles"),
            Map.entry("rtp", "map-pin"),
            Map.entry("base finder", "search"),
            Map.entry("spawnerfinder", "scan"),
            Map.entry("sus chunk finder", "scan"),
            Map.entry("prime chunk finder", "scan"),
            Map.entry("chunk finder v2", "scan"),
            Map.entry("holes esp", "scan"),
            Map.entry("emotes", "sparkles"),
            Map.entry("idle emote", "sparkles"),
            Map.entry("yart", "sparkles"),
            Map.entry("capes", "star"),
            Map.entry("china hat", "star"),
            Map.entry("player model", "user"),
            Map.entry("skin changer", "user"),
            Map.entry("freecam", "eye"),
            Map.entry("freelook", "eye"),
            Map.entry("esp", "eye"),
            Map.entry("itemesp", "eye"),
            Map.entry("storageesp", "eye"),
            Map.entry("nametags", "map-pin"),
            Map.entry("tracers", "share-2"),
            Map.entry("pearl trajectory", "share-2"),
            Map.entry("pearl particles", "sparkles"),
            Map.entry("line glyphs", "sparkles"),
            Map.entry("motion blur", "eye"),
            Map.entry("custom fov", "eye"),
            Map.entry("stretched res", "panels-top-left"),
            Map.entry("clickgui", "settings"),
            Map.entry("hud scenes", "panels-top-left"),
            Map.entry("ambient particles", "sparkles"),
            Map.entry("astral weapon trails", "sparkles"),
            Map.entry("worldlyrics", "list"),
            Map.entry("blacklist linux terminal", "keyboard"),
            Map.entry("chat macro", "keyboard"),
            Map.entry("autogg", "keyboard"),
            Map.entry("auto gg", "keyboard"),
            Map.entry("autosell", "download"),
            Map.entry("auto sell", "download"),
            Map.entry("ordertropper", "download"),
            Map.entry("order dropper", "download"),
            Map.entry("autotpa", "share-2"),
            Map.entry("auto tpa", "share-2"),
            Map.entry("autoreconnect", "signal"),
            Map.entry("auto reconnect", "signal"),
            Map.entry("auto pearl catch", "crosshair"),
            Map.entry("wind charge hop", "crosshair"),
            Map.entry("shield breaker", "shield"),
            Map.entry("totem hit", "shield"),
            Map.entry("hoverttem", "shield"),
            Map.entry("hovertotem", "shield"),
            Map.entry("skinq", "shield"),
            Map.entry("skin protect", "shield"),
            Map.entry("anti inv leak", "shield"),
            Map.entry("armor trim hider", "shield"),
            Map.entry("self destruct", "power"));

    /** Keyword fallbacks for the long tail, checked in order. */
    private static final String[][] KEYWORDS = {
            {"crystal", "sparkles"},
            {"mace", "swords"},
            {"sword", "swords"},
            {"anchor", "map-pin"},
            {"pearl", "crosshair"},
            {"shield", "shield"},
            {"totem", "shield"},
            {"esp", "eye"},
            {"tracer", "share-2"},
            {"chunk", "scan"},
            {"base", "search"},
            {"finder", "search"},
            {"spawner", "scan"},
            {"rtp", "map-pin"},
            {"waypoint", "map-pin"},
            {"teleport", "map-pin"},
            {"fly", "upload"},
            {"jump", "upload"},
            {"speed", "gauge"},
            {"sprint", "gauge"},
            {"walk", "footprints"},
            {"scaffold", "panels-top-left"},
            {"auto", "rotate-ccw"},
            {"macro", "keyboard"},
            {"chat", "keyboard"},
            {"hud", "panels-top-left"},
            {"sound", "bell"},
            {"music", "bell"},
            {"alert", "triangle-alert"},
            {"notify", "bell"},
            {"fps", "gauge"},
            {"ping", "signal"},
            {"lag", "signal"},
            {"reconnect", "signal"},
            {"cape", "star"},
            {"hat", "star"},
            {"emote", "sparkles"},
            {"particle", "sparkles"},
            {"trail", "sparkles"},
            {"glow", "sparkles"},
            {"blur", "eye"},
            {"camera", "eye"},
            {"fov", "eye"},
            {"skin", "user"},
            {"model", "user"},
            {"player", "user"},
            {"inv", "flask-conical"},
            {"inventory", "flask-conical"},
            {"item", "flask-conical"},
            {"eat", "flask-conical"},
            {"gap", "flask-conical"},
            {"potion", "flask-conical"},
            {"heal", "flask-conical"},
            {"click", "crosshair"},
            {"aim", "crosshair"},
            {"hit", "crosshair"},
            {"attack", "crosshair"},
            {"aura", "crosshair"},
            {"trigger", "crosshair"},
            {"bot", "shield"},
            {"self", "power"},
            {"destruct", "power"},
    };

    /**
     * Icon name for a module, or its category icon when nothing matches.
     *
     * @return an icon file name that exists under textures/gui/icons
     */
    public static String of(Module module) {
        String name = module.getName().toLowerCase(Locale.ROOT).replace('_', ' ');
        String exact = EXACT.get(name);
        if (exact != null) {
            return exact;
        }
        String display = module.getDisplayName() == null ? name : module.getDisplayName().toLowerCase(Locale.ROOT);
        for (String[] pair : KEYWORDS) {
            if (name.contains(pair[0]) || display.contains(pair[0])) {
                return pair[1];
            }
        }
        return com.blacklist.render.UiIcons.category(module.getCategory());
    }
}
