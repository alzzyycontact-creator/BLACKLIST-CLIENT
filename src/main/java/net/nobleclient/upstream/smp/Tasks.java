/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.smp;

import java.lang.Math;
import java.lang.Object;
import java.lang.Override;
import java.lang.String;
import java.util.function.Predicate;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.data.loottable.vanilla.VanillaChestLootTableGenerator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particle.ItemStackParticleEffect;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.RaycastContext;
import net.nobleclient.upstream.smp.Bot;
import net.nobleclient.upstream.smp.Kit;
import net.nobleclient.upstream.smp.Nav;
import net.nobleclient.upstream.smp.Pearls;

final class Tasks {
    Tasks() {
    }

    static final class Inventory
    extends Task {
        private boolean opened;
        private int wait;
        private int clicks;

        Inventory(int priority) {
            super("Refilling hotbar", priority, 90);
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            int[] next;
            if (!b.host.menuOpen()) {
                if (this.opened || b.nextSwap() == null || b.threat) {
                    return true;
                }
                if (!p.isOnGround() || p.getVelocity().horizontalLengthSquared() > 1.0E-4) {
                    return this.age > 40;
                }
                b.in.openInventory();
                b.ownInventory = true;
                this.opened = true;
                this.wait = b.cfg.speed().reactTicks + 1;
                return false;
            }
            if (!b.host.inventoryOpen()) {
                return true;
            }
            if (this.wait-- > 0) {
                return false;
            }
            int[] nArray = next = this.clicks < 8 ? b.nextSwap() : null;
            if (next == null) {
                b.host.closeInventory();
                b.ownInventory = false;
                return true;
            }
            b.host.inventoryClick(next[0], next[1]);
            ++this.clicks;
            this.wait = 1 + b.cfg.speed().switchTicks + b.rng.nextInt(2);
            return false;
        }
    }

    static final class SwapHands
    extends Task {
        private final Kit.Role role;

        SwapHands(Kit.Role role, String label, int priority) {
            super(label, priority, 15);
            this.role = role;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            if (Kit.is(p.getOffHandStack(), this.role)) {
                return true;
            }
            if (!b.hold(this.role)) {
                return this.age > 10;
            }
            b.in.swapHands();
            return true;
        }
    }

    static final class AxeHit
    extends Task {
        AxeHit(int priority) {
            super("Axe: breaking shield", priority, 30);
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            PlayerEntity t = b.target;
            if (t == null || !Kit.blocking((LivingEntity)t)) {
                return true;
            }
            b.fightMove(p, t, 2.4);
            if (!b.hold(Kit.Role.AXE)) {
                return this.age > 10;
            }
            if (b.crosshairOn(t) && !p.isUsingItem() && b.host.missTime() <= 0) {
                b.in.clickAttack();
                b.shieldDownUntil = b.now + 6;
                b.doing = "Axe tap";
                return true;
            }
            return false;
        }
    }

    static final class ArrowBlock
    extends Task {
        ArrowBlock(int priority) {
            super("Shield: arrow!", priority, 40);
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            PersistentProjectileEntity a = b.incomingArrow(p);
            if (a == null || !b.shieldReady(p)) {
                return true;
            }
            b.aim.point(a.getEntityPos());
            ItemStack main = p.getMainHandStack();
            if (!(main.isEmpty() || main.isIn(ItemTags.AXES) || b.hold(Kit.Role.SWORD))) {
                return Kit.hotbar(p.getInventory(), Kit.Role.SWORD) < 0;
            }
            b.in.use = true;
            b.in.sprint = false;
            return false;
        }
    }

    static final class Scoop
    extends Task {
        private final BlockPos pos;
        private int lastClick = -100;

        Scoop(BlockPos pos, String label, int priority) {
            super(label, priority, 60);
            this.pos = pos;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            if (!p.getEntityWorld().getFluidState(this.pos).isStill()) {
                b.fluids.removeIf(f -> f.pos().equals((Object)this.pos));
                return true;
            }
            if (this.age > 40) {
                b.poured.remove((Object)this.pos);
                return true;
            }
            Vec3d c = Vec3d.ofCenter((Vec3i)this.pos);
            if (c.distanceTo(p.getEyePos()) > p.getBlockInteractionRange() - 0.5) {
                Vec3d dir = Nav.safeDir(p, c.x - p.getX(), c.z - p.getZ());
                b.in.walk(dir.x, dir.z);
            }
            b.aim.point(c);
            b.aim.flick = true;
            if (!b.hold(Kit.Role.BUCKET)) {
                return this.age > 10;
            }
            BlockHitResult h = Nav.clip(p, RaycastContext.FluidHandling.SOURCE_ONLY);
            if (!p.isUsingItem() && h.getType() == HitResult.Type.BLOCK && h.getBlockPos().equals((Object)this.pos) && b.now - this.lastClick > 3) {
                b.in.clickUse();
                this.lastClick = b.now;
            }
            return false;
        }
    }

