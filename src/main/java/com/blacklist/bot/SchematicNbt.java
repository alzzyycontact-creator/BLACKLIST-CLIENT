/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.bot;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.GZIPInputStream;

public final class SchematicNbt {
    static final int MAX_DEPTH = 256;
    static final int MAX_LENGTH = 0x4000000;

    private SchematicNbt() {
    }

    public static Root read(InputStream inputStream) throws IOException {
        BufferedInputStream bufferedInputStream = new BufferedInputStream(inputStream);
        bufferedInputStream.mark(2);
        int n = bufferedInputStream.read();
        int n2 = bufferedInputStream.read();
        bufferedInputStream.reset();
        BufferedInputStream bufferedInputStream2 = n == 31 && n2 == 139 ? new GZIPInputStream(bufferedInputStream) : bufferedInputStream;
        DataInputStream dataInputStream = new DataInputStream(bufferedInputStream2);
        int n3 = dataInputStream.readUnsignedByte();
        if (n3 != 10) {
            throw new IOException("not an NBT file (the first tag is type " + n3 + ", not a compound)");
        }
        String string = dataInputStream.readUTF();
        Map map = (Map)SchematicNbt.O(dataInputStream, 10, 0);
        return new Root(string, map);
    }

    private static Object O(DataInputStream dataInputStream, int n, int n2) throws IOException {
        if (n2 > 256) {
            throw new IOException("NBT nested too deeply");
        }
        return switch (n) {
            case 1 -> dataInputStream.readByte();
            case 2 -> dataInputStream.readShort();
            case 3 -> dataInputStream.readInt();
            case 4 -> dataInputStream.readLong();
            case 5 -> Float.valueOf(dataInputStream.readFloat());
            case 6 -> dataInputStream.readDouble();
            case 7 -> {
                byte[] var3_3 = new byte[SchematicNbt.e(dataInputStream)];
                dataInputStream.readFully(var3_3);
                yield (ArrayList<Object>)var3_3;
            }
            case 8 -> dataInputStream.readUTF();
            case 9 -> {
                int var3_4 = dataInputStream.readUnsignedByte();
                int var4_8 = SchematicNbt.e(dataInputStream);
                ArrayList<Object> var5_12 = new ArrayList<Object>(Math.min(var4_8, 4096));
                for (int var6_14 = 0; var6_14 < var4_8; ++var6_14) {
                    var5_12.add(SchematicNbt.O(dataInputStream, var3_4, n2 + 1));
                }
                yield var5_12;
            }
            case 10 -> {
                int var4_9;
                LinkedHashMap<String, Object> var3_5 = new LinkedHashMap<String, Object>();
                while ((var4_9 = dataInputStream.readUnsignedByte()) != 0) {
                    String var5_13 = dataInputStream.readUTF();
                    var3_5.put(var5_13, SchematicNbt.O(dataInputStream, var4_9, n2 + 1));
                }
                yield var3_5;
            }
            case 11 -> {
                int[] var3_6 = new int[SchematicNbt.e(dataInputStream)];
                for (int var4_10 = 0; var4_10 < var3_6.length; ++var4_10) {
                    var3_6[var4_10] = dataInputStream.readInt();
                }
                yield (ArrayList<Object>)var3_6;
            }
            case 12 -> {
                long[] var3_7 = new long[SchematicNbt.e(dataInputStream)];
                for (int var4_11 = 0; var4_11 < var3_7.length; ++var4_11) {
                    var3_7[var4_11] = dataInputStream.readLong();
                }
                yield (ArrayList<Object>)var3_7;
            }
            default -> throw new IOException("unknown NBT tag type " + n);
        };
    }

    private static int e(DataInputStream dataInputStream) throws IOException {
        int n = dataInputStream.readInt();
        if (n < 0 || n > 0x4000000) {
            throw new IOException("NBT array length " + n + " is out of range");
        }
        return n;
    }

    public static Map<String, Object> compound(Map<String, Object> map, String string) {
        Map map2;
        Object object = map == null ? null : map.get(string);
        return object instanceof Map ? (map2 = (Map)object) : Map.of();
    }

    public static boolean has(Map<String, Object> map, String string) {
        return map != null && map.containsKey(string);
    }

    public static int integer(Map<String, Object> map, String string, int n) {
        int n2;
        Object object;
        Object object2 = object = map == null ? null : map.get(string);
        if (object instanceof Number) {
            Number number = (Number)object;
            n2 = number.intValue();
        } else {
            n2 = n;
        }
        return n2;
    }

    public static String string(Map<String, Object> map, String string, String string2) {
        String string3;
        Object object = map == null ? null : map.get(string);
        return object instanceof String ? (string3 = (String)object) : string2;
    }

    public static List<Object> list(Map<String, Object> map, String string) {
        List list;
        Object object = map == null ? null : map.get(string);
        return object instanceof List ? (list = (List)object) : List.of();
    }

    public static long[] longs(Map<String, Object> map, String string) {
        long[] lArray;
        Object object;
        Object object2 = object = map == null ? null : map.get(string);
        if (object instanceof long[]) {
            long[] lArray2 = (long[])object;
            lArray = lArray2;
        } else {
            lArray = new long[]{};
        }
        return lArray;
    }

    public static byte[] bytes(Map<String, Object> map, String string) {
        byte[] byArray;
        Object object;
        Object object2 = object = map == null ? null : map.get(string);
        if (object instanceof byte[]) {
            byte[] byArray2 = (byte[])object;
            byArray = byArray2;
        } else {
            byArray = new byte[]{};
        }
        return byArray;
    }

    public static int[] ints(Map<String, Object> map, String string) {
        int[] nArray;
        Object object;
        Object object2 = object = map == null ? null : map.get(string);
        if (object instanceof int[]) {
            int[] nArray2 = (int[])object;
            nArray = nArray2;
        } else {
            nArray = new int[]{};
        }
        return nArray;
    }

    public record Root(String name, Map<String, Object> tag) {
    }
}

