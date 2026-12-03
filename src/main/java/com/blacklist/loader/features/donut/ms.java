/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.blacklist.render.BlacklistLog
 *  com.mojang.serialization.JsonOps
 */
package com.blacklist.loader.features.donut;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.loader.features.donut.c;
import com.blacklist.loader.features.donut.lw;
import com.blacklist.loader.features.donut.m3;
import com.blacklist.loader.features.donut.m7;
import com.blacklist.loader.features.donut.md;
import com.blacklist.loader.features.donut.mj;
import com.blacklist.loader.features.donut.mn;
import com.blacklist.loader.features.donut.mt;
import com.blacklist.loader.features.donut.s;
import com.blacklist.loader.features.donut.z;
import com.blacklist.render.BlacklistLog;
import com.mojang.serialization.JsonOps;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.util.Arrays;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.registry.RegistryOps;
import net.minecraft.registry.BuiltinRegistries;
import net.minecraft.registry.Registries;

public final class ms {
    public static final int e = 5;
    public static final int T = 3;
    private static final String Z = "items.json";
    private static final Gson C = new GsonBuilder().setPrettyPrinting().create();

    private ms() {
    }

    private static int[] Q(int n2) {
        int[] nArray = new int[n2];
        Arrays.fill(nArray, -1);
        return nArray;
    }

    public static int[] Q() {
        return ms.Q(15);
    }

    public static int[] Q(int[] nArray) {
        if (nArray == null || nArray.length != 15) {
            return ms.Q();
        }
        int[] nArray2 = (int[])nArray.clone();
        for (int i2 = 0; i2 < nArray2.length; ++i2) {
            if (nArray2[i2] >= 1 && nArray2[i2] <= 9) continue;
            nArray2[i2] = -1;
        }
        return nArray2;
    }

    private static Path K() {
        return z.q(Z);
    }

    public static synchronized void x(m7 m72) {
        Path path = ms.K();
        if (!Files.exists(path, new LinkOption[0])) {
            return;
        }
        try {
            JsonElement jsonElement = JsonParser.parseString((String)Files.readString(path, StandardCharsets.UTF_8));
            if (jsonElement == null || !jsonElement.isJsonObject()) {
                throw new IOException("not a JSON object");
            }
            n n2 = (n)C.fromJson((JsonElement)((JsonObject)jsonElement), n.class);
            if (n2 == null) {
                throw new IOException("empty");
            }
            ms.x(m72, n2);
        }
        catch (Exception exception) {
            ms.k(path, exception);
        }
    }

