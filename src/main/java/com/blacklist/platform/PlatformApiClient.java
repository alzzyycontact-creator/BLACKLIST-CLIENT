/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.platform;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.platform.PlatformAuth;
import com.blacklist.platform.PlatformException;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Flow;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public final class PlatformApiClient {
    private static final ExecutorService m = new ThreadPoolExecutor(2, 4, 30L, TimeUnit.SECONDS, new ArrayBlockingQueue<Runnable>(64), runnable -> {
        Thread thread = new Thread(runnable, "Blacklist-platform");
        thread.setDaemon(true);
        return thread;
    }, new ThreadPoolExecutor.AbortPolicy());
    private final URI o;
    private final Supplier<PlatformAuth> Z;
    private final Duration Q;
    private final HttpClient S;
    private final AtomicInteger W = new AtomicInteger();

    public PlatformApiClient(URI uRI, Supplier<PlatformAuth> supplier) {
        this(uRI, supplier, Duration.ofSeconds(15L));
    }

    public PlatformApiClient(URI uRI, Supplier<PlatformAuth> supplier, Duration duration) {
        this.o = PlatformApiClient.validateOrigin(uRI);
        this.Z = supplier;
        this.Q = duration;
        this.S = HttpClient.newBuilder().executor(m).connectTimeout(Duration.ofSeconds(8L)).followRedirects(HttpClient.Redirect.NEVER).build();
    }

    public static URI defaultOrigin() {
        return URI.create("https://blacklistclient.invalid");
    }

    public static URI validateOrigin(URI uRI) {
        boolean bl = List.of("localhost", "127.0.0.1", "[::1]").contains(uRI.getHost());
        if (!(uRI.getHost() != null && uRI.getUserInfo() == null && uRI.getQuery() == null && uRI.getFragment() == null && (uRI.getPath().isEmpty() || uRI.getPath().equals("/")) && ("https".equals(uRI.getScheme()) || bl && "http".equals(uRI.getScheme())))) {
            throw new IllegalArgumentException("API origin requires HTTPS (HTTP is allowed only on loopback).");
        }
        return uRI;
    }

    public CompletableFuture<JsonObject> request(String string, String string2, JsonObject jsonObject, boolean bl, String string3) {
        return this.request(string, string2, jsonObject, bl, string3, null);
    }

    public CompletableFuture<JsonObject> request(String string, String string2, JsonObject jsonObject2, boolean bl, String string3, PlatformAuth platformAuth) {
        if (this.W.incrementAndGet() > 8) {
            this.W.decrementAndGet();
            return CompletableFuture.failedFuture(new PlatformException(429, "RATE_LIMITED"));
        }
        try {
            if (!string2.startsWith("/api/") || string2.contains("..") || string2.contains("#")) {
                throw PlatformException.invalid();
            }
            byte[] byArray = jsonObject2 == null ? new byte[]{} : jsonObject2.toString().getBytes(StandardCharsets.UTF_8);
            if (byArray.length > (string2.equals("/api/reports") ? 32768 : 131072)) {
                throw new PlatformException(413, "REQUEST_TOO_LARGE");
            }
            HttpRequest.Builder builder = HttpRequest.newBuilder(this.o.resolve(string2)).timeout(this.Q).header("Accept", "application/json");
            if (bl) {
                (platformAuth == null ? this.Z.get() : platformAuth).apply(builder, string, this.o.resolve(string2), byArray);
            }
            if (string3 != null) {
                builder.header("If-Match", string3);
            }
            if (jsonObject2 != null) {
                builder.header("Content-Type", "application/json");
            }
            builder.method(string, jsonObject2 == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofByteArray(byArray));
            CompletableFuture<HttpResponse<String>> completableFuture = this.S.sendAsync(builder.build(), responseInfo -> new LimitedBody(0x800000));
            CompletableFuture<JsonObject> completableFuture2 = new CompletableFuture<JsonObject>();
            CompletableFuture.delayedExecutor(this.Q.toMillis(), TimeUnit.MILLISECONDS).execute(() -> {
                if (completableFuture2.completeExceptionally(new PlatformException(0, "TIMEOUT"))) {
                    completableFuture.cancel(true);
                }
            });
            completableFuture.whenComplete((httpResponse, throwable) -> {
                if (throwable != null) {
                    completableFuture2.completeExceptionally(PlatformApiClient.transportFailure(throwable));
                } else {
                    try {
                        completableFuture2.complete(PlatformApiClient.decode(httpResponse.statusCode(), (String)httpResponse.body()));
                    }
                    catch (RuntimeException runtimeException) {
                        completableFuture2.completeExceptionally(runtimeException);
                    }
                }
            });
            completableFuture2.whenComplete((jsonObject, throwable) -> {
                this.W.decrementAndGet();
                if (completableFuture2.isCancelled()) {
                    completableFuture.cancel(true);
                }
            });
            return completableFuture2;
        }
        catch (RuntimeException runtimeException) {
            this.W.decrementAndGet();
            return CompletableFuture.failedFuture(runtimeException instanceof PlatformException ? runtimeException : PlatformException.invalid());
        }
    }

    public CompletableFuture<JsonObject> get(String string, boolean bl) {
        return this.request("GET", string, null, bl, null);
    }

    public static PlatformException transportFailure(Throwable throwable) {
        while (throwable.getCause() != null && throwable instanceof CompletionException) {
            throwable = throwable.getCause();
        }
        if (throwable instanceof PlatformException) {
            PlatformException platformException = (PlatformException)throwable;
            return platformException;
        }
        return new PlatformException(0, throwable instanceof HttpTimeoutException ? "TIMEOUT" : "NETWORK");
    }

    public static JsonObject decode(int n, String string) {
        JsonObject jsonObject;
        try {
            jsonObject = JsonParser.parseString((String)string).getAsJsonObject();
        }
        catch (RuntimeException runtimeException) {
            throw n >= 200 && n < 300 ? PlatformException.invalid() : new PlatformException(n, "HTTP_ERROR");
        }
        if (n < 200 || n >= 300) {
            String string2 = "HTTP_ERROR";
            try {
                String string3 = jsonObject.getAsJsonObject("error").get("code").getAsString();
                if (List.of("REVISION_CONFLICT", "QUOTA_EXCEEDED", "INVALID_INPUT", "UNAUTHENTICATED", "FORBIDDEN", "RATE_LIMITED", "DISCORD_LIMIT").contains(string3)) {
                    string2 = string3;
                }
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
            throw new PlatformException(n, string2);
        }
        if (!(jsonObject.has("ok") && jsonObject.get("ok").isJsonPrimitive() && jsonObject.getAsJsonPrimitive("ok").isBoolean() && jsonObject.get("ok").getAsBoolean() && jsonObject.has("data") && jsonObject.get("data").isJsonObject())) {
            throw PlatformException.invalid();
        }
        return jsonObject.getAsJsonObject("data");
    }

    private static final class LimitedBody
    implements HttpResponse.BodySubscriber<String> {
        private final CompletableFuture<String> I = new CompletableFuture();
        private final ByteArrayOutputStream T = new ByteArrayOutputStream();
        private final int c;
        private Flow.Subscription v;

        LimitedBody(int n) {
            this.c = n;
        }

        @Override
        public CompletionStage<String> getBody() {
            return this.I;
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.v = subscription;
            subscription.request(1L);
        }

        @Override
        public void onNext(List<ByteBuffer> list) {
            for (ByteBuffer byteBuffer : list) {
                if (this.T.size() + byteBuffer.remaining() > this.c) {
                    this.v.cancel();
                    this.I.completeExceptionally(PlatformException.invalid());
                    return;
                }
                byte[] byArray = new byte[byteBuffer.remaining()];
                byteBuffer.get(byArray);
                this.T.writeBytes(byArray);
            }
            this.v.request(1L);
        }

        @Override
        public void onError(Throwable throwable) {
            this.I.completeExceptionally(throwable);
        }

        @Override
        public void onComplete() {
            this.I.complete(this.T.toString(StandardCharsets.UTF_8));
        }
    }
}

