package com.blacklist.mixin.material;

import com.blacklist.material.SodiumTerrain;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets={"net/caffeinemc/mods/sodium/client/gl/shader/ShaderLoader"}, remap=false)
public abstract class SodiumShaderSourceMixin {
    @Inject(method={"getShaderSource"}, at={@At(value="RETURN")}, cancellable=true, require=0, remap=false)
    private static void blacklist$wetSource(Identifier identifier, CallbackInfoReturnable<String> callbackInfoReturnable) {
        String string = (String)callbackInfoReturnable.getReturnValue();
        String string2 = SodiumTerrain.source(identifier, string);
        if (string2 != string) {
            callbackInfoReturnable.setReturnValue(string2);
        }
    }
}

