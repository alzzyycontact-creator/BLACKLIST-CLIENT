package com.blacklist.loader.contracts;

public interface KeystrokesContract {
   float draw(KeystrokesContract.CallbackLA var1, boolean var2, boolean var3, boolean var4, int var5, int var6);

   public interface CallbackLA {
      void drawKey(int var1, String var2, float var3, float var4, float var5, float var6);
   }
}
