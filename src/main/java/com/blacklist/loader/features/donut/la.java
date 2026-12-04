/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.spawner.RealItemProtection
 *  com.blacklist.spawner.SpawnerFiles
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.l6;
import com.blacklist.loader.features.donut.lu;
import com.blacklist.loader.features.donut.m9;
import com.blacklist.loader.features.donut.ma;
import com.blacklist.render.BlacklistLog;
import com.blacklist.spawner.RealItemProtection;
import com.blacklist.spawner.SpawnerFiles;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.client.MinecraftClient;

public final class la {
    private static Map<Integer, l6.m> t = new HashMap<Integer, l6.m>();
    private static String l;
    private static long b;
    private static Path a;
    private static final Map<String, j> x;
    private static Map<Integer, ItemStack> W;
    private static Object y;
    private static boolean r;

    public static void expectRealPickup(ItemStack itemStack, int n2) {
        String string = RealItemProtection.signature((ItemStack)itemStack);
        j j2 = x.get(string);
        x.put(string, new j(Math.max(0, n2) + (j2 == null ? 0 : j2.N()), System.currentTimeMillis() + 10000L));
    }

    public static void s() {
        int n3;
        boolean bl;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (!minecraftClient.isOnThread()) {
            return;
        }
        if (m9.a()) {
            return;
        }
        if (minecraftClient.player == null || minecraftClient.world == null) {
            l = null;
            t.clear();
            x.clear();
            b = 0L;
            W = Map.of();
            y = null;
            return;
        }
        String string = minecraftClient.getCurrentServerEntry() == null ? "local" : minecraftClient.getCurrentServerEntry().address;
        boolean bl2 = bl = !string.equals(l);
        if (bl) {
            l = string;
            b = 0L;
            t.clear();
            a = FabricLoader.getInstance().getConfigDir().resolve("blacklist-client/fake-spawner-real-stacks-v2-" + RealItemProtection.hash((String)l) + ".txt");
            try {
                if (Files.exists(a, new LinkOption[0])) {
                    for (String string2 : Files.readAllLines(a)) {
                        String[] stringArray = string2.split("\t");
                        if (stringArray.length != 4) continue;
                        t.put(Integer.parseInt(stringArray[0]), new l6.m(stringArray[1], Integer.parseInt(stringArray[2]), Integer.parseInt(stringArray[3])));
                    }
                }
            }
            catch (IOException | NumberFormatException exception) {
                BlacklistLog.warn((String)"FakeSpawner", (String)"Could not load auction stack exemptions", (Object[])new Object[]{exception});
            }
        }
        long l5 = System.currentTimeMillis();
        boolean bl3 = lu.e();
        if (bl3) {
            b = l5 + 10000L;
        } else if (minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler) {
            b = 0L;
        }
        HashMap<Integer, ItemStack> hashMap = new HashMap<Integer, ItemStack>();
        PlayerInventory playerInventory = minecraftClient.player.getInventory();
        for (n3 = 0; n3 < playerInventory.size(); ++n3) {
            la.A(hashMap, n3, playerInventory.getStack(n3));
        }
        la.A(hashMap, -1, minecraftClient.player.currentScreenHandler.getCursorStack());
        if (!bl3) {
            for (Slot object2 : minecraftClient.player.currentScreenHandler.slots) {
                if (object2.inventory == playerInventory) continue;
                la.A(hashMap, 1000 + object2.id, object2.getStack());
            }
        }
        x.values().removeIf(j2 -> j2.e() < l5);
        int n4 = n3 = !bl && y == minecraftClient.player.currentScreenHandler && r == bl3 && hashMap.size() == W.size() && hashMap.entrySet().stream().allMatch(entry -> ItemStack.areEqual((ItemStack)entry.getValue(), W.getOrDefault(entry.getKey(), ItemStack.EMPTY))) ? 1 : 0;
        if (n3 != 0) {
            return;
        }
        W = new HashMap<Integer, ItemStack>();
        hashMap.forEach((n2, itemStack) -> W.put((Integer)n2, itemStack.copy()));
        y = minecraftClient.player.currentScreenHandler;
        r = bl3;
        HashMap<Integer, l6.m> hashMap2 = new HashMap<Integer, l6.m>();
        hashMap.forEach((n2, itemStack) -> {
            int n32d;
            String string2d = RealItemProtection.signature((ItemStack)itemStack);
            l6.m m10 = t.get(n2);
            int n42d = n32d = RealItemProtection.isProtected((ItemStack)itemStack) ? itemStack.getCount() : 0;
            if (n32d > 0 && m10 != null && m10.Y().equals(string2d)) {
                n32d = Math.min(n32d, m10.q());
            }
            hashMap2.put((Integer)n2, new l6.m(string2d, itemStack.getCount(), n32d));
        });
        if (bl) {
            t.entrySet().removeIf(entry -> !hashMap2.containsKey(entry.getKey()) || !((l6.m)hashMap2.get(entry.getKey())).Y().equals(((l6.m)entry.getValue()).Y()) || ((l6.m)hashMap2.get(entry.getKey())).n() != ((l6.m)entry.getValue()).n());
        }
        Map<Integer, l6.m> map = l6.E(t, hashMap2, !bl && l5 < b);
        x.values().removeIf(j2 -> j2.e() < l5);
        for (Map.Entry<Integer, l6.m> bl5 : new TreeMap<Integer, l6.m>(map).entrySet()) {
            l6.m m10 = bl5.getValue();
            j j3 = x.get(m10.Y());
            if (j3 == null) continue;
            l6.m m11 = t.get(bl5.getKey());
            int n5 = m10.n() - (m11 != null && m11.Y().equals(m10.Y()) ? m11.n() : 0);
            int n6 = Math.min(Math.max(0, n5), Math.min(j3.N(), m10.n() - m10.q()));
            if (n6 <= 0) continue;
            map.put(bl5.getKey(), new l6.m(m10.Y(), m10.n(), m10.q() + n6));
            if (n6 == j3.N()) {
                x.remove(m10.Y());
                continue;
            }
            x.put(m10.Y(), new j(j3.N() - n6, j3.e()));
        }
        hashMap.forEach((n2, itemStack) -> RealItemProtection.mark((ItemStack)itemStack, (((l6.m)map.get(n2)).q() == itemStack.getCount() ? 1 : 0) != 0));
        boolean bl4 = !map.equals(t);
        t = map;
        boolean bl5 = la.V(minecraftClient);
        if (bl4 || bl5) {
            la.W();
        }
    }

