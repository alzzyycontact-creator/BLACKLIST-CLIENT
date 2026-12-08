/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.music.LyricWords
 *  com.blacklist.music.LyricWords$Word
 *  com.blacklist.music.LyricsResult
 *  com.blacklist.music.SpotifyLyricsService$State
 *  com.blacklist.music.SpotifyPlayback
 *  com.blacklist.music.TimedLyrics
 *  com.blacklist.music.TimedLyrics$Cue
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.features.render.re;
import com.blacklist.music.LyricWords;
import com.blacklist.music.LyricsResult;
import com.blacklist.music.SpotifyLyricsService;
import com.blacklist.music.SpotifyPlayback;
import com.blacklist.music.TimedLyrics;
import java.util.List;
import java.util.random.RandomGenerator;

public final class ry
implements re {
    private static final int e = 256;
    private List<String> y = List.of();
    private String B = "";
    private String j = "";
    private LyricsResult x;
    private SpotifyPlayback G;
    private String H = "";
    private int Y = -1;
    private int f = -1;
    private double A;
    private double S;
    private double r = 4.0;
    private boolean s;
    private boolean R;

    public boolean Y(SpotifyLyricsService.State state, long l5) {
        return this.S(state, l5, false, 0.0);
    }

    public boolean S(SpotifyLyricsService.State state, long l5, boolean bl, double d2) {
        boolean bl2;
        SpotifyPlayback spotifyPlayback = state.playback();
        LyricsResult lyricsResult = state.lyrics();
        boolean bl3 = bl2 = spotifyPlayback != null && l5 - spotifyPlayback.observedAt() > 4000000000L;
        if (spotifyPlayback != this.G) {
            this.G = spotifyPlayback;
            this.H = spotifyPlayback == null ? "" : spotifyPlayback.key();
        }
        String string2 = spotifyPlayback == null || bl2 ? "" : this.H;
        int n2 = -1;
        int n3 = -1;
        String string3 = "";
        double d3 = spotifyPlayback == null ? 0.0 : Math.max(0.0, spotifyPlayback.positionAt(l5) + d2);
        this.S = 0.0;
        this.r = 4.0;
        if (!string2.isEmpty() && lyricsResult != null && lyricsResult.timed() != null) {
            TimedLyrics timedLyrics = lyricsResult.timed();
            n2 = timedLyrics.indexAt(d3);
            string3 = timedLyrics.textAt(n2, d3);
            if (n2 >= 0) {
                List list;
                double d4 = ((TimedLyrics.Cue)timedLyrics.cues().get(n2)).seconds();
                double d5 = n2 + 1 < timedLyrics.cues().size() ? ((TimedLyrics.Cue)timedLyrics.cues().get(n2 + 1)).seconds() : spotifyPlayback.duration();
                this.S = Math.max(0.0, d3 - d4);
                this.r = Math.clamp(d5 - d4, 0.2, 18.0);
                if (bl && !string3.isBlank() && (n3 = Math.min(LyricWords.indexAt((List)(list = LyricWords.of((TimedLyrics.Cue)((TimedLyrics.Cue)timedLyrics.cues().get(n2)), (double)(d4 + this.r))), (double)d3), 255)) >= 0) {
                    double d6 = ((LyricWords.Word)list.get(n3)).start();
                    double d7 = n3 + 1 < list.size() ? ((LyricWords.Word)list.get(n3 + 1)).start() : d4 + this.r;
                    string3 = ((LyricWords.Word)list.get(n3)).text();
                    this.S = Math.max(0.0, d3 - d6);
                    this.r = Math.clamp(d7 - d6, 0.1, 18.0);
                }
            }
        }
        this.s = !this.B.equals(string2) || this.x != lyricsResult || this.R != bl || n2 < this.Y || n2 > this.Y + 1 || Math.abs(d3 - this.A) > 1.25;
        this.A = d3;
        if (this.B.equals(string2) && this.x == lyricsResult && this.Y == n2 && this.f == n3 && this.j.equals(string3) && this.R == bl) {
            return false;
        }
        this.B = string2;
        this.x = lyricsResult;
        this.Y = n2;
        this.f = n3;
        this.j = string3;
        this.R = bl;
        this.y = string2.isEmpty() || lyricsResult == null ? List.of() : (lyricsResult.timed() == null ? lyricsResult.plain().stream().filter(string -> !string.isBlank()).limit(1L).toList() : (string3.isBlank() ? List.of() : List.of(string3)));
        return true;
    }

    public double H() {
        return this.S;
    }

    public int f() {
        return this.f < 0 ? this.Y : this.Y * 256 + this.f;
    }

    public double O() {
        return this.r;
    }

    public boolean E() {
        return this.s;
    }

    public boolean n() {
        return this.x != null && this.x.timed() != null && !this.j.isBlank();
    }

    @Override
    public String M(double d2, RandomGenerator randomGenerator) {
        return this.y.isEmpty() ? null : this.y.get(randomGenerator.nextInt(this.y.size()));
    }

    public List<String> V() {
        return this.y;
    }

    public void clear() {
        this.y = List.of();
        this.j = "";
        this.B = "";
        this.x = null;
        this.f = -1;
        this.Y = -1;
        this.G = null;
        this.H = "";
        this.S = 0.0;
        this.A = 0.0;
        this.r = 4.0;
        this.R = false;
        this.s = false;
    }
}

