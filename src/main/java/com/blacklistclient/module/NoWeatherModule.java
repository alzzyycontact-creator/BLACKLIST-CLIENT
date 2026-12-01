package com.blacklistclient.module;

public class NoWeatherModule extends Module {
   private static boolean a = false;

   public NoWeatherModule() {
      super("NoWeather", "Hide rain and snow", Category.RENDER, -1);
   }

   @Override
   public void onEnable() {
      a = true;
   }

   @Override
   public void onDisable() {
      a = false;
   }

   public static boolean b() {
      return a;
   }
}
