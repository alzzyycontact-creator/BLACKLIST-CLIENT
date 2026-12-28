package com.blacklist.loader.contracts;

public interface ArmorStatusContract {
   ArmorStatusContract.WidthData layout(boolean var1, String var2, float var3, int var4, boolean var5, float var6);

   float fraction(int var1, int var2);

   String label(String var1, int var2, int var3);

   public record WidthData(float width, float height, float columnWidth, boolean column, boolean bar, boolean text) {
   }
}
