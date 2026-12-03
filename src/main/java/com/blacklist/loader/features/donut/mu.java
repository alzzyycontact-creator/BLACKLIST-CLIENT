/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.util.LinkedHashMap;
import java.util.Map;

public final class mu {
    private mu() {
    }

    public static int x(int[] nArray, int n2, int n3) {
        int n4 = 0;
        int[] nArray2 = nArray;
        int n5 = nArray2.length;
        for (int i2 = 0; i2 < n5; ++i2) {
            int n6 = nArray2[i2];
            if (n6 != n2) continue;
            ++n4;
        }
        if (n4 == 0) {
            return -1;
        }
        int n7 = Math.floorMod(n3, n4);
        for (n5 = 0; n5 < nArray.length; ++n5) {
            if (nArray[n5] != n2 || n7-- != 0) continue;
            return n5;
        }
        return -1;
    }

    public static int Z(int n2, int n3, int n4) {
        return n2 == 0 || n2 == n3 && n4 != n3 ? n4 : n2;
    }

    public static int[] Q(int[] nArray) {
        if (nArray.length != 9) {
            throw new IllegalArgumentException("Russian Roulette requires nine occupied slots.");
        }
        LinkedHashMap<Integer, Integer> linkedHashMap = new LinkedHashMap<Integer, Integer>();
        for (int n2 : nArray) {
            linkedHashMap.merge(n2, 1, Integer::sum);
        }
        if (linkedHashMap.size() != 2 || !linkedHashMap.containsValue(8) || !linkedHashMap.containsValue(1)) {
            throw new IllegalArgumentException("Russian Roulette needs eight matching safe items and one different lose item.");
        }
        int[] nArray2 = new int[9];
        for (int i2 = 0; i2 < 9; ++i2) {
            nArray2[i2] = (Integer)linkedHashMap.get(nArray[i2]) == 8 ? 1 : 2;
        }
        return nArray2;
    }

    public static int[] E(int[] nArray) {
        if (nArray.length != 9) {
            throw new IllegalArgumentException("45/45/10 requires nine slots.");
        }
        LinkedHashMap<Integer, Integer> linkedHashMap = new LinkedHashMap<Integer, Integer>();
        for (int n3 : nArray) {
            linkedHashMap.merge(n3, 1, Integer::sum);
        }
        if (linkedHashMap.size() != 3 || linkedHashMap.values().stream().filter(n2 -> n2 == 4).count() != 2L || !linkedHashMap.containsValue(1)) {
            throw new IllegalArgumentException("45/45/10 needs four slots of each main item and one slot of the third item.");
        }
        Map<Integer, Integer> object = new LinkedHashMap<>();
        int n4 = 1;
        for (Map.Entry entry : linkedHashMap.entrySet()) {
            object.put((Integer)entry.getKey(), (Integer)entry.getValue() == 1 ? 3 : n4++);
        }
        int[] object2 = new int[9];
        for (int i2 = 0; i2 < 9; ++i2) {
            object2[i2] = (Integer)object.get(nArray[i2]);
        }
        return object2;
    }
}

