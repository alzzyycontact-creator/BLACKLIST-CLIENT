/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.control.CriticalHitEligibility
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.Swings
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.module.modules.combat.aura.AuraRaycast
 *  com.blacklist.module.modules.combat.aura.TpsTracker
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.CriticalHitEligibility;
import com.blacklist.control.InteractionController;
import com.blacklist.control.Swings;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.combat.aura.AuraRaycast;
import com.blacklist.module.modules.combat.aura.TpsTracker;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.function.BooleanSupplier;
import net.minecraft.util.Hand;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.network.ClientPlayerEntity;

public final class f {
    private final Module rM;
    private final CombatHotbarReturn L;
    private int H;
    private boolean u;
    private long v;
    private long O;
    private long C;
    private long m;
    private boolean gB = true;
    private float l = 1.0f;
    private boolean E;
    private boolean G;
    private long k = Long.MIN_VALUE;
    private boolean t;
    private long I;

    public f(Module module) {
        this.rM = module;
        this.L = new CombatHotbarReturn(module);
    }

    public void R(MinecraftClient minecraftClient) {
        this.L.tick(minecraftClient, true);
    }

    public void j(MinecraftClient minecraftClient) {
        if (this.L.owned()) {
            this.L.drop(minecraftClient, true);
        }
    }

    public void i(ClientPlayerEntity clientPlayerEntity) {
        this.O = 0L;
        Aura.sprintReset = false;
    }

    public boolean resetting(ClientPlayerEntity clientPlayerEntity) {
        if (!Aura.sprintReset) {
            return false;
        }
        if (clientPlayerEntity == null || clientPlayerEntity.isOnGround()) {
            this.i(clientPlayerEntity);
            return false;
        }
        if (System.currentTimeMillis() <= this.O) {
            return true;
        }
        this.i(clientPlayerEntity);
        return false;
    }

    public boolean o() {
        return this.resetting(MinecraftClient.getInstance().player);
    }

    public void n() {
        ++this.I;
    }

    public q l(ClientPlayerEntity clientPlayerEntity, i i2) {
        boolean bl;
        LivingEntity livingEntity = i2.target();
        if (clientPlayerEntity == null || livingEntity == null || !livingEntity.isAlive()) {
            this.i(clientPlayerEntity);
            return q.j;
        }
        this.Y(clientPlayerEntity, i2.o(), i2.K());
        if (i2.m() && AuraRaycast.eating()) {
            this.i(clientPlayerEntity);
            return q.z;
        }
        Box box = i2.e() != null ? i2.e() : livingEntity.getBoundingox();
        Box box2 = box.expand(livingEntity.getTargetingMargin());
        if (AuraRaycast.distance((ClientPlayerEntity)clientPlayerEntity, (Box)box) > i2.F()) {
            this.i(clientPlayerEntity);
            return q.B;
        }
        boolean bl2 = this.V(clientPlayerEntity, i2.o(), i2.q(), i2.N());
        if (i2.K() != com.blacklist.loader.features.combat.f.r.P && bl2 && !this.resetting(clientPlayerEntity)) {
            bl = clientPlayerEntity.isSprinting() || f.S();
            this.F(clientPlayerEntity);
            if (bl && i2.K() == com.blacklist.loader.features.combat.f.r.E) {
                return q.L;
            }
        }
        if (!this.s(clientPlayerEntity, i2.U(), i2.W(), i2.B(), i2.N())) {
            if (!bl2 && !this.resetting(clientPlayerEntity)) {
                this.i(clientPlayerEntity);
            }
            return q.J;
        }
        bl = i2.r() && !i2.V();
        boolean bl3 = AuraRaycast.hits((ClientPlayerEntity)clientPlayerEntity, (Box)box2, (float)i2.j(), (float)i2.Q(), (double)i2.F(), (boolean)bl);
        if (!i2.x() || !bl3) {
            if (!bl2 && !this.resetting(clientPlayerEntity)) {
                this.i(clientPlayerEntity);
            }
            boolean bl4 = !bl3 && !bl && AuraRaycast.hits((ClientPlayerEntity)clientPlayerEntity, (Box)box2, (float)i2.j(), (float)i2.Q(), (double)i2.F(), (boolean)true);
            return bl4 ? q.l : q.x;
        }
        if (i2.g() && i2.o() != com.blacklist.loader.features.combat.f.g.c && f.R(clientPlayerEntity)) {
            clientPlayerEntity.jump();
            return q.a;
        }
        if (!f.B(clientPlayerEntity, i2.o())) {
            if (!bl2 && !this.resetting(clientPlayerEntity)) {
                this.i(clientPlayerEntity);
            }
            return q.I;
        }
        if (!CriticalHitEligibility.sprintReported((boolean)clientPlayerEntity.isSprinting())) {
            if (!this.u) {
                BlacklistLog.debug((String)"Aura", (String)("Attack deferred: waiting for vanilla sprint report; localSprint=" + clientPlayerEntity.isSprinting()), (Object[])new Object[0]);
            }
            this.u = true;
            return q.w;
        }
        this.u = false;
        boolean bl5 = InteractionController.attackOwned((Module)this.rM, (Entity)livingEntity, () -> {
            if (i2.G() != null) {
                i2.G().run();
            }
            this.N(clientPlayerEntity, livingEntity, i2.T());
        });
        if (!bl5) {
            return q.t;
        }
        this.C = 0L;
        this.E = false;
        if (i2.U()) {
            this.w(i2.J(), i2.a(), i2.W(), i2.N());
        }
        Aura.sprintReset = false;
        this.O = 0L;
        return q.V;
    }

