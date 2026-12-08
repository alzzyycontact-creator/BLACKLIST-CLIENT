/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.smp;

import java.lang.Integer;
import java.lang.MatchException;
import java.lang.Math;
import java.lang.Object;
import java.lang.String;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidBlock;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.item.CrossbowItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.nobleclient.upstream.smp.Aim;
import net.nobleclient.upstream.smp.Config;
import net.nobleclient.upstream.smp.Controls;
import net.nobleclient.upstream.smp.Host;
import net.nobleclient.upstream.smp.Kit;
import net.nobleclient.upstream.smp.Nav;
import net.nobleclient.upstream.smp.Pearls;
import net.nobleclient.upstream.smp.Tasks;

public final class Bot {
    private static final Kit.Role[] POTIONS = new Kit.Role[]{Kit.Role.STRENGTH, Kit.Role.SPEED, Kit.Role.FIRE_RES};
    static final double RETREAT = -1.0;
    private static final float TOTEM_HP = 8.0f;
    private static final double FAR_LOOK = 7.0;
    final Host host;
    final Config cfg;
    final Controls in;
    public final Aim aim;
    final Random rng = new Random();
    final Nav.Path path = new Nav.Path();
    final List<Placed> fluids = new ArrayList();
    final int[] home = new int[Kit.Role.values().length];
    private final Map<String, Integer> since = new HashMap();
    private boolean enabled;
    private boolean homeTaken;
    private boolean wasMoving;
    private Vec3d lastTargetPos;
    private Vec3d lastPos;
    private Vec3d lastSeenPos;
    private ItemStack lastEnemyMain = ItemStack.EMPTY;
    private UUID lastTargetId;
    private int searchUntil;
    public PlayerEntity target;
    public String doing = "Off";
    Tasks.Task task;
    int now;
    int lastSeen;
    int selectedAt;
    int wtapUntil;
    int nextWeb;
    int nextLava;
    int nextSpin;
    int nextChase;
    int nextPearlPlan;
    int shieldDownUntil;
    int strafeFlip;
    int strafeSign = 1;
    int enemySwingAt = -100;
    int enemyPearlAt = -100;
    int lastSwingTime;
    int enemyNoBurn;
    int combo;
    int lastAttackAt = -100;
    int pearlFlightUntil;
    int healUntil;
    int stuckTicks;
    int forcePathUntil;
    int jumpResetAt = -100;
    boolean critJump;
    boolean blockRoll;
    boolean blockDecided;
    boolean lastSwinging;
    boolean enemyFireProof;
    boolean prep;
    boolean ownInventory;
    boolean utilityPending;
    boolean threat;
    int arrowIn;
    Vec3d enemyPearlLand;
    final Set<BlockPos> ownWebs = new HashSet();
    public int ownWebStuck;
    private BlockPos lastStuckWeb;
    final Map<BlockPos, Integer> poured = new HashMap();
    private Set<BlockPos> wetLast = new HashSet();
    private BlockPos scanCenter;
    private int lastExchange;
    private int swingReadyAt = -1;
    private int swingDelay;
    private int spotAt;
    private int nextFarOffset;
    private float farYaw;

    public Bot(Config cfg, Host host) {
        this.cfg = cfg;
        this.host = host;
        this.in = new Controls(host);
        this.aim = new Aim(host);
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean on) {
        this.enabled = on;
        this.aim.enabled = on;
        this.target = null;
        this.task = null;
        this.homeTaken = false;
        this.combo = 0;
        this.searchUntil = 0;
        this.pearlFlightUntil = 0;
        this.healUntil = 0;
        this.lastSeenPos = null;
        this.lastExchange = this.now;
        this.poured.clear();
        this.wetLast.clear();
        this.scanCenter = null;
        this.path.reset();
        String string = this.doing = on ? "Looking for a player" : "Off";
        if (!on) {
            this.in.release();
            this.aim.none();
            if (this.ownInventory && this.host.inventoryOpen()) {
                this.host.closeInventory();
            }
            this.ownInventory = false;
        }
    }

    public void clearTarget() {
        this.target = null;
    }

    /*
     * Enabled aggressive block sorting
     */
    public void tick() {
        Tasks.Task next;
        PlayerEntity p = this.host.player();
        if (!this.enabled) {
            return;
        }
        if (p == null) {
            this.target = null;
            this.task = null;
            this.homeTaken = false;
            return;
        }
        ++this.now;
        this.aim.maxSpeed = this.cfg.tuning().aimSpeed;
        this.aim.flick = false;
        if (!this.homeTaken) {
            this.takeHome(p);
            this.homeTaken = true;
        }
        if (this.host.menuOpen()) {
            Tasks.Task task = this.task;
            if (task instanceof Tasks.Inventory) {
                Tasks.Inventory inv = (Tasks.Inventory)task;
                if (this.host.inventoryOpen()) {
                    this.doing = inv.label;
                    if (!inv.tick(this, p)) {
                        if (++inv.age <= inv.timeout) return;
                    }
                    this.task = null;
                    return;
                }
            }
            if (this.ownInventory && this.host.inventoryOpen()) {
                this.host.closeInventory();
                this.ownInventory = false;
                return;
            }
            this.in.release();
            return;
        }
        this.ownInventory = false;
        if (!p.isAlive() || p.isSpectator()) {
            this.in.release();
            this.task = null;
            this.target = null;
            return;
        }
        this.host.pick();
        this.in.clear();
        this.updateTarget(p);
        this.watchEnemy(p);
        this.watchSelf(p);
        this.watchFluids(p);
        Vec3d kb = p.getVelocity();
        if (this.cfg.jumpReset && this.target != null && p.hurtTime > 0 && p.hurtTime == p.maxHurtTime && p.isOnGround() && !Nav.webInPath(p, kb.x, kb.z, Math.sqrt((double)(kb.x * kb.x + kb.z * kb.z)) * 7.0 + 0.4) && this.rng.nextFloat() < this.jumpResetChance()) {
            this.in.jump = true;
            this.jumpResetAt = this.now;
        }
        if ((next = this.pick(p, this.target, this.task == null ? -1 : this.task.priority)) != null) {
            this.task = next;
        }
        if (this.task != null) {
            this.doing = this.task.label;
            if (this.task.tick(this, p) || ++this.task.age > this.task.timeout) {
                this.task = null;
            }
        } else if (this.target != null && !Bot.sees(p, this.target)) {
            if (this.lastSeenPos != null) {
                this.search(p);
            } else {
                this.doing = "Looking for them";
                this.aim.none();
            }
        } else if (this.target != null) {
            this.melee(p, this.target);
        } else if (this.lastSeenPos != null && this.now < this.searchUntil) {
            this.search(p);
        } else {
            this.doing = "Looking for a player";
            this.aim.none();
        }
        if (this.jumpResetAt == this.now && this.in.jump && Bot.webAhead(p)) {
            this.noSprintJump();
        }
        this.wasMoving = this.in.forward || this.in.back || this.in.left || this.in.right;
        this.in.apply();
    }

