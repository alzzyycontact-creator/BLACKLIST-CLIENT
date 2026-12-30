package com.blacklist.mixin;

import com.blacklist.module.modules.render.NoWeather;
import net.minecraft.world.World;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={World.class})
public class WeatherStateMixin {
    @Inject(method={"getRainGradient", "getThunderGradient"}, at={@At(value="HEAD")}, cancellable=true)
    private void clearWeather(float f, CallbackInfoReturnable<Float> callbackInfoReturnable) {
        if ((Object)this instanceof ClientWorld && NoWeather.isActive()) {
            callbackInfoReturnable.setReturnValue(Float.valueOf(0.0f));
        }
    }
}

