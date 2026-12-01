package com.blacklistclient;

import com.blacklistclient.module.Module;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public interface BooleanControlSupport689 {
   default BooleanControlSupport689.g hudCard() {
      return null;
   }

   List<BooleanControlSupport689.k> commands();

   String summary();

   default String detail() {
      return "";
   }

   default GuiDrawingSupport533 preview() {
      return null;
   }

   default BooleanControlSupport689.b status() {
      return null;
   }

   default void panelTick() {
   }

   List<BooleanControlSupport689.v> settingGroups();

   default BooleanControlSupport689.q g(String var1, String var2) {
      return this.commands().stream().filter(var1x -> var1x.label().equals(var2)).findFirst().map(var1x -> new BooleanControlSupport689.q(var1, var1x.run())).orElseThrow();
   }

   static String T(long var0) {
      long var2 = Math.max(0L, var0 / 1000L);
      return var2 >= 3600L ? var2 / 3600L + "h " + var2 % 3600L / 60L + "m" : (var2 >= 60L ? var2 / 60L + "m " + var2 % 60L + "s" : var2 + "s");
   }

   static String q(Module var0) {
      BlackListClient var1 = BlackListClient.b();
      if (var1 != null && var1.G() != null) {
         for (Module var3 : var1.G().M()) {
            if (var3 != var0 && var3 instanceof BooleanControlSupport689 && var3.isRuntimeActive()) {
               return var3.getName();
            }
         }

         return null;
      } else {
         return null;
      }
   }

   record b(String text, boolean problem) {
   }

   record g(String headline, String value, String action, String time, double progress, boolean alert) {
      public g(String var1, String var2, String var3, String var4, double var5) {
         this(var1, var2, var3, var4, var5, false);
      }
   }

   record k(String section, String label, Supplier<String> run) {
   }

   record l(Supplier<String> value, List<List<BooleanControlSupport689.q>> rows, Supplier<GuiDrawingSupport533> picture, boolean settingsFirst) {
      public l(Supplier<String> var1, List<List<BooleanControlSupport689.q>> var2) {
         this(var1, var2, () -> null, false);
      }
   }

   record q(String label, Supplier<String> run, BooleanSupplier available) {
      public q(String var1, Supplier<String> var2) {
         this(var1, var2, () -> true);
      }

      public BooleanControlSupport689.q availableWhen(BooleanSupplier var1) {
         return new BooleanControlSupport689.q(this.label, this.run, var1);
      }
   }

   record v(String title, List<com.blacklistclient.module.Setting<?>> settings, boolean advanced, BooleanControlSupport689.l setup) {
      public v(String var1, List<com.blacklistclient.module.Setting<?>> var2) {
         this(var1, var2, false, null);
      }

      public static BooleanControlSupport689.v advanced(String var0, List<com.blacklistclient.module.Setting<?>> var1) {
         return new BooleanControlSupport689.v(var0, var1, true, null);
      }

      public BooleanControlSupport689.v with(BooleanControlSupport689.l var1) {
         return new BooleanControlSupport689.v(this.title, this.settings, this.advanced, var1);
      }
   }
}
