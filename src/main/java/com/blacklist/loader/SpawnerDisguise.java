/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.ItemEntity
 *  net.minecraft.screen.ScreenHandler
 *  net.minecraft.screen.slot.SlotActionType
 *  net.minecraft.screen.slot.Slot
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.text.Text
 *  net.minecraft.block.entity.MobSpawnerBlockEntity
 *  net.minecraft.block.BlockState
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.sound.SoundEvent
 *  net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.loader;

import com.blacklist.spawner.PileSound;
import com.blacklist.spawner.SpawnerKind;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import net.minecraft.util.Hand;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.client.gui.screen.Screen;

public interface SpawnerDisguise
extends AutoCloseable {
    public void enable();

    public void tick(MinecraftClient var1);

    public void release();

    public boolean active();

    public BlockState terrainState(BlockPos var1, BlockState var2);

    public BlockState terrainState(long var1, BlockState var3);

    public BlockState worldState(BlockPos var1, BlockState var2);

    public MobSpawnerBlockEntity fakeBlockEntity(World var1, BlockPos var2);

    public Collection<MobSpawnerBlockEntity> fakeBlockEntities(World var1);

    public Collection<MobSpawnerBlockEntity> fakeBlockEntitiesNear(World var1, Vec3d var2, int var3);

    public void recordRenderWork(int var1, int var2);

    public boolean rendersSpawner(BlockPos var1);

    public void chunkLoaded(WorldChunk var1, Collection<BlockPos> var2);

    public void predictPlacement(BlockPos var1, BlockState var2);

    public void trackWorldState(BlockPos var1, BlockState var2);

    public PileSound pileSound(BlockPos var1, SoundEvent var2, float var3, float var4);

    public BlockState miningState(World var1, BlockPos var2, BlockState var3);

    public ItemStack displayStack(ItemStack var1);

    public ItemStack modelStack(ItemStack var1);

    public boolean spoofs(ItemStack var1);

    public Text spawnerName(ItemStack var1);

    public boolean showsGlint();

    public List<Text> spoofedLore(ItemStack var1, boolean var2, boolean var3);

    public boolean spoofsContainerWorth(ItemStack var1);

    public List<Text> containerWorthTooltip(ItemStack var1, boolean var2);

    public long itemWorth(ItemStack var1);

    public Text preciseWorthLore(long var1);

    public boolean auctionHouseItem(ItemStack var1);

    public boolean sellButton(ItemStack var1);

    public long sellValue();

    public void showSellFeedback(long var1);

    public ItemStack observeDisplayCopy(ItemStack var1, ItemStack var2);

    public boolean suppressesGroundItem(ItemEntity var1);

    public boolean hidesItemDrop(ItemEntity var1);

    public void protectRealDrop(ItemEntity var1);

    public void expectRealPickup(ItemStack var1, int var2);

    public boolean visualInventory();

    public void selectVisual(int var1);

    public int visualSelected(int var1);

    public int actualSlot(int var1);

    public ItemStack previewStack(int var1, ItemStack var2);

    public Slot displaySlot(ScreenHandler var1, Slot var2);

    public Slot inputSlot(ScreenHandler var1, Slot var2, Set<Slot> var3);

    public boolean blockedSlot(Slot var1);

    public boolean cardSwapActive();

    public Slot unwrapCreativeSlot(Slot var1);

    public boolean isDisplaySlot(Slot var1);

    public void swapWithVisualHotbar(ScreenHandler var1, Slot var2, int var3);

    public void pin(Slot var1);

    public boolean reservedSlot(int var1);

    public boolean transactionBusy();

    public boolean pickupSurplus(ScreenHandler var1, Slot var2, int var3);

    public boolean collectTouchesReservation(ItemStack var1);

    public boolean allowInput(int var1, int var2, int var3, SlotActionType var4);

    public boolean allowInput(ScreenHandler var1, int var2, int var3, SlotActionType var4);

    public void withRevealedInventory(Runnable var1);

    public void noteBoneQuickMove(Slot var1);

    public void keepBoneSlotVisible(int var1);

    public void noteBonePlacement(ScreenHandler var1, Slot var2);

    public void afterInventoryPacket();

    public boolean keepsPlacementHand(Hand var1);

    public boolean isMinedSpawner(BlockPos var1);

    public boolean isPlacementPending(BlockPos var1);

    public boolean attackBlock(BlockPos var1);

    public boolean miningProgress(BlockPos var1, Direction var2);

    public boolean addToPile(BlockPos var1, ItemStack var2, int var3, boolean var4);

    public void openSpawnerGui(BlockPos var1);

    public void showStackingPreview(BlockPos var1);

    public SpawnerKind backingKind(Item var1);

    public void protectRealPlacement(BlockPos var1);

    public void preparePlacement(BlockPos var1, ItemStack var2, int var3, boolean var4);

    public void finishPredictedPlacements();

    public void noteSinglePlacement(Hand var1);

    public void notePredictedBreak(BlockPos var1);

    public boolean ownsScreen(Screen var1);

    public void sellScreenClosed(Text var1, ScreenHandler var2);

    public void observeChat(Text var1);

    public boolean hidesServerFeedback(Text var1, boolean var2);

    public boolean opensSilentShop(OpenScreenS2CPacket var1);

    public boolean quietShop();

    @Override
    public void close();
}

