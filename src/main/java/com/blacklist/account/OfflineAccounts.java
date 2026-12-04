package com.blacklist.account;

import com.blacklist.mixin.ClientSessionAccessor;
import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;

/** Offline identities are local only: online-mode servers require a real account. */
public final class OfflineAccounts {
    private static Session launcher;
    private static CompletableFuture<GameProfile> launcherProfile;
    private OfflineAccounts() {}

    public static boolean valid(String name) {
        return name != null && name.matches("[A-Za-z0-9_]{3,16}");
    }

    public static UUID uuid(String name) {
        if (!valid(name)) throw new IllegalArgumentException("Use 3-16 letters, numbers or underscores.");
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + name).getBytes(StandardCharsets.UTF_8));
    }

    private static void ensureDisconnected(MinecraftClient client) {
        if (client.world != null || client.getNetworkHandler() != null) {
            throw new IllegalStateException("Disconnect before changing accounts.");
        }
    }

    public static void use(String name) {
        MinecraftClient client = MinecraftClient.getInstance();
        ensureDisconnected(client);
        UUID id = uuid(name);
        ClientSessionAccessor accessor = (ClientSessionAccessor)client;
        if (launcher == null) {
            launcher = client.getSession();
            launcherProfile = accessor.blacklist$getProfileFuture();
        }
        accessor.blacklist$setSession(new Session(name, id, "", Optional.empty(), Optional.empty()));
        accessor.blacklist$setProfileFuture(CompletableFuture.completedFuture(new GameProfile(id, name)));
    }

    public static boolean canRestore() { return launcher != null; }

    public static void restore() {
        MinecraftClient client = MinecraftClient.getInstance();
        ensureDisconnected(client);
        if (launcher == null) return;
        ClientSessionAccessor accessor = (ClientSessionAccessor)client;
        accessor.blacklist$setSession(launcher);
        accessor.blacklist$setProfileFuture(launcherProfile);
        launcher = null;
        launcherProfile = null;
    }
}
