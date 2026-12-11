package com.blacklist.features.kernels;

import com.blacklist.loader.contracts.ChatMacroContract;
import com.blacklist.loader.contracts.ChatMacroContract.EnumLA;

public final class ChatMacroKernel implements ChatMacroContract {
   public static int a;
   public static boolean b;

   @Override
   public EnumLA action(String var1, boolean var2) {
      if (var1 == null || var1.isBlank()) {
         return EnumLA.IGNORE;
      } else if (!var2) {
         return EnumLA.PREVIEW;
      } else {
         return var1.startsWith("/") ? EnumLA.COMMAND : EnumLA.CHAT;
      }
   }
}