    public static synchronized void I(m7 m72) {
        n n2 = new n();
        ms.v(m72, n2);
        Path path = ms.K();
        try {
            Files.createDirectories(path.getParent(), new FileAttribute[0]);
            Path path2 = path.resolveSibling(String.valueOf(path.getFileName()) + ".tmp");
            Files.writeString(path2, (CharSequence)C.toJson((Object)n2), StandardCharsets.UTF_8, new OpenOption[0]);
            try {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (IOException iOException) {
                Files.move(path2, path, StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException iOException) {
            BlacklistLog.warn((String)"Rig", (String)"Could not save casino game data: {}", (Object[])new Object[]{iOException.getMessage()});
        }
    }

    private static void k(Path path, Exception exception) {
        BlacklistLog.warn((String)"Rig", (String)"Casino game data was unreadable ({}); starting from defaults", (Object[])new Object[]{exception.getMessage()});
        try {
            Files.move(path, path.resolveSibling(String.valueOf(path.getFileName()) + ".bad"), StandardCopyOption.REPLACE_EXISTING);
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    public static void v(m7 m72, n n2) {
        s s10 = s.R();
        c c2 = c.q();
        lw lw2 = lw.n();
        n2.f = s10.T();
        n2.v = s10.a();
        n2.I = s10.k().name();
        n2.P = s10.d();
        n2.l = s10.v();
        n2.X = ms.j(s10.w);
        n2.K = ms.j(s10.b);
        n2.E = ms.N(s10, true);
        n2.Z = ms.N(s10, false);
        n2.g = ms.m(s10, true);
        n2.a = ms.m(s10, false);
        n2.p = ms.j(c2.B);
        n2.d = ms.j(c2.v);
        n2.n = ms.j(c2.J);
        n2.c = c2.Q.name();
        n2.m = c2.K();
        n2.k = ms.j(lw2.k);
        n2.w = ms.j(lw2.N);
        mt mt2 = mt.z();
        n2.M = new int[10];
        for (int i2 = 1; i2 <= 10; ++i2) {
            n2.M[i2 - 1] = ms.t(i2) ? mt2.w(i2) : -1;
        }
        n2.Q = mj.z().W();
        md md2 = md.XL();
        int[] nArray = md2.g();
        n2.B = new int[nArray.length];
        for (int i3 = 0; i3 < nArray.length; ++i3) {
            n2.B[i3] = md2.w(nArray[i3]);
        }
        n2.F = md2.W();
        n2.r = ms.w(mn.g());
        n2.R = ms.w(m3.c());
        n2.C = m72.T();
    }

    public static void x(m7 m72, n n2) {
        s s10 = s.R();
        c c2 = c.q();
        lw lw2 = lw.n();
        s10.a(n2.P);
        s10.l(n2.l);
        s10.setTarget(n2.I == null ? s.q.R.name().toLowerCase() : n2.I.toLowerCase());
        s10.r(n2.v);
        s10.w = ms.p(n2.X, s10.w);
        s10.b = ms.p(n2.K, s10.b);
        s10.setUniversalItems(n2.f);
        ms.Z(s10, n2.E, true);
        ms.t(s10, n2.g, true);
        if (!n2.f) {
            ms.Z(s10, n2.Z, false);
            ms.t(s10, n2.a, false);
        }
        c2.B = ms.p(n2.p, c2.B);
        c2.v = ms.p(n2.d, c2.v);
        c2.J = ms.p(n2.n, c2.J);
        c2.Q = ms.m(n2.c, c2.Q);
        c2.Y(n2.m);
        lw2.k = ms.p(n2.k, lw2.k);
        lw2.N = ms.p(n2.w, lw2.N);
        mt mt2 = mt.z();
        for (int i2 = 1; i2 <= 10; ++i2) {
            int n3 = ms.t(i2) && n2.M != null && n2.M.length >= i2 ? n2.M[i2 - 1] : -1;
            mt2.X(i2, n3);
        }
        mj.z().k(n2.Q);
        md md2 = md.XL();
        int[] nArray = md2.g();
        for (int i3 = 0; i3 < nArray.length; ++i3) {
            md2.X(nArray[i3], n2.B != null && n2.B.length > i3 ? n2.B[i3] : -1);
        }
        md2.X(n2.F);
        ms.M(mn.g(), n2.r != null ? n2.r : n2.M);
        ms.M(m3.c(), n2.R != null ? n2.R : n2.r);
        m72.I(n2.C);
    }

    private static boolean t(int n2) {
        return n2 == 1 || n2 >= 3 && n2 <= 10;
    }

    private static int[] w(mt mt2) {
        int[] nArray = new int[9];
        for (int i2 = 1; i2 <= 9; ++i2) {
            nArray[i2 - 1] = mt2.w(i2);
        }
        return nArray;
    }

    private static void M(mt mt2, int[] nArray) {
        for (int i2 = 1; i2 <= 9; ++i2) {
            mt2.X(i2, nArray != null && nArray.length >= i2 ? nArray[i2 - 1] : -1);
        }
    }

    private static Item p(String string, Item item2) {
        if (string == null || string.isBlank()) {
            return item2;
        }
        try {
            return Registries.ITEM.get(Identifier.of(string));
        }
        catch (Exception exception) {
            return item2;
        }
    }

    private static String j(Item item2) {
        return Registries.ITEM.getId(item2).toString();
    }

    private static c.e m(String string, c.e e2) {
        if (string == null) {
            return e2;
        }
        try {
            return c.e.valueOf(string);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return e2;
        }
    }

    private static void Z(s s10, String[] stringArray, boolean bl) {
        if (stringArray == null || stringArray.length < 9) {
            return;
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            s10.q(bl, i2, ms.p(stringArray[i2], s10.V(bl, i2)));
        }
    }

    private static String[] N(s s10, boolean bl) {
        String[] stringArray = new String[9];
        for (int i2 = 0; i2 < 9; ++i2) {
            Item item2 = s10.V(bl, i2);
            stringArray[i2] = ms.j(item2 == null ? Items.PAPER : item2);
        }
        return stringArray;
    }

    private static void t(s s10, String[] stringArray, boolean bl) {
        if (stringArray == null || stringArray.length < 9) {
            return;
        }
        RegistryOps<com.google.gson.JsonElement> registryOps = BuiltinRegistries.createWrapperLookup().getOps(JsonOps.INSTANCE);
        for (int i2 = 0; i2 < 9; ++i2) {
            if (stringArray[i2] == null || stringArray[i2].isBlank()) continue;
            try {
                ItemStack itemStack = ItemStack.CODEC.parse(registryOps, JsonParser.parseString(stringArray[i2])).result().orElse(ItemStack.EMPTY);
                if (itemStack.isEmpty()) continue;
                s10.u(bl, i2, itemStack);
                continue;
            }
            catch (Exception exception) {
                BlacklistLog.warn((String)"Rig", (String)"Could not restore Paper item metadata for slot {}", (Object[])new Object[]{i2 + 1});
            }
        }
    }

    private static String[] m(s s10, boolean bl) {
        RegistryOps<com.google.gson.JsonElement> registryOps = BuiltinRegistries.createWrapperLookup().getOps(JsonOps.INSTANCE);
        String[] stringArray = new String[9];
        for (int i2 = 0; i2 < 9; ++i2) {
            ItemStack itemStack = s10.a(bl, i2);
            stringArray[i2] = itemStack == null || itemStack.isEmpty() ? "" : ItemStack.CODEC.encodeStart(registryOps, itemStack).result().map(arg_0 -> ((Gson)C).toJson(arg_0)).orElse("");
        }
        return stringArray;
    }

    public static final class n {
        public boolean f = true;
        public boolean v = false;
        public String I = s.q.R.name();
        public String P = "Host";
        public String l = "Viewer";
        public String X = "minecraft:apple";
        public String K = "minecraft:diamond";
        public String[] E;
        public String[] Z;
        public String[] g;
        public String[] a;
        public String p = "minecraft:stone";
        public String d = "minecraft:cobblestone";
        public String n = "minecraft:diamond";
        public String c = com.blacklist.loader.features.donut.c.e.q.name();
        public int[] m;
        public String k = "minecraft:tnt";
        public String w = "minecraft:paper";
        public int[] M = ms.Q(10);
        public int[] Q = ms.Q(11);
        public int[] B = ms.Q(8);
        public int F = 0;
        public int[] r = ms.Q(9);
        public int[] R = ms.Q(9);
        public int[] C = ms.Q();
    }
}

