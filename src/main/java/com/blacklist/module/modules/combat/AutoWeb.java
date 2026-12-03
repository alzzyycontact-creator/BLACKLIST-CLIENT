/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.combat.WebFactory
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.Item
 *  net.minecraft.item.Items
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.module.modules.combat;

import com.blacklist.control.CameraState;
import com.blacklist.control.CombatServices;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.PlacementPreview;
import com.blacklist.control.RotationController;
import com.blacklist.loader.WebPlan;
import com.blacklist.module.modules.combat.AutoTrap;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;

public final class AutoWeb
extends PlacementControl.PlacementModule
implements PlacementPreview.Source {
    private final PlacementPreview r;
    private static AutoWeb g;
    private static final boolean u;
    private static Supplier<WebPlan> b;
    private Object h;
    private Object S;
    private int n;
    private final BooleanSetting D;
    private final BooleanSetting d;
    private final BooleanSetting N;
    private final BooleanSetting Q;
    private final BooleanSetting J;
    private final NumberSetting W;
    private final BooleanSetting M;
    private final BooleanSetting p;

    @Override
    public PlacementPreview placementPreview() {
        return this.r;
    }

    @Override
    public void onEnable() {
        super.onEnable();
        this.r.onEnable();
    }

    @Override
    public void onDisable() {
        super.onDisable();
        this.r.clear();
        this.I();
    }

    public AutoWeb() {
        super("AutoWeb", "Places cobwebs on the people you fight");
        AutoWeb autoWeb = this;
        this.r = CombatServices.placementPreview(this, setting -> autoWeb.addSetting(setting), -1.0, -1.0);
        this.D = this.flag("Legs", "Place webs at the opponent's feet", true);
        this.d = this.flag("Head", "Place webs at the opponent's head", true);
        this.N = this.flag("Surround", "Web the lower perimeter", false);
        this.Q = this.flag("Upper Surround", "Web the upper perimeter", false);
        this.J = this.flag("Web Predict", "Predict movement unless the target is already in webs", false);
        this.W = this.number("Predict Ticks", "Ticks of displacement prediction", 2.0, 0.0, 10.0, 0.5);
        this.M = this.flag("Integrate With Trap", "Choose the footprint used by the active AutoTrap", false);
        this.p = this.flag("Auto Sign", "Use ordinary hotbar signs at head positions instead of head webs", false);
        g = this;
        this.W.visibleWhen(this.J::getValue);
        this.rotation.onChange(string -> {
            PlacementControl.cancel(this);
            this.I();
        });
    }

    public static AutoWeb getInstance() {
        return g;
    }

    @Override
    protected void aim(float f, float f2) {
        if (!CameraState.canAcquire(CameraState.Owner.AUTOWEB)) {
            return;
        }
        super.aim(f, f2);
        if (RotationController.owns(RotationController.Owner.PLACEMENT)) {
            this.h = AutoWeb.mc.player;
            this.S = AutoWeb.mc.world;
            this.n = AutoWeb.mc.player.age;
            CameraState.acquire(CameraState.Owner.AUTOWEB);
        } else {
            this.I();
        }
    }

    private void I() {
        this.S = null;
        this.h = null;
        CameraState.release(CameraState.Owner.AUTOWEB);
    }

    public boolean wantsFreeView() {
        return !(!this.isRuntimeActive() || !this.rotation.is("Visible") || AutoWeb.mc.player == null || this.h != AutoWeb.mc.player || this.S != AutoWeb.mc.world || AutoWeb.mc.player.age < this.n || AutoWeb.mc.player.age - this.n > 1 || (Boolean)this.pauseUsing.getValue() != false && AutoWeb.mc.player.isUsingItem() || (Boolean)this.pauseMining.getValue() != false && AutoWeb.mc.options.attackKey.isPressed());
    }

    public float modelBodyYaw(float f) {
        if (!this.isRuntimeActive() || CameraState.owner() != CameraState.Owner.AUTOWEB || !RotationController.owns(RotationController.Owner.PLACEMENT)) {
            return f;
        }
        AutoWeb.mc.player.setHeadYaw(AutoWeb.mc.player.getYaw());
        return AutoWeb.mc.player.getYaw();
    }

    @Override
    public void onTick() {
        this.r.select(null);
        PlacementControl.cancel(this);
        boolean bl = this.ready();
        if (!(bl || this.r.enabled() && this.previewReady())) {
            return;
        }
        WebPlan webPlan = AutoWeb.H();
        if (webPlan == null) {
            this.status("Waiting for the feature to load");
            return;
        }
        PlayerEntity playerEntity = this.target();
        if (playerEntity == null) {
            this.status("Waiting for a target");
            return;
        }
        List<BlockPos> list = webPlan.feet(playerEntity, AutoWeb.mc.world, (Boolean)this.J.getValue() != false ? (Double)this.W.getValue() : 0.0);
        AutoTrap autoTrap = AutoTrap.getInstance();
        if (((Boolean)this.M.getValue()).booleanValue() && autoTrap != null && autoTrap.isRuntimeActive()) {
            list = webPlan.trapFeet(list, autoTrap.positions(playerEntity));
        }
        Item item = (Boolean)this.p.getValue() != false ? webPlan.sign(AutoWeb.mc.player) : null;
        WebPlan.Cells cells = webPlan.cells(list, (Boolean)this.D.getValue(), (Boolean)this.d.getValue(), (Boolean)this.N.getValue(), (Boolean)this.Q.getValue(), item != null);
        if (PlacementControl.slot(Items.COBWEB, (Boolean)this.autoSwitch.getValue()) != -1) {
            for (BlockPos blockPos : cells.webs()) {
                if (!(bl ? this.place(blockPos, Items.COBWEB, playerEntity) : this.previewPlacement(blockPos, Items.COBWEB))) continue;
                this.r.select(blockPos);
                if (bl) {
                    this.status("Preparing web placement");
                }
                return;
            }
        }
        if (item != null) {
            for (BlockPos blockPos : cells.signs()) {
                if (!(bl ? this.place(blockPos, item, playerEntity) : this.previewPlacement(blockPos, item))) continue;
                this.r.select(blockPos);
                if (bl) {
                    this.status("Preparing sign placement");
                }
                return;
            }
        }
        this.status((String)(PlacementControl.slot(Items.COBWEB, (Boolean)this.autoSwitch.getValue()) == -1 ? "Cobwebs missing from hotbar" : "No reachable empty web position: " + PlacementControl.rejection(this)));
    }

    private static WebPlan H() {
        return u ? (b == null ? null : b.get()) : com.blacklist.loader.features.combat.k.c;
    }

    public static void useStreamedPlan(Supplier<WebPlan> supplier) {
        if (!u) {
            throw new IllegalStateException("The streamed AutoWeb host requires its bootstrap marker");
        }
        b = Objects.requireNonNull(supplier);
    }

    static {
        u = AutoWeb.class.getResource("/blacklist-visuals-streamed.marker") != null;
    }
}

