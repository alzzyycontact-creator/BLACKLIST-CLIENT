package com.blacklist.loader.contracts;

public interface CrosshairContract {
   void draw(
      CrosshairContract.CallbackLA var1,
      String var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      int var8,
      int var9,
      boolean var10
   );

   public interface CallbackLA {
      void line(float var1, float var2, float var3, float var4, float var5, int var6);

      void ring(float var1, float var2, float var3, float var4, int var5);

      void circle(float var1, float var2, float var3, int var4);

      void chevron(float var1, float var2, float var3, float var4, float var5, int var6);

      void digits(float var1, float var2, float var3, int var4);
   }
}
