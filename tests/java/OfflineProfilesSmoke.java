import com.blacklistclient.account.OfflineProfiles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;

public final class OfflineProfilesSmoke {
   private static void require(boolean ok, String message) {
      if (!ok) throw new AssertionError(message);
   }

   private static void invalid(Runnable action) {
      try { action.run(); throw new AssertionError("Accepted invalid value"); }
      catch (IllegalArgumentException expected) { }
   }

   public static void main(String[] args) throws Exception {
      Path directory = Path.of(args[0]);
      Path file = directory.resolve("accounts/offline-profiles.txt");
      OfflineProfiles profiles = new OfflineProfiles(file);
      profiles.load();
      require(profiles.names().isEmpty(), "Initial list");
      for (String value : new String[]{"", "ab", "abcdefghijklmnopq", "a b", "../Bob", "\u00e9ric", "name\nOther"}) {
         invalid(() -> OfflineProfiles.validate(value));
      }
      invalid(() -> OfflineProfiles.validate(null));
      require(OfflineProfiles.uuid("Notch").toString().equals("b50ad385-829d-3141-a216-7e7d7539ba7f"), "Vanilla offline UUID");
      require(OfflineProfiles.uuid("Notch").equals(OfflineProfiles.uuid("Notch")), "Stable UUID");
      profiles.add("Player_1");
      try { profiles.add("player_1"); throw new AssertionError("Duplicate accepted"); }
      catch (IllegalArgumentException expected) { }
      require(profiles.names().equals(List.of("Player_1")), "Duplicate mutated list");
      OfflineProfiles reloaded = new OfflineProfiles(file);
      reloaded.load();
      require(reloaded.names().equals(profiles.names()), "Round trip");
      try { profiles.names().add("Injected"); throw new AssertionError("Mutable list"); }
      catch (UnsupportedOperationException expected) { }
      reloaded.remove("Player_1");
      reloaded.load();
      require(reloaded.names().isEmpty(), "Delete round trip");
      for (int i = 0; i < OfflineProfiles.LIMIT; i++) reloaded.add("Player_" + i);
      try { reloaded.add("Overflow"); throw new AssertionError("Capacity exceeded"); }
      catch (IllegalArgumentException expected) { }
      require(reloaded.names().size() == OfflineProfiles.LIMIT, "Capacity mutated list");
      var randomNames = new HashSet<String>();
      for (int i = 0; i < 1000; i++) {
         String name = OfflineProfiles.randomName();
         OfflineProfiles.validate(name);
         randomNames.add(name);
      }
      require(randomNames.size() > 990, "Random names have insufficient variety");
      Files.writeString(file, "Invalid Name!\n");
      try { reloaded.load(); throw new AssertionError("Corrupt file accepted"); }
      catch (java.io.IOException expected) { }
      require(Files.readString(file).equals("Invalid Name!\n"), "Corrupt file overwritten");
      require(reloaded.names().size() == OfflineProfiles.LIMIT, "Failed load mutated list");
      Path link = directory.resolve("linked.txt");
      Files.createSymbolicLink(link, file.toAbsolutePath());
      OfflineProfiles unsafe = new OfflineProfiles(link);
      try { unsafe.load(); throw new AssertionError("Symbolic link read"); }
      catch (java.io.IOException expected) { }
      try { unsafe.add("Player_2"); throw new AssertionError("Symbolic link overwritten"); }
      catch (java.io.IOException expected) { }
      require(Files.isSymbolicLink(link), "Link replaced");
      System.out.println("PASS: offline validation, UUIDs, random names, persistence, immutable lists, bounds and file safety");
   }
}
