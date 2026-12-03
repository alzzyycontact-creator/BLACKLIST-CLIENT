/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 *  net.minecraft.entity.player.SkinTextures
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.appearance.SkinOverrides;
import com.blacklist.module.modules.render.Capes;
import com.blacklist.module.modules.render.SkinChanger;
import java.util.UUID;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={AbstractClientPlayerEntity.class})
public class BlacklistPlayerSkinMixin {
    @Inject(method={"getSkin"}, at={@At(value="RETURN")}, cancellable=true)
    private void blacklistSkin(CallbackInfoReturnable<SkinTextures> callbackInfoReturnable) {
        Capes capes;
        UUID uUID = ((AbstractClientPlayerEntity)(Object)this).getUuid();
        SkinTextures skinTextures = SkinOverrides.apply(uUID, (SkinTextures)callbackInfoReturnable.getReturnValue());
        SkinChanger skinChanger = SkinChanger.getInstance();
        if (skinChanger != null) {
            skinTextures = skinChanger.apply(uUID, skinTextures);
        }
        callbackInfoReturnable.setReturnValue(((capes = Capes.getInstance()) == null ? skinTextures : capes.apply(uUID, skinTextures)));
    }
}

