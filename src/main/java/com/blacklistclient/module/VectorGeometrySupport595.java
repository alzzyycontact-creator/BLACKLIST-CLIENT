package com.blacklistclient.module;

import com.blacklistclient.ClientData279;
import com.blacklistclient.ClientData424;
import com.blacklistclient.ClientContract426;
import com.blacklistclient.VectorGeometrySupport446;
import com.blacklistclient.BooleanControlSupport522;
import com.blacklistclient.ClientLog;
import com.blacklistclient.GuiDrawingSupport780;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.class_1923;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_3417;
import net.minecraft.class_638;

public abstract class VectorGeometrySupport595 extends Module {
   private final NumericSetting c = this.addSetting(new NumericSetting("Scan Radius", "Loaded chunks around the player", 4.0, 1.0, 12.0, 1.0));
   private final NumericSetting g = this.addSetting(new NumericSetting("Sections Per Tick", "At most 4096 block reads per matching section", 2.0, 1.0, 8.0, 1.0));
   private final NumericSetting D = this.addSetting(new NumericSetting("Rescan Seconds", "Minimum interval between complete scans of a chunk", 2.0, 1.0, 30.0, 1.0));
   private final NumericSetting o = this.addSetting(new NumericSetting("Marker Y", "Height of the thin chunk markers", 64.0, -64.0, 320.0, 1.0));
   private final NumericSetting B = this.addSetting(new NumericSetting("Max Markers", "Nearest qualifying chunks drawn", 64.0, 1.0, 256.0, 1.0));
   private final ChoiceSetting r = this.addSetting(new ChoiceSetting("Marker Style", "Chunk outline or translucent slab", "Filled", "Box", "Corners", "Filled"));
   private final BooleanSetting T = this.addSetting(new BooleanSetting("Labels", "Evidence labels on the nearest 24 chunk markers", true));
   private final BooleanSetting w = this.addSetting(new BooleanSetting("Tracers", "Lines from the camera to chunk markers", false));
   private final BooleanSetting n = this.addSetting(new BooleanSetting("Notifications", "Deduplicated discoveries, at most one alert per second", true));
   private final BooleanSetting p = this.addSetting(new BooleanSetting("Chat Alerts", "Include coordinates and observed evidence in local chat", true));
   private final BooleanSetting S = this.addSetting(new BooleanSetting("Alert Sound", "Play a local chime for each delivered discovery alert", false));
   private final BooleanControlSupport522 h = new BooleanControlSupport522(var1x -> this.addSetting(var1x));
   private final ClientContract426<class_2818> b = new ClientContract426<>();
   private final ClientData424 J = new ClientData424();
   private final ArrayDeque<VectorGeometrySupport595.Type_r> C = new ArrayDeque<>();
   private List<VectorGeometrySupport595.Type_p> K = List.of();
   private final Map<Long, Long> M = new HashMap<>();
   private class_638 q;
   private long a;
   private int E;
   private int y;
   private int U;
   private int G;
   private int e;
   private final ClientContract426.v<class_2818> u = new ClientContract426.v<class_2818>() {
      public class_2818 loaded(int var1, int var2) {
         return VectorGeometrySupport595.this.q.method_2935().method_21730(var1, var2);
      }

      @Override
      public boolean due(int var1, int var2) {
         return VectorGeometrySupport595.this.J.p(class_1923.method_8331(var1, var2), VectorGeometrySupport595.this.a, VectorGeometrySupport595.this.D.getValue().longValue() * 20L);
      }

      public int sections(class_2818 var1) {
         return var1.method_12006().length;
      }

      @Override
      public void begin() {
         VectorGeometrySupport595.this.E = VectorGeometrySupport595.this.y = VectorGeometrySupport595.this.U = 0;
         VectorGeometrySupport595.this.G = Integer.MIN_VALUE;
         VectorGeometrySupport595.this.beginScan();
      }

      public void begin(class_2818 var1) {
         this.begin();
         VectorGeometrySupport595.this.beginChunk(var1);
      }

      public boolean candidate(class_2818 var1, int var2) {
         int var3 = var1.method_31607() + var2 * 16;
         return var3 + 15L >= VectorGeometrySupport595.this.minimumY() && var3 <= VectorGeometrySupport595.this.maximumY() && VectorGeometrySupport595.this.sectionCandidate(var1, var2);
      }

      public void scan(class_2818 var1, int var2) {
         int var3 = var1.method_31607() + var2 * 16;
         class_2826 var4 = var1.method_12006()[var2];
         int var5 = (int)Math.min(15L, (long)VectorGeometrySupport595.this.maximumY() - var3);
         int var6 = (int)Math.max(0L, (long)VectorGeometrySupport595.this.minimumY() - var3);

         for (int var7 = var6; var7 <= var5; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
               for (int var9 = 0; var9 < 16; var9++) {
                  VectorGeometrySupport595.this.scanBlock(var1, var4.method_12254(var8, var7, var9), var8, var3 + var7, var9);
               }
            }
         }
      }

