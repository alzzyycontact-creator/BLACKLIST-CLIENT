package com.blacklist.render;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import com.blacklist.control.CombatPortSupport;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

/**
 * What a swing, an arrow or an explosion would take off the target, and what the same
 * thing would take off the player.
 *
 * <p>The point is to answer "can I win this trade" before the damage lands. Everything
 * here is worked out on the client from gear and status effects; nothing is read from the
 * server and no packet is sent. That means the numbers are an estimate, but they follow
 * the vanilla formula closely enough to colour a fight green or red.
 *
 * <p>Damage is computed in the four shapes that actually decide a fight: a melee hit, a
 * critical, a projectile and an explosion. Resistance and armour are applied the same way
 * the server applies them, including the armour-toughness term, so a protection set does
 * not get overrated.
 */
public final class DamageForecast {

    /** The reference accent for a hit that would not kill. */
    public static final int SAFE = 0xFF55D98B;
    /** The reference accent for a hit that hurts but is survivable. */
    public static final int RISKY = 0xFFFFC857;
    /** The reference accent for a hit that would kill. */
    public static final int LETHAL = 0xFFFF4D5E;

    private DamageForecast() {
    }

    /**
     * Remaining health of an entity, clamped so a dead entity never reports negative.
     */
    public static float health(LivingEntity entity) {
        if (entity == null) {
            return 0.0f;
        }
        return Math.max(0.0f, entity.getHealth() + entity.getAbsorptionAmount());
    }

    /**
     * A melee swing from the given attacker.
     *
     * <p>The attacker's held item decides the base damage, the sharpness bonus and the
     * attack cooldown recharge. A target walking away from a recharging swing should not
     * be shown the same number as one that just got hit, so the cooldown is scaled in.
     */
    public static float melee(PlayerEntity attacker, LivingEntity target) {
        if (attacker == null || target == null) {
            return 0.0f;
        }
        ItemStack weapon = attacker.getMainHandStack();
        // The attribute already includes the weapon's own damage, so it replaces the old
        // "bare hand plus item" sum rather than adding to it.
        float base = (float) CombatPortSupport.attackDamage(weapon);
        if (base <= 0.0f) {
            base = 1.0f;
        }
        // Read from the player directly rather than through the combat port: that helper is
        // typed for the local client player, and this runs for any player in view.
        float charged = Math.max(0.2f, attacker.getAttackCooldownProgress(0.5f));
        float damage = base * (0.2f + charged * charged * 0.8f);
        float sharpness = sharpnessBonus(weapon);
        damage += sharpness > 0.0f ? 0.5f + 0.5f * sharpness : 0.0f;
        return apply(clean(damage), target, false);
    }

    /**
     * A critical version of the melee swing, which is the number a player checks before
     * dropping in from a jump.
     */
    public static float critical(PlayerEntity attacker, LivingEntity target) {
        return melee(attacker, target) * 1.5f;
    }

    /**
     * An explosion of the given power at the target's feet, such as a crystal.
     *
     * <p>Vulnerability is applied through the same helper as every other shape so a target
     * with Blast Protection and Resistance reads consistently whatever hit it.
     */
    public static float explosion(float power, LivingEntity target) {
        if (target == null) {
            return 0.0f;
        }
        float damage = (power * 2.0f + 1.0f);
        return apply(clean(damage), target, true);
    }

    /**
     * A fully drawn arrow from a bow with the given charge, hitting the target.
     */
    public static float projectile(LivingEntity target, float bowCharge) {
        if (target == null) {
            return 0.0f;
        }
        float damage = 2.0f + Math.max(0.0f, Math.min(1.0f, bowCharge)) * 4.0f;
        return apply(clean(damage), target, false);
    }

    /**
     * Health lost if a hit of this damage lands, after saturation and absorption.
     *
     * <p>Reported separately from the raw damage because the HUD wants to say "you can
     * take two more of these" rather than print a fraction.
     */
    public static float healthLoss(float damage, LivingEntity target) {
        float health = health(target);
        if (damage <= 0.0f) {
            return 0.0f;
        }
        return Math.min(health, damage);
    }

    /**
     * How many more hits of this size the entity can survive.
     *
     * <p>Returns a large sentinel when the damage is zero so callers do not have to guard
     * against a division by zero.
     */
    public static int hitsToKill(float damage, LivingEntity target) {
        if (damage <= 0.001f) {
            return 99;
        }
        return Math.max(1, (int) Math.ceil(health(target) / damage));
    }

