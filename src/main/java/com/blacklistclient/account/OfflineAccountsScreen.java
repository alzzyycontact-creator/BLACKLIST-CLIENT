package com.blacklistclient.account;

import com.blacklistclient.uw;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_2561;
import net.minecraft.class_320;
import net.minecraft.class_332;
import net.minecraft.class_342;
import net.minecraft.class_4185;
import net.minecraft.class_437;

/** Explicit local identity management. Opening this screen never connects to a server. */
public final class OfflineAccountsScreen extends class_437 {
   private final class_437 parent;
   private final Runnable microsoft;
   private final OfflineProfiles profiles = new OfflineProfiles(FabricLoader.getInstance().getConfigDir()
      .resolve("blacklist-client/accounts/offline-profiles.txt"));
   private class_342 name;
   private String draft = "";
   private String status = "Offline names work only in singleplayer and offline-mode servers.";
   private boolean loaded;
   private boolean writable;
   private int revision;
   private int page;
   private int left;
   private int width;
   private int rows;
   private class_4185 restore;

   public OfflineAccountsScreen(class_437 parent) {
      this(parent, null);
   }

   public OfflineAccountsScreen(class_437 parent, Runnable microsoft) {
      super(class_2561.method_43470("BlackList offline profiles"));
      this.parent = parent;
      this.microsoft = microsoft;
   }

   @Override
   protected void method_25426() {
      MicrosoftAccounts.INSTANCE.start(this.field_22787);
      if (!this.loaded) {
         this.loaded = true;
         try {
            this.profiles.load();
            this.writable = true;
         } catch (Exception failure) {
            this.status = "Cannot read offline list. Original retained; reopen after fixing the file.";
         }
      }
      this.revision = MicrosoftAccounts.INSTANCE.revision();
      this.width = Math.min(380, this.field_22789 - 24);
      this.left = (this.field_22789 - this.width) / 2;
      this.rows = Math.max(1, (this.field_22790 - 194) / 24);
      this.page = Math.min(this.page, Math.max(0, (this.profiles.names().size() - 1) / this.rows));
      this.name = this.method_37063(new class_342(this.field_22787.field_1772, this.left, 48,
         this.width - 142, 20, class_2561.method_43470("Offline username")));
      this.name.method_1880(16);
      this.name.method_1852(this.draft);
      this.name.method_1863(value -> this.draft = value);
      this.button("Random", this.left + this.width - 138, 48, 65,
         () -> this.name.method_1852(OfflineProfiles.randomName()));
      this.button("Add", this.left + this.width - 69, 48, 69, () -> {
         try {
            this.profiles.add(this.name.method_1882());
            this.status = "Saved locally. Choose Use to switch; no automatic connection.";
            this.page = (this.profiles.names().size() - 1) / this.rows;
            this.rebuild();
         } catch (Exception failure) {
            this.status = failure instanceof IllegalArgumentException ? failure.getMessage() : "Could not save offline profiles; current list retained.";
         }
      }).field_22763 = this.writable;
      int start = this.page * this.rows;
      for (int i = start; i < Math.min(start + this.rows, this.profiles.names().size()); i++) {
         String saved = this.profiles.names().get(i);
         int y = 94 + (i - start) * 24;
         this.button("Use", this.left + this.width - 110, y, 50, () -> this.use(saved));
         this.button("Delete", this.left + this.width - 56, y, 56, () -> {
            try {
               this.profiles.remove(saved);
               this.status = "Removed from the list. The active login is unchanged.";
               this.rebuild();
            } catch (Exception failure) {
               this.status = "Could not save offline profiles; current list retained.";
            }
         }).field_22763 = this.writable;
      }
      this.button("<", this.left, this.field_22790 - 78, 40, () -> { this.page--; this.rebuild(); }).field_22763 = this.page > 0;
      this.button(">", this.left + this.width - 40, this.field_22790 - 78, 40, () -> { this.page++; this.rebuild(); })
         .field_22763 = (this.page + 1) * this.rows < this.profiles.names().size();
      int half = (this.width - 4) / 2;
      this.restore = this.button("Launcher account", this.left, this.field_22790 - 54, half,
         () -> MicrosoftAccounts.INSTANCE.returnToLauncher(this));
      this.button("Microsoft accounts", this.left + half + 4, this.field_22790 - 54, this.width - half - 4, () -> {
         this.field_22787.method_1507(this.parent);
         this.microsoft.run();
      }).field_22763 = this.microsoft != null;
      this.button("Back", this.left, this.field_22790 - 28, this.width, this::method_25419);
      this.method_25393();
   }

