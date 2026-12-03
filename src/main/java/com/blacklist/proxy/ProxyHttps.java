/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  com.mojang.authlib.exceptions.AuthenticationException
 *  com.mojang.authlib.exceptions.MinecraftClientHttpException
 *  com.mojang.authlib.yggdrasil.response.ErrorResponse
 *  com.mojang.util.UndashedUuid
 *  io.netty.bootstrap.Bootstrap
 *  io.netty.buffer.Unpooled
 *  io.netty.channel.Channel
 *  io.netty.channel.ChannelFuture
 *  io.netty.channel.ChannelHandler
 *  io.netty.channel.ChannelHandlerContext
 *  io.netty.channel.ChannelInboundHandlerAdapter
 *  io.netty.channel.ChannelInitializer
 *  io.netty.channel.ChannelOption
 *  io.netty.channel.SimpleChannelInboundHandler
 *  io.netty.handler.codec.http.DefaultFullHttpRequest
 *  io.netty.handler.codec.http.FullHttpRequest
 *  io.netty.handler.codec.http.FullHttpResponse
 *  io.netty.handler.codec.http.HttpClientCodec
 *  io.netty.handler.codec.http.HttpHeaderNames
 *  io.netty.handler.codec.http.HttpHeaderValues
 *  io.netty.handler.codec.http.HttpMethod
 *  io.netty.handler.codec.http.HttpObjectAggregator
 *  io.netty.handler.codec.http.HttpVersion
 *  io.netty.handler.ssl.SslHandler
 *  io.netty.resolver.AddressResolverGroup
 *  io.netty.resolver.NoopAddressResolverGroup
 *  net.minecraft.network.NetworkingBackend
 */
package com.blacklist.proxy;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.blacklist.proxy.ProxySettings;
import com.blacklist.proxy.ProxyTunnel;
import com.blacklist.render.BlacklistLog;
import com.mojang.authlib.exceptions.AuthenticationException;
import com.mojang.authlib.exceptions.MinecraftClientHttpException;
import com.mojang.authlib.yggdrasil.response.ErrorResponse;
import com.mojang.util.UndashedUuid;
import io.netty.bootstrap.Bootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.handler.codec.http.DefaultFullHttpRequest;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpClientCodec;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpHeaderValues;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.ssl.SslHandler;
import io.netty.resolver.AddressResolverGroup;
import io.netty.resolver.NoopAddressResolverGroup;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javax.net.ssl.SNIHostName;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLEngine;
import javax.net.ssl.SSLException;
import javax.net.ssl.SSLParameters;
import net.minecraft.network.NetworkingBackend;

final class ProxyHttps {
    static final URI JOIN = URI.create("https://sessionserver.mojang.com/session/minecraft/join");
    static final int CONNECT_MILLIS = 10000;
    static final int TIMEOUT_SECONDS = 15;
    static final int MAX_RESPONSE = 65536;

    private ProxyHttps() {
    }

    static void joinServer(ProxySettings.Resolved resolved, UUID uUID, String string, String string2) throws AuthenticationException {
        Response response;
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("accessToken", string);
        jsonObject.addProperty("selectedProfile", UndashedUuid.toString((UUID)uUID));
        jsonObject.addProperty("serverId", string2);
        try {
            response = ProxyHttps.post(resolved, JOIN, jsonObject.toString());
        }
        catch (IOException iOException) {
            BlacklistLog.warn("Proxy", "Mojang join check through {} failed ({}); the server login stops instead of going direct", resolved.settings().label(), iOException.getClass().getSimpleName());
            throw new AuthenticationException(iOException.getMessage());
        }
        catch (InterruptedException interruptedException) {
            Thread.currentThread().interrupt();
            throw new AuthenticationException("Proxy " + resolved.settings().label() + ": the join check was interrupted");
        }
        if (response.status() / 100 == 2) {
            BlacklistLog.info("Proxy", "Mojang join check passed through {}", resolved.settings().label());
            return;
        }
        BlacklistLog.warn("Proxy", "Mojang join check through {} returned HTTP {}", resolved.settings().label(), response.status());
        throw ProxyHttps.joinFailure(response.status(), response.body());
    }

