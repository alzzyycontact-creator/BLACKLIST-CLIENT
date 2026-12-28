package com.blacklist.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Map;

/** Fold the duplicate basefinding renderer into the original, richer StorageESP.
 * Explicit current settings always win. The complete old record remains archived. */
public final class StorageEspMigration {
    private StorageEspMigration() { }
    public static void apply(JsonObject modules) {
        if (!(modules.get("Storage ESP bf") instanceof JsonObject old)) return;
        boolean alreadyPresent = modules.get("StorageESP") instanceof JsonObject;
        JsonObject target = alreadyPresent ? modules.getAsJsonObject("StorageESP") : new JsonObject();
        JsonObject archive = target.get("legacySettings") instanceof JsonObject a ? a : new JsonObject();
        if (!archive.has("Storage ESP bf")) archive.add("Storage ESP bf", old.deepCopy());
        target.add("legacySettings", archive);
        if (!alreadyPresent) {
            for (String key : new String[]{"enabled", "keybind"}) if (old.has(key)) target.add(key, old.get(key).deepCopy());
        }
        JsonObject out = target.get("settings") instanceof JsonObject o ? o : new JsonObject();
        if (old.get("settings") instanceof JsonObject settings) {
            Map<String,String> names = Map.ofEntries(
                    Map.entry("Range", "Range"), Map.entry("Max boxes", "Max Blocks"),
                    Map.entry("Chests", "Chests"), Map.entry("Ender chests", "Ender Chests"),
                    Map.entry("Shulker boxes", "Shulkers"), Map.entry("Barrels", "Barrels"),
                    Map.entry("Hoppers", "Hoppers"), Map.entry("Furnaces", "Furnaces"),
                    Map.entry("Line width", "Line Width"));
            names.forEach((from,to) -> {
                JsonElement v = settings.get(from);
                if (v == null || !v.isJsonPrimitive() || out.has(to)) return;
                // Clamp only the exact duplicate's narrower destination bounds.
                if (to.equals("Range") || to.equals("Max Blocks")) {
                    try {
                        double n = v.getAsDouble();
                        if (Double.isFinite(n)) out.addProperty(to, Math.clamp(n, 16, to.equals("Range") ? 128 : 512));
                    } catch (RuntimeException ignored) { }
                } else out.add(to, v.deepCopy());
            });
            if (settings.has("Dispensers & droppers")) {
                for (String key : new String[]{"Dispensers", "Droppers"}) if (!out.has(key)) out.add(key, settings.get("Dispensers & droppers").deepCopy());
            }
            if (!out.has("Mode")) {
                boolean fill = true; int style = 0;
                try { if (settings.has("Fill")) fill = settings.get("Fill").getAsBoolean(); } catch (RuntimeException ignored) { }
                try { if (settings.has("Outline")) style = settings.get("Outline").getAsInt(); } catch (RuntimeException ignored) { }
                out.addProperty("Mode", fill ? "Filled" : style == 1 ? "Corners" : "Box");
            }
            if (!out.has("Fill Opacity") && settings.has("Fill opacity")) {
                try { double n = settings.get("Fill opacity").getAsDouble(); if (Double.isFinite(n)) out.addProperty("Fill Opacity", Math.clamp(n / 100, 0, .5)); } catch (RuntimeException ignored) { }
            }
        }
        target.add("settings", out);
        modules.add("StorageESP", target);
        modules.remove("Storage ESP bf");
    }
}
