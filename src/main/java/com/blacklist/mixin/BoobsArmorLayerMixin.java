/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.PlayerEntityRenderer
 *  net.minecraft.client.render.entity.equipment.EquipmentRenderer
 *  net.minecraft.client.render.entity.model.EquipmentModelData
 *  net.minecraft.client.render.entity.feature.FeatureRendererContext
 *  net.minecraft.client.render.entity.feature.ArmorFeatureRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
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
        Boobs.mark(equipmentModelData.comp_4543(), 2);
        Boobs.mark(equipmentModelData2.comp_4543(), 2);
        Boobs.mark(equipmentModelData.comp_4544(), 3);
        Boobs.mark(equipmentModelData2.comp_4544(), 3);
    }
}

