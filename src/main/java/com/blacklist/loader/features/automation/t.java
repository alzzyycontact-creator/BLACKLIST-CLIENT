/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.ElytraControl
 *  com.blacklist.mixin.bot.BotDialogAccessor
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.automation;

import com.blacklist.control.ElytraControl;
import com.blacklist.loader.features.automation.o;
import com.blacklist.loader.features.automation.z6;
import com.blacklist.mixin.bot.BotDialogAccessor;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.dialog.DialogCommonData;
import net.minecraft.dialog.type.ConfirmationDialog;
import net.minecraft.dialog.type.Dialog;
import net.minecraft.dialog.type.MultiActionDialog;
import net.minecraft.dialog.body.DialogBody;
import net.minecraft.dialog.body.ItemDialogBody;
import net.minecraft.dialog.body.PlainMessageDialogBody;
import net.minecraft.client.gui.screen.dialog.DialogScreen;
import net.minecraft.dialog.DialogActionButtonData;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.ContainerComponent;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;

public final class t {
    public static final int C = 100;
    public static final int T = 3;
    public static final int A = 60;
    public static final int wV = 100;
    public static final int R = 12;
    public static final int t = 5;
    public static final int B = 192;
    public static final int J = 16;
    public static final int H = 6;
    public static final int iV = 3;
    private static final List<String> o = new ArrayList<String>();
    private final String d;
    private i j = com.blacklist.loader.features.automation.t.i.m;
    private w N = com.blacklist.loader.features.automation.t.w.H;
    private o.a y;
    private int L;
    private int M;
    private int G;
    private int k;
    private int q;
    private int f;
    private int x;
    private int U = -1000;
    private int e;
    private int h;
    private long l;
    private long p;
    private long D;
    private int m = -1;
    private int O = -1;
    private int Q;
    private n P;
    private final Set<String> g = new HashSet<String>();
    private String E = "";
    private boolean V;
    private boolean K;
    private Item Z;
    private String Y = "";
    private long tickN = -1L;
    private boolean X;
    private boolean z;
    private final List<n> b = new ArrayList<n>();
    private final List<n> c = new ArrayList<n>();
    private int I;
    private int v;
    private boolean r;
    private long S = -1L;

