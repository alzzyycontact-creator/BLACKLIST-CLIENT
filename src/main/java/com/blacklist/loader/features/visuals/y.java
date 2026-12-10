/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.FreelookOrbit
 *  com.blacklist.loader.FreelookOrbit$Camera
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.FreelookOrbit;
import net.minecraft.util.math.Vec3d;

public final class y
implements FreelookOrbit {
    public static final FreelookOrbit E = new y();

    public void place(FreelookOrbit.Camera camera, Vec3d vec3d, float f2, float f3, float f4) {
        camera.orbitRotate(f2, f3);
        camera.orbitPlace(vec3d.x, vec3d.y, vec3d.z);
        camera.orbitMove(-f4, 0.0f, 0.0f);
    }
}

