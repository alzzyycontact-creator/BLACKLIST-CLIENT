/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.Swings
 *  com.blacklist.module.Module
 *  com.blacklist.render.BlacklistLog
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.InteractionController;
import com.blacklist.control.Swings;
import com.blacklist.loader.features.combat.sy;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Locale;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.registry.RegistryKey;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.MaceItem;

public final class e {
    private static Module X;
    private final Module W;
    private final String f;
    private final CombatHotbarReturn S;
    private final r V;
    private boolean m;
    private boolean R;
    private LivingEntity b;
    private int y;
    private int M;
    private int E;
    private double j;
    private double G = Double.NaN;
    private LivingEntity O;
    private int P = Integer.MIN_VALUE;
    private boolean B;
    private s D = s.r;

    public static void P(Module module) {
        X = module;
    }

    public static void x(Module module) {
        if (X == module) {
            X = null;
        }
    }

    public static boolean J(Module module) {
        Module module2 = X;
        return module2 != null && module2 != module && module2.isRuntimeActive();
    }

    public static Module F() {
        Module module = X;
        return module != null && module.isRuntimeActive() ? module : null;
    }

    public e(Module module, String string, CombatHotbarReturn combatHotbarReturn, r r10) {
        this.W = module;
        this.f = string;
        this.S = combatHotbarReturn;
        this.V = r10;
    }

    public boolean U() {
        return this.m;
    }

    public boolean Z() {
        return this.R;
    }

    public double Y() {
        return this.G;
    }

    public boolean h() {
        return this.O != null && !this.B;
    }

    public boolean S() {
        return this.O != null;
    }

    public LivingEntity z() {
        return this.b;
    }

    public int I() {
        return this.E;
    }

    public s G() {
        return this.D;
    }

    public void u() {
        this.m = true;
    }

    public void n() {
        if (this.R) {
            BlacklistLog.info((String)this.f, (String)"Landed before the server confirmed the smash on {}", (Object[])new Object[]{e.W(this.b)});
        }
        this.a();
    }

    public void reset() {
        this.a();
    }

    private void a() {
        this.R = false;
        this.m = false;
        this.b = null;
        this.E = 0;
        this.G = Double.NaN;
        this.O = null;
        this.D = s.r;
    }

    public void Y(ClientPlayerEntity clientPlayerEntity) {
        if (!Double.isNaN(this.G)) {
            this.G = Math.max(this.G, clientPlayerEntity.getY());
        }
    }

    public void i(ClientPlayerEntity clientPlayerEntity) {
        this.O = this.B && this.O != null && clientPlayerEntity != null && this.P == clientPlayerEntity.age ? this.O : null;
    }

    public static int Z(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, boolean bl, boolean bl2) {
        sy.k[] kArray = new sy.k[PlayerInventory.getHotbarSize()];
        for (int i2 = 0; i2 < kArray.length; ++i2) {
            ItemStack itemStack = clientPlayerEntity.getInventory().getStack(i2);
            if (!itemStack.isOf(Items.field_49814) || itemStack.willBreakNextUse()) continue;
            int n2 = e.w(itemStack, Enchantments.field_50158);
            if (!bl && n2 == 0) continue;
            kArray[i2] = new sy.k(i2, true, false, n2, e.w(itemStack, Enchantments.field_50159), e.v(clientPlayerEntity, itemStack, livingEntity));
        }
        return sy.w(kArray, bl, bl2);
    }

    public static float v(ClientPlayerEntity clientPlayerEntity, ItemStack itemStack, LivingEntity livingEntity) {
        return sy.o(CombatPortSupport.attackDamage((ItemStack)clientPlayerEntity.getMainHandStack()), CombatPortSupport.charge((ClientPlayerEntity)clientPlayerEntity), clientPlayerEntity.fallDistance, itemStack.isOf(Items.field_49814), MaceItem.shouldDealAdditionalDamage(clientPlayerEntity), e.w(itemStack, Enchantments.field_50157), CombatPortSupport.wouldCrit((ClientPlayerEntity)clientPlayerEntity, (LivingEntity)livingEntity), e.w(itemStack, Enchantments.field_9118), livingEntity.getArmor(), (float)livingEntity.getAttributeValue(EntityAttributes.field_23725), e.w(itemStack, Enchantments.field_50158));
    }

