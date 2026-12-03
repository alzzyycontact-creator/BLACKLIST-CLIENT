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
import java.util.Set;

public final class UiStateEffects {
    private static final JsonObject K = new JsonObject();

    private UiStateEffects() {
    }

    public static void save(JsonObject jsonObject) {
        K.entrySet().forEach(entry -> jsonObject.add((String)entry.getKey(), ((JsonElement)entry.getValue()).deepCopy()));
    }

    public static void load(String string, JsonElement jsonElement) {
        switch (string) {
            case "bloom": 
            case "blur": {
                if (Set.of("Off", "Low", "Medium", "High", "Ultra").contains(jsonElement.getAsString())) break;
                throw new IllegalArgumentException("Invalid quality");
            }
            case "bloomIntensity": 
            case "bloomRadius": {
                float f = jsonElement.getAsFloat();
                if (!Float.isFinite(f)) {
                    throw new IllegalArgumentException("Nonfinite post setting");
                }
                float f2 = string.equals("bloomRadius") ? 0.5f : 0.0f;
                float f3 = string.equals("bloomRadius") ? 3.0f : 2.0f;
                jsonElement = new JsonPrimitive((Number)Float.valueOf(Math.clamp(f, f2, f3)));
                break;
            }
            default: {
                throw new IllegalArgumentException("Unknown post-processing setting");
            }
        }
        K.add(string, jsonElement.deepCopy());
    }

    static {
        K.addProperty("bloom", "Medium");
        K.addProperty("blur", "Medium");
        K.addProperty("bloomIntensity", (Number)Float.valueOf(0.55f));
        K.addProperty("bloomRadius", (Number)1);
    }
}

