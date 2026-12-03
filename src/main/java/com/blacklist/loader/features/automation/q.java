/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.bot.Schematic$Mirror
 *  com.blacklist.bot.Schematic$Placement
 *  com.blacklist.bot.SchematicStates
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.mixin.CombatLocalPlayerAccessor
 *  com.blacklist.mixin.bot.BotBlockItemInvoker
 *  com.blacklist.module.Module
 */
package com.blacklist.loader.features.automation;

import com.blacklist.bot.Schematic;
import com.blacklist.bot.SchematicStates;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.mixin.bot.BotBlockItemInvoker;
import com.blacklist.module.Module;
import java.util.List;
import net.minecraft.util.Hand;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.VerticallyAttachableBlockItem;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.CakeBlock;
import net.minecraft.block.ComparatorBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.DaylightDetectorBlock;
import net.minecraft.block.AbstractRedstoneGateBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.FluidBlock;
import net.minecraft.util.BlockMirror;
import net.minecraft.block.ObserverBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.util.BlockRotation;
import net.minecraft.block.TrapdoorBlock;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Properties;
import net.minecraft.block.enums.BedPart;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.state.property.IntProperty;
import net.minecraft.state.property.Property;
import net.minecraft.block.enums.SlabType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.network.ClientPlayerEntity;

public final class q {
    public static final List<Property<?>> P = List.of(Properties.FACING, Properties.HORIZONTAL_FACING, Properties.HOPPER_FACING, Properties.AXIS, Properties.HORIZONTAL_AXIS, Properties.BLOCK_HALF, Properties.SLAB_TYPE, Properties.BLOCK_FACE, Properties.VERTICAL_DIRECTION, Properties.ORIENTATION, Properties.DOOR_HINGE);
    public static final List<IntProperty> B = List.of(Properties.CANDLES, Properties.PICKLES, Properties.EGGS, Properties.LAYERS, Properties.FLOWER_AMOUNT, Properties.SEGMENT_AMOUNT);
    public static final float a = 3.0f;
    public static final float E = 9.0f;
    public static final float n = 10.0f;
    public static final Direction[] U = new Direction[]{Direction.field_11033, Direction.field_11043, Direction.field_11035, Direction.field_11039, Direction.field_11034, Direction.field_11036};
    public static final double Q = 0.03;

    private q() {
    }

    public static BlockState b(String string) {
        return SchematicStates.parse((String)string);
    }

    public static BlockState w(BlockState blockState, Schematic.Placement placement) {
        BlockState blockState2 = switch (placement.mirror()) {
            default -> throw new MatchException(null, null);
            case X -> blockState.mirror(BlockMirror.field_11301);
            case Z -> blockState.mirror(BlockMirror.field_11300);
            case NONE -> blockState;
        };
        return blockState2.rotate(q.t(placement.rotation()));
    }

    public static BlockRotation t(int n2) {
        return switch (Math.floorMod(n2, 360)) {
            case 90 -> BlockRotation.field_11463;
            case 180 -> BlockRotation.field_11464;
            case 270 -> BlockRotation.field_11465;
            default -> BlockRotation.field_11467;
        };
    }

    public static BlockItem d(BlockState blockState) {
        BlockItem blockItem;
        Item item2 = blockState.getBlock().asItem();
        return item2 instanceof BlockItem && ((blockItem = (BlockItem)item2).getBlock() == blockState.getBlock() || blockItem instanceof VerticallyAttachableBlockItem) ? blockItem : null;
    }

    public static boolean I(BlockState blockState) {
        return blockState.contains(Properties.DOUBLE_BLOCK_HALF) && blockState.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.field_12609 || blockState.contains(Properties.BED_PART) && blockState.get(Properties.BED_PART) == BedPart.field_12560;
    }

