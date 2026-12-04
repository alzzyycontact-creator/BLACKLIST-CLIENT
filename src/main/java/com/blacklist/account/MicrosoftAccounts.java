/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.session.Session
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.account;

import com.blacklist.account.AccountVault;
import com.blacklist.proxy.ProxySettings;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.client.gui.screen.Screen;

public final class MicrosoftAccounts {
    public static final MicrosoftAccounts INSTANCE = new MicrosoftAccounts();
    private static final String i = "Account switching is not available in this version yet. Change your Minecraft account in your launcher.";
    private Session m;
    private boolean P;

    private MicrosoftAccounts() {
    }

    public boolean unlocked() {
        return false;
    }

    public boolean exists() {
        return false;
    }

    public boolean busy() {
        return false;
    }

    public boolean error() {
        return false;
    }

    public String status() {
        return i;
    }

    public String code() {
        return "";
    }

    public List<AccountVault.Entry> entries() {
        return List.of();
    }

    public List<ProxySettings> proxies() {
        return List.of();
    }

    public UUID activeProxyId() {
        return null;
    }

    public boolean canReturn(MinecraftClient minecraftClient) {
        return false;
    }

    public Session launcher() {
        return this.m;
    }

    public void open(Screen screen) {
        if (this.m == null) {
            this.m = MinecraftClient.getInstance().getSession();
        }
        if (!this.P) {
            BlacklistLog.info("Accounts", "Account list opened; switching, token sign-in and proxies are not in the Loader", new Object[0]);
        }
        this.P = true;
    }

    public void cancel(Screen screen) {
    }

    public void add(Screen screen) {
    }

    public void addToken(Screen screen, String string, Runnable runnable) {
    }

    public void switchTo(Screen screen, UUID uUID) {
    }

    public void returnToLauncher(Screen screen) {
    }

    public void remove(Screen screen, UUID uUID) {
    }

    public void archive(Screen screen) {
    }

    public void saveProxy(Screen screen, ProxySettings proxySettings, Runnable runnable) {
    }

    public void useProxy(Screen screen, UUID uUID) {
    }

    public void proxyOff(Screen screen) {
    }

    public void removeProxy(Screen screen, UUID uUID) {
    }

    public void openBrowser() {
    }

    public void copyCode() {
    }

    public void clearMessage() {
    }
}

