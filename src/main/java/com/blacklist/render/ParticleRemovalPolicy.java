/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import java.util.List;

public final class ParticleRemovalPolicy {
    public static final String ALL = "all";
    public static final String BLOCKS = "blocks";
    public static final List<Group> GROUPS = List.of(new Group("all", "All", "Hide every particle the game spawns. Item pickup animations stay"), new Group("explosions", "Explosions", "Hide explosions, wind charge gusts and the warden sonic boom"), new Group("totem", "Totem", "Hide totem of undying particles"), new Group("crits", "Crits", "Hide critical and enchanted hit particles"), new Group("sweep", "Sweep", "Hide sweep attacks and damage hearts"), new Group("potions", "Potions", "Hide potion swirls, splash effects and witch particles"), new Group("smoke", "Smoke", "Hide smoke, campfire smoke, clouds and mob death puffs"), new Group("fire", "Fire", "Hide flames and lava pops"), new Group("fireworks", "Fireworks", "Hide firework sparks and flashes. Their sounds still play"), new Group("portal", "Portal", "Hide nether portal, ender and respawn anchor particles"), new Group("blocks", "Blocks", "Hide block breaking, hitting, landing and sprinting dust"), new Group("water", "Water", "Hide bubbles, splashes, drips and fishing particles"), new Group("nature", "Nature", "Hide falling leaves, spores, ash and fireflies"), new Group("redstone", "Redstone Dust", "Hide redstone and colored dust"), new Group("mobs", "Mob Moods", "Hide hearts, villager reactions and note particles"));
    public static final List<String> KEYS = GROUPS.stream().map(Group::key).toList();

    private ParticleRemovalPolicy() {
    }

    public record Group(String key, String label, String description) {
    }
}

