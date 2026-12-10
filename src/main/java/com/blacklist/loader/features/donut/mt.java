/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.mixin.rig.ClientWorldAccessor
 *  com.blacklist.rig.HeldMapRendererAccess
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 *  com.blacklist.rig.log.SwapOpenLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.l7;
import com.blacklist.loader.features.donut.le;
import com.blacklist.loader.features.donut.ly;
import com.blacklist.loader.features.donut.m3;
import com.blacklist.loader.features.donut.m4;
import com.blacklist.loader.features.donut.m_;
import com.blacklist.loader.features.donut.md;
import com.blacklist.loader.features.donut.mj;
import com.blacklist.loader.features.donut.mk;
import com.blacklist.loader.features.donut.mn;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.loader.features.donut.mv;
import com.blacklist.loader.features.donut.mz;
import com.blacklist.loader.features.donut.n;
import com.blacklist.mixin.rig.ClientWorldAccessor;
import com.blacklist.rig.HeldMapRendererAccess;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import com.blacklist.rig.log.SwapOpenLog;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.IntConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.network.packet.c2s.play.CloseHandledScreenC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.Generic3x3ContainerScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

@Environment(value=EnvType.CLIENT)
public class mt {
    private static final mt V = new mt();
    private static final String oD = "";
    private static final int t = 660;
    private static final int[] m = new int[]{3, 6, 10, 15, 22, 30, 40, 52, 66, 82, 100, 120, 150, 180};
    private static final int gV = 100;
    private static final int d = 1200;
    private static final int oA = 6;
    private static final int I = 16;
    private static final int X = 40;
    private final Deque<Integer> og = new ArrayDeque<Integer>();
    private final Map<Integer, MapIdComponent> D = new HashMap<Integer, MapIdComponent>();
    private final Map<Integer, Integer> v = new HashMap<Integer, Integer>();
    private final Map<String, Map<Integer, Integer>> oW = new HashMap<String, Map<Integer, Integer>>();
    private final Map<String, Map<Integer, Integer>> P = new HashMap<String, Map<Integer, Integer>>();
    private Map<Integer, Integer> e = new HashMap<Integer, Integer>();
    private final int[] M = new int[36];
    private final int[] G = new int[36];
    private int w = -1;
    private int l = -1;
    private Map<Integer, Integer> oV;
    private int[] c;
    private int[] E;
    private boolean z;
    private String q;
    private g W = com.blacklist.loader.features.donut.mt.g.a;
    private int H = -1;
    private int a = -1;
    private int s = -1;
    private int U = -1;
    private int R = -1;
    private int x = -1;
    private int T;
    private int L;
    private int ot;
    private int i = -1;
    private int o;
    private int J;
    private int O;
    private int b = -1;
    private long Z;
    private boolean Q;
    private boolean oC;
    private int o6 = -1;
    private ItemStack r;
    private int h;
    private int n = -1;
    private int oB;
    private int A;
    private int B;
    private int K = -1;
    private int C = -1;
    private int Y = -1;
    private ItemStack y;
    private BlockPos j;
    public l7 p;
    private com.blacklist.loader.features.donut.g ob = new com.blacklist.loader.features.donut.g();
    private int S = -1;
    private int N = -1;
    private Map<Integer, ItemStack> oo = Map.of();
    private int oF = -1;
    private boolean k;
    private ClientWorld oI;
    private long u = -1L;
    private final Map<Integer, Integer> od = new HashMap<Integer, Integer>();
    private int f = -20;
    private boolean F;

    protected mt() {
    }

    public static mt z() {
        return V;
    }

    public static boolean o() {
        return mt.j().e();
    }

    public static mt j() {
        mt mt2 = mt.z();
        mz mz2 = mz.Us();
        mn mn2 = mn.g();
        md md2 = md.XL();
        m3 m32 = m3.c();
        if (mt2.e()) {
            return mt2;
        }
        if (((mt)mz2).e()) {
            return mz2;
        }
        if (mn2.e()) {
            return mn2;
        }
        if (md2.e()) {
            return md2;
        }
        if (m32.e()) {
            return m32;
        }
        if (mt2.P()) {
            return mt2;
        }
        if (((mt)mz2).P()) {
            return mz2;
        }
        if (mn2.P()) {
            return mn2;
        }
        if (md2.P()) {
            return md2;
        }
        if (m32.P()) {
            return m32;
        }
        if (mz.Us().U9()) {
            return mz2;
        }
        if (mt2.H()) {
            return mt2;
        }
        if (((mt)mz2).H()) {
            return mz2;
        }
        if (mn2.H()) {
            return mn2;
        }
        if (md2.H()) {
            return md2;
        }
        if (m32.H()) {
            return m32;
        }
        if (mt2.i()) {
            return mt2;
        }
        if (mz2.i()) {
            return mz2;
        }
        if (mn2.i()) {
            return mn2;
        }
        if (md2.i()) {
            return md2;
        }
        if (m32.i()) {
            return m32;
        }
        return mt2;
    }

    protected boolean i() {
        return this.W != com.blacklist.loader.features.donut.mt.g.a || this.K >= 0 || this.C >= 1 || this.n >= 0;
    }

    public static mt F() {
        mt mt2 = mt.j();
        if (mt2.e()) {
            return mt2;
        }
        if (mt.V.p != null) {
            return V;
        }
        mn mn2 = mn.g();
        if (mn2.p != null) {
            return mn2;
        }
        return mz.Us();
    }

    private boolean N() {
        return this.W == com.blacklist.loader.features.donut.mt.g.a && this.K < 0 && this.C < 1 && !this.og.isEmpty();
    }

    public void W(int n2) {
        this.F(n2);
    }

    public void F(int ... nArray) {
        if (this.v()) {
            if (!this.z) {
                CardEventLog.debug((String)("SWAP " + this.d() + " queue replacement rejected while busy"));
                this.z = true;
            }
            return;
        }
        this.z = false;
        this.og.clear();
        this.p();
        if (nArray != null) {
            int n2 = Math.max(1, this.M());
            for (int n3 : nArray) {
                if (this.og.size() >= n2) break;
                if (n3 < 1 || n3 > 10 || this.d(n3) == null) continue;
                this.og.addLast(n3);
            }
        }
        if (this.og.isEmpty()) {
            this.e.clear();
        } else {
            this.y();
        }
    }

