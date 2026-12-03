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
        Packet<?> packet2 = packet;
        Objects.requireNonNull(packet2);
        Packet<?> packet3 = packet2;
        int n = 0;
        String string = switch (SwitchBootstraps.typeSwitch("typeSwitch", new Object[]{CommandExecutionC2SPacket.class, ChatCommandSignedC2SPacket.class, ChatMessageC2SPacket.class}, packet3, n)) {
            case 0 -> {
                CommandExecutionC2SPacket var4_3 = (CommandExecutionC2SPacket)packet3;
                yield var4_3.comp_808();
            }
            case 1 -> {
                ChatCommandSignedC2SPacket var5_4 = (ChatCommandSignedC2SPacket)packet3;
                yield var5_4.comp_2532();
            }
            case 2 -> {
                ChatMessageC2SPacket var6_5 = (ChatMessageC2SPacket)packet3;
                if (var6_5.chatMessage().strip().startsWith("/")) {
                    yield var6_5.chatMessage();
                }
                yield null;
            }
            default -> null;
        };
        return PayCommand.isPayment(string) ? string : null;
    }
}

