/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.RemovalPolicy
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.RemovalPolicy;
import java.util.function.Predicate;

public final class w4
implements RemovalPolicy {
    public static final RemovalPolicy B = new w4();

    public boolean removesStatusFog(Predicate<String> predicate) {
        return predicate.test("nausea") || predicate.test("blindness") || predicate.test("darkness");
    }

    public boolean removesNauseaWarp(Predicate<String> predicate) {
        return this.removesStatusFog(predicate);
    }

    public boolean blocksSound(String string, Predicate<String> predicate) {
        String string2;
        if (string == null) {
            return false;
        }
        int n2 = string.indexOf(58);
        if (n2 < 0) {
            string2 = string;
        } else {
            if (!string.substring(0, n2).equals("minecraft")) {
                return false;
            }
            string2 = string.substring(n2 + 1);
        }
        return switch (string2) {
            case "block.beacon.activate", "block.beacon.ambient", "block.beacon.power_select", "block.beacon.deactivate" -> predicate.test("beacon");
            case "weather.rain", "weather.rain.above", "entity.lightning_bolt.thunder" -> predicate.test("weatherSound");
            case "entity.parrot.imitate.phantom", "entity.phantom.ambient", "entity.phantom.bite", "entity.phantom.flap", "entity.phantom.death", "entity.phantom.hurt", "entity.phantom.swoop" -> predicate.test("phantoms");
            case "ambient.underwater.enter", "ambient.underwater.exit", "ambient.underwater.loop", "ambient.underwater.loop.additions", "ambient.underwater.loop.additions.rare", "ambient.underwater.loop.additions.ultra_rare" -> predicate.test("waterSound");
            case "block.lava.ambient", "block.lava.pop" -> predicate.test("lavaSound");
            default -> false;
        };
    }
}

