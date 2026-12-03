/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraReturn
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.CombatAim
 *  com.blacklist.control.CombatHotbarReturn
 *  com.blacklist.control.CombatPortSupport
 *  com.blacklist.control.CrystalAim
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.InteractionGeometry
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.control.ServerRules
 *  com.blacklist.loader.MaceAssist
 *  com.blacklist.loader.MaceAssist$Host
 *  com.blacklist.mixin.CombatLocalPlayerAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.module.modules.combat.aura.AuraRaycast
 *  com.blacklist.module.modules.combat.aura.AuraRotation
 *  com.blacklist.module.modules.combat.aura.FunTimeRotation
 *  com.blacklist.module.modules.combat.aura.LegitRotation
 *  com.blacklist.module.modules.combat.aura.MatrixRotation
 *  com.blacklist.module.modules.combat.aura.PolarRotation
 *  com.blacklist.module.modules.combat.aura.RotationMath
 *  com.blacklist.module.modules.combat.aura.RotationMode
 *  com.blacklist.module.modules.combat.aura.SlothRotation
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.combat;

import com.blacklist.control.CameraReturn;
import com.blacklist.control.CameraState;
import com.blacklist.control.CombatAim;
import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatPortSupport;
import com.blacklist.control.CrystalAim;
import com.blacklist.control.InteractionController;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.control.RotationController;
import com.blacklist.control.ServerRules;
import com.blacklist.loader.MaceAssist;
import com.blacklist.loader.features.combat.e;
import com.blacklist.loader.features.combat.sy;
import com.blacklist.mixin.CombatLocalPlayerAccessor;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.AuraRaycast;
import com.blacklist.module.modules.combat.aura.AuraRotation;
import com.blacklist.module.modules.combat.aura.FunTimeRotation;
import com.blacklist.module.modules.combat.aura.LegitRotation;
import com.blacklist.module.modules.combat.aura.MatrixRotation;
import com.blacklist.module.modules.combat.aura.PolarRotation;
import com.blacklist.module.modules.combat.aura.RotationMath;
import com.blacklist.module.modules.combat.aura.RotationMode;
import com.blacklist.module.modules.combat.aura.SlothRotation;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.MaceItem;

