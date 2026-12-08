/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.Double;
import java.lang.Math;
import java.lang.Object;
import java.lang.String;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.ConsumableComponent;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.item.consume.ConsumeEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;

public final class Items {
    private static final Map<String, Double> SWORD = Map.of((Object)"wooden", (Object)4.0, (Object)"golden", (Object)4.0, (Object)"stone", (Object)5.0, (Object)"copper", (Object)5.0, (Object)"iron", (Object)6.0, (Object)"diamond", (Object)7.0, (Object)"netherite", (Object)8.0);
    private static final Map<String, Double> AXE = Map.of((Object)"wooden", (Object)7.0, (Object)"golden", (Object)7.0, (Object)"stone", (Object)9.0, (Object)"copper", (Object)9.0, (Object)"iron", (Object)9.0, (Object)"diamond", (Object)9.0, (Object)"netherite", (Object)10.0);
    private static final Map<String, Double> AXE_SPEED = Map.of((Object)"wooden", (Object)0.8, (Object)"golden", (Object)1.0, (Object)"stone", (Object)0.8, (Object)"copper", (Object)0.8, (Object)"iron", (Object)0.9, (Object)"diamond", (Object)1.0, (Object)"netherite", (Object)1.0);
    private static final Map<String, int[]> ARMOR = Map.of((Object)"leather", (Object)new int[]{1, 3, 2, 1, 0}, (Object)"golden", (Object)new int[]{2, 5, 3, 1, 0}, (Object)"chainmail", (Object)new int[]{2, 5, 4, 1, 0}, (Object)"copper", (Object)new int[]{2, 4, 3, 1, 0}, (Object)"iron", (Object)new int[]{2, 6, 5, 2, 0}, (Object)"diamond", (Object)new int[]{3, 8, 6, 3, 2}, (Object)"netherite", (Object)new int[]{3, 8, 6, 3, 3});
    public static final String[] ARMOR_PIECES = new String[]{"helmet", "chestplate", "leggings", "boots"};
    public static final int FIRST_ARMOR_SLOT = 5;
    private static final Set<String> FOOD = Set.of((Object[])new String[]{"cooked_beef", "cooked_porkchop", "cooked_mutton", "cooked_chicken", "cooked_salmon", "cooked_cod", "cooked_rabbit", "bread", "baked_potato", "carrot", "apple", "golden_carrot", "pumpkin_pie", "mushroom_stew", "rabbit_stew", "beetroot_soup", "beef", "porkchop", "mutton", "chicken", "potato", "melon_slice", "sweet_berries", "cookie"});

    private Items() {
    }

    public static String name(ItemStack item) {
        if (item == null || item.isEmpty()) {
            return "";
        }
        return Registries.ITEM.getId((Object)item.getItem()).getPath();
    }

    public static int enchantLevel(ItemStack item, RegistryKey<Enchantment> wanted) {
        if (item == null || item.isEmpty()) {
            return 0;
        }
        for (Object2IntMap.Entry e : item.getEnchantments().getEnchantmentEntries()) {
            if (!((RegistryEntry)e.getKey()).matchesKey(wanted)) continue;
            return e.getIntValue();
        }
        return 0;
    }

    public static WeaponStats weaponStats(ItemStack item) {
        double speed;
        double damage;
        String kind;
        String name = Items.name(item);
        if (name.isEmpty()) {
            return new WeaponStats(1.0, 4.0, "fist");
        }
        int i = name.indexOf(95);
        String mat = i < 0 ? name : name.substring(0, i);
        String string = kind = i < 0 ? "" : name.substring(i + 1);
        if (kind.equals((Object)"sword") && SWORD.containsKey((Object)mat)) {
            damage = (Double)SWORD.get((Object)mat);
            speed = 1.6;
        } else if (kind.equals((Object)"axe") && AXE.containsKey((Object)mat)) {
            damage = (Double)AXE.get((Object)mat);
            speed = (Double)AXE_SPEED.get((Object)mat);
        } else if (name.equals((Object)"trident")) {
            damage = 9.0;
            speed = 1.1;
            kind = "trident";
        } else if (name.equals((Object)"mace")) {
            damage = 6.0;
            speed = 0.6;
            kind = "mace";
        } else {
            return new WeaponStats(1.0, 4.0, "other");
        }
        int sharp = Items.enchantLevel(item, (RegistryKey<Enchantment>)Enchantments.SHARPNESS);
        if (sharp > 0) {
            damage += 0.5 * (double)sharp + 0.5;
        }
        return new WeaponStats(damage, speed, kind);
    }

