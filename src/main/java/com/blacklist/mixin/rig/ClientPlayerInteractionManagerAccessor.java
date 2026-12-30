package com.blacklist.mixin.rig;

import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.SequencedPacketCreator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value={ClientPlayerInteractionManager.class})
public interface ClientPlayerInteractionManagerAccessor {
    @Invoker(value="syncSelectedSlot")
    public void blacklistRig$syncSelectedSlot();

    @Invoker(value="sendSequencedPacket")
    public void blacklistRig$sendSequencedPacket(ClientWorld var1, SequencedPacketCreator var2);
}