public final class y
implements MaceAssist {
    private MaceAssist.Host z;
    private Module p;
    private BooleanSetting N;
    private BooleanSetting w;
    private BooleanSetting Q;
    private BooleanSetting u;
    private BooleanSetting h;
    private BooleanSetting a;
    private BooleanSetting E;
    private ModeSetting I;
    private ModeSetting X;
    private ModeSetting V;
    private ModeSetting D;
    private ModeSetting U;
    private NumberSetting m;
    private NumberSetting q;
    private NumberSetting j;
    private NumberSetting n;
    private CombatHotbarReturn S;
    private e b;
    private final SlothRotation i = new SlothRotation();
    private final FunTimeRotation P = new FunTimeRotation();
    private final PolarRotation v = new PolarRotation();
    private final MatrixRotation e = new MatrixRotation();
    private final LegitRotation l = new LegitRotation();
    private RotationMode M;
    private boolean W;
    private ClientPlayerEntity g;
    private Object A;
    private int d = Integer.MIN_VALUE;
    private LivingEntity Z;
    private String H = "";
    private String y = "";

    public void attach(final MaceAssist.Host host) {
        if (this.z != null) {
            return;
        }
        this.z = host;
        this.p = host.module();
        this.N = host.autoSwap();
        this.I = host.pick();
        this.w = host.breachSwap();
        this.Q = host.swapBack();
        this.u = host.smashAssist();
        this.X = host.smashTiming();
        this.m = host.minFall();
        this.h = host.mobs();
        this.a = host.silentAim();
        this.q = host.aimRange();
        this.j = host.turnSpeed();
        this.V = host.rotation();
        this.E = host.leadTurn();
        this.D = host.stunSlam();
        this.U = host.rangeRing();
        this.n = host.returnSpeed();
        this.S = new CombatHotbarReturn(this.p);
        this.b = new e(this.p, "Mace", this.S, new e.r(){
            final /* synthetic */ y this$0;
            {
                this.this$0 = y.this;
            }

            @Override
            public double V(ClientPlayerEntity clientPlayerEntity) {
                return this.this$0.h(clientPlayerEntity);
            }

            @Override
            public boolean P(ClientPlayerEntity clientPlayerEntity) {
                return this.this$0.d(clientPlayerEntity);
            }

            @Override
            public int D(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
                return this.this$0.A(clientPlayerEntity, livingEntity);
            }

            @Override
            public boolean J() {
                return (Boolean)this.this$0.Q.getValue();
            }

            @Override
            public void o(String string) {
                host.status(string);
            }
        });
    }

    private boolean M() {
        return (Boolean)this.u.getValue() != false || (Boolean)this.a.getValue() != false;
    }

    public void enable() {
        if (this.z == null) {
            return;
        }
        this.o();
    }

    public void disable() {
        if (this.z == null) {
            return;
        }
        this.o();
        this.releaseAim();
        this.S.drop(MinecraftClient.getInstance(), ((Boolean)this.Q.getValue()).booleanValue());
    }

    public void beforeInput() {
        if (this.z == null) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.g = null;
        this.A = null;
        this.d = Integer.MIN_VALUE;
        if (minecraftClient.player != null && minecraftClient.player.isOnGround()) {
            this.S();
        }
        if (!this.b.S()) {
            this.S.tick(minecraftClient, ((Boolean)this.Q.getValue()).booleanValue());
        }
    }

    private void S() {
        this.b.n();
        this.H = "";
    }

    private double h(ClientPlayerEntity clientPlayerEntity) {
        return sy.n(clientPlayerEntity.fallDistance, this.b.Y(), clientPlayerEntity.getY());
    }

    private boolean d(ClientPlayerEntity clientPlayerEntity) {
        return MaceItem.shouldDealAdditionalDamage(clientPlayerEntity) && this.h(clientPlayerEntity) > 1.5;
    }

    public void beforeAttack(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        LivingEntity livingEntity;
        block10: {
            block9: {
                if (this.z == null || !this.p.isRuntimeActive() || clientPlayerEntity != MinecraftClient.getInstance().player || !(entity instanceof LivingEntity)) break block9;
                livingEntity = (LivingEntity)entity;
                if (!com.blacklist.loader.features.combat.e.J(this.p)) break block10;
            }
            return;
        }
        boolean bl = this.d(clientPlayerEntity);
        if (this.claimsStunSlam(clientPlayerEntity, entity)) {
            this.b.S(clientPlayerEntity, livingEntity, this.D.is("Same Tick"));
            return;
        }
        if (!((Boolean)this.N.getValue()).booleanValue() || CombatPortSupport.shieldBlocks((LivingEntity)livingEntity, (ClientPlayerEntity)clientPlayerEntity) && !CombatPortSupport.shieldBroken((LivingEntity)livingEntity)) {
            return;
        }
        if (!(bl || ((Boolean)this.w.getValue()).booleanValue() && !this.K("Breach Swap"))) {
            return;
        }
        int n2 = this.H(clientPlayerEntity, livingEntity, bl);
        if (n2 < 0 || !sy.b(bl, com.blacklist.loader.features.combat.e.v(clientPlayerEntity, clientPlayerEntity.getInventory().getStack(n2), livingEntity), com.blacklist.loader.features.combat.e.v(clientPlayerEntity, clientPlayerEntity.getMainHandStack(), livingEntity))) {
            return;
        }
        int n3 = clientPlayerEntity.getInventory().getSelectedSlot();
        if (this.S.take(clientPlayerEntity, n2) && n3 != n2) {
            BlacklistLog.debug((String)"Mace", (String)"Selected hotbar slot {} for {} hit", (Object[])new Object[]{n2 + 1, bl ? "smash" : "Breach"});
        }
        if (bl) {
            this.b.R(clientPlayerEntity, livingEntity);
        }
    }

    private boolean K(String string) {
        if (!ServerRules.refreshesOnSwap()) {
            return false;
        }
        if (!string.equals(this.y)) {
            BlacklistLog.info((String)"Mace", (String)"{} skipped: {} resets the charge on a swap", (Object[])new Object[]{string, ServerRules.brand()});
        }
        this.y = string;
        return true;
    }

    public boolean claimsStunSlam(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        PlayerEntity playerEntity;
        block3: {
            block2: {
                if (this.z == null || !this.p.isRuntimeActive() || this.D.is("Off") || clientPlayerEntity != MinecraftClient.getInstance().player || !(entity instanceof PlayerEntity)) break block2;
                playerEntity = (PlayerEntity)entity;
                if (!InteractionController.automatedAttack() && !com.blacklist.loader.features.combat.e.J(this.p) && this.d(clientPlayerEntity)) break block3;
            }
            return false;
        }
        sy.n n2 = sy.B((String)this.D.getValue(), CombatPortSupport.shieldBlocks((LivingEntity)playerEntity, (ClientPlayerEntity)clientPlayerEntity), CombatPortSupport.shieldBroken((LivingEntity)playerEntity), CombatPortSupport.shieldBreakerSlot((ClientPlayerEntity)clientPlayerEntity) >= 0, this.A(clientPlayerEntity, playerEntity) >= 0);
        return n2 == sy.n.x || n2 == sy.n.I;
    }

    public void afterAttack(ClientPlayerEntity clientPlayerEntity, Entity entity) {
        if (this.z == null || !this.p.isRuntimeActive()) {
            return;
        }
        this.b.d(MinecraftClient.getInstance(), clientPlayerEntity, entity);
    }

    private int A(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        if (clientPlayerEntity.getMainHandStack().isOf(Items.field_49814) && !clientPlayerEntity.getMainHandStack().willBreakNextUse()) {
            return clientPlayerEntity.getInventory().getSelectedSlot();
        }
        return (Boolean)this.N.getValue() != false ? this.H(clientPlayerEntity, livingEntity, true) : -1;
    }

    private int H(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, boolean bl) {
        return com.blacklist.loader.features.combat.e.Z(clientPlayerEntity, livingEntity, bl, this.I.is("Wind Burst"));
    }

    public void tick() {
        LivingEntity livingEntity;
        if (this.z == null) {
            return;
        }
        boolean bl = this.W;
        this.W = false;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (com.blacklist.loader.features.combat.e.J(this.p)) {
            this.releaseAim();
            this.z.status("Paused for " + com.blacklist.loader.features.combat.e.F().getDisplayName());
            return;
        }
        if (minecraftClient.player != null) {
            this.b.Y(minecraftClient.player);
            this.w(minecraftClient.player);
        }
        this.z.status(this.b.U() ? (this.b.Z() ? "Waiting for the server" : "Smash used this fall") : "Waiting");
        if (this.b.h()) {
            this.b.Q(minecraftClient);
            return;
        }
        this.b.i(minecraftClient.player);
        if (!this.M()) {
            this.releaseAim();
            return;
        }
        LivingEntity livingEntity2 = livingEntity = (Boolean)this.a.getValue() != false ? this.H(minecraftClient) : null;
        if (livingEntity == null) {
            this.releaseAim();
        }
        if (!CombatPortSupport.canAct((MinecraftClient)minecraftClient, (CameraState.Owner)CameraState.Owner.MACE) || !CombatHotbarReturn.available((Module)this.p)) {
            this.releaseAim();
            return;
        }
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        EntityHitResult entityHitResult = CombatPortSupport.crosshairHit((MinecraftClient)minecraftClient);
        LivingEntity livingEntity3 = this.Y(clientPlayerEntity, entityHitResult, livingEntity);
        boolean bl2 = livingEntity3 != null || livingEntity != null;
        String string = sy.J(CombatPortSupport.actedThisTick((ClientPlayerEntity)clientPlayerEntity), CombatPortSupport.clickPending((MinecraftClient)minecraftClient), CombatPortSupport.rightClickComing((MinecraftClient)minecraftClient), livingEntity == null && RotationController.hasOwner(), CombatPortSupport.handsFree((MinecraftClient)minecraftClient, (ClientPlayerEntity)clientPlayerEntity), clientPlayerEntity.getVelocity().y < 0.0, this.d(clientPlayerEntity), this.h(clientPlayerEntity), (Double)this.m.getValue(), this.b.U() && !this.b.Z(), this.b.Z(), livingEntity3 != null && this.A(clientPlayerEntity, livingEntity3) >= 0, livingEntity3 != null);
        if (string == null) {
            this.V(minecraftClient, clientPlayerEntity, entityHitResult, livingEntity3, livingEntity, bl);
        } else if (bl2) {
            this.C(string, clientPlayerEntity, livingEntity);
        }
        if (livingEntity == null || this.b.U() && !this.b.Z()) {
            this.releaseAim();
        } else if (!CombatPortSupport.actedThisTick((ClientPlayerEntity)clientPlayerEntity)) {
            this.j(minecraftClient, livingEntity);
        }
    }

    private LivingEntity Y(ClientPlayerEntity clientPlayerEntity, EntityHitResult entityHitResult, LivingEntity livingEntity) {
        Entity entity;
        if (entityHitResult == null || !((entity = entityHitResult.getEntity()) instanceof LivingEntity)) {
            return null;
        }
        LivingEntity livingEntity2 = (LivingEntity)entity;
        if (!((Boolean)this.u.getValue()).booleanValue() && livingEntity2 != livingEntity) {
            return null;
        }
        if (!CombatPortSupport.enemy((ClientPlayerEntity)clientPlayerEntity, (Entity)livingEntity2) || !(livingEntity2 instanceof PlayerEntity) && !((Boolean)this.h.getValue()).booleanValue()) {
            return null;
        }
        return livingEntity2;
    }

    private void C(String string, ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        if (string.equals(this.H)) {
            return;
        }
        this.H = string;
        BlacklistLog.info((String)"Mace", (String)"Smash held: {}; fall {}, speed {}{}", (Object[])new Object[]{string, com.blacklist.loader.features.combat.y.e(this.h(clientPlayerEntity)), com.blacklist.loader.features.combat.y.e(clientPlayerEntity.getVelocity().y), livingEntity == null ? "" : ", Silent Aim target " + com.blacklist.loader.features.combat.y.I(livingEntity) + " at " + com.blacklist.loader.features.combat.y.e(InteractionGeometry.distance((Vec3d)clientPlayerEntity.getEyePos(), (Box)livingEntity.getBoundingBox()))});
    }

    private void V(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity, EntityHitResult entityHitResult, LivingEntity livingEntity, LivingEntity livingEntity2, boolean bl) {
        this.H = "";
        sy.n n2 = sy.B((String)this.D.getValue(), CombatPortSupport.shieldBlocks((LivingEntity)livingEntity, (ClientPlayerEntity)clientPlayerEntity), CombatPortSupport.shieldBroken((LivingEntity)livingEntity), CombatPortSupport.shieldBreakerSlot((ClientPlayerEntity)clientPlayerEntity) >= 0, this.A(clientPlayerEntity, livingEntity) >= 0);
        if (n2 == sy.n.I && com.blacklist.loader.features.combat.y.d(clientPlayerEntity, livingEntity) || n2 == sy.n.A) {
            this.b(minecraftClient, clientPlayerEntity, livingEntity, n2);
            return;
        }
        if (n2 == sy.n.b && CombatPortSupport.shieldBlocks((LivingEntity)livingEntity, (ClientPlayerEntity)clientPlayerEntity) && !CombatPortSupport.shieldBroken((LivingEntity)livingEntity)) {
            this.C("raised shield and no axe in the hotbar", clientPlayerEntity, livingEntity2);
            return;
        }
        if (this.holdsSmash(clientPlayerEntity, livingEntity)) {
            this.W = true;
            this.g = clientPlayerEntity;
            this.A = minecraftClient.world;
            this.d = clientPlayerEntity.age;
            clientPlayerEntity.setSprinting(false);
            CombatPortSupport.setAttackDelay((MinecraftClient)minecraftClient, (int)Math.max(CombatPortSupport.attackDelay((MinecraftClient)minecraftClient), 1));
            this.z.status("Delaying smash");
            if (!bl) {
                BlacklistLog.debug((String)"Mace", (String)"Delaying smash while the predicted next step remains in reach", (Object[])new Object[0]);
            }
            return;
        }
        if (n2 != sy.n.b) {
            this.b(minecraftClient, clientPlayerEntity, livingEntity, n2);
            return;
        }
        this.b.v(minecraftClient, clientPlayerEntity, entityHitResult, livingEntity, ", silent=" + (livingEntity == livingEntity2));
    }

    private void b(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, sy.n n2) {
        this.b.z(minecraftClient, clientPlayerEntity, livingEntity, n2);
    }

    private void w(ClientPlayerEntity clientPlayerEntity) {
        this.b.h(clientPlayerEntity, "the next smash needs a new fall of Min Fall " + com.blacklist.loader.features.combat.y.e(Math.max((Double)this.m.getValue(), 1.5)) + " from the top");
    }

    private LivingEntity H(MinecraftClient minecraftClient) {
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity == null || minecraftClient.world == null || this.b.U() && !this.b.Z() || clientPlayerEntity.isOnGround() || clientPlayerEntity.getVelocity().y >= 0.0 || !CameraState.canAcquire((CameraState.Owner)CameraState.Owner.MACE)) {
            return null;
        }
        if (this.Z != null && this.B(clientPlayerEntity, this.Z, this.H(clientPlayerEntity, this.Z))) {
            return this.Z;
        }
        Vec3d vec3d = clientPlayerEntity.getEyePos();
        double d2 = 16.0;
        LivingEntity livingEntity = null;
        double d3 = Double.MAX_VALUE;
        for (Entity entity2 : minecraftClient.world.getOtherEntities(clientPlayerEntity, clientPlayerEntity.getBoundingBox().expand(Math.max((Double)this.q.getValue(), d2)), entity -> entity instanceof LivingEntity)) {
            LivingEntity livingEntity2 = (LivingEntity)entity2;
            double d4 = InteractionGeometry.distance((Vec3d)vec3d, (Box)livingEntity2.getBoundingBox());
            if (!(d4 < d3) || !this.B(clientPlayerEntity, livingEntity2, this.H(clientPlayerEntity, livingEntity2))) continue;
            livingEntity = livingEntity2;
            d3 = d4;
        }
        return livingEntity;
    }

    private double H(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        AuraRotation auraRotation = new AuraRotation(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
        int n2 = this.h().ticksToReach(auraRotation, RotationMath.toward((Vec3d)com.blacklist.loader.features.combat.y.y(clientPlayerEntity, livingEntity)));
        return sy.r((Double)this.q.getValue(), (Boolean)this.E.getValue(), -clientPlayerEntity.getVelocity().y, n2, clientPlayerEntity.getEntityInteractionRange());
    }

    public double ringRange(ClientPlayerEntity clientPlayerEntity) {
        if (this.z == null || !this.p.isRuntimeActive() || !((Boolean)this.a.getValue()).booleanValue() || clientPlayerEntity == null || this.U.is("Off") || this.U.is("In Air") && clientPlayerEntity.isOnGround()) {
            return 0.0;
        }
        AuraRotation auraRotation = new AuraRotation(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
        int n2 = this.h().ticksToReach(auraRotation, new AuraRotation(clientPlayerEntity.getYaw(), 90.0f));
        return sy.r((Double)this.q.getValue(), (Boolean)this.E.getValue(), -clientPlayerEntity.getVelocity().y, n2, clientPlayerEntity.getEntityInteractionRange());
    }

    public double ringRadius(double d2, double d3, double d4) {
        return sy.ringRadius(d2, d3, d4);
    }

    public LivingEntity aimTarget() {
        return this.Z;
    }

    private boolean B(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity, double d2) {
        Vec3d vec3d = clientPlayerEntity.getEyePos();
        return CombatPortSupport.enemy((ClientPlayerEntity)clientPlayerEntity, (Entity)livingEntity) && (livingEntity instanceof PlayerEntity || (Boolean)this.h.getValue() != false) && InteractionGeometry.distance((Vec3d)vec3d, (Box)livingEntity.getBoundingBox()) <= d2 && this.smashReady(clientPlayerEntity, livingEntity) && CombatPortSupport.lineClear((ClientPlayerEntity)clientPlayerEntity, (Vec3d)vec3d, (Vec3d)com.blacklist.loader.features.combat.y.y(clientPlayerEntity, livingEntity));
    }

    private static Vec3d y(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        Box box = livingEntity.getBoundingBox();
        Vec3d vec3d = clientPlayerEntity.getEyePos();
        Box box2 = box.contract(Math.min(0.1, box.getLengthX() * 0.25), Math.min(0.1, box.getLengthY() * 0.25), Math.min(0.1, box.getLengthZ() * 0.25));
        Vec3d vec3d2 = new Vec3d(Math.clamp(vec3d.x, box2.minX, box2.maxX), Math.clamp(vec3d.y, box2.minY, box2.maxY), Math.clamp(vec3d.z, box2.minZ, box2.maxZ));
        Vec3d vec3d3 = new Vec3d(box.getCenter().x, box.minY + box.getLengthY() * 0.6, box.getCenter().z);
        return InteractionController.reachablePoint((Entity)livingEntity, (double)clientPlayerEntity.getEntityInteractionRange(), (Vec3d)vec3d3, (Vec3d)CombatAim.relative((Box)box, (Vec3d)vec3d2)).orElse(vec3d3);
    }

    private RotationMode h() {
        return switch ((String)this.V.getValue()) {
            case "FunTime" -> this.P;
            case "Polar" -> this.v;
            case "Matrix" -> this.e;
            case "Legit" -> this.l;
            default -> this.i;
        };
    }

    private void j(MinecraftClient minecraftClient, LivingEntity livingEntity) {
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (!InteractionController.canAim((Module)this.p)) {
            this.releaseAim();
            return;
        }
        RotationMode rotationMode = this.h();
        if (rotationMode != this.M) {
            if (this.M != null) {
                this.M.reset();
            }
            this.M = rotationMode;
        }
        Box box = livingEntity.getBoundingBox();
        if (livingEntity != this.Z) {
            this.M.targetChanged(livingEntity);
            BlacklistLog.info((String)"Mace", (String)"Silent Aim target {} at {} blocks, falling {} blocks/tick, rotation={}", (Object[])new Object[]{com.blacklist.loader.features.combat.y.I(livingEntity), com.blacklist.loader.features.combat.y.e(InteractionGeometry.distance((Vec3d)clientPlayerEntity.getEyePos(), (Box)box)), com.blacklist.loader.features.combat.y.e(-clientPlayerEntity.getVelocity().y), this.V.getValue()});
        }
        this.Z = livingEntity;
        CameraState.acquire((CameraState.Owner)CameraState.Owner.MACE);
        if (CameraState.owner() != CameraState.Owner.MACE) {
            this.Z = null;
            return;
        }
        AuraRotation auraRotation = new AuraRotation(clientPlayerEntity.getYaw(), clientPlayerEntity.getPitch());
        double d2 = clientPlayerEntity.getEntityInteractionRange();
        boolean bl = InteractionGeometry.distance((Vec3d)clientPlayerEntity.getEyePos(), (Box)box) <= d2;
        CombatLocalPlayerAccessor combatLocalPlayerAccessor = (CombatLocalPlayerAccessor)clientPlayerEntity;
        boolean bl2 = AuraRaycast.hits((ClientPlayerEntity)clientPlayerEntity, (Box)box.expand(livingEntity.getTargetingMargin()), (float)combatLocalPlayerAccessor.blacklistYRotLast(), (float)combatLocalPlayerAccessor.blacklistXRotLast(), (double)(d2 + 1.0), (boolean)false);
        AuraRotation auraRotation2 = this.M.rotate(auraRotation, RotationMath.toward((Vec3d)com.blacklist.loader.features.combat.y.y(clientPlayerEntity, livingEntity)), livingEntity, bl, bl2);
        float[] fArray = CrystalAim.step((float)auraRotation.yaw, (float)auraRotation.pitch, (float)auraRotation2.yaw, (float)auraRotation2.pitch, (double)((Double)this.j.getValue()));
        auraRotation2 = new AuraRotation(fArray[0], fArray[1]);
        auraRotation2 = this.M == this.l ? this.l.filter(auraRotation, auraRotation2) : RotationMath.gcdStep((AuraRotation)auraRotation, (AuraRotation)auraRotation2);
        RotationController.request((Module)this.p, (RotationController.Owner)RotationController.Owner.MACE, (float)auraRotation2.yaw, (float)auraRotation2.pitch, (double)1.0);
        if (!RotationController.owns((RotationController.Owner)RotationController.Owner.MACE)) {
            BlacklistLog.debug((String)"Mace", (String)"Silent Aim yielded to a higher rotation owner", (Object[])new Object[0]);
            this.releaseAim();
            return;
        }
        if (!this.W) {
            this.z.status("Silent aim");
        }
    }

    public void releaseAim() {
        if (this.z == null) {
            return;
        }
        if (this.Z != null && this.M != null) {
            this.M.reset();
        }
        this.Z = null;
        CameraState.releaseSmoothly((CameraState.Owner)CameraState.Owner.MACE, (CameraReturn)this.z.returnTurn(), (double)((Double)this.n.getValue()), (boolean)true);
    }

    public void noteSmash() {
        if (this.z == null) {
            return;
        }
        this.b.u();
        this.z.status("Smash used this fall");
    }

    public boolean smashReady(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        if (this.z == null) {
            return false;
        }
        boolean bl = clientPlayerEntity.getMainHandStack().isOf(Items.field_49814);
        boolean bl2 = !bl && (Boolean)this.N.getValue() != false && this.p.isRuntimeActive() && !this.b.U() && this.d(clientPlayerEntity) && this.h(clientPlayerEntity) >= (Double)this.m.getValue() && this.H(clientPlayerEntity, livingEntity, true) >= 0;
        return sy.Y(this.p.isRuntimeActive(), this.b.U(), this.d(clientPlayerEntity), this.h(clientPlayerEntity), (Double)this.m.getValue(), bl, (Boolean)this.N.getValue(), bl2);
    }

    public boolean holdsSmash(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        if (this.z == null) {
            return false;
        }
        return sy.N(com.blacklist.loader.features.combat.y.d(clientPlayerEntity, livingEntity), this.X.is("Delayed"), CombatPortSupport.charge((ClientPlayerEntity)clientPlayerEntity), clientPlayerEntity.getAttackCooldownProgress(1.5f), livingEntity.hurtTime, clientPlayerEntity.isSprinting());
    }

    public static boolean d(ClientPlayerEntity clientPlayerEntity, LivingEntity livingEntity) {
        Vec3d vec3d3 = clientPlayerEntity.getVelocity();
        return sy.M(clientPlayerEntity.getEntityWorld().isSpaceEmpty(clientPlayerEntity, clientPlayerEntity.getBoundingBox().offset(vec3d3)), clientPlayerEntity.getEntityInteractionRange(), clientPlayerEntity.getEyePos(), vec3d3, livingEntity.getBoundingBox(), livingEntity.getEntityPos().subtract(livingEntity.lastX, livingEntity.lastY, livingEntity.lastZ), livingEntity.getTargetingMargin(), clientPlayerEntity.getRotationVec(1.0f), (vec3d, vec3d2) -> CombatPortSupport.lineClear((ClientPlayerEntity)clientPlayerEntity, (Vec3d)vec3d, (Vec3d)vec3d2));
    }

    public boolean sprintHeld(MinecraftClient minecraftClient) {
        return minecraftClient.player == this.g && minecraftClient.world == this.A && minecraftClient.currentScreen == null && minecraftClient.player.age >= this.d && (long)minecraftClient.player.age - (long)this.d <= 1L;
    }

    private void o() {
        this.b.reset();
        this.W = false;
        this.H = "";
        this.g = null;
        this.A = null;
        this.d = Integer.MIN_VALUE;
        this.z.status("Waiting");
    }

    private static String I(Entity entity) {
        return com.blacklist.loader.features.combat.e.W(entity);
    }

    private static String e(double d2) {
        return com.blacklist.loader.features.combat.e.E(d2);
    }
}