    private void N(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, boolean bl) {
        int n2;
        PlayerEntity playerEntity;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (bl && !this.L.owned() && livingEntity instanceof PlayerEntity && CombatPortSupport.shieldBlocks((LivingEntity)(playerEntity = (PlayerEntity)livingEntity), (ClientPlayerEntity)clientPlayerEntity) && !CombatPortSupport.shieldBroken((LivingEntity)playerEntity) && (n2 = CombatPortSupport.shieldBreakerSlot((ClientPlayerEntity)clientPlayerEntity)) >= 0 && this.L.take(clientPlayerEntity, n2)) {
            CombatPortSupport.noteShieldBroken((LivingEntity)playerEntity);
            BlacklistLog.debug((String)"Aura", (String)("Shield Breaker: hit " + playerEntity.getId() + " with hotbar slot " + (n2 + 1)), (Object[])new Object[0]);
        }
        Aura.traceMovement((ClientPlayerEntity)clientPlayerEntity, (String)"attack-before");
        minecraftClient.interactionManager.attackEntity(clientPlayerEntity, livingEntity);
        Aura.traceMovement((ClientPlayerEntity)clientPlayerEntity, (String)"attack-after");
        Swings.attack((LivingEntity)clientPlayerEntity, (Hand)Hand.field_5808);
        this.gB = false;
        ++this.H;
    }

    public void y() {
        this.gB = true;
        this.C = 0L;
        this.k = Long.MIN_VALUE;
    }

    public boolean s(ClientPlayerEntity clientPlayerEntity, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (clientPlayerEntity == null) {
            return false;
        }
        return this.d(() -> this.i(clientPlayerEntity, bl, bl3, bl4));
    }

    public boolean d(BooleanSupplier booleanSupplier) {
        if (this.k == this.I) {
            return this.t;
        }
        this.t = booleanSupplier.getAsBoolean();
        this.k = this.I;
        return this.t;
    }

    public static boolean z(boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        return bl && !bl2 && !bl3 && !bl4;
    }

    private boolean i(ClientPlayerEntity clientPlayerEntity, boolean bl, boolean bl2, boolean bl3) {
        float f2;
        if (bl) {
            return System.nanoTime() >= this.v;
        }
        boolean bl4 = AuraRaycast.inWeb();
        boolean bl5 = AuraRaycast.critReady((ClientPlayerEntity)clientPlayerEntity) || bl4 && !clientPlayerEntity.isOnGround();
        float f3 = f2 = !bl3 && !bl5 ? this.p(bl2, bl3) : 0.9f;
        if (clientPlayerEntity.getAttackCooldownProgress(0.5f) < f2) {
            this.C = 0L;
            return false;
        }
        if (f.z(bl2, bl3, this.gB, bl5)) {
            if (this.C == 0L) {
                this.C = System.nanoTime();
                this.m = f.k(Math.random());
            }
            return System.nanoTime() - this.C >= this.m;
        }
        this.C = 0L;
        return true;
    }

