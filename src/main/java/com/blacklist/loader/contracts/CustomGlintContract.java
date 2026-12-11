package com.blacklist.loader.contracts;

public interface CustomGlintContract {
   int pixel(String var1, float var2, float var3, double var4, float var6, CustomGlintContract.SizeData var7);

   public record SizeData(float size, float detail, float energy) {
   }
}