    private void updateTarget(PlayerEntity p) {
        boolean recheck;
        if (this.target != null && (this.target.isRemoved() || this.target.isSpectator() || this.host.level().getEntityById(this.target.getId()) != this.target)) {
            if (this.target.getHealth() <= 0.0f || this.target.isSpectator()) {
                this.lastSeenPos = null;
            } else {
                this.searchUntil = this.now + 600;
            }
            this.target = null;
        }
        if (this.target != null) {
            if (Bot.sees(p, this.target)) {
                this.lastSeen = this.now;
                this.lastSeenPos = this.target.getEntityPos();
                this.lastTargetId = this.target.getUuid();
            } else if (this.now - this.lastSeen > 600) {
                this.target = null;
            }
        }
        boolean bl = recheck = this.cfg.targeting == Config.Targeting.NEAREST && this.now % 10 == 0;
        if (this.target != null && !recheck) {
            return;
        }
        PlayerEntity best = null;
        double bestSq = 4096.0;
        for (PlayerEntity o : this.host.players()) {
            if (o == p || !o.isAlive() || o.isSpectator() || o.isCreative() || !Bot.sees(p, o)) continue;
            if (this.target == null && o.getUuid().equals((Object)this.lastTargetId) && this.now < this.searchUntil) {
                best = o;
                break;
            }
            double sq = o.squaredDistanceTo((Entity)p);
            if (!(sq < bestSq)) continue;
            best = o;
            bestSq = sq;
        }
        if (best == null || best == this.target) {
            return;
        }
        if (this.target == null || Math.sqrt((double)bestSq) + 1.5 < (double)this.target.distanceTo((Entity)p)) {
            this.target = best;
            this.lastSeen = this.now;
            this.lastTargetPos = null;
            this.enemySwingAt = -100;
            this.lastEnemyMain = best.getMainHandStack().copy();
            this.enemyPearlAt = -100;
            this.enemyFireProof = false;
            this.enemyNoBurn = 0;
            this.combo = 0;
            this.lastExchange = this.now;
            this.spotAt = this.now + this.spotDelay();
            this.path.reset();
        }
    }

    private static boolean sees(PlayerEntity p, PlayerEntity o) {
        return p.canSee((Entity)o) || !o.isSneaky() && !o.isInvisible() && o.squaredDistanceTo((Entity)p) < 4096.0;
    }

    private void watchEnemy(PlayerEntity p) {
        PlayerEntity t = this.target;
        this.enemyPearlLand = null;
        if (t == null) {
            return;
        }
        if (t.handSwinging && (!this.lastSwinging || t.handSwingTicks < this.lastSwingTime)) {
            this.enemySwingAt = this.now;
        }
        this.lastSwinging = t.handSwinging;
        this.lastSwingTime = t.handSwingTicks;
        if (!ItemStack.areItemsEqual((ItemStack)this.lastEnemyMain, (ItemStack)t.getMainHandStack())) {
            this.enemySwingAt = this.now;
        }
        this.lastEnemyMain = t.getMainHandStack().copy();
        if (t.hurtTime > 0 && t.hurtTime == t.maxHurtTime) {
            this.lastExchange = this.now;
            if (this.now - this.lastAttackAt <= 3) {
                ++this.combo;
            }
        }
        if (this.lastTargetPos != null && t.getEntityPos().squaredDistanceTo(this.lastTargetPos) > 36.0) {
            this.enemyPearlAt = this.now;
            this.spotAt = this.now + this.spotDelay();
        }
        this.lastTargetPos = t.getEntityPos();
        for (EnderPearlEntity pearl : this.host.level().getNonSpectatingEntities(EnderPearlEntity.class, p.getBoundingBox().expand(80.0))) {
            Pearls.Flight f;
            if (pearl.getOwner() != t || (f = Pearls.predict(pearl)) == null) continue;
            Vec3d ground = Pearls.safeGround(this.host.level(), f.hit());
            this.enemyPearlLand = ground != null ? ground : f.hit().getPos();
        }
        if (t.isInLava()) {
            int n = this.enemyNoBurn = t.hurtTime > 0 ? 0 : this.enemyNoBurn + 1;
            if (this.enemyNoBurn > 30) {
                this.enemyFireProof = true;
            }
        }
    }

    private void watchSelf(PlayerEntity p) {
        BlockPos web;
        Vec3d pos = p.getEntityPos();
        if (this.lastPos != null && pos.squaredDistanceTo(this.lastPos) > 16.0) {
            this.pearlFlightUntil = 0;
        }
        boolean barelyMoved = this.lastPos != null && MathHelper.square((double)(pos.x - this.lastPos.x)) + MathHelper.square((double)(pos.z - this.lastPos.z)) < 4.0E-4;
        int n = this.stuckTicks = this.wasMoving && barelyMoved && !Nav.inWeb((Entity)p) ? this.stuckTicks + 1 : 0;
        if (this.stuckTicks > 8) {
            this.strafeSign = -this.strafeSign;
            this.forcePathUntil = this.now + 30;
            this.path.reset();
            this.stuckTicks = 0;
        }
        this.lastPos = pos;
        if (p.hurtTime > 0 && p.hurtTime == p.maxHurtTime) {
            this.combo = 0;
            this.lastExchange = this.now;
        }
        if ((web = Nav.webAt((Entity)p)) != null && !web.equals((Object)this.lastStuckWeb) && this.ownWebs.contains((Object)web)) {
            ++this.ownWebStuck;
        }
        this.lastStuckWeb = web;
    }

    private void watchFluids(PlayerEntity p) {
        this.poured.entrySet().removeIf(e -> this.now - (Integer)e.getValue() > 400 || !p.getEntityWorld().getFluidState((BlockPos)e.getKey()).isStill() || this.isOurs((BlockPos)e.getKey()));
        BlockPos c = p.getBlockPos();
        HashSet wet = new HashSet();
        for (BlockPos pos : BlockPos.iterate((BlockPos)c.add(-5, -2, -5), (BlockPos)c.add(5, 3, 5))) {
            BlockState s = p.getEntityWorld().getBlockState(pos);
            if (!(s.getBlock() instanceof FluidBlock) || !s.getFluidState().isStill()) continue;
            BlockPos at = pos.toImmutable();
            wet.add((Object)at);
            boolean lookedBefore = this.scanCenter != null && Math.abs((int)(at.getX() - this.scanCenter.getX())) <= 5 && Math.abs((int)(at.getZ() - this.scanCenter.getZ())) <= 5 && at.getY() - this.scanCenter.getY() >= -2 && at.getY() - this.scanCenter.getY() <= 3;
            if (!lookedBefore || this.wetLast.contains((Object)at) || this.isOurs(at)) continue;
            this.poured.putIfAbsent((Object)at, (Object)this.now);
        }
        this.wetLast = wet;
        this.scanCenter = c;
    }

    private boolean isOurs(BlockPos pos) {
        for (Placed f : this.fluids) {
            if (!f.pos().equals((Object)pos)) continue;
            return true;
        }
        return false;
    }