    public float b(ClientPlayerEntity clientPlayerEntity, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        if (bl) {
            return Math.max(0.0f, (float)(this.v - System.nanoTime()) / 5.0E7f);
        }
        if (clientPlayerEntity == null) {
            return Float.POSITIVE_INFINITY;
        }
        double d2 = clientPlayerEntity.getAttributeValue(EntityAttributes.field_23723);
        if (d2 <= 0.0) {
            return Float.POSITIVE_INFINITY;
        }
        float f2 = (float)(20.0 / d2);
        return Math.max(0.0f, (this.p(bl3, bl4) - clientPlayerEntity.getAttackCooldownProgress(0.5f)) * f2);
    }

    public float p(boolean bl, boolean bl2) {
        if (bl2) {
            return 1.0f;
        }
        if (!this.E || this.G != bl) {
            this.l = f.c(bl, Math.random());
            this.G = bl;
            this.E = true;
        }
        return this.l;
    }

    public float m() {
        return this.l;
    }

    private void F(ClientPlayerEntity clientPlayerEntity) {
        this.O = System.currentTimeMillis() + 1200L;
        Aura.sprintReset = true;
        f.P(clientPlayerEntity);
    }

    private void Y(ClientPlayerEntity clientPlayerEntity, g g10, r r10) {
        if (r10 == com.blacklist.loader.features.combat.f.r.P || g10 == com.blacklist.loader.features.combat.f.g.c || clientPlayerEntity.getMainHandStack().isOf(Items.field_49814)) {
            this.i(clientPlayerEntity);
            return;
        }
        if (this.resetting(clientPlayerEntity)) {
            f.P(clientPlayerEntity);
        }
    }

    private static void P(ClientPlayerEntity clientPlayerEntity) {
        if (clientPlayerEntity == null) {
            return;
        }
        clientPlayerEntity.setSprinting(false);
    }

