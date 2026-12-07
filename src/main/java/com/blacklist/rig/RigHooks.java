/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.util.ActionResult
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.decoration.ArmorStandEntity
 *  net.minecraft.entity.decoration.ItemFrameEntity
 *  net.minecraft.entity.ItemEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket
 *  net.minecraft.network.packet.s2c.play.InventoryS2CPacket
 *  net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket
 *  net.minecraft.network.packet.s2c.play.WorldEventS2CPacket
 *  net.minecraft.block.BlockState
 *  net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket
 *  net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket
 */
package com.blacklist.rig;

import com.blacklist.loader.CasinoRig;
import com.blacklist.module.modules.casino.CasinoGameModule;
import com.blacklist.module.modules.player.AntiInvLeak;
import com.blacklist.rig.HeldMapRendererAccess;
import net.minecraft.util.Hand;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;

public final class RigHooks {
    private RigHooks() {
    }

    private static CasinoRig n() {
        return CasinoGameModule.engine();
    }

    public static void drain() {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.drain();
        }
    }

    public static boolean inventoryOwned() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.inventoryOwned();
    }

    public static void endTick(MinecraftClient minecraftClient) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.endTick(minecraftClient);
        }
    }

    public static ItemStack[] standArmor(ArmorStandEntity armorStandEntity) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.standArmor(armorStandEntity);
    }

    public static ItemStack[] playerArmor() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.playerArmor();
    }

    public static ItemStack entityCardVisual(Entity entity, ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? itemStack : casinoRig.entityCardVisual(entity, itemStack);
    }

    public static ItemStack itemEntityVisual(ItemEntity itemEntity, ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? itemStack : casinoRig.itemEntityVisual(itemEntity, itemStack);
    }

    public static ItemStack livingVisual(LivingEntity livingEntity, ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? itemStack : casinoRig.livingVisual(livingEntity, itemStack);
    }

    public static ItemStack nonLivingVisual(Entity entity, ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? itemStack : casinoRig.nonLivingVisual(entity, itemStack);
    }

    public static ItemStack frameVisual(ItemFrameEntity itemFrameEntity) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.frameVisual(itemFrameEntity);
    }

    public static void frameItemChanged(ItemFrameEntity itemFrameEntity) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.frameItemChanged(itemFrameEntity);
        }
    }

    public static void beforeHandsDraw(HeldMapRendererAccess heldMapRendererAccess, ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.beforeHandsDraw(heldMapRendererAccess, itemStack);
        }
    }

    public static ItemStack heldVisual(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? AntiInvLeak.heldVisual(itemStack) : casinoRig.heldVisual(itemStack);
    }

    public static ItemStack guiVisual(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? itemStack : casinoRig.guiVisual(itemStack);
    }

    public static ItemStack hotbarVisual(ItemStack itemStack, PlayerEntity playerEntity, int n) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? AntiInvLeak.hotbarVisual(itemStack, playerEntity, n) : casinoRig.hotbarVisual(itemStack, playerEntity, n);
    }

    public static ItemStack heldNameVisual(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? AntiInvLeak.heldNameVisual(itemStack) : casinoRig.heldNameVisual(itemStack);
    }

    public static ItemStack selectedItemVisual(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? AntiInvLeak.selectedVisual(itemStack) : casinoRig.selectedItemVisual(itemStack);
    }

    public static Integer hotbarSelection() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : Integer.valueOf(casinoRig.hotbarSelection());
    }

    public static boolean swapFreezing() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.swapFreezing();
    }

    public static boolean hotbarBobAllowed(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null || casinoRig.hotbarBobAllowed(itemStack);
    }

    public static boolean dealBobAllowed(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null || casinoRig.dealBobAllowed(itemStack);
    }

    public static String countText(ItemStack itemStack, String string) {
        int n;
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            string = casinoRig.overlayText(itemStack, string);
        } else if (AntiInvLeak.masksCounts()) {
            return "";
        }
        if ((n = itemStack.getCount()) > 1) {
            string = String.valueOf(n);
        }
        return string;
    }

    public static ItemStack inventorySlotVisual(Slot slot, ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? AntiInvLeak.inventorySlotVisual(slot, itemStack) : casinoRig.inventorySlotVisual(slot, itemStack);
    }

    public static ItemStack containerCardVisual(Slot slot) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.containerCardVisual(slot);
    }

    public static ItemStack slotOverride(ScreenHandler screenHandler, Slot slot) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.slotOverride(screenHandler, slot);
    }

    public static int protectedRodSlot() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? -1 : casinoRig.protectedRodSlot();
    }

    public static void addRodPhantom(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.addRodPhantom(itemStack);
        }
    }

    public static boolean hidesCursor(ScreenHandler screenHandler) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.hidesCursor(screenHandler);
    }

    public static ItemStack carriedVisual(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? itemStack : casinoRig.carriedVisual(itemStack);
    }

    public static ItemStack tooltipProjection(ScreenHandler screenHandler, Slot slot) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.tooltipProjection(screenHandler, slot);
    }

    public static ItemStack tooltipVisual(ScreenHandler screenHandler, Slot slot, ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.tooltipVisual(screenHandler, slot, itemStack);
    }

    public static boolean screenClose(HandledScreen<?> handledScreen) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.screenClose(handledScreen);
    }

    public static void containerInit(ScreenHandler screenHandler) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.containerInit(screenHandler);
        }
    }

    public static boolean openInventory() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.openInventory();
    }

    public static boolean slotClick(ScreenHandler screenHandler, Slot slot, SlotActionType slotActionType) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.slotClick(screenHandler, slot, slotActionType);
    }

    public static void cloneSlot(ScreenHandler screenHandler, Slot slot, SlotActionType slotActionType) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.cloneSlot(screenHandler, slot, slotActionType);
        }
    }

    public static boolean containerInput(int n, int n2, int n3, SlotActionType slotActionType, PlayerEntity playerEntity) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.containerInput(n, n2, n3, slotActionType, playerEntity);
    }

    public static void afterContainerInput() {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.afterContainerInput();
        }
    }

    public static Integer clickRevision(ScreenHandler screenHandler) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : Integer.valueOf(casinoRig.clickRevision(screenHandler));
    }

    public static int selectSlot(int n) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? n : casinoRig.selectSlot(n);
    }

    public static int rodRedirect(int n) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? -1 : casinoRig.rodRedirect(n);
    }

    public static void preferHeld() {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.preferHeld();
        }
    }

    public static void manualCardDrop(int n) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.manualCardDrop(n);
        }
    }

    public static boolean blocksDrop() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.blocksDrop();
    }

    public static boolean blocksCardDrop(boolean bl) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.blocksCardDrop(bl);
    }

    public static boolean dropArrow(boolean bl) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.dropArrow(bl);
    }

    public static boolean swapHands() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.swapHands();
    }

    public static void closeCursor() {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.closeCursor();
        }
    }

    public static ActionResult useItem(PlayerEntity playerEntity, Hand hand) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.useItem(playerEntity, hand);
    }

    public static ActionResult useItemOn(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.useItemOn(clientPlayerEntity, hand, blockHitResult);
    }

    public static boolean gateUse() {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.gateUse();
    }

    public static ActionResult interact(PlayerEntity playerEntity, Entity entity, Hand hand) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? null : casinoRig.interact(playerEntity, entity, hand);
    }

    public static void afterInteract(Entity entity, Hand hand, ActionResult actionResult) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.afterInteract(entity, hand, actionResult);
        }
    }

    public static boolean deniesEntityUse(Hand hand) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.deniesEntityUse(hand);
    }

    public static boolean attack(PlayerEntity playerEntity, Entity entity) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.attack(playerEntity, entity);
    }

    public static EntityHitResult armorHit(EntityHitResult entityHitResult) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? entityHitResult : casinoRig.armorHit(entityHitResult);
    }

    public static float openingYaw(ClientPlayerEntity clientPlayerEntity) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? clientPlayerEntity.getYaw() : casinoRig.openingYaw(clientPlayerEntity);
    }

    public static float openingPitch(ClientPlayerEntity clientPlayerEntity) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig == null ? clientPlayerEntity.getPitch() : casinoRig.openingPitch(clientPlayerEntity);
    }

    public static void afterMovement(ClientPlayerEntity clientPlayerEntity) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.afterMovement(clientPlayerEntity);
        }
    }

    public static void levelEvent(WorldEventS2CPacket worldEventS2CPacket) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.levelEvent(worldEventS2CPacket);
        }
    }

    public static void blockUpdate(BlockPos blockPos, BlockState blockState) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.blockUpdate(blockPos, blockState);
        }
    }

    public static void sectionUpdate(ChunkDeltaUpdateS2CPacket chunkDeltaUpdateS2CPacket) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.sectionUpdate(chunkDeltaUpdateS2CPacket);
        }
    }

    public static void serverClose(int n) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.serverClose(n);
        }
    }

    public static void containerContent(InventoryS2CPacket inventoryS2CPacket) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.containerContent(inventoryS2CPacket);
        }
    }

    public static void serverCursor(ItemStack itemStack) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.serverCursor(itemStack);
        }
    }

    public static void playerInventorySlot(SetPlayerInventoryS2CPacket setPlayerInventoryS2CPacket) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.playerInventorySlot(setPlayerInventoryS2CPacket);
        }
    }

    public static void containerSlot(ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.containerSlot(screenHandlerSlotUpdateS2CPacket);
        }
    }

    public static void takeItemEntity(ItemPickupAnimationS2CPacket itemPickupAnimationS2CPacket) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.takeItemEntity(itemPickupAnimationS2CPacket);
        }
    }

    public static boolean muteSound(PlaySoundS2CPacket playSoundS2CPacket) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.muteSound(playSoundS2CPacket);
    }

    public static void screenOpened() {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.screenOpened();
        }
    }

    public static void blockChangedAck(int n) {
        CasinoRig casinoRig = RigHooks.n();
        if (casinoRig != null) {
            casinoRig.blockChangedAck(n);
        }
    }

    public static boolean suppressOpenScreen(OpenScreenS2CPacket openScreenS2CPacket) {
        CasinoRig casinoRig = RigHooks.n();
        return casinoRig != null && casinoRig.suppressOpenScreen(openScreenS2CPacket);
    }
}

