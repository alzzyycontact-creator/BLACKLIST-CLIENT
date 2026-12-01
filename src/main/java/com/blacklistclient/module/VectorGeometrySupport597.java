package com.blacklistclient.module;

import com.blacklistclient.ClientData279;
import com.blacklistclient.ClientSupport359;
import com.blacklistclient.ClientData363;
import com.blacklistclient.ClientState378;
import com.blacklistclient.ClientData424;
import com.blacklistclient.VectorGeometrySupport446;
import com.blacklistclient.BooleanControlSupport522;
import com.blacklistclient.MinecraftClientSupport531;
import com.blacklistclient.ClientSupport671;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.class_1923;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_2818;

public final class VectorGeometrySupport597 extends VectorGeometrySupport595 {
   private final NumericSetting f = this.addSetting(new NumericSetting("Max Scan Y", "Highest growth/light height to inspect, capped at Y60", 48.0, -64.0, 60.0, 1.0));
   private final NumericSetting N = this.addSetting(
      new NumericSetting("Min Mature Clusters", "Visible mature amethyst required per chunk; natural geodes can match", 8.0, 1.0, 128.0, 1.0)
   );
   private final NumericSetting Q = this.addSetting(new NumericSetting("Min Mature Percent", "Mature clusters as a share of clusters plus buds", 80.0, 50.0, 100.0, 5.0));
   private final NumericSetting A = this.addSetting(new NumericSetting("Sensitivity", "Higher requires more evidence: 5 points per step", 3.0, 1.0, 10.0, 1.0));
   private final NumericSetting s = this.addSetting(new NumericSetting("Min Scan Y", "Lowest growth/light height", -64.0, -64.0, 60.0, 1.0));
   private final BooleanSetting Y = this.addSetting(new BooleanSetting("Amethyst Light", "Received amethyst light and low-light peaks, including hidden block clues", true));
   private final BooleanSetting V = this.addSetting(new BooleanSetting("Kelp", "Tall or max-age kelp columns", true));
   private final BooleanSetting t = this.addSetting(new BooleanSetting("Bamboo", "Bamboo columns at least 12 blocks tall", true));
   private final BooleanSetting x = this.addSetting(new BooleanSetting("Berries", "Fully mature sweet berry bushes", true));
   private final BooleanSetting R = this.addSetting(new BooleanSetting("Vines", "Hanging vines at least 7 blocks long", true));
   private final BooleanSetting k = this.addSetting(new BooleanSetting("Dripstone", "Downward spikes at least 5 blocks long", true));
   private final BooleanSetting F = this.addSetting(new BooleanSetting("Smart Mode", "Combine neighbouring clue chunks into scored zones", true));
   private final NumericSetting H = this.addSetting(new NumericSetting("Merge Radius", "Chunk distance linking clues into zones", 1.0, 1.0, 4.0, 1.0));
   private final BooleanSetting X = this.addSetting(new BooleanSetting("Centroid Marker", "Show the centre of qualifying zones", true));
   private ClientData363 d = ClientData363.EMPTY;
   private List<ClientData279.a> i = List.of();
   private final Set<Long> O = new HashSet<>();
   private ClientSupport359 L;
   private int l;
   private class_2818 Z;

   public VectorGeometrySupport597() {
      super("SusChunkFinder", "Mark possible player activity from growth and light clues");
      MinecraftClientSupport531.p();

      for (Setting var2 : this.detectionSettings()) {
         var2.a(var1 -> this.m("detection changed"));
      }

      this.H.O(this.F::getValue);
      this.X.O(this.F::getValue);
   }

   @Override
   public List<Setting<?>> detectionSettings() {
      return List.of(this.f, this.N, this.Q, this.A, this.s, this.Y, this.V, this.t, this.x, this.R, this.k, this.F, this.H);
   }

   @Override
   public List<Setting<?>> markerSettings() {
      ArrayList<Setting<?>> var1 = new ArrayList<>(super.markerSettings());
      var1.add(this.X);
      return List.copyOf(var1);
   }

