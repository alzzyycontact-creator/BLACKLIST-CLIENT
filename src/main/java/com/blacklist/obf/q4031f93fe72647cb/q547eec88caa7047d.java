package com.blacklist.obf.q4031f93fe72647cb;

import com.blacklistclient.BlackListClient;
import com.blacklistclient.c4;
import com.blacklistclient.q8;
import com.blacklistclient.sx;
import com.blacklistclient.wo;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1060;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_425;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Presentation only: never cancel vanilla reload rendering, completion or errors. */
@Mixin(class_425.class)
public class q547eec88caa7047d {
   @Shadow @Final private class_310 field_18217;
   @Shadow @Final private boolean field_18219;
   @Shadow private long field_17771;
   @Unique private boolean blacklist$intro;
   @Unique private boolean blacklist$finished;
   @Unique private static boolean blacklist$assets;
   @Unique private static boolean blacklist$motion = true;

   @Inject(method = "method_18819", at = @At("TAIL"))
   private static void blacklist$loadIntro(class_1060 textures, CallbackInfo ci) {
      try {
         textures.method_65876(c4.W, new c4());
         textures.method_65876(c4.C, new c4(c4.C, "textures/gui/startup-brand.png"));
         blacklist$assets = true;
      } catch (RuntimeException error) {
         blacklist$assets = false;
         LoggerFactory.getLogger("BlackList/Startup").warn("Intro unavailable; retaining vanilla loading screen", error);
      }
      blacklist$motion = c4.p(FabricLoader.getInstance().getConfigDir().resolve("blacklist-client/menu.json")).motion();
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void blacklist$initialize(CallbackInfo ci) {
      this.blacklist$intro = !this.field_18219 && !BlackListClient.q;
   }

   @Inject(method = "method_74217", at = @At("TAIL"))
   private void blacklist$observeCompletion(CallbackInfo ci) {
      if (!this.blacklist$intro || this.blacklist$finished) return;
      if (this.field_17771 >= 0L) wo.K.a(System.nanoTime());
      // Vanilla alone removes the overlay, including failed reloads. The intro
      // cannot hold input hostage if a texture, shader or animation fails.
      if (this.field_18217.method_18506() != (Object)this) {
         this.blacklist$finished = true;
         BlackListClient.q = true;
         q8.G("Startup", "Vanilla resource loading finished; menu input released");
      }
   }

   @Inject(method = "method_25394", at = @At("TAIL"))
   private void blacklist$drawIntro(class_332 context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
      if (!this.blacklist$intro || !blacklist$assets || this.blacklist$finished) return;
      long now = System.nanoTime();
      wo.K.n(now);
      if (this.field_17771 >= 0L) wo.K.a(now);
      try {
         sx.z(context, now, blacklist$motion);
      } catch (RuntimeException error) {
         blacklist$assets = false;
         LoggerFactory.getLogger("BlackList/Startup").warn("Intro rendering failed; vanilla loading continues", error);
      }
   }
}
