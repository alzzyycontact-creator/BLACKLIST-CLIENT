package com.blacklist.loader.contracts;

public interface WatermarkContract {
   float width();

   void draw(WatermarkContract.CallbackLA var1, float var2, float var3, float var4, int var5, int var6);

   public interface CallbackLA {
      void draw(float var1, float var2, float var3, float var4, int var5, int var6, float var7);
   }
}
