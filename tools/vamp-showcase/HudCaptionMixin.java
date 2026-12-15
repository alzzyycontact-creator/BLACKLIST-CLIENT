package vamp.showcase.mixin;
import vamp.showcase.Showcase;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Mixin(InGameHud.class)
public class HudCaptionMixin {
    @Inject(method="render",at=@At("TAIL"))
    private void showcase$caption(DrawContext ctx,RenderTickCounter counter,CallbackInfo ci) { Showcase.caption(ctx); }
}
