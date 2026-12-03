/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.automation.AnchorHunterFactory
 *  net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.item.ItemStack
 *  net.minecraft.enchantment.Enchantments
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.registry.entry.RegistryEntry
 */
package com.blacklist.bot;

import com.blacklist.bot.BotPanel;
import com.blacklist.control.PlacementControl;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.AnchorHunt;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.PlayerInput;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.registry.entry.RegistryEntry;

public final class AnchorHunter
extends WorldAutomation
implements BotPanel,
PlacementControl.AimSource {
    private static AnchorHunter G;
    private static boolean T;
    public static final List<String> REGION_CHOICES;
    private final ModeSetting g = this.addSetting(new ModeSetting("Region", "Which /rtp region to use. Random takes the overworld regions in turn; the Nether is never used", "Random", REGION_CHOICES.toArray(new String[0])));
    private final NumberSetting M = this.number("Player Range", "Any player closer than this makes the bot leave by the next /rtp. Servers only show players up to about 48 to 128 blocks away, so the default means anyone you can see", 96.0, 8.0, 160.0, 1.0);
    private final BooleanSetting Y = this.flag("Ignore Friends", "Players on your friends list (MCFriend) do not make the bot leave", true);
    private final BooleanSetting B = this.flag("Log Out If Caught", "If a player gets within 5 blocks while /rtp is still cooling down, log out instead of running. Never logs out while a player has hit you in the last 15 seconds", false);
    private final BooleanSetting K = this.flag("Dig To Hidden Anchors", "Dig a tunnel to anchors inside walls or underground. Off: only anchors you can walk up to", true);
    private final BooleanSetting o = this.flag("Pearl Travel", "Throw ender pearls from your hotbar to reach far anchors fast. Only while you wear armour and have enough health", true);
    private final BooleanSetting i = this.flag("Ender Chest Stash", "When your inventory is full, put the anchors in your ender chest. Needs an ender chest and a Silk Touch pickaxe in your hotbar", true);
    private final NumberSetting L = this.number("Stop After", "Stop after this many anchors (0 never stops)", 0.0, 0.0, 2304.0, 1.0);
    private final ModeSetting z = this.addSetting(new ModeSetting("Notifications", "How the bot tells you about finds and problems", "Toast", "Toast", "Chat", "Off"));
    private final BooleanSetting N = this.flag("Status Card", "Show a card at the top of the screen with anchors found, the /rtp timer and what the bot is doing", true);
    private final BooleanSetting H = this.flag("Show Path", "Draw the route, the blocks it digs, the anchor it is going to and its pearl throws", true);
    private final BooleanSetting m = this.flag("Fight Mobs", "Hit zombies, spiders and other melee mobs that come for you, with the best sword or axe in your hotbar. Creepers and skeletons are still run from, and it runs at 8 health or less", false);
    private final BooleanSetting d = this.flag("Auto Sell Anchors", "After picking up an anchor, sell your anchors with /sell, standing still. Only anchors go into the Sell menu; if the menu looks wrong it stops selling for five minutes", false);
    private final AnchorHunt.Settings v;
    private static final boolean p;
    private static Supplier<AnchorHunt> O;
    private static Supplier<AnchorHunt> A;
    private AnchorHunt J;
    private AnchorHunt r;
    private AnchorHunt b;

    public AnchorHunter() {
        super("Anchor Hunter", "For DonutSMP. Uses /rtp to look for respawn anchors, then walks or digs to them and mines them");
        G = this;
        this.L.label("Stop After (anchors, 0 never)");
        this.v = new AnchorHunt.Settings(this.g, this.M, this.Y, this.B, this.K, this.o, this.i, this.L, this.z, this.N, this.H, this.m, this.d);
        if (!T) {
            T = true;
            WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> {
                AnchorHunter anchorHunter = G;
                if (anchorHunter != null) {
                    anchorHunter.O();
                }
            });
            ClientReceiveMessageEvents.GAME.register((text2, bl) -> AnchorHunter.serverLine(text2.getString()));
        }
    }

    public static AnchorHunter getInstance() {
        return G;
    }

    public static void serverLine(String string) {
        AnchorHunter anchorHunter = G;
        if (anchorHunter == null) {
            return;
        }
        AnchorHunt anchorHunt = anchorHunter.G();
        if (anchorHunt != null) {
            anchorHunt.serverLine(string);
        }
    }

    @Override
    public boolean allowsScreenInteractions() {
        if (mc == null) {
            return true;
        }
        Screen screen2 = MinecraftClient.getInstance().currentScreen;
        if (!(screen2 instanceof HandledScreen)) {
            return true;
        }
        AnchorHunt anchorHunt = this.G();
        return anchorHunt != null && anchorHunt.ownsScreen();
    }

    @Override
    public void disable() {
        AnchorHunt anchorHunt = this.G();
        if (anchorHunt != null) {
            anchorHunt.turnOff(() -> super.disable());
        } else {
            super.disable();
        }
    }

    @Override
    public List<BotPanel.Command> commands() {
        AnchorHunt anchorHunt = this.D();
        return anchorHunt == null ? List.of() : anchorHunt.commands();
    }

    @Override
    public String summary() {
        AnchorHunt anchorHunt = this.D();
        return anchorHunt == null ? "Waiting for the feature to load." : anchorHunt.summary();
    }

    @Override
    public String detail() {
        AnchorHunt anchorHunt = this.D();
        return anchorHunt == null ? "" : anchorHunt.detail();
    }

    @Override
    public List<BotPanel.Group> settingGroups() {
        return List.of(new BotPanel.Group("Where to go", List.of(this.g)), new BotPanel.Group("Other players", List.of(this.Y, this.B)), new BotPanel.Group("While hunting", List.of(this.d, this.i, this.L, this.K, this.o, this.m)), new BotPanel.Group("Display", List.of(this.N, this.H, this.z)), BotPanel.Group.advanced("Advanced", List.of(this.M)));
    }

    @Override
    public void onEnable() {
        AnchorHunt anchorHunt;
        this.b = anchorHunt = this.D();
        if (anchorHunt != null) {
            anchorHunt.enable(() -> super.onEnable());
            return;
        }
        super.onEnable();
        BlacklistLog.info(this.getName(), "Waiting for the hunter to load; the run starts once it arrives", new Object[0]);
        this.status("Waiting for the feature to load");
    }

    @Override
    public void onDisable() {
        this.b = null;
        AnchorHunt anchorHunt = this.G();
        if (anchorHunt != null) {
            anchorHunt.disable(() -> super.onDisable());
        } else {
            super.onDisable();
            PlacementControl.cancel(this);
        }
    }

    @Override
    public void onTick() {
        AnchorHunt anchorHunt = this.D();
        if (anchorHunt == null) {
            this.status("Waiting for the feature to load");
            return;
        }
        if (anchorHunt != this.b) {
            this.b = anchorHunt;
            BlacklistLog.info(this.getName(), "Hunter attached while on; starting the run", new Object[0]);
            anchorHunt.enable(() -> {});
            if (!this.isRuntimeActive()) {
                return;
            }
        }
        anchorHunt.tick();
    }

    private void O() {
        AnchorHunt anchorHunt = this.D();
        if (anchorHunt != null) {
            anchorHunt.draw();
        }
    }

    private AnchorHunt D() {
        AnchorHunt anchorHunt;
        if (p) {
            anchorHunt = O == null ? null : O.get();
        } else {
            if (this.J == null) {
                this.J = null;
            }
            anchorHunt = this.J;
        }
        if (anchorHunt != null && anchorHunt != this.r) {
            this.r = anchorHunt;
            anchorHunt.attach(this, this.v);
            if (p) {
                BlacklistLog.info(this.getName(), "Delivered hunter attached", new Object[0]);
            }
        }
        return anchorHunt;
    }

    private AnchorHunt G() {
        AnchorHunt anchorHunt = p ? (A == null ? null : A.get()) : this.J;
        return anchorHunt != null && anchorHunt == this.r ? anchorHunt : null;
    }

    public static void useStreamedHunt(Supplier<AnchorHunt> supplier, Supplier<AnchorHunt> supplier2) {
        if (!p) {
            throw new IllegalStateException("The streamed Anchor Hunter host requires its bootstrap marker");
        }
        O = Objects.requireNonNull(supplier);
        A = Objects.requireNonNull(supplier2);
    }

    public static boolean silk(ItemStack itemStack) {
        for (RegistryEntry registryEntry : itemStack.getEnchantments().getEnchantments()) {
            if (!registryEntry.matchesKey(Enchantments.field_9099)) continue;
            return true;
        }
        return false;
    }

    @Override
    protected void aimAt(Vec3d vec3d, float f) {
        AnchorHunt anchorHunt = this.G();
        if (anchorHunt != null) {
            anchorHunt.aimAt(vec3d, f);
        }
    }

    @Override
    public void aimPlacement(float f, float f2) {
        AnchorHunt anchorHunt = this.G();
        if (anchorHunt != null) {
            anchorHunt.aimPlacement(f, f2);
        }
    }

    public static PlayerInput steeringKeys() {
        AnchorHunter anchorHunter = G;
        if (anchorHunter == null || !anchorHunter.isRuntimeActive()) {
            return null;
        }
        AnchorHunt anchorHunt = anchorHunter.D();
        return anchorHunt == null ? null : anchorHunt.steeringKeys();
    }

    public static String plural(int n, String string) {
        return n + " " + string + (n == 1 ? "" : "s");
    }

    public static String seconds(long l) {
        return (l + 999L) / 1000L + "s";
    }

    @Override
    public BotPanel.HudCard hudCard() {
        AnchorHunt anchorHunt = this.D();
        return anchorHunt == null ? null : anchorHunt.hudCard();
    }

    public State state() {
        AnchorHunt anchorHunt = this.G();
        return anchorHunt == null ? State.PREFLIGHT : anchorHunt.state();
    }

    public boolean running() {
        AnchorHunt anchorHunt = this.G();
        return anchorHunt != null && anchorHunt.running();
    }

    public int anchorsMined() {
        AnchorHunt anchorHunt = this.G();
        return anchorHunt == null ? 0 : anchorHunt.anchorsMined();
    }

    public BlockPos target() {
        AnchorHunt anchorHunt = this.G();
        return anchorHunt == null ? null : anchorHunt.target();
    }

    public int dug() {
        AnchorHunt anchorHunt = this.G();
        return anchorHunt == null ? 0 : anchorHunt.dug();
    }

    public double sprintShare() {
        AnchorHunt anchorHunt = this.G();
        return anchorHunt == null ? 0.0 : anchorHunt.sprintShare();
    }

    static {
        REGION_CHOICES = List.of("Random", "Asia", "East", "EU Central", "EU West", "Oceania", "West");
        p = AnchorHunter.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }

    public static enum State {

        PREFLIGHT("Getting ready"),
        RTP_SEND("Sending /rtp"),
        RTP_WAIT("Waiting for the teleport"),
        HOLD_STILL("Standing still for the teleport"),
        COOLDOWN("Waiting for /rtp"),
        SETTLE("Landing"),
        SCAN("Looking for anchors"),
        PICK("Choosing an anchor"),
        APPROACH("Going to an anchor"),
        MINE("Mining an anchor"),
        COLLECT("Picking up the anchor"),
        STASH("Putting anchors in the ender chest"),
        SELL("Selling anchors"),
        PROTECTED("Protected area, leaving"),
        FLEE("Player nearby, leaving"),
        PAUSED("Paused"),
        STOPPED("Stopped");
        public final String text;

        private State(String string2) {
            this.text = string2;
        }

    }
}

