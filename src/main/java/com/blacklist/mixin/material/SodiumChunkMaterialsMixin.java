/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.material;

import com.blacklist.material.SodiumTerrain;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"net/caffeinemc/mods/sodium/client/render/chunk/ShaderChunkRenderer"}, remap=false)
public abstract class SodiumChunkMaterialsMixin {
    @Inject(method={"compileProgram"}, at={@At(value="HEAD")}, cancellable=true, require=0, remap=false)
    private void blacklist$wetProgram(@Coerce Object object, CallbackInfoReturnable<Object> callbackInfoReturnable) {
        Object object2 = SodiumTerrain.program(this, object);
        if (object2 != null) {
            callbackInfoReturnable.setReturnValue(object2);
        }
    }

    @Inject(method={"delete"}, at={@At(value="TAIL")}, require=0, remap=false)
    private void blacklist$deleteWetPrograms(CallbackInfo callbackInfo) {
        SodiumTerrain.deleted(this);
    }
}

