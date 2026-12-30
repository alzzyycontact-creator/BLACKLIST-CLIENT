package com.blacklist.mixin;

import com.blacklist.module.modules.render.Boobs;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.equipment.EquipmentRenderer;
import net.minecraft.client.render.entity.model.EquipmentModelData;
import net.minecraft.client.render.entity.feature.FeatureRendererContext;
import net.minecraft.client.render.entity.feature.ArmorFeatureRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ArmorFeatureRenderer.class})
public abstract class BoobsArmorLayerMixin {
    @Inject(method={"<init>(Lnet/minecraft/client/render/entity/feature/FeatureRendererContext;Lnet/minecraft/client/render/entity/model/EquipmentModelData;Lnet/minecraft/client/render/entity/model/EquipmentModelData;Lnet/minecraft/client/render/entity/equipment/EquipmentRenderer;)V"}, at={@At(value="TAIL")})
    private void blacklist$boobsChestplate(FeatureRendererContext<?, ?> featureRendererContext, EquipmentModelData<?> equipmentModelData, EquipmentModelData<?> equipmentModelData2, EquipmentRenderer equipmentRenderer, CallbackInfo callbackInfo) {
        if (!(featureRendererContext instanceof PlayerEntityRenderer)) {
            return;
        }
        Boobs.mark(equipmentModelData.chest(), 2);
        Boobs.mark(equipmentModelData2.chest(), 2);
        Boobs.mark(equipmentModelData.legs(), 3);
        Boobs.mark(equipmentModelData2.legs(), 3);
    }
}

