package com.blacklist.loader.contracts;

public interface ChatMacroContract {
   ChatMacroContract.EnumLA action(String var1, boolean var2);

   public static enum EnumLA {
      IGNORE,
      PREVIEW,
      COMMAND,
      CHAT;
   }
}
