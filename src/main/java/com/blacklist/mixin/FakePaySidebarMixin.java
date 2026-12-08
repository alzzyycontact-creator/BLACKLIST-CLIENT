/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.llamalad7.mixinextras.injector.ModifyExpressionValue
 *  net.minecraft.text.Text
 *  net.minecraft.scoreboard.ScoreboardObjective
 *  net.minecraft.scoreboard.Team
 *  net.minecraft.scoreboard.Scoreboard
 *  net.minecraft.scoreboard.AbstractTeam
 *  net.minecraft.client.gui.hud.InGameHud
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.text.MutableText
 *  net.minecraft.scoreboard.ScoreboardEntry
 *  net.minecraft.scoreboard.number.NumberFormat
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package com.blacklist.mixin;

import com.blacklist.module.modules.player.FakePay;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.MutableText;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.number.NumberFormat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={InGameHud.class})
public class FakePaySidebarMixin {
    @ModifyExpressionValue(method={"method_55439"}, at={@At(value="INVOKE", target="Lnet/minecraft/scoreboard/Team;decorateName(Lnet/minecraft/scoreboard/AbstractTeam;Lnet/minecraft/text/Text;)Lnet/minecraft/text/MutableText;")})
    private MutableText y(MutableText mutableText, Scoreboard scoreboard, NumberFormat numberFormat, ScoreboardEntry scoreboardEntry) {
        Team team = scoreboard.getScoreHolderTeam(scoreboardEntry.owner());
        return FakePay.sidebarMoney(mutableText, null, scoreboardEntry.owner(), team == null ? "" : team.getName());
    }

    @ModifyExpressionValue(method={"method_55439"}, at={@At(value="INVOKE", target="Lnet/minecraft/scoreboard/ScoreboardEntry;formatted(Lnet/minecraft/scoreboard/number/NumberFormat;)Lnet/minecraft/text/MutableText;")})
    private MutableText I(MutableText mutableText, Scoreboard scoreboard, NumberFormat numberFormat, ScoreboardEntry scoreboardEntry) {
        Team team = scoreboard.getScoreHolderTeam(scoreboardEntry.owner());
        return FakePay.sidebarMoney(mutableText, (Text)Team.decorateName((AbstractTeam)team, (Text)scoreboardEntry.name()), scoreboardEntry.owner(), team == null ? "" : team.getName());
    }

    @Inject(method={"renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V"}, at={@At(value="RETURN")})
    private void diagnoseMoney(DrawContext drawContext, ScoreboardObjective scoreboardObjective, CallbackInfo callbackInfo) {
        FakePay.diagnoseSidebar(scoreboardObjective);
    }
}

