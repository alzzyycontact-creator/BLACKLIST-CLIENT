/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 */
package com.blacklist.music;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.music.LyricsResult;
import com.blacklist.music.SpotifyPlayback;
import com.blacklist.music.TimedLyrics;
import com.blacklist.platform.ClientVersion;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

public final class LrcLibClient
implements AutoCloseable {
    private static final int K = 524288;
    private final HttpClient w = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(4L)).build();
    private final URI L;
    private static final Pattern c = Pattern.compile("(?iu)\\s*[(\\[\u3010][^)\\]\u3011]*\\b(official|video|audio|lyrics?|visuali[sz]er|m/?v|hd|hq|4k)\\b[^)\\]\u3011]*[)\\]\u3011]");

    public LrcLibClient() {
        this(URI.create("https://lrclib.net/api/get"));
    }

    LrcLibClient(URI uRI) {
        this.L = uRI;
    }

    public static URI uri(SpotifyPlayback spotifyPlayback) {
        String string = "track_name=" + LrcLibClient.v(spotifyPlayback.title()) + "&artist_name=" + LrcLibClient.v(spotifyPlayback.artist());
        if (!spotifyPlayback.album().isBlank()) {
            string = string + "&album_name=" + LrcLibClient.v(spotifyPlayback.album());
        }
        if (spotifyPlayback.duration() > 0.0) {
            string = string + "&duration=" + Math.round(spotifyPlayback.duration());
        }
        return URI.create("https://lrclib.net/api/get?" + string);
    }

    private static String v(String string) {
        return URLEncoder.encode(string, StandardCharsets.UTF_8);
    }

    public static SpotifyPlayback lookupMetadata(SpotifyPlayback spotifyPlayback) {
        String string = spotifyPlayback.artist().replaceFirst("(?iu)\\s*-\\s*topic$", "").strip();
        String string2 = c.matcher(spotifyPlayback.title()).replaceAll("").strip();
        String string3 = string + " - ";
        if (string2.length() > string3.length() && LrcLibClient.h(string2.substring(0, string3.length())).equals(LrcLibClient.h(string3))) {
            string2 = string2.substring(string3.length()).strip();
        }
        if (string2.isBlank() || string.isBlank()) {
            return spotifyPlayback;
        }
        if (string2.equals(spotifyPlayback.title()) && string.equals(spotifyPlayback.artist())) {
            return spotifyPlayback;
        }
        return new SpotifyPlayback(spotifyPlayback.id(), string2, string, spotifyPlayback.album(), spotifyPlayback.duration(), spotifyPlayback.position(), spotifyPlayback.playing(), spotifyPlayback.observedAt());
    }

    public CompletableFuture<LyricsResult> lookup(SpotifyPlayback spotifyPlayback) {
        SpotifyPlayback spotifyPlayback2 = LrcLibClient.lookupMetadata(spotifyPlayback);
        return ((CompletableFuture)this.m(URI.create(this.L.toString() + "?" + LrcLibClient.uri(spotifyPlayback2).getRawQuery())).thenCompose(httpResponse2 -> {
            LyricsResult lyricsResult = LrcLibClient.M(httpResponse2);
            if (httpResponse2.statusCode() != 404 && (httpResponse2.statusCode() != 200 || lyricsResult.timed() != null || lyricsResult.status().equals("Instrumental track"))) {
                return CompletableFuture.completedFuture(lyricsResult);
            }
            URI uRI = this.L.resolve("search?track_name=" + LrcLibClient.v(spotifyPlayback2.title()) + "&artist_name=" + LrcLibClient.v(spotifyPlayback2.artist()));
            return ((CompletableFuture)((CompletableFuture)((CompletableFuture)CompletableFuture.supplyAsync(() -> uRI, CompletableFuture.delayedExecutor(300L, TimeUnit.MILLISECONDS)).thenCompose(this::m)).thenApply(httpResponse -> httpResponse.statusCode() == 200 ? LrcLibClient.parseSearch((byte[])httpResponse.body(), spotifyPlayback2) : LrcLibClient.M(httpResponse))).exceptionally(throwable -> LyricsResult.unavailable("Lyrics lookup failed; retrying shortly", 30L))).thenApply(lyricsResult2 -> {
                LyricsResult lyricsResult3 = (LyricsResult)lyricsResult2;
                if (lyricsResult3.timed() != null || lyricsResult.plain().isEmpty()) {
                    return lyricsResult3;
                }
                boolean bl = lyricsResult3.status().equals("Lyrics lookup rate limited") || lyricsResult3.status().equals("Lyrics provider busy; retrying shortly");
                return new LyricsResult(null, lyricsResult.plain(), (String)(bl ? lyricsResult3.status() + "; showing untimed lyrics" : lyricsResult.status()), lyricsResult3.retryAfterSeconds());
            });
        })).exceptionally(throwable -> LyricsResult.unavailable("Lyrics lookup failed; retrying shortly", 30L));
    }

    private CompletableFuture<HttpResponse<byte[]>> m(URI uRI) {
        HttpRequest httpRequest = HttpRequest.newBuilder(uRI).timeout(Duration.ofSeconds(10L)).header("User-Agent", "BlacklistClient/" + ClientVersion.VERSION + " (https://blacklistclient.invalid; WorldLyrics)").GET().build();
        return this.w.sendAsync(httpRequest, responseInfo -> new LimitedBody()).orTimeout(12L, TimeUnit.SECONDS);
    }

    private static LyricsResult M(HttpResponse<byte[]> httpResponse) {
        if (httpResponse.statusCode() == 429) {
            return LyricsResult.unavailable("Lyrics lookup rate limited", LrcLibClient.retryAfter(httpResponse.headers().firstValue("Retry-After").orElse("60")));
        }
        if (httpResponse.statusCode() == 404) {
            return LyricsResult.unavailable("No lyrics found for this song", 600L);
        }
        if (httpResponse.statusCode() == 503) {
            return LyricsResult.unavailable("Lyrics provider busy; retrying shortly", LrcLibClient.retryAfter(httpResponse.headers().firstValue("Retry-After").orElse("2")));
        }
        if (httpResponse.statusCode() != 200) {
            return LyricsResult.unavailable("Lyrics provider unavailable (HTTP " + httpResponse.statusCode() + ")", 30L);
        }
        return LrcLibClient.parse(new String(httpResponse.body(), StandardCharsets.UTF_8));
    }

    public static LyricsResult parseSearch(byte[] byArray, SpotifyPlayback spotifyPlayback) {
        JsonArray jsonArray = JsonParser.parseString((String)new String(byArray, StandardCharsets.UTF_8)).getAsJsonArray();
        if (jsonArray.size() > 100) {
            return LyricsResult.unavailable("Lyrics provider returned too many matches", 30L);
        }
        LyricsResult lyricsResult = null;
        double d = Double.MAX_VALUE;
        for (JsonElement jsonElement : jsonArray) {
            if (!jsonElement.isJsonObject()) continue;
            JsonObject jsonObject = jsonElement.getAsJsonObject();
            try {
                double d2;
                double d3;
                if (!LrcLibClient.P(jsonObject, "trackName", spotifyPlayback.title()) || !LrcLibClient.P(jsonObject, "artistName", spotifyPlayback.artist()) || !Double.isFinite(d3 = jsonObject.has("duration") && !jsonObject.get("duration").isJsonNull() ? jsonObject.get("duration").getAsDouble() : 0.0) || d3 <= 0.0) continue;
                boolean bl = !spotifyPlayback.album().isBlank() && LrcLibClient.P(jsonObject, "albumName", spotifyPlayback.album());
                double d4 = d2 = spotifyPlayback.duration() > 0.0 ? Math.abs(d3 - spotifyPlayback.duration()) : 0.0;
                if (!(spotifyPlayback.duration() > 0.0) ? !bl : d2 > 2.0) continue;
                LyricsResult lyricsResult2 = LrcLibClient.parse(jsonObject.toString());
                if (lyricsResult2.timed() == null && lyricsResult2.plain().isEmpty()) continue;
                double d5 = d2 + (double)(bl ? 0 : 10);
                int n = lyricsResult2.timed() == null ? 100 : 0;
                double d6 = d5 + (double)n;
                if (!(d6 < d)) continue;
                d = d6;
                lyricsResult = lyricsResult2;
            }
            catch (RuntimeException runtimeException) {}
        }
        return lyricsResult == null ? LyricsResult.unavailable("No lyrics found for this song", 600L) : lyricsResult;
    }

    private static boolean P(JsonObject jsonObject, String string, String string2) {
        return jsonObject.has(string) && !jsonObject.get(string).isJsonNull() && LrcLibClient.h(jsonObject.get(string).getAsString()).equals(LrcLibClient.h(string2));
    }

    private static String h(String string) {
        return Normalizer.normalize(string, Normalizer.Form.NFKC).toLowerCase(Locale.ROOT).replace('\u2019', '\'').replace('\u2018', '\'').replace('\u2013', '-').replace('\u2014', '-').replaceAll("(?U)\\s+", " ").strip();
    }

    public static LyricsResult parse(String string2) {
        Object object;
        JsonObject jsonObject = JsonParser.parseString((String)string2).getAsJsonObject();
        if (jsonObject.has("instrumental") && jsonObject.get("instrumental").getAsBoolean()) {
            return LyricsResult.unavailable("Instrumental track", 600L);
        }
        if (jsonObject.has("syncedLyrics") && !jsonObject.get("syncedLyrics").isJsonNull() && !((TimedLyrics)(object = TimedLyrics.parse(jsonObject.get("syncedLyrics").getAsString()))).cues().isEmpty()) {
            return new LyricsResult((TimedLyrics)object, List.of(), "Synced lyrics", 0L);
        }
        if (jsonObject.has("plainLyrics") && !jsonObject.get("plainLyrics").isJsonNull() && !(object = jsonObject.get("plainLyrics").getAsString().lines().map(String::strip).filter(string -> !string.isBlank()).limit(512L).map(string -> string.replaceAll("[\\p{Cntrl}\u00a7]", "")).map(string -> string.codePointCount(0, string.length()) > 96 ? string.substring(0, string.offsetByCodePoints(0, 96)) : string).toList()).isEmpty()) {
            return new LyricsResult(null, (List<String>)object, "Lyrics available without timing", 0L);
        }
        return LyricsResult.unavailable("No lyrics found for this song", 600L);
    }

    public static long retryAfter(String string) {
        try {
            return Math.max(1L, Long.parseLong(string));
        }
        catch (NumberFormatException numberFormatException) {
            try {
                return Math.max(1L, Duration.between(Instant.now(), ZonedDateTime.parse(string, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant()).getSeconds());
            }
            catch (RuntimeException runtimeException) {
                return 60L;
            }
        }
    }

    @Override
    public void close() {
        this.w.shutdownNow();
    }

    private static final class LimitedBody
    implements HttpResponse.BodySubscriber<byte[]> {
        private final HttpResponse.BodySubscriber<byte[]> s = HttpResponse.BodySubscribers.ofByteArray();
        private Flow.Subscription b;
        private int K;

        private LimitedBody() {
        }

        @Override
        public CompletionStage<byte[]> getBody() {
            return this.s.getBody();
        }

        @Override
        public void onSubscribe(Flow.Subscription subscription) {
            this.b = subscription;
            this.s.onSubscribe(subscription);
        }

        @Override
        public void onNext(List<ByteBuffer> list) {
            for (ByteBuffer byteBuffer : list) {
                this.K += byteBuffer.remaining();
            }
            if (this.K > 524288) {
                this.b.cancel();
                this.s.onError(new IOException("Lyrics response too large"));
            } else {
                this.s.onNext((byte[])list);
            }
        }

        @Override
        public void onError(Throwable throwable) {
            this.s.onError(throwable);
        }

        @Override
        public void onComplete() {
            this.s.onComplete();
        }
    }
}

