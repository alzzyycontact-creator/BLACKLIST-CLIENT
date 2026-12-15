/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonPrimitive
 */
package com.blacklist.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.blacklist.config.UiStateEffects;
import com.blacklist.module.Category;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Theme;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public final class UiState {
    public static long hudRevision;
    public static String category;
    public static final ClickGuiView DEFAULT_VIEW;
    public static ClickGuiView clickGui;
    public static HudEditorView hudEditor;
    public static final Map<String, HudStyle> hudStyles;
    public static final Map<String, Position> positions;

    public static String restorePage(String page) {
        String restored = switch (page == null ? "" : page) {
            case "Modules", "Configs", "Settings" -> page;
            case "Appearance", "Account", "HUD Editor" -> "Settings";
            case "Local", "Cloud", "Import", "Marketplace", "Experimental" -> "Configs";
            default -> "Modules";
        };
        if (!restored.equals(page)) BlacklistLog.info("GUI", "Restored obsolete destination {} as {}", page, restored);
        return restored;
    }

    /** Preserve all ClickGUI categories, including ones absent from the module enum. */
    public static String restoreCategory(String name) {
        if ("ORIGINAL_TWO".equals(name)) return "BASE_FINDING";
        if ("WORLD".equals(name)) return "RENDER";
        // DonutSmp used to be its own page; saved configs that still name it
        // land on Bots, where those modules now live.
        if ("DONUT_RIGS".equals(name)) return "DONUTSMP";
        if ("ACTIVE".equals(name)) return "VISUALS";
        if (name != null && Set.of("DONUTSMP", "FAVORITES", "COMBAT", "MOVEMENT", "PLAYER", "RENDER", "VISUALS", "COSMETICS", "BOTS", "BASE_FINDING", "MISC").contains(name)) return name;
        return "RENDER";
    }

    public static JsonObject save() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("category", category);
        jsonObject.add("clickGui", (JsonElement)clickGui.save());
        jsonObject.addProperty("accent", (Number)Theme.accent);
        jsonObject.addProperty("secondary", (Number)Theme.secondary);
        jsonObject.addProperty("theme", com.blacklist.render.ThemeRuntime.saveName());
        UiStateEffects.save(jsonObject);
        JsonObject jsonObject2 = new JsonObject();
        positions.forEach((string, position) -> {
            JsonArray jsonArray = new JsonArray();
            jsonArray.add((Number)position.x());
            jsonArray.add((Number)position.y());
            jsonObject2.add(string, (JsonElement)jsonArray);
        });
        jsonObject.add("hud", (JsonElement)jsonObject2);
        JsonObject jsonObject3 = new JsonObject();
        hudStyles.forEach((string, hudStyle) -> {
            JsonObject jsonObject22d = new JsonObject();
            jsonObject22d.addProperty("scale", (Number)hudStyle.scale());
            jsonObject22d.addProperty("hidden", Boolean.valueOf(hudStyle.hidden()));
            if (hudStyle.dock() != null) {
                jsonObject22d.addProperty("dock", hudStyle.dock());
            }
            jsonObject3.add(string, (JsonElement)jsonObject22d);
        });
        jsonObject.add("hudStyles", (JsonElement)jsonObject3);
        jsonObject.add("hudScenes", HudScenes.save());
        JsonObject jsonObject4 = new JsonObject();
        jsonObject4.addProperty("x", (Number)hudEditor.panel().x());
        jsonObject4.addProperty("y", (Number)hudEditor.panel().y());
        jsonObject4.addProperty("collapsed", Boolean.valueOf(hudEditor.collapsed()));
        jsonObject4.addProperty("snapping", Boolean.valueOf(hudEditor.snapping()));
        jsonObject4.addProperty("grid", Boolean.valueOf(hudEditor.grid()));
        jsonObject.add("hudEditor", (JsonElement)jsonObject4);
        return jsonObject;
    }

    public static void load(JsonObject jsonObject) {
        ++hudRevision;
        HudScenes.clear();
        hudStyles.clear();
        positions.clear();
        hudEditor = new HudEditorView(new Position(1.0, 0.05), false, true, false);
        clickGui = DEFAULT_VIEW;
        Integer savedAccent = null;
        Integer savedSecondary = null;
        String savedTheme = null;
        block29: for (Map.Entry entry : jsonObject.entrySet()) {
            try {
                JsonElement jsonElement = (JsonElement)entry.getValue();
                switch ((String)entry.getKey()) {
                    case "category": {
                        category = restoreCategory(jsonElement.getAsString());
                        break;
                    }
                    case "clickGui": {
                        clickGui = ClickGuiView.load(jsonElement.getAsJsonObject());
                        break;
                    }
                    case "accent": {
                        savedAccent = jsonElement.getAsInt();
                        break;
                    }
                    case "secondary": {
                        savedSecondary = jsonElement.getAsInt();
                        break;
                    }
                    case "theme": {
                        // The three keys are independent in the file and the loop order is
                        // not guaranteed, so the theme is recorded here and applied once
                        // all three have been seen.
                        savedTheme = jsonElement.getAsString();
                        break;
                    }
                    case "bloom": 
                    case "bloomIntensity": 
                    case "bloomRadius": 
                    case "blur": {
                        UiStateEffects.load((String)entry.getKey(), jsonElement);
                        break;
                    }
                    case "hudEditor": {
                        JsonObject jsonObject2 = jsonElement.getAsJsonObject();
                        hudEditor = new HudEditorView(new Position(jsonObject2.has("x") ? jsonObject2.get("x").getAsDouble() : 1.0, jsonObject2.has("y") ? jsonObject2.get("y").getAsDouble() : 0.05), jsonObject2.has("collapsed") && jsonObject2.get("collapsed").getAsBoolean(), !jsonObject2.has("snapping") || jsonObject2.get("snapping").getAsBoolean(), jsonObject2.has("grid") && jsonObject2.get("grid").getAsBoolean());
                        break;
                    }
                    case "hudScenes": {
                        HudScenes.load(jsonElement.getAsJsonObject());
                        break;
                    }
                    case "hudStyles": {
                        JsonObject jsonObject3;
                        for (Map.Entry entry2 : jsonElement.getAsJsonObject().entrySet()) {
                            try {
                                JsonPrimitive jsonPrimitive;
                                jsonObject3 = ((JsonElement)entry2.getValue()).getAsJsonObject();
                                JsonElement jsonElement2 = jsonObject3.get("dock");
                                hudStyles.put((String)entry2.getKey(), new HudStyle(jsonObject3.has("scale") ? jsonObject3.get("scale").getAsDouble() : 1.0, jsonObject3.has("hidden") && jsonObject3.get("hidden").getAsBoolean(), jsonElement2 instanceof JsonPrimitive && (jsonPrimitive = (JsonPrimitive)jsonElement2).isString() ? jsonPrimitive.getAsString() : null));
                            }
                            catch (RuntimeException runtimeException) {
                                BlacklistLog.warn("Config", "Invalid HUD style {} ignored", entry2.getKey());
                            }
                        }
                        continue block29;
                    }
                    case "hud": {
                        com.google.gson.JsonArray jsonObject3;
                        for (Map.Entry entry2 : jsonElement.getAsJsonObject().entrySet()) {
                            try {
                                jsonObject3 = ((JsonElement)entry2.getValue()).getAsJsonArray();
                                positions.put((String)entry2.getKey(), new Position(jsonObject3.get(0).getAsDouble(), jsonObject3.get(1).getAsDouble()));
                            }
                            catch (RuntimeException runtimeException) {
                                BlacklistLog.warn("Config", "Invalid HUD position {} ignored: {}", entry2.getKey(), runtimeException.toString());
                            }
                        }
                        continue block29;
                    }
                    default: {
                        BlacklistLog.warn("Config", "Unknown UI setting {} ignored", entry.getKey());
                    }
                }
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.warn("Config", "Invalid UI setting {} ignored: {}", entry.getKey(), runtimeException.toString());
            }
        }
        // Applied once, after every key has been read, so a manual accent survives
        // whichever order the file happened to list the entries in.
        com.blacklist.render.ThemeRuntime.load(savedTheme, savedAccent, savedSecondary);
    }

    static {
        category = "RENDER";
        clickGui = DEFAULT_VIEW = new ClickGuiView("Modules", "", "", 0, 0);
        hudEditor = new HudEditorView(new Position(1.0, 0.05), false, true, false);
        hudStyles = new LinkedHashMap<String, HudStyle>();
        positions = new LinkedHashMap<String, Position>();
    }

    public record ClickGuiView(String page, String module, String query, int moduleScroll, int settingScroll) {
        public ClickGuiView {
            if (!Set.of("Modules", "Configs", "Settings").contains(page)) {
                throw new IllegalArgumentException("Unknown ClickGUI page");
            }
            if (module == null || query == null || module.length() > 128 || query.length() > 256) {
                throw new IllegalArgumentException("Invalid ClickGUI selection/search");
            }
            if (module.equals("Trails") || module.equals("BreadCrumbs")) {
                module = "Player Trail";
            }
            moduleScroll = Math.clamp((long)moduleScroll, 0, 100000);
            settingScroll = Math.clamp((long)settingScroll, 0, 100000);
        }

        public JsonObject save() {
            JsonObject jsonObject = new JsonObject();
            jsonObject.addProperty("page", this.page);
            jsonObject.addProperty("module", this.module);
            jsonObject.addProperty("query", this.query);
            jsonObject.addProperty("moduleScroll", (Number)this.moduleScroll);
            jsonObject.addProperty("settingScroll", (Number)this.settingScroll);
            return jsonObject;
        }

        public static ClickGuiView load(JsonObject jsonObject) {
            return new ClickGuiView(UiState.restorePage(jsonObject.has("page") ? jsonObject.get("page").getAsString() : "Modules"), jsonObject.has("module") ? jsonObject.get("module").getAsString() : "", jsonObject.has("query") ? jsonObject.get("query").getAsString() : "", jsonObject.has("moduleScroll") ? jsonObject.get("moduleScroll").getAsInt() : 0, jsonObject.has("settingScroll") ? jsonObject.get("settingScroll").getAsInt() : 0);
        }
    }

    public record HudEditorView(Position panel, boolean collapsed, boolean snapping, boolean grid) {
    }

    public record Position(double x, double y) {
        public Position {
            if (!Double.isFinite(x) || !Double.isFinite(y)) {
                throw new IllegalArgumentException("Nonfinite HUD position");
            }
            x = Math.clamp(x, 0.0, 1.0);
            y = Math.clamp(y, 0.0, 1.0);
        }
    }

    public record HudStyle(double scale, boolean hidden, String dock) {
        public static final double MIN_SCALE = 0.2;
        public static final double MAX_SCALE = 4.0;
        public static final double CLOUD_MIN_SCALE = 0.5;
        public static final double CLOUD_MAX_SCALE = 2.5;

        public HudStyle {
            if (!Double.isFinite(scale)) {
                throw new IllegalArgumentException("Nonfinite HUD scale");
            }
            scale = Math.clamp(scale, 0.2, 4.0);
            if (dock != null && (dock.isBlank() || dock.length() > 64)) {
                dock = null;
            }
        }

        public HudStyle(double d, boolean bl) {
            this(d, bl, null);
        }
    }
}

