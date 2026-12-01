package com.blacklistclient.module;

import com.blacklistclient.GuiDrawingSupport518;

public final class TargetHUDModule extends Module {
   public final ChoiceSetting p = this.addSetting(new ChoiceSetting("Equipment Pos", "Place the health and gear line above or below the health bar", "Above", "Above", "Below"));
   public final ChoiceSetting J = this.addSetting(new ChoiceSetting("Health Bar", "Place the health bar below or above the name", "Below", "Below", "Above"));
   public final ChoiceSetting C = this.addSetting(new ChoiceSetting("Hands items", "Place hand items left or right of the armor", "Right", "Right", "Left"));

   public TargetHUDModule() {
      super("TargetHUD", "Show information about your last target", Category.RENDER, -1);
   }

   @Override
   public void onDisable() {
      GuiDrawingSupport518.q();
   }
}
