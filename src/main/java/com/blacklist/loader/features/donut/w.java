/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.spawner.RealItemProtection
 *  com.blacklist.spawner.SpawnerFeedback
 *  com.blacklist.spawner.SpawnerKind
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.l8;
import com.blacklist.loader.features.donut.ln;
import com.blacklist.loader.features.donut.m9;
import com.blacklist.loader.features.donut.ma;
import com.blacklist.loader.features.donut.mc;
import com.blacklist.loader.features.donut.x;
import com.blacklist.render.BlacklistLog;
import com.blacklist.spawner.RealItemProtection;
import com.blacklist.spawner.SpawnerFeedback;
import com.blacklist.spawner.SpawnerKind;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.registry.Registries;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;

public final class w {
    private static final Map<Integer, ItemStack> a = new LinkedHashMap<Integer, ItemStack>();
    private static final Map<Item, Integer> q = new LinkedHashMap<Item, Integer>();
    private static final Map<Item, Integer> Z = new LinkedHashMap<Item, Integer>();
    private static Object J;
    private static Object d;
    private static BlockPos R;
    private static ScreenHandler T;
    private static boolean c;
    private static boolean L;
    private static boolean u;
    private static boolean F;
    private static boolean w;
    private static boolean j;
    private static int t;
    private static int i;
    private static int X;
    private static int o;
    private static int A;
    private static int P;
    private static int l;
    private static int e;
    private static Item C;
    private static boolean N;

    public static boolean L(int n2) {
        return a.containsKey(n2);
    }

    public static int U(Item item) {
        int n2 = 0;
        for (ItemStack itemStack : a.values()) {
            if (!itemStack.isOf(item)) continue;
            n2 += itemStack.getCount();
        }
        return n2;
    }

