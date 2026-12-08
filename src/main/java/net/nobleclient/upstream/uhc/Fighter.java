/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.uhc;

import java.lang.Double;
import java.lang.Float;
import java.lang.Integer;
import java.lang.Math;
import java.lang.Object;
import java.lang.Runnable;
import java.lang.String;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.InactivityFpsLimit;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.GameMode;
import net.minecraft.world.RaycastContext;
import net.nobleclient.upstream.uhc.Action;
import net.nobleclient.upstream.uhc.BotConfig;
import net.nobleclient.upstream.uhc.BowAim;
import net.nobleclient.upstream.uhc.FightLog;
import net.nobleclient.upstream.uhc.HeuristicPolicy;
import net.nobleclient.upstream.uhc.HumanAim;
import net.nobleclient.upstream.uhc.Items;
import net.nobleclient.upstream.uhc.Obs;
import net.nobleclient.upstream.uhc.ParamsFile;
import net.nobleclient.upstream.uhc.Policy;
import net.nobleclient.upstream.uhc.Skill;
import net.nobleclient.upstream.uhc.Style;
import net.nobleclient.upstream.uhc.UhcBotMod;

public class Fighter {
    public static final double REACH = 3.0;
    private static final boolean AIM_TRACE;
    private static final boolean WALK_TEST;
    private final MinecraftClient mc = MinecraftClient.getInstance();
    private final BotConfig config;
    public Policy policy;
    public final HumanAim aim = new HumanAim();
    public boolean enabled;
    public Skill skill;
    public Style style;
    private FightLog log;
    private int tick;
    private PlayerEntity target;
    private final List<Swing> pendingSwings = new ArrayList();
    private final Map<Integer, Track> tracks = new HashMap();
    private int lastHurtTick = -100;
    private int gearCooldown;
    private static final String CHAT_ON_JOIN;
    private static boolean chatSent;
    private int chatAtTick = -1;
    private Runnable pendingGear;
    private int gearQuiet;
    private Eating eating;
    private Double lastDist;
    private float lastHp = -1.0f;
    private GameMode lastGameType;
    private int round;
    private int deadTicks;
    private boolean keysHeld;
    private Float walkTestYaw;
    private int walkTestTimer;
    private int walkTestPhase;
    public final Stats stats = new Stats();
    private Task task = Task.NONE;
    private int taskStart;
    private int phase;
    private int phaseStart;
    private boolean useDown;
    private int lavaReadyAt;
    private int webReadyAt;
    private BlockPos webPos;
    private boolean mining;
    private int lastShot = -100;
    private BlockPos waterPos;
    private final List<BlockPos> placedLava = new ArrayList();
    private BlockPos pickupPos;
    private Fluid pickupFluid = Fluids.LAVA;
    private String lavaReason = "";
    private int lavaPlacedAt = -100;
    private int towerBlocks;
    private double towerBaseY;
    private boolean towerJump;
    private int lastDamageTick;
    private int lavaNearTicks;
    private Vec3d stuckFrom;
    private int moveTicks;
    private int hazardTicks;
    private double pathLen;
    private int noWaterSpotUntil;
    private int lastUtil = -1000;
    private int hitsSinceUtil = 99;
    private int webWaterStarts;
    private final List<BlockPos> ownWater = new ArrayList();
    private int drainReadyAt;
    private Obs lastObs;
    private boolean clutch;
    private boolean waterSeat;
    private boolean pickupTap;
    private int prevSelfHurt;
    private boolean justHit;
    private int wallTicks;
    private int noSightTicks;
    private int navUntil;
    private List<BlockPos> navPath;
    private int navPathAt = -100;
    private boolean navWalk;
    private boolean navJump;
    private boolean navDig;
    private boolean smoothing;
    private float fromYaw;
    private float fromPitch;
    private float toYaw;
    private float toPitch;

    public Fighter(BotConfig config) {
        this.config = config;
        this.enabled = config.enabled;
        this.setSkillAndStyle(config.skill, config.style);
    }

    public void setSkillAndStyle(Skill skill, Style style) {
        this.skill = skill;
        this.style = style;
        HeuristicPolicy.Params params = HeuristicPolicy.paramsFor(skill, style);
        ParamsFile.apply(this.config.paramsFile, params);
        this.config.applyTricks(params);
        this.setPolicy(new HeuristicPolicy(skill, params));
    }

    public void setPolicy(Policy policy) {
        this.policy = policy;
        policy.configureAim(this.aim);
    }

    public boolean isActive() {
        return this.enabled && this.keysHeld;
    }

    private void logEv(String ev, Object ... fields) {
        if (this.log != null) {
            this.log.log(this.tick, ev, fields);
        }
    }

    private void onJoin() {
        Path dir = this.config.logDir.isEmpty() ? this.mc.runDirectory.toPath().resolve("nobleclient-uhc-logs").resolve(LocalDateTime.now().format(DateTimeFormatter.ofPattern((String)"yyyy-MM-dd_HH-mm-ss"))) : Path.of((String)this.config.logDir, (String[])new String[0]);
        this.log = new FightLog(dir, this.mc.getSession().getUsername());
        this.log.round = this.round;
        this.logEv("join", "skill", this.skill.label(), "style", this.style.label());
        UhcBotMod.LOG.info("UHC Bot enabled={} skill={} style={} log={}", new Object[]{this.enabled, this.skill.label(), this.style.label(), dir});
        if (!CHAT_ON_JOIN.isEmpty() && !chatSent) {
            this.chatAtTick = this.tick + 40;
        }
    }

    private void onLeave() {
        this.releaseKeys();
        if (this.log != null) {
            this.log.close();
        }
        this.log = null;
        this.target = null;
        this.eating = null;
        this.task = Task.NONE;
        this.tracks.clear();
        this.pendingSwings.clear();
        this.placedLava.clear();
        this.ownWater.clear();
        this.navPath = null;
        this.lastHp = -1.0f;
        this.lastGameType = null;
    }

    public void tick() {
        ClientPlayerEntity p = this.mc.player;
        if (p == null || this.mc.world == null || this.mc.interactionManager == null) {
            if (this.log != null) {
                this.onLeave();
            }
            return;
        }
        if (this.log == null) {
            this.onJoin();
        }
        ++this.tick;
        if (this.tick % 20 == 0) {
            this.log.flush();
        }
        if (this.smoothing) {
            p.setYaw(this.toYaw);
            p.setPitch(this.toPitch);
        }
        float startYaw = p.getYaw();
        float startPitch = p.getPitch();
        this.tickBody(p);
        this.smoothing = this.keysHeld;
        this.fromYaw = startYaw;
        this.fromPitch = startPitch;
        this.toYaw = p.getYaw();
        this.toPitch = p.getPitch();
        if (AIM_TRACE && this.log != null) {
            this.log.logExact(this.tick, "rot", "y", this.toYaw, "p", this.toPitch, "dy", HumanAim.wrap(this.toYaw - this.fromYaw), "dp", this.toPitch - this.fromPitch, "mx", p.getX() - p.lastX, "my", p.getY() - p.lastY, "mz", p.getZ() - p.lastZ, "og", p.isOnGround(), "sp", p.isSprinting(), "in", String.valueOf(p.input == null ? null : p.input.playerInput));
        }
    }

    public void onFrame() {
        ClientPlayerEntity p = this.mc.player;
        if (!this.smoothing || p == null) {
            return;
        }
        float f = this.mc.getRenderTickCounter().getTickProgress(true);
        p.setYaw(MathHelper.lerp((float)f, (float)this.fromYaw, (float)this.toYaw));
        p.setPitch(MathHelper.lerp((float)f, (float)this.fromPitch, (float)this.toPitch));
    }

