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
 *  net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen$CreativeSlot
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.spawner;

import com.blacklist.loader.SpawnerDisguise;
import com.blacklist.module.modules.player.FakeSpawner;
import com.blacklist.spawner.PileSound;
import com.blacklist.spawner.RealItemProtection;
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
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.network.ClientPlayerEntity;

public final class SpawnerHooks {
    private SpawnerHooks() {
    }

    private static SpawnerDisguise G() {
        return FakeSpawner.hooked();
    }

    public static boolean active() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.active();
    }

    public static BlockState terrainState(BlockPos blockPos, BlockState blockState) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? blockState : spawnerDisguise.terrainState(blockPos, blockState);
    }

    public static BlockState terrainState(long l, BlockState blockState) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? blockState : spawnerDisguise.terrainState(l, blockState);
    }

    public static BlockState worldState(BlockPos blockPos, BlockState blockState) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? blockState : spawnerDisguise.worldState(blockPos, blockState);
    }

    public static MobSpawnerBlockEntity fakeBlockEntity(World world, BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? null : spawnerDisguise.fakeBlockEntity(world, blockPos);
    }

    public static Collection<MobSpawnerBlockEntity> fakeBlockEntities(World world) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? List.of() : spawnerDisguise.fakeBlockEntities(world);
    }

    public static Collection<MobSpawnerBlockEntity> fakeBlockEntitiesNear(World world, Vec3d vec3d, int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? List.of() : spawnerDisguise.fakeBlockEntitiesNear(world, vec3d, n);
    }

    public static void recordRenderWork(int n, int n2) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.recordRenderWork(n, n2);
        }
    }

    public static boolean rendersSpawner(BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.rendersSpawner(blockPos);
    }

    public static void chunkLoaded(WorldChunk worldChunk, Collection<BlockPos> collection) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.chunkLoaded(worldChunk, collection);
        }
    }

    public static void predictPlacement(BlockPos blockPos, BlockState blockState) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.predictPlacement(blockPos, blockState);
        }
    }

    public static void trackWorldState(BlockPos blockPos, BlockState blockState) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.trackWorldState(blockPos, blockState);
        }
    }

    public static PileSound pileSound(BlockPos blockPos, SoundEvent soundEvent, float f, float f2) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? null : spawnerDisguise.pileSound(blockPos, soundEvent, f, f2);
    }

    public static BlockState miningState(World world, BlockPos blockPos, BlockState blockState) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? blockState : spawnerDisguise.miningState(world, blockPos, blockState);
    }

    public static ItemStack displayStack(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? itemStack : spawnerDisguise.displayStack(itemStack);
    }

    public static ItemStack modelStack(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? itemStack : spawnerDisguise.modelStack(itemStack);
    }

    public static boolean spoofs(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.spoofs(itemStack);
    }

    public static Text spawnerName(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? Text.empty() : spawnerDisguise.spawnerName(itemStack);
    }

    public static boolean showsGlint() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.showsGlint();
    }

    public static List<Text> spoofedLore(ItemStack itemStack, boolean bl, boolean bl2) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? List.of() : spawnerDisguise.spoofedLore(itemStack, bl, bl2);
    }

    public static boolean spoofsContainerWorth(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.spoofsContainerWorth(itemStack);
    }

    public static List<Text> containerWorthTooltip(ItemStack itemStack, boolean bl) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? List.of() : spawnerDisguise.containerWorthTooltip(itemStack, bl);
    }

    public static long itemWorth(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? 0L : spawnerDisguise.itemWorth(itemStack);
    }

    public static Text preciseWorthLore(long l) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? Text.empty() : spawnerDisguise.preciseWorthLore(l);
    }

    public static boolean auctionHouseItem(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? RealItemProtection.isProtected(itemStack) : spawnerDisguise.auctionHouseItem(itemStack);
    }

    public static boolean sellButton(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.sellButton(itemStack);
    }

    public static long sellValue() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? 0L : spawnerDisguise.sellValue();
    }

    public static void showSellFeedback(long l) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.showSellFeedback(l);
        }
    }

    public static ItemStack observeDisplayCopy(ItemStack itemStack, ItemStack itemStack2) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? itemStack2 : spawnerDisguise.observeDisplayCopy(itemStack, itemStack2);
    }

    public static boolean suppressesGroundItem(ItemEntity itemEntity) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.suppressesGroundItem(itemEntity);
    }

    public static boolean hidesItemDrop(ItemEntity itemEntity) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.hidesItemDrop(itemEntity);
    }

    public static void protectRealDrop(ItemEntity itemEntity) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.protectRealDrop(itemEntity);
        }
    }

    public static void expectRealPickup(ItemStack itemStack, int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.expectRealPickup(itemStack, n);
        }
    }

    public static boolean visualInventory() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.visualInventory();
    }

    public static void selectVisual(int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.selectVisual(n);
            return;
        }
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity != null) {
            clientPlayerEntity.getInventory().setSelectedSlot(n);
        }
    }

    public static int visualSelected(int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? n : spawnerDisguise.visualSelected(n);
    }

    public static int actualSlot(int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? n : spawnerDisguise.actualSlot(n);
    }

    public static ItemStack previewStack(int n, ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? itemStack : spawnerDisguise.previewStack(n, itemStack);
    }

    public static Slot displaySlot(ScreenHandler screenHandler, Slot slot) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? slot : spawnerDisguise.displaySlot(screenHandler, slot);
    }

    public static Slot inputSlot(ScreenHandler screenHandler, Slot slot, Set<Slot> set) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? slot : spawnerDisguise.inputSlot(screenHandler, slot, set);
    }

    public static boolean blockedSlot(Slot slot) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.blockedSlot(slot);
    }

    public static boolean cardSwapActive() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.cardSwapActive();
    }

    public static Slot unwrapCreativeSlot(Slot slot) {
        Slot slot2;
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            return spawnerDisguise.unwrapCreativeSlot(slot);
        }
        if (slot instanceof CreativeInventoryScreen.CreativeSlot) {
            CreativeInventoryScreen.CreativeSlot creativeSlot = (CreativeInventoryScreen.CreativeSlot)slot;
            slot2 = creativeSlot.slot;
        } else {
            slot2 = slot;
        }
        return slot2;
    }

    public static boolean isDisplaySlot(Slot slot) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.isDisplaySlot(slot);
    }

    public static void swapWithVisualHotbar(ScreenHandler screenHandler, Slot slot, int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.swapWithVisualHotbar(screenHandler, slot, n);
        }
    }

    public static void pin(Slot slot) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.pin(slot);
        }
    }

    public static boolean reservedSlot(int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.reservedSlot(n);
    }

    public static boolean transactionBusy() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.transactionBusy();
    }

    public static boolean pickupSurplus(ScreenHandler screenHandler, Slot slot, int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.pickupSurplus(screenHandler, slot, n);
    }

    public static boolean collectTouchesReservation(ItemStack itemStack) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.collectTouchesReservation(itemStack);
    }

    public static boolean allowInput(int n, int n2, int n3, SlotActionType slotActionType) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null || spawnerDisguise.allowInput(n, n2, n3, slotActionType);
    }

    public static boolean allowInput(ScreenHandler screenHandler, int n, int n2, SlotActionType slotActionType) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null || spawnerDisguise.allowInput(screenHandler, n, n2, slotActionType);
    }

    public static void withRevealedInventory(Runnable runnable) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise == null) {
            runnable.run();
        } else {
            spawnerDisguise.withRevealedInventory(runnable);
        }
    }

    public static void noteBoneQuickMove(Slot slot) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.noteBoneQuickMove(slot);
        }
    }

    public static void keepBoneSlotVisible(int n) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.keepBoneSlotVisible(n);
        }
    }

    public static void noteBonePlacement(ScreenHandler screenHandler, Slot slot) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.noteBonePlacement(screenHandler, slot);
        }
    }

    public static void afterInventoryPacket() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.afterInventoryPacket();
        }
    }

    public static boolean keepsPlacementHand(Hand hand) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.keepsPlacementHand(hand);
    }

    public static boolean isMinedSpawner(BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.isMinedSpawner(blockPos);
    }

    public static boolean isPlacementPending(BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.isPlacementPending(blockPos);
    }

    public static boolean attackBlock(BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.attackBlock(blockPos);
    }

    public static boolean miningProgress(BlockPos blockPos, Direction direction) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.miningProgress(blockPos, direction);
    }

    public static boolean addToPile(BlockPos blockPos, ItemStack itemStack, int n, boolean bl) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.addToPile(blockPos, itemStack, n, bl);
    }

    public static void openSpawnerGui(BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.openSpawnerGui(blockPos);
        }
    }

    public static void showStackingPreview(BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.showStackingPreview(blockPos);
        }
    }

    public static SpawnerKind backingKind(Item item) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise == null ? null : spawnerDisguise.backingKind(item);
    }

    public static void protectRealPlacement(BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.protectRealPlacement(blockPos);
        }
    }

    public static void preparePlacement(BlockPos blockPos, ItemStack itemStack, int n, boolean bl) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.preparePlacement(blockPos, itemStack, n, bl);
        }
    }

    public static void finishPredictedPlacements() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.finishPredictedPlacements();
        }
    }

    public static void noteSinglePlacement(Hand hand) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.noteSinglePlacement(hand);
        }
    }

    public static void notePredictedBreak(BlockPos blockPos) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.notePredictedBreak(blockPos);
        }
    }

    public static boolean ownsScreen(Screen screen) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.ownsScreen(screen);
    }

    public static void sellScreenClosed(Text text, ScreenHandler screenHandler) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.sellScreenClosed(text, screenHandler);
        }
    }

    public static void observeChat(Text text) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        if (spawnerDisguise != null) {
            spawnerDisguise.observeChat(text);
        }
    }

    public static boolean hidesServerFeedback(Text text, boolean bl) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.hidesServerFeedback(text, bl);
    }

    public static boolean opensSilentShop(OpenScreenS2CPacket openScreenS2CPacket) {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.opensSilentShop(openScreenS2CPacket);
    }

    public static boolean quietShop() {
        SpawnerDisguise spawnerDisguise = SpawnerHooks.G();
        return spawnerDisguise != null && spawnerDisguise.quietShop();
    }
}

