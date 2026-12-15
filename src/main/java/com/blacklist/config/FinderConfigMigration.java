package com.blacklist.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

/** Narrow migrations for settings actually named in the owner's error report.
 * Does not weaken shared profile validation or guess at arbitrary old color objects.
 */
public final class FinderConfigMigration {
    private FinderConfigMigration() { }
    public static void apply(JsonObject modules) {
        clamp(modules, "Cave Analyzer", "Max Y", -64, 320);
        clamp(modules, "New Chunks", "Fill Opacity", 0, 255);
        if (!(modules.get("Cave Analyzer") instanceof JsonObject module)
                || !(module.get("settings") instanceof JsonObject settings)) return;
        JsonElement old = settings.get("Color");
        if (!(old instanceof JsonPrimitive primitive) || !primitive.isString()) return;
        String text = primitive.getAsString();
        // A six/eight digit hex string has an unambiguous packed RGB/ARGB meaning.
        // A floating hue or object does not: keep the strict fallback rather than
        // turning it into black or silently interpreting a different color space.
        if (!text.matches("#[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")) return;
        long packed = Long.parseLong(text.substring(1), 16);
        if (text.length() == 7) packed |= 0xff000000L;
        if (!archive(module, "Color", old)) return;
        settings.addProperty("Color", (int)packed);
    }
    private static void clamp(JsonObject modules, String moduleName, String key, double min, double max) {
        if (!(modules.get(moduleName) instanceof JsonObject module)
                || !(module.get("settings") instanceof JsonObject settings)) return;
        JsonElement old = settings.get(key);
        if (!(old instanceof JsonPrimitive primitive) || !primitive.isNumber()) return;
        double value = primitive.getAsDouble();
        if (!Double.isFinite(value) || value >= min && value <= max) return;
        if (archive(module, key, old)) settings.addProperty(key, Math.clamp(value, min, max));
    }
    private static boolean archive(JsonObject module, String key, JsonElement value) {
        JsonElement existing = module.get("legacySettings");
        if (existing != null && !existing.isJsonObject()) return false;
        JsonObject archive = existing == null ? new JsonObject() : existing.getAsJsonObject();
        archive.add(key, value.deepCopy());
        module.add("legacySettings", archive);
        return true;
    }
}
