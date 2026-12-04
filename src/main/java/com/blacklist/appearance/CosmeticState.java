/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package com.blacklist.appearance;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

public final class CosmeticState {
    public static JsonObject validate(JsonObject jsonObject) {
        if (jsonObject == null || jsonObject.toString().length() > 4096) {
            throw new IllegalArgumentException("Cosmetics too large");
        }
        JsonObject jsonObject2 = new JsonObject();
        if (jsonObject.has("china_hat")) {
            JsonObject jsonObject3 = jsonObject.getAsJsonObject("china_hat");
            if (jsonObject3.get("version").getAsInt() != 1) {
                throw new IllegalArgumentException("Hat version");
            }
            JsonObject jsonObject4 = new JsonObject();
            jsonObject4.addProperty("version", (Number)1);
            for (String string : new String[]{"enabled", "outline"}) {
                if (!jsonObject3.get(string).isJsonPrimitive() || !jsonObject3.getAsJsonPrimitive(string).isBoolean()) {
                    throw new IllegalArgumentException("Hat flag");
                }
                jsonObject4.add(string, jsonObject3.get(string));
            }
            for (String string : new String[]{"top", "rim"}) {
                double d = CosmeticState.M(jsonObject3, string, -2.147483648E9, 2.147483647E9);
                if (d != Math.rint(d)) {
                    throw new IllegalArgumentException("Hat color");
                }
                jsonObject4.addProperty(string, (Number)((int)d));
            }
            jsonObject4.addProperty("radius", (Number)CosmeticState.M(jsonObject3, "radius", 0.25, 1.0));
            jsonObject4.addProperty("height", (Number)CosmeticState.M(jsonObject3, "height", 0.1, 0.7));
            jsonObject4.addProperty("offset", (Number)CosmeticState.M(jsonObject3, "offset", 0.0, 0.5));
            jsonObject4.addProperty("opacity", (Number)CosmeticState.M(jsonObject3, "opacity", 0.1, 1.0));
            jsonObject2.add("china_hat", (JsonElement)jsonObject4);
        }
        return jsonObject2;
    }

    private static double M(JsonObject jsonObject, String string, double d, double d2) {
        if (!jsonObject.get(string).isJsonPrimitive() || !jsonObject.getAsJsonPrimitive(string).isNumber()) {
            throw new IllegalArgumentException("Hat number");
        }
        double d3 = jsonObject.get(string).getAsDouble();
        if (!Double.isFinite(d3) || d3 < d || d3 > d2) {
            throw new IllegalArgumentException("Hat range");
        }
        return d3;
    }
}

