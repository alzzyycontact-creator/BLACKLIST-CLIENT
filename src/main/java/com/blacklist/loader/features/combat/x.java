/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.control.CombatServices
 *  com.blacklist.control.InputBinding
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.ServerRules
 *  com.blacklist.loader.LungeCycle
 *  com.blacklist.loader.LungeCycle$Host
 *  com.blacklist.mixin.CombatLivingEntityAccessor
 *  com.blacklist.mixin.LungeGameModeAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.KeybindSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.module.setting.Setting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.CombatServices;
import com.blacklist.control.InputBinding;
import com.blacklist.control.InteractionController;
import com.blacklist.control.ServerRules;
import com.blacklist.loader.LungeCycle;
import com.blacklist.loader.features.combat.s5;
import com.blacklist.loader.features.combat.sf;
import com.blacklist.mixin.CombatLivingEntityAccessor;
import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Hand;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.component.DataComponentTypes;

public final class x
implements LungeCycle {
    public static final int A = 10;
    public static final int n = 12;
    public static final double C = 0.4;
    private LungeCycle.Host M;
    private Module L;
    private MinecraftClient Z;
    private ModeSetting s;
    private ModeSetting p;
    private KeybindSetting F;
    private BooleanSetting Q;
    private BooleanSetting l;
    private BooleanSetting Y;
    private BooleanSetting q;
    private BooleanSetting D;
    private NumberSetting U;
    private NumberSetting a;
    private NumberSetting v;
    private NumberSetting e;
    private NumberSetting g;
    private NumberSetting i;
    private NumberSetting j;
    private static final Map<String, Boolean> h = new HashMap<String, Boolean>();
    private w I = com.blacklist.loader.features.combat.x.w.d;
    private boolean E;
    private int k;
    private int G;
    private int f;
    private int x = -1;
    private int o = -1;
    private int z;
    private int u;
    private int O;
    private int P;
    private int T;
    private int V = -1;
    private int N;
    private int b;
    private s5.j H = s5.j.Y;
    private String K = "";
    private String y = "";
    private float c;
    private ClientPlayerEntity d;
    private ClientWorld r;
    private String S = "Ready";
    private String R = "";
    private int J;
    private int W;
    private double B;
    private boolean m;
    private boolean wV;
    private Vec3d t = Vec3d.ZERO;

    public void attach(LungeCycle.Host host) {
        if (this.M != null) {
            return;
        }
        this.M = host;
        this.L = host.module();
        this.Z = MinecraftClient.getInstance();
        this.s = host.mode();
        this.F = host.key();
        this.Q = host.swapBack();
        this.l = host.toSlot();
        this.U = host.slot();
        this.Y = host.hold();
        this.q = host.charge();
        this.p = host.rule();
        this.a = host.jabDelay();
        this.v = host.jabDelayMax();
        this.e = host.backDelay();
        this.g = host.backDelayMax();
        this.i = host.holdInterval();
        this.j = host.holdIntervalMax();
        this.D = host.fastSlot();
    }

    private boolean w() {
        return this.Z != null && this.Z.player != null && this.Z.world != null;
    }

    private boolean m() {
        return this.s.is("Legit");
    }

    private boolean i() {
        return this.s.is("Blatant");
    }

    private boolean x() {
        return this.i() || (Boolean)this.Q.getValue() != false;
    }

    public static int L(boolean bl) {
        return s5.z(bl);
    }

    public static int w(double d2, double d3, double d4) {
        return sf.k((int)d2, (int)d3, d4);
    }

    private static int t(NumberSetting numberSetting, NumberSetting numberSetting2) {
        return com.blacklist.loader.features.combat.x.w((Double)numberSetting.getValue(), (Double)numberSetting2.getValue(), ThreadLocalRandom.current().nextDouble());
    }

    public static int B(boolean bl, boolean bl2, int n2, int n3, int n4, int n5) {
        int n6 = bl2 ? n2 : n3;
        return bl && n4 == n5 && n6 >= 0 && n6 < 9 && n6 != n4 ? n6 : -1;
    }

    public static s5.j j(boolean bl, String string, Boolean bl2, boolean bl3) {
        if (!bl || "Kept".equals(string)) {
            return s5.j.Y;
        }
        if ("Reset".equals(string)) {
            return s5.j.e;
        }
        if (bl2 != null) {
            return bl2 != false ? s5.j.e : s5.j.Y;
        }
        return bl3 ? s5.j.e : s5.j.Y;
    }

    public void press() {
        if (this.M != null) {
            this.E = true;
        }
    }

    public boolean ownsHotbar() {
        return this.M != null && this.I != com.blacklist.loader.features.combat.x.w.d && this.d != null && this.d == this.Z.player;
    }

    public String status() {
        if (this.M == null) {
            return "";
        }
        return this.I == com.blacklist.loader.features.combat.x.w.d && !this.R.isEmpty() ? InputBinding.name((int)((Integer)this.F.getValue())) + " also triggers " + this.R : this.S;
    }

    public void enable() {
        if (this.M == null) {
            return;
        }
        this.D();
        this.d = this.Z.player;
        this.r = this.Z.world;
        this.S = "Ready";
        this.R = "";
        this.J = 0;
        BlacklistLog.info((String)"LungeSwap", (String)"Enabled; mode={}, activation key={}, hold={}, charge after swap={}, swap rule={}, fast slot={}, jab delay {}-{}, swap back delay {}-{}, hold interval {}-{} ticks", (Object[])new Object[]{this.s.getValue(), this.F.getValue(), this.Y.getValue(), this.q.getValue(), this.p.getValue(), this.D.getValue(), ((Double)this.a.getValue()).intValue(), ((Double)this.v.getValue()).intValue(), ((Double)this.e.getValue()).intValue(), ((Double)this.g.getValue()).intValue(), ((Double)this.i.getValue()).intValue(), ((Double)this.j.getValue()).intValue()});
    }

    public void disable() {
        if (this.M == null) {
            return;
        }
        this.D(true);
        this.d = null;
        this.r = null;
    }

    public void settingChanged(boolean bl) {
        if (this.M == null) {
            return;
        }
        this.D(true);
        if (bl) {
            this.J = 0;
        }
    }

    private boolean X() {
        return this.w() && this.d == this.Z.player && this.r == this.Z.world && this.Z.player.isAlive() && !this.Z.player.isSpectator() && this.Z.currentScreen == null && (CombatPortSupport.canAct((MinecraftClient)this.Z) || CameraState.returning() && CombatPortSupport.canAct((MinecraftClient)this.Z, (CameraState.Owner)CameraState.Owner.RETURN));
    }

    public void tick() {
        if (this.M == null) {
            return;
        }
        boolean bl = this.E;
        this.E = false;
        if (--this.J <= 0) {
            this.J = 20;
            this.b();
        }
        if (this.d != this.Z.player || this.r != this.Z.world) {
            this.D(false);
            this.d = this.Z.player;
            this.r = this.Z.world;
            this.W = 0;
        }
        if (this.W > 0) {
            this.g();
        }
        if (!this.X()) {
            this.D(true);
            this.S = "Paused";
            return;
        }
        boolean bl2 = InputBinding.down((long)this.Z.getWindow().getHandle(), (int)((Integer)this.F.getValue()));
        if (this.f > 0 && (!bl2 || bl)) {
            this.f = 0;
        }
        if (this.I == com.blacklist.loader.features.combat.x.w.d && (bl || ((Boolean)this.Y.getValue()).booleanValue() && bl2 && this.f-- <= 0)) {
            this.B(bl);
        }
        if (this.I == com.blacklist.loader.features.combat.x.w.H) {
            this.V();
        } else if (this.I == com.blacklist.loader.features.combat.x.w.N) {
            this.y();
        } else if (this.I == com.blacklist.loader.features.combat.x.w.x) {
            this.E();
        } else if (this.I == com.blacklist.loader.features.combat.x.w.m && --this.G <= 0) {
            this.a();
            if (((Boolean)this.Y.getValue()).booleanValue() && bl2) {
                this.f = com.blacklist.loader.features.combat.x.t(this.i, this.j);
            }
            this.S = "Ready";
        } else if (this.I == com.blacklist.loader.features.combat.x.w.d && !InputBinding.bound((int)((Integer)this.F.getValue()))) {
            this.S = "Set an Activation Key";
        }
    }

    public static String F(Module module, int n2, Iterable<Module> iterable) {
        if (!InputBinding.bound((int)n2)) {
            return "";
        }
        if (module.getKeyBind() == n2) {
            return "the Lunge Swap toggle";
        }
        for (Module module2 : iterable) {
            if (module2 == module) continue;
            if (module2.getKeyBind() == n2) {
                return module2.getName();
            }
            for (Setting setting : module2.getSettings()) {
                KeybindSetting keybindSetting;
                if (!(setting instanceof KeybindSetting) || (Integer)(keybindSetting = (KeybindSetting)setting).getValue() != n2) continue;
                return module2.getName();
            }
        }
        return "";
    }

    private void b() {
        String string;
        List list = CombatServices.modules();
        int n2 = (Integer)this.F.getValue();
        String string2 = string = list.isEmpty() ? "" : com.blacklist.loader.features.combat.x.F(this.L, n2, list);
        if (!string.isEmpty() && !string.equals(this.R)) {
            BlacklistLog.warn((String)"LungeSwap", (String)"Activation Key {} is also bound to {}; one press triggers both, and a movement module such as Fly cancels the lunge. Rebind one of them", (Object[])new Object[]{InputBinding.name((int)n2), string});
        }
        this.R = string;
    }

    private void g() {
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        this.B = Math.max(this.B, clientPlayerEntity.getVelocity().horizontalLength());
        if (--this.W > 0) {
            return;
        }
        boolean bl = this.B >= 0.4;
        BlacklistLog.info((String)"LungeSwap", (String)"Jab result: peak horizontal speed {} blocks/tick, moved {} blocks in {} ticks ({})", (Object[])new Object[]{String.format(Locale.ROOT, "%.3f", this.B), String.format(Locale.ROOT, "%.2f", clientPlayerEntity.getEntityPos().subtract(this.t).horizontalLength()), 12, bl ? "lunge push arrived" : "no lunge push; the server refused it or another movement owner replaced it"});
        if (!(this.m && ((Boolean)this.q.getValue()).booleanValue() && this.p.is("Detect"))) {
            return;
        }
        String string = this.T();
        Boolean bl2 = h.get(string);
        h.put(string, !bl);
        if (!bl && !Boolean.TRUE.equals(bl2)) {
            BlacklistLog.info((String)"LungeSwap", (String)"A swap-tick jab did not lunge on {}; later presses there wait for the spear's own charge", (Object[])new Object[]{string});
        } else if (bl && bl2 == null) {
            BlacklistLog.info((String)"LungeSwap", (String)"{} keeps the charge across a swap; presses there jab in the swap tick", (Object[])new Object[]{string});
        }
    }

    private String T() {
        ServerInfo serverInfo = this.Z.getCurrentServerEntry();
        return serverInfo != null ? serverInfo.address : (this.Z.isIntegratedServerRunning() ? "singleplayer" : "this server");
    }

    private void B(boolean bl) {
        String string = this.t();
        if (string != null) {
            this.S = string;
            if (bl) {
                BlacklistLog.info((String)"LungeSwap", (String)"Press refused: {}", (Object[])new Object[]{string});
            }
            return;
        }
        if (this.z() == null) {
            this.S = "No Lunge spear in hotbar";
            if (bl) {
                BlacklistLog.info((String)"LungeSwap", (String)"Press ignored: no Lunge spear in the hotbar", (Object[])new Object[0]);
            }
            return;
        }
        this.x = this.Z.player.getInventory().getSelectedSlot();
        this.K = this.Z.player.getMainHandStack().getName().getString();
        this.c = this.Z.player.getAttackCooldownProgress(0.0f);
        this.H = com.blacklist.loader.features.combat.x.j((Boolean)this.q.getValue(), (String)this.p.getValue(), h.get(this.T()), ServerRules.refreshesOnSwap());
        this.u = 0;
        this.z = 0;
        this.O = -1;
        this.y = "";
        this.k = com.blacklist.loader.features.combat.x.t(this.a, this.v);
        this.I = com.blacklist.loader.features.combat.x.w.H;
    }

    private String t() {
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        return s5.d(clientPlayerEntity.getHungerManager().getFoodLevel(), clientPlayerEntity.getAbilities().creativeMode, clientPlayerEntity.isTouchingWater(), clientPlayerEntity.hasVehicle(), clientPlayerEntity.isGliding());
    }

    private s5.x z() {
        int n2;
        int n3;
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        ItemStack itemStack = clientPlayerEntity.getMainHandStack();
        ArrayList<s5.d> arrayList = new ArrayList<s5.d>();
        for (n3 = 0; n3 < 9; ++n3) {
            ItemStack itemStack2;
            n2 = this.n(n3);
            if (n2 <= 0 || !(itemStack2 = clientPlayerEntity.getInventory().getStack(n3)).isItemEnabled(this.r.getEnabledFeatures())) continue;
            arrayList.add(new s5.d(n3, com.blacklist.loader.features.combat.x.J(clientPlayerEntity, itemStack2), itemStack2.getOrDefault(DataComponentTypes.MINIMUM_ATTACK_CHARGE, Float.valueOf(0.0f)).floatValue(), n2, itemStack2.isDamageable() ? itemStack2.getMaxDamage() - itemStack2.getDamage() : Integer.MAX_VALUE, itemStack2.willBreakNextUse(), ItemStack.areItemsEqual(itemStack2, itemStack)));
        }
        n3 = this.I == com.blacklist.loader.features.combat.x.w.N ? 1 : 0;
        n2 = ((CombatLivingEntityAccessor)clientPlayerEntity).blacklistAttackStrengthTicker() - (n3 != 0 ? this.b : 0);
        float f2 = n3 != 0 ? com.blacklist.loader.features.combat.x.J(clientPlayerEntity, itemStack) : clientPlayerEntity.getAttackCooldownProgressPerTick();
        return s5.u(arrayList, clientPlayerEntity.getInventory().getSelectedSlot(), this.H, n2, f2, this.i(), n3 != 0 || (Boolean)this.D.getValue() == false ? List.of() : this.k());
    }

    private List<s5.c> k() {
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        ArrayList<s5.c> arrayList = new ArrayList<s5.c>();
        for (int i2 = 0; i2 < 9; ++i2) {
            if (this.j(i2)) continue;
            ItemStack itemStack = clientPlayerEntity.getInventory().getStack(i2);
            arrayList.add(new s5.c(i2, com.blacklist.loader.features.combat.x.J(clientPlayerEntity, itemStack), itemStack.isEmpty()));
        }
        return arrayList;
    }

    private static float J(ClientPlayerEntity clientPlayerEntity, ItemStack itemStack) {
        EntityAttributeInstance entityAttributeInstance = clientPlayerEntity.getAttributeInstance(EntityAttributes.ATTACK_SPEED);
        if (entityAttributeInstance == null) {
            return clientPlayerEntity.getAttackCooldownProgressPerTick();
        }
        ArrayList<EntityAttributeModifier> arrayList = new ArrayList<EntityAttributeModifier>();
        for (EntityAttributeModifier entityAttributeModifier : entityAttributeInstance.getModifiers()) {
            if (entityAttributeModifier.id().equals(Item.BASE_ATTACK_SPEED_MODIFIER_ID)) continue;
            arrayList.add(entityAttributeModifier);
        }
        itemStack.applyAttributeModifiers(EquipmentSlot.MAINHAND, (registryEntry, value) -> {
            if (registryEntry.equals(EntityAttributes.ATTACK_SPEED)) {
                arrayList.add((EntityAttributeModifier)value);
            }
        });
        double d2 = entityAttributeInstance.getBaseValue();
        for (EntityAttributeModifier entityAttributeModifier2 : arrayList) {
            if (entityAttributeModifier2.operation() != EntityAttributeModifier.Operation.ADD_VALUE) continue;
            d2 += entityAttributeModifier2.value();
        }
        double d3 = d2;
        for (EntityAttributeModifier entityAttributeModifier2 : arrayList) {
            if (entityAttributeModifier2.operation() != EntityAttributeModifier.Operation.ADD_MULTIPLIED_BASE) continue;
            d3 += d2 * entityAttributeModifier2.value();
        }
        for (EntityAttributeModifier entityAttributeModifier2 : arrayList) {
            if (entityAttributeModifier2.operation() != EntityAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL) continue;
            d3 *= 1.0 + entityAttributeModifier2.value();
        }
        return (float)(1.0 / entityAttributeInstance.getAttribute().value().clamp(d3) * 20.0);
    }

    private void V() {
        s5.x x2 = this.z();
        if (x2 == null) {
            this.D();
            this.S = "No Lunge spear in hotbar";
            return;
        }
        if (this.O < 0) {
            this.O = x2.e();
            Object[] objectArray = new Object[7];
            objectArray[0] = this.H;
            objectArray[1] = x2.x() + 1;
            objectArray[2] = x2.V();
            objectArray[3] = this.x + 1;
            objectArray[4] = this.K;
            objectArray[5] = com.blacklist.loader.features.combat.x.A(this.c);
            objectArray[6] = x2.j() ? "fast slot " + (x2.h() + 1) + " lunges in " + x2.e() + " ticks" : (x2.e() == 0 ? (x2.A() ? "swap and jab now" : "jab now") : "server needs " + x2.e() + " more ticks");
            BlacklistLog.info((String)"LungeSwap", (String)"Press: {} rule, slot {} (Lunge {}) from slot {} ({}, charge {}); {}", (Object[])objectArray);
        }
        this.o = x2.x();
        if (this.k > 0) {
            --this.k;
            this.S = "Lunge in " + s5.G(Math.max(this.k + 1, x2.e()));
            this.Z("Jab Delay");
            return;
        }
        if (x2.j()) {
            this.Z(x2);
            return;
        }
        if (x2.e() > 0 && !x2.w()) {
            ++this.z;
            this.S = "Lunge in " + s5.G(x2.e());
            this.Z("charge");
            if (this.z > this.O + 10 + 2) {
                this.k("the charge never passed");
            }
            return;
        }
        if (this.H()) {
            return;
        }
        String string = this.C();
        if (string != null) {
            this.Z(string);
            this.S = "Waiting for " + string;
            if (++this.u > 10) {
                this.k(string);
            }
            return;
        }
        this.S = "Lunging";
        InteractionController.requestUse((Module)this.L, this::N, () -> this.C() == null && this.I == com.blacklist.loader.features.combat.x.w.H);
    }

    private void Z(s5.x x2) {
        String string = this.V(false);
        if (string != null) {
            this.Z(string);
            this.S = "Waiting for " + string;
            if (++this.u > 10) {
                this.k(string);
            }
            return;
        }
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        this.V = x2.h();
        ItemStack itemStack = clientPlayerEntity.getInventory().getStack(this.V);
        clientPlayerEntity.getInventory().setSelectedSlot(this.V);
        if (!CombatPortSupport.actedThisTick((ClientPlayerEntity)clientPlayerEntity)) {
            ((LungeGameModeAccessor)this.Z.interactionManager).blacklistSyncCarriedItem();
        }
        this.b = ((LungeGameModeAccessor)this.Z.interactionManager).blacklistCarriedIndex() == this.V ? 0 : 1;
        this.I = com.blacklist.loader.features.combat.x.w.N;
        this.N = 0;
        this.O = x2.e() + this.b;
        this.S = "Lunge in " + s5.G(this.O);
        BlacklistLog.info((String)"LungeSwap", (String)"Waiting on fast slot {} ({}, recharges in {} ticks) for spear slot {}; jab in about {} ticks{}", (Object[])new Object[]{this.V + 1, itemStack.isEmpty() ? "empty" : itemStack.getName().getString(), com.blacklist.loader.features.combat.x.A(com.blacklist.loader.features.combat.x.J(clientPlayerEntity, itemStack)), this.o + 1, this.O, this.b > 0 ? ", slot sent next tick after this tick's action" : ""});
    }

    private void y() {
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        ++this.N;
        if (clientPlayerEntity.getInventory().getSelectedSlot() != this.V) {
            BlacklistLog.info((String)"LungeSwap", (String)"Fast slot wait interrupted after {} ticks: slot {} selected", (Object[])new Object[]{this.N, clientPlayerEntity.getInventory().getSelectedSlot() + 1});
            InteractionController.cancel((Module)this.L);
            this.D();
            this.S = "Swap interrupted";
            return;
        }
        s5.x x2 = this.z();
        if (x2 == null) {
            this.D(true);
            this.S = "No Lunge spear in hotbar";
            return;
        }
        this.o = x2.x();
        if (x2.e() > 0) {
            this.S = "Lunge in " + s5.G(x2.e());
            this.Z("the fast slot's charge");
            if (this.N > this.O + 10 + 2) {
                this.k("the fast slot's charge never passed");
            }
            return;
        }
        if (this.H()) {
            return;
        }
        String string = this.C();
        if (string != null) {
            this.Z(string);
            this.S = "Waiting for " + string;
            if (++this.u > 10) {
                this.k(string);
            }
            return;
        }
        this.S = "Lunging";
        InteractionController.requestUse((Module)this.L, this::N, () -> this.C() == null && this.I == com.blacklist.loader.features.combat.x.w.N);
    }

    private boolean H() {
        if (!CameraState.returning()) {
            return false;
        }
        CameraState.finishReturn((String)"a Lunge Swap jab");
        this.Z("your look");
        this.S = "Lunging";
        return true;
    }

    private String C() {
        return this.V(true);
    }

    private String V(boolean bl) {
        if (!this.L.isRuntimeActive() || !this.X()) {
            return "the game";
        }
        if (!CombatHotbarReturn.available((Module)this.L)) {
            return "the hotbar";
        }
        if (!CombatPortSupport.handsFree((MinecraftClient)this.Z, (ClientPlayerEntity)this.Z.player)) {
            return "free hands";
        }
        if (bl && this.m() && CombatPortSupport.attackDelay((MinecraftClient)this.Z) > 0) {
            return "the miss delay";
        }
        if (this.t() != null) {
            return "the Lunge conditions";
        }
        return this.o >= 0 && this.j(this.o) ? null : "the spear";
    }

    private void Z(String string) {
        if (string.equals(this.y)) {
            return;
        }
        this.y = string;
        BlacklistLog.info((String)"LungeSwap", (String)"Jab held by {}", (Object[])new Object[]{string});
    }

    private void k(String string) {
        BlacklistLog.info((String)"LungeSwap", (String)"Press lapsed after {} ticks, held by {}", (Object[])new Object[]{this.z + this.u + this.N, string});
        this.D(true);
        this.S = "Lunge blocked by " + string;
    }

    private void N() {
        s5.x x2 = this.z();
        if (this.I != com.blacklist.loader.features.combat.x.w.H && this.I != com.blacklist.loader.features.combat.x.w.N || x2 == null || x2.j() || x2.e() > 0 && !x2.w() || this.C() != null) {
            return;
        }
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        this.o = x2.x();
        boolean bl = x2.A();
        if (x2.w()) {
            this.T = s5.i(this.N(this.o), false, this.H, 0, 0.0f, this.i());
            clientPlayerEntity.getInventory().setSelectedSlot(this.o);
            this.I = com.blacklist.loader.features.combat.x.w.x;
            this.P = 0;
            this.S = "Charging spear " + s5.G(this.T);
            BlacklistLog.info((String)"LungeSwap", (String)"Selected spear slot {}; the server restarts its charge, so the jab waits {} ticks", (Object[])new Object[]{this.o + 1, this.T});
            return;
        }
        this.wV = bl && !ItemStack.areItemsEqual(clientPlayerEntity.getMainHandStack(), clientPlayerEntity.getInventory().getStack(this.o));
        clientPlayerEntity.getInventory().setSelectedSlot(this.o);
        this.I(bl);
    }

    private s5.d N(int n2) {
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        ItemStack itemStack = clientPlayerEntity.getInventory().getStack(n2);
        return new s5.d(n2, com.blacklist.loader.features.combat.x.J(clientPlayerEntity, itemStack), itemStack.getOrDefault(DataComponentTypes.MINIMUM_ATTACK_CHARGE, Float.valueOf(0.0f)).floatValue(), this.n(n2), 0, false, false);
    }

    private void E() {
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        ++this.P;
        if (clientPlayerEntity.getInventory().getSelectedSlot() != this.o || !this.j(this.o)) {
            BlacklistLog.info((String)"LungeSwap", (String)"Charge interrupted after {} ticks: slot {} selected", (Object[])new Object[]{this.P, clientPlayerEntity.getInventory().getSelectedSlot() + 1});
            InteractionController.cancel((Module)this.L);
            this.D();
            this.S = "Swap interrupted";
            return;
        }
        int n2 = this.T - this.P;
        if (n2 > 0) {
            this.S = "Charging spear " + s5.G(n2);
            return;
        }
        if (this.H()) {
            return;
        }
        String string = this.C();
        if (string != null) {
            this.Z(string);
            this.S = "Waiting for " + string;
            if (++this.u > 10) {
                BlacklistLog.info((String)"LungeSwap", (String)"Charged jab lapsed, held by {}", (Object[])new Object[]{string});
                InteractionController.cancel((Module)this.L);
                this.a();
                this.S = "Lunge blocked by " + string;
            }
            return;
        }
        InteractionController.requestUse((Module)this.L, () -> {
            if (this.I == com.blacklist.loader.features.combat.x.w.x && this.C() == null) {
                this.I(true);
            }
        }, () -> this.I == com.blacklist.loader.features.combat.x.w.x && this.C() == null);
    }

    private void I(boolean bl) {
        boolean bl2;
        ClientPlayerEntity clientPlayerEntity = this.Z.player;
        ItemStack itemStack = clientPlayerEntity.getInventory().getStack(this.o);
        boolean bl3 = bl2 = bl && (this.I == com.blacklist.loader.features.combat.x.w.H || this.I == com.blacklist.loader.features.combat.x.w.N);
        if (itemStack.isItemEnabled(this.r.getEnabledFeatures())) {
            this.Z.interactionManager.attackWithPiercingWeapon(itemStack.get(DataComponentTypes.PIERCING_WEAPON));
            clientPlayerEntity.swingHand(Hand.MAIN_HAND);
            this.S = "Lunged";
            this.W = 12;
            this.B = 0.0;
            this.t = clientPlayerEntity.getEntityPos();
            this.m = bl2 && this.wV;
        } else {
            this.S = "Spear not enabled here";
        }
        int n2 = this.z + this.u + this.P + this.N;
        boolean bl4 = this.I == com.blacklist.loader.features.combat.x.w.N;
        this.I = com.blacklist.loader.features.combat.x.w.m;
        this.G = com.blacklist.loader.features.combat.x.t(this.e, this.g);
        BlacklistLog.info((String)"LungeSwap", (String)"{}: {} {} rule, slot {} ({}, charge {}) to spear slot {} (Lunge {}) {} ticks after the press{}; food {}, ground {}, sprint {}", (Object[])new Object[]{this.S, this.s.getValue(), this.H, this.x + 1, this.K, com.blacklist.loader.features.combat.x.A(this.c), this.o + 1, this.n(this.o), n2, bl4 ? ", timed from fast slot " + (this.V + 1) + " (fist damage) and swapped in the jab tick" : (bl2 ? ", swapped in the jab tick" : (bl ? ", spear charged after the swap" : ", spear already held")), clientPlayerEntity.getHungerManager().getFoodLevel(), clientPlayerEntity.isOnGround(), clientPlayerEntity.isSprinting()});
        if (this.G > 1) {
            BlacklistLog.info((String)"LungeSwap", (String)"Swap back in {} ticks", (Object[])new Object[]{this.G});
        }
    }

    private void a() {
        boolean bl;
        int n2;
        ClientPlayerEntity clientPlayerEntity;
        ClientPlayerEntity clientPlayerEntity2 = clientPlayerEntity = this.Z == null ? null : this.Z.player;
        if (clientPlayerEntity != null && clientPlayerEntity == this.d && clientPlayerEntity.getEntityWorld() == this.r && (n2 = com.blacklist.loader.features.combat.x.B((bl = this.I == com.blacklist.loader.features.combat.x.w.N) || this.x(), !bl && (Boolean)this.l.getValue() != false, ((Double)this.U.getValue()).intValue() - 1, this.x, clientPlayerEntity.getInventory().getSelectedSlot(), bl ? this.V : this.o)) >= 0) {
            clientPlayerEntity.getInventory().setSelectedSlot(n2);
        }
        this.D();
    }

    private void D(boolean bl) {
        InteractionController.cancel((Module)this.L);
        if (this.I != com.blacklist.loader.features.combat.x.w.d) {
            BlacklistLog.info((String)"LungeSwap", (String)"Cancelled at {}; restore={}, status {}", (Object[])new Object[]{this.I, bl, this.S});
        }
        if (bl && (this.I == com.blacklist.loader.features.combat.x.w.m || this.I == com.blacklist.loader.features.combat.x.w.x || this.I == com.blacklist.loader.features.combat.x.w.N)) {
            this.a();
        } else {
            this.D();
        }
    }

    private void D() {
        this.I = com.blacklist.loader.features.combat.x.w.d;
        this.wV = false;
        this.V = -1;
        this.o = -1;
        this.x = -1;
        this.G = 0;
        this.k = 0;
        this.T = 0;
        this.P = 0;
        this.u = 0;
        this.z = 0;
        this.b = 0;
        this.N = 0;
        this.O = -1;
        this.E = false;
        this.y = "";
    }

    private boolean j(int n2) {
        return this.n(n2) > 0;
    }

    private int n(int n2) {
        if (n2 < 0 || n2 >= 9 || this.Z.player == null || this.Z.world == null) {
            return 0;
        }
        ItemStack itemStack = this.Z.player.getInventory().getStack(n2);
        if (!itemStack.contains(DataComponentTypes.PIERCING_WEAPON)) {
            return 0;
        }
        Optional optional = this.Z.world.getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT).getOptional(Enchantments.LUNGE);
        return optional.map(reference -> EnchantmentHelper.getLevel(reference, itemStack)).orElse(0);
    }

    private static String A(double d2) {
        return String.format(Locale.ROOT, "%.2f", d2);
    }

    public static enum w {

        d,
        H,
        N,
        x,
        m;

    }
}

