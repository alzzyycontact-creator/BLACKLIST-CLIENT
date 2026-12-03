/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

final class m1 {
    m1() {
    }

    static Map<Integer, w> U(int[] nArray, int[] nArray2, List<b> list) {
        return m1.t(nArray, nArray2, list, Map.of());
    }

    static Map<Integer, w> t(int[] nArray, int[] nArray2, List<b> list2, Map<Integer, w> map) {
        Object object;
        ArrayList<b> arrayList = new ArrayList<b>();
        int[] nArray3 = new int[nArray.length];
        for (b b3 : list2) {
            int n3;
            if (b3.I < 0 || b3.I >= nArray.length || nArray[b3.I] != b3.Z || b3.X <= 0 || (n3 = Math.min(b3.X, nArray2[b3.I] - nArray3[b3.I])) <= 0) continue;
            int n4 = b3.I;
            nArray3[n4] = nArray3[n4] + n3;
            arrayList.add(new b(b3.I, b3.Z, b3.B, n3));
        }
        ArrayList<b> arrayList2 = new ArrayList<>();
        for (int i2 = 0; i2 < nArray.length; ++i2) {
            if (nArray[i2] < 0 || nArray2[i2] <= nArray3[i2]) continue;
            arrayList2.add(new b(i2, nArray[i2], nArray[i2], nArray2[i2] - nArray3[i2]));
        }
        arrayList2.addAll(arrayList);
        LinkedHashMap<Integer, List<b>> linkedHashMap = new LinkedHashMap<>();
        java.util.Iterator<b> object2 = arrayList2.iterator();
        while (object2.hasNext()) {
            object = object2.next();
            List<b> list3 = linkedHashMap.computeIfAbsent(((b)object).B, n2 -> new ArrayList<>());
            int n5 = -1;
            for (int i3 = 0; i3 < list3.size(); ++i3) {
                if (((b)list3.get((int)i3)).I != ((b)object).I || ((b)list3.get((int)i3)).Z != ((b)object).Z) continue;
                n5 = i3;
                break;
            }
            if (n5 < 0) {
                list3.add((b)object);
                continue;
            }
            b b4 = (b)list3.get(n5);
            list3.set(n5, new b(((b)object).I, ((b)object).Z, ((b)object).B, b4.X + ((b)object).X));
        }
        Map<Integer, w> result = new LinkedHashMap<>();
        object = new LinkedHashSet();
        for (int i4 = 0; i4 < nArray.length; ++i4) {
            if (nArray2[i4] != 0 && nArray[i4] < 0) continue;
            ((HashSet)object).add(i4);
        }
        LinkedHashMap<Integer, Integer> linkedHashMap2 = new LinkedHashMap<Integer, Integer>();
        HashMap<Integer, Integer> hashMap = new HashMap<Integer, Integer>();
        linkedHashMap.forEach((n2, list) -> hashMap.put((Integer)n2, (list.stream().mapToInt(b::R).sum() + 63) / 64));
        LinkedHashSet available = (LinkedHashSet)object;
        map.forEach((arg_0, arg_1) -> m1.o(available, hashMap, linkedHashMap2, arg_0, arg_1));
        for (Map.Entry<Integer, List<b>> entry : linkedHashMap.entrySet()) {
            for (b b5 : entry.getValue()) {
                if ((Integer)hashMap.get(entry.getKey()) <= 0) continue;
                int n6 = b5.I;
                if (!map.isEmpty()) {
                    Iterator iterator = ((HashSet)object).iterator();
                    while (iterator.hasNext()) {
                        w w10;
                        int n7 = (Integer)iterator.next();
                        if (n7 >= b5.I || n7 < 9 != b5.I < 9 || linkedHashMap2.containsKey(n7) || (w10 = map.get(n7)) != null && w10.r != 0) continue;
                        n6 = n7;
                        break;
                    }
                }
                if (!((HashSet)object).contains(n6) || linkedHashMap2.containsKey(n6)) continue;
                linkedHashMap2.put(n6, (Integer)entry.getKey());
                hashMap.merge((Integer)entry.getKey(), -1, Integer::sum);
            }
        }
        for (Map.Entry<Integer, List<b>> entry : linkedHashMap.entrySet()) {
            ArrayDeque arrayDeque = new ArrayDeque((Collection)entry.getValue());
            while (!arrayDeque.isEmpty()) {
                int n8;
                int n9;
                int n10 = -1;
                for (Map.Entry entry2 : linkedHashMap2.entrySet()) {
                    if (!((Integer)entry2.getValue()).equals(entry.getKey()) || !((HashSet)object).contains(entry2.getKey())) continue;
                    n10 = (Integer)entry2.getKey();
                    break;
                }
                if (n10 < 0) {
                    block11: for (int i5 = 0; i5 < 2 && n10 < 0; ++i5) {
                        Iterator iterator = ((HashSet)object).iterator();
                        while (iterator.hasNext()) {
                            int n11 = (Integer)iterator.next();
                            if (linkedHashMap2.containsKey(n11) || i5 == 0 && n11 < 9 != ((b)arrayDeque.getFirst()).I < 9 || i5 == 1 && n11 < 9) continue;
                            n10 = n11;
                            continue block11;
                        }
                    }
                }
                if (n10 < 0) {
                    return Map.of();
                }
                ((HashSet)object).remove(n10);
                ArrayList<b> arrayList3 = new ArrayList<b>();
                for (n8 = 0; !arrayDeque.isEmpty() && n8 < 64; n8 += n9) {
                    b b6 = (b)arrayDeque.removeFirst();
                    n9 = Math.min(64 - n8, b6.X);
                    arrayList3.add(new b(b6.I, b6.Z, b6.B, n9));
                    if (n9 >= b6.X) continue;
                    arrayDeque.addFirst(new b(b6.I, b6.Z, b6.B, b6.X - n9));
                }
                result.put(n10, new w((Integer)entry.getKey(), n8, List.copyOf(arrayList3)));
            }
        }
        for (int i6 = 0; i6 < nArray.length; ++i6) {
            if (nArray[i6] < 0 || nArray2[i6] <= 0) continue;
            result.putIfAbsent(i6, new w(-1, 0, List.of()));
        }
        return result;
    }

    private static /* synthetic */ void o(LinkedHashSet linkedHashSet, HashMap<Integer, Integer> hashMap, LinkedHashMap linkedHashMap, Integer n2, w w10) {
        if (w10.r > 0 && linkedHashSet.contains(n2) && hashMap.getOrDefault(w10.O, 0) > 0) {
            linkedHashMap.put(n2, w10.O);
            hashMap.merge(w10.O, -1, Integer::sum);
        }
    }

    static final class b {
        private final int I;
        private final int Z;
        private final int B;
        private final int X;

        b(int n2, int n3, int n4, int n5) {
            this.I = n2;
            this.Z = n3;
            this.B = n4;
            this.X = n5;
        }




        public int A() {
            return this.I;
        }

        public int w() {
            return this.Z;
        }

        public int v() {
            return this.B;
        }

        public int R() {
            return this.X;
        }
    }

    static final class w {
        private final int O;
        private final int r;
        private final List<b> C;

        w(int n2, int n3, List<b> list) {
            this.O = n2;
            this.r = n3;
            this.C = list;
        }




        public int P() {
            return this.O;
        }

        public int T() {
            return this.r;
        }

        public List<b> L() {
            return this.C;
        }
    }
}

