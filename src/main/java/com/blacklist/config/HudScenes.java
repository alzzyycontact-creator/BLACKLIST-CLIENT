package com.blacklist.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;

/** Three profile-local snapshots of placement, scale, visibility and docking. */
public final class HudScenes {
    public static final int COUNT = 3;
    private static final Map<Integer, Scene> scenes = new LinkedHashMap<>();
    private HudScenes() {}
    private record Scene(Map<String, UiState.Position> positions, Map<String, UiState.HudStyle> styles) {
        private Scene { positions = Map.copyOf(positions); styles = Map.copyOf(styles); }
    }
    public static boolean exists(int slot) { return scenes.containsKey(slot); }
    public static void capture(int slot) {
        check(slot);
        scenes.put(slot, new Scene(UiState.positions, UiState.hudStyles));
    }
    public static boolean apply(int slot) {
        check(slot);
        Scene scene = scenes.get(slot);
        if (scene == null) return false;
        UiState.positions.clear(); UiState.positions.putAll(scene.positions());
        UiState.hudStyles.clear(); UiState.hudStyles.putAll(scene.styles());
        return true;
    }
    private static void check(int slot) {
        if (slot < 1 || slot > COUNT) throw new IllegalArgumentException("Invalid scene slot");
    }
    public static JsonObject save() {
        JsonObject all = new JsonObject();
        scenes.forEach((slot, scene) -> {
            JsonObject result = new JsonObject(), positions = new JsonObject(), styles = new JsonObject();
            scene.positions().forEach((id, pos) -> {
                JsonArray a = new JsonArray(); a.add(pos.x()); a.add(pos.y()); positions.add(id, a);
            });
            scene.styles().forEach((id, style) -> {
                JsonObject s = new JsonObject(); s.addProperty("scale", style.scale()); s.addProperty("hidden", style.hidden());
                if (style.dock() != null) s.addProperty("dock", style.dock()); styles.add(id, s);
            });
            result.add("hud", positions); result.add("hudStyles", styles); all.add(slot.toString(), result);
        });
        return all;
    }
    public static void clear() { scenes.clear(); }
    public static void load(JsonObject all) {
        clear();
        for (int slot = 1; slot <= COUNT; slot++) {
            if (!all.has(Integer.toString(slot))) continue;
            try {
                JsonObject scene = all.getAsJsonObject(Integer.toString(slot));
                JsonObject p = scene.getAsJsonObject("hud"), s = scene.getAsJsonObject("hudStyles");
                if (p == null || s == null || p.size() > 100 || s.size() > 100) continue;
                Map<String, UiState.Position> positions = new LinkedHashMap<>();
                Map<String, UiState.HudStyle> styles = new LinkedHashMap<>();
                p.entrySet().forEach(entry -> {
                    if (entry.getKey().length() > 64) throw new IllegalArgumentException("HUD id too long");
                    JsonArray a = entry.getValue().getAsJsonArray();
                    if (a.size() != 2) throw new IllegalArgumentException("Invalid HUD position");
                    positions.put(entry.getKey(), new UiState.Position(a.get(0).getAsDouble(), a.get(1).getAsDouble()));
                });
                s.entrySet().forEach(entry -> {
                    if (entry.getKey().length() > 64) throw new IllegalArgumentException("HUD id too long");
                    JsonObject a = entry.getValue().getAsJsonObject();
                    styles.put(entry.getKey(), new UiState.HudStyle(a.get("scale").getAsDouble(), a.get("hidden").getAsBoolean(), a.has("dock") ? a.get("dock").getAsString() : null));
                });
                scenes.put(slot, new Scene(positions, styles));
            } catch (RuntimeException invalid) {
                com.blacklist.render.BlacklistLog.warn("HUD editor", "Invalid HUD scene {} ignored", slot);
            }
        }
    }
}