    private Tasks.Task pick(PlayerEntity p, PlayerEntity t, int above) {
        boolean quiet;
        BlockPos cover;
        boolean chase;
        boolean midCrit;
        boolean shieldUp;
        boolean gap;
        Tasks.Task x;
        boolean low;
        boolean landingWeb;
        boolean arrow;
        boolean bigFall;
        boolean burning;
        boolean totem;
        PlayerInventory inv = p.getInventory();
        Config.Tuning tu = this.cfg.tuning();
        float hp = p.getHealth() + p.getAbsorptionAmount();
        double d = t == null ? 99.0 : Bot.reach(p, (LivingEntity)t);
        double range = p.getEntityInteractionRange();
        boolean tWeb = t != null && Nav.inWeb((Entity)t);
        BlockPos myWeb = Nav.webAt((Entity)p);
        boolean enemyBusy = t != null && t.isUsingItem() && !Kit.shieldUp((LivingEntity)t) && !Bot.ranged(t.getActiveItem());
        this.threat = t != null && !tWeb && !enemyBusy && d < 6.0;
        boolean calm = t == null || d > 6.5 || tWeb && d > range + 0.5;
        boolean finishing = t != null && t.getHealth() + t.getAbsorptionAmount() <= 6.0f && d < range + 2.0 && hp > 3.0f;
        float pearlCost = Bot.pearlCost(p);
        boolean bl = totem = hp <= 8.0f && !Kit.is(p.getOffHandStack(), Kit.Role.TOTEM) && Kit.hotbar(inv, Kit.Role.TOTEM) >= 0;
        if (this.react("totem", totem) && above < 92) {
            return new Tasks.SwapHands(Kit.Role.TOTEM, "Totem to offhand", 92);
        }
        boolean bl2 = burning = p.isOnFire() && !p.hasStatusEffect(StatusEffects.FIRE_RESISTANCE) && !p.isTouchingWater();
        if (this.react("fire", burning) && above < 90) {
            Tasks.Task x2;
            Tasks.Task task = this.cfg.potions ? this.potion(p, Kit.Role.FIRE_RES, d > 5.0, calm, 90) : (x2 = null);
            if (x2 != null) {
                return x2;
            }
            if (this.cfg.water && Kit.hotbar(inv, Kit.Role.WATER) >= 0) {
                return new Tasks.WaterDown("Water: putting out fire", 90, false);
            }
            if (this.cfg.water && this.cfg.refill && !p.isInLava() && d > 6.0 && Kit.find(inv, Kit.Role.WATER, 9, 36) >= 0 && this.nextSwap() != null) {
                return new Tasks.Inventory(89);
            }
        }
        boolean bl3 = bigFall = !p.isOnGround() && p.fallDistance > 4.0 && p.getVelocity().y < -0.5 && !p.isTouchingWater() && !p.getAbilities().flying;
        if (bigFall && above < 85 && this.cfg.water && Kit.hotbar(inv, Kit.Role.WATER) >= 0) {
            return new Tasks.WaterDown("Water MLG", 85, true);
        }
        boolean bl4 = arrow = !(this.incomingArrow(p) == null || !this.shieldReady(p) || this.arrowIn < 5 && !Kit.shieldUp((LivingEntity)p) || p.isUsingItem() && !Kit.shieldUp((LivingEntity)p));
        if ((this.cfg.mode == Config.Mode.UNBEATABLE ? arrow : this.react("arrow", arrow)) && above < 82) {
            return new Tasks.ArrowBlock(82);
        }
        boolean smart = this.cfg.mode == Config.Mode.UNBEATABLE;
        boolean eatingIt = !(!p.isUsingItem() || !Kit.is(p.getActiveItem(), Kit.Role.GAPPLE) || hp <= 6.0f && this.threat && p.getItemUseTimeLeft() > 16);
        boolean bl5 = landingWeb = smart && !eatingIt && this.cfg.webs && t != null && this.enemyPearlLand != null && myWeb == null && Kit.hotbar(inv, Kit.Role.WEB) >= 0 && this.enemyPearlLand.distanceTo(p.getEntityPos()) < 5.0 && Nav.webSpotAt(p, this.enemyPearlLand, null) != null;
        if (this.react("landingWeb", landingWeb) && above < 81) {
            return new Tasks.PlaceWeb(81, true);
        }
        int pearl = Kit.hotbar(inv, Kit.Role.PEARL);
        boolean ourPearlFlying = this.now < this.pearlFlightUntil || !this.host.level().getEntitiesByClass(EnderPearlEntity.class, p.getBoundingBox().expand(160.0), e -> e.getOwner() == p).isEmpty();
        boolean pearlReady = this.cfg.pearls && pearl >= 0 && !p.getItemCooldownManager().isCoolingDown(inv.getStack(pearl)) && !ourPearlFlying;
        int gaps = this.cfg.gapples ? Kit.count(inv, Kit.Role.GAPPLE) : 0;
        boolean canHeal = gaps > 0;
        float pearlAt = tu.pearlHp + (float)MathHelper.clamp((int)(gaps - 3), (int)-3, (int)3);
        boolean bl6 = low = t != null && pearlReady && hp <= pearlAt && this.threat && !finishing && hp > pearlCost + 2.0f && canHeal && !eatingIt;
        if (this.react("low", low) && above < 80 && this.now >= this.nextPearlPlan) {
            this.nextPearlPlan = this.now + 10;
            float[] rot = Pearls.escape(p, (Entity)t, this.enemyPearlLand, 12.0);
            if (rot != null) {
                return new Tasks.Throw(Kit.Role.PEARL, rot[0], rot[1], "Pearling out", 80, pearlCost + 1.0f, true, (Predicate<Vec3d>)((Predicate)g -> this.awayFromThem((Vec3d)g, 12.0)));
            }
        }
        if (above < 75 && !eatingIt && (x = this.scoop(p, t)) != null) {
            return x;
        }
        Tasks.Task counter = myWeb == null && !eatingIt ? this.counter(p, t) : null;
        boolean counterReady = this.react("counter", counter != null);
        if (counterReady && counter.priority > 70 && above < counter.priority) {
            return counter;
        }
        boolean webNeedsWater = myWeb != null && !p.getEntityWorld().getFluidState(myWeb.up()).isIn(FluidTags.WATER) && !p.getEntityWorld().getFluidState(myWeb).isIn(FluidTags.WATER);
        if (this.react("stuck", webNeedsWater && !eatingIt) && above < 70) {
            if (this.cfg.water && Kit.hotbar(inv, Kit.Role.WATER) >= 0) {
                return new Tasks.WaterDown("Water: breaking web", 70, false);
            }
            if (t != null && pearlReady && hp > pearlCost + 2.0f && this.now >= this.nextPearlPlan) {
                this.nextPearlPlan = this.now + 10;
                float[] rot = Pearls.escape(p, (Entity)t, this.enemyPearlLand, 6.0);
                if (rot != null) {
                    return new Tasks.Throw(Kit.Role.PEARL, rot[0], rot[1], "Pearling out of web", 70, pearlCost + 1.0f, false, (Predicate<Vec3d>)((Predicate)g -> this.awayFromThem((Vec3d)g, 6.0)));
                }
            }
        }
        boolean hungry = p.getHungerManager().getFoodLevel() <= 6;
        boolean down = p.getHealth() <= p.getMaxHealth() - 4.0f;
        boolean hurt = p.getHealth() <= tu.gappleHp && p.getAbsorptionAmount() < 2.0f;
        boolean refresh = t != null && p.getAbsorptionAmount() <= 0.0f && down && d > 8.0;
        boolean bl7 = gap = this.cfg.gapples && Kit.hotbar(inv, Kit.Role.GAPPLE) >= 0 && (hungry || hurt || refresh) && !this.threat && !finishing;
        if (this.react("gap", gap) && above < 60) {
            if (p.getHealth() < tu.reengageHp) {
                this.healUntil = this.now + 32 + (int)(tu.healWait * 20.0f);
            }
            return new Tasks.Consume(Kit.Role.GAPPLE, "Eating gapple", 60);
        }
        this.prep = false;
        for (Kit.Role r : POTIONS) {
            Tasks.Task x3;
            boolean needed = this.cfg.potions && t != null && Bot.need(p, r);
            int at = this.cfg.refill ? Kit.find(inv, r, 0, 36) : Kit.hotbar(inv, r);
            this.prep |= needed && d > 6.0 && at >= 0;
            boolean want = needed && Kit.hotbar(inv, r) >= 0 && !finishing;
            String string = String.valueOf((Object)((Object)r));
            if (!this.react("pot" + string, want) || above >= 55 || (x3 = this.potion(p, r, d > 5.2, calm, 55)) == null) continue;
            return x3;
        }
        boolean bl8 = shieldUp = t != null && this.cfg.axe && Kit.blocking((LivingEntity)t) && Bot.facing((LivingEntity)t, (LivingEntity)p, 90.0f) && d <= range + 1.5 && this.now >= this.shieldDownUntil && Kit.hotbar(inv, Kit.Role.AXE) >= 0 && (!this.enemyReady(t, 3) || t.getItemUseTime() > 15);
        if (this.react("shield", shieldUp) && above < 50) {
            return new Tasks.AxeHit(50);
        }
        boolean bl9 = midCrit = this.critJump && !p.isOnGround();
        if (counterReady && counter.priority <= 70 && !midCrit && !finishing && above < counter.priority) {
            return counter;
        }
        Nav.Spot lavaAt = null;
        if (tWeb && this.cfg.lava && !this.enemyFireProof && this.now >= this.nextLava && myWeb == null && Kit.hotbar(inv, Kit.Role.LAVA) >= 0 && (p.hasStatusEffect(StatusEffects.FIRE_RESISTANCE) || hp > 10.0f)) {
            BlockPos web = Nav.webAt((Entity)t);
            Nav.Spot spot = lavaAt = web == null ? null : Nav.lavaSpot(p, web);
            if (lavaAt != null && Bot.flatDist(p, lavaAt.click()) < 1.4) {
                lavaAt = null;
            }
        }
        boolean webWanted = t != null && this.cfg.webs && !tWeb && myWeb == null && !shieldUp && this.now >= this.nextWeb && Kit.hotbar(inv, Kit.Role.WEB) >= 0 && this.goodWebMoment(p, t, d, hp) && this.webAhead(p, t, 4.0) != null;
        this.utilityPending = lavaAt != null || webWanted;
        if (this.react("lava", lavaAt != null && !midCrit) && above < 40) {
            this.nextLava = this.now + 60;
            return new Tasks.PlaceFluid(Kit.Role.LAVA, lavaAt, "Lava on them!", 40);
        }
        if (this.react("web", webWanted && !midCrit) && above < 35) {
            return new Tasks.PlaceWeb(35, false);
        }
        boolean fled = this.enemyPearlLand == null && this.now - this.enemyPearlAt < 40 && d > 6.0;
        boolean following = this.enemyPearlLand != null && this.enemyPearlLand.distanceTo(p.getEntityPos()) > 9.0;
        boolean far = d > 18.0 && this.cfg.mode != Config.Mode.PASSIVE;
        boolean punish = enemyBusy && d > 7.0;
        int keepPearls = MathHelper.clamp((int)gaps, (int)1, (int)4);
        boolean bl10 = chase = t != null && this.cfg.chasePearls && pearlReady && !this.healing(p) && (following || Bot.sees(p, t) && (fled || far || punish)) && hp >= pearlCost + 8.0f && !this.prep && this.now >= this.nextChase && Kit.count(inv, Kit.Role.PEARL) > keepPearls;
        if (this.react("chase", chase) && above < 30) {
            this.nextChase = this.now + 40;
            Vec3d spot = following ? this.enemyPearlLand : t.getEntityPos();
            float[] rot = Pearls.chaseTo(p, spot, t.getBoundingBox().expand(0.3));
            if (rot != null) {
                return new Tasks.Throw(Kit.Role.PEARL, rot[0], rot[1], "Pearl after them", 30, pearlCost + 6.0f, false, (Predicate<Vec3d>)((Predicate)this::nextToThem));
            }
        }
        if (t != null && above < 25 && this.now - this.lastExchange > 100 && this.host.focused() && !this.crosshairOn(t) && (cover = Nav.cover(p, (Entity)t)) != null) {
            return new Tasks.BreakCover(cover, p.getEntityWorld().getBlockState(cover).isOf(Blocks.COBWEB) ? "Cutting their top web" : "Cutting through leaves", 25);
        }
        boolean bl11 = quiet = t == null || d > 7.0 || tWeb && d > 3.0;
        if (this.cfg.refill && quiet && above < 20) {
            if (!Kit.is(p.getOffHandStack(), Kit.Role.SHIELD) && Kit.hotbar(inv, Kit.Role.SHIELD) >= 0 && !this.keepTotem(p)) {
                return new Tasks.SwapHands(Kit.Role.SHIELD, "Shield to offhand", 20);
            }
            if (this.nextSwap() != null) {
                return new Tasks.Inventory(20);
            }
        }
        return null;
    }