    private void y() {
        this.e = this.Y();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = minecraftClient.player == null ? ItemStack.EMPTY : minecraftClient.player.getInventory().getStack(i2);
            this.M[i2] = this.Y(itemStack);
            this.G[i2] = itemStack.getCount();
        }
        this.w = -1;
    }

    private int N(MinecraftClient minecraftClient, int n2) {
        if (this.Y().getOrDefault(n2, 0) <= this.e.getOrDefault(n2, 0)) {
            return -1;
        }
        int[] nArray = new int[36];
        int[] nArray2 = new int[36];
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack = minecraftClient.player.getInventory().getStack(i2);
            nArray[i2] = this.Y(itemStack);
            nArray2[i2] = itemStack.getCount();
        }
        return com.blacklist.loader.features.donut.n.B(n2, this.M, this.G, nArray, nArray2, this.w);
    }

    public void U() {
        this.O();
        this.og.clear();
        this.e.clear();
        this.z = false;
    }

    public int t() {
        Integer n2 = this.og.peekFirst();
        return n2 == null ? -1 : n2;
    }

    public int q(int n2) {
        if (n2 < 0) {
            return -1;
        }
        int n3 = 0;
        for (Integer n4 : this.og) {
            if (n3++ != n2) continue;
            return n4;
        }
        return -1;
    }

    public boolean P() {
        return !this.og.isEmpty();
    }

    public String pendingLabel() {
        if (this.og.isEmpty()) {
            return "none";
        }
        StringBuilder stringBuilder = new StringBuilder();
        for (Integer n2 : this.og) {
            if (!stringBuilder.isEmpty()) {
                stringBuilder.append(" -> ");
            }
            stringBuilder.append(this.x(n2));
        }
        return stringBuilder.toString();
    }

    public void tick(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.player == null) {
            this.O();
            this.U();
            this.oI = null;
            this.u = -1L;
            return;
        }
        if (minecraftClient.world != null) {
            if (this.oI != minecraftClient.world) {
                this.oI = minecraftClient.world;
                this.u = minecraftClient.world.getTime();
            } else if (minecraftClient.world.getTime() == this.u) {
                return;
            }
        }
        long l5 = this.u = minecraftClient.world == null ? -1L : minecraftClient.world.getTime();
        if (this.O > 0) {
            --this.O;
        }
        if (this.h > 0) {
            --this.h;
        }
        if (this.o > 0) {
            --this.o;
        }
        if (this.W != com.blacklist.loader.features.donut.mt.g.a) {
            this.R(minecraftClient);
            return;
        }
        if (this.B > 0 && --this.B == 0) {
            this.Z("post-swap settle");
        }
        if (this.n >= 0) {
            int n2 = this.n;
            int n3 = this.oB;
            int n4 = this.A;
            if (this.og.isEmpty() || this.og.peekFirst() != n4) {
                this.x();
            } else if (this.i(minecraftClient, n2) < 0) {
                this.x();
            } else if (this.o <= 0) {
                if (n3 == n4) {
                    this.w(n3, n3);
                    CardEventLog.debug((String)("SWAP " + this.d() + " deferred deal already matched " + this.x(n4)));
                    this.x();
                    this.p();
                    this.m();
                    return;
                }
                if (!this.G(n3, n4)) {
                    this.w(n3, n3);
                    CardEventLog.debug((String)("SWAP " + this.d() + " deferred skip real=" + this.x(n3) + " armed=" + this.x(n4)));
                    this.x();
                    this.p();
                    this.m();
                    return;
                }
                if (this.e(minecraftClient, n2, n3)) {
                    return;
                }
            }
            if (this.n >= 0) {
                return;
            }
        }
        if (this.W == com.blacklist.loader.features.donut.mt.g.a && this.K >= 0 && this.n < 0 && this.i(minecraftClient, this.K) < 0) {
            this.p();
        }
        if (mt.K(minecraftClient.currentScreen) && minecraftClient.player.currentScreenHandler instanceof Generic3x3ContainerScreenHandler) {
            this.h(minecraftClient);
        }
        if (this.og.isEmpty()) {
            return;
        }
        if (this.A()) {
            this.t(minecraftClient);
        } else if (this.K >= 0 && this.W == com.blacklist.loader.features.donut.mt.g.a && this.n < 0 && this.o <= 0) {
            this.q(minecraftClient);
        }
    }

    private void q(MinecraftClient minecraftClient) {
        int n2 = this.K;
        if (n2 < 0 || this.og.isEmpty()) {
            this.p();
            return;
        }
        int n3 = this.h(new MapIdComponent(n2));
        if (n3 < 1) {
            this.p();
            return;
        }
        int n4 = this.og.peekFirst();
        CardEventLog.debug((String)("SWAP " + this.d() + " deal real=" + this.x(n3) + " (visual) map=" + n2 + " pending=" + this.x(n4)));
        if (n3 == n4) {
            this.w(n3, n3);
            this.p();
            this.m();
            return;
        }
        if (!this.G(n3, n4)) {
            this.w(n3, n3);
            this.p();
            this.m();
            return;
        }
        if (this.o > 0 || mt.K(minecraftClient.currentScreen)) {
            return;
        }
        this.s();
        if (!this.e(minecraftClient, n2, n3) && this.i(minecraftClient, n2) >= 0) {
            this.n = n2;
            this.oB = n3;
            this.A = n4;
            this.p();
        }
    }

    public void X(int n2, MapIdComponent mapIdComponent) {
        if (n2 < 1 || n2 > 10) {
            return;
        }
        if (mapIdComponent == null) {
            this.D.remove(n2);
            this.v.remove(n2);
        } else {
            this.D.put(n2, mapIdComponent);
            this.v.put(n2, mapIdComponent.id());
        }
    }

    public MapIdComponent d(int n2) {
        mj mj2 = mj.z();
        if (mj2.r() && mj2.hasImportedTemplates()) {
            int n3 = mj2.w(n2);
            return n3 < 0 ? null : new MapIdComponent(n3);
        }
        return n2 < 1 || n2 > 10 ? null : this.D.get(n2);
    }

    public int w(int n2) {
        mj mj2 = mj.z();
        if (mj2.r() && mj2.hasImportedTemplates()) {
            return mj2.w(n2);
        }
        return this.v.getOrDefault(n2, -1);
    }

    public void X(int n2, int n3) {
        if (n2 < 1 || n2 > 10) {
            return;
        }
        this.X(n2, n3 < 0 ? null : new MapIdComponent(n3));
    }

    public int countTemplates() {
        return this.D.size();
    }

    public boolean p(MapIdComponent mapIdComponent) {
        return this.h(mapIdComponent) >= 1;
    }

    public void l(String string) {
        if (!Objects.equals(this.q, string) && this.p != null) {
            this.b(MinecraftClient.getInstance(), "dispenser context changed");
        }
        this.q = string;
        this.e.clear();
        this.p();
    }

    public String h() {
        return this.q;
    }

    public int K(int n2) {
        return this.Q().getOrDefault(n2, -1);
    }

    public boolean h(MinecraftClient minecraftClient) {
        Object object;
        if (minecraftClient == null || minecraftClient.player == null || !((object = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler)) {
            return false;
        }
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)object;
        Map<Integer, Integer> slots = this.Q();
        Map<Integer, Integer> map = this.L();
        slots.clear();
        map.clear();
        boolean bl = false;
        for (Slot slot2 : generic3x3ContainerScreenHandler.slots) {
            int n2;
            ItemStack itemStack;
            if (slot2 == null || slot2.inventory instanceof PlayerInventory || (itemStack = slot2.getStack()) == null || itemStack.isEmpty() || !itemStack.isOf(Items.FILLED_MAP)) continue;
            MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.MAP_ID);
            int n3 = n2 = mapIdComponent == null ? -1 : this.h(mapIdComponent);
            if (mapIdComponent != null) {
                map.put(mapIdComponent.id(), slot2.id);
            }
            if (n2 <= 0) continue;
            slots.put(n2, slot2.id);
            bl = true;
        }
        return bl;
    }

    public int y(String string, ItemStack itemStack) {
        if (itemStack != null) {
            itemStack = mk.D(string, itemStack);
        }
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.FILLED_MAP)) {
            return -1;
        }
        return this.h(itemStack.getComponents().get(DataComponentTypes.MAP_ID));
    }

    public int y(MapIdComponent mapIdComponent) {
        return this.h(mapIdComponent);
    }

    public int J(int n2) {
        if (n2 == 1) {
            return 0;
        }
        if (n2 >= 3 && n2 <= 10) {
            return n2 - 2;
        }
        return -1;
    }

    protected int M() {
        return 10;
    }

    private void w(int n2, int n3) {
        this.k(n2, n3, false);
    }

    private void k(int n2, int n3, boolean bl) {
        CardEventLog.record((String)this.d(), (int)n2, (int)n3, (int)this.w(n3), (boolean)bl);
        if (this.getClass() == mt.class || this instanceof mn || this instanceof m3) {
            this.od.merge(this.w(bl ? n2 : n3), 1, Integer::sum);
        }
    }

    public void K(int n2, int n3) {
        int n4 = this.od.getOrDefault(n3, 0);
        if (n4 > 0) {
            if (n4 == 1) {
                this.od.remove(n3);
            } else {
                this.od.put(n3, n4 - 1);
            }
            return;
        }
        CardEventLog.game((String)this.d(), (String)CardEventLog.outcome((String)CardEventLog.cardName((String)this.d(), (int)n2), (String)Integer.toString(n2), (boolean)false, (boolean)false));
    }

    public void G() {
        this.od.clear();
    }

    protected String d() {
        if (this instanceof mz) {
            return "Higher/Lower";
        }
        if (this instanceof md) {
            return "Odd/Even";
        }
        if (this instanceof mn) {
            return "Baccarat";
        }
        if (this instanceof m3) {
            return "Mexican Jack";
        }
        return "Blackjack";
    }

    protected String x(int n2) {
        return switch (n2) {
            case 1 -> "A";
            case 10 -> "10";
            default -> String.valueOf(n2);
        };
    }

    public boolean e() {
        return this.W != com.blacklist.loader.features.donut.mt.g.a;
    }

    public boolean K() {
        return switch (this.W.ordinal()) {
            case 3, 4, 5, 6 -> true;
            default -> false;
        };
    }

    public boolean l() {
        if (this.h > 0) {
            return true;
        }
        return switch (this.W.ordinal()) {
            case 4, 5, 6 -> true;
            default -> false;
        };
    }

    public boolean R() {
        return this.O > 0;
    }

    public void S(ItemFrameEntity itemFrameEntity) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return;
        }
        ItemStack itemStack = minecraftClient.player.getMainHandStack();
        if (itemStack.isOf(Items.FILLED_MAP) && itemFrameEntity.getHeldItemStack().isEmpty() && this.W != com.blacklist.loader.features.donut.mt.g.a && this.Y(itemStack) == this.w(this.H)) {
            this.b = itemFrameEntity.getId();
        }
        this.C();
        this.X();
        this.O = 40;
        SwapOpenLog.log((String)("PLACEMENT frame=" + itemFrameEntity.getId() + " map=" + this.Y(itemStack) + " phase=" + String.valueOf((Object)this.W) + " vanilla animation"));
    }

    private boolean G(MinecraftClient minecraftClient, int n2) {
        ItemFrameEntity itemFrameEntity;
        Entity entity;
        return this.b >= 0 && minecraftClient.world != null && (entity = minecraftClient.world.getEntityById(this.b)) instanceof ItemFrameEntity && this.Y((itemFrameEntity = (ItemFrameEntity)entity).getHeldItemStack()) == n2;
    }

    public boolean f(ItemStack itemStack) {
        if (this.K()) {
            return true;
        }
        if (!this.e()) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player != null && this.b(minecraftClient.player.getInventory().getSelectedSlot()) != null) {
            return true;
        }
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.FILLED_MAP)) {
            return false;
        }
        return this.M(itemStack) != null;
    }

    public boolean v() {
        return this.e() || this.n >= 0;
    }

    public boolean E() {
        if (this.W != com.blacklist.loader.features.donut.mt.g.a) {
            return true;
        }
        return this.x >= 0 && !this.og.isEmpty();
    }

    public boolean j(ItemStack itemStack) {
        return this.U(itemStack, true);
    }

    public boolean Z(ItemStack itemStack) {
        return this.U(itemStack, false);
    }

    private boolean U(ItemStack itemStack, boolean bl) {
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.FILLED_MAP)) {
            return true;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.player != null && minecraftClient.player.getOffHandStack() == itemStack) {
            return false;
        }
        if (this.W != com.blacklist.loader.features.donut.mt.g.a) {
            return false;
        }
        int n2 = this.w(this.H);
        if (n2 >= 0 && this.Y(itemStack) == n2) {
            return false;
        }
        if (this.og.isEmpty()) {
            return true;
        }
        int n3 = this.og.peekFirst();
        int n4 = this.w(n3);
        if (n4 >= 0 && this.Y(itemStack) == n4) {
            return false;
        }
        if (bl) {
            this.w();
        }
        return true;
    }

    private void w() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return;
        }
        if (!this.H()) {
            this.Q = true;
            this.o6 = minecraftClient.player.getInventory().getSelectedSlot();
            this.r = null;
            this.O = 0;
            ++this.Z;
        }
        this.oC = false;
        if (minecraftClient.player.getMainHandStack().isOf(Items.FILLED_MAP)) {
            this.B(minecraftClient.player.getMainHandStack());
        }
    }

    private void C() {
        HeldItemRenderer heldItemRenderer;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player != null && (heldItemRenderer = minecraftClient.gameRenderer.firstPersonRenderer) instanceof HeldMapRendererAccess) {
            HeldMapRendererAccess heldMapRendererAccess = (HeldMapRendererAccess)heldItemRenderer;
            m_.F(heldMapRendererAccess, this, minecraftClient.player.getMainHandStack());
        }
    }

    public boolean J() {
        return this.getClass() == mt.class || this instanceof mn || this instanceof m3 || this instanceof md;
    }

    private void s() {
        HeldItemRenderer heldItemRenderer;
        this.w();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.J() && minecraftClient.player != null && this.H() && (heldItemRenderer = minecraftClient.gameRenderer.firstPersonRenderer) instanceof HeldMapRendererAccess) {
            HeldMapRendererAccess heldMapRendererAccess = (HeldMapRendererAccess)heldItemRenderer;
            m_.b(heldMapRendererAccess, this, minecraftClient.player.getMainHandStack(), minecraftClient.player.getInventory().getSelectedSlot());
        }
    }

    private void X() {
        this.Q = false;
        this.oC = false;
        this.o6 = -1;
        this.r = null;
    }

    public boolean H() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.Q && (minecraftClient.player == null || minecraftClient.player.getInventory().getSelectedSlot() != this.o6)) {
            this.X();
        }
        return this.Q;
    }

    public ItemStack B(ItemStack itemStack) {
        if (!this.H()) {
            return itemStack;
        }
        ItemStack itemStack2 = this.b(this.o6);
        if (itemStack2 != null) {
            this.r = itemStack2;
            return itemStack2;
        }
        if (!this.H()) {
            return itemStack;
        }
        if (this.oC) {
            if (!itemStack.isOf(Items.FILLED_MAP) || this.r == null || this.Y(itemStack) != this.Y(this.r)) {
                this.X();
            }
            return itemStack;
        }
        if (itemStack.isOf(Items.FILLED_MAP)) {
            ItemStack itemStack3;
            ItemStack itemStack4 = this.M(itemStack);
            ItemStack itemStack5 = itemStack3 = itemStack4 == null ? itemStack : itemStack4;
            if (this.r == null || this.Y(this.r) != this.Y(itemStack3)) {
                this.r = itemStack3.copy();
            }
        } else if (this.W == com.blacklist.loader.features.donut.mt.g.a && this.h == 0 && this.C < 1 && this.n < 0) {
            this.X();
            return itemStack;
        }
        return this.r == null ? itemStack : this.r;
    }

    public long I() {
        return this.Z;
    }

    public boolean B() {
        return this.oC;
    }

    public int u() {
        return this.H;
    }

    public int b() {
        return this.s;
    }

    public int f() {
        return this.n;
    }

    public ItemStack M(ItemStack itemStack) {
        int n2;
        if (this.getClass() == mt.class || this instanceof mn || this instanceof m3 || this instanceof md) {
            return null;
        }
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.FILLED_MAP)) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.player != null && minecraftClient.player.getOffHandStack() == itemStack) {
            return null;
        }
        int n3 = -1;
        if (this.W != com.blacklist.loader.features.donut.mt.g.a) {
            n2 = this.w(this.H);
            n3 = this.a;
        } else if (this.C >= 1) {
            n2 = this.w(this.C);
        } else {
            return null;
        }
        if (n2 < 0) {
            return null;
        }
        int n4 = this.Y(itemStack);
        if (n4 == n2) {
            return null;
        }
        if (this.Y >= 0 && minecraftClient != null && minecraftClient.player != null && minecraftClient.player.getInventory().getStack(this.Y) == itemStack) {
            return this.v(itemStack, n2);
        }
        if (this.K >= 0 && n4 == this.K) {
            return this.v(itemStack, n2);
        }
        if (n3 >= 1 && this.h(new MapIdComponent(n4)) == n3) {
            return this.v(itemStack, n2);
        }
        return null;
    }

    private ItemStack v(ItemStack itemStack, int n2) {
        if (this.y != null && this.Y(this.y) == n2) {
            return this.y;
        }
        ItemStack itemStack2 = itemStack.copy();
        itemStack2.set(DataComponentTypes.MAP_ID, new MapIdComponent(n2));
        this.y = itemStack2;
        return itemStack2;
    }

    public ItemStack b(int n2) {
        ItemStack itemStack = mk.U(n2);
        if (itemStack != null) {
            return itemStack;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null) {
            return null;
        }
        if (!this.e()) {
            if (n2 == this.Y && this.C > 0) {
                ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(n2);
                int n3 = this.w(this.C);
                if (this.Y(itemStack2) == this.K && n3 >= 0) {
                    return this.v(itemStack2, n3);
                }
            }
            return null;
        }
        if (!(this.K() || this.l >= 0 && this.Y(minecraftClient.player.getInventory().getStack(this.l)) == this.s && minecraftClient.player.getInventory().getStack(this.l).getCount() >= this.E[this.l] && (this.oF < 0 || this.oF == this.l || this.Y(minecraftClient.player.getInventory().getStack(this.oF)) == this.c[this.oF] && minecraftClient.player.getInventory().getStack(this.oF).getCount() == this.E[this.oF]))) {
            this.oo = Map.of();
            this.X();
            return null;
        }
        return this.oo.get(n2);
    }

    public ItemStack h(int n2, ItemStack itemStack) {
        ItemStack itemStack2 = this.b(n2);
        return itemStack2 == null ? itemStack : itemStack2;
    }

    public void U(int n2) {
        if (this.J() && this.H() && n2 == this.o6) {
            this.X();
        }
        if (this.oo.containsKey(n2) && this.e()) {
            this.b(MinecraftClient.getInstance(), "projected card manually dropped; no replay");
        }
    }

    public boolean I(ScreenHandlerType<?> screenHandlerType) {
        if (this.q()) {
            this.p = null;
            this.x = -1;
            return false;
        }
        return screenHandlerType != null && screenHandlerType == ScreenHandlerType.GENERIC_3X3 && this.E();
    }

    public void V(ScreenHandlerType<?> screenHandlerType, int n2) {
        if (n2 < 0) {
            return;
        }
        if (screenHandlerType != null && screenHandlerType != ScreenHandlerType.GENERIC_3X3) {
            return;
        }
        if (!this.E()) {
            return;
        }
        if (this.p != null && this.p.a) {
            this.b(MinecraftClient.getInstance(), "container replaced; no replay");
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.p = minecraftClient.player == null ? null : new l7(minecraftClient.player.currentScreenHandler);
        g g10 = this.W;
        this.x = n2;
        SwapOpenLog.log((String)("OPEN arrived syncId=" + n2 + " phase=" + String.valueOf((Object)g10) + " clicksSinceOpen=0"));
        CardEventLog.debug((String)("SWAP " + this.d() + " container opened syncId=" + n2));
    }

    public void O() {
        this.X();
        if (this.p != null && this.p.a && this.e()) {
            this.b(MinecraftClient.getInstance(), "cancelled after transfer; no replay");
            return;
        }
        if (this.W == com.blacklist.loader.features.donut.mt.g.a) {
            if (this.x >= 0) {
                this.T(MinecraftClient.getInstance());
            }
            this.p();
            this.h = 0;
            return;
        }
        if (this.a(MinecraftClient.getInstance())) {
            this.o(3, "abort");
            return;
        }
        this.T(MinecraftClient.getInstance());
        this.W = com.blacklist.loader.features.donut.mt.g.a;
        this.p();
        this.h = 0;
        CardEventLog.debug((String)("SWAP " + this.d() + " aborted"));
    }

    protected boolean r() {
        return this.getClass() == mt.class;
    }

    protected BlockPos K(MinecraftClient minecraftClient) {
        if (this instanceof mn) {
            BlockPos blockPos = mp.c().Q(this.h());
            return blockPos != null ? blockPos : mp.c().j(RigTable.BACCARAT_PLAYER);
        }
        if (this instanceof mz) {
            return mp.c().j(RigTable.HIGHER_LOWER);
        }
        return mp.c().j(RigTable.BLACKJACK);
    }

    private void t(MinecraftClient minecraftClient) {
        int n2;
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        Map<Integer, Integer> map = this.Y();
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (entry.getValue() <= this.e.getOrDefault(entry.getKey(), 0)) continue;
            arrayList.add(entry.getKey());
        }
        if (arrayList.isEmpty()) {
            return;
        }
        if (this.og.isEmpty()) {
            CardEventLog.debug((String)("SWAP " + this.d() + " rise ignored (no plan armed) increased=" + String.valueOf(arrayList) + " queue=" + this.pendingLabel()));
            return;
        }
        int n3 = this.og.peekFirst();
        if (arrayList.size() == 1) {
            n2 = (Integer)arrayList.get(0);
        } else if (this.K >= 0 && arrayList.contains(this.K)) {
            n2 = this.K;
        } else {
            this.y();
            return;
        }
        int n4 = this.h(new MapIdComponent(n2));
        if (n4 < 1) {
            this.y();
            return;
        }
        CardEventLog.debug((String)("SWAP " + this.d() + " deal real=" + this.x(n4) + " (map " + n2 + (this.K == n2 ? ", prearmed" : ", iterated") + ") increased=" + String.valueOf(arrayList) + " pending=" + this.x(n3)));
        if (n4 == n3) {
            this.w(n4, n4);
            this.p();
            this.m();
            return;
        }
        if (!this.G(n4, n3)) {
            this.w(n4, n4);
            CardEventLog.debug((String)("SWAP " + this.d() + " skip (dealer already wins) real=" + this.x(n4) + " armed=" + this.x(n3) + " queue=" + this.pendingLabel()));
            this.p();
            this.m();
            return;
        }
        this.K = n2;
        this.C = n3;
        this.s();
        if (this.e(minecraftClient, n2, n4)) {
            return;
        }
        if (this.i(minecraftClient, n2) >= 0) {
            this.n = n2;
            this.oB = n4;
            this.A = n3;
            this.p();
            return;
        }
        this.p();
        this.m();
    }

    protected boolean G(int n2, int n3) {
        return ly.P().r(n2, n3);
    }

    private boolean e(MinecraftClient minecraftClient, int n2, int n4) {
        ItemStack itemStack;
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null) {
            return false;
        }
        if (!this.r()) {
            return false;
        }
        mt mt2 = mt.j();
        if (mt2 != this && mt2.e()) {
            return false;
        }
        if (this.og.isEmpty()) {
            return false;
        }
        int n5 = this.og.peekFirst();
        if (n5 < 1 || n5 > 10 || n5 == n4) {
            return false;
        }
        if (this.d(n5) == null || n4 < 1) {
            return false;
        }
        if (!this.G(n4, n5)) {
            return false;
        }
        int n6 = this.N(minecraftClient, n2);
        if (mk.Y(minecraftClient) && n6 >= 0 && mk.h(this, n6, n5)) {
            this.L(n4, n5);
            return true;
        }
        if (this.o > 0) {
            return false;
        }
        if (mt.K(minecraftClient.currentScreen)) {
            return false;
        }
        if (!minecraftClient.player.currentScreenHandler.getCursorStack().isEmpty() || !minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty()) {
            return false;
        }
        if (this.i(minecraftClient, n2) < 0) {
            return false;
        }
        int n7 = this.N(minecraftClient, n2);
        if (n7 < 0) {
            return false;
        }
        this.l = n7;
        BlockPos blockPos = this.K(minecraftClient);
        if (blockPos == null) {
            return false;
        }
        this.j = blockPos.toImmutable();
        this.b = -1;
        this.s = n2;
        this.a = n4;
        this.H = n5;
        this.oV = this.Y();
        this.oV.merge(n2, -1, Integer::sum);
        this.oV.merge(this.w(n5), 1, Integer::sum);
        this.c = new int[36];
        this.E = new int[36];
        for (int i2 = 0; i2 < 36; ++i2) {
            itemStack = minecraftClient.player.getInventory().getStack(i2);
            this.c[i2] = this.Y(itemStack);
            this.E[i2] = itemStack.getCount();
        }
        this.z = false;
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = this.H(minecraftClient);
        this.p = generic3x3ContainerScreenHandler == null || this.p == null || this.p.n != generic3x3ContainerScreenHandler ? null : this.p.a();
        this.ob = new com.blacklist.loader.features.donut.g();
        this.x = generic3x3ContainerScreenHandler != null ? generic3x3ContainerScreenHandler.syncId : -1;
        SwapOpenLog.log((String)("BEGIN swap real=" + this.x(n4) + " ->" + this.x(n5) + " retainedSyncId=" + this.x + " cooldown=" + this.o + " phase=" + String.valueOf((Object)this.W)));
        this.U = -1;
        this.R = -1;
        this.i = -1;
        this.J = 0;
        this.ot = 0;
        this.o = 0;
        this.x();
        this.s();
        this.oF = m4.T(n7, this.E, n3 -> {
            ItemStack itemStack2d = minecraftClient.player.getInventory().getStack(n3);
            return this.Y(itemStack2d) == this.w(n5) && itemStack2d.getCount() < itemStack2d.getMaxCount();
        });
        ItemStack itemStack2d = minecraftClient.player.getInventory().getStack(n7);
        ItemStack itemStack2 = itemStack2d.copyWithCount(1);
        itemStack2.set(DataComponentTypes.MAP_ID, this.d(n5));
        this.oo = m4.W(n7, this.oF, this.E[n7], this.oF < 0 || this.oF == n7 ? 0 : this.E[this.oF], itemStack2d, this.oF >= 0 && this.E[this.oF] > 0 && this.oF != n7 ? minecraftClient.player.getInventory().getStack(this.oF) : itemStack2, ItemStack::copyWithCount);
        this.b(com.blacklist.loader.features.donut.mt.g.b);
        this.L = 0;
        this.f = -20;
        CardEventLog.debug((String)("SWAP BEGIN " + this.d() + " real=" + this.x(n4) + " ->" + this.x(n5)));
        this.Z("swap begin");
        this.R(minecraftClient);
        return true;
    }

    private void L(int n2, int n3) {
        this.k(n2, n3, true);
        this.x();
        this.p();
        this.C();
        this.X();
        this.m();
        CardEventLog.debug((String)("VISUAL " + this.d() + " real=" + n2 + " shown=" + n3));
    }

    public void W(int n2, List<ItemStack> list, ItemStack itemStack) {
        if (this.p != null && this.e()) {
            this.p.C("receive full sync=" + n2 + " size=" + list.size() + " cursorCount=" + itemStack.getCount());
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.p != null && minecraftClient.player != null && minecraftClient.player.currentScreenHandler == this.p.n && n2 == this.p.n.syncId) {
            this.p.T(list, itemStack);
            if (this.p.B) {
                this.ob.e();
            }
            this.V();
        }
    }

    public void l(int n2, int n3, ItemStack itemStack) {
        if (this.p != null && this.e()) {
            this.p.C("receive slot sync=" + n2 + " slot=" + n3 + " map=" + this.Y(itemStack) + " count=" + itemStack.getCount());
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.p == null || minecraftClient.player == null || minecraftClient.player.currentScreenHandler != this.p.n) {
            return;
        }
        if (n2 == -1 && n3 == -1) {
            this.p.y(-1, itemStack);
        } else if (n2 == this.p.n.syncId) {
            this.p.y(n3, itemStack);
        } else if (n2 == 0 && n3 >= 0 && n3 < minecraftClient.player.playerScreenHandler.slots.size()) {
            Slot slot2 = minecraftClient.player.playerScreenHandler.getSlot(n3);
            if (slot2.inventory == minecraftClient.player.getInventory()) {
                this.i(slot2.getIndex(), itemStack);
            }
        }
        this.V();
    }

    public void i(int n2, ItemStack itemStack) {
        if (this.p != null && this.e()) {
            this.p.C("receive player slot=" + n2 + " map=" + this.Y(itemStack) + " count=" + itemStack.getCount());
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.p == null || minecraftClient.player == null || minecraftClient.player.currentScreenHandler != this.p.n) {
            return;
        }
        for (Slot slot2 : this.p.n.slots) {
            if (slot2.inventory != minecraftClient.player.getInventory() || slot2.getIndex() != n2) continue;
            this.p.y(slot2.id, itemStack);
            this.V();
            return;
        }
    }

    public int clickRevision(ScreenHandler screenHandler) {
        return this.p != null && screenHandler == this.p.n && this.p.k ? 32768 : screenHandler.getRevision();
    }

    public void b(BlockPos blockPos, String string) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.player == null || minecraftClient.world == null || !blockPos.equals(this.K(minecraftClient))) {
            return;
        }
        SwapOpenLog.log((String)(string + " " + this.B(minecraftClient) + " yaw=" + minecraftClient.player.getYaw() + " pitch=" + minecraftClient.player.getPitch() + " main=" + String.valueOf(minecraftClient.player.getMainHandStack()) + " off=" + String.valueOf(minecraftClient.player.getOffHandStack())));
    }

    public void n(int n2) {
        if (this.W == com.blacklist.loader.features.donut.mt.g.t) {
            SwapOpenLog.log((String)("OPEN ACK seq=" + n2 + " " + this.ob.t()));
        }
        this.ob.m(n2);
        this.V();
    }

    private void V() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.k || this.p == null || this.p.u || !this.e() || minecraftClient.player == null) {
            return;
        }
        g g10 = this.W;
        this.k = true;
        try {
            if (this.W == com.blacklist.loader.features.donut.mt.g.t && this.x >= 0) {
                this.b(com.blacklist.loader.features.donut.mt.g.A);
            }
            if (this.K()) {
                this.x(minecraftClient);
            }
        }
        finally {
            this.k = false;
            if (this.W != g10) {
                SwapOpenLog.log((String)("PACKET continuation " + this.d() + " " + String.valueOf((Object)g10) + " -> " + String.valueOf((Object)this.W) + " syncId=" + this.x));
            }
        }
    }

    public boolean S() {
        return this.F;
    }

    public boolean k() {
        return this.e() && (this.p == null || !this.p.u);
    }

    public boolean h(BlockPos blockPos) {
        return this.W == com.blacklist.loader.features.donut.mt.g.t && this.x < 0 && this.p == null && blockPos != null && blockPos.equals(this.j);
    }

    public boolean T() {
        return this.k();
    }

    public boolean D(ScreenHandler screenHandler) {
        return screenHandler instanceof PlayerScreenHandler && (this.e() || this.p != null);
    }

    boolean q() {
        return !this.e() && this.p != null && this.p.V();
    }

    public void T(ScreenHandler screenHandler) {
        if (this.D(screenHandler) && this.q()) {
            this.T(MinecraftClient.getInstance());
        }
    }

    public boolean hidesCursor(ScreenHandler screenHandler) {
        return this.K() && !this.oo.isEmpty() && (this.D(screenHandler) || this.p != null && screenHandler == this.p.n);
    }

    private String B(MinecraftClient minecraftClient) {
        return "phase=" + String.valueOf((Object)this.W) + " distance=" + this.Y(minecraftClient) + (String)(minecraftClient.player == null ? " player=null" : " liveSync=" + minecraftClient.player.currentScreenHandler.syncId + " pos=" + String.valueOf(minecraftClient.player.getEntityPos()) + " velocity=" + String.valueOf(minecraftClient.player.getVelocity()) + " selected=" + minecraftClient.player.getInventory().getSelectedSlot() + " forward=" + minecraftClient.options.forwardKey.isPressed() + " back=" + minecraftClient.options.backKey.isPressed()) + " screen=" + (minecraftClient.currentScreen == null ? "none" : minecraftClient.currentScreen.getClass().getSimpleName());
    }

    public void X(int n2, String string) {
        if (this.p != null && this.e() && this.p.n.syncId == n2) {
            this.p.C(string);
        }
    }

    public void t(int n2) {
        if (this.e()) {
            SwapOpenLog.log((String)("SERVER CLOSE " + this.d() + " sync=" + n2 + " " + this.B(MinecraftClient.getInstance())));
        }
    }

    private void b(MinecraftClient minecraftClient, String string) {
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler;
        ScreenHandler screenHandler;
        SwapOpenLog.log((String)("BATCH RECOVERY " + this.d() + " reason=" + string + " " + this.B(minecraftClient) + " " + (this.p == null ? "batch=null" : this.p.v())));
        CardEventLog.game((String)this.d(), (String)("Manual recovery required: " + string + " [phase=" + String.valueOf((Object)this.W) + "; details: swap-open.log]"));
        ScreenHandler screenHandler2 = this.p == null ? null : this.p.n;
        this.p = null;
        this.x = -1;
        this.W = com.blacklist.loader.features.donut.mt.g.a;
        this.og.clear();
        this.e.clear();
        this.x();
        this.p();
        this.C();
        this.X();
        if (minecraftClient.player != null && (screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler && ((generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler) == screenHandler2 || minecraftClient.currentScreen == null)) {
            minecraftClient.setScreen(new Generic3x3ContainerScreen(generic3x3ContainerScreenHandler, minecraftClient.player.getInventory(), (Text)Text.literal(this.d() + " recovery: " + string)));
        }
    }

    private void x(MinecraftClient minecraftClient) {
        l7 l72 = this.p;
        if (l72 == null || minecraftClient.player.currentScreenHandler != l72.n || mt.K(minecraftClient.currentScreen)) {
            this.b(minecraftClient, "handler lost; no replay");
            return;
        }
        if (!l72.B) {
            if (!this.k && ++this.T > 100) {
                this.b(minecraftClient, "initial authoritative inventory missing");
            }
            return;
        }
        if (this.ob.u() && !this.ob.S()) {
            if (!this.k && ++this.T > 100) {
                this.b(minecraftClient, "open acknowledgement missing");
            }
            return;
        }
        if (!l72.Q(!this.k)) {
            if (l72.A != null) {
                this.b(minecraftClient, l72.A);
            }
            return;
        }
        if (!l72.a && mk.Y(minecraftClient)) {
            if (l72.V() && mk.h(this, this.l, this.H)) {
                this.T(minecraftClient);
                this.W = com.blacklist.loader.features.donut.mt.g.a;
                this.L(this.a, this.H);
            }
            return;
        }
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)l72.n;
        if (this.W == com.blacklist.loader.features.donut.mt.g.A) {
            Object object32d;
            this.S = -1;
            this.N = -1;
            for (Object object222d : generic3x3ContainerScreenHandler.slots) {
                if (((Slot)object222d).inventory != minecraftClient.player.getInventory() || ((Slot)object222d).getIndex() != this.l || this.Y(((Slot)object222d).getStack()) != this.s) continue;
                this.S = ((Slot)object222d).id;
            }
            if (!l72.R()) {
                this.U(minecraftClient, l72, "initial local/server ledger or cursor mismatch", oD);
                return;
            }
            if (this.S < 0) {
                if (l72.V()) {
                    this.l(false, "draw moved before transfer");
                } else {
                    this.U(minecraftClient, l72, "real arrival unavailable", oD);
                }
                return;
            }
            if (generic3x3ContainerScreenHandler.getSlot(this.S).getStack().getCount() < this.E[this.l]) {
                this.U(minecraftClient, l72, "original arrival quantity changed before transfer", oD);
                return;
            }
            ArrayList arrayList = new ArrayList();
            ArrayList<Integer> object222d = new ArrayList<>();
            ArrayList<Integer> arrayList2 = new ArrayList<Integer>();
            int n4 = this.w(this.H);
            boolean bl = l72.v.get(this.S).getCount() == 1;
            for (Object candidateSlot : generic3x3ContainerScreenHandler.slots) {
                int n5 = ((Slot)candidateSlot).getIndex();
                if (((Slot)candidateSlot).inventory != minecraftClient.player.getInventory() || n5 < 0 || n5 >= 36 || n5 == this.l || this.c[n5] != n4 || this.E[n5] <= 0 || this.Y(((Slot)candidateSlot).getStack()) != n4 || ((Slot)candidateSlot).getStack().getCount() != this.E[n5]) continue;
                object222d.add(((Slot)candidateSlot).id);
            }
            if (bl) {
                object222d.add(this.S);
            }
            int n6 = object222d.size();
            for (Slot slot2 : generic3x3ContainerScreenHandler.slots) {
                if (!(slot2.inventory instanceof PlayerInventory)) {
                    if (n4 >= 0 && this.Y(slot2.getStack()) == n4) {
                        arrayList.add(slot2.id);
                    }
                    if (slot2.getStack().isEmpty() || this.Y(slot2.getStack()) != this.s) continue;
                    arrayList2.add(slot2.id);
                    continue;
                }
                if (bl || slot2.inventory != minecraftClient.player.getInventory() || slot2.getIndex() < 0 || slot2.getIndex() >= 36 || this.E[slot2.getIndex()] != 0 || !slot2.getStack().isEmpty() || !l72.v.get(slot2.id).isEmpty()) continue;
                object222d.add(slot2.id);
            }
            object222d.subList(n6, object222d.size()).sort(Comparator.comparingInt(n2 -> generic3x3ContainerScreenHandler.getSlot((int)n2).getIndex()));
            for (Slot slot3 : generic3x3ContainerScreenHandler.slots) {
                if (slot3.inventory instanceof PlayerInventory || !slot3.getStack().isEmpty() || !l72.v.get(slot3.id).isEmpty()) continue;
                arrayList2.add(slot3.id);
            }
            arrayList2.removeIf(n2 -> !this.q(generic3x3ContainerScreenHandler.getSlot((int)n2).getIndex(), this.a));
            object32d = le.S(arrayList, (List<Integer>)object222d, arrayList2, (n2, n3) -> l72.F(minecraftClient, (int)n2, (int)n3, n3 == this.S, true).Q() != null, n2 -> l72.u(minecraftClient, this.S, n2) != null);
            if (object32d == null) {
                Object object4 = arrayList.isEmpty() ? "armed source unavailable" : (object222d.isEmpty() ? "player destination unavailable: no truly empty baseline slot for duplicate arrival" : (arrayList2.isEmpty() ? "real return unavailable: no real-map or empty container slot" : null));
                StringBuilder stringBuilder = new StringBuilder("sources=" + String.valueOf(arrayList) + " destinations=" + String.valueOf(object222d) + " eligibleReturns=" + String.valueOf(arrayList2) + " afterRemoval=" + bl);
                boolean bl2 = false;
                String string = null;
                String string2 = null;
                Iterator iterator = arrayList.iterator();
                while (iterator.hasNext()) {
                    l7.e e2;
                    int n7 = (Integer)iterator.next();
                    int n8 = -1;
                    String string3 = null;
                    LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
                    Iterator iterator2 = object222d.iterator();
                    while (iterator2.hasNext()) {
                        int n9 = ((Integer)iterator2.next()).intValue();
                        e2 = l72.F(minecraftClient, n7, n9, n9 == this.S, true);
                        if (e2.Q() != null) {
                            n8 = n9;
                            break;
                        }
                        linkedHashMap.merge(e2.e(), 1, Integer::sum);
                        if (string == null) {
                            string = e2.e();
                        }
                        if (string3 != null) continue;
                        string3 = "destination=" + n9 + " " + e2.e() + " " + l72.m(n7, n9);
                    }
                    stringBuilder.append("\nsource=").append(n7).append(" delivery=").append(n8).append(" firstReject=").append(string3).append(" rejectionCounts=").append(linkedHashMap);
                    bl2 |= n8 >= 0;
                    for (Slot slot4 : generic3x3ContainerScreenHandler.slots) {
                        if (slot4.inventory instanceof PlayerInventory) continue;
                        e2 = l72.F(minecraftClient, this.S, slot4.id, false, true);
                        String string4 = slot4.id == n7 ? "excluded chosen source" : (!arrayList2.contains(slot4.id) ? "ineligible return (not real-map/empty); planner=" + e2.e() : e2.e());
                        stringBuilder.append("\nsource=").append(n7).append(" return=").append(slot4.id).append(" returnPlan=").append(string4).append(" ").append(l72.m(this.S, slot4.id));
                        if (string2 != null || n8 < 0 || slot4.id == n7 || !arrayList2.contains(slot4.id)) continue;
                        string2 = string4;
                    }
                }
                if (object4 == null) {
                    object4 = bl2 ? "real return unavailable: " + (string2 == null ? "only chosen source eligible" : string2) : "armed delivery invalid: " + string;
                }
                this.U(minecraftClient, l72, (String)object4, stringBuilder.toString());
                return;
            }
            this.U = ((le.v)object32d).w();
            this.N = ((le.v)object32d).T();
            this.i = ((le.v)object32d).r();
            this.oF = this.R = generic3x3ContainerScreenHandler.getSlot(this.N).getIndex();
            this.oo = m4.W(this.l, this.oF, this.E[this.l], this.oF == this.l ? 0 : this.E[this.oF], l72.v.get(this.S), this.oF != this.l && !l72.v.get(this.N).isEmpty() ? l72.v.get(this.N) : l72.v.get(this.U), ItemStack::copyWithCount);
            this.b(com.blacklist.loader.features.donut.mt.g.r);
            l72.M(minecraftClient, this.S, this.i, this.d() + " RETURN_REAL", true);
        } else if (this.W == com.blacklist.loader.features.donut.mt.g.r) {
            this.b(com.blacklist.loader.features.donut.mt.g.M);
            l72.M(minecraftClient, this.U, this.N, this.d() + " DELIVER_ARMED", true);
        } else {
            if (!l72.R()) {
                this.b(minecraftClient, "final quantity ledger changed");
                return;
            }
            this.q(true, "two one-card batches confirmed");
        }
        if (l72.A != null) {
            this.b(minecraftClient, l72.A);
        }
    }

    private void U(MinecraftClient minecraftClient, l7 l72, String string, String string2) {
        StringBuilder stringBuilder = new StringBuilder("SWAP " + this.d() + " PREFLIGHT REJECT sync=" + l72.n.syncId + " revision=" + l72.n.getRevision() + " realMap=" + this.s + " armedMap=" + this.w(this.H) + " arrival=" + this.S + " arrivalInv=" + this.l + " source=" + this.U + " destination=" + this.N + " cursorSafe=" + l72.V() + " " + l72.L(-1) + " reason=" + string + "\n" + string2);
        for (Slot slot2 : l72.n.slots) {
            stringBuilder.append("\n").append(l72.L(slot2.id));
            if (slot2.inventory != minecraftClient.player.getInventory() || slot2.getIndex() < 0 || slot2.getIndex() >= 36) continue;
            stringBuilder.append(" inv=").append(slot2.getIndex()).append(" drawBaselineMap=").append(this.c[slot2.getIndex()]).append(" drawBaselineCount=").append(this.E[slot2.getIndex()]);
        }
        CardEventLog.debug((String)stringBuilder.toString());
        this.b(minecraftClient, string);
    }

    private void R(MinecraftClient minecraftClient) {
        if (this.W == com.blacklist.loader.features.donut.mt.g.A || this.W == com.blacklist.loader.features.donut.mt.g.r || this.W == com.blacklist.loader.features.donut.mt.g.M || this.W == com.blacklist.loader.features.donut.mt.g.F) {
            this.x(minecraftClient);
            return;
        }
        ++this.L;
        if (this.L > 1200) {
            this.l(false, "whole-swap timeout");
            return;
        }
        switch (this.W.ordinal()) {
            case 1: {
                ++this.T;
                if (this.x >= 0) {
                    ScreenHandler screenHandler;
                    if (this.H(minecraftClient) != null) {
                        SwapOpenLog.log((String)("REQUEST retained harness live syncId=" + this.x + " tick=" + this.T));
                        this.b(com.blacklist.loader.features.donut.mt.g.A);
                        this.x(minecraftClient);
                        break;
                    }
                    if (minecraftClient.player != null && (screenHandler = minecraftClient.player.currentScreenHandler) instanceof Generic3x3ContainerScreenHandler) {
                        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
                        this.x = generic3x3ContainerScreenHandler.syncId;
                        SwapOpenLog.log((String)("REQUEST adopting live open syncId=" + generic3x3ContainerScreenHandler.syncId + " tick=" + this.T + " screenOpen=" + (minecraftClient.currentScreen != null)));
                        CardEventLog.debug((String)("SWAP " + this.d() + " retained harness vanished - adopting live open syncId=" + generic3x3ContainerScreenHandler.syncId));
                        this.b(com.blacklist.loader.features.donut.mt.g.t);
                        break;
                    }
                    if (!mt.K(minecraftClient.currentScreen)) {
                        this.x = -1;
                        SwapOpenLog.log((String)("REQUEST retained harness gone - reopening tick=" + this.T));
                        CardEventLog.debug((String)("SWAP " + this.d() + " retained harness vanished - reopening"));
                        this.y(minecraftClient);
                        break;
                    }
                    SwapOpenLog.log((String)("REQUEST retained gone but screen open tick=" + this.T + " screen=" + (minecraftClient.currentScreen == null ? "null" : minecraftClient.currentScreen.getClass().getSimpleName()) + " handler=" + (minecraftClient.player.currentScreenHandler == null ? "null" : minecraftClient.player.currentScreenHandler.getClass().getSimpleName())));
                    break;
                }
                if (this.T < 1) break;
                SwapOpenLog.log((String)("REQUEST fresh - compact requestContainerOpen tick=" + this.T));
                this.y(minecraftClient);
                break;
            }
            case 2: {
                ++this.T;
                if (this.x >= 0) {
                    SwapOpenLog.log((String)("WAIT_OPEN open arrived tick=" + this.T + " syncId=" + this.x));
                    CardEventLog.debug((String)("SWAP " + this.d() + " open-arrived tick=" + this.T + " syncId=" + this.x));
                    this.b(com.blacklist.loader.features.donut.mt.g.A);
                    this.x(minecraftClient);
                    break;
                }
                if (this.T >= 100 && this.p == null) {
                    this.l(false, "dispenser did not open; no cards moved");
                    break;
                }
                if (this.T >= 660) {
                    SwapOpenLog.log((String)("WAIT_OPEN open timeout tick=" + this.T + " screen=" + (minecraftClient.currentScreen == null ? "null" : minecraftClient.currentScreen.getClass().getSimpleName())));
                    this.b("open timeout");
                    break;
                }
                if (!this.ob.L(this.L)) break;
                this.S(minecraftClient);
                break;
            }
            default: {
                this.W = com.blacklist.loader.features.donut.mt.g.a;
            }
        }
    }

    private void y(MinecraftClient minecraftClient) {
        if (this.j == null) {
            this.l(false, "dispenser unknown");
            return;
        }
        this.S(minecraftClient);
        this.b(com.blacklist.loader.features.donut.mt.g.t);
    }

    private void S(MinecraftClient minecraftClient) {
        if (!this.ob.L(this.L) || this.L - this.f < 4) {
            return;
        }
        if (this.j == null || minecraftClient == null || minecraftClient.player == null || minecraftClient.interactionManager == null || minecraftClient.getNetworkHandler() == null || minecraftClient.world == null) {
            return;
        }
        BlockHitResult blockHitResult = this.l(minecraftClient);
        if (blockHitResult == null) {
            SwapOpenLog.log((String)("open blocked: no visible dispenser face pos=" + String.valueOf(this.j)));
            return;
        }
        boolean bl = minecraftClient.player.isSneaking();
        double d2 = this.Y(minecraftClient);
        SwapOpenLog.log((String)("open-issue phase=" + String.valueOf((Object)this.W) + " tick=" + this.T + " sneaking=" + bl + " dist=" + String.format("%.1f", d2) + " syncId=" + this.x + " pass=" + this.ot));
        CardEventLog.debug((String)("SWAP " + this.d() + " open-issue phase=" + String.valueOf((Object)this.W) + " tick=" + this.T + " sneaking=" + bl + " dist=" + String.format("%.1f", d2) + " syncId=" + this.x));
        if (minecraftClient.player.isSneaking() || minecraftClient.options.useKey.isPressed()) {
            return;
        }
        this.c(minecraftClient, blockHitResult, n2 -> {
            this.f = this.L;
            this.ob.T(n2, this.L);
        });
    }

    protected void c(MinecraftClient minecraftClient, BlockHitResult blockHitResult, IntConsumer intConsumer) {
        mv.b(minecraftClient, blockHitResult, () -> {
            if (!this.e() || minecraftClient.player == null || minecraftClient.world == null || minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler || minecraftClient.player.isSneaking() || minecraftClient.options.useKey.isPressed() || !blockHitResult.getBlockPos().equals(this.K(minecraftClient))) {
                return false;
            }
            this.F = true;
            try {
                minecraftClient.interactionManager.interactBlock(minecraftClient.player, Hand.MAIN_HAND, blockHitResult);
                intConsumer.accept(((ClientWorldAccessor)minecraftClient.world).BlacklistRig$getPendingUpdateManager().getSequence());
                boolean bl = true;
                return bl;
            }
            finally {
                this.F = false;
            }
        });
    }

    static int c(int n2, int n3) {
        return n2 >= 0 && n2 < 9 ? n2 : n3;
    }

    private BlockHitResult l(MinecraftClient minecraftClient) {
        return mt.E(minecraftClient, this.j);
    }

    protected static BlockHitResult E(MinecraftClient minecraftClient, BlockPos blockPos) {
        Object object;
        HitResult hitResult = minecraftClient.crosshairTarget;
        if (hitResult instanceof BlockHitResult && ((BlockHitResult)(object = (BlockHitResult)hitResult)).getType() == HitResult.Type.BLOCK && ((BlockHitResult)object).getBlockPos().equals(blockPos) && minecraftClient.player.getEyePos().squaredDistanceTo(((HitResult)object).getPos()) <= Math.pow(minecraftClient.player.getBlockInteractionRange(), 2.0)) {
            return (BlockHitResult)object;
        }
        object = minecraftClient.player.getEyePos();
        hitResult = null;
        double d2 = Double.MAX_VALUE;
        for (Direction direction : Direction.values()) {
            Vec3d vec3d = Vec3d.ofCenter(blockPos).add((double)direction.getOffsetX() * 0.499, (double)direction.getOffsetY() * 0.499, (double)direction.getOffsetZ() * 0.499);
            BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext((Vec3d)object, vec3d, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, minecraftClient.player));
            double d3 = ((Vec3d)object).squaredDistanceTo(blockHitResult.getPos());
            if (blockHitResult.getType() != HitResult.Type.BLOCK || !blockHitResult.getBlockPos().equals(blockPos) || !(d3 <= minecraftClient.player.getBlockInteractionRange() * minecraftClient.player.getBlockInteractionRange()) || !(d3 < d2)) continue;
            hitResult = blockHitResult;
            d2 = d3;
        }
        return (BlockHitResult)hitResult;
    }

    private void b(String string) {
        if (this.ot < 6) {
            ++this.ot;
            SwapOpenLog.log((String)("retry (" + string + ") pass=" + this.ot + " phase=" + String.valueOf((Object)this.W) + " tick=" + this.T));
            CardEventLog.debug((String)("SWAP " + this.d() + " retry (" + string + ")"));
            this.o(1, "retry " + string);
            return;
        }
        SwapOpenLog.log((String)("CRITICAL fail (" + string + ") after pass=" + this.ot));
        this.l(false, string);
    }

    private void T(MinecraftClient minecraftClient) {
        this.p = null;
        if (minecraftClient == null || minecraftClient.player == null) {
            return;
        }
        if (this.x >= 0 && minecraftClient.player.currentScreenHandler != null && minecraftClient.player.currentScreenHandler.syncId == this.x) {
            SwapOpenLog.log((String)("close suppressed container syncId=" + this.x + " phase=" + String.valueOf((Object)this.W)));
            if (minecraftClient.currentScreen instanceof InventoryScreen || minecraftClient.currentScreen instanceof ChatScreen) {
                minecraftClient.getNetworkHandler().sendPacket(new CloseHandledScreenC2SPacket(this.x));
            } else {
                minecraftClient.player.closeHandledScreen();
            }
        }
        minecraftClient.player.currentScreenHandler = minecraftClient.player.playerScreenHandler;
        this.x = -1;
    }

    private void l(boolean bl, String string) {
        if (!bl) {
            CardEventLog.game((String)this.d(), (String)("Swap failed: " + string));
        }
        CardEventLog.debug((String)("SWAP " + this.d() + " " + (bl ? "OK" : "FAIL") + " (" + string + ") real=" + this.x(this.a) + " ->" + this.x(this.H)));
        if (!bl && this.a(MinecraftClient.getInstance())) {
            this.o(2, "cleanup " + string);
            return;
        }
        this.q(bl, string);
    }

    private void q(boolean bl, String string) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        l7 l72 = this.p;
        if (l72 != null) {
            SwapOpenLog.log((String)("BATCH TRACE " + this.d() + " " + this.B(minecraftClient) + " " + l72.v()));
        }
        SwapOpenLog.log((String)("finishSwapDecided ok=" + bl + " reason=" + string + " syncId=" + this.x + " queue=" + this.pendingLabel() + " phase=" + String.valueOf((Object)this.W)));
        this.T(minecraftClient);
        this.o = 0;
        int n2 = this.B = bl ? 12 : 0;
        if (bl) {
            this.w(this.a, this.H);
        }
        this.m();
        if (bl && !this.og.isEmpty() && l72 != null) {
            this.e = new HashMap<Integer, Integer>(this.oV);
            com.blacklist.loader.features.donut.n.M(this.c, this.E, this.l, this.R, this.w(this.H));
            System.arraycopy(this.c, 0, this.M, 0, 36);
            System.arraycopy(this.E, 0, this.G, 0, 36);
        }
        this.p();
        this.W = com.blacklist.loader.features.donut.mt.g.a;
        this.z = false;
        if (bl) {
            ItemStack itemStack = minecraftClient.player.getMainHandStack();
            if (this.H() && itemStack.isOf(Items.FILLED_MAP) && this.Y(itemStack) >= 0 && (this.r != null && this.Y(itemStack) == this.Y(this.r) || this.Y(itemStack) == this.w(this.H))) {
                this.r = itemStack.copy();
                this.oC = true;
            } else {
                this.C();
                this.X();
            }
        }
        if (!bl) {
            this.C();
            this.X();
        }
        this.h = bl ? 16 : 0;
        this.Z("swap end " + (bl ? "ok" : "fail") + " " + string);
        if (this.n >= 0 && !this.og.isEmpty() && this.og.peekFirst() == this.A) {
            this.K = this.n;
            this.C = this.A;
            this.n();
        } else {
            this.x();
            this.p();
        }
    }

    private void o(int n2, String string) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!this.a(minecraftClient)) {
            this.T(minecraftClient);
            this.h(minecraftClient, n2, string);
            return;
        }
        this.b(minecraftClient, string + ": occupied cursor before batch");
    }

    private void h(MinecraftClient minecraftClient, int n2, String string) {
        switch (n2) {
            case 1: {
                this.J = 0;
                this.x = -1;
                this.T = 1;
                this.W = com.blacklist.loader.features.donut.mt.g.b;
                break;
            }
            case 2: {
                this.q(false, string);
                break;
            }
            default: {
                this.T(minecraftClient);
                this.W = com.blacklist.loader.features.donut.mt.g.a;
                this.p();
                CardEventLog.debug((String)("SWAP " + this.d() + " aborted"));
            }
        }
    }

    private boolean a(MinecraftClient minecraftClient) {
        Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = this.H(minecraftClient);
        return generic3x3ContainerScreenHandler != null && !generic3x3ContainerScreenHandler.getCursorStack().isEmpty();
    }

    private void m() {
        if (this.og.isEmpty()) {
            return;
        }
        CardEventLog.debug((String)("PLAYED " + this.d() + " next=" + String.valueOf(this.og.peekFirst())));
        this.og.pollFirst();
        if (this.og.isEmpty()) {
            this.e.clear();
            if (this.W == com.blacklist.loader.features.donut.mt.g.a && this.x >= 0) {
                if (this.p != null && this.p.V()) {
                    this.T(MinecraftClient.getInstance());
                } else {
                    this.b(MinecraftClient.getInstance(), "queue ended without a safe cursor snapshot");
                }
            }
        } else {
            this.y();
        }
    }

    private void b(g g10) {
        this.W = g10;
        if (this.p != null) {
            this.p.C(this.B(MinecraftClient.getInstance()));
        }
        this.T = 0;
    }

    private void x() {
        this.n = -1;
        this.oB = 0;
        this.A = 0;
    }

    private void p() {
        this.oo = Map.of();
        this.oF = -1;
        this.K = -1;
        this.C = -1;
        this.Y = -1;
        this.y = null;
    }

    public int Z() {
        return this.x;
    }

    private void n() {
        this.Y = -1;
        if (this.K < 0) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return;
        }
        this.Y = this.w >= 0 && this.w < 36 && this.Y(minecraftClient.player.getInventory().getStack(this.w)) == this.K ? this.w : this.i(minecraftClient, this.K);
    }

    public void v(int n2, int n3, int n4) {
        ScreenHandler screenHandler;
        if (n4 < 0) {
            return;
        }
        int n5 = this.h(new MapIdComponent(n4));
        if (n5 < 1) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ScreenHandler screenHandler2 = screenHandler = n2 == 0 ? minecraftClient.player.playerScreenHandler : minecraftClient.player.currentScreenHandler;
        if (n3 < 0 || n3 >= screenHandler.slots.size()) {
            return;
        }
        Slot slot2 = screenHandler.getSlot(n3);
        if (slot2.inventory != minecraftClient.player.getInventory() || slot2.getIndex() >= 36) {
            return;
        }
        this.w = slot2.getIndex();
        if (!this.og.isEmpty() && this.W == com.blacklist.loader.features.donut.mt.g.a && this.N(minecraftClient, n4) < 0) {
            return;
        }
        if (this.og.isEmpty()) {
            this.K = n4;
            this.n();
            CardEventLog.debug((String)("SWAP " + this.d() + " slot-update sync=" + n2 + " slot=" + n3 + " real=" + this.x(n5) + " (no plan armed)"));
            return;
        }
        if (this.W != com.blacklist.loader.features.donut.mt.g.a) {
            return;
        }
        int n6 = this.og.peekFirst();
        if (n5 == n6) {
            CardEventLog.debug((String)("SWAP " + this.d() + " slot-update real=" + this.x(n5) + " == pending (no swap needed)"));
            return;
        }
        this.K = n4;
        this.C = n6;
        this.n();
        this.s();
        if (!this.G(n5, n6)) {
            this.w(n5, n5);
            CardEventLog.debug((String)("SWAP " + this.d() + " skip (dealer already wins) real=" + this.x(n5) + " armed=" + this.x(n6) + " queue=" + this.pendingLabel()));
            this.p();
            this.m();
            return;
        }
        if (!this.e(MinecraftClient.getInstance(), n4, n5) && this.i(MinecraftClient.getInstance(), n4) >= 0) {
            this.n = n4;
            this.oB = n5;
            this.A = n6;
        }
    }

    static boolean K(Screen screen2) {
        return screen2 != null && !(screen2 instanceof InventoryScreen) && !(screen2 instanceof ChatScreen);
    }

    private Generic3x3ContainerScreenHandler H(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.player == null || mt.K(minecraftClient.currentScreen)) {
            return null;
        }
        ScreenHandler screenHandler = minecraftClient.player.currentScreenHandler;
        if (screenHandler instanceof Generic3x3ContainerScreenHandler) {
            Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler = (Generic3x3ContainerScreenHandler)screenHandler;
            if (generic3x3ContainerScreenHandler.syncId == this.x) {
                return generic3x3ContainerScreenHandler;
            }
        }
        return null;
    }

    protected boolean q(int n2, int n3) {
        return true;
    }

    private int W(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        if (n2 < 0) {
            return -1;
        }
        for (Slot slot2 : generic3x3ContainerScreenHandler.slots) {
            ItemStack itemStack;
            if (slot2 == null || slot2.inventory instanceof PlayerInventory || (itemStack = slot2.getStack()) == null || !itemStack.isOf(Items.FILLED_MAP) || this.Y(itemStack) != n2) continue;
            return slot2.id;
        }
        return -1;
    }

    private int Z(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, ItemStack itemStack) {
        ItemStack itemStack2;
        Slot slot2;
        int n2 = this.Y(itemStack);
        int n3 = this.h(itemStack.getComponents().get(DataComponentTypes.MAP_ID));
        int n4 = -1;
        if (n3 >= 1 && n2 >= 0) {
            n4 = this.W(generic3x3ContainerScreenHandler, n2);
            if (n4 < 0) {
                n4 = this.J(n3);
            }
        } else {
            n4 = this.U;
        }
        if (n4 >= 0 && (slot2 = generic3x3ContainerScreenHandler.getSlot(n4)) != null && (itemStack2 = slot2.getStack()) != null && !itemStack2.isEmpty() && this.Y(itemStack2) != n2) {
            n4 = -1;
        }
        if (n4 < 0) {
            n4 = this.U(generic3x3ContainerScreenHandler);
        }
        return n4;
    }

    private int U(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        for (Slot slot2 : generic3x3ContainerScreenHandler.slots) {
            if (slot2 == null || slot2.inventory instanceof PlayerInventory || !slot2.getStack().isEmpty()) continue;
            return slot2.id;
        }
        return -1;
    }

    private int m(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        int n3 = this.w(n2);
        return n3 < 0 ? -1 : this.W(generic3x3ContainerScreenHandler, n3);
    }

    private int i(MinecraftClient minecraftClient, int n2) {
        if (minecraftClient == null || minecraftClient.player == null) {
            return -1;
        }
        PlayerInventory playerInventory = minecraftClient.player.getInventory();
        for (int i2 = 0; i2 < playerInventory.size(); ++i2) {
            ItemStack itemStack = playerInventory.getStack(i2);
            if (itemStack == null || !itemStack.isOf(Items.FILLED_MAP) || this.Y(itemStack) != n2) continue;
            return i2;
        }
        return -1;
    }

    private int x(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        if (n2 < 0) {
            return -1;
        }
        for (Slot slot2 : generic3x3ContainerScreenHandler.slots) {
            ItemStack itemStack;
            if (slot2 == null || !(slot2.inventory instanceof PlayerInventory) || (itemStack = slot2.getStack()) == null || !itemStack.isOf(Items.FILLED_MAP) || this.Y(itemStack) != n2) continue;
            return slot2.id;
        }
        return -1;
    }

    private boolean A(MinecraftClient minecraftClient, int n2) {
        return this.i(minecraftClient, n2) >= 0;
    }

    private int f(int n2) {
        if (n2 >= 0 && n2 < 9) {
            return n2 + 36;
        }
        return n2;
    }

    private boolean o(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        return this.z(generic3x3ContainerScreenHandler, this.w(n2));
    }

    private boolean z(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2) {
        ItemStack itemStack = generic3x3ContainerScreenHandler.getCursorStack();
        return itemStack != null && itemStack.isOf(Items.FILLED_MAP) && this.Y(itemStack) == n2;
    }

    private boolean H(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        return this.G(generic3x3ContainerScreenHandler, n2, this.w(n3));
    }

    private boolean G(Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler, int n2, int n3) {
        if (n2 < 0 || n2 >= generic3x3ContainerScreenHandler.slots.size()) {
            return false;
        }
        Slot slot2 = generic3x3ContainerScreenHandler.getSlot(n2);
        if (slot2 == null) {
            return false;
        }
        ItemStack itemStack = slot2.getStack();
        return itemStack != null && itemStack.isOf(Items.FILLED_MAP) && this.Y(itemStack) == n3;
    }

    private double Y(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.player == null || this.j == null) {
            return -1.0;
        }
        Box box = new Box(this.j);
        return Math.sqrt(box.squaredMagnitude(minecraftClient.player.getEyePos()));
    }

    private void Z(String string) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.player == null) {
            return;
        }
        StringBuilder stringBuilder = new StringBuilder();
        int n2 = minecraftClient.player.getInventory().getSelectedSlot();
        for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
            int n3;
            ItemStack itemStack = minecraftClient.player.getInventory().getStack(i2);
            if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.FILLED_MAP)) continue;
            MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.MAP_ID);
            int n4 = n3 = mapIdComponent == null ? -1 : this.h(mapIdComponent);
            if (n3 < 1) continue;
            if (!stringBuilder.isEmpty()) {
                stringBuilder.append(", ");
            }
            stringBuilder.append("v").append(this.x(n3)).append("x").append(itemStack.getCount()).append("@").append(i2).append(i2 == n2 ? "(sel)" : oD);
        }
        CardEventLog.debug((String)("DUMP " + this.d() + " " + string + " selected=" + n2 + " cards=[" + String.valueOf(stringBuilder) + "]"));
    }

    private int Y(ItemStack itemStack) {
        MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.MAP_ID);
        return mapIdComponent == null ? -1 : mapIdComponent.id();
    }

    private int h(MapIdComponent mapIdComponent) {
        if (mapIdComponent == null) {
            return -1;
        }
        mj mj2 = mj.z();
        if (mj2.r() && mj2.hasImportedTemplates()) {
            return mj2.x(mapIdComponent.id());
        }
        for (Map.Entry<Integer, MapIdComponent> entry : this.D.entrySet()) {
            if (entry.getValue() == null || entry.getValue().id() != mapIdComponent.id()) continue;
            return entry.getKey();
        }
        return -1;
    }

    private Map<Integer, Integer> Q() {
        return this.oW.computeIfAbsent(this.a(), string -> new HashMap());
    }

    private Map<Integer, Integer> L() {
        return this.P.computeIfAbsent(this.a(), string -> new HashMap());
    }

    private String a() {
        return this.q == null ? oD : this.q;
    }

    private boolean A() {
        Map<Integer, Integer> map = this.Y();
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            if (entry.getValue() <= this.e.getOrDefault(entry.getKey(), 0)) continue;
            return true;
        }
        return false;
    }

    private Map<Integer, Integer> Y() {
        HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient != null && minecraftClient.player != null) {
            for (int i2 = 0; i2 < minecraftClient.player.getInventory().size(); ++i2) {
                this.s(hashMap, minecraftClient.player.getInventory().getStack(i2));
            }
        }
        if (minecraftClient != null && minecraftClient.world != null) {
            for (Entity entity : minecraftClient.world.getEntities()) {
                if (!(entity instanceof ItemFrameEntity)) continue;
                ItemFrameEntity itemFrameEntity = (ItemFrameEntity)entity;
                this.s(hashMap, itemFrameEntity.getHeldItemStack());
            }
        }
        return hashMap;
    }

    private void s(Map<Integer, Integer> map, ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.FILLED_MAP)) {
            return;
        }
        MapIdComponent mapIdComponent = itemStack.getComponents().get(DataComponentTypes.MAP_ID);
        if (mapIdComponent != null) {
            map.merge(mapIdComponent.id(), itemStack.getCount(), Integer::sum);
        }
    }

    public static enum g {

        a,
        b,
        t,
        A,
        r,
        M,
        F;

    }
}

