/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.bot;

import com.blacklist.bot.SchematicNbt;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

public final class Schematic {
    static final Set<String> EMPTY = Set.of("minecraft:air", "minecraft:cave_air", "minecraft:void_air", "minecraft:structure_void");
    public static final int MAX_CELLS = 4000000;
    private final String e;
    private final String M;
    private final List<String> v;
    private final int[] o;
    private final int[] J;
    private final int[] I;
    private final int[] P;
    private final List<Region> O;
    private final Map<Integer, Map<String, Object>> G;
    private final int l;
    private final int r;
    private final int L;
    private final int d;
    private final int F;
    private final int D;

    private Schematic(String string, String string2, List<String> list, int[] nArray, int[] nArray2, int[] nArray3, int[] nArray4, List<Region> list2, Map<Integer, Map<String, Object>> map) {
        this.e = string;
        this.M = string2;
        this.v = List.copyOf(list);
        this.o = nArray;
        this.J = nArray2;
        this.I = nArray3;
        this.P = nArray4;
        this.O = List.copyOf(list2);
        this.G = Map.copyOf(map);
        int n = Integer.MAX_VALUE;
        int n2 = Integer.MAX_VALUE;
        int n3 = Integer.MAX_VALUE;
        int n4 = Integer.MIN_VALUE;
        int n5 = Integer.MIN_VALUE;
        int n6 = Integer.MIN_VALUE;
        for (int i = 0; i < nArray.length; ++i) {
            n = Math.min(n, nArray[i]);
            n2 = Math.min(n2, nArray2[i]);
            n3 = Math.min(n3, nArray3[i]);
            n4 = Math.max(n4, nArray[i]);
            n5 = Math.max(n5, nArray2[i]);
            n6 = Math.max(n6, nArray3[i]);
        }
        if (nArray.length == 0) {
            n6 = 0;
            n5 = 0;
            n4 = 0;
            n3 = 0;
            n2 = 0;
            n = 0;
        }
        this.l = n;
        this.r = n2;
        this.L = n3;
        this.d = n4;
        this.F = n5;
        this.D = n6;
    }

    public String name() {
        return this.e;
    }

    public String format() {
        return this.M;
    }

    public List<String> palette() {
        return this.v;
    }

    public List<Region> regions() {
        return this.O;
    }

    public int size() {
        return this.o.length;
    }

    public int x(int n) {
        return this.o[n];
    }

    public int y(int n) {
        return this.J[n];
    }

    public int z(int n) {
        return this.I[n];
    }

    public int state(int n) {
        return this.P[n];
    }

    public String block(int n) {
        return this.v.get(this.P[n]);
    }

    public Map<String, Object> blockEntity(int n) {
        return this.G.get(n);
    }

    public int[] disabledSlots(int n2) {
        Map<String, Object> map = this.G.get(n2);
        if (map == null) {
            return new int[0];
        }
        return Arrays.stream(SchematicNbt.ints(map, "disabled_slots")).filter(n -> n >= 0 && n < 9).distinct().sorted().toArray();
    }

    public int minX() {
        return this.l;
    }

    public int minY() {
        return this.r;
    }

    public int minZ() {
        return this.L;
    }

    public int maxX() {
        return this.d;
    }

    public int maxY() {
        return this.F;
    }

    public int maxZ() {
        return this.D;
    }

    public int sizeX() {
        return this.o.length == 0 ? 0 : this.d - this.l + 1;
    }

    public int sizeY() {
        return this.o.length == 0 ? 0 : this.F - this.r + 1;
    }

    public int sizeZ() {
        return this.o.length == 0 ? 0 : this.D - this.L + 1;
    }

    public Map<String, Integer> materials() {
        HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
        for (int n : this.P) {
            hashMap.merge(Schematic.blockName(this.v.get(n)), 1, Integer::sum);
        }
        ArrayList<Map.Entry<String, Integer>> object = new ArrayList<Map.Entry<String, Integer>>(hashMap.entrySet());
        ((ArrayList)object).sort((entry, entry2) -> ((Integer)entry.getValue()).equals(entry2.getValue()) ? ((String)entry.getKey()).compareTo((String)entry2.getKey()) : (Integer)entry2.getValue() - (Integer)entry.getValue());
        LinkedHashMap<String, Integer> linkedHashMap = new LinkedHashMap<String, Integer>();
        Iterator iterator = ((ArrayList)object).iterator();
        while (iterator.hasNext()) {
            Map.Entry entry3 = (Map.Entry)iterator.next();
            linkedHashMap.put((String)entry3.getKey(), (Integer)entry3.getValue());
        }
        return linkedHashMap;
    }

