/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.SnowWeather
 *  com.blacklist.render.Render3D
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.SnowWeather;
import com.blacklist.loader.features.render.rl;
import com.blacklist.loader.features.render.rw;
import com.blacklist.render.Render3D;
import java.nio.ByteBuffer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.block.BlockState;
import net.minecraft.world.Heightmap;
import net.minecraft.client.world.ClientWorld;

public final class bn
implements SnowWeather {
    private final rw J = new rw();
    private final rl R = new rl();
    private Vec3d N = Vec3d.ZERO;

    public rw D() {
        return this.J;
    }

    public rl U() {
        return this.R;
    }

    public void clear() {
        this.J.clear();
        this.R.clear();
        this.N = Vec3d.ZERO;
    }

    public void clearSnowfall() {
        this.J.clear();
    }

    public void clearTrail() {
        this.R.clear();
    }

    public void feet(Vec3d vec3d) {
        this.N = vec3d;
    }

    public void footsteps(Vec3d vec3d, boolean bl, double d2, double d3) {
        this.R.p(vec3d, bl, d2, d3);
    }

    public void snowfall(Vec3d vec3d, double d2, double d3, double d4, int n4, ClientWorld clientWorld) {
        this.J.t(vec3d, new rw.q(d2, d3, d4, n4), (n2, n3) -> {
            if (!clientWorld.isChunkLoaded(n2 >> 4, n3 >> 4)) {
                return rw.l.A;
            }
            int n42d = clientWorld.getTopY(Heightmap.Type.MOTION_BLOCKING, n2, n3) - 1;
            BlockPos blockPos = new BlockPos(n2, n42d, n3);
            BlockState blockState = clientWorld.getBlockState(blockPos);
            VoxelShape voxelShape = blockState.getCollisionShape(clientWorld, blockPos);
            double d22d = (double)n42d + (voxelShape.isEmpty() || !blockState.getFluidState().isEmpty() ? 1.0 : voxelShape.getMax(Direction.Axis.Y));
            int n5 = clientWorld.getLightLevel(blockPos.up());
            return new rw.l(d22d, (double)n5 / 15.0);
        });
    }

    public void prepare(Vec3d vec3d, float f2) {
        this.J.prepare(vec3d, f2);
    }

    public boolean prepared() {
        return this.J.z() > 0;
    }

    public void render(Render3D render3D) {
        this.J.render(render3D);
    }

    public void writeTrail(ByteBuffer byteBuffer, Vec3d vec3d, double d2, double d3, boolean bl) {
        this.R.h(byteBuffer, vec3d, this.N, d2, d3, bl);
    }
}

