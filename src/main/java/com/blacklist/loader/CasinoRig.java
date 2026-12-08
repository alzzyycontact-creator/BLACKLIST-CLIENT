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
package com.blacklist.loader;

import com.blacklist.rig.HeldMapRendererAccess;
import com.blacklist.rig.RigMode;
import com.blacklist.rig.RigTable;
import java.util.List;
import java.util.function.Consumer;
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

public interface CasinoRig
extends AutoCloseable {
    public void init();

    public void addListener(Consumer<RigMode> var1);

    public void select(RigMode var1);

    public void release();

    public void panic();

    public RigMode active();

    public boolean suspended();

    public void tick(MinecraftClient var1);

    public void drain();

    public boolean inventoryOwned();

    public void endTick(MinecraftClient var1);

    public void save();

    public void stopping();

    public String targetLabel(RigMode var1);

    public String fromHand(RigMode var1);

    public String assignTargeted(RigTable var1);

    public String assign(BlockPos var1, RigTable var2);

    public String unassign(BlockPos var1);

    public String unassignTargeted();

    public int assignedCount(RigTable var1);

    public List<BlockPos> assignedPositions(RigTable var1);

    public void resetTables();

    public ItemStack[] standArmor(ArmorStandEntity var1);

    public ItemStack[] playerArmor();

    public ItemStack entityCardVisual(Entity var1, ItemStack var2);

    public ItemStack itemEntityVisual(ItemEntity var1, ItemStack var2);

    public ItemStack livingVisual(LivingEntity var1, ItemStack var2);

    public ItemStack nonLivingVisual(Entity var1, ItemStack var2);

    public ItemStack frameVisual(ItemFrameEntity var1);

    public void frameItemChanged(ItemFrameEntity var1);

    public void beforeHandsDraw(HeldMapRendererAccess var1, ItemStack var2);

    public ItemStack heldVisual(ItemStack var1);

    public ItemStack guiVisual(ItemStack var1);

    public ItemStack hotbarVisual(ItemStack var1, PlayerEntity var2, int var3);

    public ItemStack heldNameVisual(ItemStack var1);

    public ItemStack selectedItemVisual(ItemStack var1);

    public int hotbarSelection();

    public boolean swapFreezing();

    public boolean hotbarBobAllowed(ItemStack var1);

    public boolean dealBobAllowed(ItemStack var1);

    public String overlayText(ItemStack var1, String var2);

    public ItemStack inventorySlotVisual(Slot var1, ItemStack var2);

    public ItemStack containerCardVisual(Slot var1);

    public ItemStack slotOverride(ScreenHandler var1, Slot var2);

    public int protectedRodSlot();

    public void addRodPhantom(ItemStack var1);

    public boolean hidesCursor(ScreenHandler var1);

    public ItemStack carriedVisual(ItemStack var1);

    public ItemStack tooltipProjection(ScreenHandler var1, Slot var2);

    public ItemStack tooltipVisual(ScreenHandler var1, Slot var2, ItemStack var3);

    public boolean screenClose(HandledScreen<?> var1);

    public void containerInit(ScreenHandler var1);

    public boolean openInventory();

    public boolean slotClick(ScreenHandler var1, Slot var2, SlotActionType var3);

    public void cloneSlot(ScreenHandler var1, Slot var2, SlotActionType var3);

    public boolean containerInput(int var1, int var2, int var3, SlotActionType var4, PlayerEntity var5);

    public void afterContainerInput();

    public int clickRevision(ScreenHandler var1);

    public int selectSlot(int var1);

    public int rodRedirect(int var1);

    public void preferHeld();

    public void manualCardDrop(int var1);

    public boolean blocksDrop();

    public boolean blocksCardDrop(boolean var1);

    public boolean dropArrow(boolean var1);

    public boolean swapHands();

    public void closeCursor();

    public ActionResult useItem(PlayerEntity var1, Hand var2);

    public ActionResult useItemOn(ClientPlayerEntity var1, Hand var2, BlockHitResult var3);

    public boolean gateUse();

    public ActionResult interact(PlayerEntity var1, Entity var2, Hand var3);

    public void afterInteract(Entity var1, Hand var2, ActionResult var3);

    public boolean deniesEntityUse(Hand var1);

    public boolean attack(PlayerEntity var1, Entity var2);

    public EntityHitResult armorHit(EntityHitResult var1);

    public float openingYaw(ClientPlayerEntity var1);

    public float openingPitch(ClientPlayerEntity var1);

    public void afterMovement(ClientPlayerEntity var1);

    public void levelEvent(WorldEventS2CPacket var1);

    public void blockUpdate(BlockPos var1, BlockState var2);

    public void sectionUpdate(ChunkDeltaUpdateS2CPacket var1);

    public void serverClose(int var1);

    public void containerContent(InventoryS2CPacket var1);

    public void serverCursor(ItemStack var1);

    public void playerInventorySlot(SetPlayerInventoryS2CPacket var1);

    public void containerSlot(ScreenHandlerSlotUpdateS2CPacket var1);

    public void takeItemEntity(ItemPickupAnimationS2CPacket var1);

    public boolean muteSound(PlaySoundS2CPacket var1);

    public void screenOpened();

    public void blockChangedAck(int var1);

    public boolean suppressOpenScreen(OpenScreenS2CPacket var1);

    @Override
    public void close();
}

