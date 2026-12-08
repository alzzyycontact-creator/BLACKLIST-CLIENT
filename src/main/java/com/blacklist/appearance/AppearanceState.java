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
import com.blacklist.appearance.CosmeticState;

public record AppearanceState(String skin, String cape, boolean slim, boolean hideCape, String name, JsonObject cosmetics) {
    public static final AppearanceState EMPTY = new AppearanceState("", "", false, false, "", new JsonObject());

    public JsonObject json() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("version", (Number)1);
        jsonObject.addProperty("skin", this.skin);
        jsonObject.addProperty("cape", this.cape);
        jsonObject.addProperty("slim", Boolean.valueOf(this.slim));
        jsonObject.addProperty("hideCape", Boolean.valueOf(this.hideCape));
        jsonObject.addProperty("name", this.name);
        jsonObject.add("cosmetics", (JsonElement)this.cosmetics.deepCopy());
        return jsonObject;
    }

    public static AppearanceState parse(JsonObject jsonObject) {
        if (jsonObject.get("version").getAsInt() != 1) {
            throw new IllegalArgumentException("Unsupported appearance version");
        }
        String string = jsonObject.get("name").getAsString();
        if (!string.isEmpty() && !string.matches("[A-Za-z0-9_]{1,16}")) {
            throw new IllegalArgumentException("Invalid cosmetic name");
        }
        String string2 = jsonObject.get("skin").getAsString();
        String string3 = jsonObject.get("cape").getAsString();
        if (string2.length() > 175000 || string3.length() > 175000) {
            throw new IllegalArgumentException("Image too large");
        }
        if (!jsonObject.getAsJsonPrimitive("slim").isBoolean()) {
            throw new IllegalArgumentException("Invalid skin model");
        }
        if (jsonObject.has("hideCape") && !jsonObject.getAsJsonPrimitive("hideCape").isBoolean()) {
            throw new IllegalArgumentException("Invalid cape mode");
        }
        JsonObject jsonObject2 = CosmeticState.validate(jsonObject.getAsJsonObject("cosmetics"));
        if (jsonObject2.toString().length() > 4096) {
            throw new IllegalArgumentException("Cosmetics too large");
        }
        return new AppearanceState(string2, string3, jsonObject.get("slim").getAsBoolean(), jsonObject.has("hideCape") && jsonObject.get("hideCape").getAsBoolean(), string, jsonObject2.deepCopy());
    }
}

