/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

public final class TextLayoutCache {
    private final Map<Key, Integer> n = TextLayoutCache.o();
    private final Map<Key, String> t = TextLayoutCache.o();
    private Object o;
    private int F;

    private static <V> Map<Key, V> o() {
        return new LinkedHashMap<Key, V>(64, 0.75f, true){

            @Override
            protected boolean removeEldestEntry(Map.Entry<Key, V> entry) {
                return this.size() > 512;
            }
        };
    }

    public void context(Object object, int n) {
        if (this.o != object || this.F != n) {
            this.n.clear();
            this.t.clear();
            this.o = object;
            this.F = n;
        }
    }

    public int width(String string, int n, IntSupplier intSupplier) {
        if (string.length() > 256) {
            return intSupplier.getAsInt();
        }
        return this.n.computeIfAbsent(new Key(string, n, 0), key -> intSupplier.getAsInt());
    }

    public String ellipsis(String string, int n, int n2, Supplier<String> supplier) {
        if (string.length() > 256) {
            return supplier.get();
        }
        return this.t.computeIfAbsent(new Key(string, n, n2), key -> (String)supplier.get());
    }

    int widthEntries() {
        return this.n.size();
    }

    int clippedEntries() {
        return this.t.size();
    }

    private record Key(String text, int style, int width) {
    }
}