    public static BlockPos t(BlockState blockState, BlockPos blockPos) {
        if (blockState.contains(Properties.DOUBLE_BLOCK_HALF)) {
            return blockState.get(Properties.DOUBLE_BLOCK_HALF) == DoubleBlockHalf.field_12607 ? blockPos.up() : blockPos.method_10074();
        }
        if (blockState.contains(Properties.BED_PART) && blockState.contains(Properties.HORIZONTAL_FACING)) {
            Direction direction2 = blockState.get(Properties.HORIZONTAL_FACING);
            return blockState.get(Properties.BED_PART) == BedPart.field_12557 ? blockPos.method_10093(direction2) : blockPos.method_10093(direction2.getOpposite());
        }
        return null;
    }

    public static boolean e(BlockState blockState) {
        return blockState.getBlock() instanceof FallingBlock;
    }

    public static String y(BlockState blockState) {
        if (blockState.getBlock() instanceof FluidBlock) {
            return "fluids are not placed";
        }
        if (q.d(blockState) == null) {
            return "no item places it directly";
        }
        return null;
    }

    public static boolean v(BlockState blockState) {
        if (blockState.contains(Properties.SLAB_TYPE)) {
            return blockState.get(Properties.SLAB_TYPE) == SlabType.field_12682;
        }
        for (IntProperty intProperty : B) {
            if (!blockState.contains(intProperty)) continue;
            return blockState.get(intProperty) > 1;
        }
        return false;
    }

    public static int L(BlockState blockState, BlockState blockState2) {
        boolean bl;
        boolean bl2 = bl = blockState2 != null && blockState2.getBlock() == blockState.getBlock();
        if (blockState.contains(Properties.SLAB_TYPE) && blockState.get(Properties.SLAB_TYPE) == SlabType.field_12682) {
            return bl ? (blockState2.get(Properties.SLAB_TYPE) == SlabType.field_12682 ? 0 : 1) : 2;
        }
        for (IntProperty intProperty : B) {
            if (!blockState.contains(intProperty)) continue;
            return Math.max(0, blockState.get(intProperty) - (bl ? blockState2.get(intProperty) : 0));
        }
        return bl ? 0 : 1;
    }

    public static List<Property<?>> K(BlockState blockState) {
        Block block = blockState.getBlock();
        if (block instanceof RepeaterBlock) {
            return List.of(Properties.DELAY);
        }
        if (block instanceof ComparatorBlock) {
            return List.of(Properties.COMPARATOR_MODE);
        }
        if (block instanceof NoteBlock) {
            return List.of(Properties.NOTE);
        }
        if (block instanceof DaylightDetectorBlock) {
            return List.of(Properties.INVERTED);
        }
        if (block instanceof LeverBlock) {
            return List.of(Properties.POWERED);
        }
        if (!(!(block instanceof DoorBlock) && !(block instanceof TrapdoorBlock) && !(block instanceof FenceGateBlock) || block == Blocks.field_9973 || block == Blocks.field_10453 || blockState.contains(Properties.POWERED) && blockState.get(Properties.POWERED).booleanValue())) {
            return List.of(Properties.OPEN);
        }
        return List.of();
    }

    public static int o(BlockState blockState, BlockState blockState2) {
        if (blockState2 == null || blockState2.getBlock() != blockState.getBlock() || !q.h(blockState, blockState2) || q.M(blockState, blockState2)) {
            return -1;
        }
        for (IntProperty object : B) {
            if (!blockState.contains(object) || blockState.get(object).equals(blockState2.get(object))) continue;
            return -1;
        }
        if (blockState.contains(Properties.SLAB_TYPE) && blockState.get(Properties.SLAB_TYPE) != blockState2.get(Properties.SLAB_TYPE)) {
            return -1;
        }
        int n2 = 0;
        for (Property<?> property : q.K(blockState)) {
            n2 += q.a(property, blockState2, blockState);
        }
        return n2;
    }

    private static <T extends Comparable<T>> int a(Property<T> property, BlockState blockState, BlockState blockState2) {
        List<T> list = List.copyOf(property.getValues());
        int n2 = list.indexOf(blockState.get(property));
        int n3 = list.indexOf(blockState2.get(property));
        return n2 < 0 || n3 < 0 ? 0 : Math.floorMod(n3 - n2, list.size());
    }

