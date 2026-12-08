package com.blacklist.module.modules.bot;

import com.blacklist.control.CombatAim;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.ElytraControl;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.SilentAim;
import com.blacklist.loader.MaceAssist;
import com.blacklist.loader.features.combat.y;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Noble-lifecycle mace bot. The recovered MaceAssist engine supplies mace
 * scoring, Wind Burst preference, smash timing and server-confirmation logic;
 * this host supplies visible Noble-style aim, movement and the two combo styles.
 */
public final class MacePvPBot extends NobleBotModule {
    private final ModeSetting style = addSetting(new ModeSetting(
            "Style", "Wind Burst bounces the enemy with a Wind Burst mace; Firework lifts on an elytra with plain rockets before diving",
            "Wind Burst", "Wind Burst", "Firework"));
    private final ModeSetting pick = addSetting(new ModeSetting(
            "Pick", "Prefer the highest-damage mace or a Wind Burst mace for smash hits",
            "Wind Burst", "Damage", "Wind Burst"));
    private final NumberSetting range = addSetting(new NumberSetting(
            "Fight Range", "Maximum distance at which the bot acquires and chases a player", 16.0, 6.0, 32.0, 1.0));
    private final ModeSetting turnSpeed = addSetting(new ModeSetting(
            "Turn Speed", "Visible aim response speed", "Normal", "Smooth", "Normal", "Fast"));
    private final NumberSetting minFall = addSetting(new NumberSetting(
            "Min Fall", "Minimum fall distance before the mace engine attempts a smash", 3.0, 1.5, 20.0, 0.5));
    private final ModeSetting smashTiming = addSetting(new ModeSetting(
            "Smash Timing", "Direct hits as soon as the fall qualifies; Delayed waits for the predicted next step to remain in reach",
            "Delayed", "Direct", "Delayed"));
    private final NumberSetting boostHeight = addSetting(new NumberSetting(
            "Boost Height", "Height above the target before a Firework style dive begins", 10.0, 5.0, 30.0, 1.0));
    private final NumberSetting minRockets = addSetting(new NumberSetting(
            "Min Rockets", "Plain fireworks required in the hotbar or offhand before a Firework style lift", 3.0, 1.0, 32.0, 1.0));
    private final BooleanSetting autoSwap = addSetting(new BooleanSetting(
            "Auto Swap", "Select the scored mace immediately before a hit", true));
    private final BooleanSetting swapBack = addSetting(new BooleanSetting(
            "Swap Back", "Restore the previous hotbar slot after a hit", true));
    private final BooleanSetting strafe = addSetting(new BooleanSetting(
            "Strafe", "Circle the target while approaching and waiting for cooldowns", true));
    private final BooleanSetting autoJump = addSetting(new BooleanSetting(
            "Auto Jump", "Jump toward a close or launched target to set up smash hits", true));

    // Fixed MaceAssist host policy. The bot always aims visibly and only fights
    // players; the ordinary Auto Mace module keeps its independent settings.
    private final BooleanSetting breachSwap = new BooleanSetting("Breach Swap", "Fixed bot policy", false);
    private final BooleanSetting smashAssist = new BooleanSetting("Smash Assist", "Fixed bot policy", true);
    private final BooleanSetting mobs = new BooleanSetting("Mobs", "Fixed bot policy", false);
    private final BooleanSetting silentAim = new BooleanSetting("Silent Aim", "Fixed bot policy", false);
    private final BooleanSetting leadTurn = new BooleanSetting("Lead Turn", "Fixed bot policy", false);
    private final NumberSetting aimRange = new NumberSetting("Aim Range", "Fixed bot policy", 6.0, 3.0, 10.0, 0.5);
    private final NumberSetting engineTurnSpeed = new NumberSetting("Turn Speed", "Fixed bot policy", 60.0, 10.0, 180.0, 5.0);
    private final ModeSetting rotation = new ModeSetting("Rotation", "Fixed bot policy", "Sloth", "Sloth", "FunTime", "Polar", "Matrix", "Legit");
    private final ModeSetting stunSlam = new ModeSetting("Stun Slam", "Fixed bot policy", "Off", "Same Tick", "Next Tick", "Off");
    private final ModeSetting rangeRing = new ModeSetting("Range Ring", "Fixed bot policy", "Off", "In Air", "Always", "Off");
    private final NumberSetting returnSpeed = new NumberSetting("Return Speed", "Fixed bot policy", 35.0, 10.0, 180.0, 5.0);
    private final SilentAim returnTurn = new SilentAim();