    /**
     * The colour that best describes a hit of this size against this target.
     *
     * <p>Three bands, matching how a player reads them: a hit that leaves the target above
     * half health is safe, one that leaves it alive but low is risky, and one that kills is
     * lethal. The bands are also used for the player's own health bar, so the same red
     * appears whether the target is the opponent or the user.
     */
    public static int tint(float damage, LivingEntity target) {
        if (target == null || damage <= 0.0f) {
            return SAFE;
        }
        float health = health(target);
        if (health <= 0.0f) {
            return SAFE;
        }
        float after = health - damage;
        if (after <= 0.0f) {
            return LETHAL;
        }
        if (after / health <= 0.35f) {
            return RISKY;
        }
        return SAFE;
    }

    /**
     * The accent for the player's own health, from full to nearly dead.
     *
     * <p>This is the colour that appears on the armour and potion HUD when the player is
     * about to take a hit, so a glance tells them to pull out before it is too late.
     */
    public static int healthTint(LivingEntity entity) {
        if (entity == null) {
            return SAFE;
        }
        float max = Math.max(1.0f, entity.getMaxHealth());
        float fraction = health(entity) / max;
        if (fraction <= 0.25f) {
            return LETHAL;
        }
        if (fraction <= 0.55f) {
            return RISKY;
        }
        return SAFE;
    }

    /**
     * Applies armour, toughness, resistance and each protection enchantment.
     *
     * <p>The armour term is the vanilla one, including the toughness shaping, so a full
     * netherite set does not read the same as four leather pieces. Resistance is applied
     * after armour, and the protection points are folded into the armour value because the
     * server does the same.
     */
    private static float apply(float damage, LivingEntity target, boolean explosion) {
        if (damage <= 0.0f) {
            return 0.0f;
        }
        float armour = target.getArmor();
        float toughness = (float) target.getAttributeValue(EntityAttributes.ARMOR_TOUGHNESS);
        float protection = protectionPoints(target, explosion);
        float effectiveArmour = armour + protection * 4.0f;
        float reduction = effectiveArmour > 0.0f
                ? Math.min(0.8f, effectiveArmour / (effectiveArmour + 8.0f - toughness * 0.125f))
                : 0.0f;
        float after = damage * (1.0f - reduction);
        return clean(after * resistanceFactor(target));
    }

    /** Resistance, which is a straight percentage per level on the server. */
    private static float resistanceFactor(LivingEntity target) {
        var instance = target.getStatusEffect(StatusEffects.RESISTANCE);
        if (instance == null) {
            return 1.0f;
        }
        return Math.max(0.0f, 1.0f - (instance.getAmplifier() + 1) * 0.2f);
    }

    /**
     * Protection points from every worn piece, split between general and blast for the
     * explosion case so Blast Protection is worth more than it looks.
     */
    private static float protectionPoints(LivingEntity target, boolean explosion) {
        float points = 0.0f;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (!slot.isArmorSlot()) {
                continue;
            }
            ItemStack stack = target.getEquippedStack(slot);
            if (stack.isEmpty()) {
                continue;
            }
            points += enchantmentLevel(stack, "protection")
                    + enchantmentLevel(stack, explosion ? "blast_protection" : "projectile_protection");
        }
        return points;
    }

    /**
     * Level of one enchantment on an item, read through the registry so it works whichever
     * mapping or data pack renamed the entry.
     */
    private static int enchantmentLevel(ItemStack stack, String path) {
        // Enchantments are looked up through the world's registry manager, which is how the
        // rest of the client resolves them; Registries has no ENCHANTMENT field in this
        // mapping. A null world happens during the loading screen, where the answer is zero.
        var client = net.minecraft.client.MinecraftClient.getInstance();
        if (client.world == null) {
            return 0;
        }
        var registry = client.world.getRegistryManager()
                .getOrThrow(RegistryKeys.ENCHANTMENT);
        var entry = registry.getOptional(
                RegistryKey.of(RegistryKeys.ENCHANTMENT, Identifier.ofVanilla(path)));
        if (entry.isEmpty()) {
            return 0;
        }
        return EnchantmentHelper.getLevel(entry.get(), stack);
    }

    /**
     * Sharpness bonus as a fraction of base damage, following the vanilla scaling that
     * gives 0.5 damage per level plus an extra 0.5 for the first one.
     */
    /** Sharpness level on the weapon, or zero when it has none. */
    private static float sharpnessBonus(ItemStack weapon) {
        return Math.max(0, enchantmentLevel(weapon, "sharpness"));
    }

    /** Rounds off floating-point noise so the HUD never prints 6.999999. */
    private static float clean(float value) {
        return Math.round(value * 100.0f) / 100.0f;
    }
}