   public static boolean T(class_2680 var0) {
      return var0.method_27852(class_2246.field_27161)
         || var0.method_27852(class_2246.field_27164)
         || var0.method_27852(class_2246.field_27163)
         || var0.method_27852(class_2246.field_27162);
   }

   private boolean s(ClientState378.m var1) {
      return switch (var1) {
         case k -> this.V.getValue();
         case V -> this.t.getValue();
         case O -> this.x.getValue();
         case q -> this.R.getValue();
         case w -> this.k.getValue();
      };
   }

   @Override
   protected boolean candidate(class_2680 var1) {
      return T(var1) || ClientState378.I(var1);
   }

   @Override
   protected int minimumY() {
      return Math.min(this.s.getValue().intValue(), this.f.getValue().intValue());
   }

   @Override
   protected int maximumY() {
      return Math.min(60, Math.max(this.s.getValue().intValue(), this.f.getValue().intValue()));
   }

   @Override
   protected void beginScan() {
      this.d = ClientData363.EMPTY;
      this.l = Integer.MIN_VALUE;
   }

   @Override
   protected void clearEvidence() {
      this.beginScan();
      this.i = List.of();
      this.O.clear();
      this.L = null;
      this.Z = null;
   }

   @Override
   protected void beforeScan() {
      this.L = MinecraftClientSupport531.L(getMc().field_1687);

      for (long var2 : this.L.T()) {
         this.w(var2);
      }
   }

   @Override
   protected boolean sectionCandidate(class_2818 var1, int var2) {
      class_1923 var3 = var1.method_12004();
      return super.sectionCandidate(var1, var2)
         || this.Y.getValue() && this.L != null && this.L.w(var3.field_9181, (var1.method_31607() >> 4) + var2, var3.field_9180);
   }

   @Override
   protected void beginChunk(class_2818 var1) {
      this.Z = var1;
   }

   @Override
   protected void count(class_2680 var1, int var2) {
      if (var2 >= this.minimumY() && var2 <= this.maximumY()) {
         if (var1.method_27852(class_2246.field_27161)) {
            this.K(var2);
         } else if (T(var1)) {
            this.s();
         }
      }
   }

   private class_2680 b(class_2338 var1) {
      if (var1.method_10264() < this.minimumY() || var1.method_10264() > this.maximumY()) {
         return class_2246.field_10124.method_9564();
      }

      if (this.Z != null && var1.method_10263() >> 4 == this.Z.method_12004().field_9181 && var1.method_10260() >> 4 == this.Z.method_12004().field_9180) {
         return this.Z.method_8320(var1);
      }

      class_2818 var2 = getMc().field_1687.method_2935().method_21730(var1.method_10263() >> 4, var1.method_10260() >> 4);
      return var2 == null ? class_2246.field_10124.method_9564() : var2.method_8320(var1);
   }

   @Override
   protected void scanBlock(class_2818 var1, class_2680 var2, int var3, int var4, int var5) {
      if (var4 >= this.minimumY() && var4 <= this.maximumY()) {
         this.count(var2, var4);
         if (ClientState378.I(var2) || this.Y.getValue() && this.d.light() < 16) {
            class_2338 var6 = new class_2338(var1.method_12004().method_8326() + var3, var4, var1.method_12004().method_8328() + var5);
            if (this.Y.getValue()
               && this.d.light() < 16
               && this.L != null
               && (
                  ClientState378.K(var2, this.L.z(var6.method_10263(), var4, var6.method_10260()), var6, this::b)
                     || ClientSupport671.m(var6, var1x -> this.L.z(var1x.method_10263(), var1x.method_10264(), var1x.method_10260()), this::b)
               )) {
               this.d = this.d.plus(new ClientData363(1, 0, 0, 0, 0, 0));
               this.l = var4;
            }

            if (ClientState378.I(var2)) {
               ClientState378.m var7 = ClientState378.t(var2, var6, this::b);
               if (var7 != null && this.s(var7)) {
                  this.d = this.d.plus(switch (var7) {
                     case k -> new ClientData363(0, 1, 0, 0, 0, 0);
                     case V -> new ClientData363(0, 0, 1, 0, 0, 0);
                     case O -> new ClientData363(0, 0, 0, 1, 0, 0);
                     case q -> new ClientData363(0, 0, 0, 0, 1, 0);
                     case w -> new ClientData363(0, 0, 0, 0, 0, 1);
                  });
                  this.l = var4;
               }
            }
         }
      }
   }

