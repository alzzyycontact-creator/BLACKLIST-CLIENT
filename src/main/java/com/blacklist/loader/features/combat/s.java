/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.ControlServices
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.loader.AnchorPlanner
 *  com.blacklist.loader.AnchorPlanner$Host
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.AutoCrystal
 *  com.blacklist.module.modules.player.MiddleClickFriend
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.ControlServices;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.loader.AnchorPlanner;
import com.blacklist.loader.features.combat.sb;
import com.blacklist.loader.features.combat.sw;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.AutoCrystal;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;

public final class s
implements AnchorPlanner {
    private static final int A = 12;
    private static final int I = 2;
    private final MinecraftClient a = MinecraftClient.getInstance();
    private e M;
    private String v;
    private String k = "";
    private BooleanSupplier h;
    private long T;
    private long R;
    private Module u;

    public void tick(AnchorPlanner.Host host) {
        String string;
        this.u = host.module();
        long l5 = this.a.world.getTime();
        if (this.v != null) {
            if (this.h.getAsBoolean()) {
                BlacklistLog.debug((String)"AutoAnchor", (String)"Server confirmed: {}", (Object[])new Object[]{this.v});
                if (this.v.equals("detonation")) {
                    this.M = null;
                }
                this.v = null;
                this.R = l5 + (long)host.delay();
            } else {
                if (l5 - this.T > 12L) {
                    BlacklistLog.info((String)"AutoAnchor", (String)"No server update after {} ticks for: {}; replanning", (Object[])new Object[]{12, this.v});
                    this.clear(host, "Server did not confirm the last step");
                    return;
                }
                if (this.M != null) {
                    host.highlight(this.M.x(), this.M.q());
                }
                host.status("Waiting for " + this.v);
                return;
            }
        }
        if ((string = host.pauseReason()) != null) {
            this.M = null;
            host.status(string);
            return;
        }
        if (l5 < this.R) {
            if (this.M != null) {
                host.highlight(this.M.x(), this.M.q());
            }
            return;
        }
        List<LivingEntity> list = this.s(host);
        if (list.isEmpty()) {
            this.M = null;
            host.status(host.mobs() ? "No target in range" : "No target (enable Mobs to test on hostile mobs)");
            return;
        }
        if (this.M != null) {
            this.M = this.k(host, this.M, list);
        }
        if (this.M == null) {
            this.M = this.L(host, list);
        }
        if (this.M == null) {
            host.status(this.k);
            return;
        }
        host.highlight(this.M.x(), this.M.q());
        host.engage(this.M.target());
        this.a(host, this.M);
    }

    private void a(AnchorPlanner.Host host, e e2) {
        BlockState blockState = this.a.world.getBlockState(e2.x());
        BlockPos blockPos = e2.x();
        if (!blockState.isOf(Blocks.RESPAWN_ANCHOR)) {
            this.I(host, true, blockPos, Items.RESPAWN_ANCHOR, "anchor placement", () -> this.a.world.getBlockState(blockPos).isOf(Blocks.RESPAWN_ANCHOR));
        } else if (blockState.get(RespawnAnchorBlock.CHARGES) == 0) {
            this.I(host, false, blockPos, Items.GLOWSTONE, "anchor charge", () -> this.m(blockPos) > 0);
        } else if (e2.q() != null && PlacementControl.replaceable((BlockPos)e2.q())) {
            BlockPos blockPos2 = e2.q();
            this.I(host, true, blockPos2, s.U(host), "shield placement", () -> !PlacementControl.replaceable((BlockPos)blockPos2));
        } else {
            if (this.a.player.getOffHandStack().isOf(Items.GLOWSTONE) && blockState.get(RespawnAnchorBlock.CHARGES) < 4) {
                host.status("Move offhand glowstone before detonation");
                return;
            }
            Item item2 = this.B(host);
            if (item2 == null) {
                host.status("A hotbar item other than glowstone is required to detonate");
                return;
            }
            this.I(host, false, blockPos, item2, "detonation", () -> !this.a.world.getBlockState(blockPos).isOf(Blocks.RESPAWN_ANCHOR));
        }
    }

    private void I(AnchorPlanner.Host host, boolean bl2, BlockPos blockPos, Item item2, String string, BooleanSupplier booleanSupplier) {
        boolean bl3;
        e e2 = this.M;
        BooleanSupplier booleanSupplier2 = () -> this.M == e2 && this.v == null && host.pauseReason() == null;
        Consumer<Boolean> consumer = bl -> {
            if (!bl.booleanValue()) {
                host.status("Anchor " + string + " rejected; retrying");
                return;
            }
            this.v = string;
            this.h = booleanSupplier;
            this.T = this.a.world.getTime();
            if (string.equals("detonation")) {
                BlacklistLog.info((String)"AutoAnchor", (String)"Detonating anchor at {}: {} HP on {}, {} HP to you, {}% exposed{}", (Object[])new Object[]{blockPos.toShortString(), String.format(Locale.ROOT, "%.1f", e2.n()), e2.target().getName().getString(), String.format(Locale.ROOT, "%.1f", e2.d()), Math.round(e2.h() * 100.0), e2.q() == null ? "" : " behind a shield at " + e2.q().toShortString()});
            }
        };
        boolean bl4 = host.visible();
        boolean bl5 = bl3 = bl2 ? PlacementControl.requestPlace((Module)host.module(), (BlockPos)blockPos, (Item)item2, (double)host.range(), (boolean)bl4, (boolean)host.autoSwitch(), (BooleanSupplier)booleanSupplier2, consumer) : PlacementControl.requestUse((Module)host.module(), (BlockPos)blockPos, (Item)item2, (double)host.range(), (boolean)bl4, (boolean)host.autoSwitch(), (BooleanSupplier)booleanSupplier2, consumer);
        host.status((String)(bl3 ? String.format(Locale.ROOT, "%s%s; %.1f HP on %s", Character.valueOf(Character.toUpperCase(string.charAt(0))), string.substring(1), this.M.n(), this.M.target().getName().getString()) : (bl4 ? "No reachable face for " + string : "Aim at the " + (bl2 ? "support" : "anchor") + " for " + string)));
    }

    private boolean T(BlockPos blockPos) {
        return Boolean.TRUE.equals(this.a.world.getEnvironmentAttributes().getAttributeValue(EnvironmentAttributes.RESPAWN_ANCHOR_WORKS_GAMEPLAY, blockPos));
    }

    private int m(BlockPos blockPos) {
        BlockState blockState = this.a.world.getBlockState(blockPos);
        return blockState.isOf(Blocks.RESPAWN_ANCHOR) ? blockState.get(RespawnAnchorBlock.CHARGES) : 0;
    }

    private static Item U(AnchorPlanner.Host host) {
        return host.obsidianShield() ? Items.OBSIDIAN : Items.GLOWSTONE;
    }

    private Item B(AnchorPlanner.Host host) {
        ItemStack itemStack = this.a.player.getOffHandStack();
        ItemStack itemStack2 = this.a.player.getMainHandStack();
        if (!itemStack2.isOf(Items.GLOWSTONE)) {
            return itemStack2.isEmpty() ? Items.AIR : itemStack2.getItem();
        }
        if (host.autoSwitch()) {
            for (int i2 = 0; i2 < 9; ++i2) {
                ItemStack itemStack3 = this.a.player.getInventory().getStack(i2);
                if (itemStack3.isOf(Items.GLOWSTONE) || (!itemStack3.isEmpty() ? itemStack.isOf(itemStack3.getItem()) : itemStack.isEmpty())) continue;
                return itemStack3.isEmpty() ? Items.AIR : itemStack3.getItem();
            }
        }
        return null;
    }

    private boolean S(AnchorPlanner.Host host, LivingEntity livingEntity) {
        if (livingEntity == this.a.player || !livingEntity.isAlive() || livingEntity.isRemoved() || livingEntity.isSpectator() || livingEntity.getEntityWorld() != this.a.world || (double)this.a.player.distanceTo(livingEntity) > host.targetRange() || this.a.player.isTeammate(livingEntity)) {
            return false;
        }
        if (livingEntity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)livingEntity;
            if (!host.players() || playerEntity.getAbilities().invulnerable) {
                return false;
            }
            MiddleClickFriend middleClickFriend = (MiddleClickFriend)ControlServices.module(MiddleClickFriend.class);
            return middleClickFriend == null || !middleClickFriend.isFriend(playerEntity.getName().getString());
        }
        return host.mobs() && livingEntity instanceof Monster;
    }

    private List<LivingEntity> s(AnchorPlanner.Host host) {
        ArrayList<LivingEntity> arrayList = new ArrayList<LivingEntity>();
        for (Entity entity : this.a.world.getEntities()) {
            LivingEntity livingEntity;
            if (!(entity instanceof LivingEntity) || !this.S(host, livingEntity = (LivingEntity)entity)) continue;
            arrayList.add(livingEntity);
        }
        arrayList.sort(Comparator.comparingDouble(this.a.player::squaredDistanceTo));
        return arrayList.size() > 4 ? new ArrayList<LivingEntity>(arrayList.subList(0, 4)) : arrayList;
    }

    private double H(AnchorPlanner.Host host) {
        return Math.min(host.range(), this.a.player.getBlockInteractionRange());
    }

    private boolean s(AnchorPlanner.Host host, double d2) {
        return !host.antiSelf() || sw.C(d2, host.maxSelf(), this.a.player.getHealth() + this.a.player.getAbsorptionAmount());
    }

    private static e V(BlockPos blockPos, BlockPos blockPos2, List<LivingEntity> list, double d2, double d3) {
        LivingEntity livingEntity = null;
        double d4 = 0.0;
        for (LivingEntity livingEntity2 : list) {
            double d5 = sb.G(livingEntity2, blockPos, blockPos2);
            if (!(d5 > d4)) continue;
            d4 = d5;
            livingEntity = livingEntity2;
        }
        return livingEntity == null ? null : new e(blockPos, blockPos2, livingEntity, d4, d2, d3);
    }

    private e k(AnchorPlanner.Host host, e e2, List<LivingEntity> list) {
        boolean bl = this.a.world.getBlockState(e2.x()).isOf(Blocks.RESPAWN_ANCHOR);
        if (!bl && !PlacementControl.replaceable((BlockPos)e2.x()) || this.T(e2.x())) {
            return null;
        }
        if (!this.c(host, e2.x(), bl) || !this.G(host, e2.x(), bl)) {
            return null;
        }
        BlockPos blockPos = e2.q() != null && (!PlacementControl.replaceable((BlockPos)e2.q()) || this.Y(host, e2.q()) && this.K(host, e2.x(), e2.q())) ? e2.q() : null;
        float f2 = sb.P(this.a.player, e2.x(), blockPos);
        double d2 = sb.A(this.a.player, e2.x(), f2);
        if (!this.s(host, d2)) {
            return null;
        }
        e e3 = s.V(e2.x(), blockPos, list, d2, f2);
        return e3 != null && e3.n() >= host.minDamage() ? e3 : null;
    }

    private e L(AnchorPlanner.Host host, List<LivingEntity> list) {
        Vec3d vec3d = this.a.player.getEyePos();
        double d2 = this.H(host);
        boolean bl = PlacementControl.slot((Item)Items.RESPAWN_ANCHOR, (boolean)host.autoSwitch()) != -1;
        boolean bl2 = PlacementControl.slot((Item)Items.GLOWSTONE, (boolean)host.autoSwitch()) != -1;
        HashSet<BlockPos> hashSet = new HashSet<BlockPos>();
        final class G
        {
            private final BlockPos L;
            private final double p;

            G(BlockPos blockPos, double d2) {
                this.L = blockPos;
                this.p = d2;
            }




            public BlockPos n() {
                return this.L;
            }

            public double q() {
                return this.p;
            }
        }
        ArrayList<G> arrayList = new ArrayList<G>();
        int n2 = 0;
        for (LivingEntity livingEntity : list) {
            BlockPos blockPos = livingEntity.getBlockPos();
            for (int i2 = -1; i2 <= 2; ++i2) {
                for (int i3 = -2; i3 <= 2; ++i3) {
                    for (int i4 = -2; i4 <= 2; ++i4) {
                        BlockPos object3 = blockPos.add(i3, i2, i4);
                        if (!hashSet.add(object3) || !this.a.world.isChunkLoaded(object3) || vec3d.squaredDistanceTo(Vec3d.ofCenter(object3)) > (d2 + 1.0) * (d2 + 1.0) || this.T(object3)) continue;
                        boolean bl3 = this.a.world.getBlockState(object3).isOf(Blocks.RESPAWN_ANCHOR);
                        if (bl3) {
                            ++n2;
                        }
                        if (bl3 ? !this.c(host, object3, true) : !bl || !bl2 || !PlacementControl.replaceable((BlockPos)object3)) continue;
                        double bl4 = 0.0;
                        for (LivingEntity livingEntity2 : list) {
                            bl4 = Math.max(bl4, (double)sw.g(livingEntity2, sw.W(livingEntity2.getEntityPos().distanceTo(Vec3d.ofCenter(object3)), 1.0, 5.0)));
                        }
                        if (!(bl4 >= host.minDamage())) continue;
                        arrayList.add(new G(object3, bl4));
                    }
                }
            }
        }
        if (arrayList.isEmpty()) {
            this.k = !bl && n2 == 0 ? "No respawn anchors in hotbar or hands" : (!bl2 && n2 == 0 ? "No glowstone in hotbar or hands" : "No anchor spot in reach can reach Min Damage");
            return null;
        }
        arrayList.sort(Comparator.comparingDouble(G::q).reversed());
        Object object = null;
        double d4 = Double.MAX_VALUE;
        double d5 = 0.0;
        block5: for (G g10 : arrayList) {
            if (object != null && g10.q() <= ((e)object).S()) break;
            BlockPos blockPos = g10.n();
            boolean bl4 = this.a.world.getBlockState(blockPos).isOf(Blocks.RESPAWN_ANCHOR);
            e e2 = s.V(blockPos, null, list, 0.0, 0.0);
            if (e2 == null) continue;
            d5 = Math.max(d5, e2.n());
            if (e2.n() < host.minDamage() || object != null && e2.n() <= ((e)object).S()) continue;
            float f2 = sb.P(this.a.player, blockPos, null);
            ArrayList<x> arrayList2 = new ArrayList<x>();
            if (host.safeAnchor() && f2 > 0.0f && PlacementControl.slot((Item)s.U(host), (boolean)host.autoSwitch()) != -1) {
                for (BlockPos blockPos2 : sb.x(blockPos, this.a.player.getEyePos())) {
                    float f3;
                    if (!PlacementControl.replaceable((BlockPos)blockPos2) || !((f3 = sb.P(this.a.player, blockPos, blockPos2)) < f2)) continue;
                    arrayList2.add(new x(blockPos2, f3));
                }
                arrayList2.sort(Comparator.comparingDouble(x::H));
            }
            arrayList2.add(new x(null, f2));
            Object object2 = null;
            for (x x2 : arrayList2) {
                e e3;
                double d3 = sb.A(this.a.player, blockPos, x2.H());
                e e4 = e3 = x2.L() == null ? new e(blockPos, null, e2.target(), e2.n(), d3, f2) : s.V(blockPos, x2.L(), list, d3, x2.H());
                if (e3 == null) continue;
                d4 = Math.min(d4, e3.d());
                if (!this.s(host, e3.d()) || e3.n() < host.minDamage() || object != null && e3.S() <= ((e)object).S()) continue;
                if (object2 == null) {
                    object2 = this.G(host, blockPos, bl4);
                }
                if (!((Boolean)object2).booleanValue()) continue block5;
                if (e3.q() != null && (!this.Y(host, e3.q()) || !this.K(host, blockPos, e3.q()))) continue;
                object = e3;
                continue block5;
            }
        }
        if (object == null) {
            this.k = d4 != Double.MAX_VALUE && !this.s(host, d4) ? String.format(Locale.ROOT, "Self damage too high: lowest %.1f HP, Max Self Damage %.1f", d4, host.maxSelf()) : (d5 < host.minDamage() ? String.format(Locale.ROOT, "Target damage too low: best %.1f HP, Min Damage %.1f", d5, host.minDamage()) : (host.visible() ? "No anchor spot with a reachable face or support" : "Aim at an anchor or at a support beside an anchor spot"));
        } else {
            BlacklistLog.debug((String)"AutoAnchor", (String)"Planned anchor at {}{}: {} HP on {}, {} HP to you", (Object[])new Object[]{((e)object).x().toShortString(), ((e)object).q() == null ? "" : " with shield at " + ((e)object).q().toShortString(), String.format(Locale.ROOT, "%.1f", ((e)object).n()), ((e)object).target().getName().getString(), String.format(Locale.ROOT, "%.1f", ((e)object).d())});
        }
        return (e)object;
    }

    private boolean c(AnchorPlanner.Host host, BlockPos blockPos, boolean bl) {
        boolean bl2;
        boolean bl3 = bl2 = PlacementControl.slot((Item)Items.GLOWSTONE, (boolean)host.autoSwitch()) != -1;
        if (!bl) {
            return bl2 && PlacementControl.slot((Item)Items.RESPAWN_ANCHOR, (boolean)host.autoSwitch()) != -1;
        }
        return this.m(blockPos) > 0 || bl2;
    }

    private boolean G(AnchorPlanner.Host host, BlockPos blockPos, boolean bl) {
        boolean bl2 = host.visible();
        if (!bl) {
            return PlacementControl.placementHit((BlockPos)blockPos, (Item)Items.RESPAWN_ANCHOR, (double)host.range(), (boolean)bl2, (boolean)host.autoSwitch()) != null;
        }
        if (!bl2) {
            return InteractionController.blockHit((BlockPos)blockPos, (double)this.H(host)) != null;
        }
        Vec3d vec3d = this.a.player.getEyePos();
        for (Vec3d vec3d2 : AutoCrystal.aimPoints((BlockPos)blockPos, (Vec3d)vec3d)) {
            if (InteractionController.blockHit((BlockPos)blockPos, (double)this.H(host), (Vec3d)vec3d2.subtract(vec3d)) == null) continue;
            return true;
        }
        return false;
    }

    private boolean Y(AnchorPlanner.Host host, BlockPos blockPos) {
        return PlacementControl.placementHit((BlockPos)blockPos, (Item)s.U(host), (double)host.range(), (boolean)host.visible(), (boolean)host.autoSwitch()) != null;
    }

    private boolean K(AnchorPlanner.Host host, BlockPos blockPos, BlockPos blockPos2) {
        Vec3d vec3d = this.a.player.getEyePos();
        Box box = new Box(blockPos2);
        double d2 = this.H(host);
        for (Vec3d vec3d2 : AutoCrystal.aimPoints((BlockPos)blockPos, (Vec3d)vec3d)) {
            BlockHitResult blockHitResult;
            if (vec3d.squaredDistanceTo(vec3d2) > d2 * d2 || box.raycast(vec3d, vec3d2).isPresent() || (blockHitResult = this.a.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.a.player))).getType() != HitResult.Type.MISS && !blockHitResult.getBlockPos().equals(blockPos)) continue;
            return true;
        }
        return false;
    }

    public void clear(AnchorPlanner.Host host, String string) {
        PlacementControl.cancel((Module)host.module());
        this.i();
        host.status(string);
    }

    public void forget() {
        if (this.u != null) {
            PlacementControl.cancel((Module)this.u);
        }
        this.i();
    }

    private void i() {
        this.M = null;
        this.v = null;
        this.h = null;
        this.R = 0L;
        this.T = 0L;
    }

    private static final class e {
        private final BlockPos X;
        private final BlockPos A;
        private final LivingEntity i;
        private final double R;
        private final double Z;
        private final double U;

        private e(BlockPos blockPos, BlockPos blockPos2, LivingEntity livingEntity, double d2, double d3, double d4) {
            this.X = blockPos;
            this.A = blockPos2;
            this.i = livingEntity;
            this.R = d2;
            this.Z = d3;
            this.U = d4;
        }

        double S() {
            return this.R - this.Z * 0.25;
        }




        public BlockPos x() {
            return this.X;
        }

        public BlockPos q() {
            return this.A;
        }

        public LivingEntity target() {
            return this.i;
        }

        public double n() {
            return this.R;
        }

        public double d() {
            return this.Z;
        }

        public double h() {
            return this.U;
        }
    }

    private static final class x {
        private final BlockPos U;
        private final float X;

        private x(BlockPos blockPos, float f2) {
            this.U = blockPos;
            this.X = f2;
        }




        public BlockPos L() {
            return this.U;
        }

        public float H() {
            return this.X;
        }
    }
}

