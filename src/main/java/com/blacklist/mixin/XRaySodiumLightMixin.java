package com.blacklist.mixin;

import com.blacklist.module.modules.render.XRay;
import net.minecraft.client.render.model.BlockStateModel;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets={"net/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer"}, remap=false)
public abstract class XRaySodiumLightMixin {
    @Unique
    private boolean c;

    @Inject(method={"renderModel"}, at={@At(value="HEAD")}, require=0, remap=false)
    private void blacklist$xrayBlock(BlockStateModel blockStateModel, BlockState blockState, BlockPos blockPos, BlockPos blockPos2, CallbackInfo callbackInfo) {
        this.c = XRay.terrainSeeThrough() && XRay.isVisibleBlock(blockState.getBlock());
    }

    @ModifyArg(method={"renderModel"}, require=0, remap=false, at={@At(value="INVOKE", target="Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;prepareAoInfo(Z)V")})
    private boolean blacklist$xrayFlat(boolean bl) {
        return bl && !this.c;
    }

    @ModifyArg(method={"processQuad"}, index=2, require=0, remap=false, at={@At(value="INVOKE", target="Lnet/caffeinemc/mods/sodium/client/render/chunk/compile/pipeline/BlockRenderer;shadeQuad(Lnet/caffeinemc/mods/sodium/client/render/model/MutableQuadViewImpl;Lnet/caffeinemc/mods/sodium/client/model/light/LightMode;ZLnet/caffeinemc/mods/sodium/client/render/model/SodiumShadeMode;)V")})
    private boolean blacklist$xrayFullBright(boolean bl) {
        return bl || this.c;
    }
}