    static final class WaterDown
    extends Task {
        private final boolean mlg;

        WaterDown(String label, int priority, boolean mlg) {
            super(label, priority, mlg ? 60 : 25);
            this.mlg = mlg;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            BlockPos web;
            BlockPos eye = BlockPos.ofFloored((Position)p.getEyePos());
            BlockPos webPos = this.mlg ? null : (web = p.getEntityWorld().getBlockState(eye).isOf(Blocks.COBWEB) ? eye : Nav.webAt((Entity)p));
            if (this.mlg ? p.isOnGround() || p.isTouchingWater() : !p.isOnFire() && web == null || p.isTouchingWater()) {
                return true;
            }
            if (web != null && !web.equals((Object)eye)) {
                b.aim.point(new Vec3d((double)web.getX() + 0.5, (double)(web.getY() + 1), (double)web.getZ() + 0.5));
            } else {
                b.aim.rotation(p.getYaw(), 90.0f);
            }
            if (!b.hold(Kit.Role.WATER)) {
                return this.age > 10;
            }
            if (b.aim.error() > 4.0f) {
                return false;
            }
            BlockHitResult h = Nav.clip(p, RaycastContext.FluidHandling.NONE);
            if (h.getType() != HitResult.Type.BLOCK || h.getSide() != Direction.UP) {
                return false;
            }
            BlockPos under = BlockPos.ofFloored((double)p.getX(), (double)(p.getY() - 0.2), (double)p.getZ());
            if (web != null ? !h.getBlockPos().equals((Object)web) : !this.mlg && !h.getBlockPos().equals((Object)under)) {
                return false;
            }
            double above = p.getY() - (double)(h.getBlockPos().getY() + 1);
            if (this.mlg && above > Math.max((double)1.5, (double)(-p.getVelocity().y * 2.5))) {
                return false;
            }
            if (p.isUsingItem()) {
                return false;
            }
            b.in.clickUse();
            b.placed(h.getBlockPos().up(), false);
            return true;
        }
    }

    static final class BreakCover
    extends Task {
        private final BlockPos block;
        private boolean started;

        BreakCover(BlockPos block, String label, int priority) {
            super(label, priority, 40);
            this.block = block;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            BlockHitResult h;
            HitResult ItemStackParticleEffect;
            PlayerEntity t = b.target;
            BlockState s = p.getEntityWorld().getBlockState(this.block);
            if (t == null || !s.isIn(BlockTags.LEAVES) && !s.isOf(Blocks.COBWEB)) {
                return true;
            }
            if (b.crosshairOn(t) || Bot.reach(p, (LivingEntity)t) <= p.getEntityInteractionRange() && Nav.clearShot(p, (Entity)t)) {
                return true;
            }
            b.aim.point(Vec3d.ofCenter((Vec3i)this.block));
            if (Kit.hotbar(p.getInventory(), Kit.Role.SWORD) >= 0 && !b.hold(Kit.Role.SWORD)) {
                return false;
            }
            if (!p.isUsingItem() && (ItemStackParticleEffect = b.host.crosshair()) instanceof BlockHitResult && (h = (BlockHitResult)ItemStackParticleEffect).getType() == HitResult.Type.BLOCK && h.getBlockPos().equals((Object)this.block)) {
                if (!this.started) {
                    b.in.clickAttack();
                }
                this.started = true;
                b.in.attack = true;
            }
            return false;
        }
    }

    static final class Smother
    extends Task {
        private final Kit.Role tool;
        private final BlockPos fluid;
        private Nav.Spot spot;

        Smother(Kit.Role tool, BlockPos fluid, Nav.Spot spot, String label, int priority) {
            super(label, priority, 25);
            this.tool = tool;
            this.fluid = fluid;
            this.spot = spot;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            BlockHitResult r;
            HitResult ItemStackParticleEffect;
            BlockHitResult h;
            if (!p.getEntityWorld().getFluidState(this.fluid).isStill()) {
                return true;
            }
            if (this.age > 20) {
                b.poured.remove((Object)this.fluid);
                return true;
            }
            Nav.Spot s = Nav.intoSpot(p, this.fluid, this.tool == Kit.Role.WEB && b.target != null ? b.target.getBoundingBox().expand(0.05) : null);
            if (s != null) {
                this.spot = s;
            }
            b.aim.point(this.spot.aim());
            b.aim.flick = true;
            if (!b.hold(this.tool)) {
                return this.age > 10;
            }
            Object object = this.tool == Kit.Role.WATER ? Nav.clip(p, RaycastContext.FluidHandling.NONE) : (h = (ItemStackParticleEffect = b.host.crosshair()) instanceof BlockHitResult ? (r = (BlockHitResult)ItemStackParticleEffect) : null);
            if (p.isUsingItem() || h == null || h.getType() != HitResult.Type.BLOCK || !h.getBlockPos().equals((Object)this.spot.click()) || h.getSide() != this.spot.face()) {
                return false;
            }
            b.in.clickUse();
            if (this.tool == Kit.Role.WATER) {
                b.placed(this.fluid, false);
            } else {
                b.ownWebs.add((Object)this.fluid);
            }
            return true;
        }
    }