    static AuthenticationException joinFailure(int n, String string) {
        ErrorResponse errorResponse = ProxyHttps.O(string);
        return (errorResponse == null ? new MinecraftClientHttpException(n) : new MinecraftClientHttpException(n, errorResponse)).toAuthenticationException();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static long test(ProxySettings.Resolved resolved) throws IOException, InterruptedException {
        long l = System.nanoTime();
        CompletableFuture<Void> completableFuture = new CompletableFuture<Void>();
        ChannelFuture channelFuture = ProxyHttps.bootstrap(resolved, (ChannelHandler)new Probe(resolved, completableFuture)).connect((SocketAddress)ProxyHttps.B(resolved, JOIN.getHost()));
        channelFuture.addListener(future -> {
            if (!future.isSuccess()) {
                completableFuture.completeExceptionally(future.cause());
            }
        });
        try {
            ProxyHttps.p(resolved, completableFuture);
            long l2 = (System.nanoTime() - l) / 1000000L;
            return l2;
        }
        finally {
            channelFuture.channel().close();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Response post(ProxySettings.Resolved resolved, URI uRI, String string) throws IOException, InterruptedException {
        ChannelFuture channelFuture;
        if (!"https".equals(uRI.getScheme()) || uRI.getPort() != -1) {
            throw new IllegalArgumentException("Proxy requests use default HTTPS endpoints");
        }
        byte[] byArray = string.getBytes(StandardCharsets.UTF_8);
        DefaultFullHttpRequest defaultFullHttpRequest = new DefaultFullHttpRequest(HttpVersion.HTTP_1_1, HttpMethod.POST, uRI.getRawPath(), Unpooled.wrappedBuffer((byte[])byArray));
        defaultFullHttpRequest.headers().set((CharSequence)HttpHeaderNames.HOST, (Object)uRI.getHost()).set((CharSequence)HttpHeaderNames.CONTENT_TYPE, (Object)"application/json; charset=utf-8").set((CharSequence)HttpHeaderNames.CONTENT_LENGTH, (Object)byArray.length).set((CharSequence)HttpHeaderNames.ACCEPT, (Object)"application/json").set((CharSequence)HttpHeaderNames.USER_AGENT, (Object)("Java/" + System.getProperty("java.version"))).set((CharSequence)HttpHeaderNames.CONNECTION, (Object)HttpHeaderValues.CLOSE);
        CompletableFuture<Response> completableFuture = new CompletableFuture<Response>();
        try {
            channelFuture = ProxyHttps.bootstrap(resolved, (ChannelHandler)new Exchange(resolved, uRI.getHost(), (FullHttpRequest)defaultFullHttpRequest, completableFuture)).connect((SocketAddress)ProxyHttps.B(resolved, uRI.getHost()));
        }
        catch (RuntimeException runtimeException) {
            defaultFullHttpRequest.release();
            throw runtimeException;
        }
        channelFuture.addListener(future -> {
            if (!future.isSuccess()) {
                completableFuture.completeExceptionally(future.cause());
            }
        });
        try {
            Response response = ProxyHttps.p(resolved, completableFuture);
            return response;
        }
        finally {
            channelFuture.channel().close();
        }
    }

    static Bootstrap bootstrap(ProxySettings.Resolved resolved, ChannelHandler channelHandler) {
        NetworkingBackend networkingBackend = NetworkingBackend.remote((boolean)false);
        return (Bootstrap)((Bootstrap)((Bootstrap)((Bootstrap)new Bootstrap().group(networkingBackend.getEventLoopGroup())).channel(networkingBackend.getChannelClass())).resolver((AddressResolverGroup)NoopAddressResolverGroup.INSTANCE).option(ChannelOption.CONNECT_TIMEOUT_MILLIS, (Object)10000)).handler(channelHandler);
    }

    private static InetSocketAddress B(ProxySettings.Resolved resolved, String string) throws IOException {
        return resolved.settings().type() == ProxySettings.Type.SOCKS4 ? new InetSocketAddress(InetAddress.getByName(string), 443) : InetSocketAddress.createUnresolved(string, 443);
    }

    private static <T> T p(ProxySettings.Resolved resolved, CompletableFuture<T> completableFuture) throws IOException, InterruptedException {
        try {
            return completableFuture.get(15L, TimeUnit.SECONDS);
        }
        catch (TimeoutException timeoutException) {
            completableFuture.cancel(false);
            throw new ProxyTunnel.Failure("Proxy " + resolved.settings().label() + ": the request did not finish in time");
        }
        catch (ExecutionException executionException) {
            Throwable throwable = executionException.getCause();
            if (throwable instanceof ProxyTunnel.Failure) {
                ProxyTunnel.Failure failure = (ProxyTunnel.Failure)throwable;
                throw failure;
            }
            if (throwable instanceof SSLException) {
                throw new ProxyTunnel.Failure("Proxy " + resolved.settings().label() + ": the secure connection through the proxy failed", throwable);
            }
            throw new ProxyTunnel.Failure("Proxy " + resolved.settings().label() + ": the request failed", throwable);
        }
    }

    private static ErrorResponse O(String string) {
        try {
            JsonObject jsonObject = JsonParser.parseString((String)string).getAsJsonObject();
            return new ErrorResponse(ProxyHttps.J(jsonObject, "path"), ProxyHttps.J(jsonObject, "error"), ProxyHttps.J(jsonObject, "errorMessage"), null);
        }
        catch (RuntimeException runtimeException) {
            return null;
        }
    }

    private static String J(JsonObject jsonObject, String string) {
        return jsonObject.has(string) && jsonObject.get(string).isJsonPrimitive() ? jsonObject.get(string).getAsString() : null;
    }

    private static SslHandler V(String string) throws NoSuchAlgorithmException {
        SSLEngine sSLEngine = SSLContext.getDefault().createSSLEngine(string, 443);
        sSLEngine.setUseClientMode(true);
        SSLParameters sSLParameters = sSLEngine.getSSLParameters();
        sSLParameters.setEndpointIdentificationAlgorithm("HTTPS");
        sSLParameters.setServerNames(List.of(new SNIHostName(string)));
        sSLEngine.setSSLParameters(sSLParameters);
        return new SslHandler(sSLEngine);
    }

    record Response(int status, String body) {
    }

    static final class Probe
    extends ChannelInitializer<Channel> {
        private final ProxySettings.Resolved P;
        private final CompletableFuture<Void> I;

        Probe(ProxySettings.Resolved resolved, CompletableFuture<Void> completableFuture) {
            this.P = resolved;
            this.I = completableFuture;
        }

        protected void initChannel(Channel channel) {
            channel.pipeline().addLast("blacklist_proxy", (ChannelHandler)new ProxyTunnel(this.P)).addLast("blacklist_probe", (ChannelHandler)new Opened(this.I));
        }
    }

    static final class Exchange
    extends ChannelInitializer<Channel> {
        private final ProxySettings.Resolved U;
        private final String b;
        private final FullHttpRequest S;
        private final CompletableFuture<Response> C;

        Exchange(ProxySettings.Resolved resolved, String string, FullHttpRequest fullHttpRequest, CompletableFuture<Response> completableFuture) {
            this.U = resolved;
            this.b = string;
            this.S = fullHttpRequest;
            this.C = completableFuture;
        }

        protected void initChannel(Channel channel) throws Exception {
            channel.pipeline().addLast("blacklist_proxy", (ChannelHandler)new ProxyTunnel(this.U)).addLast("tls", (ChannelHandler)ProxyHttps.V(this.b)).addLast("http", (ChannelHandler)new HttpClientCodec()).addLast("aggregate", (ChannelHandler)new HttpObjectAggregator(65536)).addLast("blacklist_response", (ChannelHandler)new Reader(this.S, this.C));
        }
    }

    static final class Reader
    extends SimpleChannelInboundHandler<FullHttpResponse> {
        private final FullHttpRequest H;
        private final CompletableFuture<Response> e;

        Reader(FullHttpRequest fullHttpRequest, CompletableFuture<Response> completableFuture) {
            this.H = fullHttpRequest;
            this.e = completableFuture;
        }

        public void channelActive(ChannelHandlerContext channelHandlerContext) {
            channelHandlerContext.writeAndFlush((Object)this.H.retain());
        }

        protected void channelRead0(ChannelHandlerContext channelHandlerContext, FullHttpResponse fullHttpResponse) {
            this.e.complete(new Response(fullHttpResponse.status().code(), fullHttpResponse.content().toString(StandardCharsets.UTF_8)));
            channelHandlerContext.close();
        }

        public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) {
            this.e.completeExceptionally(throwable);
            channelHandlerContext.close();
        }

        public void channelInactive(ChannelHandlerContext channelHandlerContext) {
            this.e.completeExceptionally(new IOException("The connection closed before a response"));
        }

        public void handlerRemoved(ChannelHandlerContext channelHandlerContext) {
            if (this.H.refCnt() > 0) {
                this.H.release();
            }
        }
    }

    static final class Opened
    extends ChannelInboundHandlerAdapter {
        private final CompletableFuture<Void> L;

        Opened(CompletableFuture<Void> completableFuture) {
            this.L = completableFuture;
        }

        public void channelActive(ChannelHandlerContext channelHandlerContext) {
            this.L.complete(null);
            channelHandlerContext.close();
        }
    }
}