    t(String string) {
        this.d = string;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void A(Text text) {
        if (text == null) {
            return;
        }
        List<String> list = o;
        synchronized (list) {
            if (o.size() < 64) {
                o.add(text.getString());
            }
        }
    }

    public void X(o.a a2, int n2, long l5, long l9) {
        this.Z = null;
        this.Y = "";
        this.tickN = -1L;
        this.X = false;
        this.L(a2, n2, l5, l9);
    }

    public void i(Item item2, int n2, long l5, long l9, long l10) {
        this.Z = item2;
        this.Y = new ItemStack(item2).getName().getString();
        this.tickN = l9;
        this.X = true;
        this.L(null, n2, l5 * 64L, l10);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void L(o.a a2, int n2, long l5, long l9) {
        this.y = a2;
        this.L = n2;
        this.l = l5;
        this.p = l9;
        this.h = 0;
        this.k = 0;
        this.G = 0;
        this.M = 0;
        this.D = 0L;
        this.g.clear();
        this.P = null;
        this.E = "";
        this.O = -1;
        this.m = -1;
        this.K = false;
        this.V = false;
        this.z = this.Z != null;
        this.r = false;
        this.b.clear();
        this.c.clear();
        this.v = 0;
        this.I = 0;
        this.S = -1L;
        List<String> list = o;
        synchronized (list) {
            o.clear();
        }
        this.j = com.blacklist.loader.features.automation.t.i.S;
        this.D(com.blacklist.loader.features.automation.t.w.H);
        if (this.Z != null) {
            BlacklistLog.info((String)this.d, (String)"Buying {} {} from /ah: at most {} a block, {} a listing, budget {}", (Object[])new Object[]{n2, this.H(), com.blacklist.loader.features.automation.o.w(l5 / 64L), this.tickN < 0L ? "no cap" : com.blacklist.loader.features.automation.o.w(this.tickN), com.blacklist.loader.features.automation.o.w(l9)});
        } else {
            BlacklistLog.info((String)this.d, (String)"Buying {} {} from /ah: at most {} per 64, budget {}", (Object[])new Object[]{n2, this.H(), com.blacklist.loader.features.automation.o.w(l5), com.blacklist.loader.features.automation.o.w(l9)});
        }
    }

    public i state() {
        return this.j;
    }

    public int r() {
        return this.M;
    }

    public long T() {
        return this.D;
    }

    public String D() {
        return this.E;
    }

    public boolean k() {
        return this.V;
    }

    public boolean running() {
        return this.j == com.blacklist.loader.features.automation.t.i.S;
    }

    public long j() {
        return this.S;
    }

    public void l(String string) {
        if (this.j != com.blacklist.loader.features.automation.t.i.S) {
            return;
        }
        this.E(com.blacklist.loader.features.automation.t.i.w, string);
    }

    private void D(w w10) {
        this.N = w10;
        this.q = 0;
        this.f = 0;
        this.x = 0;
    }

    private String H() {
        return this.Z != null ? this.Y : (this.y == o.a.P ? "Flight Duration 3 rockets" : "XP bottles");
    }

    private String v() {
        return this.Z != null ? com.blacklist.loader.features.automation.o.M(this.Y) : com.blacklist.loader.features.automation.o.u(this.y);
    }

    public i tick() {
        Object object;
        if (this.j != com.blacklist.loader.features.automation.t.i.S) {
            return this.j;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.interactionManager == null || minecraftClient.getNetworkHandler() == null) {
            return this.E(com.blacklist.loader.features.automation.t.i.w, "the world went away");
        }
        ++this.e;
        ++this.q;
        if (!minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty() && this.N != com.blacklist.loader.features.automation.t.w.d && this.N != com.blacklist.loader.features.automation.t.w.M && this.e - this.U > 40) {
            return this.E(com.blacklist.loader.features.automation.t.i.w, "the cursor holds an item");
        }
        Screen screen2 = z6.O();
        String string = screen2 == null ? "" : screen2.getTitle().getString();
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        boolean bl = screenHandler instanceof GenericContainerScreenHandler && ((GenericContainerScreenHandler)(object = (GenericContainerScreenHandler)screenHandler)).getRows() == 6 && com.blacklist.loader.features.automation.o.h(string) > 0;
        switch (this.N.ordinal()) {
            case 0: {
                this.L(minecraftClient, screen2 != null, bl);
                break;
            }
            case 1: 
            case 2: {
                if (!bl) {
                    if (screen2 != null && !this.K) {
                        return this.E(com.blacklist.loader.features.automation.t.i.w, "another menu opened: " + string);
                    }
                    if (screen2 == null && this.q > 50) {
                        this.D(com.blacklist.loader.features.automation.t.w.H);
                        return this.j;
                    }
                    if (screen2 != null) {
                        return this.E(com.blacklist.loader.features.automation.t.i.w, "an unexpected menu opened: " + string);
                    }
                    return this.j;
                }
                if (!this.P(screenHandler)) {
                    return this.j;
                }
                int n2 = com.blacklist.loader.features.automation.o.h(string);
                if (this.N == com.blacklist.loader.features.automation.t.w.Y && n2 <= this.O) {
                    if (this.q > 100) {
                        return this.E(com.blacklist.loader.features.automation.t.i.w, "the next page did not open");
                    }
                    return this.j;
                }
                this.m = screenHandler.syncId;
                this.O = n2;
                if (this.N == com.blacklist.loader.features.automation.t.w.Y) {
                    this.D(com.blacklist.loader.features.automation.t.w.a);
                }
                this.m(minecraftClient, (GenericContainerScreenHandler)screenHandler, n2);
                break;
            }
            case 3: {
                if (screen2 instanceof DialogScreen) {
                    object = (DialogScreen)screen2;
                    this.d(minecraftClient, (DialogScreen<?>)object, string);
                    break;
                }
                this.h(minecraftClient, screen2 != null, bl, string, screenHandler);
                break;
            }
            case 4: {
                this.h(minecraftClient, bl, screen2 != null, string);
            }
        }
        return this.j;
    }

    private void L(MinecraftClient minecraftClient, boolean bl, boolean bl2) {
        if (bl2 && this.K && !this.r) {
            this.D(com.blacklist.loader.features.automation.t.w.a);
            return;
        }
        if (this.q == 1) {
            this.r = false;
            if (bl) {
                minecraftClient.player.closeHandledScreen();
            }
            if (++this.G > 12 + this.h) {
                this.E(com.blacklist.loader.features.automation.t.i.w, "searched /ah " + this.G + " times without finishing");
                return;
            }
            this.k = 0;
            minecraftClient.player.networkHandler.sendChatCommand(this.v());
            this.K = true;
            BlacklistLog.debug((String)this.d, (String)"Sent /{}", (Object[])new Object[]{this.v()});
            return;
        }
        if (bl2) {
            this.D(com.blacklist.loader.features.automation.t.w.a);
            return;
        }
        if (this.q > 100) {
            this.E(com.blacklist.loader.features.automation.t.i.w, "/ah did not open");
        }
    }

    private boolean P(ScreenHandler screenHandler) {
        int n2 = screenHandler.syncId * 31 + screenHandler.getRevision();
        for (int i2 = 0; i2 < 54 && i2 < screenHandler.slots.size(); ++i2) {
            ItemStack itemStack = screenHandler.getSlot(i2).getStack();
            n2 = 31 * n2 + ItemStack.hashCode(itemStack) * 7 + itemStack.getCount();
        }
        if (n2 != this.x) {
            this.x = n2;
            this.f = 0;
            return false;
        }
        return ++this.f >= 3;
    }

    private void m(MinecraftClient minecraftClient, GenericContainerScreenHandler genericContainerScreenHandler, int n2) {
        int n3;
        if (this.M >= this.L) {
            this.E(com.blacklist.loader.features.automation.t.i.L, "");
            return;
        }
        if (this.h >= 192) {
            this.E(com.blacklist.loader.features.automation.t.i.L, "at the purchase limit for one stop");
            return;
        }
        if (this.e - this.U < 6) {
            return;
        }
        if (this.Z != null) {
            this.l(minecraftClient, genericContainerScreenHandler, n2);
            return;
        }
        if (com.blacklist.loader.features.automation.t.r(minecraftClient) == 0) {
            this.E(this.M > 0 ? com.blacklist.loader.features.automation.t.i.L : com.blacklist.loader.features.automation.t.i.w, "no free hotbar slot for more " + this.H());
            return;
        }
        n n4 = null;
        long l5 = Long.MAX_VALUE;
        for (n3 = 0; n3 < 45; ++n3) {
            long l9;
            n n5 = this.Z(genericContainerScreenHandler, n3, n2);
            if (n5 == null || this.g.contains(com.blacklist.loader.features.automation.t.T(n5)) || !com.blacklist.loader.features.automation.o.C(n5.i(), n5.V(), this.l) || this.p >= 0L && this.D + n5.i() > this.p || n5.V() > this.L - this.M + 63 || (l9 = n5.i() * 64L / (long)n5.V()) >= l5) continue;
            l5 = l9;
            n4 = n5;
        }
        if (n4 != null) {
            this.l(minecraftClient, genericContainerScreenHandler, n4, n2);
            return;
        }
        n3 = this.a(genericContainerScreenHandler, o.b.S);
        if (n3 >= 0 && ++this.k <= 5) {
            this.v(minecraftClient, genericContainerScreenHandler, n3);
            this.D(com.blacklist.loader.features.automation.t.w.Y);
            return;
        }
        this.E(this.M > 0 ? com.blacklist.loader.features.automation.t.i.L : com.blacklist.loader.features.automation.t.i.w, (String)(this.p >= 0L && this.D > 0L ? "no listing fits the price limit and the budget left" : "no listing under the price limit (" + com.blacklist.loader.features.automation.o.w(this.l) + " per 64)"));
    }

    private void l(MinecraftClient minecraftClient, GenericContainerScreenHandler genericContainerScreenHandler, int n2) {
        int n3 = this.X(minecraftClient);
        int n4 = Math.min(this.L - this.M, n3);
        if (n4 <= 0) {
            this.E(this.M > 0 ? com.blacklist.loader.features.automation.t.i.L : com.blacklist.loader.features.automation.t.i.w, "no free inventory room for more " + this.H());
            return;
        }
        int n5 = this.a(genericContainerScreenHandler, o.b.S);
        if (this.z) {
            int n6;
            long l5 = 0L;
            for (n6 = 0; n6 < 45; ++n6) {
                n n7;
                ItemStack itemStack = genericContainerScreenHandler.getSlot(n6).getStack();
                if (!itemStack.isEmpty()) {
                    l5 = Math.max(l5, com.blacklist.loader.features.automation.o.a(com.blacklist.loader.features.automation.t.z(itemStack)));
                }
                if ((n7 = this.Z(genericContainerScreenHandler, n6, n2)) == null) continue;
                long l9 = (n7.i() + (long)n7.V() - 1L) / (long)n7.V();
                if (this.S < 0L || l9 < this.S) {
                    this.S = l9;
                }
                if (!com.blacklist.loader.features.automation.o.C(n7.i(), n7.V(), this.l) || this.tickN >= 0L && n7.i() > this.tickN || this.b.contains(n7)) continue;
                this.b.add(n7);
            }
            n6 = new ItemStack(this.Z).getMaxCount();
            long l10 = 0L;
            for (n n8 : this.b) {
                if (l5 <= 0L || n8.i() * (long)n6 > l5 * (long)n8.V()) continue;
                l10 += (long)n8.V();
            }
            if (l10 < (long)n4 && n5 >= 0 && this.k < 16) {
                ++this.k;
                this.v(minecraftClient, genericContainerScreenHandler, n5);
                this.D(com.blacklist.loader.features.automation.t.w.Y);
                return;
            }
            this.z = false;
            ++this.v;
            this.c.clear();
            this.c.addAll(com.blacklist.loader.features.automation.t.V(this.b, n4, n3, this.p < 0L ? -1L : this.p - this.D));
            if (this.c.isEmpty()) {
                this.E(this.M > 0 ? com.blacklist.loader.features.automation.t.i.L : com.blacklist.loader.features.automation.t.i.w, this.E());
                return;
            }
            this.I = 0;
            long l11 = 0L;
            int n9 = 0;
            for (n n10 : this.c) {
                this.I = Math.max(this.I, n10.q());
                l11 += n10.i();
                n9 += n10.V();
            }
            BlacklistLog.info((String)this.d, (String)"Read {} pages of /ah for {}: {} listings under the caps, cheapest {} each; plan {} for {} in {} listings ({} each){}", (Object[])new Object[]{n2, this.H(), this.b.size(), this.S < 0L ? "none" : com.blacklist.loader.features.automation.o.w(this.S), n9, com.blacklist.loader.features.automation.o.w(l11), this.c.size(), com.blacklist.loader.features.automation.o.w((l11 + (long)n9 - 1L) / (long)n9), n9 < n4 ? "; " + n4 + " were needed, the budget covers no more" : ""});
            this.r = true;
            this.D(com.blacklist.loader.features.automation.t.w.H);
            return;
        }
        for (int i2 = 0; i2 < 45; ++i2) {
            int n11;
            n n12 = this.Z(genericContainerScreenHandler, i2, n2);
            if (n12 == null || this.g.contains(com.blacklist.loader.features.automation.t.T(n12)) || (n11 = this.m(n12)) < 0 || this.p >= 0L && this.D + n12.i() > this.p) continue;
            this.c.remove(n11);
            this.l(minecraftClient, genericContainerScreenHandler, n12, n2);
            return;
        }
        if (!this.c.isEmpty() && n5 >= 0 && n2 < this.I + 1 && this.k < 16) {
            ++this.k;
            this.v(minecraftClient, genericContainerScreenHandler, n5);
            this.D(com.blacklist.loader.features.automation.t.w.Y);
            return;
        }
        if (this.v < 3) {
            BlacklistLog.info((String)this.d, (String)"{} planned listings of {} were gone; reading /ah again for the {} still needed", (Object[])new Object[]{this.c.size(), this.H(), n4});
            this.z = true;
            this.b.clear();
            this.c.clear();
            this.r = true;
            this.D(com.blacklist.loader.features.automation.t.w.H);
            return;
        }
        this.E(this.M > 0 ? com.blacklist.loader.features.automation.t.i.L : com.blacklist.loader.features.automation.t.i.w, "the listings kept changing; bought " + this.M + " of " + this.L);
    }

    private String E() {
        if (this.p >= 0L && this.D > 0L) {
            return "no listing fits the price limit and the budget left";
        }
        return "no listing under " + com.blacklist.loader.features.automation.o.w(this.l / 64L) + " per block" + (String)(this.tickN >= 0L ? " and " + com.blacklist.loader.features.automation.o.w(this.tickN) + " per listing" : "") + (String)(this.S >= 0L ? " (the cheapest was " + com.blacklist.loader.features.automation.o.w(this.S) + " each)" : "");
    }

    private int m(n n2) {
        for (int i2 = 0; i2 < this.c.size(); ++i2) {
            if (this.c.get(i2).V() != n2.V() || this.c.get(i2).i() != n2.i()) continue;
            return i2;
        }
        return -1;
    }

    private void l(MinecraftClient minecraftClient, GenericContainerScreenHandler genericContainerScreenHandler, n n2, int n3) {
        this.P = n2;
        this.Q = this.H(minecraftClient);
        this.v(minecraftClient, genericContainerScreenHandler, n2.H());
        BlacklistLog.info((String)this.d, (String)"Buying {} {} for {} (page {}, slot {})", (Object[])new Object[]{n2.V(), this.H(), com.blacklist.loader.features.automation.o.w(n2.i()), n3, n2.H()});
        this.D(com.blacklist.loader.features.automation.t.w.d);
    }

    public static List<n> V(List<n> list, int n2, int n3, long l5) {
        int n4;
        int n5;
        if ((n2 = Math.min(n2, n3)) <= 0 || list.isEmpty()) {
            return List.of();
        }
        long l9 = 0x1FFFFFFFFFFFFFFFL;
        int n6 = list.size();
        long[] lArray = new long[n3 + 1];
        Arrays.fill(lArray, 0x1FFFFFFFFFFFFFFFL);
        lArray[0] = 0L;
        boolean[][] blArray = new boolean[n6][n3 + 1];
        for (n5 = 0; n5 < n6; ++n5) {
            n4 = list.get(n5).V();
            long l10 = list.get(n5).i();
            if (n4 <= 0 || n4 > n3 || l10 <= 0L) continue;
            for (int i2 = n3; i2 >= n4; --i2) {
                long l11;
                if (lArray[i2 - n4] == 0x1FFFFFFFFFFFFFFFL || (l11 = lArray[i2 - n4] + l10) >= lArray[i2]) continue;
                lArray[i2] = l11;
                blArray[n5][i2] = true;
            }
        }
        n5 = -1;
        for (n4 = n2; n4 <= n3; ++n4) {
            if (lArray[n4] >= 0x1FFFFFFFFFFFFFFFL || l5 >= 0L && lArray[n4] > l5 || n5 >= 0 && lArray[n4] >= lArray[n5]) continue;
            n5 = n4;
        }
        if (n5 < 0) {
            for (n4 = n2 - 1; n4 > 0; --n4) {
                if (lArray[n4] >= 0x1FFFFFFFFFFFFFFFL || l5 >= 0L && lArray[n4] > l5) continue;
                n5 = n4;
                break;
            }
        }
        if (n5 < 0) {
            return List.of();
        }
        ArrayList<n> arrayList = new ArrayList<n>();
        int n7 = n5;
        for (int i3 = n6 - 1; i3 >= 0 && n7 > 0; --i3) {
            if (!blArray[i3][n7]) continue;
            arrayList.add(list.get(i3));
            n7 -= list.get(i3).V();
        }
        arrayList.sort(Comparator.comparingInt(com.blacklist.loader.features.automation.t.n::q).thenComparingInt(com.blacklist.loader.features.automation.t.n::H));
        return arrayList;
    }

    private int X(MinecraftClient minecraftClient) {
        int n2 = new ItemStack(this.Z).getMaxCount();
        int n3 = 0;
        PlayerInventory playerInventory = minecraftClient.player.getInventory();
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (itemStack.isEmpty()) {
                n3 += n2;
                continue;
            }
            if (!this.g(itemStack) || !itemStack.getComponentChanges().isEmpty()) continue;
            n3 += Math.max(0, n2 - itemStack.getCount());
        }
        return n3;
    }

    public n Z(GenericContainerScreenHandler genericContainerScreenHandler, int n2, int n3) {
        ItemStack itemStack = genericContainerScreenHandler.getSlot(n2).getStack();
        if (!this.g(itemStack)) {
            return null;
        }
        long l5 = com.blacklist.loader.features.automation.o.a(com.blacklist.loader.features.automation.t.z(itemStack));
        return l5 <= 0L ? null : new n(n2, itemStack.getCount(), l5, n3);
    }

    private boolean g(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return false;
        }
        if (this.Z != null) {
            ContainerComponent containerComponent = itemStack.get(DataComponentTypes.field_49622);
            return itemStack.isOf(this.Z) && (containerComponent == null || containerComponent.streamNonEmpty().findAny().isEmpty());
        }
        if (this.y == o.a.P) {
            return itemStack.isOf(Items.field_8639) && ElytraControl.plainRocket((ItemStack)itemStack) && ElytraControl.duration((ItemStack)itemStack) == 3;
        }
        return itemStack.isOf(Items.field_8287);
    }

