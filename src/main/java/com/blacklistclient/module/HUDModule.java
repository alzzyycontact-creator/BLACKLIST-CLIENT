package com.blacklistclient.module;

import com.blacklistclient.ClientLog;
import com.blacklistclient.GuiDrawingSupport746;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public class HUDModule extends Module {
   public final ChoiceSetting a = this.addSetting(new ChoiceSetting("HUD Font", "Font used by every HUD overlay", "Inter", "Inter", "SF Pro", "Minecraft"));
   public final ClientSupport562 B = this.addSetting(new ClientSupport562("Staff Names", "Donut account names, comma separated; blank uses the reference list", ""));
   private final BooleanSetting h = this.addSetting(new BooleanSetting("Watermark", "Show BLACKLIST watermark", true));
   private final BooleanSetting H = this.addSetting(new BooleanSetting("Module List", "Show active modules", true));
   private final BooleanSetting A = this.addSetting(new BooleanSetting("Info Panel", "Show coords/fps/ping etc", true));
   private final BooleanSetting g = this.addSetting(new BooleanSetting("Keybinds", "Show active module keybinds", true));
   private final BooleanSetting x = this.addSetting(new BooleanSetting("Potions", "Show active potion effects", false));
   private final BooleanSetting T = this.addSetting(new BooleanSetting("Armor", "Show armor display", true));
   public final BooleanSetting q = this.addSetting(new BooleanSetting("Speed", "Show the speed graph", false));
   public final BooleanSetting O = this.addSetting(new BooleanSetting("Inventory", "Show the BlackList inventory widget", false));
   public final BooleanSetting k = this.addSetting(new BooleanSetting("Cooldowns", "Show item cooldowns", false));
   public final BooleanSetting d = this.addSetting(new BooleanSetting("Radar", "Retired radar-widget preference", false));
   public final BooleanSetting R = this.addSetting(new BooleanSetting("Keystrokes", "Show movement keys and mouse buttons as they are pressed", false));
   public final BooleanSetting i = this.addSetting(new BooleanSetting("Music Bar", "Retired music-widget preference", false));
   public final BooleanSetting r = this.addSetting(new BooleanSetting("Watermark User", "Show player name", true));
   public final BooleanSetting U = this.addSetting(new BooleanSetting("Watermark IP", "Show server address", true));
   public final BooleanSetting D = this.addSetting(new BooleanSetting("Watermark FPS", "Show frame rate", true));
   public final BooleanSetting f = this.addSetting(new BooleanSetting("Watermark Time", "Show local time", true));
   public final ChoiceSetting I = this.addSetting(new ChoiceSetting("Watermark Logo Side", "Logo tile position", "Left", "Left", "Right"));
   public final ChoiceSetting C = this.addSetting(new ChoiceSetting("Keybind Display", "Show every bound module or only enabled modules", "Always", "Always", "Active Only"));
   public final ChoiceSetting w = this.addSetting(new ChoiceSetting("Cooldown Items", "Which cooldown items to display", "Combat", "Combat", "All"));
   public final BooleanSetting j = this.addSetting(new BooleanSetting("Inventory Header", "Show inventory title", true));
   public final NumericSetting J = this.addSetting(new NumericSetting("Radar Range", "Retired radar-widget preference", 47.0, 20.0, 80.0, 5.0));
   public final BooleanSetting e = this.addSetting(new BooleanSetting("Radar Mobs", "Retired radar-widget preference", false));
   public final BooleanSetting v = this.addSetting(new BooleanSetting("Keystrokes Mouse", "Show the left and right mouse buttons", true));
   public final BooleanSetting G = this.addSetting(new BooleanSetting("Keystrokes Space", "Show the jump key", true));
   public final BooleanSetting n = this.addSetting(new BooleanSetting("Keystrokes CPS", "Clicks per second under each mouse button", true));
   public final BooleanSetting s = this.addSetting(new BooleanSetting("Keystrokes Arrows", "Label the movement keys with arrows instead of WASD", false));
   public final NumericSetting m = this.addSetting(new NumericSetting("Keystrokes Padding", "Space between the keys and the card edge", 5.0, 1.0, 10.0, 1.0));
   public final NumericSetting L = this.addSetting(new NumericSetting("Keystrokes BG Alpha", "Card background opacity, from 0 to 255", 150.0, 0.0, 255.0, 5.0));
   public final BooleanSetting t = this.addSetting(new BooleanSetting("Keystrokes Shadow", "Soft shadow under the card", true));
   public final ChoiceSetting z = this.addSetting(new ChoiceSetting("Music Layout", "Music card layout", "Bottom", "Bottom", "Compact"));
   public final BooleanSetting y = this.addSetting(new BooleanSetting("Music Progress", "Show track progress", true));
   public final BooleanSetting W = this.addSetting(new BooleanSetting("Music Time", "Show track position and duration", true));
   public final ChoiceSetting p = this.addSetting(new ChoiceSetting("Armor Layout", "Equipment arrangement", "Horizontal", "Horizontal", "Vertical"));
   public final NumericSetting K = this.addSetting(new NumericSetting("Armor Spacing", "Space between equipment slots", 5.0, 0.0, 20.0, 1.0));
   public final ChoiceSetting F = this.addSetting(new ChoiceSetting("Armor Durability", "Durability labels", "Percent", "Off", "Percent", "Remaining"));
   public final BooleanSetting u = this.addSetting(new BooleanSetting("Armor Bars", "Color-coded durability bars", true));
   public final BooleanSetting c = this.addSetting(new BooleanSetting("Armor Background", "Draw equipment panel", false));
   public final BooleanSetting Q = this.addSetting(new BooleanSetting("Armor Empty Slots", "Reserve spacing for empty slots without drawing placeholders", true));
   public final BooleanSetting o = this.addSetting(new BooleanSetting("Armor Reverse", "Reverse equipment order", false));
   public final BooleanSetting Y = this.addSetting(new BooleanSetting("Armor Held Items", "Include main hand and offhand", false));
   public final ClientSupport572 Z = this.addSetting(new ClientSupport572("Speed Header", "Speed graph header color and opacity", -1291845632));
   public final ClientSupport572 V = this.addSetting(new ClientSupport572("Speed Background", "Speed graph body color and opacity", -1291845632));
   public final ClientSupport572 X = this.addSetting(new ClientSupport572("Speed Line", "Speed graph curve color", -1841171));
   public final BooleanSetting M = this.addSetting(new BooleanSetting("Speed Card Background", "Use the same dark background as the other HUD cards", true));
   private final BooleanSetting l = this.addSetting(new BooleanSetting("Blur Panels", "Reuse one scene blur beneath HUD panels", false));
   private final BooleanSetting S = this.addSetting(new BooleanSetting("Light Sweep", "Faint light band crossing every HUD panel", true));
   private final BooleanSetting N = this.addSetting(new BooleanSetting("Panel Glow", "Accent gradient and edge light inside HUD panels", true));
   public final ChoiceSetting b = this.addSetting(
      new ChoiceSetting("Module List Style", "Card lists active modules in a titled panel; Rows keeps the stepped list", "Card", "Card", "Rows")
   );
   private static HUDModule E;

   public List<Setting<?>> a() {
      return List.of(this.M, this.Z, this.V, this.X);
   }

   public List<Setting<?>> c() {
      return List.of(this.v, this.G, this.n, this.s, this.m, this.L);
   }

   public List<Setting<?>> l() {
      return List.of(this.h, this.H, this.A, this.g, this.x, this.T, this.q, this.O, this.k, this.R);
   }

   public List<Setting<?>> n() {
      ArrayList<Setting<?>> var1 = new ArrayList<>(List.of(this.i, this.z, this.y, this.W));
      var1.addAll(List.of(this.d, this.J, this.e));
      var1.add(this.B);
      var1.add(this.t);
      return List.copyOf(var1);
   }

   public List<Setting<?>> U() {
      return List.of(this.a, this.l, this.S, this.N);
   }

   public List<Setting<?>> k(String var1) {
      List<Setting<?>> var2 = switch (var1) {
         case "speed" -> this.a();
         case "keybinds" -> List.of(this.C, this.l);
         case "inventory" -> List.of(this.j, this.l);
         case "cooldowns" -> List.of(this.w, this.l);
         case "staffs" -> List.of(this.l);
         case "keystrokes" -> {
            ArrayList<Setting<?>> var5 = new ArrayList<>(this.c());
            var5.add(this.l);
            yield List.copyOf(var5);
         }
         case "armor" -> List.of(this.p, this.K, this.F, this.u, this.c, this.Q, this.o, this.Y, this.l);
         case "watermark" -> List.of(this.r, this.U, this.D, this.f, this.I, this.l);
         case "modules" -> List.of(this.b, this.l);
         case "info", "effects", "target", "miner", "builder", "pilot", "hunter" -> List.of(this.l);
         default -> List.of();
      };
      return Stream.concat(Stream.of(this.a), var2.stream()).distinct().toList();
   }

   public boolean x() {
      return !this.isEnabled() ? false : this.isOperational() && this.q.getValue();
   }

   public boolean u(String var1) {
      if (!this.isEnabled()) {
         return false;
      }

      if (this.isOperational()) {
         switch (var1) {
            case "inventory":
               if (!this.O.getValue()) {
                  return false;
               }
               break;
            case "cooldowns":
               if (!this.k.getValue()) {
                  return false;
               }
               break;
            case "keystrokes":
               if (!this.R.getValue()) {
                  return false;
               }
               break;
            default:
               return false;
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean K() {
      return this.isOperational() && this.l.getValue();
   }

   public boolean G() {
      return this.S.getValue();
   }

   public boolean h() {
      return this.N.getValue();
   }

   public boolean w() {
      return this.b.G("Card");
   }

   public HUDModule() {
      super("HUD", "Choose on-screen information", Category.RENDER, -1);
      E = this;
      this.a.a(var0 -> {
         GuiDrawingSupport746.W();
         ClientLog.G("HUD", "HUD font changed to {}", var0);
      });

      for (Setting var2 : List.of(this.r, this.U, this.D, this.f, this.I)) {
         var2.O(this.h::getValue);
      }

      this.C.O(this.g::getValue);
      this.b.O(this.H::getValue);
      this.w.O(this.k::getValue);
      this.j.O(this.O::getValue);

      for (Setting var9 : this.c()) {
         var9.O(this.R::getValue);
      }

      this.n.O(() -> this.R.getValue() && this.v.getValue());

      for (Setting var10 : this.n()) {
         var10.O(() -> false);
      }

      this.M.O(this.q::getValue);
      this.X.O(this.q::getValue);

      for (ClientSupport572 var11 : List.of(this.Z, this.V)) {
         var11.O(() -> this.q.getValue() && !this.M.getValue());
      }

      for (Setting var4 : new Setting[]{this.p, this.K, this.F, this.u, this.c, this.Q, this.o, this.Y}) {
         var4.O(this.T::getValue);
      }
   }

   @Override
   public void onEnable() {
   }

   @Override
   public void onDisable() {
   }

   public static HUDModule y() {
      return E;
   }

   public boolean j() {
      return !this.isEnabled() ? false : this.isOperational() && this.h.getValue();
   }

   public boolean T() {
      return !this.isEnabled() ? false : this.isOperational() && this.H.getValue();
   }

   public boolean M() {
      return !this.isEnabled() ? false : this.isOperational() && this.A.getValue();
   }

   public boolean S() {
      return !this.isEnabled() ? false : this.isOperational() && this.g.getValue();
   }

   public boolean b() {
      return !this.isEnabled() ? false : this.isOperational() && this.x.getValue();
   }

   public boolean I() {
      return !this.isEnabled() ? false : this.isOperational() && this.T.getValue();
   }
}
