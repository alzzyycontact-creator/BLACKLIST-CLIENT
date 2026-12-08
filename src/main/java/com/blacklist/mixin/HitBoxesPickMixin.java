/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.combat.HitBoxes;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={Entity.class})
public class HitBoxesPickMixin {
    @Inject(method={"getTargetingMargin"}, at={@At(value="RETURN")}, cancellable=true)
    private void blacklistExpandPick(CallbackInfoReturnable<Float> callbackInfoReturnable) {
        float f = HitBoxes.pickExpansion((Entity)(Object)this);
        if (f > 0.0f) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(callbackInfoReturnable.getReturnValueF() + f));
        }
    }
}

