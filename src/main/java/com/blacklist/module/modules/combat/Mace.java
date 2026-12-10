/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.MaceFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.InteractionController;
import com.blacklist.control.SilentAim;
import com.blacklist.loader.MaceAssist;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class Mace
extends Module {
    private static Mace h;
    private final BooleanSetting p = this.addSetting(Mace.k("auto-swap", "Auto Swap", "Select a mace immediately before a smash hit", true));
    private final ModeSetting O = this.addSetting(Mace.u("pick", "Pick", "Prefer damage or a Wind Burst mace for smash hits", "Damage", "Damage", "Wind Burst"));
    private final BooleanSetting M = this.addSetting(Mace.k("breach-swap", "Breach Swap", "Use a Breach mace for ordinary hits when expected damage improves by 15%. Skipped on Paper servers, which reset the charge on a swap", false));
    private final BooleanSetting k = this.addSetting(Mace.k("swap-back", "Swap Back", "Return to the previous hotbar slot after the attack", true));
    private final BooleanSetting g = this.addSetting(Mace.k("smash-assist", "Smash Assist", "Attack the enemy under the crosshair during a qualifying fall", false));
    private final ModeSetting o = this.addSetting(Mace.u("smash-timing", "Smash Timing", "Delay while the next movement step can still reach the target", "Delayed", "Direct", "Delayed"));
    private final NumberSetting R = this.addSetting(new NumberSetting(this, "min-fall", "Minimum fall distance for automatic smash hits", 3.0, 1.5, 30.0, 0.5){

        @Override
        public String getDisplayName() {
            return "Min Fall";
        }
    });
    private final BooleanSetting T = this.addSetting(Mace.k("mobs", "Mobs", "Allow smash assistance against non-player enemies", false));
    private final BooleanSetting l = this.addSetting(Mace.k("silent-aim", "Silent Aim", "Turn toward a nearby enemy and smash it during a fall while your view stays free", false));
    private final NumberSetting H = this.addSetting(Mace.u("aim-range", "Aim Range", "Distance at which Silent Aim starts turning toward an enemy", 6.0, 3.0, 10.0, 0.5));
    private final NumberSetting N = this.addSetting(Mace.u("turn-speed", "Turn Speed", "Maximum Silent Aim turn in degrees per tick", 60.0, 10.0, 180.0, 5.0));
    private final ModeSetting K = this.addSetting(Mace.u("rotation", "Rotation", "Kill Aura rotation engine that turns the player toward the target; Legit moves most like a hand", "Sloth", "Sloth", "FunTime", "Polar", "Matrix", "Legit"));
    private final BooleanSetting W = this.addSetting(Mace.k("lead-turn", "Lead Turn", "In a fast fall, start turning early enough that the turn finishes before the target is in reach", true));
    private final ModeSetting r = this.addSetting(Mace.u("stun-slam", "Stun Slam", "When a smash target raises a shield, hit it with your best axe to disable the shield, then smash. Same Tick sends both hits at once; Next Tick smashes a tick later, which Grim's experimental packet order check does not flag", "Same Tick", "Same Tick", "Next Tick", "Off"));
    private final ModeSetting d = this.addSetting(Mace.u("range-ring", "Range Ring", "Draw Silent Aim's reach on the ground below you: an enemy standing inside the ring is in range. In Air shows it only while you are off the ground", "In Air", "In Air", "Always", "Off"));
    private final BooleanSetting j = this.addSetting(Mace.k("target-mark", "Target Mark", "Outline the enemy Silent Aim is turning toward and mark where your real facing points; green once that facing is on the enemy", true));
    private final NumberSetting L = this.addSetting(Mace.u("return-speed", "Return Speed", "Most the player turns per tick back to your look after Silent Aim lets go, like a hand. 180 returns at once", 35.0, 10.0, 180.0, 5.0));
    private final SilentAim x = new SilentAim();
    private final MaceAssist.Host B = new MaceAssist.Host(){

        @Override
        public Module module() {
            return Mace.this;
        }

        @Override
        public BooleanSetting autoSwap() {
            return Mace.this.p;
        }

        @Override
        public ModeSetting pick() {
            return Mace.this.O;
        }

        @Override
        public BooleanSetting breachSwap() {
            return Mace.this.M;
        }

        @Override
        public BooleanSetting swapBack() {
            return Mace.this.k;
        }

        @Override
        public BooleanSetting smashAssist() {
            return Mace.this.g;
        }

        @Override
        public ModeSetting smashTiming() {
            return Mace.this.o;
        }

        @Override
        public NumberSetting minFall() {
            return Mace.this.R;
        }

        @Override
        public BooleanSetting mobs() {
            return Mace.this.T;
        }

        @Override
        public BooleanSetting silentAim() {
            return Mace.this.l;
        }

        @Override
        public NumberSetting aimRange() {
            return Mace.this.H;
        }

        @Override
        public NumberSetting turnSpeed() {
            return Mace.this.N;
        }

        @Override
        public ModeSetting rotation() {
            return Mace.this.K;
        }

        @Override
        public BooleanSetting leadTurn() {
            return Mace.this.W;
        }

        @Override
        public ModeSetting stunSlam() {
            return Mace.this.r;
        }

        @Override
        public ModeSetting rangeRing() {
            return Mace.this.d;
        }

        @Override
        public NumberSetting returnSpeed() {
            return Mace.this.L;
        }

        @Override
        public SilentAim returnTurn() {
            return Mace.this.x;
        }

        @Override
        public void status(String string) {
            Mace.this.n = string;
        }
    };
    private static final boolean C;
    private static Supplier<MaceAssist> f;
    private static Supplier<MaceAssist> s;
    private MaceAssist J;
    private MaceAssist m;
    private boolean G;
    private String n = "Waiting";

    public Mace() {
        super("Mace", "Switches to your mace for smash hits. It can also help you land smashes and use Silent Aim", Category.COMBAT, -1);
        h = this;
        this.O.visibleWhen(this.p::getValue);
        this.M.visibleWhen(this.p::getValue);
        this.k.visibleWhen(() -> (Boolean)this.p.getValue() != false || this.s());
        this.o.visibleWhen(this::s);
        this.R.visibleWhen(this::s);
        this.T.visibleWhen(this::s);
        this.H.visibleWhen(this.l::getValue);
        this.W.visibleWhen(this.l::getValue);
        this.N.visibleWhen(this.l::getValue);
        this.K.visibleWhen(this.l::getValue);
        this.d.visibleWhen(this.l::getValue);
        this.j.visibleWhen(this.l::getValue);
        this.L.visibleWhen(this.l::getValue);
        this.l.onChange(bl -> this.Q());
    }

    public static Mace getInstance() {
        return h;
    }

    public SilentAim returnTurn() {
        return this.x;
    }

    public double returnSpeed() {
        return (Double)this.L.getValue();
    }

    @Override
    public String getDisplayName() {
        return "Auto Mace";
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    private boolean s() {
        return (Boolean)this.g.getValue() != false || (Boolean)this.l.getValue() != false;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT);
    }

    @Override
    public String getStatus() {
        return this.n;
    }

    @Override
    public void onEnable() {
        this.G = false;
        if (this.A() == null) {
            this.n = "Waiting for the feature to load";
        }
        BlacklistLog.info("Mace", "Active; autoSwap={}, smashAssist={}, silentAim={}, timing={}, minFall={}, stunSlam={}, leadTurn={}, rangeRing={}, targetMark={}, returnSpeed={}", this.p.getValue(), this.g.getValue(), this.l.getValue(), this.o.getValue(), this.R.getValue(), this.r.getValue(), this.W.getValue(), this.d.getValue(), this.j.getValue(), ((Double)this.L.getValue()).intValue());
    }

    @Override
    public void onDisable() {
        MaceAssist maceAssist = this.g();
        if (maceAssist != null) {
            maceAssist.disable();
        }
        this.G = false;
        this.n = "Waiting";
        BlacklistLog.debug("Mace", "Disabled or context suspended; hotbar, view and sprint ownership released", new Object[0]);
    }

    public static void beforeInputTick() {
        Mace mace = h;
        if (mace == null || !mace.isRuntimeActive()) {
            return;
        }
        MaceAssist maceAssist = mace.A();
        if (maceAssist != null) {
            maceAssist.beforeInput();
        }
    }

    public void beforeAttack(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        if (!this.isRuntimeActive()) {
            return;
        }
        MaceAssist maceAssist = this.A();
        if (maceAssist != null) {
            maceAssist.beforeAttack(clientPlayerEntity, entity);
        }
    }

    public boolean claimsStunSlam(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        if (!this.isRuntimeActive() || this.r.is("Off")) {
            return false;
        }
        MaceAssist maceAssist = this.A();
        return maceAssist != null && maceAssist.claimsStunSlam(clientPlayerEntity, entity);
    }

    public void afterAttack(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        if (!this.isRuntimeActive()) {
            return;
        }
        MaceAssist maceAssist = this.A();
        if (maceAssist != null) {
            maceAssist.afterAttack(clientPlayerEntity, entity);
        }
    }

    public boolean prefersWindBurst() {
        return this.O.is("Wind Burst");
    }

    public String stunSlamMode() {
        return (String)this.r.getValue();
    }

    @Override
    public void onTick() {
        MaceAssist maceAssist = this.A();
        if (maceAssist == null) {
            this.n = "Waiting for the feature to load";
            return;
        }
        maceAssist.tick();
    }

    public double ringRange(ClientPlayerEntity clientPlayerEntity) {
        if (!this.isRuntimeActive() || !((Boolean)this.l.getValue()).booleanValue() || clientPlayerEntity == null || this.d.is("Off") || this.d.is("In Air") && clientPlayerEntity.isOnGround()) {
            return 0.0;
        }
        MaceAssist maceAssist = this.A();
        return maceAssist == null ? 0.0 : maceAssist.ringRange(clientPlayerEntity);
    }

    public double ringRadius(double d, double d2, double d3) {
        MaceAssist maceAssist = this.A();
        return maceAssist == null ? 0.0 : maceAssist.ringRadius(d, d2, d3);
    }

    public LivingEntity markedTarget() {
        return (Boolean)this.j.getValue() != false && this.wantsView() ? this.d() : null;
    }

    private LivingEntity d() {
        MaceAssist maceAssist = this.g();
        return maceAssist == null ? null : maceAssist.aimTarget();
    }

    private void Q() {
        MaceAssist maceAssist = this.g();
        if (maceAssist != null) {
            maceAssist.releaseAim();
        }
    }

    public float renderBodyYaw(float f, float f2) {
        return this.wantsView() ? Aura.followHead(f, f2, 35.0f, 0.25f) : f;
    }

    public boolean wantsView() {
        if (!this.isRuntimeActive() || !((Boolean)this.l.getValue()).booleanValue()) {
            return false;
        }
        LivingEntity livingEntity = this.d();
        return livingEntity != null && livingEntity.isAlive() && !livingEntity.isRemoved() && InteractionController.sessionAllowed(this);
    }

    public void noteSmash() {
        MaceAssist maceAssist = this.A();
        if (maceAssist != null) {
            maceAssist.noteSmash();
        }
    }

    public boolean smashReady(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        MaceAssist maceAssist = this.A();
        return maceAssist != null && maceAssist.smashReady(clientPlayerEntity, livingEntity);
    }

    public boolean holdsSmash(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        MaceAssist maceAssist = this.A();
        return maceAssist != null && maceAssist.holdsSmash(clientPlayerEntity, livingEntity);
    }

    public static boolean suppressSprint() {
        Mace mace = h;
        if (mace == null || !mace.isRuntimeActive() || !mace.s()) {
            return false;
        }
        MinecraftClient minecraftClient = Mace.getMc();
        if (minecraftClient.player == null) {
            return false;
        }
        if (CameraState.owner() == CameraState.Owner.MACE) {
            return true;
        }
        MaceAssist maceAssist = mace.g();
        return maceAssist != null && maceAssist.sprintHeld(minecraftClient);
    }

    public static PlayerInput assistInput(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        Mace mace = h;
        if (mace == null || !mace.isRuntimeActive() || clientPlayerEntity == null || clientPlayerEntity != Mace.getMc().player || CameraState.owner() != CameraState.Owner.MACE) {
            return playerInput;
        }
        if (clientPlayerEntity.isSprinting()) {
            clientPlayerEntity.setSprinting(false);
            BlacklistLog.debug("Mace", "Silent Aim lock released sprint", new Object[0]);
        }
        return CombatPortSupport.withoutSprint(playerInput);
    }

    private MaceAssist A() {
        MaceAssist maceAssist;
        if (C) {
            maceAssist = f == null ? null : f.get();
        } else {
            if (this.J == null) {
                this.J = null;
            }
            maceAssist = this.J;
        }
        if (maceAssist != this.m) {
            this.m = maceAssist;
            this.G = false;
            if (maceAssist != null) {
                maceAssist.attach(this.B);
            }
        }
        if (maceAssist != null && !this.G && this.isRuntimeActive()) {
            this.G = true;
            maceAssist.enable();
        }
        return maceAssist;
    }

    private MaceAssist g() {
        MaceAssist maceAssist = C ? (s == null ? null : s.get()) : this.J;
        return maceAssist != null && maceAssist == this.m ? maceAssist : null;
    }

    public static void useStreamedAssist(Supplier<MaceAssist> supplier, Supplier<MaceAssist> supplier2) {
        if (!C) {
            throw new IllegalStateException("The streamed Mace host requires its bootstrap marker");
        }
        f = Objects.requireNonNull(supplier);
        s = Objects.requireNonNull(supplier2);
    }

    private static BooleanSetting k(String string, final String string2, String string3, boolean bl) {
        return new BooleanSetting(string, string3, bl){

            @Override
            public String getDisplayName() {
                return string2;
            }
        };
    }

    private static NumberSetting u(String string, final String string2, String string3, double d, double d2, double d3, double d4) {
        return new NumberSetting(string, string3, d, d2, d3, d4){

            @Override
            public String getDisplayName() {
                return string2;
            }
        };
    }

    private static ModeSetting u(String string, final String string2, String string3, String string4, String ... stringArray) {
        return new ModeSetting(string, string3, string4, stringArray){

            @Override
            public String getDisplayName() {
                return string2;
            }
        };
    }

    static {
        C = Mace.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

