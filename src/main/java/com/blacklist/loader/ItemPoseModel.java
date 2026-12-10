/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader;

@FunctionalInterface
public interface ItemPoseModel
extends AutoCloseable {
    public Pose sample(boolean var1, boolean var2, boolean var3, double var4, double var6, double var8, double var10, double var12);

    @Override
    default public void close() {
    }

    public record Pose(double height, double yaw, double pitch, double roll, boolean billboard) {
    }
}

