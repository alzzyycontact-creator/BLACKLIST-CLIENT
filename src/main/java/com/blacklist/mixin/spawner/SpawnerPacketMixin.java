/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.ItemEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket
 *  net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket
 *  net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.sound.SoundCategory
 *  net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket
 *  net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.network.packet.s2c.play.GameMessageS2CPacket
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.network.packet.s2c.play.ProfilelessChatMessageS2CPacket
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.RealItemProtection;
import com.blacklist.spawner.SpawnerHooks;
import com.blacklist.spawner.VisibleBoneStacks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundCategory;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.ProfilelessChatMessageS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ClientPlayNetworkHandler.class})
public abstract class SpawnerPacketMixin {
    @Unique
    private final Map<Integer, ItemStack> E = new HashMap<Integer, ItemStack>();

    @WrapOperation(method={"onItemPickupAnimation"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/world/ClientWorld;playSoundClient(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZ)V")})
    private void S(ClientWorld clientWorld, double d, double d2, double d3, SoundEvent soundEvent, SoundCategory soundCategory, float f, float f2, boolean bl, Operation<Void> operation, ItemPickupAnimationS2CPacket itemPickupAnimationS2CPacket) {
        ItemEntity itemEntity;
        Entity entity;
        boolean bl2;
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        boolean bl3 = bl2 = clientPlayerEntity != null && itemPickupAnimationS2CPacket.getCollectorEntityId() == clientPlayerEntity.getId() && (entity = clientWorld.getEntityById(itemPickupAnimationS2CPacket.getEntityId())) instanceof ItemEntity && SpawnerHooks.suppressesGroundItem(itemEntity = (ItemEntity)entity);
        if (!bl2) {
            operation.call(new Object[]{clientWorld, d, d2, d3, soundEvent, soundCategory, Float.valueOf(f), Float.valueOf(f2), bl});
        }
    }

    @Inject(method={"onItemPickupAnimation"}, at={@At(value="HEAD")})
    private void fakeSpawner$realPickup(ItemPickupAnimationS2CPacket itemPickupAnimationS2CPacket, CallbackInfo callbackInfo) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.isOnThread() || minecraftClient.player == null || minecraftClient.world == null || itemPickupAnimationS2CPacket.getCollectorEntityId() != minecraftClient.player.getId()) {
            return;
        }
        Entity entity = minecraftClient.world.getEntityById(itemPickupAnimationS2CPacket.getEntityId());
        if (entity instanceof ItemEntity) {
            ItemEntity itemEntity = (ItemEntity)entity;
            SpawnerHooks.protectRealDrop(itemEntity);
            if (RealItemProtection.isProtected(itemEntity.getStack())) {
                SpawnerHooks.expectRealPickup(itemEntity.getStack(), itemPickupAnimationS2CPacket.getStackAmount());
            }
        }
    }

    @Inject(method={"onInventory", "onScreenHandlerSlotUpdate", "onSetPlayerInventory", "onSetCursorItem"}, at={@At(value="HEAD")})
    private void fakeSpawner$captureVisibleBones(CallbackInfo callbackInfo) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.isOnThread()) {
            return;
        }
        this.E.clear();
        if (minecraftClient.player == null) {
            return;
        }
        for (int i = 0; i < minecraftClient.player.getInventory().size(); ++i) {
            ItemStack itemStack = minecraftClient.player.getInventory().getStack(i);
            if (!VisibleBoneStacks.isVisible(itemStack)) continue;
            this.E.put(i, itemStack.copy());
        }
        ItemStack itemStack2 = minecraftClient.player.currentScreenHandler.getCursorStack();
        if (VisibleBoneStacks.isVisible(itemStack2)) {
            this.E.put(-1, itemStack2.copy());
        }
    }

    @Unique
    private void X() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.isOnThread() || minecraftClient.player == null) {
            return;
        }
        for (Map.Entry<Integer, ItemStack> entry : this.E.entrySet()) {
            ItemStack itemStack = entry.getKey() == -1 ? minecraftClient.player.currentScreenHandler.getCursorStack() : minecraftClient.player.getInventory().getStack(entry.getKey().intValue());
            if (!ItemStack.areItemsAndComponentsEqual((ItemStack)itemStack, (ItemStack)entry.getValue()) || itemStack.getCount() > entry.getValue().getCount()) continue;
            VisibleBoneStacks.mark(itemStack, true);
        }
        this.E.clear();
    }

    @Inject(method={"onInventory", "onScreenHandlerSlotUpdate", "onSetPlayerInventory", "onSetCursorItem"}, at={@At(value="RETURN")})
    private void fakeElytra$observeAuctionPurchase(CallbackInfo callbackInfo) {
        this.X();
        SpawnerHooks.afterInventoryPacket();
    }

    @Inject(method={"onGameMessage"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeElytra$hideServerSellFeedback(GameMessageS2CPacket gameMessageS2CPacket, CallbackInfo callbackInfo) {
        if (SpawnerHooks.active()) {
            SpawnerHooks.observeChat(gameMessageS2CPacket.comp_763());
        }
        if (SpawnerHooks.hidesServerFeedback(gameMessageS2CPacket.comp_763(), gameMessageS2CPacket.comp_906())) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"onProfilelessChatMessage"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeElytra$hideDisguisedSellFeedback(ProfilelessChatMessageS2CPacket profilelessChatMessageS2CPacket, CallbackInfo callbackInfo) {
        if (SpawnerHooks.active()) {
            SpawnerHooks.observeChat(profilelessChatMessageS2CPacket.comp_1097());
        }
        if (SpawnerHooks.hidesServerFeedback(profilelessChatMessageS2CPacket.comp_1097(), false)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"onOverlayMessage"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeElytra$hideServerSellActionBar(OverlayMessageS2CPacket overlayMessageS2CPacket, CallbackInfo callbackInfo) {
        if (SpawnerHooks.hidesServerFeedback(overlayMessageS2CPacket.comp_2279(), true)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"onOpenScreen"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$openSilentShop(OpenScreenS2CPacket openScreenS2CPacket, CallbackInfo callbackInfo) {
        if (SpawnerHooks.opensSilentShop(openScreenS2CPacket)) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"onPlaySound"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$quietShop(PlaySoundS2CPacket playSoundS2CPacket, CallbackInfo callbackInfo) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (SpawnerHooks.quietShop() && clientPlayerEntity != null && clientPlayerEntity.squaredDistanceTo(playSoundS2CPacket.getX(), playSoundS2CPacket.getY(), playSoundS2CPacket.getZ()) <= 16.0) {
            callbackInfo.cancel();
        }
    }

    @Inject(method={"onPlaySoundFromEntity"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$quietShopEntity(PlaySoundFromEntityS2CPacket playSoundFromEntityS2CPacket, CallbackInfo callbackInfo) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (SpawnerHooks.quietShop() && clientPlayerEntity != null && playSoundFromEntityS2CPacket.getEntityId() == clientPlayerEntity.getId()) {
            callbackInfo.cancel();
        }
    }
}

