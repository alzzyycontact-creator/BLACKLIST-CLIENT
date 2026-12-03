/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.ChatMessageC2SPacket
 *  net.minecraft.network.packet.c2s.play.CommandExecutionC2SPacket
 *  net.minecraft.network.packet.c2s.play.ChatCommandSignedC2SPacket
 */
package com.blacklist.command;

import com.blacklist.command.PayCommand;
import java.lang.runtime.SwitchBootstraps;
import java.util.Objects;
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

