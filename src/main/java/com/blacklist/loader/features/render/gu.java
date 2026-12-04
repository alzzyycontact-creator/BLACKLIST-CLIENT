/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.KillMessages
 *  com.blacklist.loader.KillMessages$Choice
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.VisualClock
 *  com.blacklist.render.kill.KillAttribution
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.KillMessages;
import com.blacklist.loader.features.render.w_;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.VisualClock;
import com.blacklist.render.kill.KillAttribution;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;

public final class gu
implements KillMessages {
    private final KillAttribution h = new KillAttribution();
    private final w_ q = new w_();
    private int J = -1;

    public void clear() {
        this.h.clear();
        this.q.H();
    }

    public void damage(EntityDamageS2CPacket entityDamageS2CPacket) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Entity entity = minecraftClient.world.getEntityById(entityDamageS2CPacket.entityId());
        if (entity instanceof PlayerEntity && entity != minecraftClient.player) {
            this.h.damage((Object)entity, entityDamageS2CPacket.createDamageSource(minecraftClient.world).getAttacker() == minecraftClient.player, VisualClock.tickTime());
        }
    }

    public void entityEvent(EntityStatusS2CPacket entityStatusS2CPacket, KillMessages.Choice choice) {
        PlayerEntity playerEntity;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Entity entity = entityStatusS2CPacket.getEntity(minecraftClient.world);
        if (!(entity instanceof PlayerEntity) || (playerEntity = (PlayerEntity)entity) == minecraftClient.player) {
            return;
        }
        if (entityStatusS2CPacket.getStatus() == 35) {
            this.h.protectedFromDeath((Object)playerEntity);
            return;
        }
        if (entityStatusS2CPacket.getStatus() == 3 && this.h.death((Object)playerEntity, VisualClock.tickTime())) {
            this.B(playerEntity.getGameProfile().name(), choice);
        }
    }

    private void B(String string, KillMessages.Choice choice) {
        double d2 = VisualClock.tickTime();
        if (!this.q.i(d2)) {
            BlacklistLog.info((String)"AutoGG", (String)"Killed {}; no message because one is waiting or the cooldown is running", (Object[])new Object[]{string});
            return;
        }
        List list = choice.templates();
        if (list.isEmpty()) {
            BlacklistLog.info((String)"AutoGG", (String)"Killed {}; every message is empty", (Object[])new Object[]{string});
            return;
        }
        this.J = w_.r(list.size(), this.J, choice.random(), ThreadLocalRandom.current()::nextInt);
        w_.n n2 = w_.f((String)list.get(this.J), string);
        if (n2 == null) {
            BlacklistLog.info((String)"AutoGG", (String)"Killed {}; message {} has nothing it may send after cleaning (empty or /pay)", (Object[])new Object[]{string, this.J + 1});
            return;
        }
        this.q.E(n2, d2 + choice.delay());
        BlacklistLog.info((String)"AutoGG", (String)"Killed {}; {} queued for {}s from now", (Object[])new Object[]{string, n2.d() ? "command" : "message", choice.delay()});
    }

    public void tick(KillMessages.Choice choice) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d2 = VisualClock.tickTime();
        this.h.expire(d2, object -> {
            Entity entity;
            return object instanceof Entity && !(entity = (Entity)object).isRemoved() && entity.getEntityWorld() == minecraftClient.world;
        });
        w_.n n2 = this.q.T(d2, choice.cooldown());
        if (n2 == null) {
            return;
        }
        if (n2.d()) {
            minecraftClient.player.networkHandler.sendChatCommand(n2.A());
        } else {
            minecraftClient.player.networkHandler.sendChatMessage(n2.A());
        }
        BlacklistLog.info((String)"AutoGG", (String)"Sent {} ({} characters)", (Object[])new Object[]{n2.d() ? "command" : "message", n2.A().length()});
    }
}

