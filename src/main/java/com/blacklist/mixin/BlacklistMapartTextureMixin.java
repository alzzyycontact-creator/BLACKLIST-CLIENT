/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.texture.MapTextureManager
 *  net.minecraft.item.map.MapState
 *  net.minecraft.util.Identifier
 *  net.minecraft.component.type.MapIdComponent
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.mapart.BlacklistMaparts;
import net.minecraft.client.texture.MapTextureManager;
import net.minecraft.item.map.MapState;
import net.minecraft.util.Identifier;
import net.minecraft.component.type.MapIdComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={MapTextureManager.class})
public class BlacklistMapartTextureMixin {
    @Inject(method={"getTextureId"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistMapart(MapIdComponent mapIdComponent, MapState mapState, CallbackInfoReturnable<Identifier> callbackInfoReturnable) {
        Identifier identifier = BlacklistMaparts.texture(mapIdComponent.comp_2315());
        if (identifier != null) {
            callbackInfoReturnable.setReturnValue((Object)identifier);
        }
    }
}

