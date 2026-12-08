/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.multiplayer.ConnectScreen
 *  net.minecraft.client.gui.screen.DisconnectedScreen
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.network.ServerAddress
 *  net.minecraft.client.network.ServerInfo
 */
package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.DisconnectedScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;

public final class AutoReconnect
extends Module {
    private static AutoReconnect M;
    private final NumberSetting z = this.addSetting(new NumberSetting("Delay", "Seconds to wait before reconnecting", 3.5, 0.0, 60.0, 0.1));
    private ServerAddress F;
    private ServerInfo B;
    private Screen i;
    private long l = -1L;
    private boolean Y;

    public AutoReconnect() {
        super("Auto Reconnect", "Joins the server again if you get disconnected", Category.PLAYER, -1);
        M = this;
    }

    public static void remember(ServerAddress serverAddress, ServerInfo serverInfo) {
        AutoReconnect autoReconnect = M;
        if (autoReconnect == null || serverAddress == null || serverInfo == null) {
            return;
        }
        autoReconnect.F = serverAddress;
        autoReconnect.B = serverInfo;
    }

    public static boolean canReconnect() {
        return M != null && M.F != null && M.B != null;
    }

    public static void reconnect(Screen parent) {
        if (!canReconnect()) return;
        MinecraftClient client = MinecraftClient.getInstance();
        M.Y = true;
        ConnectScreen.connect(parent, client, M.F, M.B, false, null);
    }

    public static void clientTick(MinecraftClient minecraftClient) {
        AutoReconnect autoReconnect = M;
        if (autoReconnect != null) {
            autoReconnect.v(minecraftClient);
        }
    }

    private void v(MinecraftClient minecraftClient) {
        ServerInfo serverInfo;
        if (!this.isOperational()) {
            this.i = null;
            this.o();
            return;
        }
        Screen screen = minecraftClient.currentScreen;
        if (screen != this.i) {
            this.i = screen;
            if (screen instanceof DisconnectedScreen) {
                this.o();
            }
        }
        if ((serverInfo = minecraftClient.getCurrentServerEntry()) != null && minecraftClient.getNetworkHandler() != null) {
            AutoReconnect.remember(ServerAddress.parse((String)serverInfo.address), serverInfo);
            this.o();
        }
        if (!(screen instanceof DisconnectedScreen) || this.F == null || this.B == null || this.Y) {
            return;
        }
        long l = System.currentTimeMillis();
        if (this.l < 0L) {
            this.l = l;
        }
        if (l - this.l < (long)((Double)this.z.getValue() * 1000.0)) {
            return;
        }
        this.Y = true;
        BlacklistLog.info("AutoReconnect", "Reconnecting to {}", this.B.address);
        ConnectScreen.connect((Screen)screen, (MinecraftClient)minecraftClient, (ServerAddress)this.F, (ServerInfo)this.B, (boolean)false, null);
    }

    private void o() {
        this.l = -1L;
        this.Y = false;
    }
}

