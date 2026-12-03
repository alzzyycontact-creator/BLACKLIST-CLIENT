/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.CasinoRig
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.rig.HeldMapRendererAccess
 *  com.blacklist.rig.RigMode
 *  com.blacklist.rig.RigTable
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.features.donut.c;
import com.blacklist.loader.features.donut.lo;
import com.blacklist.loader.features.donut.lw;
import com.blacklist.loader.features.donut.m2;
import com.blacklist.loader.features.donut.m7;
import com.blacklist.loader.features.donut.m8;
import com.blacklist.loader.features.donut.m_;
import com.blacklist.loader.features.donut.mb;
import com.blacklist.loader.features.donut.md;
import com.blacklist.loader.features.donut.me;
import com.blacklist.loader.features.donut.mj;
import com.blacklist.loader.features.donut.mk;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.loader.features.donut.mt;
import com.blacklist.loader.features.donut.mv;
import com.blacklist.loader.features.donut.mz;
import com.blacklist.loader.features.donut.o;
import com.blacklist.loader.features.donut.s;
import com.blacklist.render.BlacklistLog;
import com.blacklist.rig.HeldMapRendererAccess;
import com.blacklist.rig.RigMode;
import com.blacklist.rig.RigTable;
import java.lang.reflect.Method;
import java.util.ArrayList;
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
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.block.Blocks;
import net.minecraft.block.AbstractCauldronBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.network.packet.s2c.play.ChunkDeltaUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryS2CPacket;
import net.minecraft.network.packet.s2c.play.ScreenHandlerSlotUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldEventS2CPacket;
import net.minecraft.block.BlockState;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.ComponentsAccess;
import net.minecraft.network.packet.s2c.play.SetPlayerInventoryS2CPacket;

