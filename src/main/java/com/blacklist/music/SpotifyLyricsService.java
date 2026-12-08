/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import com.blacklist.music.DesktopSpotify;
import com.blacklist.music.LrcLibClient;
import com.blacklist.music.LyricsResult;
import com.blacklist.music.MediaPlayers;
import com.blacklist.music.SpotifyPlayback;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public final class SpotifyLyricsService
implements AutoCloseable {
    private final MediaPlayers V;
    private final DesktopSpotify D;
    private final LrcLibClient r;
    private final ScheduledExecutorService w;
    private final LinkedHashMap<String, Cached> v = new LinkedHashMap(16, 0.75f, true);
    private volatile State j = new State(null, null, "Looking for Spotify desktop\u2026");
    private volatile boolean S;
    private volatile CompletableFuture<LyricsResult> T;
    private String t;
    private long Q;
    private static SpotifyLyricsService l;
    private static final Set<Object> h;

    public SpotifyLyricsService() {
        this(new MediaPlayers());
    }

    private SpotifyLyricsService(MediaPlayers mediaPlayers) {
        this(mediaPlayers, DesktopSpotify.create(mediaPlayers), new LrcLibClient(), 750L);
    }

    SpotifyLyricsService(DesktopSpotify desktopSpotify, LrcLibClient lrcLibClient, long l) {
        this(MediaPlayers.spotify(), desktopSpotify, lrcLibClient, l);
    }

    private SpotifyLyricsService(MediaPlayers mediaPlayers, DesktopSpotify desktopSpotify, LrcLibClient lrcLibClient, long l) {
        this.V = mediaPlayers;
        this.D = desktopSpotify;
        this.r = lrcLibClient;
        this.w = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "Blacklist Spotify lyrics");
            thread.setDaemon(true);
            return thread;
        });
        this.w.scheduleWithFixedDelay(this::M, 0L, l, TimeUnit.MILLISECONDS);
    }

    public State state() {
        return this.j;
    }

    public static synchronized SpotifyLyricsService acquire(Object object) {
        return SpotifyLyricsService.acquire(object, MediaPlayers.Player.SPOTIFY);
    }

    public static synchronized SpotifyLyricsService acquire(Object object, MediaPlayers.Player player) {
        if (l == null) {
            l = new SpotifyLyricsService();
        }
        h.add(object);
        SpotifyLyricsService.l.V.choose(object, player);
        return l;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void choose(Object object, MediaPlayers.Player player) {
        Class<SpotifyLyricsService> clazz = SpotifyLyricsService.class;
        synchronized (SpotifyLyricsService.class) {
            if (h.contains(object)) {
                this.V.choose(object, player);
            }
            // ** MonitorExit[var3_3] (shouldn't be in output)
            BlacklistLog.info("WorldLyrics", "Lyrics player set to {}; reading {}", player.label, this.V.describe());
            return;
        }
    }

    public static synchronized void release(Object object) {
        if (!h.remove(object)) {
            return;
        }
        if (l != null) {
            SpotifyLyricsService.l.V.release(object);
        }
        if (!h.isEmpty() || l == null) {
            return;
        }
        l.close();
        l = null;
    }

    private void M() {
        block12: {
            if (this.S) {
                return;
            }
            try {
                Object object;
                Record record;
                long l = System.nanoTime();
                if (this.T != null && this.T.isDone()) {
                    record = this.T.join();
                    long l2 = Math.min(((LyricsResult)record).retryAfterSeconds(), 31536000L);
                    long l3 = TimeUnit.SECONDS.toNanos(l2);
                    long l4 = l2 > 0L ? ThreadLocalRandom.current().nextLong(l3 / 4L + 1L) : 0L;
                    long l5 = l2 > 0L ? l + l3 + l4 : Long.MAX_VALUE;
                    this.v.put(this.t, new Cached((LyricsResult)record, l5));
                    if (this.v.size() > 16) {
                        this.v.remove(this.v.keySet().iterator().next());
                    }
                    if (((LyricsResult)record).status().startsWith("Lyrics lookup rate limited") || ((LyricsResult)record).status().startsWith("Lyrics provider busy; retrying shortly")) {
                        this.Q = l5;
                    }
                    this.T = null;
                }
                record = this.D.read();
                if (this.S) {
                    return;
                }
                if (record == null) {
                    this.Z(new State(null, null, "Play a song in " + this.V.describe()));
                    return;
                }
                String string = ((SpotifyPlayback)record).key();
                Cached cached = this.v.get(string);
                if (cached != null && cached.expires != Long.MAX_VALUE && l >= cached.expires) {
                    this.v.remove(string);
                    cached = null;
                }
                if (cached == null && this.T == null && l >= this.Q) {
                    this.t = string;
                    this.T = this.r.lookup((SpotifyPlayback)record);
                    this.Q = l + TimeUnit.SECONDS.toNanos(1L);
                }
                LyricsResult lyricsResult = cached == null ? null : cached.value;
                Object object2 = object = cached == null ? "Looking up lyrics\u2026" : lyricsResult.status();
                if (!((SpotifyPlayback)record).playing()) {
                    object = "Paused: " + (String)object;
                }
                this.Z(new State((SpotifyPlayback)record, lyricsResult, (String)object));
            }
            catch (InterruptedException interruptedException) {
                Thread.currentThread().interrupt();
            }
            catch (Exception exception) {
                if (this.S) break block12;
                this.Z(new State(null, null, exception instanceof IOException ? exception.getMessage() : "Spotify lyrics unavailable"));
            }
        }
    }

    private void Z(State state) {
        if (this.S) {
            return;
        }
        if (!this.j.status.equals(state.status)) {
            BlacklistLog.info("WorldLyrics", "{}", state.status);
        }
        this.j = state;
    }

    @Override
    public void close() {
        this.S = true;
        this.w.shutdownNow();
        CompletableFuture<LyricsResult> completableFuture = this.T;
        if (completableFuture != null) {
            completableFuture.cancel(true);
        }
        this.D.close();
        this.r.close();
        this.j = new State(null, null, "Spotify lyrics stopped");
    }

    static {
        h = Collections.newSetFromMap(new IdentityHashMap());
    }

    public record State(SpotifyPlayback playback, LyricsResult lyrics, String status) {
    }

    private record Cached(LyricsResult value, long expires) {
    }
}

