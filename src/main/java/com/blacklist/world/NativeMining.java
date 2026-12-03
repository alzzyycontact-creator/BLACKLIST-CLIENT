/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.BlockView
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Direction$Axis
 *  net.minecraft.util.math.Direction$AxisDirection
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.shape.VoxelShape
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.world;

import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.Swings;
import com.blacklist.world.WorldAutomation;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import java.io.Serializable;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.ToIntFunction;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.BlockView;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class NativeMining {
    private static WorldAutomation Z;
    private static BlockPos E;
    private static Object d;
    private static Object m;
    private static int a;
    private static int o;
    private static int W;
    private static ItemStack F;
    private static boolean Q;
    private static BlockPos l;
    private static BlockPos T;
    private static final ArrayDeque<Step> n;
    private static int A;
    private static final BlockPos S;
    private static int h;
    private static int J;
    private static int M;
    static final int FRESH_AIM_TICKS = 10;
    static final int FRESH_AIM_MAX = 200;
    static final double REPORT_SLACK = 0.03;
    static final double OPEN_GRID = 0.3;
    public static final int OPEN_POINTS = 3;
    static final int OPEN_AIMS_KEPT = 64;
    private static final Map<BlockPos, Integer> r;

    private static void A(BlockPos blockPos, String string) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return;
        }
        if (n.size() >= 80) {
            n.removeFirst();
        }
        n.addLast(new Step(minecraftClient.player.age, blockPos, string));
    }

    private static String b() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        LungeGameModeAccessor lungeGameModeAccessor = (LungeGameModeAccessor)minecraftClient.interactionManager;
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)minecraftClient.player;
        return String.format(Locale.ROOT, "%s %s p%.2f d%d slot%d/sent%d %s%s look %.1f/%.1f sent %.1f/%.1f", lungeGameModeAccessor.blacklistIsDestroying() ? "digging" : "idle", lungeGameModeAccessor.blacklistDestroyBlockPos() == null ? "-" : lungeGameModeAccessor.blacklistDestroyBlockPos().toShortString(), Float.valueOf(lungeGameModeAccessor.blacklistDestroyProgress()), lungeGameModeAccessor.blacklistDestroyDelay(), minecraftClient.player.getInventory().getSelectedSlot(), lungeGameModeAccessor.blacklistCarriedIndex(), minecraftClient.player.isOnGround() ? "ground" : "air", minecraftClient.player.isSneaking() ? " sneak" : "", Float.valueOf(minecraftClient.player.getYaw()), Float.valueOf(minecraftClient.player.getPitch()), Float.valueOf(combatLocalPlayerAccessor.blacklistYRotLast()), Float.valueOf(combatLocalPlayerAccessor.blacklistXRotLast()));
    }

    public static void noteVanillaStop() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.interactionManager == null || minecraftClient.player == null) {
            return;
        }
        LungeGameModeAccessor lungeGameModeAccessor = (LungeGameModeAccessor)minecraftClient.interactionManager;
        if (lungeGameModeAccessor.blacklistIsDestroying() && lungeGameModeAccessor.blacklistDestroyBlockPos() != null) {
            NativeMining.A(lungeGameModeAccessor.blacklistDestroyBlockPos(), "vanilla abort (attack released) " + NativeMining.b());
        }
    }

    public static void dumpTrace(String string, BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || A >= 12) {
            return;
        }
        ++A;
        int n = minecraftClient.player.age;
        StringBuilder stringBuilder = new StringBuilder();
        for (Step step : NativeMining.n) {
            if (n - step.tick() > 120) continue;
            stringBuilder.append(System.lineSeparator()).append("  ").append(step.tick() - n).append(' ').append(step.pos().equals((Object)blockPos) ? "*" : " ").append(step.pos().toShortString()).append(' ').append(step.text());
        }
        BlacklistLog.info(string, "Dig trace before {} came back ({} of 12):{}", blockPos.toShortString(), A, stringBuilder);
    }

    public static boolean breakable(BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.world == null || minecraftClient.player == null || !minecraftClient.world.isChunkLoaded(blockPos) || minecraftClient.world.isOutOfHeightLimit(blockPos) || !minecraftClient.world.getWorldBorder().contains(blockPos)) {
            return false;
        }
        BlockState blockState = minecraftClient.world.getBlockState(blockPos);
        return !blockState.isAir() && blockState.getFluidState().isEmpty() && blockState.getHardness((BlockView)minecraftClient.world, blockPos) >= 0.0f;
    }

    public static BlockHitResult visibleHit(BlockPos blockPos, double d) {
        return NativeMining.visibleHit(null, blockPos, d);
    }

    public static BlockHitResult visibleHit(WorldAutomation worldAutomation, BlockPos blockPos, double d) {
        return NativeMining.visibleHit(worldAutomation, blockPos, d, 0);
    }

    static BlockHitResult visibleHit(WorldAutomation worldAutomation, BlockPos blockPos, double d, int n) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!InteractionController.allowed(worldAutomation)) {
            return null;
        }
        if (n == 0 && worldAutomation != null && worldAutomation.aimsAtOpenFaces(blockPos)) {
            return NativeMining.openHit(worldAutomation, blockPos, d);
        }
        if (n > 0) {
            ArrayList<BlockHitResult> arrayList = new ArrayList<BlockHitResult>();
            for (Vec3d vec3d : NativeMining.Q(blockPos)) {
                BlockHitResult blockHitResult = NativeMining.q(blockPos, vec3d, d);
                if (blockHitResult == null || worldAutomation != null && !worldAutomation.aimFaceAllowed(blockPos, blockHitResult.getSide()) || !arrayList.stream().noneMatch(blockHitResult2 -> blockHitResult2.getPos().squaredDistanceTo(blockHitResult.getPos()) < 0.01)) continue;
                arrayList.add(blockHitResult);
            }
            return arrayList.isEmpty() ? null : (BlockHitResult)arrayList.get(n % arrayList.size());
        }
        Vec3d vec3d2 = minecraftClient.player.getEyePos();
        double d2 = Math.min(d, minecraftClient.player.getBlockInteractionRange());
        VoxelShape voxelShape = minecraftClient.world.getBlockState(blockPos).getOutlineShape((BlockView)minecraftClient.world, blockPos);
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>();
        if (!voxelShape.isEmpty()) {
            arrayList.add(voxelShape.getBoundingBox().getCenter().add((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()));
        }
        for (Direction direction : Direction.values()) {
            arrayList.addAll(PlacementControl.faceSamples(blockPos, direction));
        }
        for (Vec3d vec3d3 : arrayList) {
            Direction direction;
            Vec3d vec3d4 = vec3d3.subtract(vec3d2);
            if (vec3d4.lengthSquared() > d2 * d2 || (direction = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d2.add(vec3d4.normalize().multiply(d2)), RaycastContext$ShapeType.field_17559, RaycastContext$FluidHandling.field_1348, (Entity)minecraftClient.player))).getType() != HitResult$Type.field_1332 || !direction.getBlockPos().equals((Object)blockPos)) continue;
            return direction;
        }
        return null;
    }

    public static BlockHitResult openHit(BlockPos blockPos, double d) {
        return NativeMining.openHit(null, blockPos, d);
    }

    public static BlockHitResult openHit(WorldAutomation worldAutomation, BlockPos blockPos, double d) {
        Serializable serializable;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d2 = Math.min(d, minecraftClient.player.getBlockInteractionRange());
        if (minecraftClient.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)blockPos)) > d2 * d2) {
            return null;
        }
        List<OpenPoint> list = NativeMining.A(minecraftClient.player.getEyePos(), blockPos, d2);
        if (worldAutomation != null) {
            serializable = new EnumMap(Direction.class);
            list.removeIf(openPoint -> serializable.computeIfAbsent(openPoint.hit().getSide(), direction -> worldAutomation.aimFaceAllowed(blockPos, (Direction)direction)) == false);
            if (worldAutomation.aimsAtFaceCentre(blockPos)) {
                for (OpenPoint object2 : list) {
                    if (object2.index() % 9 != 0) continue;
                    return object2.hit();
                }
            }
        }
        if (list.isEmpty()) {
            return null;
        }
        serializable = r.get(blockPos);
        if (serializable != null) {
            for (OpenPoint openPoint2 : list) {
                if (openPoint2.index() != ((Integer)serializable).intValue()) continue;
                return openPoint2.hit();
            }
        }
        Vec3d vec3d = minecraftClient.player.getEyePos();
        Vec3d vec3d2 = minecraftClient.player.getRotationVec(1.0f);
        OpenPoint openPoint3 = null;
        double d3 = -2.0;
        for (OpenPoint openPoint4 : list) {
            double d4 = openPoint4.hit().getPos().subtract(vec3d).normalize().dotProduct(vec3d2);
            if (!(d4 > d3)) continue;
            d3 = d4;
            openPoint3 = openPoint4;
        }
        if (r.size() >= 64) {
            r.clear();
        }
        r.put(blockPos.toImmutable(), openPoint3.index());
        return openPoint3.hit();
    }

    public static boolean openFrom(Vec3d vec3d, BlockPos blockPos, double d) {
        return !NativeMining.A(vec3d, blockPos, d).isEmpty();
    }

    private static List<OpenPoint> A(Vec3d vec3d, BlockPos blockPos, double d) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ArrayList<OpenPoint> arrayList = new ArrayList<OpenPoint>();
        Vec3d vec3d2 = Vec3d.ofCenter((Vec3i)blockPos);
        for (Direction direction : Direction.values()) {
            Vec3d vec3d3 = Vec3d.of((Vec3i)direction.getVector());
            Vec3d vec3d4 = vec3d2.add(vec3d3.multiply(0.499));
            if (vec3d.subtract(vec3d4).dotProduct(vec3d3) <= 0.0) continue;
            ArrayList<OpenPoint> arrayList2 = new ArrayList<OpenPoint>(9);
            int n = 0;
            for (double d2 : new double[]{0.0, -0.3, 0.3}) {
                for (double d3 : new double[]{0.0, -0.3, 0.3}) {
                    BlockHitResult blockHitResult;
                    int n2 = direction.ordinal() * 9 + n++;
                    Vec3d vec3d5 = switch (direction.getAxis()) {
                        default -> throw new MatchException(null, null);
                        case Direction$Axis.field_11048 -> vec3d4.add(0.0, d2, d3);
                        case Direction$Axis.field_11052 -> vec3d4.add(d2, 0.0, d3);
                        case Direction$Axis.field_11051 -> vec3d4.add(d2, d3, 0.0);
                    };
                    Vec3d vec3d6 = vec3d5.subtract(vec3d);
                    if (vec3d6.lengthSquared() > d * d || vec3d6.lengthSquared() < 1.0E-8 || (blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d, vec3d.add(vec3d6.normalize().multiply(d)), RaycastContext$ShapeType.field_17559, RaycastContext$FluidHandling.field_1348, (Entity)minecraftClient.player))).getType() != HitResult$Type.field_1332 || !blockHitResult.getBlockPos().equals((Object)blockPos) || blockHitResult.getSide() != direction) continue;
                    arrayList2.add(new OpenPoint(blockHitResult, n2));
                }
            }
            if (arrayList2.size() < 3) continue;
            arrayList.addAll(arrayList2);
        }
        return arrayList;
    }

    private static List<Vec3d> Q(BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        VoxelShape voxelShape = minecraftClient.world.getBlockState(blockPos).getOutlineShape((BlockView)minecraftClient.world, blockPos);
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>();
        if (!voxelShape.isEmpty()) {
            arrayList.add(voxelShape.getBoundingBox().getCenter().add((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()));
        }
        for (Direction direction : Direction.values()) {
            arrayList.addAll(PlacementControl.faceSamples(blockPos, direction));
        }
        return arrayList;
    }

    private static BlockHitResult q(BlockPos blockPos, Vec3d vec3d, double d) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Vec3d vec3d2 = minecraftClient.player.getEyePos();
        Vec3d vec3d3 = vec3d.subtract(vec3d2);
        double d2 = Math.min(d, minecraftClient.player.getBlockInteractionRange());
        if (vec3d3.lengthSquared() > d2 * d2 || vec3d3.lengthSquared() < 1.0E-8) {
            return null;
        }
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d2.add(vec3d3.normalize().multiply(d2)), RaycastContext$ShapeType.field_17559, RaycastContext$FluidHandling.field_1348, (Entity)minecraftClient.player));
        return blockHitResult.getType() == HitResult$Type.field_1332 && blockHitResult.getBlockPos().equals((Object)blockPos) ? blockHitResult : null;
    }

    public static boolean serverLookHits(BlockPos blockPos, Direction direction, double d) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity == null || minecraftClient.world == null) {
            return false;
        }
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)clientPlayerEntity;
        float f = combatLocalPlayerAccessor.blacklistYRotLast();
        float f2 = combatLocalPlayerAccessor.blacklistXRotLast();
        if (!Float.isFinite(f) || !Float.isFinite(f2)) {
            return false;
        }
        Vec3d vec3d = Vec3d.fromPolar((float)f2, (float)f);
        double d2 = Math.min(d, clientPlayerEntity.getBlockInteractionRange());
        Box box = new Box(blockPos);
        Vec3d vec3d2 = new Vec3d(combatLocalPlayerAccessor.blacklistXLast(), combatLocalPlayerAccessor.blacklistYLast() + (double)clientPlayerEntity.getStandingEyeHeight(), combatLocalPlayerAccessor.blacklistZLast());
        if (!NativeMining.reaches(box, vec3d2, vec3d, d2) || !NativeMining.reaches(box, clientPlayerEntity.getEyePos(), vec3d, d2)) {
            return false;
        }
        VoxelShape voxelShape = minecraftClient.world.getBlockState(blockPos).getOutlineShape((BlockView)minecraftClient.world, blockPos);
        return direction == null || NativeMining.facesEye(voxelShape.isEmpty() ? box : voxelShape.getBoundingBox().offset(blockPos), direction, vec3d2);
    }

    public static boolean reaches(Box box, Vec3d vec3d, Vec3d vec3d2, double d) {
        return box.expand(0.03).contains(vec3d) || box.raycast(vec3d, vec3d.add(vec3d2.multiply(d))).isPresent();
    }

    public static boolean facesEye(Box box, Direction direction, Vec3d vec3d) {
        if (box.expand(0.03).contains(vec3d)) {
            return true;
        }
        Direction$Axis axis = direction.getAxis();
        double d = axis.choose(vec3d.x, vec3d.y, vec3d.z);
        return direction.getDirection() == Direction$AxisDirection.field_11056 ? d + 0.03 >= box.getMax(axis) : d - 0.03 <= box.getMin(axis);
    }

    public static boolean rayHits(BlockPos blockPos, Vec3d vec3d, double d) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Vec3d vec3d2 = minecraftClient.player.getEyePos();
        Vec3d vec3d3 = vec3d.subtract(vec3d2);
        double d2 = Math.min(d, minecraftClient.player.getBlockInteractionRange());
        if (vec3d3.lengthSquared() > d2 * d2 || vec3d3.lengthSquared() < 1.0E-8) {
            return false;
        }
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d2, vec3d2.add(vec3d3.normalize().multiply(d2)), RaycastContext$ShapeType.field_17559, RaycastContext$FluidHandling.field_1348, (Entity)minecraftClient.player));
        return blockHitResult.getType() == HitResult$Type.field_1332 && blockHitResult.getBlockPos().equals((Object)blockPos);
    }

    public static BlockHitResult currentHit(BlockPos blockPos, double d) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Vec3d vec3d = minecraftClient.player.getEyePos();
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d, vec3d.add(minecraftClient.player.getRotationVector().multiply(Math.min(d, minecraftClient.player.getBlockInteractionRange()))), RaycastContext$ShapeType.field_17559, RaycastContext$FluidHandling.field_1348, (Entity)minecraftClient.player));
        return blockHitResult.getType() == HitResult$Type.field_1332 && blockHitResult.getBlockPos().equals((Object)blockPos) ? blockHitResult : null;
    }

    public static boolean request(WorldAutomation worldAutomation, BlockPos blockPos, double d, boolean bl, float f, boolean bl2, BooleanSupplier booleanSupplier) {
        return NativeMining.request(worldAutomation, blockPos, d, bl, f, bl2 ? NativeMining::bestTool : null, booleanSupplier);
    }

    public static boolean request(WorldAutomation worldAutomation, BlockPos blockPos, double d, boolean bl, float f, ToIntFunction<BlockState> toIntFunction, BooleanSupplier booleanSupplier) {
        BlockHitResult blockHitResult;
        boolean bl2;
        boolean bl3 = bl2 = toIntFunction != null;
        if (!worldAutomation.ready() || !NativeMining.breakable(blockPos)) {
            NativeMining.release(worldAutomation);
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        BlockPos blockPos2 = blockPos.toImmutable();
        ClientWorld clientWorld = minecraftClient.world;
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        int n = minecraftClient.player.age;
        BlockState blockState = minecraftClient.world.getBlockState(blockPos2);
        BooleanSupplier booleanSupplier2 = () -> worldAutomation.ready() && booleanSupplier.getAsBoolean() && PlacementControl.intentCurrent(clientWorld, minecraftClient.world, clientPlayerEntity, minecraftClient.player, n, minecraftClient.player == null ? -10 : minecraftClient.player.age) && NativeMining.breakable(blockPos2) && minecraftClient.world.getBlockState(blockPos2).equals((Object)blockState) && minecraftClient.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter((Vec3i)blockPos2)) <= d * d;
        if (!blockPos2.equals((Object)l)) {
            l = blockPos2;
            h = 0;
            J = 0;
        } else if (NativeMining.currentHit(blockPos2, d) != null && ++h > NativeMining.y(blockState, blockPos2)) {
            h = 0;
            BlacklistLog.debug(worldAutomation.getName(), "{} has not broken; aiming at another point of it ({})", blockPos2.toShortString(), ++J);
        }
        BlockHitResult blockHitResult2 = blockHitResult = bl ? NativeMining.visibleHit(worldAutomation, blockPos2, d, J) : null;
        if (bl && blockHitResult == null) {
            NativeMining.release(worldAutomation);
            return false;
        }
        if (bl && InteractionController.canAim(worldAutomation)) {
            worldAutomation.aimAt(blockHitResult.getPos(), f);
        }
        InteractionController.requestUse(worldAutomation, () -> {
            BlockHitResult blockHitResult;
            if (!booleanSupplier2.getAsBoolean()) {
                return;
            }
            BlockHitResult blockHitResult2 = blockHitResult = bl ? NativeMining.currentHit(blockPos2, d) : null;
            if (bl && blockHitResult == null) {
                return;
            }
            if (Z != null && Z != worldAutomation) {
                NativeMining.release(Z);
            }
            if (bl && !NativeMining.serverLookHits(blockPos2, blockHitResult.getSide(), d)) {
                NativeMining.A(blockPos2, "hold: sent look misses " + NativeMining.b());
                if (!blockPos2.equals((Object)T)) {
                    T = blockPos2;
                    M = 0;
                }
                if (++M == 20) {
                    BlacklistLog.info(worldAutomation.getName(), "Holding the break of {} for 20 ticks: the look the server has does not reach it", blockPos2.toShortString());
                }
                if (Z == worldAutomation) {
                    W = minecraftClient.player.age;
                }
                return;
            }
            T = null;
            if (Z != null && minecraftClient.player.getInventory().getSelectedSlot() != o) {
                NativeMining.release(worldAutomation);
                return;
            }
            if (Z == null) {
                Z = worldAutomation;
                NativeMining.d = minecraftClient.world;
                m = minecraftClient.player;
                a = minecraftClient.player.getInventory().getSelectedSlot();
            }
            if (!blockPos2.equals((Object)E)) {
                if (E != null) {
                    BlacklistLog.debug(worldAutomation.getName(), "Next block {}, {}, {}", blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
                }
                E = blockPos2;
                int n = bl2 ? toIntFunction.applyAsInt(blockState) : -1;
                o = n >= 0 && n < 9 ? n : minecraftClient.player.getInventory().getSelectedSlot();
                F = minecraftClient.player.getInventory().getStack(o);
            }
            if (bl2) {
                minecraftClient.player.getInventory().setSelectedSlot(o);
            }
            W = minecraftClient.player.age;
            Direction direction = blockHitResult == null ? Direction.field_11036 : blockHitResult.getSide();
            LungeGameModeAccessor lungeGameModeAccessor = (LungeGameModeAccessor)minecraftClient.interactionManager;
            if (!lungeGameModeAccessor.blacklistIsDestroying() && blockPos2.equals((Object)lungeGameModeAccessor.blacklistDestroyBlockPos()) && lungeGameModeAccessor.blacklistDestroyDelay() == 0) {
                lungeGameModeAccessor.blacklistDestroyBlockPos(S);
            }
            String string = NativeMining.b();
            boolean bl3 = minecraftClient.interactionManager.updateBlockBreakingProgress(blockPos2, direction);
            if (minecraftClient.world.getBlockState(blockPos2).isAir()) {
                worldAutomation.digFinished(blockPos2);
            }
            NativeMining.A(blockPos2, "dig " + direction.asString() + (bl3 ? " swing" : "") + (minecraftClient.world.getBlockState(blockPos2).isAir() ? " BROKEN" : "") + " | " + string + " -> " + NativeMining.b());
            if (bl3) {
                minecraftClient.world.spawnBlockBreakingParticle(blockPos2, direction);
                Swings.attack((LivingEntity)minecraftClient.player, Hand.field_5808);
            }
            worldAutomation.status("Mining " + blockPos2.getX() + ", " + blockPos2.getY() + ", " + blockPos2.getZ());
        }, () -> booleanSupplier2.getAsBoolean() && (!bl || NativeMining.currentHit(blockPos2, d) != null));
        return true;
    }

    private static int y(BlockState blockState, BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        float f = blockState.calcBlockBreakingDelta((PlayerEntity)minecraftClient.player, (BlockView)minecraftClient.world, blockPos);
        int n = f <= 0.0f ? 200 : (int)Math.ceil(1.0f / f);
        return Math.clamp(2L * (long)n, 10, 200);
    }

    public static int bestTool(BlockState blockState) {
        PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
        int n = playerInventory.getSelectedSlot();
        float f = playerInventory.getStack(n).getMiningSpeedMultiplier(blockState) + (float)(playerInventory.getStack(n).isSuitableFor(blockState) ? 1000 : 0);
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = playerInventory.getStack(i);
            float f2 = itemStack.getMiningSpeedMultiplier(blockState);
            if (itemStack.isSuitableFor(blockState)) {
                f2 += 1000.0f;
            }
            if (!(f2 > f)) continue;
            f = f2;
            n = i;
        }
        return n;
    }

    public static boolean retainProgress() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return !Q && Z != null && Z.ready() && minecraftClient.world == d && minecraftClient.player == m && minecraftClient.player.age - W <= 1 && NativeMining.breakable(E) && minecraftClient.player.getInventory().getSelectedSlot() == o;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void release(Module module) {
        if (Z != module) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        try {
            Q = true;
            if (minecraftClient.world == d && minecraftClient.player == m && minecraftClient.interactionManager != null) {
                WorldAutomation worldAutomation;
                boolean bl;
                if (!minecraftClient.options.attackKey.isPressed()) {
                    if (E != null) {
                        NativeMining.A(E, "release (abort) " + NativeMining.b());
                    }
                    minecraftClient.interactionManager.cancelBlockBreaking();
                }
                boolean bl2 = bl = module instanceof WorldAutomation && (worldAutomation = (WorldAutomation)module).holdsToolBetweenBlocks();
                if (!bl && !minecraftClient.options.attackKey.isPressed() && o != a && minecraftClient.player.getInventory().getSelectedSlot() == o && minecraftClient.player.getInventory().getStack(o) == F) {
                    minecraftClient.player.getInventory().setSelectedSlot(a);
                }
            }
        }
        finally {
            Q = false;
            Z = null;
            E = null;
            d = null;
            m = null;
            T = null;
            l = null;
            M = 0;
            J = 0;
            h = 0;
            a = -1;
            o = -1;
            F = ItemStack.EMPTY;
        }
    }

    private NativeMining() {
    }

    static {
        a = -1;
        o = -1;
        F = ItemStack.EMPTY;
        n = new ArrayDeque();
        S = new BlockPos(-1, -1, -1);
        r = new HashMap<BlockPos, Integer>();
    }

    private record Step(int tick, BlockPos pos, String text) {
    }

    private record OpenPoint(BlockHitResult hit, int index) {
    }
}

