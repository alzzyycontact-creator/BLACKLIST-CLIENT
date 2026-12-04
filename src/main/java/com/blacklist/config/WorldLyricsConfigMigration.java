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
import java.util.Set;

public final class WorldLyricsConfigMigration {
    private static final Set<String> x = Set.of("Text List", "Count", "Minimum Radius", "Maximum Radius", "Minimum Height", "Maximum Height", "Minimum Spacing", "Base Scale", "Scale Variation", "Follow Speed", "Field Orientation", "Text Orientation", "Placement Bias", "Animation", "Float Speed", "Float Amount", "Rotation Amount", "Spawn Duration", "Fade Duration", "Lifetime", "Distance Fade", "Fade Start Distance", "Maximum Distance", "Depth Mode", "Opacity", "Color Mode", "Primary Color", "Secondary Color", "Shadow", "Glow Strength");

    public static void apply(JsonObject jsonObject) {
        JsonObject jsonObject2;
        Object object = jsonObject.get("WorldLyrics");
        if (!(object instanceof JsonObject) || !((object = (jsonObject2 = (JsonObject)object).get("settings")) instanceof JsonObject)) {
            return;
        }
        JsonObject jsonObject3 = (JsonObject)object;
        WorldLyricsConfigMigration.A(jsonObject3, "Count", "Density");
        WorldLyricsConfigMigration.A(jsonObject3, "Base Scale", "Size");
        WorldLyricsConfigMigration.A(jsonObject3, "Primary Color", "Color");
        if (!jsonObject3.has("Style") && jsonObject3.has("Animation") && jsonObject3.get("Animation").isJsonPrimitive()) {
            object = jsonObject3.get("Animation").getAsString();
            jsonObject3.addProperty("Style", ((String)object).equals("DREAMY") ? "Dreamy" : (((String)object).equals("FLOATING") ? "Floating" : "Calm"));
        }
        for (String string : x) {
            JsonObject jsonObject4;
            if (!jsonObject3.has(string)) continue;
            JsonElement jsonElement = jsonObject2.get("legacySettings");
            JsonObject jsonObject5 = jsonElement instanceof JsonObject ? (jsonObject4 = (JsonObject)jsonElement) : new JsonObject();
            jsonObject5.add(string, jsonObject3.remove(string));
            jsonObject2.add("legacySettings", (JsonElement)jsonObject5);
        }
    }

    private static void A(JsonObject jsonObject, String string, String string2) {
        if (!jsonObject.has(string2) && jsonObject.has(string)) {
            jsonObject.add(string2, jsonObject.get(string).deepCopy());
        }
    }

    private WorldLyricsConfigMigration() {
    }
}

