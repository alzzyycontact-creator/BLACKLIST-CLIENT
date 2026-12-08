/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.sun.jna.platform.win32.Kernel32
 *  com.sun.jna.platform.win32.WinBase
 *  com.sun.jna.platform.win32.WinNT$HANDLE
 *  com.sun.jna.ptr.IntByReference
 */
package com.blacklist.discord;

import com.sun.jna.platform.win32.Kernel32;
import com.sun.jna.platform.win32.WinBase;
import com.sun.jna.platform.win32.WinNT;
import com.sun.jna.ptr.IntByReference;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.ByteChannel;

final class WindowsDiscordPipe
implements ByteChannel {
    private final WinNT.HANDLE J;
    private final IntByReference r = new IntByReference();
    private final IntByReference b = new IntByReference();
    private volatile boolean f = true;

    WindowsDiscordPipe(String string) throws IOException {
        this.J = Kernel32.INSTANCE.CreateFile(string, -1073741824, 0, null, 3, 0, null);
        if (WinBase.INVALID_HANDLE_VALUE.equals((Object)this.J)) {
            throw WindowsDiscordPipe.B("open");
        }
        if (!Kernel32.INSTANCE.SetNamedPipeHandleState(this.J, new IntByReference(1), null, null)) {
            IOException iOException = WindowsDiscordPipe.B("nonblocking mode");
            this.close();
            throw iOException;
        }
    }

    @Override
    public synchronized int read(ByteBuffer byteBuffer) throws IOException {
        if (!this.f) {
            return -1;
        }
        if (!byteBuffer.hasRemaining()) {
            return 0;
        }
        if (!Kernel32.INSTANCE.PeekNamedPipe(this.J, null, 0, null, this.r, null)) {
            throw WindowsDiscordPipe.B("peek");
        }
        int n = Math.min(byteBuffer.remaining(), this.r.getValue());
        if (n == 0) {
            return 0;
        }
        byte[] byArray = new byte[n];
        if (!Kernel32.INSTANCE.ReadFile(this.J, byArray, n, this.b, null)) {
            throw WindowsDiscordPipe.B("read");
        }
        byteBuffer.put(byArray, 0, this.b.getValue());
        return this.b.getValue();
    }

    @Override
    public synchronized int write(ByteBuffer byteBuffer) throws IOException {
        if (!this.f) {
            throw new IOException("Discord pipe closed");
        }
        byte[] byArray = new byte[byteBuffer.remaining()];
        byteBuffer.duplicate().get(byArray);
        if (!Kernel32.INSTANCE.WriteFile(this.J, byArray, byArray.length, this.b, null)) {
            throw WindowsDiscordPipe.B("write");
        }
        byteBuffer.position(byteBuffer.position() + this.b.getValue());
        return this.b.getValue();
    }

    @Override
    public boolean isOpen() {
        return this.f;
    }

    @Override
    public synchronized void close() throws IOException {
        if (!this.f) {
            return;
        }
        this.f = false;
        if (!Kernel32.INSTANCE.CloseHandle(this.J)) {
            throw WindowsDiscordPipe.B("close");
        }
    }

    private static IOException B(String string) {
        return new IOException("Discord pipe " + string + " failed (Win32 " + Kernel32.INSTANCE.GetLastError() + ")");
    }
}

