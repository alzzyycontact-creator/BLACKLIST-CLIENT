package com.blacklist.loader.features.combat;

import com.blacklist.loader.AnchorCycle;
import com.blacklist.loader.AnchorPlanner;
import com.blacklist.loader.AnchorPress;
import com.blacklist.loader.AuraControl;
import com.blacklist.loader.CartShot;
import com.blacklist.loader.ClickCadence;
import com.blacklist.loader.CriticalJump;
import com.blacklist.loader.CrystalPlanner;
import com.blacklist.loader.CrystalRemoval;
import com.blacklist.loader.CrystalTaps;
import com.blacklist.loader.ElytraMaceRun;
import com.blacklist.loader.FeatureBundle;
import com.blacklist.loader.ForwardTap;
import com.blacklist.loader.LungeCycle;
import com.blacklist.loader.MaceAssist;
import com.blacklist.loader.MaceFallSpoof;
import com.blacklist.loader.ModelSpin;
import com.blacklist.loader.MouseAssist;
import com.blacklist.loader.PacketBacktrack;
import com.blacklist.loader.PickMargin;
import com.blacklist.loader.PlacementPick;
import com.blacklist.loader.RangeLease;
import com.blacklist.loader.RodThrow;
import com.blacklist.loader.ShieldSwap;
import com.blacklist.loader.TotemGuard;
import com.blacklist.loader.TotemHover;
import com.blacklist.loader.TotemSwap;
import com.blacklist.loader.TrapDenial;
import com.blacklist.loader.TrapPlan;
import com.blacklist.loader.WebPlan;

public final class CombatFeatureBundle
implements FeatureBundle {
    public <T extends AutoCloseable> T create(Class<T> clazz) {
        Object object = CombatFeatureBundle.O(clazz);
        return (T)(object == null ? null : (AutoCloseable)clazz.cast(object));
    }

    private static Object O(Class<?> clazz) {
        if (clazz == AuraControl.class) {
            return new AuraControlRuntime();
        }
        if (clazz == PacketBacktrack.class) {
            return new o();
        }
        if (clazz == CriticalJump.class) {
            return new n();
        }
        if (clazz == TotemGuard.class) {
            return new TotemGuardRuntime();
        }
        if (clazz == TotemHover.class) {
            return new TotemHoverRuntime();
        }
        if (clazz == MaceAssist.class) {
            return new y();
        }
        if (clazz == ElytraMaceRun.class) {
            return new b();
        }
        if (clazz == LungeCycle.class) {
            return new x();
        }
        if (clazz == RodThrow.class) {
            return new RodThrowRuntime();
        }
        if (clazz == MaceFallSpoof.class) {
            return new MaceFallSpoofRuntime();
        }
        if (clazz == TotemSwap.class) {
            return new z();
        }
        if (clazz == ShieldSwap.class) {
            return new ShieldSwapRuntime();
        }
        if (clazz == RangeLease.class) {
            return new p();
        }
        if (clazz == PickMargin.class) {
            return new PickMarginRuntime();
        }
        if (clazz == ClickCadence.class) {
            return new ClickCadenceRuntime();
        }
        if (clazz == CrystalPlanner.class) {
            return new CrystalPlannerRuntime();
        }
        if (clazz == CrystalRemoval.class) {
            return new CrystalRemovalRuntime();
        }
        if (clazz == AnchorCycle.class) {
            return new AnchorCycleRuntime();
        }
        if (clazz == AnchorPress.class) {
            return new AnchorPressRuntime();
        }
        if (clazz == AnchorPlanner.class) {
            return new s();
        }
        if (clazz == CartShot.class) {
            return new g();
        }
        if (clazz == TrapDenial.class) {
            return new m();
        }
        if (clazz == WebPlan.class) {
            return new k();
        }
        if (clazz == TrapPlan.class) {
            return new TrapPlanRuntime();
        }
        if (clazz == PlacementPick.class) {
            return new PlacementPickRuntime();
        }
        if (clazz == MouseAssist.class) {
            return new MouseAssistRuntime();
        }
        if (clazz == ForwardTap.class) {
            return new ForwardTapRuntime();
        }
        if (clazz == ModelSpin.class) {
            return new ModelSpinRuntime();
        }
        if (clazz == CrystalTaps.class) {
            return new CrystalTapsRuntime();
        }
        return null;
    }
}

