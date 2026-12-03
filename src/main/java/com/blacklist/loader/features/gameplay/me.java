/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.WaterDrain
 *  com.blacklist.loader.WaterDrain$Host
 *  com.blacklist.mixin.CombatMinecraftAccessor
 *  com.blacklist.mixin.LungeGameModeAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.loader.WaterDrain;
import com.blacklist.mixin.CombatMinecraftAccessor;
import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.FluidDrainable;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.hit.HitResult;
import net.minecraft.block.FluidBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.fluid.Fluids;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class me
implements WaterDrain {
    public static final int j = 2;
    public static final long t = 60000L;
    private static final double S = 0.4;
    private static final int K = 512;
    private WaterDrain.Host l;
    private Module U;
    private MinecraftClient b;
    private NumberSetting A;
    private NumberSetting y;
    private BooleanSetting V;
    private BooleanSetting u;
    private CombatHotbarReturn F;
    private final Map<BlockPos, int[]> D = new HashMap<BlockPos, int[]>();
    private final Map<BlockPos, Long> h = new HashMap<BlockPos, Long>();
    private ClientPlayerEntity q;
    private ClientWorld g;
    private BlockPos X;
    private Vec3d a;
    private boolean m;
    private float C;
    private float Q;
    private int P;
    private int f;
    private String B = "Ready";

    public static int j(double d2, int n2, double d3, int n3) {
        int n4 = Double.compare(d3, d2);
        return n4 != 0 ? n4 : Integer.compare(n3, n2);
    }

    public static boolean q(int n2, boolean bl) {
        return n2 == 1 || bl;
    }

    public static boolean q(int n2) {
        return n2 >= 2;
    }

    public void attach(WaterDrain.Host host) {
        if (this.l != null) {
            return;
        }
        this.l = host;
        this.U = host.module();
        this.b = MinecraftClient.getInstance();
        this.A = host.range();
        this.y = host.delay();
        this.V = host.waterlogged();
        this.u = host.ignoreOwn();
        this.F = new CombatHotbarReturn(this.U);
    }

    public String status() {
        return this.B;
    }

    public void enable() {
        this.Z();
        this.q = this.b.player;
        this.g = this.b.world;
        this.B = "Ready";
        BlacklistLog.info((String)"AutoDrain", (String)"Enabled; range {}, delay {} ticks, waterlogged={}, ignore own={}", (Object[])new Object[]{this.A.getValue(), ((Double)this.y.getValue()).intValue(), this.V.getValue(), this.u.getValue()});
    }

    public void disable() {
        if (this.U == null) {
            return;
        }
        if (this.m && this.q != null && this.q == this.b.player) {
            this.F.drop(this.b, true);
            this.q.setYaw(this.C);
            this.q.setPitch(this.Q);
        }
        this.Z();
        this.q = null;
        this.g = null;
    }

    private void Z() {
        InteractionController.cancel((Module)this.U);
        this.m = false;
        this.X = null;
        this.a = null;
        this.P = 0;
        this.f = 0;
        this.D.clear();
        this.h.clear();
    }

    private boolean h() {
        CameraState.Owner owner = CameraState.owner();
        return !InteractionController.allowed() || this.b.currentScreen != null || owner != CameraState.Owner.NONE;
    }

    public void tick() {
        if (this.q != this.b.player || this.g != this.b.world) {
            this.F.drop(this.b, false);
            this.Z();
            this.l.clearOwnWater();
            this.q = this.b.player;
            this.g = this.b.world;
        }
        if (this.q == null || this.g == null) {
            return;
        }
        if (this.h()) {
            if (this.m) {
                this.B = "Paused";
            }
            return;
        }
        this.L(System.currentTimeMillis());
        if (this.P > 0) {
            --this.P;
            return;
        }
        int n2 = PlacementControl.slot((Item)Items.field_8550, (boolean)true);
        if (n2 == -1) {
            this.A("No empty buckets");
            return;
        }
        ItemStack itemStack = n2 == -2 ? this.q.getOffHandStack() : this.q.getInventory().getStack(n2);
        if (!me.q(itemStack.getCount(), this.q.getInventory().getEmptySlot() != -1)) {
            this.A("Inventory full");
            return;
        }
        if (!this.P()) {
            this.A((String)(this.f > 0 ? "Drained " + this.f : "No water in reach"));
            return;
        }
        if (!this.m) {
            this.m = true;
            this.f = 0;
            this.C = this.q.getYaw();
            this.Q = this.q.getPitch();
            BlacklistLog.debug((String)"AutoDrain", (String)"Run started at {}", (Object[])new Object[]{this.X});
        }
        this.B = "Draining";
        float[] fArray = RotationController.toward((Vec3d)this.q.getEyePos(), (Vec3d)this.a);
        RotationController.request((Module)this.U, (RotationController.Owner)RotationController.Owner.AUTODRAIN, (float)fArray[0], (float)fArray[1], (double)1.0);
        InteractionController.requestUse((Module)this.U, this::U, this::e);
    }

    private boolean P() {
        double d2 = Math.min((Double)this.A.getValue(), this.q.getBlockInteractionRange());
        Vec3d vec3d = this.q.getEyePos();
        int n2 = (int)Math.ceil(d2);
        BlockPos blockPos = BlockPos.ofFloored(vec3d);
        long l5 = System.currentTimeMillis();
        Vec3i vec3i = null;
        Vec3d vec3d2 = null;
        double d3 = 0.0;
        for (BlockPos blockPos2 : BlockPos.iterate(blockPos.method_10069(-n2, -n2, -n2), blockPos.method_10069(n2, n2, n2))) {
            Vec3d vec3d3;
            double d4;
            if (!this.e(blockPos2, l5) || (d4 = vec3d.distanceTo(vec3d3 = Vec3d.ofBottomCenter(blockPos2).add(0.0, 0.4, 0.0))) > d2 || vec3i != null && me.j(d4, blockPos2.getY(), d3, vec3i.getY()) >= 0 || !this.F(blockPos2, vec3d, vec3d3.subtract(vec3d), d2)) continue;
            vec3i = blockPos2.toImmutable();
            vec3d2 = vec3d3;
            d3 = d4;
        }
        this.X = vec3i;
        this.a = vec3d2;
        return vec3i != null;
    }

    private boolean e(BlockPos blockPos, long l5) {
        Object object;
        if (!this.g.getFluidState(blockPos).isEqualAndStill(Fluids.WATER)) {
            return false;
        }
        BlockState blockState = this.g.getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof FluidDrainable)) {
            return false;
        }
        if (!(blockState.getBlock() instanceof FluidBlock) && !((Boolean)this.V.getValue()).booleanValue()) {
            return false;
        }
        if (this.q.getBoundingBox().intersects(new Box(blockPos))) {
            return false;
        }
        if (((Boolean)this.u.getValue()).booleanValue() && (object = this.l.ownWater(blockPos)) != null && l5 - (Long)object < 120000L) {
            return false;
        }
        object = this.D.get(blockPos);
        return object == null || !me.q((int)object[0]);
    }

    private boolean F(BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2, double d2) {
        Vec3d vec3d3 = vec3d.add(vec3d2.normalize().multiply(d2));
        BlockHitResult blockHitResult = this.g.raycast(new RaycastContext(vec3d, vec3d3, RaycastContext$ShapeType.field_17559, RaycastContext$FluidHandling.field_1345, this.q));
        return blockHitResult.getType() == HitResult$Type.field_1332 && blockHitResult.getBlockPos().equals(blockPos);
    }

    private boolean e() {
        if (!this.m || this.X == null || this.q.isUsingItem() || !this.y()) {
            return false;
        }
        if (!this.g.getFluidState(this.X).isEqualAndStill(Fluids.WATER)) {
            return false;
        }
        double d2 = Math.min((Double)this.A.getValue(), this.q.getBlockInteractionRange());
        return this.F(this.X, this.q.getEyePos(), this.q.getRotationVector(), d2);
    }

    private boolean y() {
        int n2 = PlacementControl.slot((Item)Items.field_8550, (boolean)true);
        return n2 == -2 || n2 >= 0 && (n2 == this.q.getInventory().getSelectedSlot() || CombatHotbarReturn.available((Module)this.U));
    }

    private Hand i() {
        int n2 = PlacementControl.slot((Item)Items.field_8550, (boolean)true);
        if (n2 == -2) {
            return Hand.field_5810;
        }
        if (n2 < 0) {
            return null;
        }
        if (n2 != this.q.getInventory().getSelectedSlot() && !this.F.take(this.q, n2)) {
            return null;
        }
        return Hand.field_5808;
    }

    private void U() {
        if (!this.e()) {
            return;
        }
        Hand hand = this.i();
        if (hand == null) {
            return;
        }
        BlockPos blockPos2 = this.X;
        boolean bl = this.b.interactionManager.interactItem(this.q, hand).isAccepted();
        this.P = ((Double)this.y.getValue()).intValue();
        if (!bl) {
            this.B = "Scoop rejected";
            BlacklistLog.debug((String)"AutoDrain", (String)"Scoop at {} rejected locally", (Object[])new Object[]{blockPos2});
            return;
        }
        Swings.use((LivingEntity)this.q, (Hand)hand);
        ((CombatMinecraftAccessor)this.b).blacklistUseDelay(4);
        long l5 = System.currentTimeMillis();
        int[] nArray = this.D.computeIfAbsent(blockPos2, blockPos -> new int[1]);
        nArray[0] = nArray[0] + 1;
        this.h.put(blockPos2, l5);
        ++this.f;
        if (me.q(nArray[0])) {
            BlacklistLog.debug((String)"AutoDrain", (String)"{} refills; skipped for {} s", (Object[])new Object[]{blockPos2, 60L});
        }
        BlacklistLog.debug((String)"AutoDrain", (String)"Scooped {} ({} this run)", (Object[])new Object[]{blockPos2, this.f});
    }

    private void A(String string) {
        this.B = string;
        if (!this.m) {
            return;
        }
        int n2 = this.q.getInventory().getSelectedSlot();
        this.F.drop(this.b, true);
        if (this.b.interactionManager != null && n2 != this.q.getInventory().getSelectedSlot()) {
            ((LungeGameModeAccessor)this.b.interactionManager).blacklistSyncCarriedItem();
        }
        RotationController.request((Module)this.U, (RotationController.Owner)RotationController.Owner.AUTODRAIN, (float)this.C, (float)this.Q, (double)1.0);
        BlacklistLog.debug((String)"AutoDrain", (String)"Run ended after {} scoops: {}", (Object[])new Object[]{this.f, string});
        this.m = false;
        this.X = null;
        this.a = null;
    }

    private void L(long l5) {
        this.l.pruneOwnWater(l5);
        this.h.entrySet().removeIf(entry -> {
            boolean bl;
            boolean bl2 = bl = l5 - (Long)entry.getValue() >= 60000L;
            if (bl) {
                this.D.remove(entry.getKey());
            }
            return bl;
        });
        if (this.D.size() > 512) {
            this.D.clear();
            this.h.clear();
        }
    }
}