    public static int w(ItemStack itemStack, RegistryKey<Enchantment> registryKey) {
        for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : itemStack.getEnchantments().getEnchantmentEntries()) {
            if (!((RegistryEntry)entry.getKey()).matchesKey(registryKey)) continue;
            return entry.getIntValue();
        }
        return 0;
    }

    public boolean v(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity, EntityHitResult entityHitResult, LivingEntity livingEntity, String string) {
        int n2 = this.V.D(clientPlayerEntity, livingEntity);
        if (n2 != clientPlayerEntity.getInventory().getSelectedSlot() && !this.S.take(clientPlayerEntity, n2)) {
            return false;
        }
        if (CombatPortSupport.attack((MinecraftClient)minecraftClient, (EntityHitResult)entityHitResult, (Module)this.W)) {
            this.R(clientPlayerEntity, livingEntity);
            CombatPortSupport.claimTick((MinecraftClient)minecraftClient);
            BlacklistLog.info((String)this.f, (String)"Smash sent on {}: fall {}, speed {}{}", (Object[])new Object[]{e.W(livingEntity), e.E(this.V.V(clientPlayerEntity)), e.E(clientPlayerEntity.getVelocity().y), string});
            return true;
        }
        BlacklistLog.info((String)this.f, (String)"Smash attack refused by the client gate on {}", (Object[])new Object[]{e.W(livingEntity)});
        return false;
    }

    public void S(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, boolean bl) {
        int n2 = CombatPortSupport.shieldBreakerSlot((ClientPlayerEntity)clientPlayerEntity);
        if (!this.S.take(clientPlayerEntity, n2)) {
            return;
        }
        CombatPortSupport.noteShieldBroken((LivingEntity)livingEntity);
        this.O = livingEntity;
        this.P = clientPlayerEntity.age;
        this.B = bl;
        this.V.o("Stun Slam");
        BlacklistLog.info((String)this.f, (String)"Stun Slam on {}: axe slot {} for your hit, smash {}", (Object[])new Object[]{e.W(livingEntity), n2 + 1, this.B ? "in the same tick" : "next tick"});
    }

    public void d(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity, Entity entity) {
        if (entity != this.O || !this.B || this.P != clientPlayerEntity.age) {
            return;
        }
        LivingEntity livingEntity = this.O;
        this.O = null;
        this.F(minecraftClient, clientPlayerEntity, livingEntity, "Stun Slam smash after your axe hit");
    }

    boolean F(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, String string) {
        int n2 = this.V.D(clientPlayerEntity, livingEntity);
        if (n2 < 0 || !this.S.take(clientPlayerEntity, n2)) {
            BlacklistLog.info((String)this.f, (String)"{} skipped: no usable mace", (Object[])new Object[]{string});
            return false;
        }
        boolean bl = InteractionController.followUp((Module)this.W, (Entity)livingEntity, () -> {
            minecraftClient.interactionManager.attackEntity(clientPlayerEntity, livingEntity);
            Swings.attack((LivingEntity)clientPlayerEntity, (Hand)Hand.field_5808);
        });
        if (bl) {
            this.R(clientPlayerEntity, livingEntity);
            BlacklistLog.info((String)this.f, (String)"{}: fall {}, mace slot {}", (Object[])new Object[]{string, e.E(this.V.V(clientPlayerEntity)), n2 + 1});
        }
        return bl;
    }

    public void z(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, sy.n n2) {
        int n3 = CombatPortSupport.shieldBreakerSlot((ClientPlayerEntity)clientPlayerEntity);
        int n4 = this.V.D(clientPlayerEntity, livingEntity);
        if (!this.S.take(clientPlayerEntity, n3)) {
            return;
        }
        boolean bl = n2 == sy.n.x;
        boolean bl2 = InteractionController.attackOwned((Module)this.W, (Entity)livingEntity, () -> {
            minecraftClient.interactionManager.attackEntity(clientPlayerEntity, livingEntity);
            Swings.attack((LivingEntity)clientPlayerEntity, (Hand)Hand.field_5808);
            CombatPortSupport.noteShieldBroken((LivingEntity)livingEntity);
            if (bl && this.S.take(clientPlayerEntity, n4)) {
                minecraftClient.interactionManager.attackEntity(clientPlayerEntity, livingEntity);
                Swings.attack((LivingEntity)clientPlayerEntity, (Hand)Hand.field_5808);
            }
        });
        if (!bl2) {
            this.S.drop(minecraftClient, true);
            BlacklistLog.info((String)this.f, (String)"Stun Slam refused: this tick's attack belongs to another owner", (Object[])new Object[0]);
            return;
        }
        CombatPortSupport.claimTick((MinecraftClient)minecraftClient);
        if (bl) {
            this.R(clientPlayerEntity, livingEntity);
            this.V.o("Stun Slam");
            BlacklistLog.info((String)this.f, (String)"Stun Slam on {}: axe slot {} then mace slot {} in one tick, fall {}", (Object[])new Object[]{e.W(livingEntity), n3 + 1, n4 + 1, e.E(this.V.V(clientPlayerEntity))});
        } else if (n2 == sy.n.I) {
            this.O = livingEntity;
            this.P = clientPlayerEntity.age;
            this.B = false;
            this.V.o("Stun Slam");
            BlacklistLog.info((String)this.f, (String)"Stun Slam on {}: axe slot {} now, smash next tick", (Object[])new Object[]{e.W(livingEntity), n3 + 1});
        } else {
            this.V.o("Shield break hit");
            BlacklistLog.info((String)this.f, (String)"Shield break hit on {} with axe slot {}; no mace for the smash", (Object[])new Object[]{e.W(livingEntity), n3 + 1});
        }
    }

    public void Q(MinecraftClient minecraftClient) {
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        LivingEntity livingEntity = this.O;
        if (clientPlayerEntity == null || clientPlayerEntity.age != this.P + 1) {
            if (clientPlayerEntity == null || clientPlayerEntity.age > this.P + 1) {
                this.O = null;
                this.S.drop(minecraftClient, this.V.J());
            }
            return;
        }
        this.O = null;
        EntityHitResult entityHitResult = CombatPortSupport.crosshairHit((MinecraftClient)minecraftClient);
        if (entityHitResult == null || entityHitResult.getEntity() != livingEntity || !this.V.P(clientPlayerEntity) || clientPlayerEntity.isOnGround()) {
            BlacklistLog.info((String)this.f, (String)"Next Tick smash on {} skipped: {}", (Object[])new Object[]{e.W(livingEntity), clientPlayerEntity.isOnGround() ? "landed" : (!this.V.P(clientPlayerEntity) ? "fall ended" : "facing left the target")});
            this.S.drop(minecraftClient, this.V.J());
            return;
        }
        int n2 = this.V.D(clientPlayerEntity, livingEntity);
        if (n2 < 0 || !this.S.take(clientPlayerEntity, n2)) {
            this.S.drop(minecraftClient, this.V.J());
            return;
        }
        boolean bl = InteractionController.attackOwned((Module)this.W, (Entity)livingEntity, () -> {
            minecraftClient.interactionManager.attackEntity(clientPlayerEntity, livingEntity);
            Swings.attack((LivingEntity)clientPlayerEntity, (Hand)Hand.field_5808);
        });
        if (bl) {
            this.R(clientPlayerEntity, livingEntity);
            CombatPortSupport.claimTick((MinecraftClient)minecraftClient);
            BlacklistLog.info((String)this.f, (String)"Stun Slam smash on {} one tick after the axe: fall {}", (Object[])new Object[]{e.W(livingEntity), e.E(this.V.V(clientPlayerEntity))});
        } else {
            BlacklistLog.info((String)this.f, (String)"Next Tick smash on {} refused: this tick's attack belongs to another owner", (Object[])new Object[]{e.W(livingEntity)});
        }
    }

    public void R(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        this.R = true;
        this.m = true;
        this.b = livingEntity;
        this.y = clientPlayerEntity.age;
        this.M = livingEntity.hurtTime;
        this.j = clientPlayerEntity.getVelocity().y;
        this.V.o("Waiting for the server");
    }

    public s h(ClientPlayerEntity clientPlayerEntity, String string) {
        if (!this.R || this.b == null) {
            this.D = s.r;
            return this.D;
        }
        double d2 = clientPlayerEntity.getVelocity().y;
        if (sy.r(this.j, d2, this.M, this.b.hurtTime)) {
            this.m = false;
            this.R = false;
            this.E = 0;
            this.G = clientPlayerEntity.getY();
            int n2 = clientPlayerEntity.age - this.y;
            if (sy.r(this.j, d2, 0, 0)) {
                BlacklistLog.info((String)this.f, (String)"Smash confirmed on {} after {} ticks: the server stopped your fall; {}", (Object[])new Object[]{e.W(this.b), n2, string});
                this.D = s.y;
                return this.D;
            }
            BlacklistLog.info((String)this.f, (String)"Plain hit on {} after {} ticks, not a smash: the target flashed but the server did not stop your fall (speed sent {}, now {}); the server did not count your fall, or a plugin blocks the smash", (Object[])new Object[]{e.W(this.b), n2, e.E(this.j), e.E(d2)});
            this.D = s.k;
            return this.D;
        }
        if (clientPlayerEntity.age - this.y < sy.b(e.J(clientPlayerEntity))) {
            this.D = s.M;
            return this.D;
        }
        this.R = false;
        if (this.E < 1 && !clientPlayerEntity.isOnGround() && this.V.P(clientPlayerEntity)) {
            ++this.E;
            this.m = false;
            BlacklistLog.info((String)this.f, (String)"No server confirmation for the smash on {} after {} ticks; retrying once this fall", (Object[])new Object[]{e.W(this.b), clientPlayerEntity.age - this.y});
            this.D = s.n;
            return this.D;
        }
        BlacklistLog.info((String)this.f, (String)"No server confirmation for the smash on {}; not retrying ({})", (Object[])new Object[]{e.W(this.b), this.E >= 1 ? "already retried" : "fall ended"});
        this.D = s.g;
        return this.D;
    }

    private static int J(ClientPlayerEntity clientPlayerEntity) {
        ClientPlayNetworkHandler clientPlayNetworkHandler = MinecraftClient.getInstance().getNetworkHandler();
        PlayerListEntry playerListEntry = clientPlayNetworkHandler == null ? null : clientPlayNetworkHandler.getPlayerListEntry(clientPlayerEntity.getUuid());
        return playerListEntry == null ? 0 : Math.round((float)playerListEntry.getLatency() / 50.0f);
    }

    public static String W(Entity entity) {
        return entity == null ? "?" : entity.getName().getString();
    }

    public static String E(double d2) {
        return String.format(Locale.ROOT, "%.2f", d2);
    }

    public static enum s {

        r,
        M,
        y,
        k,
        n,
        g;

    }

    public static interface r {
        public double V(ClientPlayerEntity var1);

        public boolean P(ClientPlayerEntity var1);

        public int D(ClientPlayerEntity var1, LivingEntity var2);

        public boolean J();

        public void o(String var1);
    }
}

