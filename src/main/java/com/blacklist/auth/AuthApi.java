/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.auth;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.auth.AuthFailurePolicy;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.SocketTimeoutException;
import java.net.URI;
import java.net.UnknownHostException;
import java.net.http.HttpClient;
import java.net.http.HttpConnectTimeoutException;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.ByteBuffer;
import java.nio.channels.UnresolvedAddressException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipException;
import javax.net.ssl.SSLException;

public final class AuthApi {
    static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(8L);
    private static final HttpClient g = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).followRedirects(HttpClient.Redirect.NEVER).build();
    static final Duration DEADLINE = Duration.ofSeconds(8L);
    static final Duration PERSONALIZED_DEADLINE = Duration.ofSeconds(20L);

    private AuthApi() {
    }

    public static JsonObject request(String string, String string2, String string3, String string4) {
        JsonObject jsonObject = new JsonObject();
        if (!string2.isEmpty()) {
            jsonObject.addProperty(string, string2);
        }
        jsonObject.addProperty("hwid", string3);
        jsonObject.addProperty("mcUsername", string4);
        return jsonObject;
    }

    public static Result post(URI uRI, JsonObject jsonObject, boolean bl) throws IOException {
        return AuthApi.post(uRI, jsonObject, bl, AuthApi.personalized(jsonObject) ? PERSONALIZED_DEADLINE : DEADLINE);
    }

    static boolean personalized(JsonObject jsonObject) {
        if (!jsonObject.has("protectionVersion")) {
            return false;
        }
        int n = jsonObject.get("protectionVersion").getAsInt();
        return n == 3 || n == 4;
    }

    static Result post(URI uRI, JsonObject jsonObject, boolean bl, Duration duration) throws IOException {
        if (duration.isNegative() || duration.isZero()) {
            throw new IllegalArgumentException("Positive auth deadline required");
        }
        long l = System.nanoTime();
        HttpRequest httpRequest = HttpRequest.newBuilder(uRI).timeout(duration).header("Content-Type", "application/json").header("Accept", "application/json").header("Accept-Encoding", "gzip").POST(HttpRequest.BodyPublishers.ofString(jsonObject.toString(), StandardCharsets.UTF_8)).build();
        AuthBody authBody = new AuthBody(AuthApi.personalized(jsonObject) ? 0x3000000 : 65536);
        CompletableFuture completableFuture = g.sendAsync(httpRequest, responseInfo -> {
            authBody.encoding = responseInfo.headers().firstValue("Content-Encoding").orElse("");
            authBody.headers = true;
            return authBody;
        });
        try {
            long l2 = duration.toNanos() - (System.nanoTime() - l);
            if (l2 <= 0L) {
                throw new TimeoutException();
            }
            HttpResponse httpResponse = completableFuture.get(l2, TimeUnit.NANOSECONDS);
            return AuthApi.decode(httpResponse.statusCode(), (String)httpResponse.body(), bl);
        }
        catch (TimeoutException timeoutException) {
            String string = AuthApi.n(duration, authBody);
            authBody.B(new SocketTimeoutException(string));
            completableFuture.cancel(true);
            throw new SocketTimeoutException(string);
        }
        catch (InterruptedException interruptedException) {
            authBody.B(new InterruptedIOException("Authentication exchange interrupted"));
            completableFuture.cancel(true);
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Authentication exchange interrupted");
        }
        catch (ExecutionException executionException) {
            Throwable throwable;
            Throwable throwable2 = executionException.getCause();
            if (throwable2 instanceof HttpConnectTimeoutException) {
                throw new HttpConnectTimeoutException("No connection to the auth server within " + CONNECT_TIMEOUT.toSeconds() + " s");
            }
            if (throwable2 instanceof HttpTimeoutException) {
                throw new SocketTimeoutException(AuthApi.n(duration, authBody));
            }
            for (throwable = throwable2; throwable != null; throwable = throwable.getCause()) {
                if (throwable instanceof UnknownHostException) {
                    UnknownHostException unknownHostException = (UnknownHostException)throwable;
                    throw unknownHostException;
                }
                if (throwable instanceof UnresolvedAddressException) {
                    UnknownHostException unknownHostException = new UnknownHostException(uRI.getHost());
                    unknownHostException.initCause(throwable2);
                    throw unknownHostException;
                }
                if (!(throwable instanceof SSLException)) continue;
                SSLException sSLException = (SSLException)throwable;
                throw sSLException;
            }
            if (throwable2 instanceof IOException) {
                throwable = (IOException)throwable2;
                throw throwable;
            }
            throw new IOException("Authentication transport failed", throwable2);
        }
    }

    private static String n(Duration duration, AuthBody authBody) {
        return "Authentication exchange deadline exceeded after " + duration.toSeconds() + " s, " + (String)(authBody.headers ? "body " + authBody.received / 1024L + " KiB received" : "no response headers");
    }

    static String decodeBody(byte[] byArray, String string, int n) throws IOException {
        byte[] byArray2;
        String string2 = string.trim();
        if (string2.isEmpty() || string2.equalsIgnoreCase("identity")) {
            return new String(byArray, StandardCharsets.UTF_8);
        }
        if (!string2.equalsIgnoreCase("gzip")) {
            throw new IOException("Unsupported authentication response encoding");
        }
        try (GZIPInputStream gZIPInputStream = new GZIPInputStream(new ByteArrayInputStream(byArray));){
            byArray2 = gZIPInputStream.readNBytes(n + 1);
        }
        catch (EOFException | ZipException iOException) {
            throw new IOException("Invalid compressed authentication response", iOException);
        }
        if (byArray2.length > n) {
            throw new IOException("Authentication response exceeds size limit");
        }
        return new String(byArray2, StandardCharsets.UTF_8);
    }

    public static Result decode(int n, String string, boolean bl) {
        if (n >= 500 || n == 429 || n >= 300 && n < 400) {
            return new Result(false, "", "", AuthFailurePolicy.httpMessage(n), false, "", n >= 500 || n == 429);
        }
        try {
            boolean bl2;
            JsonObject jsonObject = JsonParser.parseString((String)string).getAsJsonObject();
            boolean bl3 = bl2 = n == 200 && jsonObject.has("valid") && jsonObject.get("valid").isJsonPrimitive() && jsonObject.getAsJsonPrimitive("valid").isBoolean() && jsonObject.get("valid").getAsBoolean();
            if (!bl2) {
                String string2 = AuthApi.N(jsonObject, "error");
                return new Result(false, "", "", string2.isBlank() ? AuthFailurePolicy.httpMessage(n) : string2, jsonObject.has("expired") && jsonObject.get("expired").getAsBoolean());
            }
            String string3 = AuthApi.N(jsonObject, "token");
            if (bl && !string3.matches("[a-f0-9]{64}")) {
                return new Result(false, "", "", "Invalid activation response; missing install token", false);
            }
            return new Result(true, AuthApi.N(jsonObject, "user"), string3, "", false, AuthApi.N(jsonObject, "grant"), false, AuthApi.N(jsonObject, "bodies"));
        }
        catch (RuntimeException runtimeException) {
            return new Result(false, "", "", n == 200 ? "Invalid auth server response" : AuthFailurePolicy.httpMessage(n), false);
        }
    }

    private static String N(JsonObject jsonObject, String string) {
        return jsonObject.has(string) && !jsonObject.get(string).isJsonNull() ? jsonObject.get(string).getAsString() : "";
    }

    public record Result(boolean valid, String user, String token, String error, boolean expired, String grant, boolean transientFailure, String bodies) {
        public Result(boolean bl, String string, String string2, String string3, boolean bl2, String string4, boolean bl3) {
            this(bl, string, string2, string3, bl2, string4, bl3, "");
        }

        public Result(boolean bl, String string, String string2, String string3, boolean bl2) {
            this(bl, string, string2, string3, bl2, "", false);
        }
    }

    private static final class AuthBody
    implements HttpResponse.BodySubscriber<String> {
        private final CompletableFuture<String> p = new CompletableFuture();
        private final ByteArrayOutputStream G = new ByteArrayOutputStream();
        private volatile Flow.Subscription l;
        private volatile boolean d;
        volatile boolean headers;
        volatile long received;
        volatile String encoding = "";
        private final int O;

        AuthBody(int n) {
            this.O = n;
        }

        @Override
        public CompletionStage<String> getBody() {
            return this.p;
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.l = subscription;
            if (this.d) {
                subscription.cancel();
            } else {
                subscription.request(1L);
            }
        }

        private void B(IOException iOException) {
            this.d = true;
            Flow.Subscription subscription = this.l;
            if (subscription != null) {
                subscription.cancel();
            }
            this.p.completeExceptionally(iOException);
        }

        @Override
        public void onNext(List<ByteBuffer> list) {
            if (this.d) {
                return;
            }
            for (ByteBuffer byteBuffer : list) {
                if (this.G.size() + byteBuffer.remaining() > this.O) {
                    this.B(new IOException("Authentication response exceeds size limit"));
                    return;
                }
                byte[] byArray = new byte[byteBuffer.remaining()];
                byteBuffer.get(byArray);
                this.G.writeBytes(byArray);
                this.received = this.G.size();
            }
            if (!this.d) {
                this.l.request(1L);
            }
        }

        @Override
        public void onError(Throwable throwable) {
            this.p.completeExceptionally(throwable);
        }

        @Override
        public void onComplete() {
            try {
                this.p.complete(AuthApi.decodeBody(this.G.toByteArray(), this.encoding, this.O));
            }
            catch (IOException iOException) {
                this.p.completeExceptionally(iOException);
            }
        }
    }
}

