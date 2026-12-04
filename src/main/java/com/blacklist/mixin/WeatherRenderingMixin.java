/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.WeatherRendering
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.material.SnowGround;
import com.blacklist.module.modules.render.NoWeather;
import com.blacklist.module.modules.render.Removals;
import net.minecraft.client.render.WeatherRendering;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={WeatherRendering.class})
public class WeatherRenderingMixin {
    @Inject(method={"renderPrecipitation"}, at={@At(value="HEAD")}, cancellable=true)
    private void onRenderPrecipitation(CallbackInfo callbackInfo) {
        if (SnowGround.replacesPrecipitation() || NoWeather.isActive() || Removals.removes("weather")) {
            callbackInfo.cancel();
        }
    }
}

