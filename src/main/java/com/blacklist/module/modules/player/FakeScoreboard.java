/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.visuals.SidebarFactory
 *  net.minecraft.text.Text
 *  net.minecraft.text.Style
 *  net.minecraft.scoreboard.ScoreboardObjective
 *  net.minecraft.scoreboard.Team
 *  net.minecraft.scoreboard.Scoreboard
 *  net.minecraft.scoreboard.ScoreboardCriterion
 *  net.minecraft.scoreboard.ScoreboardCriterion$RenderType
 *  net.minecraft.text.TextColor
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.scoreboard.ScoreboardDisplaySlot
 *  net.minecraft.scoreboard.ScoreAccess
 *  net.minecraft.scoreboard.ScoreHolder
 *  net.minecraft.scoreboard.number.BlankNumberFormat
 *  net.minecraft.scoreboard.number.NumberFormat
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.SidebarLines;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.StringSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.text.Text;
import net.minecraft.text.Style;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.Team;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.text.TextColor;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.scoreboard.ScoreboardDisplaySlot;
import net.minecraft.scoreboard.ScoreAccess;
import net.minecraft.scoreboard.ScoreHolder;
import net.minecraft.scoreboard.number.BlankNumberFormat;
import net.minecraft.scoreboard.number.NumberFormat;

public final class FakeScoreboard
extends Module {
    private static final String T = "blacklist_fakesb";
    private static final String f = "blacklist_sb_";
    private static final String r = "blacklist";
    private static final boolean h = FakeScoreboard.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SidebarLines> m;
    private final StringSetting H = this.addSetting(FakeScoreboard.C("Title", "Sidebar heading"));
    private final BooleanSetting G = this.addSetting(new BooleanSetting("Money", "Show the money row", true));
    private final StringSetting i = this.addSetting(FakeScoreboard.C("Money Amount", "Money text; numbers like 1500 or 2.5m are shortened"));
    private final BooleanSetting b = this.addSetting(new BooleanSetting("Shards", "Show the shards row", true));
    private final StringSetting j = this.addSetting(FakeScoreboard.C("Shards Amount", "Shards text"));
    private final BooleanSetting S = this.addSetting(new BooleanSetting("Kills", "Show the kills row", true));
    private final StringSetting K = this.addSetting(FakeScoreboard.C("Kills Amount", "Kills text"));
    private final BooleanSetting P = this.addSetting(new BooleanSetting("Deaths", "Show the deaths row", true));
    private final StringSetting c = this.addSetting(FakeScoreboard.C("Deaths Amount", "Deaths text"));
    private final BooleanSetting J = this.addSetting(new BooleanSetting("Playtime", "Show the playtime row", true));
    private final StringSetting B = this.addSetting(FakeScoreboard.C("Playtime Amount", "Playtime text"));
    private final List<String> u = new ArrayList<String>();
    private ScoreboardObjective O;
    private long z;

    public FakeScoreboard() {
        super("Fake Scoreboard", "Replaces the sidebar scoreboard with stats you set", Category.PLAYER, -1);
        this.i.visibleWhen(this.G::getValue);
        this.j.visibleWhen(this.b::getValue);
        this.K.visibleWhen(this.S::getValue);
        this.c.visibleWhen(this.P::getValue);
        this.B.visibleWhen(this.J::getValue);
    }

    private static StringSetting C(String string, String string2) {
        return new StringSetting(string, string2, r).placeholder("Text");
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    @Override
    public void onEnable() {
        this.z = 0L;
        this.S();
    }

    @Override
    public void onDisable() {
        ClientWorld clientWorld = FakeScoreboard.getMc().world;
        if (clientWorld != null) {
            Scoreboard scoreboard2 = clientWorld.getScoreboard();
            this.L(scoreboard2);
            FakeScoreboard.a(scoreboard2);
            scoreboard2.setObjectiveSlot(ScoreboardDisplaySlot.SIDEBAR, this.O == null ? null : scoreboard2.getNullableObjective(this.O.getName()));
        }
        this.u.clear();
        this.O = null;
    }

    @Override
    public void onTick() {
        long l = System.currentTimeMillis();
        if (l - this.z < 1000L) {
            return;
        }
        this.z = l;
        this.S();
    }

    private void S() {
        ClientWorld clientWorld = FakeScoreboard.getMc().world;
        if (clientWorld == null) {
            return;
        }
        SidebarLines sidebarLines = FakeScoreboard.sidebar();
        if (sidebarLines == null) {
            return;
        }
        Scoreboard scoreboard2 = clientWorld.getScoreboard();
        ScoreboardObjective scoreboardObjective = scoreboard2.getObjectiveForSlot(ScoreboardDisplaySlot.SIDEBAR);
        if (scoreboardObjective != null && !T.equals(scoreboardObjective.getName())) {
            this.O = scoreboardObjective;
        }
        this.L(scoreboard2);
        FakeScoreboard.a(scoreboard2);
        ScoreboardObjective scoreboardObjective2 = scoreboard2.addObjective(T, ScoreboardCriterion.DUMMY, FakeScoreboard.Q((String)this.H.getValue()), ScoreboardCriterion.RenderType.INTEGER, false, (NumberFormat)BlankNumberFormat.INSTANCE);
        scoreboard2.setObjectiveSlot(ScoreboardDisplaySlot.SIDEBAR, scoreboardObjective2);
        List<Text> list = sidebarLines.lines(new SidebarLines.Rows((Boolean)this.G.getValue(), (String)this.i.getValue(), (Boolean)this.b.getValue(), (String)this.j.getValue(), (Boolean)this.S.getValue(), (String)this.K.getValue(), (Boolean)this.P.getValue(), (String)this.c.getValue(), (Boolean)this.J.getValue(), (String)this.B.getValue()));
        for (int i = 0; i < list.size(); ++i) {
            String string = f + i;
            this.u.add(string);
            Team team = scoreboard2.getTeam(string);
            if (team != null) {
                scoreboard2.removeTeam(team);
            }
            Team team2 = scoreboard2.addTeam(string);
            team2.setPrefix(list.get(i));
            String string2 = "\u00a7" + Integer.toHexString(i);
            ScoreAccess scoreAccess = scoreboard2.getOrCreateScore(ScoreHolder.fromName((String)string2), scoreboardObjective2);
            scoreAccess.setScore(list.size() - i);
            scoreAccess.setNumberFormat((NumberFormat)BlankNumberFormat.INSTANCE);
            scoreboard2.addScoreHolderToTeam(string2, team2);
        }
    }

    private void L(Scoreboard scoreboard2) {
        for (String string : this.u) {
            Team team = scoreboard2.getTeam(string);
            if (team == null) continue;
            scoreboard2.removeTeam(team);
        }
        this.u.clear();
    }

    private static void a(Scoreboard scoreboard2) {
        ScoreboardObjective scoreboardObjective = scoreboard2.getNullableObjective(T);
        if (scoreboardObjective != null) {
            scoreboard2.removeObjective(scoreboardObjective);
        }
    }

    public static SidebarLines sidebar() {
        return h ? (m == null ? null : m.get()) : com.blacklist.loader.features.visuals.q.O;
    }

    public static void useStreamedLines(Supplier<SidebarLines> supplier) {
        if (!h) {
            throw new IllegalStateException("The streamed Fake Scoreboard host requires its bootstrap marker");
        }
        m = Objects.requireNonNull(supplier);
    }

    private static Text Q(String string) {
        return Text.literal((String)(string == null ? "" : string)).setStyle(Style.EMPTY.withColor(TextColor.fromRgb((int)0xFFFFFF)));
    }
}

