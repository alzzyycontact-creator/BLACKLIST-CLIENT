/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.AnchorCycle
 *  com.blacklist.loader.AnchorPlanner
 *  com.blacklist.loader.AnchorPress
 *  com.blacklist.loader.AuraControl
 *  com.blacklist.loader.CartShot
 *  com.blacklist.loader.ClickCadence
 *  com.blacklist.loader.CriticalJump
 *  com.blacklist.loader.CrystalPlanner
 *  com.blacklist.loader.CrystalRemoval
 *  com.blacklist.loader.CrystalTaps
 *  com.blacklist.loader.ElytraMaceRun
 *  com.blacklist.loader.FeatureBundle
 *  com.blacklist.loader.ForwardTap
 *  com.blacklist.loader.LungeCycle
 *  com.blacklist.loader.MaceAssist
 *  com.blacklist.loader.MaceFallSpoof
 *  com.blacklist.loader.ModelSpin
 *  com.blacklist.loader.MouseAssist
 *  com.blacklist.loader.PacketBacktrack
 *  com.blacklist.loader.PickMargin
 *  com.blacklist.loader.PlacementPick
 *  com.blacklist.loader.RangeLease
 *  com.blacklist.loader.RodThrow
 *  com.blacklist.loader.ShieldSwap
 *  com.blacklist.loader.TotemGuard
 *  com.blacklist.loader.TotemHover
 *  com.blacklist.loader.TotemSwap
 *  com.blacklist.loader.TrapDenial
 *  com.blacklist.loader.TrapPlan
 *  com.blacklist.loader.WebPlan
 */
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
import com.blacklist.loader.features.combat.b;
import com.blacklist.loader.features.combat.g;
import com.blacklist.loader.features.combat.k;
import com.blacklist.loader.features.combat.m;
import com.blacklist.loader.features.combat.n;
import com.blacklist.loader.features.combat.o;
import com.blacklist.loader.features.combat.p;
import com.blacklist.loader.features.combat.s;
import com.blacklist.loader.features.combat.s2;
import com.blacklist.loader.features.combat.s3;
import com.blacklist.loader.features.combat.s6;
import com.blacklist.loader.features.combat.s7;
import com.blacklist.loader.features.combat.s8;
import com.blacklist.loader.features.combat.sa;
import com.blacklist.loader.features.combat.sc;
import com.blacklist.loader.features.combat.sd;
import com.blacklist.loader.features.combat.se;
import com.blacklist.loader.features.combat.sh;
import com.blacklist.loader.features.combat.sk;
import com.blacklist.loader.features.combat.sm;
import com.blacklist.loader.features.combat.sq;
import com.blacklist.loader.features.combat.sr;
import com.blacklist.loader.features.combat.ss;
import com.blacklist.loader.features.combat.su;
import com.blacklist.loader.features.combat.sv;
import com.blacklist.loader.features.combat.sx;
import com.blacklist.loader.features.combat.x;
import com.blacklist.loader.features.combat.y;
import com.blacklist.loader.features.combat.z;

public final class s9
implements FeatureBundle {
    public <T extends AutoCloseable> T create(Class<T> clazz) {
        Object object = s9.O(clazz);
        return (T)(object == null ? null : (AutoCloseable)clazz.cast(object));
    }

    private static Object O(Class<?> clazz) {
        if (clazz == AuraControl.class) {
            return new ss();
        }
        if (clazz == PacketBacktrack.class) {
            return new o();
        }
        if (clazz == CriticalJump.class) {
            return new n();
        }
        if (clazz == TotemGuard.class) {
            return new sd();
        }
        if (clazz == TotemHover.class) {
            return new su();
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
            return new sh();
        }
        if (clazz == MaceFallSpoof.class) {
            return new s6();
        }
        if (clazz == TotemSwap.class) {
            return new z();
        }
        if (clazz == ShieldSwap.class) {
            return new sk();
        }
        if (clazz == RangeLease.class) {
            return new p();
        }
        if (clazz == PickMargin.class) {
            return new sc();
        }
        if (clazz == ClickCadence.class) {
            return new sq();
        }
        if (clazz == CrystalPlanner.class) {
            return new s2();
        }
        if (clazz == CrystalRemoval.class) {
            return new sr();
        }
        if (clazz == AnchorCycle.class) {
            return new s7();
        }
        if (clazz == AnchorPress.class) {
            return new sm();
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
            return new sv();
        }
        if (clazz == PlacementPick.class) {
            return new s8();
        }
        if (clazz == MouseAssist.class) {
            return new sa();
        }
        if (clazz == ForwardTap.class) {
            return new s3();
        }
        if (clazz == ModelSpin.class) {
            return new se();
        }
        if (clazz == CrystalTaps.class) {
            return new sx();
        }
        return null;
    }
}