    private static boolean h(BlockState blockState, BlockState blockState2) {
        for (Property<?> property : P) {
            if (!blockState.contains(property) || !blockState2.contains(property) || property == Properties.SLAB_TYPE && blockState.get(Properties.SLAB_TYPE) == SlabType.field_12682 || blockState.get(property).equals(blockState2.get(property))) continue;
            return false;
        }
        return true;
    }

    private static boolean M(BlockState blockState, BlockState blockState2) {
        if (blockState.contains(Properties.SLAB_TYPE) && blockState.get(Properties.SLAB_TYPE) == SlabType.field_12682) {
            return blockState2.get(Properties.SLAB_TYPE) != SlabType.field_12682;
        }
        for (IntProperty intProperty : B) {
            if (!blockState.contains(intProperty)) continue;
            return blockState2.get(intProperty) < blockState.get(intProperty);
        }
        return false;
    }

    public static boolean E(BlockState blockState, BlockState blockState2) {
        if (blockState2 == null || blockState2.getBlock() != blockState.getBlock()) {
            return false;
        }
        for (Property<?> property : P) {
            if (!blockState.contains(property) || !blockState2.contains(property) || blockState.get(property).equals(blockState2.get(property))) continue;
            return false;
        }
        for (IntProperty intProperty : B) {
            if (!blockState.contains(intProperty) || blockState.get(intProperty).equals(blockState2.get(intProperty))) continue;
            return false;
        }
        for (Property<?> property : q.K(blockState)) {
            if (blockState.get(property).equals(blockState2.get(property))) continue;
            return false;
        }
        return true;
    }

    public static r V(BlockState blockState, BlockState blockState2) {
        if (blockState2 == null) {
            return r.p;
        }
        if (blockState2.getBlock() == blockState.getBlock()) {
            if (q.E(blockState, blockState2)) {
                return r.c;
            }
            return q.h(blockState, blockState2) && q.M(blockState, blockState2) ? r.y : r.N;
        }
        return blockState2.isAir() || blockState2.isReplaceable() ? r.y : r.s;
    }

    public static boolean l(BlockState blockState, BlockState blockState2, BlockState blockState3) {
        boolean bl;
        if (blockState3 == null || blockState3.getBlock() != blockState.getBlock() || !q.h(blockState, blockState3)) {
            return false;
        }
        boolean bl2 = bl = blockState2 != null && blockState2.getBlock() == blockState.getBlock();
        if (blockState.contains(Properties.SLAB_TYPE) && blockState.get(Properties.SLAB_TYPE) == SlabType.field_12682) {
            return blockState3.get(Properties.SLAB_TYPE) == SlabType.field_12682 == bl;
        }
        for (IntProperty intProperty : B) {
            if (!blockState.contains(intProperty)) continue;
            return blockState3.get(intProperty) == (bl ? blockState2.get(intProperty) : 0) + 1 && blockState3.get(intProperty) <= blockState.get(intProperty);
        }
        return true;
    }

    public static boolean f(BlockState blockState) {
        for (Property<?> property : P) {
            if (!blockState.contains(property)) continue;
            return true;
        }
        return false;
    }

    public static BlockState O(PlayerEntity playerEntity, ItemStack itemStack, BlockHitResult blockHitResult, float f2, float f3) {
        Object object = itemStack.getItem();
        if (!(object instanceof BlockItem)) {
            return null;
        }
        BlockItem blockItem = (BlockItem)object;
        object = new w(playerEntity, itemStack, blockHitResult, f2, f3);
        if (!((ItemPlacementContext)object).canPlace()) {
            return null;
        }
        if (blockItem.getPlacementContext((ItemPlacementContext)object) != object) {
            return null;
        }
        BlockState blockState = blockItem instanceof VerticallyAttachableBlockItem ? ((BotBlockItemInvoker)blockItem).blacklist$placementState((ItemPlacementContext)object) : blockItem.getBlock().getPlacementState((ItemPlacementContext)object);
        return blockState != null && blockState.canPlaceAt(playerEntity.getEntityWorld(), ((ItemPlacementContext)object).getBlockPos()) ? blockState : null;
    }

