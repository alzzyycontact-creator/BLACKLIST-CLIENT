/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render.kill;

import com.blacklist.cosmetic.SahurMesh;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public final class TungTungMesh {
    private static SahurMesh.Data m;
    private static Rig W;
    private static SahurMesh.Data H;
    private static Articulation N;
    private static SahurMesh.Data Q;
    private static Articulation L;

    private static Key a(float[] fArray, int n) {
        int n2 = n * 5;
        return new Key(Math.round(fArray[n2] * 1000000.0f), Math.round(fArray[n2 + 1] * 1000000.0f), Math.round(fArray[n2 + 2] * 1000000.0f));
    }

    private static int I(Key key, Key key2) {
        int n = Integer.compare(key.x, key2.x);
        if (n == 0) {
            n = Integer.compare(key.y, key2.y);
        }
        return n == 0 ? Integer.compare(key.z, key2.z) : n;
    }

    private static boolean N(double d, double d2, double d3) {
        boolean bl = d < -0.014 && d2 < -0.035 && d3 > -0.113 - 0.65 * d2;
        boolean bl2 = d < -0.024 && d2 > -0.092 && d2 < 0.095 && d3 > -0.094 && d3 < -0.027;
        return bl || bl2;
    }

    public static Rig build(SahurMesh.Data data) {
        if (data == m) {
            return W;
        }
        Articulation articulation = TungTungMesh.C(data, false, false);
        boolean[] blArray = new boolean[articulation.joints.length];
        for (int i = 0; i < blArray.length; ++i) {
            blArray[i] = articulation.joints[i] == 1;
        }
        m = data;
        W = new Rig(articulation.mesh, blArray);
        return W;
    }

    public static Articulation dance(SahurMesh.Data data) {
        if (data != H) {
            N = TungTungMesh.C(data, true, false);
            H = data;
        }
        return N;
    }

    public static Articulation walk(SahurMesh.Data data) {
        if (data != Q) {
            L = TungTungMesh.C(data, true, true);
            Q = data;
        }
        return L;
    }

    private static int X(double d, double d2, double d3, double d4, boolean bl) {
        if (d < -0.014 && d2 < -0.095 && d3 > -0.05 + (-d2 - 0.095) * 0.42) {
            return bl ? 1 : -1;
        }
        if (d2 < -0.104) {
            return d < 0.026 ? 3 : 4;
        }
        if (d2 > -0.104 && d2 < 0.096 && d4 < 0.095) {
            double d5;
            int n;
            double[] dArray = new double[]{0.096, 0.035, -0.005, -0.045, -0.08, -0.104};
            double[] dArray2 = new double[]{-0.031, -0.038, -0.039, -0.036, -0.025, -0.014};
            double[] dArray3 = new double[]{0.09, 0.095, 0.095, 0.088, 0.074, 0.062};
            double[] dArray4 = new double[]{-0.067, -0.063, -0.052, -0.039, -0.035, -0.05};
            for (n = 0; n < dArray.length - 2 && d2 < dArray[n + 1]; ++n) {
            }
            double d6 = Math.clamp((dArray[n] - d2) / (dArray[n] - dArray[n + 1]), 0.0, 1.0);
            double d7 = dArray2[n] + (dArray2[n + 1] - dArray2[n]) * d6;
            double d8 = dArray3[n] + (dArray3[n + 1] - dArray3[n]) * d6;
            double d9 = dArray4[n] + (dArray4[n + 1] - dArray4[n]) * d6;
            double d10 = d5 = d2 < -0.06 ? 0.016 : 0.01;
            if (Math.hypot(d - d7, d3 - d9) < d5) {
                return 1;
            }
            if (Math.hypot(d - d8, d3 - d9) < d5) {
                return 2;
            }
        }
        return 0;
    }

    private static Articulation C(SahurMesh.Data data, boolean bl, boolean bl2) {
        Object object8;
        Object object2;
        Object object3;
        Record record;
        int n;
        float[] fArray = data.vertices();
        int n2 = data.colors().length;
        int[] object4 = new int[n2 / 3];
        HashMap<EdgeKey, ArrayList> hashMap = new HashMap<EdgeKey, ArrayList>();
        HashMap<Key, Integer> hashMap2 = new HashMap<Key, Integer>();
        for (int i = 0; i < ((int[])object4).length; ++i) {
            int n3;
            int n4;
            double d = 0.0;
            double d2 = 0.0;
            double d3 = 0.0;
            double d4 = 1.0;
            double d5 = -1.0;
            for (n4 = 0; n4 < 3; ++n4) {
                n3 = (i * 3 + n4) * 5;
                d += (double)fArray[n3] / 3.0;
                d2 += (double)fArray[n3 + 1] / 3.0;
                d3 += (double)fArray[n3 + 2] / 3.0;
                d4 = Math.min(d4, (double)fArray[n3 + 1]);
                d5 = Math.max(d5, (double)fArray[n3 + 1]);
            }
            object4[i] = bl ? TungTungMesh.X(d, d2, d3, d5 - d4, bl2) : (TungTungMesh.N(d, d2, d3) ? 1 : 0);
            for (n4 = 0; n4 < 3; ++n4) {
                n3 = i * 3 + n4;
                n = i * 3 + (n4 + 1) % 3;
                record = TungTungMesh.a(fArray, n3);
                Key key2 = TungTungMesh.a(fArray, n);
                hashMap2.putIfAbsent((Key)record, n3);
                hashMap2.putIfAbsent(key2, n);
                if (record.equals(key2)) continue;
                EdgeKey edgeKey2 = TungTungMesh.I(record, key2) < 0 ? new EdgeKey((Key)record, key2) : new EdgeKey(key2, (Key)record);
                hashMap.computeIfAbsent(edgeKey2, edgeKey -> new ArrayList()).add(new Edge(i, n3, n));
            }
        }
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < ((int[])object4).length; ++i) {
            arrayList.add(new HashSet());
        }
        for (ArrayList arrayList2 : hashMap.values()) {
            if (arrayList2.size() != 2) continue;
            ((Set)arrayList.get(((Edge)arrayList2.get((int)0)).face)).add(((Edge)arrayList2.get((int)1)).face);
            ((Set)arrayList.get(((Edge)arrayList2.get((int)1)).face)).add(((Edge)arrayList2.get((int)0)).face);
        }
        int[] object5 = object4.clone();
        for (int i = 0; i < ((int[])object4).length; ++i) {
            int n5;
            boolean bl3 = ((Set)arrayList.get(i)).size() == 3;
            java.util.Iterator<Integer> faceSetIt = ((Set)arrayList.get(i)).iterator();
            while (faceSetIt.hasNext()) {
                n5 = faceSetIt.next();
                bl3 &= object4[i] != object4[n5];
            }
            if (!bl3 || bl && object4[i] < 0) continue;
            int n6 = object4[(Integer)((Set)arrayList.get(i)).iterator().next()];
            n5 = 1;
            java.util.Iterator<Integer> faceSetIt2 = ((Set)arrayList.get(i)).iterator();
            while (faceSetIt2.hasNext()) {
                int n7 = faceSetIt2.next();
                n5 &= object4[n7] == n6 ? 1 : 0;
            }
            if (n5 == 0) continue;
            object5[i] = n6;
        }
        object4 = object5;
        ArrayList<Object> arrayList3 = new ArrayList<Object>();
        HashMap<Key, Set> hashMap3 = new HashMap<Key, Set>();
        for (Map.Entry entry : hashMap.entrySet()) {
            object2 = (ArrayList)entry.getValue();
            if (((ArrayList)object2).size() != 2 || object4[((Edge)((ArrayList)object2).get((int)0)).face] == object4[((Edge)((ArrayList)object2).get((int)1)).face]) continue;
            java.util.Iterator<Edge> edgeIt = ((ArrayList)object2).iterator();
            while (edgeIt.hasNext()) {
                object8 = edgeIt.next();
                if (object4[((Edge)object8).face] < 0) continue;
                arrayList3.add(object8);
            }
            object6 = ((EdgeKey)entry.getKey()).a;
            object8 = ((EdgeKey)entry.getKey()).b;
            hashMap3.computeIfAbsent((Key)object6, key -> new HashSet()).add(object8);
            hashMap3.computeIfAbsent((Key)object8, key -> new HashSet()).add(object6);
        }
        if (arrayList3.size() > 512) {
            throw new IllegalStateException("Sahur articulation exceeds seam budget");
        }
        object3 = new HashMap();
        HashSet<Key> hashSet = new HashSet<Key>();
        for (Key key3 : hashMap3.keySet()) {
            Key key422d;
            Object object7;
            if (!hashSet.add(key3)) continue;
            object8 = new ArrayList();
            ArrayDeque<Key> arrayDeque = new ArrayDeque<Key>();
            arrayDeque.add(key3);
            while (!arrayDeque.isEmpty()) {
                object7 = (Key)arrayDeque.removeFirst();
                ((ArrayList)object8).add(object7);
                for (Key key422d : (Set)hashMap3.get(object7)) {
                    if (!hashSet.add(key422d)) continue;
                    arrayDeque.addLast(key422d);
                }
            }
            object7 = new float[5];
            Iterator iterator = ((ArrayList)object8).iterator();
            while (iterator.hasNext()) {
                key422d = (Key)iterator.next();
                for (n = 0; n < 5; ++n) {
                    int n8 = n;
                    object7[n8] = object7[n8] + fArray[(Integer)hashMap2.get(key422d) * 5 + n] / (float)((ArrayList)object8).size();
                }
            }
            iterator = ((ArrayList)object8).iterator();
            while (iterator.hasNext()) {
                key422d = (Key)iterator.next();
                ((HashMap)object3).put(key422d, object7);
            }
        }
        object2 = new ArrayList();
        for (Object object82d : arrayList3) {
            int n9 = data.colors()[((Edge)object82d).from];
            int n10 = -16777216;
            for (int i = 0; i < 24; i += 8) {
                n10 |= (int)((double)(n9 >>> i & 0xFF) * 0.72) << i;
            }
            ((ArrayList)object2).add(new Cap(((Edge)object82d).to, ((Edge)object82d).from, (float[])((HashMap)object3).get(TungTungMesh.a(fArray, ((Edge)object82d).from)), n10, object4[((Edge)object82d).face]));
        }
        int n11 = 0;
        for (Object object9 : (Object)object4) {
            if (object9 < 0) continue;
            n11 += 3;
        }
        int n12 = n11 + ((ArrayList)object2).size() * 3;
        float[] fArray2 = new float[n12 * 5];
        int[] nArray = new int[n12];
        int[] nArray2 = new int[n12];
        int n13 = 0;
        for (n = 0; n < n2; ++n) {
            if (object4[n / 3] < 0) continue;
            System.arraycopy(fArray, n * 5, fArray2, n13 * 5, 5);
            nArray[n13] = data.colors()[n];
            nArray2[n13++] = object4[n / 3];
        }
        Iterator iterator = ((ArrayList)object2).iterator();
        while (iterator.hasNext()) {
            record = (Cap)iterator.next();
            System.arraycopy(fArray, ((Cap)record).from * 5, fArray2, n13 * 5, 5);
            System.arraycopy(fArray, ((Cap)record).to * 5, fArray2, (n13 + 1) * 5, 5);
            System.arraycopy(((Cap)record).center, 0, fArray2, (n13 + 2) * 5, 5);
            for (int i = 0; i < 3; ++i) {
                fArray2[(n13 + i) * 5 + 3] = 0.58f;
                fArray2[(n13 + i) * 5 + 4] = 0.52f;
                nArray[n13 + i] = ((Cap)record).color;
                nArray2[n13 + i] = ((Cap)record).joint;
            }
            n13 += 3;
        }
        return new Articulation(new SahurMesh.Data(fArray2, nArray, data.minimumY(), data.height()), nArray2);
    }

    private TungTungMesh() {
    }

    private record Key(int x, int y, int z) {
    }

    public record Rig(SahurMesh.Data mesh, boolean[] arm) {
    }

    public record Articulation(SahurMesh.Data mesh, int[] joints) {
    }

    private record EdgeKey(Key a, Key b) {
    }

    private record Edge(int face, int from, int to) {
    }

    private record Cap(int from, int to, float[] center, int color, int joint) {
    }
}

