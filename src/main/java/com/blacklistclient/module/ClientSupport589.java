package com.blacklistclient.module;

import com.blacklistclient.ClientSupport647;

public final class ClientSupport589 extends Setting<Integer> {
   private boolean H = true;

   public ClientSupport589(String var1, String var2, int var3) {
      super(var1, var2, var3);
   }

   public ClientSupport589 P() {
      this.H = false;
      return this;
   }

   public boolean D() {
      return this.H;
   }

   public void J(Integer var1) {
      if (var1 >= -1 && var1 <= 348) {
         super.setValue(var1);
      } else {
         throw new IllegalArgumentException("Invalid key code");
      }
   }

   @Override
   public String getValueAsString() {
      if (ClientSupport647.X(this.getValue())) {
         return ClientSupport647.J(this.getValue());
      } else {
         return this.getValue() < 0 ? "Unbound" : "Key " + this.getValue();
      }
   }
}
