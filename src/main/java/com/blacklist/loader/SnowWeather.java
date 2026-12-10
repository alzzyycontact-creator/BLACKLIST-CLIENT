/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.loader;

import com.blacklist.render.Render3D;
import java.nio.ByteBuffer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.world.ClientWorld;

public interface SnowWeather
extends AutoCloseable {
    public void clear();

    public void clearSnowfall();

    public void clearTrail();

    public void feet(Vec3d var1);

    public void footsteps(Vec3d var1, boolean var2, double var3, double var5);

    public void snowfall(Vec3d var1, double var2, double var4, double var6, int var8, ClientWorld var9);

    public void prepare(Vec3d var1, float var2);

    public boolean prepared();

    public void render(Render3D var1);

    public void writeTrail(ByteBuffer var1, Vec3d var2, double var3, double var5, boolean var7);

    @Override
    default public void close() {
        this.clear();
    }
}

