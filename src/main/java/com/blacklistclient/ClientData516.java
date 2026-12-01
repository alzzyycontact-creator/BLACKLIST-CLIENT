package com.blacklistclient;

import java.util.List;

public record ClientData516(ClientData253 timed, List<String> plain, String status, long retryAfterSeconds) {
   public ClientData516(ClientData253 timed, List<String> plain, String status, long retryAfterSeconds) {
      plain = List.copyOf(plain);
      this.timed = timed;
      this.plain = plain;
      this.status = status;
      this.retryAfterSeconds = retryAfterSeconds;
   }

   public static ClientData516 unavailable(String var0, long var1) {
      return new ClientData516(null, List.of(), var0, var1);
   }
}
