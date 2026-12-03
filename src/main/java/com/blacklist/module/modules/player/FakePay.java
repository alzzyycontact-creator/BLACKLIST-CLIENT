/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.blacklist.loader.features.donut.FakePayFactory
 *  net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
 *  net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents
 *  net.minecraft.text.Text
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.scoreboard.ScoreboardObjective
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.text.MutableText
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.player;

import com.google.gson.JsonObject;
import com.blacklist.command.PayCommand;
import com.blacklist.command.PayPacketGuard;
import com.blacklist.control.ControlServices;
import com.blacklist.loader.PaySimulation;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.minecraft.text.Text;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.MutableText;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class FakePay
extends Module {
    private static final boolean s = FakePay.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<PaySimulation> k;
    private static Supplier<PaySimulation> R;
    private static volatile FakePay Q;
    private volatile boolean v;
    private final BooleanSetting T = this.addSetting(new BooleanSetting("Spoof Money", "Replace sidebar, tab and /bal displays with your local fake balance", false));
    private final NumberSetting J = this.addSetting(new NumberSetting(this, "Fake Balance", "Starting fake money; click the value to enter an amount", 1000000.0, 0.0, 1.0E9, 0.01){

        @Override
        public String getValueAsString() {
            return BigDecimal.valueOf((Double)this.getValue()).stripTrailingZeros().toPlainString();
        }
    });
    private final NumberSetting O = this.addSetting(new NumberSetting("Balance Billions", "Whole billions in the submitted balance", 0.0, 0.0, 10000.0, 1.0));
    private final BooleanSetting z = this.addSetting(new BooleanSetting("Deduct Payments", "Subtract successful fake payments and reject amounts above the fake balance", true));
    private final NumberSetting i = this.addSetting(new NumberSetting("Tax", "Percent the server adds on top of each payment, paid by you", 2.0, 0.0, 25.0, 0.5).decimalUnit("%"));
    private final BooleanSetting P = this.addSetting(new BooleanSetting("Show Tax", "Name the tax in the payment confirmation", true));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Action Bar", "Also show the local payment above the hotbar", true));
    private final BooleanSetting u = this.addSetting(new BooleanSetting("Sound", "Play a local payment confirmation ding", true));
    private final BooleanSetting S = this.addSetting(new BooleanSetting("Hide Errors", "Hide local feedback for invalid /pay attempts and insufficient fake funds", false));
    private final PaySimulation.Host w = new PaySimulation.Host(){

        @Override
        public boolean spoofMoney() {
            return (Boolean)FakePay.this.T.getValue();
        }

        @Override
        public boolean deductPayments() {
            return (Boolean)FakePay.this.z.getValue();
        }

        @Override
        public boolean showTax() {
            return (Boolean)FakePay.this.P.getValue();
        }

        @Override
        public boolean actionBar() {
            return (Boolean)FakePay.this.p.getValue();
        }

        @Override
        public boolean sound() {
            return (Boolean)FakePay.this.u.getValue();
        }

        @Override
        public BigDecimal configuredBalance() {
            return FakePay.this.J();
        }

        @Override
        public BigDecimal taxOn(BigDecimal bigDecimal) {
            return FakePay.this.taxOn(bigDecimal);
        }

        @Override
        public Text errorMessage(String string) {
            return FakePay.this.errorMessage(string);
        }
    };
    private PaySimulation c;
    private PaySimulation M;

    public FakePay() {
        super("FakePay", "Shows fake /pay messages that only you can see", Category.PLAYER, -1);
        Q = this;
        this.J.visibleWhen(this.T::getValue).onChange(d -> this.u2());
        this.O.visibleWhen(() -> false).onChange(d -> this.u2());
        this.z.visibleWhen(this.T::getValue);
        this.P.visibleWhen(() -> (Double)this.i.getValue() > 0.0);
        this.T.onChange(bl -> this.u2());
        ClientSendMessageEvents.ALLOW_COMMAND.register(string -> !this.q(string));
        ClientSendMessageEvents.ALLOW_CHAT.register(string -> !string.strip().startsWith("/") || !this.q(string));
        ClientReceiveMessageEvents.MODIFY_GAME.register(FakePay::balanceMessage);
    }

    private boolean q(String string) {
        return PayCommand.intercept(this.u(), string, this::b, FakePay::R);
    }

    private boolean u() {
        return this.v && !ControlServices.legitPauses(this);
    }

    @Override
    public void enable() {
        this.v = true;
        super.enable();
        this.v = this.isEnabled();
    }

    @Override
    public void disable() {
        this.v = false;
        this.u2();
        super.disable();
    }

    private static void R(RuntimeException runtimeException) {
        BlacklistLog.error("FakePay", "Local simulation failed; payment remains blocked", runtimeException);
    }

    private void b(PayCommand.Attempt attempt) {
        MinecraftClient minecraftClient = FakePay.getMc();
        if (minecraftClient == null || minecraftClient.world == null || minecraftClient.player == null) {
            return;
        }
        PaySimulation paySimulation = this.W();
        if (paySimulation == null) {
            BlacklistLog.debug("FakePay", "Payment blocked; the local simulation is not attached, so nothing is shown", new Object[0]);
            return;
        }
        paySimulation.display(attempt);
    }

    public static Text message(PayCommand.Attempt attempt) {
        return FakePay.message(attempt, BigDecimal.ZERO);
    }

    public static Text message(PayCommand.Attempt attempt, BigDecimal bigDecimal) {
        if (!attempt.valid()) {
            throw new IllegalArgumentException("Invalid simulated payment");
        }
        MutableText mutableText = Text.literal((String)("You paid " + attempt.player() + " ")).styled(style -> style.withColor(0xFFFFFF)).append((Text)Text.literal((String)"$").styled(style -> style.withColor(64512))).append((Text)Text.literal((String)(" " + PayCommand.format(attempt.amount()))).styled(style -> style.withColor(0xFFFFFF)));
        if (bigDecimal.signum() <= 0) {
            return mutableText;
        }
        return mutableText.append((Text)Text.literal((String)" (+").styled(style -> style.withColor(0xAAAAAA))).append((Text)Text.literal((String)"$").styled(style -> style.withColor(64512))).append((Text)Text.literal((String)(" " + PayCommand.format(bigDecimal) + " tax)")).styled(style -> style.withColor(0xAAAAAA)));
    }

    public BigDecimal taxOn(BigDecimal bigDecimal) {
        return bigDecimal.multiply(BigDecimal.valueOf((Double)this.i.getValue())).movePointLeft(2).setScale(2, RoundingMode.HALF_UP);
    }

    private void u2() {
        PaySimulation paySimulation = this.Z();
        if (paySimulation != null) {
            paySimulation.reset();
        }
    }

    public NumberSetting balanceSetting() {
        return this.J;
    }

    private BigDecimal J() {
        return BigDecimal.valueOf((Double)this.O.getValue()).scaleByPowerOfTen(9).add(BigDecimal.valueOf((Double)this.J.getValue())).min(PayCommand.MAX_BALANCE);
    }

    public String balanceInput() {
        return this.J().stripTrailingZeros().toPlainString();
    }

    public static void migrate(JsonObject jsonObject) {
        if (jsonObject.has("Fake Balance") && !jsonObject.has("Balance Billions")) {
            jsonObject.addProperty("Balance Billions", (Number)0);
        }
    }

    public String submitBalance(String string) {
        try {
            BigDecimal bigDecimal = PayCommand.parseBalance(string);
            BigDecimal bigDecimal2 = BigDecimal.valueOf(1000000000L);
            this.J.setValue(bigDecimal.remainder(bigDecimal2).doubleValue());
            this.O.setValue(bigDecimal.divideToIntegralValue(bigDecimal2).doubleValue());
            return "";
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return illegalArgumentException.getMessage();
        }
    }

    public String balanceStatus() {
        PaySimulation paySimulation;
        MinecraftClient minecraftClient = FakePay.getMc();
        boolean bl = this.u() && (Boolean)this.T.getValue() != false && minecraftClient != null && minecraftClient.world != null;
        PaySimulation paySimulation2 = paySimulation = bl ? this.W() : this.Z();
        BigDecimal bigDecimal = paySimulation == null ? this.J() : paySimulation.shownBalance(bl ? minecraftClient.world : null);
        return "Balance: $ " + PayCommand.format(bigDecimal);
    }

    public Text errorMessage(String string) {
        return (Boolean)this.S.getValue() != false ? null : Text.literal((String)("[Blacklist/FakePay] " + string)).styled(style -> style.withColor(15834027));
    }

    public static MutableText sidebarMoney(MutableText mutableText, Text text) {
        return FakePay.sidebarMoney(mutableText, text, "", "");
    }

    public static MutableText sidebarMoney(MutableText mutableText, Text text, String string, String string2) {
        FakePay fakePay = Q;
        MinecraftClient minecraftClient = FakePay.getMc();
        if (fakePay == null || !fakePay.u() || !((Boolean)fakePay.T.getValue()).booleanValue() || minecraftClient == null || minecraftClient.world == null) {
            return mutableText;
        }
        PaySimulation paySimulation = fakePay.W();
        return paySimulation == null ? mutableText : paySimulation.sidebarMoney(minecraftClient.world, mutableText, text, string, string2);
    }

    public static Text tabMoney(Text text) {
        FakePay fakePay = Q;
        MinecraftClient minecraftClient = FakePay.getMc();
        if (text == null || fakePay == null || !fakePay.u() || !((Boolean)fakePay.T.getValue()).booleanValue() || minecraftClient == null || minecraftClient.world == null) {
            return text;
        }
        PaySimulation paySimulation = fakePay.W();
        return paySimulation == null ? text : paySimulation.tabMoney(minecraftClient.world, text);
    }

    public static Text balanceMessage(Text text, boolean bl) {
        FakePay fakePay = Q;
        MinecraftClient minecraftClient = FakePay.getMc();
        if (text == null || fakePay == null || !fakePay.u() || !((Boolean)fakePay.T.getValue()).booleanValue() || minecraftClient == null || minecraftClient.world == null) {
            return text;
        }
        PaySimulation paySimulation = fakePay.W();
        return paySimulation == null ? text : paySimulation.balanceMessage(minecraftClient.world, text, bl);
    }

    public static void diagnoseSidebar(ScoreboardObjective scoreboardObjective) {
        FakePay fakePay = Q;
        MinecraftClient minecraftClient = FakePay.getMc();
        if (fakePay == null || !fakePay.u() || !((Boolean)fakePay.T.getValue()).booleanValue() || minecraftClient == null || minecraftClient.world == null) {
            return;
        }
        PaySimulation paySimulation = fakePay.W();
        if (paySimulation != null) {
            paySimulation.diagnoseSidebar(minecraftClient.world, scoreboardObjective);
        }
    }

    public static boolean blockPacket(Packet<?> packet2) {
        FakePay fakePay = Q;
        if (fakePay == null || !fakePay.u()) {
            return false;
        }
        String string = PayPacketGuard.payment(packet2);
        if (string == null) {
            return false;
        }
        return PayCommand.intercept(true, string, attempt -> {
            MinecraftClient minecraftClient = FakePay.getMc();
            if (minecraftClient == null) {
                return;
            }
            ClientWorld clientWorld = minecraftClient.world;
            ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
            minecraftClient.execute(() -> {
                if (clientWorld == null || minecraftClient.world != clientWorld || minecraftClient.player != clientPlayerEntity || !fakePay.u()) {
                    return;
                }
                try {
                    fakePay.b((PayCommand.Attempt)attempt);
                }
                catch (RuntimeException runtimeException) {
                    FakePay.R(runtimeException);
                }
            });
            BlacklistLog.debug("FakePay", "Final outgoing payment packet blocked", new Object[0]);
        }, FakePay::R);
    }

    private PaySimulation W() {
        PaySimulation paySimulation;
        if (s) {
            paySimulation = k == null ? null : k.get();
        } else {
            if (this.c == null) {
                this.c = null;
            }
            paySimulation = this.c;
        }
        if (paySimulation != this.M) {
            this.M = paySimulation;
            if (paySimulation != null) {
                paySimulation.attach(this.w);
            }
        }
        return paySimulation;
    }

    private PaySimulation Z() {
        PaySimulation paySimulation = s ? (R == null ? null : R.get()) : this.c;
        return paySimulation != null && paySimulation == this.M ? paySimulation : null;
    }

    public static void useStreamedSimulation(Supplier<PaySimulation> supplier, Supplier<PaySimulation> supplier2) {
        if (!s) {
            throw new IllegalStateException("The streamed Fake Pay host requires its bootstrap marker");
        }
        k = Objects.requireNonNull(supplier);
        R = Objects.requireNonNull(supplier2);
    }

    @Override
    public void onEnable() {
        this.u2();
        BlacklistLog.info("FakePay", "Local /pay simulation active; valid and invalid payment attempts are blocked", new Object[0]);
    }

    @Override
    public void onDisable() {
        this.u2();
        if (!this.isEnabled()) {
            this.v = false;
        }
        BlacklistLog.debug("FakePay", "Runtime released; command guard follows enabled preference", new Object[0]);
    }
}

