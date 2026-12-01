package com.blacklistclient.module;

/** Local main-menu preferences, also available before joining a world. */
public final class FreeCharacterModule extends Module {
   private static FreeCharacterModule instance;
   private final l3 grab = this.addSetting(new l3("Mouse Grab", "Grab the main-menu character with the left mouse button and release to throw it. Screen edges keep it inside.", true));
   private final l3 hideName = this.addSetting(new l3("Hide Name", "Hide your username on the main menu. The Profiles button remains usable.", false));
   private final l3 character = this.addSetting(new l3("Show Character", "Show your character on the main menu. This never changes players in a world.", true));

   public FreeCharacterModule() {
      super("Free Character", "Drag and throw the main-menu character without losing it off-screen, or hide your name.", Category.RENDER, -1);
      instance = this;
   }

   public static boolean canGrab() {
      return instance != null && instance.isOperational() && instance.grab.getValue() && instance.character.getValue();
   }

   public static boolean nameHidden() {
      return instance != null && instance.isOperational() && instance.hideName.getValue();
   }

   public static boolean characterVisible() {
      return instance == null || !instance.isOperational() || instance.character.getValue();
   }
}
