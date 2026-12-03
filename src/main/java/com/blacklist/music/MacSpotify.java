/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import com.blacklist.music.DesktopSpotify;
import com.blacklist.music.MediaPlayers;
import com.blacklist.music.SpotifyPlayback;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class MacSpotify
implements DesktopSpotify {
    private static final String f = "/usr/bin/osascript";
    static final char FIELD = '\u001f';
    private static final List<String> M = List.of("if not (running of application id \"com.spotify.client\") then return \"\"", "tell application id \"com.spotify.client\"", "set d to character id 31", "try", "set t to current track", "return (player state as text) & d & (id of t) & d & (name of t) & d & (artist of t) & d & (album of t) & d & ((duration of t) as integer) & d & ((player position * 1000) as integer)", "on error number n", "if n is -1743 or n is -1744 then error number n", "return \"\"", "end try", "end tell");
    private static final long a = 3000000000L;
    private final MediaPlayers z;
    private volatile Process D;
    private boolean N;
    private boolean v;
    private boolean C;
    private boolean A;
    private boolean w;
    private long W;
    private IOException H;

    public MacSpotify() {
        this(MediaPlayers.spotify());
    }

    public MacSpotify(MediaPlayers mediaPlayers) {
        this.z = mediaPlayers;
    }

    @Override
    public SpotifyPlayback read() throws IOException, InterruptedException {
        String string;
        if (this.I()) {
            return null;
        }
        if (!this.z.accepts("Spotify")) {
            if (!this.C) {
                BlacklistLog.info("WorldLyrics", "macOS lyrics read the Spotify desktop app only; {} is not readable", this.z.describe());
                this.C = true;
            }
            throw new IOException("On macOS, lyrics read the Spotify app; set Player to Spotify or Any Player");
        }
        this.C = false;
        if (System.nanoTime() - this.W < 0L) {
            if (this.H != null) {
                throw this.H;
            }
            return null;
        }
        this.H = null;
        if (!MacSpotify.H()) {
            if (!this.A) {
                BlacklistLog.info("WorldLyrics", "Spotify.app not found in /Applications or ~/Applications", new Object[0]);
                this.A = true;
            }
            throw new IOException("Spotify desktop app not found in Applications");
        }
        this.A = false;
        try {
            string = this.u();
        }
        catch (DeniedException deniedException) {
            this.H = deniedException;
            this.W = System.nanoTime() + 3000000000L;
            throw deniedException;
        }
        if (string == null) {
            return null;
        }
        SpotifyPlayback spotifyPlayback = MacSpotify.parse(string, System.nanoTime());
        if (string.isBlank()) {
            this.W = System.nanoTime() + 3000000000L;
        }
        if (!this.v) {
            BlacklistLog.info("WorldLyrics", "macOS Spotify reader ready through AppleScript", new Object[0]);
            this.v = true;
        }
        this.w = false;
        return spotifyPlayback;
    }

    private static boolean H() {
        String string = System.getProperty("user.home", "");
        return Files.isDirectory(Path.of("/Applications/Spotify.app", new String[0]), new LinkOption[0]) || !string.isEmpty() && Files.isDirectory(Path.of(string, "Applications", "Spotify.app"), new LinkOption[0]);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private String u() throws IOException, InterruptedException {
        Process process;
        Object object;
        Object object2;
        Object object3 = this;
        synchronized (object3) {
            if (this.N) {
                return null;
            }
            object2 = new ArrayList<String>();
            ((ArrayList)object2).add(f);
            for (String object4 : M) {
                ((ArrayList)object2).add((String)"-e");
                ((ArrayList)object2).add((String)object4);
            }
            object = new ProcessBuilder((List<String>)object2);
            ((ProcessBuilder)object).environment().put("LANG", "en_US.UTF-8");
            ((ProcessBuilder)object).environment().put("LC_ALL", "en_US.UTF-8");
            try {
                process = ((ProcessBuilder)object).start();
            }
            catch (IOException iOException) {
                throw new IOException("Cannot run osascript for Spotify lyrics", iOException);
            }
            this.D = process;
        }
        try {
            process.getOutputStream().close();
            object3 = CompletableFuture.supplyAsync(() -> MacSpotify.W(process.getInputStream()));
            object2 = CompletableFuture.supplyAsync(() -> MacSpotify.W(process.getErrorStream()));
            if (!process.waitFor(3L, TimeUnit.SECONDS)) {
                throw new IOException("Spotify AppleScript query timed out");
            }
            object = (byte[])((CompletableFuture)object3).get(1L, TimeUnit.SECONDS);
            byte[] byArray = (byte[])((CompletableFuture)object2).get(1L, TimeUnit.SECONDS);
            if (((Object)object).length > 16384) {
                throw new IOException("Spotify metadata is too large");
            }
            if (process.exitValue() == 0) {
                String string = new String((byte[])object, StandardCharsets.UTF_8).strip();
                return string;
            }
            String string = new String(byArray, StandardCharsets.UTF_8).strip();
            if (string.contains("-1743") || string.contains("-1744")) {
                if (!this.w) {
                    BlacklistLog.warn("WorldLyrics", "macOS refused Apple events to Spotify ({}); allow your launcher under System Settings > Privacy & Security > Automation > Spotify, then re-enable the lyrics module", string);
                    this.w = true;
                }
                throw new DeniedException();
            }
            if (string.contains("-600")) {
                String string2 = "";
                return string2;
            }
            try {
                BlacklistLog.once("WorldLyrics", "Spotify AppleScript query failed: " + string, null);
                throw new IOException("Spotify AppleScript query failed; retrying");
            }
            catch (ExecutionException | TimeoutException exception) {
                throw new IOException("Spotify AppleScript query failed", exception);
            }
        }
        finally {
            process.destroyForcibly();
            this.D = null;
        }
    }

    private static byte[] W(InputStream inputStream) {
        byte[] byArray;
        block8: {
            InputStream inputStream2 = inputStream;
            try {
                byArray = inputStream.readNBytes(16385);
                if (inputStream2 == null) break block8;
            }
            catch (Throwable throwable) {
                try {
                    if (inputStream2 != null) {
                        try {
                            inputStream2.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                catch (IOException iOException) {
                    return new byte[0];
                }
            }
            inputStream2.close();
        }
        return byArray;
    }

    static SpotifyPlayback parse(String string, long l) throws IOException {
        double d;
        double d2;
        if (string.isBlank()) {
            return null;
        }
        String[] stringArray = string.split(String.valueOf('\u001f'), -1);
        if (stringArray.length != 7) {
            throw new IOException("Spotify returned invalid media metadata");
        }
        String string2 = stringArray[0].strip();
        String string3 = stringArray[2].strip();
        String string4 = stringArray[3].strip();
        if (string3.isBlank() || string4.isBlank() || "stopped".equals(string2)) {
            return null;
        }
        try {
            d2 = Math.max(0.0, (double)Long.parseLong(stringArray[5].strip()) / 1000.0);
            d = Math.max(0.0, (double)Long.parseLong(stringArray[6].strip()) / 1000.0);
        }
        catch (NumberFormatException numberFormatException) {
            throw new IOException("Spotify returned an invalid timeline", numberFormatException);
        }
        if (d2 > 0.0 && d > d2 * 10.0 && d / 1000.0 <= d2 + 1.0) {
            d /= 1000.0;
        }
        if (d2 > 0.0) {
            d = Math.min(d2, d);
        }
        try {
            return new SpotifyPlayback(stringArray[1].strip(), string3, string4, stringArray[4].strip(), d2, d, "playing".equals(string2), l);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            throw new IOException("Spotify returned invalid media metadata", illegalArgumentException);
        }
    }

    private synchronized boolean I() {
        return this.N;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void close() {
        Process process;
        MacSpotify macSpotify = this;
        synchronized (macSpotify) {
            this.N = true;
            process = this.D;
        }
        if (process != null) {
            process.destroyForcibly();
        }
    }

    private static final class DeniedException
    extends IOException {
        DeniedException() {
            super("Allow your launcher to control Spotify in Privacy & Security > Automation");
        }
    }
}