    private Tasks.Task potion(PlayerEntity p, Kit.Role r, boolean splashOk, boolean drinkOk, int priority) {
        Tasks.Consume consume;
        String name;
        int slot = Kit.hotbar(p.getInventory(), r);
        if (slot < 0) {
            return null;
        }
        switch (r) {
            case STRENGTH: {
                String string = "strength";
                break;
            }
            case SPEED: {
                String string = "speed";
                break;
            }
            default: {
                String string = name = "fire res";
            }
        }
        if (Kit.splash(p.getInventory().getStack(slot))) {
            Tasks.Throw throw_;
            if (splashOk) {
                String string = name;
                Tasks.Throw throw_2 = new Tasks.Throw(r, p.getYaw(), 90.0f, "Splashing " + string, priority, 0.0f, false, null);
                throw_ = throw_2;
            } else {
                throw_ = null;
            }
            return throw_;
        }
        if (drinkOk) {
            String string = name;
            Tasks.Consume consume2 = new Tasks.Consume(r, "Drinking " + string, priority);
            consume = consume2;
        } else {
            consume = null;
        }
        return consume;
    }

    private boolean awayFromThem(Vec3d g, double far) {
        return this.target == null || g.distanceTo(this.target.getEntityPos()) >= far && (this.enemyPearlLand == null || g.distanceTo(this.enemyPearlLand) >= far);
    }

    private boolean nextToThem(Vec3d g) {
        Vec3d at = this.enemyPearlLand != null ? this.enemyPearlLand : (this.target == null ? null : this.target.getEntityPos());
        return at != null && Math.abs((double)(g.distanceTo(at) - 3.0)) < 2.5;
    }

    /*
     * Unable to fully structure code
     */
    private boolean goodWebMoment(PlayerEntity p, PlayerEntity t, double d, float hp) {
        if (this.theyHitFirst(p, t)) {
            return false;
        }
        if (t.isOnGround() && Bot.closing(p, t) > 0.12 && d > 3.0 && d < 7.0) {
            return true;
        }
        if (d > p.getBlockInteractionRange() - 0.3) {
            return false;
        }
        ready = Bot.ticksToReady(p);
        smart = this.cfg.mode == Config.Mode.UNBEATABLE;
        chasedWhileLow = (this.healing(p) != false || smart == false && hp <= this.cfg.tuning().gappleHp + 2.0f) && d < 4.5;
        v0 = busy = t.isUsingItem() != false && Kit.shieldUp((LivingEntity)t) == false;
        if (!(t.getHealth() > 0.0f)) ** GOTO lbl-1000
        v1 = smart != false ? t.getHealth() + t.getAbsorptionAmount() : t.getHealth();
        if (v1 <= 8.0f) {
            v2 = true;
        } else lbl-1000:
        // 2 sources

        {
            v2 = false;
        }
        finish = v2;
        trap = this.cfg.mode != Config.Mode.PASSIVE && d <= 3.6 && ready >= 5.0;
        counter = this.cfg.mode == Config.Mode.PASSIVE && d <= 3.2 && ready >= 6.0;
        return chasedWhileLow != false || busy != false || finish != false || trap != false || counter != false;
    }

