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
            return new VehicleBoostRuntime();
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
            return new MovementDelayRuntime();
        }
        if (clazz == DetachedCamera.class) {
            return new DetachedCameraRuntime();
        }
        if (clazz == CollisionBoost.class) {
            return new v();
        }
        if (clazz == InventoryWalk.class) {
            return new InventoryWalkRuntime();
        }
        if (clazz == FallReports.class) {
            return new FallReportsRuntime();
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
            return new ArmorSwapRuntime();
        }
        if (clazz == WaterDrain.class) {
            return new WaterDrainRuntime();
        }
        if (clazz == FoodChoice.class) {
            return new FoodChoiceRuntime();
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