    private static boolean S() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.options != null && minecraftClient.options.sprintKey.isPressed();
    }

    private static float F() {
        return MathHelper.clamp(20.0f / TpsTracker.effective(), 1.0f, 3.0f);
    }

    public static float c(boolean bl, double d2) {
        if (!bl) {
            return 1.0f;
        }
        return Math.min(0.97f + (float)(d2 * (double)0.03f), 1.0f);
    }

    public static long k(double d2) {
        return (long)((5.0 + d2 * 15.0) * 1000000.0);
    }

    private void w(float f2, float f3, boolean bl, boolean bl2) {
        float f4 = Math.max(1.0f, Math.min(f2, f3));
        float f5 = Math.max(f4, Math.max(f2, f3));
        float f6 = bl2 ? f5 : f4 + (float)(Math.random() * (double)(f5 - f4));
        long l5 = (long)(1.0E9f / f6);
        if (bl) {
            l5 = Math.max(50000000L, (long)((float)l5 * f.F()));
        }
        this.v = System.nanoTime() + l5;
    }

    private static boolean B(ClientPlayerEntity clientPlayerEntity, g g10) {
        if (clientPlayerEntity.getMainHandStack().isOf(Items.field_49814) || g10 == com.blacklist.loader.features.combat.f.g.c || !AuraRaycast.canCrit((ClientPlayerEntity)clientPlayerEntity)) {
            return true;
        }
        boolean bl = AuraRaycast.critReady((ClientPlayerEntity)clientPlayerEntity);
        if (g10 == com.blacklist.loader.features.combat.f.g.D) {
            return bl;
        }
        if (bl) {
            return true;
        }
        if (!clientPlayerEntity.isOnGround()) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.options == null || !minecraftClient.options.jumpKey.isPressed();
    }

    private boolean V(ClientPlayerEntity clientPlayerEntity, g g10, boolean bl, boolean bl2) {
        if (g10 == com.blacklist.loader.features.combat.f.g.c || clientPlayerEntity.getMainHandStack().isOf(Items.field_49814)) {
            return false;
        }
        if (f.q(clientPlayerEntity)) {
            return false;
        }
        if (Aura.sprintReset && !clientPlayerEntity.isOnGround()) {
            return true;
        }
        if (!clientPlayerEntity.isOnGround() && clientPlayerEntity.fallDistance > 0.0) {
            return true;
        }
        if (!bl) {
            return !clientPlayerEntity.isOnGround() && clientPlayerEntity.getVelocity().y < 0.0;
        }
        int n2 = f.d(clientPlayerEntity);
        return n2 >= 0 && n2 <= (bl2 ? 1 : 2);
    }

    private static int d(ClientPlayerEntity clientPlayerEntity) {
        if (AuraRaycast.critReady((ClientPlayerEntity)clientPlayerEntity)) {
            return 0;
        }
        double d2 = clientPlayerEntity.getVelocity().y;
        if (clientPlayerEntity.isOnGround()) {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            if (minecraftClient.options == null || !minecraftClient.options.jumpKey.isPressed()) {
                return -1;
            }
            d2 = 0.42;
        }
        double d3 = clientPlayerEntity.fallDistance;
        for (int i2 = 1; i2 <= 8; ++i2) {
            if (!((d2 = (d2 - 0.08) * 0.98) < 0.0) || !((d3 += -d2) > 0.0)) continue;
            return i2;
        }
        return -1;
    }

    private static boolean q(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.isClimbing() || clientPlayerEntity.isTouchingWater() || clientPlayerEntity.isInLava() || clientPlayerEntity.hasVehicle() || clientPlayerEntity.getAbilities().flying || clientPlayerEntity.isGliding() || clientPlayerEntity.hasStatusEffect(StatusEffects.field_5919) || clientPlayerEntity.hasStatusEffect(StatusEffects.field_5902) || clientPlayerEntity.hasStatusEffect(StatusEffects.field_5906);
    }

    private static boolean R(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.isOnGround() && !clientPlayerEntity.isClimbing() && !clientPlayerEntity.isTouchingWater() && !clientPlayerEntity.isInLava() && !clientPlayerEntity.hasVehicle() && !clientPlayerEntity.getAbilities().flying;
    }

    public int s() {
        return this.H;
    }

    public void reset() {
        this.H = 0;
        this.gB = true;
        this.v = 0L;
        this.u = false;
        this.O = 0L;
        this.C = 0L;
        this.E = false;
        this.k = Long.MIN_VALUE;
        Aura.sprintReset = false;
    }

    public static final class i {
        private final LivingEntity f;
        private final Box I;
        private final float c;
        private final float w;
        private final double u;
        private final boolean Y;
        private final g R;
        private final r T;
        private final boolean v;
        private final boolean b;
        private final boolean U;
        private final boolean l;
        private final boolean t;
        private final boolean e;
        private final Runnable g;
        private final boolean k;
        private final boolean m;
        private final boolean a;
        private final boolean K;
        private final float X;
        private final float G;

        public i(LivingEntity livingEntity, Box box, float f2, float f3, double d2, boolean bl, g g10, r r10, boolean bl2, boolean bl3, boolean bl4, boolean bl5, boolean bl6, boolean bl7, Runnable runnable, boolean bl8, boolean bl9, boolean bl10, boolean bl11, float f4, float f5) {
            this.f = livingEntity;
            this.I = box;
            this.c = f2;
            this.w = f3;
            this.u = d2;
            this.Y = bl;
            this.R = g10;
            this.T = r10;
            this.v = bl2;
            this.b = bl3;
            this.U = bl4;
            this.l = bl5;
            this.t = bl6;
            this.e = bl7;
            this.g = runnable;
            this.k = bl8;
            this.m = bl9;
            this.a = bl10;
            this.K = bl11;
            this.X = f4;
            this.G = f5;
        }




        public LivingEntity target() {
            return this.f;
        }

        public Box e() {
            return this.I;
        }

        public float j() {
            return this.c;
        }

        public float Q() {
            return this.w;
        }

        public double F() {
            return this.u;
        }

        public boolean r() {
            return this.Y;
        }

        public g o() {
            return this.R;
        }

        public r K() {
            return this.T;
        }

        public boolean T() {
            return this.v;
        }

        public boolean m() {
            return this.b;
        }

        public boolean V() {
            return this.U;
        }

        public boolean x() {
            return this.l;
        }

        public boolean g() {
            return this.t;
        }

        public boolean q() {
            return this.e;
        }

        public Runnable G() {
            return this.g;
        }

        public boolean U() {
            return this.k;
        }

        public boolean W() {
            return this.m;
        }

        public boolean B() {
            return this.a;
        }

        public boolean N() {
            return this.K;
        }

        public float J() {
            return this.X;
        }

        public float a() {
            return this.G;
        }
    }

    public static enum q {

        V("Attack sent"),
        j("Target lost"),
        z("Eating"),
        B("Out of reach"),
        L("Dropping sprint for crit"),
        J("Charging"),
        x("Lining up"),
        l("Obstructed"),
        a("Jumping for crit"),
        I("Waiting for crit"),
        w("Waiting for sprint report"),
        t("Tick in use");
        public final String v;

        private q(String string2) {
            this.v = string2;
        }

    }

    public static enum g {

        c,
        C,
        D;

    }

    public static enum r {

        E,
        D,
        P;

    }
}