    public String describe() {
        return String.format(Locale.ROOT, "%s, %d x %d x %d, %,d blocks", this.e, this.sizeX(), this.sizeY(), this.sizeZ(), this.size());
    }

    public static String blockName(String string) {
        int n = string.indexOf(91);
        return n < 0 ? string : string.substring(0, n);
    }

    public static Map<String, String> properties(String string) {
        TreeMap<String, String> treeMap = new TreeMap<String, String>();
        int n = string.indexOf(91);
        int n2 = string.lastIndexOf(93);
        if (n < 0 || n2 < n) {
            return treeMap;
        }
        for (String string2 : string.substring(n + 1, n2).split(",")) {
            int n3 = string2.indexOf(61);
            if (n3 <= 0) continue;
            treeMap.put(string2.substring(0, n3).trim(), string2.substring(n3 + 1).trim());
        }
        return treeMap;
    }

    public static String normalize(String string, Map<String, String> map) {
        Object object = string.trim().toLowerCase(Locale.ROOT);
        if (!((String)object).contains(":")) {
            object = "minecraft:" + (String)object;
        }
        if (map == null || map.isEmpty()) {
            return object;
        }
        TreeMap<String, String> treeMap = new TreeMap<String, String>(map);
        StringBuilder stringBuilder = new StringBuilder((String)object).append('[');
        boolean bl = true;
        for (Map.Entry<String, String> entry : treeMap.entrySet()) {
            if (!bl) {
                stringBuilder.append(',');
            }
            bl = false;
            stringBuilder.append(entry.getKey().toLowerCase(Locale.ROOT)).append('=').append(entry.getValue().toLowerCase(Locale.ROOT));
        }
        return stringBuilder.append(']').toString();
    }

    public static String normalize(String string) {
        return Schematic.normalize(Schematic.blockName(string), Schematic.properties(string));
    }

    static boolean empty(String string) {
        return EMPTY.contains(Schematic.blockName(string));
    }

    public static Schematic read(Path path) throws IOException {
        String string = path.getFileName().toString();
        try (InputStream inputStream = Files.newInputStream(path, new OpenOption[0]);){
            Schematic schematic = Schematic.read(string, inputStream);
            return schematic;
        }
    }

    public static Schematic read(String string, InputStream inputStream) throws IOException {
        String string2 = string.toLowerCase(Locale.ROOT);
        String string3 = string.replaceFirst("(?i)\\.(litematic|schematic|schem|nbt)$", "");
        if (string2.endsWith(".schematic")) {
            throw new IOException("old .schematic files (MCEdit and WorldEdit before 1.13) are not supported; save it as .litematic or .schem");
        }
        SchematicNbt.Root root = SchematicNbt.read(inputStream);
        if (string2.endsWith(".litematic")) {
            return Schematic.litematic(root.tag(), string3);
        }
        if (string2.endsWith(".schem")) {
            return Schematic.sponge(root, string3);
        }
        throw new IOException("unknown schematic type; use a .litematic or .schem file");
    }