    public static boolean r(PlayerEntity playerEntity, ItemStack itemStack, BlockHitResult blockHitResult, float f2, float f3, BlockState blockState, BlockState blockState2, BlockPos blockPos) {
        float[][] fArrayArray;
        float[][] fArrayArray2;
        float f4;
        if (!new w(playerEntity, itemStack, blockHitResult, f2, f3).getBlockPos().equals(blockPos)) {
            return false;
        }
        boolean bl = q.f(blockState);
        float f5 = f4 = q.n(blockState) ? 9.0f : 3.0f;
        if (bl) {
            float[][] fArrayArray3 = new float[5][];
            fArrayArray3[0] = new float[]{0.0f, 0.0f};
            fArrayArray3[1] = new float[]{f4, 0.0f};
            fArrayArray3[2] = new float[]{-f4, 0.0f};
            fArrayArray3[3] = new float[]{0.0f, q.G(blockState)};
            fArrayArray2 = fArrayArray3;
            fArrayArray3[4] = new float[]{0.0f, -q.G(blockState)};
        } else {
            float[][] fArrayArray4 = new float[1][];
            fArrayArray2 = fArrayArray4;
            fArrayArray4[0] = new float[]{0.0f, 0.0f};
        }
        for (float[] fArray : fArrayArray = fArrayArray2) {
            BlockState blockState3 = q.O(playerEntity, itemStack, blockHitResult, f2 + fArray[0], MathHelper.clamp(f3 + fArray[1], -90.0f, 90.0f));
            if (q.l(blockState, blockState2, blockState3)) continue;
            return false;
        }
        return true;
    }

    private static float G(BlockState blockState) {
        if (!blockState.contains(Properties.FACING) || !blockState.get(Properties.FACING).getAxis().isVertical()) {
            return 3.0f;
        }
        return q.n(blockState) || blockState.getBlock() instanceof ObserverBlock ? 10.0f : 3.0f;
    }

    public static boolean n(BlockState blockState) {
        return blockState.getBlock() instanceof DispenserBlock || blockState.getBlock() instanceof PistonBlock;
    }

    public static boolean Z(BlockState blockState) {
        if (!blockState.contains(Properties.FACING)) {
            return false;
        }
        Direction direction2 = blockState.get(Properties.FACING);
        return blockState.getBlock() instanceof ObserverBlock ? direction2 == Direction.field_11036 : q.n(blockState) && direction2 == Direction.field_11033;
    }

    public static String O(Module module, PlayerEntity playerEntity, ItemStack itemStack, BlockPos blockPos, BlockState blockState, Vec3d vec3d, double d2) {
        BlockState blockState2 = playerEntity.getEntityWorld().getBlockState(blockPos);
        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        for (Direction direction2 : U) {
            BlockPos blockPos2 = blockPos.method_10093(direction2);
            if (!q.i(playerEntity, blockPos2)) continue;
            bl = true;
            Direction direction3 = direction2.getOpposite();
            Vec3d vec3d2 = new Vec3d(direction3.getOffsetX(), direction3.getOffsetY(), direction3.getOffsetZ());
            for (Vec3d vec3d3 : PlacementControl.faceSamples((BlockPos)blockPos2, (Direction)direction3)) {
                if (vec3d.subtract(vec3d3).dotProduct(vec3d2) <= 0.02) continue;
                bl2 = true;
                if (vec3d.squaredDistanceTo(vec3d3) > d2 * d2) continue;
                bl3 = true;
                BlockHitResult blockHitResult = PlacementControl.supportHitFrom((Module)module, (Vec3d)vec3d, (BlockPos)blockPos2, (Vec3d)vec3d3.subtract(vec3d), (double)d2);
                if (blockHitResult == null || blockHitResult.getSide() != direction3) continue;
                bl4 = true;
                float[] fArray = RotationController.toward((Vec3d)vec3d, (Vec3d)blockHitResult.getPos());
                if (!q.r(playerEntity, itemStack, blockHitResult, fArray[0], fArray[1], blockState, blockState2, blockPos)) continue;
                return null;
            }
        }
        return !bl ? "no support" : (!bl2 ? "face turned away" : (!bl3 ? "out of reach" : (!bl4 ? "view blocked" : "wrong direction")));
    }

