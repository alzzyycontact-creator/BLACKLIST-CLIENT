package com.blacklist.mixin.cosmetic;

import java.util.List;
import java.util.Map;
import net.minecraft.client.model.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value={ModelPart.class})
public interface WalkModelPartAccess {
    @Accessor(value="children")
    public Map<String, ModelPart> blacklistWalkChildren();

    @Accessor(value="cuboids")
    public List<ModelPart.Cuboid> blacklistWalkCubes();
}

