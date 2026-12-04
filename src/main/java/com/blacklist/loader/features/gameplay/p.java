/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.AppleChoice
 *  com.blacklist.loader.ArmorSwap
 *  com.blacklist.loader.BoatSteering
 *  com.blacklist.loader.BridgePlanner
 *  com.blacklist.loader.BucketLanding
 *  com.blacklist.loader.ChargeHop
 *  com.blacklist.loader.CollisionBoost
 *  com.blacklist.loader.DetachedCamera
 *  com.blacklist.loader.ElytraHold
 *  com.blacklist.loader.ElytraLaunch
 *  com.blacklist.loader.ElytraSwapCycle
 *  com.blacklist.loader.FallReports
 *  com.blacklist.loader.FeatureBundle
 *  com.blacklist.loader.FlightControl
 *  com.blacklist.loader.FoodChoice
 *  com.blacklist.loader.InventoryWalk
 *  com.blacklist.loader.JumpRearm
 *  com.blacklist.loader.KnockbackScale
 *  com.blacklist.loader.MotionHold
 *  com.blacklist.loader.MovementDelay
 *  com.blacklist.loader.PearlThrows
 *  com.blacklist.loader.SlowdownRules
 *  com.blacklist.loader.SpeedBoost
 *  com.blacklist.loader.StrafeOrbit
 *  com.blacklist.loader.TriggerAim
 *  com.blacklist.loader.UseInterval
 *  com.blacklist.loader.VehicleBoost
 *  com.blacklist.loader.WaterDrain
 *  com.blacklist.loader.WaterSurface
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.loader.AppleChoice;
import com.blacklist.loader.ArmorSwap;
import com.blacklist.loader.BoatSteering;
import com.blacklist.loader.BridgePlanner;
import com.blacklist.loader.BucketLanding;
import com.blacklist.loader.ChargeHop;
import com.blacklist.loader.CollisionBoost;
import com.blacklist.loader.DetachedCamera;
import com.blacklist.loader.ElytraHold;
import com.blacklist.loader.ElytraLaunch;
import com.blacklist.loader.ElytraSwapCycle;
import com.blacklist.loader.FallReports;
import com.blacklist.loader.FeatureBundle;
import com.blacklist.loader.FlightControl;
import com.blacklist.loader.FoodChoice;
import com.blacklist.loader.InventoryWalk;
import com.blacklist.loader.JumpRearm;
import com.blacklist.loader.KnockbackScale;
import com.blacklist.loader.MotionHold;
import com.blacklist.loader.MovementDelay;
import com.blacklist.loader.PearlThrows;
import com.blacklist.loader.SlowdownRules;
import com.blacklist.loader.SpeedBoost;
import com.blacklist.loader.StrafeOrbit;
import com.blacklist.loader.TriggerAim;
import com.blacklist.loader.UseInterval;
import com.blacklist.loader.VehicleBoost;
import com.blacklist.loader.WaterDrain;
import com.blacklist.loader.WaterSurface;
import com.blacklist.loader.features.gameplay.b;
import com.blacklist.loader.features.gameplay.c;
import com.blacklist.loader.features.gameplay.d;
import com.blacklist.loader.features.gameplay.e;
import com.blacklist.loader.features.gameplay.f;
import com.blacklist.loader.features.gameplay.h;
import com.blacklist.loader.features.gameplay.i;
import com.blacklist.loader.features.gameplay.j;
import com.blacklist.loader.features.gameplay.l;
import com.blacklist.loader.features.gameplay.m;
import com.blacklist.loader.features.gameplay.m0;
import com.blacklist.loader.features.gameplay.m2;
import com.blacklist.loader.features.gameplay.m9;
import com.blacklist.loader.features.gameplay.mb;
import com.blacklist.loader.features.gameplay.md;
import com.blacklist.loader.features.gameplay.me;
import com.blacklist.loader.features.gameplay.mf;
import com.blacklist.loader.features.gameplay.mo;
import com.blacklist.loader.features.gameplay.n;
import com.blacklist.loader.features.gameplay.o;
import com.blacklist.loader.features.gameplay.r;
import com.blacklist.loader.features.gameplay.t;
import com.blacklist.loader.features.gameplay.u;
import com.blacklist.loader.features.gameplay.v;
import com.blacklist.loader.features.gameplay.w;
import com.blacklist.loader.features.gameplay.x;
import com.blacklist.loader.features.gameplay.y;
import com.blacklist.loader.features.gameplay.z;

public final class p
implements FeatureBundle {
    public <T extends AutoCloseable> T create(Class<T> clazz) {
        Object object = p.N(clazz);
        return (T)(object == null ? null : (AutoCloseable)clazz.cast(object));
    }

    private static Object N(Class<?> clazz) {
        if (clazz == SlowdownRules.class) {
            return new u();
        }
        if (clazz == MotionHold.class) {
            return new z();
        }
        if (clazz == VehicleBoost.class) {
            return new mf();
        }
        if (clazz == JumpRearm.class) {
            return new d();
        }
        if (clazz == WaterSurface.class) {
            return new c();
        }
        if (clazz == FlightControl.class) {
            return new t();
        }
        if (clazz == UseInterval.class) {
            return new x();
        }
        if (clazz == KnockbackScale.class) {
            return new o();
        }
        if (clazz == TriggerAim.class) {
            return new n();
        }
        if (clazz == ElytraSwapCycle.class) {
            return new j();
        }
        if (clazz == BoatSteering.class) {
            return new e();
        }
        if (clazz == ElytraLaunch.class) {
            return new w();
        }
        if (clazz == ElytraHold.class) {
            return new l();
        }
        if (clazz == MovementDelay.class) {
            return new m0();
        }
        if (clazz == DetachedCamera.class) {
            return new mo();
        }
        if (clazz == CollisionBoost.class) {
            return new v();
        }
        if (clazz == InventoryWalk.class) {
            return new m2();
        }
        if (clazz == FallReports.class) {
            return new mb();
        }
        if (clazz == BridgePlanner.class) {
            return new r();
        }
        if (clazz == SpeedBoost.class) {
            return new b();
        }
        if (clazz == StrafeOrbit.class) {
            return new f();
        }
        if (clazz == ArmorSwap.class) {
            return new md();
        }
        if (clazz == WaterDrain.class) {
            return new me();
        }
        if (clazz == FoodChoice.class) {
            return new m9();
        }
        if (clazz == AppleChoice.class) {
            return new i();
        }
        if (clazz == BucketLanding.class) {
            return new m();
        }
        if (clazz == PearlThrows.class) {
            return new h();
        }
        if (clazz == ChargeHop.class) {
            return new y();
        }
        return null;
    }
}

