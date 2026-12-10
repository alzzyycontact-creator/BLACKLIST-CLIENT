/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.MapartFaces
 *  com.blacklist.loader.MapartFaces$Host
 *  com.blacklist.mapart.Mapart
 *  com.blacklist.mapart.MapartImage$Fit
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.MapartFaces;
import com.blacklist.loader.features.render.m;
import com.blacklist.mapart.Mapart;
import com.blacklist.mapart.MapartImage;
import com.blacklist.render.BlacklistLog;
import java.io.InputStream;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.block.MapColor;

public final class rv
implements MapartFaces {
    private static final long E = 30000000000L;
    private final Map<Integer, n> U = new HashMap<Integer, n>();
    private final Map<Integer, String> k = new HashMap<Integer, String>();
    private final Map<Integer, String> W = new HashMap<Integer, String>();
    private final Map<Integer, Long> q = new HashMap<Integer, Long>();
    private long J;
    private String g;
    private int[] R;

    public Identifier texture(int n2) {
        if (this.U.isEmpty()) {
            return null;
        }
        n n3 = this.U.get(n2);
        return n3 == null ? null : n3.G();
    }

    public int shownCount() {
        return this.U.size();
    }

    public boolean shown(int n2) {
        return this.U.containsKey(n2);
    }

    public boolean loading(int n2) {
        return this.k.containsKey(n2);
    }

    public String problem(int n2) {
        return this.W.get(n2);
    }

    public void forget(int n2) {
        this.W.remove(n2);
        this.q.remove(n2);
    }

    public void remove(int n2) {
        this.i(n2);
        this.forget(n2);
    }

    public void sync(MapartFaces.Host host) {
        String string = host.world();
        if (!Objects.equals(string, this.g)) {
            this.releaseAll();
            this.g = string;
            if (string != null) {
                BlacklistLog.debug((String)"Maparts", (String)"Showing maparts for a new server or world", (Object[])new Object[0]);
            }
        }
        if (string == null || !host.runtimeActive()) {
            return;
        }
        List<Mapart> list = host.stored(string);
        HashMap<Integer, String> hashMap = new HashMap<Integer, String>();
        for (Mapart object : list) {
            if (!object.visible()) continue;
            hashMap.put(object.mapId(), rv.K(host, object));
        }
        for (Integer n3 : List.copyOf(this.U.keySet())) {
            n n4 = this.U.get(n3);
            if (n4.f().equals(hashMap.get(n3))) continue;
            this.i(n3);
        }
        this.k.keySet().removeIf(n2 -> !Objects.equals(this.k.get(n2), hashMap.get(n2)));
        long l5 = System.nanoTime();
        for (Map.Entry entry : hashMap.entrySet()) {
            Long l9;
            int n5 = (Integer)entry.getKey();
            if (this.U.containsKey(n5) || ((String)entry.getValue()).equals(this.k.get(n5)) || (l9 = this.q.get(n5)) != null && l5 < l9) continue;
            list.stream().filter(mapart -> mapart.mapId() == n5).findFirst().ifPresent(mapart -> this.H(host, (Mapart)mapart));
        }
    }

    private static String K(MapartFaces.Host host, Mapart mapart) {
        return mapart.image() + "\u001f" + mapart.fit() + "\u001f" + host.style() + "\u001f" + host.dither();
    }

    private void H(MapartFaces.Host host, Mapart mapart) {
        String string = rv.K(host, mapart);
        int n2 = mapart.mapId();
        long l5 = ++this.J;
        this.k.put(n2, string);
        this.W.remove(n2);
        boolean bl = host.style().equalsIgnoreCase("Map Colors");
        boolean bl2 = host.dither();
        int[] nArray = bl ? this.c() : null;
        MapartImage.Fit fit = MapartImage.Fit.of((String)mapart.fit());
        Path path = Path.of(mapart.image(), new String[0]);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        host.background(() -> {
            try {
                byte[] byArray;
                long l9 = System.nanoTime();
                try (InputStream object = Files.newInputStream(path, new OpenOption[0]);){
                    byArray = object.readNBytes(0x2000001);
                }
                Object object = m.K(m.g(byArray), fit);
                if (bl) {
                    object = m.L((int[])object, nArray, bl2);
                }
                Object result = object;
                long l10 = (System.nanoTime() - l9) / 1000000L;
                minecraftClient.execute(() -> this.k(host, n2, string, l5, (int[])result, l10));
            }
            catch (Exception | OutOfMemoryError throwable) {
                minecraftClient.execute(() -> {
                    if (!string.equals(this.k.get(n2))) {
                        return;
                    }
                    this.k.remove(n2);
                    String string2 = throwable instanceof NoSuchFileException ? "file missing" : throwable.getMessage();
                    this.W.put(n2, string2 == null || string2.isBlank() ? "could not load" : string2);
                    this.q.put(n2, System.nanoTime() + 30000000000L);
                    BlacklistLog.warn((String)"Maparts", (String)"Could not load the picture for map #{}; the server's map stays, retry in 30 s: {}", (Object[])new Object[]{n2, throwable.toString()});
                });
            }
        });
    }

    private void Y(MapartFaces.Host host, int n2, String string, long l5, int[] nArray, long l9) {
        if (!string.equals(this.k.get(n2))) {
            return;
        }
        this.k.remove(n2);
        if (!host.runtimeActive()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        NativeImage nativeImage = null;
        try {
            nativeImage = new NativeImage(128, 128, false);
            for (int i2 = 0; i2 < 128; ++i2) {
                for (int i3 = 0; i3 < 128; ++i3) {
                    nativeImage.setColorArgb(i3, i2, nArray[i2 * 128 + i3]);
                }
            }
            NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "Blacklist mapart " + n2, nativeImage);
            nativeImage = null;
            Identifier identifier = Identifier.of("blacklist-client", "mapart/" + n2 + "/" + l5);
            minecraftClient.getTextureManager().registerTexture(identifier, nativeImageBackedTexture);
            this.i(n2);
            this.U.put(n2, new n(identifier, string));
            this.q.remove(n2);
            BlacklistLog.info((String)"Maparts", (String)"Showing a {} picture on map #{}; prepared in {} ms", (Object[])new Object[]{host.style(), n2, l9});
        }
        catch (RuntimeException runtimeException) {
            if (nativeImage != null) {
                nativeImage.close();
            }
            this.W.put(n2, "could not upload");
            this.q.put(n2, System.nanoTime() + 30000000000L);
            BlacklistLog.error((String)"Maparts", (String)("Texture upload failed for map #" + n2 + "; the server's map stays"), (Throwable)runtimeException);
        }
    }

    private void i(int n2) {
        n n3 = this.U.remove(n2);
        if (n3 != null) {
            MinecraftClient.getInstance().getTextureManager().destroyTexture(n3.G());
        }
    }

    public void releaseAll() {
        for (Integer n2 : List.copyOf(this.U.keySet())) {
            this.i(n2);
        }
        this.k.clear();
        this.W.clear();
        this.q.clear();
    }

    public void reloadAll(MapartFaces.Host host, String string) {
        if (this.U.isEmpty() && this.k.isEmpty()) {
            return;
        }
        BlacklistLog.debug((String)"Maparts", (String)"Reloading maparts: {}", (Object[])new Object[]{string});
        this.releaseAll();
        if (host.runtimeActive()) {
            this.sync(host);
        }
    }

    private int[] c() {
        if (this.R != null) {
            return this.R;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i2 = 1; i2 < 64; ++i2) {
            MapColor mapColor;
            try {
                mapColor = MapColor.get(i2);
            }
            catch (RuntimeException runtimeException) {
                continue;
            }
            if (mapColor == null || mapColor == MapColor.CLEAR || mapColor.id != i2) continue;
            for (int i3 = 0; i3 < 3; ++i3) {
                arrayList.add(MapColor.getRenderColor(i2 * 4 + i3) | 0xFF000000);
            }
        }
        this.R = arrayList.stream().mapToInt(Integer::intValue).toArray();
        return this.R;
    }

    private /* synthetic */ void k(MapartFaces.Host host, int n2, String string, long l5, int[] nArray, long l9) {
        this.Y(host, n2, string, l5, nArray, l9);
    }

    private static final class n {
        private final Identifier M;
        private final String v;

        private n(Identifier identifier, String string) {
            this.M = identifier;
            this.v = string;
        }




        public Identifier G() {
            return this.M;
        }

        public String f() {
            return this.v;
        }
    }
}

