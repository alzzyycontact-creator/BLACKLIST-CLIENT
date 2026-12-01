package com.blacklistclient;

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
import java.util.Objects;
import java.util.UUID;

public final class ClientData401 {
   public static final AttributeKey<JsonConfigurationSupport458.u> d = AttributeKey.valueOf("blacklist_proxy_route");
   private static volatile ClientData401.o U = new ClientData401.o(null, null);

   private ClientData401() {
   }

   public static JsonConfigurationSupport458.u Q() {
      return U.active();
   }

   public static String D() {
      return U.blocked();
   }

   public static void W(JsonConfigurationSupport458.u var0) {
      U = new ClientData401.o(Objects.requireNonNull(var0), null);
      ClientLog.G("Proxy", "Server traffic now uses {} ({})", var0.settings().label(), var0.settings().authenticated() ? "with login" : "no login");
   }

   public static void A() {
      if (U.active() != null || U.blocked() != null) {
         ClientLog.G("Proxy", "Proxy off; server traffic connects directly");
      }

      U = new ClientData401.o(null, null);
   }

   public static void W(String var0) {
      U = new ClientData401.o(null, Objects.requireNonNull(var0));
      ClientLog.L("Proxy", "Server connections paused: {}", var0);
   }

   public static ChannelFuture I(Bootstrap var0, InetAddress var1, int var2) {
      ClientData401.o var3 = U;
      if (!E(var1)) {
         if (var3.blocked() != null) {
            throw new UncheckedIOException(new ClientSupport761.h(var3.blocked()));
         }

         if (var3.active() == null) {
            return var0.connect(var1, var2);
         }

         var0.handler(new ClientData401.f(var3.active(), var0.config().handler()));
         ClientLog.v("Proxy", "Opening a server connection through {}", var3.active().settings().label());
         return var0.connect(var1, var2);
      } else {
         if (var3.active() != null || var3.blocked() != null) {
            ClientLog.v("Proxy", "Local server address; connecting directly");
         }

         return var0.connect(var1, var2);
      }
   }

   public static void I(MinecraftSessionService var0, Channel var1, UUID var2, String var3, String var4) throws AuthenticationException {
      JsonConfigurationSupport458.u var5 = var1 == null ? null : (JsonConfigurationSupport458.u)var1.attr(d).get();
      if (var5 != null) {
         JsonConfigurationSupport390.E(var5, var2, var3, var4);
      } else {
         int var6 = var1 != null && var1.remoteAddress() instanceof InetSocketAddress var7 && var7.getAddress() != null && E(var7.getAddress()) ? 1 : 0;
         if (var6 == 0 && (U.active() != null || U.blocked() != null)) {
            ClientLog.L("Proxy", "A direct server connection is logging in while the proxy is on; it was opened before the proxy changed");
         }

         var0.joinServer(var2, var3, var4);
      }
   }

   public static boolean E(InetAddress var0) {
      return var0.isLoopbackAddress()
         || var0.isAnyLocalAddress()
         || var0.isLinkLocalAddress()
         || var0.isSiteLocalAddress()
         || var0 instanceof Inet6Address && (var0.getAddress()[0] & 254) == 252;
   }

   public static long N(JsonConfigurationSupport458.u var0) throws IOException, InterruptedException {
      return JsonConfigurationSupport390.r(var0);
   }

   static final class f extends ChannelInitializer<Channel> {
      private final JsonConfigurationSupport458.u p;
      private final ChannelHandler y;

      f(JsonConfigurationSupport458.u var1, ChannelHandler var2) {
         this.p = var1;
         this.y = Objects.requireNonNull(var2);
      }

      protected void initChannel(Channel var1) {
         var1.attr(ClientData401.d).set(this.p);
         var1.pipeline().addLast(new ChannelHandler[]{this.y}).addFirst("blacklist_proxy", new ClientSupport761(this.p));
      }
   }

   private record o(JsonConfigurationSupport458.u active, String blocked) {
   }
}
