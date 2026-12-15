/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.blacklist.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.blacklist.config.AnimationConfigMigration;
import com.blacklist.config.WorldLyricsConfigMigration;
import com.blacklist.control.InputBinding;
import com.blacklist.platform.Profiles;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.LambdaMetafactory;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.stream.Stream;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class GameplayConfigMigration {
    private static final List<String> G = List.of("NameProtect", "AntiAFK", "Aimbot", "LongJump", "Spider", "Velocity", "Grim anti-KB", "Derp", "Spin", "Particles", "NoHurtCam", "FastEat", "Render Animations", "Sound Debug", "Crystal Anchor");
    private static final List<String> l = List.of("Paintings", "Item Frames", "Minecarts", "Falling Blocks", "Armor Stands", "Banners", "Villagers", "Horses", "Signs", "Boats");
    private static final List<String> i = List.of("FOV", "Players", "Mobs", "Animals", "Invisibles", "FOV Cone", "Indicator Width", "Visible Lines", "Hit Zone", "Zone Width", "Zone Opacity", "Zone Fill", "Zone Bloom", "Zone Motion");
    private static final List<String> m = List.of("Bitcoin", "Solana", "Ethereum", "Litecoin", "Monero");
    private static final Map<String, Double> D = Map.ofEntries(Map.entry("Item Scale", 0.4), Map.entry("Hand X", 0.0), Map.entry("Hand Y", 0.2), Map.entry("Hand Z", 0.0), Map.entry("Pitch", 0.0), Map.entry("Yaw", 0.0), Map.entry("Roll", 0.0), Map.entry("Right X", 0.0), Map.entry("Right Y", 0.0), Map.entry("Right Z", 0.0), Map.entry("Left X", 0.0), Map.entry("Left Y", 0.0), Map.entry("Left Z", 0.0));
    private static final List<String> r = List.of("Custom Position", "Offsets only with aura");
    private static final List<String> O = List.of("Fast Place", "Place Delay", "Break Recovery", "Work with Crystal", "Work with Sword", "Work with Totem", "Work with Fist", "Switch Delay Min", "Switch Delay Max", "Place Delay Min", "Place Delay Max", "Break Delay Min", "Break Delay Max", "Swap Back", "Swap Back Delay Min", "Swap Back Delay Max", "Highlight", "Highlight Color Mode", "Highlight Color", "Highlight Opacity", "Highlight Thickness", "Highlight Fill", "Highlight Fill Opacity", "Highlight Glow");

    public static JsonObject normalize(JsonObject jsonObject) {
        JsonElement jsonElement;
        JsonObject jsonObject2;
        JsonObject jsonObject3;
        JsonObject jsonObject4 = jsonObject.deepCopy();
        JsonObject jsonObject5 = jsonObject4.has("modules") ? jsonObject4.getAsJsonObject("modules") : jsonObject4;
        G.forEach(arg_0 -> ((JsonObject)jsonObject5).remove(arg_0));
        for (String string : new String[]{"Auto Sell", "Order Dropper"}) {
            if (!jsonObject5.has(string) || !jsonObject5.get(string).isJsonObject()) continue;
            jsonObject3 = jsonObject5.getAsJsonObject(string);
            JsonObject object = GameplayConfigMigration.D(jsonObject3);
            int n = string.equals("Base Finder") ? 320 : 128;
            int scanCeiling = string.equals("Base Finder") ? 60 : 80;
            for (String string2 : new String[]{"Min Scan Y", "Max Scan Y"}) {
                double d;
                JsonElement jsonElement2 = object.get(string2);
                if (jsonElement2 == null || !jsonElement2.isJsonPrimitive() || !jsonElement2.getAsJsonPrimitive().isNumber() || !Double.isFinite(d = jsonElement2.getAsDouble()) || !(d > scanCeiling) || !(d <= (double)n)) continue;
                GameplayConfigMigration.F(jsonObject3, string2, jsonElement2);
                object.addProperty(string2, (Number)scanCeiling);
            }
        }
        if (jsonObject5.has("AltLook") && jsonObject5.get("AltLook").isJsonObject()) {
            JsonObject settings;
            jsonObject2 = jsonObject5.remove("AltLook").getAsJsonObject();
            int n = jsonObject5.has("Freelook") ? 1 : 0;
            JsonObject jsonObject6 = n != 0 ? jsonObject5.getAsJsonObject("Freelook") : jsonObject2.deepCopy();
            settings = GameplayConfigMigration.D(jsonObject6);
            jsonObject3 = GameplayConfigMigration.D(jsonObject2);
            if (n != 0) {
                if (jsonObject2.has("enabled")) {
                    GameplayConfigMigration.F(jsonObject6, "AltLook Enabled", jsonObject2.get("enabled"));
                }
                if (jsonObject2.has("keybind")) {
                    GameplayConfigMigration.F(jsonObject6, "AltLook Keybind", jsonObject2.get("keybind"));
                }
                if (jsonObject3.has("Distance")) {
                    GameplayConfigMigration.F(jsonObject6, "AltLook Distance", jsonObject3.get("Distance"));
                }
            }
            for (String string3 : new String[]{"Sensitivity", "Smoothing"}) {
                if (jsonObject3.has(string3)) {
                    GameplayConfigMigration.F(jsonObject6, string3, jsonObject3.get(string3));
                }
                settings.remove(string3);
            }
            jsonObject5.add("Freelook", (JsonElement)jsonObject6);
        }
        GameplayConfigMigration.T(jsonObject5, "Criticals", "Mode", "Packet", "Jump");
        GameplayConfigMigration.T(jsonObject5, "Reach", "Mode", "Spoof", "Normal");
        GameplayConfigMigration.T(jsonObject5, "Reach", "Mode", "Backtrack", "Normal");
        if (jsonObject5.has("Reach") && jsonObject5.get("Reach").isJsonObject()) {
            jsonObject2 = jsonObject5.getAsJsonObject("Reach");
            JsonObject jsonObject7 = GameplayConfigMigration.D(jsonObject2);
            for (String string : new String[]{"LagComp", "PacketSpoof", "Backtrack"}) {
                if (!jsonObject7.has(string)) continue;
                GameplayConfigMigration.F(jsonObject2, string, jsonObject7.remove(string));
            }
        }
        if (jsonObject5.has("AntiTrap") && jsonObject5.get("AntiTrap").isJsonObject()) {
            jsonObject2 = jsonObject5.getAsJsonObject("AntiTrap");
            JsonObject jsonObject8 = GameplayConfigMigration.D(jsonObject2);
            for (String string : l) {
                if (!jsonObject8.has(string)) continue;
                GameplayConfigMigration.F(jsonObject2, string, jsonObject8.remove(string));
            }
        }
        GameplayConfigMigration.D2(jsonObject5);
        if (jsonObject5.has("Animations") && jsonObject5.get("Animations").isJsonObject()) {
            String string;
            String string4;
            jsonObject2 = jsonObject5.getAsJsonObject("Animations");
            JsonObject jsonObject9 = GameplayConfigMigration.D(jsonObject2);
            if (jsonObject9.has("Swing") && jsonObject9.get("Swing").isJsonPrimitive() && jsonObject9.getAsJsonPrimitive("Swing").isString() && !(string4 = jsonObject9.get("Swing").getAsString()).equals(string = AnimationConfigMigration.mode(string4))) {
                GameplayConfigMigration.F(jsonObject2, "Mode", jsonObject9.get("Swing"));
            }
            AnimationConfigMigration.migrate(jsonObject9);
        }
        GameplayConfigMigration.Z(jsonObject5);
        if (jsonObject5.has("Aim Assist") && jsonObject5.get("Aim Assist").isJsonObject()) {
            jsonObject5.add("Aim Assist", (JsonElement)GameplayConfigMigration.aimAssistProfile(jsonObject5.getAsJsonObject("Aim Assist")));
        }
        if ((jsonElement = jsonObject5.get("Player Model")) instanceof JsonObject) {
            jsonObject2 = (JsonObject)jsonElement;
            jsonObject5.add("Player Model", (JsonElement)GameplayConfigMigration.playerModelProfile(jsonObject2));
        }
        if ((jsonElement = jsonObject5.get("Jesus")) instanceof JsonObject) {
            jsonObject2 = (JsonObject)jsonElement;
            jsonObject5.add("Jesus", (JsonElement)GameplayConfigMigration.jesusProfile(jsonObject2));
        }
        GameplayConfigMigration.r(jsonObject5);
        GameplayConfigMigration.Y(jsonObject5);
        GameplayConfigMigration.y(jsonObject5);
        GameplayConfigMigration.l(jsonObject5);
        WorldLyricsConfigMigration.apply(jsonObject5);
        FinderConfigMigration.apply(jsonObject5);
        StorageEspMigration.apply(jsonObject5);
        return jsonObject4;
    }

    private static void D2(JsonObject modules) {
        JsonElement old = modules.get("KillAura");
        if (!(old instanceof JsonObject legacy)) return;
        JsonObject settings = legacy.get("settings") instanceof JsonObject obj ? obj : new JsonObject();
        GameplayConfigMigration.J(modules, legacy, settings);
        if (!modules.has("Aura")) {
            JsonObject aura = new JsonObject();
            JsonElement enabled = legacy.get("enabled");
            if (enabled instanceof JsonPrimitive primitive && primitive.isBoolean()) aura.add("enabled", primitive.deepCopy());
            JsonElement keybind = legacy.get("keybind");
            if (keybind instanceof JsonPrimitive primitive && primitive.isNumber()) aura.add("keybind", primitive.deepCopy());
            JsonObject migrated = new JsonObject();
            for (String key : i) if (settings.has(key)) migrated.add(key, settings.get(key).deepCopy());
            if (settings.has("Range")) migrated.add("Attack Range", settings.get("Range").deepCopy());
            aura.add("settings", migrated);
            modules.add("Aura", aura);
            BlacklistLog.info("Config", "Replaced KillAura with Aura; shared range, target and indicator values carried over", new Object[0]);
        }
        modules.remove("KillAura");
    }

    private static void J(JsonObject jsonObject, JsonObject jsonObject2, JsonObject jsonObject3) {
        JsonObject jsonObject4;
        JsonElement jsonElement;
        JsonPrimitive jsonPrimitive;
        if (jsonObject.has("TargetAura") || !jsonObject3.has("Indicator")) {
            return;
        }
        JsonElement jsonElement2 = jsonObject3.remove("Indicator");
        if (!(jsonElement2 instanceof JsonPrimitive) || !(jsonPrimitive = (JsonPrimitive)jsonElement2).isBoolean()) {
            BlacklistLog.warn("Config", "Invalid legacy target indicator ignored", new Object[0]);
            return;
        }
        JsonObject jsonObject5 = new JsonObject();
        jsonObject5.addProperty("enabled", Boolean.valueOf(jsonPrimitive.getAsBoolean() && (jsonElement = jsonObject2.get("enabled")) instanceof JsonPrimitive enabled && enabled.isBoolean() && enabled.getAsBoolean()));
        jsonObject4 = new JsonObject();
        jsonObject4.addProperty("Style", "Orbit");
        jsonObject4.addProperty("Source", "Aura");
        jsonObject5.add("settings", (JsonElement)jsonObject4);
        jsonObject.add("TargetAura", (JsonElement)jsonObject5);
        BlacklistLog.info("Config", "Migrated KillAura.Indicator to TargetAura (explicit TargetAura settings take priority)", new Object[0]);
    }

    private static void y(JsonObject modules) {
        if (!(modules.get("HUD") instanceof JsonObject hud) || !(hud.get("settings") instanceof JsonObject settings)) return;
        JsonElement list = settings.get("Staff List");
        JsonPrimitive staffList = list instanceof JsonPrimitive value && value.isBoolean() ? value : null;
        JsonElement heads = settings.get("Staff Heads");
        JsonPrimitive staffHeads = heads instanceof JsonPrimitive value && value.isBoolean() ? value : null;
        if (staffList == null && staffHeads == null) return;
        if (staffList != null) GameplayConfigMigration.F(hud, "Staff List", settings.remove("Staff List"));
        if (staffHeads != null) GameplayConfigMigration.F(hud, "Staff Heads", settings.remove("Staff Heads"));
        if (modules.has("Staff List")) return;
        JsonElement enabled = hud.get("enabled");
        boolean hudEnabled = !(enabled instanceof JsonPrimitive value && value.isBoolean() && !value.getAsBoolean());
        JsonObject module = new JsonObject();
        module.addProperty("enabled", hudEnabled && staffList != null && staffList.getAsBoolean());
        module.addProperty("keybind", -1);
        JsonObject newSettings = new JsonObject();
        if (staffHeads != null) newSettings.add("Player Heads", staffHeads.deepCopy());
        module.add("settings", newSettings);
        modules.add("Staff List", module);
    }

    private static void l(JsonObject modules) {
        if (!(modules.get("Pets") instanceof JsonObject pets) || !(pets.get("settings") instanceof JsonObject settings)) return;
        JsonElement realismElement = settings.get("Realism");
        boolean realism = realismElement instanceof JsonPrimitive value && value.isBoolean() && value.getAsBoolean();
        String selected = null;
        for (String key : List.of("Pet", "Realistic Pet")) {
            JsonElement entry = settings.get(key);
            if (!(entry instanceof JsonPrimitive value) || !value.isString() || !m.contains(value.getAsString())) continue;
            if (key.equals(realism ? "Realistic Pet" : "Pet")) selected = value.getAsString();
            GameplayConfigMigration.F(pets, key, settings.remove(key));
        }
        if (selected == null || modules.has("Crypto Pets")) return;
        JsonObject module = new JsonObject();
        module.addProperty("enabled", GameplayConfigMigration.W(pets));
        module.addProperty("keybind", -1);
        JsonObject newSettings = new JsonObject();
        for (String pet : m) newSettings.addProperty(pet, pet.equals(selected));
        newSettings.addProperty("Count", 1);
        JsonElement size = settings.get(realism ? "Realistic Size" : "Size");
        if (size instanceof JsonPrimitive value && value.isNumber() && Double.isFinite(value.getAsDouble())) {
            newSettings.addProperty("Size", Math.clamp(value.getAsDouble(), 0.5, 2.5));
        }
        module.add("settings", newSettings);
        modules.add("Crypto Pets", module);
        if (GameplayConfigMigration.W(pets)) {
            GameplayConfigMigration.F(pets, "Coin enabled", pets.get("enabled"));
            pets.addProperty("enabled", false);
        }
    }

    public static JsonObject aimAssistProfile(JsonObject jsonObject) {
        JsonObject jsonObject2 = jsonObject.deepCopy();
        JsonObject jsonObject3 = GameplayConfigMigration.D(jsonObject2);
        JsonElement jsonElement = jsonObject3.remove("Mode");
        if (jsonElement != null) {
            if (jsonElement.isJsonPrimitive() && jsonElement.toString().length() <= 128 && (!jsonElement.getAsJsonPrimitive().isNumber() || Double.isFinite(jsonElement.getAsDouble()))) {
                GameplayConfigMigration.F(jsonObject2, "Mode", jsonElement);
            } else {
                BlacklistLog.warn("Config", "Invalid retired Aim Assist.Mode ignored", new Object[0]);
            }
        }
        return jsonObject2;
    }

    public static JsonObject jesusProfile(JsonObject jsonObject) {
        JsonObject jsonObject2 = jsonObject.deepCopy();
        JsonElement jsonElement = GameplayConfigMigration.D(jsonObject2).remove("Mode");
        if (jsonElement != null && jsonElement.isJsonPrimitive() && jsonElement.toString().length() <= 128 && (!jsonElement.getAsJsonPrimitive().isNumber() || Double.isFinite(jsonElement.getAsDouble()))) {
            GameplayConfigMigration.F(jsonObject2, "Mode", jsonElement);
        } else if (jsonElement != null) {
            BlacklistLog.warn("Config", "Invalid retired Jesus.Mode ignored", new Object[0]);
        }
        return jsonObject2;
    }

    public static JsonObject playerModelProfile(JsonObject jsonObject) {
        JsonObject jsonObject2 = jsonObject.deepCopy();
        JsonObject jsonObject3 = GameplayConfigMigration.D(jsonObject2);
        for (String string : List.of("Model", "Through Walls")) {
            JsonElement jsonElement = jsonObject3.remove(string);
            if (jsonElement == null) continue;
            if (jsonElement.isJsonPrimitive() && jsonElement.toString().length() <= 128 && (!jsonElement.getAsJsonPrimitive().isNumber() || Double.isFinite(jsonElement.getAsDouble()))) {
                GameplayConfigMigration.F(jsonObject2, string, jsonElement);
                continue;
            }
            BlacklistLog.warn("Config", "Invalid retired Player Model.{} ignored", string);
        }
        return jsonObject2;
    }

    /*
     * Could not resolve type clashes
     * Unable to fully structure code
     */
    private static void Z(JsonObject var0) {
        JsonElement var2_1 = var0.get("Animations");
        if (!(var2_1 instanceof JsonObject)) {
            return;
        }
        JsonObject var1_2 = var2_1.getAsJsonObject();
        JsonObject settings = GameplayConfigMigration.z(var1_2);
        boolean var3_3 = GameplayConfigMigration.r.stream().anyMatch(settings::has) || GameplayConfigMigration.D.keySet().stream().anyMatch(settings::has);
        if (!var3_3 && !GameplayConfigMigration.W(var1_2)) {
            return;
        }
        HashMap<String, Double> var4_4 = new HashMap<String, Double>();
        GameplayConfigMigration.D.forEach((k, v) -> GameplayConfigMigration.b(var4_4, settings, k, v));
        JsonElement var8_5 = settings.get("Custom Position");
        JsonPrimitive var6_8;
        JsonPrimitive var9_10;
        boolean var5_9 = var8_5 instanceof JsonPrimitive && ((JsonPrimitive)var8_5).isBoolean() && ((JsonPrimitive)var8_5).getAsBoolean() && ((var8_5 = settings.get("Offsets only with aura")) instanceof JsonPrimitive == false || (var6_8 = (JsonPrimitive)var8_5).isBoolean() == false || var6_8.getAsBoolean() == false);
        for (String var7_7 : Stream.concat(GameplayConfigMigration.D.keySet().stream(), GameplayConfigMigration.r.stream()).sorted().toList()) {
            var8_5 = settings.remove(var7_7);
            if (var8_5 instanceof JsonPrimitive && (var9_10 = (JsonPrimitive)var8_5).toString().length() <= 128 && (!var9_10.isNumber() || Double.isFinite(var9_10.getAsDouble()))) {
                GameplayConfigMigration.F(var1_2, var7_7, (JsonElement)var9_10);
                continue;
            }
            if (var8_5 == null) continue;
            BlacklistLog.warn("Config", "Invalid retired Animations.{} ignored", new Object[]{var7_7});
        }
        if (var0.has("ViewModel")) {
            return;
        }
        JsonObject var19_21 = new JsonObject();
        for (String var10_12 : new String[]{"Main", "Off"}) {
            String var11_13 = var10_12.equals("Main") ? "Right" : "Left";
            var19_21.addProperty(var10_12 + " Scale", (Number)Math.clamp((Double)var4_4.get("Item Scale"), 0.1, 2.0));
            var19_21.addProperty(var10_12 + " X", (Number)Math.clamp((Double)var4_4.get("Hand X") + (var5_9 ? (Double)var4_4.get(var11_13 + " X") : 0.0), -2.5, 2.5));
            var19_21.addProperty(var10_12 + " Y", (Number)Math.clamp((Double)var4_4.get("Hand Y") + (var5_9 ? (Double)var4_4.get(var11_13 + " Y") : 0.0), -2.0, 2.0));
            var19_21.addProperty(var10_12 + " Z", (Number)Math.clamp((Double)var4_4.get("Hand Z") + (var5_9 ? (Double)var4_4.get(var11_13 + " Z") : 0.0), -2.0, 1.0));
            for (String var15_17 : new String[]{"Pitch", "Yaw", "Roll"}) {
                var19_21.addProperty(var10_12 + " " + var15_17, (Number)Math.clamp((Double)var4_4.get(var15_17), -180.0, 180.0));
            }
        }
        JsonObject var18_20 = new JsonObject();
        var18_20.addProperty("enabled", Boolean.valueOf(GameplayConfigMigration.W(var1_2)));
        var18_20.addProperty("keybind", -1);
        var18_20.add("settings", (JsonElement)var19_21);
        var0.add("ViewModel", (JsonElement)var18_20);
        BlacklistLog.info("Config", "Moved SwingAnimation hand size and position to ViewModel; old values archived", new Object[0]);
    }

    private static void r(JsonObject jsonObject) {
        JsonObject jsonObject2;
        Object object = jsonObject.get("Crystal Optimizer");
        if (!(object instanceof JsonObject) || !((object = (jsonObject2 = (JsonObject)object).get("settings")) instanceof JsonObject)) {
            return;
        }
        JsonObject jsonObject3 = (JsonObject)object;
        for (String string : O) {
            JsonElement jsonElement = jsonObject3.get(string);
            if (!(jsonElement instanceof JsonPrimitive)) continue;
            JsonPrimitive jsonPrimitive = (JsonPrimitive)jsonElement;
            GameplayConfigMigration.F(jsonObject2, string, (JsonElement)jsonPrimitive);
            jsonObject3.remove(string);
        }
    }

    private static void Y(JsonObject jsonObject) {
        JsonObject jsonObject2;
        JsonElement jsonElement = jsonObject.get("AutoLunge");
        JsonObject jsonObject3 = jsonElement instanceof JsonObject ? (jsonObject2 = (JsonObject)jsonElement) : null;
        JsonElement jsonElement2 = jsonObject.get("Spear Swap");
        jsonObject2 = jsonElement2 instanceof JsonObject ? (JsonObject)jsonElement2 : null;
        if (jsonObject3 == null && jsonObject2 == null) {
            return;
        }
        if (!jsonObject.has("Lunge Swap")) {
            JsonElement jsonElement4;
            JsonPrimitive jsonPrimitive;
            JsonElement jsonElement5;
            int n;
            JsonPrimitive jsonPrimitive2;
            int n2 = jsonObject3 == null ? -1 : GameplayConfigMigration.A(GameplayConfigMigration.z(jsonObject3).get("Lunge Bind"));
            int n3 = jsonObject2 == null ? -1 : GameplayConfigMigration.m(GameplayConfigMigration.z(jsonObject2));
            JsonObject jsonObject4 = GameplayConfigMigration.A(jsonObject3, n2, jsonObject2, n3);
            JsonObject jsonObject5 = new JsonObject();
            jsonObject5.addProperty("enabled", Boolean.valueOf(GameplayConfigMigration.W(jsonObject3) || GameplayConfigMigration.W(jsonObject2)));
            JsonElement jsonElement6 = jsonObject4.get("keybind");
            if (jsonElement6 instanceof JsonPrimitive && (jsonPrimitive2 = (JsonPrimitive)jsonElement6).isNumber()) {
                jsonObject5.add("keybind", (JsonElement)jsonPrimitive2.deepCopy());
            }
            JsonObject migratedSettings = new JsonObject();
            int n4 = n = jsonObject4 == jsonObject3 ? n2 : n3;
            if (n < 0) {
                int n5 = n = n2 >= 0 ? n2 : n3;
            }
            if (n >= 0) {
                migratedSettings.addProperty("Activation Key", (Number)n);
            }
            JsonElement jsonElement7 = jsonElement5 = jsonObject4 == jsonObject3 ? GameplayConfigMigration.z(jsonObject3).get("Swap Back") : GameplayConfigMigration.z(jsonObject2).get("Switch Back");
            if (jsonElement5 instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement5).isBoolean()) {
                migratedSettings.add("Swap Back", (JsonElement)jsonPrimitive.deepCopy());
            }
            if (jsonObject3 != null && (jsonElement4 = GameplayConfigMigration.z(jsonObject3).get("Bind Hold Loop")) instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement4).isBoolean()) {
                migratedSettings.add("Hold To Lunge", (JsonElement)jsonPrimitive.deepCopy());
            }
            jsonObject5.add("settings", migratedSettings);
            jsonObject.add("Lunge Swap", (JsonElement)jsonObject5);
            BlacklistLog.info("Config", "Replaced AutoLunge and Spear Swap with Lunge Swap; toggle, binds and swap back carried over", new Object[0]);
        }
        jsonObject.remove("AutoLunge");
        jsonObject.remove("Spear Swap");
    }

    private static JsonObject A(JsonObject jsonObject, int n, JsonObject jsonObject2, int n2) {
        if (GameplayConfigMigration.W(jsonObject) && n >= 0) {
            return jsonObject;
        }
        if (GameplayConfigMigration.W(jsonObject2) && n2 >= 0) {
            return jsonObject2;
        }
        if (GameplayConfigMigration.W(jsonObject)) {
            return jsonObject;
        }
        if (GameplayConfigMigration.W(jsonObject2)) {
            return jsonObject2;
        }
        if (n >= 0) {
            return jsonObject;
        }
        if (n2 >= 0) {
            return jsonObject2;
        }
        return jsonObject != null ? jsonObject : jsonObject2;
    }

    private static boolean W(JsonObject jsonObject) {
        JsonPrimitive jsonPrimitive;
        JsonElement jsonElement;
        return jsonObject != null && (jsonElement = jsonObject.get("enabled")) instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement).isBoolean() && jsonPrimitive.getAsBoolean();
    }

    private static JsonObject z(JsonObject jsonObject) {
        JsonObject jsonObject2;
        JsonElement jsonElement = jsonObject.get("settings");
        return jsonElement instanceof JsonObject ? (jsonObject2 = (JsonObject)jsonElement) : new JsonObject();
    }

    private static int A(JsonElement jsonElement) {
        JsonPrimitive jsonPrimitive;
        if (!(jsonElement instanceof JsonPrimitive) || !(jsonPrimitive = (JsonPrimitive)jsonElement).isNumber()) {
            return -1;
        }
        double d = jsonPrimitive.getAsDouble();
        return d == Math.rint(d) && InputBinding.bound((int)d) ? (int)d : -1;
    }

    private static int m(JsonObject jsonObject) {
        JsonPrimitive jsonPrimitive;
        boolean bl;
        JsonElement jsonElement = jsonObject.get("Lunge Input");
        boolean bl2 = bl = jsonElement instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement).isString() && jsonPrimitive.getAsString().equals("Mouse");
        if (!bl) {
            return GameplayConfigMigration.A(jsonObject.get("Lunge Key"));
        }
        jsonElement = jsonObject.get("Lunge Mouse");
        if (!(jsonElement instanceof JsonPrimitive) || !(jsonPrimitive = (JsonPrimitive)jsonElement).isString()) {
            return -1;
        }
        int n = List.of("Unbound", "Left", "Right", "Middle", "Mouse 4", "Mouse 5", "Mouse 6", "Mouse 7", "Mouse 8").indexOf(jsonPrimitive.getAsString());
        return n > 0 ? InputBinding.mouse(n - 1) : -1;
    }

    private static JsonObject D(JsonObject jsonObject) {
        if (!jsonObject.has("settings")) {
            jsonObject.add("settings", (JsonElement)new JsonObject());
        }
        return jsonObject.getAsJsonObject("settings");
    }

    private static void T(JsonObject jsonObject, String string, String string2, String string3, String string4) {
        if (!jsonObject.has(string) || !jsonObject.get(string).isJsonObject()) {
            return;
        }
        JsonObject jsonObject2 = jsonObject.getAsJsonObject(string);
        JsonObject jsonObject3 = GameplayConfigMigration.D(jsonObject2);
        if (jsonObject3.has(string2) && jsonObject3.get(string2).isJsonPrimitive() && jsonObject3.get(string2).getAsJsonPrimitive().isString() && jsonObject3.get(string2).getAsString().equals(string3)) {
            GameplayConfigMigration.F(jsonObject2, string2, jsonObject3.get(string2));
            jsonObject3.addProperty(string2, string4);
        }
    }

    private static void F(JsonObject jsonObject, String string, JsonElement jsonElement) {
        if (!jsonObject.has("legacySettings")) {
            jsonObject.add("legacySettings", (JsonElement)new JsonObject());
        }
        jsonObject.getAsJsonObject("legacySettings").add(string, jsonElement.deepCopy());
    }

    public static void validateArchive(JsonObject jsonObject) {
        if (!jsonObject.has("legacySettings")) {
            return;
        }
        JsonObject jsonObject2 = Profiles.object(jsonObject.get("legacySettings"));
        if (jsonObject2.size() > 500) {
            throw new IllegalArgumentException("Too many legacy settings");
        }
        Profiles.validateJson((JsonElement)jsonObject2, false);
        for (Map.Entry entry : jsonObject2.entrySet()) {
            JsonElement jsonElement = (JsonElement)entry.getValue();
            if (((String)entry.getKey()).equals("Text List") && jsonElement.isJsonPrimitive() && jsonElement.getAsJsonPrimitive().isString() && jsonElement.getAsString().length() <= 8192) continue;
            if (!jsonElement.isJsonPrimitive() || jsonElement.toString().length() > 128) {
                throw new IllegalArgumentException("Invalid legacy value");
            }
            if (!jsonElement.getAsJsonPrimitive().isNumber() || Double.isFinite(jsonElement.getAsDouble())) continue;
            throw new IllegalArgumentException("Invalid legacy number");
        }
    }

    public static void report(JsonObject jsonObject, JsonObject jsonObject2) {
        JsonObject jsonObject3 = jsonObject.deepCopy();
        JsonObject jsonObject4 = jsonObject3.has("modules") ? jsonObject3.getAsJsonObject("modules") : jsonObject3;
        ArrayList<String> arrayList = new ArrayList<String>();
        for (String string : G) {
            if (jsonObject4.remove(string) == null) continue;
            arrayList.add(string);
        }
        if (!arrayList.isEmpty()) {
            BlacklistLog.info("Config", "Ignored retired modules {}; original profile bytes retained until explicit save", arrayList);
        }
        if (!jsonObject3.equals((Object)jsonObject2)) {
            BlacklistLog.info("Config", "Migrated gameplay settings; retired values preserved in legacySettings. Unsupported combat variation/range claims retired; original values retained.", new Object[0]);
        }
    }

    private GameplayConfigMigration() {
    }

    private static /* synthetic */ void b(HashMap hashMap, JsonObject jsonObject, String string, Double d) {
        JsonPrimitive jsonPrimitive;
        JsonElement jsonElement = jsonObject.get(string);
        hashMap.put(string, jsonElement instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement).isNumber() && Double.isFinite(jsonPrimitive.getAsDouble()) ? Double.valueOf(jsonPrimitive.getAsDouble()) : d);
    }
}

