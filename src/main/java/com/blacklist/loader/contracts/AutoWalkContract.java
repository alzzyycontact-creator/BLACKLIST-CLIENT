package com.blacklist.loader.contracts;

public interface AutoWalkContract {
   AutoWalkContract.DataLA ahead(double var1, double var3, float var5, String var6);

   public record DataLA(int x, int z) {
   }
}
