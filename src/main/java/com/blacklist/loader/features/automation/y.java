/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.InteractionController
 *  com.blacklist.world.NativeMining
 *  com.blacklist.world.TunnelMotion
 *  com.blacklist.world.WorldAutomation
 *  com.blacklist.module.Module
 */
package com.blacklist.loader.features.automation;

import com.blacklist.control.InteractionController;
import com.blacklist.world.NativeMining;
import com.blacklist.world.TunnelMotion;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.features.automation.m;
import com.blacklist.module.Module;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.function.ToIntFunction;
import net.minecraft.world.World;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class y {
    public static final int H = 40;
    public static final int X = 400;
    public static final int g = 20;
    private final WorldAutomation T;
    private final TunnelMotion x;
    private final u b;
    private List<m.r> w = List.of();
    private int M;
    private int jV;
    private int N;
    private int u;
    private int I;
    private BlockPos v;
    private Vec3d q;
    private Vec3d y = Vec3d.ZERO;
    private boolean r;
    private boolean Y;
    private boolean W;
    private String n = "";
    private boolean o = true;
    private double L;
    private double d;
    private double t;
    private double S;
    private double Z;
    private double f;
    private double s;
    private boolean k;
    private final SplittableRandom G = new SplittableRandom();
    public static final double p = 0.16;
    public static final double B = 0.18;
    public static final int z = 4;
    public static final double D = 7.0;
    private int C;
    private int i;
    public static final double O = 3.0;
    public static final int c = 8;

    public y(WorldAutomation worldAutomation, TunnelMotion tunnelMotion, u u2) {
        this.T = worldAutomation;
        this.x = tunnelMotion;
        this.b = u2;
    }

    public void Y(List<m.r> list) {
        this.A(list, true);
    }

    public void A(List<m.r> list, boolean bl) {
        this.h();
        this.w = list == null ? List.of() : List.copyOf(list);
        this.o = bl;
        this.L = 0.0;
    }

    public void A() {
        if (this.w.isEmpty()) {
            return;
        }
        this.L = 0.16;
        this.d = this.G.nextDouble() * Math.PI * 2.0;
        this.t = this.G.nextDouble() * Math.PI * 2.0;
        this.S = 0.35 + this.G.nextDouble() * 0.4;
        this.Z = 0.35 + this.G.nextDouble() * 0.4;
        m.r r10 = this.w.getLast();
        boolean bl = com.blacklist.loader.features.automation.y.p(r10.s(), r10.t(), r10.J());
        this.f = bl ? 0.0 : (this.G.nextDouble() * 2.0 - 1.0) * 0.18;
        this.s = bl ? 0.0 : (this.G.nextDouble() * 2.0 - 1.0) * 0.18;
    }

    public boolean F() {
        return this.k;
    }

    private Vec3d K(int n2, double d2) {
        m.r r10 = this.w.get(n2);
        if (this.L == 0.0) {
            return new Vec3d((double)r10.s() + 0.5, d2, (double)r10.J() + 0.5);
        }
        boolean bl = n2 == this.w.size() - 1 && this.o;
        return new Vec3d((double)r10.s() + 0.5 + (bl ? this.f : Math.sin((double)n2 * this.S + this.d) * this.L), d2, (double)r10.J() + 0.5 + (bl ? this.s : Math.sin((double)n2 * this.Z + this.t) * this.L));
    }

    public boolean T() {
        return this.W() && !this.o;
    }

    public void h() {
        if (this.v != null) {
            NativeMining.release((Module)this.T);
        }
        this.w = List.of();
        this.u = 0;
        this.N = 0;
        this.jV = 0;
        this.M = 0;
        this.v = null;
        this.q = null;
        this.y = Vec3d.ZERO;
        this.W = false;
        this.Y = false;
        this.r = false;
        this.n = "";
    }

    public boolean W() {
        return this.M < this.w.size();
    }

    public List<m.r> L() {
        return this.M < this.w.size() ? this.w.subList(this.M, this.w.size()) : List.of();
    }

    public BlockPos y() {
        return this.v;
    }

    public static boolean p(int n2, int n3, int n4) {
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        if (clientWorld == null) {
            return true;
        }
        for (Direction direction : Direction$Type.field_11062) {
            BlockPos blockPos = new BlockPos(n2 + direction.getOffsetX(), n3, n4 + direction.getOffsetZ());
            if (!com.blacklist.loader.features.automation.y.U(clientWorld, blockPos) || !com.blacklist.loader.features.automation.y.U(clientWorld, blockPos.up()) || !com.blacklist.loader.features.automation.y.U(clientWorld, blockPos.method_10074()) || !com.blacklist.loader.features.automation.y.U(clientWorld, blockPos.method_10087(2))) continue;
            return true;
        }
        return false;
    }

    private static boolean U(World world2, BlockPos blockPos) {
        return world2.isChunkLoaded(blockPos) && world2.getBlockState(blockPos).getCollisionShape(world2, blockPos).isEmpty();
    }

    public int dug() {
        return this.I;
    }

    public String K() {
        return this.n;
    }

    public Vec3d q() {
        return this.y;
    }

    public boolean Z() {
        return this.r;
    }

    public boolean s() {
        return this.Y;
    }

    public boolean v() {
        return this.W;
    }

    public j d(double d2, ToIntFunction<BlockState> toIntFunction, boolean bl) {
        return this.r(d2, toIntFunction, bl, 0);
    }

    /*
     * WARNING - void declaration
     */
    private j r(double d2, ToIntFunction<BlockState> toIntFunction, boolean bl, int n2) {
        Object object;
        boolean bl2;
        this.y = Vec3d.ZERO;
        this.k = false;
        this.W = false;
        this.Y = false;
        this.r = false;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (this.M >= this.w.size()) {
            this.x();
            return com.blacklist.loader.features.automation.y.j.q;
        }
        m.r r10 = this.w.get(this.M);
        for (m.b object2 : r10.b()) {
            BlockPos blockPos = new BlockPos(object2.U(), object2.Y(), object2.S());
            if (!NativeMining.breakable((BlockPos)blockPos)) continue;
            if (!blockPos.equals(this.v)) {
                if (this.v != null) {
                    ++this.I;
                }
                this.v = blockPos;
                this.u = 0;
                this.N = 0;
            }
            if (++this.N > 400) {
                return this.J("could not break " + blockPos.toShortString());
            }
            boolean bl3 = NativeMining.request((WorldAutomation)this.T, (BlockPos)blockPos, (double)d2, (boolean)true, (float)12.0f, toIntFunction, () -> true);
            if (!bl3 && ++this.u > 20) {
                return this.J("no face of " + blockPos.toShortString() + " in reach");
            }
            return com.blacklist.loader.features.automation.y.j.v;
        }
        if (this.v != null) {
            ++this.I;
            this.x();
        }
        Vec3d vec3d = clientPlayerEntity.getEntityPos();
        if (!clientPlayerEntity.isOnGround() && !clientPlayerEntity.isTouchingWater()) {
            Vec3d var10_12 = new Vec3d((double)r10.s() + 0.5, vec3d.y, (double)r10.J() + 0.5);
            if (this.L > 0.0) {
                while (this.M + 1 < this.w.size() && this.w.get(this.M + 1).t() == this.w.get(this.M).t() && !this.w.get(this.M + 1).I() && this.K(this.M + 1, vec3d.y).squaredDistanceTo(vec3d) <= this.K(this.M, vec3d.y).squaredDistanceTo(vec3d)) {
                    ++this.M;
                }
                Vec3d vec3d2 = this.K(Math.min(this.M + 2, this.w.size() - 1), vec3d.y);
            }
            if (var10_12.subtract(vec3d).horizontalLengthSquared() > 0.04) {
                this.y = var10_12.subtract(vec3d).multiply(1.0, 0.0, 1.0);
            }
            this.q = vec3d;
            return com.blacklist.loader.features.automation.y.j.R;
        }
        int n3 = this.q(vec3d);
        while (this.M < n3 && this.q(vec3d, this.M, n3)) {
            ++this.M;
            this.jV = 0;
        }
        r10 = this.w.get(this.M);
        boolean bl4 = this.M == this.w.size() - 1;
        boolean bl5 = bl4 && this.o;
        Vec3d vec3d3 = this.K(this.M, vec3d.y);
        double d3 = Math.sqrt(vec3d3.subtract(vec3d).horizontalLengthSquared());
        boolean bl6 = Math.abs(vec3d.y - (double)r10.t()) < 0.6;
        boolean bl7 = n3 > this.M;
        boolean bl8 = bl2 = clientPlayerEntity.getVelocity().horizontalLengthSquared() < 1.0E-4;
        if (bl6) {
            double d4 = bl5 ? 0.22 : (bl7 ? 0.7 : 0.38);
            if (d3 < d4 || bl5 && bl2 && d3 < 0.45) {
                ++this.M;
                this.jV = 0;
                if (this.M >= this.w.size()) {
                    return com.blacklist.loader.features.automation.y.j.q;
                }
                if (n2 < 4) {
                    return this.r(d2, toIntFunction, bl, n2 + 1);
                }
                return com.blacklist.loader.features.automation.y.j.Y;
            }
        }
        if (vec3d.y < (double)r10.t() - 0.4 && r10.l() != m.i.x && d3 < 0.5) {
            return this.J("fell below the route");
        }
        double d5 = d3;
        for (int i2 = this.M + 1; i2 < this.w.size(); ++i2) {
            object = this.w.get(i2 - 1);
            m.r r11 = this.w.get(i2);
            if (r11.I()) break;
            d5 += Math.hypot(r11.s() - ((m.r)object).s(), r11.J() - ((m.r)object).J());
        }
        Vec3d vec3d4 = bl7 ? this.K(n3, vec3d.y) : vec3d3;
        object = vec3d4.subtract(vec3d).multiply(1.0, 0.0, 1.0);
        double d6 = ((Vec3d)object).lengthSquared() < 1.0E-6 ? 0.0 : clientPlayerEntity.getVelocity().multiply(1.0, 0.0, 1.0).dotProduct(((Vec3d)object).normalize());
        boolean bl9 = r10.l() == m.i.x && vec3d.y < (double)r10.t() - 0.4;
        boolean bl10 = this.Y = bl5 && d5 < 0.9 && r10.l() != m.i.A && !bl9 && com.blacklist.loader.features.automation.y.p(r10.s(), r10.t(), r10.J());
        double d7 = !this.o ? d5 + 3.0 : (this.Y ? d5 : d5 - 0.1);
        boolean bl11 = this.x.walk(d7, d6, InteractionController.canAim((Module)this.T));
        if (bl9) {
            bl11 = true;
            boolean bl12 = this.r = d3 < 1.4;
        }
        if (clientPlayerEntity.isTouchingWater() && (double)r10.t() >= Math.floor(vec3d.y)) {
            this.r = true;
            if (r10.l() == m.i.z || d3 > 0.2) {
                bl11 = bl11 || d3 > 0.2;
            }
        }
        this.y = bl11 ? object : Vec3d.ZERO;
        boolean bl13 = false;
        for (int i3 = this.M; i3 < Math.min(this.w.size(), this.M + 3); ++i3) {
            if (!this.w.get(i3).I()) continue;
            bl13 = true;
        }
        this.W = bl && bl11 && !this.Y && !bl13 && (d5 > 2.5 || !this.o) && !clientPlayerEntity.isTouchingWater() && clientPlayerEntity.getHungerManager().getFoodLevel() > 6;
        boolean bl14 = this.k = bl11 && !bl9 && bl6 && n3 - this.M >= 4 && d5 > 7.0 && !bl13;
        if (bl11 && n2 == 0) {
            ++this.C;
            if (clientPlayerEntity.isSprinting()) {
                ++this.i;
            }
        }
        double d8 = (double)clientPlayerEntity.getStandingEyeHeight() - 0.6;
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(this.w.size() - this.M);
        for (int i4 = this.M; i4 < this.w.size(); ++i4) {
            arrayList.add(new Vec3d((double)this.w.get(i4).s() + 0.5, (double)this.w.get(i4).t() + d8, (double)this.w.get(i4).J() + 0.5));
        }
        this.b.d(com.blacklist.loader.features.automation.y.Z(new Vec3d(vec3d.x, (double)r10.t() + d8, vec3d.z), arrayList, 3.0));
        if (bl11 && this.q != null && vec3d.squaredDistanceTo(this.q) < 1.0E-4) {
            ++this.jV;
        } else if (bl11) {
            this.jV = 0;
        }
        this.q = vec3d;
        if (this.jV > 40) {
            return this.J("movement blocked near " + BlockPos.ofFloored(vec3d).toShortString());
        }
        return com.blacklist.loader.features.automation.y.j.Y;
    }

    public static Vec3d Z(Vec3d vec3d, List<Vec3d> list, double d2) {
        int n2 = 0;
        while (n2 + 1 < list.size() && list.get(n2).subtract(vec3d).dotProduct(list.get(n2 + 1).subtract(list.get(n2))) < 0.0) {
            ++n2;
        }
        Vec3d vec3d2 = vec3d;
        Vec3d vec3d3 = null;
        double d3 = d2;
        for (Vec3d vec3d4 : list.subList(n2, list.size())) {
            Vec3d vec3d5 = vec3d4.subtract(vec3d2);
            double d4 = vec3d5.length();
            if (d4 < 1.0E-6) continue;
            if (d4 >= d3) {
                return vec3d2.add(vec3d5.multiply(d3 / d4));
            }
            d3 -= d4;
            vec3d3 = vec3d5.multiply(1.0 / d4);
            vec3d2 = vec3d4;
        }
        return vec3d3 == null ? vec3d2 : vec3d2.add(vec3d3.multiply(d3));
    }

    private int q(Vec3d vec3d) {
        m.r r10;
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        m.r r11 = this.w.get(this.M);
        if (r11.I() || r11.l() != m.i.t && r11.l() != m.i.n || Math.abs(vec3d.y - (double)r11.t()) > 0.6) {
            return this.M;
        }
        int n2 = this.M;
        int n3 = this.M + 1;
        while (!(n3 >= Math.min(this.w.size(), this.M + 1 + 8) || (r10 = this.w.get(n3)).I() || r10.t() != r11.t() || r10.l() != m.i.t && r10.l() != m.i.n)) {
            Vec3d vec3d2 = this.K(n3, 0.0);
            if (!com.blacklist.loader.features.automation.y.s(clientWorld, vec3d, vec3d2.x, vec3d2.z, r11.t())) break;
            n2 = n3++;
        }
        return n2;
    }

    private boolean q(Vec3d vec3d, int n2, int n3) {
        m.r r10 = this.w.get(n2);
        m.r r11 = this.w.get(n3);
        double d2 = Math.hypot(r11.s() - r10.s(), r11.J() - r10.J());
        double d3 = Math.hypot((double)r11.s() + 0.5 - vec3d.x, (double)r11.J() + 0.5 - vec3d.z);
        return d3 <= d2 + 0.05;
    }

    public static boolean s(World world2, Vec3d vec3d, double d2, double d3, int n2) {
        double d4 = d2 - vec3d.x;
        double d5 = d3 - vec3d.z;
        double d6 = Math.hypot(d4, d5);
        if (d6 < 1.0E-6) {
            return true;
        }
        double d7 = -d5 / d6 * 0.31;
        double d8 = d4 / d6 * 0.31;
        BlockPos$Mutable mutable = new BlockPos$Mutable();
        for (double d9 = 0.0; d9 <= d6; d9 += 0.25) {
            double d10 = vec3d.x + d4 * d9 / d6;
            double d11 = vec3d.z + d5 * d9 / d6;
            for (int i2 = -1; i2 <= 1; ++i2) {
                int n3 = (int)Math.floor(d10 + d7 * (double)i2);
                int n4 = (int)Math.floor(d11 + d8 * (double)i2);
                for (int i3 = 0; i3 <= 1; ++i3) {
                    BlockState blockState = world2.getBlockState(mutable.set(n3, n2 + i3, n4));
                    if (blockState.getCollisionShape(world2, mutable).isEmpty() && blockState.getFluidState().isEmpty()) continue;
                    return false;
                }
                BlockState blockState2 = world2.getBlockState(mutable.set(n3, n2 - 1, n4));
                if (!blockState2.getCollisionShape(world2, mutable).isEmpty() && !blockState2.isOf(Blocks.field_10092)) continue;
                return false;
            }
        }
        return true;
    }

    public double sprintShare() {
        return this.C == 0 ? 0.0 : (double)this.i / (double)this.C;
    }

    private j J(String string) {
        this.x();
        this.n = string;
        this.y = Vec3d.ZERO;
        return com.blacklist.loader.features.automation.y.j.S;
    }

    private void x() {
        if (this.v != null) {
            NativeMining.release((Module)this.T);
        }
        this.v = null;
        this.u = 0;
        this.N = 0;
    }

    public static interface u {
        public void d(Vec3d var1);
    }

    public static enum j {

        Y,
        v,
        R,
        q,
        S;

    }
}

