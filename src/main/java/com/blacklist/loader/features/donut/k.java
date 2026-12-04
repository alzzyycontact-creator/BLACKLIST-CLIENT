/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.loader.features.donut;

import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class k {
    private static final Pattern n = Pattern.compile("(?<![\\p{N}.])([1-9])(?:\\s*\\.\\s*(1))?(?![\\p{N}.])");

    private k() {
    }

    private static String Y(String string) {
        return Normalizer.normalize(string, Normalizer.Form.NFKC).replaceAll("[\u00a7&][0-9a-fk-orxA-FK-ORX]", "").replaceAll("\\p{Cf}", "").strip();
    }

    public static int y(String string) {
        Matcher matcher = n.matcher(k.Y(string));
        if (!matcher.find()) {
            return -1;
        }
        int n2 = Integer.parseInt(matcher.group(1));
        return matcher.find() ? -1 : n2;
    }

    public static boolean M(String string) {
        Matcher matcher = n.matcher(k.Y(string));
        return k.y(string) > 0 && matcher.find() && matcher.group(2) != null;
    }

    public static c I(int n2, int n3, boolean bl, int n4) {
        int n5;
        int n6;
        if (n2 < 1 || n2 > 9 || n3 < 1 || n3 > 9) {
            throw new IllegalArgumentException("Ranks must be 1-9");
        }
        if (bl ? n2 > n3 : n3 > n2) {
            return new c(n2, n3);
        }
        ArrayList<c> arrayList = new ArrayList<c>();
        for (n6 = 1; n6 <= 9; ++n6) {
            for (n5 = 1; n5 <= 9; ++n5) {
                if (!(bl ? n6 > n5 : n5 > n6) || n6 != n2 && n5 != n3) continue;
                arrayList.add(new c(n6, n5));
            }
        }
        if (arrayList.isEmpty()) {
            for (n6 = 1; n6 <= 9; ++n6) {
                for (n5 = 1; n5 <= 9; ++n5) {
                    if (!(bl ? n6 > n5 : n5 > n6)) continue;
                    arrayList.add(new c(n6, n5));
                }
            }
        }
        return (c)arrayList.get(Math.floorMod(n4, arrayList.size()));
    }

    public static final class c {
        private final int f;
        private final int i;

        public c(int n2, int n3) {
            this.f = n2;
            this.i = n3;
        }




        public int L() {
            return this.f;
        }

        public int Y() {
            return this.i;
        }
    }
}

