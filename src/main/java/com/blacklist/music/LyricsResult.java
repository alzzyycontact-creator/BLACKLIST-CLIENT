/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import com.blacklist.music.TimedLyrics;
import java.util.List;

public record LyricsResult(TimedLyrics timed, List<String> plain, String status, long retryAfterSeconds) {
    public LyricsResult {
        plain = List.copyOf(plain);
    }

    public static LyricsResult unavailable(String string, long l) {
        return new LyricsResult(null, List.of(), string, l);
    }
}