    private final MaceAssist.Host engineHost = new MaceAssist.Host() {
        @Override public Module module() { return MacePvPBot.this; }
        @Override public BooleanSetting autoSwap() { return autoSwap; }
        @Override public ModeSetting pick() { return pick; }
        @Override public BooleanSetting breachSwap() { return breachSwap; }
        @Override public BooleanSetting swapBack() { return swapBack; }
        @Override public BooleanSetting smashAssist() { return smashAssist; }
        @Override public ModeSetting smashTiming() { return smashTiming; }
        @Override public NumberSetting minFall() { return minFall; }
        @Override public BooleanSetting mobs() { return mobs; }
        @Override public BooleanSetting silentAim() { return silentAim; }
        @Override public NumberSetting aimRange() { return aimRange; }
        @Override public NumberSetting turnSpeed() { return engineTurnSpeed; }
        @Override public ModeSetting rotation() { return rotation; }
        @Override public BooleanSetting leadTurn() { return leadTurn; }
        @Override public ModeSetting stunSlam() { return stunSlam; }
        @Override public ModeSetting rangeRing() { return rangeRing; }
        @Override public NumberSetting returnSpeed() { return returnSpeed; }
        @Override public SilentAim returnTurn() { return returnTurn; }
        @Override public void status(String value) { engineStatus = value == null ? "" : value; }
    };

    private final CombatHotbarReturn hotbarReturn = new CombatHotbarReturn(this);
    private final ElytraControl rocketControl = new ElytraControl(this);
    private final MaceAssist maceEngine = new y();
    private PlayerEntity target;
    private Object world;
    private ClientPlayerEntity owner;
    private AirState airState = AirState.GROUND;
    private int airTicks;
    private int rocketCooldown;
    private int jumpPulseTicks;
    private int attackCooldown;
    private int strafeTick;
    private String action = "Ready";
    private String engineStatus = "";

    public MacePvPBot() {
        super("Mace PvP Bot", "Noble-lifecycle mace combat with Wind Burst and Firework combo styles");
        boostHeight.visibleWhen(() -> style.is("Firework"));
        minRockets.visibleWhen(() -> style.is("Firework"));
        maceEngine.attach(engineHost);
    }

    public List<Setting<?>> styleSettings() {
        return List.of(style, pick);
    }

    public List<Setting<?>> combatSettings() {
        return List.of(range, turnSpeed, minFall, smashTiming, autoSwap, swapBack);
    }

    public List<Setting<?>> movementSettings() {
        return List.of(boostHeight, minRockets, strafe, autoJump);
    }

    @Override
    public void onEnable() {
        if (!claimEngine()) return;
        target = null;
        world = null;
        owner = null;
        action = "Waiting for target";
        engineStatus = "";
        resetAirState();
        maceEngine.enable();
        BlacklistLog.info("NobleBots", "Mace PvP Bot enabled; style={}, pick={}, range={}", style.getValue(), pick.getValue(), range.getValue());
    }

    @Override
    public void onDisable() {
        InteractionController.cancel(this);
        PlacementControl.cancel(this);
        resetAirState();
        maceEngine.disable();
        maceEngine.releaseAim();
        hotbarReturn.drop(MinecraftClient.getInstance(), swapBack.getValue());
        NobleBotSupport.releaseInputs(MinecraftClient.getInstance());
        target = null;
        action = "Off";
        status("Off");
    }

