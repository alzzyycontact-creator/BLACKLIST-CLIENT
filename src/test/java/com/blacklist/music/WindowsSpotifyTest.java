package com.blacklist.music;

import static org.junit.jupiter.api.Assertions.*;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

class WindowsSpotifyTest {
    private static final long TICKS = 10_000_000L;
    private static final long WINDOWS_EPOCH = 116_444_736_000_000_000L;

    @Test void projectsPlayingAndPausedTimelines() {
        Instant now = Instant.ofEpochSecond(1000);
        long updated = WINDOWS_EPOCH + 998 * TICKS;
        var playing = WindowsSpotify.project("player", "Title", "Artist", "Album", 200*TICKS, 30*TICKS, updated, true, now, 42);
        assertEquals(32, playing.position(), 0.0001);
        assertEquals(200, playing.duration(), 0.0001);
        assertEquals(42, playing.observedAt());
        var paused = WindowsSpotify.project("player", "Title", "Artist", "Album", 200*TICKS, 30*TICKS, updated, false, now, 42);
        assertEquals(30, paused.position(), 0.0001);
        var unknownTime = WindowsSpotify.project("player", "Title", "Artist", "Album", 200*TICKS, 30*TICKS, 0, true, now, 42);
        assertEquals(30, unknownTime.position(), 0.0001);
        assertNull(WindowsSpotify.project("player", "", "Artist", "", 0, 0, 0, false, now, 42));
    }

    @Test @EnabledOnOs(OS.WINDOWS)
    void windowsNativeSessionManagerCanBeOpenedRepeatedly() throws Exception {
        try (var reader = new WindowsSpotify()) {
            // A clean hosted runner generally has no active player. Both null and
            // a playback value are valid; native initialization must not crash.
            reader.read();
            reader.read();
        }
    }
}
