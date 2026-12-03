/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.entity.EntityPosition
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.attribute.EntityAttributeInstance
 *  net.minecraft.world.World
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket
 *  net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket
 *  net.minecraft.network.packet.s2c.play.InventoryS2CPacket
 *  net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket
 *  net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket
 *  net.minecraft.network.packet.s2c.play.ExplosionS2CPacket
 *  net.minecraft.network.packet.s2c.play.VehicleMoveS2CPacket
 *  net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket
 *  net.minecraft.network.packet.s2c.play.PositionFlag
 *  net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket
 *  net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.bot.AreaMiner;
import com.blacklist.control.CriticalHitEligibility;
import com.blacklist.control.KnockbackControl;
import com.blacklist.module.modules.combat.AimAssist;
import com.blacklist.module.modules.combat.AutoCart;
import com.blacklist.module.modules.combat.AutoCrystal;
import com.blacklist.module.modules.combat.AutoTotem;
import com.blacklist.module.modules.combat.Reach;
import com.blacklist.module.modules.combat.WTap;
import com.blacklist.module.modules.combat.aura.TpsTracker;
import com.blacklist.module.modules.finding.AutoSell;
import com.blacklist.module.modules.finding.OrderDropper;
import com.blacklist.module.modules.movement.BoatFly;
import com.blacklist.module.modules.movement.Fly;
import com.blacklist.module.modules.movement.GrimSpeed;
import com.blacklist.module.modules.movement.NoFall;
import com.blacklist.module.modules.movement.Speed;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.blacklist.module.modules.player.AutoGG;
import com.blacklist.module.modules.player.FakeLag;
import com.blacklist.module.modules.player.Freecam;
import com.blacklist.module.modules.render.DamageMarkers;
import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.module.modules.render.KillFX;
import com.blacklist.module.modules.render.SelfVisuals;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Optional;
import java.util.Set;
import net.minecraft.entity.EntityPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.world.World;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.VehicleMoveS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ClientPlayNetworkHandler.class})
public class ClientPlayNetworkHandlerMixin {
    @Inject(method={"onInventory(Lnet/minecraft/network/packet/s2c/play/InventoryS2CPacket;)V"}, at={@At(value="TAIL")})
    private void blacklistOrdersMenuLoaded(InventoryS2CPacket inventoryS2CPacket, CallbackInfo callbackInfo) {
        OrderDropper.onOrdersMenuContent(inventoryS2CPacket.syncId());
        AutoTotem.onServerResync(inventoryS2CPacket.syncId(), inventoryS2CPacket.revision());
    }

    @Inject(method={"onScreenHandlerSlotUpdate(Lnet/minecraft/network/packet/s2c/play/ScreenHandlerSlotUpdateS2CPacket;)V"}, at={@At(value="TAIL")})
    private void blacklistAutoTotemSlot(ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket, CallbackInfo callbackInfo) {
        AutoTotem.onServerSlot(screenHandlerSlotUpdateS2CPacket.getSyncId(), screenHandlerSlotUpdateS2CPacket.getSlot(), screenHandlerSlotUpdateS2CPacket.getRevision());
    }

    @Inject(method={"onSetPlayerInventory(Lnet/minecraft/network/packet/s2c/play/SetPlayerInventoryS2CPacket;)V"}, at={@At(value="TAIL")})
    private void blacklistAutoTotemInventory(SetPlayerInventoryS2CPacket setPlayerInventoryS2CPacket, CallbackInfo callbackInfo) {
        AutoTotem.onServerInventory(setPlayerInventoryS2CPacket.slot());
    }

    @Inject(method={"onCloseScreen(Lnet/minecraft/network/packet/s2c/play/CloseScreenS2CPacket;)V"}, at={@At(value="RETURN")})
    private void blacklistSellMenuClosed(CloseScreenS2CPacket closeScreenS2CPacket, CallbackInfo callbackInfo) {
        AutoSell.onServerMenuClosed(closeScreenS2CPacket.getSyncId());
    }

    @Inject(method={"onWorldTimeUpdate"}, at={@At(value="TAIL")})
    private void blacklistServerTps(WorldTimeUpdateS2CPacket worldTimeUpdateS2CPacket, CallbackInfo callbackInfo) {
        TpsTracker.onTimeUpdate();
        AutoTotem.onTimeSync();
    }

