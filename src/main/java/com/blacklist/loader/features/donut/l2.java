/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.spawner.SpawnerFeedback
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.l8;
import com.blacklist.loader.features.donut.lu;
import com.blacklist.spawner.SpawnerFeedback;
import net.minecraft.util.Formatting;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;

public final class l2 {
    private static final long C = 5000L;
    private static final long B = 2000L;
    private static final long h = 1500L;
    private static long Q;
    private static long f;
    private static long b;
    private static long u;
    private static long M;
    private static Text k;

    private l2() {
    }

    public static void I(long l5) {
        k = Text.literal("$ ").formatted(Formatting.field_1060).append(Text.literal(" " + lu.t(l5)).formatted(Formatting.field_1068));
        long l9 = System.currentTimeMillis();
        long l10 = l8.v();
        f = l9 + 2000L;
        Q = l9 + 5000L + l10;
        u = l9 + l10;
        M = 0L;
        l8.o(l10, () -> {
            if (k == null || System.currentTimeMillis() >= Q) {
                return;
            }
            l2.b();
            ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
            if (clientPlayerEntity != null) {
                SpawnerFeedback.show((Text)k, (boolean)false);
            }
        });
    }

    public static void reset() {
        k = null;
        b = 0L;
        f = 0L;
        Q = 0L;
    }

    public static void tick() {
        if (k == null || System.currentTimeMillis() >= Q) {
            k = null;
            return;
        }
        if (System.currentTimeMillis() < u) {
            return;
        }
        if (System.currentTimeMillis() - M >= 1500L) {
            l2.b();
        }
    }

    public static void N(long l5) {
        b = System.currentTimeMillis() + l5;
    }

    public static boolean o(Text text, boolean bl) {
        return k != null && System.currentTimeMillis() < f || System.currentTimeMillis() < b;
    }

    private static void b() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null || k == null) {
            return;
        }
        SpawnerFeedback.show((Text)k, (boolean)true);
        M = System.currentTimeMillis();
    }
}

