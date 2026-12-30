package com.blacklist.mixin;

import com.blacklist.render.FontManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={net.minecraft.client.font.FontManager.class})
public class FontLayoutReloadMixin {
    @Inject(method={"reload", "setActiveFilters"}, at={@At(value="TAIL")})
    private void clearLayout(CallbackInfo callbackInfo) {
        FontManager.invalidateLayout();
    }
}

