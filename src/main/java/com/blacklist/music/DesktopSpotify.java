/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import com.blacklist.music.LinuxSpotify;
import com.blacklist.music.MacSpotify;
import com.blacklist.music.MediaPlayers;
import com.blacklist.music.SpotifyPlayback;
import com.blacklist.music.WindowsSpotify;
import java.io.IOException;
import java.util.Locale;

public interface DesktopSpotify
extends AutoCloseable {
    public SpotifyPlayback read() throws IOException, InterruptedException;

    @Override
    default public void close() {
    }

    public static DesktopSpotify create() {
        return DesktopSpotify.create(MediaPlayers.spotify());
    }

    public static DesktopSpotify create(MediaPlayers mediaPlayers) {
        String string = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (string.contains("linux")) {
            return new LinuxSpotify(mediaPlayers);
        }
        if (string.contains("windows")) {
            return new WindowsSpotify(mediaPlayers);
        }
        if (string.contains("mac") || string.contains("darwin")) {
            return new MacSpotify(mediaPlayers);
        }
        return () -> {
            throw new IOException("Desktop lyrics support Windows, Linux and macOS media players");
        };
    }
}

