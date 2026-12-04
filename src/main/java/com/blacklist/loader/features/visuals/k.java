/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.ArmourVisibility
 *  com.blacklist.loader.AspectTransform
 *  com.blacklist.loader.CameraSmoothing
 *  com.blacklist.loader.FeatureBundle
 *  com.blacklist.loader.FpsDisplay
 *  com.blacklist.loader.FreelookOrbit
 *  com.blacklist.loader.ItemPoseModel
 *  com.blacklist.loader.ParticleGrouping
 *  com.blacklist.loader.PulseRings
 *  com.blacklist.loader.SidebarLines
 *  com.blacklist.loader.ZoomMotion
 */
package com.blacklist.loader.features.visuals;

import com.blacklist.loader.ArmourVisibility;
import com.blacklist.loader.AspectTransform;
import com.blacklist.loader.CameraSmoothing;
import com.blacklist.loader.FeatureBundle;
import com.blacklist.loader.FpsDisplay;
import com.blacklist.loader.FreelookOrbit;
import com.blacklist.loader.ItemPoseModel;
import com.blacklist.loader.ParticleGrouping;
import com.blacklist.loader.PulseRings;
import com.blacklist.loader.SidebarLines;
import com.blacklist.loader.ZoomMotion;
import com.blacklist.loader.features.visuals.e;
import com.blacklist.loader.features.visuals.f;
import com.blacklist.loader.features.visuals.m;
import com.blacklist.loader.features.visuals.o;
import com.blacklist.loader.features.visuals.p;
import com.blacklist.loader.features.visuals.q;
import com.blacklist.loader.features.visuals.t;
import com.blacklist.loader.features.visuals.w;
import com.blacklist.loader.features.visuals.x;
import com.blacklist.loader.features.visuals.y;

public final class k
implements FeatureBundle {
    public <T extends AutoCloseable> T create(Class<T> clazz) {
        Object object = k.r(clazz);
        return (T)(object == null ? null : (AutoCloseable)clazz.cast(object));
    }

    private static Object r(Class<?> clazz) {
        if (clazz == ItemPoseModel.class) {
            return new f();
        }
        if (clazz == AspectTransform.class) {
            return new o();
        }
        if (clazz == ParticleGrouping.class) {
            return new t();
        }
        if (clazz == ArmourVisibility.class) {
            return new e();
        }
        if (clazz == FpsDisplay.class) {
            return p.A();
        }
        if (clazz == SidebarLines.class) {
            return new q();
        }
        if (clazz == ZoomMotion.class) {
            return new m();
        }
        if (clazz == PulseRings.class) {
            return new x();
        }
        if (clazz == FreelookOrbit.class) {
            return new y();
        }
        if (clazz == CameraSmoothing.class) {
            return new w();
        }
        return null;
    }
}

