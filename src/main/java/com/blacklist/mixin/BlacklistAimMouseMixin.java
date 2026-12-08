/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.Mouse
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArgs
 *  org.spongepowered.asm.mixin.injection.invoke.arg.Args
 */
package com.blacklist.mixin;

import com.blacklist.loader.MouseAssist;
import com.blacklist.module.modules.combat.AimAssist;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(value={Mouse.class})
public abstract class BlacklistAimMouseMixin {
    @ModifyArgs(method={"updateMouse(D)V"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V")}, order=1100, require=1, allow=1)
    private void Z(Args args, double d) {
        MouseAssist.Nudge nudge = AimAssist.mouseNudge(MinecraftClient.getInstance().player, (Double)args.get(0), (Double)args.get(1), d);
        args.set(0, (Object)((Double)args.get(0) + nudge.yaw()));
        args.set(1, (Object)((Double)args.get(1) + nudge.pitch()));
    }
}

