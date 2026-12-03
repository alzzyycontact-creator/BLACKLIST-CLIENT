/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

final class q {
    final List<b> O = new ArrayList<b>();
    private Map<p, j> a = Map.of();
    private final Map<p, Integer> u = new LinkedHashMap<p, Integer>();
    private final Map<p, Integer> C = new HashMap<p, Integer>();
    private int J;
    private final Map<p, Integer> Y = new HashMap<p, Integer>();

    q() {
    }

    void Q(p p2, int n2) {
        this.Y.put(p2, n2);
    }

    void C(String string, int n2, int n3, p p2, Map<p, j> map) {
        this.Z(map);
        this.O.add(new b(string, n2, n3, p2));
        this.u.clear();
        this.C.clear();
    }

    void Z(Map<p, j> map) {
        Object object;
        if (this.a.equals(map)) {
            return;
        }
        ++this.J;
        this.u.keySet().removeIf(p2 -> this.J - this.C.getOrDefault(p2, 0) > 4 || !map.containsKey(p2) || ((j)map.get((Object)p2)).f == 0);
        LinkedHashSet<p> linkedHashSet = new LinkedHashSet<p>();
        for (Map.Entry<p, j> object2 : map.entrySet()) {
            object = this.a.get(object2.getKey());
            j j2 = object2.getValue();
            int n3 = j2.f - (object != null && ((j)object).P == j2.P ? ((j)object).f : 0);
            if (object != null && ((j)object).P != j2.P) {
                this.u.remove(object2.getKey());
            }
            if (n3 <= 0 || object == null && object2.getKey().m.equals("stock")) continue;
            linkedHashSet.add(object2.getKey());
            this.u.merge(object2.getKey(), n3, Integer::sum);
            this.C.put(object2.getKey(), this.J);
        }
        block1: for (Map.Entry<p, j> entry : this.a.entrySet()) {
            object = entry.getKey();
            j j3 = entry.getValue();
            j j4 = map.get(object);
            if (j4 == null && !((p)object).m.equals("inventory") && !((p)object).m.equals("cursor")) continue;
            int n4 = j3.f - (j4 != null && j3.P == j4.P ? j4.f : 0);
            if (n4 > 0) {
                this.u.computeIfPresent((p)object, (p2, n2) -> Math.min(n2, j4 != null && j3.P == j4.P ? j4.f : 0));
            }
            if (n4 <= 0) continue;
            Integer n5 = this.Y.remove(object);
            p source = (p)object;
            List<b> list = this.O.stream().filter(arg_0 -> q.D(source, j3, arg_0)).toList();
            if (n5 != null && n5 == j3.P) {
                n4 -= Math.min(n4, Math.max(0, j3.f - list.size()));
            }
            ArrayList<b> arrayList = new ArrayList<b>(list);
            if (n5 != null) {
                int remaining = n4;
                arrayList.sort(Comparator.comparingInt(b3 -> b3.o == remaining ? 0 : 1));
            }
            for (b b4 : arrayList) {
                if (n4 <= 0) continue block1;
                b4.j = null;
                --n4;
            }
        }
        linkedHashSet.addAll(this.u.keySet());
        block3: for (b b5 : this.O) {
            if (b5.j != null) continue;
            for (p p3 : linkedHashSet) {
                if (this.u.getOrDefault(p3, 0) <= 0 || map.get((Object)p3).P != b5.W) continue;
                b5.j = p3;
                this.u.merge(p3, -1, Integer::sum);
                continue block3;
            }
        }
        this.a = new LinkedHashMap<p, j>(map);
    }

    int l(String string, int n2) {
        int n3 = 0;
        for (b b3 : this.O) {
            if (!b3.l.equals(string) || b3.r()) continue;
            if (b3.W == n2) {
                ++n3;
            }
            if (b3.o != n2) continue;
            --n3;
        }
        return n3;
    }

    b r(p p2, int n2) {
        for (b b3 : this.O) {
            if (!p2.equals(b3.j) || b3.W != n2 || b3.r()) continue;
            return b3;
        }
        return null;
    }

    void Q() {
        this.O.removeIf(b::r);
    }

    void v(p p2) {
        this.O.removeIf(b3 -> b3.r() && p2.equals(b3.j));
    }

    void t() {
        this.O.clear();
        this.a = Map.of();
        this.u.clear();
        this.C.clear();
        this.J = 0;
        this.Y.clear();
    }

    private static /* synthetic */ boolean D(p p2, j j2, b b3) {
        return p2.equals(b3.j) && b3.W == j2.P;
    }

    static final class b {
        final String l;
        final int W;
        final int o;
        p j;

        b(String string, int n2, int n3, p p2) {
            this.l = string;
            this.W = n2;
            this.o = n3;
            this.j = p2;
        }

        boolean r() {
            return this.j != null && this.j.m.equals("stock") && this.j.A.equals(this.l);
        }
    }

    static final class p {
        private final String m;
        private final String A;
        private final int Z;

        p(String string, String string2, int n2) {
            this.m = string;
            this.A = string2;
            this.Z = n2;
        }




        public String M() {
            return this.m;
        }

        public String i() {
            return this.A;
        }

        public int w() {
            return this.Z;
        }
    }

    static final class j {
        private final int P;
        private final int f;

        j(int n2, int n3) {
            this.P = n2;
            this.f = n3;
        }




        public int s() {
            return this.P;
        }

        public int d() {
            return this.f;
        }
    }
}

