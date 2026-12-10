/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.Platform
 */
package com.blacklist.render.streamproof;

import com.blacklist.render.streamproof.CaptureExcludedWindow;
import com.blacklist.render.streamproof.X11OverlayWindow;
import com.sun.jna.Platform;
import java.nio.ByteBuffer;

interface OverlayWindow {
    public boolean excludedFromDisplayCapture();

    public String failure();

    public long presentedSequence();

    public void place(boolean var1, long var2, int var4, int var5);

    public void submit(long var1, int var3, int var4, ByteBuffer var5);

    public void close();

    public String describe();

    public String limitedNotice();

    public static OverlayWindow create(long l) {
        if (Platform.isWindows()) {
            return CaptureExcludedWindow.create(l);
        }
        if (Platform.isLinux()) {
            return X11OverlayWindow.create(l);
        }
        throw new UnsupportedPlatformException("Stream Proof works on Windows and Linux");
    }

    public static final class UnsupportedPlatformException
    extends RuntimeException {
        UnsupportedPlatformException(String string) {
            super(string);
        }
    }
}

