package com.blacklist.mixin;

import com.blacklist.module.modules.combat.IgnoreEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.function.Predicate;
import net.minecraft.entity.Entity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value={ClientPlayerEntity.class})
public class BlacklistEntityPickMixin {
    @ModifyExpressionValue(method={"getCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;"}, at={@At(value="FIELD", target="Lnet/minecraft/predicate/entity/EntityPredicates;CAN_HIT:Ljava/util/function/Predicate;")})
    private static Predicate<Entity> Y(Predicate<Entity> predicate) {
        if (!MinecraftClient.getInstance().options.useKey.isPressed()) {
            return predicate;
        }
        return predicate.and(entity -> !IgnoreEntity.ignores(entity));
    }

    @ModifyExpressionValue(method={"getCrosshairTarget(FLnet/minecraft/entity/Entity;)Lnet/minecraft/util/hit/HitResult;"}, at={@At(value="FIELD", target="Lnet/minecraft/predicate/entity/EntityPredicates;CAN_HIT:Ljava/util/function/Predicate;")})
    private Predicate<Entity> T(Predicate<Entity> predicate) {
        return BlacklistEntityPickMixin.Y(predicate);
    }
}

