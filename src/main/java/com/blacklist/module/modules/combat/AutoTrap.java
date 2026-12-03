/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.TrapFactory
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.BlockItem
 *  net.minecraft.item.Item
 *  net.minecraft.item.Items
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.util.math.MathHelper
 *  net.minecraft.util.hit.BlockHitResult
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatServices;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.PlacementPreview;
import com.blacklist.control.RotationController;
import com.blacklist.loader.TrapPlan;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public final class AutoTrap
extends PlacementControl.PlacementModule
implements PlacementPreview.Source {
    private final PlacementPreview H;
    private static AutoTrap R;
    private static final boolean v;
    private static Supplier<TrapPlan> S;
    private static Supplier<TrapPlan> l;
    private final ModeSetting t;
    private final ModeSetting b;
    private final BooleanSetting L;
    private final ModeSetting K;
    private final BooleanSetting T;
    private final NumberSetting C;
    private final BooleanSetting M;
    private final NumberSetting x;
    private final NumberSetting P;
    private TrapPlan D;
    private TrapPlan Y;
    private PlayerEntity A;
    private Object s;
    private Object o;
    private BlockPos G;
    private int w;
    private Vec3d Q;

    @Override
    public PlacementPreview placementPreview() {
        return this.H;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.oRelease();
        this.H.onEnable();
        BlacklistLog.info(this.getName(), "Placement mode={}; Legit preview={} ticks, delay={} ticks, turn cap={} degrees/s; Blatant uses direct turns and one native action per tick; mouse look stays free and movement stays manual", this.t.getValue(), this.x.getValue(), this.delay.getValue(), this.P.getValue());
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.oRelease();
        this.H.clear();
    }

    private void oRelease() {
        CameraState.release(CameraState.Owner.AUTOTRAP);
        TrapPlan trapPlan = this.B();
        if (trapPlan != null) {
            trapPlan.clear();
        }
        this.A = null;
        this.G = null;
        this.o = null;
        this.s = null;
        this.Q = null;
    }

    @Override
    protected void aim(float f, float f2) {
        if (!CameraState.canAcquire(CameraState.Owner.AUTOTRAP)) {
            return;
        }
        if (this.blatant()) {
            super.aim(f, f2);
        } else {
            TrapPlan trapPlan = this.o();
            if (trapPlan == null) {
                CameraState.release(CameraState.Owner.AUTOTRAP);
                return;
            }
            float[] fArray = trapPlan.turn(AutoTrap.mc.player.age, AutoTrap.mc.player.getYaw(), AutoTrap.mc.player.getPitch(), f, f2, (Double)this.P.getValue());
            RotationController.request(RotationController.Owner.PLACEMENT, fArray[0], fArray[1], 1.0);
        }
        if (RotationController.owns(RotationController.Owner.PLACEMENT)) {
            CameraState.acquire(CameraState.Owner.AUTOTRAP);
        } else {
            CameraState.release(CameraState.Owner.AUTOTRAP);
        }
    }

    public AutoTrap() {
        super("AutoTrap", "Traps people with smooth Legit aim or fast Blatant aim while you still look around freely", 6);
        AutoTrap autoTrap = this;
        this.H = CombatServices.placementPreview(this, setting -> autoTrap.addSetting(setting), 0.75, 0.35);
        this.t = this.addSetting(new ModeSetting("Mode", "Legit aims smoothly; Blatant aims directly every tick. Both keep your view free", "Legit", "Legit", "Blatant"));
        this.b = this.addSetting(new ModeSetting("Blocks", "Hotbar trap building material", "Obsidian", "Obsidian", "Crying Obsidian", "Ender Chest", "Stone", "Oak Planks", "Held Block"));
        this.L = this.flag("Only Standing", "Pause self trapping while standing on the ground", true);
        this.K = this.addSetting(new ModeSetting(this, "Trap Mode", "Lower perimeter, upper perimeter or full enclosure", "Full", new String[]{"Full", "Legs", "Head"}){

            @Override
            public String getDisplayName() {
                return "Trap Pattern";
            }
        });
        this.T = this.flag("Trap Predict", "Predict opponent displacement before choosing the trap footprint", false);
        this.C = this.number("Predict Ticks", "Ticks of displacement prediction", 2.0, 0.0, 10.0, 0.5);
        this.M = this.flag("Predict Sort", "Build blocks closest to the predicted opponent first", true);
        this.x = this.number("Placement Preview", "Ticks to show the next block before placing", 6.0, 2.0, 40.0, 1.0);
        this.P = this.number("Turn Speed", "Maximum player aim turn speed in degrees per second", 180.0, 30.0, 360.0, 15.0);
        this.t.onChange(string -> {
            PlacementControl.cancel(this);
            this.oRelease();
            this.H.clear();
        });
        this.rotation.visibleWhen(() -> !this.blatant());
        this.rotation.onChange(string -> {
            PlacementControl.cancel(this);
            this.oRelease();
        });
        this.delay.visibleWhen(() -> !this.blatant());
        this.x.visibleWhen(() -> !this.blatant());
        this.P.visibleWhen(() -> !this.blatant() && this.rotation.is("Visible"));
        R = this;
        this.C.visibleWhen(this.T::getValue);
        this.M.visibleWhen(this.T::getValue);
        this.L.visibleWhen(() -> false);
    }

    public boolean blatant() {
        return this.t.is("Blatant");
    }

    private boolean S() {
        return this.blatant() || this.rotation.is("Visible");
    }

    public boolean wantsFreeView() {
        TrapPlan trapPlan = this.B();
        return !(!this.isRuntimeActive() || !this.S() || AutoTrap.mc.player == null || this.s != AutoTrap.mc.world || this.o != AutoTrap.mc.player || !this.targetValid(this.A) || (trapPlan == null || trapPlan.selection() == null) && this.G == null || (Boolean)this.pauseUsing.getValue() != false && AutoTrap.mc.player.isUsingItem() || (Boolean)this.pauseMining.getValue() != false && AutoTrap.mc.options.attackKey.isPressed());
    }

    public float modelBodyYaw(float f) {
        if (!this.isRuntimeActive() || CameraState.owner() != CameraState.Owner.AUTOTRAP || !RotationController.owns(RotationController.Owner.PLACEMENT)) {
            return f;
        }
        AutoTrap.mc.player.setHeadYaw(AutoTrap.mc.player.getYaw());
        return AutoTrap.mc.player.getYaw();
    }

    public boolean actionReady(int n, boolean bl, boolean bl2) {
        if (this.blatant()) {
            return true;
        }
        if (!bl) {
            return false;
        }
        TrapPlan trapPlan = this.o();
        return trapPlan != null && trapPlan.ready(n, ((Double)this.x.getValue()).intValue(), bl2);
    }

    public List<Setting<?>> trapSettings() {
        return List.of(this.t, this.b, this.range, this.K);
    }

    public List<Setting<?>> advancedSettings() {
        return List.of(this.targetRange, this.rotation, this.autoSwitch, this.pauseUsing, this.pauseMining, this.delay, this.x, this.P, this.T, this.C, this.M, this.L);
    }

    private boolean i(BlockPos blockPos, Item item) {
        return PlacementControl.placementHit(blockPos, item, (Double)this.range.getValue(), this.S()) != null;
    }

    public static AutoTrap getInstance() {
        return R;
    }

    public Item trapItem() {
        return switch ((String)this.b.getValue()) {
            case "Crying Obsidian" -> Items.CRYING_OBSIDIAN;
            case "Ender Chest" -> Items.ENDER_CHEST;
            case "Stone" -> Items.STONE;
            case "Oak Planks" -> Items.OAK_PLANKS;
            case "Held Block" -> {
                if (AutoTrap.mc.player != null && AutoTrap.mc.player.getMainHandStack().getItem() instanceof BlockItem) {
                    yield AutoTrap.mc.player.getMainHandStack().getItem();
                }
                yield Items.AIR;
            }
            default -> Items.OBSIDIAN;
        };
    }

    public List<BlockPos> positions(PlayerEntity playerEntity) {
        if (playerEntity == AutoTrap.mc.player && ((Boolean)this.L.getValue()).booleanValue() && playerEntity.isOnGround()) {
            return List.of();
        }
        TrapPlan trapPlan = this.o();
        if (trapPlan == null) {
            return List.of();
        }
        return trapPlan.positions(playerEntity, AutoTrap.mc.player.getEyePos(), (String)this.K.getValue(), (Boolean)this.T.getValue() != false ? (Double)this.C.getValue() : 0.0, (Boolean)this.T.getValue() != false && (Boolean)this.M.getValue() != false);
    }

    private boolean E(TrapPlan trapPlan, PlayerEntity playerEntity, BlockPos blockPos) {
        List<BlockPos> list = this.positions(playerEntity);
        return list.contains(blockPos) || trapPlan.openRoof(list, (String)this.K.getValue()) && trapPlan.roofSupports(list, AutoTrap.mc.player.getEyePos()).contains(blockPos);
    }

    @Override
    public void onTick() {
        BlockPos blockPos22d;
        BlockPos blockPos3;
        this.H.select(null);
        PlacementControl.cancel(this);
        TrapPlan trapPlan = this.o();
        if (trapPlan == null) {
            this.oRelease();
            this.status("Waiting for the feature to load");
            return;
        }
        if (trapPlan != this.Y) {
            if (this.Y != null) {
                this.oRelease();
            }
            this.Y = trapPlan;
        }
        if (!this.previewReady()) {
            trapPlan.clear();
            return;
        }
        if (this.S() && CameraState.owner() != CameraState.Owner.NONE && CameraState.owner() != CameraState.Owner.AUTOTRAP) {
            trapPlan.clear();
            this.status("Waiting for camera control");
            return;
        }
        if (this.s != AutoTrap.mc.world || this.o != AutoTrap.mc.player || this.Q != null && this.Q.squaredDistanceTo(AutoTrap.mc.player.getEntityPos()) > 64.0) {
            this.oRelease();
        }
        this.s = AutoTrap.mc.world;
        this.o = AutoTrap.mc.player;
        this.Q = AutoTrap.mc.player.getEntityPos();
        if (!this.targetValid(this.A)) {
            this.A = this.target();
            trapPlan.clear();
        }
        if (this.A == null) {
            this.status("Waiting for a target");
            return;
        }
        Item item = this.trapItem();
        if (item == Items.AIR || PlacementControl.slot(item, (Boolean)this.autoSwitch.getValue()) == -1) {
            trapPlan.clear();
            this.status("Trap blocks missing from hotbar");
            return;
        }
        if (this.G != null) {
            if (!PlacementControl.replaceable(this.G)) {
                this.G = null;
            } else {
                if (AutoTrap.mc.player.age - this.w < 10) {
                    this.H.select(this.G);
                    this.status("Waiting for world update");
                    return;
                }
                this.G = null;
                trapPlan.clearPreview();
                this.status("Block update missing; previewing a retry");
            }
        }
        List<BlockPos> list = this.positions(this.A);
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>(list);
        if (trapPlan.openRoof(list, (String)this.K.getValue())) {
            arrayList.addAll(trapPlan.roofSupports(list, AutoTrap.mc.player.getEyePos()));
        }
        if ((blockPos3 = trapPlan.selection()) == null || !arrayList.contains(blockPos3) || !this.i(blockPos3, item)) {
            blockPos3 = null;
            for (BlockPos blockPos22d : arrayList) {
                if (!this.i(blockPos22d, item)) continue;
                blockPos3 = blockPos22d;
                break;
            }
        }
        if (blockPos3 == null) {
            boolean bl2;
            trapPlan.clear();
            boolean bl3 = list.stream().noneMatch(PlacementControl::replaceable);
            boolean bl4 = bl2 = !this.K.is("Legs") && list.stream().filter(PlacementControl::replaceable).allMatch(blockPos -> blockPos.getY() == list.stream().mapToInt(Vec3i::getY).max().orElse(0));
            this.status(bl3 ? "Trap enclosure filled" : (bl2 ? "Roof needs a higher view; jump or move to expose a supported face" : "Move closer or around the target to reach the remaining trap faces"));
            return;
        }
        BlockPos blockPos4 = blockPos3;
        blockPos22d = this.A;
        trapPlan.select(blockPos4, blockPos22d, item, AutoTrap.mc.player.age);
        this.H.select(blockPos4);
        BlockHitResult blockHitResult = PlacementControl.placementHit(blockPos4, item, (Double)this.range.getValue(), this.S());
        if (blockHitResult == null) {
            trapPlan.clearPreview();
            return;
        }
        boolean bl5 = PlacementControl.requestPlace(this, blockPos4, item, (Double)this.range.getValue(), this.S(), (Boolean)this.autoSwitch.getValue(), () -> this.O((PlayerEntity)blockPos22d, item, trapPlan, blockPos4), () -> {
            float[] fArray = RotationController.toward(AutoTrap.mc.player.getEyePos(), blockHitResult.getPos());
            boolean bl = Math.abs(MathHelper.wrapDegrees((float)(fArray[0] - AutoTrap.mc.player.getYaw()))) < 2.0f && Math.abs(fArray[1] - AutoTrap.mc.player.getPitch()) < 2.0f;
            return (!this.S() || CameraState.owner() == CameraState.Owner.AUTOTRAP) && this.actionReady(AutoTrap.mc.player.age, this.ready(), bl);
        }, bl -> {
            this.placementCompleted((boolean)bl);
            if (bl.booleanValue()) {
                this.G = blockPos4;
                this.w = AutoTrap.mc.player.age;
            } else {
                trapPlan.clearPreview();
            }
        });
        if (bl5) {
            this.status("Preparing trap placement");
        }
    }

    private TrapPlan o() {
        if (v) {
            return S == null ? null : S.get();
        }
        if (this.D == null) {
            this.D = null;
        }
        return this.D;
    }

    private TrapPlan B() {
        return v ? (l == null ? null : l.get()) : this.D;
    }

    public static void useStreamedPlan(Supplier<TrapPlan> supplier, Supplier<TrapPlan> supplier2) {
        if (!v) {
            throw new IllegalStateException("The streamed AutoTrap host requires its bootstrap marker");
        }
        S = Objects.requireNonNull(supplier);
        l = Objects.requireNonNull(supplier2);
    }

    private /* synthetic */ boolean O(PlayerEntity playerEntity, Item item, TrapPlan trapPlan, BlockPos blockPos) {
        return this.previewReady() && this.A == playerEntity && this.targetValid(playerEntity) && this.trapItem() == item && this.E(trapPlan, playerEntity, blockPos);
    }

    static {
        v = AutoTrap.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