    public static BlockHitResult H(Module module, PlayerEntity playerEntity, ItemStack itemStack, BlockPos blockPos, BlockState blockState, Vec3d vec3d, double d2, boolean bl) {
        return q.w(module, playerEntity, itemStack, blockPos, blockState, vec3d, d2, bl, false);
    }

    public static BlockHitResult w(Module module, PlayerEntity playerEntity, ItemStack itemStack, BlockPos blockPos, BlockState blockState, Vec3d vec3d, double d2, boolean bl, boolean bl2) {
        BlockState blockState2 = playerEntity.getEntityWorld().getBlockState(blockPos);
        boolean bl3 = blockState2.getBlock() == blockState.getBlock();
        for (int i2 = 0; i2 < 2; ++i2) {
            block1: for (int i3 = 0; i3 < U.length * (bl3 ? 2 : 1); ++i3) {
                BlockPos blockPos2;
                boolean bl4 = i3 >= U.length;
                Direction direction2 = U[i3 % U.length];
                BlockPos blockPos3 = blockPos2 = bl4 ? blockPos : blockPos.method_10093(direction2);
                if ((!bl4 ? q.V(playerEntity.getEntityWorld().getBlockState(blockPos2)) != (i2 == 1) : i2 == 1) || (!bl4 ? !q.i(playerEntity, blockPos2) : blockState2.getOutlineShape(playerEntity.getEntityWorld(), blockPos).isEmpty() || blockState2.hasBlockEntity())) continue;
                Direction direction3 = bl4 ? direction2 : direction2.getOpposite();
                Vec3d vec3d2 = new Vec3d(direction3.getOffsetX(), direction3.getOffsetY(), direction3.getOffsetZ());
                List list = PlacementControl.faceSamples((BlockPos)blockPos2, (Direction)direction3);
                for (int i4 = 0; i4 < list.size(); ++i4) {
                    float[] fArray;
                    BlockHitResult blockHitResult;
                    Vec3d vec3d3 = (Vec3d)list.get(i4);
                    if (vec3d.subtract(vec3d3).dotProduct(vec3d2) <= 0.02 || vec3d.squaredDistanceTo(vec3d3) > d2 * d2) continue;
                    if (bl) {
                        blockHitResult = PlacementControl.supportHitFrom((Module)module, (Vec3d)vec3d, (BlockPos)blockPos2, (Vec3d)vec3d3.subtract(vec3d), (double)d2);
                        if (blockHitResult == null || blockHitResult.getSide() != direction3) {
                            continue;
                        }
                    } else {
                        blockHitResult = new BlockHitResult(vec3d3, direction3, blockPos2, false);
                    }
                    if (q.r(playerEntity, itemStack, blockHitResult, (fArray = RotationController.toward((Vec3d)vec3d, (Vec3d)blockHitResult.getPos()))[0], fArray[1], blockState, blockState2, blockPos)) {
                        return blockHitResult;
                    }
                    if ((!bl || bl2) && !q.f(blockState)) continue block1;
                }
            }
        }
        return null;
    }

