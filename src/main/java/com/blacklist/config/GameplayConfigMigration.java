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
    private static final List<String> G = List.of("NameProtect", "AntiAFK", "Aimbot", "LongJump", "Spider", "Velocity", "Grim anti-KB", "Derp", "Spin", "Particles", "NoHurtCam", "FastEat", "Render Animations");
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
        for (String string : new JsonObject[]{"Base Finder", "SusChunkFinder"}) {
            if (!jsonObject5.has(string) || !jsonObject5.get(string).isJsonObject()) continue;
            jsonObject3 = jsonObject5.getAsJsonObject(string);
            JsonObject object = GameplayConfigMigration.D(jsonObject3);
            int n = string.equals("Base Finder") ? 320 : 128;
            for (String string2 : new String[]{"Min Scan Y", "Max Scan Y"}) {
                double d;
                JsonElement jsonElement2 = object.get(string2);
                if (jsonElement2 == null || !jsonElement2.isJsonPrimitive() || !jsonElement2.getAsJsonPrimitive().isNumber() || !Double.isFinite(d = jsonElement2.getAsDouble()) || !(d > 60.0) || !(d <= (double)n)) continue;
                GameplayConfigMigration.F(jsonObject3, string2, jsonElement2);
                object.addProperty(string2, (Number)60);
            }
        }
        if (jsonObject5.has("AltLook") && jsonObject5.get("AltLook").isJsonObject()) {
            String string;
            jsonObject2 = jsonObject5.remove("AltLook").getAsJsonObject();
            int n = jsonObject5.has("Freelook") ? 1 : 0;
            JsonObject jsonObject6 = n != 0 ? jsonObject5.getAsJsonObject("Freelook") : jsonObject2.deepCopy();
            string = GameplayConfigMigration.D(jsonObject6);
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
                string.remove(string3);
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
        return jsonObject4;
    }

    private static void D2(JsonObject jsonObject) {
        JsonObject jsonObject2;
        JsonElement jsonElement = jsonObject.get("KillAura");
        if (!(jsonElement instanceof JsonObject)) {
            return;
        }
        JsonObject jsonObject3 = (JsonObject)jsonElement;
        JsonElement jsonElement2 = jsonObject3.get("settings");
        jsonElement = jsonElement2 instanceof JsonObject ? (jsonObject2 = (JsonObject)jsonElement2) : new JsonObject();
        GameplayConfigMigration.J(jsonObject, jsonObject3, (JsonObject)jsonElement);
        if (!jsonObject.has("Aura")) {
            jsonObject2 = new JsonObject();
            Object object = jsonObject3.get("enabled");
            if (object instanceof JsonPrimitive && (jsonElement2 = (JsonPrimitive)object).isBoolean()) {
                jsonObject2.add("enabled", (JsonElement)jsonElement2.deepCopy());
            }
            if ((object = jsonObject3.get("keybind")) instanceof JsonPrimitive && (jsonElement2 = (JsonPrimitive)object).isNumber()) {
                jsonObject2.add("keybind", (JsonElement)jsonElement2.deepCopy());
            }
            jsonElement2 = new JsonObject();
            for (String string : i) {
                if (!jsonElement.has(string)) continue;
                jsonElement2.add(string, jsonElement.get(string).deepCopy());
            }
            if (jsonElement.has("Range")) {
                jsonElement2.add("Attack Range", jsonElement.get("Range").deepCopy());
            }
            jsonObject2.add("settings", jsonElement2);
            jsonObject.add("Aura", (JsonElement)jsonObject2);
            BlacklistLog.info("Config", "Replaced KillAura with Aura; shared range, target and indicator values carried over", new Object[0]);
        }
        jsonObject.remove("KillAura");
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
        jsonObject5.addProperty("enabled", Boolean.valueOf(jsonPrimitive.getAsBoolean() && (jsonElement = jsonObject2.get("enabled")) instanceof JsonPrimitive && (jsonObject4 = (JsonPrimitive)jsonElement).isBoolean() && jsonObject4.getAsBoolean()));
        jsonObject4 = new JsonObject();
        jsonObject4.addProperty("Style", "Orbit");
        jsonObject4.addProperty("Source", "Aura");
        jsonObject5.add("settings", (JsonElement)jsonObject4);
        jsonObject.add("TargetAura", (JsonElement)jsonObject5);
        BlacklistLog.info("Config", "Migrated KillAura.Indicator to TargetAura (explicit TargetAura settings take priority)", new Object[0]);
    }

    private static void y(JsonObject jsonObject) {
        JsonPrimitive jsonPrimitive;
        JsonObject jsonObject2;
        JsonElement jsonElement = jsonObject.get("HUD");
        if (!(jsonElement instanceof JsonObject) || !((jsonElement = (jsonObject2 = (JsonObject)jsonElement).get("settings")) instanceof JsonObject)) {
            return;
        }
        JsonObject jsonObject3 = (JsonObject)jsonElement;
        JsonElement jsonElement2 = jsonObject3.get("Staff List");
        jsonElement = jsonElement2 instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement2).isBoolean() ? jsonPrimitive : null;
        JsonElement jsonElement3 = jsonObject3.get("Staff Heads");
        JsonElement jsonElement4 = jsonPrimitive = jsonElement3 instanceof JsonPrimitive && (jsonElement2 = (JsonPrimitive)jsonElement3).isBoolean() ? jsonElement2 : null;
        if (jsonElement == null && jsonPrimitive == null) {
            return;
        }
        if (jsonElement != null) {
            GameplayConfigMigration.F(jsonObject2, "Staff List", jsonObject3.remove("Staff List"));
        }
        if (jsonPrimitive != null) {
            GameplayConfigMigration.F(jsonObject2, "Staff Heads", jsonObject3.remove("Staff Heads"));
        }
        if (jsonObject.has("Staff List")) {
            return;
        }
        JsonElement jsonElement5 = jsonObject2.get("enabled");
        boolean bl = !(jsonElement5 instanceof JsonPrimitive && (jsonElement3 = (JsonPrimitive)jsonElement5).isBoolean() && !jsonElement3.getAsBoolean());
        jsonElement3 = new JsonObject();
        jsonElement3.addProperty("enabled", Boolean.valueOf(bl && jsonElement != null && jsonElement.getAsBoolean()));
        jsonElement3.addProperty("keybind", (Number)-1);
        jsonElement5 = new JsonObject();
        if (jsonPrimitive != null) {
            jsonElement5.add("Player Heads", (JsonElement)jsonPrimitive.deepCopy());
        }
        jsonElement3.add("settings", jsonElement5);
        jsonObject.add("Staff List", jsonElement3);
    }

    private static void l(JsonObject jsonObject) {
        Object object;
        Object object2;
        JsonObject string22d;
        Object object3;
        JsonObject jsonObject2;
        JsonElement jsonElement = jsonObject.get("Pets");
        if (!(jsonElement instanceof JsonObject) || !((jsonElement = (jsonObject2 = (JsonObject)jsonElement).get("settings")) instanceof JsonObject)) {
            return;
        }
        JsonObject jsonObject3 = (JsonObject)jsonElement;
        Object object4 = jsonObject3.get("Realism");
        boolean bl = object4 instanceof JsonPrimitive && (object3 = (JsonPrimitive)object4).isBoolean() && object3.getAsBoolean();
        object3 = null;
        for (String string22d : List.of("Pet", "Realistic Pet")) {
            object2 = jsonObject3.get(string22d);
            if (!(object2 instanceof JsonPrimitive) || !(object = (JsonPrimitive)object2).isString() || !m.contains(object.getAsString())) continue;
            if (string22d.equals(bl ? "Realistic Pet" : "Pet")) {
                object3 = object.getAsString();
            }
            GameplayConfigMigration.F(jsonObject2, string22d, jsonObject3.remove(string22d));
        }
        if (object3 == null || jsonObject.has("Crypto Pets")) {
            return;
        }
        object4 = new JsonObject();
        object4.addProperty("enabled", Boolean.valueOf(GameplayConfigMigration.W(jsonObject2)));
        object4.addProperty("keybind", (Number)-1);
        string22d = new JsonObject();
        object = m.iterator();
        while (object.hasNext()) {
            object2 = (String)object.next();
            string22d.addProperty((String)object2, Boolean.valueOf(((String)object2).equals(object3)));
        }
        string22d.addProperty("Count", (Number)1);
        object2 = jsonObject3.get(bl ? "Realistic Size" : "Size");
        if (object2 instanceof JsonPrimitive && (object = (JsonPrimitive)object2).isNumber() && Double.isFinite(object.getAsDouble())) {
            string22d.addProperty("Size", (Number)Math.clamp(object.getAsDouble(), 0.5, 2.5));
        }
        object4.add("settings", (JsonElement)string22d);
        jsonObject.add("Crypto Pets", (JsonElement)object4);
        if (GameplayConfigMigration.W(jsonObject2)) {
            GameplayConfigMigration.F(jsonObject2, "Coin enabled", jsonObject2.get("enabled"));
            jsonObject2.addProperty("enabled", Boolean.valueOf(false));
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
        JsonObject var1_2 = (JsonObject)var2_1;
        var2_1 = GameplayConfigMigration.z(var1_2);
        boolean var3_3 = GameplayConfigMigration.r.stream().anyMatch(((JsonObject)var2_1)::has) || GameplayConfigMigration.D.keySet().stream().anyMatch(((JsonObject)var2_1)::has);
        if (!var3_3 && !GameplayConfigMigration.W(var1_2)) {
            return;
        }
        HashMap<String, Double> var4_4 = new HashMap<String, Double>();
        GameplayConfigMigration.D.forEach((k, v) -> GameplayConfigMigration.b(var4_4, (JsonObject)var2_1, k, v));
        JsonElement var8_5 = var2_1.get("Custom Position");
        JsonPrimitive var6_8;
        JsonPrimitive var9_10;
        boolean var5_9 = var8_5 instanceof JsonPrimitive && ((JsonPrimitive)var8_5).isBoolean() && ((JsonPrimitive)var8_5).getAsBoolean() && ((var8_5 = var2_1.get("Offsets only with aura")) instanceof JsonPrimitive == false || (var6_8 = (JsonPrimitive)var8_5).isBoolean() == false || var6_8.getAsBoolean() == false);
        for (JsonObject var7_7 : Stream.concat(GameplayConfigMigration.D.keySet().stream(), GameplayConfigMigration.r.stream()).sorted().toList()) {
            var8_5 = var2_1.remove((String)var7_7);
            if (var8_5 instanceof JsonPrimitive && (var9_10 = (JsonPrimitive)var8_5).toString().length() <= 128 && (!var9_10.isNumber() || Double.isFinite(var9_10.getAsDouble()))) {
                GameplayConfigMigration.F(var1_2, (String)var7_7, (JsonElement)var9_10);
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
        var18_20.addProperty("keybind", (Number)-1);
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
        JsonElement jsonElement3 = jsonObject2 = jsonElement2 instanceof JsonObject ? (jsonElement = (JsonObject)jsonElement2) : null;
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
            jsonPrimitive2 = new JsonObject();
            int n4 = n = jsonObject4 == jsonObject3 ? n2 : n3;
            if (n < 0) {
                int n5 = n = n2 >= 0 ? n2 : n3;
            }
            if (n >= 0) {
                jsonPrimitive2.addProperty("Activation Key", (Number)n);
            }
            JsonElement jsonElement7 = jsonElement5 = jsonObject4 == jsonObject3 ? GameplayConfigMigration.z(jsonObject3).get("Swap Back") : GameplayConfigMigration.z(jsonObject2).get("Switch Back");
            if (jsonElement5 instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement5).isBoolean()) {
                jsonPrimitive2.add("Swap Back", (JsonElement)jsonPrimitive.deepCopy());
            }
            if (jsonObject3 != null && (jsonElement4 = GameplayConfigMigration.z(jsonObject3).get("Bind Hold Loop")) instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement4).isBoolean()) {
                jsonPrimitive2.add("Hold To Lunge", (JsonElement)jsonPrimitive.deepCopy());
            }
            jsonObject5.add("settings", (JsonElement)jsonPrimitive2);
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
        if (jsonObject2.size() > 200) {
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

