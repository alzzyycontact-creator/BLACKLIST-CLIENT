package com.blacklist.module;

import com.blacklist.config.GameplayConfigMigration;
import com.blacklist.config.MenuPreferences;
import com.blacklist.gui.ModuleCategory;
import com.blacklist.module.modules.combat.AutoAnchor;
import com.blacklist.module.modules.combat.AutoCrystal;
import com.blacklist.module.modules.combat.JumpReset;
import com.blacklist.module.modules.movement.SnapTap;
import com.blacklist.module.modules.player.AntiInvLeak;
import com.blacklist.module.modules.player.DeathWaypoint;
import com.blacklist.module.modules.player.NameProtect;
import com.blacklist.module.modules.player.WeatherNotifier;
import com.blacklist.module.modules.render.CreamyKeys;
import com.blacklist.module.modules.render.PearlTrajectory;
import com.blacklist.module.modules.render.SkinProtect;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.util.PlayerInput;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModernUpdate248Test {

    @Test
    void crystalAnchorRemovedWhileAutoCrystalAndAutoAnchorRemain() {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.blacklist.module.modules.combat.CrystalAnchor"));

        List<Module> modules = new ArrayList<>();
        ClientModules.register(modules::add);
        Set<String> names = modules.stream().map(Module::getName).collect(Collectors.toSet());

        assertFalse(names.contains("Crystal Anchor"), "Combined Crystal Anchor must be removed");
        assertTrue(names.contains("AutoCrystal"), "Standalone AutoCrystal must remain");
        assertTrue(names.contains("Auto Anchor"), "Standalone Auto Anchor must remain");
        assertTrue(modules.stream().anyMatch(AutoCrystal.class::isInstance));
        assertTrue(modules.stream().anyMatch(AutoAnchor.class::isInstance));
    }

    @Test
    void configMigrationStripsRetiredCrystalAnchorWithoutTouchingStandaloneModules() {
        JsonObject root = new JsonObject();
        JsonObject modules = new JsonObject();
        for (String name : List.of("Crystal Anchor", "Sound Debug", "AutoCrystal", "Auto Anchor")) {
            JsonObject m = new JsonObject();
            m.addProperty("enabled", true);
            m.add("settings", new JsonObject());
            modules.add(name, m);
        }
        root.add("modules", modules);

        JsonObject migrated = GameplayConfigMigration.normalize(root);
        JsonObject migratedModules = migrated.getAsJsonObject("modules");
        assertFalse(migratedModules.has("Crystal Anchor"));
        assertFalse(migratedModules.has("Sound Debug"));
        assertTrue(migratedModules.has("AutoCrystal"));
        assertTrue(migratedModules.has("Auto Anchor"));
    }

    @Test
    void allNineNewModulesAreRegisteredCategorizedAndClassifiedForLegitMode() {
        List<Module> modules = new ArrayList<>();
        ClientModules.register(modules::add);
        Set<String> names = modules.stream().map(Module::getName).collect(Collectors.toSet());

        List<String> expectedNew = List.of(
                "Anti Inv Leak",
                "Name Protect",
                "Skin Protect",
                "Pearl Trajectory",
                "Death Waypoint",
                "Snap Tap",
                "Jump Reset",
                "Weather Notifier",
                "Creamy Keys"
        );
        for (String expected : expectedNew) {
            assertTrue(names.contains(expected), "Missing module registration: " + expected);
        }

        AntiInvLeak antiInvLeak = new AntiInvLeak();
        NameProtect nameProtect = new NameProtect();
        SkinProtect skinProtect = new SkinProtect();
        PearlTrajectory pearlTrajectory = new PearlTrajectory();
        DeathWaypoint deathWaypoint = new DeathWaypoint();
        SnapTap snapTap = new SnapTap();
        JumpReset jumpReset = new JumpReset();
        WeatherNotifier weatherNotifier = new WeatherNotifier();
        CreamyKeys creamyKeys = new CreamyKeys();

        assertEquals(ModuleCategory.MISC, ModuleCategory.of(antiInvLeak));
        assertEquals(ModuleCategory.MISC, ModuleCategory.of(nameProtect));
        assertEquals(ModuleCategory.MISC, ModuleCategory.of(deathWaypoint));
        assertEquals(ModuleCategory.MISC, ModuleCategory.of(weatherNotifier));
        assertEquals(ModuleCategory.COSMETICS, ModuleCategory.of(skinProtect));
        assertEquals(ModuleCategory.COSMETICS, ModuleCategory.of(creamyKeys));
        assertEquals(ModuleCategory.VISUALS, ModuleCategory.of(pearlTrajectory));
        assertEquals(ModuleCategory.MOVEMENT, ModuleCategory.of(snapTap));
        assertEquals(ModuleCategory.COMBAT, ModuleCategory.of(jumpReset));

        // Visual / QoL modules are permitted in Legit Mode; input-assist modules are excluded
        assertTrue(LegitMode.keeps(antiInvLeak));
        assertTrue(LegitMode.keeps(nameProtect));
        assertTrue(LegitMode.keeps(skinProtect));
        assertTrue(LegitMode.keeps(pearlTrajectory));
        assertTrue(LegitMode.keeps(deathWaypoint));
        assertTrue(LegitMode.keeps(weatherNotifier));
        assertTrue(LegitMode.keeps(creamyKeys));
        assertFalse(LegitMode.keeps(snapTap));
        assertFalse(LegitMode.keeps(jumpReset));
    }

    @Test
    void clickGuiLayoutDefaultsToLiquidGlassAndPersistsChoices() {
        MenuPreferences fresh = new MenuPreferences();
        assertEquals("Liquid Glass", fresh.clickGuiLayout);
        assertEquals(List.of("Liquid Glass", "Category Panels", "Classic"), MenuPreferences.CLICK_GUI_LAYOUTS);

        // Legacy menu.json without clickGuiLayoutRevision upgrades to Liquid Glass
        JsonObject legacy = new JsonObject();
        legacy.addProperty("clickGuiLayout", "Classic");
        assertEquals("Liquid Glass", MenuPreferences.load(legacy).clickGuiLayout);

        // Saved modern layout round-trips accurately
        fresh.clickGuiLayout = "Category Panels";
        MenuPreferences loadedPanels = MenuPreferences.load(fresh.save());
        assertEquals("Category Panels", loadedPanels.clickGuiLayout);

        fresh.clickGuiLayout = "Classic";
        MenuPreferences loadedClassic = MenuPreferences.load(fresh.save());
        assertEquals("Classic", loadedClassic.clickGuiLayout);
    }

    @Test
    void snapTapLastInputPriorityResolvesOpposingKeysWithoutDeadFrame() {
        // Press Left (-1), then press Right while still holding Left -> Right (+1) wins
        int last = SnapTap.nextLastDirection(true, false, false, false, 0);
        assertEquals(-1, last);
        last = SnapTap.nextLastDirection(true, true, true, false, last);
        assertEquals(1, last);

        PlayerInput neutralFromVanilla = new PlayerInput(false, false, false, false, false, false, true);
        PlayerInput resolvedRight = SnapTap.resolveInput(
                neutralFromVanilla, false, false, true, true, true, last, false, 0);
        assertFalse(resolvedRight.left());
        assertTrue(resolvedRight.right());
        assertTrue(resolvedRight.sprint());

        // Release Right while still holding Left -> Left (-1) immediately resumes
        last = SnapTap.nextLastDirection(true, false, true, true, last);
        assertEquals(-1, last);
    }
}
