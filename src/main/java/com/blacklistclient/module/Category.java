package com.blacklistclient.module;

public enum Category {
   COMBAT("Combat"),
   MOVEMENT("Movement"),
   RENDER("Render"),
   VISUALS("Visuals"),
   PLAYER("Player");

   public final String displayName;

   Category(String var3) {
      this.displayName = var3;
   }
}