      @Override
      public void finish(int var1, int var2) {
         ClientData424.n var3 = VectorGeometrySupport595.this.evidence();
         long var4 = class_1923.method_8331(var1, var2);
         if (VectorGeometrySupport595.this.J.r(var4, var3, VectorGeometrySupport595.this.qualifies(var3), VectorGeometrySupport595.this.a)) {
            VectorGeometrySupport595.this.S(var4, var3);
         }
      }
   };

   protected VectorGeometrySupport595(String var1, String var2) {
      super(var1, var2, Category.RENDER, -1);
      this.h.N(() -> true, () -> true, () -> true, () -> this.r.G("Filled"));
      this.c.a(var1x -> this.m("radius changed"));
      this.D.a(var1x -> this.m("rescan interval changed"));
      this.n.a(var1x -> {
         this.C.clear();
         this.e = 0;
      });
      this.p.O(this.n::getValue);
      this.S.O(this.n::getValue);
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)var1x -> this.c());
      ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(var1x, var2x) -> {
         if (var1x == this.q) {
            class_1923 var3 = var2x.method_12004();
            this.J.c(var3.method_8324());
            this.b.a(var3.field_9181, var3.field_9180);
            this.C.removeIf(var1xx -> var1xx.key() == var3.method_8324());
         }
      });
   }

   protected abstract boolean candidate(class_2680 var1);

   protected abstract boolean qualifies(ClientData424.n var1);

   protected abstract String describe(ClientData424.n var1);

   protected abstract VectorGeometrySupport446 alert(class_1923 var1, ClientData424.n var2);

   protected abstract int tint();

   protected int minimumY() {
      return Integer.MIN_VALUE;
   }

   protected void beginScan() {
   }

   protected void beginChunk(class_2818 var1) {
   }

   protected void beforeScan() {
   }

   protected void afterScan() {
   }

   protected void beginDraw() {
   }

   protected int zoneRadius() {
      return 0;
   }

   protected final ClientData424 i() {
      return this.J;
   }

   protected final long H() {
      return this.a;
   }

   protected final void w(long var1) {
      class_1923 var3 = new class_1923(var1);
      this.b.a(var3.field_9181, var3.field_9180);
      this.J.P(var1);
   }

   protected final void m(long var1, ClientData424.n var3, boolean var4) {
      if (this.J.Q(var1, var3, var4, this.a)) {
         this.S(var1, var3);
      }
   }

   protected boolean sectionCandidate(class_2818 var1, int var2) {
      class_2826 var3 = var1.method_12006()[var2];
      return !var3.method_38292() && var3.method_19523(this::candidate);
   }

   protected void scanBlock(class_2818 var1, class_2680 var2, int var3, int var4, int var5) {
      this.count(var2, var3, var4, var5);
   }

   protected void clearEvidence() {
   }

   protected ClientData424.n evidence() {
      return new ClientData424.n(this.E, this.y, this.U, this.G);
   }

   public List<Setting<?>> detectionSettings() {
      return List.of();
   }

   protected final int v() {
      return this.c.getValue().intValue();
   }

   public List<Setting<?>> S() {
      return List.of(this.c, this.g, this.D);
   }

   public List<Setting<?>> markerSettings() {
      return List.of(this.o, this.B, this.r, this.T, this.w);
   }

   public List<Setting<?>> j() {
      return List.of(this.n, this.p, this.S);
   }

   protected int maximumY() {
      return Integer.MAX_VALUE;
   }

   protected abstract void count(class_2680 var1, int var2);

   protected void count(class_2680 var1, int var2, int var3, int var4) {
      this.count(var1, var3);
   }

   protected void drawEvidence(class_1923 var1, ClientData424.n var2, BooleanControlSupport522 var3, int var4) {
   }

   protected final void K(int var1) {
      this.E++;
      if (this.G == Integer.MIN_VALUE) {
         this.G = var1;
      }
   }

   protected final void s() {
      this.y++;
   }

   protected final void d(int var1) {
      this.U++;
      if (this.G == Integer.MIN_VALUE) {
         this.G = var1;
      }
   }

   protected final void m(String var1) {
      if (this.J.v$asint() > 0 || !this.C.isEmpty()) {
         ClientLog.v("BaseFinding", "{} cleanup: {} ({} flags)", this.getName(), var1, this.J.d());
      }

      this.b.F();
      this.clearEvidence();
      this.J.V();
      this.C.clear();
      this.M.clear();
      GuiDrawingSupport780.T().w(this.getName());
      this.K = List.of();
      this.e = 0;
      this.a = 0L;
   }

   @Override
   public void onEnable() {
      this.m("activation");
      this.q = getMc().field_1687;
      ClientLog.G("BaseFinding", "{} active: received-data scan, radius {}", this.getName(), this.c.getValue().intValue());
   }

   @Override
   public void onDisable() {
      this.m("disable or world suspension");
      this.q = null;
      ClientLog.v("BaseFinding", "{} released world scan state", this.getName());
   }

   private void S(long var1, ClientData424.n var3) {
      class_1923 var4 = new class_1923(var1);
      ClientLog.v("BaseFinding", "{} found chunk [{}, {}]: {}", this.getName(), var4.field_9181, var4.field_9180, this.describe(var3));
      if (this.n.getValue()) {
         if (this.C.size() < 64) {
            this.C.addLast(new VectorGeometrySupport595.Type_r(var1, var3));
         } else {
            this.e++;
         }
      }
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         if (this.q != mc.field_1687) {
            this.m("world changed");
            this.q = mc.field_1687;
         }

         this.a++;
         this.M.values().removeIf(var1x -> this.a - var1x >= 1200L);
         class_1923 var1 = mc.field_1724.method_31476();
         int var2 = this.c.getValue().intValue();
         int var3 = var1.field_9181;
         int var4 = var1.field_9180;
         this.J.P(var4x -> {
            int var6x = class_1923.method_8325(var4x);
            int var7 = class_1923.method_8332(var4x);
            return Math.abs((long)var6x - var3) <= var2 && Math.abs((long)var7 - var4) <= var2 && this.q.method_2935().method_21730(var6x, var7) != null;
         }, this.a);
         this.beforeScan();
         this.b.T(this.u, var3, var4, var2, this.g.getValue().intValue());
         this.afterScan();
         Map<java.lang.Long, com.blacklistclient.ClientData424.n> var5 = this.J.v$asMap();
         ArrayList<com.blacklistclient.module.VectorGeometrySupport595.Type_p> var6 = new ArrayList<>(var5.size());

         for (var var8 : var5.entrySet()) {
            var6.add(new VectorGeometrySupport595.Type_p((Long)var8.getKey(), (ClientData424.n)var8.getValue(), this.k((Long)var8.getKey())));
         }

         var6.sort(Comparator.comparingDouble(var0 -> var0.A));
         int var13 = Math.min(var6.size(), this.B.getValue().intValue());
         int var12 = var6.size();
         int var11 = var13;
         int var10001 = Integer.compare(var11, var12);
         this.K = (var10001 | -var10001) >>> 31 == 0 ? var6 : List.copyOf(var6.subList(0, var13));
         long var15;
         int var10000 = (var15 = this.a % 20L - 0L) == 0L ? 0 : (var15 < 0L ? -1 : 1);
         boolean var10 = false;
         int var9 = var10000;
         var10000 = Integer.signum(var9);
         if ((var10000 | -var10000) >>> 31 == 0) {
            this.f();
         }
      }
   }

   private double k(long var1) {
      double var3 = class_1923.method_8325(var1) * 16 + 8.0 - mc.field_1724.method_23317();
      double var5 = class_1923.method_8332(var1) * 16 + 8.0 - mc.field_1724.method_23321();
      return var3 * var3 + var5 * var5;
   }

   private void f() {
      if (this.n.getValue()) {
         Map<java.lang.Long, com.blacklistclient.ClientData424.n> var1 = this.J.E();

         while (!this.C.isEmpty()) {
            VectorGeometrySupport595.Type_r var2 = this.C.removeFirst();
            if (var1.containsKey(var2.key())) {
               class_1923 var3 = new class_1923(var2.key());
               ClientData279.a var4 = ClientData279.L(var1.keySet(), this.zoneRadius()).stream().filter(var1x -> var1x.members().contains(var2.key())).findFirst().orElseThrow();
               this.C.removeIf(var1x -> var4.members().contains(var1x.key()));
               boolean var5 = var4.members().stream().anyMatch(this.M::containsKey);
               if (this.M.size() + var4.members().size() > 1024) {
                  this.M.entrySet().stream().min(Entry.comparingByValue()).ifPresent(var1x -> this.M.remove(var1x.getKey()));
               }

               for (long var7 : var4.members()) {
                  if (this.M.size() < 1024) {
                     this.M.put(var7, this.a);
                  }
               }

               if (!var5) {
                  VectorGeometrySupport446 var9 = this.alert(var3, var2.evidence());
                  if (var4.members().size() > 1) {
                     var9 = var9.zone((int)Math.round(var4.x()), (int)Math.round(var4.z()), var4.members().size());
                  }

                  double var10 = Math.hypot(var9.x() + 0.5 - mc.field_1724.method_23317(), var9.z() + 0.5 - mc.field_1724.method_23321());
                  GuiDrawingSupport780.T().U(this.getName(), var9.summary(var10), GuiDrawingSupport780.s.R);
                  if (this.p.getValue()) {
                     mc.method_44714()
                        .method_44736(
                           var9.chatLine(this.getName(), class_1923.method_8325(var2.key()), class_1923.method_8332(var2.key()), this.tint(), var10), false
                        );
                  }

                  if (this.S.getValue()) {
                     mc.field_1724.method_5783(class_3417.field_14627, 1.0F, 1.0F);
                  }

                  return;
               }
            }
         }

         if (this.e > 0) {
            GuiDrawingSupport780.T().U(this.getName(), this.e + " additional discoveries; see chunk markers", GuiDrawingSupport780.s.R);
            this.e = 0;
         }
      }
   }

   private void c() {
      if (this.isRuntimeActive() && this.isInGame() && this.q == mc.field_1687) {
         try {
            Map<java.lang.Long, com.blacklistclient.ClientData424.n> var1 = this.J.v$asMap();
            double var2 = Math.clamp(this.o.getValue(), this.q.method_31607(), this.q.method_31600() - 1);
            double var4 = Math.sqrt(2.0) * (this.c.getValue() + 1.0) * 16.0;
            class_243 var6 = mc.field_1773.method_19418().method_71156();
            int var7 = 0;
            this.beginDraw();

            for (VectorGeometrySupport595.Type_p var9 : this.K) {
               long var10 = var9.N;
               ClientData424.n var12 = (ClientData424.n)var1.get(var10);
               class_1923 var13 = new class_1923(var10);
               if (var12 != null && this.q.method_2935().method_21730(var13.field_9181, var13.field_9180) != null) {
                  double var14 = Math.sqrt(this.k(var10));
                  int var16 = this.h.C(this.tint(), var14, var4, 1.0, var13.hashCode());
                  class_238 var17 = new class_238(
                     var13.method_8326(), var2, var13.method_8328(), var13.method_8326() + 16, var2 + 0.35, var13.method_8328() + 16
                  );
                  this.drawEvidence(var13, var12, this.h, var16);
                  this.h.X(var17, this.r.getValue(), var16);
                  class_243 var18 = new class_243(var13.method_8326() + 8, var2 + 0.4, var13.method_8328() + 8);
                  if (this.w.getValue()) {
                     this.h.O(var6, var18, var16);
                  }

                  if (this.T.getValue() && var7++ < 24) {
                     this.h.n(var18.method_1031(0.0, 0.8, 0.0), this.W(var9, var12), var16);
                  }
               }
            }
         } catch (RuntimeException var19) {
            ClientLog.O("BaseFinding", this.getName() + " marker rendering failed; scan remains active", var19);
         }
      }
   }

   private String W(VectorGeometrySupport595.Type_p var1, ClientData424.n var2) {
      if (var1.J != var2) {
         return this.describe(var2);
      }

      if (var1.p == null) {
         var1.p = this.describe(var2);
      }

      return var1.p;
   }

   @Override
   public String getStatus() {
      return this.J.d() + " chunks";
   }

   private static final class Type_p {
      final long N;
      final ClientData424.n J;
      final double A;
      String p;

      Type_p(long var1, ClientData424.n var3, double var4) {
         this.N = var1;
         this.J = var3;
         this.A = var4;
      }
   }

   private record Type_r(long key, ClientData424.n evidence) {
   }
}