    @Override
    protected void engineTick() {
        MinecraftClient client = getMc();
        ClientPlayerEntity player = client.player;
        if (player == null || client.world == null || client.interactionManager == null
                || client.currentScreen != null || !client.isWindowFocused() || !player.isAlive()) {
            suspend(client);
            return;
        }
        if (owner != player || world != client.world) {
            owner = player;
            world = client.world;
            target = null;
            resetAirState();
            maceEngine.enable();
        }

        // Restore the previous tick's temporary slot before the recovered
        // engine evaluates this tick's smash and server-confirmation state.
        hotbarReturn.tick(client, swapBack.getValue());
        maceEngine.beforeInput();
        if (attackCooldown > 0) attackCooldown--;
        if (rocketCooldown > 0) rocketCooldown--;
        if (jumpPulseTicks > 0) jumpPulseTicks--;

        target = acquireTarget(client, player);
        if (target == null) {
            resetAirState();
            releaseMovement(client);
            maceEngine.tick();
            action = "Waiting for target";
            status(action);
            return;
        }

        action = "";
        aimAt(client, player, target);
        boolean fireworkAir = updateFireworkState(client, player, target);
        updateMovement(client, player, target, fireworkAir);
        tryAttack(client, player, target, fireworkAir);

        boolean actedBefore = CombatPortSupport.actedThisTick(player);
        maceEngine.tick();
        if (!actedBefore && CombatPortSupport.actedThisTick(player) && player.fallDistance >= minFall.getValue()) {
            action = "Mace smash";
        }
        status(style.getValue() + " · " + (action.isBlank() ? engineStatus : action));
    }

    private void suspend(MinecraftClient client) {
        resetAirState();
        releaseMovement(client);
        target = null;
        if (client.player != null) maceEngine.beforeInput();
        action = client.currentScreen != null ? "Paused for screen" : "Join a world to start";
        status(action);
    }