    public static Schematic litematic(Map<String, Object> map, String string) throws IOException {
        Map<String, Object> map2;
        Map<String, Object> map3 = SchematicNbt.compound(map, "Metadata");
        String string2 = SchematicNbt.string(map3, "Name", "");
        if (string2.isBlank()) {
            string2 = string;
        }
        if ((map2 = SchematicNbt.compound(map, "Regions")).isEmpty()) {
            throw new IOException("this .litematic file has no regions");
        }
        Builder builder = new Builder();
        ArrayList<Region> arrayList = new ArrayList<Region>();
        for (Map.Entry<String, Object> entry : map2.entrySet()) {
            int n;
            long l;
            if (!(entry.getValue() instanceof Map)) continue;
            Map map4 = (Map)entry.getValue();
            Map<String, Object> map5 = SchematicNbt.compound(map4, "Position");
            Map<String, Object> map6 = SchematicNbt.compound(map4, "Size");
            int n2 = SchematicNbt.integer(map5, "x", 0);
            int n3 = SchematicNbt.integer(map5, "y", 0);
            int n4 = SchematicNbt.integer(map5, "z", 0);
            int n5 = SchematicNbt.integer(map6, "x", 0);
            int n6 = SchematicNbt.integer(map6, "y", 0);
            int n7 = SchematicNbt.integer(map6, "z", 0);
            int n8 = Math.abs(n5);
            int n9 = Math.abs(n6);
            int n10 = Math.abs(n7);
            if (n8 == 0 || n9 == 0 || n10 == 0) continue;
            if ((long)n8 * (long)n9 * (long)n10 > 4000000L) {
                throw new IOException("region " + entry.getKey() + " is too big (" + n8 + " x " + n9 + " x " + n10 + ")");
            }
            int n11 = n5 < 0 ? n2 + n5 + 1 : n2;
            int n12 = n6 < 0 ? n3 + n6 + 1 : n3;
            int n13 = n7 < 0 ? n4 + n7 + 1 : n4;
            List<Object> list = SchematicNbt.list(map4, "BlockStatePalette");
            if (list.isEmpty()) {
                throw new IOException("region " + entry.getKey() + " has no block palette");
            }
            int[] nArray = new int[list.size()];
            for (int i = 0; i < list.size(); ++i) {
                TreeMap<String, Object> treeMap;
                Object object = list.get(i);
                TreeMap<String, Object> treeMap2 = object instanceof Map ? (treeMap = (TreeMap<String, Object>)object) : Map.of();
                treeMap = new TreeMap<String, Object>();
                for (Map.Entry<String, Object> entry2 : SchematicNbt.compound(treeMap2, "Properties").entrySet()) {
                    Object object2 = entry2.getValue();
                    if (!(object2 instanceof String)) continue;
                    String string3 = (String)object2;
                    treeMap.put(entry2.getKey(), string3);
                }
                object = Schematic.normalize(SchematicNbt.string(treeMap2, "Name", "minecraft:air"), treeMap);
                nArray[i] = Schematic.empty((String)object) ? -1 : builder.palette((String)object);
            }
            long[] lArray = SchematicNbt.longs(map4, "BlockStates");
            if ((long)lArray.length < ((l = (long)n8 * (long)n9 * (long)n10) * (long)(n = Math.max(2, 32 - Integer.numberOfLeadingZeros(Math.max(1, list.size() - 1)))) + 63L) / 64L) {
                throw new IOException("region " + entry.getKey() + " has too little block data");
            }
            int n14 = 0;
            for (int i = 0; i < n9; ++i) {
                for (int j = 0; j < n10; ++j) {
                    for (int k = 0; k < n8; ++k) {
                        int n15 = (i * n10 + j) * n8 + k;
                        int n16 = (int)Schematic.packed(lArray, n, n15);
                        if (n16 < 0 || n16 >= nArray.length) {
                            throw new IOException("region " + entry.getKey() + " points outside its palette");
                        }
                        if (nArray[n16] < 0) continue;
                        builder.put(n11 + k, n12 + i, n13 + j, nArray[n16]);
                        ++n14;
                    }
                }
            }
            for (Object e : SchematicNbt.list(map4, "TileEntities")) {
                Map map7;
                if (!(e instanceof Map)) continue;
                Map map8 = map7 = (Map)e;
                builder.blockEntity(n11 + SchematicNbt.integer(map8, "x", 0), n12 + SchematicNbt.integer(map8, "y", 0), n13 + SchematicNbt.integer(map8, "z", 0), map8);
            }
            arrayList.add(new Region(entry.getKey(), n11, n12, n13, n8, n9, n10, n14));
        }
        return builder.build(string2, "Litematica", arrayList);
    }

    static long packed(long[] lArray, int n, int n2) {
        long l = (long)n2 * (long)n;
        int n3 = (int)(l >> 6);
        int n4 = (int)((long)(n2 + 1) * (long)n - 1L >> 6);
        int n5 = (int)(l & 0x3FL);
        long l2 = (1L << n) - 1L;
        if (n3 == n4) {
            return lArray[n3] >>> n5 & l2;
        }
        return (lArray[n3] >>> n5 | lArray[n4] << 64 - n5) & l2;
    }

