/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.config;

import com.google.gson.JsonObject;

public final class AnimationConfigMigration {
    private AnimationConfigMigration() {
    }

    public static String mode(String string) {
        return switch (string) {
            case "Normal", "Default", "None" -> "Mode 1";
            case "Swipe" -> "Mode 2";
            case "Smooth", "Old" -> "Module 6";
            case "Smooth 2" -> "Mode 3";
            case "Twist" -> "Mode 4";
            case "Spin" -> "Mode 5";
            default -> string;
        };
    }

    public static void migrate(JsonObject jsonObject) {
        if (jsonObject.has("Swing") && jsonObject.get("Swing").isJsonPrimitive() && jsonObject.getAsJsonPrimitive("Swing").isString()) {
            jsonObject.addProperty("Swing", AnimationConfigMigration.mode(jsonObject.get("Swing").getAsString()));
        }
        if (jsonObject.has("Swing Speed")) {
            if (!jsonObject.has("Duration")) {
                try {
                    double d = jsonObject.get("Swing Speed").getAsDouble();
                    if (Double.isFinite(d)) {
                        jsonObject.addProperty("Duration", (Number)Math.clamp(d / 6.0, 0.25, 3.0));
                    }
                }
                catch (RuntimeException runtimeException) {
                    // empty catch block
                }
            }
            jsonObject.remove("Swing Speed");
        }
    }
}