    private static List<String> z(ItemStack itemStack) {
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

    private static String T(n n2) {
        return n2.q() + ":" + n2.H() + ":" + n2.V() + ":" + n2.i();
    }

    private int a(GenericContainerScreenHandler genericContainerScreenHandler, o.b b3) {
        int n2 = -1;
        for (int i2 = 45; i2 < 54; ++i2) {
            ItemStack itemStack = genericContainerScreenHandler.getSlot(i2).getStack();
            if (itemStack.isEmpty() || com.blacklist.loader.features.automation.o.D(Registries.ITEM.getId(itemStack.getItem()).toString(), itemStack.getName().getString()) != b3) continue;
            if (n2 >= 0) {
                return -1;
            }
            n2 = i2;
        }
        return n2;
    }

    private void h(MinecraftClient minecraftClient, boolean bl, boolean bl2, String string, ScreenHandler screenHandler) {
        if (this.q()) {
            return;
        }
        if (this.H(minecraftClient) > this.Q) {
            this.D(com.blacklist.loader.features.automation.t.w.M);
            return;
        }
        if (bl2) {
            if (this.q > 60) {
                this.g.add(com.blacklist.loader.features.automation.t.T(this.P));
                BlacklistLog.info((String)this.d, (String)"No confirm screen for that listing; trying another", (Object[])new Object[0]);
                this.D(com.blacklist.loader.features.automation.t.w.a);
            }
            return;
        }
        if (!bl) {
            if (this.q > 60) {
                this.E(com.blacklist.loader.features.automation.t.i.w, "the confirm screen never opened");
            }
            return;
        }
        if (!this.P(screenHandler)) {
            if (this.q > 60) {
                this.E(com.blacklist.loader.features.automation.t.i.w, "the confirm screen kept changing");
            }
            return;
        }
        if (this.e - this.U < 6) {
            return;
        }
        int n2 = -1;
        int n3 = 0;
        boolean bl3 = false;
        String string2 = null;
        for (int i2 = 0; i2 < screenHandler.slots.size(); ++i2) {
            ItemStack itemStack;
            Slot slot2 = screenHandler.getSlot(i2);
            if (slot2.inventory == minecraftClient.player.getInventory() || (itemStack = slot2.getStack()).isEmpty()) continue;
            String string3 = itemStack.getName().getString();
            String string4 = Registries.ITEM.getId(itemStack.getItem()).toString();
            if (com.blacklist.loader.features.automation.o.u(string3).contains("sell")) {
                this.E(com.blacklist.loader.features.automation.t.i.w, "the confirm screen has a selling button: " + string);
                return;
            }
            if (this.g(itemStack)) {
                long l5 = com.blacklist.loader.features.automation.o.a(com.blacklist.loader.features.automation.t.z(itemStack));
                if (itemStack.getCount() != this.P.V() || l5 >= 0L && l5 != this.P.i()) {
                    this.E(com.blacklist.loader.features.automation.t.i.w, "the confirm screen shows " + itemStack.getCount() + " for " + com.blacklist.loader.features.automation.o.w(l5) + ", not the chosen listing");
                    return;
                }
                bl3 = true;
                continue;
            }
            o.i i3 = com.blacklist.loader.features.automation.o.m(string4, string3);
            if (i3 == o.i.y) {
                ++n3;
            }
            if (i3 != o.i.r) continue;
            String string5 = string4 + "|" + com.blacklist.loader.features.automation.o.u(string3);
            if (string2 != null && !string2.equals(string5)) {
                this.E(com.blacklist.loader.features.automation.t.i.w, "the confirm screen has two different confirm buttons: " + string);
                return;
            }
            string2 = string5;
            if (n2 >= 0) continue;
            n2 = i2;
        }
        if (!bl3 || n2 < 0 || n3 == 0) {
            BlacklistLog.info((String)this.d, (String)"Unrecognized confirm screen '{}': listing shown {}, confirm slot {}, cancel buttons {}", (Object[])new Object[]{string, bl3, n2, n3});
            this.E(com.blacklist.loader.features.automation.t.i.w, "the confirm screen was not recognized (" + string + ")");
            return;
        }
        this.v(minecraftClient, screenHandler, n2);
        BlacklistLog.debug((String)this.d, (String)"Confirmed on '{}' slot {}", (Object[])new Object[]{string, n2});
        this.D(com.blacklist.loader.features.automation.t.w.M);
    }

    private void d(MinecraftClient minecraftClient, DialogScreen<?> dialogScreen, String string) {
        Object object;
        Record record;
        if (this.q()) {
            return;
        }
        if (this.e - this.U < 6) {
            return;
        }
        Dialog dialog2 = ((BotDialogAccessor)dialogScreen).blacklist$dialog();
        DialogActionButtonData dialogActionButtonData = null;
        if (dialog2 instanceof ConfirmationDialog) {
            record = (ConfirmationDialog)dialog2;
            if (com.blacklist.loader.features.automation.o.e(((ConfirmationDialog)record).comp_4306().data().comp_4298().getString())) {
                dialogActionButtonData = ((ConfirmationDialog)record).comp_4306();
            }
        } else if (dialog2 instanceof MultiActionDialog && ((MultiActionDialog)(object = (MultiActionDialog)dialog2)).comp_4317().size() == 2) {
            String string2 = ((MultiActionDialog)object).comp_4317().get(0).data().comp_4298().getString();
            String string3 = ((MultiActionDialog)object).comp_4317().get(1).data().comp_4298().getString();
            if (com.blacklist.loader.features.automation.o.e(string2) && com.blacklist.loader.features.automation.o.D(string3)) {
                dialogActionButtonData = ((MultiActionDialog)object).comp_4317().get(0);
            } else if (com.blacklist.loader.features.automation.o.D(string2) && com.blacklist.loader.features.automation.o.e(string3)) {
                dialogActionButtonData = ((MultiActionDialog)object).comp_4317().get(1);
            }
        }
        if (dialog2 == null || dialogActionButtonData == null) {
            BlacklistLog.info((String)this.d, (String)"Unrecognized dialog '{}': {}", (Object[])new Object[]{string, dialog2 == null ? "none" : dialog2.getClass().getSimpleName() + " " + String.valueOf(dialog2)});
            this.E(com.blacklist.loader.features.automation.t.i.w, "an unexpected dialog opened: " + string);
            return;
        }
        record = dialog2.comp_4305();
        object = com.blacklist.loader.features.automation.o.u(((DialogCommonData)record).comp_4301().getString());
        if (!com.blacklist.loader.features.automation.o.f((String)object)) {
            this.E(com.blacklist.loader.features.automation.t.i.w, "an unexpected dialog opened: " + ((DialogCommonData)record).comp_4301().getString());
            return;
        }
        if (!((DialogCommonData)record).comp_4394().isEmpty()) {
            this.E(com.blacklist.loader.features.automation.t.i.w, "the purchase dialog asks for input");
            return;
        }
        int n2 = 0;
        long l5 = -1L;
        for (DialogBody dialogBody : ((DialogCommonData)record).comp_4304()) {
            PlainMessageDialogBody plainMessageDialogBody;
            long l9;
            if (dialogBody instanceof ItemDialogBody) {
                ItemDialogBody itemDialogBody = (ItemDialogBody)dialogBody;
                ItemStack itemStack = itemDialogBody.comp_4324();
                if (!this.g(itemStack) || itemStack.getCount() != this.P.V()) {
                    this.E(com.blacklist.loader.features.automation.t.i.w, "the purchase dialog shows " + itemStack.getCount() + " " + itemStack.getName().getString() + ", not the chosen listing");
                    return;
                }
                ++n2;
                if (!itemDialogBody.comp_4325().isPresent()) continue;
                l5 = Math.max(l5, com.blacklist.loader.features.automation.o.a(List.of(itemDialogBody.comp_4325().get().comp_4330().getString())));
                continue;
            }
            if (!(dialogBody instanceof PlainMessageDialogBody) || (l9 = com.blacklist.loader.features.automation.o.a(List.of((plainMessageDialogBody = (PlainMessageDialogBody)dialogBody).comp_4330().getString()))) < 0L) continue;
            l5 = l9;
        }
        if (n2 != 1 || l5 != this.P.i()) {
            BlacklistLog.info((String)this.d, (String)"Purchase dialog '{}' did not match: items {}, price {} for listing {}", (Object[])new Object[]{((DialogCommonData)record).comp_4301().getString(), n2, l5, this.P});
            this.E(com.blacklist.loader.features.automation.t.i.w, "the purchase dialog did not show the chosen listing and its price");
            return;
        }
        dialogScreen.runAction(dialogActionButtonData.comp_4391().flatMap(value -> value.createClickEvent(Map.of())));
        this.U = this.e;
        BlacklistLog.info((String)this.d, (String)"Answered Yes to '{}' for {} {} at {}", (Object[])new Object[]{((DialogCommonData)record).comp_4301().getString(), this.P.V(), this.H(), com.blacklist.loader.features.automation.o.w(this.P.i())});
        this.D(com.blacklist.loader.features.automation.t.w.M);
    }

    private void h(MinecraftClient minecraftClient, boolean bl, boolean bl2, String string) {
        if (this.q()) {
            return;
        }
        int n2 = this.H(minecraftClient);
        if (n2 >= this.Q + this.P.V() || n2 > this.Q && this.q > 20) {
            int n3 = n2 - this.Q;
            this.M += n3;
            ++this.h;
            this.D += this.P.i();
            this.g.add(com.blacklist.loader.features.automation.t.T(this.P));
            BlacklistLog.info((String)this.d, (String)"Bought {} {} for {}; {} of {} wanted, {} spent", (Object[])new Object[]{n3, this.H(), com.blacklist.loader.features.automation.o.w(this.P.i()), this.M, this.L, com.blacklist.loader.features.automation.o.w(this.D)});
            this.P = null;
            if (this.M >= this.L) {
                this.E(com.blacklist.loader.features.automation.t.i.L, "");
                return;
            }
            this.D(bl ? com.blacklist.loader.features.automation.t.w.a : com.blacklist.loader.features.automation.t.w.H);
            return;
        }
        if (bl2 && !bl && this.q > 10 && !com.blacklist.loader.features.automation.o.u(string).isEmpty()) {
            if (this.q > 100) {
                this.E(com.blacklist.loader.features.automation.t.i.w, "the purchase was not confirmed (still on " + string + ")");
            }
            return;
        }
        if (this.q > 100) {
            this.E(com.blacklist.loader.features.automation.t.i.w, "the items never arrived after confirming");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean q() {
        List<String> list;
        List<String> list2 = o;
        synchronized (list2) {
            list = List.copyOf(o);
            o.clear();
        }
        block9: for (String string : list) {
            o.t t2 = com.blacklist.loader.features.automation.o.q(string);
            if (t2 == o.t.x) continue;
            BlacklistLog.info((String)this.d, (String)"Auction reply ({}): {}", (Object[])new Object[]{t2, string});
            switch (t2) {
                case U: {
                    this.g.add(com.blacklist.loader.features.automation.t.T(this.P));
                    this.P = null;
                    this.D(com.blacklist.loader.features.automation.t.w.H);
                    return true;
                }
                case y: {
                    this.V = true;
                    this.E(this.M > 0 ? com.blacklist.loader.features.automation.t.i.L : com.blacklist.loader.features.automation.t.i.w, "not enough money");
                    return true;
                }
                case K: {
                    this.E(this.M > 0 ? com.blacklist.loader.features.automation.t.i.L : com.blacklist.loader.features.automation.t.i.w, "the inventory is full");
                    return true;
                }
                case F: {
                    long l5 = com.blacklist.loader.features.automation.o.B(string);
                    if (this.P == null || l5 <= this.P.i()) continue block9;
                    this.E(com.blacklist.loader.features.automation.t.i.w, "the receipt says " + com.blacklist.loader.features.automation.o.w(l5) + ", more than the listing's " + com.blacklist.loader.features.automation.o.w(this.P.i()));
                    return true;
                }
            }
        }
        return false;
    }

    private void v(MinecraftClient minecraftClient, ScreenHandler screenHandler, int n2) {
        ItemStack itemStack = screenHandler.getSlot(n2).getStack();
        if (com.blacklist.loader.features.automation.o.u(itemStack.getName().getString()).contains("sell")) {
            this.E(com.blacklist.loader.features.automation.t.i.w, "refused to click a selling button");
            return;
        }
        minecraftClient.interactionManager.clickSlot(screenHandler.syncId, n2, 0, SlotActionType.PICKUP, minecraftClient.player);
        this.U = this.e;
    }

    private int H(MinecraftClient minecraftClient) {
        int n2 = 0;
        PlayerInventory playerInventory = minecraftClient.player.getInventory();
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!this.g(playerInventory.getStack(i2))) continue;
            n2 += playerInventory.getStack(i2).getCount();
        }
        if (this.g(minecraftClient.player.getOffHandStack())) {
            n2 += minecraftClient.player.getOffHandStack().getCount();
        }
        return n2;
    }

    private static int s(MinecraftClient minecraftClient) {
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!minecraftClient.player.getInventory().getStack(i2).isEmpty()) continue;
            ++n2;
        }
        return n2;
    }

    private static int r(MinecraftClient minecraftClient) {
        int n2 = 0;
        for (int i2 = 0; i2 < 9; ++i2) {
            if (!minecraftClient.player.getInventory().getStack(i2).isEmpty()) continue;
            ++n2;
        }
        return n2;
    }

    private i E(i i2, String string) {
        this.j = i2;
        this.E = string == null ? "" : string;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.K && minecraftClient.player != null && minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler && minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty()) {
            minecraftClient.player.closeHandledScreen();
        }
        this.K = false;
        BlacklistLog.info((String)this.d, (String)"Buying {} ended: {}{}; bought {} for {}", (Object[])new Object[]{this.H(), i2, this.E.isEmpty() ? "" : " (" + this.E + ")", this.M, com.blacklist.loader.features.automation.o.w(this.D)});
        return this.j;
    }

    public static enum i {

        m,
        S,
        L,
        w;

    }

    private static enum w {

        H,
        a,
        Y,
        d,
        M;

    }

    public static final class n {
        private final int z;
        private final int L;
        private final long s;
        private final int l;

        public n(int n2, int n3, long l5, int n4) {
            this.z = n2;
            this.L = n3;
            this.s = l5;
            this.l = n4;
        }




        public int H() {
            return this.z;
        }

        public int V() {
            return this.L;
        }

        public long i() {
            return this.s;
        }

        public int q() {
            return this.l;
        }
    }
}