    private static void W() {
        try {
            Files.createDirectories(a.getParent(), new FileAttribute[0]);
            List<String> list = t.entrySet().stream().filter(entry -> (Integer)entry.getKey() < 1000 && ((l6.m)entry.getValue()).q() > 0).map(entry -> String.valueOf(entry.getKey()) + "\t" + ((l6.m)entry.getValue()).Y() + "\t" + ((l6.m)entry.getValue()).n() + "\t" + ((l6.m)entry.getValue()).q()).sorted().toList();
            SpawnerFiles.write((Path)a, (String)String.join((CharSequence)"\n", list));
        }
        catch (IOException iOException) {
            BlacklistLog.warn((String)"FakeSpawner", (String)"Could not save auction stack exemptions", (Object[])new Object[]{iOException});
        }
    }

    private static boolean V(MinecraftClient minecraftClient) {
        if (minecraftClient.interactionManager == null || minecraftClient.player.currentScreenHandler != minecraftClient.player.playerScreenHandler || !minecraftClient.player.playerScreenHandler.getCursorStack().isEmpty()) {
            return false;
        }
        for (Map.Entry<Integer, l6.m> entry : new TreeMap<Integer, l6.m>(t).entrySet()) {
            int n2;
            int n3;
            int n4 = entry.getKey();
            l6.m m10 = entry.getValue();
            if (n4 < 0 || n4 >= 36 || m10.q() <= 0 || m10.q() >= m10.n()) continue;
            int n5 = -1;
            for (n3 = 0; n3 < 36; ++n3) {
                if (!minecraftClient.player.getInventory().getStack(n3).isEmpty()) continue;
                n5 = n3;
                break;
            }
            if (n5 < 0) {
                return false;
            }
            n3 = n4 < 9 ? n4 + 36 : n4;
            int n6 = n2 = n5 < 9 ? n5 + 36 : n5;
            if (ma.Q().J(n4)) continue;
            int n7 = n5;
            return m9.N("separate purchased backing", m9.p(n4, n7, m10.q(), m10.n()), () -> {
                RealItemProtection.mark((ItemStack)minecraftClient.player.getInventory().getStack(n7), (boolean)true);
                t.put(n4, new l6.m(m10.Y(), m10.n() - m10.q(), 0));
                t.put(n7, new l6.m(m10.Y(), m10.q(), m10.q()));
                W = Map.of();
                la.W();
            }, () -> {
                W = Map.of();
                b = 0L;
            });
        }
        return false;
    }

    private static void A(Map<Integer, ItemStack> map, int n2, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return;
        }
        String string = itemStack.getItem().getRegistryEntry().registryKey().getValue().toString();
        if (ma.Q().s(itemStack.getItem()) != null) {
            map.put(n2, itemStack);
        }
    }

    static {
        x = new HashMap<String, j>();
        W = Map.of();
    }

    private static final class j {
        private final int U;
        private final long T;

        private j(int n2, long l5) {
            this.U = n2;
            this.T = l5;
        }




        public int N() {
            return this.U;
        }

        public long e() {
            return this.T;
        }
    }
}

