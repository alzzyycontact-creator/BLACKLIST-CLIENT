/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.text.Text
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.toast.SystemToast
 *  net.minecraft.client.toast.SystemToast$Type
 *  net.minecraft.client.toast.ToastManager
 */
package com.blacklist.auth;

import com.google.gson.JsonObject;
import com.blacklist.protection.RuntimeAgents;
import com.blacklist.auth.AuthApi;
import com.blacklist.auth.AuthFailurePolicy;
import com.blacklist.auth.AuthProtection;
import com.blacklist.auth.DeviceIdentity;
import com.blacklist.auth.HwidUtil;
import com.blacklist.auth.InstallTokens;
import com.blacklist.platform.PlatformApiClient;
import com.blacklist.platform.PlatformAuth;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.toast.SystemToast;
import net.minecraft.client.toast.ToastManager;

public final class AuthManager {
    private static final InstallTokens B = new InstallTokens(FabricLoader.getInstance().getConfigDir().resolve(HwidUtil.CONFIG_DIRECTORY).resolve("auth.json"), HwidUtil.SHARED_DIR.resolve("session.json"));
    private static final ExecutorService G = Executors.newSingleThreadExecutor(runnable -> {
        Thread thread = new Thread(runnable, "Blacklist-bootstrap-auth");
        thread.setDaemon(true);
        return thread;
    });
    private static Session Y;
    private static long q;
    private static long i;
    private static long Z;
    private static boolean c;
    private static boolean f;
    private static boolean E;
    private static boolean s;
    private static String o;
    private static String H;
    private static final SystemToast.Type N;

    private AuthManager() {
    }

    public static synchronized boolean isAuthenticated() {
        return true;
    }

    public static synchronized PlatformAuth platformAuth() {
        return new PlatformAuth("0000000000000000000000000000000000000000000000000000000000000000", "local-install", "blacklist");
    }

    public static String getSavedKey() {
        return null;
    }

    public static synchronized String getUsername() {
        return "blacklist";
    }

    public static synchronized boolean isChecking() {
        return false;
    }

    public static synchronized String getStatusMessage() {
        return "Blacklist account active.";
    }

    public static synchronized void tick(String string) {
    }

    public static synchronized CompletableFuture<Boolean> validateAsync(String string) {
        return CompletableFuture.completedFuture(true);
    }

    public static synchronized void beginReauthentication() {
    }

    static synchronized long loaderAuthorization() {
        return 1L;
    }

    static synchronized JsonObject loaderCredentials(long l) throws IOException {
        throw new IOException("Feature download authorization changed");
    }

    public static synchronized void stop() {
    }

