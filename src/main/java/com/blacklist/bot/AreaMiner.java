/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.automation.AreaMinerFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Direction
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.GameMenuScreen
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.bot;

import com.blacklist.bot.BotPanel;
import com.blacklist.control.PlacementControl;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.AreaDig;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.PlayerInput;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;

public final class AreaMiner
extends WorldAutomation
implements BotPanel,
PlacementControl.AimSource {
    private static AreaMiner W;
    private static boolean u;
    private final StringSetting s = this.addSetting(new StringSetting("Corner 1", "First corner as x y z, or use Pick with camera", "").placeholder("x y z"));
    private final StringSetting T = this.addSetting(new StringSetting("Corner 2", "Second corner as x y z, or use Pick with camera", "").placeholder("x y z"));
    private final StringSetting c = this.addSetting(new StringSetting("Drill Name", "Part of your 3x3 drill's name, not case sensitive. The drill cuts 3x3 faces and a plain pickaxe cleans up the rest", "Drill").placeholder("Drill"));
    private final NumberSetting N = this.number("Layer Height", "How tall each layer is. The area is cleared from the top down, one layer at a time", 3.0, 1.0, 6.0, 1.0);
    private final NumberSetting O = this.number("Pass Width", "How wide each row of a layer is", 3.0, 1.0, 5.0, 1.0);
    private final NumberSetting i = this.number("Reach", "How far the miner reaches, capped by your real reach", 4.5, 3.0, 6.0, 0.5);
    private final BooleanSetting z = this.flag("Sweep Leftovers", "After the drill finishes a layer, mine every block still standing before moving down", true);
    private final BooleanSetting G = this.flag("Sprint", "Sprint while walking", true);
    private final BooleanSetting Y = this.flag("Place Blocks", "Pillar up, bridge gaps and plug lava or water with solid blocks from your hotbar", true);
    private final BooleanSetting F = this.flag("Auto Eat", "Eat food at 10 hunger or less, and a golden apple after losing the amount below", true);
    private final NumberSetting x = this.number("Gapple After Losing", "Hunger bars lost before a golden apple from your hotbar is eaten", 2.0, 1.0, 10.0, 1.0);
    private final BooleanSetting A = this.flag("XP Repair", "When your tool runs low, throw XP bottles from your hotbar to mend it", true);
    private final NumberSetting o = this.number("Repair At", "Uses left on the tool that starts XP repair, or stops the run if it cannot be mended", 50.0, 1.0, 1000.0, 1.0);
    private final BooleanSetting H = this.flag("Show Area", "Draw the selected area and the block being mined", true);
    private final BooleanSetting b = this.flag("Show Path", "Draw the route the miner is walking", true);
    private final BooleanSetting g = this.flag("Pause In GUI", "Stop while a menu other than chat or the pause menu is open, such as the ClickGUI. Chat and the pause menu never stop it; inventories always make it hold still", true);
    private final BooleanSetting k = this.flag("Notify When Done", "Show a notification when the area is cleared", true);
    private final BooleanSetting L = this.flag("Show Progress", "Show a small card at the top of the screen with the layer, progress and what the miner is doing", true);
    private final BooleanSetting C = this.flag("Collect Drops", "After the last layer, walk over the items lying in the area to pick them up", true);
    private final KeybindSetting Q = this.addSetting(new KeybindSetting("Select Area Key", "Press to pick the corners with a free camera: left click sets one corner, right click the other, Esc finishes", -1));
    private final BooleanSetting v = this.flag("Auto Tool", "Take the right hotbar tool for each block: a shovel for dirt, sand and gravel, an axe for wood, shears or a hoe for leaves. The drill still cuts its 3x3 faces. Off mines everything with your pickaxe", true);
    private final ModeSetting D = this.addSetting(new ModeSetting("Drill Cut", "Auto watches what each drill hit breaks and uses 3x3 faces once it sees one. 3x3 trusts your drill from the first hit; One Block uses it like a normal pickaxe", "Auto", "Auto", "3x3", "One Block"));
    private final BooleanSetting w = this.flag("Crouch Sometimes", "Crouch where players do: while cutting the step down to the next layer and beside a drop, and now and then while mining with the pickaxe. Never for drill hits, which need you standing", true);
    private final NumberSetting M = this.number("Camera Speed", "How fast the free camera flies while you pick corners, in blocks per second. The mouse wheel changes it until you finish. Your normal Freecam speed stays as it is", 6.0, 1.0, 40.0, 1.0);
    private final AreaDig.Settings U;
    private static final boolean p;
    private static Supplier<AreaDig> n;
    private static Supplier<AreaDig> d;
    private AreaDig J;
    private AreaDig m;
    private AreaDig B;

    public AreaMiner() {
        super("Auto Area Miner", "Mines out everything between two corners from the top down using your 3x3 drill and a pickaxe");
        W = this;
        this.x.visibleWhen(this.F::getValue);
        this.o.visibleWhen(this.A::getValue);
        this.x.label("Golden Apple After");
        this.o.label("Mend Tool Below");
        this.g.label("Pause In Other Menus");
        this.s.label("Corner 1 (x y z)");
        this.T.label("Corner 2 (x y z)");
        this.s.onChange(string -> this.F());
        this.T.onChange(string -> this.F());
        this.U = new AreaDig.Settings(this.s, this.T, this.c, this.N, this.O, this.i, this.z, this.G, this.Y, this.F, this.x, this.A, this.o, this.H, this.b, this.g, this.k, this.L, this.C, this.Q, this.v, this.D, this.w, this.M);
        if (!u) {
            u = true;
            WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> {
                AreaMiner areaMiner = W;
                if (areaMiner != null) {
                    areaMiner.j();
                }
            });
            ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> {
                AreaMiner areaMiner = W;
                if (areaMiner == null) {
                    return;
                }
                AreaDig areaDig = areaMiner.C();
                if (areaDig != null) {
                    areaDig.clientTick();
                }
            });
        }
    }

    public static AreaMiner getInstance() {
        return W;
    }

    private void F() {
        AreaDig areaDig = this.C();
        if (areaDig != null) {
            areaDig.cornerChanged();
        }
    }

    public static String startBlockSet(Collection<BlockPos> collection, String string) {
        AreaMiner areaMiner = W;
        if (areaMiner == null) {
            return "Auto Area Miner is not available in this edition.";
        }
        AreaDig areaDig = areaMiner.C();
        return areaDig == null ? "Auto Area Miner has not loaded yet; try again in a moment." : areaDig.startBlockSet(collection, string);
    }

    public static boolean stopBlockSet(String string) {
        AreaMiner areaMiner = W;
        AreaDig areaDig = areaMiner == null ? null : areaMiner.l();
        return areaDig != null && areaDig.stopBlockSet(string);
    }

    public static boolean miningBlockSet() {
        AreaMiner areaMiner = W;
        AreaDig areaDig = areaMiner == null ? null : areaMiner.l();
        return areaDig != null && areaDig.miningBlockSet();
    }

    public static int blockSetLeft() {
        AreaMiner areaMiner = W;
        AreaDig areaDig = areaMiner == null ? null : areaMiner.l();
        return areaDig == null ? -1 : areaDig.blockSetLeft();
    }

    @Override
    public void disable() {
        AreaDig areaDig = this.l();
        if (areaDig != null) {
            areaDig.turnOff(() -> super.disable());
        } else {
            super.disable();
        }
    }

    @Override
    public boolean allowsScreenInteractions() {
        Screen screen2 = AreaMiner.getMc() == null ? null : AreaMiner.mc.currentScreen;
        return screen2 == null || screen2 instanceof ChatScreen || screen2 instanceof GameMenuScreen || (Boolean)this.g.getValue() == false;
    }

    @Override
    public List<BotPanel.Command> commands() {
        AreaDig areaDig = this.C();
        return areaDig == null ? List.of() : areaDig.commands();
    }

    @Override
    public String detail() {
        AreaDig areaDig = this.C();
        return areaDig == null ? "" : areaDig.detail();
    }

    @Override
    public String summary() {
        AreaDig areaDig = this.C();
        return areaDig == null ? "Waiting for the feature to load." : areaDig.summary();
    }

    @Override
    public List<BotPanel.Group> settingGroups() {
        AreaDig areaDig = this.C();
        return areaDig == null ? List.of() : areaDig.settingGroups();
    }

    @Override
    public BotPanel.Status status() {
        AreaDig areaDig = this.C();
        return areaDig == null ? null : areaDig.status();
    }

    public static boolean pickDrill(ItemStack itemStack) {
        AreaMiner areaMiner = W;
        AreaDig areaDig = areaMiner == null ? null : areaMiner.l();
        return areaDig != null && areaDig.pickDrill(itemStack);
    }

    public static boolean pickingDrill() {
        AreaMiner areaMiner = W;
        AreaDig areaDig = areaMiner == null ? null : areaMiner.l();
        return areaDig != null && areaDig.pickingDrill();
    }

    public static boolean selectingArea() {
        AreaMiner areaMiner = W;
        AreaDig areaDig = areaMiner == null ? null : areaMiner.l();
        return areaDig != null && areaDig.selectingArea();
    }

    public static void selectClick(int n) {
        AreaDig areaDig;
        AreaMiner areaMiner = W;
        AreaDig areaDig2 = areaDig = areaMiner == null ? null : areaMiner.l();
        if (areaDig != null) {
            areaDig.selectClick(n);
        }
    }

    @Override
    public void onEnable() {
        AreaDig areaDig;
        this.B = areaDig = this.C();
        if (areaDig != null) {
            areaDig.enable(() -> super.onEnable());
            return;
        }
        super.onEnable();
        BlacklistLog.info(this.getName(), "Waiting for the miner to load; the run starts once it arrives", new Object[0]);
        this.status("Waiting for the feature to load");
    }

    @Override
    public void onDisable() {
        this.B = null;
        AreaDig areaDig = this.l();
        if (areaDig != null) {
            areaDig.disable(() -> super.onDisable());
        } else {
            super.onDisable();
            PlacementControl.cancel(this);
        }
    }

    @Override
    public void onTick() {
        AreaDig areaDig = this.C();
        if (areaDig == null) {
            this.status("Waiting for the feature to load");
            return;
        }
        if (areaDig != this.B) {
            this.B = areaDig;
            BlacklistLog.info(this.getName(), "Miner attached while on; starting the run", new Object[0]);
            areaDig.enable(() -> {});
            if (!this.isRuntimeActive()) {
                return;
            }
        }
        areaDig.tick();
    }

    private void j() {
        AreaDig areaDig = this.C();
        if (areaDig != null) {
            areaDig.draw();
        }
    }

    private AreaDig C() {
        AreaDig areaDig;
        if (p) {
            areaDig = n == null ? null : n.get();
        } else {
            if (this.J == null) {
                this.J = null;
            }
            areaDig = this.J;
        }
        if (areaDig != null && areaDig != this.m) {
            this.m = areaDig;
            areaDig.attach(this, this.U);
            if (p) {
                BlacklistLog.info(this.getName(), "Delivered miner attached", new Object[0]);
            }
        }
        return areaDig;
    }

    private AreaDig l() {
        AreaDig areaDig = p ? (d == null ? null : d.get()) : this.J;
        return areaDig != null && areaDig == this.m ? areaDig : null;
    }

    public static void useStreamedDig(Supplier<AreaDig> supplier, Supplier<AreaDig> supplier2) {
        if (!p) {
            throw new IllegalStateException("The streamed Auto Area Miner host requires its bootstrap marker");
        }
        n = Objects.requireNonNull(supplier);
        d = Objects.requireNonNull(supplier2);
    }

    public static void beforePositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        AreaDig areaDig;
        AreaMiner areaMiner = W;
        AreaDig areaDig2 = areaDig = areaMiner == null ? null : areaMiner.l();
        if (areaDig != null) {
            areaDig.beforePositionCorrection(clientPlayerEntity);
        }
    }

    public static void onPositionCorrection(ClientPlayerEntity clientPlayerEntity) {
        AreaDig areaDig;
        AreaMiner areaMiner = W;
        AreaDig areaDig2 = areaDig = areaMiner == null ? null : areaMiner.l();
        if (areaDig != null) {
            areaDig.onPositionCorrection(clientPlayerEntity);
        }
    }

    @Override
    protected boolean holdsToolBetweenBlocks() {
        return true;
    }

    @Override
    public boolean aimsAtOpenFaces(BlockPos blockPos) {
        AreaDig areaDig = this.l();
        return areaDig != null && areaDig.aimsAtOpenFaces(blockPos);
    }

    @Override
    public boolean aimsAtFaceCentre(BlockPos blockPos) {
        AreaDig areaDig = this.l();
        return areaDig != null && areaDig.aimsAtFaceCentre(blockPos);
    }

    @Override
    public void digFinished(BlockPos blockPos) {
        AreaDig areaDig = this.l();
        if (areaDig != null) {
            areaDig.digFinished(blockPos);
        }
    }

    @Override
    public boolean aimFaceAllowed(BlockPos blockPos, Direction direction) {
        AreaDig areaDig = this.l();
        return areaDig == null || areaDig.aimFaceAllowed(blockPos, direction);
    }

    @Override
    public boolean trustsSupport(BlockPos blockPos) {
        AreaDig areaDig = this.l();
        return areaDig == null || areaDig.trustsSupport(blockPos);
    }

    @Override
    public boolean waitsForSentLook() {
        return true;
    }

    @Override
    protected void aimAt(Vec3d vec3d, float f) {
        AreaDig areaDig = this.l();
        if (areaDig != null) {
            areaDig.aimAt(vec3d, f);
        }
    }

    @Override
    public void aimPlacement(float f, float f2) {
        AreaDig areaDig = this.l();
        if (areaDig != null) {
            areaDig.aimPlacement(f, f2);
        }
    }

    public static PlayerInput steeringKeys() {
        AreaMiner areaMiner = W;
        if (areaMiner == null || !areaMiner.isRuntimeActive()) {
            return null;
        }
        AreaDig areaDig = areaMiner.C();
        return areaDig == null ? null : areaDig.steeringKeys();
    }

    @Override
    public BotPanel.HudCard hudCard() {
        AreaDig areaDig = this.C();
        return areaDig == null ? null : areaDig.hudCard();
    }

    public int layerIndex() {
        AreaDig areaDig = this.l();
        return areaDig == null ? 0 : areaDig.layerIndex();
    }

    public String phaseName() {
        AreaDig areaDig = this.l();
        return areaDig == null ? "WORK" : areaDig.phaseName();
    }

    static {
        p = AreaMiner.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

