package vamp.showcase.mixin;
import vamp.showcase.Showcase;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
@Mixin(Camera.class)
public class CameraOrbitMixin {
    @ModifyArg(method="update",at=@At(value="INVOKE",target="Lnet/minecraft/client/render/Camera;setRotation(FF)V"),index=0)
    private float showcase$orbit(float yaw) { return yaw + Showcase.orbit(); }
}
