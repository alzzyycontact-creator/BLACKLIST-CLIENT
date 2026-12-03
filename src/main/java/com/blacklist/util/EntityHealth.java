/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.text.Text
 *  net.minecraft.scoreboard.ScoreboardObjective
 *  net.minecraft.scoreboard.Scoreboard
 *  net.minecraft.scoreboard.ScoreboardCriterion$RenderType
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.scoreboard.ScoreboardDisplaySlot
 *  net.minecraft.scoreboard.ReadableScoreboardScore
 *  net.minecraft.scoreboard.ScoreHolder
 */
package com.blacklist.util;

import com.blacklist.render.BlacklistLog;
import java.util.Locale;
import java.util.regex.Pattern;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ReadableScoreboardScore;
import net.minecraft.scoreboard.ScoreHolder;

public final class EntityHealth {
    private static final Pattern I = Pattern.compile("\\bhp\\b");
    private static final TitleCheck y = new TitleCheck();
    private static final TitleCheck V = new TitleCheck();
    private static boolean k;

    private EntityHealth() {
    }

    public static float current(LivingEntity livingEntity) {
        PlayerEntity playerEntity;
        float f = livingEntity.getHealth();
        if (!(livingEntity instanceof PlayerEntity) || (playerEntity = (PlayerEntity)livingEntity) == MinecraftClient.getInstance().player) {
            return f;
        }
        int n = EntityHealth.O(playerEntity);
        if (n <= 0) {
            return f;
        }
        float f2 = Math.max(0.0f, livingEntity.getAbsorptionAmount());
        if (Math.abs((double)n - Math.ceil(f)) <= 1.0 || Math.abs((double)n - Math.ceil(f + f2)) <= 1.0) {
            return f;
        }
        if (!k) {
            k = true;
            BlacklistLog.info("ESP", "Synced health {} disagrees with scoreboard health {}; using scoreboard", Float.valueOf(f), n);
        }
        return Math.min((float)n, Math.max(1.0f, livingEntity.getMaxHealth()));
    }

    public static double ratio(LivingEntity livingEntity) {
        return Math.clamp(EntityHealth.current(livingEntity) / Math.max(1.0f, livingEntity.getMaxHealth()), 0.0f, 1.0f);
    }

    private static int O(PlayerEntity playerEntity) {
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        if (clientWorld == null) {
            return -1;
        }
        Scoreboard scoreboard2 = clientWorld.getScoreboard();
        int n = EntityHealth.O(scoreboard2, scoreboard2.getObjectiveForSlot(ScoreboardDisplaySlot.field_45158), y, playerEntity);
        return n > 0 ? n : EntityHealth.O(scoreboard2, scoreboard2.getObjectiveForSlot(ScoreboardDisplaySlot.field_45156), V, playerEntity);
    }

    private static int O(Scoreboard scoreboard2, ScoreboardObjective scoreboardObjective, TitleCheck titleCheck, PlayerEntity playerEntity) {
        if (scoreboardObjective == null || !titleCheck.tracksHealth(scoreboardObjective)) {
            return -1;
        }
        ReadableScoreboardScore readableScoreboardScore = scoreboard2.getScore((ScoreHolder)playerEntity, scoreboardObjective);
        return readableScoreboardScore == null ? -1 : readableScoreboardScore.getScore();
    }

    private static final class TitleCheck {
        private ScoreboardObjective t;
        private Text c;
        private boolean L;

        private TitleCheck() {
        }

        boolean tracksHealth(ScoreboardObjective scoreboardObjective) {
            if (scoreboardObjective.getRenderType() == ScoreboardCriterion$RenderType.field_1471) {
                return true;
            }
            Text text = scoreboardObjective.getDisplayName();
            if (scoreboardObjective == this.t && text == this.c) {
                return this.L;
            }
            String string = text.getString().toLowerCase(Locale.ROOT);
            this.t = scoreboardObjective;
            this.c = text;
            this.L = string.contains("\u2764") || string.contains("\u2665") || string.contains("health") || I.matcher(string).find();
            return this.L;
        }
    }
}

