/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.SpawnerDisguise
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.spawner.PileSound
 *  com.blacklist.spawner.SpawnerKind
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.SpawnerDisguise;
import com.blacklist.loader.features.donut.a;
import com.blacklist.loader.features.donut.b;
import com.blacklist.loader.features.donut.l2;
import com.blacklist.loader.features.donut.l8;
import com.blacklist.loader.features.donut.la;
import com.blacklist.loader.features.donut.lf;
import com.blacklist.loader.features.donut.lu;
import com.blacklist.loader.features.donut.m9;
import com.blacklist.loader.features.donut.ma;
import com.blacklist.loader.features.donut.mc;
import com.blacklist.loader.features.donut.w;
import com.blacklist.loader.features.donut.x;
import com.blacklist.render.BlacklistLog;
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

public final class f
implements SpawnerDisguise {
    private static ma A() {
        return ma.Q();
    }

    public void enable() {
        f.A().l();
    }

    public void tick(MinecraftClient minecraftClient) {
        la.s();
        f.A().l();
        w.tick(minecraftClient);
        a.tick();
        x.s();
        l2.tick();
        l8.tick();
        lf.x().tick();
    }

    public void release() {
        w.J();
        f.A().reset();
        x.reset();
        l8.reset();
        l2.reset();
    }

    public boolean active() {
        return f.A().K();
    }

    public BlockState terrainState(BlockPos blockPos, BlockState blockState) {
        return f.A().r(blockPos, f.A().U(blockPos, blockState));
    }

    public BlockState terrainState(long l5, BlockState blockState) {
        ma ma2 = f.A();
        return ma2.O(l5, ma2.b(l5, blockState));
    }

    public BlockState worldState(BlockPos blockPos, BlockState blockState) {
        return f.A().U(blockPos, blockState);
    }

    public MobSpawnerBlockEntity fakeBlockEntity(World world, BlockPos blockPos) {
        return f.A().R(world, blockPos);
    }

    public Collection<MobSpawnerBlockEntity> fakeBlockEntities(World world) {
        return f.A().z(world);
    }

    public Collection<MobSpawnerBlockEntity> fakeBlockEntitiesNear(World world, Vec3d vec3d, int n2) {
        return f.A().k(world, vec3d, n2);
    }

    public void recordRenderWork(int n2, int n3) {
        f.A().recordRenderWork(n2, n3);
    }

    public boolean rendersSpawner(BlockPos blockPos) {
        return f.A().u(blockPos);
    }

    public void chunkLoaded(WorldChunk worldChunk, Collection<BlockPos> collection) {
        f.A().Y(worldChunk, collection);
    }

    public void predictPlacement(BlockPos blockPos, BlockState blockState) {
        f.A().predictPlacement(blockPos, blockState);
    }

    public void trackWorldState(BlockPos blockPos, BlockState blockState) {
        f.A().trackWorldState(blockPos, blockState);
    }

    public PileSound pileSound(BlockPos blockPos, SoundEvent soundEvent, float f2, float f3) {
        ma.n n2 = f.A().c(blockPos, soundEvent, f2, f3);
        return n2 == null ? null : new PileSound(n2.q(), n2.Y(), n2.n());
    }

    public BlockState miningState(World world, BlockPos blockPos, BlockState blockState) {
        return f.A().miningState(world, blockPos, blockState);
    }

    public ItemStack displayStack(ItemStack itemStack) {
        return f.A().r(itemStack);
    }

    public ItemStack modelStack(ItemStack itemStack) {
        return lu.h(itemStack);
    }

    public boolean spoofs(ItemStack itemStack) {
        return f.A().F(itemStack);
    }

    public Text spawnerName(ItemStack itemStack) {
        return f.A().S(itemStack);
    }

    public boolean showsGlint() {
        return f.A().y();
    }

    public List<Text> spoofedLore(ItemStack itemStack, boolean bl, boolean bl2) {
        return f.A().u(itemStack, bl, bl2);
    }

    public boolean spoofsContainerWorth(ItemStack itemStack) {
        return f.A().k(itemStack);
    }

    public List<Text> containerWorthTooltip(ItemStack itemStack, boolean bl) {
        return f.A().m(itemStack, bl);
    }

    public long itemWorth(ItemStack itemStack) {
        return f.A().L(itemStack);
    }

    public Text preciseWorthLore(long l5) {
        return f.A().x(l5);
    }

    public boolean auctionHouseItem(ItemStack itemStack) {
        return lu.r(itemStack);
    }

    public boolean sellButton(ItemStack itemStack) {
        return lu.Y(itemStack);
    }

    public long sellValue() {
        return lu.I();
    }

    public void showSellFeedback(long l5) {
        l2.I(l5);
    }

    public ItemStack observeDisplayCopy(ItemStack itemStack, ItemStack itemStack2) {
        return f.A().observeDisplayCopy(itemStack, itemStack2);
    }

    public boolean suppressesGroundItem(ItemEntity itemEntity) {
        return f.A().C(itemEntity);
    }

    public boolean hidesItemDrop(ItemEntity itemEntity) {
        return f.A().P(itemEntity);
    }

    public void protectRealDrop(ItemEntity itemEntity) {
        a.M(itemEntity);
    }

    public void expectRealPickup(ItemStack itemStack, int n2) {
        la.expectRealPickup(itemStack, n2);
    }

    public boolean visualInventory() {
        return x.active();
    }

    public void selectVisual(int n2) {
        x.T(n2);
    }

    public int visualSelected(int n2) {
        return x.visualSelected(n2);
    }

    public int actualSlot(int n2) {
        return x.k(n2);
    }

    public ItemStack previewStack(int n2, ItemStack itemStack) {
        return x.F(n2, itemStack);
    }

    public Slot displaySlot(ScreenHandler screenHandler, Slot slot) {
        return x.displaySlot(screenHandler, slot);
    }

    public Slot inputSlot(ScreenHandler screenHandler, Slot slot, Set<Slot> set) {
        return x.inputSlot(screenHandler, slot, set);
    }

    public boolean blockedSlot(Slot slot) {
        return x.B(slot);
    }

    public boolean cardSwapActive() {
        return x.cardSwapActive();
    }

    public Slot unwrapCreativeSlot(Slot slot) {
        return x.unwrapCreativeSlot(slot);
    }

    public boolean isDisplaySlot(Slot slot) {
        return slot instanceof x.v;
    }

    public void swapWithVisualHotbar(ScreenHandler screenHandler, Slot slot, int n2) {
        x.swapWithVisualHotbar(screenHandler, slot, n2);
    }

    public void pin(Slot slot) {
        x.pin(slot);
    }

    public boolean reservedSlot(int n2) {
        return f.A().J(n2);
    }

    public boolean transactionBusy() {
        return m9.a();
    }

    public boolean pickupSurplus(ScreenHandler screenHandler, Slot slot, int n2) {
        return f.A().S(screenHandler, slot, n2);
    }

    public boolean collectTouchesReservation(ItemStack itemStack) {
        return f.A().collectTouchesReservation(itemStack);
    }

    public boolean allowInput(int n2, int n3, int n4, SlotActionType slotActionType) {
        return f.A().G(n2, n3, n4, slotActionType);
    }

    public boolean allowInput(ScreenHandler screenHandler, int n2, int n3, SlotActionType slotActionType) {
        return f.A().s(screenHandler, n2, n3, slotActionType);
    }

    public void withRevealedInventory(Runnable runnable) {
        f.A().withRevealedInventory(runnable);
    }

    public void noteBoneQuickMove(Slot slot) {
        f.A().h(slot);
    }

    public void keepBoneSlotVisible(int n2) {
        f.A().keepBoneSlotVisible(n2);
    }

    public void noteBonePlacement(ScreenHandler screenHandler, Slot slot) {
        f.A().z(screenHandler, slot);
    }

    public void afterInventoryPacket() {
        f.A().G();
        m9.Y();
        f.A().t();
        w.w();
        la.s();
    }

    public boolean keepsPlacementHand(Hand hand) {
        return f.A().J(hand);
    }

    public boolean isMinedSpawner(BlockPos blockPos) {
        return f.A().isMinedSpawner(blockPos);
    }

    public boolean isPlacementPending(BlockPos blockPos) {
        return f.A().isPlacementPending(blockPos);
    }

    public boolean attackBlock(BlockPos blockPos) {
        return f.A().B(blockPos);
    }

    public boolean miningProgress(BlockPos blockPos, Direction direction) {
        return f.A().k(blockPos, direction);
    }

    public boolean addToPile(BlockPos blockPos, ItemStack itemStack, int n2, boolean bl) {
        return f.A().h(blockPos, itemStack, n2, bl);
    }

    public void openSpawnerGui(BlockPos blockPos) {
        f.A().openSpawnerGui(blockPos);
    }

    public void showStackingPreview(BlockPos blockPos) {
        f.A().showStackingPreview(blockPos);
    }

    public SpawnerKind backingKind(Item item) {
        return f.A().s(item);
    }

    public void protectRealPlacement(BlockPos blockPos) {
        f.A().protectRealPlacement(blockPos);
    }

    public void preparePlacement(BlockPos blockPos, ItemStack itemStack, int n2, boolean bl) {
        f.A().preparePlacement(blockPos, itemStack, n2, bl);
    }

    public void finishPredictedPlacements() {
        f.A().finishPredictedPlacements();
    }

    public void noteSinglePlacement(Hand hand) {
        f.A().noteSinglePlacement(hand);
    }

    public void notePredictedBreak(BlockPos blockPos) {
        f.A().notePredictedBreak(blockPos);
    }

    public boolean ownsScreen(Screen screen) {
        return screen instanceof mc || screen instanceof b;
    }

    public void sellScreenClosed(Text text, ScreenHandler screenHandler) {
        f.A().B(text, screenHandler);
    }

    public void observeChat(Text text) {
        lf.x().observeChat(text);
    }

    public boolean hidesServerFeedback(Text text, boolean bl) {
        return w.r(text, bl) || l2.o(text, bl);
    }

    public boolean opensSilentShop(OpenScreenS2CPacket openScreenS2CPacket) {
        return w.Y(openScreenS2CPacket);
    }

    public boolean quietShop() {
        return w.L();
    }

    public void close() {
        try {
            this.release();
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.error((String)"FakeSpawner", (String)"Disguise cleanup failed at release; saved piles retained", (Throwable)runtimeException);
        }
    }
}

