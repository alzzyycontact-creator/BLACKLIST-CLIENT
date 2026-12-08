/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.AutoGGFactory
 *  net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket
 *  net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.KillMessages;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;

public final class AutoGG
extends Module {
    private static final boolean F = AutoGG.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<KillMessages> m;
    private static Supplier<KillMessages> W;
    static final int SLOTS = 5;
    private static final Pattern D;
    private static AutoGG r;
    private final StringSetting[] w = this.X();
    private final ModeSetting x = this.addSetting(new ModeSetting("Order", "Which message to use when you have several", "Random", "Random", "In Order"));
    private final NumberSetting H = this.addSetting(new NumberSetting("Delay", "Wait this long after the kill before sending", 0.5, 0.0, 5.0, 0.1).decimalUnit("s"));
    private final NumberSetting O = this.addSetting(new NumberSetting("Cooldown", "Kills within this time of your last message get no message", 3.0, 1.0, 30.0, 0.5).decimalUnit("s"));
    private final KillMessages d = F ? null : new com.blacklist.loader.features.render.gu();
    private final KillMessages.Choice T = new Live();

    public AutoGG() {
        super("Auto GG", "Sends a chat message or command of your choice when you kill a player", Category.PLAYER, -1);
        r = this;
        this.x.visibleWhen(() -> this.D().size() > 1);
    }

    public static boolean pays(String string) {
        return D.matcher(string).find();
    }

    private StringSetting[] X() {
        StringSetting[] stringSettingArray = new StringSetting[5];
        stringSettingArray[0] = this.addSetting(new StringSetting("Message", "Sent after a kill. {player} becomes their name. Start with / to run a command. /pay is not allowed.", "gg {player}").placeholder("gg {player}").refusing(AutoGG::pays, "Auto GG cannot send /pay"));
        for (int i = 1; i < 5; ++i) {
            StringSetting stringSetting = stringSettingArray[i - 1];
            StringSetting stringSetting2 = this.addSetting(new StringSetting("Message " + (i + 1), "Another message to mix in. Leave empty to skip.", "").placeholder("Optional").refusing(AutoGG::pays, "Auto GG cannot send /pay"));
            stringSetting2.visibleWhen(() -> !((String)stringSetting.getValue()).isBlank() || !((String)stringSetting2.getValue()).isBlank());
            stringSettingArray[i] = stringSetting2;
        }
        return stringSettingArray;
    }

    public static AutoGG getInstance() {
        return r;
    }

    public List<Setting<?>> messageSettings() {
        ArrayList arrayList = new ArrayList(Arrays.asList(this.w));
        arrayList.add((StringSetting)((Object)this.x));
        return arrayList;
    }

    public List<Setting<?>> timingSettings() {
        return List.of(this.H, this.O);
    }

    @Override
    public List<String> getSearchAliases() {
        return List.of("Kill Message", "Kill Say", "Chat");
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
    }

    private List<String> D() {
        return Arrays.stream(this.w).map(Setting::getValue).filter(string -> !string.isBlank()).toList();
    }

    @Override
    public void onEnable() {
        BlacklistLog.info("AutoGG", "Enabled: {} message(s), server-confirmed kills only", this.D().size());
    }

    @Override
    public void onDisable() {
        KillMessages killMessages = this.M();
        if (killMessages != null) {
            killMessages.clear();
        }
    }

    public void onDamage(EntityDamageS2CPacket entityDamageS2CPacket) {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        KillMessages killMessages = this.F();
        if (killMessages != null) {
            killMessages.damage(entityDamageS2CPacket);
        }
    }

    public void onEntityEvent(EntityStatusS2CPacket entityStatusS2CPacket) {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        KillMessages killMessages = this.F();
        if (killMessages != null) {
            killMessages.entityEvent(entityStatusS2CPacket, this.T);
        }
    }

    @Override
    public void onTick() {
        KillMessages killMessages = this.F();
        if (killMessages != null) {
            killMessages.tick(this.T);
        }
    }

    private KillMessages F() {
        return F ? (m == null ? null : m.get()) : this.d;
    }

    private KillMessages M() {
        return F ? (W == null ? null : W.get()) : this.d;
    }

    public static void useStreamedMessages(Supplier<KillMessages> supplier, Supplier<KillMessages> supplier2) {
        if (!F) {
            throw new IllegalStateException("The streamed Auto GG host requires its bootstrap marker");
        }
        m = Objects.requireNonNull(supplier);
        W = Objects.requireNonNull(supplier2);
    }

    static {
        D = Pattern.compile("/\\s*(?:[\\w.-]+:)?e?pay(?![\\w])", 2);
    }

    private final class Live
    implements KillMessages.Choice {
        private Live() {
        }

        @Override
        public List<String> templates() {
            return AutoGG.this.D();
        }

        @Override
        public boolean random() {
            return AutoGG.this.x.is("Random");
        }

        @Override
        public double delay() {
            return (Double)AutoGG.this.H.getValue();
        }

        @Override
        public double cooldown() {
            return (Double)AutoGG.this.O.getValue();
        }
    }
}

