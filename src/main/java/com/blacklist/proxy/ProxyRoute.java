/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.exceptions.AuthenticationException
 *  com.mojang.authlib.minecraft.MinecraftSessionService
 *  io.netty.bootstrap.Bootstrap
 *  io.netty.channel.Channel
 *  io.netty.channel.ChannelFuture
 *  io.netty.channel.ChannelHandler
 *  io.netty.channel.ChannelInitializer
 *  io.netty.util.AttributeKey
 */
package com.blacklist.proxy;

import com.blacklist.proxy.ProxyHttps;
import com.blacklist.proxy.ProxySettings;
import com.blacklist.proxy.ProxyTunnel;
import com.blacklist.render.BlacklistLog;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.util.AttributeKey;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Objects;
import java.util.UUID;

public final class ProxyRoute {
    public static final AttributeKey<ProxySettings.Resolved> CHANNEL = AttributeKey.valueOf((String)"blacklist_proxy_route");
    public static final AttributeKey<InetSocketAddress> DESTINATION = AttributeKey.valueOf((String)"blacklist_proxy_destination");
    private static volatile State X = new State(null, null);

    private ProxyRoute() {
    }

    public static ProxySettings.Resolved active() {
        return X.active();
    }

    public static String blocked() {
        return X.blocked();
    }

    public static void activate(ProxySettings.Resolved resolved) {
        X = new State(Objects.requireNonNull(resolved), null);
        BlacklistLog.info("Proxy", "Server traffic now uses {} ({})", resolved.settings().label(), resolved.settings().authenticated() ? "with login" : "no login");
    }

    public static void off() {
        if (X.active() != null || X.blocked() != null) {
            BlacklistLog.info("Proxy", "Proxy off; server traffic connects directly", new Object[0]);
        }
        X = new State(null, null);
    }

    public static void block(String string) {
        X = new State(null, Objects.requireNonNull(string));
        BlacklistLog.warn("Proxy", "Server connections paused: {}", string);
    }

    public static ChannelFuture connect(Bootstrap bootstrap, InetAddress inetAddress, int n) {
        State state = X;
        if (ProxyRoute.local(inetAddress)) {
            if (state.active() != null || state.blocked() != null) {
                BlacklistLog.debug("Proxy", "Local server address; connecting directly", new Object[0]);
            }
            return bootstrap.connect(inetAddress, n);
        }
        if (state.blocked() != null) {
            throw new UncheckedIOException(new ProxyTunnel.Failure(state.blocked()));
        }
        if (state.active() == null) {
            return bootstrap.connect(inetAddress, n);
        }
        bootstrap.handler((ChannelHandler)new Install(state.active(), bootstrap.config().handler()));
        bootstrap.attr(DESTINATION, (Object)new InetSocketAddress(inetAddress, n));
        BlacklistLog.debug("Proxy", "Opening a server connection through {}", state.active().settings().label());
        return bootstrap.connect(inetAddress, n);
    }

    public static void joinServer(MinecraftSessionService minecraftSessionService, Channel channel, UUID uUID, String string, String string2) throws AuthenticationException {
        ProxySettings.Resolved resolved;
        ProxySettings.Resolved resolved2 = resolved = channel == null ? null : (ProxySettings.Resolved)channel.attr(CHANNEL).get();
        if (resolved == null) {
            InetSocketAddress inetSocketAddress;
            SocketAddress socketAddress;
            boolean bl;
            boolean bl2 = bl = channel != null && (socketAddress = channel.remoteAddress()) instanceof InetSocketAddress && (inetSocketAddress = (InetSocketAddress)socketAddress).getAddress() != null && ProxyRoute.local(inetSocketAddress.getAddress());
            if (!(bl || X.active() == null && X.blocked() == null)) {
                BlacklistLog.warn("Proxy", "A direct server connection is logging in while the proxy is on; it was opened before the proxy changed", new Object[0]);
            }
            minecraftSessionService.joinServer(uUID, string, string2);
            return;
        }
        ProxyHttps.joinServer(resolved, uUID, string, string2);
    }

    public static boolean local(InetAddress inetAddress) {
        return inetAddress.isLoopbackAddress() || inetAddress.isAnyLocalAddress() || inetAddress.isLinkLocalAddress() || inetAddress.isSiteLocalAddress() || inetAddress instanceof Inet6Address && (inetAddress.getAddress()[0] & 0xFE) == 252;
    }

    public static long test(ProxySettings.Resolved resolved) throws IOException, InterruptedException {
        return ProxyHttps.test(resolved);
    }

    private record State(ProxySettings.Resolved active, String blocked) {
    }

    static final class Install
    extends ChannelInitializer<Channel> {
        private final ProxySettings.Resolved x;
        private final ChannelHandler A;

        Install(ProxySettings.Resolved resolved, ChannelHandler channelHandler) {
            this.x = resolved;
            this.A = Objects.requireNonNull(channelHandler);
        }

        protected void initChannel(Channel channel) {
            channel.attr(CHANNEL).set((Object)this.x);
            channel.pipeline().addLast(new ChannelHandler[]{this.A}).addFirst("blacklist_proxy", (ChannelHandler)new ProxyTunnel(this.x));
        }
    }
}

