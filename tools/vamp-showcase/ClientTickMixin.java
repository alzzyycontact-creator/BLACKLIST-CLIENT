package vamp.showcase.mixin;
import vamp.showcase.Showcase;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(MinecraftClient.class)
public class ClientTickMixin {
    @Inject(method="tick",at=@At("TAIL"))
    private void showcase$tick(CallbackInfo ci) { Showcase.tick((MinecraftClient)(Object)this); }
}
