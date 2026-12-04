/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.automation;

import com.blacklist.loader.features.automation.m;
import com.blacklist.loader.features.automation.z;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class b {
    public static final String M = "no standing spot within reach";
    public static final String B = "keep walking";
    public static final double Z = 1.62;
    public static final int L = 6;
    public static final int d = 8;
    public static final int z = 3000;
    public static final int E = 3;
    public static final int v = 3;
    public static final int G = 600;
    public static final int o = 8;
    public static final double m = 1.2;
    private static final int MAX_SEARCH = 256;
    private static final double[] D = new double[]{-0.35, 0.0, 0.35};
    public static final int e = 24;
    public static final double T = 0.05;
    public static final int i = 3;

    private b() {
    }

    public static int K(j j2, j j3) {
        int n2;
        int n3;
        int n4 = Math.abs(j3.b() - j2.b());
        if (n4 + (n3 = Math.abs(j3.k() - j2.k())) + (n2 = Math.abs(j3.i() - j2.i())) == 1) {
            return 0;
        }
        int n5 = Math.max(n4, Math.max(n3, n2));
        return n5 <= 1 ? 1 : n5 + 1;
    }

    public static int e(List<j> list, Predicate<j> predicate) {
        int n2 = Integer.MAX_VALUE;
        for (j j2 : list) {
            if (j2.k() >= n2 || !predicate.test(j2)) continue;
            n2 = j2.k();
        }
        return n2;
    }

    public static boolean t(m.c c2, j j2) {
        return c2.B(j2.b(), j2.k() + 1, j2.i()) && !c2.p(j2.b(), j2.k() + 1, j2.i());
    }

    public static double F(int n2, int n3, int n4, j j2) {
        double d2 = j2.b() - n2;
        double d3 = (double)j2.k() + 0.5 - ((double)n3 + 1.62);
        double d4 = j2.i() - n4;
        return d2 * d2 + d3 * d3 + d4 * d4;
    }

    public static List<j> B(List<j> list, int n2, int n3, int n4, int n5, double d2) {
        ArrayList<j> arrayList = new ArrayList<j>();
        double d3 = d2 * d2;
        for (j j3 : list) {
            if (j3.k() != n2 || !(b.F(n3, n4, n5, j3) <= d3)) continue;
            arrayList.add(j3);
        }
        arrayList.sort(Comparator.comparingDouble((j j2) -> -b.F(n3, n4, n5, j2)).thenComparingInt(j::b).thenComparingInt(j::i));
        return arrayList;
    }

    public static boolean U(j j2, int n2, int n3, int n4) {
        return j2.b() == n2 && j2.i() == n4 && (j2.k() == n3 || j2.k() == n3 + 1);
    }

    public static f D(m.c c2, List<j> list, Set<Integer> set, int n2, int n3, int n4, double d2, z.l l5, Predicate<j> predicate, u u2, u u3, int n5) {
        return b.Z(c2, list, set, n2, n3, n4, d2, l5, predicate, u2, u3, n5, true, Set.of(), null);
    }

    public static f o(m.c c2, List<j> list, Set<Integer> set, int n2, int n3, int n4, double d2, z.l l5, Predicate<j> predicate, u u2, u u3, int n5, boolean bl, Set<Long> set2) {
        return b.Z(c2, list, set, n2, n3, n4, d2, l5, predicate, u2, u3, n5, bl, set2, null);
    }

    public static f Z(m.c c2, List<j> list, Set<Integer> set, int n2, int n3, int n4, double d2, z.l l5, Predicate<j> predicate, u u2, u u3, int n5, boolean bl, Set<Long> set2, j j2) {
        return b.g(c2, list, set, n2, n3, n4, d2, l5, predicate, u2, u3, n5, bl, set2, j2, true);
    }

    /*
     * WARNING - void declaration
     */
    public static f g(m.c c2, List<j> list, Set<Integer> set, int n2, int n3, int n4, double d2, z.l l5, Predicate<j> predicate, u u2, u u3, int n5, boolean bl, Set<Long> set2, j j4, boolean bl2) {
        int var30_47 = 6;
        int n7 = b.e(list, predicate);
        if (n7 == Integer.MAX_VALUE) {
            return com.blacklist.loader.features.automation.b.f.c(list.isEmpty() ? null : "nothing to place the blocks against", list);
        }
        ArrayList<j> arrayList = new ArrayList<j>();
        int n8 = 0;
        Object object3;
        Iterator<j> it3 = list.iterator();
        while (it3.hasNext()) {
            j j6 = it3.next();
            if (j6.k() != n7) continue;
            ++n8;
            if (!predicate.test(j6) || !b.t(c2, j6)) continue;
            arrayList.add(j6);
        }
        if (!arrayList.isEmpty() && arrayList.size() < n8 && (((f)(object3 = b.g(c2, arrayList, set, n2, n3, n4, d2, l5, predicate, u2, u3, n5, bl, set2, j4, bl2))).k() != null || bl2 && (((f)object3).s() || B.equals(((f)object3).t())))) {
            return (f)object3;
        }
        object3 = null;
        int n9 = 0;
        List<j> list2 = b.B(list, n7, n2, n3, n4, d2);
        Comparator<j> comparator = Comparator.comparing(j2 -> !b.t(c2, j2));
        if (j4 != null) {
            comparator = comparator.thenComparingInt(j3 -> b.K(j4, j3));
        }
        list2.sort(comparator);
        HashSet<Long> hashSet = new HashSet<Long>();
        for (j object22 : list) {
            hashSet.add(com.blacklist.loader.features.automation.m.L(object22.b(), object22.k(), object22.i()));
        }
        for (j j5 : list2) {
            j j6;
            if (b.U(j5, n2, n3, n4) || !predicate.test(j5) || set.contains(j5.e()) && l5.Y(n2, n4)) continue;
            if (n9++ >= n5) break;
            if (!u2.j(j5, n2, n3, n4)) continue;
            if (j5.k() >= n3 && j5.k() <= n3 + 2) {
                if (object3 == null) {
                    object3 = b.q(c2, n2, n3, n4, l5);
                }
                if (((Boolean)object3).booleanValue() && !b.q(b.O(c2, j5), n2, n3, n4, l5)) {
                    set.add(j5.e());
                    continue;
                }
            }
            if ((j6 = b.k(c2, list, j5, n2, n3, n4, predicate, u2, l5, (Boolean)object3)) != null) {
                return com.blacklist.loader.features.automation.b.f.c(j6);
            }
            if (bl2 && j4 != null && b.K(j4, j5) > 3) {
                ArrayList<j> arrayList2 = new ArrayList<j>();
                for (j j7 : list) {
                    if (j7.k() != n7 || b.K(j4, j7) > 3 || !predicate.test(j7)) continue;
                    arrayList2.add(j7);
                }
                if (!arrayList2.isEmpty()) {
                    if (!bl) {
                        return com.blacklist.loader.features.automation.b.f.c(B, List.of());
                    }
                    arrayList2.sort(Comparator.comparingInt((j j3) -> b.K(j4, j3)).thenComparingDouble(j2 -> b.F(n2, n3, n4, j2)));
                    List list3 = arrayList2.subList(0, Math.min(6, arrayList2.size()));
                    HashSet<Long> hashSet2 = new HashSet<Long>();
                    Iterator iterator = list3.iterator();
                    while (iterator.hasNext()) {
                        j j8 = (j)iterator.next();
                        hashSet2.addAll(b.L(c2, j8, d2, l5, set.contains(j8.e()), u3, hashSet));
                    }
                    hashSet2.remove(com.blacklist.loader.features.automation.m.L(n2, n3, n4));
                    hashSet2.removeAll(set2);
                    if (!hashSet2.isEmpty()) {
                        return com.blacklist.loader.features.automation.b.f.N(hashSet2, (j)list3.getFirst(), new ArrayList<j>(list3));
                    }
                }
            }
            return com.blacklist.loader.features.automation.b.f.c(j5);
        }
        if (!bl) {
            return com.blacklist.loader.features.automation.b.f.c(B, List.of());
        }
        ArrayList<j> arrayList3 = new ArrayList<>();
        for (j j9 : list) {
            if (j9.k() != n7 || !predicate.test(j9)) continue;
            arrayList3.add(j9);
        }
        Comparator<j> comparator2 = Comparator.comparing(j2 -> !b.t(c2, j2));
        if (j4 != null) {
            comparator2 = comparator2.thenComparingInt(j3 -> b.K(j4, j3));
        }
        arrayList3.sort(comparator2.thenComparingDouble(j2 -> b.F(n2, n3, n4, j2)));
        List<j> list4 = arrayList3.subList(0, Math.min(6, arrayList3.size()));
        HashSet<Long> hashSet3 = new HashSet<Long>();
        for (j j10 : list4) {
            hashSet3.addAll(b.L(c2, j10, d2, l5, set.contains(j10.e()), u3, hashSet));
        }
        hashSet3.remove(com.blacklist.loader.features.automation.m.L(n2, n3, n4));
        hashSet3.removeAll(set2);
        List<j> list5 = list4;
        int n6 = 6;
        while (hashSet3.isEmpty() && bl2 && var30_47 < Math.min(arrayList3.size(), 48)) {
            List<j> list6 = arrayList3.subList((int)var30_47, Math.min((int)(var30_47 + 6), arrayList3.size()));
            for (j j11 : list6) {
                hashSet3.addAll(b.L(c2, j11, d2, l5, set.contains(j11.e()), u3, hashSet));
            }
            hashSet3.remove(com.blacklist.loader.features.automation.m.L(n2, n3, n4));
            hashSet3.removeAll(set2);
            var30_47 += 6;
        }
        if (hashSet3.isEmpty()) {
            boolean bl3 = true;
            List<j> list7 = list5;
            boolean bl4 = true;
            Iterator iterator = list7.iterator();
            while (iterator.hasNext()) {
                j j11;
                j11 = (j)iterator.next();
                if (set.contains(j11.e())) continue;
                bl3 = false;
            }
            return com.blacklist.loader.features.automation.b.f.c(bl3 ? "it would wall you in, and no spot outside reaches it" : M, new ArrayList<j>(list7));
        }
        return com.blacklist.loader.features.automation.b.f.N(hashSet3, (j)list5.getFirst(), new ArrayList<j>((Collection<j>)list5));
    }

    public static j k(m.c c2, List<j> list, j j2, int n2, int n3, int n4, Predicate<j> predicate, u u2, z.l l5, Boolean bl) {
        int[][] nArrayArray;
        for (int[] nArray : nArrayArray = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            int n5 = j2.b() + nArray[0];
            int n6 = j2.i() + nArray[1];
            j j3 = null;
            for (j j4 : list) {
                if (j4.b() != n5 || j4.k() != j2.k() || j4.i() != n6) continue;
                j3 = j4;
                break;
            }
            if (j3 == null || b.U(j3, n2, n3, n4) || !predicate.test(j3)) continue;
            int n7 = 1;
            if (c2.B(n5, j2.k() + 1, n6) && !c2.p(n5, j2.k() + 1, n6)) {
                ++n7;
            }
            for (int[] nArray2 : nArrayArray) {
                int n8 = n5 + nArray2[0];
                int n9 = n6 + nArray2[1];
                if (n8 == j2.b() && n9 == j2.i() || !c2.B(n8, j2.k(), n9) || c2.p(n8, j2.k(), n9)) continue;
                ++n7;
            }
            if (n7 < 2 || !u2.j(j3, n2, n3, n4) || j3.k() >= n3 && j3.k() <= n3 + 2 && (bl == null ? b.q(c2, n2, n3, n4, l5) : bl != false) && !b.q(b.O(c2, j3), n2, n3, n4, l5)) continue;
            return j3;
        }
        return null;
    }

    public static Set<Long> L(m.c c2, j j2, double d2, z.l l5, boolean bl, u u2, Set<Long> set) {
        HashSet<Long> hashSet = new HashSet<Long>();
        int n2 = (int)Math.ceil(d2);
        double d3 = (d2 - 0.3) * (d2 - 0.3);
        for (int i2 = -n2 - 1; i2 <= 1; ++i2) {
            for (int i3 = -n2; i3 <= n2; ++i3) {
                for (int i4 = -n2; i4 <= n2; ++i4) {
                    int n3;
                    int n4;
                    int n5 = j2.b() + i3;
                    if (b.U(j2, n5, n4 = j2.k() + i2, n3 = j2.i() + i4) || b.F(n5, n4, n3, j2) > d3 || bl && l5.Y(n5, n3) || !c2.B(n5, n4, n3) || !c2.k(n5, n4 - 1, n3) || !c2.p(n5, n4, n3) || !c2.p(n5, n4 + 1, n3) || set.contains(com.blacklist.loader.features.automation.m.L(n5, n4, n3)) || set.contains(com.blacklist.loader.features.automation.m.L(n5, n4 + 1, n3)) || !u2.j(j2, n5, n4, n3)) continue;
                    hashSet.add(com.blacklist.loader.features.automation.m.L(n5, n4, n3));
                }
            }
        }
        return hashSet.isEmpty() && !set.isEmpty() && j2.k() < l5.Y() ? b.L(c2, j2, d2, l5, bl, u2, Set.of()) : hashSet;
    }

    public static l O(m.c c2, List<j> list, int n2, int n3, int n4, double d2, int n5, h h2, u u2, Set<Long> set, int n6) {
        return b.K(c2, list, list, n2, n3, n4, d2, n5, h2, u2, set, n6);
    }

    public static l K(m.c c2, List<j> list, List<j> list2, int n2, int n3, int n4, double d2, int n5, h h2, u u2, Set<Long> set, int n6) {
        l l5 = b.O(c2, list, list2, n2, n3, n4, d2, n5, h2, u2, set, n6, false, n3 + 1);
        return l5 != null ? l5 : b.O(c2, list, list2, n2, n3, n4, d2, n5, h2, u2, set, n6, true, n3 + 1);
    }

    private static l O(m.c c2, List<j> list, List<j> list2, int n2, int n3, int n4, double d2, int n5, h h2, u u2, Set<Long> set, int n6, boolean bl, int n7) {
        l l5 = null;
        double d3 = -1.0;
        int n8 = Integer.MAX_VALUE;
        int n9 = 0;
        HashSet<Long> hashSet = new HashSet<Long>();
        int n10 = (int)Math.floor(d2);
        for (j j2 : list) {
            for (int i2 = -n10; i2 <= n10; ++i2) {
                block2: for (int i3 = -n10; i3 <= n10; ++i3) {
                    int n11;
                    int n12 = j2.b() + i2;
                    int n13 = j2.i() + i3;
                    long l9 = com.blacklist.loader.features.automation.m.L(n12, 0, n13);
                    if ((double)(i2 * i2 + i3 * i3) > d2 * d2 || set.contains(l9) || !hashSet.add(l9)) continue;
                    int n14 = Integer.MIN_VALUE;
                    for (n11 = Math.min(j2.k(), n7); n11 >= j2.k() - n5 - 3; --n11) {
                        if (!c2.B(n12, n11, n13) || !c2.k(n12, n11 - 1, n13) || !c2.p(n12, n11, n13) || !c2.p(n12, n11 + 1, n13)) continue;
                        n14 = n11;
                        break;
                    }
                    if (n14 == Integer.MIN_VALUE || h2.U(n12, n14, n13) || h2.U(n12, n14 + 1, n13)) continue;
                    n11 = Math.max(1, j2.k() - n14 - 2);
                    int n15 = Math.min(n5, j2.k() - n14 + 1);
                    for (int i4 = n11; i4 <= n15 && b.j(c2, n12, n14, n13, i4, h2, bl ? j2.k() : Integer.MAX_VALUE); ++i4) {
                        boolean bl2;
                        if (n9++ >= n6) {
                            return l5;
                        }
                        if (!u2.j(j2, n12, n14 + i4, n13)) continue;
                        ArrayList<j> arrayList = new ArrayList<j>();
                        for (j j3 : list) {
                            if (j3 != j2 && !u2.j(j3, n12, n14 + i4, n13)) continue;
                            arrayList.add(j3);
                        }
                        n9 += list.size() - 1;
                        int n16 = 0;
                        double d4 = d2 * d2;
                        for (j j4 : list2) {
                            if (!(b.F(n12, n14 + i4, n13, j4) <= d4)) continue;
                            ++n16;
                        }
                        double d5 = (double)(arrayList.size() * 2 + n16) / (double)(i4 + 3);
                        int n17 = Math.abs(n12 - n2) + Math.abs(n13 - n4) + Math.abs(n14 - n3);
                        boolean bl3 = bl2 = Math.abs(d5 - d3) < 1.0E-9;
                        if (!(d5 > d3 && !bl2) && (!bl2 || i4 >= l5.s() && (i4 != l5.s() || n17 >= n8))) continue block2;
                        l5 = new l(n12, n14, n13, i4, arrayList);
                        d3 = d5;
                        n8 = n17;
                        continue block2;
                    }
                }
            }
        }
        return l5;
    }

    public static int q(m.c c2, List<j> list, l l5, int n2, int n3, h h2, u u2) {
        int n4 = Math.min(n2, l5.s() + Math.min(2, n3));
        for (int i2 = l5.s() + 1; i2 <= n4; ++i2) {
            for (int i3 = l5.d(); i3 <= l5.B() + i2 + 1; ++i3) {
                if (c2.B(l5.o(), i3, l5.J()) && c2.p(l5.o(), i3, l5.J()) && !h2.U(l5.o(), i3, l5.J())) continue;
                return 0;
            }
            for (j j2 : list) {
                if (!u2.j(j2, l5.o(), l5.B() + i2, l5.J())) continue;
                return i2;
            }
        }
        return 0;
    }

    public static int[] h(m.c c2, List<j> list, int n2, int n3, int n4, int n5, double d2, h h2, u u2) {
        return b.t(c2, list, n2, n3, n4, n5, d2, h2, u2, Set.of());
    }

    public static int[] t(m.c c2, List<j> list, int n2, int n3, int n4, int n5, double d2, h h2, u u2, Set<Long> set) {
        int[][] nArrayArray = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        HashSet<Long> hashSet = new HashSet<Long>(set);
        hashSet.add(com.blacklist.loader.features.automation.m.L(n2, 0, n4));
        ArrayList<int[]> arrayList = new ArrayList<int[]>();
        arrayList.add(new int[]{n2, n4, 0, 0});
        int n6 = 0;
        for (int i2 = 1; i2 <= n5; ++i2) {
            ArrayList<int[]> arrayList2 = new ArrayList<int[]>();
            for (int[] nArray : arrayList) {
                for (int[] nArray2 : nArrayArray) {
                    int n7 = nArray[0] + nArray2[0];
                    int n8 = nArray[1] + nArray2[1];
                    if (!hashSet.add(com.blacklist.loader.features.automation.m.L(n7, 0, n8)) || !b.Y(c2, n7, n3, n8, h2)) continue;
                    arrayList2.add(new int[]{n7, n8, (int)(i2 == 1 ? nArray2[0] : (Object)nArray[2]), (int)(i2 == 1 ? nArray2[1] : (Object)nArray[3])});
                }
            }
            for (int[] nArray : arrayList2) {
                Iterator<j> object = list.iterator();
                while (object.hasNext()) {
                    j j2 = (j)object.next();
                    if (b.F(nArray[0], n3, nArray[1], j2) > d2 * d2) continue;
                    if (n6++ >= 600) {
                        return null;
                    }
                    if (!u2.j(j2, nArray[0], n3, nArray[1])) continue;
                    return new int[]{nArray[2], nArray[3]};
                }
            }
            arrayList = arrayList2;
        }
        return null;
    }

    public static boolean Y(m.c c2, int n2, int n3, int n4, h h2) {
        for (int i2 = n3; i2 <= n3 + 1; ++i2) {
            if (c2.B(n2, i2, n4) && c2.p(n2, i2, n4) && !h2.U(n2, i2, n4)) continue;
            return false;
        }
        if (!c2.B(n2, n3 - 1, n4)) {
            return false;
        }
        return c2.k(n2, n3 - 1, n4) || c2.p(n2, n3 - 1, n4) && !h2.U(n2, n3 - 1, n4);
    }

    public static l c(m.c c2, Set<Long> set, List<j> list, int n2, h h2, Set<Long> set2) {
        int[][] nArrayArray = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        l l5 = null;
        int n3 = Integer.MAX_VALUE;
        for (long l9 : set) {
            int n4 = com.blacklist.loader.features.automation.m.b(l9);
            HashSet<Long> hashSet = new HashSet<Long>(Set.of(Long.valueOf(com.blacklist.loader.features.automation.m.L(com.blacklist.loader.features.automation.m.T(l9), 0, com.blacklist.loader.features.automation.m.d(l9)))));
            ArrayList<int[]> arrayList = new ArrayList<int[]>();
            arrayList.add(new int[]{com.blacklist.loader.features.automation.m.T(l9), com.blacklist.loader.features.automation.m.d(l9)});
            for (int i2 = 0; i2 <= 8 && !arrayList.isEmpty(); ++i2) {
                ArrayList<int[]> arrayList2 = new ArrayList<int[]>();
                for (int[] nArray : arrayList) {
                    for (int[] nArray2 : nArrayArray) {
                        int n5;
                        int n6;
                        int n7 = nArray[0] + nArray2[0];
                        int n8 = nArray[1] + nArray2[1];
                        if (!hashSet.add(com.blacklist.loader.features.automation.m.L(n7, 0, n8))) continue;
                        if (c2.B(n7, n4 - 1, n8) && c2.k(n7, n4 - 1, n8) && c2.B(n7, n4, n8) && c2.p(n7, n4, n8) && c2.p(n7, n4 + 1, n8)) {
                            arrayList2.add(new int[]{n7, n8});
                            continue;
                        }
                        if (set2.contains(com.blacklist.loader.features.automation.m.L(n7, 0, n8)) || (n6 = b.L(c2, n7, n4, n8, n2, h2)) == Integer.MIN_VALUE || (n5 = (n4 - n6) * 4 + i2) >= n3) continue;
                        n3 = n5;
                        l5 = new l(n7, n6, n8, n4 - n6, list);
                    }
                }
                arrayList = arrayList2;
            }
        }
        return l5;
    }

    public static l S(m.c c2, g g10, int n2, h h2, List<j> list) {
        int n3 = b.L(c2, g10.T(), g10.a(), g10.j(), n2, h2);
        return n3 == Integer.MIN_VALUE ? null : new l(g10.T(), n3, g10.j(), g10.a() - n3, list);
    }

    private static int L(m.c c2, int n2, int n3, int n4, int n5, h h2) {
        for (int i2 = n3 + 1; i2 >= n3 - n5; --i2) {
            if (!c2.B(n2, i2, n4) || !c2.p(n2, i2, n4) || h2.U(n2, i2, n4)) {
                return Integer.MIN_VALUE;
            }
            if (i2 >= n3 || !c2.k(n2, i2 - 1, n4)) continue;
            return i2;
        }
        return Integer.MIN_VALUE;
    }

    public static List<g> F(h h2, h h3, List<j> list, z.l l5, double d2) {
        ArrayList<g> arrayList = new ArrayList<g>();
        ArrayList<j> arrayList2 = new ArrayList<j>(list);
        while (!arrayList2.isEmpty()) {
            Set<Long> set;
            j j2 = arrayList2.removeFirst();
            Set<Long> set2 = b.X(h2, j2, d2);
            Set<Long> set3 = set = set2.isEmpty() ? null : b.w(h2, set2, l5);
            if (set == null) continue;
            ArrayList<j> arrayList3 = new ArrayList<j>(List.of(j2));
            Iterator<j> object = arrayList2.iterator();
            while (object.hasNext()) {
                j j3 = object.next();
                if (!b.X(h2, j3, d2).stream().anyMatch(set::contains)) continue;
                arrayList3.add(j3);
                object.remove();
            }
            g group = b.Q(h2, h3, set, arrayList3);
            if (group == null) continue;
            arrayList.add(group);
        }
        return arrayList;
    }

    public static Set<Long> X(h h2, j j2, double d2) {
        HashSet<Long> hashSet = new HashSet<Long>();
        if (h2.U(j2.b(), j2.k() + 1, j2.i())) {
            return hashSet;
        }
        int n2 = (int)Math.ceil(d2);
        for (int i2 = j2.k() - n2 - 1; i2 < j2.k(); ++i2) {
            for (int i3 = j2.b() - n2; i3 <= j2.b() + n2; ++i3) {
                for (int i4 = j2.i() - n2; i4 <= j2.i() + n2; ++i4) {
                    if (h2.U(i3, i2 - 1, i4) || !h2.U(i3, i2, i4) || !h2.U(i3, i2 + 1, i4) || !b.z(h2, j2, i3, i2, i4, d2)) continue;
                    hashSet.add(com.blacklist.loader.features.automation.m.L(i3, i2, i4));
                }
            }
        }
        return hashSet;
    }

    private static boolean z(h h2, j j2, int n2, int n3, int n4, double d2) {
        double d3 = (double)n2 + 0.5;
        double d4 = (double)n3 + 1.62;
        double d5 = (double)n4 + 0.5;
        double d6 = (double)(j2.k() + 1) - 0.001;
        for (double d7 : D) {
            for (double d8 : D) {
                double d9;
                double d10;
                double d11 = (double)j2.b() + 0.5 + d7 - d3;
                double d12 = Math.sqrt(d11 * d11 + (d10 = d6 - d4) * d10 + (d9 = (double)j2.i() + 0.5 + d8 - d5) * d9);
                if (d12 > d2 || d10 < Math.max(Math.abs(d11), Math.abs(d9)) * 1.2) continue;
                boolean bl = true;
                for (double d13 = 0.0; d13 < 1.0 && bl; d13 += 0.04 / d12) {
                    int n5 = (int)Math.floor(d3 + d11 * d13);
                    int n6 = (int)Math.floor(d4 + d10 * d13);
                    int n7 = (int)Math.floor(d5 + d9 * d13);
                    if (n5 == j2.b() && n6 == j2.k() && n7 == j2.i() || h2.U(n5, n6, n7)) continue;
                    bl = false;
                }
                if (!bl) continue;
                return true;
            }
        }
        return false;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static Set<Long> w(h h2, Set<Long> set, z.l l5) {
        int[][] nArrayArray = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        HashSet<Long> hashSet = new HashSet<Long>(set);
        ArrayList<Long> arrayList = new ArrayList<Long>(set);
        while (!arrayList.isEmpty()) {
            long l9 = arrayList.removeLast();
            int n2 = com.blacklist.loader.features.automation.m.T(l9);
            int n3 = com.blacklist.loader.features.automation.m.b(l9);
            int n4 = com.blacklist.loader.features.automation.m.d(l9);
            if (!l5.Y(n2, n4) || hashSet.size() > 256) {
                return null;
            }
            for (int[] nArray : nArrayArray) {
                int n5;
                int n6 = n2 + nArray[0];
                int n7 = n4 + nArray[1];
                if (h2.U(n6, n3, n7) && h2.U(n6, n3 + 1, n7)) {
                    if (!h2.U(n6, n3 - 1, n7)) {
                        n5 = n3;
                    } else {
                        if (h2.U(n6, n3 - 2, n7)) return null;
                        n5 = n3 - 1;
                    }
                } else {
                    if (h2.U(n6, n3, n7) || !h2.U(n6, n3 + 1, n7) || !h2.U(n6, n3 + 2, n7) || !h2.U(n2, n3 + 2, n4)) continue;
                    n5 = n3 + 1;
                }
                if (!hashSet.add(com.blacklist.loader.features.automation.m.L(n6, n5, n7))) continue;
                arrayList.add(com.blacklist.loader.features.automation.m.L(n6, n5, n7));
            }
        }
        return hashSet;
    }

    private static g Q(h h2, h h3, Set<Long> set, List<j> list) {
        int[][] nArrayArray = new int[][]{{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
        g g10 = null;
        int n2 = Integer.MAX_VALUE;
        for (long l5 : set) {
            int n3 = com.blacklist.loader.features.automation.m.T(l5);
            int n4 = com.blacklist.loader.features.automation.m.b(l5);
            int n5 = com.blacklist.loader.features.automation.m.d(l5);
            for (int[] nArray : nArrayArray) {
                int n6;
                int n7 = n3 + nArray[0];
                int n8 = n5 + nArray[1];
                int n9 = n7 + nArray[0];
                int n10 = n8 + nArray[1];
                if (h2.U(n7, n4 - 1, n8)) continue;
                boolean bl = h2.U(n7, n4, n8);
                boolean bl2 = h2.U(n7, n4 + 1, n8);
                if (bl && bl2 || !bl && !h3.U(n7, n4, n8) || !bl2 && !h3.U(n7, n4 + 1, n8) || !h2.U(n9, n4, n10) || !h2.U(n9, n4 + 1, n10)) continue;
                for (n6 = 0; n6 < 4 && h2.U(n9, n4 + 2 + n6, n10); ++n6) {
                }
                int n11 = ((bl ? 0 : 1) + (bl2 ? 0 : 1)) * 100 + (4 - n6) * 10;
                if (n11 >= n2) continue;
                n2 = n11;
                ArrayList<int[]> arrayList = new ArrayList<int[]>();
                if (!bl) {
                    arrayList.add(new int[]{n7, n4, n8});
                }
                if (!bl2) {
                    arrayList.add(new int[]{n7, n4 + 1, n8});
                }
                g10 = new g(arrayList, n9, n4, n10, list, set);
            }
        }
        return g10;
    }

    public static p n(m.c c2, List<j> list, h h2, h h3, Predicate<j> predicate, Set<Long> set, int n2, int n3, int n4) {
        return b.u(c2, list, h2, h3, predicate, set, n2, n3, n4, p2 -> true);
    }

    public static p u(m.c c2, List<j> list, h h2, h h3, Predicate<j> predicate, Set<Long> set, int n2, int n3, int n4, Predicate<p> predicate2) {
        int[][] nArrayArray = new int[][]{{0, -1, 0}, {1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}};
        ArrayList<p> arrayList = new ArrayList<p>();
        HashMap<p, Integer> hashMap = new HashMap<p, Integer>();
        for (j object : list) {
            if (set.contains(com.blacklist.loader.features.automation.m.L(object.b(), object.k(), object.i())) || !predicate.test(object)) continue;
            for (int i2 = 0; i2 < nArrayArray.length; ++i2) {
                int n5;
                int n6;
                int n7 = object.b() + nArrayArray[i2][0];
                int n8 = b.V(c2, n7, n6 = object.k() + nArrayArray[i2][1], n5 = object.i() + nArrayArray[i2][2], h2, h3);
                if (n8 == 0) continue;
                p p2 = new p(object, n7, n6 - n8 + 1, n5, n8);
                arrayList.add(p2);
                hashMap.put(p2, n8 * 1000 + (i2 == 0 ? 0 : 500) + Math.abs(n7 - n2) + Math.abs(n6 - n3) + Math.abs(n5 - n4));
            }
        }
        arrayList.sort(Comparator.comparingInt(hashMap::get));
        int n9 = 0;
        for (p p3 : arrayList) {
            if (n9++ >= 24) {
                return null;
            }
            if (!predicate2.test(p3)) continue;
            return p3;
        }
        return null;
    }

    public static boolean e(p p2, int n2, int n3, int n4) {
        j j2 = p2.U();
        if (n2 == p2.b() && n4 == p2.f()) {
            return false;
        }
        boolean bl = p2.b() == j2.b() && p2.f() == j2.i();
        return !bl && p2.g() == 1 || (double)n3 + 1.62 > (double)j2.k() + 0.05;
    }

    public static l h(m.c c2, List<j> list, int n5, int n6, int n7, double d2, int n8, h h2, h h3, Predicate<j> predicate, y y2, Set<Long> set, Set<Long> set2, int n9) {
        ArrayList<j> arrayList = new ArrayList<j>();
        HashMap<j, p> hashMap = new HashMap<j, p>();
        for (j j3 : list) {
            int n10;
            if (set.contains(com.blacklist.loader.features.automation.m.L(j3.b(), j3.k(), j3.i())) || !predicate.test(j3) || (n10 = b.V(c2, j3.b(), j3.k() - 1, j3.i(), h2, h3)) == 0) continue;
            arrayList.add(j3);
            hashMap.put(j3, new p(j3, j3.b(), j3.k() - n10, j3.i(), n10));
        }
        return b.K(c2, arrayList, list, n5, n6, n7, d2, n8, h2, (j2, n2, n3, n4) -> hashMap.containsKey(j2) && b.e((p)hashMap.get(j2), n2, n3, n4) && y2.e((p)hashMap.get(j2), n2, n3, n4), set2, n9);
    }

    public static int V(m.c c2, int n2, int n3, int n4, h h2, h h3) {
        for (int i2 = 1; i2 <= 3; ++i2) {
            int n5 = n3 - i2 + 1;
            if (!c2.B(n2, n5, n4) || !c2.p(n2, n5, n4) || h2.U(n2, n5, n4)) {
                return 0;
            }
            if (!c2.k(n2, n5 - 1, n4) && !h3.U(n2, n5, n4)) continue;
            return i2;
        }
        return 0;
    }

    public static boolean f(m.c c2, int n2, int n3, int n4, int n5, h h2) {
        return b.j(c2, n2, n3, n4, n5, h2, Integer.MAX_VALUE);
    }

    public static boolean j(m.c c2, int n2, int n3, int n4, int n5, h h2, int n6) {
        for (int i2 = n3; i2 <= n3 + n5 + 1; ++i2) {
            if (c2.B(n2, i2, n4) && c2.p(n2, i2, n4) && (i2 >= n3 + n5 && i2 > n6 || !h2.U(n2, i2, n4))) continue;
            return false;
        }
        return true;
    }

    public static boolean q(m.c c2, int n2, int n3, int n4, final z.l l5) {
        if (!l5.Y(n2, n4)) {
            return true;
        }
        m.s s10 = new m.s(){

            @Override
            public boolean H(int n2, int n3, int n4) {
                return !l5.Y(n2, n4);
            }

            @Override
            public double T(int n2, int n3, int n4) {
                return Math.max(0, Math.min(Math.min(n2 - l5.v() + 1, l5.Q() + 1 - n2), Math.min(n4 - l5.T() + 1, l5.H() + 1 - n4)));
            }
        };
        m.x x2 = new m.x(l5.v() - 3, Math.min(n3, l5.N()) - 4, l5.T() - 3, l5.Q() + 3, Math.max(n3, l5.Y()) + 4, l5.H() + 3);
        return com.blacklist.loader.features.automation.m.z(c2, n2, n3, n4, s10, x2, com.blacklist.loader.features.automation.m.a.f(3000)).N();
    }

    public static m.c O(final m.c c2, j j2) {
        final long l5 = com.blacklist.loader.features.automation.m.L(j2.b(), j2.k(), j2.i());
        return new m.c(){

            @Override
            public boolean B(int n2, int n3, int n4) {
                return c2.B(n2, n3, n4);
            }

            @Override
            public boolean p(int n2, int n3, int n4) {
                return com.blacklist.loader.features.automation.m.L(n2, n3, n4) != l5 && c2.p(n2, n3, n4);
            }

            @Override
            public boolean k(int n2, int n3, int n4) {
                return com.blacklist.loader.features.automation.m.L(n2, n3, n4) == l5 || c2.k(n2, n3, n4);
            }

            @Override
            public double T(int n2, int n3, int n4) {
                return com.blacklist.loader.features.automation.m.L(n2, n3, n4) == l5 ? -1.0 : c2.T(n2, n3, n4);
            }

            @Override
            public double c(int n2, int n3, int n4) {
                return c2.c(n2, n3, n4);
            }

            @Override
            public boolean I(int n2, int n3, int n4) {
                return com.blacklist.loader.features.automation.m.L(n2, n3, n4) != l5 && c2.I(n2, n3, n4);
            }
        };
    }

    public static final class j {
        private final int g;
        private final int M;
        private final int N;
        private final int w;

        public j(int n2, int n3, int n4, int n5) {
            this.g = n2;
            this.M = n3;
            this.N = n4;
            this.w = n5;
        }




        public int b() {
            return this.g;
        }

        public int k() {
            return this.M;
        }

        public int i() {
            return this.N;
        }

        public int e() {
            return this.w;
        }
    }

    public static interface u {
        public boolean j(j var1, int var2, int var3, int var4);
    }

    public static final class f {
        private final j d;
        private final Set<Long> O;
        private final j L;
        private final List<j> a;
        private final String Q;

        public f(j j2, Set<Long> set, j j3, List<j> list, String string) {
            this.d = j2;
            this.O = set;
            this.L = j3;
            this.a = list;
            this.Q = string;
        }

        public static f c(j j2) {
            return new f(j2, Set.of(), null, List.of(), null);
        }

        public static f N(Set<Long> set, j j2, List<j> list) {
            return new f(null, set, j2, list, null);
        }

        public static f c(String string, List<j> list) {
            return new f(null, Set.of(), null, list, string);
        }

        public boolean s() {
            return !this.O.isEmpty();
        }




        public j k() {
            return this.d;
        }

        public Set<Long> b() {
            return this.O;
        }

        public j q() {
            return this.L;
        }

        public List<j> c() {
            return this.a;
        }

        public String t() {
            return this.Q;
        }
    }

    public static interface h {
        public boolean U(int var1, int var2, int var3);
    }

    public static final class l {
        private final int P;
        private final int p;
        private final int v;
        private final int R;
        private final List<j> M;

        public l(int n2, int n3, int n4, int n5, List<j> list) {
            this.P = n2;
            this.p = n3;
            this.v = n4;
            this.R = n5;
            this.M = list;
        }

        public int d() {
            return this.p + this.R;
        }




        public int o() {
            return this.P;
        }

        public int B() {
            return this.p;
        }

        public int J() {
            return this.v;
        }

        public int s() {
            return this.R;
        }

        public List<j> V() {
            return this.M;
        }
    }

    public static final class g {
        private final List<int[]> G;
        private final int A;
        private final int z;
        private final int p;
        private final List<j> I;
        private final Set<Long> f;

        public g(List<int[]> list, int n2, int n3, int n4, List<j> list2, Set<Long> set) {
            this.G = list;
            this.A = n2;
            this.z = n3;
            this.p = n4;
            this.I = list2;
            this.f = set;
        }




        public List<int[]> z() {
            return this.G;
        }

        public int T() {
            return this.A;
        }

        public int a() {
            return this.z;
        }

        public int j() {
            return this.p;
        }

        public List<j> e() {
            return this.I;
        }

        public Set<Long> l() {
            return this.f;
        }
    }

    public static final class p {
        private final j h;
        private final int a;
        private final int Z;
        private final int t;
        private final int V;

        public p(j j2, int n2, int n3, int n4, int n5) {
            this.h = j2;
            this.a = n2;
            this.Z = n3;
            this.t = n4;
            this.V = n5;
        }

        public int h() {
            return this.Z + this.V - 1;
        }




        public j U() {
            return this.h;
        }

        public int b() {
            return this.a;
        }

        public int l() {
            return this.Z;
        }

        public int f() {
            return this.t;
        }

        public int g() {
            return this.V;
        }
    }

    public static interface y {
        public boolean e(p var1, int var2, int var3, int var4);
    }

    public static final class c {
        private static final long S = Long.MIN_VALUE;
        private final Set<Long> n = new HashSet<Long>();
        private long h = Long.MIN_VALUE;

        public void U(int n2, int n3, int n4) {
            this.h = com.blacklist.loader.features.automation.m.L(n2, n3, n4);
        }

        public void a() {
            this.n.clear();
            this.h = Long.MIN_VALUE;
        }

        public boolean V() {
            if (this.h == Long.MIN_VALUE) {
                return false;
            }
            this.n.add(this.h);
            this.h = Long.MIN_VALUE;
            return true;
        }

        public void K(int n2, int n3, int n4) {
            this.n.add(com.blacklist.loader.features.automation.m.L(n2, n3, n4));
        }

        public Set<Long> z() {
            return this.n;
        }

        public void F() {
            this.n.clear();
            this.h = Long.MIN_VALUE;
        }
    }
}

