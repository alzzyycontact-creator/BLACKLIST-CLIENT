/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.finding.ItemSelection$Policy
 *  com.blacklist.finding.SellCycle
 *  com.blacklist.finding.SellCycle$State
 *  com.blacklist.finding.SellSelection
 *  com.blacklist.finding.SellSelection$CloseResult
 *  com.blacklist.finding.SellSelection$Key
 *  com.blacklist.finding.SellSelection$Transfer
 *  com.blacklist.loader.SellRun
 *  com.blacklist.loader.SellRun$Host
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.finding.AutoSell
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.finding.ItemSelection;
import com.blacklist.finding.SellCycle;
import com.blacklist.finding.SellSelection;
import com.blacklist.loader.SellRun;
import com.blacklist.module.Module;
import com.blacklist.module.modules.finding.AutoSell;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;

public final class l0
implements SellRun {
    private static final int Y = 100;
    private SellRun.Host z;
    private Module x;
    private MinecraftClient V;
    private final SellCycle b = new SellCycle();
    private Object e;
    private Object s;
    private Object B;
    private GenericContainerScreenHandler c;
    private final Map<Integer, ItemStack> q = new LinkedHashMap<Integer, ItemStack>();
    private Map<SellSelection.Key, Integer> r = Map.of();
    private Map<SellSelection.Key, Integer> d = Map.of();
    private SellSelection.Transfer D;
    private int X;
    private int f = -1;
    private int O;
    private int W;
    private int M;
    private int H;
    private int P;
    private int m;
    private long n;
    private long C;
    private boolean y;
    private boolean t;
    private boolean N;

    public void attach(SellRun.Host host) {
        this.z = host;
        this.x = host.module();
        this.V = MinecraftClient.getInstance();
    }

    public String status() {
        if (this.D != null) {
            return "Waiting for item transfer";
        }
        if (this.t) {
            return "Waiting for sale response";
        }
        return switch (this.b.state()) {
            case WAIT_MENU_OPEN -> "Waiting for Sell menu";
            case FILLING_ITEMS, POST_FILL_WAIT -> "Filling Sell menu";
            case CLICK_SELL, POST_SELL_WAIT -> "Confirming selected items";
            default -> "Waiting for eligible items";
        };
    }

    public void enable() {
        this.A();
        if (!this.z.inGame() || this.V.player.networkHandler == null) {
            return;
        }
        this.e = this.V.player;
        this.s = this.V.world;
        this.B = this.V.player.networkHandler;
        this.n = System.nanoTime();
        this.C = this.z.selectionRevision();
        this.Q(this.z.policy().needsSelection() ? "Choose items to begin; no /sell command will be sent." : "Auto Sell activated.");
        BlacklistLog.debug((String)"AutoSell", (String)"Activated with policy={}, selected={}, excluded={}", (Object[])new Object[]{this.z.itemMode(), this.z.policy().selected().size(), this.z.policy().excluded().size()});
    }

    public void disable() {
        if (this.n != 0L && this.z.stats() && this.z.inGame()) {
            this.B("Auto Sell stopped: " + this.M + " confirmation attempts, " + this.H + " empty-menu acknowledgments, " + this.W + " acknowledged stack transfers.");
        }
        if (this.r.isEmpty() && this.D == null && !this.t && (this.c == null || this.Z(this.c).isEmpty())) {
            this.l();
        }
        this.A();
    }

    public void close() {
        if (this.c != null || this.y) {
            BlacklistLog.debug((String)"AutoSell", (String)"Sale state released with the delivered feature", (Object[])new Object[0]);
        }
        this.A();
    }

    private void A() {
        this.b.reset();
        this.B = null;
        this.s = null;
        this.e = null;
        this.c = null;
        this.q.clear();
        this.d = Map.of();
        this.r = this.d;
        this.D = null;
        this.f = -1;
        this.m = 0;
        this.P = 0;
        this.H = 0;
        this.M = 0;
        this.W = 0;
        this.O = 0;
        this.N = false;
        this.t = false;
        this.y = false;
        this.n = 0L;
    }

    public void tick() {
        if (!this.z.inGame() || this.V.player.networkHandler == null) {
            return;
        }
        if (this.V.player != this.e || this.V.world != this.s || this.V.player.networkHandler != this.B) {
            this.A();
            this.enable();
            return;
        }
        if (!this.V.player.isAlive()) {
            this.E("Player is no longer alive; sale cancelled.");
            return;
        }
        ItemSelection.Policy policy = this.z.policy();
        if (!policy.error().isEmpty()) {
            this.E(policy.error());
            return;
        }
        if (this.z.selectionRevision() != this.C) {
            if (this.c != null || this.y) {
                this.E("Item selection changed during a sale. Review the menu before restarting.");
                return;
            }
            this.C = this.z.selectionRevision();
        }
        GenericContainerScreenHandler genericContainerScreenHandler = this.z.sellMenu();
        if (this.c != null && genericContainerScreenHandler != this.c) {
            if (this.t && this.N && genericContainerScreenHandler == null && this.V.player.currentScreenHandler == this.V.player.playerScreenHandler) {
                SellSelection.CloseResult closeResult;
                if ((closeResult = SellSelection.afterClose((boolean)true, (int)(++this.m), (boolean)this.V.player.currentScreenHandler.getCursorStack().isEmpty(), this.d, this.n())) == SellSelection.CloseResult.WAIT) {
                    return;
                }
                if (closeResult == SellSelection.CloseResult.CONTINUE) {
                    this.r = Map.of();
                    this.N = false;
                    this.t = false;
                    this.m = 0;
                    this.c = null;
                    this.q.clear();
                    this.f = -1;
                    this.Q("Server closed the menu after confirmation. Checking remaining eligible items.");
                    BlacklistLog.debug((String)"AutoSell", (String)"Native close settled after confirmation; sale revenue/outcome not measured", (Object[])new Object[0]);
                    this.P(SellCycle.State.IDLE, this.b());
                    return;
                }
                this.E("Sell menu closed with returned or changed inventory. Review the result before restarting.");
                return;
            }
            this.E(this.t ? "Sell menu closed or changed after confirmation; check the sale result before restarting." : "Sell menu closed or changed; pending sale cancelled.");
            return;
        }
        if (!this.V.player.currentScreenHandler.getCursorStack().isEmpty()) {
            if (this.D != null || this.t) {
                this.b.tick();
                if (this.b.elapsed() >= 100) {
                    this.E("Cursor did not clear after the server response; no further click was sent.");
                }
            } else if (this.c != null || this.y) {
                this.E("Cursor holds an item; sale cancelled without another click.");
            }
            return;
        }
        if (this.V.currentScreen != null && genericContainerScreenHandler == null && !this.y) {
            return;
        }
        this.b.tick();
        if (this.c != null && !this.t && !this.B(genericContainerScreenHandler)) {
            this.E("Sell menu controls changed; review the menu before restarting.");
            return;
        }
        switch (this.b.state()) {
            case IDLE: {
                if (!this.b.ready() || policy.needsSelection()) {
                    return;
                }
                if (genericContainerScreenHandler != null && this.o()) {
                    if (!this.G(genericContainerScreenHandler)) break;
                    this.P(SellCycle.State.FILLING_ITEMS, 1);
                    break;
                }
                if (genericContainerScreenHandler == null && this.o()) {
                    this.P(SellCycle.State.SEND_COMMAND, 0);
                    break;
                }
                this.P(SellCycle.State.IDLE, this.b());
                break;
            }
            case SEND_COMMAND: {
                if (!this.o()) {
                    this.P(SellCycle.State.IDLE, this.b());
                    return;
                }
                if (this.V.currentScreen != null || this.V.player.currentScreenHandler != this.V.player.playerScreenHandler) {
                    return;
                }
                this.y = true;
                this.V.player.networkHandler.sendChatCommand("sell");
                this.Q("Sent /sell command.");
                this.P(SellCycle.State.WAIT_MENU_OPEN, this.p(this.z.openWait()));
                break;
            }
            case WAIT_MENU_OPEN: {
                if (genericContainerScreenHandler != null) {
                    this.y = false;
                    this.P = 0;
                    if (!this.G(genericContainerScreenHandler)) break;
                    this.P(SellCycle.State.FILLING_ITEMS, 1);
                    break;
                }
                if (!this.b.openTimedOut()) break;
                this.y = false;
                if (++this.P >= 3) {
                    this.E("Sell menu did not open after three requests.");
                    return;
                }
                this.P(SellCycle.State.IDLE, this.p(3));
                break;
            }
            case FILLING_ITEMS: {
                this.D(genericContainerScreenHandler);
                break;
            }
            case POST_FILL_WAIT: {
                if (!this.b.ready()) break;
                this.P(SellCycle.State.CLICK_SELL, 0);
                break;
            }
            case CLICK_SELL: {
                this.P(genericContainerScreenHandler);
                break;
            }
            case POST_SELL_WAIT: {
                if (!this.b.ready()) {
                    return;
                }
                Map<SellSelection.Key, Integer> map = this.Z(genericContainerScreenHandler);
                if (SellSelection.completed((int)this.O, (int)genericContainerScreenHandler.getRevision(), map, this.d, this.n())) {
                    if (!this.B(genericContainerScreenHandler)) {
                        this.E("Sell response changed the menu controls; inspect this server layout before restarting.");
                        return;
                    }
                    this.t = false;
                    ++this.H;
                    this.r = Map.of();
                    this.Q("Server cleared the selected sell items.");
                    if (this.o()) {
                        this.P(SellCycle.State.FILLING_ITEMS, this.p(1));
                        break;
                    }
                    this.l();
                    this.P(SellCycle.State.IDLE, this.b());
                    break;
                }
                if (this.b.elapsed() < 100) break;
                this.E("Sale was rejected, returned items, or did not finish. No duplicate confirmation was sent.");
                break;
            }
            default: {
                this.P(SellCycle.State.IDLE, this.b());
            }
        }
    }

    private boolean G(GenericContainerScreenHandler genericContainerScreenHandler) {
        this.c = genericContainerScreenHandler;
        this.q.clear();
        this.f = -1;
        int n2 = genericContainerScreenHandler.getRows() * 9;
        for (int i2 = n2 - 9; i2 < n2; ++i2) {
            ItemStack itemStack = genericContainerScreenHandler.getSlot(i2).getStack();
            if (itemStack.isEmpty() || !l0.G(itemStack) || itemStack.getCount() != 1) continue;
            if (l0.M(itemStack, i2, n2)) {
                if (this.f != -1) {
                    this.O(genericContainerScreenHandler);
                    this.E("Multiple sell controls found. This menu layout needs review.");
                    return false;
                }
                this.f = i2;
                this.q.put(i2, itemStack.copy());
                continue;
            }
            if (!SellSelection.decoration((String)l0.V(itemStack), (String)itemStack.getName().getString(), (int)i2, (int)n2)) continue;
            this.q.put(i2, itemStack.copy());
        }
        if (this.f < 0) {
            this.O(genericContainerScreenHandler);
            this.E("Unsupported Sell menu. Expected one named Sell or Confirm pane in its bottom row.");
            return false;
        }
        if (!this.Z(genericContainerScreenHandler).isEmpty()) {
            this.E("Sell menu already contains items. Empty it manually before starting Auto Sell.");
            return false;
        }
        this.r = Map.of();
        this.C = this.z.selectionRevision();
        BlacklistLog.debug((String)"AutoSell", (String)"Validated {}-row menu, confirm slot={}, controls={}", (Object[])new Object[]{genericContainerScreenHandler.getRows(), this.f + 1, this.q.size()});
        return true;
    }

    private void O(GenericContainerScreenHandler genericContainerScreenHandler) {
        int n2 = genericContainerScreenHandler.getRows() * 9;
        StringBuilder stringBuilder = new StringBuilder();
        for (int i2 = 0; i2 < n2; ++i2) {
            ItemStack itemStack = genericContainerScreenHandler.getSlot(i2).getStack();
            if (itemStack.isEmpty()) continue;
            stringBuilder.append("\n  slot ").append(i2 + 1).append(i2 >= n2 - 9 ? " (bottom)" : "").append(": ").append(itemStack.getCount()).append("x ").append(l0.V(itemStack)).append(" '").append(itemStack.getName().getString()).append("' customName=").append(itemStack.contains(DataComponentTypes.field_49631)).append(" itemName=").append(itemStack.contains(DataComponentTypes.field_50239));
            for (String string : l0.j(itemStack)) {
                stringBuilder.append("\n    | ").append(string);
            }
        }
        BlacklistLog.warn((String)"AutoSell", (String)"Rejected {}-row menu titled '{}'; nonempty slots:{}", (Object[])new Object[]{genericContainerScreenHandler.getRows(), this.z.menuTitle(), stringBuilder.length() == 0 ? " none" : stringBuilder});
    }

    private void D(GenericContainerScreenHandler genericContainerScreenHandler) {
        if (genericContainerScreenHandler == null || this.V.interactionManager == null) {
            return;
        }
        if (this.D != null) {
            ItemStack itemStack = genericContainerScreenHandler.getSlot(this.X).getStack();
            int n2 = itemStack.isEmpty() ? 0 : (AutoSell.key((ItemStack)itemStack).equals((Object)this.D.key()) ? itemStack.getCount() : -1);
            int n3 = this.D.accepted(genericContainerScreenHandler.getRevision(), n2, this.Z(genericContainerScreenHandler), this.n());
            if (n3 > 0) {
                this.r = SellSelection.change(this.r, (SellSelection.Key)this.D.key(), (int)n3);
                ++this.W;
                this.D = null;
                if (!this.V(genericContainerScreenHandler)) {
                    return;
                }
                this.P(SellCycle.State.FILLING_ITEMS, this.p(1));
            } else if (this.b.elapsed() >= 100) {
                this.E("Item transfer was rejected, the menu is full, or the server did not respond. No repeat click was sent.");
            }
            return;
        }
        if (!this.b.ready() || !this.V(genericContainerScreenHandler)) {
            return;
        }
        for (int i2 = genericContainerScreenHandler.getRows() * 9; i2 < genericContainerScreenHandler.slots.size(); ++i2) {
            Slot slot2 = genericContainerScreenHandler.getSlot(i2);
            if (slot2.inventory != this.V.player.getInventory() || !this.m(slot2.getStack(), slot2.getIndex()) || !this.x(genericContainerScreenHandler, slot2.getStack())) continue;
            if (this.z.sellMenu() != genericContainerScreenHandler || this.V.player.currentScreenHandler != genericContainerScreenHandler || !genericContainerScreenHandler.getCursorStack().isEmpty() || this.z.selectionRevision() != this.C || !this.B(genericContainerScreenHandler)) {
                return;
            }
            this.X = i2;
            this.D = new SellSelection.Transfer(genericContainerScreenHandler.getRevision(), AutoSell.key((ItemStack)slot2.getStack()), slot2.getStack().getCount(), this.Z(genericContainerScreenHandler), this.n());
            this.V.interactionManager.clickSlot(genericContainerScreenHandler.syncId, i2, 0, SlotActionType.QUICK_MOVE, this.V.player);
            this.P(SellCycle.State.FILLING_ITEMS, 1);
            return;
        }
        if (this.r.isEmpty()) {
            this.l();
            this.P(SellCycle.State.IDLE, this.b());
        } else {
            this.P(SellCycle.State.POST_FILL_WAIT, this.p(1));
        }
    }

    private boolean V(GenericContainerScreenHandler genericContainerScreenHandler) {
        if (!this.Z(genericContainerScreenHandler).equals(this.r)) {
            this.E("Unexplained or returned items in the sell menu. Review them manually; no confirmation was sent.");
            return false;
        }
        for (int i2 = 0; i2 < genericContainerScreenHandler.getRows() * 9; ++i2) {
            ItemStack itemStack;
            if (this.q.containsKey(i2) || (itemStack = genericContainerScreenHandler.getSlot(i2).getStack()).isEmpty() || this.m(itemStack, -1)) continue;
            this.E("Protected or excluded item in sell slot " + (i2 + 1) + ". No confirmation was sent.");
            return false;
        }
        return true;
    }

    private boolean x(GenericContainerScreenHandler genericContainerScreenHandler, ItemStack itemStack) {
        for (int i2 = 0; i2 < genericContainerScreenHandler.getRows() * 9; ++i2) {
            Slot slot2;
            ItemStack itemStack2;
            if (this.q.containsKey(i2) || !SellSelection.hasCapacity((boolean)(itemStack2 = (slot2 = genericContainerScreenHandler.getSlot(i2)).getStack()).isEmpty(), (boolean)AutoSell.key((ItemStack)itemStack).equals((Object)AutoSell.key((ItemStack)itemStack2)), (boolean)slot2.canInsert(itemStack), (int)itemStack2.getCount(), (int)slot2.getMaxItemCount(itemStack))) continue;
            return true;
        }
        return false;
    }

    private void P(GenericContainerScreenHandler genericContainerScreenHandler) {
        if (genericContainerScreenHandler == null || this.V.interactionManager == null || this.t || this.r.isEmpty()) {
            return;
        }
        if (!(this.V(genericContainerScreenHandler) && this.B(genericContainerScreenHandler) && this.z.sellMenu() == genericContainerScreenHandler && genericContainerScreenHandler.getCursorStack().isEmpty() && this.V.player.currentScreenHandler == genericContainerScreenHandler && this.z.selectionRevision() == this.C)) {
            return;
        }
        this.O = genericContainerScreenHandler.getRevision();
        this.d = this.n();
        this.t = true;
        this.V.interactionManager.clickSlot(genericContainerScreenHandler.syncId, this.f, 0, SlotActionType.PICKUP, this.V.player);
        ++this.M;
        this.Q("Sent one confirmation for the selected items.");
        this.P(SellCycle.State.POST_SELL_WAIT, this.p(1));
    }

    private boolean B(GenericContainerScreenHandler genericContainerScreenHandler) {
        if (genericContainerScreenHandler == null || genericContainerScreenHandler != this.c || this.f < 0) {
            return false;
        }
        int n2 = genericContainerScreenHandler.getRows() * 9;
        for (Map.Entry<Integer, ItemStack> entry : this.q.entrySet()) {
            ItemStack itemStack = genericContainerScreenHandler.getSlot(entry.getKey()).getStack();
            boolean bl = entry.getKey() == this.f ? l0.G(itemStack) && itemStack.getCount() == 1 && l0.M(itemStack, this.f, n2) : ItemStack.areEqual(entry.getValue(), itemStack);
            if (bl) continue;
            return false;
        }
        return true;
    }

    private static boolean G(ItemStack itemStack) {
        return itemStack.contains(DataComponentTypes.field_49631) || itemStack.contains(DataComponentTypes.field_50239);
    }

    private static List<String> j(ItemStack itemStack) {
        LoreComponent loreComponent = itemStack.get(DataComponentTypes.field_49632);
        if (loreComponent == null) {
            return List.of();
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Text text : loreComponent.comp_2400()) {
            arrayList.add(text.getString());
        }
        return arrayList;
    }

    private static boolean M(ItemStack itemStack, int n2, int n3) {
        return SellSelection.confirmation((String)l0.V(itemStack), (String)itemStack.getName().getString(), l0.j(itemStack), (int)n2, (int)n3);
    }

    private boolean o() {
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!this.m(this.V.player.getInventory().getStack(i2), i2)) continue;
            return true;
        }
        return false;
    }

    private boolean m(ItemStack itemStack, int n2) {
        return this.z.policy().eligible(AutoSell.describe((ItemStack)itemStack, (int)n2));
    }

    private Map<SellSelection.Key, Integer> Z(GenericContainerScreenHandler genericContainerScreenHandler) {
        HashMap<SellSelection.Key, Integer> hashMap = new HashMap<SellSelection.Key, Integer>();
        for (int i2 = 0; i2 < genericContainerScreenHandler.getRows() * 9; ++i2) {
            if (this.q.containsKey(i2)) continue;
            l0.h(hashMap, genericContainerScreenHandler.getSlot(i2).getStack());
        }
        return Map.copyOf(hashMap);
    }

    private Map<SellSelection.Key, Integer> n() {
        HashMap<SellSelection.Key, Integer> hashMap = new HashMap<SellSelection.Key, Integer>();
        for (int i2 = 0; i2 < 36; ++i2) {
            l0.h(hashMap, this.V.player.getInventory().getStack(i2));
        }
        return Map.copyOf(hashMap);
    }

    private static void h(Map<SellSelection.Key, Integer> map, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            map.merge(AutoSell.key((ItemStack)itemStack), itemStack.getCount(), Integer::sum);
        }
    }

    private static String V(ItemStack itemStack) {
        return Registries.ITEM.getId(itemStack.getItem()).toString();
    }

    public void serverClosed(int n2) {
        if (this.c != null && this.t && this.c.syncId == n2) {
            this.N = true;
            this.m = 0;
        }
    }

    private void P(SellCycle.State state, int n2) {
        this.b.enter(state, n2);
    }

    private int p(int n2) {
        return SellCycle.fixedDelay((int)n2, (boolean)this.z.randomize(), (RandomGenerator)ThreadLocalRandom.current());
    }

    private int b() {
        return SellCycle.rangeDelay((int)this.z.minCycle(), (int)this.z.maxCycle(), (boolean)this.z.randomize(), (RandomGenerator)ThreadLocalRandom.current());
    }

    private void l() {
        if (this.c != null && this.z.inGame() && this.V.player == this.e && this.V.world == this.s && this.V.player.currentScreenHandler == this.c) {
            this.V.player.closeHandledScreen();
        }
        this.c = null;
        this.q.clear();
        this.f = -1;
        this.t = false;
        this.y = false;
    }

    private void E(String string) {
        BlacklistLog.warn((String)"AutoSell", (String)"{} Stopped; enable again to retry.", (Object[])new Object[]{string});
        this.B(string);
        this.x.disable();
    }

    private void Q(String string) {
        if (this.z.messages()) {
            this.B(string);
        }
    }

    private void B(String string) {
        if (this.z.inGame()) {
            this.V.getMessageHandler().onGameMessage(Text.literal("[Auto Sell] " + string), false);
        }
    }
}

