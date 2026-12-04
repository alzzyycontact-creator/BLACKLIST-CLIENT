/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.CrystalOptimizerFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.decoration.EndCrystalEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.enchantment.Enchantments
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.entity.attribute.EntityAttributes
 *  net.minecraft.registry.entry.RegistryEntry
 *  net.minecraft.registry.RegistryKeys
 */
package com.blacklist.module.modules.combat;

import com.blacklist.loader.CrystalRemoval;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.RegistryKeys;

public final class CrystalOptimizer
extends Module {
    private static CrystalOptimizer g;
    private static final boolean J;
    private static Supplier<CrystalRemoval> n;
    private String p = "Ready";
    private boolean Y;

    public CrystalOptimizer() {
        super("Crystal Optimizer", "Removes crystals on your end as soon as you break them so you can place the next one faster", Category.COMBAT, -1);
        g = this;
    }

    public static boolean breaks(double d, int n) {
        return d > 0.0 || n > 0;
    }

    public static boolean canBreak(PlayerEntity playerEntity) {
        ItemStack itemStack = playerEntity.getWeaponStack();
        int n = playerEntity.getEntityWorld().getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOptional(Enchantments.SHARPNESS).map(reference -> EnchantmentHelper.getLevel((RegistryEntry)reference, (ItemStack)itemStack)).orElse(0);
        return CrystalOptimizer.breaks(playerEntity.getAttributeValue(EntityAttributes.ATTACK_DAMAGE), n);
    }

    public static void attacked(PlayerEntity playerEntity, Entity entity) {
        CrystalOptimizer crystalOptimizer = g;
        if (crystalOptimizer == null || !crystalOptimizer.isRuntimeActive() || !(entity instanceof EndCrystalEntity)) {
            return;
        }
        EndCrystalEntity endCrystalEntity = (EndCrystalEntity)entity;
        MinecraftClient minecraftClient = CrystalOptimizer.getMc();
        if (playerEntity != minecraftClient.player || minecraftClient.world == null || minecraftClient.interactionManager == null || minecraftClient.interactionManager.isFlyingLocked() || endCrystalEntity.getEntityWorld() != minecraftClient.world || endCrystalEntity.isRemoved() || endCrystalEntity.isInvulnerable()) {
            return;
        }
        CrystalRemoval crystalRemoval = CrystalOptimizer.o();
        if (crystalRemoval == null) {
            return;
        }
        if (!crystalRemoval.removeHit(playerEntity, endCrystalEntity, minecraftClient.world)) {
            crystalOptimizer.p = "Your hit deals no damage";
            return;
        }
        crystalOptimizer.p = "Ready";
        if (!crystalOptimizer.Y) {
            BlacklistLog.debug("CrystalOptimizer", "First crystal {} removed locally after the attack packet", endCrystalEntity.getId());
            crystalOptimizer.Y = true;
        }
    }

    private static CrystalRemoval o() {
        if (J) {
            return n == null ? null : n.get();
        }
        return com.blacklist.loader.features.combat.sr.A;
    }

    public static void useStreamedRemoval(Supplier<CrystalRemoval> supplier) {
        if (!J) {
            throw new IllegalStateException("The streamed Crystal Optimizer host requires its bootstrap marker");
        }
        n = Objects.requireNonNull(supplier);
    }

    @Override
    public String getStatus() {
        return this.isEnabled() ? this.p : "";
    }

    @Override
    public void onEnable() {
        this.p = "Ready";
        this.Y = false;
        BlacklistLog.info("CrystalOptimizer", "Enabled; crystals you break are removed client-side after the native attack", new Object[0]);
    }

    static {
        J = CrystalOptimizer.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

