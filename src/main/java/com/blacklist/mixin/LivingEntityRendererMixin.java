/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.render.entity.state.LivingEntityRenderState
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.client.render.entity.model.EntityModel
 *  net.minecraft.client.render.entity.LivingEntityRenderer
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.combat.Mace;
import com.blacklist.module.modules.combat.SpinBot;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.render.Chams;
import com.blacklist.module.modules.render.ESP;
import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.render.BlacklistLog;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={LivingEntityRenderer.class})
public class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
    @Inject(method={"updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V"}, at={@At(value="RETURN")})
    private void onUpdateRenderState(T t, S s, float f, CallbackInfo callbackInfo) {
        try {
            SpinBot spinBot;
            int n;
            Chams chams = Chams.getInstance();
            int n2 = n = chams == null || !chams.isEnabled() ? 0 : chams.outlineColor((LivingEntity)t);
            if (n == 0 && ESP.outlineRequested()) {
                n = ESP.outlineColor(t);
            }
            if (n != 0) {
                ((LivingEntityRenderState)s).outlineColor = n;
            }
            Aura aura = Aura.getInstance();
            Mace mace = Mace.getInstance();
            if ((aura != null || mace != null) && t == MinecraftClient.getInstance().player) {
                float f2 = ((LivingEntityRenderState)s).bodyYaw + ((LivingEntityRenderState)s).relativeHeadYaw;
                if (mace != null && mace.wantsView()) {
                    ((LivingEntityRenderState)s).bodyYaw = mace.renderBodyYaw(((LivingEntityRenderState)s).bodyYaw, f2);
                } else if (aura != null) {
                    ((LivingEntityRenderState)s).bodyYaw = aura.renderBodyYaw(((LivingEntityRenderState)s).bodyYaw, f2);
                }
                ((LivingEntityRenderState)s).relativeHeadYaw = MathHelper.wrapDegrees((float)(f2 - ((LivingEntityRenderState)s).bodyYaw));
            }
            if ((spinBot = SpinBot.getInstance()) != null && t == MinecraftClient.getInstance().player) {
                ((LivingEntityRenderState)s).bodyYaw = spinBot.renderBodyYaw(((LivingEntityRenderState)s).bodyYaw, f);
                ((LivingEntityRenderState)s).relativeHeadYaw = spinBot.renderHeadYaw(((LivingEntityRenderState)s).relativeHeadYaw);
            }
            if (t == MinecraftClient.getInstance().player) {
                Ui3D.face(t, s, f);
            }
        }
        catch (Exception exception) {
            BlacklistLog.once("Render", "LivingEntityRendererMixin callback failed", exception);
        }
    }
}

