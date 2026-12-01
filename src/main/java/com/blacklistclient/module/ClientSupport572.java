package com.blacklistclient.module;

public final class ClientSupport572 extends Setting<Integer> {
   public ClientSupport572(String var1, String var2, int var3) {
      super(var1, var2, var3);
   }

   @Override
   public String getValueAsString() {
      return String.format("#%08X", this.getValue());
   }
}
