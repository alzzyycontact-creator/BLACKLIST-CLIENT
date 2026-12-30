package com.blacklist.mixin;

import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={LivingEntityRenderer.class})
public interface RobloxLayerAccessor {
    @Invoker(value="addFeature")
    public boolean blacklist$addLayer(FeatureRenderer var1);
}

