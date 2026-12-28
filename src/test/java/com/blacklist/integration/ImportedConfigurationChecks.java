package com.blacklist.integration;

import com.blacklist.config.MenuPreferences;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.VisualFusion;
import com.blacklist.module.modules.player.AntiFarmLag;
import com.blacklist.module.NetworkImpact;
import com.google.gson.JsonArray;
import java.util.Set;

/** Runs against compiled production classes and the real named dependency classpath, without launching Minecraft. */
public final class ImportedConfigurationChecks {
    private static int assertions;
    private static void check(boolean condition, String message) {
        assertions++;
        if (!condition) throw new AssertionError(message);
    }
    public static void main(String[] args) {
        check(new MenuPreferences().clickGuiLayout.equals("Classic Menu"), "Classic default");
        for (String layout : MenuPreferences.CLICK_GUI_LAYOUTS) {
            var preferences = new MenuPreferences();
            preferences.clickGuiLayout = layout;
            preferences.panelColumns.put("COMBAT", new int[]{10, 20});
            var loaded = MenuPreferences.load(preferences.save());
            check(layout.equals(loaded.clickGuiLayout), "layout round trip");
            check(loaded.panelColumns.get("COMBAT")[0] == 10, "panel positions");
        }
        var old = new MenuPreferences().save();
        old.addProperty("panelColumnsRevision", 1);
        var pair = new JsonArray(); pair.add(1); pair.add(2);
        old.getAsJsonObject("panelColumns").add("COMBAT", pair);
        check(MenuPreferences.load(old).panelColumns.isEmpty(), "old packing resets");
        old.addProperty("clickGuiLayout", "unknown retired layout");
        check(MenuPreferences.load(old).clickGuiLayout.equals("Classic Menu"), "unknown layout fallback");
        var hud = new HudModule();
        check(hud.style.getValue().equals("Blacklist") && hud.style.getModes().size() == 4, "HUD choices");
        check(hud.sharedSettings().contains(hud.style) && hud.appearance("watermark").contains(hud.style), "HUD style discoverability");
        for (String style : hud.style.getModes()) { hud.style.setValue(style); check(hud.style.getValue().equals(style), "HUD style setter"); }
        var hats = new ChinaHat();
        check(hats.getSettings().stream().noneMatch(s -> s.getName().contains("Dominus") || s.getName().contains("Valkyrie")
                || s.getName().contains("Horns") || s.getName().contains("Fedora") || s.getName().contains("Void Star")), "retired hats exposed");
        check(hats.getSettings().stream().anyMatch(s -> s.getName().equals("Shakespeare")), "original bust preserved");
        check(hats.styleSettings().stream().noneMatch(s -> s.getName().contains("Horns") || s.getName().contains("Dominus")), "hat catalog retired");
        var fusion = new VisualFusion();
        check(!fusion.isEnabled() && !fusion.rings.getValue(), "fusion and duplicate rings default off");
        fusion.composition.setValue("Ambient");
        check(fusion.lattice.getValue() && !fusion.cubes.getValue() && !fusion.rings.getValue(), "Ambient composition");
        fusion.composition.setValue("Motion");
        check(!fusion.lattice.getValue() && fusion.cubes.getValue() && fusion.rings.getValue(), "Motion composition");
        fusion.composition.setValue("Hybrid");
        check(fusion.lattice.getValue() && fusion.cubes.getValue() && !fusion.rings.getValue(), "Hybrid composition");
        check(fusion.getNetworkImpacts().equals(Set.of(NetworkImpact.RENDER_ONLY)), "cosmetic-only classification");
        var farm = new AntiFarmLag();
        check(!farm.isEnabled(), "farm optimization opt-in");
        check(farm.getNetworkImpacts().equals(Set.of(NetworkImpact.RENDER_ONLY)), "farm client-only classification");
        System.out.println("PASS: " + assertions + " actual configuration/module integration assertions (not game rendering)");
    }
}
