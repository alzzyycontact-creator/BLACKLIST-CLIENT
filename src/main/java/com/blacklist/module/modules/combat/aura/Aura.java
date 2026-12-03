/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.AuraFactory
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.item.BlockItem
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec2f
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.option.GameOptions
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.input.Input
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.combat.aura;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.CombatServices;
import com.blacklist.control.ControlServices;
import com.blacklist.control.CriticalHitEligibility;
import com.blacklist.control.InputBinding;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.loader.AuraControl;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.AutoAnchor;
import com.blacklist.module.modules.combat.AutoTrap;
import com.blacklist.module.modules.combat.AutoWeb;
import com.blacklist.module.modules.combat.aura.AuraRaycast;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.RotationMath;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayerEntity;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class Aura
extends Module {
    private static Aura Jg;
    public static volatile boolean sprintReset;
    private final ModeSetting g = (ModeSetting)this.addSetting(new ModeSetting("Activation", "Toggle acts until you switch it off; Hold only acts while the module shortcut is held", "Toggle", "Toggle", "Hold")).label("Keybind Mode");
    private final ModeSetting J2 = this.addSetting(new ModeSetting(this, "Rotation", "Rotation engine that turns the player toward the aim point", "Sloth", new String[]{"Sloth", "FunTime", "Polar", "Matrix", "Legit"}){

        @Override
        public void setValue(String string) {
            super.setValue(Aura.z(string));
        }

        @Override
        public boolean acceptsValue(String string) {
            return super.acceptsValue(Aura.z(string));
        }
    });
    private final ModeSetting u = this.addSetting(new ModeSetting(this, "Aura Mode", "Blatant aims and swings on every chance; Normal waits until the attack is about to land", "Normal", new String[]{"Blatant", "Normal"}){

        @Override
        public void setValue(String string) {
            super.setValue(Aura.e(string));
        }

        @Override
        public boolean acceptsValue(String string) {
            return super.acceptsValue(Aura.e(string));
        }
    });
    private final ModeSetting Js = this.addSetting(new ModeSetting(this, "Combat Version", "1.9+ waits for the attack charge; 1.8 clicks at the CPS range", "1.9", new String[]{"1.9", "1.8"}){

        @Override
        public void setValue(String string) {
            super.setValue("1.9+".equals(string) ? "1.9" : string);
        }

        @Override
        public boolean acceptsValue(String string) {
            return "1.9+".equals(string) || super.acceptsValue(string);
        }

        @Override
        public String getModeLabel(String string) {
            return "1.9".equals(string) ? "1.9+" : string;
        }

        @Override
        public String getValueAsString() {
            return this.getModeLabel((String)this.getValue());
        }
    });
    private final NumberSetting K = this.addSetting(new NumberSetting("Attack Range", "Maximum distance to the target box for an attack", 3.0, 2.0, 6.0, 0.1));
    private final NumberSetting JU = this.addSetting(new NumberSetting("Aim Range", "Extra distance beyond Attack Range where targets are tracked", 1.5, 0.0, 9.0, 0.1));
    private final NumberSetting h = this.addSetting(new NumberSetting("FOV", "Field of view around your camera for new targets", 360.0, 30.0, 360.0, 5.0));
    private final BooleanSetting b = this.addSetting(new BooleanSetting("Players", "Target players", true));
    private final BooleanSetting c = this.addSetting(new BooleanSetting("Mobs", "Target hostile and neutral mobs", true));
    private final BooleanSetting J5 = this.addSetting(new BooleanSetting("Animals", "Target animals", false));
    private final BooleanSetting Jr = this.addSetting(new BooleanSetting("Invisibles", "Target invisible players", true));
    private final BooleanSetting J8 = this.addSetting(new BooleanSetting("Naked Players", "Target players without armor", true));
    private final ModeSetting N = this.addSetting(new ModeSetting("Criticals", "Adaptive lands criticals when available; Always waits for a falling hit; None ignores them", "Adaptive", "Adaptive", "Always", "None"));
    private final ModeSetting JS = this.addSetting(new ModeSetting("Aim Point", "Where on the target box to aim", "Nearest", "Nearest", "Center", "Multipoint", "Head", "Body"));
    private final BooleanSetting C = this.addSetting(new BooleanSetting("Predict", "Lead moving targets", false));
    private final NumberSetting B = this.addSetting(new NumberSetting("Predict Value", "Ticks of target motion to lead", 1.0, 0.0, 4.0, 0.1));
    private final NumberSetting f = this.addSetting(new NumberSetting("Reach Buffer", "Distance subtracted from Attack Range as a safety margin", 0.2, 0.0, 1.0, 0.05));
    private final BooleanSetting J_ = this.addSetting(new BooleanSetting("Rotation ETA", "Retained from the reference, which never reads it; it has no effect", true));
    private final BooleanSetting Ji = this.addSetting(new BooleanSetting("Entity Raycast", "Attack whichever valid entity the final aim ray actually hits", true));
    private final BooleanSetting JF = this.addSetting(new BooleanSetting("Dynamic Safe Reach", "Shorten reach while the gap to the target is changing quickly, scaled by ping", true));
    private final BooleanSetting Q = this.addSetting(new BooleanSetting("Predict Criticals", "Start the sprint reset a tick or two before the jump arc falls", true));
    private final BooleanSetting l = this.addSetting(new BooleanSetting("Randomize Timing", "Attack at a randomized charge between 97 and 100 percent", true));
    private final ModeSetting o = this.addSetting(new ModeSetting("Sprint Mode", "Legit drops sprint a tick before criticals; Keep Sprint keeps it held; None leaves sprint alone", "Legit", "Legit", "Keep Sprint", "None"));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Through Walls", "Select and attack targets behind blocks", false));
    private final BooleanSetting w = this.addSetting(new BooleanSetting("Wall Bypass", "Through-wall attacks that first send break start/abort actions for blocks along the line of sight", false));
    private final BooleanSetting JL = this.addSetting(new BooleanSetting("Shield Breaker", "Swap to your best hotbar axe for hits on a raised shield, then back next tick", true));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Shield Unpress", "Lower your own shield right before attacking", false));
    private final BooleanSetting m = this.addSetting(new BooleanSetting("Raycast", "Require a block-free line to the target for each attack", true));
    private final BooleanSetting n = this.addSetting(new BooleanSetting("TPS Sync", "Scale timing and prediction to the measured server TPS", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Eating", "Do not attack while eating or drinking", true));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Breaking", "Do not attack while mining", false));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Placing", "Do not attack while placing blocks", false));
    private final BooleanSetting i = this.addSetting(new BooleanSetting("In Inventory", "Do not attack with a screen open", false));
    private final BooleanSetting v = this.addSetting(new BooleanSetting("In Lava", "Do not attack while in lava", false));
    private final BooleanSetting U = this.addSetting(new BooleanSetting("In Web", "Do not attack while in cobweb", false));
    private final BooleanSetting t = this.addSetting(new BooleanSetting("In Water", "Do not attack while in water", false));
    private final ModeSetting J = this.addSetting(new ModeSetting("Movement Reference", "Target follows combat facing; Camera uses Move Fix to follow your view", "Target", "Target", "Camera"));
    private final ModeSetting d = this.addSetting(new ModeSetting("Move Fix", "Silent and Free steer your keys toward the camera direction; Targeted walks at the target on W; None moves exactly with the camera", "Silent", "Silent", "Targeted", "Free", "None"));
    private final NumberSetting S = this.addSetting(new NumberSetting("Min CPS", "Lowest 1.8 clicks per second", 8.0, 4.0, 16.0, 0.5));
    private final NumberSetting T = this.addSetting(new NumberSetting("Max CPS", "Highest 1.8 clicks per second", 11.0, 4.0, 16.0, 0.5));
    private final BooleanSetting JJ = this.addSetting(new BooleanSetting("Auto Jump", "Jump to set up criticals", false));
    private final BooleanSetting W = this.addSetting(new BooleanSetting(this, "Smart Aim Visibility", "Move the aim point to the nearest visible part of the target", true){

        @Override
        public String getDisplayName() {
            return "Smart Aim (Visibility)";
        }
    });
    private final BooleanSetting Jo = this.addSetting(new BooleanSetting("Focus Target", "Keep the current target while it stays valid", true));
    private final ModeSetting Jh = this.addSetting(new ModeSetting("Sort Mode", "Order for choosing a new target", "Distance", "Distance", "Health", "FOV", "Armor"));
    private final BooleanSetting H = this.addSetting(new BooleanSetting("Deliberate Miss", "Occasionally swing just past the target", false));
    private final NumberSetting J1 = this.addSetting(new NumberSetting("Miss Threshold", "Average hits between deliberate misses", 28.0, 10.0, 80.0, 1.0));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("FOV Cone", "Show the attack range arc on the ground", true));
    private final NumberSetting G = this.addSetting(new NumberSetting("Indicator Width", "Thickness of FOV range lines", 3.5, 1.0, 6.0, 0.5));
    private final BooleanSetting J7 = this.addSetting(new BooleanSetting("Visible Lines", "Keep FOV lines visible over terrain and entities", false));
    private final BooleanSetting z = this.addSetting(new BooleanSetting("Hit Zone", "Terrain positioning guide around the current target", true));
    private final NumberSetting x = this.addSetting(new NumberSetting("Zone Width", "Ground boundary stroke width", 2.0, 1.0, 6.0, 0.5));
    private final NumberSetting O = this.addSetting(new NumberSetting("Zone Opacity", "Ground guide opacity", 0.65, 0.05, 1.0, 0.05));
    private final BooleanSetting L = this.addSetting(new BooleanSetting("Zone Fill", "Faint fill on supported collision surfaces", false));
    private final BooleanSetting JZ = this.addSetting(new BooleanSetting("Zone Bloom", "Soft glow through the shared visual effects", true));
    private final BooleanSetting R = this.addSetting(new BooleanSetting("Zone Motion", "Traveling highlights along the terrain boundary", true));
    private final AuraControl.Settings JI = new AuraControl.Settings(this.J2, this.u, this.Js, this.K, this.JU, this.h, this.b, this.c, this.J5, this.Jr, this.J8, this.N, this.JS, this.C, this.B, this.Ji, this.JF, this.Q, this.l, this.o, this.p, this.w, this.JL, this.M, this.m, this.n, this.Y, this.S, this.T, this.JJ, this.W, this.Jo, this.Jh, this.H, this.J1);
    private static final boolean r;
    private static Supplier<AuraControl> P;
    private static Supplier<AuraControl> Jj;
    private AuraControl k;
    private AuraControl JT;
    private String j = "Idle";
    private int Jy;
    private int s = Integer.MIN_VALUE;

    public Aura() {
        super("Aura", "Attacks entities near you", Category.COMBAT, -1);
        Jg = this;
        this.B.visibleWhen(this.C::getValue);
        this.d.visibleWhen(() -> this.J.is("Camera"));
        this.Q.visibleWhen(() -> !this.N.is("None"));
        this.l.visibleWhen(() -> !this.x());
        this.S.visibleWhen(this::x);
        this.T.visibleWhen(this::x);
        this.J1.visibleWhen(this.H::getValue);
        this.G.visibleWhen(this.F::getValue);
        this.J7.visibleWhen(this.F::getValue);
        this.x.visibleWhen(this.z::getValue);
        this.O.visibleWhen(this.z::getValue);
        this.L.visibleWhen(this.z::getValue);
        this.JZ.visibleWhen(this.z::getValue);
        this.R.visibleWhen(this.z::getValue);
        this.J2.onChange(string -> this.L("Rotation engine: " + string));
    }

    public static Aura getInstance() {
        return Jg;
    }

    @Override
    public String getDisplayName() {
        return "Kill Aura";
    }

    public boolean isHoldMode() {
        return this.g.is("Hold");
    }

    @Override
    public ModeSetting keybindMode() {
        return this.g;
    }

    @Override
    public void toggle() {
        if (this.isHoldMode() && mc != null && Aura.mc.inGameHud != null && Aura.mc.currentScreen == null) {
            this.setEnabled(true);
        } else {
            super.toggle();
        }
    }

    private boolean r() {
        if (!this.isHoldMode()) {
            return true;
        }
        int n = this.getKeyBind();
        if (!InputBinding.bound(n) || mc.getWindow() == null) {
            return false;
        }
        if (Aura.mc.currentScreen != null || !mc.isWindowFocused()) {
            return false;
        }
        return InputBinding.down(mc.getWindow().getHandle(), n);
    }

    private static String e(String string) {
        if ("Balanced".equalsIgnoreCase(string) || "Balant".equalsIgnoreCase(string)) {
            return "Blatant";
        }
        if ("Legit".equalsIgnoreCase(string)) {
            return "Normal";
        }
        return string;
    }

    private static String z(String string) {
        if ("TEST".equalsIgnoreCase(string)) {
            return "Legit";
        }
        return "HolyWorld".equals(string) || "Neuro".equals(string) || "Smooth".equals(string) ? "Sloth" : string;
    }

    @Override
    public boolean allowsScreenInteractions() {
        return (Boolean)this.i.getValue() == false;
    }

    @Override
    public Module.TickPhase getTickPhase() {
        return Module.TickPhase.INTENT;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.VANILLA_INPUT, NetworkImpact.SERVER_STATE_MODIFYING);
    }

    public List<Setting<?>> rotationSettings() {
        return List.of(this.J2, this.u, this.J, this.d, this.JS, this.C, this.B, this.W, this.J_);
    }

    public List<Setting<?>> attackSettings() {
        return List.of(this.Js, this.K, this.JU, this.f, this.JF, this.N, this.Q, this.o, this.JJ, this.l, this.S, this.T, this.Ji, this.H, this.J1);
    }

    public List<Setting<?>> targetChoices() {
        return List.of(this.b, this.c, this.J5, this.Jr, this.J8);
    }

    public List<Setting<?>> selectionSettings() {
        return List.of(this.h, this.Jh, this.Jo);
    }

    public List<Setting<?>> utilitySettings() {
        return List.of(this.p, this.w, this.JL, this.M, this.m, this.n);
    }

    public List<Setting<?>> pauseSettings() {
        return List.of(this.Y, this.D, this.A, this.i, this.v, this.U, this.t);
    }

    public List<Setting<?>> indicatorSettings() {
        return List.of(this.F, this.G, this.J7, this.z, this.x, this.O, this.L, this.JZ, this.R);
    }

    @Override
    public void onEnable() {
        this.Jy = 3;
        this.s = Integer.MIN_VALUE;
        AuraControl auraControl = this.u();
        if (auraControl != null) {
            auraControl.enable(this);
        }
        this.JT = auraControl;
        sprintReset = false;
        this.j = "Idle";
        BlacklistLog.info("Aura", "Movement: Reference=" + (String)this.J.getValue() + "; Move Fix=" + (String)this.d.getValue() + "; vanilla sprint eligibility; attacks wait for matching sprint reports", new Object[0]);
    }

    @Override
    public void onDisable() {
        AuraControl auraControl = this.u();
        if (auraControl != null) {
            auraControl.disable(this);
        } else {
            this.i();
        }
        this.j = "Idle";
    }

    @Override
    public void onTick() {
        AuraControl auraControl = this.f();
        if (auraControl == null) {
            this.i();
            this.j = "Waiting for the feature to load";
            return;
        }
        auraControl.returnShieldSlot();
        if (!this.isInGame()) {
            return;
        }
        if (!this.r()) {
            auraControl.pause(this, "Hold released");
            return;
        }
        if (!InteractionController.allowed(this) || Aura.mc.player.isSpectator() || !Aura.mc.player.isAlive()) {
            auraControl.pause(this, "Interaction unavailable");
            return;
        }
        auraControl.tick(this, this.JI, this.E());
    }

    private void i() {
        sprintReset = false;
        CameraState.release(CameraState.Owner.AURA);
    }

    private AuraControl f() {
        AuraControl auraControl;
        if (!r) {
            return this.s();
        }
        AuraControl auraControl2 = auraControl = P == null ? null : P.get();
        if (auraControl != null && auraControl != this.JT) {
            this.JT = auraControl;
            auraControl.enable(this);
        }
        return auraControl;
    }

    private AuraControl u() {
        return r ? (Jj == null ? null : Jj.get()) : this.s();
    }

    private AuraControl s() {
        if (this.k == null) {
            this.k = null;
        }
        return this.k;
    }

    public static void useStreamedControl(Supplier<AuraControl> supplier, Supplier<AuraControl> supplier2) {
        if (!r) {
            throw new IllegalStateException("The streamed Aura host requires its bootstrap marker");
        }
        P = Objects.requireNonNull(supplier);
        Jj = Objects.requireNonNull(supplier2);
    }

    private LivingEntity I() {
        AuraControl auraControl = this.u();
        return auraControl == null ? null : auraControl.target();
    }

    public double meleeReach(LivingEntity livingEntity) {
        AuraControl auraControl = this.u();
        return auraControl == null ? Math.max(0.0, this.getRange()) : auraControl.meleeReach(this, this.JI, livingEntity);
    }

    public static double closingSpeed(double d, double d2, double d3, double d4, double d5, double d6) {
        double d7 = d * d + d2 * d2;
        if (d7 <= 1.0E-6) {
            return 0.0;
        }
        double d8 = 1.0 / Math.sqrt(d7);
        return Math.abs((d5 - d3) * d * d8 + (d6 - d4) * d2 * d8);
    }

    public static double safeReachAllowance(double d, double d2, boolean bl) {
        double d3 = d * d2 * (bl ? 0.15 : 0.4);
        return MathHelper.clamp((double)d3, (double)0.0, (double)(bl ? 0.08 : 0.25));
    }

    private boolean x() {
        return this.Js.is("1.8");
    }

    private String E() {
        if (Aura.mc.player == null || Aura.mc.world == null) {
            return "no world";
        }
        AutoTrap autoTrap = AutoTrap.getInstance();
        AutoWeb autoWeb = ControlServices.module(AutoWeb.class);
        if (autoTrap != null && autoTrap.isRuntimeActive() && PlacementControl.placing(autoTrap)) {
            return "AutoTrap placing";
        }
        if (autoWeb != null && autoWeb.isRuntimeActive() && PlacementControl.placing(autoWeb)) {
            return "AutoWeb placing";
        }
        AutoAnchor autoAnchor = AutoAnchor.getInstance();
        if (autoAnchor != null && autoAnchor.isRuntimeActive() && PlacementControl.placing(autoAnchor)) {
            return "AutoAnchor placing";
        }
        if (((Boolean)this.Y.getValue()).booleanValue() && AuraRaycast.eating()) {
            return "eating";
        }
        if (((Boolean)this.D.getValue()).booleanValue() && this.y()) {
            return "mining";
        }
        if (((Boolean)this.A.getValue()).booleanValue() && this.I2()) {
            return "placing";
        }
        if (((Boolean)this.i.getValue()).booleanValue() && Aura.mc.currentScreen != null) {
            return "screen open";
        }
        if (((Boolean)this.v.getValue()).booleanValue() && Aura.mc.player.isInLava()) {
            return "in lava";
        }
        if (((Boolean)this.U.getValue()).booleanValue() && AuraRaycast.inWeb()) {
            return "in web";
        }
        return (Boolean)this.t.getValue() != false && (Aura.mc.player.isTouchingWater() || Aura.mc.player.isSubmergedInWater()) ? "in water" : null;
    }

    private boolean y() {
        if (Aura.mc.interactionManager != null && Aura.mc.interactionManager.isBreakingBlock()) {
            return true;
        }
        return Aura.mc.options != null && Aura.mc.options.attackKey.isPressed() && Aura.mc.crosshairTarget != null && Aura.mc.crosshairTarget.getType() == HitResult.Type.field_1332;
    }

    private boolean I2() {
        if (Aura.mc.options == null || !Aura.mc.options.useKey.isPressed()) {
            return false;
        }
        return Aura.mc.player.getMainHandStack().getItem() instanceof BlockItem || Aura.mc.player.getOffHandStack().getItem() instanceof BlockItem;
    }

    private static AuraRotation v(ClientPlayerEntity clientPlayerEntity) {
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)clientPlayerEntity;
        return new AuraRotation(combatLocalPlayerAccessor.blacklistYRotLast(), combatLocalPlayerAccessor.blacklistXRotLast());
    }

    public boolean wantsView() {
        return this.isRuntimeActive() && this.I() != null && InteractionController.sessionAllowed(this);
    }

    public boolean viewRelativeMovement() {
        return this.wantsView() && this.J.is("Camera") && this.d.is("None") && CameraState.owner() == CameraState.Owner.AURA;
    }

    public static PlayerInput assistInput(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput) {
        LivingEntity livingEntity;
        Aura aura = Jg;
        AuraControl auraControl = aura == null ? null : aura.u();
        LivingEntity livingEntity2 = livingEntity = auraControl == null ? null : auraControl.target();
        if (aura == null || !aura.isRuntimeActive() || livingEntity == null || clientPlayerEntity == null) {
            return playerInput;
        }
        float f = playerInput.comp_3159() == playerInput.comp_3160() ? 0.0f : (playerInput.comp_3159() ? 1.0f : -1.0f);
        boolean bl = playerInput.comp_3165();
        if (auraControl.resetting(clientPlayerEntity)) {
            bl = false;
        } else if (aura.o.is("Keep Sprint") && f > 0.0f && !playerInput.sneak() && !clientPlayerEntity.horizontalCollision && !clientPlayerEntity.isTouchingWater() && !clientPlayerEntity.isSubmergedInWater()) {
            bl = true;
        } else if (aura.o.is("Legit") && (playerInput.comp_3165() || Aura.getMc().options != null && Aura.getMc().options.sprintKey.isPressed()) && f > 0.0f && !playerInput.sneak() && !clientPlayerEntity.horizontalCollision) {
            bl = true;
        }
        PlayerInput playerInput2 = new PlayerInput(playerInput.comp_3159(), playerInput.comp_3160(), playerInput.comp_3161(), playerInput.comp_3162(), playerInput.comp_3163(), playerInput.sneak(), bl);
        if (CameraState.owner() == CameraState.Owner.AURA) {
            double d = livingEntity.getX() - clientPlayerEntity.getX();
            double d2 = livingEntity.getZ() - clientPlayerEntity.getZ();
            double d3 = MathHelper.wrapDegrees((double)(Math.toDegrees(Math.atan2(d2, d)) - 90.0));
            playerInput2 = aura.correctMovement(clientPlayerEntity.input, playerInput2, clientPlayerEntity.getYaw(), aura.J.is("Camera") ? Aura.viewYaw() : clientPlayerEntity.getYaw(), d3);
        }
        return playerInput2;
    }

    public PlayerInput correctMovement(Input input2, PlayerInput playerInput, float f, float f2, double d) {
        float f3;
        float f4;
        if (this.J.is("Target") || this.d.is("None")) {
            return playerInput;
        }
        float f5 = playerInput.comp_3159() == playerInput.comp_3160() ? 0.0f : (f4 = playerInput.comp_3159() ? 1.0f : -1.0f);
        float f6 = playerInput.comp_3161() == playerInput.comp_3162() ? 0.0f : (f3 = playerInput.comp_3161() ? 1.0f : -1.0f);
        if (f4 == 0.0f && f3 == 0.0f) {
            return playerInput;
        }
        double d2 = this.d.is("Targeted") && f4 > 0.0f && f3 == 0.0f ? d : MathHelper.wrapDegrees((double)Math.toDegrees(Aura.keyDirection(f2, f4, f3)));
        float[] fArray = Aura.correctedKeys(d2, f);
        input2.movementVector = new Vec2f(fArray[1], fArray[0]).normalize();
        return new PlayerInput(fArray[0] > 0.0f, fArray[0] < 0.0f, fArray[1] > 0.0f, fArray[1] < 0.0f, playerInput.comp_3163(), playerInput.sneak(), playerInput.comp_3165());
    }

    public static double keyDirection(float f, float f2, float f3) {
        if (f2 < 0.0f) {
            f += 180.0f;
        }
        float f4 = 1.0f;
        if (f2 < 0.0f) {
            f4 = -0.5f;
        }
        if (f2 > 0.0f) {
            f4 = 0.5f;
        }
        if (f3 > 0.0f) {
            f -= 90.0f * f4;
        }
        if (f3 < 0.0f) {
            f += 90.0f * f4;
        }
        return Math.toRadians(f);
    }

    public static float[] correctedKeys(double d, float f) {
        double d2 = MathHelper.wrapDegrees((double)(d - (double)f));
        if (d2 >= -22.5 && d2 <= 22.5) {
            return new float[]{1.0f, 0.0f};
        }
        if (d2 > 22.5 && d2 <= 67.5) {
            return new float[]{1.0f, -1.0f};
        }
        if (d2 > 67.5 && d2 <= 112.5) {
            return new float[]{0.0f, -1.0f};
        }
        if (d2 > 112.5 && d2 <= 157.5) {
            return new float[]{-1.0f, -1.0f};
        }
        if (d2 > 157.5 || d2 <= -157.5) {
            return new float[]{-1.0f, 0.0f};
        }
        if (d2 < -22.5 && d2 >= -67.5) {
            return new float[]{1.0f, 1.0f};
        }
        if (d2 < -67.5 && d2 >= -112.5) {
            return new float[]{0.0f, 1.0f};
        }
        return new float[]{-1.0f, 1.0f};
    }

    public static boolean blocksUse() {
        Aura aura = Jg;
        if (aura == null || !aura.isRuntimeActive() || !((Boolean)aura.M.getValue()).booleanValue() || Aura.G() == null) {
            return false;
        }
        AuraControl auraControl = aura.u();
        return auraControl != null && auraControl.blocksUse();
    }

    public float renderBodyYaw(float f, float f2) {
        if (!this.wantsView()) {
            return f;
        }
        if (this.w()) {
            float f3 = MathHelper.wrapDegrees((float)(Aura.viewYaw() - f));
            return Math.abs(f3) > 0.5f ? f + f3 * 0.45f : Aura.viewYaw();
        }
        boolean bl = this.u.is("Normal");
        return Aura.followHead(f, f2, bl ? 35.0f : 50.0f, bl ? 0.25f : 0.3f);
    }

    public static float followHead(float f, float f2, float f3, float f4) {
        float f5 = MathHelper.wrapDegrees((float)(f2 - f));
        if (Math.abs(f5) <= f3) {
            return f;
        }
        float f6 = f5 < 0.0f ? f2 + f3 : f2 - f3;
        return f + MathHelper.wrapDegrees((float)(f6 - f)) * f4;
    }

    private boolean w() {
        ClientPlayerEntity clientPlayerEntity = Aura.G();
        LivingEntity livingEntity = this.I();
        if (!this.J.is("Camera") || !this.d.is("Targeted") || clientPlayerEntity == null || clientPlayerEntity.input == null || livingEntity == null) {
            return false;
        }
        Vec2f vec2f = clientPlayerEntity.input.getMovementInput();
        if (vec2f.y <= 0.0f || Math.abs(vec2f.x) > 0.05f) {
            return false;
        }
        float f = MathHelper.wrapDegrees((float)((float)Math.toDegrees(Math.atan2(livingEntity.getZ() - clientPlayerEntity.getZ(), livingEntity.getX() - clientPlayerEntity.getX())) - 90.0f));
        return Math.abs(MathHelper.wrapDegrees((float)(f - Aura.viewYaw()))) <= 15.0f;
    }

    private static ClientPlayerEntity G() {
        return Aura.getMc().player;
    }

    public static boolean suppressSprint() {
        Aura aura = Jg;
        return aura != null && aura.isRuntimeActive() && sprintReset;
    }

    public static float viewYaw() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (Aura.p()) {
            return CameraState.releaseLook(CameraState.yaw(), CameraState.pitch(), minecraftClient.options.getPerspective().isFrontView())[0];
        }
        return minecraftClient.player.getYaw();
    }

    private static boolean p() {
        CameraState.Owner owner = CameraState.owner();
        return owner == CameraState.Owner.AURA || owner == CameraState.Owner.MACE || owner == CameraState.Owner.RETURN;
    }

    public static float viewPitch() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (Aura.p()) {
            return CameraState.releaseLook(CameraState.yaw(), CameraState.pitch(), minecraftClient.options.getPerspective().isFrontView())[1];
        }
        return minecraftClient.player.getPitch();
    }

    public static Vec3d viewVector() {
        return RotationMath.direction(Aura.viewYaw(), Aura.viewPitch());
    }

    public double meleeRange() {
        return (Double)this.K.getValue();
    }

    public LivingEntity getTarget() {
        return this.isRuntimeActive() ? this.I() : null;
    }

    public double getFov() {
        return (Double)this.h.getValue();
    }

    public double getRange() {
        return InteractionController.effectiveRange(this.S());
    }

    private double S() {
        return Math.max(0.0, (Double)this.K.getValue() - (Double)this.f.getValue());
    }

    public double indicatorRange() {
        double d;
        LivingEntity livingEntity = this.getTarget();
        AuraControl auraControl = this.u();
        double d2 = d = auraControl == null ? Double.NaN : auraControl.indicatorReach(livingEntity);
        if (livingEntity != null && Double.isFinite(d)) {
            return d;
        }
        return this.getRange();
    }

    public boolean showFovCone() {
        return this.isOperational() && this.isInGame() && Aura.mc.currentScreen == null && (Boolean)this.F.getValue() != false && this.r();
    }

    public float indicatorWidth() {
        return ((Double)this.G.getValue()).floatValue();
    }

    public boolean visibleLines() {
        return (Boolean)this.J7.getValue();
    }

    public boolean showHitZone() {
        return this.isRuntimeActive() && this.I() != null && (Boolean)this.z.getValue() != false && InteractionController.allowed() && this.r();
    }

    public float zoneWidth() {
        return ((Double)this.x.getValue()).floatValue();
    }

    public double zoneOpacity() {
        return (Double)this.O.getValue();
    }

    public boolean zoneFill() {
        return (Boolean)this.L.getValue();
    }

    public boolean zoneBloom() {
        return (Boolean)this.JZ.getValue();
    }

    public boolean zoneMotion() {
        return (Boolean)this.R.getValue();
    }

    public String zoneStatus() {
        LivingEntity livingEntity = this.I();
        AuraControl auraControl = this.u();
        if (livingEntity == null || Aura.mc.player == null || auraControl == null) {
            return "No lock";
        }
        return auraControl.zone(livingEntity);
    }

    @Override
    public String getStatus() {
        AuraControl auraControl = this.u();
        return auraControl == null ? this.j : auraControl.status();
    }

    private void L(String string) {
        BlacklistLog.debug("Aura", string, new Object[0]);
    }

    public static void traceMovement(ClientPlayerEntity clientPlayerEntity, String string) {
        LivingEntity livingEntity;
        Aura aura = Jg;
        LivingEntity livingEntity2 = livingEntity = aura == null ? null : aura.I();
        if (aura == null || !aura.isRuntimeActive() || livingEntity == null || clientPlayerEntity == null) {
            return;
        }
        if (string.equals("jump-before")) {
            if (aura.Jy <= 0) {
                return;
            }
            --aura.Jy;
            aura.s = clientPlayerEntity.age + 16;
        }
        if (clientPlayerEntity.age > aura.s) {
            return;
        }
        PlayerInput playerInput = clientPlayerEntity.input.playerInput;
        Vec2f vec2f = clientPlayerEntity.input.getMovementInput();
        Vec3d vec3d = clientPlayerEntity.getVelocity();
        AuraRotation auraRotation = Aura.v(clientPlayerEntity);
        GameOptions gameOptions = Aura.getMc().options;
        PlayerInput playerInput2 = new PlayerInput(gameOptions.forwardKey.isPressed(), gameOptions.backKey.isPressed(), gameOptions.leftKey.isPressed(), gameOptions.rightKey.isPressed(), gameOptions.jumpKey.isPressed(), gameOptions.sneakKey.isPressed(), gameOptions.sprintKey.isPressed());
        BlacklistLog.info("AuraMovement", String.format(Locale.ROOT, "%s tick=%d mode=%s/%s/%s reference=%s target=%d ground=%s sprint=%s sprintReportMatches=%s reset=%s yaw=%.4f sentYaw=%.4f keys=%s physical=%s input=(%.5f,%.5f) pos=(%.6f,%.6f,%.6f) velocity=(%.6f,%.6f,%.6f) fall=%.5f orbit=%s", string, clientPlayerEntity.age, aura.J2.getValue(), aura.d.getValue(), aura.o.getValue(), aura.J.getValue(), livingEntity.getId(), clientPlayerEntity.isOnGround(), clientPlayerEntity.isSprinting(), CriticalHitEligibility.sprintReported(clientPlayerEntity.isSprinting()), sprintReset, Float.valueOf(clientPlayerEntity.getYaw()), Float.valueOf(auraRotation.yaw), playerInput, playerInput2, Float.valueOf(vec2f.x), Float.valueOf(vec2f.y), clientPlayerEntity.getX(), clientPlayerEntity.getY(), clientPlayerEntity.getZ(), vec3d.x, vec3d.y, vec3d.z, clientPlayerEntity.fallDistance, CombatServices.orbitInput()), new Object[0]);
    }

    public static PlayerInput withoutSprint(PlayerInput playerInput) {
        return CombatPortSupport.withoutSprint(playerInput);
    }

    static {
        r = Aura.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