    static final class PlaceFluid
    extends Task {
        private final Kit.Role role;
        private Nav.Spot spot;

        PlaceFluid(Kit.Role role, Nav.Spot spot, String label, int priority) {
            super(label, priority, 25);
            this.role = role;
            this.spot = spot;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            PlayerEntity t = b.target;
            if (this.role == Kit.Role.LAVA) {
                BlockPos web;
                BlockPos webPos = web = t == null ? null : Nav.webAt((Entity)t);
                if (web == null) {
                    b.doing = "Lava: they're out of the web";
                    return true;
                }
                Nav.Spot s = Nav.lavaSpot(p, web);
                if (s != null) {
                    this.spot = s;
                } else if (!this.spot.click().equals((Object)web)) {
                    return this.age > 15;
                }
            }
            if (t != null) {
                b.fightMove(p, t, b.spacing(p));
            }
            b.aim.point(this.spot.aim());
            if (!b.hold(this.role)) {
                return this.age > 10;
            }
            BlockHitResult h = Nav.clip(p, RaycastContext.FluidHandling.NONE);
            if (!p.isUsingItem() && h.getType() == HitResult.Type.BLOCK && h.getBlockPos().equals((Object)this.spot.click()) && h.getSide() == this.spot.face()) {
                b.in.clickUse();
                b.placed(this.spot.click().offset(this.spot.face()), this.role == Kit.Role.LAVA);
                return true;
            }
            return false;
        }
    }

    static final class PlaceWeb
    extends Task {
        private final boolean landing;
        private BlockPos cell;

        PlaceWeb(int priority, boolean landing) {
            super(landing ? "Web where they land" : "Webbing them", priority, 25);
            this.landing = landing;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            Nav.Spot s;
            PlayerEntity t = b.target;
            if (this.landing) {
                if (t == null || b.enemyPearlLand == null) {
                    return true;
                }
                Nav.Spot s2 = Nav.webSpotAt(p, b.enemyPearlLand, null);
                if (s2 == null) {
                    return this.age > 4;
                }
                b.aim.point(s2.aim());
                b.aim.flick = true;
                if (!b.hold(Kit.Role.WEB)) {
                    return this.age > 10;
                }
                Vec3d l = b.enemyPearlLand;
                Box body = new Box(l.x - 0.3, l.y, l.z - 0.3, l.x + 0.3, l.y + 1.8, l.z + 0.3);
                return PlaceWeb.place(b, p, (Predicate<BlockPos>)((Predicate)web -> new Box(web).intersects(body)));
            }
            if (t == null || Nav.inWeb((Entity)t) || b.theyHitFirst(p, t) && Bot.closing(p, t) <= 0.12) {
                return true;
            }
            Nav.Spot spot = s = this.cell != null && PlaceWeb.onTheirWay(t, this.cell) ? Nav.webSpotAt(p, Vec3d.ofBottomCenter((Vec3i)this.cell), t.getBoundingBox().expand(0.05)) : null;
            if (s == null) {
                s = b.webAhead(p, t, 2.0f + Math.min((float)5.0f, (float)(b.aim.error() / (b.aim.maxSpeed / 20.0f))));
            }
            if (s == null) {
                return this.age > 6;
            }
            this.cell = s.click().up();
            b.aim.point(s.aim());
            b.aim.flick = true;
            if (!b.hold(Kit.Role.WEB)) {
                return this.age > 10;
            }
            return PlaceWeb.place(b, p, (Predicate<BlockPos>)((Predicate)web -> PlaceWeb.onTheirWay(t, web)));
        }

        private static boolean onTheirWay(PlayerEntity t, BlockPos cell) {
            Box web = new Box(cell);
            for (int k = 2; k <= 16; ++k) {
                if (!Nav.predicted((Entity)t, k).intersects(web)) continue;
                return true;
            }
            return false;
        }

        private static boolean place(Bot b, PlayerEntity p, Predicate<BlockPos> good) {
            BlockHitResult h;
            HitResult ItemStackParticleEffect;
            if (p.isUsingItem() || !((ItemStackParticleEffect = b.host.crosshair()) instanceof BlockHitResult) || (h = (BlockHitResult)ItemStackParticleEffect).getType() != HitResult.Type.BLOCK || h.getSide() != Direction.UP) {
                return false;
            }
            BlockPos web = h.getBlockPos().up();
            double fx = (double)web.getX() + 0.5 - p.getX();
            double fz = (double)web.getZ() + 0.5 - p.getZ();
            if (!p.getEntityWorld().getBlockState(web).isReplaceable() || Nav.washedAway(p.getEntityWorld(), web) || fx * fx + fz * fz < 3.24 || !good.test((Object)web)) {
                return false;
            }
            b.in.clickUse();
            b.ownWebs.add((Object)web);
            b.nextWeb = b.now + (int)(b.cfg.tuning().webEvery * 20.0f);
            b.doing = "Web down";
            return true;
        }
    }

