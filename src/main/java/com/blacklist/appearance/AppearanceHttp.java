/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.appearance;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;

public final class AppearanceHttp {
    private static final HttpClient W = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5L)).followRedirects(HttpClient.Redirect.NEVER).build();

    public static byte[] getBytes(String string, int n) throws Exception {
        return AppearanceHttp.getBytes(string, n, "application/json");
    }

    public static byte[] getBytes(String string, int n, String string2) throws Exception {
        URI uRI = URI.create(string);
        if (!uRI.getScheme().equals("https")) {
            throw new IllegalArgumentException("HTTPS required");
        }
        HttpRequest httpRequest = HttpRequest.newBuilder(uRI).timeout(Duration.ofSeconds(8L)).header("Accept", string2).GET().build();
        HttpResponse httpResponse = W.send(httpRequest, responseInfo -> new BoundedBody(n));
        if (httpResponse.statusCode() != 200 && httpResponse.statusCode() != 204) {
            throw new IOException("HTTP " + httpResponse.statusCode());
        }
        return (byte[])httpResponse.body();
    }

    public static JsonObject getJson(String string, int n) throws Exception {
        return JsonParser.parseString((String)new String(AppearanceHttp.getBytes(string, n), StandardCharsets.UTF_8)).getAsJsonObject();
    }

    private AppearanceHttp() {
    }

    private static final class BoundedBody
    implements HttpResponse.BodySubscriber<byte[]> {
        private final int s;
        private final ByteArrayOutputStream h = new ByteArrayOutputStream();
        private final CompletableFuture<byte[]> F = new CompletableFuture();
        private Flow.Subscription t;

        BoundedBody(int n) {
            this.s = n;
        }

        @Override
        public CompletionStage<byte[]> getBody() {
            return this.F;
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.t = subscription;
            subscription.request(1L);
        }

        @Override
        public void onNext(List<ByteBuffer> list) {
            for (ByteBuffer byteBuffer : list) {
                if (byteBuffer.remaining() > this.s - this.h.size()) {
                    this.t.cancel();
                    this.F.completeExceptionally(new IOException("Response exceeds limit"));
                    return;
                }
                byte[] byArray = new byte[byteBuffer.remaining()];
                byteBuffer.get(byArray);
                this.h.writeBytes(byArray);
            }
            this.t.request(1L);
        }

        @Override
        public void onError(Throwable throwable) {
            this.F.completeExceptionally(throwable);
        }

        @Override
        public void onComplete() {
            this.F.complete(this.h.toByteArray());
        }
    }
}

