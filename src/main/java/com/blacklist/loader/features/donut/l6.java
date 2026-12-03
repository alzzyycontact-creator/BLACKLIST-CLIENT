/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public final class l6 {
    public static Map<Integer, m> E(Map<Integer, m> map, Map<Integer, m> map2, boolean bl) {
        int n3;
        int n4;
        m m11;
        m m12;
        HashMap<String, Integer> hashMap = new HashMap<String, Integer>();
        HashMap<String, Integer> hashMap2 = new HashMap<>();
        HashMap<String, Integer> hashMap3 = new HashMap<String, Integer>();
        map.values().forEach(m10 -> {
            hashMap.merge(m10.O, m10.n, Integer::sum);
            hashMap2.merge(m10.O, m10.P, Integer::sum);
        });
        map2.values().forEach(m10 -> hashMap3.merge(m10.O, m10.P, Integer::sum));
        map2.values().forEach(m10 -> hashMap.merge(m10.O, m10.n, Math::max));
        if (bl) {
            hashMap3.forEach((string, n2) -> hashMap.merge((String)string, Math.max(0, n2 - hashMap2.getOrDefault(string, 0)), Integer::sum));
        }
        HashMap<Integer, m> hashMap4 = new HashMap<Integer, m>();
        for (Map.Entry<Integer, m> entry : new TreeMap<Integer, m>(map2).entrySet()) {
            m12 = entry.getValue();
            m11 = map.get(entry.getKey());
            n4 = Math.max(m12.n, m11 != null && m11.O.equals(m12.O) ? Math.min(m12.P, m11.n) : 0);
            n3 = Math.min(n4, hashMap.getOrDefault(m12.O, 0));
            hashMap4.put(entry.getKey(), new m(m12.O, m12.P, n3));
            hashMap.merge(m12.O, -n3, Integer::sum);
        }
        for (Map.Entry<Integer, m> entry : new TreeMap<Integer, m>(hashMap4).entrySet()) {
            m12 = entry.getValue();
            m11 = map.get(entry.getKey());
            n4 = m12.P - (m11 != null && m11.O.equals(m12.O) ? m11.P : 0);
            n3 = Math.min(Math.max(0, n4), Math.min(m12.P - m12.n, hashMap.getOrDefault(m12.O, 0)));
            hashMap4.put(entry.getKey(), new m(m12.O, m12.P, m12.n + n3));
            hashMap.merge(m12.O, -n3, Integer::sum);
        }
        return hashMap4;
    }

    public static final class m {
        private final String O;
        private final int P;
        private final int n;

        public m(String string, int n2, int n3) {
            if (n2 < 0 || n3 < 0 || n3 > n2) {
                throw new IllegalArgumentException("Invalid provenance quantity");
            }
            this.O = string;
            this.P = n2;
            this.n = n3;
        }




        public String Y() {
            return this.O;
        }

        public int n() {
            return this.P;
        }

        public int q() {
            return this.n;
        }
    }
}

