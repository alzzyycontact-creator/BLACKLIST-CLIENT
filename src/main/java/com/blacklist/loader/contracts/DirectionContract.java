package com.blacklist.loader.contracts;

public interface DirectionContract {
   int draw(float var1, DirectionContract.CallbackLA var2);

   public interface CallbackLA {
      void tick(float var1, float var2);

      void label(String var1, float var2, float var3);
   }
}
