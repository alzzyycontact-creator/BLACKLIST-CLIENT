package com.blacklist.command;

import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket;
import net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket;
import net.minecraft.network.packet.c2s.play.ChatCommandSignedC2SPacket;

public final class PayPacketGuard {
    private PayPacketGuard() {
    }

    public static String payment(Packet<?> packet) {
        String string = null;
        if (packet instanceof CommandExecutionC2SPacket command) string = command.command();
        else if (packet instanceof ChatCommandSignedC2SPacket command) string = command.command();
        else if (packet instanceof ChatMessageC2SPacket message && message.chatMessage().strip().startsWith("/")) string = message.chatMessage();
        return PayCommand.isPayment(string) ? string : null;
    }
}