   private void rebuild() {
      this.method_37067();
      this.method_25426();
   }

   private class_4185 button(String label, int x, int y, int width, Runnable action) {
      return this.method_37063(class_4185.method_46430(class_2561.method_43470(label), button -> action.run())
         .method_46434(x, y, width, 20).method_46431());
   }

   private void use(String saved) {
      if (!ClientAccountState.outsideWorld(this.field_22787) || MicrosoftAccounts.INSTANCE.busy()) {
         this.status = "Leave the world or wait for sign-in to finish before switching.";
         return;
      }
      try {
         class_320 user = new class_320(saved, OfflineProfiles.uuid(saved), "0", Optional.empty(), Optional.empty());
         try (ClientAccountState state = ClientAccountState.prepareOffline(this.field_22787, user)) {
            state.install(this.field_22787);
         }
         this.status = "Active offline profile: " + saved + ". Online-mode servers require Microsoft sign-in.";
      } catch (Exception failure) {
         this.status = "Offline switch failed; the previous identity was retained.";
      }
   }

   @Override
   public void method_25393() {
      this.restore.field_22763 = MicrosoftAccounts.INSTANCE.canReturn(this.field_22787) && !MicrosoftAccounts.INSTANCE.busy();
      if (MicrosoftAccounts.INSTANCE.busy() || this.revision != MicrosoftAccounts.INSTANCE.revision()) {
         this.status = MicrosoftAccounts.INSTANCE.status();
         this.revision = MicrosoftAccounts.INSTANCE.revision();
      }
   }

   @Override
   public void method_25432() {
      MicrosoftAccounts.INSTANCE.cancel(this);
   }

   @Override
   public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
      context.method_25294(0, 0, this.field_22789, this.field_22790, 0xF5101117);
      uw.N(context, "BlackList / Offline profiles", this.field_22789 / 2, 14, 0xFFF0F0F0);
      uw.z(context, "Active: " + this.field_22787.method_1548().method_1676(), this.left, 32, 0xFFBBBBCC);
      uw.z(context, "3-16 letters, numbers or underscores. No password needed.", this.left, 76, 0xFFBBBBCC);
      int start = this.page * this.rows;
      for (int i = start; i < Math.min(start + this.rows, this.profiles.names().size()); i++) {
         uw.z(context, this.profiles.names().get(i), this.left + 4, 100 + (i - start) * 24, 0xFFF0F0F0);
      }
      if (this.profiles.names().isEmpty()) {
         uw.z(context, "No offline profiles yet. Type a name and click Add.", this.left, 100, 0xFFBBBBCC);
      }
      uw.z(context, uw.R(this.status, this.width), this.left, this.field_22790 - 98, 0xFFB9ABFF);
      uw.N(context, "Page " + (this.page + 1) + " / " + Math.max(1, (this.profiles.names().size() + this.rows - 1) / this.rows),
         this.field_22789 / 2, this.field_22790 - 72, 0xFFBBBBCC);
      super.method_25394(context, mouseX, mouseY, delta);
   }

   @Override
   public void method_25419() {
      MicrosoftAccounts.INSTANCE.cancel(this);
      this.field_22787.method_1507(this.parent);
   }
}