    public static double weaponScore(ItemStack item) {
        WeaponStats s = Items.weaponStats(item);
        if (s.kind().equals((Object)"fist") || s.kind().equals((Object)"other")) {
            return 0.0;
        }
        return s.damage() * Math.min((double)s.speed(), (double)2.0) + (double)(s.kind().equals((Object)"sword") ? 1 : 0);
    }

    public static ArmorInfo armorInfo(ItemStack item) {
        String name = Items.name(item);
        if (name.isEmpty()) {
            return null;
        }
        if (name.equals((Object)"turtle_helmet")) {
            return new ArmorInfo("helmet", 2, 0, 2.0);
        }
        int i = name.indexOf(95);
        if (i < 0) {
            return null;
        }
        String mat = name.substring(0, i);
        String piece = name.substring(i + 1);
        int idx = Arrays.asList((Object[])ARMOR_PIECES).indexOf((Object)piece);
        if (idx < 0 || !ARMOR.containsKey((Object)mat)) {
            return null;
        }
        int points = ((int[])ARMOR.get((Object)mat))[idx];
        int toughness = ((int[])ARMOR.get((Object)mat))[4];
        int prot = Items.enchantLevel(item, (RegistryKey<Enchantment>)Enchantments.PROTECTION);
        return new ArmorInfo(piece, points, toughness, (double)points + (double)toughness * 0.5 + (double)prot * 0.75);
    }

    public static boolean isGapple(ItemStack item) {
        String n = Items.name(item);
        return n.equals((Object)"golden_apple") || n.equals((Object)"enchanted_golden_apple");
    }

    public static boolean isHeal(ItemStack item) {
        ConsumableComponent c;
        ConsumableComponent consumable = c = item == null || item.isEmpty() ? null : (ConsumableComponent)item.get(DataComponentTypes.CONSUMABLE);
        if (c == null) {
            return false;
        }
        for (ConsumeEffect e : c.consumeEffects()) {
            if (!(e instanceof ApplyEffectsConsumeEffect)) continue;
            ApplyEffectsConsumeEffect apply = (ApplyEffectsConsumeEffect)e;
            for (StatusEffectInstance m : apply.effects()) {
                if (!m.getEffectType().equals((Object)StatusEffects.REGENERATION) && !m.getEffectType().equals((Object)StatusEffects.INSTANT_HEALTH)) continue;
                return true;
            }
        }
        return false;
    }

    public static boolean isFastHeal(ItemStack item) {
        return Items.isHeal(item) && ((ConsumableComponent)item.get(DataComponentTypes.CONSUMABLE)).consumeSeconds() <= 0.25f;
    }

    public static boolean isSlowHeal(ItemStack item) {
        return Items.isHeal(item) && !Items.isFastHeal(item);
    }

    public static boolean isBow(ItemStack item) {
        return Items.name(item).equals((Object)"bow");
    }

    public static boolean isCrossbow(ItemStack item) {
        return Items.name(item).equals((Object)"crossbow");
    }

    public static boolean isChargedCrossbow(ItemStack item) {
        return Items.isCrossbow(item) && CrossbowItem.isCharged((ItemStack)item);
    }

    public static boolean isPickaxe(ItemStack item) {
        return Items.name(item).endsWith("_pickaxe");
    }

    public static boolean isArrow(ItemStack item) {
        return Items.name(item).endsWith("arrow");
    }

    public static boolean isLavaBucket(ItemStack item) {
        return Items.name(item).equals((Object)"lava_bucket");
    }

    public static boolean isWaterBucket(ItemStack item) {
        return Items.name(item).equals((Object)"water_bucket");
    }

    public static boolean isEmptyBucket(ItemStack item) {
        return Items.name(item).equals((Object)"bucket");
    }

    public static boolean isBuildBlock(ItemStack item) {
        String n = Items.name(item);
        return n.endsWith("_planks") || n.equals((Object)"cobblestone") || n.equals((Object)"stone") || n.equals((Object)"dirt") || n.endsWith("_log") || n.equals((Object)"cobbled_deepslate") || n.equals((Object)"sandstone") || n.equals((Object)"netherrack") || n.equals((Object)"end_stone");
    }

    public static boolean isCobweb(ItemStack item) {
        return Items.name(item).equals((Object)"cobweb");
    }

    public static boolean isShield(ItemStack item) {
        return Items.name(item).equals((Object)"shield");
    }

    public static boolean isAxe(ItemStack item) {
        return Items.name(item).endsWith("_axe");
    }

    public static boolean isFood(ItemStack item) {
        return FOOD.contains((Object)Items.name(item));
    }

    public record WeaponStats(double damage, double speed, String kind) {
    }

    public record ArmorInfo(String piece, int points, int toughness, double score) {
    }
}
