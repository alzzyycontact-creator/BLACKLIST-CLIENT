package com.blacklistclient;

import java.util.Locale;

/** Normalizes the label only. The config identifier is never regenerated. */
public final class ProfileShareCode {
   private ProfileShareCode() { }

   public static String normalize(String input) {
      if (input == null || input.length() > 64) throw invalid();
      String value = input.trim().toUpperCase(Locale.ROOT);
      // Import-only aliases. Never emitted as UI labels, export keys or filenames.
      for (String prefix : new String[]{"BL-", "BLACKLIST-", "LARPCLIENT-", "LARP-"}) {
         if (value.startsWith(prefix)) {
            value = value.substring(prefix.length());
            break;
         }
      }
      if (!value.matches("(?:[A-F0-9]{16}|[0-9]{1,20})")) throw invalid();
      return "BL-" + value;
   }

   private static IllegalArgumentException invalid() {
      return new IllegalArgumentException("Enter BL- followed by a config identifier (16 hexadecimal characters or up to 20 digits).");
   }
}
