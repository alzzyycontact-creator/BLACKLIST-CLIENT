/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.EatingControl
 *  com.blacklist.control.EatingSession$Owner
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.module.Module
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.automation;

import com.blacklist.control.EatingControl;
import com.blacklist.control.EatingSession;
import com.blacklist.control.InteractionController;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.client.MinecraftClient;
import net.minecraft.component.type.FoodComponent;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.DataComponentTypes;

public final class g {
    private static final Set<Item> N = Set.of(Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.CHORUS_FRUIT, Items.PUFFERFISH, Items.SPIDER_EYE, Items.POISONOUS_POTATO, Items.SUSPICIOUS_STEW);
    public static final int B = 10;
    public static final int P = 150;
    private final Module a;
    private int K = 20;
    private int Z = -100;
    private EatingSession.Owner eatOwner;
    private boolean b;
    private boolean C;

    public g(Module module) {
        this.a = module;
    }

    public void reset() {
        if (this.eatOwner != null) {
            EatingControl.release((EatingSession.Owner)this.eatOwner);
        }
        this.eatOwner = null;
        this.C = false;
        this.b = false;
        this.K = 20;
        this.Z = -100;
    }

    public void J() {
        this.reset();
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity != null) {
            this.K = clientPlayerEntity.getHungerManager().getFoodLevel();
        }
    }

    public static String G() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return null;
        }
        if (clientPlayerEntity.isInLava()) {
            return "In lava";
        }
        if (clientPlayerEntity.isSubmergedInWater() && clientPlayerEntity.getAir() < clientPlayerEntity.getMaxAir() / 3) {
            return "Low on air";
        }
        return null;
    }

    public boolean e(int n2) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        int n3 = clientPlayerEntity.getHungerManager().getFoodLevel();
        boolean bl = clientPlayerEntity.isUsingItem();
        if (this.eatOwner != null && this.C && !bl) {
            BlacklistLog.debug((String)this.a.getName(), (String)"Finished eating ({}); hunger {}", (Object[])new Object[]{this.eatOwner, n3});
            EatingControl.release((EatingSession.Owner)this.eatOwner);
            this.eatOwner = null;
            this.K = n3;
        }
        boolean bl2 = this.C = bl && this.eatOwner != null;
        if (n3 > this.K) {
            this.K = n3;
        }
        EatingSession.Owner owner = null;
        int n4 = -1;
        if (n3 <= 10 && (n4 = g.K()) >= 0) {
            owner = EatingSession.Owner.FOOD;
        }
        if (owner == null && this.K - n3 >= n2 * 2 && (n4 = g.E(g::t)) >= 0) {
            owner = EatingSession.Owner.GOLDEN_APPLE;
        }
        if (owner == null) {
            this.a();
            return false;
        }
        if (this.eatOwner != owner) {
            if (this.eatOwner != null) {
                EatingControl.release((EatingSession.Owner)this.eatOwner);
            }
            BlacklistLog.info((String)this.a.getName(), (String)"Eating {} at hunger {}", (Object[])new Object[]{owner == EatingSession.Owner.FOOD ? "food" : "a golden apple", n3});
        }
        this.eatOwner = owner;
        EatingControl.tick((EatingSession.Owner)owner, (int)n4, owner == EatingSession.Owner.FOOD ? g::i : g::t);
        return true;
    }

    private static boolean i(ItemStack itemStack) {
        return itemStack.get(DataComponentTypes.FOOD) != null && !N.contains(itemStack.getItem());
    }

    private static boolean t(ItemStack itemStack) {
        return itemStack.isOf(Items.GOLDEN_APPLE) || itemStack.isOf(Items.ENCHANTED_GOLDEN_APPLE);
    }

    public void a() {
        if (this.eatOwner != null) {
            EatingControl.release((EatingSession.Owner)this.eatOwner);
        }
        this.eatOwner = null;
        this.C = false;
    }

    private static int K() {
        PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
        int n2 = -1;
        int n3 = Integer.MIN_VALUE;
        for (int i2 = 0; i2 < 9; ++i2) {
            int n4;
            FoodComponent foodComponent;
            ItemStack itemStack = playerInventory.getStack(i2);
            FoodComponent foodComponent2 = foodComponent = itemStack.isEmpty() ? null : itemStack.get(DataComponentTypes.FOOD);
            if (foodComponent == null || N.contains(itemStack.getItem())) continue;
            int n5 = n4 = itemStack.isOf(Items.ROTTEN_FLESH) ? foodComponent.nutrition() - 100 : foodComponent.nutrition();
            if (n4 <= n3) continue;
            n3 = n4;
            n2 = i2;
        }
        return n2;
    }

    public static int E(Predicate<ItemStack> predicate) {
        PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!predicate.test(playerInventory.getStack(i2))) continue;
            return i2;
        }
        return -1;
    }

    public static boolean Y(ItemStack itemStack) {
        for (RegistryEntry<Enchantment> registryEntry : itemStack.getEnchantments().getEnchantments()) {
            if (!registryEntry.matchesKey(Enchantments.MENDING)) continue;
            return true;
        }
        return false;
    }

    public static int n(ItemStack itemStack) {
        return itemStack.isDamageable() ? itemStack.getMaxDamage() - itemStack.getDamage() : Integer.MAX_VALUE;
    }

    public v a(int n2, int n3) {
        boolean bl = false;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (n2 < 0 || n2 > 8) {
            this.b = false;
            return com.blacklist.loader.features.automation.g.v.z;
        }
        ItemStack itemStack2 = clientPlayerEntity.getInventory().getStack(n2);
        int n4 = g.n(itemStack2);
        if (n4 == Integer.MAX_VALUE) {
            this.b = false;
            return com.blacklist.loader.features.automation.g.v.z;
        }
        boolean bl2 = this.b ? n4 < Math.min(itemStack2.getMaxDamage(), n3 + 150) : (bl = n4 <= n3);
        if (!bl) {
            if (this.b) {
                BlacklistLog.info((String)this.a.getName(), (String)"Tool repaired to {} uses", (Object[])new Object[]{n4});
            }
            this.b = false;
            return com.blacklist.loader.features.automation.g.v.z;
        }
        int n5 = g.E(itemStack -> itemStack.isOf(Items.EXPERIENCE_BOTTLE));
        if (!g.Y(itemStack2) || n5 < 0) {
            if (this.b) {
                BlacklistLog.info((String)this.a.getName(), (String)"Stopped repairing at {} uses: {}", (Object[])new Object[]{n4, g.Y(itemStack2) ? "no XP bottles left in the hotbar" : "no Mending"});
            }
            this.b = false;
            return n4 <= n3 ? com.blacklist.loader.features.automation.g.v.l : com.blacklist.loader.features.automation.g.v.z;
        }
        if (!this.b) {
            BlacklistLog.info((String)this.a.getName(), (String)"Repairing tool at {} uses with XP bottles", (Object[])new Object[]{n4});
        }
        this.b = true;
        if (clientPlayerEntity.getInventory().getSelectedSlot() != n2) {
            clientPlayerEntity.getInventory().setSelectedSlot(n2);
        }
        if (InteractionController.canAim((Module)this.a)) {
            RotationController.request((Module)this.a, (RotationController.Owner)RotationController.Owner.BOT, (float)clientPlayerEntity.getYaw(), (float)88.0f, (double)0.35);
        }
        if (clientPlayerEntity.getPitch() >= 70.0f && clientPlayerEntity.age - this.Z >= 4) {
            InteractionController.requestUse((Module)this.a, () -> {
                int n32d = g.E(itemStack -> itemStack.isOf(Items.EXPERIENCE_BOTTLE));
                if (n32d < 0) {
                    return;
                }
                PlayerInventory playerInventory = clientPlayerEntity.getInventory();
                playerInventory.setSelectedSlot(n32d);
                try {
                    if (minecraftClient.interactionManager.interactItem(clientPlayerEntity, Hand.MAIN_HAND).isAccepted()) {
                        Swings.use((LivingEntity)clientPlayerEntity, (Hand)Hand.MAIN_HAND);
                    }
                }
                finally {
                    playerInventory.setSelectedSlot(n2);
                }
                this.Z = clientPlayerEntity.age;
            }, () -> minecraftClient.player == clientPlayerEntity && this.a.isRuntimeActive() && clientPlayerEntity.getPitch() >= 70.0f);
        }
        return com.blacklist.loader.features.automation.g.v.I;
    }

    public boolean i() {
        return this.b;
    }

    public boolean H(Runnable runnable) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        int n2 = g.E(itemStack -> itemStack.isOf(Items.EXPERIENCE_BOTTLE));
        if (n2 < 0) {
            return false;
        }
        if (clientPlayerEntity.getInventory().getSelectedSlot() != n2) {
            clientPlayerEntity.getInventory().setSelectedSlot(n2);
        }
        if (InteractionController.canAim((Module)this.a)) {
            RotationController.request((Module)this.a, (RotationController.Owner)RotationController.Owner.BOT, (float)clientPlayerEntity.getYaw(), (float)88.0f, (double)0.35);
        }
        if (clientPlayerEntity.getPitch() >= 70.0f && clientPlayerEntity.age - this.Z >= 4 && !clientPlayerEntity.isUsingItem()) {
            InteractionController.requestUse((Module)this.a, () -> {
                int n22d = g.E(itemStack -> itemStack.isOf(Items.EXPERIENCE_BOTTLE));
                if (n22d < 0) {
                    return;
                }
                clientPlayerEntity.getInventory().setSelectedSlot(n22d);
                if (minecraftClient.interactionManager.interactItem(clientPlayerEntity, Hand.MAIN_HAND).isAccepted()) {
                    Swings.use((LivingEntity)clientPlayerEntity, (Hand)Hand.MAIN_HAND);
                    runnable.run();
                }
                this.Z = clientPlayerEntity.age;
            }, () -> minecraftClient.player == clientPlayerEntity && this.a.isRuntimeActive() && clientPlayerEntity.getPitch() >= 70.0f);
        }
        return true;
    }

    public static enum v {

        z,
        I,
        l;

    }
}