    private Tasks.Task scoop(PlayerEntity p, PlayerEntity t) {
        this.fluids.removeIf(f -> this.now - f.at() > 400 || !p.getEntityWorld().getFluidState(f.pos()).isStill());
        if (Kit.hotbar(p.getInventory(), Kit.Role.BUCKET) < 0) {
            return null;
        }
        for (Placed f2 : this.fluids) {
            int age = this.now - f2.at();
            boolean bl = f2.lava() ? age >= 4 || t == null || !Nav.inWeb((Entity)t) : age >= 1 && !p.isOnFire() && !Nav.inWeb((Entity)p) && (p.isOnGround() || p.isTouchingWater()) || age > 30;
            boolean due = bl;
            if (!due || !(Vec3d.ofCenter((Vec3i)f2.pos()).distanceTo(p.getEyePos()) < 8.0)) continue;
            return new Tasks.Scoop(f2.pos(), "Scooping it back", 75);
        }
        return null;
    }

    private Tasks.Task counter(PlayerEntity p, PlayerEntity t) {
        if (this.poured.isEmpty()) {
            return null;
        }
        PlayerInventory inv = p.getInventory();
        boolean water = this.cfg.water && Kit.hotbar(inv, Kit.Role.WATER) >= 0;
        boolean web = this.cfg.webs && Kit.hotbar(inv, Kit.Role.WEB) >= 0;
        boolean bucket = Kit.hotbar(inv, Kit.Role.BUCKET) >= 0;
        boolean fireproof = p.hasStatusEffect(StatusEffects.FIRE_RESISTANCE);
        Tasks.Task best = null;
        for (BlockPos pos : this.poured.keySet()) {
            Nav.Spot s;
            int priority;
            FluidState f = p.getEntityWorld().getFluidState(pos);
            boolean lava = f.isIn(FluidTags.LAVA);
            if (!f.isStill() || !lava && (t == null || Vec3d.ofCenter((Vec3i)pos).distanceTo(t.getEntityPos()) > 5.0)) continue;
            double dy = (double)pos.getY() - p.getY();
            int n = priority = lava && !fireproof && Bot.flatDist(p, pos) < 3.0 && dy > -2.0 && dy < 2.5 ? 72 : 46;
            if (best != null && priority <= best.priority) continue;
            if (bucket) {
                best = new Tasks.Scoop(pos, lava ? "Taking their lava" : "Taking their water", priority);
                continue;
            }
            Kit.Role tool = lava && water && !p.getEntityWorld().getFluidState(pos.up()).isIn(FluidTags.LAVA) ? Kit.Role.WATER : (web && !Nav.sourceNextTo(p.getEntityWorld(), pos) ? Kit.Role.WEB : null);
            if (tool == null || tool == Kit.Role.WEB && Bot.flatDist(p, pos) < 1.8 || (s = Nav.intoSpot(p, pos, tool == Kit.Role.WEB && t != null ? t.getBoundingBox().expand(0.05) : null)) == null) continue;
            String label = tool == Kit.Role.WATER ? "Water on their lava" : (lava ? "Web in their lava" : "Web in their water");
            best = new Tasks.Smother(tool, pos, s, label, priority);
        }
        return best;
    }

    private static boolean webAhead(PlayerEntity p) {
        Vec3d look = p.getRotationVec(1.0f);
        return Nav.webInPath(p, look.x, look.z, 3.0);
    }

    private void sTap() {
        this.in.forward = false;
        this.in.back = true;
        this.in.sprint = false;
    }

    private void noSprintJump() {
        this.in.forward = false;
        this.in.sprint = false;
    }

    private void search(PlayerEntity p) {
        Vec3d wp;
        Vec3d me = p.getEntityPos();
        double dist = Math.sqrt((double)(MathHelper.square((double)(this.lastSeenPos.x - me.x)) + MathHelper.square((double)(this.lastSeenPos.z - me.z))));
        if (dist < 2.0) {
            this.lastSeenPos = null;
            this.doing = "Looking for a player";
            this.aim.none();
            return;
        }
        this.doing = "Going where I last saw them";
        Vec3d goal = this.lastSeenPos;
        if (!Nav.walkLine(this.host.level(), me, goal) && (wp = this.path.nextTo(p, BlockPos.ofFloored((Position)goal), this.now)) != null) {
            goal = wp;
        }
        Vec3d dir = Nav.safeDir(p, goal.x - me.x, goal.z - me.z);
        this.in.walk(dir.x, dir.z);
        boolean bl = this.in.sprint = this.in.forward && p.getHungerManager().getFoodLevel() > 6;
        if (p.isOnGround() && (p.horizontalCollision || this.in.sprint && dist > 4.0 && Nav.headroom(p) && !Nav.webInPath(p, dir.x, dir.z, 3.0))) {
            this.in.jump = true;
        }
        this.aim.point(new Vec3d(goal.x, p.getEyeY() - 0.2, goal.z));
    }

    boolean healing(PlayerEntity p) {
        return this.now < this.healUntil && p.getHealth() < this.cfg.tuning().reengageHp;
    }

