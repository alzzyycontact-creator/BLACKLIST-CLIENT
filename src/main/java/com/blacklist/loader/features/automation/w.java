/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.block.BlockState;
import net.minecraft.registry.entry.RegistryEntry;

public final class w {
    public static z u(ItemStack itemStack, BlockState blockState, boolean bl) {
        double d2 = itemStack.getMiningSpeedMultiplier(blockState);
        if (d2 > 1.0) {
            for (RegistryEntry<Enchantment> registryEntry : itemStack.getEnchantments().getEnchantments()) {
                if (!registryEntry.matchesKey(Enchantments.field_9131)) continue;
                int n2 = itemStack.getEnchantments().getLevel(registryEntry);
                d2 += (double)n2 * (double)n2 + 1.0;
            }
        }
        boolean bl2 = !bl || !itemStack.isDamageable() || itemStack.getMaxDamage() - itemStack.getDamage() > 1;
        return new z(d2, !blockState.isToolRequired() || itemStack.isSuitableFor(blockState), bl2);
    }

    public static int Q(List<z> list, int n2) {
        int n3 = n2;
        for (int i2 = 0; i2 < list.size(); ++i2) {
            z z2 = list.get(i2);
            z z3 = list.get(n3);
            if (!z2.C() || z3.C() && (!z2.A() || z3.A()) && (z2.A() != z3.A() || !(z2.p() > z3.p()))) continue;
            n3 = i2;
        }
        return n3;
    }

    private w() {
    }

    public static final class z {
        private final double i;
        private final boolean r;
        private final boolean S;

        public z(double d2, boolean bl, boolean bl2) {
            this.i = d2;
            this.r = bl;
            this.S = bl2;
        }




        public double p() {
            return this.i;
        }

        public boolean A() {
            return this.r;
        }

        public boolean C() {
            return this.S;
        }
    }

    public static final class s {
        private int Z = -1;
        private int I = -1;
        private boolean F;

        public void q() {
            this.I = -1;
            this.Z = -1;
            this.F = true;
        }

        public int c(int n2, int n3) {
            if (this.I >= 0 && n2 != this.I) {
                this.q();
            }
            if (this.F || n2 == n3) {
                return n2;
            }
            if (this.Z < 0) {
                this.Z = n2;
            }
            this.I = n3;
            return n3;
        }

        public int M(int n2, boolean bl) {
            int n3 = bl && n2 == this.I && this.Z >= 0 ? this.Z : n2;
            this.I = -1;
            this.Z = -1;
            this.F = false;
            return n3;
        }
    }
}

