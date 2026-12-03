/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.music;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.CancelledKeyException;
import java.nio.channels.ClosedSelectorException;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

public final class SessionBus
implements AutoCloseable {
    static final int MAX_MESSAGE = 0x100000;
    private static final int m = 32;
    private static final int H = 65536;
    private final SocketChannel N;
    private final Selector f;
    private int t;
    private volatile boolean y;

    SessionBus(SocketChannel socketChannel, String string, long l) throws IOException, InterruptedException {
        this.N = socketChannel;
        socketChannel.configureBlocking(false);
        this.f = Selector.open();
        try {
            socketChannel.register(this.f, 0);
            this.M(string, l);
            if (this.call("org.freedesktop.DBus", "/org/freedesktop/DBus", "org.freedesktop.DBus", "Hello", l, new String[0]) == null) {
                throw new IOException("D-Bus session refused Hello");
            }
        }
        catch (IOException | InterruptedException | RuntimeException exception) {
            this.f.close();
            throw exception;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static SessionBus open(long l) throws IOException, InterruptedException {
        String string = SessionBus.a();
        IOException iOException = null;
        for (String string2 : SessionBus.addresses(System.getenv("DBUS_SESSION_BUS_ADDRESS"), System.getenv("XDG_RUNTIME_DIR"), string)) {
            if (!Files.exists(Path.of(string2, new String[0]), new LinkOption[0])) continue;
            SocketChannel socketChannel = null;
            try {
                socketChannel = SocketChannel.open(UnixDomainSocketAddress.of(string2));
                SessionBus sessionBus = new SessionBus(socketChannel, string, l);
                socketChannel = null;
                SessionBus sessionBus2 = sessionBus;
                return sessionBus2;
            }
            catch (IOException iOException2) {
                iOException = iOException2;
            }
            finally {
                if (socketChannel == null) continue;
                socketChannel.close();
            }
        }
        throw iOException != null ? iOException : new IOException("No D-Bus session socket found");
    }

    static List<String> addresses(String string, String string2, String string3) {
        LinkedHashSet<Object> linkedHashSet = new LinkedHashSet<Object>();
        if (string != null) {
            for (String string4 : string.split(";")) {
                int n = string4.indexOf(58);
                if (n < 0 || !string4.substring(0, n).equals("unix")) continue;
                for (String string5 : string4.substring(n + 1).split(",")) {
                    String string6;
                    if (!string5.startsWith("path=") || (string6 = SessionBus.S(string5.substring(5))) == null || string6.isEmpty()) continue;
                    linkedHashSet.add(string6);
                }
            }
        }
        if (string2 != null && string2.startsWith("/")) {
            linkedHashSet.add(string2.replaceAll("/+$", "") + "/bus");
        }
        if (string3 != null && string3.matches("\\d{1,10}")) {
            linkedHashSet.add("/run/user/" + string3 + "/bus");
        }
        return List.copyOf(linkedHashSet);
    }

    private static String S(String string) {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        for (int i = 0; i < string.length(); ++i) {
            char c = string.charAt(i);
            if (c != '%') {
                byteArrayOutputStream.write(c);
                continue;
            }
            if (i + 2 >= string.length()) {
                return null;
            }
            int n = Character.digit(string.charAt(i + 1), 16);
            int n2 = Character.digit(string.charAt(i + 2), 16);
            if (n < 0 || n2 < 0) {
                return null;
            }
            byteArrayOutputStream.write(n << 4 | n2);
            i += 2;
        }
        return byteArrayOutputStream.toString(StandardCharsets.UTF_8);
    }

    private static String a() throws IOException {
        try {
            return String.valueOf(Files.getAttribute(Path.of("/proc/self", new String[0]), "unix:uid", new LinkOption[0]));
        }
        catch (IllegalArgumentException | UnsupportedOperationException runtimeException) {
            throw new IOException("Cannot determine the Linux user for D-Bus", runtimeException);
        }
    }

    private void M(String string, long l) throws IOException, InterruptedException {
        StringBuilder stringBuilder = new StringBuilder();
        for (byte by : string.getBytes(StandardCharsets.US_ASCII)) {
            stringBuilder.append(String.format(Locale.ROOT, "%02x", by));
        }
        this.c(ByteBuffer.wrap(("\u0000AUTH EXTERNAL " + String.valueOf(stringBuilder) + "\r\n").getBytes(StandardCharsets.US_ASCII)), l);
        if (!this.I(l).startsWith("OK ")) {
            throw new IOException("D-Bus session rejected authentication");
        }
        this.c(ByteBuffer.wrap("BEGIN\r\n".getBytes(StandardCharsets.US_ASCII)), l);
    }

    private String I(long l) throws IOException, InterruptedException {
        StringBuilder stringBuilder = new StringBuilder();
        ByteBuffer byteBuffer = ByteBuffer.allocate(1);
        while (stringBuilder.length() < 512) {
            this.p(byteBuffer.clear(), l);
            char c = (char)(byteBuffer.get(0) & 0xFF);
            if (c == '\n') {
                return stringBuilder.toString().strip();
            }
            stringBuilder.append(c);
        }
        throw new IOException("Oversized D-Bus authentication reply");
    }

    public List<Object> call(String string, String string2, String string3, String string4, long l, String ... stringArray) throws IOException, InterruptedException {
        Reader reader;
        int n = this.t = this.t == Integer.MAX_VALUE ? 1 : this.t + 1;
        this.c(SessionBus.encode(n, string, string2, string3, string4, stringArray), l);
        do {
            if (System.nanoTime() - l >= 0L) {
                throw new IOException("D-Bus request timed out");
            }
            reader = new Reader(this.k(l));
        } while (reader.replySerial != (long)n || reader.type != 2 && reader.type != 3);
        return reader.type == 3 ? null : reader.body();
    }

    static ByteBuffer encode(int n, String string, String string2, String string3, String string4, String ... stringArray) {
        ByteBuffer byteBuffer = ByteBuffer.allocate(4096).order(ByteOrder.LITTLE_ENDIAN);
        byteBuffer.put((byte)108).put((byte)1).put((byte)0).put((byte)1).putInt(0).putInt(n).putInt(0);
        SessionBus.W(byteBuffer, 1, "o", string2);
        SessionBus.W(byteBuffer, 6, "s", string);
        SessionBus.W(byteBuffer, 2, "s", string3);
        SessionBus.W(byteBuffer, 3, "s", string4);
        if (stringArray.length > 0) {
            SessionBus.W(byteBuffer, 8, "g", "s".repeat(stringArray.length));
        }
        byteBuffer.putInt(12, byteBuffer.position() - 16);
        SessionBus.r(byteBuffer, 8);
        int n2 = byteBuffer.position();
        for (String string5 : stringArray) {
            SessionBus.j(byteBuffer, string5);
        }
        byteBuffer.putInt(4, byteBuffer.position() - n2);
        return byteBuffer.flip();
    }

    private static void W(ByteBuffer byteBuffer, int n, String string, String string2) {
        SessionBus.r(byteBuffer, 8);
        byteBuffer.put((byte)n);
        SessionBus.s(byteBuffer, string);
        if (string.equals("g")) {
            SessionBus.s(byteBuffer, string2);
        } else {
            SessionBus.j(byteBuffer, string2);
        }
    }

    private static void r(ByteBuffer byteBuffer, int n) {
        while (byteBuffer.position() % n != 0) {
            byteBuffer.put((byte)0);
        }
    }

    private static void j(ByteBuffer byteBuffer, String string) {
        byte[] byArray = string.getBytes(StandardCharsets.UTF_8);
        SessionBus.r(byteBuffer, 4);
        byteBuffer.putInt(byArray.length).put(byArray).put((byte)0);
    }

    private static void s(ByteBuffer byteBuffer, String string) {
        byte[] byArray = string.getBytes(StandardCharsets.US_ASCII);
        byteBuffer.put((byte)byArray.length).put(byArray).put((byte)0);
    }

    private ByteBuffer k(long l) throws IOException, InterruptedException {
        ByteBuffer byteBuffer = ByteBuffer.allocate(16);
        this.p(byteBuffer, l);
        byte by = byteBuffer.get(0);
        if (by != 108 && by != 66) {
            throw new IOException("Invalid D-Bus message");
        }
        byteBuffer.order(by == 108 ? ByteOrder.LITTLE_ENDIAN : ByteOrder.BIG_ENDIAN);
        long l2 = (long)byteBuffer.getInt(12) & 0xFFFFFFFFL;
        long l3 = (long)byteBuffer.getInt(4) & 0xFFFFFFFFL;
        long l4 = (16L + l2 + 7L & 0xFFFFFFFFFFFFFFF8L) + l3;
        if (byteBuffer.get(3) != 1 || l4 > 0x100000L) {
            throw new IOException("Unsupported or oversized D-Bus message");
        }
        ByteBuffer byteBuffer2 = ByteBuffer.allocate((int)l4).order(byteBuffer.order());
        byteBuffer2.put(byteBuffer.flip());
        this.p(byteBuffer2, l);
        return byteBuffer2.flip();
    }

    private void p(ByteBuffer byteBuffer, long l) throws IOException, InterruptedException {
        while (byteBuffer.hasRemaining()) {
            int n = this.N.read(byteBuffer);
            if (n < 0) {
                throw new EOFException("D-Bus session closed the connection");
            }
            if (n != 0) continue;
            this.V(1, l);
        }
    }

    private void c(ByteBuffer byteBuffer, long l) throws IOException, InterruptedException {
        while (byteBuffer.hasRemaining()) {
            if (this.N.write(byteBuffer) != 0) continue;
            this.V(4, l);
        }
    }

    private void V(int n, long l) throws IOException, InterruptedException {
        if (this.y) {
            throw new IOException("D-Bus session closed");
        }
        long l2 = l - System.nanoTime();
        if (l2 <= 0L) {
            throw new IOException("D-Bus request timed out");
        }
        try {
            SelectionKey selectionKey = this.N.keyFor(this.f);
            if (selectionKey == null) {
                throw new IOException("D-Bus session closed");
            }
            selectionKey.interestOps(n);
            this.f.select(Math.max(1L, TimeUnit.NANOSECONDS.toMillis(l2)));
            this.f.selectedKeys().clear();
        }
        catch (CancelledKeyException | ClosedSelectorException illegalStateException) {
            throw new IOException("D-Bus session closed", illegalStateException);
        }
        if (Thread.interrupted()) {
            throw new InterruptedException("D-Bus request interrupted");
        }
        if (this.y) {
            throw new IOException("D-Bus session closed");
        }
    }

    @Override
    public void close() {
        this.y = true;
        try {
            this.N.close();
        }
        catch (IOException iOException) {
            // empty catch block
        }
        try {
            this.f.close();
        }
        catch (IOException iOException) {
            // empty catch block
        }
    }

    static final class Reader {
        private final ByteBuffer p;
        private final int x;
        private int C;
        private int h;
        final int type;
        long replySerial;
        private String K = "";

        Reader(ByteBuffer byteBuffer) throws IOException {
            this.p = byteBuffer;
            if (byteBuffer.limit() < 16) {
                throw Reader.C();
            }
            this.type = byteBuffer.get(1);
            this.x = (int)(16L + ((long)byteBuffer.getInt(12) & 0xFFFFFFFFL) + 7L & 0xFFFFFFFFFFFFFFF8L);
            this.C = 12;
            Iterator iterator = this.M("a(yv)", new int[1], 0);
            if (!(iterator instanceof List)) {
                throw Reader.C();
            }
            List list = (List)((Object)iterator);
            for (Object e : list) {
                Object object;
                Object e2;
                List list2 = (List)e;
                long l = (Long)list2.get(0);
                if (l == 5L && (e2 = list2.get(1)) instanceof Long) {
                    object = (Long)e2;
                    this.replySerial = (Long)object;
                }
                if (l == 8L && (e2 = list2.get(1)) instanceof String) {
                    this.K = object = (String)e2;
                }
                if (l != 9L || Long.valueOf(0L).equals(list2.get(1))) continue;
                throw new IOException("Unexpected D-Bus file descriptors");
            }
            if (this.C > this.x || this.x > byteBuffer.limit()) {
                throw Reader.C();
            }
        }

        List<Object> body() throws IOException {
            this.C = this.x;
            ArrayList<Object> arrayList = new ArrayList<Object>();
            int[] nArray = new int[]{0};
            while (nArray[0] < this.K.length()) {
                arrayList.add(this.M(this.K, nArray, 0));
            }
            if (this.C != this.p.limit()) {
                throw Reader.C();
            }
            return arrayList;
        }

        private Object M(String string, int[] nArray, int n) throws IOException {
            if (n > 32 || nArray[0] >= string.length() || ++this.h > 65536) {
                throw Reader.C();
            }
            int n2 = nArray[0];
            nArray[0] = n2 + 1;
            char c = string.charAt(n2);
            switch (c) {
                case 'y': {
                    return (long)(this.p.get(this.L(1, 1)) & 0xFF);
                }
                case 'b': {
                    int n3 = this.p.getInt(this.L(4, 4));
                    if (n3 != 0 && n3 != 1) {
                        throw Reader.C();
                    }
                    return n3 == 1;
                }
                case 'n': {
                    return (long)this.p.getShort(this.L(2, 2));
                }
                case 'q': {
                    return (long)(this.p.getShort(this.L(2, 2)) & 0xFFFF);
                }
                case 'i': {
                    return (long)this.p.getInt(this.L(4, 4));
                }
                case 'h': 
                case 'u': {
                    return (long)this.p.getInt(this.L(4, 4)) & 0xFFFFFFFFL;
                }
                case 't': 
                case 'x': {
                    return this.p.getLong(this.L(8, 8));
                }
                case 'd': {
                    return this.p.getDouble(this.L(8, 8));
                }
                case 'o': 
                case 's': {
                    return this.N((long)this.p.getInt(this.L(4, 4)) & 0xFFFFFFFFL);
                }
                case 'g': {
                    return this.N(this.p.get(this.L(1, 1)) & 0xFF);
                }
                case 'v': {
                    String string2 = this.N(this.p.get(this.L(1, 1)) & 0xFF);
                    int[] nArray2 = new int[]{0};
                    Object object = this.M(string2, nArray2, n + 1);
                    if (nArray2[0] != string2.length()) {
                        throw Reader.C();
                    }
                    return object;
                }
                case 'a': {
                    long l = (long)this.p.getInt(this.L(4, 4)) & 0xFFFFFFFFL;
                    int n4 = Reader.m(string, nArray[0], n + 1);
                    String string3 = string.substring(nArray[0], n4);
                    nArray[0] = n4;
                    this.L(Reader.E(string3.charAt(0)), 0);
                    if (l > (long)(this.p.limit() - this.C)) {
                        throw Reader.C();
                    }
                    int n5 = this.C + (int)l;
                    if (string3.charAt(0) == '{') {
                        LinkedHashMap<Object, Object> linkedHashMap = new LinkedHashMap<Object, Object>();
                        while (this.C < n5) {
                            this.L(8, 0);
                            int[] nArray3 = new int[]{1};
                            Object object = this.M(string3, nArray3, n + 1);
                            linkedHashMap.put(object, this.M(string3, nArray3, n + 1));
                            if (nArray3[0] == string3.length() - 1) continue;
                            throw Reader.C();
                        }
                        if (this.C != n5) {
                            throw Reader.C();
                        }
                        return linkedHashMap;
                    }
                    ArrayList<Object> arrayList = new ArrayList<Object>();
                    while (this.C < n5) {
                        arrayList.add(this.M(string3, new int[1], n + 1));
                    }
                    if (this.C != n5) {
                        throw Reader.C();
                    }
                    return arrayList;
                }
                case '(': {
                    this.L(8, 0);
                    ArrayList<Object> arrayList = new ArrayList<Object>();
                    while (nArray[0] < string.length() && string.charAt(nArray[0]) != ')') {
                        arrayList.add(this.M(string, nArray, n + 1));
                    }
                    int n6 = nArray[0];
                    nArray[0] = n6 + 1;
                    if (n6 >= string.length() || arrayList.isEmpty()) {
                        throw Reader.C();
                    }
                    return arrayList;
                }
            }
            throw Reader.C();
        }

        private String N(long l) throws IOException {
            if (l > (long)this.p.limit()) {
                throw Reader.C();
            }
            int n = this.L(1, (int)l + 1);
            if (this.p.get(n + (int)l) != 0) {
                throw Reader.C();
            }
            byte[] byArray = new byte[(int)l];
            this.p.get(n, byArray);
            return new String(byArray, StandardCharsets.UTF_8);
        }

        private int L(int n, int n2) throws IOException {
            int n3 = this.C + n - 1 & -n;
            if (n3 < this.C || n3 > this.p.limit() - n2) {
                throw Reader.C();
            }
            this.C = n3 + n2;
            return n3;
        }

        private static int m(String string, int n, int n2) throws IOException {
            if (n2 > 32 || n >= string.length()) {
                throw Reader.C();
            }
            char c = string.charAt(n);
            if (c == 'a') {
                return Reader.m(string, n + 1, n2 + 1);
            }
            if (c == '(' || c == '{') {
                char c2 = c == '(' ? (char)')' : '}';
                int n3 = n + 1;
                while (n3 < string.length() && string.charAt(n3) != c2) {
                    n3 = Reader.m(string, n3, n2 + 1);
                }
                if (n3 >= string.length() || n3 == n + 1) {
                    throw Reader.C();
                }
                return n3 + 1;
            }
            if ("ybnqiuxtdsogvh".indexOf(c) < 0) {
                throw Reader.C();
            }
            return n + 1;
        }

        private static int E(char c) {
            return switch (c) {
                case 'g', 'v', 'y' -> 1;
                case 'n', 'q' -> 2;
                case '(', 'd', 't', 'x', '{' -> 8;
                default -> 4;
            };
        }

        private static IOException C() {
            return new IOException("Invalid D-Bus message");
        }
    }
}