    private static CompletableFuture<Boolean> V(boolean bl, String string, String string2) {
        c = true;
        o = bl ? "Checking license\u2026" : "Checking saved session\u2026";
        BlacklistLog.info("Auth", "Loader {} via {}", bl ? "activation" : "session validation", PlatformApiClient.defaultOrigin().getHost());
        return CompletableFuture.supplyAsync(() -> AuthManager.L(bl, string, string2, true), G);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     * Converted monitor instructions to comments
     * Lifted jumps to return sites
     */
    private static boolean L(boolean bl, String string, String string2, boolean bl2) {
        boolean bl3;
        boolean bl4;
        AuthProtection.Lease lease;
        String string3;
        Object object;
        block48: {
            Object object2;
            block47: {
                AuthProtection.Request request;
                String string4;
                block45: {
                    block46: {
                        Object object3;
                        block44: {
                            block43: {
                                if (AuthManager.V()) break block43;
                                boolean bl5 = false;
                                Class<AuthManager> clazz = AuthManager.class;
                                // MONITORENTER : com.blacklist.auth.AuthManager.class
                                c = false;
                                // MONITOREXIT : clazz
                                return bl5;
                            }
                            String string5 = string4 = string == null ? B.load() : string;
                            if (bl || !string4.isBlank()) break block44;
                            boolean bl6 = AuthManager.Y("Enter your Blacklist license key.", false);
                            Class<AuthManager> clazz = AuthManager.class;
                            // MONITORENTER : com.blacklist.auth.AuthManager.class
                            c = false;
                            // MONITOREXIT : clazz
                            return bl6;
                        }
                        try {
                            request = AuthProtection.request(bl, string4, HwidUtil.getHwid(), string2, DeviceIdentity.shared(), Instant.now().getEpochSecond(), "");
                            object = AuthApi.post(PlatformApiClient.defaultOrigin().resolve("/api/client/" + request.operation()), request.body(), bl);
                        }
                        catch (IOException iOException) {
                            boolean bl7 = AuthManager.Y(AuthFailurePolicy.transportMessage(iOException), true);
                            Class<AuthManager> clazz = AuthManager.class;
                            // MONITORENTER : com.blacklist.auth.AuthManager.class
                            c = false;
                            // MONITOREXIT : clazz
                            return bl7;
                        }
                        if (((AuthApi.Result)object).valid()) break block45;
                        if (!((AuthApi.Result)object).transientFailure()) {
                            object3 = AuthManager.class;
                            // MONITORENTER : com.blacklist.auth.AuthManager.class
                            AuthManager.n();
                            // MONITOREXIT : object3
                        }
                        if (bl || !((AuthApi.Result)object).expired() || !bl2 || ((String)(object3 = B.sharedReplacement(string4))).isEmpty()) break block46;
                        BlacklistLog.info("Auth", "Checking a newer install token shared by another Blacklist instance", new Object[0]);
                        boolean bl8 = AuthManager.L(false, (String)object3, string2, false);
                        Class<AuthManager> clazz = AuthManager.class;
                        // MONITORENTER : com.blacklist.auth.AuthManager.class
                        c = false;
                        // MONITOREXIT : clazz
                        return bl8;
                    }
                    BlacklistLog.warn("Auth", "Loader {} refused by {} (temporary={}, expired={})", bl ? "activation" : "session validation", PlatformApiClient.defaultOrigin().getHost(), ((AuthApi.Result)object).transientFailure(), ((AuthApi.Result)object).expired());
                    boolean bl9 = AuthManager.Y(((AuthApi.Result)object).transientFailure() ? "Blacklist authentication is temporarily unavailable." : (((AuthApi.Result)object).expired() ? "This activation expired. Enter your Blacklist license key again." : "Blacklist could not authorize this install. Check your account and license key."), ((AuthApi.Result)object).transientFailure());
                    Class<AuthManager> clazz = AuthManager.class;
                    // MONITORENTER : com.blacklist.auth.AuthManager.class
                    c = false;
                    // MONITOREXIT : clazz
                    return bl9;
                }
                string3 = bl ? ((AuthApi.Result)object).token() : string4;
                try {
                    lease = AuthProtection.verify((AuthApi.Result)object, request, string3, Instant.now().getEpochSecond(), System.nanoTime());
                } catch (IOException exception) {
                    BlacklistLog.warn("Auth", "Loader signed-session verification failed ({}). Retry activation or update the loader", exception.getClass().getSimpleName());
                    c = false;
                    return AuthManager.Y("Could not verify the Blacklist session. Check the local install and retry.", false);
                }
                if (AuthManager.V()) break block47;
                boolean bl10 = false;
                Class<AuthManager> clazz = AuthManager.class;
                // MONITORENTER : com.blacklist.auth.AuthManager.class
                c = false;
                // MONITOREXIT : clazz
                return bl10;
            }
            bl4 = true;
            if (bl || !bl2) {
                object2 = B.save(string3, bl);
                bl4 = ((InstallTokens.SaveResult)object2).localFailure() == null || ((InstallTokens.SaveResult)object2).sharedFailure() == null;
            }
            object2 = AuthManager.class;
            // MONITORENTER : com.blacklist.auth.AuthManager.class
            if (!f) break block48;
            boolean bl11 = false;
            // MONITOREXIT : object2
            Class<AuthManager> clazz = AuthManager.class;
            // MONITORENTER : com.blacklist.auth.AuthManager.class
            c = false;
            // MONITOREXIT : clazz
            return bl11;
        }
        try {
            if (!bl && bl2 && Y != null) {
                bl4 = Y.saved();
            }
            if (!(Y == null || Y.active() && Y.token().equals(string3))) {
                AuthManager.n();
            }
            Y = new Session(string3, ((AuthApi.Result)object).grant(), lease, bl4, ((AuthApi.Result)object).user() == null ? "" : ((AuthApi.Result)object).user());
            s = false;
            i = System.nanoTime() + TimeUnit.MINUTES.toNanos(5L);
            o = bl4 ? "Blacklist account active." : "Account active. The install token could not be saved.";
            // MONITOREXIT : object2
            BlacklistLog.info("Auth", "Loader {} accepted; install token saved={}", bl ? "activation" : "session validation", bl4);
            if (!bl4) {
                AuthManager.h();
            }
            bl3 = true;
            Class<AuthManager> clazz = AuthManager.class;
        }
        catch (LinkageError | RuntimeException throwable) {
            boolean bl12;
            try {
                BlacklistLog.warn("Auth", "Loader signed-session verification failed ({}). Retry activation or update the loader", throwable.getClass().getSimpleName());
                bl12 = AuthManager.Y("Could not verify the Blacklist session. Check the local install and retry.", false);
                object = AuthManager.class;
            }
            catch (Throwable throwable2) {
                Class<AuthManager> clazz = AuthManager.class;
                // MONITORENTER : com.blacklist.auth.AuthManager.class
                c = false;
                // MONITOREXIT : clazz
                throw throwable2;
            }
            c = false;
            // MONITOREXIT : object
            return bl12;
        }
        // MONITORENTER : com.blacklist.auth.AuthManager.class
        c = false;
        // MONITOREXIT : clazz
        return bl3;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean V() {
        Object object = AuthManager.class;
        synchronized (AuthManager.class) {
            if (f || H != null) {
                // ** MonitorExit[var0] (shouldn't be in output)
                return false;
            }
            // ** MonitorExit[var0] (shouldn't be in output)
            String refusal = RuntimeAgents.refusal(true);
            if (refusal == null) {
                return true;
            }
            Class<AuthManager> clazz = AuthManager.class;
            synchronized (AuthManager.class) {
                if (f) {
                    // ** MonitorExit[var1_2] (shouldn't be in output)
                    return false;
                }
                H = refusal;
                o = refusal;
                AuthManager.n();
                BlacklistLog.warn("Auth", "Loader runtime refused: {}", refusal);
                // ** MonitorExit[var1_2] (shouldn't be in output)
                return false;
            }
        }
    }

    private static void h() {
        BlacklistLog.warn("Auth", "The install token could not be saved; the next start asks for the license key again", new Object[0]);
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        minecraftClient.execute(() -> SystemToast.show((ToastManager)minecraftClient.getToastManager(), (SystemToast.Type)N, (Text)Text.literal((String)"Blacklist account active"), (Text)Text.literal((String)"The install token could not be saved. Next start asks for your key.")));
    }

    private static synchronized boolean Y(String string, boolean bl) {
        if (f || H != null) {
            return false;
        }
        if (!bl) {
            AuthManager.n();
        }
        if (bl && Y == null) {
            E = false;
        }
        s = !bl;
        i = System.nanoTime() + TimeUnit.SECONDS.toNanos(30L);
        if (!o.equals(string)) {
            BlacklistLog.warn("Auth", "{} Retry {}", string, bl ? "after the connection recovers." : "from the Blacklist account screen.");
        }
        o = string;
        return false;
    }

    private static void n() {
        if (Y != null) {
            ++q;
        }
        Y = null;
    }

    static {
        i = System.nanoTime();
        Z = System.nanoTime();
        o = "Enter your Blacklist license key.";
        N = new SystemToast.Type(10000L);
    }

    private record Session(String token, String grant, AuthProtection.Lease lease, boolean saved, String user) {
        boolean active() {
            return this.lease.active(Instant.now().getEpochSecond(), System.nanoTime(), this.lease.player());
        }
    }
}

