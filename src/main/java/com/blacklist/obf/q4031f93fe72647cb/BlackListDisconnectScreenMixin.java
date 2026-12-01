package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.account.OfflineAccountsScreen;
import com.blacklistclient.module.AutoReconnectModule;
import net.minecraft.class_2561;
import net.minecraft.class_4185;
import net.minecraft.class_419;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Extra actions only; the server's disconnect reason and existing buttons stay intact. */
@Mixin(class_419.class)
public abstract class BlackListDisconnectScreenMixin extends class_437 {
   protected BlackListDisconnectScreenMixin(class_2561 title) {
      super(title);
   }

   @Inject(method = "method_25426", at = @At("TAIL"))
   private void blacklist$actions(CallbackInfo callback) {
      class_437 screen = (class_437)(Object)this;
      int width = Math.min(108, (this.field_22789 - 24) / 2);
      class_4185 retry = this.method_37063(class_4185.method_46430(class_2561.method_43470("Reconnect"),
         button -> AutoReconnectModule.reconnect(screen)).method_46434(8, this.field_22790 - 26, width, 20).method_46431());
      retry.field_22763 = AutoReconnectModule.canReconnect();
      this.method_37063(class_4185.method_46430(class_2561.method_43470("Offline profiles"),
         button -> this.field_22787.method_1507(new OfflineAccountsScreen(screen)))
         .method_46434(12 + width, this.field_22790 - 26, width, 20).method_46431());
   }
}
