/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.gz;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class we {
    public static final List<gz.r> i = we.n();

    private static List<gz.r> n() {
        Vec3d[] Vec3dArray = new Vec3d[6];
        for (int i2 = 0; i2 < 6; ++i2) {
            double d2 = (double)i2 * Math.PI / 3.0 - 1.5707963267948966;
            Vec3dArray[i2] = new Vec3d(Math.cos(d2), 0.0, Math.sin(d2));
        }
        ArrayList<gz.r> arrayList = new ArrayList<gz.r>();
        for (int i3 = 0; i3 < 2; ++i3) {
            for (int i4 = 0; i4 < 3; ++i4) {
                arrayList.add(new gz.r(Vec3dArray[i3 + i4 * 2], Vec3dArray[i3 + (i4 * 2 + 2) % 6], 0.5));
            }
        }
        return List.copyOf(arrayList);
    }

    public static double g(double d2, double d3, double d4) {
        return d2 + d3 * d4;
    }

    private we() {
    }
}