    private void tickBody(ClientPlayerEntity p) {
        Obs o;
        this.trackPlayers(p);
        this.trackSelf(p);
        this.checkPendingSwings();
        if (p.isDead()) {
            if (this.deadTicks++ == 0) {
                this.logEv("death", "tgtHp", this.target == null ? null : Float.valueOf((float)Fighter.hp((LivingEntity)this.target)));
                this.eating = null;
                this.task = Task.NONE;
            }
            this.releaseKeys();
            if (this.deadTicks > 10 && this.mc.currentScreen instanceof DeathScreen) {
                p.requestRespawn();
                this.mc.setScreen(null);
            }
            return;
        }
        this.deadTicks = 0;
        GameMode gameType = this.mc.interactionManager.getCurrentGameMode();
        if (this.lastGameType == GameMode.SPECTATOR && gameType != GameMode.SPECTATOR) {
            ++this.round;
            this.log.round = this.round;
            if (!this.config.paramsFile.isEmpty()) {
                this.setSkillAndStyle(this.skill, this.style);
            }
            this.logEv("round", "round", this.round);
            this.aim.reset();
            this.lavaReadyAt = 0;
            this.webReadyAt = 0;
            this.placedLava.clear();
            this.ownWater.clear();
            this.navPath = null;
            this.lastUtil = -1000;
            this.hitsSinceUtil = 99;
            this.webWaterStarts = 0;
            this.lastDamageTick = this.tick;
        }
        this.lastGameType = gameType;
        if (!this.enabled || gameType == GameMode.SPECTATOR || gameType == GameMode.CREATIVE) {
            this.releaseKeys();
            this.eating = null;
            this.task = Task.NONE;
            return;
        }
        GameOptions cfr_ignored_0 = this.mc.options;
        if (this.mc.options.getInactivityFpsLimit().getValue() != InactivityFpsLimit.MINIMIZED) {
            this.mc.options.getInactivityFpsLimit();
        }
        if (this.mc.currentScreen instanceof GameMenuScreen) {
            this.mc.setScreen(null);
        }
        if (this.mc.currentScreen != null) {
            this.releaseKeys();
            return;
        }
        if (this.chatAtTick > 0 && this.tick >= this.chatAtTick) {
            this.chatAtTick = -1;
            chatSent = true;
            if (this.mc.player.networkHandler != null) {
                this.mc.player.networkHandler.sendChatMessage(CHAT_ON_JOIN);
            }
            UhcBotMod.LOG.info("Sent chat command: {}", (Object)CHAT_ON_JOIN);
        }
        if (this.gearCooldown > 0) {
            --this.gearCooldown;
        }
        this.useDown = false;
        if (this.eating != null) {
            this.updateEating(p);
        }
        Input in = new Input();
        if (WALK_TEST) {
            this.walkTest(p, in);
            this.applyInput(in);
            return;
        }
        PlayerEntity t = this.pickTarget(p);
        if (t == null) {
            this.task = Task.NONE;
            this.stopMining();
            this.wander(p, in);
            this.applyInput(in);
            return;
        }
        this.lastObs = o = this.observe(p, t);
        Action a = this.policy.decide(o);
        if (a.note != null) {
            this.logEv("note", "what", a.note, "d", o.dist, "str", o.str);
        }
        if (a.water && o.waterBuckets > 0 && this.task != Task.NONE && this.task != Task.WATER) {
            this.logEv("taskAbort", "task", this.task.name(), "fire", o.onFire, "web", o.inWeb);
            this.endTask();
        }
        if (a.eat && this.task == Task.WATER && (a.eatFast || this.phase >= 1 && !p.isInLava())) {
            this.logEv("taskAbort", "task", "WATER", "eat", true, "hp", o.hp);
            this.endTask();
        }
        if (this.task == Task.NONE && this.eating == null) {
            if (a.water && o.waterBuckets > 0) {
                if (o.inWeb) {
                    ++this.webWaterStarts;
                }
                this.clutch = o.fallDanger;
                this.waterSeat = a.waterSeat;
                this.startTask(Task.WATER);
            } else if (a.web && o.cobwebs > 0 && this.tick >= this.webReadyAt) {
                this.startTask(Task.WEB);
            } else if (a.lava && o.lavaBuckets > 0 && this.tick >= this.lavaReadyAt) {
                this.startTask(Task.LAVA);
            } else if (a.pickupLava && (o.lavaToPickUp || o.lavaTapReady)) {
                this.pickupFluid = Fluids.LAVA;
                this.pickupTap = o.lavaTapReady;
                this.startTask(Task.PICKUP);
            } else if (a.drain && (o.drainable || o.ownWaterLeft)) {
                this.pickupFluid = Fluids.WATER;
                this.startTask(Task.PICKUP);
            } else if (a.tower && o.buildBlocks >= 3) {
                this.towerBlocks = 0;
                this.towerBaseY = p.getY();
                this.startTask(Task.TOWER);
            } else if (a.crossbow && o.hasCrossbow && (o.crossbowCharged || o.arrows > 0)) {
                this.startTask(Task.CROSSBOW);
            } else if (a.bow && o.hasBow && o.arrows > 0) {
                this.startTask(Task.BOW);
            }
        }
        this.towerJump = false;
        double[] err = switch (this.task.ordinal()) {
            case 1 -> this.updateBow(p, t, a);
            case 2 -> this.updateCrossbow(p, t, a);
            case 3 -> this.updateLava(p, t);
            case 4 -> this.updateWater(p);
            case 5 -> this.updateWeb(p, t);
            case 6 -> this.updatePickup(p);
            case 7 -> this.updateTower(p);
            default -> null;
        };
        this.navWalk = false;
        this.navDig = false;
        if (this.task == Task.NONE && this.eating == null && a.breakWeb) {
            err = this.breakWeb(p);
        } else {
            double[] navErr;
            if (this.task == Task.NONE && this.eating == null && (navErr = this.navigate(p, t, o, a)) != null) {
                err = navErr;
            }
            if (!this.navDig) {
                this.stopMining();
            }
        }
        if (err == null) {
            double closeBoost = this.policy.closeAimBoost() ? HumanAim.clamp(2.6 / Math.max((double)0.5, (double)o.dist), 1.0, 2.0) : 1.0;
            err = this.aim.update(p, p.getEyePos(), (Entity)t, this.eating != null ? 0.5 : a.aimSpeed * closeBoost);
        }
        if (a.eat && this.eating == null && this.task == Task.NONE) {
            if (a.eatFast && o.fastHeals > 0) {
                this.startEating(p, (Predicate<ItemStack>)((Predicate)Items::isFastHeal), "head");
            } else if (o.slowHeals > 0) {
                this.startEating(p, (Predicate<ItemStack>)((Predicate)Items::isSlowHeal), "gapple");
            } else {
                this.startEating(p, (Predicate<ItemStack>)((Predicate)Items::isHeal), "heal");
            }
        }
        if (this.eating == null && this.task == Task.NONE && this.gearCooldown == 0 && !this.navDig) {
            if (a.axe) {
                this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isAxe));
            } else {
                this.ensureWeapon(p);
            }
            this.equipShield(p);
        }
        if (a.block && this.task == Task.NONE && this.eating == null && o.shieldReady && Items.weaponScore(p.getMainHandStack()) > 0.0) {
            this.useDown = true;
        }
        in.forward = a.forward > 0;
        in.back = a.forward < 0;
        in.left = a.strafe > 0;
        in.right = a.strafe < 0;
        in.sprint = a.sprint;
        boolean bl = in.jump = a.jump || p.horizontalCollision && p.isOnGround() && a.forward > 0;
        if (this.navWalk) {
            in = new Input();
            in.forward = true;
            in.sprint = true;
            in.jump = this.navJump;
        }
        if (o.justHit && this.policy.jumpReset() && p.isOnGround() && !o.inWeb && !o.inLava && !o.onFire) {
            in.jump = true;
            if (this.eating == null) {
                in.forward = true;
                in.back = false;
                in.sprint = true;
            }
            this.logEv("jumpReset", "d", o.dist);
        }
        if (this.task == Task.WATER) {
            in = new Input();
        }
        if (this.task == Task.TOWER) {
            in = new Input();
            in.jump = this.towerJump;
        }
        if (this.avoidHazards(p, in)) {
            ++this.hazardTicks;
        }
        if (this.pendingGear != null) {
            in = new Input();
            if (this.gearQuiet-- <= 0) {
                Runnable action = this.pendingGear;
                this.pendingGear = null;
                action.run();
            }
        }
        this.applyInput(in);
        this.watchStuck(p, in, o);
        if (a.attack && this.eating == null && this.task == Task.NONE && !this.useDown && !p.isUsingItem()) {
            this.attack(p, t, o, err);
        }
        if (this.tick % 5 == 0) {
            this.logEv("s", "d", o.dist, "hp", o.hp, "thp", o.tgtHp, "str", o.str, "tstr", o.tgtStr, "f", a.forward, "st", a.strafe, "sp", p.isSprinting(), "g", p.isOnGround(), "ae", o.aimErr, "cl", o.closing, "eat", this.eating != null, "task", this.task.name(), "fire", o.onFire, "tfire", o.tgtOnFire, "lava", o.inLava, "web", o.inWeb, "tweb", o.tgtInWeb, "blk", o.blocking, "tblk", o.tgtBlocking, "x", p.getX(), "y", p.getY(), "z", p.getZ());
        }
    }

    private void watchStuck(ClientPlayerEntity p, Input in, Obs o) {
        if (in.forward || in.back || in.left || in.right) {
            ++this.moveTicks;
        }
        this.pathLen += Math.hypot((double)(p.getX() - p.lastX), (double)(p.getZ() - p.lastZ));
        if (this.tick % 40 != 0) {
            return;
        }
        Vec3d now = p.getEntityPos();
        if (this.stuckFrom != null && this.moveTicks > 30 && this.eating == null && this.task == Task.NONE && !o.inWeb) {
            double moved = Math.hypot((double)(now.x - this.stuckFrom.x), (double)(now.z - this.stuckFrom.z));
            if (this.pathLen < 0.8) {
                this.logEv("stuck", "moved", moved, "path", this.pathLen, "hazard", this.hazardTicks, "wall", p.horizontalCollision, "water", o.inWater, "dist", o.dist);
            }
        }
        this.stuckFrom = now;
        this.moveTicks = 0;
        this.hazardTicks = 0;
        this.pathLen = 0.0;
    }

    private void attack(ClientPlayerEntity p, PlayerEntity t, Obs o, double[] err) {
        EntityHitResult hit;
        boolean crit = !p.isOnGround() && p.getVelocity().y < 0.0 && !p.isSprinting() && p.fallDistance > 0.0;
        double strength = p.getAttackCooldownProgress(0.5f);
        this.mc.gameRenderer.updateCrosshairTarget(1.0f);
        HitResult ItemStackParticleEffect = this.mc.crosshairTarget;
        if (ItemStackParticleEffect instanceof EntityHitResult && (hit = (EntityHitResult)ItemStackParticleEffect).getEntity() == t) {
            double hitDist = p.getEyePos().distanceTo(hit.getPos());
            if (hitDist > 2.97) {
                this.logEv("reachSkip", "dist", hitDist);
                return;
            }
            ++this.stats.swings;
            this.pendingSwings.add((Object)new Swing(this.tick, t, crit, p.isSprinting(), strength, hitDist));
            this.logEv("swing", "dist", hitDist, "str", strength, "tstr", o.tgtStr, "crit", crit, "sprint", p.isSprinting(), "aimErr", Math.hypot((double)err[0], (double)err[1]), "tgtHurtAgo", o.tgtHurtAgo, "hp", o.hp, "tgtHp", o.tgtHp, "onGround", p.isOnGround(), "axe", Items.isAxe(p.getMainHandStack()), "tblk", o.tgtBlocking);
            this.mc.interactionManager.attackEntity((PlayerEntity)p, (Entity)t);
            p.swingHand(Hand.MAIN_HAND);
        } else if (o.dist < 3.5) {
            this.logEv("noLine", "dist", o.dist, "aimErr", o.aimErr);
        }
    }

    private void startTask(Task t) {
        this.task = t;
        this.taskStart = this.tick;
        this.phase = 0;
        this.phaseStart = this.tick;
    }

    private void endTask() {
        this.task = Task.NONE;
    }

    private void nextPhase() {
        ++this.phase;
        this.phaseStart = this.tick;
    }

    private double[] updateBow(ClientPlayerEntity p, PlayerEntity t, Action a) {
        boolean loose;
        int charge;
        boolean holding = Items.isBow(p.getMainHandStack());
        int n = charge = holding && p.isUsingItem() ? p.getItemUseTime() : 0;
        if (!a.bow && charge < 16) {
            this.logEv("bowAbort", "charge", charge);
            this.endTask();
            return null;
        }
        if (!holding) {
            if (this.tick - this.taskStart > 8) {
                this.endTask();
            } else {
                this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isBow));
            }
            return null;
        }
        double[] sol = new double[2];
        double[] err = this.aimArrow(p, t, 3.0, sol);
        this.useDown = true;
        boolean aimed = Math.abs((double)err[0]) < 1.2 && Math.abs((double)err[1]) < 1.0;
        boolean bl = loose = Math.abs((double)err[0]) < 3.0 && Math.abs((double)err[1]) < 3.0;
        if (charge >= 20 && aimed || charge >= 45 && loose || !a.bow && charge >= 16) {
            this.useDown = false;
            this.gearCooldown = 2;
            this.lastShot = this.tick;
            this.logEv("shot", "charge", charge, "dist", Math.hypot((double)(t.getX() - p.getX()), (double)(t.getZ() - p.getZ())), "flight", sol[1], "err", Math.hypot((double)err[0], (double)err[1]));
            this.endTask();
        } else if (this.tick - this.taskStart > 80) {
            this.endTask();
        }
        return err;
    }

    private double[] aimArrow(ClientPlayerEntity p, PlayerEntity t, double speed, double[] sol) {
        Vec3d eye = p.getEyePos();
        double vx = t.getX() - t.lastX;
        double vz = t.getZ() - t.lastZ;
        double tx = t.getX();
        double tz = t.getZ();
        double ty = t.getY() + 1.1;
        for (int i = 0; i < 3; ++i) {
            double h = Math.hypot((double)(tx - eye.x), (double)(tz - eye.z));
            double[] s = BowAim.solve(h, ty - (eye.y - 0.1), speed);
            sol[0] = s[0];
            sol[1] = s[1];
            tx = t.getX() + vx * (sol[1] + 1.0);
            tz = t.getZ() + vz * (sol[1] + 1.0);
        }
        double yaw = Math.toDegrees((double)Math.atan2((double)(-(tx - eye.x)), (double)(tz - eye.z)));
        Vec3d dir = Vec3d.fromPolar((float)((float)sol[0]), (float)((float)yaw));
        return this.aim.lookAt(p, eye, eye.x + dir.x * 10.0, eye.y + dir.y * 10.0, eye.z + dir.z * 10.0, 1.2, true);
    }

    private double[] updateCrossbow(ClientPlayerEntity p, PlayerEntity t, Action a) {
        ItemStack hand = p.getMainHandStack();
        if (!Items.isCrossbow(hand)) {
            if (this.tick - this.taskStart > 8) {
                this.endTask();
            } else {
                this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isCrossbow));
            }
            return null;
        }
        if (this.phase == 1) {
            if (!CrossbowItem.isCharged((ItemStack)hand)) {
                this.lastShot = this.tick;
                this.gearCooldown = 2;
                this.logEv("xbowShot", "dist", Math.hypot((double)(t.getX() - p.getX()), (double)(t.getZ() - p.getZ())));
                this.endTask();
            } else if (this.tick - this.phaseStart > 8) {
                this.phase = 0;
            }
            return null;
        }
        double d = Fighter.distToBox(p.getEyePos(), t.getBoundingBox());
        if (!CrossbowItem.isCharged((ItemStack)hand)) {
            int charge;
            int n = charge = p.isUsingItem() ? p.getItemUseTime() : 0;
            if (charge > CrossbowItem.getPullTime((ItemStack)hand, (LivingEntity)p)) {
                this.logEv("xbowLoaded", "ticks", this.tick - this.taskStart);
            } else if (d < 4.5 || this.tick - this.taskStart > 60) {
                this.logEv("xbowAbort", "charge", charge, "dist", d);
                this.endTask();
            } else {
                this.useDown = true;
            }
            return null;
        }
        if (!a.crossbow) {
            this.endTask();
            return null;
        }
        double[] err = this.aimArrow(p, t, 3.15, new double[2]);
        if (Math.abs((double)err[0]) < 1.5 && Math.abs((double)err[1]) < 1.2) {
            this.useDown = true;
            this.nextPhase();
        } else if (this.tick - this.taskStart > 40) {
            this.endTask();
        }
        return err;
    }

    private double[] updateLava(ClientPlayerEntity p, PlayerEntity t) {
        double hd = Math.hypot((double)(t.getX() - p.getX()), (double)(t.getZ() - p.getZ()));
        if (this.phase == 0 && (hd < 1.8 || hd > 5.5 || t.isTouchingWater() || t.isInLava())) {
            this.logEv("taskAbort", "task", "LAVA", "dist", hd);
            this.endTask();
            return null;
        }
        if (this.tick - this.taskStart > 30) {
            this.logEv("lavaFail", "reason", this.lavaReason);
            this.lavaReadyAt = this.tick + 20;
            this.endTask();
            return null;
        }
        if (this.phase == 1) {
            if (!Items.isLavaBucket(p.getMainHandStack())) {
                this.placedLava.add((Object)this.pickupPos);
                this.lavaReadyAt = this.tick + 60;
                this.lavaPlacedAt = this.tick;
                this.endTask();
            } else if (this.tick - this.phaseStart > 4) {
                this.phase = 0;
            }
            return null;
        }
        if (!Items.isLavaBucket(p.getMainHandStack())) {
            this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isLavaBucket));
            this.lavaReason = "noBucket";
            return null;
        }
        double closing = (t.getX() - t.lastX) * (p.getX() - t.getX()) + (t.getZ() - t.lastZ) * (p.getZ() - t.getZ());
        int ahead = closing > 0.0 ? 4 : 2;
        double mx = (t.getX() - t.lastX) * (double)ahead;
        double mz = (t.getZ() - t.lastZ) * (double)ahead;
        Box future = t.getBoundingBox().offset(mx, 0.0, mz);
        BlockPos goal = this.lavaSpot(future);
        if (goal == null) {
            goal = this.lavaSpot(t.getBoundingBox());
        }
        if (goal == null) {
            this.logEv("lavaFail", "reason", "noFreeBlock");
            this.lavaReadyAt = this.tick + 20;
            this.endTask();
            return null;
        }
        Vec3d eye = p.getEyePos();
        double[] err = this.aim.lookAt(p, eye, (double)goal.getX() + 0.5, (double)goal.getY() + 0.02, (double)goal.getZ() + 0.5, 2.0, false);
        BlockHitResult hit = this.clip(p, RaycastContext.FluidHandling.NONE);
        this.lavaReason = "aim";
        if (hit.getType() == HitResult.Type.BLOCK && hit.getSide() != Direction.DOWN) {
            boolean onTarget;
            BlockPos place = hit.getBlockPos().offset(hit.getSide());
            Box box = new Box(place);
            boolean bl = onTarget = box.intersects(t.getBoundingBox().expand(0.1)) || box.intersects(future);
            if (onTarget && !box.intersects(p.getBoundingBox().expand(0.3)) && this.mc.world.getBlockState(place).isAir()) {
                this.useDown = true;
                this.pickupPos = place.toImmutable();
                this.lastUtil = this.tick;
                this.hitsSinceUtil = 0;
                this.logEv("lava", "dist", hd, "ticks", this.tick - this.taskStart, "tgtWeb", this.inWeb((Entity)t), "head", place.getY() > MathHelper.floor((double)(t.getY() + 0.01)));
                this.nextPhase();
            }
        }
        return err;
    }

    private BlockPos lavaSpot(Box box) {
        BlockPos best = null;
        for (BlockPos pos : BlockPos.iterate((BlockPos)BlockPos.ofFloored((double)box.minX, (double)(box.minY + 0.01), (double)box.minZ), (BlockPos)BlockPos.ofFloored((double)box.maxX, (double)(box.maxY - 0.01), (double)box.maxZ))) {
            BlockState below;
            if (!this.mc.world.getBlockState(pos).isAir() || (below = this.mc.world.getBlockState(pos.down())).isAir() || best != null && pos.getY() >= best.getY()) continue;
            best = pos.toImmutable();
        }
        return best;
    }

    private BlockPos findSource(ClientPlayerEntity p, Fluid fluid, Predicate<BlockPos> ok) {
        Vec3d eye = p.getEyePos();
        double reach = p.getBlockInteractionRange() - 0.4;
        BlockPos best = null;
        double bestD = reach;
        BlockPos c = BlockPos.ofFloored((Position)eye);
        for (BlockPos pos : BlockPos.iterate((BlockPos)c.add(-4, -3, -4), (BlockPos)c.add(4, 1, 4))) {
            double d;
            if (!this.mc.world.getFluidState(pos).isEqualAndStill(fluid) || !((d = eye.distanceTo(Vec3d.ofCenter((Vec3i)pos))) < bestD) || !ok.test((Object)pos)) continue;
            bestD = d;
            best = pos.toImmutable();
        }
        return best;
    }

    private BlockPos lavaToPickUp(ClientPlayerEntity p) {
        this.placedLava.removeIf(pos -> !this.mc.world.getFluidState(pos).isEqualAndStill((Fluid)Fluids.LAVA));
        Box tgt = this.target == null ? null : this.target.getBoundingBox().expand(0.3);
        return this.findSource(p, (Fluid)Fluids.LAVA, (Predicate<BlockPos>)((Predicate)pos -> tgt == null || !new Box(pos).intersects(tgt)));
    }

    private BlockPos waterToDrain(ClientPlayerEntity p, PlayerEntity t) {
        Box near = t.getBoundingBox().expand(1.2, 0.5, 1.2);
        return this.findSource(p, (Fluid)Fluids.WATER, (Predicate<BlockPos>)((Predicate)pos -> new Box(pos).intersects(near) && !new Box(pos).intersects(p.getBoundingBox())));
    }

    private BlockPos ownWaterToTake(ClientPlayerEntity p) {
        this.ownWater.removeIf(pos -> !this.mc.world.getFluidState(pos).isEqualAndStill((Fluid)Fluids.WATER));
        Vec3d eye = p.getEyePos();
        for (BlockPos pos2 : this.ownWater) {
            if (!(eye.distanceTo(Vec3d.ofCenter((Vec3i)pos2)) < p.getBlockInteractionRange() - 0.4)) continue;
            return pos2;
        }
        return null;
    }

    private double[] updatePickup(ClientPlayerEntity p) {
        if (this.phase == 0 && this.pickupFluid == Fluids.LAVA && !this.pickupTap && !p.isInLava() && this.target != null && Fighter.distToBox(p.getEyePos(), this.target.getBoundingBox()) < 2.8) {
            this.endTask();
            return null;
        }
        if (this.tick - this.taskStart > 20) {
            this.logEv("pickupFail", "fluid", this.pickupFluid == Fluids.LAVA ? "lava" : "water");
            if (this.pickupPos != null) {
                this.placedLava.remove((Object)this.pickupPos);
            }
            if (this.pickupPos != null) {
                this.ownWater.remove((Object)this.pickupPos);
            }
            if (this.pickupFluid == Fluids.WATER) {
                this.drainReadyAt = this.tick + 40;
            }
            this.endTask();
            return null;
        }
        if (this.phase == 1) {
            boolean filled;
            boolean bl = filled = this.pickupFluid == Fluids.LAVA ? Items.isLavaBucket(p.getMainHandStack()) : Items.isWaterBucket(p.getMainHandStack());
            if (filled) {
                this.placedLava.remove((Object)this.pickupPos);
                this.ownWater.remove((Object)this.pickupPos);
                this.logEv(this.pickupFluid == Fluids.LAVA ? "lavaBack" : "drain", "ticks", this.tick - this.taskStart);
                this.endTask();
            } else if (this.tick - this.phaseStart > 4) {
                this.phase = 0;
            }
            return null;
        }
        BlockPos fluidPos = this.pickupFluid == Fluids.LAVA ? (this.pickupTap ? this.ownLavaInReach(p) : this.lavaToPickUp(p)) : (this.pickupPos = this.target == null ? null : this.waterToDrain(p, this.target));
        if (this.pickupPos == null && this.pickupFluid == Fluids.WATER) {
            this.pickupPos = this.ownWaterToTake(p);
        }
        if (this.pickupPos == null) {
            this.endTask();
            return null;
        }
        if (!Items.isEmptyBucket(p.getMainHandStack())) {
            this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isEmptyBucket));
            return null;
        }
        Vec3d eye = p.getEyePos();
        double[] err = this.aim.lookAt(p, eye, (double)this.pickupPos.getX() + 0.5, (double)this.pickupPos.getY() + 0.4, (double)this.pickupPos.getZ() + 0.5, 2.0, false);
        BlockHitResult hit = this.clip(p, RaycastContext.FluidHandling.SOURCE_ONLY);
        if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals((Object)this.pickupPos)) {
            this.useDown = true;
            this.nextPhase();
        }
        return err;
    }

    private double[] updateWater(ClientPlayerEntity p) {
        WaterSpot spot;
        if (this.tick - this.taskStart > 60) {
            this.logEv("waterLeft", "reason", "timeout", "phase", this.phase);
            this.endTask();
            return null;
        }
        Vec3d eye = p.getEyePos();
        BlockPos web = this.webIn((Entity)p);
        if (this.clutch && (p.isOnGround() || p.isTouchingWater())) {
            this.clutch = false;
        }
        if (this.waterSeat && this.phase >= 1) {
            this.waterSeat = false;
            this.endTask();
            return null;
        }
        boolean burning = p.isOnFire() || p.isInLava() || this.clutch || this.waterSeat;
        WaterSpot waterSpot = spot = web != null && !burning && this.phase == 0 ? this.waterSpotForWeb(p, web) : null;
        if (this.phase == 0 && web != null && !burning && spot == null) {
            this.logEv("waterLeft", "reason", "noSpot");
            this.noWaterSpotUntil = this.tick + 40;
            this.endTask();
            return null;
        }
        double[] err = this.phase >= 2 && this.waterPos != null ? this.aim.lookAt(p, eye, (double)this.waterPos.getX() + 0.5, (double)this.waterPos.getY() + 0.3, (double)this.waterPos.getZ() + 0.5, 2.0, false) : (spot != null ? this.aim.lookAt(p, eye, spot.aim().x, spot.aim().y, spot.aim().z, 2.0, false) : this.aim.lookAt(p, eye, p.getX(), p.getY() - 3.0, p.getZ(), 2.0, false));
        switch (this.phase) {
            case 0: {
                boolean ok;
                if (!burning && web == null) {
                    this.endTask();
                    return err;
                }
                if (!Items.isWaterBucket(p.getMainHandStack())) {
                    this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isWaterBucket));
                    return err;
                }
                BlockHitResult hit = this.clip(p, RaycastContext.FluidHandling.NONE);
                if (hit.getType() != HitResult.Type.BLOCK) {
                    return err;
                }
                if (spot != null) {
                    ok = hit.getBlockPos().equals((Object)spot.click()) && hit.getSide() == spot.face();
                } else {
                    boolean bl = ok = p.getPitch() > 60.0f && hit.getSide() == Direction.UP;
                }
                if (!ok) break;
                this.useDown = true;
                this.waterPos = hit.getBlockPos().offset(hit.getSide()).toImmutable();
                this.ownWater.add((Object)this.waterPos);
                this.logEv("water", "fire", p.isOnFire(), "inLava", p.isInLava(), "inWeb", web != null, "at", web != null && !burning ? "web" : "feet");
                this.nextPhase();
                break;
            }
            case 1: {
                boolean waterThere;
                boolean bl = waterThere = this.waterPos != null && this.mc.world.getFluidState(this.waterPos).isIn(FluidTags.WATER);
                if (Items.isWaterBucket(p.getMainHandStack()) && this.tick - this.phaseStart > 4) {
                    this.phase = 0;
                    break;
                }
                if (!burning && web == null && this.tick - this.phaseStart >= 3) {
                    this.nextPhase();
                    break;
                }
                if (this.tick - this.phaseStart > 10 && waterThere) {
                    this.logEv("waterRetry", "fire", p.isOnFire(), "web", web != null);
                    this.nextPhase();
                    break;
                }
                if (this.tick - this.phaseStart <= 6 || waterThere) break;
                this.logEv("waterLeft", "reason", "gone");
                if (this.countItems((Predicate<ItemStack>)((Predicate)Items::isWaterBucket)) > 0) {
                    this.phase = 0;
                    break;
                }
                this.endTask();
                break;
            }
            case 2: {
                if (!Items.isEmptyBucket(p.getMainHandStack()) && !this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isEmptyBucket))) {
                    return err;
                }
                if (this.waterPos == null || !this.mc.world.getFluidState(this.waterPos).isEqualAndStill((Fluid)Fluids.WATER)) {
                    this.logEv("waterLeft", "reason", "gone");
                    this.endTask();
                    return err;
                }
                if (eye.distanceTo(Vec3d.ofCenter((Vec3i)this.waterPos)) > p.getBlockInteractionRange()) {
                    this.logEv("waterLeft", "reason", "tooFar");
                    this.endTask();
                    return err;
                }
                BlockHitResult hit = this.clip(p, RaycastContext.FluidHandling.SOURCE_ONLY);
                if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals((Object)this.waterPos)) {
                    this.useDown = true;
                    this.nextPhase();
                    break;
                }
                if (this.tick - this.phaseStart <= 15) break;
                this.logEv("waterLeft", "reason", "noAim", "hit", hit.getType().name());
                this.endTask();
                break;
            }
            default: {
                if (Items.isWaterBucket(p.getMainHandStack())) {
                    this.logEv("waterBack", "ticks", this.tick - this.taskStart);
                    this.ownWater.remove((Object)this.waterPos);
                    if ((burning || this.webIn((Entity)p) != null) && this.tick - this.taskStart < 45) {
                        this.phase = 0;
                        this.phaseStart = this.tick;
                        break;
                    }
                    this.endTask();
                    break;
                }
                if (this.tick - this.phaseStart <= 4) break;
                this.phase = 2;
            }
        }
        return err;
    }

    private WaterSpot waterSpotForWeb(ClientPlayerEntity p, BlockPos web) {
        Vec3d eye = p.getEyePos();
        double reach = p.getBlockInteractionRange() - 0.2;
        BlockPos head = BlockPos.ofFloored((Position)eye);
        if (this.mc.world.getBlockState(head).isOf(Blocks.COBWEB)) {
            if (!this.mc.world.getBlockState(head.up()).isAir()) {
                return null;
            }
            return new WaterSpot(head, Direction.UP, eye.add(0.0, -3.0, 0.0), head.up());
        }
        WaterSpot best = null;
        double bestD = Double.MAX_VALUE;
        for (Direction d : new Direction[]{Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            boolean solidUnder;
            BlockPos place = web.offset(d);
            if (!this.mc.world.getBlockState(place).isAir()) continue;
            BlockPos under = place.down();
            boolean bl = solidUnder = !this.mc.world.getBlockState(under).getCollisionShape((BlockView)this.mc.world, under).isEmpty();
            if (d != Direction.UP && !solidUnder) continue;
            ArrayList options = new ArrayList();
            options.add((Object)new WaterSpot(web, d, Vec3d.ofCenter((Vec3i)web).add((double)d.getOffsetX() * 0.49, (double)d.getOffsetY() * 0.49, (double)d.getOffsetZ() * 0.49), place));
            if (solidUnder && !under.equals((Object)web)) {
                options.add((Object)new WaterSpot(under, Direction.UP, Vec3d.ofCenter((Vec3i)under).add(0.0, 0.49, 0.0), place));
            }
            for (WaterSpot o : options) {
                Vec3d end;
                BlockHitResult hit;
                double dist = eye.distanceTo(o.aim());
                if (dist > reach || dist >= bestD || (hit = this.mc.world.raycast(new RaycastContext(eye, end = eye.add(o.aim().subtract(eye).multiply(1.05)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, (Entity)p))).getType() != HitResult.Type.BLOCK || !hit.getBlockPos().equals((Object)o.click()) || hit.getSide() != o.face()) continue;
                best = o;
                bestD = dist;
            }
        }
        return best;
    }

    private double[] updateTower(ClientPlayerEntity p) {
        BlockHitResult hit;
        boolean above;
        if (this.tick - this.taskStart > 70 || this.towerBlocks >= 3) {
            this.logEv("tower", "blocks", this.towerBlocks, "ticks", this.tick - this.taskStart);
            this.endTask();
            return null;
        }
        if (!Items.isBuildBlock(p.getMainHandStack())) {
            this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isBuildBlock));
            return null;
        }
        if (p.isOnGround() && p.getY() < this.towerBaseY - 0.3) {
            this.logEv("tower", "blocks", this.towerBlocks, "ticks", this.tick - this.taskStart, "knockedOff", true);
            this.endTask();
            return null;
        }
        if (this.target != null && Fighter.distToBox(p.getEyePos(), this.target.getBoundingBox()) < 2.0 && this.towerBlocks < 2) {
            this.logEv("tower", "blocks", this.towerBlocks, "ticks", this.tick - this.taskStart, "enemyClose", true);
            this.endTask();
            return null;
        }
        Vec3d eye = p.getEyePos();
        double[] err = this.aim.lookAt(p, eye, p.getX(), p.getY() - 3.0, p.getZ(), 2.5, false);
        this.towerJump = p.getPitch() > 60.0f;
        BlockPos spot = BlockPos.ofFloored((double)p.getX(), (double)(this.towerBaseY + 0.01), (double)p.getZ());
        boolean free = this.mc.world.getBlockState(spot).isAir();
        boolean bl = above = !p.isOnGround() && p.getY() - this.towerBaseY >= 1.15;
        if (above && free && p.getPitch() > 70.0f && (hit = this.clip(p, RaycastContext.FluidHandling.NONE)).getType() == HitResult.Type.BLOCK && hit.getSide() == Direction.UP && hit.getBlockPos().up().equals((Object)spot)) {
            this.useDown = true;
            ++this.towerBlocks;
            this.towerBaseY = spot.getY() + 1;
        }
        if (!this.mc.world.getBlockState(BlockPos.ofFloored((double)p.getX(), (double)(p.getY() + 2.2), (double)p.getZ())).isAir()) {
            this.endTask();
        }
        return err;
    }

    private double[] updateWeb(ClientPlayerEntity p, PlayerEntity t) {
        BlockHitResult hit;
        if (this.phase >= 2) {
            return this.updateSecondWeb(p, t);
        }
        double hd = Math.hypot((double)(t.getX() - p.getX()), (double)(t.getZ() - p.getZ()));
        if (this.phase == 0 && (hd < 1.4 || hd > 5.5 || this.inWeb((Entity)t))) {
            this.logEv("taskAbort", "task", "WEB", "dist", hd);
            this.endTask();
            return null;
        }
        if (this.tick - this.taskStart > 15) {
            this.logEv("webFail", "hit", this.mc.crosshairTarget == null ? null : this.mc.crosshairTarget.getType().name(), "dist", Math.hypot((double)(t.getX() - p.getX()), (double)(t.getZ() - p.getZ())));
            this.webReadyAt = this.tick + 20;
            this.endTask();
            return null;
        }
        if (this.phase == 1) {
            if (this.mc.world.getBlockState(this.webPos).isOf(Blocks.COBWEB)) {
                this.webReadyAt = this.tick + 60;
                if (this.lastObs != null && this.policy.secondWeb(this.lastObs)) {
                    this.nextPhase();
                } else {
                    this.endTask();
                }
            } else if (this.tick - this.phaseStart > 4) {
                this.phase = 0;
            }
            return null;
        }
        if (!Items.isCobweb(p.getMainHandStack())) {
            this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isCobweb));
            return null;
        }
        Vec3d eye = p.getEyePos();
        boolean coming = (t.getX() - t.lastX) * (p.getX() - t.getX()) + (t.getZ() - t.lastZ) * (p.getZ() - t.getZ()) > 0.0;
        double mx = (t.getX() - t.lastX) * (double)(coming ? 4 : 2);
        double mz = (t.getZ() - t.lastZ) * (double)(coming ? 4 : 2);
        double px = t.getX() + mx;
        double pz = t.getZ() + mz;
        double h = Math.hypot((double)(px - eye.x), (double)(pz - eye.z));
        double k = Math.max((double)0.0, (double)((h - 0.45) / h));
        double floorY = Math.floor((double)(t.getY() + 0.01));
        double[] err = this.aim.lookAt(p, eye, eye.x + (px - eye.x) * k, floorY + 0.01, eye.z + (pz - eye.z) * k, 1.8, false);
        this.mc.gameRenderer.updateCrosshairTarget(1.0f);
        HitResult ItemStackParticleEffect = this.mc.crosshairTarget;
        if (ItemStackParticleEffect instanceof BlockHitResult && (hit = (BlockHitResult)ItemStackParticleEffect).getType() == HitResult.Type.BLOCK && hit.getSide() == Direction.UP) {
            Box reach;
            boolean catches;
            BlockPos place = hit.getBlockPos().up();
            Box box = new Box(place);
            boolean bl = catches = box.intersects(reach = t.getBoundingBox().expand(0.25, 0.0, 0.25)) || box.intersects(reach.offset(mx, 0.0, mz));
            if (catches && !box.intersects(p.getBoundingBox()) && this.mc.world.getBlockState(place).isAir()) {
                this.useDown = true;
                this.webPos = place;
                this.lastUtil = this.tick;
                this.hitsSinceUtil = 0;
                this.logEv("web", "dist", Math.hypot((double)(t.getX() - p.getX()), (double)(t.getZ() - p.getZ())), "ticks", this.tick - this.taskStart);
                this.nextPhase();
            }
        }
        return err;
    }

    private double[] updateSecondWeb(ClientPlayerEntity p, PlayerEntity t) {
        BlockHitResult hit;
        BlockPos above = this.webPos.up();
        boolean placed = this.mc.world.getBlockState(above).isOf(Blocks.COBWEB);
        if (placed || !this.mc.world.getBlockState(this.webPos).isOf(Blocks.COBWEB) || this.tick - this.phaseStart > 10 || !new Box(this.webPos).intersects(t.getBoundingBox().expand(0.1))) {
            if (placed) {
                this.logEv("web2", "ticks", this.tick - this.taskStart);
            }
            this.endTask();
            return null;
        }
        if (!Items.isCobweb(p.getMainHandStack())) {
            if (this.countItems((Predicate<ItemStack>)((Predicate)Items::isCobweb)) == 0) {
                this.endTask();
            } else {
                this.holdItem(p, (Predicate<ItemStack>)((Predicate)Items::isCobweb));
            }
            return null;
        }
        Vec3d eye = p.getEyePos();
        double ax = MathHelper.clamp((double)eye.x, (double)((double)this.webPos.getX() + 0.05), (double)((double)this.webPos.getX() + 0.95));
        double az = MathHelper.clamp((double)eye.z, (double)((double)this.webPos.getZ() + 0.05), (double)((double)this.webPos.getZ() + 0.95));
        double[] err = this.aim.lookAt(p, eye, ax, (double)this.webPos.getY() + 0.99, az, 2.0, false);
        this.mc.gameRenderer.updateCrosshairTarget(1.0f);
        HitResult ItemStackParticleEffect = this.mc.crosshairTarget;
        if (ItemStackParticleEffect instanceof BlockHitResult && (hit = (BlockHitResult)ItemStackParticleEffect).getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals((Object)this.webPos) && hit.getSide() == Direction.UP && this.mc.world.getBlockState(above).isAir() && !new Box(above).intersects(p.getBoundingBox())) {
            this.useDown = true;
        }
        return err;
    }

    private double[] breakWeb(ClientPlayerEntity p) {
        BlockHitResult hit;
        BlockPos web = this.webIn((Entity)p);
        if (web == null) {
            this.stopMining();
            return null;
        }
        if (!this.mining) {
            this.logEv("webCut", "water", this.countItems((Predicate<ItemStack>)((Predicate)Items::isWaterBucket)), "starts", this.webWaterStarts);
        }
        if (Items.weaponScore(p.getMainHandStack()) <= 0.0) {
            this.ensureWeapon(p);
        }
        Vec3d eye = p.getEyePos();
        double[] err = this.aim.lookAt(p, eye, (double)web.getX() + 0.5, (double)web.getY() + 0.5, (double)web.getZ() + 0.5, 1.6, false);
        this.mc.gameRenderer.updateCrosshairTarget(1.0f);
        HitResult ItemStackParticleEffect = this.mc.crosshairTarget;
        if (ItemStackParticleEffect instanceof BlockHitResult && (hit = (BlockHitResult)ItemStackParticleEffect).getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals((Object)web)) {
            if (this.mc.interactionManager.updateBlockBreakingProgress(web, hit.getSide())) {
                p.swingHand(Hand.MAIN_HAND);
            }
            this.mining = true;
        }
        return err;
    }

    private double[] navigate(ClientPlayerEntity p, PlayerEntity t, Obs o, Action a) {
        BlockHitResult hit;
        Predicate tool;
        boolean escaping;
        double moved = Math.hypot((double)(p.getX() - p.lastX), (double)(p.getZ() - p.lastZ));
        this.wallTicks = p.horizontalCollision && moved < 0.03 && a.forward > 0 ? this.wallTicks + 1 : 0;
        int n = this.noSightTicks = o.los ? 0 : this.noSightTicks + 1;
        if (this.wallTicks >= 6 || this.noSightTicks >= 4) {
            this.navUntil = this.tick + 20;
        }
        boolean bl = escaping = o.inLava || o.inWeb || o.lavaNear;
        if (this.tick >= this.navUntil || a.forward < 0 || escaping || a.eat || o.los && o.dist <= 3.0) {
            this.navPath = null;
            return null;
        }
        if (this.navPath == null || this.tick - this.navPathAt >= 5) {
            if (this.navPath == null) {
                this.logEv("nav", "wall", this.wallTicks, "los", o.los, "d", o.dist);
            }
            this.navPath = this.findPath(p, t);
            this.navPathAt = this.tick;
        }
        Vec3d eye = p.getEyePos();
        if (this.navPath != null && this.navPath.size() > 1) {
            BlockPos next = (BlockPos)this.navPath.get(1);
            if (this.navPath.size() > 2 && Math.hypot((double)((double)next.getX() + 0.5 - p.getX()), (double)((double)next.getZ() + 0.5 - p.getZ())) < 0.6) {
                next = (BlockPos)this.navPath.get(2);
            }
            this.navWalk = true;
            this.navJump = p.isOnGround() && (next.getY() > MathHelper.floor((double)(p.getY() + 0.01)) || p.horizontalCollision);
            return this.aim.lookAt(p, eye, (double)next.getX() + 0.5, eye.y - 0.3, (double)next.getZ() + 0.5, 1.2, false);
        }
        BlockPos block = this.digTarget(p, t);
        if (block == null) {
            return null;
        }
        this.navDig = true;
        BlockState state = this.mc.world.getBlockState(block);
        Predicate predicate = tool = state.isIn(BlockTags.AXE_MINEABLE) ? Items::isAxe : Items::isPickaxe;
        if (this.countItems((Predicate<ItemStack>)tool) > 0) {
            this.holdItem(p, (Predicate<ItemStack>)tool);
        }
        double[] err = this.aim.lookAt(p, eye, (double)block.getX() + 0.5, (double)block.getY() + 0.5, (double)block.getZ() + 0.5, 1.6, false);
        this.mc.gameRenderer.updateCrosshairTarget(1.0f);
        HitResult ItemStackParticleEffect = this.mc.crosshairTarget;
        if (ItemStackParticleEffect instanceof BlockHitResult && (hit = (BlockHitResult)ItemStackParticleEffect).getType() == HitResult.Type.BLOCK && this.canDig(hit.getBlockPos())) {
            if (this.mc.interactionManager.updateBlockBreakingProgress(hit.getBlockPos(), hit.getSide())) {
                p.swingHand(Hand.MAIN_HAND);
            }
            this.mining = true;
        }
        return err;
    }

    private List<BlockPos> findPath(ClientPlayerEntity p, PlayerEntity t) {
        BlockPos start = BlockPos.ofFloored((double)p.getX(), (double)(p.getY() + 0.01), (double)p.getZ());
        for (int i = 0; i < 4 && !this.solid(start.down()); ++i) {
            start = start.down();
        }
        int tY = MathHelper.floor((double)(t.getY() + 0.01));
        HashMap from = new HashMap();
        ArrayDeque queue = new ArrayDeque();
        from.put((Object)start, (Object)start);
        queue.add((Object)start);
        while (!queue.isEmpty() && from.size() < 2500) {
            BlockPos cur = (BlockPos)queue.poll();
            if (Math.hypot((double)((double)cur.getX() + 0.5 - t.getX()), (double)((double)cur.getZ() + 0.5 - t.getZ())) <= 2.2 && Math.abs((int)(cur.getY() - tY)) <= 1) {
                ArrayList path = new ArrayList();
                BlockPos n = cur;
                while (!n.equals((Object)start)) {
                    path.add(0, (Object)n);
                    n = (BlockPos)from.get((Object)n);
                }
                path.add(0, (Object)start);
                return path;
            }
            for (Direction d : Direction.Type.HORIZONTAL) {
                BlockPos side = cur.offset(d);
                if (Math.abs((int)(side.getX() - start.getX())) > 14 || Math.abs((int)(side.getZ() - start.getZ())) > 14) continue;
                BlockPos n = null;
                if (this.free(side) && this.free(side.up())) {
                    BlockPos down;
                    for (int drop = 0; drop <= 3 && n == null && this.free(down = side.down(drop)); ++drop) {
                        if (!this.solid(down.down())) continue;
                        n = down;
                    }
                } else if (this.free(cur.up(2)) && this.free(side.up()) && this.free(side.up(2))) {
                    n = side.up();
                }
                if (n == null || from.containsKey(n)) continue;
                from.put(n, (Object)cur);
                queue.add((Object)n);
            }
        }
        return null;
    }

    private boolean free(BlockPos pos) {
        BlockState st = this.mc.world.getBlockState(pos);
        return st.getCollisionShape((BlockView)this.mc.world, pos).isEmpty() && !st.getFluidState().isIn(FluidTags.LAVA) && !st.isOf(Blocks.FIRE) && !st.isOf(Blocks.COBWEB);
    }

    private boolean solid(BlockPos pos) {
        return !this.mc.world.getBlockState(pos).getCollisionShape((BlockView)this.mc.world, pos).isEmpty();
    }

    private boolean canDig(BlockPos pos) {
        float speed = this.mc.world.getBlockState(pos).getHardness((BlockView)this.mc.world, pos);
        return speed >= 0.0f && speed <= 5.0f && !this.mc.world.getBlockState(pos).isAir();
    }

    private BlockPos digTarget(ClientPlayerEntity p, PlayerEntity t) {
        Vec3d eye = p.getEyePos();
        for (Vec3d goal : new Vec3d[]{t.getEyePos(), t.getEntityPos().add(0.0, -0.5, 0.0)}) {
            BlockHitResult hit = this.mc.world.raycast(new RaycastContext(eye, goal, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)p));
            if (hit.getType() != HitResult.Type.BLOCK || !(eye.distanceTo(hit.getPos()) < p.getBlockInteractionRange() - 0.3) || !this.canDig(hit.getBlockPos())) continue;
            return hit.getBlockPos();
        }
        return null;
    }

    private void stopMining() {
        if (!this.mining) {
            return;
        }
        this.mining = false;
        if (this.mc.interactionManager != null) {
            this.mc.interactionManager.cancelBlockBreaking();
        }
    }

    private BlockPos webIn(Entity e) {
        Box b = e.getBoundingBox().contract(0.001);
        for (BlockPos pos : BlockPos.iterate((BlockPos)BlockPos.ofFloored((double)b.minX, (double)b.minY, (double)b.minZ), (BlockPos)BlockPos.ofFloored((double)b.maxX, (double)b.maxY, (double)b.maxZ))) {
            if (!this.mc.world.getBlockState(pos).isOf(Blocks.COBWEB)) continue;
            return pos.toImmutable();
        }
        return null;
    }

    private boolean inWeb(Entity e) {
        return this.webIn(e) != null;
    }

    private BlockHitResult clip(ClientPlayerEntity p, RaycastContext.FluidHandling fluid) {
        Vec3d eye = p.getEyePos();
        Vec3d end = eye.add(p.getRotationVec(1.0f).multiply(p.getBlockInteractionRange()));
        return this.mc.world.raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.OUTLINE, fluid, (Entity)p));
    }

    private void applyInput(Input in) {
        GameOptions o = this.mc.options;
        o.forwardKey.setPressed(in.forward);
        o.backKey.setPressed(in.back);
        o.leftKey.setPressed(in.left);
        o.rightKey.setPressed(in.right);
        o.jumpKey.setPressed(in.jump);
        o.sprintKey.setPressed(in.sprint);
        o.useKey.setPressed(this.eating != null || this.useDown);
        this.keysHeld = true;
    }

    private void releaseKeys() {
        this.stopMining();
        if (!this.keysHeld) {
            return;
        }
        GameOptions o = this.mc.options;
        o.forwardKey.setPressed(false);
        o.backKey.setPressed(false);
        o.leftKey.setPressed(false);
        o.rightKey.setPressed(false);
        o.jumpKey.setPressed(false);
        o.sprintKey.setPressed(false);
        o.useKey.setPressed(false);
        this.keysHeld = false;
    }

    private PlayerEntity pickTarget(ClientPlayerEntity p) {
        AbstractClientPlayerEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (AbstractClientPlayerEntity e : this.mc.world.getPlayers()) {
            double d;
            if (e == p || e.isDead() || e.isSpectator() || e.isCreative() || this.config.allies.contains((Object)e.getNameForScoreboard().toLowerCase(Locale.ROOT)) || (d = Math.hypot((double)(e.getX() - p.getX()), (double)(e.getZ() - p.getZ()))) > 64.0) continue;
            int n = e == this.target ? 3 : 0;
            double score = d - (double)n;
            if (!(score < bestScore)) continue;
            bestScore = score;
            best = e;
        }
        if (best != this.target) {
            this.target = best;
            this.aim.reset();
            this.lastDist = null;
            if (best != null) {
                this.logEv("target", "name", best.getNameForScoreboard());
            }
        }
        return best;
    }

    private Obs observe(ClientPlayerEntity p, PlayerEntity t) {
        double tdz;
        Obs o = new Obs();
        Vec3d eye = p.getEyePos();
        o.dist = Fighter.distToBox(eye, t.getBoundingBox());
        o.hdist = Math.hypot((double)(t.getX() - p.getX()), (double)(t.getZ() - p.getZ()));
        double wantYaw = Math.toDegrees((double)Math.atan2((double)(-(t.getX() - eye.x)), (double)(t.getZ() - eye.z)));
        o.aimErr = Math.abs((double)HumanAim.wrap(wantYaw - (double)p.getYaw()));
        double tYaw = Math.toRadians((double)t.getHeadYaw());
        double tdx = p.getX() - t.getX();
        double tl = Math.hypot((double)tdx, (double)(tdz = p.getZ() - t.getZ()));
        if (tl == 0.0) {
            tl = 1.0;
        }
        o.tgtFacing = (-Math.sin((double)tYaw) * tdx + Math.cos((double)tYaw) * tdz) / tl;
        o.closing = this.lastDist == null ? 0.0 : this.lastDist - o.dist;
        this.lastDist = o.dist;
        o.gapples = this.countItems((Predicate<ItemStack>)((Predicate)Items::isHeal));
        Track tr = this.track(t);
        double tDelay = 20.0 / Items.weaponStats(t.getMainHandStack()).speed();
        o.tgtStr = tr.lastSwing == Integer.MIN_VALUE ? 1.0 : Math.min((double)1.0, (double)(((double)(this.tick - tr.lastSwing) + 1.5) / tDelay));
        o.dy = t.getY() - p.getY();
        o.hp = Fighter.hp((LivingEntity)p);
        o.tgtHp = Fighter.hp((LivingEntity)t);
        o.str = p.getAttackCooldownProgress(1.5f);
        o.strNow = p.getAttackCooldownProgress(0.5f);
        o.tgtHurtAgo = Math.min((int)20, (int)(this.tick - tr.lastHurt));
        o.meHurtAgo = Math.min((int)20, (int)(this.tick - this.lastHurtTick));
        o.onGround = p.isOnGround();
        o.vy = p.getVelocity().y;
        o.sprinting = p.isSprinting();
        o.eating = this.eating != null;
        o.tgtEating = t.isUsingItem() && Items.isHeal(t.getActiveItem());
        o.regen = p.hasStatusEffect(StatusEffects.REGENERATION);
        o.absorption = p.getAbsorptionAmount() > 0.0f;
        o.justHit = this.justHit;
        o.slowHeals = this.countItems((Predicate<ItemStack>)((Predicate)Items::isSlowHeal));
        o.fastHeals = this.countItems((Predicate<ItemStack>)((Predicate)Items::isFastHeal));
        o.hasBow = this.countItems((Predicate<ItemStack>)((Predicate)Items::isBow)) > 0;
        o.hasCrossbow = this.countItems((Predicate<ItemStack>)((Predicate)Items::isCrossbow)) > 0;
        o.crossbowCharged = this.countItems((Predicate<ItemStack>)((Predicate)Items::isChargedCrossbow)) > 0;
        o.webReady = this.tick >= this.webReadyAt;
        o.lavaReady = this.tick >= this.lavaReadyAt;
        o.hitsSinceUtil = this.hitsSinceUtil;
        o.utilAgo = this.tick - this.lastUtil;
        o.ownWaterLeft = this.ownWaterToTake(p) != null;
        o.arrows = this.countItems((Predicate<ItemStack>)((Predicate)Items::isArrow));
        o.lavaBuckets = this.countItems((Predicate<ItemStack>)((Predicate)Items::isLavaBucket));
        o.waterBuckets = this.countItems((Predicate<ItemStack>)((Predicate)Items::isWaterBucket));
        o.cobwebs = this.countItems((Predicate<ItemStack>)((Predicate)Items::isCobweb));
        o.onFire = p.isOnFire();
        o.inWater = p.isTouchingWater();
        o.inLava = p.isInLava();
        o.inWeb = this.inWeb((Entity)p);
        o.fallDanger = this.fallDanger(p);
        if (!o.inWeb) {
            this.webWaterStarts = 0;
        }
        o.webWaterStarts = this.webWaterStarts;
        o.fireResist = p.hasStatusEffect(StatusEffects.FIRE_RESISTANCE);
        o.lavaNear = this.lavaAround(p.getBlockPos(), 1);
        o.lavaToPickUp = this.lavaToPickUp(p) != null;
        o.lavaTapReady = this.tick - this.lavaPlacedAt >= 8 && this.tick - this.lavaPlacedAt < 100 && t.isOnFire() && this.ownLavaInReach(p) != null;
        o.arrowComing = this.arrowComing(p);
        o.hazardStrafe = o.dist < 4.5 ? this.hazardStrafe(p, t) : 0;
        o.emptyBuckets = this.countItems((Predicate<ItemStack>)((Predicate)Items::isEmptyBucket));
        o.lavaNearTicks = this.lavaNearTicks = o.lavaNear ? this.lavaNearTicks + 1 : 0;
        o.lavaJustPlaced = this.tick - this.lavaPlacedAt < 30;
        o.buildBlocks = this.countItems((Predicate<ItemStack>)((Predicate)Items::isBuildBlock));
        o.drainable = this.tick >= this.drainReadyAt && this.waterToDrain(p, t) != null;
        BlockPos myWeb = o.inWeb ? this.webIn((Entity)p) : null;
        o.webWaterSpot = myWeb != null && this.tick >= this.noWaterSpotUntil && this.waterSpotForWeb(p, myWeb) != null;
        o.tgtElevated = t.getY() - p.getY() > 1.8 && t.isOnGround();
        o.elevated = p.getY() - t.getY() > 1.8 && p.isOnGround();
        o.calmTicks = this.tick - this.lastDamageTick;
        if (o.inLava || o.lavaNear) {
            int[] keys = this.lavaEscape(p);
            o.escapeForward = keys[0];
            o.escapeStrafe = keys[1];
        }
        o.tgtOnGround = t.isOnGround();
        o.tgtOnFire = t.isOnFire();
        o.tgtInLava = t.isInLava();
        o.tgtInWater = t.isTouchingWater();
        o.tgtInWeb = this.inWeb((Entity)t);
        o.tgtBow = t.isUsingItem() && Items.isBow(t.getActiveItem());
        o.tgtBowCharge = o.tgtBow ? t.getItemUseTime() : 0;
        ItemStack off = p.getOffHandStack();
        o.hasShield = Items.isShield(off) || this.countItems((Predicate<ItemStack>)((Predicate)Items::isShield)) > 0;
        o.shieldReady = Items.isShield(off) && !p.getItemCooldownManager().isCoolingDown(off);
        o.blocking = p.isBlocking();
        o.hasAxe = this.countItems((Predicate<ItemStack>)((Predicate)Items::isAxe)) > 0;
        o.tgtBlocking = t.isBlocking();
        BlockHitResult sight = this.mc.world.raycast(new RaycastContext(eye, t.getEyePos(), RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)p));
        o.los = sight.getType() == HitResult.Type.MISS;
        return o;
    }

    private int[] lavaEscape(ClientPlayerEntity p) {
        double r = Math.toRadians((double)p.getYaw());
        int[] best = new int[]{-1, 0};
        double bestScore = Double.MAX_VALUE;
        for (int f = -1; f <= 1; ++f) {
            for (int s = -1; s <= 1; ++s) {
                if (f == 0 && s == 0) continue;
                double dx = (double)s * Math.cos((double)r) - (double)f * Math.sin((double)r);
                double dz = (double)f * Math.cos((double)r) + (double)s * Math.sin((double)r);
                double len = Math.hypot((double)dx, (double)dz);
                dx /= len;
                dz /= len;
                double score = 0.0;
                for (double d = 0.5; d <= 3.0; d += 0.5) {
                    boolean wall;
                    BlockPos pos = BlockPos.ofFloored((double)(p.getX() + dx * d), (double)(p.getY() + 0.1), (double)(p.getZ() + dz * d));
                    boolean lava = this.mc.world.getFluidState(pos).isIn(FluidTags.LAVA) || this.mc.world.getFluidState(pos.down()).isIn(FluidTags.LAVA);
                    boolean bl = wall = !this.mc.world.getBlockState(pos).getCollisionShape((BlockView)this.mc.world, pos).isEmpty();
                    if (wall) {
                        score += 10.0;
                        break;
                    }
                    if (lava) {
                        score += 3.5 - d;
                        continue;
                    }
                    if (p.isInLava()) break;
                }
                if (!(score < bestScore)) continue;
                bestScore = score;
                best = new int[]{f, s};
            }
        }
        return best;
    }

    private BlockPos ownLavaInReach(ClientPlayerEntity p) {
        this.placedLava.removeIf(pos -> pos == null || !this.mc.world.getFluidState(pos).isEqualAndStill((Fluid)Fluids.LAVA));
        Vec3d eye = p.getEyePos();
        for (BlockPos pos2 : this.placedLava) {
            if (!(eye.distanceTo(Vec3d.ofCenter((Vec3i)pos2)) < p.getBlockInteractionRange() - 0.4)) continue;
            return pos2;
        }
        return null;
    }

    private boolean arrowComing(ClientPlayerEntity p) {
        for (PersistentProjectileEntity ar : this.mc.world.getNonSpectatingEntities(PersistentProjectileEntity.class, p.getBoundingBox().expand(12.0))) {
            if (ar.getOwner() == p) continue;
            Vec3d v = ar.getVelocity();
            Vec3d to = p.getEntityPos().add(0.0, 1.0, 0.0).subtract(ar.getEntityPos());
            if (!(v.lengthSquared() > 0.25) || !(v.normalize().dotProduct(to.normalize()) > 0.9)) continue;
            return true;
        }
        return false;
    }

    private int hazardStrafe(ClientPlayerEntity p, PlayerEntity t) {
        int y = MathHelper.floor((double)(t.getY() + 0.01));
        int cx = MathHelper.floor((double)t.getX());
        int cz = MathHelper.floor((double)t.getZ());
        double best = 99.0;
        double vx = 0.0;
        double vz = 0.0;
        for (int dx = -3; dx <= 3; ++dx) {
            for (int dz = -3; dz <= 3; ++dz) {
                double d;
                BlockState st;
                if (dx == 0 && dz == 0 || !(st = this.mc.world.getBlockState(new BlockPos(cx + dx, y, cz + dz))).getFluidState().isIn(FluidTags.LAVA) && !st.isOf(Blocks.COBWEB) || !((d = (double)(dx * dx + dz * dz)) < best)) continue;
                best = d;
                vx = (double)(cx + dx) + 0.5 - t.getX();
                vz = (double)(cz + dz) + 0.5 - t.getZ();
            }
        }
        if (best == 99.0) {
            return 0;
        }
        double len = Math.hypot((double)vx, (double)vz);
        double r = Math.toRadians((double)p.getYaw());
        double side = (Math.cos((double)r) * vx + Math.sin((double)r) * vz) / len;
        if (Math.abs((double)side) < 0.3) {
            return 0;
        }
        return side < 0.0 ? 1 : -1;
    }

    private boolean fallDanger(ClientPlayerEntity p) {
        if (p.isOnGround() || p.isTouchingWater() || p.isInLava() || p.fallDistance < 4.0 || p.getVelocity().y > -0.3) {
            return false;
        }
        BlockPos c = p.getBlockPos();
        for (int d = 1; d <= 4; ++d) {
            BlockPos pos = c.down(d);
            if (this.mc.world.getBlockState(pos).getCollisionShape((BlockView)this.mc.world, pos).isEmpty()) continue;
            return true;
        }
        return false;
    }

    private boolean lavaAround(BlockPos c, int r) {
        for (int dx = -r; dx <= r; ++dx) {
            for (int dz = -r; dz <= r; ++dz) {
                for (int dy = -1; dy <= 0; ++dy) {
                    if (!this.mc.world.getFluidState(c.add(dx, dy, dz)).isIn(FluidTags.LAVA)) continue;
                    return true;
                }
            }
        }
        return false;
    }

    static double distToBox(Vec3d p, Box b) {
        double dx = Math.max((double)Math.max((double)(b.minX - p.x), (double)0.0), (double)(p.x - b.maxX));
        double dy = Math.max((double)Math.max((double)(b.minY - p.y), (double)0.0), (double)(p.y - b.maxY));
        double dz = Math.max((double)Math.max((double)(b.minZ - p.z), (double)0.0), (double)(p.z - b.maxZ));
        return Math.sqrt((double)(dx * dx + dy * dy + dz * dz));
    }

    private static float hp(LivingEntity e) {
        return e.getHealth() + e.getAbsorptionAmount();
    }

    private Track track(PlayerEntity e) {
        return (Track)this.tracks.computeIfAbsent((Object)e.getId(), k -> new Track());
    }

    private void trackPlayers(ClientPlayerEntity p) {
        for (AbstractClientPlayerEntity e : this.mc.world.getPlayers()) {
            if (e == p) continue;
            Track tr = this.track((PlayerEntity)e);
            if (e.handSwinging && e.handSwingTicks < 0) {
                tr.lastSwing = this.tick;
            }
            if (e == this.target && e.isBlocking() && !tr.blocking) {
                this.logEv("tgtBlock", new Object[0]);
            }
            tr.blocking = e.isBlocking();
            boolean meleeHit = false;
            if (e.hurtTime > tr.prevHurtTime) {
                tr.lastHurt = this.tick;
                for (Swing sw : this.pendingSwings) {
                    if (sw.target != e || sw.confirmed != null) continue;
                    sw.confirmed = this.tick;
                    meleeHit = true;
                    ++this.hitsSinceUtil;
                    break;
                }
            }
            tr.prevHurtTime = e.hurtTime;
            float hp = Fighter.hp((LivingEntity)e);
            if (tr.prevHp >= 0.0f && hp < tr.prevHp) {
                if (e == this.target) {
                    this.lastDamageTick = this.tick;
                }
                boolean attributed = false;
                for (Swing sw : this.pendingSwings) {
                    if (sw.target != e || sw.dmg != null || this.tick - sw.tick > 4) continue;
                    sw.dmg = tr.prevHp - hp;
                    attributed = true;
                    break;
                }
                if (!attributed && !meleeHit && e == this.target) {
                    String cause = e.isInLava() ? "lava" : (e.isOnFire() ? "fire" : (this.tick - this.lastShot < 60 ? "arrow" : "other"));
                    this.logEv("tgtDmg", "dmg", Float.valueOf((float)(tr.prevHp - hp)), "cause", cause);
                }
            }
            tr.prevHp = hp;
        }
        if (this.tick % 200 == 0) {
            this.tracks.keySet().removeIf(id -> this.mc.world.getEntityById(id.intValue()) == null);
        }
    }

    private void checkPendingSwings() {
        Iterator it = this.pendingSwings.iterator();
        while (it.hasNext()) {
            Swing sw = (Swing)it.next();
            if (this.tick - sw.tick < 4) continue;
            if (sw.confirmed != null) {
                ++this.stats.hits;
                if (sw.dmg != null) {
                    this.stats.dealt += sw.dmg.doubleValue();
                }
                this.logEv("hit", "st", sw.tick, "dmg", sw.dmg, "crit", sw.crit, "sprint", sw.sprint, "str", sw.str, "dist", sw.dist);
            } else {
                this.logEv("miss", "crit", sw.crit, "sprint", sw.sprint, "str", sw.str, "dist", sw.dist, "tgtHurtAgo", this.tick - this.track((PlayerEntity)sw.target).lastHurt);
            }
            it.remove();
        }
    }

    private void trackSelf(ClientPlayerEntity p) {
        this.justHit = p.hurtTime > this.prevSelfHurt;
        this.prevSelfHurt = p.hurtTime;
        float hp = Fighter.hp((LivingEntity)p);
        if (this.lastHp >= 0.0f && (double)hp < (double)this.lastHp - 1.0E-4) {
            this.onHurt(p, this.lastHp - hp);
        }
        this.lastHp = hp;
    }

    private void onHurt(ClientPlayerEntity p, double dmg) {
        this.lastHurtTick = this.tick;
        this.lastDamageTick = this.tick;
        this.stats.taken += dmg;
        Double dist = this.target == null ? null : Double.valueOf((double)Fighter.distToBox(p.getEyePos(), this.target.getBoundingBox()));
        Double tstr = null;
        if (this.target != null) {
            Track tr = this.track(this.target);
            if (tr.lastSwing != Integer.MIN_VALUE) {
                tstr = Math.min((double)1.0, (double)((double)(this.tick - tr.lastSwing) / 12.5));
            }
        }
        int strafe = this.mc.options.leftKey.isPressed() ? 1 : (this.mc.options.rightKey.isPressed() ? -1 : 0);
        this.logEv("hurt", "dmg", dmg, "hp", Float.valueOf((float)p.getHealth()), "dist", dist, "str", Float.valueOf((float)p.getAttackCooldownProgress(0.5f)), "tstr", tstr, "onGround", p.isOnGround(), "sprint", p.isSprinting(), "eating", this.eating != null, "strafe", strafe, "fire", p.isOnFire(), "lava", p.isInLava(), "web", this.inWeb((Entity)p), "blocking", p.isBlocking(), "task", this.task.name());
    }

    private void walkTest(ClientPlayerEntity p, Input in) {
        if (this.walkTestYaw == null) {
            this.walkTestYaw = Float.valueOf((float)((float)Math.round((float)(p.getYaw() / 90.0f)) * 90.0f));
        }
        p.setYaw(this.walkTestYaw.floatValue());
        p.setPitch(0.0f);
        if (++this.walkTestTimer >= 40) {
            this.walkTestTimer = 0;
            this.walkTestPhase = (this.walkTestPhase + 1) % 4;
        }
        in.forward = this.walkTestPhase == 0 || this.walkTestPhase == 2;
        in.sprint = this.walkTestPhase == 2;
    }

    private void wander(ClientPlayerEntity p, Input in) {
        double d;
        Vec3d me = p.getEntityPos();
        Vec3d goal = null;
        double best = 12.0;
        for (ItemEntity e : this.mc.world.getNonSpectatingEntities(ItemEntity.class, p.getBoundingBox().expand(12.0))) {
            double d2 = Math.hypot((double)(e.getX() - me.x), (double)(e.getZ() - me.z));
            if (!(d2 < best)) continue;
            best = d2;
            goal = e.getEntityPos();
        }
        if (goal == null && this.config.center != null && (d = Math.hypot((double)(this.config.center[0] - me.x), (double)(this.config.center[1] - me.z))) > 4.0) {
            goal = new Vec3d(this.config.center[0], me.y, this.config.center[1]);
        }
        if (this.gearCooldown == 0 && this.eating == null) {
            this.manageGear(p);
        }
        if (this.eating == null && p.getHungerManager().getFoodLevel() <= 14 && this.countItems((Predicate<ItemStack>)((Predicate)Items::isFood)) > 0) {
            this.startEating(p, (Predicate<ItemStack>)((Predicate)Items::isFood), "food");
        }
        if (goal == null) {
            return;
        }
        Vec3d eye = p.getEyePos();
        this.aim.lookAt(p, eye, goal.x, eye.y - 0.3, goal.z, 0.7, false);
        in.forward = true;
        in.sprint = best > 4.0;
        in.jump = p.horizontalCollision && p.isOnGround();
        this.avoidHazards(p, in);
    }

    private boolean avoidHazards(ClientPlayerEntity p, Input in) {
        int fwd = (in.forward ? 1 : 0) - (in.back ? 1 : 0);
        int side = (in.left ? 1 : 0) - (in.right ? 1 : 0);
        if (fwd == 0 && side == 0) {
            return false;
        }
        if (p.isInLava() || this.inWeb((Entity)p)) {
            return false;
        }
        if (this.safeDirection(p, fwd, side)) {
            return false;
        }
        double want = Math.atan2((double)side, (double)fwd);
        int bestF = 0;
        int bestS = 0;
        double bestDiff = Double.MAX_VALUE;
        for (int f = -1; f <= 1; ++f) {
            for (int s = -1; s <= 1; ++s) {
                double diff;
                if (f == 0 && s == 0 || f == fwd && s == side || !((diff = Math.abs((double)MathHelper.wrapDegrees((double)Math.toDegrees((double)(Math.atan2((double)s, (double)f) - want))))) <= 100.0) || !(diff < bestDiff) || !this.safeDirection(p, f, s)) continue;
                bestDiff = diff;
                bestF = f;
                bestS = s;
            }
        }
        in.forward = bestF > 0;
        in.back = bestF < 0;
        in.left = bestS > 0;
        boolean bl = in.right = bestS < 0;
        if (bestF <= 0) {
            in.sprint = false;
        }
        if (bestF == 0 && bestS == 0) {
            in.jump = false;
        }
        return true;
    }

    private boolean safeDirection(ClientPlayerEntity p, int fwd, int side) {
        double r = Math.toRadians((double)p.getYaw());
        double dx = (double)side * Math.cos((double)r) - (double)fwd * Math.sin((double)r);
        double dz = (double)fwd * Math.cos((double)r) + (double)side * Math.sin((double)r);
        double len = Math.hypot((double)dx, (double)dz);
        dx /= len;
        dz /= len;
        int y = MathHelper.floor((double)(p.getY() + 0.01));
        for (double step : new double[]{0.5, 1.0}) {
            BlockPos pos;
            BlockState st;
            double ax = p.getX() + dx * step;
            double az = p.getZ() + dz * step;
            for (int h = 0; h <= 1; ++h) {
                BlockState st2 = this.mc.world.getBlockState(BlockPos.ofFloored((double)ax, (double)(y + h), (double)az));
                if (!st2.getFluidState().isIn(FluidTags.LAVA) && !st2.isOf(Blocks.FIRE) && !st2.isOf(Blocks.COBWEB)) continue;
                return false;
            }
            boolean floor = false;
            for (int d = 1; d <= 4 && !(st = this.mc.world.getBlockState(pos = BlockPos.ofFloored((double)ax, (double)(y - d), (double)az))).getFluidState().isIn(FluidTags.LAVA); ++d) {
                if (st.getCollisionShape((BlockView)this.mc.world, pos).isEmpty()) continue;
                floor = true;
                break;
            }
            if (floor || !p.isOnGround()) continue;
            return false;
        }
        return true;
    }

    private ItemStack slot(ClientPlayerEntity p, int i) {
        return p.playerScreenHandler.getSlot(i).getStack();
    }

    private int countItems(Predicate<ItemStack> pred) {
        ClientPlayerEntity p = this.mc.player;
        int n = 0;
        for (int i = 9; i <= 45; ++i) {
            ItemStack s = this.slot(p, i);
            if (s.isEmpty() || !pred.test((Object)s)) continue;
            n += s.getCount();
        }
        return n;
    }

    private int findSlot(ClientPlayerEntity p, Predicate<ItemStack> pred, int from, int to) {
        for (int i = from; i <= to; ++i) {
            if (!pred.test((Object)this.slot(p, i))) continue;
            return i;
        }
        return -1;
    }

    private boolean clickInventory(ClientPlayerEntity p, int slot, int button, SlotActionType type) {
        boolean moving;
        boolean bl = moving = this.keysHeld || p.isSprinting() || p.getVelocity().horizontalLengthSquared() > 0.0025;
        if (!moving && this.pendingGear == null) {
            this.mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, button, type, (PlayerEntity)p);
            this.gearCooldown = Math.max((int)this.gearCooldown, (int)2);
            return true;
        }
        if (this.pendingGear == null) {
            this.pendingGear = () -> this.mc.interactionManager.clickSlot(p.playerScreenHandler.syncId, slot, button, type, (PlayerEntity)p);
            this.gearQuiet = 2;
        }
        return false;
    }

    private boolean holdItem(ClientPlayerEntity p, Predicate<ItemStack> pred) {
        if (pred.test((Object)p.getMainHandStack())) {
            return true;
        }
        int hot = this.findSlot(p, pred, 36, 44);
        if (hot >= 0) {
            p.getInventory().setSelectedSlot(hot - 36);
            return true;
        }
        if (this.gearCooldown > 0) {
            return false;
        }
        int inv = this.findSlot(p, pred, 9, 35);
        if (inv < 0) {
            return false;
        }
        int free = this.findSlot(p, (Predicate<ItemStack>)((Predicate)ItemStack::isEmpty), 36, 44);
        if (free < 0) {
            free = 44;
        }
        this.clickInventory(p, inv, free - 36, SlotActionType.SWAP);
        this.gearCooldown = 4;
        return false;
    }

    private void ensureWeapon(ClientPlayerEntity p) {
        int best = -1;
        double bestScore = Items.weaponScore(p.getMainHandStack());
        for (int i = 9; i <= 44; ++i) {
            double sc = Items.weaponScore(this.slot(p, i));
            if (!(sc > bestScore + 0.01)) continue;
            bestScore = sc;
            best = i;
        }
        if (best < 0) {
            return;
        }
        ItemStack item = this.slot(p, best);
        this.holdItem(p, (Predicate<ItemStack>)((Predicate)s -> s == item));
    }

    private void equipShield(ClientPlayerEntity p) {
        if (!p.getOffHandStack().isEmpty()) {
            return;
        }
        int s = this.findSlot(p, (Predicate<ItemStack>)((Predicate)Items::isShield), 9, 44);
        if (s < 0) {
            return;
        }
        this.clickInventory(p, s, 40, SlotActionType.SWAP);
        this.gearCooldown = 4;
    }

    private void manageGear(ClientPlayerEntity p) {
        for (int k = 0; k < 4; ++k) {
            int clicked;
            String piece = Items.ARMOR_PIECES[k];
            int armorSlot = 5 + k;
            Items.ArmorInfo worn = Items.armorInfo(this.slot(p, armorSlot));
            int best = -1;
            double bestScore = worn != null ? worn.score() : 0.0;
            for (int i = 9; i <= 44; ++i) {
                Items.ArmorInfo info = Items.armorInfo(this.slot(p, i));
                if (info == null || !info.piece().equals((Object)piece) || !(info.score() > bestScore)) continue;
                bestScore = info.score();
                best = i;
            }
            if (best < 0) continue;
            int n = clicked = worn != null ? armorSlot : best;
            if (worn == null) {
                this.logEv("equip", "item", Items.name(this.slot(p, best)));
            }
            this.clickInventory(p, clicked, 0, SlotActionType.QUICK_MOVE);
            this.gearCooldown = 6 + (int)(Math.random() * 4.0);
            return;
        }
        this.ensureWeapon(p);
        this.equipShield(p);
    }

    private void startEating(ClientPlayerEntity p, Predicate<ItemStack> pred, String kind) {
        if (!this.holdItem(p, pred)) {
            return;
        }
        this.eating = new Eating(kind, this.tick, this.countItems(pred), pred);
        this.logEv("eat", "kind", kind, "hp", Float.valueOf((float)Fighter.hp((LivingEntity)p)), "dist", this.lastDist);
    }

    private void updateEating(ClientPlayerEntity p) {
        boolean ate;
        int ticks = this.tick - this.eating.start();
        boolean bl = ate = this.countItems(this.eating.pred()) < this.eating.countBefore();
        if (ate || ticks > 3 && !p.isUsingItem() || ticks > 60) {
            this.logEv(ate ? "ate" : "eatAbort", "kind", this.eating.kind(), "ticks", ticks);
            this.eating = null;
        }
    }

    public void toggle() {
        boolean bl = this.enabled = !this.enabled;
        if (!this.enabled) {
            this.releaseKeys();
            this.eating = null;
            this.task = Task.NONE;
        }
        this.logEv(this.enabled ? "botOn" : "botOff", new Object[0]);
        String string = this.enabled ? "\u00a7aON" : "\u00a7cOFF";
        this.say("UHC Bot " + string);
    }

    public String status() {
        String string;
        if (!this.enabled) {
            return "Bot is off";
        }
        ClientPlayerEntity p = this.mc.player;
        if (p == null || this.target == null) {
            return "Waiting for an enemy";
        }
        Object[] objectArray = new Object[5];
        objectArray[0] = this.target.getNameForScoreboard();
        objectArray[1] = Math.sqrt((double)p.squaredDistanceTo((Entity)this.target));
        objectArray[2] = Float.valueOf((float)Fighter.hp((LivingEntity)p));
        objectArray[3] = Float.valueOf((float)Fighter.hp((LivingEntity)this.target));
        if (this.task == Task.NONE) {
            string = "";
        } else {
            String string2 = this.task.name().toLowerCase(Locale.ROOT);
            string = " | " + string2;
        }
        objectArray[4] = string;
        return String.format((Locale)Locale.ROOT, (String)"Target %s, %.1f blocks | HP %.0f vs %.0f%s", (Object[])objectArray);
    }

    public void cycleSkill() {
        this.config.skill = this.skill.next();
        this.config.save();
        this.setSkillAndStyle(this.skill.next(), this.style);
        this.logEv("skill", "skill", this.skill.label());
        String string = this.skill.label();
        this.say("UHC Bot skill: \u00a7e" + string);
    }

    public void cycleStyle() {
        this.config.style = this.style.next();
        this.config.save();
        this.setSkillAndStyle(this.skill, this.style.next());
        this.logEv("style", "style", this.style.label());
        String string = this.style.label();
        this.say("UHC Bot style: \u00a7e" + string);
    }

    private void say(String msg) {
        if (this.mc.player != null) {
            this.mc.player.sendMessage((Text)Text.literal((String)msg), true);
        }
    }

    /*
     * Exception decompiling
     */
    static {
        /*
         * This method has failed to decompile.  When submitting a bug report, please provide this stack trace, and (if you hold appropriate legal rights) the relevant class file.
         * 
         * org.benf.cfr.reader.bytecode.analysis.opgraph.op4rewriters.SwitchStringRewriter$TooOptimisticMatchException
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:1802596)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4489513)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4491475)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3820062)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:3820183)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:1024810)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4466968)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:604767)
         *     at java.lang.Throwable$FakeClass.fakeMethod(Throwable.java:4234497)
         */
        throw new IllegalStateException("Decompilation failed");
    }

    public static class Stats {
        public int swings;
        public int hits;
        public double dealt;
        public double taken;
    }

    private static enum Task {
        NONE,
        BOW,
        CROSSBOW,
        LAVA,
        WATER,
        WEB,
        PICKUP,
        TOWER;

    }

    private record Eating(String kind, int start, int countBefore, Predicate<ItemStack> pred) {
    }

    private static class Input {
        boolean forward;
        boolean back;
        boolean left;
        boolean right;
        boolean jump;
        boolean sprint;

        private Input() {
        }
    }

    private static class Swing {
        final int tick;
        final PlayerEntity target;
        final boolean crit;
        final boolean sprint;
        final double str;
        final double dist;
        Integer confirmed;
        Double dmg;

        Swing(int tick, PlayerEntity target, boolean crit, boolean sprint, double str, double dist) {
            this.tick = tick;
            this.target = target;
            this.crit = crit;
            this.sprint = sprint;
            this.str = str;
            this.dist = dist;
        }
    }

    private record WaterSpot(BlockPos click, Direction face, Vec3d aim, BlockPos place) {
    }

    private static class Track {
        int lastSwing = Integer.MIN_VALUE;
        int lastHurt = -100;
        int prevHurtTime;
        float prevHp = -1.0f;
        boolean blocking;

        private Track() {
        }
    }
}
