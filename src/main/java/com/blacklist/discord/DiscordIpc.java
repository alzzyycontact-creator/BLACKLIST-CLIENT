/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.discord;

import com.blacklist.discord.WindowsDiscordPipe;
import java.io.EOFException;
import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.StandardProtocolFamily;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.ByteChannel;
import java.nio.channels.SocketChannel;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;

final class DiscordIpc {
    static final int MAX_FRAME = 65536;

    static List<String> endpoints(String string, Map<String, String> map) {
        ArrayList<Object> arrayList = new ArrayList<Object>();
        if (string.toLowerCase(Locale.ROOT).startsWith("windows")) {
            for (int i = 0; i < 10; ++i) {
                arrayList.add("\\\\?\\pipe\\discord-ipc-" + i);
            }
        } else {
            LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
            for (String string2 : List.of("XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP")) {
                String string3 = map.get(string2);
                if (string3 == null || string3.isBlank()) continue;
                linkedHashSet.add(string3);
            }
            linkedHashSet.add("/tmp");
            for (String string2 : linkedHashSet) {
                for (String string4 : List.of("", "app/com.discordapp.Discord", "snap.discord")) {
                    for (int i = 0; i < 10; ++i) {
                        arrayList.add(Path.of(string2, new String[0]).resolve(string4).resolve("discord-ipc-" + i).toString());
                    }
                }
            }
        }
        return List.copyOf(arrayList);
    }

    static ByteChannel open(String string) throws IOException {
        if (string.startsWith("\\\\?\\pipe\\")) {
            return new WindowsDiscordPipe(string);
        }
        SocketChannel socketChannel = SocketChannel.open(StandardProtocolFamily.UNIX);
        try {
            socketChannel.configureBlocking(false);
            socketChannel.connect(UnixDomainSocketAddress.of(string));
            long l = System.nanoTime() + TimeUnit.SECONDS.toNanos(1L);
            while (!socketChannel.finishConnect()) {
                if (System.nanoTime() >= l) {
                    throw new IOException("Discord socket connect timed out");
                }
                DiscordIpc.V();
            }
            socketChannel.configureBlocking(true);
            return socketChannel;
        }
        catch (IOException | RuntimeException exception) {
            socketChannel.close();
            throw exception;
        }
    }

    static void write(ByteChannel byteChannel, int n, byte[] byArray) throws IOException {
        if (byArray.length > 65536) {
            throw new IOException("Oversized Discord IPC frame");
        }
        ByteBuffer byteBuffer = ByteBuffer.allocate(8 + byArray.length).order(ByteOrder.LITTLE_ENDIAN);
        byteBuffer.putInt(n).putInt(byArray.length).put(byArray).flip();
        while (byteBuffer.hasRemaining()) {
            if (byteChannel.write(byteBuffer) != 0) continue;
            DiscordIpc.V();
        }
    }

    static Frame read(ByteChannel byteChannel) throws IOException {
        ByteBuffer byteBuffer = ByteBuffer.allocate(8).order(ByteOrder.LITTLE_ENDIAN);
        DiscordIpc.y(byteChannel, byteBuffer);
        byteBuffer.flip();
        int n = byteBuffer.getInt();
        int n2 = byteBuffer.getInt();
        if (n < 0 || n > 4 || n2 < 0 || n2 > 65536) {
            throw new IOException("Invalid Discord IPC frame header");
        }
        ByteBuffer byteBuffer2 = ByteBuffer.allocate(n2);
        DiscordIpc.y(byteChannel, byteBuffer2);
        return new Frame(n, byteBuffer2.array());
    }

    private static void y(ByteChannel byteChannel, ByteBuffer byteBuffer) throws IOException {
        while (byteBuffer.hasRemaining()) {
            int n = byteChannel.read(byteBuffer);
            if (n < 0) {
                throw new EOFException("Discord IPC closed");
            }
            if (n != 0) continue;
            DiscordIpc.V();
        }
    }

    private static void V() throws InterruptedIOException {
        try {
            Thread.sleep(25L);
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new InterruptedIOException("Discord IPC interrupted");
        }
    }

    private DiscordIpc() {
    }

    record Frame(int opcode, byte[] data) {
    }
}