    static final class Throw
    extends Task {
        private final Kit.Role role;
        private final float yaw;
        private final float pitch;
        private final float minHp;
        private final boolean escape;
        private final Predicate<Vec3d> goal;
        private int settled;

        Throw(Kit.Role role, float yaw, float pitch, String label, int priority, float minHp, boolean escape, Predicate<Vec3d> goal) {
            super(label, priority, 30);
            this.role = role;
            this.yaw = yaw;
            this.pitch = pitch;
            this.minHp = minHp;
            this.escape = escape;
            this.goal = goal;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            boolean pearl;
            boolean bl = pearl = this.role == Kit.Role.PEARL;
            if (!pearl && b.target != null) {
                b.fightMove(p, b.target, -1.0);
            }
            b.aim.rotation(this.yaw, this.pitch);
            if (pearl) {
                b.aim.maxSpeed = Math.min((float)(b.aim.maxSpeed * 1.6f), (float)2200.0f);
            }
            if (!b.hold(this.role)) {
                return this.age > 10;
            }
            if (p.isUsingItem()) {
                return false;
            }
            if (pearl && p.getItemCooldownManager().isCoolingDown(p.getMainHandStack())) {
                return true;
            }
            if (p.getHealth() + p.getAbsorptionAmount() < this.minHp) {
                return true;
            }
            if (pearl) {
                Vec3d g;
                Pearls.Flight f = Pearls.land(p, p.getYaw(), p.getPitch(), b.target == null ? null : b.target.getBoundingBox().expand(1.2));
                Vec3d VanillaChestLootTableGenerator = g = f == null ? null : Pearls.safeGround(p.getEntityWorld(), f.hit());
                if (g != null && this.goal.test((Object)g)) {
                    b.in.clickUse();
                    b.pearled(f.ticks(), this.escape);
                    return true;
                }
                return b.aim.error() < 1.0f && ++this.settled > 3;
            }
            if (b.aim.error() > 6.0f) {
                this.settled = 0;
                return false;
            }
            if (++this.settled < 2) {
                return false;
            }
            b.in.clickUse();
            return true;
        }
    }

    static final class Consume
    extends Task {
        private final Kit.Role role;
        private boolean using;
        private boolean clicked;

        Consume(Kit.Role role, String label, int priority) {
            super(label, priority, 70);
            this.role = role;
        }

        @Override
        boolean tick(Bot b, PlayerEntity p) {
            int keepAt;
            boolean eating;
            if (b.target != null) {
                b.fightMove(p, b.target, -1.0);
            }
            boolean bl = eating = p.isUsingItem() && Kit.is(p.getActiveItem(), this.role);
            if (this.using && !eating) {
                return true;
            }
            int n = keepAt = this.role == Kit.Role.GAPPLE ? 32 : 8;
            if (b.threat && this.age > b.cfg.speed().reactTicks && (!eating || p.getItemUseTimeLeft() > keepAt)) {
                return true;
            }
            if (!b.hold(this.role)) {
                return this.age > 10;
            }
            if (p.isUsingItem() && !eating) {
                return false;
            }
            b.in.use = true;
            b.in.sprint = false;
            if (eating) {
                this.using = true;
            } else if (!this.clicked) {
                b.in.clickUse();
                this.clicked = true;
            }
            return false;
        }
    }

    static abstract class Task {
        final String label;
        final int priority;
        final int timeout;
        int age;

        Task(String label, int priority, int timeout) {
            this.label = label;
            this.priority = priority;
            this.timeout = timeout;
        }

        abstract boolean tick(Bot var1, PlayerEntity var2);
    }
}
