/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.World
 *  net.minecraft.client.world.ClientWorld
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.render.TimeChanger;
import net.minecraft.world.World;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={World.class})
public class WorldTimeMixin {
    @Inject(method={"getTimeOfDay"}, at={@At(value="RETURN")}, cancellable=true)
    private void onGetTimeOfDay(CallbackInfoReturnable<Long> callbackInfoReturnable) {
        long l;
        long l2;
        TimeChanger timeChanger = TimeChanger.getInstance();
        if (this instanceof ClientWorld && timeChanger != null && (l2 = timeChanger.overrideTime(l = ((Long)callbackInfoReturnable.getReturnValue()).longValue())) != l) {
            callbackInfoReturnable.setReturnValue((Object)l2);
        }
    }
}