    private void melee(PlayerEntity p, PlayerEntity t) {
        boolean canSwing;
        boolean sprintIn;
        boolean webOnLanding;
        boolean healing;
        double d = Bot.reach(p, (LivingEntity)t);
        double range = p.getEntityInteractionRange();
        float cd = p.getAttackCooldownProgress(0.5f);
        double ready = Bot.ticksToReady(p);
        boolean tWeb = Nav.inWeb((Entity)t);
        boolean finishing = t.getHealth() + t.getAbsorptionAmount() <= 6.0f;
        boolean bl = healing = this.healing(p) && !finishing && d > range + 0.5;
        if (Kit.hotbar(p.getInventory(), Kit.Role.SWORD) >= 0) {
            this.hold(Kit.Role.SWORD);
        } else {
            this.hold(Kit.Role.AXE);
        }
        this.fightMove(p, t, healing ? 7.5 : (finishing ? 2.4 : this.spacing(p)));
        boolean air = !p.isOnGround();
        double vy = p.getVelocity().y;
        boolean falling = air && vy < 0.0 && p.fallDistance > 0.0;
        boolean landing = air && !p.getEntityWorld().isSpaceEmpty((Entity)p, p.getBoundingBox().offset(0.0, (vy - 0.08) * 0.98, 0.0));
        boolean canCrit = this.cfg.crits && !healing && !p.isTouchingWater() && !p.isInLava() && !p.isClimbing() && !Nav.inWeb((Entity)p) && !p.hasVehicle();
        boolean comboStyle = this.cfg.mode == Config.Mode.COMBO && !tWeb;
        double tx = t.getX() - p.getX();
        double tz = t.getZ() - p.getZ();
        Vec3d vel = p.getVelocity();
        double closing = (vel.x * tx + vel.z * tz) / Math.max((double)0.1, (double)Math.sqrt((double)(tx * tx + tz * tz)));
        double jumpReach = range + (closing > 0.15 && !tWeb ? 1.4 : (tWeb ? 0.2 : 0.5));
        double glide = Math.sqrt((double)(vel.x * vel.x + vel.z * vel.z)) * 7.0 + 0.4;
        boolean bl2 = Nav.webInPath(p, vel.x, vel.z, glide) || Nav.webInPath(p, tx, tz, tWeb ? 0.6 : 2.0) || tWeb && closing > 0.08 ? true : (webOnLanding = false);
        if (!air) {
            this.critJump = false;
        }
        if (canCrit && !comboStyle && !air && !this.utilityPending && !webOnLanding && d <= jumpReach && ready <= 7.0 && (ready >= 4.5 || tWeb && !finishing) && Nav.headroom(p)) {
            this.in.jump = true;
            this.critJump = true;
        }
        if (this.critJump && air) {
            if (Nav.webInPath(p, tx, tz, Math.max((double)0.0, (double)closing) * 7.0 + 0.8)) {
                this.in.walk(0.0, 0.0);
            } else {
                dir = Nav.safeDir(p, tx, tz);
                this.in.walk(dir.x, dir.z);
                this.in.sprint = false;
                if (p.isSprinting()) {
                    this.sTap();
                }
            }
        } else if (this.critJump && d > 2.2 && !Nav.webInPath(p, tx, tz, 1.5)) {
            dir = Nav.safeDir(p, tx, tz);
            this.in.walk(dir.x, dir.z);
            this.in.sprint = this.in.forward;
        }
        if (this.critJump && !air && Bot.webAhead(p)) {
            this.noSprintJump();
        }
        boolean bl3 = sprintIn = !this.critJump && !air && !healing && !tWeb && !this.utilityPending && ready <= 3.0 && d < range + 1.5 && !Nav.webInPath(p, tx, tz, 1.5);
        if (sprintIn) {
            Vec3d dir = Nav.safeDir(p, tx, tz);
            this.in.walk(dir.x, dir.z);
            sprintIn = this.in.sprint = this.in.forward && p.getHungerManager().getFoodLevel() > 6;
        }
        if (!finishing && this.wantBlock(p, t, d, ready)) {
            this.in.use = true;
            this.in.sprint = false;
            this.doing = healing ? "Healing up (blocking)" : (this.critJump ? "Blocking + crit jump" : "Blocking");
            return;
        }
        if (p.isUsingItem()) {
            return;
        }
        boolean onTarget = this.crosshairOn(t) && this.host.missTime() <= 0;
        boolean bl4 = canSwing = cd >= 0.95f && onTarget;
        if (!canSwing) {
            this.swingReadyAt = -1;
        } else if (this.swingReadyAt < 0) {
            this.swingReadyAt = this.now;
        }
        if (canSwing && this.now - this.swingReadyAt >= this.swingDelay) {
            if (this.cfg.noRisingHits && air && vy > 0.0) {
                this.doing = "Crit jump";
            } else if (canCrit && air && !falling && vy < 0.1 && !landing) {
                this.doing = "Crit jump";
            } else if (canCrit && falling && p.isSprinting() && !landing && (this.critJump || d <= range - 0.2)) {
                this.sTap();
                this.doing = "Crit jump";
            } else if (this.critJump && !air) {
                this.doing = "Crit jump";
            } else if (sprintIn && !p.isSprinting() && this.now - this.swingReadyAt < 3) {
                this.doing = "Sprinting in";
            } else {
                this.hit(p, t, canCrit && falling && !p.isSprinting() ? "Crit!" : (p.isSprinting() ? "Sprint hit" : "Hit"));
            }
        } else if (healing) {
            this.doing = "Healing up";
        } else if (d > range) {
            String string;
            if (d > 8.0) {
                String string2 = t.getName().getString();
                string = "Chasing " + string2;
            } else {
                string = "Closing in";
            }
            this.doing = string;
        } else {
            String string = this.critJump ? "Crit jump" : (this.doing = tWeb ? "Comboing webbed target" : "Spacing");
        }
        if (this.now < this.wtapUntil) {
            this.in.forward = false;
            this.in.sprint = false;
        }
    }

    private void hit(PlayerEntity p, PlayerEntity t, String what) {
        boolean sprintHit = p.isSprinting();
        this.in.clickAttack();
        this.lastAttackAt = this.now;
        this.swingDelay = this.rng.nextInt(this.cfg.speed().switchTicks + 2);
        this.doing = what;
        this.critJump = false;
        if (sprintHit && this.cfg.wtap) {
            this.wtapUntil = this.now + 1 + this.rng.nextInt(2);
        }
        if (this.cfg.mode == Config.Mode.COMBO && this.cfg.spins && this.combo >= 2 && this.now >= this.nextSpin && !Kit.shieldUp((LivingEntity)t) && !Nav.inWeb((Entity)p)) {
            this.aim.spin(this.rng.nextBoolean() ? 360.0f : -360.0f, 0.42f);
            this.nextSpin = this.now + 40;
            this.combo = 0;
            String string = what;
            this.doing = string + " + 360";
        }
    }

    private boolean wantBlock(PlayerEntity p, PlayerEntity t, double d, double ready) {
        boolean bait;
        boolean danger;
        if (!this.shieldReady(p)) {
            return false;
        }
        ItemStack main = p.getMainHandStack();
        if (!(main.isEmpty() || main.isIn(ItemTags.SWORDS) || main.isIn(ItemTags.AXES))) {
            return false;
        }
        if (d > 3.5 && this.aimsAtUs(t)) {
            return true;
        }
        boolean eating = this.cfg.mode == Config.Mode.UNBEATABLE && t.isUsingItem();
        boolean bl = danger = d < p.getEntityInteractionRange() + 1.2 && Bot.facing((LivingEntity)t, (LivingEntity)p, 60.0f) && this.enemyReady(t, 7) && !Nav.inWeb((Entity)t) && !Kit.shieldUp((LivingEntity)t) && !eating && p.canSee((Entity)t);
        if (!danger) {
            this.blockDecided = false;
            return false;
        }
        if (t.getMainHandStack().isIn(ItemTags.AXES)) {
            return false;
        }
        boolean risingCrit = this.critJump && !p.isOnGround() && (p.getVelocity().y >= 0.0 || p.fallDistance <= 0.0);
        boolean bl2 = bait = this.cfg.mode == Config.Mode.UNBEATABLE && p.isBlocking() && p.getItemUseTime() < 30 && this.enemyReady(t, 0) && t.getHealth() + t.getAbsorptionAmount() > 6.0f;
        if (!bait && ready <= 1.5 && d <= p.getEntityInteractionRange() && this.crosshairOn(t) && !risingCrit) {
            return false;
        }
        if (!this.blockDecided) {
            this.blockRoll = this.healing(p) || this.rng.nextFloat() < this.cfg.tuning().shieldUse;
            this.blockDecided = true;
        }
        return this.blockRoll;
    }

    double spacing(PlayerEntity p) {
        double s = this.cfg.tuning().spacing;
        if (this.letThemCome(p)) {
            return Math.max((double)s, (double)Bot.reach(p, (LivingEntity)this.target));
        }
        if (Bot.ticksToReady(p) <= 3.0) {
            return Math.min((double)s, (double)2.55);
        }
        if (this.cfg.mode == Config.Mode.UNBEATABLE && this.target != null && !Nav.inWeb((Entity)this.target)) {
            if (this.target.isUsingItem() && !Kit.shieldUp((LivingEntity)this.target)) {
                return 2.55;
            }
            if (this.enemyReady(this.target, 3)) {
                return 3.6;
            }
        }
        return s;
    }

