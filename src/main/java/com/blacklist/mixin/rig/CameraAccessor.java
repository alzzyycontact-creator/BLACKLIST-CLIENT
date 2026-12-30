package com.blacklist.mixin.rig;

import net.minecraft.util.math.Vec3d;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={Camera.class})
public interface CameraAccessor {
    @Accessor(value="pos")
    public Vec3d BlacklistRig$getPos();
}

