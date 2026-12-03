/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.ItemPlacementContext
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.block.CraftingTableBlock
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Direction$Axis
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.block.ShapeContext
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.world.WorldView
 *  net.minecraft.block.RespawnAnchorBlock
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.control;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatServices;
import com.blacklist.control.ControlServices;
import com.blacklist.control.InteractionController;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.combat.AntiTrap;
import com.blacklist.module.modules.combat.AutoAnchor;
import com.blacklist.module.modules.combat.AutoTrap;
import com.blacklist.module.modules.combat.AutoWeb;
import com.blacklist.module.modules.combat.IgnoreEntity;
import com.blacklist.module.modules.player.MiddleClickFriend;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.ShapeContext;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.WorldView;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.network.ClientPlayerEntity;

public final class PlacementControl {
    private static final Map<Module, Plan> a = new LinkedHashMap<Module, Plan>();
    private static final Map<Module, String> j = new HashMap<Module, String>();
    private static final Map<Module, Long> d = new HashMap<Module, Long>();
    private static final Direction[] i = new Direction[]{Direction.field_11036, Direction.field_11043, Direction.field_11035, Direction.field_11039, Direction.field_11034, Direction.field_11033};

    public static boolean intentCurrent(Object object, Object object2, Object object3, Object object4, int n, int n2) {
        int n3 = n2 - n;
        return object != null && object == object2 && object3 != null && object3 == object4 && n3 >= 0 && n3 <= 1;
    }

    public static String rejection(Module module) {
        return j.getOrDefault(module, "No supported face within native reach");
    }

    private static void O(Module module, String string) {
        j.put(module, string);
    }

    private static void p(Module module, String string) {
        PlacementControl.O(module, string);
        long l = System.nanoTime();
        long l2 = d.getOrDefault(module, Long.MIN_VALUE);
        if (l2 == Long.MIN_VALUE || l - l2 >= 2000000000L) {
            d.put(module, l);
            BlacklistLog.info(module.getName(), "Placement paused: {}", string);
        }
    }

    public static void cancel(Module module) {
        a.remove(module);
        InteractionController.cancel(module);
    }

    public static void clear() {
        a.clear();
        j.clear();
        d.clear();
    }

    public static void clearForScreen() {
        a.values().removeIf(plan -> !plan.source.isRuntimeActive() || !plan.source.allowsScreenInteractions());
    }

    public static void clearForDetachedCamera() {
        a.values().removeIf(plan -> !InteractionController.detachedAllowed(plan.source));
    }

    private static boolean B(Module module) {
        return module == null ? InteractionController.allowed() : InteractionController.allowed(module);
    }

    public static boolean placing(Module module) {
        Plan plan = a.get(module);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return plan != null && minecraftClient.player != null && PlacementControl.intentCurrent(plan.world, minecraftClient.world, plan.player, minecraftClient.player, plan.tick, minecraftClient.player.age);
    }

