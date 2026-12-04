/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ParticleGrouping
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.ParticleGrouping;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class t
implements ParticleGrouping {
    public static final ParticleGrouping w = new t();
    private static final Map<String, List<String>> U = t.f();
    private static final Map<String, String> W = t.t(U);

    public String group(String string) {
        if (string == null) {
            return null;
        }
        int n2 = string.indexOf(58);
        if (n2 >= 0) {
            if (!string.substring(0, n2).equals("minecraft")) {
                return null;
            }
            string = string.substring(n2 + 1);
        }
        return W.get(string);
    }

    public static List<String> u(String string) {
        return U.getOrDefault(string, List.of());
    }

    private static Map<String, List<String>> f() {
        return Map.ofEntries(Map.entry("explosions", List.of("explosion", "explosion_emitter", "gust", "small_gust", "gust_emitter_large", "gust_emitter_small", "sonic_boom")), Map.entry("totem", List.of("totem_of_undying")), Map.entry("crits", List.of("crit", "enchanted_hit")), Map.entry("sweep", List.of("sweep_attack", "damage_indicator")), Map.entry("potions", List.of("effect", "entity_effect", "instant_effect", "witch")), Map.entry("smoke", List.of("smoke", "large_smoke", "white_smoke", "campfire_cosy_smoke", "campfire_signal_smoke", "poof", "cloud")), Map.entry("fire", List.of("flame", "small_flame", "soul_fire_flame", "copper_fire_flame", "lava")), Map.entry("fireworks", List.of("firework", "flash")), Map.entry("portal", List.of("portal", "reverse_portal")), Map.entry("blocks", List.of("block", "falling_dust", "dust_pillar", "block_crumble")), Map.entry("water", List.of("bubble", "bubble_pop", "bubble_column_up", "current_down", "splash", "fishing", "underwater", "dripping_water", "falling_water", "dripping_dripstone_water", "falling_dripstone_water")), Map.entry("nature", List.of("cherry_leaves", "pale_oak_leaves", "tinted_leaves", "falling_spore_blossom", "spore_blossom_air", "crimson_spore", "warped_spore", "ash", "white_ash", "mycelium", "firefly")), Map.entry("redstone", List.of("dust", "dust_color_transition")), Map.entry("mobs", List.of("heart", "angry_villager", "happy_villager", "note")));
    }

    private static Map<String, String> t(Map<String, List<String>> map) {
        HashMap<String, String> hashMap = new HashMap<String, String>();
        for (Map.Entry<String, List<String>> entry : map.entrySet()) {
            for (String string : entry.getValue()) {
                if (hashMap.put(string, entry.getKey()) == null) continue;
                throw new IllegalStateException("Particle in two groups: " + string);
            }
        }
        return Map.copyOf(hashMap);
    }
}

