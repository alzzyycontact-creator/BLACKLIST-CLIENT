/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.math.Vec3d
 */
package com.blacklist.control;

import com.blacklist.control.ControlServices;
import com.blacklist.loader.KnockbackScale;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.AntiKnockback;
import net.minecraft.util.math.Vec3d;

public final class KnockbackControl {
    public static Vec3d apply(Vec3d vec3d, boolean bl) {
        AntiKnockback antiKnockback = KnockbackControl.L();
        KnockbackScale knockbackScale = antiKnockback == null ? null : AntiKnockback.scaling();
        return knockbackScale == null ? vec3d : knockbackScale.apply(vec3d, bl, antiKnockback.getHorizontalMultiplier(), antiKnockback.getVerticalMultiplier());
    }

    public static void onLocalDamage() {
        KnockbackScale knockbackScale = AntiKnockback.scaling();
        if (knockbackScale != null) {
            knockbackScale.localDamage();
        }
    }

    public static Vec3d onLocalMotion(Vec3d vec3d, Vec3d vec3d2) {
        KnockbackScale knockbackScale = AntiKnockback.scaling();
        if (knockbackScale == null) {
            return vec3d2;
        }
        AntiKnockback antiKnockback = KnockbackControl.L();
        return knockbackScale.localMotion(vec3d, vec3d2, antiKnockback != null, antiKnockback == null ? 1.0 : antiKnockback.getHorizontalMultiplier(), antiKnockback == null ? 1.0 : antiKnockback.getVerticalMultiplier());
    }

    private static AntiKnockback L() {
        AntiKnockback antiKnockback;
        Module module = ControlServices.module("AntiKnockback");
        return module instanceof AntiKnockback && (antiKnockback = (AntiKnockback)module).isRuntimeActive() ? antiKnockback : null;
    }

    private KnockbackControl() {
    }
}

