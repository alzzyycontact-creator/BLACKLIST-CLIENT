/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  io.netty.channel.ChannelDuplexHandler
 *  io.netty.channel.ChannelHandler
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.channel.ChannelPromise
 *  io.netty.channel.PendingWriteQueue
 *  io.netty.util.ReferenceCountUtil
 *  io.netty.util.concurrent.ScheduledFuture
 */
package com.blacklist.proxy;

import com.blacklist.proxy.ProxySettings;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelPromise;
import io.netty.channel.PendingWriteQueue;
import io.netty.util.ReferenceCountUtil;
import io.netty.util.concurrent.ScheduledFuture;
import java.io.IOException;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class ProxyTunnel
extends ChannelDuplexHandler {
    public static final String NAME = "blacklist_proxy";
    static final int HANDSHAKE_SECONDS = 10;
    static final int MAX_REPLY = 8192;
    private final ProxySettings.Resolved w;
    private final Consumer<InetSocketAddress> L;
    private InetSocketAddress f;
    private ChannelPromise N;
    private PendingWriteQueue e;
    private ByteBuf x = Unpooled.EMPTY_BUFFER;
    private ScheduledFuture<?> P;
    private boolean J;
    private boolean S;
    private boolean n;
    private int A;

    public ProxyTunnel(ProxySettings.Resolved resolved) {
        this(resolved, null);
    }

    static ProxyTunnel udpAssociation(ProxySettings.Resolved resolved, Consumer<InetSocketAddress> consumer) {
        if (resolved.settings().type() != ProxySettings.Type.SOCKS5) {
            throw new IllegalArgumentException("UDP associations need SOCKS5");
        }
        return new ProxyTunnel(resolved, Objects.requireNonNull(consumer));
    }

    private ProxyTunnel(ProxySettings.Resolved resolved, Consumer<InetSocketAddress> consumer) {
        this.w = resolved;
        this.L = consumer;
    }

    public void handlerAdded(ChannelHandlerContext channelHandlerContext) {
        this.e = new PendingWriteQueue(channelHandlerContext);
    }

    public void connect(ChannelHandlerContext channelHandlerContext, SocketAddress socketAddress, SocketAddress socketAddress2, ChannelPromise channelPromise) {
        if (this.f != null) {
            channelPromise.setFailure((Throwable)new Failure("Proxy connection was already started"));
            return;
        }
        if (!(socketAddress instanceof InetSocketAddress)) {
            channelPromise.setFailure((Throwable)new Failure("Proxy destinations must be network addresses"));
            return;
        }
        InetSocketAddress inetSocketAddress = (InetSocketAddress)socketAddress;
        this.f = inetSocketAddress;
        this.N = channelPromise;
        channelPromise.addListener(future -> {
            if (future.isCancelled()) {
                channelHandlerContext.close();
            }
        });
        ChannelPromise channelPromise2 = channelHandlerContext.newPromise();
        channelPromise2.addListener(future -> {
            if (!future.isSuccess() && !future.isCancelled()) {
                this.t(channelHandlerContext, new Failure(this.O() + "could not reach the proxy", future.cause()));
            }
        });
        channelHandlerContext.connect((SocketAddress)this.w.address(), socketAddress2, channelPromise2);
    }

    public void channelActive(ChannelHandlerContext channelHandlerContext) {
        this.P = channelHandlerContext.executor().schedule(() -> this.t(channelHandlerContext, new Failure(this.O() + "the proxy did not answer in time")), 10L, TimeUnit.SECONDS);
        try {
            this.t(channelHandlerContext);
        }
        catch (Failure failure) {
            this.t(channelHandlerContext, failure);
        }
    }

    public void channelRead(ChannelHandlerContext channelHandlerContext, Object object) {
        if (this.J) {
            channelHandlerContext.fireChannelRead(object);
            return;
        }
        if (!(object instanceof ByteBuf)) {
            ReferenceCountUtil.release((Object)object);
            return;
        }
        ByteBuf byteBuf = (ByteBuf)object;
        if (this.S) {
            byteBuf.release();
            return;
        }
        if (this.x.isReadable()) {
            this.x = Unpooled.wrappedBuffer((ByteBuf[])new ByteBuf[]{this.x, byteBuf});
        } else {
            this.x.release();
            this.x = byteBuf;
        }
        try {
            if (this.x.readableBytes() > 8192) {
                throw new Failure(this.O() + "the proxy sent an oversized reply");
            }
            while (!this.J && !this.S && this.W(channelHandlerContext)) {
            }
        }
        catch (Failure failure) {
            this.t(channelHandlerContext, failure);
        }
    }

    public void channelInactive(ChannelHandlerContext channelHandlerContext) throws Exception {
        if (this.J) {
            super.channelInactive(channelHandlerContext);
            return;
        }
        this.t(channelHandlerContext, new Failure(this.O() + "the proxy closed the connection"));
    }

    public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
        if (this.J) {
            channelHandlerContext.fireExceptionCaught(throwable);
        } else {
            Failure failure;
            this.t(channelHandlerContext, throwable instanceof Failure ? (failure = (Failure)throwable) : new Failure(this.O() + "the proxy connection failed", throwable));
        }
    }

    public void write(ChannelHandlerContext channelHandlerContext, Object object, ChannelPromise channelPromise) {
        if (this.J) {
            channelHandlerContext.write(object, channelPromise);
        } else if (this.S) {
            ReferenceCountUtil.release((Object)object);
            channelPromise.setFailure((Throwable)new Failure(this.O() + "the proxy connection failed"));
        } else {
            this.e.add(object, channelPromise);
        }
    }

    public void flush(ChannelHandlerContext channelHandlerContext) {
        if (this.J) {
            channelHandlerContext.flush();
        } else {
            this.n = true;
        }
    }

    public void handlerRemoved(ChannelHandlerContext channelHandlerContext) {
        if (this.P != null) {
            this.P.cancel(false);
        }
        if (!this.J) {
            if (!this.e.isEmpty()) {
                this.e.removeAndFailAll((Throwable)new Failure(this.O() + "the proxy connection closed"));
            }
            if (this.x.refCnt() > 0 && this.x != Unpooled.EMPTY_BUFFER) {
                this.x.release();
            }
            this.x = Unpooled.EMPTY_BUFFER;
        }
    }

    private void t(ChannelHandlerContext channelHandlerContext) throws Failure {
        ProxySettings proxySettings = this.w.settings();
        ByteBuf byteBuf = channelHandlerContext.alloc().buffer();
        switch (proxySettings.type()) {
            case SOCKS5: {
                if (proxySettings.authenticated()) {
                    byteBuf.writeBytes(new byte[]{5, 2, 0, 2});
                    break;
                }
                byteBuf.writeBytes(new byte[]{5, 1, 0});
                break;
            }
            case SOCKS4: {
                byteBuf.writeByte(4).writeByte(1).writeShort(this.f.getPort());
                byte[] byArray = proxySettings.username().getBytes(StandardCharsets.UTF_8);
                if (this.f.isUnresolved()) {
                    byte[] byArray2 = ProxyTunnel.r(this.f.getHostString());
                    byteBuf.writeBytes(new byte[]{0, 0, 0, 1}).writeBytes(byArray).writeByte(0).writeBytes(byArray2).writeByte(0);
                    break;
                }
                InetAddress inetAddress = this.f.getAddress();
                if (inetAddress instanceof Inet4Address) {
                    Inet4Address inet4Address = (Inet4Address)inetAddress;
                    byteBuf.writeBytes(inet4Address.getAddress()).writeBytes(byArray).writeByte(0);
                    break;
                }
                byteBuf.release();
                throw new Failure(this.O() + "SOCKS4 proxies cannot reach IPv6 servers");
            }
            case HTTP: {
                String string = ProxyTunnel.authority(this.f);
                StringBuilder stringBuilder = new StringBuilder("CONNECT ").append(string).append(" HTTP/1.1\r\nHost: ").append(string).append("\r\n");
                if (proxySettings.authenticated()) {
                    stringBuilder.append("Proxy-Authorization: Basic ").append(Base64.getEncoder().encodeToString((proxySettings.username() + ":" + proxySettings.password()).getBytes(StandardCharsets.UTF_8))).append("\r\n");
                }
                byteBuf.writeBytes(stringBuilder.append("\r\n").toString().getBytes(StandardCharsets.ISO_8859_1));
            }
        }
        channelHandlerContext.writeAndFlush((Object)byteBuf).addListener(future -> {
            if (!future.isSuccess()) {
                this.t(channelHandlerContext, new Failure(this.O() + "could not talk to the proxy", future.cause()));
            }
        });
    }

    private boolean W(ChannelHandlerContext channelHandlerContext) throws Failure {
        ProxySettings proxySettings = this.w.settings();
        switch (proxySettings.type()) {
            case SOCKS4: {
                if (this.x.readableBytes() < 8) {
                    return false;
                }
                short s = this.x.readUnsignedByte();
                short s2 = this.x.readUnsignedByte();
                this.x.skipBytes(6);
                if (s != 0) {
                    throw new Failure(this.O() + "the proxy does not speak SOCKS4");
                }
                if (s2 != 90) {
                    throw new Failure(this.O() + (s2 == 92 || s2 == 93 ? "the proxy rejected the user ID" : "the proxy refused the connection"));
                }
                this.h(channelHandlerContext);
                return true;
            }
            case HTTP: {
                int n;
                int n2 = this.Q();
                if (n2 < 0) {
                    return false;
                }
                String string = this.x.readCharSequence(n2 + 4 - this.x.readerIndex(), StandardCharsets.ISO_8859_1).toString();
                String string2 = string.substring(0, Math.max(0, string.indexOf("\r\n")));
                String[] stringArray = string2.split(" ", 3);
                if (stringArray.length < 2 || !stringArray[0].startsWith("HTTP/1.")) {
                    throw new Failure(this.O() + "the proxy does not speak HTTP CONNECT");
                }
                try {
                    n = Integer.parseInt(stringArray[1]);
                }
                catch (NumberFormatException numberFormatException) {
                    throw new Failure(this.O() + "the proxy sent an invalid reply");
                }
                if (n == 407) {
                    throw new Failure(this.O() + (proxySettings.authenticated() ? "the proxy rejected the username or password" : "the proxy needs a username and password"));
                }
                if (n / 100 != 2) {
                    throw new Failure(this.O() + "the proxy refused the connection (HTTP " + n + ")");
                }
                this.h(channelHandlerContext);
                return true;
            }
            case SOCKS5: {
                return this.z(channelHandlerContext, proxySettings);
            }
        }
        return false;
    }

    private boolean z(ChannelHandlerContext channelHandlerContext, ProxySettings proxySettings) throws Failure {
        int n = 0;
        if (this.A == 0) {
            if (this.x.readableBytes() < 2) {
                return false;
            }
            short s = this.x.readUnsignedByte();
            short s2 = this.x.readUnsignedByte();
            if (s != 5) {
                throw new Failure(this.O() + "the proxy does not speak SOCKS5");
            }
            if (s2 == 2 && proxySettings.authenticated()) {
                byte[] byArray = proxySettings.username().getBytes(StandardCharsets.UTF_8);
                byte[] byArray2 = proxySettings.password().getBytes(StandardCharsets.UTF_8);
                channelHandlerContext.writeAndFlush((Object)channelHandlerContext.alloc().buffer().writeByte(1).writeByte(byArray.length).writeBytes(byArray).writeByte(byArray2.length).writeBytes(byArray2));
                this.A = 1;
                return true;
            }
            if (s2 != 0) {
                throw new Failure(this.O() + (s2 == 255 ? (proxySettings.authenticated() ? "the proxy refused these login methods" : "the proxy needs a username and password") : "the proxy chose an unsupported login method"));
            }
            this.T(channelHandlerContext);
            this.A = 2;
            return true;
        }
        if (this.A == 1) {
            if (this.x.readableBytes() < 2) {
                return false;
            }
            this.x.readUnsignedByte();
            if (this.x.readUnsignedByte() != 0) {
                throw new Failure(this.O() + "the proxy rejected the username or password");
            }
            this.T(channelHandlerContext);
            this.A = 2;
            return true;
        }
        if (this.x.readableBytes() < 5) {
            return false;
        }
        int n2 = this.x.readerIndex();
        short s = this.x.getUnsignedByte(n2 + 3);
        switch (s) {
            case 1: {
                int n3 = 10;
                break;
            }
            case 4: {
                int n3 = 22;
                break;
            }
            case 3: {
                int n3 = 7 + this.x.getUnsignedByte(n2 + 4);
                break;
            }
            default: {
                int n3 = n = -1;
            }
        }
        if (this.x.getUnsignedByte(n2) != 5) {
            throw new Failure(this.O() + "the proxy does not speak SOCKS5");
        }
        short s3 = this.x.getUnsignedByte(n2 + 1);
        if (s3 == 7 && this.L != null) {
            throw new Failure(this.O() + "the proxy does not relay UDP, which voice chat needs");
        }
        if (s3 != 0) {
            throw new Failure(this.O() + ProxyTunnel.socks5Error(s3));
        }
        if (n < 0) {
            throw new Failure(this.O() + "the proxy sent an invalid reply");
        }
        if (this.x.readableBytes() < n) {
            return false;
        }
        if (this.L != null) {
            this.L.accept(ProxyTunnel.boundAddress(this.x.slice(n2 + 3, n - 3)));
        }
        this.x.skipBytes(n);
        this.h(channelHandlerContext);
        return true;
    }

    static InetSocketAddress boundAddress(ByteBuf byteBuf) throws Failure {
        short s = byteBuf.readUnsignedByte();
        try {
            return switch (s) {
                case 1, 4 -> {
                    byte[] var2_2 = new byte[s == 1 ? 4 : 16];
                    byteBuf.readBytes(var2_2);
                    yield new InetSocketAddress(InetAddress.getByAddress(var2_2), byteBuf.readUnsignedShort());
                }
                case 3 -> {
                    String var2_3 = byteBuf.readCharSequence((int)byteBuf.readUnsignedByte(), StandardCharsets.US_ASCII).toString();
                    yield InetSocketAddress.createUnresolved(var2_3, byteBuf.readUnsignedShort());
                }
                default -> throw new Failure("Proxy reply has an unknown address type");
            };
        }
        catch (IllegalArgumentException | IndexOutOfBoundsException | UnknownHostException exception) {
            throw new Failure("Proxy reply has an invalid address", exception);
        }
    }

    private void T(ChannelHandlerContext channelHandlerContext) throws Failure {
        ByteBuf byteBuf = channelHandlerContext.alloc().buffer().writeBytes(new byte[]{5, (byte)(this.L == null ? 1 : 3), 0});
        if (this.f.isUnresolved()) {
            byte[] byArray = ProxyTunnel.r(this.f.getHostString());
            if (byArray.length > 255) {
                byteBuf.release();
                throw new Failure(this.O() + "the server name is too long for SOCKS5");
            }
            byteBuf.writeByte(3).writeByte(byArray.length).writeBytes(byArray);
        } else {
            InetAddress inetAddress = this.f.getAddress();
            if (inetAddress instanceof Inet6Address) {
                Inet6Address inet6Address = (Inet6Address)inetAddress;
                byteBuf.writeByte(4).writeBytes(inet6Address.getAddress());
            } else {
                byteBuf.writeByte(1).writeBytes(this.f.getAddress().getAddress());
            }
        }
        byteBuf.writeShort(this.f.getPort());
        channelHandlerContext.writeAndFlush((Object)byteBuf);
    }

    private void h(ChannelHandlerContext channelHandlerContext) {
        if (this.P != null) {
            this.P.cancel(false);
        }
        this.J = true;
        ByteBuf byteBuf = this.x;
        this.x = Unpooled.EMPTY_BUFFER;
        if (!this.N.trySuccess()) {
            byteBuf.release();
            channelHandlerContext.close();
            return;
        }
        channelHandlerContext.fireChannelActive();
        this.e.removeAndWriteAll();
        if (this.n) {
            channelHandlerContext.flush();
        }
        if (byteBuf.isReadable()) {
            channelHandlerContext.fireChannelRead((Object)byteBuf);
        } else {
            byteBuf.release();
        }
        channelHandlerContext.pipeline().remove((ChannelHandler)this);
    }

    private void t(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
        Failure failure;
        Failure failure2;
        if (this.J || this.S) {
            return;
        }
        this.S = true;
        if (this.P != null) {
            this.P.cancel(false);
        }
        Failure failure3 = failure2 = throwable instanceof Failure ? (failure = (Failure)throwable) : new Failure(this.O() + "the proxy connection failed", throwable);
        if (this.N != null) {
            this.N.tryFailure((Throwable)failure2);
        }
        if (!this.e.isEmpty()) {
            this.e.removeAndFailAll((Throwable)failure2);
        }
        channelHandlerContext.close();
    }

    private int Q() {
        int n = this.x.readerIndex();
        int n2 = this.x.writerIndex() - 3;
        for (int i = n; i < n2; ++i) {
            if (this.x.getByte(i) != 13 || this.x.getByte(i + 1) != 10 || this.x.getByte(i + 2) != 13 || this.x.getByte(i + 3) != 10) continue;
            return i;
        }
        return -1;
    }

    private String O() {
        return "Proxy " + this.w.settings().label() + ": ";
    }

    private static byte[] r(String string) throws Failure {
        if (!string.matches("[A-Za-z0-9.-]{1,253}")) {
            throw new Failure("Proxy destinations must be ASCII host names");
        }
        return string.getBytes(StandardCharsets.US_ASCII);
    }

    static String authority(InetSocketAddress inetSocketAddress) {
        String string = inetSocketAddress.isUnresolved() ? inetSocketAddress.getHostString() : inetSocketAddress.getAddress().getHostAddress();
        return (String)(string.indexOf(58) >= 0 ? "[" + string + "]" : string) + ":" + inetSocketAddress.getPort();
    }

    static String socks5Error(int n) {
        return switch (n) {
            case 1 -> "the proxy failed";
            case 2 -> "the proxy does not allow this connection";
            case 3 -> "the proxy cannot reach that network";
            case 4 -> "the proxy cannot reach that server";
            case 5 -> "the server refused the connection through the proxy";
            case 6 -> "the proxy connection expired";
            case 7 -> "the proxy does not support connect requests";
            case 8 -> "the proxy does not support this address type";
            default -> "the proxy refused the connection (SOCKS5 reply " + n + ")";
        };
    }

    public static final class Failure
    extends IOException {
        public Failure(String string) {
            super(string);
        }

        public Failure(String string, Throwable throwable) {
            super(string, throwable);
        }
    }
}