    public static boolean L(BlockState blockState) {
        Block block = blockState.getBlock();
        return block instanceof DoorBlock || block instanceof TrapdoorBlock || block instanceof FenceGateBlock || block instanceof LeverBlock || block instanceof ButtonBlock || block instanceof AbstractRedstoneGateBlock || block instanceof NoteBlock || block instanceof DaylightDetectorBlock || block instanceof BedBlock || block instanceof CakeBlock || block instanceof RedstoneWireBlock;
    }

    public static boolean i(PlayerEntity playerEntity, BlockPos blockPos) {
        BlockState blockState = playerEntity.getEntityWorld().getBlockState(blockPos);
        if (q.V(blockState)) {
            return playerEntity.getEntityWorld().isChunkLoaded(blockPos) && !blockState.isReplaceable() && !blockState.getCollisionShape(playerEntity.getEntityWorld(), blockPos).isEmpty();
        }
        if (!PlacementControl.usableSupport((BlockPos)blockPos)) {
            return false;
        }
        return !blockState.getCollisionShape(playerEntity.getEntityWorld(), blockPos).isEmpty();
    }

    public static boolean V(BlockState blockState) {
        return blockState.hasBlockEntity() || q.L(blockState) || blockState.getBlock() instanceof RespawnAnchorBlock || blockState.getBlock() instanceof CraftingTableBlock;
    }

    public static boolean v(Direction direction2, double d2, double d3, double d4, double d5) {
        return switch (direction2) {
            default -> throw new MatchException(null, null);
            case field_11036 -> {
                if (d4 > d2 + 0.03) {
                    yield true;
                }
                yield false;
            }
            case field_11033 -> {
                if (d4 < d2 - 0.03) {
                    yield true;
                }
                yield false;
            }
            case field_11034 -> {
                if (d3 > d2 + 0.03) {
                    yield true;
                }
                yield false;
            }
            case field_11039 -> {
                if (d3 < d2 - 0.03) {
                    yield true;
                }
                yield false;
            }
            case field_11035 -> {
                if (d5 > d2 + 0.03) {
                    yield true;
                }
                yield false;
            }
            case field_11043 -> d5 < d2 - 0.03;
        };
    }

