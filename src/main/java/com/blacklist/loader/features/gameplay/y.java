/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraReturn
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.ServerRules
 *  com.blacklist.control.SilentAim
 *  com.blacklist.control.Swings
 *  com.blacklist.loader.ChargeHop
 *  com.blacklist.loader.ChargeHop$Host
 *  com.blacklist.mixin.CombatMinecraftAccessor
 *  com.blacklist.mixin.LungeGameModeAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.aura.Aura
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.KeybindSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.CameraReturn;
import com.blacklist.control.CameraState;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.InteractionController;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.control.ServerRules;
import com.blacklist.control.SilentAim;
import com.blacklist.control.Swings;
import com.blacklist.loader.ChargeHop;
import com.blacklist.loader.features.gameplay.k;
import com.blacklist.mixin.CombatMinecraftAccessor;
import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.component.type.UseCooldownComponent;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.projectile.WindChargeEntity;
import net.minecraft.component.DataComponentTypes;

public final class y
implements ChargeHop {
    private static final int r = 40;
    private static final int I = 30;
    private static final Map<String, Integer> v = new HashMap<String, Integer>();
    private Module V;
    private MinecraftClient x;
    private KeybindSetting B;
    private ModeSetting R;
    private ModeSetting t;
    private BooleanSetting q;
    private BooleanSetting o;
    private NumberSetting H;
    private NumberSetting Z;
    private SilentAim D;
    private CombatHotbarReturn m;
    private boolean k;
    private d K = d.d;
    private boolean L;
    private ClientPlayerEntity T;
    private ClientWorld U;
    private k.o G;
    private long h;
    private long C = Long.MIN_VALUE;
    private int Y;
    private int a;
    private double c;
    private double e;
    private double M;
    private boolean z;
    private float i;
    private float b;
    private final Set<Integer> Q = new HashSet<Integer>();
    private int s;
    private String y = "Set a Hop Bind";
    private int w;

    public void attach(ChargeHop.Host host) {
        if (this.V != null) {
            return;
        }
        this.V = host.module();
        this.x = MinecraftClient.getInstance();
        this.B = host.bind();
        this.R = host.direction();
        this.t = host.jump();
        this.q = host.swapBack();
        this.H = host.turnSpeed();
        this.Z = host.returnSpeed();
        this.o = host.humanize();
        this.D = host.aim();
        this.m = new CombatHotbarReturn(this.V);
    }

    public String status() {
        return this.y;
    }

    public boolean wantsView() {
        return this.T != null && this.T == this.x.player && this.U == this.x.world && (this.K == d.y || this.h == this.C);
    }

    public void press() {
        this.L = true;
    }

    private boolean d() {
        return this.x != null && this.x.player != null && this.x.world != null;
    }

    public void tick() {
        if (!this.d()) {
            this.cancel("Waiting for a world");
            return;
        }
        if (this.T != this.x.player || this.U != this.x.world) {
            this.cancel("World changed");
            this.T = this.x.player;
            this.U = this.x.world;
            this.a = 0;
        }
        ++this.h;
        if (this.a > 0) {
            this.z();
        }
        if (this.K != d.y && this.m.owned() && this.h > this.C) {
            this.M();
        }
        boolean bl = this.L;
        this.L = false;
        if (this.K == d.d) {
            if (bl) {
                this.J();
            } else if ((Integer)this.B.getValue() < 0) {
                this.y = "Set a Hop Bind";
            }
            return;
        }
        if (this.K == d.L) {
            this.T();
            return;
        }
        String string = this.K();
        if (string != null) {
            this.cancel(string);
            return;
        }
        k.o o2 = com.blacklist.loader.features.gameplay.k.r(this.T.getEntityPos(), this.T.getStandingEyeHeight(), this.T.getVelocity(), this.T.isOnGround(), this.s(), this.f()[0], this.C(), this::w);
        if (o2 == null) {
            this.cancel("No ground close enough for a boost");
            return;
        }
        this.G = o2;
        this.q();
        InteractionController.requestUse((Module)this.V, this::D, () -> this.K == d.y && this.K() == null && this.v() && this.Y());
        if (++this.w > 30) {
            this.cancel(this.Y() ? "The throw could not go out" : "The turn did not reach a throw angle in time");
        }
    }

    private void J() {
        String string = this.K();
        if (string == null) {
            string = this.V();
        }
        if (string != null) {
            this.y = string;
            BlacklistLog.info((String)"WindHop", (String)"Hop refused: {}", (Object[])new Object[]{string});
            return;
        }
        ClientPlayerEntity clientPlayerEntity = this.T;
        float f2 = this.f()[0];
        boolean bl = !this.t.is("Off") && clientPlayerEntity.isOnGround();
        this.G = com.blacklist.loader.features.gameplay.k.r(clientPlayerEntity.getEntityPos(), clientPlayerEntity.getStandingEyeHeight(), clientPlayerEntity.getVelocity(), clientPlayerEntity.isOnGround(), this.s(), f2, this.C(), this::w);
        if (this.G == null) {
            this.y = "No ground close enough for a boost";
            BlacklistLog.info((String)"WindHop", (String)"Hop refused: no burst within {} blocks of you", (Object[])new Object[]{2.4});
            return;
        }
        this.K = d.y;
        this.w = 0;
        ThreadLocalRandom threadLocalRandom = ThreadLocalRandom.current();
        this.i = this.C() ? (float)(threadLocalRandom.nextDouble() * 6.0 - 3.0) : 0.0f;
        this.b = this.C() ? (float)(threadLocalRandom.nextDouble() * 4.0 - 2.0) : (float)(-(threadLocalRandom.nextDouble() * 3.0));
        this.D.mark();
        this.Q();
        BlacklistLog.info((String)"WindHop", (String)"Hop: {}, best throw yaw {} pitch {}, burst after {} ticks at {}, predicted push {} up {} along ({} blocks/tick), jump {}; turn {}/tick, return {}/tick, humanize {}", (Object[])new Object[]{this.R.getValue(), com.blacklist.loader.features.gameplay.y.N(this.G.x()), com.blacklist.loader.features.gameplay.y.N(this.G.s()), this.G.K(), com.blacklist.loader.features.gameplay.y.V(this.G.F()), com.blacklist.loader.features.gameplay.y.N(this.G.u().y), com.blacklist.loader.features.gameplay.y.N(Math.hypot(this.G.u().x, this.G.u().z)), com.blacklist.loader.features.gameplay.y.N(this.G.u().length()), bl ? this.t.getValue() : "none", ((Double)this.H.getValue()).intValue(), ((Double)this.Z.getValue()).intValue(), this.o.getValue()});
        this.q();
        InteractionController.requestUse((Module)this.V, this::D, () -> this.K == d.y && this.K() == null && this.v() && this.Y());
    }

    private boolean C() {
        return this.R.is("Forward");
    }

    private boolean s() {
        return this.t.is("With Throw") && this.T.isOnGround();
    }

    private k.o o() {
        return com.blacklist.loader.features.gameplay.k.S(this.T.getEntityPos(), this.T.getStandingEyeHeight(), this.T.getVelocity(), this.T.isOnGround(), this.s(), this.T.getYaw(), this.T.getPitch(), this::w);
    }

    private boolean Y() {
        return com.blacklist.loader.features.gameplay.k.l(this.G, this.o(), this.f()[0], this.C());
    }

    private float[] h() {
        if (!this.C()) {
            return new float[]{this.T.getYaw(), Math.min(90.0f, this.G.s() + this.b)};
        }
        return new float[]{this.G.x() + this.i, MathHelper.clamp(this.G.s() + this.b, -90.0f, 90.0f)};
    }

    private void Q() {
        int n2 = PlacementControl.slot((Item)Items.field_49098, (boolean)true);
        if (n2 < 0 || n2 == this.T.getInventory().getSelectedSlot() || !this.m.take(this.T, n2)) {
            return;
        }
        if (this.x.interactionManager != null) {
            ((LungeGameModeAccessor)this.x.interactionManager).blacklistSyncCarriedItem();
        }
    }

    private k.m w(Vec3d vec3d, Vec3d vec3d2) {
        BlockHitResult blockHitResult = this.U.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, this.T));
        if (blockHitResult.getType() == HitResult.Type.field_1333) {
            return null;
        }
        return new k.m(blockHitResult.getPos(), Vec3d.of(blockHitResult.getSide().getVector()));
    }

    private void q() {
        if (!InteractionController.canAim((Module)this.V)) {
            return;
        }
        CameraState.acquire((CameraState.Owner)CameraState.Owner.WINDHOP);
        if (CameraState.owner() != CameraState.Owner.WINDHOP) {
            return;
        }
        float[] fArray = this.h();
        float[] fArray2 = this.D.step(this.T.getYaw(), this.T.getPitch(), fArray[0], fArray[1], ((Double)this.H.getValue()).doubleValue(), ((Boolean)this.o.getValue()).booleanValue());
        RotationController.request((Module)this.V, (RotationController.Owner)RotationController.Owner.WINDHOP, (float)fArray2[0], (float)fArray2[1], (double)1.0);
    }

    private void D() {
        boolean bl;
        ClientPlayerEntity clientPlayerEntity = this.T;
        k.o o2 = this.o();
        if (this.K != d.y || !com.blacklist.loader.features.gameplay.k.l(this.G, o2, this.f()[0], this.C())) {
            return;
        }
        boolean bl2 = bl = !this.t.is("Off") && clientPlayerEntity.isOnGround();
        if (this.t.is("With Throw") && bl) {
            clientPlayerEntity.jump();
        }
        this.Q.clear();
        for (Entity entity : this.x.world.getEntities()) {
            WindChargeEntity windChargeEntity;
            if (!(entity instanceof WindChargeEntity) || (windChargeEntity = (WindChargeEntity)entity).getOwner() != clientPlayerEntity) continue;
            this.Q.add(windChargeEntity.getId());
        }
        if (!this.E()) {
            this.cancel("The wind charge throw was rejected");
            return;
        }
        this.C = this.h;
        this.s = -1;
        this.c = this.e = clientPlayerEntity.getY();
        this.M = clientPlayerEntity.getVelocity().y;
        this.z = false;
        this.a = 40;
        String string = this.j();
        int n2 = v.getOrDefault(string, 0);
        this.Y = com.blacklist.loader.features.gameplay.k.U(o2.K(), this.U(), n2);
        if (this.t.is("Timed") && bl && this.Y > 0) {
            this.K = d.L;
            this.y = "Wind charge thrown; jump in " + this.Y + " ticks";
        } else {
            if (this.t.is("Timed") && bl) {
                clientPlayerEntity.jump();
            }
            this.K = d.d;
            this.y = "Wind charge thrown";
        }
        double d2 = com.blacklist.loader.features.gameplay.k.j(this.G, this.f()[0], this.C());
        BlacklistLog.info((String)"WindHop", (String)"Thrown at yaw {} pitch {} ({} of the best push) after a turn of {}; jump {} ({} ticks from {}), round trip {} ticks", (Object[])new Object[]{com.blacklist.loader.features.gameplay.y.N(clientPlayerEntity.getYaw()), com.blacklist.loader.features.gameplay.y.N(clientPlayerEntity.getPitch()), d2 > 0.0 ? String.format(Locale.ROOT, "%.0f%%", 100.0 * com.blacklist.loader.features.gameplay.k.j(o2, this.f()[0], this.C()) / d2) : "?", this.D.summary(), bl ? this.t.getValue() : "none", this.Y, n2 > 0 ? "measured hops" : "ping", this.U()});
    }

    private void T() {
        if (this.h - this.C < (long)this.Y) {
            return;
        }
        this.K = d.d;
        if (this.T.isOnGround() && !this.z) {
            this.T.jump();
            this.y = "Jumped for the burst";
        } else {
            this.y = this.z ? "The push came before the jump" : "Left the ground before the jump";
        }
    }

    private void z() {
        ClientPlayerEntity clientPlayerEntity = this.T;
        if (this.s < 0) {
            for (Entity object2 : this.x.world.getEntities()) {
                WindChargeEntity windChargeEntity;
                if (!(object2 instanceof WindChargeEntity) || (windChargeEntity = (WindChargeEntity)object2).getOwner() != clientPlayerEntity || this.Q.contains(windChargeEntity.getId())) continue;
                this.s = (int)(this.h - this.C);
                break;
            }
        }
        double d2 = clientPlayerEntity.getVelocity().y;
        if (!this.z && d2 - this.M > 0.5) {
            this.z = true;
            int n2 = (int)(this.h - this.C);
            v.put(this.j(), n2);
            BlacklistLog.info((String)"WindHop", (String)"Push arrived {} ticks after the throw: vertical speed {} to {}", (Object[])new Object[]{n2, com.blacklist.loader.features.gameplay.y.N(this.M), com.blacklist.loader.features.gameplay.y.N(d2)});
        }
        this.M = d2;
        this.e = Math.max(this.e, clientPlayerEntity.getY());
        if (--this.a > 0) {
            return;
        }
        Object object = this.s >= 0 ? "your wind charge appeared " + this.s + " ticks after the throw" : (this.z ? "the burst pushed you, so the server spawned the throw" : "no wind charge from you was seen and nothing pushed you: the server may not have spawned the throw (an anticheat or plugin may have cancelled it), or it burst between two ticks and missed you");
        String string = this.z || this.s < 0 ? "" : "; no push seen, so the burst missed you or this server changes wind charge knockback";
        String string2 = ServerRules.brand();
        BlacklistLog.info((String)"WindHop", (String)"Hop result: rose {} blocks; {}{}; server {}", (Object[])new Object[]{com.blacklist.loader.features.gameplay.y.N(this.e - this.c), object, string, string2 == null ? "singleplayer" : string2});
        if (this.K == d.d) {
            this.y = String.format(Locale.ROOT, "Hopped %.1f blocks", this.e - this.c);
        }
    }

    private String K() {
        if (!InteractionController.allowed() || this.x.currentScreen != null) {
            return "Paused: a screen is open";
        }
        if (!this.x.isWindowFocused()) {
            return "Paused: the window lost focus";
        }
        if (CameraState.owner() != CameraState.Owner.WINDHOP && !CameraState.canAcquire((CameraState.Owner)CameraState.Owner.WINDHOP)) {
            return "Paused: Freecam, Freelook or a pearl catch holds the view";
        }
        if (this.T.hasVehicle()) {
            return "Not while riding";
        }
        if (this.T.isTouchingWater() || this.T.isSubmergedIn(FluidTags.field_15517) || this.T.isInLava()) {
            return "Not in water or lava";
        }
        if (this.T.isGliding()) {
            return "Not while gliding";
        }
        return null;
    }

    private String V() {
        if (this.T.isUsingItem()) {
            return "Stop using your item first";
        }
        if (Aura.blocksUse()) {
            return "Paused while Kill Aura lowers your shield";
        }
        int n2 = PlacementControl.slot((Item)Items.field_49098, (boolean)true);
        if (n2 == -1) {
            return "No wind charges in your hotbar or hands";
        }
        ItemStack itemStack = this.d(n2);
        if (!itemStack.isItemEnabled(this.U.getEnabledFeatures())) {
            return "Wind charges are disabled here";
        }
        float f2 = this.T.getItemCooldownManager().getCooldownProgress(itemStack, 0.0f);
        if (f2 > 0.0f) {
            UseCooldownComponent useCooldownComponent = itemStack.get(DataComponentTypes.field_53966);
            return String.format(Locale.ROOT, "Wind charge cooling down (%.2f s)", (double)(f2 * (float)(useCooldownComponent == null ? 10 : useCooldownComponent.getCooldownTicks())) / 20.0);
        }
        if (n2 >= 0 && n2 != this.T.getInventory().getSelectedSlot() && !CombatHotbarReturn.available((Module)this.V)) {
            return "Hotbar busy";
        }
        return null;
    }

    private ItemStack d(int n2) {
        return n2 == -2 ? this.T.getOffHandStack() : this.T.getInventory().getStack(n2);
    }

    private boolean v() {
        int n2 = PlacementControl.slot((Item)Items.field_49098, (boolean)true);
        return n2 != -1 && !this.T.getItemCooldownManager().isCoolingDown(this.d(n2)) && !Aura.blocksUse() && (n2 == -2 || n2 == this.T.getInventory().getSelectedSlot() || CombatHotbarReturn.available((Module)this.V));
    }

    private boolean E() {
        Hand hand;
        int n2 = PlacementControl.slot((Item)Items.field_49098, (boolean)true);
        if (n2 == -1) {
            return false;
        }
        Hand hand2 = hand = n2 == -2 ? Hand.field_5810 : Hand.field_5808;
        if (n2 >= 0 && n2 != this.T.getInventory().getSelectedSlot() && !this.m.take(this.T, n2)) {
            return false;
        }
        boolean bl = this.x.interactionManager.interactItem(this.T, hand).isAccepted();
        if (bl) {
            Swings.use((LivingEntity)this.T, (Hand)hand);
            ((CombatMinecraftAccessor)this.x).blacklistUseDelay(4);
        }
        return bl;
    }

    private void M() {
        if (!this.m.owned()) {
            return;
        }
        int n2 = this.T == null ? -1 : this.T.getInventory().getSelectedSlot();
        this.m.drop(this.x, ((Boolean)this.q.getValue()).booleanValue());
        if (this.T != null && this.T == this.x.player && this.x.interactionManager != null && n2 != this.T.getInventory().getSelectedSlot()) {
            ((LungeGameModeAccessor)this.x.interactionManager).blacklistSyncCarriedItem();
        }
    }

    private float[] f() {
        if (!CameraState.independentView()) {
            return new float[]{this.T.getYaw(), this.T.getPitch()};
        }
        return CameraState.releaseLook((float)CameraState.yaw(), (float)CameraState.pitch(), (boolean)this.x.options.getPerspective().isFrontView());
    }

    private int U() {
        ClientPlayNetworkHandler clientPlayNetworkHandler = this.x.getNetworkHandler();
        PlayerListEntry playerListEntry = clientPlayNetworkHandler == null || this.T == null ? null : clientPlayNetworkHandler.getPlayerListEntry(this.T.getUuid());
        return playerListEntry == null ? 0 : Math.max(0, Math.round((float)playerListEntry.getLatency() / 50.0f));
    }

    private String j() {
        ServerInfo serverInfo = this.x.getCurrentServerEntry();
        return serverInfo != null ? serverInfo.address : (this.x.isIntegratedServerRunning() ? "singleplayer" : "this server");
    }

    public void cancel(String string) {
        boolean bl = this.K != d.d;
        InteractionController.cancel((Module)this.V);
        this.M();
        this.K = d.d;
        CameraState.releaseSmoothly((CameraState.Owner)CameraState.Owner.WINDHOP, (CameraReturn)this.D, (double)((Double)this.Z.getValue()), (boolean)((Boolean)this.o.getValue()));
        if (bl) {
            this.y = string;
            BlacklistLog.info((String)"WindHop", (String)"Hop cancelled: {}", (Object[])new Object[]{string});
        }
    }

    private static String N(double d2) {
        return String.format(Locale.ROOT, "%.2f", d2);
    }

    private static String V(Vec3d vec3d) {
        return String.format(Locale.ROOT, "(%.1f, %.1f, %.1f)", vec3d.x, vec3d.y, vec3d.z);
    }

    public void enable() {
        this.k = true;
        this.T = null;
        this.U = null;
        this.K = d.d;
        this.C = Long.MIN_VALUE;
        this.a = 0;
        this.y = (Integer)this.B.getValue() < 0 ? "Set a Hop Bind" : "Ready";
        BlacklistLog.info((String)"WindHop", (String)"Enabled; direction={}, jump={}, swap back={}, turn speed={}, return speed={}, humanize={}", (Object[])new Object[]{this.R.getValue(), this.t.getValue(), this.q.getValue(), ((Double)this.H.getValue()).intValue(), ((Double)this.Z.getValue()).intValue(), this.o.getValue()});
    }

    public void disable() {
        if (!this.k) {
            return;
        }
        this.k = false;
        this.cancel("Disabled");
        this.T = null;
        this.U = null;
        BlacklistLog.info((String)"WindHop", (String)"Disabled; pending throw and view released", (Object[])new Object[0]);
    }

    private static enum d {

        d,
        y,
        L;

    }
}

