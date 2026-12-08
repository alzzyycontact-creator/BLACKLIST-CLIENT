/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.smp;

import java.lang.MatchException;
import java.lang.Object;
import java.util.function.Predicate;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.PotionContentsComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.ItemTags;
import net.nobleclient.upstream.smp.Config;

public final class Kit {
    private static final Role[] SORTED = new Role[]{Role.SWORD, Role.AXE, Role.GAPPLE, Role.PEARL, Role.WEB, Role.LAVA, Role.WATER, Role.STRENGTH, Role.SPEED};
    private static final Role[] RESTOCK = new Role[]{Role.GAPPLE, Role.PEARL, Role.WEB};
    private static final Role[] REFILL = new Role[]{Role.SWORD, Role.GAPPLE, Role.PEARL, Role.WEB, Role.AXE, Role.LAVA, Role.WATER, Role.STRENGTH, Role.SPEED, Role.FIRE_RES};

    public static boolean is(ItemStack s, Role r) {
        if (s.isEmpty()) {
            return false;
        }
        return switch (r.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> s.isIn(ItemTags.SWORDS);
            case 1 -> s.isIn(ItemTags.AXES);
            case 2 -> {
                if (s.isOf(Items.GOLDEN_APPLE) || s.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                    yield true;
                }
                yield false;
            }
            case 3 -> s.isOf(Items.ENDER_PEARL);
            case 4 -> s.isOf(Items.COBWEB);
            case 5 -> s.isOf(Items.LAVA_BUCKET);
            case 6 -> s.isOf(Items.WATER_BUCKET);
            case 7 -> s.isOf(Items.BUCKET);
            case 8 -> Kit.hasEffect(s, (RegistryEntry<StatusEffect>)StatusEffects.STRENGTH);
            case 9 -> Kit.hasEffect(s, (RegistryEntry<StatusEffect>)StatusEffects.SPEED);
            case 10 -> Kit.hasEffect(s, (RegistryEntry<StatusEffect>)StatusEffects.FIRE_RESISTANCE);
            case 11 -> s.contains(DataComponentTypes.BLOCKS_ATTACKS);
            case 12 -> s.contains(DataComponentTypes.DEATH_PROTECTION);
        };
    }

    static Role roleOf(ItemStack s) {
        for (Role r : Role.values()) {
            if (!Kit.is(s, r)) continue;
            return r;
        }
        return null;
    }

    static boolean hasEffect(ItemStack s, RegistryEntry<StatusEffect> effect) {
        PotionContentsComponent contents = (PotionContentsComponent)s.get(DataComponentTypes.POTION_CONTENTS);
        if (contents == null) {
            return false;
        }
        for (StatusEffectInstance i : contents.getEffects()) {
            if (!i.equals(effect)) continue;
            return true;
        }
        return false;
    }

    static RegistryEntry<StatusEffect> effectOf(Role r) {
        return switch (r.ordinal()) {
            case 8 -> StatusEffects.STRENGTH;
            case 9 -> StatusEffects.SPEED;
            default -> StatusEffects.FIRE_RESISTANCE;
        };
    }

    static boolean splash(ItemStack s) {
        return s.isOf(Items.SPLASH_POTION) || s.isOf(Items.LINGERING_POTION);
    }

    static boolean blocking(LivingEntity e) {
        return e.isBlocking();
    }

    static boolean shieldUp(LivingEntity e) {
        return e.isUsingItem() && e.getActiveItem().contains(DataComponentTypes.BLOCKS_ATTACKS);
    }

    static int count(PlayerInventory inv, Role r) {
        int n = 0;
        for (int i = 0; i < inv.size(); ++i) {
            if (!Kit.is(inv.getStack(i), r)) continue;
            n += inv.getStack(i).getCount();
        }
        return n;
    }

    static int find(PlayerInventory inv, Role r, int from, int to) {
        for (int i = from; i < to; ++i) {
            if (!Kit.is(inv.getStack(i), r)) continue;
            return i;
        }
        return -1;
    }

