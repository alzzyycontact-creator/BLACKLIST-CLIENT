/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.render;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class RenderProfiler {
    public static final FrameTimings frames = new FrameTimings();
    private static final Map<String, Double> D = new LinkedHashMap<String, Double>();
    private static final Map<String, Long> v = new LinkedHashMap<String, Long>();
    private static final Map<String, Long> T = new LinkedHashMap<String, Long>();

    public static void count(String string, long l) {
        if (Boolean.getBoolean("blacklist.debug")) {
            v.put(string, l);
        }
    }

    public static void add(String string, long l) {
        if (Boolean.getBoolean("blacklist.debug")) {
            v.merge(string, l, Long::sum);
        }
    }

    public static void beginFrame() {
        frames.frame(System.nanoTime());
        com.blacklist.basefinding.Diagnostics.frame();
        T.clear();
        if (Boolean.getBoolean("blacklist.debug")) {
            T.putAll(v);
        }
        v.clear();
    }

    public static Map<String, Long> counts() {
        return Collections.unmodifiableMap(T.isEmpty() ? v : T);
    }

    public static long begin() {
        return Boolean.getBoolean("blacklist.debug") ? System.nanoTime() : 0L;
    }

    public static void end(String string, long l) {
        if (l != 0L) {
            D.merge(string, (double)(System.nanoTime() - l) / 1000000.0, (d, d2) -> d * 0.9 + d2 * 0.1);
        }
    }

    public static Map<String, Double> times() {
        return Collections.unmodifiableMap(D);
    }
}

