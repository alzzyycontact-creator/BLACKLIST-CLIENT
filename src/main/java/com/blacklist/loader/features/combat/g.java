/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.ControlServices
 *  com.blacklist.control.CriticalHitEligibility
 *  com.blacklist.control.CrystalAim
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.PlacementControl$NativePlacement
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.CartShot
 *  com.blacklist.loader.CartShot$Host
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.module.modules.player.MiddleClickFriend
 *  com.blacklist.render.BlacklistLog
 *  it.unimi.dsi.fastutil.objects.Object2IntMap$Entry
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.ControlServices;
import com.blacklist.control.CriticalHitEligibility;
import com.blacklist.control.CrystalAim;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.loader.CartShot;
import com.blacklist.loader.features.combat.a;
import com.blacklist.loader.features.combat.sw;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.render.BlacklistLog;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.TntMinecartEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.type.ItemEnchantmentsComponent;
import net.minecraft.component.DataComponentTypes;

public final class g
implements CartShot {
    private static final Item[] t = new Item[]{Items.RAIL, Items.POWERED_RAIL, Items.DETECTOR_RAIL, Items.ACTIVATOR_RAIL};
    private static final int u = 20;
    private final MinecraftClient L = MinecraftClient.getInstance();
    private l o = l.J;
    private s p;
    private s s;
    private e g;
    private double[] z;
    private BlockPos U;
    private Vec3d J;
    private long T;
    private float E = -1.0f;
    private String i = "";
    private Module h;

    public void explosion(Vec3d vec3d, float f2) {
        if (this.o == l.a && this.J != null && vec3d.squaredDistanceTo(this.J) < 1.0) {
            this.E = f2;
        }
    }

    public void tick(CartShot.Host host, long l5) {
        Object object;
        this.h = host.module();
        if (this.o == l.a && this.L(host, l5)) {
            return;
        }
        if (host.paused()) {
            this.H(host, "Paused: screen, focus or another camera owner");
            return;
        }
        int n2 = this.T();
        if (n2 < 0) {
            this.H(host, "Draw a Flame bow to arm");
            return;
        }
        Item item = com.blacklist.loader.features.combat.g.l();
        if (item == null || PlacementControl.slot((Item)Items.field_8069, (boolean)true) == -1) {
            this.H(host, "Rails and TNT carts must be in your hotbar or hands");
            return;
        }
        if (Aura.blocksUse()) {
            this.H(host, "Paused while Kill Aura lowers your shield");
            return;
        }
        double[] dArray = a.i(a.B(Math.max(n2, host.charge())));
        s s10 = this.p = host.visible() ? this.Y(host, item, dArray) : this.d(host, item, dArray);
        if (this.p == null) {
            this.o = l.J;
            this.g = null;
            host.report(this.i);
            return;
        }
        this.o = l.q;
        host.highlight(this.p.W());
        if (host.visible() && InteractionController.canAim((Module)host.module())) {
            object = RotationController.toward((Vec3d)this.L.player.getEyePos(), (Vec3d)this.p.z());
            float[] fArray = CrystalAim.step((float)this.L.player.getYaw(), (float)this.L.player.getPitch(), (float)object[0], (float)object[1], (double)host.turnSpeed());
            RotationController.request((Module)host.module(), (RotationController.Owner)RotationController.Owner.AUTOCART, (float)fArray[0], (float)fArray[1], (double)1.0);
        }
        if (n2 < host.charge()) {
            host.status(String.format(Locale.ROOT, "Drawing %d/%d; expected %.1f HP", n2, host.charge(), this.p.V()));
            return;
        }
        host.status(String.format(Locale.ROOT, "Armed; expected %.1f HP, worst self %.1f HP", this.p.V(), this.p.d()));
        object = this.p;
        InteractionController.requestUse((Module)host.module(), () -> this.D(host), () -> this.z((s)object, host));
    }

    private s Y(CartShot.Host host, Item item, double[] dArray) {
        s s10;
        List<LivingEntity> list = this.m(host);
        if (list.isEmpty()) {
            return (s)this.e(host.mobs() ? "No target in range" : "No target (enable Mobs to test on hostile mobs)");
        }
        if (this.p != null && this.p.target() != null && list.contains(this.p.target()) && (s10 = this.b(host, this.p.W(), this.p.z(), item, dArray, list)) != null) {
            return s10;
        }
        s10 = null;
        HashSet<BlockPos> hashSet = new HashSet<BlockPos>();
        for (LivingEntity livingEntity : list) {
            for (int i2 = -1; i2 <= 0; ++i2) {
                for (int i3 = -1; i3 <= 1; ++i3) {
                    for (int i4 = -1; i4 <= 1; ++i4) {
                        s s11;
                        BlockPos blockPos = livingEntity.getBlockPos().method_10069(i3, i2, i4);
                        if (!hashSet.add(blockPos) || (s11 = this.b(host, blockPos, null, item, dArray, list)) == null || s10 != null && !(com.blacklist.loader.features.combat.g.s(s11) > com.blacklist.loader.features.combat.g.s(s10))) continue;
                        s10 = s11;
                    }
                }
            }
        }
        return s10 != null ? s10 : (s)this.e("No reachable rail spot meets the damage limits");
    }

    private static double s(s s10) {
        return s10.V() - s10.d() * 0.25;
    }

    private s b(CartShot.Host host, BlockPos blockPos, Vec3d vec3d, Item item, double[] dArray, List<LivingEntity> list) {
        if (!this.L.world.isChunkLoaded(blockPos)) {
            return null;
        }
        if (!this.L.world.getBlockState(blockPos).isIn(BlockTags.field_15463) && !PlacementControl.replaceable((BlockPos)blockPos)) {
            return null;
        }
        Vec3d vec3d2 = this.L.player.getEyePos();
        double d2 = this.d(host);
        if (vec3d2.squaredDistanceTo(Vec3d.ofCenter(blockPos)) > (d2 + 1.0) * (d2 + 1.0)) {
            return null;
        }
        for (Vec3d vec3d3 : vec3d != null ? List.of(vec3d) : com.blacklist.loader.features.combat.g.T(blockPos)) {
            Vec3d vec3d4 = vec3d3.subtract(vec3d2);
            e e2 = this.q(host, vec3d4, vec3d4, blockPos, item);
            if (e2 == null) continue;
            return this.u(host, e2, vec3d3, dArray, list, true);
        }
        return null;
    }

    private static List<Vec3d> T(BlockPos blockPos) {
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(9);
        for (double d2 : new double[]{0.0, -0.42, 0.42}) {
            for (double d3 : new double[]{0.0, -0.42, 0.42}) {
                arrayList.add(new Vec3d((double)blockPos.getX() + 0.5 + d2, (double)blockPos.getY() + 0.0625, (double)blockPos.getZ() + 0.5 + d3));
            }
        }
        return arrayList;
    }

    private s d(CartShot.Host host, Item item, double[] dArray) {
        Vec3d vec3d = this.L.player.getRotationVector();
        e e2 = this.q(host, vec3d, vec3d, null, item);
        return e2 == null ? null : this.u(host, e2, e2.N(), dArray, this.m(host), false);
    }

    private s u(CartShot.Host host, e e2, Vec3d vec3d, double[] dArray, List<LivingEntity> list, boolean bl) {
        double d2 = sw.n(this.L.player, e2.N(), dArray[2]);
        if (host.antiSelf() && !sw.C(d2, host.maxSelf(), this.L.player.getHealth() + this.L.player.getAbsorptionAmount())) {
            return (s)this.e(String.format(Locale.ROOT, "Worst-case self damage %.1f HP is over the limit", d2));
        }
        LivingEntity livingEntity = null;
        double d3 = 0.0;
        for (LivingEntity livingEntity2 : list) {
            double d4 = a.i(sw.H(livingEntity2, e2.N(), dArray));
            if (!(d4 > d3)) continue;
            d3 = d4;
            livingEntity = livingEntity2;
        }
        if (bl && (livingEntity == null || d3 < host.minDamage())) {
            return (s)this.e(String.format(Locale.ROOT, "Expected %.1f HP is below Min Damage", d3));
        }
        return new s(e2.J(), vec3d, livingEntity, d3, d2);
    }

    private e q(CartShot.Host host, Vec3d vec3d, Vec3d vec3d2, BlockPos blockPos, Item item) {
        Vec3d vec3d3;
        Object object;
        BlockState blockState;
        BlockPos blockPos2;
        Vec3d vec3d4 = this.L.player.getEyePos();
        double d2 = this.d(host);
        Vec3d vec3d5 = vec3d4.add(vec3d.normalize().multiply(d2));
        BlockHitResult blockHitResult = this.L.world.raycast(new RaycastContext(vec3d4, vec3d5, RaycastContext.ShapeType.field_17559, RaycastContext.FluidHandling.field_1348, this.L.player));
        if (blockHitResult.getType() != HitResult.Type.field_1332) {
            return (e)this.e("Aim at the top of a block within reach");
        }
        BlockHitResult blockHitResult2 = null;
        BlockState blockState2 = this.L.world.getBlockState(blockHitResult.getBlockPos());
        if (blockState2.isIn(BlockTags.field_15463)) {
            if (PlacementControl.supportHit((BlockPos)blockHitResult.getBlockPos(), (Vec3d)vec3d, (double)d2) == null) {
                return (e)this.e("That rail is outside native reach");
            }
            blockPos2 = blockHitResult.getBlockPos();
            blockState = blockState2;
        } else {
            PlacementControl.NativePlacement nativePlacement;
            blockHitResult2 = PlacementControl.supportHit((BlockPos)blockHitResult.getBlockPos(), (Vec3d)vec3d, (double)d2);
            PlacementControl.NativePlacement nativePlacement2 = nativePlacement = blockHitResult2 == null ? null : PlacementControl.nativePlacement((BlockHitResult)blockHitResult2, (Item)item, (boolean)true);
            if (nativePlacement == null) {
                return (e)this.e("A rail cannot be placed on that support");
            }
            blockPos2 = nativePlacement.target();
            blockState = nativePlacement.state();
        }
        if (blockPos != null && !blockPos2.equals(blockPos)) {
            return (e)this.e("Aim does not reach the planned rail");
        }
        if (blockHitResult2 != null && blockState.getOutlineShape(this.L.world, blockPos2).raycast(vec3d4, vec3d5, blockPos2) == null) {
            return (e)this.e("Aim at a top face so the cart lands on the new rail");
        }
        Object object2 = blockState.getBlock();
        boolean bl = object2 instanceof AbstractRailBlock && blockState.get(((AbstractRailBlock)(object = (AbstractRailBlock)object2)).getShapeProperty()).isAscending();
        object = new Vec3d((double)blockPos2.getX() + 0.5, (double)blockPos2.getY() + 0.0625 + (bl ? 0.5 : 0.0), (double)blockPos2.getZ() + 0.5);
        object2 = EntityType.field_6053.getDimensions().getBoxAt((Vec3d)object);
        if (!this.L.world.getOtherEntities(null, (Box)object2, entity -> entity instanceof AbstractMinecartEntity).isEmpty()) {
            return (e)this.e("A minecart already occupies that rail");
        }
        Vec3d vec3d6 = vec3d4.subtract(0.0, 0.1, 0.0);
        BlockHitResult blockHitResult3 = this.L.world.raycast(new RaycastContext(vec3d6, vec3d3 = vec3d6.add(vec3d2.normalize().multiply(vec3d6.distanceTo((Vec3d)object) + 2.0)), RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, this.L.player));
        if (blockHitResult3.getType() != HitResult.Type.field_1333) {
            vec3d3 = blockHitResult3.getPos();
        }
        ArrayList<Box> arrayList = new ArrayList<Box>();
        for (Entity entity2 : this.L.world.getOtherEntities(this.L.player, new Box(vec3d6, vec3d3).expand(1.0), entity -> entity.canBeHitByProjectile() && !entity.isSpectator())) {
            arrayList.add(entity2.getBoundingBox());
        }
        if (!a.S(vec3d6, vec3d3, (Box)object2, arrayList)) {
            return (e)this.e("The arrow would hit something before the cart");
        }
        if (this.Y(vec3d6) || this.Y((Vec3d)object)) {
            return (e)this.e("Rain or water would put out the Flame arrow");
        }
        return new e(blockPos2, blockHitResult2, item, (Vec3d)object);
    }

    private boolean Y(Vec3d vec3d) {
        BlockPos blockPos = BlockPos.ofFloored(vec3d);
        return this.L.world.hasRain(blockPos) || this.L.world.getFluidState(blockPos).isIn(FluidTags.field_15517);
    }

    private boolean p(CartShot.Host host) {
        Vec3d vec3d;
        this.g = null;
        int n2 = this.T();
        if (!host.running() || this.p == null || n2 < host.charge() || Aura.blocksUse() || this.p.target() != null && host.visible() && !this.l(host, this.p.target())) {
            return false;
        }
        Item item = com.blacklist.loader.features.combat.g.l();
        if (item == null || PlacementControl.slot((Item)Items.field_8069, (boolean)true) == -1) {
            return false;
        }
        Vec3d vec3d2 = this.L.player.getRotationVector();
        e e2 = this.q(host, vec3d2, vec3d = CriticalHitEligibility.reportedLook((Vec3d)vec3d2), this.p.W(), item);
        if (e2 == null) {
            host.report(vec3d.dotProduct(vec3d2) < Math.cos(Math.toRadians(0.5)) ? "Waiting for the aim to reach the server" : this.i);
            return false;
        }
        double[] dArray = a.i(a.B(n2));
        s s10 = this.u(host, e2, this.p.z(), dArray, this.p.target() == null ? List.of() : List.of(this.p.target()), host.visible());
        if (s10 == null) {
            host.report(this.i);
            return false;
        }
        this.g = e2;
        this.s = s10;
        this.z = dArray;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void D(CartShot.Host host) {
        e e2 = this.g;
        this.g = null;
        if (e2 == null) {
            return;
        }
        PlayerInventory playerInventory = this.L.player.getInventory();
        int n2 = playerInventory.getSelectedSlot();
        int n3 = e2.P() == null ? n2 : PlacementControl.slot((Item)e2.s(), (boolean)true);
        int n4 = PlacementControl.slot((Item)Items.field_8069, (boolean)true);
        if (n3 == -1 || n4 == -1) {
            return;
        }
        int n5 = this.T();
        try {
            this.L.interactionManager.stopUsingItem(this.L.player);
            if (e2.P() != null && !this.s(n3, e2.P())) {
                this.s(host, "Rail placement rejected; the arrow flew without a cart");
                return;
            }
            BlockHitResult blockHitResult = PlacementControl.supportHit((BlockPos)e2.J(), (Vec3d)this.L.player.getRotationVector(), (double)this.d(host));
            if (blockHitResult == null || !this.L.world.getBlockState(e2.J()).isIn(BlockTags.field_15463)) {
                this.s(host, "Placed rail is off the look; the arrow flew without a cart");
                return;
            }
            if (!this.s(n4, blockHitResult)) {
                this.s(host, "Cart use rejected; the arrow flew without a cart");
                return;
            }
        }
        finally {
            playerInventory.setSelectedSlot(n2);
        }
        this.o = l.a;
        this.U = e2.J();
        this.J = e2.N();
        this.T = this.L.world.getTime();
        this.E = -1.0f;
        host.status("Released; waiting for detonation");
        BlacklistLog.info((String)"AutoCart", (String)"Released after {} draw ticks into a cart on {}{}; power {} to {}, expected {} HP{}, worst self {} HP", (Object[])new Object[]{n5, e2.J(), e2.P() == null ? " (existing rail)" : "", com.blacklist.loader.features.combat.g.f(this.z[0]), com.blacklist.loader.features.combat.g.f(this.z[2]), com.blacklist.loader.features.combat.g.f(this.s.V()), this.s.target() == null ? "" : " to " + this.s.target().getName().getString(), com.blacklist.loader.features.combat.g.f(this.s.d())});
    }

    private boolean s(int n2, BlockHitResult blockHitResult) {
        Hand hand;
        boolean bl;
        if (n2 >= 0) {
            this.L.player.getInventory().setSelectedSlot(n2);
        }
        if (bl = this.L.interactionManager.interactBlock(this.L.player, hand = n2 == -2 ? Hand.field_5810 : Hand.field_5808, blockHitResult).isAccepted()) {
            Swings.use((LivingEntity)this.L.player, (Hand)hand);
        }
        return bl;
    }

    private boolean L(CartShot.Host host, long l5) {
        if (this.E >= 0.0f) {
            BlacklistLog.info((String)"AutoCart", (String)"Cart on {} detonated {} ticks after release with server power {}", (Object[])new Object[]{this.U, l5 - this.T, com.blacklist.loader.features.combat.g.f(this.E)});
            this.done(host, String.format(Locale.ROOT, "Detonated with power %.2f", Float.valueOf(this.E)));
            return false;
        }
        if (l5 - this.T <= 20L) {
            return true;
        }
        BlockPos blockPos = this.U;
        boolean bl = !this.L.world.getOtherEntities(null, new Box(blockPos), entity -> entity instanceof TntMinecartEntity).isEmpty();
        this.s(host, (bl ? "No detonation; the cart remains, so the arrow missed or was put out" : "No detonation observed within one second") + " at " + blockPos.toShortString());
        return false;
    }

    private boolean l(CartShot.Host host, LivingEntity livingEntity) {
        if (livingEntity == this.L.player || !livingEntity.isAlive() || livingEntity.isRemoved() || livingEntity.isSpectator() || livingEntity.getEntityWorld() != this.L.world || (double)this.L.player.distanceTo(livingEntity) > host.targetRange() || this.L.player.isTeammate(livingEntity)) {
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

    private List<LivingEntity> m(CartShot.Host host) {
        ArrayList<LivingEntity> arrayList = new ArrayList<LivingEntity>();
        for (Entity entity : this.L.world.getEntities()) {
            LivingEntity livingEntity;
            if (!(entity instanceof LivingEntity) || !this.l(host, livingEntity = (LivingEntity)entity)) continue;
            arrayList.add(livingEntity);
        }
        arrayList.sort(Comparator.comparingDouble(this.L.player::squaredDistanceTo));
        return arrayList.size() > 4 ? new ArrayList<LivingEntity>(arrayList.subList(0, 4)) : arrayList;
    }

    private int T() {
        ClientPlayerEntity clientPlayerEntity = this.L.player;
        if (clientPlayerEntity == null || !clientPlayerEntity.isUsingItem()) {
            return -1;
        }
        ItemStack itemStack = clientPlayerEntity.getActiveItem();
        return itemStack.isOf(Items.field_8102) && com.blacklist.loader.features.combat.g.y(itemStack) ? clientPlayerEntity.getItemUseTime() : -1;
    }

    private static boolean y(ItemStack itemStack) {
        ItemEnchantmentsComponent itemEnchantmentsComponent = itemStack.get(DataComponentTypes.field_49633);
        if (itemEnchantmentsComponent == null) {
            return false;
        }
        for (Object2IntMap.Entry<RegistryEntry<Enchantment>> entry : itemEnchantmentsComponent.getEnchantmentEntries()) {
            if (!((RegistryEntry)entry.getKey()).matchesKey(Enchantments.field_9126)) continue;
            return true;
        }
        return false;
    }

    private static Item l() {
        for (Item item : t) {
            if (PlacementControl.slot((Item)item, (boolean)true) == -1) continue;
            return item;
        }
        return null;
    }

    private double d(CartShot.Host host) {
        return Math.min(host.range(), this.L.player.getBlockInteractionRange());
    }

    private static String f(double d2) {
        return String.format(Locale.ROOT, "%.2f", d2);
    }

    private <T> T e(String string) {
        this.i = string;
        return null;
    }

    private void H(CartShot.Host host, String string) {
        this.o = l.J;
        this.p = null;
        this.g = null;
        host.report(string);
    }

    private void s(CartShot.Host host, String string) {
        BlacklistLog.info((String)"AutoCart", (String)"{}", (Object[])new Object[]{string});
        this.done(host, string);
    }

    public void done(CartShot.Host host, String string) {
        this.w();
        host.status(string);
    }

    public void forget() {
        if (this.h != null) {
            InteractionController.cancel((Module)this.h);
        }
        this.w();
    }

    private void w() {
        this.o = l.J;
        this.p = null;
        this.g = null;
        this.U = null;
        this.J = null;
        this.E = -1.0f;
    }

    private /* synthetic */ boolean z(s s10, CartShot.Host host) {
        return this.p == s10 && this.o == l.q && this.p(host);
    }

    private static enum l {

        J,
        q,
        a;

    }

    private static final class s {
        private final BlockPos J;
        private final Vec3d h;
        private final LivingEntity y;
        private final double O;
        private final double A;

        private s(BlockPos blockPos, Vec3d vec3d, LivingEntity livingEntity, double d2, double d3) {
            this.J = blockPos;
            this.h = vec3d;
            this.y = livingEntity;
            this.O = d2;
            this.A = d3;
        }




        public BlockPos W() {
            return this.J;
        }

        public Vec3d z() {
            return this.h;
        }

        public LivingEntity target() {
            return this.y;
        }

        public double V() {
            return this.O;
        }

        public double d() {
            return this.A;
        }
    }

    private static final class e {
        private final BlockPos S;
        private final BlockHitResult C;
        private final Item A;
        private final Vec3d d;

        private e(BlockPos blockPos, BlockHitResult blockHitResult, Item item, Vec3d vec3d) {
            this.S = blockPos;
            this.C = blockHitResult;
            this.A = item;
            this.d = vec3d;
        }




        public BlockPos J() {
            return this.S;
        }

        public BlockHitResult P() {
            return this.C;
        }

        public Item s() {
            return this.A;
        }

        public Vec3d N() {
            return this.d;
        }
    }
}

