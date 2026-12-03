/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.automation.AutoBuilderFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.GameMenuScreen
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.bot;

import com.blacklist.bot.BotPanel;
import com.blacklist.bot.Schematic;
import com.blacklist.bot.SchematicPreview;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.SilentAim;
import com.blacklist.gui.component.Component;
import com.blacklist.world.NativeMining;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.BuildRun;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;

public final class AutoBuilder
extends WorldAutomation
implements BotPanel,
PlacementControl.AimSource {
    private static AutoBuilder J;
    private static boolean s;
    public static final int MARK_FIELDS = 16;
    static final double RETURN_SPEED = 35.0;
    private final StringSetting Y4 = this.addSetting(new StringSetting("Schematic", "File name in the schematics folder (a .litematic or .schem file). The list at the top picks one", "").placeholder("house.litematic"));
    private final StringSetting H = this.addSetting(new StringSetting("Origin", "Where the schematic's origin goes, as x y z. The buttons under Set where it goes set it", "").placeholder("x y z"));
    private final ModeSetting YC = this.addSetting(new ModeSetting("Rotation", "Turn the schematic clockwise around its origin, seen from above", "0", "0", "90", "180", "270"));
    private final ModeSetting n = this.addSetting(new ModeSetting("Mirror", "Mirror the schematic first: X flips east and west, Z flips north and south", "None", "None", "X", "Z"));
    private final BooleanSetting YW = this.flag("Auto Move", "Walk to blocks that are out of reach. Off: only blocks within reach of where you stand", true);
    private final BooleanSetting m = this.flag("Sprint", "Sprint on longer walks", true);
    private final BooleanSetting U = this.flag("Safe Sneak", "Crouch next to drops so the bot never walks off an edge while it places", true);
    private final BooleanSetting v = this.flag("Refill Hotbar", "Move the block it needs from your inventory into the hotbar, standing still. Only empty slots and blocks the build no longer needs are replaced", true);
    private final NumberSetting t = this.number("Reach", "How far blocks are placed from, capped by your real reach", 4.5, 3.0, 6.0, 0.5);
    private final NumberSetting YG = this.number("Place Delay", "Ticks between two placements (20 ticks are one second)", 3.0, 1.0, 20.0, 1.0);
    private final BooleanSetting YK = this.flag("Auto Eat", "Eat food from your hotbar at 10 hunger or less", true);
    private final BooleanSetting w = this.flag("Show Preview", "Draw the schematic in the world: missing blocks in the theme color, wrong blocks red, wrongly turned blocks orange", true);
    private final BooleanSetting p = this.flag("Show Correct", "Also draw the blocks that are already right, in green", false);
    private final NumberSetting d = this.number("Preview Range", "How far from you the preview draws blocks", 48.0, 8.0, 160.0, 8.0);
    private final BooleanSetting Y = this.flag("Show Path", "Draw the route the builder walks and the block it places next", true);
    private final BooleanSetting A = this.flag("Status Card", "Show a card at the top of the screen with the progress and what the builder is doing", true);
    private final BooleanSetting D = this.flag("Notify When Done", "Show a notification when the build is finished", true);
    private final BooleanSetting o = this.flag("Pause In GUI", "Stop while a menu other than chat or the pause menu is open, such as the ClickGUI. Chat and the pause menu never stop it; inventories always make it hold still", true);
    private final BooleanSetting i = this.flag("Temporary Pillars", "Pillar up on throwaway blocks to place blocks that are too high to reach from the ground, then dig the pillar away", true);
    private final NumberSetting Q = this.number("Max Pillar Height", "Tallest temporary pillar, in blocks", 6.0, 1.0, 64.0, 1.0);
    private final ModeSetting B = this.addSetting(new ModeSetting("Pillar Block", "Throwaway block the pillars are built of. Never one the schematic uses. Custom uses the block named in Custom Pillar Block", "Dirt", "Dirt", "Cobblestone", "Netherrack", "Cobbled Deepslate", "Custom"));
    private final BooleanSetting r = this.flag("Restock From Containers", "Layer by layer, walk to the chests, barrels or shulker boxes you marked and take what the layer being built needs, and no more", true);
    private final BooleanSetting b = this.flag("Put Back Spares", "On a restock trip, put blocks the build no longer needs into the container, so the marked containers are the build's stockpile; with the inventory full, also blocks the current layer does not need", true);
    private final KeybindSetting YQ = this.addSetting(new KeybindSetting("Mark Restock Key", "Look at a chest, barrel or shulker box and press this to mark it as a restock container, or to unmark it", -1));
    private final StringSetting x = this.addSetting(new StringSetting("Restock Containers", "The first marked containers, as dimension x y z, separated by commas; more are kept in hidden fields. The Mark Restock Key and the Select chest and Clear chests buttons set them all", "").placeholder("minecraft:overworld x y z"));
    private final NumberSetting Yi = this.number("Restock Distance", "Farthest a marked container may be for the builder to walk to it", 64.0, 8.0, 256.0, 8.0);
    private final BooleanSetting k = this.flag("Show Restock Containers", "Outline the marked containers in the world", true);
    private final BooleanSetting T = this.flag("Stop On Staff Nearby", "Stop building and log off when someone Staff List counts as staff comes within range, invisible ones included", true);
    private final NumberSetting Ye = this.number("Staff Range", "How close staff may come before the builder stops, in blocks", 48.0, 8.0, 128.0, 4.0);
    private final NumberSetting YL = this.number("Log Off Delay", "Seconds between stopping and logging off", 5.0, 0.0, 30.0, 0.5);
    private final StringSetting l = this.addSetting(new StringSetting("Log Off Message", "Shown on the disconnect screen when staff nearby makes the builder log off", "Auto Builder stopped: staff nearby"));
    private final BooleanSetting K = this.flag("Buy Missing Blocks", "When a block runs out and no marked container has it, buy it from /ah on DonutSMP, then go on building. Spends your in-game money", false);
    private final NumberSetting h = this.number("Max Price Per Item", "Most it pays for one block, whatever the size of the listing. Type amounts like 50, 2K or 1.5M", 100.0, 1.0, 1.0E7, 1.0).compactAmount();
    private final NumberSetting F = this.number("Max Price Per Buy", "Most it pays for one listing. Type amounts like 10K, 5M or 1B", 10000.0, 100.0, 1.0E10, 100.0).compactAmount();
    private final NumberSetting N = this.number("Max Total Spend", "Most it spends in one run, all purchases together. Type amounts like 100K, 10M or 1.5B", 100000.0, 1000.0, 1.0E12, 1000.0).compactAmount();
    private final ModeSetting L = this.addSetting(new ModeSetting("Placement Mode", "Normal: your camera turns to every block with the builder, like a player's. Aggressive: while it places, your camera stays where you look and only the look sent to the server turns, easing back to your look afterwards. Walking still turns your camera", "Normal", "Normal", "Aggressive"));
    private final BooleanSetting G = this.flag("Follow Recording", "Build in the order you placed the blocks when you recorded this schematic with the Build Recorder. Ignored when it has no recording", true);
    private final BooleanSetting g = this.flag("Relog On Ghost Blocks", "When the server keeps taking placed blocks back (8 in a minute), log off, rejoin the same server and carry on building. At most once every 5 minutes and 3 times a build, never while temporary blocks stand", false);
    private final List<StringSetting> C = this.Z();
    private final StringSetting W = this.addSetting(new StringSetting("Custom Pillar Block", "Block id used for pillars, supports and walkways when Pillar Block is Custom, such as oak_planks. Use held block fills it in. It must be a full solid block that does not fall and is not one the schematic uses", "").placeholder("oak_planks"));
    private final BooleanSetting z = this.flag("Use Carried Shulkers", "When the inventory is full and a block must be bought, set down a shulker box you carry beside you, move blocks the current layer does not need into it, then break it and pick it back up. Blocks in it come out the same way when the build needs them", true);
    private final SilentAim c = new SilentAim();
    private final BuildRun.Settings M;
    private static final boolean Yl;
    private static Supplier<BuildRun> u;
    private static Supplier<BuildRun> YO;
    private BuildRun YI;
    private BuildRun O;
    private BuildRun Yb;

    public AutoBuilder() {
        super("Auto Builder", "Builds a .litematic or .schem file block by block and walks over to parts it can't reach. It can also mine one out");
        J = this;
        this.YG.label("Ticks Between Blocks");
        this.o.label("Pause In Other Menus");
        this.Y4.label("Schematic (file name)");
        this.H.label("Origin (x y z)");
        this.YC.label("Rotation");
        this.x.label("Restock Containers");
        this.r.label("Take Blocks From Chests");
        this.b.label("Put Unused Blocks Back");
        this.YQ.label("Select Chest Key");
        this.Ye.visibleWhen(this.T::getValue);
        this.YL.visibleWhen(this.T::getValue);
        this.l.visibleWhen(this.T::getValue);
        this.b.visibleWhen(this.r::getValue);
        this.Yi.visibleWhen(this.r::getValue);
        this.Q.visibleWhen(this.i::getValue);
        this.B.visibleWhen(this.i::getValue);
        this.W.label("Custom Pillar Block");
        this.W.visibleWhen(() -> (Boolean)this.i.getValue() != false && ((String)this.B.getValue()).equals("Custom"));
        this.p.visibleWhen(this.w::getValue);
        this.d.visibleWhen(this.w::getValue);
        this.Y4.onChange(string -> {
            BuildRun buildRun = this.v();
            if (buildRun != null) {
                buildRun.schematicChanged();
            }
        });
        this.H.onChange(string -> this.r());
        this.YC.onChange(string -> this.r());
        this.n.onChange(string -> this.r());
        this.M = new BuildRun.Settings(this.Y4, this.H, this.YC, this.n, this.YW, this.m, this.U, this.v, this.t, this.YG, this.YK, this.w, this.p, this.d, this.Y, this.A, this.D, this.o, this.i, this.Q, this.B, this.r, this.b, this.YQ, this.x, this.Yi, this.k, this.T, this.Ye, this.YL, this.l, this.K, this.h, this.F, this.N, this.L, this.G, this.g, this.C, this.W, this.z);
        if (!s) {
            s = true;
            WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> {
                AutoBuilder autoBuilder = J;
                if (autoBuilder != null) {
                    autoBuilder.T();
                }
            });
            ClientReceiveMessageEvents.GAME.register((text, bl) -> {
                AutoBuilder autoBuilder = J;
                if (bl || autoBuilder == null) {
                    return;
                }
                BuildRun buildRun = autoBuilder.d();
                if (buildRun != null) {
                    buildRun.chat(text);
                }
            });
            ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> {
                AutoBuilder autoBuilder = J;
                if (autoBuilder == null) {
                    return;
                }
                BuildRun buildRun = autoBuilder.v();
                if (buildRun != null) {
                    buildRun.clientTick();
                }
            });
        }
    }

    public static AutoBuilder getInstance() {
        return J;
    }

    public static Path folder() {
        return FabricLoader.getInstance().getGameDir().resolve("schematics");
    }

    private List<StringSetting> Z() {
        ArrayList<StringSetting> arrayList = new ArrayList<StringSetting>();
        for (int i = 2; i <= 16; ++i) {
            StringSetting stringSetting = this.addSetting(new StringSetting("Restock Containers " + i, "More marked containers, after Restock Containers. Select chest and Clear chests set them", ""));
            stringSetting.visibleWhen(() -> false);
            arrayList.add(stringSetting);
        }
        return List.copyOf(arrayList);
    }

    private void r() {
        BuildRun buildRun = this.d();
        if (buildRun != null) {
            buildRun.placementChanged();
        }
    }

    @Override
    public void disable() {
        BuildRun buildRun = this.d();
        if (buildRun != null) {
            buildRun.turnOff(() -> super.disable());
        } else {
            super.disable();
        }
    }

    @Override
    public boolean allowsScreenInteractions() {
        Screen screen2 = AutoBuilder.getMc() == null ? null : AutoBuilder.mc.currentScreen;
        return screen2 == null || screen2 instanceof ChatScreen || screen2 instanceof GameMenuScreen || (Boolean)this.o.getValue() == false;
    }

    @Override
    public List<BotPanel.Command> commands() {
        BuildRun buildRun = this.v();
        return buildRun == null ? List.of() : buildRun.commands();
    }

    @Override
    public String summary() {
        BuildRun buildRun = this.v();
        return buildRun == null ? "Waiting for the feature to load." : buildRun.summary();
    }

    @Override
    public String detail() {
        BuildRun buildRun = this.v();
        return buildRun == null ? "" : buildRun.detail();
    }

    @Override
    public List<BotPanel.Group> settingGroups() {
        BuildRun buildRun = this.v();
        return buildRun == null ? List.of() : buildRun.settingGroups();
    }

    @Override
    public void panelTick() {
        BuildRun buildRun = this.v();
        if (buildRun != null) {
            buildRun.panelTick();
        }
    }

    @Override
    public BotPanel.Status status() {
        BuildRun buildRun = this.v();
        return buildRun == null ? null : buildRun.status();
    }

    @Override
    public void onEnable() {
        BuildRun buildRun;
        this.Yb = buildRun = this.v();
        if (buildRun != null) {
            buildRun.enable(() -> super.onEnable());
            return;
        }
        super.onEnable();
        BlacklistLog.info(this.getName(), "Waiting for the builder to load; the build starts once it arrives", new Object[0]);
        this.status("Waiting for the feature to load");
    }

    @Override
    public void onDisable() {
        this.Yb = null;
        BuildRun buildRun = this.d();
        if (buildRun != null) {
            buildRun.disable(() -> super.onDisable());
        } else {
            super.onDisable();
            PlacementControl.cancel(this);
            NativeMining.release(this);
        }
    }

    @Override
    public void onTick() {
        BuildRun buildRun = this.v();
        if (buildRun == null) {
            this.status("Waiting for the feature to load");
            return;
        }
        if (buildRun != this.Yb) {
            this.Yb = buildRun;
            BlacklistLog.info(this.getName(), "Builder attached while on; starting the build", new Object[0]);
            buildRun.enable(() -> {});
            if (!this.isRuntimeActive()) {
                return;
            }
        }
        buildRun.tick();
    }

    private void T() {
        BuildRun buildRun = this.v();
        if (buildRun != null) {
            buildRun.draw();
        }
    }

    private BuildRun v() {
        BuildRun buildRun;
        if (Yl) {
            buildRun = u == null ? null : u.get();
        } else {
            if (this.YI == null) {
                this.YI = null;
            }
            buildRun = this.YI;
        }
        if (buildRun != null && buildRun != this.O) {
            this.O = buildRun;
            buildRun.attach(this, this.M);
            if (Yl) {
                BlacklistLog.info(this.getName(), "Delivered builder attached", new Object[0]);
            }
        }
        return buildRun;
    }

    private BuildRun d() {
        BuildRun buildRun = Yl ? (YO == null ? null : YO.get()) : this.YI;
        return buildRun != null && buildRun == this.O ? buildRun : null;
    }

    public static void useStreamedRun(Supplier<BuildRun> supplier, Supplier<BuildRun> supplier2) {
        if (!Yl) {
            throw new IllegalStateException("The streamed Auto Builder host requires its bootstrap marker");
        }
        u = Objects.requireNonNull(supplier);
        YO = Objects.requireNonNull(supplier2);
    }

    @Override
    protected void aimAt(Vec3d vec3d, float f) {
        BuildRun buildRun = this.d();
        if (buildRun != null) {
            buildRun.aimAt(vec3d, f);
        }
    }

    @Override
    public void aimPlacement(float f, float f2) {
        BuildRun buildRun = this.d();
        if (buildRun != null) {
            buildRun.aimPlacement(f, f2);
        }
    }

    public boolean wantsView() {
        BuildRun buildRun = this.d();
        return buildRun != null && buildRun.wantsView();
    }

    public SilentAim returnTurn() {
        return this.c;
    }

    public double returnSpeed() {
        return 35.0;
    }

    public static PlayerInput steeringKeys() {
        AutoBuilder autoBuilder = J;
        if (autoBuilder == null || !autoBuilder.isRuntimeActive()) {
            return null;
        }
        BuildRun buildRun = autoBuilder.v();
        return buildRun == null ? null : buildRun.steeringKeys();
    }

    @Override
    public BotPanel.HudCard hudCard() {
        BuildRun buildRun = this.v();
        return buildRun == null ? null : buildRun.hudCard();
    }

    @Override
    public Component preview() {
        return new SchematicPreview(this);
    }

    Schematic previewSchematic() {
        BuildRun buildRun = this.v();
        return buildRun == null ? null : buildRun.previewSchematic();
    }

    String previewEmpty() {
        BuildRun buildRun = this.v();
        return buildRun == null ? "Waiting for the feature to load" : buildRun.previewEmpty();
    }

    public boolean running() {
        BuildRun buildRun = this.d();
        return buildRun != null && buildRun.running();
    }

    public int placedCount() {
        BuildRun buildRun = this.d();
        return buildRun == null ? 0 : buildRun.placedCount();
    }

    public Schematic schematic() {
        BuildRun buildRun = this.d();
        return buildRun == null ? null : buildRun.schematic();
    }

    public String loadError() {
        BuildRun buildRun = this.d();
        return buildRun == null ? null : buildRun.loadError();
    }

    public boolean loading() {
        BuildRun buildRun = this.d();
        return buildRun != null && buildRun.loading();
    }

    public int[] counts() {
        BuildRun buildRun = this.d();
        return buildRun == null ? null : buildRun.counts();
    }

    static {
        Yl = AutoBuilder.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

