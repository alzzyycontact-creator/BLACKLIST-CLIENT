/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.blacklist.config.GameplayConfigMigration;
import com.blacklist.config.ModuleState;
import com.blacklist.finding.ItemSelection;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.AimAssist;
import com.blacklist.module.modules.combat.AutoClicker;
import com.blacklist.module.modules.finding.AutoSell;
import com.blacklist.module.modules.movement.Jesus;
import com.blacklist.module.modules.player.FakePay;
import com.blacklist.module.modules.render.Animations;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.CustomCrosshair;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.setting.Setting;
import java.util.Map;

public record ModuleProfileState(boolean enabled, int keybind, Map<Setting<?>, Object> settings, JsonObject archive) {
    public static ModuleProfileState decode(Module module, JsonObject jsonObject) {
        ModuleState moduleState = ModuleState.decode(module, ModuleProfileState.migrate(module, jsonObject));
        return new ModuleProfileState(moduleState.enabled(), moduleState.keybind(), moduleState.settings(), moduleState.archive());
    }

    public static JsonObject migrate(Module module, JsonObject jsonObject) {
        JsonObject jsonObject2;
        if (module instanceof AimAssist) {
            jsonObject = GameplayConfigMigration.aimAssistProfile(jsonObject);
        }
        if (module instanceof PlayerModel) {
            jsonObject = GameplayConfigMigration.playerModelProfile(jsonObject);
        }
        if (module instanceof Jesus) {
            jsonObject = GameplayConfigMigration.jesusProfile(jsonObject);
        }
        JsonObject jsonObject3 = jsonObject2 = (jsonObject = jsonObject.deepCopy()).has("settings") ? jsonObject.getAsJsonObject("settings") : new JsonObject();
        // Preserve older profiles when named cosmetics are rebranded.
        if (module.getName().equals("CustomSky")) {
            renameMode(jsonObject2, "Sky Style", "Israel Flag", "Blacklist Flag");
        }
        if (java.util.Set.of("CustomCrosshair", "TargetAura", "JumpFX", "KillFX").contains(module.getName())) {
            renameMode(jsonObject2, module.getName().equals("JumpFX") ? "Mode" : "Style", "Star of David", "Hex Star");
        }
        if (module instanceof AutoClicker) {
            AutoClicker.migrate(jsonObject2);
        }
        if (module instanceof FakePay) {
            FakePay.migrate(jsonObject2);
        }
        if (module instanceof CustomCrosshair) {
            CustomCrosshair.migrate(jsonObject2);
        }
        if (module instanceof Animations) {
            Animations.migrate(jsonObject2);
        }
        if (module instanceof ChinaHat) {
            ChinaHat.migrate(jsonObject2);
        }
        if (module instanceof AutoSell) {
            ItemSelection.migrate(jsonObject2);
        }
        jsonObject.add("settings", (JsonElement)jsonObject2);
        return jsonObject;
    }

    private static void renameMode(JsonObject settings, String name, String oldValue, String newValue) {
        JsonElement value = settings.get(name);
        if (value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()
                && oldValue.equals(value.getAsString())) settings.addProperty(name, newValue);
    }

    public void apply(Module module) {
        new ModuleState(this.enabled, this.keybind, this.settings, this.archive).apply(module);
    }
}

