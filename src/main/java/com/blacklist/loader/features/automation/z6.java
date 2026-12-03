/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.world.NativeMining
 */
package com.blacklist.loader.features.automation;

import com.blacklist.world.NativeMining;
import com.blacklist.loader.features.automation.m;
import com.blacklist.loader.features.automation.u;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToIntFunction;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FallingBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.Heightmap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.fluid.FluidState;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.world.ClientWorld;

public final class z6
implements u.w {
    private static final byte G = 1;
    private static final byte P = 2;
    private static final byte v = 4;
    private static final byte M = 8;
    private static final byte w = 16;
    private static final byte S = 32;
    public static final double C = 4.6;
    private final World X;
    private final Map<Long, Byte> e = new HashMap<Long, Byte>();
    private final Map<Long, Double> u = new HashMap<Long, Double>();
    private final Set<Long> N = new HashSet<Long>();
    private final List<double[]> i = new ArrayList<double[]>();
    public static final double J = 30.0;
    private final BlockPos$Mutable t = new BlockPos$Mutable();
    private final ToIntFunction<BlockState> K;
    private final boolean B;
    private int[] z;
    private Set<BlockPos> o;

    public static Screen O() {
        return MinecraftClient.getInstance().currentScreen;
    }

    public static int r(ClientWorld clientWorld, int n2, int n3) {
        WorldChunk worldChunk = clientWorld.method_2935().method_2857(n2 >> 4, n3 >> 4, ChunkStatus.field_12803, false);
        if (worldChunk == null) {
            return Integer.MIN_VALUE;
        }
        int n4 = worldChunk.sampleHeightmap(Heightmap$Type.field_13197, n2 & 0xF, n3 & 0xF) + 1;
        return n4 <= clientWorld.getBottomY() ? clientWorld.getBottomY() - 64 : n4;
    }

    public static boolean I(PlayerEntity playerEntity, int n2) {
        World world2 = playerEntity.getEntityWorld();
        Box box = playerEntity.getBoundingBox().contract(0.02, 0.0, 0.02);
        int n3 = MathHelper.floor(playerEntity.getY() + 0.6);
        for (int i2 = MathHelper.floor(box.minX); i2 <= MathHelper.floor(box.maxX); ++i2) {
            for (int i3 = MathHelper.floor(box.minZ); i3 <= MathHelper.floor(box.maxZ); ++i3) {
                for (int i4 = n3; i4 <= n3 + n2; ++i4) {
                    BlockPos blockPos = new BlockPos(i2, i4, i3);
                    if (world2.getBlockState(blockPos).getCollisionShape(world2, blockPos).isEmpty()) continue;
                    return false;
                }
            }
        }
        return true;
    }

    public z6(ToIntFunction<BlockState> toIntFunction, boolean bl) {
        this.X = MinecraftClient.getInstance().world;
        this.K = toIntFunction;
        this.B = bl;
    }

    public z6 b(double d2, double d3, double d4, double d5) {
        this.i.add(new double[]{d2, d3, d4, d5});
        return this;
    }

    public z6 C(int n2, int n3, int n4, int n5, int n6, int n7) {
        this.z = new int[]{n2, n3, n4, n5, n6, n7};
        return this;
    }

    public z6 M(Set<BlockPos> set) {
        this.o = set;
        return this;
    }

    public z6 j(BlockPos blockPos) {
        this.N.add(m.L(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
        return this;
    }

    private byte y(int n2, int n3, int n4) {
        long l5 = m.L(n2, n3, n4);
        Byte by = this.e.get(l5);
        if (by != null) {
            return by;
        }
        byte by2 = this.L(n2, n3, n4);
        this.e.put(l5, by2);
        return by2;
    }

    private byte L(int n2, int n3, int n4) {
        boolean bl;
        this.t.set(n2, n3, n4);
        if (this.X == null || this.X.isOutOfHeightLimit(this.t) || !this.X.isChunkLoaded(this.t)) {
            return 0;
        }
        byte by = 1;
        BlockState blockState = this.X.getBlockState(this.t);
        FluidState fluidState = blockState.getFluidState();
        if (fluidState.isIn(FluidTags.field_15518)) {
            by = (byte)(by | 8);
        }
        if (fluidState.isIn(FluidTags.field_15517)) {
            by = (byte)(by | 0x10);
        }
        if (!(bl = blockState.getCollisionShape(this.X, this.t).isEmpty())) {
            by = (byte)(by | 0x20);
        }
        if (bl && !fluidState.isIn(FluidTags.field_15518) && !z6.d(blockState)) {
            by = (byte)(by | 2);
        }
        if (!bl && fluidState.isEmpty() && (blockState.isSideSolidFullSquare(this.X, this.t, Direction.field_11036) || this.n(blockState) >= 0.75 && this.n(blockState) <= 1.0) && !blockState.isOf(Blocks.field_10092) && !blockState.isOf(Blocks.field_17350) && !blockState.isOf(Blocks.field_23860) && !blockState.isOf(Blocks.field_27879) && !this.N.contains(m.L(n2, n3, n4))) {
            by = (byte)(by | 4);
        }
        return by;
    }

    private double n(BlockState blockState) {
        return blockState.getCollisionShape(this.X, this.t).getMax(Direction$Axis.field_11052);
    }

    private static boolean d(BlockState blockState) {
        return blockState.isOf(Blocks.field_10036) || blockState.isOf(Blocks.field_22089) || blockState.isOf(Blocks.field_10343) || blockState.isOf(Blocks.field_16999) || blockState.isOf(Blocks.field_27879) || blockState.isOf(Blocks.field_10606) || blockState.isOf(Blocks.field_10316) || blockState.isOf(Blocks.field_10027);
    }

    @Override
    public boolean B(int n2, int n3, int n4) {
        return (this.y(n2, n3, n4) & 1) != 0;
    }

    @Override
    public boolean p(int n2, int n3, int n4) {
        return (this.y(n2, n3, n4) & 2) != 0;
    }

    @Override
    public boolean k(int n2, int n3, int n4) {
        return (this.y(n2, n3, n4) & 4) != 0;
    }

    @Override
    public boolean Q(int n2, int n3, int n4) {
        return (this.y(n2, n3, n4) & 8) != 0;
    }

    @Override
    public boolean e(int n2, int n3, int n4) {
        return (this.y(n2, n3, n4) & 0x10) != 0;
    }

    @Override
    public boolean l(int n2, int n3, int n4) {
        return (this.y(n2, n3, n4) & 0x20) != 0;
    }

    @Override
    public boolean I(int n2, int n3, int n4) {
        return this.e(n2, n3, n4) && this.p(n2, n3, n4);
    }

    @Override
    public double c(int n2, int n3, int n4) {
        double d2 = 0.0;
        if (this.e(n2, n3, n4) || this.e(n2, n3 + 1, n4)) {
            d2 += 3.0;
        }
        for (Object object : Direction$Type.field_11062) {
            if (!this.Q(n2 + ((Direction)object).getOffsetX(), n3, n4 + ((Direction)object).getOffsetZ()) && !this.Q(n2 + ((Direction)object).getOffsetX(), n3 + 1, n4 + ((Direction)object).getOffsetZ())) continue;
            d2 += 8.0;
        }
        if (this.Q(n2, n3 - 1, n4) || this.Q(n2, n3 + 2, n4)) {
            d2 += 8.0;
        }
        Iterator<Direction> iterator = this.i.iterator();
        while (iterator.hasNext()) {
            double[] object = iterator.next();
            double d3 = (double)n2 + 0.5 - object[0];
            double d4 = (double)n3 - object[1];
            double d5 = (double)n4 + 0.5 - object[2];
            if (!(d3 * d3 + d5 * d5 <= object[3] * object[3]) || !(Math.abs(d4) <= 4.0)) continue;
            d2 += 30.0;
        }
        return d2;
    }

    @Override
    public double T(int n2, int n3, int n4) {
        long l5 = m.L(n2, n3, n4);
        Double d2 = this.u.get(l5);
        if (d2 != null) {
            return d2;
        }
        double d3 = this.x(n2, n3, n4);
        this.u.put(l5, d3);
        return d3;
    }

    private double x(int n2, int n3, int n4) {
        if (this.N.contains(m.L(n2, n3, n4))) {
            return -1.0;
        }
        if (this.z != null && (n2 < this.z[0] || n3 < this.z[1] || n4 < this.z[2] || n2 > this.z[3] || n3 > this.z[4] || n4 > this.z[5])) {
            return -1.0;
        }
        BlockPos blockPos = new BlockPos(n2, n3, n4);
        if (this.o != null && !this.o.contains(blockPos)) {
            return -1.0;
        }
        if (!NativeMining.breakable((BlockPos)blockPos)) {
            return -1.0;
        }
        BlockState blockState = this.X.getBlockState(blockPos);
        if (blockState.hasBlockEntity() || blockState.isOf(Blocks.field_23152) || blockState.isOf(Blocks.field_9987)) {
            return -1.0;
        }
        for (Direction direction : Direction.values()) {
            if (direction == Direction.field_11033 || !this.Q(n2 + direction.getOffsetX(), n3 + direction.getOffsetY(), n4 + direction.getOffsetZ()) && !this.e(n2 + direction.getOffsetX(), n3 + direction.getOffsetY(), n4 + direction.getOffsetZ())) continue;
            return -1.0;
        }
        if (this.B && this.z(n2, n3, n4)) {
            return -1.0;
        }
        float f2 = blockState.getHardness(this.X, blockPos);
        if (f2 < 0.0f) {
            return -1.0;
        }
        double d2 = 1.0;
        if (f2 > 0.0f) {
            int n5 = this.K.applyAsInt(blockState);
            ItemStack itemStack = n5 >= 0 ? MinecraftClient.getInstance().player.getInventory().getStack(n5) : ItemStack.EMPTY;
            float f3 = Math.max(1.0f, itemStack.getMiningSpeedMultiplier(blockState));
            boolean bl = !blockState.isToolRequired() || itemStack.isSuitableFor(blockState);
            double d3 = Math.ceil(f2 * (float)(bl ? 30 : 100) / f3);
            d2 += d3 / 4.6;
        }
        if (this.X.getBlockState(blockPos.up()).getBlock() instanceof FallingBlock) {
            d2 += 4.0;
        }
        return d2;
    }

    private boolean z(int n2, int n3, int n4) {
        for (int i2 = -1; i2 <= 1; ++i2) {
            for (int i3 = -1; i3 <= 1; ++i3) {
                for (int i4 = -1; i4 <= 1; ++i4) {
                    if (!this.Q(n2 + i2, n3 + i3, n4 + i4) && !this.e(n2 + i2, n3 + i3, n4 + i4)) continue;
                    return true;
                }
            }
        }
        return false;
    }
}

