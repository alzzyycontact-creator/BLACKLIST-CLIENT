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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.util.PlayerInput;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ModernUpdate248Test {

    @Test
    void crystalAnchorRemovedWhileAutoCrystalAndAutoAnchorRemain() throws Exception {
        assertThrows(ClassNotFoundException.class,
                () -> Class.forName("com.blacklist.module.modules.combat.CrystalAnchor"));

        AutoCrystal autoCrystal = new AutoCrystal();
        AutoAnchor autoAnchor = new AutoAnchor();
        assertEquals("AutoCrystal", autoCrystal.getName());
        assertEquals("AutoAnchor", autoAnchor.getName());

        String registrationSource = Files.readString(Path.of("src/main/java/com/blacklist/module/ClientModules.java"));
        assertFalse(registrationSource.contains("CrystalAnchor"), "Combined CrystalAnchor must be removed from ClientModules");
        assertTrue(registrationSource.contains("new AutoCrystal()"));
        assertTrue(registrationSource.contains("new AutoAnchor()"));
    }

    @Test
    void configMigrationStripsRetiredCrystalAnchorWithoutTouchingStandaloneModules() {
        JsonObject root = new JsonObject();
        JsonObject modules = new JsonObject();
        for (String name : List.of("Crystal Anchor", "Sound Debug", "AutoCrystal", "AutoAnchor")) {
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
        assertTrue(migratedModules.has("AutoAnchor"));
    }

    @Test
    void allNineNewModulesAreRegisteredCategorizedAndClassifiedForLegitMode() throws Exception {
        String registrationSource = Files.readString(Path.of("src/main/java/com/blacklist/module/ClientModules.java"));
        for (String cls : List.of(
                "JumpReset", "SnapTap", "AntiInvLeak", "NameProtect",
                "DeathWaypoint", "WeatherNotifier", "SkinProtect", "PearlTrajectory", "CreamyKeys")) {
            assertTrue(registrationSource.contains("new " + cls + "()"), "Missing registration in ClientModules: " + cls);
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

    /** Classic remains the default while the explicitly requested alternatives persist. */
    @Test
    void clickGuiRetainsClassicAndPersistsImportedLayouts() {
        MenuPreferences fresh = new MenuPreferences();
        assertEquals("Classic Menu", fresh.clickGuiLayout);
        assertEquals(List.of("Classic Menu", "Eclipse Menu"), MenuPreferences.CLICK_GUI_LAYOUTS);
        for (String layout : MenuPreferences.CLICK_GUI_LAYOUTS) {
            fresh.clickGuiLayout = layout;
            assertEquals(layout, MenuPreferences.load(fresh.save()).clickGuiLayout);
        }
        JsonObject old = new JsonObject();
        old.addProperty("clickGuiLayoutRevision", 1);
        for (String former : List.of("Classic", "Liquid Glass")) {
            old.addProperty("clickGuiLayout", former);
            assertEquals("Classic Menu", MenuPreferences.load(old).clickGuiLayout);
        }
        for (String former : List.of("Panel Menu", "Nocturne Menu", "Cillops Panels", "Category Panels")) {
            old.addProperty("clickGuiLayout", former);
            assertEquals("Eclipse Menu", MenuPreferences.load(old).clickGuiLayout);
        }
        old.addProperty("clickGuiLayoutRevision", 0);
        old.addProperty("clickGuiLayout", "Panel Menu");
        assertEquals("Classic Menu", MenuPreferences.load(old).clickGuiLayout);
    }

    @Test
    void snapTapLastInputPriorityResolvesOpposingKeysWithoutDeadFrame() {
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

        last = SnapTap.nextLastDirection(true, false, true, true, last);
        assertEquals(-1, last);
    }
}
