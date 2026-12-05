/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Function
 *  com.sun.jna.Memory
 *  com.sun.jna.Native
 *  com.sun.jna.NativeLibrary
 *  com.sun.jna.Pointer
 *  com.sun.jna.platform.win32.Guid$GUID
 *  com.sun.jna.ptr.IntByReference
 *  com.sun.jna.ptr.LongByReference
 *  com.sun.jna.ptr.PointerByReference
 */
package com.blacklist.music;

import com.blacklist.music.DesktopSpotify;
import com.blacklist.music.MediaPlayers;
import com.blacklist.music.SpotifyPlayback;
import com.sun.jna.Function;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.NativeLibrary;
import com.sun.jna.Pointer;
import com.sun.jna.platform.win32.Guid;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.ptr.PointerByReference;
import java.io.IOException;
import java.time.Instant;
import java.util.Locale;

public final class WindowsSpotify
implements DesktopSpotify {
    private static final String L = "Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager";
    private static final String p = "2050C4EE-11A0-57DE-AED7-C97C70338245";
    private static final String E = "00000036-0000-0000-C000-000000000046";
    private static final long C = 4000000000L;
    private volatile boolean r;
    private boolean n;
    private final MediaPlayers J;

    public WindowsSpotify() {
        this(MediaPlayers.spotify());
    }

    public WindowsSpotify(MediaPlayers mediaPlayers) {
        this.J = mediaPlayers;
    }

    /** Read Windows' own media sessions on the worker thread; no credentials are needed. */
    @Override
    public synchronized SpotifyPlayback read() throws IOException, InterruptedException {
        G();
        // Every successful RoInitialize, including S_FALSE, must be balanced on this thread.
        int result = Api.function("RoInitialize").invokeInt(new Object[]{1});
        check(result, "initialize Windows media");
        try {
            long deadline = System.nanoTime() + C;
            try (Com factory = F();
                 Com manager = await(factory.object(6, "request media session manager"), deadline);
                 Com sessions = manager.object(7, "list media sessions")) {
                G();
                try (Com session = U(sessions)) {
                    if (session == null) return null;
                    String id = session.string(6, 1024).strip();
                    try (Com media = await(session.object(7, "request media properties"), deadline);
                         Com timeline = session.object(8, "read timeline");
                         Com playback = session.object(9, "read playback status")) {
                        String title = media.string(6, 512).strip();
                        String artist = media.string(9, 512).strip();
                        String album = media.string(10, 512).strip();
                        long start = timeline.longValue(6);
                        long end = timeline.longValue(7);
                        long position = timeline.longValue(10);
                        long updated = timeline.longValue(11);
                        boolean playing = playback.intValue(7) == 4;
                        G();
                        return project(id, title, artist, album,
                                Math.max(0L, end - start), Math.max(0L, position - start),
                                updated, playing, Instant.now(), System.nanoTime());
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            throw new IOException("Windows media returned invalid metadata", e);
        } finally {
            Api.function("RoUninitialize").invokeVoid(new Object[0]);
        }
    }

    private void G() throws IOException, InterruptedException {
        if (Thread.currentThread().isInterrupted()) {
            throw new InterruptedException("Spotify reader interrupted");
        }
        if (this.r) {
            throw new IOException("Windows Spotify reader stopped");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Com F() throws IOException {
        PointerByReference pointerByReference = new PointerByReference();
        Guid.GUID gUID = new Guid.GUID(p);
        gUID.write();
        try (Memory memory = new Memory(((long)L.length() + 1L) * 2L);){
            Com com;
            memory.setWideString(0L, L);
            PointerByReference pointerByReference2 = new PointerByReference();
            WindowsSpotify.check(Api.function("WindowsCreateString").invokeInt(new Object[]{memory, L.length(), pointerByReference2}), "create media class name");
            try {
                WindowsSpotify.check(Api.function("RoGetActivationFactory").invokeInt(new Object[]{pointerByReference2.getValue(), gUID.getPointer(), pointerByReference}), "activate media sessions");
                com = new Com(pointerByReference.getValue());
            }
            catch (Throwable throwable) {
                Api.function("WindowsDeleteString").invokeInt(new Object[]{pointerByReference2.getValue()});
                throw throwable;
            }
            Api.function("WindowsDeleteString").invokeInt(new Object[]{pointerByReference2.getValue()});
            return com;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Com U(Com com) throws IOException, InterruptedException {
        Com com2 = null;
        try {
            Com com3;
            int n = com.intValue(7);
            if (n < 0 || n > 256) {
                throw new IOException("Too many Windows media sessions");
            }
            for (int i = 0; i < n; ++i) {
                this.G();
                com3 = com.object(6, "read media session", i);
                try {
                    boolean bl;
                    if (!this.J.accepts(com3.string(6, 1024))) continue;
                    try (Com com4 = com3.object(9, "read media playback", new Object[0]);){
                        bl = com4.intValue(7) == 4;
                    }
                    if (com2 != null && !bl) continue;
                    if (com2 != null) {
                        com2.close();
                    }
                    com2 = com3;
                    com3 = null;
                    if (!bl) continue;
                    break;
                }
                finally {
                    if (com3 != null) {
                        com3.close();
                    }
                }
            }
            Com com5 = com2;
            com2 = null;
            com3 = com5;
            return com3;
        } finally {
            if (com2 != null) com2.close();
        }
    }

    Com await(Com com, long l) throws IOException, InterruptedException {
        try (Com com2 = com;
             Com com3 = com.query(E);){
            boolean bl = false;
            try {
                while (true) {
                    this.G();
                    int n = com3.intValue(7);
                    boolean bl2 = bl = n != 0;
                    if (n == 1) {
                        Com com4 = com.object(8, "complete media request", new Object[0]);
                        return com4;
                    }
                    if (n == 2) {
                        throw new IOException("Windows Spotify media request cancelled");
                    }
                    if (n == 3) {
                        int n2 = com3.intValue(8);
                        throw new IOException("Windows Spotify media request failed (" + WindowsSpotify.d(n2) + ")");
                    }
                    if (n != 0) {
                        throw new IOException("Invalid Windows media request state");
                    }
                    if (System.nanoTime() - l >= 0L) {
                        throw new IOException("Windows Spotify media request timed out; re-enable WorldLyrics to retry");
                    }
                    Thread.sleep(10L);
                }
            }
            finally {
                if (!bl) {
                    com3.call(9, new Object[0]);
                }
                if (bl || com3.intValue(7) != 0) {
                    com3.call(10, new Object[0]);
                }
            }
        }
    }

    static SpotifyPlayback project(String string, String string2, String string3, String string4, long l, long l2, long l3, boolean bl, Instant instant, long l4) {
        if (string2.isBlank() || string3.isBlank()) {
            return null;
        }
        double d = Math.max(0.0, (double)l / 1.0E7);
        double d2 = (double)l2 / 1.0E7;
        if (bl && l3 > 0L) {
            double d3 = (double)instant.getEpochSecond() + (double)instant.getNano() / 1.0E9;
            d2 += Math.max(0.0, d3 - ((double)l3 / 1.0E7 - 1.16444736E10));
        }
        d2 = Math.max(0.0, d > 0.0 ? Math.min(d, d2) : d2);
        return new SpotifyPlayback(string, string2, string3, string4, d, d2, bl, l4);
    }

    @Override
    public void close() {
        this.r = true;
    }

    private static String d(int n) {
        return String.format(Locale.ROOT, "0x%08X", n);
    }

    static void check(int n, String string) throws IOException {
        if (n < 0) {
            throw new IOException("Windows Spotify: " + string + " failed (" + WindowsSpotify.d(n) + "); re-enable WorldLyrics to retry");
        }
    }

    private static final class Api {
        private static final NativeLibrary l = NativeLibrary.getInstance((String)"combase");

        private Api() {
        }

        static Function function(String string) {
            return l.getFunction(string, 63);
        }
    }

    static final class Com
    implements AutoCloseable {
        private Pointer S;

        Com(Pointer pointer) throws IOException {
            if (pointer == null) {
                throw new IOException("Windows media API returned a missing interface");
            }
            this.S = pointer;
        }

        int call(int n, Object ... objectArray) {
            if (this.S == null) {
                throw new IllegalStateException("Released Windows media interface");
            }
            Object[] objectArray2 = new Object[objectArray.length + 1];
            objectArray2[0] = this.S;
            System.arraycopy(objectArray, 0, objectArray2, 1, objectArray.length);
            Pointer pointer = this.S.getPointer(0L).getPointer((long)n * (long)Native.POINTER_SIZE);
            return Function.getFunction((Pointer)pointer, (int)63).invokeInt(objectArray2);
        }

        Com object(int n, String string, Object ... objectArray) throws IOException {
            PointerByReference pointerByReference = new PointerByReference();
            Object[] objectArray2 = new Object[objectArray.length + 1];
            System.arraycopy(objectArray, 0, objectArray2, 0, objectArray.length);
            objectArray2[objectArray.length] = pointerByReference;
            WindowsSpotify.check(this.call(n, objectArray2), string);
            return new Com(pointerByReference.getValue());
        }

        Com query(String string) throws IOException {
            Guid.GUID gUID = new Guid.GUID(string);
            gUID.write();
            return this.object(0, "query media request status", gUID.getPointer());
        }

        int intValue(int n) throws IOException {
            IntByReference intByReference = new IntByReference();
            WindowsSpotify.check(this.call(n, intByReference), "read media value");
            return intByReference.getValue();
        }

        long longValue(int n) throws IOException {
            LongByReference longByReference = new LongByReference();
            WindowsSpotify.check(this.call(n, longByReference), "read media time");
            return longByReference.getValue();
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        String string(int n, int limit) throws IOException {
            PointerByReference ref = new PointerByReference();
            WindowsSpotify.check(this.call(n, ref), "read media text");
            Pointer handle = ref.getValue();
            if (handle == null) return ""; // Windows represents an empty HSTRING as null.
            try {
                IntByReference length = new IntByReference();
                Pointer data = Api.function("WindowsGetStringRawBuffer").invokePointer(new Object[]{handle, length});
                int size = length.getValue();
                if (size < 0 || size > limit) throw new IOException("Oversized Windows media metadata");
                if (size == 0) return "";
                if (data == null) throw new IOException("Missing Windows media text buffer");
                return new String(data.getCharArray(0L, size));
            } finally {
                Api.function("WindowsDeleteString").invokeInt(new Object[]{handle});
            }
        }

        @Override
        public void close() {
            if (this.S != null) {
                this.call(2, new Object[0]);
                this.S = null;
            }
        }
    }
}

