/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.command.PayCommand
 *  com.blacklist.command.PayCommand$Attempt
 *  com.blacklist.loader.PaySimulation
 *  com.blacklist.loader.PaySimulation$Host
 *  com.blacklist.module.modules.player.FakePay
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.command.PayCommand;
import com.blacklist.loader.PaySimulation;
import com.blacklist.loader.features.donut.v;
import com.blacklist.module.modules.player.FakePay;
import com.blacklist.render.BlacklistLog;
import java.math.BigDecimal;
import java.util.List;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.MutableText;
import net.minecraft.scoreboard.ScoreboardEntry;
import net.minecraft.scoreboard.number.StyledNumberFormat;

public final class lq
implements PaySimulation {
    private PaySimulation.Host N;
    private final v w = new v();
    private Object Q;
    private boolean o;
    private boolean x;
    private boolean t;
    private boolean z;
    private long y;
    private boolean A;

    public void attach(PaySimulation.Host host) {
        this.N = host;
        this.w.t(host.configuredBalance());
    }

    public void display(PayCommand.Attempt attempt) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient == null || minecraftClient.world == null || minecraftClient.player == null) {
            return;
        }
        if (!attempt.valid()) {
            Text text = this.N.errorMessage(attempt.error());
            if (text != null) {
                minecraftClient.getMessageHandler().onGameMessage(text, false);
            }
            BlacklistLog.debug((String)"FakePay", (String)"Invalid payment attempt consumed locally", (Object[])new Object[0]);
            return;
        }
        if (this.N.spoofMoney() && this.N.deductPayments()) {
            this.f(minecraftClient.world);
            if (!this.w.O(attempt.amount().add(this.N.taxOn(attempt.amount())))) {
                Text text2 = this.N.errorMessage("Not enough fake money. Balance: $ " + PayCommand.format((BigDecimal)this.w.E()));
                if (text2 != null) {
                    minecraftClient.getMessageHandler().onGameMessage(text2, false);
                }
                BlacklistLog.debug((String)"FakePay", (String)"Payment rejected locally: insufficient fake balance", (Object[])new Object[0]);
                return;
            }
            BlacklistLog.debug((String)"FakePay", (String)"Local fake balance after payment: {}", (Object[])new Object[]{this.w.E()});
        }
        Text text3 = FakePay.message((PayCommand.Attempt)attempt, (BigDecimal)(this.N.showTax() ? this.N.taxOn(attempt.amount()) : BigDecimal.ZERO));
        minecraftClient.getMessageHandler().onGameMessage(text3, false);
        if (this.N.actionBar()) {
            minecraftClient.player.sendMessage(text3, true);
        }
        if (this.N.sound()) {
            minecraftClient.player.playSound(SoundEvents.ENTITY_ARROW_HIT_PLAYER, 1.0f, 1.0f);
        }
        BlacklistLog.debug((String)"FakePay", (String)"Simulated payment shown locally; nothing sent", (Object[])new Object[0]);
    }

    public void reset() {
        this.Q = null;
        this.o = false;
        this.x = false;
        this.t = false;
        this.z = false;
        this.y = 0L;
        this.A = false;
        if (this.N != null) {
            this.w.t(this.N.configuredBalance());
        }
    }

    private void f(Object object) {
        if (this.Q == object) {
            return;
        }
        this.w.t(this.N.configuredBalance());
        this.Q = object;
        this.o = false;
        this.x = false;
        this.t = false;
        this.z = false;
        this.y = 0L;
        this.A = false;
    }

    public BigDecimal shownBalance(Object object) {
        if (object != null) {
            this.f(object);
        }
        return this.Q == null ? this.N.configuredBalance() : this.w.E();
    }

    public MutableText sidebarMoney(Object object, MutableText mutableText, Text text, String string, String string2) {
        MutableText mutableText2 = null;
        this.f(object);
        MutableText mutableText3 = text == null ? v.g(mutableText, this.w.E(), string, string2) : (mutableText2 = v.g(text, string, string2) ? v.E(mutableText, this.w.E()) : mutableText);
        if (mutableText2 != mutableText && !this.o) {
            this.o = true;
            BlacklistLog.info((String)"FakePay", (String)"Money sidebar row matched; local display override active", (Object[])new Object[0]);
        }
        return mutableText2;
    }

    public Text tabMoney(Object object, Text text) {
        this.f(object);
        Text text2 = v.H(text, this.w.E());
        if (text2 != text && !this.x) {
            this.x = true;
            BlacklistLog.info((String)"FakePay", (String)"Tab footer money matched; shared local balance override active", (Object[])new Object[0]);
        }
        return text2;
    }

    public Text balanceMessage(Object object, Text text, boolean bl) {
        this.f(object);
        Text text2 = v.Q(text, this.w.E());
        if (text2 != text && !(!bl ? this.t : this.z)) {
            if (bl) {
                this.z = true;
            } else {
                this.t = true;
            }
            BlacklistLog.info((String)"FakePay", (String)"Balance response matched in {}; shared local balance override active", (Object[])new Object[]{bl ? "action bar" : "chat"});
        }
        return text2;
    }

    public void diagnoseSidebar(Object object, ScoreboardObjective scoreboardObjective) {
        this.f(object);
        if (this.o || this.A) {
            return;
        }
        long l5 = System.nanoTime();
        if (this.y == 0L) {
            this.y = l5;
            return;
        }
        if (l5 - this.y < 3000000000L) {
            return;
        }
        Scoreboard scoreboard = scoreboardObjective.getScoreboard();
        List<ScoreboardEntry> list = scoreboard.getScoreboardEntries(scoreboardObjective).stream().filter(scoreboardEntry -> !scoreboardEntry.hidden()).limit(15L).toList();
        if (list.isEmpty()) {
            return;
        }
        this.A = true;
        BlacklistLog.warn((String)"FakePay", (String)"No money row matched after 3 seconds; received sidebar snapshot follows", (Object[])new Object[0]);
        for (ScoreboardEntry scoreboardEntry2 : list) {
            Team team2 = scoreboard.getScoreHolderTeam(scoreboardEntry2.owner());
            MutableText mutableText = Team.decorateName(team2, scoreboardEntry2.name());
            MutableText mutableText2 = scoreboardEntry2.formatted(scoreboardObjective.getNumberFormatOr(StyledNumberFormat.RED));
            BlacklistLog.info((String)"FakePay", (String)"Sidebar owner={} team={} label={} value={}", (Object[])new Object[]{lq.X(scoreboardEntry2.owner()), lq.X(team2 == null ? "" : team2.getName()), lq.X(mutableText.getString()), lq.X(mutableText2.getString())});
        }
    }

    private static String X(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        string.codePoints().limit(160L).forEach(n2 -> {
            if (n2 < 32 || n2 > 126) {
                stringBuilder.append(String.format("\\u{%04x}", n2));
            } else {
                stringBuilder.appendCodePoint(n2);
            }
        });
        return stringBuilder.toString();
    }
}

