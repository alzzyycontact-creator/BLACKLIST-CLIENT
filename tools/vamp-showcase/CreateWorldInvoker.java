package vamp.showcase.mixin;
import vamp.showcase.Showcase;
import net.minecraft.client.gui.screen.world.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
@Mixin(CreateWorldScreen.class)
public interface CreateWorldInvoker {
    @Invoker("createLevel") void showcase$createLevel();
}
