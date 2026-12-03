/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.network.ClientPlayNetworkHandler
 */
package com.blacklist.control;

import java.util.List;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;

public final class ServerRules {
    private static final List<String> h = List.of("paper", "purpur", "folia", "pufferfish", "leaves", "gale", "leaf");

    public static boolean refreshesOnSwap(String string) {
        if (string == null) {
            return false;
        }
        String string2 = string.toLowerCase(Locale.ROOT);
        for (String string3 : h) {
            if (!string2.contains(string3)) continue;
            return true;
        }
        return false;
    }

    public static String brand() {
        ClientPlayNetworkHandler clientPlayNetworkHandler = MinecraftClient.getInstance().getNetworkHandler();
        return clientPlayNetworkHandler == null ? null : clientPlayNetworkHandler.getBrand();
    }

    public static boolean refreshesOnSwap() {
        return ServerRules.refreshesOnSwap(ServerRules.brand());
    }

    private ServerRules() {
    }
}

