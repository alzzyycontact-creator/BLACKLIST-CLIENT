/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ItemPoseModel
 *  com.blacklist.loader.ItemPoseModel$Pose
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.ItemPoseModel;

public final class f
implements ItemPoseModel {
    public static final ItemPoseModel c = new f();

    public ItemPoseModel.Pose sample(boolean bl, boolean bl2, boolean bl3, double d2, double d3, double d4, double d5, double d6) {
        if (bl3) {
            return f.i(d4);
        }
        if (bl) {
            return f.w(d3, d6);
        }
        if (bl2) {
            return f.R(d2, d3);
        }
        return f.v(d2, d3, d4);
    }

    private static ItemPoseModel.Pose i(double d2) {
        return new ItemPoseModel.Pose(-d2 + 0.1125, 0.0, 0.0, 0.0, true);
    }

    private static ItemPoseModel.Pose w(double d2, double d3) {
        return new ItemPoseModel.Pose(d3 + 0.005, d2 * Math.PI * 2.0, 1.5707963267948966, 0.0, false);
    }

    private static ItemPoseModel.Pose R(double d2, double d3) {
        double d4 = d2 / 8.0 + d3 * Math.PI * 2.0;
        return new ItemPoseModel.Pose(0.1 + Math.sin(d4) * 0.02, d3 * Math.PI * 2.0 + d2 * 0.004, 1.5707963267948966 + Math.toRadians(Math.sin(d4 * 0.7) * 4.0), Math.toRadians(Math.cos(d4 * 0.5) * 3.0), false);
    }

    private static ItemPoseModel.Pose v(double d2, double d3, double d4) {
        return new ItemPoseModel.Pose(-d4 + 0.0625, d2 / 20.0 + d3, Math.toRadians(d2 * 7.5), Math.toRadians(d2 * 3.25), false);
    }
}

