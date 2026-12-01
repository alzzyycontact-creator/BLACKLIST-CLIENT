package com.blacklistclient.account;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Local offline-mode names only. Never stores Microsoft tokens or passwords. */
public final class OfflineProfiles {
   public static final int LIMIT = 32;
   private static final SecureRandom RANDOM = new SecureRandom();
   private final Path file;
   private List<String> names = List.of();

   public OfflineProfiles(Path file) {
      this.file = file;
   }

   public static String validate(String name) {
      if (name == null || !name.matches("[A-Za-z0-9_]{3,16}")) {
         throw new IllegalArgumentException("Use 3-16 letters, numbers or underscores.");
      }
      return name;
   }

   public static UUID uuid(String name) {
      return UUID.nameUUIDFromBytes(("OfflinePlayer:" + validate(name)).getBytes(StandardCharsets.UTF_8));
   }

   public static String randomName() {
      return "BL_" + String.format(java.util.Locale.ROOT, "%010d", RANDOM.nextLong(10_000_000_000L));
   }

   public List<String> names() {
      return this.names;
   }

   public void load() throws IOException {
      if (!Files.exists(this.file, LinkOption.NOFOLLOW_LINKS)) {
         this.names = List.of();
         return;
      }
      if (!Files.isRegularFile(this.file, LinkOption.NOFOLLOW_LINKS) || Files.size(this.file) > 4096) {
         throw new IOException("Offline profile file is unsafe or too large. Original retained.");
      }
      List<String> loaded = new ArrayList<>();
      for (String name : Files.readAllLines(this.file, StandardCharsets.UTF_8)) {
         try {
            validate(name);
         } catch (IllegalArgumentException invalid) {
            throw new IOException("Invalid offline profile file. Original retained.", invalid);
         }
         if (loaded.stream().anyMatch(previous -> previous.equalsIgnoreCase(name)) || loaded.size() >= LIMIT) {
            throw new IOException("Duplicate or too many offline profiles. Original retained.");
         }
         loaded.add(name);
      }
      this.names = List.copyOf(loaded);
   }

   public void add(String name) throws IOException {
      validate(name);
      if (this.names.stream().anyMatch(saved -> saved.equalsIgnoreCase(name))) {
         throw new IllegalArgumentException("That offline name is already saved.");
      }
      if (this.names.size() >= LIMIT) {
         throw new IllegalArgumentException("The offline list is full (32 profiles).");
      }
      List<String> changed = new ArrayList<>(this.names);
      changed.add(name);
      this.save(changed);
   }

   public void remove(String name) throws IOException {
      List<String> changed = new ArrayList<>(this.names);
      changed.remove(name);
      this.save(changed);
   }

   private void save(List<String> changed) throws IOException {
      Files.createDirectories(this.file.toAbsolutePath().getParent());
      if (Files.isSymbolicLink(this.file)) {
         throw new IOException("Offline profile file cannot be a symbolic link.");
      }
      Path temp = Files.createTempFile(this.file.toAbsolutePath().getParent(), "offline-", ".tmp");
      try {
         Files.write(temp, changed, StandardCharsets.UTF_8);
         try {
            Files.move(temp, this.file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException unsupported) {
            Files.move(temp, this.file, StandardCopyOption.REPLACE_EXISTING);
         }
         this.names = List.copyOf(changed);
      } finally {
         Files.deleteIfExists(temp);
      }
   }
}