    public static boolean l(PlayerEntity playerEntity, BlockHitResult blockHitResult) {
        Direction direction2 = blockHitResult.getSide();
        Vec3d vec3d = blockHitResult.getPos();
        double d2 = switch (direction2.getAxis()) {
            default -> throw new MatchException(null, null);
            case Direction$Axis.field_11048 -> vec3d.x;
            case Direction$Axis.field_11052 -> vec3d.y;
            case Direction$Axis.field_11051 -> vec3d.z;
        };
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)playerEntity;
        double d3 = playerEntity.getStandingEyeHeight();
        return q.v(direction2, d2, playerEntity.getX(), playerEntity.getY() + d3, playerEntity.getZ()) && q.v(direction2, d2, combatLocalPlayerAccessor.blacklistXLast(), combatLocalPlayerAccessor.blacklistYLast() + d3, combatLocalPlayerAccessor.blacklistZLast());
    }

    public static boolean U(BlockPos blockPos) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        for (Direction direction2 : Direction.values()) {
            if (!q.i(clientPlayerEntity, blockPos.method_10093(direction2))) continue;
            return true;
        }
        return false;
    }

    public static BlockHitResult o(Module module, BlockPos blockPos, Vec3d vec3d, double d2, BlockState blockState) {
        for (Direction direction2 : U) {
            Direction direction3 = direction2.getOpposite();
            Vec3d vec3d2 = new Vec3d(direction3.getOffsetX(), direction3.getOffsetY(), direction3.getOffsetZ());
            for (Vec3d vec3d3 : PlacementControl.faceSamples((BlockPos)blockPos, (Direction)direction3)) {
                BlockHitResult blockHitResult;
                if (vec3d.subtract(vec3d3).dotProduct(vec3d2) <= 0.02 || vec3d.squaredDistanceTo(vec3d3) > d2 * d2 || (blockHitResult = PlacementControl.supportHitFrom((Module)module, (Vec3d)vec3d, (BlockPos)blockPos, (Vec3d)vec3d3.subtract(vec3d), (double)d2)) == null || blockHitResult.getSide() != direction3 || !q.e(blockState, RotationController.toward((Vec3d)vec3d, (Vec3d)blockHitResult.getPos())[0])) continue;
                return blockHitResult;
            }
        }
        return null;
    }

    public static boolean e(BlockState blockState, float f2) {
        if (blockState == null || !(blockState.getBlock() instanceof FenceGateBlock) || !blockState.get(Properties.OPEN).booleanValue()) {
            return true;
        }
        return Direction.fromHorizontalDegrees(f2) != blockState.get(Properties.HORIZONTAL_FACING).getOpposite();
    }

    public static Direction[] b(float f2, float f3) {
        Direction direction2;
        float f4 = f3 * ((float)Math.PI / 180);
        float f5 = -f2 * ((float)Math.PI / 180);
        float f6 = MathHelper.sin(f4);
        float f7 = MathHelper.cos(f4);
        float f8 = MathHelper.sin(f5);
        float f9 = MathHelper.cos(f5);
        boolean bl = f8 > 0.0f;
        boolean bl2 = f6 < 0.0f;
        boolean bl3 = f9 > 0.0f;
        float f10 = bl ? f8 : -f8;
        float f11 = bl2 ? -f6 : f6;
        float f12 = bl3 ? f9 : -f9;
        float f13 = f10 * f7;
        float f14 = f12 * f7;
        Direction direction3 = bl ? Direction.field_11034 : Direction.field_11039;
        Direction direction4 = bl2 ? Direction.field_11036 : Direction.field_11033;
        Direction direction5 = direction2 = bl3 ? Direction.field_11035 : Direction.field_11043;
        if (f10 > f12) {
            if (f11 > f13) {
                return q.R(direction4, direction3, direction2);
            }
            return f14 > f11 ? q.R(direction3, direction2, direction4) : q.R(direction3, direction4, direction2);
        }
        if (f11 > f14) {
            return q.R(direction4, direction2, direction3);
        }
        return f13 > f11 ? q.R(direction2, direction3, direction4) : q.R(direction2, direction4, direction3);
    }

    private static Direction[] R(Direction direction2, Direction direction3, Direction direction4) {
        return new Direction[]{direction2, direction3, direction4, direction4.getOpposite(), direction3.getOpposite(), direction2.getOpposite()};
    }

    public static enum r {

        y,
        s,
        N,
        c,
        p;

    }

    public static final class w
    extends ItemPlacementContext {
        private final float p;
        private final float W;

        public w(PlayerEntity playerEntity, ItemStack itemStack, BlockHitResult blockHitResult, float f2, float f3) {
            super(playerEntity, Hand.field_5808, itemStack, blockHitResult);
            this.p = f2;
            this.W = f3;
        }

        @Override
        public Direction getHorizontalPlayerFacing() {
            return Direction.fromHorizontalDegrees(this.p);
        }

        @Override
        public float getPlayerYaw() {
            return this.p;
        }

        @Override
        public Direction getPlayerLookDirection() {
            return q.b(this.p, this.W)[0];
        }

        @Override
        public Direction getVerticalPlayerLookDirection() {
            return this.W < 0.0f ? Direction.field_11036 : Direction.field_11033;
        }

        @Override
        public Direction[] getPlacementDirections() {
            int n2;
            Direction[] DirectionArray = q.b(this.p, this.W);
            if (this.canReplaceExisting) {
                return DirectionArray;
            }
            Direction direction2 = this.getSide();
            for (n2 = 0; n2 < DirectionArray.length && DirectionArray[n2] != direction2.getOpposite(); ++n2) {
            }
            if (n2 > 0 && n2 < DirectionArray.length) {
                System.arraycopy(DirectionArray, 0, DirectionArray, 1, n2);
                DirectionArray[0] = direction2.getOpposite();
            }
            return DirectionArray;
        }
    }
}

