package com.blacklist.music;

import java.util.List;

public record LyricsResult(TimedLyrics timed, List<String> plain, String status, long retryAfterSeconds) {
    public LyricsResult {
        plain = List.copyOf(plain);
    }

    public static LyricsResult unavailable(String string, long l) {
        return new LyricsResult(null, List.of(), string, l);
    }
}

