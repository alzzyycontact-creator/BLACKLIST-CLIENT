package com.blacklistclient;

import java.io.IOException;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public final class AsyncTaskSupport421 implements AutoCloseable {
   private final ClientContract264 x;
   private final BinaryBufferSupport342 h;
   private final ScheduledExecutorService Y;
   private final LinkedHashMap<String, AsyncTaskSupport421.g> t = new LinkedHashMap<>(16, 0.75F, true);
   private volatile AsyncTaskSupport421.Type_s s = new AsyncTaskSupport421.Type_s(null, null, "Looking for Spotify desktop…");
   private volatile boolean M;
   private volatile CompletableFuture<ClientData516> k;
   private String C;
   private long G;
   private static AsyncTaskSupport421 u;
   private static final Set<Object> D = Collections.newSetFromMap(new IdentityHashMap<>());

   public AsyncTaskSupport421() {
      this(ClientContract264.h(), new BinaryBufferSupport342(), 750L);
   }

   AsyncTaskSupport421(ClientContract264 var1, BinaryBufferSupport342 var2, long var3) {
      this.x = var1;
      this.h = var2;
      this.Y = Executors.newSingleThreadScheduledExecutor(var0 -> {
         Thread var1x = new Thread(var0, "BlackList Spotify lyrics");
         var1x.setDaemon(true);
         return var1x;
      });
      this.Y.scheduleWithFixedDelay(this::a, 0L, var3, TimeUnit.MILLISECONDS);
   }

   public AsyncTaskSupport421.Type_s v() {
      return this.s;
   }

   public static synchronized AsyncTaskSupport421 C(Object var0) {
      if (u == null) {
         u = new AsyncTaskSupport421();
      }

      D.add(var0);
      return u;
   }

   public static synchronized void w(Object var0) {
      if (D.remove(var0) && D.isEmpty() && u != null) {
         u.close();
         u = null;
      }
   }

   private void a() {
      if (!this.M) {
         try {
            long var1 = System.nanoTime();
            if (this.k != null && this.k.isDone()) {
               ClientData516 var3 = this.k.join();
               long var4 = Math.min(var3.retryAfterSeconds(), 31536000L);
               long var6 = TimeUnit.SECONDS.toNanos(var4);
               long var8 = var4 > 0L ? ThreadLocalRandom.current().nextLong(var6 / 4L + 1L) : 0L;
               long var10 = var4 > 0L ? var1 + var6 + var8 : Long.MAX_VALUE;
               this.t.put(this.C, new AsyncTaskSupport421.g(var3, var10));
               if (this.t.size() > 16) {
                  this.t.remove(this.t.keySet().iterator().next());
               }

               if (var3.status().startsWith("Lyrics lookup rate limited") || var3.status().startsWith("Lyrics provider busy; retrying shortly")) {
                  this.G = var10;
               }

               this.k = null;
            }

            ClientData811 var14 = this.x.read();
            if (this.M) {
               return;
            }

            if (var14 == null) {
               this.h(new AsyncTaskSupport421.Type_s(null, null, "Open Spotify desktop and play a song"));
               return;
            }

            String var15 = var14.key();
            AsyncTaskSupport421.g var5 = this.t.get(var15);
            if (var5 != null && var5.expires != Long.MAX_VALUE && var1 >= var5.expires) {
               this.t.remove(var15);
               var5 = null;
            }

            if (var5 == null && this.k == null && var1 >= this.G) {
               this.C = var15;
               this.k = this.h.e(var14);
               this.G = var1 + TimeUnit.SECONDS.toNanos(1L);
            }

            ClientData516 var16 = var5 == null ? null : var5.value;
            String var7 = var5 == null ? "Looking up lyrics…" : var16.status();
            if (!var14.playing()) {
               var7 = "Spotify paused: " + var7;
            }

            this.h(new AsyncTaskSupport421.Type_s(var14, var16, var7));
         } catch (InterruptedException var12) {
            Thread.currentThread().interrupt();
         } catch (Exception var13) {
            if (!this.M) {
               this.h(new AsyncTaskSupport421.Type_s(null, null, var13 instanceof IOException ? var13.getMessage() : "Spotify lyrics unavailable"));
            }
         }
      }
   }

   private void h(AsyncTaskSupport421.Type_s var1) {
      if (!this.M) {
         if (!this.s.status.equals(var1.status)) {
            ClientLog.G("WorldLyrics", "{}", var1.status);
         }

         this.s = var1;
      }
   }

   @Override
   public void close() {
      this.M = true;
      this.Y.shutdownNow();
      var var1 = this.k;
      if (var1 != null) {
         var1.cancel(true);
      }

      this.x.close();
      this.h.close();
      this.s = new AsyncTaskSupport421.Type_s(null, null, "Spotify lyrics stopped");
   }

   public record Type_s(ClientData811 playback, ClientData516 lyrics, String status) {
   }

   private record g(ClientData516 value, long expires) {
   }
}