    @Inject(method={"onEntityDamage"}, at={@At(value="TAIL")})
    private void blacklistDamageMarkers(EntityDamageS2CPacket entityDamageS2CPacket, CallbackInfo callbackInfo) {
        AutoGG autoGG;
        KillFX killFX;
        AutoCrystal autoCrystal;
        DamageMarkers damageMarkers;
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity != null && entityDamageS2CPacket.entityId() == clientPlayerEntity.getId()) {
            KnockbackControl.onLocalDamage();
        }
        if ((damageMarkers = DamageMarkers.getInstance()) != null) {
            damageMarkers.onDamage(entityDamageS2CPacket);
        }
        if ((autoCrystal = AutoCrystal.getInstance()) != null) {
            autoCrystal.onDamage(entityDamageS2CPacket);
        }
        if ((killFX = KillFX.getInstance()) != null) {
            killFX.onDamage(entityDamageS2CPacket);
        }
        if ((autoGG = AutoGG.getInstance()) != null && autoGG.isEnabled()) {
            autoGG.onDamage(entityDamageS2CPacket);
        }
    }

    @Inject(method={"onEntityStatus"}, at={@At(value="TAIL")})
    private void blacklistEntityEvent(EntityStatusS2CPacket entityStatusS2CPacket, CallbackInfo callbackInfo) {
        AutoCrystal autoCrystal;
        AutoGG autoGG;
        KillFX killFX = KillFX.getInstance();
        if (killFX != null) {
            killFX.onEntityEvent(entityStatusS2CPacket);
        }
        if ((autoGG = AutoGG.getInstance()) != null && autoGG.isEnabled()) {
            autoGG.onEntityEvent(entityStatusS2CPacket);
        }
        if ((autoCrystal = AutoCrystal.getInstance()) != null) {
            autoCrystal.onEntityEvent(entityStatusS2CPacket);
        }
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        if (entityStatusS2CPacket.getStatus() == 35 && clientWorld != null) {
            AutoTotem.onEntityEvent(entityStatusS2CPacket.getEntity((World)clientWorld), entityStatusS2CPacket.getStatus());
        }
    }

    @Inject(method={"onVehicleMove"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;updatePositionAndAngles(DDDFF)V", shift=At.Shift.AFTER)})
    private void blacklistBoatFlyCorrected(VehicleMoveS2CPacket vehicleMoveS2CPacket, CallbackInfo callbackInfo) {
        BoatFly.corrected();
    }

    @Inject(method={"onEntityAnimation"}, at={@At(value="TAIL")})
    private void blacklistFriendDamageMarkers(EntityAnimationS2CPacket entityAnimationS2CPacket, CallbackInfo callbackInfo) {
        DamageMarkers damageMarkers = DamageMarkers.getInstance();
        if (damageMarkers != null) {
            damageMarkers.onAnimation(entityAnimationS2CPacket);
        }
    }

    @Inject(method={"setPosition"}, at={@At(value="HEAD")})
    private static void blacklistBeforePositionCorrection(EntityPosition entityPosition, Set<PositionFlag> set, Entity entity, boolean bl, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (entity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)entity;
            AreaMiner.beforePositionCorrection(clientPlayerEntity);
        }
    }

    @Inject(method={"setPosition"}, at={@At(value="RETURN")})
    private static void rebaseSpeedAfterCorrection(EntityPosition entityPosition, Set<PositionFlag> set, Entity entity, boolean bl, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (entity instanceof ClientPlayerEntity) {
            ClientPlayerEntity clientPlayerEntity = (ClientPlayerEntity)entity;
            CriticalHitEligibility.resetReports();
            FakeLag.onPositionCorrection(clientPlayerEntity);
            Speed.onPositionCorrection(clientPlayerEntity);
            TargetStrafe.onPositionCorrection(clientPlayerEntity);
            GrimSpeed.onPositionCorrection(clientPlayerEntity);
            NoFall.onPositionCorrection(clientPlayerEntity);
            AimAssist.onPositionCorrection(clientPlayerEntity);
            WTap.onPositionCorrection(clientPlayerEntity);
            AreaMiner.onPositionCorrection(clientPlayerEntity);
            SelfVisuals.clearComets();
            JumpFX jumpFX = JumpFX.getInstance();
            if (jumpFX != null) {
                jumpFX.clear();
            }
        }
    }

    @WrapOperation(method={"onEntityVelocityUpdate"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/Entity;setVelocityClient(Lnet/minecraft/util/math/Vec3d;)V")})
    private void H(Entity entity, Vec3d vec3d, Operation<Void> operation) {
        if (entity == MinecraftClient.getInstance().player) {
            vec3d = KnockbackControl.onLocalMotion(entity.getVelocity(), vec3d);
        }
        operation.call(new Object[]{entity, vec3d});
    }

    @Redirect(method={"onExplosion"}, at={@At(value="INVOKE", target="Lnet/minecraft/network/packet/s2c/play/ExplosionS2CPacket;playerKnockback()Ljava/util/Optional;")})
    private Optional<Vec3d> explosionImpulse(ExplosionS2CPacket explosionS2CPacket) {
        return explosionS2CPacket.playerKnockback().map(vec3d -> KnockbackControl.apply(vec3d, true));
    }

    @Inject(method={"onExplosion"}, at={@At(value="RETURN")})
    private void blacklistExplosionObserved(ExplosionS2CPacket explosionS2CPacket, CallbackInfo callbackInfo) {
        AutoCart.explosionObserved(explosionS2CPacket.center(), explosionS2CPacket.radius());
    }

    @WrapOperation(method={"onEntityAttributes"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/attribute/EntityAttributeInstance;setBaseValue(D)V")})
    private void Z(EntityAttributeInstance entityAttributeInstance, double d, Operation<Void> operation) {
        Reach reach = Reach.getInstance();
        if (reach != null) {
            reach.beforeServerAttribute(entityAttributeInstance);
        }
        operation.call(new Object[]{entityAttributeInstance, d});
    }

    @Inject(method={"onPlayerAbilities"}, at={@At(value="INVOKE", target="Lnet/minecraft/entity/player/PlayerEntity;getAbilities()Lnet/minecraft/entity/player/PlayerAbilities;", ordinal=0)})
    private void beforeAbilities(PlayerAbilitiesS2CPacket playerAbilitiesS2CPacket, CallbackInfo callbackInfo) {
        Fly fly = Fly.getInstance();
        if (fly != null) {
            fly.beforeServerAbilities();
        }
        Freecam.beforeServerAbilities();
    }
}

