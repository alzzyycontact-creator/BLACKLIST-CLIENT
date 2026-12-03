/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.IntSupplier;

public final class ls {
    private final ArrayDeque<k> Q = new ArrayDeque();
    private final int[] s = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8};
    private final List<j> K = new ArrayList<j>();

    public List<k> G() {
        List<k> list = List.copyOf(this.Q);
        this.Q.clear();
        return list;
    }

    public int y(int n2) {
        return n2 >= 0 && n2 < 9 ? this.s[n2] : n2;
    }

    public int C(String string) {
        j j2 = this.V(string);
        return j2 == null ? -1 : j2.R;
    }

    public void w(String string, int n2) {
        int n3 = this.C(string);
        if (n3 >= 0 && n2 >= 0 && n2 < 9) {
            this.f(n3, this.s[n2]);
        }
    }

    public void u(int n2, int n3) {
        if (n3 < 0 || n3 >= 9) {
            return;
        }
        for (j j2 : this.K) {
            int n4;
            if (j2.D != n2) continue;
            int n5 = n4 = ls.b(j2.v) ? Integer.parseInt(j2.v.substring(6)) : j2.R;
            if (n4 >= 0) {
                this.f(this.s[n3], n4);
            }
            return;
        }
    }

    private void f(int n2, int n3) {
        if (n2 < 0 || n3 < 0) {
            return;
        }
        for (int i2 = 0; i2 < 9; ++i2) {
            if (this.s[i2] == n2) {
                this.s[i2] = n3;
                continue;
            }
            if (this.s[i2] != n3) continue;
            this.s[i2] = n2;
        }
    }

    public void f(int[] nArray) {
        int n2;
        this.K.clear();
        this.Q.clear();
        for (n2 = 0; n2 < 9; ++n2) {
            this.s[n2] = n2;
        }
        for (n2 = 0; n2 < nArray.length; ++n2) {
            if (nArray[n2] <= 0) continue;
            this.K.add(new j(nArray[n2], "stock:" + n2));
        }
    }

    private j V(String string) {
        for (j j2 : this.K) {
            if (!string.equals(j2.v)) continue;
            return j2;
        }
        return null;
    }

    private static boolean b(String string) {
        return string != null && string.startsWith("stock:");
    }

    public int Z(String string, int n2) {
        j j2 = this.V(string);
        return j2 == null ? n2 : j2.D;
    }

    public boolean L() {
        for (j j2 : this.K) {
            if (j2.r == j2.D || ls.b(j2.v)) continue;
            return true;
        }
        return false;
    }

    public boolean s() {
        for (int i2 = 0; i2 < this.s.length; ++i2) {
            if (this.s[i2] == i2) continue;
            return true;
        }
        return this.K.stream().anyMatch(j2 -> j2.r != j2.D);
    }

    public int H() {
        int n2 = 0;
        for (j j2 : this.K) {
            if (j2.D != 2) continue;
            ++n2;
        }
        return n2;
    }

    public int S() {
        int n2 = 0;
        for (j j2 : this.K) {
            if (j2.D != 2 || j2.v == null || ls.b(j2.v)) continue;
            ++n2;
        }
        return n2;
    }

    public void q(Map<String, Integer> map, Set<String> set, int n2, int n3, boolean bl) {
        this.C(map, set, () -> n2, n3, bl);
    }

    public boolean t() {
        return !this.K.isEmpty() && this.K.stream().allMatch(j2 -> ls.b(j2.v));
    }

    public void A(Map<String, Integer> map) {
        int n3;
        List<j> list = this.K.stream().filter(j2 -> j2.r == 1 && j2.x && j2.v != null && !ls.b(j2.v)).sorted(Comparator.comparingInt(j2 -> j2.D == 1 ? 0 : 1)).toList();
        if (list.isEmpty()) {
            return;
        }
        List<j> list2 = this.K.stream().filter(j2 -> j2.r == 1 && ls.b(j2.v)).toList();
        TreeSet<Integer> treeSet = new TreeSet<Integer>();
        for (j object2 : list) {
            treeSet.add(object2.R);
        }
        for (j j3 : list2) {
            treeSet.add(Integer.parseInt(j3.v.substring(6)));
        }
        List<Integer> list3 = treeSet.stream().filter(n2 -> map.getOrDefault("stock:" + n2, -1) < 1).toList();
        List<Integer> list4 = treeSet.stream().filter(n2 -> map.getOrDefault("stock:" + n2, -1) == 1).toList();
        if (list3.size() != list.size() || list4.size() != list2.size()) {
            return;
        }
        j j4 = this.K.stream().filter(j2 -> j2.r == 2 && j2.D == 1 && ls.b(j2.v)).findFirst().orElse(null);
        int n4 = j4 == null ? -1 : Integer.parseInt(j4.v.substring(6));
        for (j j5 : list) {
            if (j5.D != 2 || n4 < 0) continue;
            this.f(j5.R, n4);
        }
        for (n3 = 0; n3 < list2.size(); ++n3) {
            list2.get((int)n3).v = "stock:" + String.valueOf(list4.get(n3));
        }
        for (n3 = 0; n3 < list.size(); ++n3) {
            j j5;
            j5 = list.get(n3);
            j5.R = (Integer)list3.get(n3);
            j5.x = false;
            if (j5.D != 2 || n4 < 0) continue;
            this.f(j5.R, n4);
        }
    }

    /*
     * Could not resolve type clashes
     */
    public void C(Map<String, Integer> map, Set<String> set, IntSupplier intSupplier, int n2, boolean bl) {
        Object object;
        Object object22;
        if (bl) {
            block0: for (Object object222d : this.K) {
                if (((j)object222d).v == null || ls.b(((j)object222d).v) || ((j)object222d).R < 0 || !((j)object222d).x) continue;
                ((j)object222d).x = false;
                object = "stock:" + ((j)object222d).R;
                if (this.V((String)object) != null || map.getOrDefault(object, -1) != ((j)object222d).r) continue;
                for (Object object3 : this.K) {
                    if (!ls.b(((j)object3).v) || ((j)object3).r != ((j)object222d).r || map.getOrDefault(((j)object3).v, -1) >= 1) continue;
                    int n3 = Integer.parseInt(((j)object3).v.substring(6));
                    this.f(((j)object222d).R, n3);
                    ((j)object3).v = (String)object;
                    ((j)object222d).R = n3;
                    continue block0;
                }
            }
        }
        for (Object object222d : this.K) {
            if (((j)object222d).v == null || ls.b(((j)object222d).v) && !bl || map.getOrDefault(((j)object222d).v, -1) == ((j)object222d).r) continue;
            ((j)object222d).z = ls.b(((j)object222d).v);
            if (((j)object222d).z) {
                ((j)object222d).R = Integer.parseInt(((j)object222d).v.substring(6));
                ((j)object222d).x = false;
            }
            ((j)object222d).v = null;
        }
        ArrayList<String> arrayList = new ArrayList<String>(map.keySet());
        arrayList.sort(Comparator.comparing((String string) -> ls.b(string) ? 1 : 0).thenComparing(string -> string));
        java.util.Iterator<String> keyIt = arrayList.iterator();
        while (keyIt.hasNext()) {
            int n4;
            Object object4;
            Object object3;
            object = keyIt.next();
            int n5 = map.get(object);
            if (n5 < 1 || this.V((String)object) != null) continue;
            object3 = null;
            for (Object object5 : this.K) {
                if (((j)object5).v != null || ((j)object5).r != n5) continue;
                if (ls.b((String)object) && ((String)object).equals("stock:" + ((j)object5).R)) {
                    object3 = object5;
                    break;
                }
                if (object3 != null && (!((j)object3).z || ((j)object5).z)) continue;
                object3 = object5;
            }
            if (object3 == null && !bl && !ls.b((String)object)) {
                java.util.Iterator<j> object5;
                ArrayList arrayList2 = new ArrayList();
                object5 = this.K.iterator();
                while (object5.hasNext()) {
                    object4 = object5.next();
                    if (!ls.b(((j)object4).v) || ((j)object4).r != n5) continue;
                    arrayList2.add(object4);
                }
                if (!arrayList2.isEmpty()) {
                    object3 = (j)arrayList2.get(Math.floorMod(n2, arrayList2.size()));
                    ((j)object3).z = true;
                    ((j)object3).x = true;
                    ((j)object3).R = Integer.parseInt(((j)object3).v.substring(6));
                }
            }
            if (object3 == null) continue;
            boolean bl2 = ((j)object3).z && set.contains(object);
            ((j)object3).v = (String)object;
            ((j)object3).z = false;
            int n6 = n4 = bl2 ? intSupplier.getAsInt() : ((j)object3).D;
            if (bl2 && ((j)object3).D != n4) {
                ArrayList<j> matching = new ArrayList<>();
                for (j j2 : this.K) {
                    if (!ls.b(j2.v) || j2.D != n4) continue;
                    matching.add(j2);
                }
                if (!matching.isEmpty()) {
                    j j3 = matching.get(Math.floorMod(n2, matching.size()));
                    this.f(((j)object3).R, Integer.parseInt(j3.v.substring(6)));
                    int n7 = ((j)object3).D;
                    ((j)object3).D = j3.D;
                    j3.D = n7;
                }
            }
            if (!bl2) continue;
            if (this.Q.size() >= 200) {
                this.Q.removeFirst();
            }
            this.Q.addLast(new k(((j)object3).r, ((j)object3).D));
        }
    }

    private static final class j {
        final int r;
        int D;
        String v;
        boolean z;
        int R = -1;
        boolean x;

        j(int n2, String string) {
            this.r = n2;
            this.D = n2;
            this.v = string;
        }
    }

    public static final class k {
        private final int T;
        private final int K;

        public k(int n2, int n3) {
            this.T = n2;
            this.K = n3;
        }




        public int K() {
            return this.T;
        }

        public int q() {
            return this.K;
        }
    }
}