   @Override
   protected ClientData424.n evidence() {
      ClientData424.n var1 = super.evidence();
      return new ClientData424.n(var1.mature(), var1.buds(), 0, this.l == Integer.MIN_VALUE ? var1.sampleY() : this.l, com.blacklistclient.BoundingBoxSupport826.EMPTY, this.d, List.of());
   }

   @Override
   protected boolean qualifies(ClientData424.n var1) {
      return var1.matureAmethyst(this.N.getValue().intValue(), this.Q.getValue().intValue()) || var1.sus().score() >= this.u();
   }

   private int u() {
      return this.A.getValue().intValue() * 5;
   }

   @Override
   protected int zoneRadius() {
      return this.F.getValue() ? this.H.getValue().intValue() : 0;
   }

   @Override
   protected void afterScan() {
      Map<java.lang.Long, com.blacklistclient.ClientData424.n> var1 = this.i().z();
      HashSet<java.lang.Long> var2 = new HashSet<>();
      var1.forEach((var2x, var3x) -> {
         if (var3x.sus().score() > 0 || this.qualifies(var3x)) {
            var2.add(var2x);
         }
      });
      ArrayList<com.blacklistclient.ClientData279.a> var3 = new ArrayList<>();

      for (ClientData279.a var5 : ClientData279.L(var2, this.zoneRadius())) {
         ClientData363 var6 = ClientData363.EMPTY;
         byte var7 = 0;

         for (long var9 : var5.members()) {
            ClientData424.n var11 = (ClientData424.n)var1.get(var9);
            var6 = var6.plus(var11.sus());
            var7 |= this.qualifies(var11) ? 1 : 0;
         }

         int var12 = var7 == 0 && var6.score() < this.u() ? 0 : 1;

         for (long var10 : var5.members()) {
            this.m(var10, (ClientData424.n)var1.get(var10), ((var12) != 0));
         }

         if (var12 != 0) {
            var3.add(var5);
         }
      }

      this.i = List.copyOf(var3);
   }

   @Override
   protected void beginDraw() {
      this.O.clear();
   }

   @Override
   protected void drawEvidence(class_1923 var1, ClientData424.n var2, BooleanControlSupport522 var3, int var4) {
      if (this.F.getValue() && this.X.getValue()) {
         for (ClientData279.a var6 : this.i) {
            if (var6.members().contains(var1.method_8324())) {
               long var7 = var6.members().stream().min(Long::compare).orElseThrow();
               if (this.O.size() < 24 && this.O.add(var7)) {
                  var3.n(new class_243(var6.x(), var2.sampleY() + 2, var6.z()), "Possible activity · " + var6.members().size() + " chunks", var4);
               }
               break;
            }
         }
      }
   }

   @Override
   protected String describe(ClientData424.n var1) {
      return var1.sus().score() > 0 ? var1.sus().describe() : var1.mature() + " mature, " + var1.buds() + " buds (" + var1.maturePercent() + "% mature)";
   }

   @Override
   protected VectorGeometrySupport446 alert(class_1923 var1, ClientData424.n var2) {
      return VectorGeometrySupport446.chunk("Suspicious area", this.describe(var2), var1.method_8326(), var1.method_8328());
   }

   @Override
   protected int tint() {
      return -3498764;
   }
}