    public static int slot(Item item2, boolean bl) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return -1;
        }
        int n = clientPlayerEntity.getInventory().getSelectedSlot();
        if (PlacementControl.m(clientPlayerEntity.getMainHandStack(), item2)) {
            return n;
        }
        if (PlacementControl.m(clientPlayerEntity.getOffHandStack(), item2)) {
            return -2;
        }
        if (bl) {
            for (int i = 0; i < 9; ++i) {
                if (!PlacementControl.m(clientPlayerEntity.getInventory().getStack(i), item2)) continue;
                return i;
            }
        }
        return -1;
    }

    private static boolean m(ItemStack itemStack, Item item2) {
        return item2 == Items.AIR ? itemStack.isEmpty() : itemStack.isOf(item2);
    }

    public static boolean replaceable(BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.world != null && minecraftClient.world.isChunkLoaded(blockPos) && !minecraftClient.world.isOutOfHeightLimit(blockPos) && minecraftClient.world.getWorldBorder().contains(blockPos) && minecraftClient.world.getBlockState(blockPos).isReplaceable();
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public static boolean placeableInto(BlockPos blockPos, Item item2) {
        if (PlacementControl.replaceable(blockPos)) {
            return true;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!(item2 instanceof BlockItem)) return false;
        BlockItem blockItem = (BlockItem)item2;
        if (minecraftClient.world == null) return false;
        if (!minecraftClient.world.isChunkLoaded(blockPos)) return false;
        if (minecraftClient.world.isOutOfHeightLimit(blockPos)) return false;
        if (!minecraftClient.world.getWorldBorder().contains(blockPos)) return false;
        if (!minecraftClient.world.getBlockState(blockPos).isOf(blockItem.getBlock())) return false;
        return true;
    }

    private static BlockHitResult P(Module module, BlockPos blockPos, Vec3d vec3d, double d, boolean bl) {
        if (!PlacementControl.B(module)) {
            return null;
        }
        return PlacementControl.U(module, MinecraftClient.getInstance().player.getEyePos(), blockPos, vec3d, d, bl);
    }

    private static BlockHitResult U(Module module, Vec3d vec3d, BlockPos blockPos, Vec3d vec3d2, double d, boolean bl) {
        if (!PlacementControl.B(module)) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d2 = Math.min(d, minecraftClient.player.getBlockInteractionRange());
        Vec3d vec3d3 = vec3d.add(vec3d2.normalize().multiply(d2));
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d, vec3d3, RaycastContext.ShapeType.field_17559, RaycastContext.FluidHandling.field_1348, (Entity)minecraftClient.player));
        if (blockHitResult.getType() != HitResult.Type.field_1332 || !blockHitResult.getBlockPos().equals((Object)blockPos)) {
            return null;
        }
        if (bl) {
            return blockHitResult;
        }
        for (Entity entity2 : minecraftClient.world.getOtherEntities((Entity)minecraftClient.player, new Box(vec3d, blockHitResult.getPos()).expand(1.0))) {
            if (!entity2.canHit() || entity2.isSpectator() || IgnoreEntity.ignores(entity2) || !InteractionGeometry.occludes(vec3d, blockHitResult.getPos(), entity2.getBoundingBox())) continue;
            return null;
        }
        return blockHitResult;
    }

    public static BlockHitResult findPlacementHit(BlockPos blockPos, Vec3d vec3d, Vec3d vec3d2, double d, boolean bl, PlacementScene placementScene) {
        if (!placementScene.replaceable(blockPos)) {
            return null;
        }
        block0: for (Direction direction : Direction.values()) {
            BlockPos blockPos2 = blockPos.method_10093(direction);
            if (!placementScene.usableSupport(blockPos2)) continue;
            Direction direction2 = direction.getOpposite();
            for (Vec3d vec3d3 : PlacementControl.faceSamples(blockPos2, direction2)) {
                BlockHitResult blockHitResult = placementScene.ray(blockPos2, bl ? vec3d3.subtract(vec3d) : vec3d2, d);
                if (blockHitResult != null && blockHitResult.getSide() == direction2 && placementScene.contextMatches(blockHitResult, blockPos)) {
                    return blockHitResult;
                }
                if (bl) continue;
                continue block0;
            }
        }
        return null;
    }

    public static List<Vec3d> faceSamples(BlockPos blockPos, Direction direction) {
        Vec3d vec3d = Vec3d.ofCenter((Vec3i)blockPos).add(new Vec3d((double)direction.getOffsetX(), (double)direction.getOffsetY(), (double)direction.getOffsetZ()).multiply(0.499));
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(9);
        for (double d : new double[]{0.0, -0.42, 0.42}) {
            for (double d2 : new double[]{0.0, -0.42, 0.42}) {
                arrayList.add(switch (direction.getAxis()) {
                    default -> throw new MatchException(null, null);
                    case Direction.Axis.field_11048 -> vec3d.add(0.0, d, d2);
                    case Direction.Axis.field_11052 -> vec3d.add(d, 0.0, d2);
                    case Direction.Axis.field_11051 -> vec3d.add(d, d2, 0.0);
                });
            }
        }
        return arrayList;
    }

    private static boolean C(Module module, BlockPos blockPos) {
        AimSource aimSource;
        return !(module instanceof AimSource) || (aimSource = (AimSource)((Object)module)).trustsSupport(blockPos);
    }

    public static boolean usableSupport(BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.world.isChunkLoaded(blockPos)) {
            return false;
        }
        BlockState blockState = minecraftClient.world.getBlockState(blockPos);
        return !blockState.isReplaceable() && (minecraftClient.player.isSneaking() || !blockState.hasBlockEntity() && !(blockState.getBlock() instanceof RespawnAnchorBlock) && !(blockState.getBlock() instanceof CraftingTableBlock));
    }

    public static BlockHitResult placementHit(BlockPos blockPos, Item item2, double d, boolean bl) {
        return PlacementControl.placementHit(blockPos, item2, d, bl, true);
    }

    public static BlockHitResult placementHit(BlockPos blockPos, Item item2, double d, boolean bl, boolean bl2) {
        return PlacementControl.placementHit(null, blockPos, item2, d, bl, bl2);
    }

    public static BlockHitResult placementHit(final Module module, BlockPos blockPos, final Item item2, double d, boolean bl, final boolean bl2) {
        if (!(item2 instanceof BlockItem) || !PlacementControl.B(module)) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return PlacementControl.findPlacementHit(blockPos, minecraftClient.player.getEyePos(), minecraftClient.player.getRotationVector(), Math.min(d, minecraftClient.player.getBlockInteractionRange()), bl, new PlacementScene(){

            @Override
            public boolean replaceable(BlockPos blockPos) {
                return PlacementControl.replaceable(blockPos);
            }

            @Override
            public boolean usableSupport(BlockPos blockPos) {
                return PlacementControl.usableSupport(blockPos) && PlacementControl.C(module, blockPos);
            }

            @Override
            public BlockHitResult ray(BlockPos blockPos, Vec3d vec3d, double d) {
                return PlacementControl.P(module, blockPos, vec3d, d, true);
            }

            @Override
            public boolean contextMatches(BlockHitResult blockHitResult, BlockPos blockPos) {
                return PlacementControl.u(blockHitResult, blockPos, item2, bl2);
            }
        });
    }

    private static boolean u(BlockHitResult blockHitResult, BlockPos blockPos, Item item2, boolean bl) {
        return PlacementControl.Y(blockHitResult, item2, bl, blockPos) != null;
    }

    public static NativePlacement nativePlacement(BlockHitResult blockHitResult, Item item2, boolean bl) {
        return PlacementControl.Y(blockHitResult, item2, bl, null);
    }

    private static NativePlacement Y(BlockHitResult blockHitResult, Item item2, boolean bl, BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n = PlacementControl.slot(item2, bl);
        if (n == -1 || !(item2 instanceof BlockItem)) {
            return null;
        }
        BlockItem blockItem = (BlockItem)item2;
        ItemStack itemStack = n == -2 ? minecraftClient.player.getOffHandStack() : minecraftClient.player.getInventory().getStack(n);
        Hand hand = n == -2 ? Hand.field_5810 : Hand.field_5808;
        ItemPlacementContext itemPlacementContext = new ItemPlacementContext((PlayerEntity)minecraftClient.player, hand, itemStack, blockHitResult);
        if (!itemPlacementContext.canPlace()) {
            return null;
        }
        BlockPos blockPos2 = itemPlacementContext.getBlockPos();
        if (blockPos != null && !blockPos2.equals((Object)blockPos)) {
            return null;
        }
        BlockState blockState = blockItem.getBlock().getPlacementState(itemPlacementContext);
        return blockState != null && blockState.canPlaceAt((WorldView)minecraftClient.world, blockPos2) && minecraftClient.world.canPlace(blockState, blockPos2, ShapeContext.ofPlacement((PlayerEntity)minecraftClient.player)) ? new NativePlacement(blockPos2, blockState) : null;
    }

    public static BlockHitResult supportHit(BlockPos blockPos, Vec3d vec3d, double d) {
        return PlacementControl.supportHit(null, blockPos, vec3d, d);
    }

    public static BlockHitResult supportHit(Module module, BlockPos blockPos, Vec3d vec3d, double d) {
        return PlacementControl.P(module, blockPos, vec3d, d, true);
    }

    public static BlockHitResult supportHitFrom(Vec3d vec3d, BlockPos blockPos, Vec3d vec3d2, double d) {
        return PlacementControl.supportHitFrom(null, vec3d, blockPos, vec3d2, d);
    }

    public static BlockHitResult supportHitFrom(Module module, Vec3d vec3d, BlockPos blockPos, Vec3d vec3d2, double d) {
        return PlacementControl.U(module, vec3d, blockPos, vec3d2, d, true);
    }

    public static boolean sentLookReaches(BlockPos blockPos, double d) {
        return PlacementControl.sentLookReaches(null, blockPos, d);
    }

    public static boolean sentLookReaches(Module module, BlockPos blockPos, double d) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return false;
        }
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)clientPlayerEntity;
        float f = combatLocalPlayerAccessor.blacklistYRotLast();
        float f2 = combatLocalPlayerAccessor.blacklistXRotLast();
        return Float.isFinite(f) && Float.isFinite(f2) && PlacementControl.P(module, blockPos, Vec3d.fromPolar((float)f2, (float)f), d, true) != null;
    }

    public static boolean requestPlace(Module module, BlockPos blockPos, Item item2, double d, boolean bl, boolean bl2, BooleanSupplier booleanSupplier, Consumer<Boolean> consumer) {
        return PlacementControl.requestPlace(module, blockPos, item2, d, bl, bl2, booleanSupplier, () -> true, consumer);
    }

    public static boolean requestPlace(Module module, BlockPos blockPos, Item item2, double d, boolean bl, boolean bl2, BooleanSupplier booleanSupplier, BooleanSupplier booleanSupplier2, Consumer<Boolean> consumer) {
        if (PlacementControl.slot(item2, bl2) == -1) {
            PlacementControl.O(module, "Required item missing from held hands or hotbar");
            return false;
        }
        BlockHitResult blockHitResult = PlacementControl.placementHit(module, blockPos, item2, d, bl, bl2);
        if (blockHitResult == null) {
            PlacementControl.O(module, "No valid supported face, collision-free position or aim within native reach");
            return false;
        }
        return PlacementControl.K(module, blockPos, blockHitResult, item2, d, true, bl, bl2, booleanSupplier, booleanSupplier2, consumer);
    }

    public static boolean requestPlaceAt(Module module, BlockPos blockPos, BlockHitResult blockHitResult, Item item2, double d, boolean bl, BooleanSupplier booleanSupplier, BooleanSupplier booleanSupplier2, Consumer<Boolean> consumer) {
        if (PlacementControl.slot(item2, bl) == -1) {
            PlacementControl.O(module, "Required item missing from held hands or hotbar");
            return false;
        }
        if (!(blockHitResult != null && item2 instanceof BlockItem && PlacementControl.B(module) && PlacementControl.placeableInto(blockPos, item2) && PlacementControl.u(blockHitResult, blockPos, item2, bl))) {
            PlacementControl.O(module, "The chosen support face no longer accepts this block");
            return false;
        }
        return PlacementControl.K(module, blockPos, blockHitResult, item2, d, true, true, bl, booleanSupplier, booleanSupplier2, consumer);
    }

    public static boolean requestUse(Module module, BlockPos blockPos, Item item2, double d, boolean bl, boolean bl2, BooleanSupplier booleanSupplier, BooleanSupplier booleanSupplier2, Consumer<Boolean> consumer) {
        if (!PlacementControl.B(module) || PlacementControl.slot(item2, bl2) == -1) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Vec3d vec3d = bl ? Vec3d.ofCenter((Vec3i)blockPos).subtract(minecraftClient.player.getEyePos()) : minecraftClient.player.getRotationVector();
        BlockHitResult blockHitResult = PlacementControl.P(module, blockPos, vec3d, d, false);
        if (blockHitResult == null && bl) {
            blockHitResult = PlacementControl.Z(module, blockPos, minecraftClient.player.getEyePos(), d);
        }
        if (blockHitResult == null) {
            return false;
        }
        return PlacementControl.K(module, blockPos, blockHitResult, item2, d, false, bl, bl2, booleanSupplier, booleanSupplier2, consumer);
    }

    public static boolean requestUse(Module module, BlockPos blockPos, Item item2, double d, boolean bl, boolean bl2, BooleanSupplier booleanSupplier, Consumer<Boolean> consumer) {
        return PlacementControl.requestUse(module, blockPos, item2, d, bl, bl2, booleanSupplier, () -> true, consumer);
    }

    private static BlockHitResult Z(Module module, BlockPos blockPos, Vec3d vec3d, double d) {
        Vec3d vec3d2 = Vec3d.ofCenter((Vec3i)blockPos);
        for (Direction direction : i) {
            Vec3d vec3d3 = new Vec3d((double)direction.getOffsetX(), (double)direction.getOffsetY(), (double)direction.getOffsetZ());
            if (vec3d.subtract(vec3d2.add(vec3d3.multiply(0.5))).dotProduct(vec3d3) <= 0.0) continue;
            for (Vec3d vec3d4 : PlacementControl.faceSamples(blockPos, direction)) {
                BlockHitResult blockHitResult = PlacementControl.P(module, blockPos, vec3d4.subtract(vec3d), d, false);
                if (blockHitResult == null || blockHitResult.getSide() != direction) continue;
                return blockHitResult;
            }
        }
        return null;
    }

    private static boolean K(Module module, BlockPos blockPos, BlockHitResult blockHitResult, Item item2, double d, boolean bl, boolean bl2, boolean bl3, BooleanSupplier booleanSupplier, BooleanSupplier booleanSupplier2, Consumer<Boolean> consumer) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Plan plan = new Plan(module, blockPos.toImmutable(), blockHitResult, item2, d, bl, bl2, booleanSupplier, booleanSupplier2, consumer, minecraftClient.world, minecraftClient.player, minecraftClient.player.age);
        a.put(module, plan);
        InteractionController.requestUse(module, () -> PlacementControl.Y(plan, bl3), () -> PlacementControl.c(plan) && plan.actionReady.getAsBoolean() && PlacementControl.slot(item2, bl3) != -1 && PlacementControl.A(plan, bl3) != null);
        return true;
    }

    private static boolean c(Plan plan) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return a.get(plan.source) == plan && PlacementControl.intentCurrent(plan.world, minecraftClient.world, plan.player, minecraftClient.player, plan.tick, minecraftClient.player == null ? 0 : minecraftClient.player.age) && plan.source.isRuntimeActive() && InteractionController.allowed(plan.source) && (minecraftClient.isWindowFocused() || plan.source.allowsScreenInteractions()) && plan.valid.getAsBoolean();
    }

    private static BlockHitResult A(Plan plan, boolean bl) {
        AimSource aimSource;
        Object object;
        if (!PlacementControl.c(plan)) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        BlockHitResult blockHitResult = PlacementControl.P(plan.source, plan.hit.getBlockPos(), minecraftClient.player.getRotationVector(), plan.range, plan.place);
        if (blockHitResult == null || blockHitResult.getSide() != plan.hit.getSide()) {
            PlacementControl.p(plan.source, "Current look does not reach the planned support face " + plan.hit.getSide().asString() + " of " + plan.hit.getBlockPos().toShortString() + (String)(blockHitResult == null ? " (looking at no block of it)" : " (looking at its " + blockHitResult.getSide().asString() + " face)") + "; check competing rotations or Crosshair aim");
            return null;
        }
        if (!(!plan.place || PlacementControl.usableSupport(blockHitResult.getBlockPos()) && PlacementControl.C(plan.source, blockHitResult.getBlockPos()))) {
            PlacementControl.p(plan.source, "The support " + blockHitResult.getBlockPos().toShortString() + " is gone or not trusted yet; waiting instead of an air place");
            return null;
        }
        if (plan.place && (object = plan.source) instanceof AimSource && (aimSource = (AimSource)object).waitsForSentLook()) {
            object = (CombatLocalPlayerAccessor)minecraftClient.player;
            BlockHitResult blockHitResult2 = PlacementControl.P(plan.source, plan.hit.getBlockPos(), Vec3d.fromPolar((float)object.blacklistXRotLast(), (float)object.blacklistYRotLast()), plan.range, true);
            if (blockHitResult2 == null || blockHitResult2.getSide() != plan.hit.getSide()) {
                PlacementControl.p(plan.source, "The look the server has does not reach the support face " + plan.hit.getSide().asString() + " of " + plan.hit.getBlockPos().toShortString() + " yet; waiting a tick");
                return null;
            }
        }
        if (plan.place && !minecraftClient.player.isSneaking() && ((aimSource = minecraftClient.world.getBlockState(blockHitResult.getBlockPos())).hasBlockEntity() || aimSource.getBlock() instanceof RespawnAnchorBlock || aimSource.getBlock() instanceof CraftingTableBlock)) {
            return null;
        }
        if (!(!plan.place || PlacementControl.placeableInto(plan.target, plan.item) && PlacementControl.u(blockHitResult, plan.target, plan.item, bl))) {
            PlacementControl.p(plan.source, "Native placement context rejects the current block position, support or entity collision");
            return null;
        }
        return blockHitResult;
    }

    public static void prepareMovement() {
        a.values().removeIf(plan -> {
            if (PlacementControl.c(plan)) {
                return false;
            }
            PlacementControl.p(plan.source, "Intent expired or its target, player, world, focus or pause condition changed");
            return true;
        });
        Optional<Plan> optional = a.values().stream().filter(plan -> plan.visible && PlacementControl.c(plan) && InteractionController.canAim(plan.source)).max(Comparator.comparingInt(plan -> InteractionController.priority(plan.source.getName())));
        if (optional.isEmpty() || !(optional.get().source instanceof AutoTrap)) {
            CameraState.release(CameraState.Owner.AUTOTRAP);
        }
        if (optional.isEmpty() || !(optional.get().source instanceof AutoWeb)) {
            CameraState.release(CameraState.Owner.AUTOWEB);
        }
        if (optional.isEmpty() || !(optional.get().source instanceof AutoAnchor)) {
            CameraState.release(CameraState.Owner.AUTOANCHOR);
        }
        if (optional.isEmpty() || !(optional.get().source instanceof AntiTrap)) {
            CameraState.release(CameraState.Owner.ANTITRAP);
        }
        if (optional.isPresent() && !CombatServices.scaffold(optional.get().source)) {
            CameraState.release(CameraState.Owner.SCAFFOLD);
        }
        if (optional.isEmpty()) {
            return;
        }
        Plan plan2 = optional.get();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        float[] fArray = RotationController.toward(minecraftClient.player.getEyePos(), plan2.hit.getPos());
        Module module = plan2.source;
        if (module instanceof AimSource) {
            AimSource aimSource = (AimSource)((Object)module);
            aimSource.aimPlacement(fArray[0], fArray[1]);
        } else {
            RotationController.request(RotationController.Owner.PLACEMENT, fArray[0], fArray[1], 1.0);
        }
        RotationController.commit();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void Y(Plan plan, boolean bl) {
        if (!plan.actionReady.getAsBoolean()) {
            return;
        }
        BlockHitResult blockHitResult = PlacementControl.A(plan, bl);
        int n = PlacementControl.slot(plan.item, bl);
        if (blockHitResult == null || n == -1) {
            PlacementControl.p(plan.source, "Execution lost its valid support ray or inventory item");
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n2 = minecraftClient.player.getInventory().getSelectedSlot();
        try {
            Hand hand;
            boolean bl2;
            if (n >= 0) {
                minecraftClient.player.getInventory().setSelectedSlot(n);
            }
            if (bl2 = minecraftClient.interactionManager.interactBlock(minecraftClient.player, hand = n == -2 ? Hand.field_5810 : Hand.field_5808, blockHitResult).isAccepted()) {
                Swings.use((LivingEntity)minecraftClient.player, hand);
            }
            plan.completed.accept(bl2);
        }
        finally {
            minecraftClient.player.getInventory().setSelectedSlot(n2);
            a.remove(plan.source, plan);
        }
    }

    private PlacementControl() {
    }

    private record Plan(Module source, BlockPos target, BlockHitResult hit, Item item, double range, boolean place, boolean visible, BooleanSupplier valid, BooleanSupplier actionReady, Consumer<Boolean> completed, Object world, Object player, int tick) {
    }

    public static interface PlacementScene {
        public boolean replaceable(BlockPos var1);

        public boolean usableSupport(BlockPos var1);

        public BlockHitResult ray(BlockPos var1, Vec3d var2, double var3);

        public boolean contextMatches(BlockHitResult var1, BlockPos var2);
    }

    public static interface AimSource {
        public void aimPlacement(float var1, float var2);

        default public boolean trustsSupport(BlockPos blockPos) {
            return true;
        }

        default public boolean waitsForSentLook() {
            return false;
        }
    }

    public record NativePlacement(BlockPos target, BlockState state) {
    }

    public static abstract class PlacementModule
    extends Module
    implements AimSource {
        protected final NumberSetting range = this.number("Range", "Placement reach capped by native block reach", 4.1, 1.0, 6.0, 0.1);
        protected final NumberSetting targetRange = this.number("Target Range", "Search distance for survival opponents", 6.0, 1.0, 12.0, 0.5);
        protected final NumberSetting delay;
        protected final ModeSetting rotation;
        protected final BooleanSetting autoSwitch;
        protected final BooleanSetting pauseUsing;
        protected final BooleanSetting pauseMining;
        private long m;
        private String O = "Waiting for a target";

        protected PlacementModule(String string, String string2) {
            this(string, string2, 0);
        }

        protected PlacementModule(String string, String string2, int n) {
            super(string, string2, Category.COMBAT, -1);
            this.delay = this.number("Delay Per Action", "Ticks between native placement attempts", n, 0.0, 20.0, 1.0);
            this.rotation = this.addSetting(new ModeSetting("Rotation", "Visible turns the player; Crosshair waits for your aim", "Visible", "Visible", "Crosshair"));
            this.autoSwitch = this.flag("Auto Switch", "Use hotbar blocks and restore the selected slot", true);
            this.pauseUsing = this.flag("Pause Using Item", "Pause while eating or using an item", true);
            this.pauseMining = this.flag("Pause Mining", "Pause while the attack key is held", true);
        }

        protected void aim(float f, float f2) {
            RotationController.request(RotationController.Owner.PLACEMENT, f, f2, 1.0);
        }

        @Override
        public final void aimPlacement(float f, float f2) {
            this.aim(f, f2);
        }

        protected final void placementCompleted(boolean bl) {
            this.m = PlacementModule.mc.world.getTime() + (long)Math.max(1, ((Double)this.delay.getValue()).intValue());
            this.status(bl ? "Waiting for world update" : "Placement rejected; retrying");
        }

        protected final NumberSetting number(String string, String string2, double d, double d2, double d3, double d4) {
            return this.addSetting(new NumberSetting(string, string2, d, d2, d3, d4));
        }

        protected final BooleanSetting flag(String string, String string2, boolean bl) {
            return this.addSetting(new BooleanSetting(string, string2, bl));
        }

        @Override
        public Module.TickPhase getTickPhase() {
            return Module.TickPhase.INTENT;
        }

        @Override
        public Set<NetworkImpact> getNetworkImpacts() {
            return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
        }

        protected final void status(String string) {
            if (!(string.equals(this.O) || string.startsWith("Preparing") || string.equals("Waiting for world update"))) {
                PlacementControl.p(this, string);
            }
            this.O = string;
        }

        @Override
        public String getStatus() {
            return this.O;
        }

        protected final boolean ready() {
            return this.previewReady() && PlacementModule.mc.world.getTime() >= this.m;
        }

        protected final boolean previewReady() {
            return !(!InteractionController.allowed() || !mc.isWindowFocused() || (Boolean)this.pauseUsing.getValue() != false && PlacementModule.mc.player.isUsingItem() || (Boolean)this.pauseMining.getValue() != false && PlacementModule.mc.options.attackKey.isPressed());
        }

        protected final boolean previewPlacement(BlockPos blockPos, Item item2) {
            return PlacementControl.slot(item2, (Boolean)this.autoSwitch.getValue()) != -1 && PlacementControl.placementHit(blockPos, item2, (Double)this.range.getValue(), this.rotation.is("Visible"), (Boolean)this.autoSwitch.getValue()) != null;
        }

        protected final boolean targetValid(PlayerEntity playerEntity) {
            if (playerEntity == null || playerEntity == PlacementModule.mc.player || playerEntity.getEntityWorld() != PlacementModule.mc.world || !playerEntity.isAlive() || playerEntity.isSpectator() || playerEntity.isCreative() || playerEntity.isRemoved() || PlacementModule.mc.player.squaredDistanceTo((Entity)playerEntity) > (Double)this.targetRange.getValue() * (Double)this.targetRange.getValue()) {
                return false;
            }
            MiddleClickFriend middleClickFriend = ControlServices.module(MiddleClickFriend.class);
            return middleClickFriend == null || !middleClickFriend.isFriend(playerEntity.getName().getString());
        }

        protected final PlayerEntity target() {
            return PlacementModule.mc.world.getPlayers().stream().filter(this::targetValid).min(Comparator.comparingDouble(arg_0 -> ((ClientPlayerEntity)PlacementModule.mc.player).squaredDistanceTo(arg_0))).orElse(null);
        }

        protected final boolean place(BlockPos blockPos, Item item2, PlayerEntity playerEntity) {
            return PlacementControl.requestPlace(this, blockPos, item2, (Double)this.range.getValue(), this.rotation.is("Visible"), (Boolean)this.autoSwitch.getValue(), () -> this.ready() && this.targetValid(playerEntity), this::placementCompleted);
        }

        @Override
        public void onEnable() {
            this.m = 0L;
            d.remove(this);
            j.remove(this);
            BlacklistLog.info(this.getName(), "Native placement enabled; rotation={}, range={}, autoSwitch={}", this.rotation.getValue(), this.range.getValue(), this.autoSwitch.getValue());
        }

        @Override
        public void onDisable() {
            PlacementControl.cancel(this);
            this.m = 0L;
            this.O = "Waiting for a target";
            BlacklistLog.debug(this.getName(), "Placement intents cleared", new Object[0]);
        }
    }
}