    void fightMove(PlayerEntity p, PlayerEntity t, double want) {
        double gz;
        double gx;
        double gl;
        Vec3d wp;
        BlockPos web;
        if (p.isInLava()) {
            for (int a = 0; a < 360; a += 45) {
                double r = Math.toRadians((double)((float)a + p.getYaw()));
                double x = -Math.sin((double)r);
                double z = Math.cos((double)r);
                if (!Nav.bodySafe(p.getEntityWorld(), p.getX() + x, p.getY(), p.getZ() + z)) continue;
                this.in.walk(x, z);
                this.in.jump = true;
                this.aim.entity((Entity)t);
                return;
            }
        }
        if (!((web = Nav.webAt((Entity)p)) == null || this.cfg.water && Kit.hotbar(p.getInventory(), Kit.Role.WATER) >= 0)) {
            Vec3d out = new Vec3d(p.getX() - ((double)web.getX() + 0.5), 0.0, p.getZ() - ((double)web.getZ() + 0.5));
            if (out.lengthSquared() < 0.01) {
                out = new Vec3d(p.getX() - t.getX(), 0.0, p.getZ() - t.getZ());
            }
            this.in.walk(out.x, out.z);
            this.aim.entity((Entity)t);
            return;
        }
        boolean retreat = want < 0.0;
        Vec3d me = p.getEntityPos();
        Vec3d them = t.isOnGround() ? t.getEntityPos() : Nav.landing((Entity)t).getHorizontalCenter();
        double hd = Math.sqrt((double)(MathHelper.square((double)(them.x - me.x)) + MathHelper.square((double)(them.z - me.z))));
        Vec3d goal = them;
        boolean pathing = false;
        if (!(retreat || !(hd > 2.5) || this.now >= this.forcePathUntil && Nav.walkLine(this.host.level(), me, them) || (wp = this.path.next(p, (Entity)t, this.now)) == null)) {
            goal = wp;
            pathing = true;
        }
        if ((gl = Math.sqrt((double)((gx = goal.x - me.x) * gx + (gz = goal.z - me.z) * gz))) > 0.001) {
            gx /= gl;
            gz /= gl;
        }
        if (this.now >= this.strafeFlip) {
            this.strafeSign = -this.strafeSign;
            this.strafeFlip = this.now + 12 + this.rng.nextInt(30);
        }
        double sx = -gz * (double)this.strafeSign;
        double sz = gx * (double)this.strafeSign;
        double d = Bot.reach(p, (LivingEntity)t);
        if (retreat) {
            mx = -gx + sx * 0.6;
            mz = -gz + sz * 0.6;
        } else if (pathing) {
            mx = gx;
            mz = gz;
        } else if (this.prep) {
            mx = sx;
            mz = sz;
        } else if (d > want + 0.3) {
            double s = d < 6.0 ? 0.3 : 0.0;
            mx = gx + sx * s;
            mz = gz + sz * s;
        } else if (d < want - 0.5) {
            mx = -gx + sx * 0.7;
            mz = -gz + sz * 0.7;
        } else if (t == this.target && this.letThemCome(p)) {
            mx = 0.0;
            mz = 0.0;
        } else {
            mx = sx;
            mz = sz;
        }
        Vec3d push = Nav.webPush(p);
        Vec3d dir = Nav.safeDir(p, mx += push.x * 1.5, mz += push.z * 1.5);
        this.in.walk(dir.x, dir.z);
        boolean bl = this.in.sprint = this.in.forward && !this.in.back && p.getHungerManager().getFoodLevel() > 6;
        if (p.isOnGround()) {
            boolean bhop;
            boolean blocked = p.horizontalCollision && (this.in.forward || this.in.back || this.in.left || this.in.right);
            boolean bl2 = bhop = !retreat && !pathing && this.in.forward && this.in.sprint && d > 5.5 && Nav.headroom(p) && !Nav.webInPath(p, dir.x, dir.z, 3.0);
            if (blocked || bhop || pathing && this.path.wantsJump(p)) {
                this.in.jump = true;
            }
        }
        if (pathing && hd > 6.0) {
            this.aim.point(new Vec3d(goal.x, p.getEyeY() - 0.3, goal.z));
        } else if (hd > 7.0) {
            this.lookRoughly(p, them);
        } else {
            this.aim.entity((Entity)t);
        }
    }

    private void lookRoughly(PlayerEntity p, Vec3d them) {
        if (this.now < this.spotAt) {
            this.aim.none();
            return;
        }
        if (this.now >= this.nextFarOffset) {
            this.farYaw = (float)((this.rng.nextDouble() - 0.5) * 16.0);
            this.nextFarOffset = this.now + 20 + this.rng.nextInt(25);
        }
        float[] a = Aim.angles(p.getEyePos(), new Vec3d(them.x, them.y + 1.6, them.z));
        this.aim.rotation(a[0] + this.farYaw, a[1] * 0.5f + 4.0f);
        this.aim.maxSpeed = Math.min((float)this.aim.maxSpeed, (float)(this.cfg.speed().aimSpeed * 0.4f));
    }

    private int spotDelay() {
        return this.cfg.speed().reactTicks + 3 + this.rng.nextInt(4);
    }

    boolean hold(Kit.Role r) {
        int slot;
        PlayerInventory inv = this.host.player().getInventory();
        int n = slot = Kit.is(inv.getSelectedStack(), r) ? inv.getSelectedSlot() : Kit.hotbar(inv, r);
        if (slot < 0) {
            return false;
        }
        if (inv.getSelectedSlot() != slot) {
            inv.setSelectedSlot(slot);
            this.selectedAt = this.now;
        }
        return this.now - this.selectedAt >= this.cfg.speed().switchTicks;
    }

    boolean crosshairOn(PlayerEntity t) {
        EntityHitResult e;
        HitResult ItemStackParticleEffect = this.host.crosshair();
        return ItemStackParticleEffect instanceof EntityHitResult && (e = (EntityHitResult)ItemStackParticleEffect).getEntity() == t;
    }

    void placed(BlockPos pos, boolean lava) {
        this.fluids.add((Object)new Placed(pos.toImmutable(), lava, this.now));
    }

    void pearled(int flight, boolean escape) {
        this.nextPearlPlan = this.pearlFlightUntil = this.now + flight + 10;
        if (escape) {
            this.healUntil = this.now + flight + (int)(this.cfg.tuning().healWait * 20.0f);
        }
    }

    int[] nextSwap() {
        PlayerEntity p = this.host.player();
        return Kit.nextSwap(p.getInventory(), this.cfg, this.home, (Predicate<Kit.Role>)((Predicate)r -> Bot.need(p, r)), this.keepTotem(p));
    }

    private boolean keepTotem(PlayerEntity p) {
        return Kit.is(p.getOffHandStack(), Kit.Role.TOTEM) && p.getHealth() + p.getAbsorptionAmount() < this.cfg.tuning().reengageHp;
    }

    private void takeHome(PlayerEntity p) {
        Arrays.fill((int[])this.home, (int)-1);
        for (int i = 0; i < 9; ++i) {
            Kit.Role r = Kit.roleOf(p.getInventory().getStack(i));
            if (r == null || this.home[r.ordinal()] >= 0) continue;
            this.home[r.ordinal()] = i;
        }
    }

