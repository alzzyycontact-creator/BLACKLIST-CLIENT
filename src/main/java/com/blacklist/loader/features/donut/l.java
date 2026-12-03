/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.InteractionGeometry
 *  com.blacklist.control.MovementControl
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.Swings
 *  com.blacklist.finding.OrderMenus
 *  com.blacklist.finding.OrderMenus$Control
 *  com.blacklist.finding.OrderMenus$Menu
 *  com.blacklist.loader.OrderRun
 *  com.blacklist.loader.OrderRun$Host
 *  com.blacklist.module.Module
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.control.InteractionController;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.control.MovementControl;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.Swings;
import com.blacklist.finding.OrderMenus;
import com.blacklist.loader.OrderRun;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.ShulkerBoxScreen;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;

public final class l
implements OrderRun {
    private static final int d = 20;
    private static final int p = 60;
    private static final int Jo = 60;
    private static final int Jg = 120;
    private static final int Jp = 50;
    private static final int JW = 3;
    private static final int u = 3;
    private OrderRun.Host V;
    private Module i;
    private MinecraftClient mV;
    private Set<BlockPos> Jw;
    private Set<BlockPos> c;
    private Map<BlockPos, Integer> JZ;
    private Map<BlockPos, Object> Y;
    private String jV;
    private Item Jq;
    private Object A;
    private Object JX;
    private Object J0;
    private j I;
    private String q = "";
    private String G = "";
    private Vec3d JY;
    private float y;
    private float a;
    private float e;
    private final Set<String> J4 = new HashSet<String>();
    private final Set<Integer> R = new HashSet<Integer>();
    private boolean Jz;
    private boolean Ji;
    private boolean l;
    private boolean JV;
    private int H;
    private int J3;
    private int M;
    private int K;
    private int N;
    private int b;
    private int Ja;
    private int X;
    private int r;
    private m E;
    private int D;
    private int P;
    private int C;
    private ScreenHandler Jk;
    private ScreenHandler T;
    private int J;
    private int s;
    private int n;
    private int JH;
    private BlockPos v;
    private double z;
    private int W;
    private int JF;
    private int o;
    private int L;
    private boolean B;
    private boolean Jt;
    private boolean JR;
    private int k;
    private int f;
    private int g;
    private int JT;
    private boolean JA;
    private boolean Q;
    private boolean Z;
    private boolean JU;
    private Vec3d JG;
    private final Set<Vec3d> S = new HashSet<Vec3d>();
    private boolean x;
    private boolean h;
    private int O;
    private int F;
    private int w;
    private int J7;
    private int U;
    private int t;

    public void attach(OrderRun.Host host, Object object) {
        l l5;
        this.V = host;
        this.i = host.module();
        this.mV = MinecraftClient.getInstance();
        this.Jw = host.full();
        this.c = host.unavailable();
        this.JZ = host.room();
        this.Y = host.scannedBoxes();
        if (object instanceof l && (l5 = (l)object) != this) {
            this.y(l5);
        }
    }

    private void y(l l5) {
        this.A = l5.A;
        this.JX = l5.JX;
        this.J0 = l5.J0;
        this.q = l5.q;
        this.G = l5.G;
        this.JY = l5.JY;
        this.y = l5.y;
        this.a = l5.a;
        this.e = l5.e;
        this.J4.addAll(l5.J4);
        this.R.addAll(l5.R);
        this.Jz = l5.Jz;
        this.Ji = l5.Ji;
        this.J3 = l5.J3;
        this.K = l5.K;
        this.r = l5.r;
        this.D = l5.D;
        this.P = l5.P;
        this.C = l5.C;
        this.z = l5.z;
        this.W = l5.W;
        this.JF = l5.JF;
        this.o = l5.o;
        this.L = l5.L;
        this.k = l5.k;
        this.f = l5.f;
        this.g = l5.g;
        this.JT = l5.JT;
        this.JA = l5.JA;
        this.Q = l5.Q;
        this.JU = l5.JU;
        this.x = l5.x;
        this.h = l5.h;
        this.O = l5.O;
        this.F = l5.F;
        this.w = l5.w;
        this.J7 = l5.J7;
        this.U = l5.U;
        this.t = l5.t;
        BlacklistLog.debug((String)"OrderDropper", (String)"Run progress carried to a new instance: pages={} stored={} trips={}", (Object[])new Object[]{this.k, this.g, this.JT});
    }

    public Object progress() {
        return this;
    }

    public boolean running() {
        return this.I != null;
    }

    public PlayerInput walkKeys() {
        return this.B ? new PlayerInput(true, false, false, false, this.Jt, this.JR, false) : null;
    }

    public String visitLabel(BlockPos blockPos) {
        if (!blockPos.equals(this.v) || this.I != com.blacklist.loader.features.donut.l.j.l && this.I != com.blacklist.loader.features.donut.l.j.W && this.I != com.blacklist.loader.features.donut.l.j.g) {
            return null;
        }
        return this.JA ? "Scanning" : (this.I == com.blacklist.loader.features.donut.l.j.g ? "Filling" : (this.I == com.blacklist.loader.features.donut.l.j.l ? "Next" : "Opening"));
    }

    public void reset() {
        this.a();
        this.T();
    }

    public void close() {
        if (this.I != null) {
            this.disable();
        } else {
            this.a();
        }
    }

    private boolean f() {
        return this.V.fill();
    }

    private void f(String string) {
        this.V.status(string);
    }

    private void Y(String string) {
        this.V.say(string);
    }

    private void U(String string) {
        this.V.sayAlways(string);
    }

    public void enable() {
        boolean bl;
        if (!this.V.inGame() || this.mV.player.networkHandler == null) {
            return;
        }
        String string = OrderMenus.itemId((String)this.V.item());
        boolean bl2 = bl = this.V.resumable() && this.A == this.mV.player && this.JX == this.mV.world && this.J0 == this.mV.player.networkHandler && this.q.equals(string) && this.f();
        if (!bl) {
            this.T();
            this.V.resumable(false);
        }
        this.q = string;
        if (this.q.isEmpty() || !Registries.ITEM.containsId(Identifier.tryParse(this.q))) {
            this.W("Choose the Order Item first, for example totem_of_undying, or hold it and use the held-item button.");
            return;
        }
        if (this.f() && !Registries.ITEM.get(Identifier.of(this.q)).canBeNested()) {
            this.W("This item cannot go inside a shulker box. Choose Drop Only for shulker box orders.");
            return;
        }
        if (this.f() && this.V.shulkers().isEmpty()) {
            this.W("Select at least one placed shulker box first: look at it and press the Select Shulker Key.");
            return;
        }
        this.A = this.mV.player;
        this.JX = this.mV.world;
        this.J0 = this.mV.player.networkHandler;
        if (!bl) {
            this.JY = this.mV.player.getEntityPos();
            this.y = this.mV.player.getYaw();
            this.a = this.mV.player.getPitch();
            for (int i2 = 0; i2 < 36; ++i2) {
                if (!this.P(this.mV.player.getInventory().getStack(i2))) continue;
                this.R.add(i2);
            }
        }
        this.e = this.U();
        if (bl && this.Q) {
            this.Jz = false;
            this.Q = false;
        }
        this.V.resumable(this.f());
        this.c.clear();
        this.D();
        boolean bl3 = this.JA = this.f() && this.V.shulkers().stream().anyMatch(blockPos -> !this.JZ.containsKey(blockPos) && !this.c.contains(blockPos));
        if (this.JA) {
            this.p();
        } else if (bl && this.b()) {
            this.p();
        } else {
            this.i(bl ? com.blacklist.loader.features.donut.l.j.M : com.blacklist.loader.features.donut.l.j.h);
        }
        this.Y(this.f() ? (bl ? "Resumed. " : "Started. ") + "Emptying " + this.q + " orders into " + this.V.shulkers().size() + " shulkers." : "Started. Dropping every page of your " + this.q + " orders here.");
        BlacklistLog.info((String)"OrderDropper", (String)"Started mode={} item={} shulkers={} start={}", (Object[])new Object[]{this.V.mode(), this.q, this.V.shulkers().size(), this.JY});
    }

    public void disable() {
        if (this.A != null && this.V.inGame() && this.mV.player == this.A && this.mV.player.currentScreenHandler != this.mV.player.playerScreenHandler && this.mV.player.currentScreenHandler.getCursorStack().isEmpty() && this.r()) {
            this.mV.player.closeHandledScreen();
        }
        if (this.v != null && (this.I == com.blacklist.loader.features.donut.l.j.g || this.x || this.J7 > 0)) {
            this.JZ.remove(this.v);
        }
        this.a();
        this.I = null;
        this.JR = false;
        this.Jt = false;
        this.B = false;
        this.E = null;
        this.M = 0;
        this.JV = false;
        this.l = false;
        this.X = 0;
        this.Ja = 0;
        this.b = 0;
        this.N = 0;
        this.H = 0;
        this.v = null;
        this.JG = null;
        this.S.clear();
        this.t();
    }

    private void T() {
        this.J0 = null;
        this.JX = null;
        this.A = null;
        this.I = null;
        this.JY = null;
        this.f("Idle");
        this.J4.clear();
        this.R.clear();
        this.JV = false;
        this.l = false;
        this.Ji = false;
        this.Jz = false;
        this.r = 0;
        this.X = 0;
        this.Ja = 0;
        this.b = 0;
        this.N = 0;
        this.K = 0;
        this.M = 0;
        this.J3 = 0;
        this.H = 0;
        this.E = null;
        this.C = 0;
        this.v = null;
        this.G = "";
        this.L = 0;
        this.o = 0;
        this.JF = 0;
        this.W = 0;
        this.JR = false;
        this.Jt = false;
        this.B = false;
        this.JT = 0;
        this.g = 0;
        this.f = 0;
        this.k = 0;
        this.Q = false;
        this.h = false;
        this.x = false;
        this.JA = false;
        this.JG = null;
        this.t = 0;
        this.U = 0;
        this.J7 = 0;
        this.w = 0;
        this.F = 0;
        this.O = 0;
        this.S.clear();
        this.t();
    }

    public void tick() {
        this.JR = false;
        this.Jt = false;
        this.B = false;
        if (this.I == null || !this.V.inGame() || this.mV.player.networkHandler == null) {
            return;
        }
        if (this.mV.player != this.A || this.mV.world != this.JX || this.mV.player.networkHandler != this.J0) {
            this.x("The world changed.");
            return;
        }
        this.x();
        if (!this.mV.player.isAlive()) {
            this.x("You died.");
            return;
        }
        float f2 = this.U();
        if (this.V.stopWhenHurt() && f2 < this.e - 0.01f) {
            this.x("You took damage.");
            return;
        }
        this.e = f2;
        if (this.g()) {
            this.x("You moved.");
            return;
        }
        if (this.JY != null && this.mV.player.getY() < this.JY.y - 2.5) {
            this.x("You fell below the start spot.");
            return;
        }
        if (this.I != com.blacklist.loader.features.donut.l.j.h && this.mV.currentScreen instanceof GenericContainerScreen && OrderMenus.menu((String)this.mV.currentScreen.getTitle().getString()) != OrderMenus.Menu.OTHER) {
            this.f("Closing Orders before continuing");
            if (++this.H > 100) {
                this.x("The Orders menu kept reopening.");
                return;
            }
            if (this.H % 4 == 1) {
                this.X();
            }
            return;
        }
        ++this.K;
        switch (this.I.ordinal()) {
            case 0: {
                this.A();
                break;
            }
            case 1: {
                this.l();
                break;
            }
            case 2: {
                this.m();
                break;
            }
            case 3: {
                this.S();
                break;
            }
            case 4: {
                this.e();
                break;
            }
            case 5: {
                this.K();
                break;
            }
            case 6: {
                this.z();
            }
        }
    }

    private void A() {
        if (this.M > 0) {
            --this.M;
            return;
        }
        Screen screen2 = this.mV.currentScreen;
        if (this.JV) {
            if (screen2 != null) {
                this.N = 0;
                if (++this.H > 100) {
                    this.x("The Orders menu kept reopening.");
                    return;
                }
                if (this.H % 4 == 1 && this.r()) {
                    this.X();
                }
                return;
            }
            if (++this.N < 4) {
                return;
            }
            this.JV = false;
        }
        if (screen2 == null) {
            if (this.E != null) {
                this.E = null;
            }
            if (this.f()) {
                if (this.Ji) {
                    this.i(com.blacklist.loader.features.donut.l.j.Z);
                    return;
                }
                if (this.Y() == 0) {
                    if (this.b()) {
                        this.p();
                    } else {
                        this.x("Your inventory is full of other items. Make room and enable again.");
                    }
                    return;
                }
                if (this.P() > 0) {
                    this.i(com.blacklist.loader.features.donut.l.j.Z);
                    return;
                }
                if (this.Jz) {
                    this.H();
                    return;
                }
                if (this.mV.player.getPitch() < 88.0f) {
                    this.f("Looking down");
                    RotationController.request((Module)this.i, (RotationController.Owner)RotationController.Owner.ORDERS, (float)this.mV.player.getYaw(), (float)90.0f, (double)0.5);
                    return;
                }
            } else if (this.Jz) {
                this.o();
                return;
            }
            if (++this.N < 5) {
                return;
            }
            if (this.b > 0 && ++this.b < 60) {
                return;
            }
            if (++this.Ja > 3) {
                this.x("The /orders menu did not open after 3 tries.");
                return;
            }
            this.f("Opening /orders");
            this.mV.player.networkHandler.sendChatCommand("orders");
            this.b = 1;
            BlacklistLog.debug((String)"OrderDropper", (String)"Sent /orders (attempt {})", (Object[])new Object[]{this.Ja});
            return;
        }
        this.N = 0;
        if (!(screen2 instanceof HandledScreen)) {
            this.f("Waiting for the open screen to close");
            return;
        }
        GenericContainerScreenHandler genericContainerScreenHandler = this.W();
        if (genericContainerScreenHandler == null) {
            this.x("A different menu opened: " + screen2.getTitle().getString() + ".");
            return;
        }
        this.b = 0;
        this.Ja = 0;
        if (this.E != null) {
            boolean bl;
            boolean bl2 = bl = genericContainerScreenHandler.syncId != this.D || com.blacklist.loader.features.donut.l.z(genericContainerScreenHandler) != this.P;
            if (bl) {
                this.E = null;
                this.M = this.N();
                this.X = 0;
                return;
            }
            if (++this.C <= (this.E == com.blacklist.loader.features.donut.l.m.g ? 20 : 60)) {
                return;
            }
            if (this.E == com.blacklist.loader.features.donut.l.m.g && ++this.X <= 3) {
                this.E = null;
                return;
            }
            this.x("The server did not respond to a menu click.");
            return;
        }
        ItemStack itemStack = genericContainerScreenHandler.getCursorStack();
        if (!(itemStack.isEmpty() || this.P(itemStack) && OrderMenus.menu((String)screen2.getTitle().getString()) == OrderMenus.Menu.COLLECT)) {
            if (++this.J3 > 60) {
                this.x("The cursor still holds " + itemStack.getName().getString() + ".");
            }
            return;
        }
        this.J3 = 0;
        OrderMenus.Menu menu = OrderMenus.menu((String)screen2.getTitle().getString());
        if (!this.R(genericContainerScreenHandler, menu)) {
            return;
        }
        switch (menu) {
            case MAIN: {
                this.f("Opening Your Orders");
                this.f(genericContainerScreenHandler, OrderMenus.Control.YOUR_ORDERS, com.blacklist.loader.features.donut.l.m.g);
                break;
            }
            case YOUR_ORDERS: {
                this.R(genericContainerScreenHandler);
                break;
            }
            case EDIT_ORDER: {
                this.f("Opening Collect");
                this.f(genericContainerScreenHandler, OrderMenus.Control.COLLECT, com.blacklist.loader.features.donut.l.m.g);
                break;
            }
            case COLLECT: {
                this.K(genericContainerScreenHandler);
                break;
            }
            case OTHER: {
                this.x("An unexpected Orders menu opened: " + screen2.getTitle().getString() + ".");
            }
        }
    }

    public void ordersMenuContent(int n2) {
        if (this.I != com.blacklist.loader.features.donut.l.j.h || this.mV == null || this.mV.player == null) {
            return;
        }
        ScreenHandler screenHandler = this.mV.player.currentScreenHandler;
        if (screenHandler instanceof GenericContainerScreenHandler && screenHandler.syncId == n2) {
            this.Jk = screenHandler;
            this.s = 0;
        }
    }

    private void t() {
        this.T = null;
        this.Jk = null;
        this.JH = 0;
        this.n = 0;
        this.s = 0;
        this.J = 0;
    }

    private boolean R(GenericContainerScreenHandler genericContainerScreenHandler, OrderMenus.Menu menu) {
        int n2 = com.blacklist.loader.features.donut.l.z(genericContainerScreenHandler);
        if (this.T != genericContainerScreenHandler || this.J != n2) {
            this.T = genericContainerScreenHandler;
            this.J = n2;
            this.s = 0;
        } else {
            ++this.s;
        }
        String string = null;
        if (this.Jk != genericContainerScreenHandler) {
            string = "server contents";
        } else if (this.s < 2) {
            string = "settled contents";
        } else if (menu == OrderMenus.Menu.MAIN && this.Y(genericContainerScreenHandler, OrderMenus.Control.YOUR_ORDERS) == -1) {
            string = "YOUR_ORDERS button";
        } else if (menu == OrderMenus.Menu.EDIT_ORDER && this.Y(genericContainerScreenHandler, OrderMenus.Control.COLLECT) == -1) {
            string = "COLLECT button";
        } else if (menu == OrderMenus.Menu.YOUR_ORDERS) {
            boolean bl = false;
            for (int i2 = 0; i2 < Math.min(45, genericContainerScreenHandler.getRows() * 9); ++i2) {
                if (genericContainerScreenHandler.getSlot(i2).getStack().isEmpty()) continue;
                bl = true;
                break;
            }
            if (!bl) {
                string = "your order entries or empty-order placeholders";
            }
        }
        if (string == null) {
            this.n = 0;
            return true;
        }
        this.f("Waiting for Orders: " + string);
        if (++this.n <= 60) {
            return false;
        }
        if (++this.JH > 3) {
            this.x("The Orders menu did not load " + string + " after 3 reloads. Progress retained.");
            return false;
        }
        BlacklistLog.warn((String)"OrderDropper", (String)"Reloading Orders: missing={} title={} id={} synced={} retry={}/{}", (Object[])new Object[]{string, this.mV.currentScreen.getTitle().getString(), genericContainerScreenHandler.syncId, this.Jk == genericContainerScreenHandler, this.JH, 3});
        this.n = 0;
        this.Z();
        return false;
    }

    private void R(GenericContainerScreenHandler genericContainerScreenHandler) {
        for (int i2 = 0; i2 < 45 && i2 < genericContainerScreenHandler.getRows() * 9; ++i2) {
            String string;
            ItemStack itemStack = genericContainerScreenHandler.getSlot(i2).getStack();
            if (itemStack.isEmpty() || !OrderMenus.ownOrder((String)com.blacklist.loader.features.donut.l.O(itemStack), (String)this.q, com.blacklist.loader.features.donut.l.E(itemStack)) || this.J4.contains(string = com.blacklist.loader.features.donut.l.N(itemStack))) continue;
            this.G = string;
            this.r = 0;
            this.f("Opening your " + itemStack.getName().getString() + " order");
            BlacklistLog.debug((String)"OrderDropper", (String)"Opening order in slot {}: {}", (Object[])new Object[]{i2, string});
            this.s(genericContainerScreenHandler, i2, SlotActionType.PICKUP, com.blacklist.loader.features.donut.l.m.g);
            return;
        }
        this.Jz = true;
        this.Y(this.J4.isEmpty() ? "You have no " + this.q + " orders with items to collect." : "All " + this.q + " orders are empty.");
        BlacklistLog.info((String)"OrderDropper", (String)"Orders finished; emptied={} pages={} taken={}", (Object[])new Object[]{this.J4.size(), this.k, this.f});
        this.Z();
    }

    private void K(GenericContainerScreenHandler genericContainerScreenHandler) {
        int n2;
        int n3 = 0;
        int n4 = -1;
        for (n2 = 0; n2 < 45; ++n2) {
            if (genericContainerScreenHandler.getSlot(n2).getStack().isEmpty()) continue;
            ++n3;
            if (n4 >= 0) continue;
            n4 = n2;
        }
        n2 = this.Y(genericContainerScreenHandler, OrderMenus.Control.DROP);
        int n5 = this.Y(genericContainerScreenHandler, OrderMenus.Control.NEXT_PAGE);
        if (!genericContainerScreenHandler.getCursorStack().isEmpty()) {
            this.J(genericContainerScreenHandler);
            return;
        }
        if (n3 == 0) {
            if (n5 >= 0 && ++this.r <= 3) {
                this.f("Next page");
                this.f(genericContainerScreenHandler, OrderMenus.Control.NEXT_PAGE, com.blacklist.loader.features.donut.l.m.A);
                return;
            }
            this.J4.add(this.G);
            this.Y("Order emptied.");
            BlacklistLog.info((String)"OrderDropper", (String)"Order emptied after {} pages: {}", (Object[])new Object[]{this.k, this.G});
            this.y();
            return;
        }
        this.r = 0;
        if (n2 >= 0) {
            if (this.f() && this.Ji) {
                this.Z();
                return;
            }
            if (this.f() && n3 + this.d() > this.C()) {
                this.Y("The selected shulkers have room for " + this.C() + " stacks; this page has " + n3 + ". Select more shulkers to continue.");
                BlacklistLog.info((String)"OrderDropper", (String)"Not dropping: page={} carrying={} room={}", (Object[])new Object[]{n3, this.d(), this.C()});
                this.Jz = true;
                this.Q = true;
                this.Z();
                return;
            }
            this.f("Dropping page " + (this.k + 1));
            this.f(genericContainerScreenHandler, OrderMenus.Control.DROP, com.blacklist.loader.features.donut.l.m.A);
            ++this.k;
            this.Ji = true;
            BlacklistLog.debug((String)"OrderDropper", (String)"Dropped page {} ({} stacks)", (Object[])new Object[]{this.k, n3});
            return;
        }
        if (this.Y() == 0) {
            if (this.f() && this.b()) {
                this.Z();
                return;
            }
            this.x("This order has no Drop button and your inventory is full. Make room and enable again.");
            return;
        }
        this.f("Taking items");
        this.s(genericContainerScreenHandler, n4, SlotActionType.PICKUP, com.blacklist.loader.features.donut.l.m.A);
    }

    private void J(GenericContainerScreenHandler genericContainerScreenHandler) {
        for (int i2 = genericContainerScreenHandler.getRows() * 9; i2 < genericContainerScreenHandler.slots.size(); ++i2) {
            Slot slot2 = genericContainerScreenHandler.getSlot(i2);
            if (slot2.inventory != this.mV.player.getInventory() || slot2.getIndex() >= 36 || !slot2.getStack().isEmpty()) continue;
            this.s(genericContainerScreenHandler, i2, SlotActionType.PICKUP, com.blacklist.loader.features.donut.l.m.A);
            ++this.f;
            return;
        }
        this.x("No empty inventory slot for the item on the cursor.");
    }

    private int Y(GenericContainerScreenHandler genericContainerScreenHandler, OrderMenus.Control control) {
        int n2;
        int n3 = -1;
        int n4 = n2 = genericContainerScreenHandler.getRows() == 6 ? 45 : 0;
        while (n2 < genericContainerScreenHandler.getRows() * 9) {
            ItemStack itemStack = genericContainerScreenHandler.getSlot(n2).getStack();
            if (!itemStack.isEmpty() && OrderMenus.control((String)com.blacklist.loader.features.donut.l.O(itemStack), (String)itemStack.getName().getString()) == control) {
                if (n3 >= 0) {
                    return -2;
                }
                n3 = n2;
            }
            ++n2;
        }
        return n3;
    }

    private void f(GenericContainerScreenHandler genericContainerScreenHandler, OrderMenus.Control control, m m10) {
        int n2 = this.Y(genericContainerScreenHandler, control);
        if (n2 == -2) {
            this.x("Two " + String.valueOf(control) + " buttons found; this menu layout needs review.");
            return;
        }
        if (n2 < 0) {
            this.x("No " + String.valueOf(control) + " button in this menu.");
            return;
        }
        this.s(genericContainerScreenHandler, n2, SlotActionType.PICKUP, m10);
    }

    private void s(ScreenHandler screenHandler, int n2, SlotActionType slotActionType, m m10) {
        ItemStack itemStack = screenHandler.getSlot(n2).getStack();
        if (n2 < 54 && screenHandler instanceof GenericContainerScreenHandler && OrderMenus.control((String)com.blacklist.loader.features.donut.l.O(itemStack), (String)itemStack.getName().getString()) == OrderMenus.Control.SELL) {
            this.x("Refused to click a Sell button.");
            return;
        }
        this.E = m10;
        this.D = screenHandler.syncId;
        this.C = 0;
        this.JH = 0;
        this.n = 0;
        this.mV.interactionManager.clickSlot(screenHandler.syncId, n2, 0, slotActionType, this.mV.player);
        this.P = com.blacklist.loader.features.donut.l.z(screenHandler);
    }

    private void y() {
        this.G = "";
        this.r = 0;
        this.Z();
    }

    private void Z() {
        this.JV = true;
        this.H = 0;
        this.E = null;
        this.N = 0;
        this.b = 0;
        this.Ja = 0;
        this.X();
    }

    private void X() {
        if (this.mV.player.currentScreenHandler != this.mV.player.playerScreenHandler && this.mV.player.currentScreenHandler.getCursorStack().isEmpty()) {
            this.mV.player.closeHandledScreen();
        }
    }

    private GenericContainerScreenHandler W() {
        GenericContainerScreenHandler genericContainerScreenHandler;
        GenericContainerScreen genericContainerScreen;
        Object object;
        block3: {
            block2: {
                object = this.mV.currentScreen;
                if (!(object instanceof GenericContainerScreen)) break block2;
                genericContainerScreen = (GenericContainerScreen)object;
                object = this.mV.player.currentScreenHandler;
                if (!(object instanceof GenericContainerScreenHandler)) break block2;
                genericContainerScreenHandler = (GenericContainerScreenHandler)object;
                if (genericContainerScreen.getScreenHandler() == genericContainerScreenHandler && (genericContainerScreenHandler.getRows() == 6 || genericContainerScreenHandler.getRows() == 3)) break block3;
            }
            return null;
        }
        object = OrderMenus.menu((String)genericContainerScreen.getTitle().getString());
        return object == OrderMenus.Menu.OTHER && !OrderMenus.plain((String)genericContainerScreen.getTitle().getString()).startsWith("orders") ? null : genericContainerScreenHandler;
    }

    private boolean r() {
        if (this.mV.currentScreen instanceof ShulkerBoxScreen) {
            return this.v != null;
        }
        return this.mV.currentScreen != null && OrderMenus.menu((String)this.mV.currentScreen.getTitle().getString()) != OrderMenus.Menu.OTHER;
    }

    private void l() {
        this.f("Picking up items");
        int n2 = this.P();
        if (this.Y() > 0 && this.K < 120 && (n2 > 0 || this.K < 10)) {
            return;
        }
        if (n2 > 0 && this.Y() > 0) {
            BlacklistLog.warn((String)"OrderDropper", (String)"{} item stacks stayed out of pickup reach", (Object[])new Object[]{n2});
        }
        if (this.Y() == 0 || this.Jz && this.b()) {
            this.p();
            return;
        }
        if (n2 > 0 && !this.b()) {
            this.x("The dropped items landed out of pickup reach.");
            return;
        }
        if (this.Jz) {
            this.H();
            return;
        }
        this.B();
    }

    private void B() {
        this.Ji = false;
        this.i(com.blacklist.loader.features.donut.l.j.h);
    }

    private void H() {
        if (this.b()) {
            this.p();
        } else {
            this.o();
        }
    }

    private void p() {
        this.v = null;
        this.D();
        Vec3d vec3d = this.mV.player.getEntityPos();
        double d2 = Double.MAX_VALUE;
        for (BlockPos blockPos : this.V.shulkers()) {
            double d3;
            if (this.c.contains(blockPos) || (!this.JA ? this.Jw.contains(blockPos) : this.JZ.containsKey(blockPos)) || !((d3 = Vec3d.ofCenter(blockPos).squaredDistanceTo(vec3d)) < d2)) continue;
            d2 = d3;
            this.v = blockPos;
        }
        if (this.v == null) {
            if (this.JA) {
                this.JA = false;
                this.i(com.blacklist.loader.features.donut.l.j.M);
                return;
            }
            this.Q = true;
            if (this.p(this.JY) > 0.4) {
                this.i(com.blacklist.loader.features.donut.l.j.M);
                this.Y("No usable shulkers remain; walking back.");
                this.Jz = true;
                return;
            }
            this.x("No usable shulkers remain. Select more or rescan, then enable again.");
            return;
        }
        if (!this.JA) {
            ++this.JT;
        }
        this.h = false;
        this.x = false;
        this.t = 0;
        this.U = 0;
        this.J7 = 0;
        this.w = 0;
        this.JG = null;
        this.S.clear();
        this.z = Double.MAX_VALUE;
        this.W = 0;
        this.i(com.blacklist.loader.features.donut.l.j.l);
        BlacklistLog.debug((String)"OrderDropper", (String)"Trip {} to shulker {} carrying {} stacks", (Object[])new Object[]{this.JT, this.v.toShortString(), this.d()});
    }

    private void m() {
        if (!this.M(this.v)) {
            this.P("is missing or unloaded");
            return;
        }
        if (this.mV.currentScreen != null) {
            this.f("Close the screen to continue");
            return;
        }
        if (this.v()) {
            return;
        }
        this.f(this.JA ? "Walking to scan shulker" : "Walking to shulker");
        if (this.F() && this.G(this.mV.player.getEyePos()) != null) {
            this.L = 0;
            this.JF = 0;
            this.l = false;
            this.i(com.blacklist.loader.features.donut.l.j.W);
            return;
        }
        if (this.JG != null && this.p(this.JG) < 0.15 && Math.abs(this.mV.player.getY() - this.JG.y) < 0.35) {
            this.S.add(this.JG);
            BlacklistLog.debug((String)"OrderDropper", (String)"Replanning shulker {} from eye={} after arriving at {}", (Object[])new Object[]{this.v.toShortString(), this.mV.player.getEyePos(), this.JG});
            this.JG = null;
        }
        if (this.JG == null) {
            this.JG = this.j();
            this.z = Double.MAX_VALUE;
            this.W = 0;
        }
        if (this.JG == null) {
            BlacklistLog.warn((String)"OrderDropper", (String)"No visible standing spot for {}: eye={} reach={} tried={}", (Object[])new Object[]{this.v.toShortString(), this.mV.player.getEyePos(), this.h(), this.S.size()});
            this.P("has no clear reachable standing spot");
            return;
        }
        this.x(this.JG, 0.1);
    }

    private void S() {
        Object object;
        Object object2;
        if (!this.M(this.v)) {
            this.P("is missing or unloaded");
            return;
        }
        Object object3 = this.mV.currentScreen;
        if (object3 instanceof ShulkerBoxScreen) {
            object2 = (ShulkerBoxScreen)object3;
            object3 = this.mV.player.currentScreenHandler;
            if (object3 instanceof ShulkerBoxScreenHandler) {
                object = (ShulkerBoxScreenHandler)object3;
                if (((HandledScreen)object2).getScreenHandler() == object) {
                    this.l = false;
                    this.M = this.N();
                    this.i(com.blacklist.loader.features.donut.l.j.g);
                    return;
                }
            }
        }
        if (!this.F() && !this.l) {
            this.JG = null;
            this.z = Double.MAX_VALUE;
            this.W = 0;
            this.i(com.blacklist.loader.features.donut.l.j.l);
            return;
        }
        this.f("Opening shulker");
        if (this.l) {
            if (++this.o <= 60) {
                return;
            }
            this.l = false;
            if (++this.L >= 3) {
                this.P("did not open");
                return;
            }
        }
        if (this.mV.currentScreen != null) {
            return;
        }
        if (this.v()) {
            return;
        }
        object2 = this.G(this.mV.player.getEyePos());
        if (object2 == null) {
            this.JG = null;
            this.i(com.blacklist.loader.features.donut.l.j.l);
            return;
        }
        object = com.blacklist.loader.features.donut.l.x(this.v, (BlockHitResult)object2);
        object3 = RotationController.toward((Vec3d)this.mV.player.getEyePos(), (Vec3d)object);
        RotationController.request((Module)this.i, (RotationController.Owner)RotationController.Owner.ORDERS, (float)object3[0], (float)object3[1], (double)0.5);
        BlockHitResult blockHitResult = InteractionController.blockHit((BlockPos)this.v, (double)this.h());
        if (blockHitResult == null) {
            this.JF = 0;
            if (this.K > 60) {
                this.P("could not be aimed at");
            }
            return;
        }
        if (++this.JF < 2 || this.mV.player.isSneaking()) {
            return;
        }
        boolean bl = InteractionController.useNow((Module)this.i, () -> {
            if (this.mV.interactionManager.interactBlock(this.mV.player, Hand.MAIN_HAND, blockHitResult).isAccepted()) {
                Swings.use((LivingEntity)this.mV.player, (Hand)Hand.MAIN_HAND);
            }
        }, () -> this.mV.currentScreen == null);
        if (bl) {
            this.l = true;
            this.o = 0;
        }
    }

    private void e() {
        int n2;
        ShulkerBoxScreenHandler shulkerBoxScreenHandler;
        block20: {
            block19: {
                Object object = this.mV.currentScreen;
                if (!(object instanceof ShulkerBoxScreen)) break block19;
                ShulkerBoxScreen shulkerBoxScreen = (ShulkerBoxScreen)object;
                object = this.mV.player.currentScreenHandler;
                if (!(object instanceof ShulkerBoxScreenHandler)) break block19;
                shulkerBoxScreenHandler = (ShulkerBoxScreenHandler)object;
                if (shulkerBoxScreen.getScreenHandler() == shulkerBoxScreenHandler) break block20;
            }
            this.JZ.remove(this.v);
            if (++this.t > 3) {
                this.P("kept closing before filling finished");
                return;
            }
            this.JG = null;
            this.z = Double.MAX_VALUE;
            this.W = 0;
            this.i(com.blacklist.loader.features.donut.l.j.l);
            return;
        }
        this.f(this.JA ? "Scanning shulker" : "Filling shulker");
        if (!shulkerBoxScreenHandler.getCursorStack().isEmpty()) {
            this.x("The cursor holds an item inside the shulker.");
            return;
        }
        if (this.M > 0 && --this.M > 0) {
            return;
        }
        if (this.JA) {
            this.N(shulkerBoxScreenHandler);
            this.mV.player.closeHandledScreen();
            this.p();
            return;
        }
        if (this.x) {
            int n3 = this.i(shulkerBoxScreenHandler);
            int n4 = this.Y(shulkerBoxScreenHandler);
            int n5 = Math.max(0, n3 - this.O);
            this.g += Math.max(0, n4 - this.F);
            BlacklistLog.info((String)"OrderDropper", (String)"Verified shulker {}: items added={} ({} -> {}), carrying={} stacks", (Object[])new Object[]{this.v.toShortString(), n5, this.O, n3, this.d()});
            this.O = n3;
            this.F = n4;
            this.N(shulkerBoxScreenHandler);
            this.x = false;
            this.J7 = 0;
            if (n5 > 0) {
                this.U = 0;
            } else if (++this.U > 3 && this.b()) {
                this.x("Shulker transfers kept being rejected. Progress retained; check the server and enable again.");
                return;
            }
        }
        if (!this.h) {
            this.O = this.i(shulkerBoxScreenHandler);
            this.F = this.Y(shulkerBoxScreenHandler);
            this.h = true;
        }
        if (this.J7 >= 36) {
            this.w();
            return;
        }
        for (n2 = 27; n2 < shulkerBoxScreenHandler.slots.size(); ++n2) {
            Slot slot2 = shulkerBoxScreenHandler.getSlot(n2);
            ItemStack itemStack = slot2.getStack();
            if (!this.P(itemStack) || slot2.inventory == this.mV.player.getInventory() && this.R.contains(slot2.getIndex()) || !this.P(shulkerBoxScreenHandler, itemStack)) continue;
            this.mV.interactionManager.clickSlot(shulkerBoxScreenHandler.syncId, n2, 0, SlotActionType.QUICK_MOVE, this.mV.player);
            ++this.J7;
            this.w = 0;
            this.M = this.V.fillDelay();
            return;
        }
        if (!this.b() && ++this.w < Math.max(10, this.V.fillDelay())) {
            this.f("Waiting for remaining items");
            return;
        }
        if (this.J7 > 0) {
            this.w();
            return;
        }
        this.N(shulkerBoxScreenHandler);
        n2 = this.b() ? 1 : 0;
        if (n2 != 0) {
            this.Jw.add(this.v);
            this.Y("Shulker full (" + this.Jw.size() + "/" + this.V.shulkers().size() + ").");
        }
        this.mV.player.closeHandledScreen();
        BlacklistLog.debug((String)"OrderDropper", (String)"Closed shulker {}; full={} carrying={}", (Object[])new Object[]{this.v.toShortString(), n2 != 0, this.d()});
        if (n2 != 0) {
            this.p();
        } else {
            this.i(com.blacklist.loader.features.donut.l.j.M);
        }
    }

    private void w() {
        this.x = true;
        this.l = false;
        this.L = 0;
        this.JF = 0;
        this.mV.player.closeHandledScreen();
        this.i(com.blacklist.loader.features.donut.l.j.W);
        BlacklistLog.debug((String)"OrderDropper", (String)"Reopening {} to verify transfers", (Object[])new Object[]{this.v.toShortString()});
    }

    private int i(ShulkerBoxScreenHandler shulkerBoxScreenHandler) {
        int n2 = 0;
        for (int i2 = 0; i2 < 27; ++i2) {
            if (!this.P(shulkerBoxScreenHandler.getSlot(i2).getStack())) continue;
            n2 += shulkerBoxScreenHandler.getSlot(i2).getStack().getCount();
        }
        return n2;
    }

    private int Y(ShulkerBoxScreenHandler shulkerBoxScreenHandler) {
        int n2 = 0;
        for (int i2 = 0; i2 < 27; ++i2) {
            if (!this.P(shulkerBoxScreenHandler.getSlot(i2).getStack())) continue;
            ++n2;
        }
        return n2;
    }

    private boolean P(ShulkerBoxScreenHandler shulkerBoxScreenHandler, ItemStack itemStack) {
        for (int i2 = 0; i2 < 27; ++i2) {
            Slot slot2 = shulkerBoxScreenHandler.getSlot(i2);
            ItemStack itemStack2 = slot2.getStack();
            if (!(itemStack2.isEmpty() ? slot2.canInsert(itemStack) : ItemStack.areItemsAndComponentsEqual(itemStack2, itemStack) && itemStack2.getCount() < slot2.getMaxItemCount(itemStack2))) continue;
            return true;
        }
        return false;
    }

    private void P(String string) {
        this.c.add(this.v);
        this.JZ.remove(this.v);
        this.Jw.remove(this.v);
        this.Y("Skipped a shulker that " + string + ".");
        BlacklistLog.warn((String)"OrderDropper", (String)"Shulker {} {}; skipped", (Object[])new Object[]{this.v.toShortString(), string});
        this.p();
    }

    private void K() {
        this.f("Walking back");
        if (this.p(this.JY) > 0.3) {
            this.x(this.JY, 0.3);
            return;
        }
        if (this.f() && this.P() > 0 && this.Y() > 0) {
            this.i(com.blacklist.loader.features.donut.l.j.Z);
            return;
        }
        if (this.b() && this.V.shulkers().stream().anyMatch(blockPos -> !this.Jw.contains(blockPos) && !this.c.contains(blockPos))) {
            this.p();
            return;
        }
        if (!this.Jz) {
            this.B();
            return;
        }
        this.o();
    }

    private void o() {
        if (this.f() && this.p(this.JY) > 0.3) {
            this.i(com.blacklist.loader.features.donut.l.j.M);
            return;
        }
        if (this.f() && (this.b() || this.P() > 0)) {
            this.x("Storage unavailable with items still to store. Select more shulkers or rescan, then enable again.");
            return;
        }
        this.i(com.blacklist.loader.features.donut.l.j.P);
    }

    private void z() {
        this.f("Finishing");
        if (this.f() && this.K < 20 && (Math.abs(MathHelper.wrapDegrees(this.mV.player.getYaw() - this.y)) > 1.0f || Math.abs(this.mV.player.getPitch() - this.a) > 1.0f)) {
            RotationController.request((Module)this.i, (RotationController.Owner)RotationController.Owner.ORDERS, (float)this.y, (float)this.a, (double)0.5);
            return;
        }
        this.U("Done: " + this.k + " pages dropped, " + this.f + " stacks taken" + (String)(this.f() ? ", " + this.g + " stacks stored in " + this.JT + " trips." : "."));
        BlacklistLog.info((String)"OrderDropper", (String)"Finished pages={} taken={} stored={} trips={}", (Object[])new Object[]{this.k, this.f, this.g, this.JT});
        this.V.resumable(false);
        this.i.disable();
    }

    private void x(Vec3d vec3d, double d2) {
        if (this.v()) {
            return;
        }
        double d3 = this.p(vec3d);
        if (d3 < this.z - 0.05) {
            this.z = d3;
            this.W = 0;
        } else if (++this.W > 50) {
            this.x("The way is blocked; stopped where it was.");
            return;
        }
        Vec3d vec3d2 = vec3d.subtract(this.mV.player.getEntityPos());
        float f2 = (float)Math.toDegrees(Math.atan2(vec3d2.z, vec3d2.x)) - 90.0f;
        RotationController.request((Module)this.i, (RotationController.Owner)RotationController.Owner.ORDERS, (float)f2, (float)25.0f, (double)0.35);
        this.B = Math.abs(MathHelper.wrapDegrees(this.mV.player.getYaw() - f2)) < 35.0f;
        this.Jt = this.B && this.mV.player.horizontalCollision && this.mV.player.isOnGround();
        this.JR = d2 > 0.0 && d3 < 1.0;
    }

    private boolean g() {
        if (this.mV.currentScreen != null || !this.mV.isWindowFocused()) {
            return false;
        }
        GameOptions gameOptions = this.mV.options;
        return MovementControl.physicalKeyDown((KeyBinding)gameOptions.forwardKey) || MovementControl.physicalKeyDown((KeyBinding)gameOptions.backKey) || MovementControl.physicalKeyDown((KeyBinding)gameOptions.leftKey) || MovementControl.physicalKeyDown((KeyBinding)gameOptions.rightKey) || MovementControl.physicalKeyDown((KeyBinding)gameOptions.jumpKey);
    }

    private void i(j j2) {
        if (this.I != j2) {
            BlacklistLog.debug((String)"OrderDropper", (String)"Phase {} -> {}", (Object[])new Object[]{this.I, j2});
        }
        this.I = j2;
        this.K = 0;
        if (j2 == com.blacklist.loader.features.donut.l.j.l || j2 == com.blacklist.loader.features.donut.l.j.M) {
            this.z = Double.MAX_VALUE;
            this.W = 0;
        }
    }

    private int N() {
        return this.V.clickDelay();
    }

    private float U() {
        return this.mV.player.getHealth() + this.mV.player.getAbsorptionAmount();
    }

    private double h() {
        return Math.min(this.mV.player.getBlockInteractionRange(), 4.5);
    }

    private double p(Vec3d vec3d) {
        Vec3d vec3d2 = this.mV.player.getEntityPos();
        return Math.hypot(vec3d.x - vec3d2.x, vec3d.z - vec3d2.z);
    }

    private boolean M(BlockPos blockPos) {
        return blockPos != null && this.mV.world.isChunkLoaded(blockPos) && this.mV.world.getBlockState(blockPos).getBlock() instanceof ShulkerBoxBlock;
    }

    private boolean P(ItemStack itemStack) {
        if (itemStack.isEmpty() || this.q.isEmpty()) {
            return false;
        }
        if (!this.q.equals(this.jV)) {
            Identifier identifier = Identifier.tryParse(this.q);
            this.Jq = identifier == null ? null : (Item)Registries.ITEM.getOptionalValue(identifier).orElse(null);
            this.jV = this.q;
        }
        return itemStack.getItem() == this.Jq;
    }

    private int Y() {
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!this.mV.player.getInventory().getStack(i2).isEmpty()) continue;
            ++n2;
        }
        return n2;
    }

    private int d() {
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (this.R.contains(i2) || !this.P(this.mV.player.getInventory().getStack(i2))) continue;
            ++n2;
        }
        return n2;
    }

    private boolean b() {
        return this.d() > 0;
    }

    private int C() {
        this.D();
        int n2 = 0;
        for (BlockPos blockPos : this.V.shulkers()) {
            if (this.Jw.contains(blockPos) || this.c.contains(blockPos)) continue;
            n2 += this.JZ.getOrDefault(blockPos, 0).intValue();
        }
        return n2;
    }

    private void N(ShulkerBoxScreenHandler shulkerBoxScreenHandler) {
        int n2 = 0;
        for (int i2 = 0; i2 < 27; ++i2) {
            if (!shulkerBoxScreenHandler.getSlot(i2).getStack().isEmpty()) continue;
            ++n2;
        }
        this.JZ.put(this.v, n2);
        this.Y.put(this.v, this.mV.world.getBlockEntity(this.v));
        this.c.remove(this.v);
        if (n2 == 0) {
            this.Jw.add(this.v);
        } else {
            this.Jw.remove(this.v);
        }
        BlacklistLog.info((String)"OrderDropper", (String)"Scanned shulker {}: free slots={}", (Object[])new Object[]{this.v.toShortString(), n2});
    }

    private void D() {
        for (BlockPos blockPos : this.V.shulkers()) {
            if (!this.M(blockPos)) {
                if (this.c.add(blockPos)) {
                    BlacklistLog.warn((String)"OrderDropper", (String)"Selected shulker {} is missing or unloaded; capacity removed", (Object[])new Object[]{blockPos.toShortString()});
                }
                this.JZ.remove(blockPos);
                this.Jw.remove(blockPos);
                this.Y.remove(blockPos);
                continue;
            }
            if (!this.Y.containsKey(blockPos) || this.Y.get(blockPos) == this.mV.world.getBlockEntity(blockPos)) continue;
            this.JZ.remove(blockPos);
            this.Jw.remove(blockPos);
            this.Y.remove(blockPos);
        }
    }

    private static Box y(BlockPos blockPos, Direction direction) {
        return new Box(blockPos).stretch((double)direction.getOffsetX() * 0.5, (double)direction.getOffsetY() * 0.5, (double)direction.getOffsetZ() * 0.5).expand(0.1);
    }

    private Box c() {
        return com.blacklist.loader.features.donut.l.y(this.v, this.mV.world.getBlockState(this.v).get(ShulkerBoxBlock.FACING));
    }

    private boolean F() {
        return !this.c().intersects(this.mV.player.getBoundingBox());
    }

    private Vec3d j() {
        return com.blacklist.loader.features.donut.l.O(this.v, this.mV.player.getEntityPos(), this.mV.player.getBoundingBox(), this.c(), box2 -> this.mV.world.isSpaceEmpty(this.mV.player, (Box)box2), vec3d -> !this.S.contains(vec3d) && this.G(vec3d.add(0.0, this.mV.player.getStandingEyeHeight(), 0.0)) != null);
    }

    private BlockHitResult G(Vec3d vec3d3) {
        double d2 = this.h();
        if (com.blacklist.loader.features.donut.l.V(this.v, vec3d3) > d2 * d2) {
            return null;
        }
        List<Entity> list = this.mV.world.getOtherEntities(this.mV.player, new Box(this.v).union(new Box(vec3d3, vec3d3)).expand(1.0), entity -> entity.canHit() && !entity.isSpectator());
        return com.blacklist.loader.features.donut.l.W(this.v, vec3d3, d2, (vec3d, vec3d2) -> {
            BlockHitResult blockHitResult = this.mV.world.raycast(new RaycastContext((Vec3d)vec3d, (Vec3d)vec3d2, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this.mV.player));
            if (blockHitResult.getType() != HitResult.Type.BLOCK) {
                return null;
            }
            for (Entity entity : list) {
                if (!InteractionGeometry.occludes((Vec3d)vec3d, (Vec3d)blockHitResult.getPos(), (Box)entity.getBoundingBox())) continue;
                return null;
            }
            return blockHitResult;
        });
    }

    private static double V(BlockPos blockPos, Vec3d vec3d) {
        double d2 = Math.clamp(vec3d.x, (double)blockPos.getX(), (double)blockPos.getX() + 1.0);
        double d3 = Math.clamp(vec3d.y, (double)blockPos.getY(), (double)blockPos.getY() + 1.0);
        double d4 = Math.clamp(vec3d.z, (double)blockPos.getZ(), (double)blockPos.getZ() + 1.0);
        return vec3d.squaredDistanceTo(d2, d3, d4);
    }

    private static BlockHitResult W(BlockPos blockPos, Vec3d vec3d, double d2, BiFunction<Vec3d, Vec3d, BlockHitResult> biFunction) {
        if (!Double.isFinite(d2) || d2 <= 0.0 || com.blacklist.loader.features.donut.l.V(blockPos, vec3d) > d2 * d2 + 1.0E-7) {
            return null;
        }
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(28);
        arrayList.add(Vec3d.ofCenter(blockPos));
        Vec3d vec3d2 = Vec3d.ofCenter(blockPos);
        for (Direction object : Direction.values()) {
            double d3 = (vec3d.x - vec3d2.x) * (double)object.getOffsetX() + (vec3d.y - vec3d2.y) * (double)object.getOffsetY() + (vec3d.z - vec3d2.z) * (double)object.getOffsetZ();
            if (d3 <= 0.5) continue;
            for (Vec3d vec3d3 : PlacementControl.faceSamples((BlockPos)blockPos, (Direction)object)) {
                if (!(vec3d.squaredDistanceTo(vec3d3) <= d2 * d2 + 1.0E-7)) continue;
                arrayList.add(vec3d3);
            }
        }
        for (Vec3d vec3d4 : arrayList) {
            float[] fArray;
            BlockHitResult blockHitResult;
            BlockHitResult blockHitResult2;
            Vec3d vec3d5 = vec3d4.subtract(vec3d);
            if (vec3d5.lengthSquared() < 1.0E-8 || (blockHitResult2 = biFunction.apply(vec3d, vec3d.add(vec3d5.normalize().multiply(d2)))) == null || blockHitResult2.getType() != HitResult.Type.BLOCK || !blockHitResult2.getBlockPos().equals(blockPos) || vec3d.squaredDistanceTo(blockHitResult2.getPos()) > d2 * d2 + 1.0E-7 || (blockHitResult = biFunction.apply(vec3d, vec3d.add(Vec3d.fromPolar((fArray = RotationController.toward((Vec3d)vec3d, (Vec3d)com.blacklist.loader.features.donut.l.x(blockPos, blockHitResult2)))[1], fArray[0]).multiply(d2)))) == null || blockHitResult.getType() != HitResult.Type.BLOCK || !blockHitResult.getBlockPos().equals(blockPos) || !(vec3d.squaredDistanceTo(blockHitResult.getPos()) <= d2 * d2 + 1.0E-7)) continue;
            return blockHitResult2;
        }
        return null;
    }

    private static Vec3d x(BlockPos blockPos, BlockHitResult blockHitResult) {
        Vec3d vec3d = blockHitResult.getPos();
        return new Vec3d(Math.clamp(vec3d.x, (double)blockPos.getX() + 0.02, (double)blockPos.getX() + 0.98), Math.clamp(vec3d.y, (double)blockPos.getY() + 0.02, (double)blockPos.getY() + 0.98), Math.clamp(vec3d.z, (double)blockPos.getZ() + 0.02, (double)blockPos.getZ() + 0.98));
    }

    private static Vec3d O(BlockPos blockPos, Vec3d vec3d, Box box2, Box box3, Predicate<Box> predicate, Predicate<Vec3d> predicate2) {
        Vec3d vec3d3 = Vec3d.ofBottomCenter(blockPos);
        ArrayList<Vec3d> arrayList = new ArrayList<Vec3d>(72);
        for (double d2 : new double[]{1.25, 1.8, 2.5}) {
            for (int n2 : new int[]{0, -1, 1}) {
                for (int i2 = -1; i2 <= 1; ++i2) {
                    for (int i3 = -1; i3 <= 1; ++i3) {
                        Vec3d vec3d4;
                        Box box4;
                        if (i2 == 0 && i3 == 0 || box3.intersects(box4 = box2.offset((vec3d4 = new Vec3d(vec3d3.x + (double)i2 * d2, vec3d.y + (double)n2, vec3d3.z + (double)i3 * d2)).subtract(vec3d))) || !predicate.test(box4) || predicate.test(box4.offset(0.0, -0.15, 0.0))) continue;
                        arrayList.add(vec3d4);
                    }
                }
            }
        }
        arrayList.sort(Comparator.comparingDouble(vec3d2 -> vec3d2.squaredDistanceTo(vec3d)));
        Iterator object = arrayList.iterator();
        while (object.hasNext()) {
            Vec3d vec3d5 = (Vec3d)object.next();
            if (!predicate2.test(vec3d5)) continue;
            return vec3d5;
        }
        return null;
    }

    private boolean v() {
        if (InteractionController.allowed() && (!RotationController.hasOwner() || RotationController.owns((RotationController.Owner)RotationController.Owner.ORDERS))) {
            return false;
        }
        this.f("Waiting for camera or rotation control");
        this.K = Math.max(0, this.K - 1);
        return true;
    }

    private void x() {
        if (!this.V.afk()) {
            this.a();
            return;
        }
        if (!this.Z) {
            this.JU = this.mV.options.pauseOnLostFocus;
            this.Z = true;
            BlacklistLog.info((String)"OrderDropper", (String)"AFK mouse released; pause on focus loss temporarily disabled", (Object[])new Object[0]);
        }
        this.mV.options.pauseOnLostFocus = false;
        if (this.mV.mouse.isCursorLocked()) {
            this.mV.mouse.unlockCursor();
        }
    }

    private void a() {
        if (!this.Z) {
            return;
        }
        this.mV.options.pauseOnLostFocus = this.JU;
        this.Z = false;
        BlacklistLog.info((String)"OrderDropper", (String)"AFK ended; pause on focus loss restored", (Object[])new Object[0]);
    }

    private int P() {
        Vec3d vec3d = this.JY == null ? this.mV.player.getEntityPos() : this.JY;
        Box box2 = new Box(vec3d, vec3d).expand(2.5, 1.5, 2.5);
        return this.mV.world.getEntitiesByClass(ItemEntity.class, box2, itemEntity -> itemEntity.isAlive() && this.P(itemEntity.getStack())).size();
    }

    private static int z(ScreenHandler screenHandler) {
        int n2 = 31 * screenHandler.syncId + screenHandler.getRevision();
        for (Slot slot2 : screenHandler.slots) {
            n2 = 31 * n2 + ItemStack.hashCode(slot2.getStack()) * 7 + slot2.getStack().getCount();
        }
        ItemStack itemStack = screenHandler.getCursorStack();
        return 31 * n2 + ItemStack.hashCode(itemStack) + itemStack.getCount();
    }

    private static List<String> E(ItemStack itemStack) {
        LoreComponent loreComponent = itemStack.get(DataComponentTypes.LORE);
        if (loreComponent == null) {
            return List.of();
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        for (Text text : loreComponent.lines()) {
            arrayList.add(text.getString());
        }
        return arrayList;
    }

    private static String N(ItemStack itemStack) {
        StringBuilder stringBuilder = new StringBuilder(com.blacklist.loader.features.donut.l.O(itemStack));
        for (String string : com.blacklist.loader.features.donut.l.E(itemStack)) {
            if (OrderMenus.plain((String)string).contains("until")) continue;
            stringBuilder.append('|').append(string);
        }
        return stringBuilder.toString();
    }

    private static String O(ItemStack itemStack) {
        return Registries.ITEM.getId(itemStack.getItem()).toString();
    }

    private void W(String string) {
        this.U(string);
        BlacklistLog.info((String)"OrderDropper", (String)"Not started: {}", (Object[])new Object[]{string});
        this.i.disable();
    }

    private void x(String string) {
        BlacklistLog.warn((String)"OrderDropper", (String)"Stopped in phase {}: {}", (Object[])new Object[]{this.I, string});
        this.U("Stopped: " + string);
        this.i.disable();
    }

    private static enum j {

        h,
        Z,
        l,
        W,
        g,
        M,
        P;

    }

    private static enum m {

        g,
        A;

    }
}

