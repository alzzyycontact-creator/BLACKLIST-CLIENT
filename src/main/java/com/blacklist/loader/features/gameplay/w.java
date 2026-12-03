/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.ElytraControl
 *  com.blacklist.control.InputBinding
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.MovementControl
 *  com.blacklist.loader.ElytraLaunch
 *  com.blacklist.loader.ElytraLaunch$Host
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.movement.ElytraHelper
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.ElytraControl;
import com.blacklist.control.InputBinding;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.loader.ElytraLaunch;
import com.blacklist.module.Module;
import com.blacklist.module.modules.movement.ElytraHelper;
import com.blacklist.render.BlacklistLog;
import java.util.function.BooleanSupplier;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class w
implements ElytraLaunch {
    static final int g = ElytraControl.ticks((double)180.0);
    static final int f = 10;
    static final int K = 3;
    static final int i = 8;
    private ElytraLaunch.Host m;
    private ElytraControl w;
    private ClientPlayerEntity E;
    private ClientWorld c;
    private int C = -1073741824;
    private int F;
    private int z;
    private int q;
    private boolean R;
    private boolean e;
    private boolean k;

    public void attach(ElytraLaunch.Host host) {
        this.m = host;
        Module module = host.module();
        this.w = new ElytraControl(module);
    }

    public void enable() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.Q();
        this.w.reset();
        this.E = minecraftClient.player;
        this.c = minecraftClient.world;
        this.C = minecraftClient.player == null ? -1073741824 : minecraftClient.player.age;
    }

    public void disable() {
        if (this.m == null) {
            return;
        }
        InteractionController.cancel((Module)this.m.module());
        this.Q();
        this.w.reset();
        this.E = null;
        this.c = null;
    }

    private void Q() {
        this.w.releaseJump();
        this.z = 0;
        this.R = false;
        this.e = false;
        this.k = false;
    }

    private boolean C() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.player != null && minecraftClient.world != null && minecraftClient.player == this.E && minecraftClient.world == this.c && MovementControl.canMove() && InteractionController.allowed() && !minecraftClient.player.getAbilities().flying && !minecraftClient.player.hasVehicle() && !minecraftClient.player.isTouchingWater() && !minecraftClient.player.isInLava() && minecraftClient.player.getEquippedStack(EquipmentSlot.field_6174).isOf(Items.field_8833) && !this.m.frozen();
    }

    public void tick() {
        boolean bl;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.w.tick();
        if (!this.C() || this.m.claimedByOther()) {
            InteractionController.cancel((Module)this.m.module());
            this.Q();
            return;
        }
        int n2 = minecraftClient.player.age;
        if (this.z != 0) {
            this.d(n2);
            return;
        }
        if (minecraftClient.player.isOnGround()) {
            this.R = false;
            if (this.e && n2 - this.F > 10) {
                this.e = false;
            }
            if (this.m.combatRelaunch() && !this.e) {
                this.w.pressJump();
                this.F = n2;
                this.e = true;
                BlacklistLog.debug((String)"ElytraHelper", (String)"Relaunch jump through the jump key; waiting {} ticks", (Object[])new Object[]{ElytraControl.ticks((double)this.m.relaunchDelay())});
            }
            return;
        }
        if (this.e && !this.m.combatRelaunch()) {
            this.e = false;
        }
        if (this.e) {
            if (n2 - this.F >= ElytraControl.ticks((double)this.m.relaunchDelay())) {
                this.E(this.m.relaunchFirework());
                this.e = false;
                this.R = true;
            }
            return;
        }
        if (this.m.autoStart() && !minecraftClient.player.isGliding() && minecraftClient.player.fallDistance > 0.0) {
            this.E(this.m.fastStart() && !this.R);
            this.R = true;
            return;
        }
        boolean bl2 = bl = minecraftClient.player.isGliding() && InputBinding.down((long)minecraftClient.getWindow().getHandle(), (int)this.m.fireworkKey());
        if (bl && n2 - this.C >= g) {
            this.r(() -> this.C() && minecraftClient.player.isGliding() && InputBinding.down((long)minecraftClient.getWindow().getHandle(), (int)this.m.fireworkKey()));
        } else if (this.m.autoFirework() && this.m() && n2 - this.C >= ElytraControl.ticks((double)this.m.delay()) && !this.r(n2)) {
            this.r(() -> this.C() && this.m() && !this.r(minecraftClient.player.age));
        }
    }

    private boolean r(int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return n2 - this.C < 8 || ElytraControl.boosting((ClientPlayerEntity)minecraftClient.player);
    }

    private void d(int n2) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (n2 > this.q) {
            InteractionController.cancel((Module)this.m.module());
            this.Q();
            BlacklistLog.debug((String)"ElytraHelper", (String)"Takeoff timed out; released jump input", (Object[])new Object[0]);
            return;
        }
        if (this.z == 2) {
            if (minecraftClient.player.isOnGround()) {
                this.Q();
                return;
            }
            this.w.pressJump();
            this.z = 3;
        } else {
            boolean bl = minecraftClient.player.isGliding();
            BlacklistLog.debug((String)"ElytraHelper", (String)"Takeoff {}; firework={}", (Object[])new Object[]{bl ? "started" : "did not start", this.k && bl});
            if (bl && this.k) {
                this.r(() -> this.C() && minecraftClient.player.isGliding());
            }
            this.z = 0;
            this.k = false;
        }
    }

    private void r(BooleanSupplier booleanSupplier) {
        this.w.requestRocket(booleanSupplier, 4.0, 0, () -> {
            this.C = MinecraftClient.getInstance().player.age;
        });
    }

    private void E(boolean bl) {
        this.w.holdJumpReleased();
        this.k = bl;
        this.z = 2;
        this.q = MinecraftClient.getInstance().player.age + 3;
    }

    private boolean m() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.m.onlyWhileGliding() && !minecraftClient.player.isGliding()) {
            return false;
        }
        LivingEntity livingEntity = ElytraHelper.currentTarget();
        if (this.m.onlyWithTarget() && livingEntity == null) {
            return false;
        }
        double d2 = minecraftClient.player.getVelocity().horizontalLength() * 20.0;
        if (livingEntity != null) {
            return !(minecraftClient.player.distanceTo(livingEntity) < 5.0f) || !(d2 > livingEntity.getVelocity().horizontalLength() * 20.0 * 0.9);
        }
        return d2 <= 22.0;
    }

    public String status() {
        if (this.z != 0) {
            return "Takeoff";
        }
        if (this.e) {
            return "Relaunch";
        }
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity != null && clientPlayerEntity == this.E && this.m.autoFirework() && clientPlayerEntity.isGliding() && !this.w.hasUsableRocket()) {
            return "No rockets";
        }
        return "";
    }
}