    static double reach(PlayerEntity p, LivingEntity t) {
        return Math.sqrt((double)t.getBoundingBox().squaredMagnitude(p.getEyePos()));
    }

    static double ticksToReady(PlayerEntity p) {
        return (1.0f - p.getAttackCooldownProgress(0.5f)) * p.getAttackCooldownProgressPerTick();
    }

    private static double flatDist(PlayerEntity p, BlockPos b) {
        return Math.sqrt((double)(MathHelper.square((double)((double)b.getX() + 0.5 - p.getX())) + MathHelper.square((double)((double)b.getZ() + 0.5 - p.getZ()))));
    }

    static float pearlCost(PlayerEntity p) {
        Registry reg = p.getEntityWorld().getRegistryManager().getOrThrow(RegistryKeys.ENCHANTMENT);
        RegistryEntry.Reference prot = reg.getOrThrow(Enchantments.PROTECTION);
        RegistryEntry.Reference feather = reg.getOrThrow(Enchantments.FEATHER_FALLING);
        int epf = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack armor = p.getEquippedStack(slot);
            epf += EnchantmentHelper.getLevel((RegistryEntry)prot, (ItemStack)armor);
            if (slot != EquipmentSlot.FEET) continue;
            epf += 3 * EnchantmentHelper.getLevel((RegistryEntry)feather, (ItemStack)armor);
        }
        return 5.0f * (1.0f - (float)Math.min((int)epf, (int)20) / 25.0f);
    }

    private static boolean need(PlayerEntity p, Kit.Role r) {
        StatusEffectInstance e = p.getStatusEffect(Kit.effectOf(r));
        return e == null || !e.isInfinite() && e.getDuration() < 100;
    }

    static boolean ranged(ItemStack s) {
        return s.isOf(Items.BOW) || s.isOf(Items.CROSSBOW);
    }

    private boolean aimsAtUs(PlayerEntity t) {
        boolean drawn = t.isUsingItem() && t.getActiveItem().isOf(Items.BOW) && t.getItemUseTime() >= (this.cfg.mode == Config.Mode.UNBEATABLE ? 3 : 8);
        return (drawn || CrossbowItem.isCharged((ItemStack)t.getMainHandStack())) && Bot.facing((LivingEntity)t, (LivingEntity)this.host.player(), 15.0f);
    }

    boolean theyHitFirst(PlayerEntity p, PlayerEntity t) {
        return Bot.reach(p, (LivingEntity)t) < 3.6 && Bot.facing((LivingEntity)t, (LivingEntity)p, 60.0f) && (!t.isUsingItem() || Kit.shieldUp((LivingEntity)t)) && t.hurtTime == 0 && p.hurtTime <= 4 && this.enemyReady(t, 4);
    }

    static double closing(PlayerEntity p, PlayerEntity t) {
        double dz;
        double dx = p.getX() - t.getX();
        double len = Math.sqrt((double)(dx * dx + (dz = p.getZ() - t.getZ()) * dz));
        return len < 0.001 ? 0.0 : ((t.getX() - t.lastX) * dx + (t.getZ() - t.lastZ) * dz) / len;
    }

    double webLead(PlayerEntity p, PlayerEntity t, double lead) {
        double dx = t.getX() - p.getX();
        double dz = t.getZ() - p.getZ();
        double dist = Math.sqrt((double)(dx * dx + dz * dz));
        double them = Bot.closing(p, t);
        double us = dist < 0.001 ? 0.0 : (p.getVelocity().x * dx + p.getVelocity().z * dz) / dist;
        return t.isOnGround() && them > 0.12 ? MathHelper.clamp((double)((dist - 3.0) / (them + Math.max((double)0.0, (double)us))), (double)lead, (double)12.0) + 2.0 : lead;
    }

    boolean letThemCome(PlayerEntity p) {
        return this.target != null && this.utilityPending && this.cfg.webs && this.now >= this.nextWeb && Bot.closing(p, this.target) > 0.15 && Bot.reach(p, (LivingEntity)this.target) > 3.3 && !Nav.inWeb((Entity)this.target) && Kit.hotbar(p.getInventory(), Kit.Role.WEB) >= 0;
    }

    Nav.Spot webAhead(PlayerEntity p, PlayerEntity t, double base) {
        double l;
        double lead = this.webLead(p, t, base);
        Nav.Spot s = Nav.webSpot(p, (Entity)t, lead);
        for (l = lead + 1.0; s == null && l <= 14.0; l += 1.0) {
            s = Nav.webSpot(p, (Entity)t, l);
        }
        for (l = lead - 1.0; s == null && l >= base; l -= 1.0) {
            s = Nav.webSpot(p, (Entity)t, l);
        }
        return s;
    }

    boolean shieldReady(PlayerEntity p) {
        return this.cfg.shield && Kit.is(p.getOffHandStack(), Kit.Role.SHIELD) && !p.getItemCooldownManager().isCoolingDown(p.getOffHandStack());
    }

    PersistentProjectileEntity incomingArrow(PlayerEntity p) {
        Box me = p.getBoundingBox().expand(0.5);
        PersistentProjectileEntity first = null;
        this.arrowIn = 30;
        block0: for (PersistentProjectileEntity a : this.host.level().getNonSpectatingEntities(PersistentProjectileEntity.class, me.expand(64.0))) {
            Vec3d pos = a.getEntityPos();
            Vec3d v = a.getVelocity();
            if (a.getOwner() == p || a.getPierceLevel() > 0 || v.lengthSquared() < 0.09) continue;
            for (int i = 1; i < this.arrowIn; ++i) {
                Vec3d next = pos.add(v);
                if (me.contains(pos) || me.contains(next) || me.raycast(pos, next).isPresent()) {
                    this.arrowIn = i;
                    first = a;
                    continue block0;
                }
                pos = next;
                v = v.multiply(0.99).add(0.0, -0.05, 0.0);
            }
        }
        return first;
    }

    private static boolean facing(LivingEntity a, LivingEntity b, float degrees) {
        float yawTo = Aim.angles(a.getEyePos(), b.getEyePos())[0];
        return Math.abs((float)MathHelper.wrapDegrees((float)(a.getHeadYaw() - yawTo))) < degrees;
    }

    private boolean enemyReady(PlayerEntity t, int lead) {
        return (double)(this.now - this.enemySwingAt) >= Bot.enemyCooldown(t) - (double)lead;
    }

    static double enemyCooldown(PlayerEntity t) {
        double speed = ((AttributeModifiersComponent)t.getMainHandStack().getOrDefault(DataComponentTypes.ATTRIBUTE_MODIFIERS, (Object)AttributeModifiersComponent.DEFAULT)).applyOperations(EntityAttributes.ATTACK_SPEED, 4.0, EquipmentSlot.MAINHAND);
        return 20.0 / Math.max((double)0.25, (double)speed);
    }

    private float jumpResetChance() {
        return switch (this.cfg.speed()) {
            default -> throw new MatchException(null, null);
            case Config.Reaction.INSTANT -> 0.95f;
            case Config.Reaction.PRO -> 0.8f;
            case Config.Reaction.AVERAGE -> 0.45f;
        };
    }

    private boolean react(String key, boolean cond) {
        if (!cond) {
            this.since.remove((Object)key);
            return false;
        }
        return this.now - (Integer)this.since.computeIfAbsent((Object)key, k -> this.now) >= this.cfg.speed().reactTicks;
    }

    record Placed(BlockPos pos, boolean lava, int at) {
    }
}