    public static ItemStack C(int n2, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            return itemStack;
        }
        ItemStack itemStack2 = a.get(n2);
        if (itemStack2 == null) {
            return itemStack;
        }
        int n3 = Z.getOrDefault(itemStack2.getItem(), 0);
        for (Map.Entry<Integer, ItemStack> entry : a.entrySet()) {
            if (!entry.getValue().isOf(itemStack2.getItem())) continue;
            if (entry.getKey() == n2) {
                int n4 = itemStack2.getCount() - Math.min(n3, itemStack2.getCount());
                return n4 <= 0 ? itemStack : RealItemProtection.preview((ItemStack)new ItemStack(itemStack2.getItem(), n4));
            }
            n3 = Math.max(0, n3 - entry.getValue().getCount());
        }
        return itemStack;
    }

    public static int T(Item item, int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (c || n2 <= 0 || !SpawnerKind.isLoot((Item)item) || minecraftClient.player == null || minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler || !minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty()) {
            return 0;
        }
        if (J != minecraftClient.player || d != minecraftClient.world) {
            com.blacklist.loader.features.donut.w.q();
        }
        J = minecraftClient.player;
        d = minecraftClient.world;
        for (int i2 = 0; i2 < 36; ++i2) {
            ItemStack itemStack;
            int n3 = x.k(i2);
            if (n3 < 0 || ma.Q().J(n3) || !minecraftClient.player.getInventory().getStack(n3).isEmpty() || (itemStack = a.get(n3)) != null && (!itemStack.isOf(item) || itemStack.getCount() >= 64)) continue;
            int n4 = Math.min(n2, 64 - (itemStack == null ? 0 : itemStack.getCount()));
            a.put(n3, new ItemStack(item, n4 + (itemStack == null ? 0 : itemStack.getCount())));
            x.i(i2, n3);
            return n4;
        }
        return 0;
    }

    public static void i() {
        com.blacklist.loader.features.donut.w.o(null);
    }

    public static void o(BlockPos blockPos) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (a.isEmpty() || c || minecraftClient.player == null) {
            return;
        }
        if (minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler || !minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty()) {
            com.blacklist.loader.features.donut.w.S("Empty your cursor before withdrawing loot.");
            return;
        }
        q.clear();
        R = blockPos == null ? null : blockPos.toImmutable();
        for (ItemStack itemStack : a.values()) {
            q.merge(itemStack.getItem(), itemStack.getCount(), Integer::sum);
        }
        q.replaceAll((item, n2) -> ln.d(n2));
        L = true;
        c = true;
        X = t + 120;
        i = t + 100;
        minecraftClient.player.networkHandler.sendChatCommand("shop");
    }

    public static boolean Y(OpenScreenS2CPacket openScreenS2CPacket) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.isOnThread() || !L || minecraftClient.player == null) {
            return false;
        }
        if (minecraftClient.currentScreen != null || minecraftClient.player != J || minecraftClient.world != d || t > i) {
            com.blacklist.loader.features.donut.w.S("Shop purchase stopped: another screen opened or the request expired.");
            return false;
        }
        Object obj = openScreenS2CPacket.getScreenHandlerType().create(openScreenS2CPacket.getSyncId(), minecraftClient.player.getInventory());
        if (!(obj instanceof GenericContainerScreenHandler)) {
            com.blacklist.loader.features.donut.w.S("Unsupported shop menu.");
            return false;
        }
        T = obj;
        minecraftClient.player.currentScreenHandler = obj;
        L = false;
        i = t + 100;
        return true;
    }

    public static void w() {
        if (!MinecraftClient.getInstance().isOnThread()) {
            return;
        }
        ++o;
        if (c && u && !j) {
            j = true;
            l8.o(0L, () -> {
                j = false;
                if (c && u) {
                    com.blacklist.loader.features.donut.w.N(MinecraftClient.getInstance());
                }
            });
        }
    }

    public static boolean L() {
        return MinecraftClient.getInstance().isOnThread() && t < X;
    }

    public static boolean r(Text text, boolean bl) {
        boolean bl2;
        if (!com.blacklist.loader.features.donut.w.L()) {
            return false;
        }
        String string = text.getString().toLowerCase(Locale.ROOT);
        boolean bl3 = string.contains("not enough") || string.contains("insufficient") || string.contains("inventory full") || string.contains("inventory is full") || string.contains("cannot afford") || string.contains("can't afford");
        boolean bl4 = bl2 = bl3 || string.contains("bought") || string.contains("purchas") || string.contains("paid") || string.contains("shop") || string.contains("received") || string.contains("successfully") || string.contains("deducted");
        if (bl3 && c) {
            com.blacklist.loader.features.donut.w.S("Shop purchase failed; remaining withdrawals cancelled.");
        }
        return bl || bl2;
    }

    public static void tick(MinecraftClient minecraftClient) {
        ++t;
        com.blacklist.loader.features.donut.w.N(minecraftClient);
    }

    private static void N(MinecraftClient minecraftClient) {
        if (!(J == null || J == minecraftClient.player && d == minecraftClient.world && ma.Q().K())) {
            com.blacklist.loader.features.donut.w.S(null);
            X = 0;
            return;
        }
        if (!c) {
            if (!a.isEmpty() && !(minecraftClient.currentScreen instanceof mc)) {
                com.blacklist.loader.features.donut.w.q();
            }
            return;
        }
        if (minecraftClient.player == null || minecraftClient.interactionManager == null) {
            com.blacklist.loader.features.donut.w.q();
            return;
        }
        if (minecraftClient.currentScreen instanceof InventoryScreen) {
            w = true;
            minecraftClient.setScreen(null);
        }
        if (minecraftClient.currentScreen != null || minecraftClient.player.isDead()) {
            com.blacklist.loader.features.donut.w.S("Shop purchase cancelled.");
            return;
        }
        if (t > i) {
            com.blacklist.loader.features.donut.w.S(N ? "Shop purchase stopped: cannot read the server price (details in latest.log)." : "Shop purchase timed out; no retry was sent.");
            return;
        }
        if (L) {
            return;
        }
        if (F) {
            com.blacklist.loader.features.donut.w.z(minecraftClient);
            return;
        }
        if (T == null || minecraftClient.player.currentScreenHandler != T) {
            com.blacklist.loader.features.donut.w.S("Shop closed before purchases completed.");
            return;
        }
        if (u) {
            if (o <= A || com.blacklist.loader.features.donut.w.Y(C) < P + 64 || !T.getCursorStack().isEmpty()) {
                return;
            }
            q.computeIfPresent(C, (item, n2) -> n2 - 1);
            Z.merge(C, 64, Integer::sum);
            X = t + 20;
            u = false;
            i = t + 100;
        }
        if ((C = (Item)q.entrySet().stream().filter(entry -> (Integer)entry.getValue() > 0).map(Map.Entry::getKey).findFirst().orElse(null)) == null) {
            minecraftClient.player.closeHandledScreen();
            T = null;
            F = true;
            i = t + 100;
            return;
        }
        for (Slot slot : com.blacklist.loader.features.donut.w.T.slots) {
            if (slot.inventory == minecraftClient.player.getInventory() || !slot.getStack().isOf(C)) continue;
            LoreComponent loreComponent = slot.getStack().get(DataComponentTypes.field_49632);
            List<String> list = loreComponent == null ? List.of() : loreComponent.comp_2400().stream().map(Text::getString).toList();
            ln.e e2 = ln.g(list);
            if (e2 != ln.e.a) {
                if (e2 == ln.e.X && !N) {
                    BlacklistLog.warn((String)"FakeSpawner", (String)"Waiting for shop price for {}. Server lore: {}", (Object[])new Object[]{Registries.ITEM.getId(C), list});
                }
                if (e2 == ln.e.X) {
                    N = true;
                    continue;
                }
                BlacklistLog.warn((String)"FakeSpawner", (String)"Purchase blocked for {}: {}. Server lore: {}", (Object[])new Object[]{Registries.ITEM.getId(C), e2, list});
                com.blacklist.loader.features.donut.w.S("Shop purchase blocked: server listing is above $3M.");
                return;
            }
            if (!T.getCursorStack().isEmpty() || com.blacklist.loader.features.donut.w.u(C) < 64) {
                com.blacklist.loader.features.donut.w.S("Shop purchase stopped: inventory or cursor is full.");
                return;
            }
            N = false;
            P = com.blacklist.loader.features.donut.w.Y(C);
            A = o;
            u = true;
            X = t + 120;
            i = t + 100;
            minecraftClient.interactionManager.clickSlot(com.blacklist.loader.features.donut.w.T.syncId, slot.id, 0, SlotActionType.PICKUP, minecraftClient.player);
            return;
        }
    }

    private static int Y(Item item) {
        PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (!playerInventory.getStack(i2).isOf(item)) continue;
            n2 += playerInventory.getStack(i2).getCount();
        }
        return n2;
    }

    private static int u(Item item) {
        PlayerInventory playerInventory = MinecraftClient.getInstance().player.getInventory();
        int n2 = 0;
        for (int i2 = 0; i2 < 36; ++i2) {
            if (ma.Q().J(i2)) continue;
            ItemStack itemStack = playerInventory.getStack(i2);
            if (itemStack.isEmpty()) {
                n2 += 64;
                continue;
            }
            if (!itemStack.isOf(item)) continue;
            n2 += Math.max(0, itemStack.getMaxCount() - itemStack.getCount());
        }
        return n2;
    }

    private static int e(int n2) {
        return n2 < 9 ? n2 + 36 : n2;
    }

    private static void z(MinecraftClient minecraftClient) {
        if (minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler) {
            com.blacklist.loader.features.donut.w.S("Inventory changed; purchased loot kept.");
            return;
        }
        if (m9.a()) {
            return;
        }
        if (l >= 0) {
            if (minecraftClient.player.getInventory().getStack(l).getCount() < e || !minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty()) {
                return;
            }
            l = -1;
        }
        if (!minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty()) {
            return;
        }
        for (Map.Entry<Integer, ItemStack> entry : a.entrySet()) {
            int n2;
            int n3 = entry.getKey();
            ItemStack itemStack = entry.getValue();
            ItemStack itemStack2 = minecraftClient.player.getInventory().getStack(n3);
            if (!itemStack2.isEmpty() && !itemStack2.isOf(itemStack.getItem()) || (n2 = itemStack.getCount() - itemStack2.getCount()) <= 0) continue;
            for (int i2 = 0; i2 < 36; ++i2) {
                ItemStack itemStack3;
                if (i2 == n3 || !(itemStack3 = minecraftClient.player.getInventory().getStack(i2)).isOf(itemStack.getItem())) continue;
                int n4 = a.containsKey(i2) && a.get(i2).isOf(itemStack3.getItem()) ? a.get(i2).getCount() : 0;
                int n5 = Math.min(n2, itemStack3.getCount() - n4);
                if (n5 <= 0) continue;
                l = n3;
                e = itemStack2.getCount() + n5;
                A = o;
                i = t + 100;
                int n6 = itemStack3.getCount();
                m9.N("arrange purchased loot", m9.p(i2, n3, n5, n6), x::R, () -> com.blacklist.loader.features.donut.w.S("Inventory corrected; purchased loot kept in its real slots."));
                return;
            }
        }
        com.blacklist.loader.features.donut.w.S(null);
    }

    private static void S(String string) {
        boolean bl;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl2 = bl = w && minecraftClient.player == J;
        if (R != null && minecraftClient.player == J && minecraftClient.world == d) {
            LinkedHashMap<Item, Integer> linkedHashMap = new LinkedHashMap<Item, Integer>();
            for (ItemStack itemStack : a.values()) {
                linkedHashMap.merge(itemStack.getItem(), itemStack.getCount(), Integer::sum);
            }
            linkedHashMap.forEach((item, n2) -> ma.Q().y(R, (Item)item, Math.min(n2, Z.getOrDefault(item, 0))));
        }
        if (minecraftClient.player == J && T != null && minecraftClient.player.currentScreenHandler == T) {
            minecraftClient.player.closeHandledScreen();
        }
        com.blacklist.loader.features.donut.w.q();
        X = t + 20;
        if (string != null && minecraftClient.player != null) {
            SpawnerFeedback.show((Text)Text.literal(string), (boolean)false);
        }
        if (bl && minecraftClient.player != null) {
            minecraftClient.setScreen(new InventoryScreen(minecraftClient.player));
        }
    }

    public static void J() {
        com.blacklist.loader.features.donut.w.S(null);
        X = 0;
    }

    private static void q() {
        a.clear();
        q.clear();
        Z.clear();
        T = null;
        R = null;
        d = null;
        J = null;
        j = false;
        w = false;
        N = false;
        F = false;
        u = false;
        L = false;
        c = false;
        l = -1;
        x.R();
    }

    static {
        l = -1;
    }
}