    public static Schematic sponge(SchematicNbt.Root root, String string) throws IOException {
        byte[] byArray;
        Map<String, Object> map;
        Object object;
        Map<String, Object> map2 = root.tag();
        if (SchematicNbt.has(map2, "Schematic")) {
            map2 = SchematicNbt.compound(map2, "Schematic");
        }
        int n = SchematicNbt.integer(map2, "Version", 2);
        int n2 = SchematicNbt.integer(map2, "Width", 0) & 0xFFFF;
        int n3 = SchematicNbt.integer(map2, "Height", 0) & 0xFFFF;
        int n4 = SchematicNbt.integer(map2, "Length", 0) & 0xFFFF;
        if (n2 == 0 || n3 == 0 || n4 == 0) {
            throw new IOException("this .schem file has no size");
        }
        if ((long)n2 * (long)n3 * (long)n4 > 4000000L) {
            throw new IOException("this .schem file is too big (" + n2 + " x " + n3 + " x " + n4 + ")");
        }
        if (n >= 3) {
            object = SchematicNbt.compound(map2, "Blocks");
            map = SchematicNbt.compound(object, "Palette");
            byArray = SchematicNbt.bytes(object, "Data");
        } else {
            map = SchematicNbt.compound(map2, "Palette");
            byArray = SchematicNbt.bytes(map2, "BlockData");
        }
        if (map.isEmpty()) {
            throw new IOException("this .schem file has no block palette");
        }
        object = new Builder();
        HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Object object2 = entry.getValue();
            if (!(object2 instanceof Number)) continue;
            Number number = (Number)object2;
            object2 = Schematic.normalize(entry.getKey());
            hashMap.put(number.intValue(), Schematic.empty((String)object2) ? -1 : ((Builder)object).palette((String)object2));
        }
        Object object3 = SchematicNbt.string(SchematicNbt.compound(map2, "Metadata"), "Name", "");
        if (((String)object3).isBlank()) {
            object3 = string;
        }
        int n5 = 0;
        int n6 = 0;
        int n7 = n2 * n3 * n4;
        for (int i = 0; i < n7; ++i) {
            int n8;
            block14: {
                if (n5 >= byArray.length) {
                    throw new IOException("this .schem file has too little block data");
                }
                n8 = 0;
                int n9 = 0;
                do {
                    if (n5 >= byArray.length) {
                        throw new IOException("this .schem file ends inside a block id");
                    }
                    byte by = byArray[n5++];
                    n8 |= (by & 0x7F) << n9;
                    if ((by & 0x80) == 0) break block14;
                } while ((n9 += 7) <= 28);
                throw new IOException("this .schem file has a broken block id");
            }
            Object object4 = (Integer)hashMap.get(n8);
            if (object4 == null) {
                throw new IOException("this .schem file uses a block id missing from its palette");
            }
            if ((Integer)object4 < 0) continue;
            int n10 = i / (n2 * n4);
            int n11 = i % (n2 * n4);
            int n12 = n11 / n2;
            int n13 = n11 % n2;
            ((Builder)object).put(n13, n10, n12, (Integer)object4);
            ++n6;
        }
        List<Object> list = n >= 3 ? SchematicNbt.list(SchematicNbt.compound(map2, "Blocks"), "BlockEntities") : SchematicNbt.list(map2, "BlockEntities");
        for (Object object4 : list) {
            Map<String, Object> map3;
            Map<String, Object> map4;
            int[] nArray;
            if (!(object4 instanceof Map) || (nArray = SchematicNbt.ints(map4 = (map3 = (Map<String, Object>)object4), "Pos")).length != 3) continue;
            ((Builder)object).blockEntity(nArray[0], nArray[1], nArray[2], n >= 3 && SchematicNbt.has(map4, "Data") ? SchematicNbt.compound(map4, "Data") : map4);
        }
        Region region = new Region("Main", 0, 0, 0, n2, n3, n4, n6);
        return ((Builder)object).build((String)object3, "Sponge v" + n, List.of(region));
    }

    public static List<String> files(Path path2) {
        if (!Files.isDirectory(path2, new LinkOption[0])) {
            return List.of();
        }
        ArrayList<String> arrayList = new ArrayList<String>();
        try (Stream<Path> stream = Files.list(path2);){
            stream.filter(path -> Files.isRegularFile(path, new LinkOption[0])).map(path -> path.getFileName().toString()).filter(string -> {
                String string2 = string.toLowerCase(Locale.ROOT);
                return string2.endsWith(".litematic") || string2.endsWith(".schem") || string2.endsWith(".schematic");
            }).forEach(arrayList::add);
        }
        catch (IOException iOException) {
            return List.of();
        }
        Collections.sort(arrayList, String.CASE_INSENSITIVE_ORDER);
        return arrayList;
    }

    private static final class Builder {
        final List<String> palette = new ArrayList<String>();
        final Map<String, Integer> paletteIndex = new HashMap<String, Integer>();
        final Map<Long, Integer> at = new HashMap<Long, Integer>();
        final Map<Long, Map<String, Object>> entities = new HashMap<Long, Map<String, Object>>();
        int[] xs = new int[1024];
        int[] ys = new int[1024];
        int[] zs = new int[1024];
        int[] states = new int[1024];
        int size;

        private Builder() {
        }

        int palette(String string2) {
            return this.paletteIndex.computeIfAbsent(string2, string -> {
                this.palette.add((String)string);
                return this.palette.size() - 1;
            });
        }

        void put(int n, int n2, int n3, int n4) throws IOException {
            long l = Builder.key(n, n2, n3);
            Integer n5 = this.at.get(l);
            if (n5 != null) {
                this.states[n5.intValue()] = n4;
                return;
            }
            if (this.size >= 4000000) {
                throw new IOException("this schematic has more than 4000000 blocks");
            }
            if (this.size == this.xs.length) {
                int n6 = this.xs.length * 2;
                this.xs = Arrays.copyOf(this.xs, n6);
                this.ys = Arrays.copyOf(this.ys, n6);
                this.zs = Arrays.copyOf(this.zs, n6);
                this.states = Arrays.copyOf(this.states, n6);
            }
            this.xs[this.size] = n;
            this.ys[this.size] = n2;
            this.zs[this.size] = n3;
            this.states[this.size] = n4;
            this.at.put(l, this.size++);
        }

        void blockEntity(int n, int n2, int n3, Map<String, Object> map) {
            this.entities.put(Builder.key(n, n2, n3), map);
        }

        static long key(int n, int n2, int n3) {
            return (long)(n & 0x3FFFFFF) << 38 | (long)(n3 & 0x3FFFFFF) << 12 | (long)(n2 & 0xFFF);
        }

        Schematic build(String string, String string2, List<Region> list) throws IOException {
            if (this.size == 0) {
                throw new IOException("this schematic has no blocks");
            }
            HashMap<Integer, Map<String, Object>> hashMap = new HashMap<Integer, Map<String, Object>>();
            for (Map.Entry<Long, Map<String, Object>> entry : this.entities.entrySet()) {
                Integer n = this.at.get(entry.getKey());
                if (n == null) continue;
                hashMap.put(n, entry.getValue());
            }
            return new Schematic(string, string2, this.palette, Arrays.copyOf(this.xs, this.size), Arrays.copyOf(this.ys, this.size), Arrays.copyOf(this.zs, this.size), Arrays.copyOf(this.states, this.size), list, hashMap);
        }
    }

    public record Region(String name, int x, int y, int z, int sizeX, int sizeY, int sizeZ, int cells) {
    }

    public record Placement(int originX, int originY, int originZ, int rotation, Mirror mirror) {
        public Placement {
            rotation = Math.floorMod(rotation, 360) / 90 * 90;
            if (mirror == null) {
                mirror = Mirror.NONE;
            }
        }

        public int[] world(int n, int n2, int n3) {
            int n4;
            if (this.mirror == Mirror.X) {
                n = -n;
            } else if (this.mirror == Mirror.Z) {
                n3 = -n3;
            }
            return new int[]{this.originX + n4, this.originY + n2, this.originZ + (switch (this.rotation) {
                case 90 -> {
                    n4 = -n3;
                    yield n;
                }
                case 180 -> {
                    n4 = -n;
                    yield -n3;
                }
                case 270 -> {
                    n4 = n3;
                    yield -n;
                }
                default -> {
                    n4 = n;
                    yield n3;
                }
            })};
        }

        public Placement moved(int n, int n2, int n3) {
            return new Placement(this.originX + n, this.originY + n2, this.originZ + n3, this.rotation, this.mirror);
        }

        public int[] bounds(Schematic schematic) {
            int[] nArray = this.world(schematic.minX(), schematic.minY(), schematic.minZ());
            int[] nArray2 = this.world(schematic.maxX(), schematic.maxY(), schematic.maxZ());
            return new int[]{Math.min(nArray[0], nArray2[0]), Math.min(nArray[1], nArray2[1]), Math.min(nArray[2], nArray2[2]), Math.max(nArray[0], nArray2[0]), Math.max(nArray[1], nArray2[1]), Math.max(nArray[2], nArray2[2])};
        }

        public String origin() {
            return this.originX + " " + this.originY + " " + this.originZ;
        }
    }

    public static enum Mirror {

        NONE,
        X,
        Z;

    }
}

