/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.automation.ElytraPilotFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 */
package com.blacklist.bot;

import com.blacklist.bot.BotPanel;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.PilotFlight;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;

public final class ElytraPilot
extends WorldAutomation
implements BotPanel {
    private static ElytraPilot O;
    private static boolean m;
    public static final List<String> PRICE_LIMITS;
    public static final List<String> TRIP_BUDGETS;
    private final StringSetting Q = this.addSetting(new StringSetting("Destination", "Where to fly, as X Z (for example 1200 -3400). X Y Z works too; the height is not used", "").placeholder("X Z"));
    private final NumberSetting N = this.number("Flight Height", "Height to cruise at. Lower on long trips over flat land saves rockets; higher clears mountains and loads fewer chunks", 290.0, 180.0, 320.0, 10.0);
    private final BooleanSetting J = this.flag("Auto Mending", "Land on the way and throw XP bottles from your hotbar to repair a Mending elytra long before it can break", true);
    private final BooleanSetting p = this.flag("Log Off On Arrival", "Leave the server after landing, with a trip summary. Also leaves if the trip has to stop. Never in singleplayer", true);
    private final BooleanSetting A = this.flag("Waypoint Line", "Draw the planned flight, a beacon at the destination and the landing spot", true);
    private final BooleanSetting i = this.flag("Status Card", "Show a card at the top of the screen with distance, time left, rockets and elytra health", true);
    private final ModeSetting k = this.addSetting(new ModeSetting("Notifications", "How the pilot tells you what it is doing", "Toast", "Toast", "Chat", "Off"));
    private final BooleanSetting H = this.flag("Auto Buy Rockets", "On DonutSMP, buy Flight Duration 3 rockets from /ah on the ground when you run low, within the price limit and budget", false);
    private final NumberSetting u = this.number("Rocket Stacks", "How many stacks of rockets to keep; it buys up to this many", 3.0, 1.0, 3.0, 1.0);
    private final BooleanSetting D = this.flag("Auto Buy XP Bottles", "On DonutSMP, buy XP bottles from /ah on the ground to mend a Mending elytra, within the price limit and budget", false);
    private final NumberSetting x = this.number("XP Bottle Stacks", "How many stacks of XP bottles to keep; it buys up to this many", 2.0, 1.0, 3.0, 1.0);
    private final ModeSetting F = this.addSetting(new ModeSetting("Price Limit", "Most it pays per stack of 64. Cheap: rockets $35K, XP $320K. Normal: rockets $60K, XP $450K. High: rockets $150K, XP $700K", "Normal", (String[])PRICE_LIMITS.toArray(String[]::new)));
    private final ModeSetting t = this.addSetting(new ModeSetting("Trip Budget", "Most money it spends on one trip", "$2M", (String[])TRIP_BUDGETS.toArray(String[]::new)));
    private final PilotFlight.Settings d;
    private static final boolean n;
    private static Supplier<PilotFlight> l;
    private static Supplier<PilotFlight> K;
    private PilotFlight z;
    private PilotFlight g;
    private PilotFlight U;

    public ElytraPilot() {
        super("Auto Elytra Pilot", "Flies you to an X Z spot on an elytra. It handles takeoff, landing, rockets and stops to mend");
        O = this;
        this.Q.label("Destination (X Z)");
        this.u.visibleWhen(this.H::getValue);
        this.x.visibleWhen(this.D::getValue);
        this.F.visibleWhen(() -> (Boolean)this.H.getValue() != false || (Boolean)this.D.getValue() != false);
        this.t.visibleWhen(() -> (Boolean)this.H.getValue() != false || (Boolean)this.D.getValue() != false);
        this.d = new PilotFlight.Settings(this.Q, this.N, this.J, this.p, this.A, this.i, this.k, this.H, this.u, this.D, this.x, this.F, this.t);
        if (!m) {
            m = true;
            ClientReceiveMessageEvents.GAME.register((text, bl) -> {
                ElytraPilot elytraPilot = O;
                if (bl || elytraPilot == null) {
                    return;
                }
                PilotFlight pilotFlight = elytraPilot.Q();
                if (pilotFlight != null) {
                    pilotFlight.chat(text);
                }
            });
            ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> {
                ElytraPilot elytraPilot = O;
                if (elytraPilot == null) {
                    return;
                }
                PilotFlight pilotFlight = elytraPilot.e();
                if (pilotFlight != null) {
                    pilotFlight.clientTick();
                }
            });
            WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> {
                ElytraPilot elytraPilot = O;
                if (elytraPilot != null) {
                    elytraPilot.A();
                }
            });
        }
    }

    public static ElytraPilot getInstance() {
        return O;
    }

    @Override
    public boolean allowsScreenInteractions() {
        return mc == null || !(MinecraftClient.getInstance().currentScreen instanceof HandledScreen);
    }

    @Override
    public void disable() {
        PilotFlight pilotFlight = this.Q();
        if (pilotFlight != null) {
            pilotFlight.turnOff(() -> super.disable());
        } else {
            super.disable();
        }
    }

    public static double[] parseDestination(String string) {
        if (string == null) {
            return null;
        }
        String[] stringArray = string.trim().replace(',', ' ').split("\\s+");
        if (stringArray.length != 2 && stringArray.length != 3) {
            return null;
        }
        double[] dArray = new double[stringArray.length];
        try {
            for (int i = 0; i < stringArray.length; ++i) {
                dArray[i] = Double.parseDouble(stringArray[i]);
            }
        }
        catch (NumberFormatException numberFormatException) {
            return null;
        }
        double d = dArray[0];
        double d2 = dArray[stringArray.length - 1];
        if (!Double.isFinite(d) || !Double.isFinite(d2) || Math.abs(d) > 2.9999984E7 || Math.abs(d2) > 2.9999984E7) {
            return null;
        }
        return new double[]{d, d2};
    }

    public static String formatDestination(double d, double d2) {
        return (long)Math.floor(d) + " " + (long)Math.floor(d2);
    }

    public static String blocks(double d) {
        return String.format(Locale.ROOT, "%,d", Math.round(d));
    }

    public static double neededUses(double d) {
        return d / 27.0 + 50.0;
    }

    @Override
    public List<BotPanel.Command> commands() {
        PilotFlight pilotFlight = this.e();
        return pilotFlight == null ? List.of() : pilotFlight.commands();
    }

    @Override
    public String summary() {
        PilotFlight pilotFlight = this.e();
        return pilotFlight == null ? "Waiting for the feature to load." : pilotFlight.summary();
    }

    @Override
    public String detail() {
        PilotFlight pilotFlight = this.e();
        return pilotFlight == null ? "" : pilotFlight.detail();
    }

    @Override
    public List<BotPanel.Group> settingGroups() {
        return List.of(new BotPanel.Group("Destination", List.of(this.Q)), new BotPanel.Group("While flying", List.of(this.J, this.p)), new BotPanel.Group("Buying on DonutSMP", List.of(this.H, this.u, this.D, this.x, this.F, this.t)), new BotPanel.Group("Display", List.of(this.A, this.i, this.k)), BotPanel.Group.advanced("Advanced", List.of(this.N)));
    }

    @Override
    public void onEnable() {
        PilotFlight pilotFlight;
        this.U = pilotFlight = this.e();
        if (pilotFlight != null) {
            pilotFlight.enable(() -> super.onEnable());
            return;
        }
        super.onEnable();
        BlacklistLog.info(this.getName(), "Waiting for the pilot to load; the trip starts once it arrives", new Object[0]);
        this.status("Waiting for the feature to load");
    }

    @Override
    public void onDisable() {
        this.U = null;
        PilotFlight pilotFlight = this.Q();
        if (pilotFlight != null) {
            pilotFlight.disable(() -> super.onDisable());
        } else {
            super.onDisable();
        }
    }

    @Override
    public void onTick() {
        PilotFlight pilotFlight = this.e();
        if (pilotFlight == null) {
            this.status("Waiting for the feature to load");
            return;
        }
        if (pilotFlight != this.U) {
            this.U = pilotFlight;
            BlacklistLog.info(this.getName(), "Pilot attached while on; starting the trip", new Object[0]);
            pilotFlight.enable(() -> {});
            if (!this.isRuntimeActive()) {
                return;
            }
        }
        pilotFlight.tick();
    }

    private void A() {
        PilotFlight pilotFlight = this.e();
        if (pilotFlight != null) {
            pilotFlight.draw();
        }
    }

    private PilotFlight e() {
        PilotFlight pilotFlight;
        if (n) {
            pilotFlight = l == null ? null : l.get();
        } else {
            if (this.z == null) {
                this.z = null;
            }
            pilotFlight = this.z;
        }
        if (pilotFlight != null && pilotFlight != this.g) {
            this.g = pilotFlight;
            pilotFlight.attach(this, this.d);
            if (n) {
                BlacklistLog.info(this.getName(), "Delivered pilot attached", new Object[0]);
            }
        }
        return pilotFlight;
    }

    private PilotFlight Q() {
        PilotFlight pilotFlight = n ? (K == null ? null : K.get()) : this.z;
        return pilotFlight != null && pilotFlight == this.g ? pilotFlight : null;
    }

    public static void useStreamedFlight(Supplier<PilotFlight> supplier, Supplier<PilotFlight> supplier2) {
        if (!n) {
            throw new IllegalStateException("The streamed Auto Elytra Pilot host requires its bootstrap marker");
        }
        l = Objects.requireNonNull(supplier);
        K = Objects.requireNonNull(supplier2);
    }

    public static PlayerInput steeringKeys() {
        ElytraPilot elytraPilot = O;
        if (elytraPilot == null || !elytraPilot.isRuntimeActive()) {
            return null;
        }
        PilotFlight pilotFlight = elytraPilot.e();
        return pilotFlight == null ? null : pilotFlight.steeringKeys();
    }

    @Override
    public BotPanel.HudCard hudCard() {
        PilotFlight pilotFlight = this.e();
        return pilotFlight == null ? null : pilotFlight.hudCard();
    }

    public State state() {
        PilotFlight pilotFlight = this.Q();
        return pilotFlight == null ? State.PREPARE : pilotFlight.state();
    }

    public boolean flying() {
        PilotFlight pilotFlight = this.Q();
        return pilotFlight != null && pilotFlight.flying();
    }

    public double distanceLeft() {
        PilotFlight pilotFlight = this.Q();
        return pilotFlight == null ? -1.0 : pilotFlight.distanceLeft();
    }

    public int rocketsUsed() {
        PilotFlight pilotFlight = this.Q();
        return pilotFlight == null ? 0 : pilotFlight.rocketsUsed();
    }

    public Vec3d landingSpot() {
        PilotFlight pilotFlight = this.Q();
        return pilotFlight == null ? null : pilotFlight.landingSpot();
    }

    static {
        PRICE_LIMITS = List.of("Cheap", "Normal", "High");
        TRIP_BUDGETS = List.of("$500K", "$1M", "$2M", "$5M", "$10M", "No Limit");
        n = ElytraPilot.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    public static enum State {

        PREPARE,
        TAKEOFF,
        CLIMB,
        CRUISE,
        DESCEND,
        LAND,
        SERVICE,
        ARRIVED,
        STOPPED;

    }
}