    private PlayerEntity acquireTarget(MinecraftClient client, ClientPlayerEntity player) {
        double maxRange = range.getValue();
        if (targetValid(player, target) && player.squaredDistanceTo(target) <= maxRange * maxRange * 2.25) return target;
        PlayerEntity best = null;
        double bestDistance = maxRange * maxRange;
        for (PlayerEntity candidate : client.world.getPlayers()) {
            if (!targetValid(player, candidate)) continue;
            double distance = player.squaredDistanceTo(candidate);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = candidate;
            }
        }
        return best;
    }

    private boolean targetValid(ClientPlayerEntity player, PlayerEntity candidate) {
        return candidate != null && candidate != player && candidate.isAlive() && !candidate.isRemoved()
                && !candidate.isSpectator() && candidate.getEntityWorld() == player.getEntityWorld()
                && CombatPortSupport.enemy(player, candidate);
    }

    private void aimAt(MinecraftClient client, ClientPlayerEntity player, PlayerEntity target) {
        Vec3d eye = player.getEyePos();
        Box box = target.getBoundingBox();
        Vec3d center = box.getCenter();
        Optional<Vec3d> reachable = InteractionController.reachablePoint(
                target, player.getEntityInteractionRange(), center, CombatAim.relative(box, eye));
        Vec3d point = reachable.orElse(center);
        float[] rotation = RotationController.toward(eye, point);
        float speed = switch (turnSpeed.getValue()) {
            case "Smooth" -> 0.45f;
            case "Fast" -> 1.0f;
            default -> 0.72f;
        };
        RotationController.request(this, RotationController.Owner.BOT, rotation[0], rotation[1], speed);
        RotationController.commit();
    }

    private boolean updateFireworkState(MinecraftClient client, ClientPlayerEntity player, PlayerEntity target) {
        if (!style.is("Firework")) {
            if (airState != AirState.GROUND) resetAirState();
            return false;
        }
        if (!canFireworkLift(client, player, target)) {
            if (airState != AirState.GROUND) resetAirState();
            action = fireworkRequirement(client, player);
            return false;
        }

        double horizontalRange = Math.sqrt(horizontalDistanceSquared(player, target));
        if (airState == AirState.GROUND) {
            if (player.isOnGround() && attackCooldown <= 0 && horizontalRange <= range.getValue()
                    && CombatHotbarReturn.available(this)) {
                airState = AirState.LIFTING;
                airTicks = 0;
                jumpPulseTicks = 3;
                ElytraControl.claimFlight(this);
                action = "Firework lift";
            }
            return false;
        }

        airTicks++;
        if (player.isOnGround() && airTicks > 3) {
            resetAirState();
            attackCooldown = 12;
            return false;
        }
        if (!player.isGliding() && (airTicks <= 4 || player.getVelocity().y < 0.0)) {
            rocketControl.startGlideNow();
        }
        if (airState == AirState.LIFTING) {
            if (player.getY() >= target.getY() + boostHeight.getValue() || airTicks >= 100) {
                airState = AirState.DIVING;
                action = "Mace dive";
            } else if (airTicks % 8 == 0 && rocketCooldown <= 0) {
                rocketControl.requestRocket(() -> airState == AirState.LIFTING
                                && player.isGliding() && !CombatPortSupport.actedThisTick(player)
                                && ElytraControl.usableRockets(player) > 0,
                        0.0, 0, () -> {
                            rocketCooldown = 8;
                            action = "Firework boost";
                        });
            }
        } else if (player.isOnGround()) {
            resetAirState();
            attackCooldown = 12;
        }
        return true;
    }

    private boolean canFireworkLift(MinecraftClient client, ClientPlayerEntity player, PlayerEntity target) {
        return ElytraControl.wearingElytra(player)
                && ElytraControl.usableRockets(player) >= minRockets.getValue()
                && !player.isTouchingWater() && !player.isInLava() && !player.hasVehicle()
                && horizontalDistanceSquared(player, target) <= range.getValue() * range.getValue()
                && (ElytraControl.flightClaimant() == null || ElytraControl.flightClaimant() == this);
    }

    private String fireworkRequirement(MinecraftClient client, ClientPlayerEntity player) {
        if (!ElytraControl.wearingElytra(player)) return "Firework style needs an elytra";
        if (ElytraControl.usableRockets(player) < minRockets.getValue()) {
            return "Firework style needs " + ((int) (double) minRockets.getValue()) + " plain rockets";
        }
        if (ElytraControl.flightClaimant() != null && ElytraControl.flightClaimant() != this) {
            return "Elytra owned by " + ElytraControl.flightClaimant().getName();
        }
        return "Waiting for Firework lift";
    }

    private void updateMovement(MinecraftClient client, ClientPlayerEntity player, PlayerEntity target, boolean fireworkAir) {
        NobleBotSupport.releaseInputs(client);
        double horizontal = Math.sqrt(horizontalDistanceSquared(player, target));
        double reach = player.getEntityInteractionRange();
        boolean smashReady = maceEngine.smashReady(player, target);
        boolean heldSmash = maceEngine.holdsSmash(player, target);
        if (heldSmash) player.setSprinting(false);
        boolean forward = false;
        boolean backward = false;
        boolean sprint = false;

        if (fireworkAir) {
            forward = horizontal > 2.5;
            if (airState == AirState.DIVING && horizontal <= reach + 1.0) forward = false;
        } else if (!smashReady && !heldSmash) {
            forward = horizontal > reach + 0.35;
            backward = horizontal < 1.4;
            sprint = forward && horizontal > 4.0 && player.isOnGround();
            if (strafe.getValue() && horizontal < 7.0 && !backward && attackCooldown <= 0) {
                boolean left = (strafeTick++ % 40) < 20;
                NobleBotSupport.key(client.options.leftKey, left);
                NobleBotSupport.key(client.options.rightKey, !left);
            }
        }

        if (smashReady || fireworkAir) player.setSprinting(false);
        NobleBotSupport.key(client.options.forwardKey, forward);
        NobleBotSupport.key(client.options.backKey, backward);
        NobleBotSupport.key(client.options.sprintKey, sprint);

        boolean jump = jumpPulseTicks > 0;
        if (!fireworkAir && autoJump.getValue() && player.isOnGround() && !smashReady && horizontal < 6.0
                && (strafeTick % 24 == 0 || style.is("Wind Burst") && target.getVelocity().y > 0.1)) {
            jumpPulseTicks = 2;
            jump = true;
        }
        NobleBotSupport.key(client.options.jumpKey, jump);
    }

    private void releaseMovement(MinecraftClient client) {
        NobleBotSupport.releaseInputs(client);
        jumpPulseTicks = 0;
    }

    private void tryAttack(MinecraftClient client, ClientPlayerEntity player, PlayerEntity target, boolean fireworkAir) {
        if (fireworkAir && airState == AirState.LIFTING) return;
        boolean smashReady = maceEngine.smashReady(player, target);
        if (smashReady || maceEngine.holdsSmash(player, target)) {
            action = "Mace smash";
            return;
        }
        if (fireworkAir && airState == AirState.DIVING) return;
        if (attackCooldown > 0 || CombatPortSupport.clickPending(client) || CombatPortSupport.rightClickComing(client)
                || !CombatPortSupport.handsFree(client, player) || CombatPortSupport.attackDelay(client) > 0
                || player.getAttackCooldownProgress(0.0f) < 0.95f
                || InteractionController.distance(target) > player.getEntityInteractionRange()) return;

        int slot = com.blacklist.loader.features.combat.e.Z(player, target, true, pick.is("Wind Burst"));
        if (slot < 0) {
            action = "Put a mace in the hotbar";
            return;
        }
        if (!autoSwap.getValue() && !player.getMainHandStack().isOf(Items.MACE)) {
            action = "Auto Swap is off; select a mace";
            return;
        }
        ItemStack held = player.getInventory().getStack(slot);
        if (!held.isOf(Items.MACE) || held.willBreakNextUse()) return;
        if (player.getInventory().getSelectedSlot() != slot && !hotbarReturn.take(player, slot)) {
            action = "Mace hotbar busy";
            return;
        }
        held = player.getMainHandStack();
        if (!held.isOf(Items.MACE) || held.willBreakNextUse()
                || player.getAttackCooldownProgress(0.0f) < 0.95f) return;
        boolean windBurst = pick.is("Wind Burst") && com.blacklist.loader.features.combat.e.w(held, net.minecraft.enchantment.Enchantments.WIND_BURST) > 0;
        InteractionController.requestTracked(this, target, player.getEntityInteractionRange(), true,
                () -> targetValid(player, target) && player.getMainHandStack().isOf(Items.MACE)
                        && player.getAttackCooldownProgress(0.0f) >= 0.95f,
                1,
                () -> {
                    action = windBurst ? "Wind Burst hit" : "Mace hit";
                    attackCooldown = windBurst ? 3 : 5;
                },
                reason -> action = "Mace hit waiting: " + reason);
        action = windBurst ? "Wind Burst hit" : "Mace hit";
    }

    private void resetAirState() {
        if (airState != AirState.GROUND) ElytraControl.releaseFlight(this);
        airState = AirState.GROUND;
        airTicks = 0;
        rocketControl.reset();
    }

    private static double horizontalDistanceSquared(ClientPlayerEntity player, PlayerEntity target) {
        double x = player.getX() - target.getX();
        double z = player.getZ() - target.getZ();
        return x * x + z * z;
    }

    private enum AirState {
        GROUND,
        LIFTING,
        DIVING
    }

    // MaceAssist delegates the actual scoring, smash hold and server-confirmation
    // bookkeeping while this host owns the bot's lifecycle and hotbar fallback.
    public void beforeAttack(ClientPlayerEntity player, net.minecraft.entity.Entity entity) { maceEngine.beforeAttack(player, entity); }
    public boolean claimsStunSlam(ClientPlayerEntity player, net.minecraft.entity.Entity entity) { return maceEngine.claimsStunSlam(player, entity); }
    public void afterAttack(ClientPlayerEntity player, net.minecraft.entity.Entity entity) { maceEngine.afterAttack(player, entity); }
    public double ringRange(ClientPlayerEntity player) { return maceEngine.ringRange(player); }
    public double ringRadius(double a, double b, double c) { return maceEngine.ringRadius(a, b, c); }
    public net.minecraft.entity.LivingEntity aimTarget() { return maceEngine.aimTarget(); }
    public void releaseAim() { maceEngine.releaseAim(); }
    public void noteSmash() { maceEngine.noteSmash(); }
    public boolean smashReady(ClientPlayerEntity player, net.minecraft.entity.LivingEntity target) { return maceEngine.smashReady(player, target); }
    public boolean holdsSmash(ClientPlayerEntity player, net.minecraft.entity.LivingEntity target) { return maceEngine.holdsSmash(player, target); }
    public boolean sprintHeld(MinecraftClient client) { return maceEngine.sprintHeld(client); }

}