    static int hotbar(PlayerInventory inv, Role r) {
        return Kit.find(inv, r, 0, 9);
    }

    static int menuSlot(int index) {
        return index < 9 ? 36 + index : index;
    }

    static int[] nextSwap(PlayerInventory inv, Config cfg, int[] home, Predicate<Role> needed, boolean totemTime) {
        int src;
        int dst;
        int s;
        if (!Kit.is(inv.getStack(40), Role.SHIELD) && !totemTime && (s = Kit.find(inv, Role.SHIELD, 0, 36)) >= 0) {
            return new int[]{Kit.menuSlot(s), 40};
        }
        int totem = Kit.find(inv, Role.TOTEM, 9, 36);
        if (totem >= 0 && Kit.hotbar(inv, Role.TOTEM) < 0 && (dst = Kit.spareSlot(inv, (Predicate<Role>)((Predicate)r -> false))) >= 0) {
            return new int[]{Kit.menuSlot(totem), dst};
        }
        for (Role r2 : RESTOCK) {
            int at = Kit.hotbar(inv, r2);
            if (at < 0 || inv.getStack(at).getCount() > (r2 == Role.WEB ? 4 : 2)) continue;
            for (src = 9; src < 36; ++src) {
                if (!Kit.is(inv.getStack(src), r2) || inv.getStack(src).getCount() <= inv.getStack(at).getCount() + 2) continue;
                return new int[]{Kit.menuSlot(src), at};
            }
        }
        if (cfg.hotbar == Config.Hotbar.SORT) {
            for (int slot = 0; slot < 9; ++slot) {
                Role want = SORTED[slot];
                if (want == Role.SPEED && needed.test((Object)Role.FIRE_RES) && Kit.hotbar(inv, Role.FIRE_RES) < 0) {
                    want = Role.FIRE_RES;
                }
                if (Kit.is(inv.getStack(slot), want) || Kit.is(inv.getStack(slot), Role.TOTEM)) continue;
                for (int src2 = 0; src2 < 36; ++src2) {
                    boolean alreadySorted;
                    boolean bl = alreadySorted = src2 < 9 && Kit.is(inv.getStack(src2), SORTED[src2]);
                    if (src2 == slot || alreadySorted || !Kit.is(inv.getStack(src2), want)) continue;
                    return new int[]{Kit.menuSlot(src2), slot};
                }
            }
            return null;
        }
        for (Role r2 : REFILL) {
            boolean potion;
            boolean bl = potion = r2 == Role.STRENGTH || r2 == Role.SPEED || r2 == Role.FIRE_RES;
            if (Kit.hotbar(inv, r2) >= 0 || potion && !needed.test((Object)r2) || (src = Kit.find(inv, r2, 9, 36)) < 0) continue;
            int dst2 = home[r2.ordinal()];
            if (dst2 < 0 || Kit.is(inv.getStack(dst2), Role.TOTEM)) {
                dst2 = Kit.spareSlot(inv, needed);
            }
            if (dst2 < 0) continue;
            return new int[]{Kit.menuSlot(src), dst2};
        }
        return null;
    }

    private static int spareSlot(PlayerInventory inv, Predicate<Role> needed) {
        int i;
        for (i = 0; i < 9; ++i) {
            if (!inv.getStack(i).isEmpty()) continue;
            return i;
        }
        for (i = 0; i < 9; ++i) {
            if (Kit.roleOf(inv.getStack(i)) != null) continue;
            return i;
        }
        for (i = 0; i < 9; ++i) {
            Role r = Kit.roleOf(inv.getStack(i));
            if (r != Role.STRENGTH && r != Role.SPEED && r != Role.FIRE_RES || needed.test((Object)r)) continue;
            return i;
        }
        return -1;
    }

    public static enum Role {
        SWORD,
        AXE,
        GAPPLE,
        PEARL,
        WEB,
        LAVA,
        WATER,
        BUCKET,
        STRENGTH,
        SPEED,
        FIRE_RES,
        SHIELD,
        TOTEM;

    }
}
