package com.blacklistclient;

public final class ClientSupport648 {
   private final ClientState698 u;
   private int O;

   public ClientSupport648(ClientState698 var1) {
      this.u = var1;
      this.O = var1.ordinal();
   }

   public ClientState698 P() {
      return ClientState698.values()[this.O];
   }

   public ClientState698 T() {
      return this.u;
   }

   public void u(int var1) {
      this.O = Math.clamp(var1, 0, ClientState698.values().length - 1);
   }

   public void T(int var1) {
      this.u(this.O + Integer.signum(var1));
   }

   public ClientState698 q() {
      return this.u;
   }

   public ClientState698 p() {
      return this.P();
   }
}
