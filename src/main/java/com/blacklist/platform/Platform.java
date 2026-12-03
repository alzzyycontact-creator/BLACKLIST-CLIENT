/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 */
package com.blacklist.platform;

import com.google.gson.JsonObject;
import com.blacklist.auth.AuthManager;
import com.blacklist.platform.PlatformApiClient;
import com.blacklist.platform.PlatformException;
import com.blacklist.platform.PlatformModels;
import com.blacklist.render.BlacklistLog;
import java.net.URI;
import java.net.http.HttpRequest;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;

public final class Platform {
    public static final Platform INSTANCE = new Platform();
    public final PlatformApiClient api;
    private volatile boolean u;
    private volatile boolean S;
    private volatile boolean B;
    private volatile PlatformModels.Status k;
    private volatile long y;
    private CompletableFuture<JsonObject> R;

    public Platform() {
        this(new PlatformApiClient(PlatformApiClient.defaultOrigin(), AuthManager::platformAuth));
    }

    public Platform(PlatformApiClient platformApiClient) {
        this.api = platformApiClient;
    }

    public static void signUpdateDownload(HttpRequest.Builder builder, URI uRI) {
        if (!"https".equals(uRI.getScheme()) || !"blacklist.com".equals(uRI.getHost()) || uRI.getPort() != -1 && uRI.getPort() != 443 || uRI.getUserInfo() != null || uRI.getRawQuery() != null || uRI.getRawFragment() != null || !uRI.getRawPath().matches("/api/updates/artifacts/[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            throw new IllegalArgumentException("Update credentials require the official artifact endpoint");
        }
        builder.uri(uRI).GET();
        AuthManager.platformAuth().apply(builder, "GET", uRI, new byte[0]);
    }

    public PlatformModels.Status status() {
        return System.currentTimeMillis() - this.y < 300000L ? this.k : null;
    }

    public boolean profilesAllowed() {
        return this.B && !this.S;
    }

    public synchronized void startSession() {
        if (this.u) {
            return;
        }
        this.u = true;
        this.refreshStatus();
        this.profiles().exceptionally(throwable -> null);
    }

    public synchronized CompletableFuture<JsonObject> refreshStatus() {
        if (!(this.R == null || this.R.isDone() && System.currentTimeMillis() - this.y >= 60000L)) {
            return this.R;
        }
        this.y = System.currentTimeMillis();
        CompletableFuture<JsonObject> completableFuture = this.api.get("/api/status", false);
        this.R = completableFuture.thenApply(jsonObject -> {
            this.k = PlatformModels.status(jsonObject);
            BlacklistLog.debug("Status", "Service status received", new Object[0]);
            return jsonObject;
        });
        this.R.whenComplete((jsonObject, throwable) -> {
            if (throwable != null) {
                this.k = null;
            }
            if (this.R.isCancelled()) {
                completableFuture.cancel(true);
            }
        });
        return this.R;
    }

    public CompletableFuture<JsonObject> profiles() {
        return this.experimental("GET", "/api/profiles", null, null);
    }

    public CompletableFuture<JsonObject> experimental(String string, String string2, JsonObject jsonObject2, String string3) {
        if (this.S) {
            return CompletableFuture.failedFuture(new PlatformException(403, "FORBIDDEN"));
        }
        CompletableFuture<JsonObject> completableFuture = this.api.request(string, string2, jsonObject2, true, string3);
        CompletionStage completionStage = completableFuture.whenComplete((jsonObject, throwable) -> {
            if (throwable == null) {
                if (string2.equals("/api/profiles") && string.equals("GET")) {
                    try {
                        PlatformModels.items(jsonObject, true);
                        this.B = true;
                    }
                    catch (RuntimeException runtimeException) {
                        this.B = false;
                    }
                }
            } else if (Platform.error(throwable).status() == 403) {
                this.S = true;
                this.B = false;
            }
        });
        ((CompletableFuture)completionStage).whenComplete((arg_0, arg_1) -> Platform.N((CompletableFuture)completionStage, completableFuture, arg_0, arg_1));
        return completionStage;
    }

    public static PlatformException error(Throwable throwable) {
        PlatformException platformException;
        while ((throwable instanceof CompletionException || throwable instanceof ExecutionException) && throwable.getCause() != null) {
            throwable = throwable.getCause();
        }
        return throwable instanceof PlatformException ? (platformException = (PlatformException)throwable) : PlatformApiClient.transportFailure(throwable);
    }

    public String message(Throwable throwable) {
        PlatformException platformException = Platform.error(throwable);
        PlatformModels.Status status = this.status();
        if (status != null && status.authIssue() && (platformException.status() == 401 || platformException.status() == 503 || platformException.code().equals("NETWORK"))) {
            return platformException.getMessage() + " Blacklist authentication is currently reporting a service issue.";
        }
        return platformException.getMessage();
    }

    private static /* synthetic */ void N(CompletableFuture completableFuture, CompletableFuture completableFuture2, JsonObject jsonObject, Throwable throwable) {
        if (completableFuture.isCancelled()) {
            completableFuture2.cancel(true);
        }
    }
}

