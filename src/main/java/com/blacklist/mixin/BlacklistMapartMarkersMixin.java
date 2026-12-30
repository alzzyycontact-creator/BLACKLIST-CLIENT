package com.blacklist.mixin;

import com.blacklist.mapart.BlacklistMaparts;
import net.minecraft.client.render.MapRenderState;
import net.minecraft.item.map.MapState;
import net.minecraft.client.render.MapRenderer;
import net.minecraft.component.type.MapIdComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={MapRenderer.class})
public class BlacklistMapartMarkersMixin {
    @Inject(method={"update"}, at={@At(value="TAIL")})
    private void blacklistMapartMarkers(MapIdComponent mapIdComponent, MapState mapState, MapRenderState mapRenderState, CallbackInfo callbackInfo) {
        if (BlacklistMaparts.hidesMarkers(mapIdComponent.id())) {
            mapRenderState.decorations.clear();
        }
    }
}

