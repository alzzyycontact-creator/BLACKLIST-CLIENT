package com.blacklist.mixin;

import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(MinecraftClient.class)
public interface ClientSessionAccessor {
    @Accessor("session") @Mutable void blacklist$setSession(Session session);
    @Accessor("gameProfileFuture") CompletableFuture<ProfileResult> blacklist$getProfileFuture();
    @Accessor("gameProfileFuture") @Mutable void blacklist$setProfileFuture(CompletableFuture<ProfileResult> profile);
}