final class lc
implements CasinoRig {
    private static int d;
    private boolean Y;
    private static final Method g;
    private static final double K = 256.0;

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    lc() {
        Class<lc> clazz = lc.class;
        synchronized (lc.class) {
            ++d;
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return;
        }
    }

    private static m7 J() {
        return m7.t();
    }

    public void init() {
        lc.J().init();
    }

    public void addListener(Consumer<RigMode> consumer) {
        lc.J().addListener(consumer);
    }

    public void select(RigMode rigMode) {
        lc.J().select(rigMode);
    }

    public void release() {
        lc.J().release();
    }

    public void panic() {
        lc.J().panic();
    }

    public RigMode active() {
        return lc.J().active();
    }

    public boolean suspended() {
        return lc.J().R();
    }

    public void tick(MinecraftClient minecraftClient) {
        lc.J().tick(minecraftClient);
    }

    public void drain() {
        m7.drain();
    }

    public boolean inventoryOwned() {
        return m7.inventoryOwned();
    }

    public void endTick(MinecraftClient minecraftClient) {
        lc.J().endTick(minecraftClient);
    }

    public void save() {
        lc.J().save();
    }

    public void stopping() {
        if (lc.J().N()) {
            lc.J().save();
        }
    }

    public String targetLabel(RigMode rigMode) {
        return lc.J().targetLabel(rigMode);
    }

    public String fromHand(RigMode rigMode) {
        return lc.J().w((RigMode)rigMode).d;
    }

    private static mp V() {
        return mp.c();
    }

    public String assignTargeted(RigTable rigTable) {
        return lc.V().I(MinecraftClient.getInstance(), rigTable).t();
    }

    public String assign(BlockPos blockPos, RigTable rigTable) {
        mp mp2 = lc.V();
        return mp2.G(mp2.m(MinecraftClient.getInstance(), blockPos), rigTable).t();
    }

    public String unassign(BlockPos blockPos) {
        mp mp2 = lc.V();
        return mp2.P(mp2.m(MinecraftClient.getInstance(), blockPos)).t();
    }

    public String unassignTargeted() {
        return lc.V().F(MinecraftClient.getInstance()).t();
    }

    public int assignedCount(RigTable rigTable) {
        return lc.V().i(rigTable).size();
    }

    public List<BlockPos> assignedPositions(RigTable rigTable) {
        mp mp2 = lc.V();
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        for (String string : mp2.i(rigTable)) {
            arrayList.add(mp2.Q(string));
        }
        return arrayList;
    }

    public void resetTables() {
        lc.V().J();
    }

    public ItemStack[] standArmor(ArmorStandEntity armorStandEntity) {
        return mb.e.i(armorStandEntity);
    }

    public ItemStack[] playerArmor() {
        return mb.e.f(MinecraftClient.getInstance());
    }

    public ItemStack entityCardVisual(Entity entity, ItemStack itemStack) {
        return mk.N(entity, itemStack);
    }

    public ItemStack itemEntityVisual(ItemEntity itemEntity, ItemStack itemStack) {
        itemStack = mk.N(itemEntity, itemStack);
        itemStack = mb.active().N(itemEntity, itemStack);
        itemStack = s.R().f(itemEntity, itemStack);
        ItemStack itemStack2 = mt.j().M(itemStack);
        if (itemStack2 != null) {
            itemStack = itemStack2;
        }
        itemStack = c.q().G(itemEntity, itemStack);
        itemStack = lw.n().s(itemEntity, itemStack);
        itemStack = me.z().y(itemEntity.getId(), itemStack);
        return itemStack;
    }

    public ItemStack livingVisual(LivingEntity livingEntity, ItemStack itemStack) {
        if (livingEntity == MinecraftClient.getInstance().player && !itemStack.isEmpty() && m2.S().Y(itemStack).isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (livingEntity == MinecraftClient.getInstance().player && !itemStack.isEmpty() && mj.z().F(itemStack).isEmpty()) {
            return ItemStack.EMPTY;
        }
        ItemStack itemStack2 = s.R().h(livingEntity, itemStack);
        if (livingEntity == MinecraftClient.getInstance().player) {
            itemStack2 = mb.active().P(itemStack2);
        }
        itemStack2 = c.q().U(livingEntity, itemStack2);
        itemStack2 = lw.n().Q(livingEntity, itemStack2);
        ItemStack itemStack3 = mt.j().M(itemStack2);
        if (itemStack3 != null) {
            itemStack2 = itemStack3;
        }
        return itemStack2;
    }

    public ItemStack nonLivingVisual(Entity entity, ItemStack itemStack6) {
        ComponentsAccess componentsAccess;
        if (entity instanceof ItemEntity) {
            componentsAccess = (ItemEntity)entity;
            itemStack6 = mb.active().N((ItemEntity)componentsAccess, (ItemStack)itemStack6);
            itemStack6 = s.R().f((ItemEntity)componentsAccess, (ItemStack)itemStack6);
            itemStack6 = c.q().G((ItemEntity)componentsAccess, (ItemStack)itemStack6);
            itemStack6 = lw.n().s((ItemEntity)componentsAccess, (ItemStack)itemStack6);
        }
        if ((componentsAccess = mt.j().M((ItemStack)itemStack6)) != null) {
            itemStack6 = componentsAccess;
        }
        return itemStack6;
    }

    public ItemStack frameVisual(ItemFrameEntity itemFrameEntity) {
        return o.frameVisual(itemFrameEntity);
    }

    public void frameItemChanged(ItemFrameEntity itemFrameEntity) {
        o.E(itemFrameEntity);
    }

    public void beforeHandsDraw(HeldMapRendererAccess heldMapRendererAccess, ItemStack itemStack) {
        m_.l(heldMapRendererAccess, itemStack);
    }

    public ItemStack heldVisual(ItemStack itemStack) {
        m7 m72;
        if (itemStack == null || itemStack.isEmpty()) {
            return itemStack;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null) {
            return itemStack;
        }
        mt mt2 = mt.j();
        ItemStack itemStack2 = minecraftClient.player.getMainHandStack();
        ItemStack itemStack3 = itemStack;
        if (mt2.H()) {
            itemStack3 = mt2.B(itemStack2);
        }
        int n2 = mk.p();
        itemStack3 = mt2.h(n2, itemStack3);
        ItemStack itemStack4 = mt2.b(n2);
        if (itemStack4 != null) {
            itemStack3 = itemStack4;
        }
        if ((m72 = m7.t()) != null) {
            itemStack3 = m72.H(itemStack3);
        }
        itemStack3 = s.R().M(n2, itemStack3);
        itemStack3 = me.z().t(n2, itemStack3);
        return itemStack3;
    }

    public ItemStack guiVisual(ItemStack itemStack) {
        return m7.t().H(itemStack);
    }

    private static Method Y() {
        try {
            return Class.forName("com.verz.fakeelytra.client.VisualInventory", false, MinecraftClient.class.getClassLoader()).getMethod("actual", Integer.TYPE);
        }
        catch (LinkageError | ReflectiveOperationException throwable) {
            return null;
        }
    }

    private static int R(int n2) {
        if (g != null) {
            try {
                return (Integer)g.invoke(null, n2);
            }
            catch (LinkageError | ReflectiveOperationException throwable) {
                // empty catch block
            }
        }
        return n2;
    }

    public ItemStack hotbarVisual(ItemStack itemStack, PlayerEntity playerEntity, int n2) {
        ItemStack itemStack2;
        int n3;
        if (!itemStack.isEmpty() && m2.S().Y(itemStack).isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (!itemStack.isEmpty() && mj.z().F(itemStack).isEmpty()) {
            return ItemStack.EMPTY;
        }
        m7 m72 = m7.t();
        if (m72 == null) {
            return itemStack;
        }
        int n4 = n3 = n2 >= 1 && n2 <= 9 ? n2 - 1 : -1;
        if (playerEntity == MinecraftClient.getInstance().player && n3 >= 0) {
            n3 = lc.R(n3);
        }
        if (playerEntity == MinecraftClient.getInstance().player && (itemStack2 = mt.j().b(n3)) != null) {
            return itemStack2;
        }
        itemStack2 = m72.H(itemStack);
        itemStack2 = s.R().M(n3, itemStack2);
        itemStack2 = me.z().t(n3, itemStack2);
        return itemStack2;
    }

    public ItemStack heldNameVisual(ItemStack itemStack) {
        m7 m72 = m7.t();
        if (m72 == null || itemStack == null) {
            return null;
        }
        ItemStack itemStack2 = m72.H(itemStack);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player != null) {
            int n2 = mk.p();
            ItemStack itemStack3 = mt.j().b(n2);
            if (itemStack3 != null) {
                return itemStack3;
            }
            itemStack2 = mb.active().P(itemStack2);
            itemStack2 = s.R().M(n2, itemStack2);
            itemStack2 = me.z().t(n2, itemStack2);
        }
        return itemStack2;
    }

    public ItemStack selectedItemVisual(ItemStack itemStack) {
        return mt.j().h(mk.p(), itemStack);
    }

    public int hotbarSelection() {
        return me.z().t() ? me.z().q() : mk.p();
    }

    public boolean swapFreezing() {
        return mt.j().l();
    }

    public boolean hotbarBobAllowed(ItemStack itemStack) {
        return mt.j().Z(itemStack);
    }

    public boolean dealBobAllowed(ItemStack itemStack) {
        return mt.j().j(itemStack);
    }

    public String overlayText(ItemStack itemStack, String string) {
        return c.q().T(itemStack, string);
    }

    private static boolean Q(ScreenHandler screenHandler, Slot slot) {
        if (slot == null || slot.getIndex() < 0 || slot.getIndex() > 8) {
            return false;
        }
        if (slot.inventory instanceof PlayerInventory) {
            return false;
        }
        if (!(screenHandler instanceof Generic3x3ContainerScreenHandler)) {
            return false;
        }
        mp mp2 = mp.c();
        return mp2.t() == RigTable.ARROW && mp2.A() == screenHandler.syncId;
    }

    public ItemStack inventorySlotVisual(Slot slot, ItemStack itemStack) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || slot.inventory != minecraftClient.player.getInventory()) {
            return itemStack;
        }
        ItemStack itemStack2 = mt.j().b(slot.getIndex());
        if (itemStack2 != null) {
            return itemStack2;
        }
        ItemStack itemStack3 = mj.z().F(itemStack);
        itemStack3 = m2.S().Y(itemStack3);
        itemStack3 = mb.active().P(itemStack3);
        itemStack3 = s.R().M(slot.getIndex(), itemStack3);
        itemStack3 = c.q().X(itemStack3);
        itemStack3 = lw.n().c(itemStack3);
        ItemStack itemStack4 = m8.X().v(slot.getIndex(), itemStack3);
        if (itemStack4 != null) {
            itemStack3 = itemStack4;
        }
        return me.z().t(slot.getIndex(), itemStack3);
    }

    public ItemStack containerCardVisual(Slot slot) {
        return slot.inventory instanceof PlayerInventory ? null : mk.g(slot);
    }

    public ItemStack slotOverride(ScreenHandler screenHandler, Slot slot) {
        ItemStack itemStack;
        ItemStack itemStack2 = mj.z().U(MinecraftClient.getInstance(), screenHandler, slot);
        if (itemStack2 == null) {
            itemStack2 = m2.S().N(MinecraftClient.getInstance(), screenHandler, slot);
        }
        if (itemStack2 == null) {
            itemStack2 = mb.active().n(MinecraftClient.getInstance(), slot);
        }
        if (itemStack2 == null) {
            itemStack2 = s.R().T(MinecraftClient.getInstance(), slot);
        }
        if (itemStack2 == null) {
            itemStack2 = c.q().Z(MinecraftClient.getInstance(), slot);
        }
        if (itemStack2 == null) {
            itemStack2 = lw.n().V(MinecraftClient.getInstance(), slot);
        }
        if (itemStack2 == null && !(slot.inventory instanceof PlayerInventory) && lc.Q(screenHandler, slot) && (itemStack = m8.X().v(MinecraftClient.getInstance(), slot.getIndex(), slot.getStack())) != null) {
            itemStack2 = itemStack;
        }
        return itemStack2;
    }

    public int protectedRodSlot() {
        me me2 = me.z();
        return me2.t() ? me2.o() : -1;
    }

    public void addRodPhantom(ItemStack itemStack) {
        me.z().e(itemStack);
    }

    public boolean hidesCursor(ScreenHandler screenHandler) {
        return mt.j().hidesCursor(screenHandler);
    }

    public ItemStack carriedVisual(ItemStack itemStack) {
        ItemStack itemStack2 = mb.active().P(mk.z(itemStack));
        itemStack2 = s.R().l(itemStack2);
        itemStack2 = m8.X().b(itemStack2);
        return lw.n().c(c.q().S(itemStack2));
    }

    public ItemStack tooltipProjection(ScreenHandler screenHandler, Slot slot) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ItemStack itemStack = mj.z().U(minecraftClient, screenHandler, slot);
        if (itemStack == null) {
            itemStack = m2.S().N(minecraftClient, screenHandler, slot);
        }
        if (itemStack == null) {
            itemStack = mk.g(slot);
        }
        if (itemStack == null) {
            itemStack = mb.active().n(minecraftClient, slot);
        }
        if (itemStack == null) {
            itemStack = s.R().T(minecraftClient, slot);
        }
        if (itemStack == null) {
            itemStack = c.q().Z(minecraftClient, slot);
        }
        if (itemStack == null) {
            itemStack = lw.n().V(minecraftClient, slot);
        }
        if (itemStack == null && slot.inventory == minecraftClient.player.getInventory()) {
            itemStack = mt.j().b(slot.getIndex());
        }
        return itemStack;
    }

    public ItemStack tooltipVisual(ScreenHandler screenHandler, Slot slot, ItemStack itemStack) {
        ItemStack itemStack2 = null;
        if (slot != null) {
            itemStack2 = mb.active().n(MinecraftClient.getInstance(), slot);
            if (itemStack2 == null) {
                itemStack2 = s.R().T(MinecraftClient.getInstance(), slot);
            }
            if (itemStack2 == null) {
                itemStack2 = c.q().Z(MinecraftClient.getInstance(), slot);
            }
            if (itemStack2 == null) {
                itemStack2 = lw.n().V(MinecraftClient.getInstance(), slot);
            }
            if (itemStack2 == null && slot.inventory instanceof PlayerInventory) {
                ItemStack itemStack3 = s.R().M(slot.getIndex(), itemStack);
                itemStack3 = mb.active().P(itemStack3);
                ItemStack itemStack4 = mt.j().M(itemStack3);
                if (itemStack4 != null) {
                    itemStack3 = itemStack4;
                }
                itemStack3 = c.q().X(itemStack3);
                itemStack3 = lw.n().c(itemStack3);
                itemStack3 = me.z().t(slot.getIndex(), itemStack3);
                if (itemStack3 != itemStack) {
                    itemStack2 = itemStack3;
                }
                ItemStack itemStack5 = m8.X().v(slot.getIndex(), itemStack);
                if (itemStack2 == null && itemStack5 != null) {
                    itemStack2 = itemStack5;
                }
            }
            if (itemStack2 == null && lc.Q(screenHandler, slot)) {
                itemStack2 = m8.X().v(MinecraftClient.getInstance(), slot.getIndex(), itemStack);
            }
        }
        return itemStack2;
    }

    public boolean screenClose(HandledScreen<?> handledScreen) {
        m2 m22 = m2.S();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (mj.z().V((ScreenHandler)handledScreen.getScreenHandler())) {
            minecraftClient.setScreen(null);
            return true;
        }
        if (m22.l() && m22.connected() && handledScreen.getScreenHandler() == minecraftClient.player.currentScreenHandler && ((ScreenHandler)handledScreen.getScreenHandler()).getCursorStack().isEmpty()) {
            minecraftClient.setScreen(null);
            return true;
        }
        mt mt2 = mt.j();
        if (mt2.D((ScreenHandler)handledScreen.getScreenHandler())) {
            MinecraftClient.getInstance().setScreen(null);
            return true;
        }
        return mt2.T();
    }

    public void containerInit(ScreenHandler screenHandler) {
        if (screenHandler instanceof Generic3x3ContainerScreenHandler) {
            Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
            lo.F().m();
            mp.c().R(MinecraftClient.getInstance(), generic3x3ContainerScreenHandler);
        }
    }

    public boolean openInventory() {
        m2 m22 = m2.S();
        if (m22.o()) {
            return true;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (m22.connected() && minecraftClient.currentScreen == null && minecraftClient.player != null) {
            minecraftClient.player.closeHandledScreen();
        }
        return false;
    }

    public boolean slotClick(ScreenHandler screenHandler, Slot slot, SlotActionType slotActionType) {
        mt.j().T(screenHandler);
        if (mt.j().k() || mt.j().D(screenHandler)) {
            return true;
        }
        if (slot == null || !(slot.inventory instanceof PlayerInventory)) {
            return false;
        }
        me me2 = me.z();
        if (!me2.t() || slot.getIndex() != me2.o()) {
            return false;
        }
        if (slotActionType == SlotActionType.PICKUP && !me2.O().isEmpty()) {
            me2.S();
        }
        return true;
    }

    public void cloneSlot(ScreenHandler screenHandler, Slot slot, SlotActionType slotActionType) {
        if (slotActionType != SlotActionType.CLONE || slot == null) {
            return;
        }
        m8 m82 = m8.X();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (slot.inventory instanceof PlayerInventory) {
            m82.W(slot.getStack(), m82.v(slot.getIndex(), slot.getStack()));
        } else if (lc.Q(screenHandler, slot)) {
            m82.W(slot.getStack(), m82.v(minecraftClient, slot.getIndex(), slot.getStack()));
        }
    }

    public boolean containerInput(int n2, int n3, int n4, SlotActionType slotActionType, PlayerEntity playerEntity) {
        if (mj.z().H()) {
            return false;
        }
        if (mk.H(n2, n3, n4, slotActionType)) {
            return true;
        }
        mk.I();
        if (o.F(MinecraftClient.getInstance(), n3, n4, slotActionType)) {
            return true;
        }
        if (m2.S().o()) {
            return true;
        }
        if (mj.z().B()) {
            return true;
        }
        if (!(mt.j() instanceof mz) && mt.j().k()) {
            return true;
        }
        if (mt.j().e()) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.player.currentScreenHandler == null) {
            return false;
        }
        if (minecraftClient.player.currentScreenHandler.syncId != n2) {
            return false;
        }
        return mb.active().F(minecraftClient, n2, n3, n4, slotActionType) || s.R().B(minecraftClient, n2, n3, n4, slotActionType) || c.q().Z(minecraftClient, n2, n3, n4, slotActionType) || lw.n().K(minecraftClient, n2, n3, n4, slotActionType);
    }

    public void afterContainerInput() {
        mk.I();
    }

    public int clickRevision(ScreenHandler screenHandler) {
        return mj.z().B(screenHandler, m2.S().t(screenHandler, mt.F().clickRevision(screenHandler)));
    }

    public int selectSlot(int n2) {
        return !me.z().t() ? mk.I(n2) : n2;
    }

    public int rodRedirect(int n2) {
        me me2 = me.z();
        if (!me2.t()) {
            return -1;
        }
        me2.D(n2);
        if (n2 != me2.o()) {
            return -1;
        }
        return (n2 + 8) % 9;
    }

    public void preferHeld() {
        mk.preferHeld();
    }

    public void manualCardDrop(int n2) {
        mt.j().U(n2);
    }

    public boolean blocksDrop() {
        return m2.S().o() || mj.z().B();
    }

    public boolean blocksCardDrop(boolean bl) {
        if (!mk.s(bl)) {
            return true;
        }
        mk.preferHeld();
        return false;
    }

    public boolean dropArrow(boolean bl) {
        return o.O(MinecraftClient.getInstance(), bl);
    }

    public boolean swapHands() {
        return o.J(MinecraftClient.getInstance());
    }

    public void closeCursor() {
        o.m(MinecraftClient.getInstance());
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public ActionResult useItem(PlayerEntity playerEntity, Hand hand) {
        if (o.B(MinecraftClient.getInstance(), hand)) {
            return ActionResult.FAIL;
        }
        if (hand == Hand.field_5808 && !mk.v()) {
            return ActionResult.FAIL;
        }
        if (mt.j().k() || c.q().T(playerEntity.getStackInHand(hand))) {
            return ActionResult.FAIL;
        }
        if (hand != Hand.field_5808) {
            return null;
        }
        me me2 = me.z();
        if (me2.v() || !me2.j()) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        int n2 = me2.o();
        if (n2 < 0 || n2 > 8) {
            return null;
        }
        int n3 = playerEntity.getInventory().getSelectedSlot();
        if (n3 == n2) {
            return null;
        }
        me2.f();
        try {
            minecraftClient.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(n2));
            ActionResult actionResult = minecraftClient.interactionManager.interactItem(playerEntity, hand);
            minecraftClient.getNetworkHandler().sendPacket(new UpdateSelectedSlotC2SPacket(n3));
            ActionResult actionResult2 = actionResult;
            return actionResult2;
        }
        finally {
            me2.T();
        }
    }

    public ActionResult useItemOn(ClientPlayerEntity clientPlayerEntity, Hand hand, BlockHitResult blockHitResult) {
        if (o.B(MinecraftClient.getInstance(), hand)) {
            return ActionResult.FAIL;
        }
        if (mt.j().S()) {
            return null;
        }
        mj.z().N(blockHitResult.getBlockPos());
        if (clientPlayerEntity.getEntityWorld().getBlockState(blockHitResult.getBlockPos()).isOf(Blocks.field_10363)) {
            mj.z().z(blockHitResult.getBlockPos());
        }
        if (c.q().T(clientPlayerEntity.getStackInHand(hand)) && clientPlayerEntity.getEntityWorld().getBlockState(blockHitResult.getBlockPos()).getBlock() instanceof AbstractCauldronBlock) {
            return ActionResult.FAIL;
        }
        if (m2.S().O(MinecraftClient.getInstance(), hand, blockHitResult)) {
            return ActionResult.SUCCESS;
        }
        if (mt.j().k() && !mt.j().h(blockHitResult.getBlockPos()) || !mz.Us().u(blockHitResult.getBlockPos()) || !md.XL().N(blockHitResult.getBlockPos())) {
            return ActionResult.FAIL;
        }
        if (hand != Hand.field_5808) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        m8 m82 = m8.X();
        if (m82.p(minecraftClient, blockHitResult.getBlockPos()) || m82.D(minecraftClient, blockHitResult.getBlockPos())) {
            return ActionResult.SUCCESS;
        }
        return null;
    }

    public boolean gateUse() {
        EntityHitResult entityHitResult;
        HitResult hitResult;
        if (m2.S().W()) {
            return true;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        mj mj2 = mj.z();
        if (mj2.y(minecraftClient) || mj2.C()) {
            return true;
        }
        return minecraftClient.player != null && (hitResult = minecraftClient.crosshairTarget) instanceof EntityHitResult && (entityHitResult = (EntityHitResult)hitResult).getEntity() instanceof ItemFrameEntity && mt.j().f(minecraftClient.player.getMainHandStack());
    }

    public ActionResult interact(PlayerEntity playerEntity, Entity entity, Hand hand) {
        ItemFrameEntity itemFrameEntity;
        mk.preferHeld();
        if (hand == Hand.field_5808 && !mk.v()) {
            return ActionResult.FAIL;
        }
        if (entity instanceof ItemFrameEntity && (itemFrameEntity = (ItemFrameEntity)entity).getHeldItemStack().isEmpty() && hand == Hand.field_5808 && !o.B(MinecraftClient.getInstance(), hand) && o.B(MinecraftClient.getInstance(), Hand.field_5810)) {
            return ActionResult.PASS;
        }
        if (entity instanceof ItemFrameEntity) {
            itemFrameEntity = (ItemFrameEntity)entity;
            if (o.A(MinecraftClient.getInstance(), itemFrameEntity, hand)) {
                return ActionResult.SUCCESS;
            }
        }
        if (entity instanceof ItemFrameEntity && mt.j().f(playerEntity.getMainHandStack())) {
            return ActionResult.FAIL;
        }
        return null;
    }

    public void afterInteract(Entity entity, Hand hand, ActionResult actionResult) {
        if (entity instanceof ItemFrameEntity) {
            ItemFrameEntity itemFrameEntity = (ItemFrameEntity)entity;
            if (hand == Hand.field_5808 && actionResult.isAccepted()) {
                mt.j().S(itemFrameEntity);
            }
        }
    }

    public boolean deniesEntityUse(Hand hand) {
        mk.preferHeld();
        return hand == Hand.field_5808 && !mk.v();
    }

    public boolean attack(PlayerEntity playerEntity, Entity entity) {
        if (entity instanceof ItemFrameEntity) {
            ItemFrameEntity itemFrameEntity = (ItemFrameEntity)entity;
            if (o.i(MinecraftClient.getInstance(), itemFrameEntity)) {
                return true;
            }
        }
        return entity instanceof ItemFrameEntity && mt.j().f(playerEntity.getMainHandStack());
    }

    public EntityHitResult armorHit(EntityHitResult entityHitResult) {
        EntityHitResult entityHitResult2;
        Entity entity = entityHitResult.getEntity();
        if (entity instanceof ArmorStandEntity) {
            ArmorStandEntity armorStandEntity = (ArmorStandEntity)entity;
            entityHitResult2 = mb.e.H(armorStandEntity, entityHitResult);
        } else {
            entityHitResult2 = entityHitResult;
        }
        return entityHitResult2;
    }

    public float openingYaw(ClientPlayerEntity clientPlayerEntity) {
        return mv.x(clientPlayerEntity);
    }

    public float openingPitch(ClientPlayerEntity clientPlayerEntity) {
        return mv.p(clientPlayerEntity);
    }

    public void afterMovement(ClientPlayerEntity clientPlayerEntity) {
        mv.afterMovement(clientPlayerEntity);
    }

    public void levelEvent(WorldEventS2CPacket worldEventS2CPacket) {
        if (worldEventS2CPacket.getEventId() == 1000) {
            mj.z().w(worldEventS2CPacket.getPos());
        }
    }

    public void blockUpdate(BlockPos blockPos, BlockState blockState) {
        m2.S().blockUpdate(blockPos, blockState);
        mj.z().blockUpdate(blockPos, blockState);
        mp.c().N(MinecraftClient.getInstance(), blockPos, blockState);
    }

    public void sectionUpdate(ChunkDeltaUpdateS2CPacket chunkDeltaUpdateS2CPacket) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        mp mp2 = mp.c();
        chunkDeltaUpdateS2CPacket.visitUpdates((blockPos, blockState) -> {
            m2.S().blockUpdate((BlockPos)blockPos, (BlockState)blockState);
            mj.z().blockUpdate((BlockPos)blockPos, (BlockState)blockState);
            mp2.N(minecraftClient, (BlockPos)blockPos, (BlockState)blockState);
        });
    }

    public void serverClose(int n2) {
        mt.F().t(n2);
    }

    public void containerContent(InventoryS2CPacket inventoryS2CPacket) {
        if (inventoryS2CPacket != null) {
            mt.F().W(inventoryS2CPacket.syncId(), inventoryS2CPacket.contents(), inventoryS2CPacket.cursorStack());
            mp.c().L(inventoryS2CPacket.syncId());
            mk.o(inventoryS2CPacket.syncId());
            m2.S().w(inventoryS2CPacket.syncId(), inventoryS2CPacket.contents(), inventoryS2CPacket.cursorStack());
            mj.z().z(inventoryS2CPacket.syncId(), inventoryS2CPacket.contents(), inventoryS2CPacket.cursorStack());
        }
    }

    public void serverCursor(ItemStack itemStack) {
        mt.F().l(-1, -1, itemStack);
    }

    public void playerInventorySlot(SetPlayerInventoryS2CPacket setPlayerInventoryS2CPacket) {
        MapIdComponent mapIdComponent;
        m2.S().q(setPlayerInventoryS2CPacket.comp_2891(), setPlayerInventoryS2CPacket.comp_2892());
        mj.z().F(setPlayerInventoryS2CPacket.comp_2891(), setPlayerInventoryS2CPacket.comp_2892());
        boolean bl = !(mt.F() instanceof mz) && mt.F().K();
        mt.F().i(setPlayerInventoryS2CPacket.comp_2891(), setPlayerInventoryS2CPacket.comp_2892());
        mt mt2 = mt.j();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!bl && !(mt2 instanceof mz) && !mt2.e() && minecraftClient.player != null && (mapIdComponent = setPlayerInventoryS2CPacket.comp_2892().get(DataComponentTypes.field_49646)) != null && setPlayerInventoryS2CPacket.comp_2892().isOf(Items.field_8204)) {
            for (Slot slot : minecraftClient.player.playerScreenHandler.slots) {
                if (slot.inventory != minecraftClient.player.getInventory() || slot.getIndex() != setPlayerInventoryS2CPacket.comp_2891()) continue;
                mt2.v(0, slot.id, mapIdComponent.comp_2315());
                break;
            }
        }
    }

    public void containerSlot(ScreenHandlerSlotUpdateS2CPacket screenHandlerSlotUpdateS2CPacket) {
        boolean bl;
        int n2;
        m2.S().a(screenHandlerSlotUpdateS2CPacket.getSyncId(), screenHandlerSlotUpdateS2CPacket.getSlot(), screenHandlerSlotUpdateS2CPacket.getStack());
        mj.z().d(screenHandlerSlotUpdateS2CPacket.getSyncId(), screenHandlerSlotUpdateS2CPacket.getSlot(), screenHandlerSlotUpdateS2CPacket.getStack());
        if (screenHandlerSlotUpdateS2CPacket == null) {
            return;
        }
        boolean bl2 = !(mt.F() instanceof mz) && mt.F().K();
        mt.F().l(screenHandlerSlotUpdateS2CPacket.getSyncId(), screenHandlerSlotUpdateS2CPacket.getSlot(), screenHandlerSlotUpdateS2CPacket.getStack());
        mk.G(screenHandlerSlotUpdateS2CPacket.getSyncId(), screenHandlerSlotUpdateS2CPacket.getSlot());
        mp mp2 = mp.c();
        mp2.L(screenHandlerSlotUpdateS2CPacket.getSyncId(), screenHandlerSlotUpdateS2CPacket.getSlot());
        m8 m82 = m8.X();
        if (mp2.t() == RigTable.ARROW && mp2.A() == screenHandlerSlotUpdateS2CPacket.getSyncId()) {
            n2 = screenHandlerSlotUpdateS2CPacket.getSlot();
            if (n2 >= 0 && n2 <= 44) {
                m82.n(mp2.d(), n2, screenHandlerSlotUpdateS2CPacket.getStack());
            }
        } else if (screenHandlerSlotUpdateS2CPacket.getSyncId() == 0) {
            m82.E(screenHandlerSlotUpdateS2CPacket.getSlot(), screenHandlerSlotUpdateS2CPacket.getStack());
        }
        n2 = screenHandlerSlotUpdateS2CPacket.getSyncId();
        int n3 = screenHandlerSlotUpdateS2CPacket.getSlot();
        mt mt2 = mt.j();
        if (bl2 || !(mt2 instanceof mz) && mt2.K()) {
            return;
        }
        boolean bl3 = n2 == 0 || n2 == mt2.Z() && n3 >= (mt2 instanceof mz ? 36 : 9) ? true : (bl = false);
        if (!bl) {
            return;
        }
        ItemStack itemStack = screenHandlerSlotUpdateS2CPacket.getStack();
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204)) {
            return;
        }
        MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.field_49646);
        if (mapIdComponent != null) {
            mt2.v(n2, n3, mapIdComponent.comp_2315());
        }
    }

    public void takeItemEntity(ItemPickupAnimationS2CPacket itemPickupAnimationS2CPacket) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (itemPickupAnimationS2CPacket == null || minecraftClient == null || minecraftClient.player == null) {
            return;
        }
        s.R().V(minecraftClient, itemPickupAnimationS2CPacket.getEntityId(), itemPickupAnimationS2CPacket.getCollectorEntityId(), itemPickupAnimationS2CPacket.getStackAmount());
    }

    public boolean muteSound(PlaySoundS2CPacket playSoundS2CPacket) {
        double d2;
        double d3;
        if (playSoundS2CPacket == null) {
            return false;
        }
        RegistryEntry<SoundEvent> registryEntry = playSoundS2CPacket.getSound();
        if (registryEntry == null) {
            return false;
        }
        SoundEvent soundEvent = registryEntry.comp_349();
        if (soundEvent != SoundEvents.field_14585 && soundEvent != SoundEvents.field_14770) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.world == null) {
            return false;
        }
        m8 m82 = m8.X();
        if (!m82.W || "off".equals(m82.M())) {
            return false;
        }
        BlockPos blockPos = mp.c().j(RigTable.ARROW);
        if (blockPos == null) {
            return false;
        }
        double d4 = playSoundS2CPacket.getX() - ((double)blockPos.getX() + 0.5);
        return d4 * d4 + (d3 = playSoundS2CPacket.getY() - ((double)blockPos.getY() + 0.5)) * d3 + (d2 = playSoundS2CPacket.getZ() - ((double)blockPos.getZ() + 0.5)) * d2 <= 256.0;
    }

    public void screenOpened() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player != null) {
            mj.z().F(minecraftClient.player.currentScreenHandler);
        }
    }

    public void blockChangedAck(int n2) {
        mt.F().n(n2);
    }

    public boolean suppressOpenScreen(OpenScreenS2CPacket openScreenS2CPacket) {
        if (openScreenS2CPacket == null) {
            return false;
        }
        ScreenHandlerType<?> screenHandlerType = openScreenS2CPacket.getScreenHandlerType();
        if (m2.S().P(screenHandlerType, openScreenS2CPacket.getSyncId())) {
            return true;
        }
        if (mj.z().o(screenHandlerType, openScreenS2CPacket.getSyncId())) {
            return true;
        }
        mt mt2 = mt.j();
        if (!mt2.I(screenHandlerType)) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return false;
        }
        Object obj = screenHandlerType.create(openScreenS2CPacket.getSyncId(), minecraftClient.player.getInventory());
        if (mt2.e()) {
            ((ScreenHandler)obj).setCursorStack(minecraftClient.player.currentScreenHandler.getCursorStack().copy());
        }
        minecraftClient.player.currentScreenHandler = obj;
        mt2.V(screenHandlerType, openScreenS2CPacket.getSyncId());
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void close() {
        Object object = lc.class;
        synchronized (lc.class) {
            if (this.Y) {
                // ** MonitorExit[var1_1] (shouldn't be in output)
                return;
            }
            this.Y = true;
            if (--d > 0) {
                // ** MonitorExit[var1_1] (shouldn't be in output)
                return;
            }
            // ** MonitorExit[var1_1] (shouldn't be in output)
            try {
                object = lc.J();
                if (!((m7)object).N()) {
                    return;
                }
                ((m7)object).save();
                ((m7)object).release();
                ((m7)object).v();
                m8.X().reset();
                BlacklistLog.info((String)"Rig", (String)"Casino engine closed; game state released", (Object[])new Object[0]);
            }
            catch (RuntimeException runtimeException) {
                BlacklistLog.error((String)"Rig", (String)"Casino engine cleanup failed at release; the next game start reloads its state", (Throwable)runtimeException);
            }
            return;
        }
    }

    static {
        g = lc.Y();
    }
}

