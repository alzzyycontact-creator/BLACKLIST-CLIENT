/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket$LookAndOnGround
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.util.hit.EntityHitResult
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.control;

import com.blacklist.control.CombatAim;
import com.blacklist.control.ControlServices;
import com.blacklist.control.CriticalHitEligibility;
import com.blacklist.control.CriticalTiming;
import com.blacklist.control.InteractionGeometry;
import com.blacklist.control.Swings;
import com.blacklist.module.Module;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class InteractionController {
    private static final List<Use> w = new ArrayList<Use>();
    private static boolean O;
    private static boolean N;
    private static boolean L;
    private static final List<Attack> c;
    private static Attack s;
    private static int S;
    private static long t;
    private static final Set<Integer> Z;
    private static String u;
    private static boolean p;

    public static void requestUse(Module module, Runnable runnable, BooleanSupplier booleanSupplier) {
        w.add(new Use(module, runnable, booleanSupplier));
    }

    public static void requestUse(Module module, Runnable runnable) {
        w.add(new Use(module, runnable, () -> true));
    }

    public static boolean canAim(Module module) {
        InteractionController.B();
        return InteractionController.allowed(module) && (u == null || u.equals(module.getName()));
    }

    public static boolean useNow(Module module, Runnable runnable, BooleanSupplier booleanSupplier) {
        InteractionController.B();
        if (module == null || !module.isRuntimeActive() || !InteractionController.allowed() || !booleanSupplier.getAsBoolean() || s != null || O || !Z.isEmpty() || u != null && !u.equals(module.getName())) {
            return false;
        }
        u = module.getName();
        O = true;
        N = true;
        try {
            runnable.run();
        }
        finally {
            N = false;
        }
        return true;
    }

    public static boolean useUnderScreen(Runnable runnable) {
        InteractionController.B();
        if (!InteractionController.E() || ControlServices.cameraFree() || s != null || O || !Z.isEmpty() || u != null) {
            return false;
        }
        u = "Eating";
        O = true;
        N = true;
        try {
            runnable.run();
        }
        finally {
            N = false;
        }
        return true;
    }

    public static boolean attackNow(Module module, Entity entity, double d) {
        InteractionController.B();
        if (module == null || entity == null || !module.isRuntimeActive() || s != null || O || !InteractionController.D(module.getName(), entity) || !InteractionController.eligible(entity, d)) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Attack attack = new Attack(module, entity, d, false, () -> true, 1);
        InteractionController.u(attack);
        return ControlServices.actedThisTick(minecraftClient.player);
    }

    public static boolean attackOwned(Module module, Entity entity, Runnable runnable) {
        InteractionController.B();
        if (module == null || entity == null || !module.isRuntimeActive() || !InteractionController.allowed(module) || s != null || O || !InteractionController.I(module.getName(), entity)) {
            return false;
        }
        p = true;
        try {
            runnable.run();
        }
        finally {
            p = false;
        }
        return true;
    }

    public static boolean followUp(Module module, Entity entity, Runnable runnable) {
        InteractionController.B();
        if (!(module != null && entity != null && module.isRuntimeActive() && InteractionController.allowed(module) && Z.contains(entity.getId()))) {
            return false;
        }
        p = true;
        try {
            runnable.run();
        }
        finally {
            p = false;
        }
        return true;
    }

    public static boolean automatedInteraction() {
        return p || N;
    }

    public static boolean beforeUse() {
        if (N) {
            return true;
        }
        if (!InteractionController.allowed()) {
            return false;
        }
        InteractionController.B();
        if (ControlServices.interceptsManualUse()) {
            return false;
        }
        if (s != null || u != null && !u.equals("Manual")) {
            return false;
        }
        O = true;
        u = "Manual";
        L = true;
        return true;
    }

    public static boolean manualUseThisTick() {
        InteractionController.B();
        return L;
    }

    public static void beginInput() {
        L = false;
    }

    public static boolean ready() {
        return InteractionController.E() && MinecraftClient.getInstance().currentScreen == null;
    }

    private static boolean E() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.player != null && minecraftClient.world != null && minecraftClient.interactionManager != null && minecraftClient.player.isAlive() && !minecraftClient.player.isSpectator();
    }

    public static boolean allowed() {
        return InteractionController.ready() && !ControlServices.cameraFree();
    }

    public static boolean allowed(Module module) {
        return InteractionController.sessionAllowed(module) && (!ControlServices.cameraFree() || InteractionController.detachedAllowed(module));
    }

    public static boolean detachedAllowed(Module module) {
        return module != null && module.isRuntimeActive() && module.allowsDetachedCamera();
    }

    public static boolean sessionAllowed(Module module) {
        return InteractionController.E() && InteractionController.screenAllowed(MinecraftClient.getInstance().currentScreen != null, module);
    }

    public static boolean screenAllowed(boolean bl, Module module) {
        return !bl || module != null && module.isRuntimeActive() && module.allowsScreenInteractions();
    }

    public static boolean hasRequests() {
        return !c.isEmpty() || !w.isEmpty() || s != null;
    }

    public static void begin() {
        c.clear();
        w.clear();
        InteractionController.B();
    }

    private static void B() {
        ClientWorld clientWorld = MinecraftClient.getInstance().world;
        if (clientWorld != null) {
            InteractionController.p(clientWorld.getTime());
        }
    }

    private static void p(long l) {
        if (t == l) {
            return;
        }
        t = l;
        Z.clear();
        u = null;
        O = false;
        L = false;
    }

    public static void clear() {
        CriticalHitEligibility.resetReports();
        ControlServices.clearPlacements();
        c.clear();
        w.clear();
        O = false;
        L = false;
        N = false;
        s = null;
        Z.clear();
        u = null;
        t = Long.MIN_VALUE;
        p = false;
    }

    public static void cancel(Module module) {
        c.removeIf(attack -> attack.source == module);
        w.removeIf(use -> use.source == module);
        if (s != null && InteractionController.s.source == module) {
            s = null;
        }
    }

    public static void request(Module module, Entity entity, double d, boolean bl, BooleanSupplier booleanSupplier) {
        InteractionController.request(module, entity, d, bl, booleanSupplier, 1);
    }

    public static void request(Module module, Entity entity, double d, boolean bl, BooleanSupplier booleanSupplier, int n) {
        c.add(new Attack(module, entity, d, bl, booleanSupplier, n));
    }

    public static void requestAimed(Module module, Entity entity, double d, BooleanSupplier booleanSupplier, Supplier<float[]> supplier, Runnable runnable) {
        c.add(new Attack(module, entity, d, false, booleanSupplier, 1, supplier, runnable, string -> {}));
    }

    public static double distance(Entity entity) {
        return InteractionGeometry.distance(MinecraftClient.getInstance().player.getEyePos(), entity.getBoundingBox());
    }

    public static boolean eligible(Entity entity, double d) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        return clientPlayerEntity != null && InteractionController.eligible(entity, d, clientPlayerEntity.getRotationVector());
    }

    public static void requestTracked(Module module, Entity entity, double d, boolean bl, BooleanSupplier booleanSupplier, int n, Runnable runnable, Consumer<String> consumer) {
        c.add(new Attack(module, entity, d, bl, booleanSupplier, n, null, runnable, consumer));
    }

    public static boolean cooldownReady() {
        return MinecraftClient.getInstance().player != null && MinecraftClient.getInstance().player.getAttackCooldownProgress(0.0f) >= 1.0f;
    }

    public static double effectiveRange(double d) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        return clientPlayerEntity == null ? 0.0 : Math.max(0.0, Math.min(d, clientPlayerEntity.getEntityInteractionRange()));
    }

    public static boolean eligible(Entity entity, double d, Vec3d vec3d) {
        return InteractionController.rejection(entity, d, vec3d) == null;
    }

    public static String rejection(Entity entity, double d, Vec3d vec3d) {
        if (!InteractionController.allowed() || entity == null) {
            return "interaction ownership";
        }
        if (ControlServices.temporaryRodSelected()) {
            return "temporary rod selection";
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (entity == minecraftClient.player || entity.getEntityWorld() != minecraftClient.world || !entity.isAlive() || entity.isRemoved() || entity.isSpectator() || !entity.canHit()) {
            return "target invalid";
        }
        double d2 = InteractionController.effectiveRange(d);
        Vec3d vec3d2 = minecraftClient.player.getEyePos();
        if (InteractionController.distance(entity) > d2 + 1.0E-7) {
            return "range";
        }
        Optional<Vec3d> optional = InteractionGeometry.hit(vec3d2, vec3d, entity.getBoundingBox().expand((double)entity.getTargetingMargin()), d2);
        if (optional.isEmpty()) {
            return "alignment";
        }
        return InteractionController.G(entity, vec3d2, optional.get(), InteractionController.g(entity, vec3d2)) ? null : "obstruction";
    }

    private static List<Entity> g(Entity entity, Vec3d vec3d) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient.world.getOtherEntities((Entity)minecraftClient.player, entity.getBoundingBox().union(new Box(vec3d, vec3d)).expand(1.0));
    }

    private static boolean G(Entity entity, Vec3d vec3d, Vec3d vec3d2, List<Entity> list) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.field_17558, RaycastContext.FluidHandling.field_1348, (Entity)minecraftClient.player));
        if (blockHitResult.getType() != HitResult.Type.field_1333 && vec3d.squaredDistanceTo(blockHitResult.getPos()) + 1.0E-7 < vec3d.squaredDistanceTo(vec3d2)) {
            return false;
        }
        for (Entity entity2 : list) {
            if (entity2 == entity || !entity2.canHit() || entity2.isSpectator() || !InteractionGeometry.occludes(vec3d, vec3d2, entity2.getBoundingBox())) continue;
            return false;
        }
        return true;
    }

    public static BlockHitResult blockHit(BlockPos blockPos, double d) {
        if (!InteractionController.allowed()) {
            return null;
        }
        return InteractionController.blockHit(blockPos, d, MinecraftClient.getInstance().player.getRotationVector());
    }

    public static BlockHitResult blockHit(BlockPos blockPos, double d, Vec3d vec3d) {
        Vec3d vec3d2;
        if (!InteractionController.allowed()) {
            return null;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        double d2 = Math.max(0.0, Math.min(d, minecraftClient.player.getBlockInteractionRange()));
        Vec3d vec3d3 = minecraftClient.player.getEyePos();
        BlockHitResult blockHitResult = minecraftClient.world.raycast(new RaycastContext(vec3d3, vec3d2 = vec3d3.add(vec3d.normalize().multiply(d2)), RaycastContext.ShapeType.field_17559, RaycastContext.FluidHandling.field_1348, (Entity)minecraftClient.player));
        if (blockHitResult.getType() != HitResult.Type.field_1332 || !blockHitResult.getBlockPos().equals((Object)blockPos)) {
            return null;
        }
        for (Entity entity : minecraftClient.world.getOtherEntities((Entity)minecraftClient.player, new Box(vec3d3, vec3d2).expand(1.0))) {
            if (!entity.canHit() || entity.isSpectator() || !InteractionGeometry.occludes(vec3d3, blockHitResult.getPos(), entity.getBoundingBox())) continue;
            return null;
        }
        return blockHitResult;
    }

    public static Optional<Vec3d> reachablePoint(Entity entity, double d, Vec3d vec3d, Vec3d vec3d3) {
        if (!InteractionController.allowed() || entity == null || InteractionController.distance(entity) > d + 1.0E-7) {
            return Optional.empty();
        }
        Vec3d vec3d4 = MinecraftClient.getInstance().player.getEyePos();
        List<Entity> list = InteractionController.g(entity, vec3d4);
        return CombatAim.find(entity.getBoundingBox(), vec3d4, vec3d, vec3d3, vec3d2 -> {
            Optional<Vec3d> optional = InteractionGeometry.hit(vec3d4, vec3d2.subtract(vec3d4), entity.getBoundingBox(), d);
            return optional.isPresent() && InteractionController.G(entity, vec3d4, optional.get(), list);
        });
    }

    public static int priority(String string) {
        return switch (string) {
            case "Aura" -> 4;
            case "AutoCart" -> 5;
            case "AutoCrystal" -> 6;
            case "Auto MLG" -> 7;
            case "Auto Pearl Catch" -> 8;
            case "Wind Charge Hop" -> 8;
            case "TriggerBot" -> 2;
            case "AutoClicker" -> 1;
            case "Scaffold" -> 1;
            case "Auto Drain" -> 1;
            case "Auto Area Miner" -> 1;
            case "Auto Elytra Pilot" -> 1;
            case "Anchor Hunter" -> 1;
            case "Auto Builder" -> 1;
            case "Rod Swap" -> 0;
            default -> 5;
        };
    }

    private static Vec3d M(Attack attack) {
        if (attack.aim != null) {
            float[] fArray = attack.aim.get();
            return Vec3d.fromPolar((float)fArray[1], (float)fArray[0]);
        }
        return MinecraftClient.getInstance().player.getRotationVector();
    }

    public static void prepareMovement() {
        InteractionController.B();
        if (!InteractionController.E()) {
            return;
        }
        if (InteractionController.ready() && !ControlServices.cameraFree()) {
            ControlServices.prepareCrystals();
        }
        ControlServices.preparePlacements();
    }

    private static boolean O(Attack attack) {
        String string = null;
        string = attack.source != null && !attack.source.isRuntimeActive() || !attack.valid.getAsBoolean() ? "intent expired / item use" : (attack.cooldown && !InteractionController.cooldownReady() ? "cooldown" : InteractionController.rejection(attack.target, attack.range, InteractionController.M(attack)));
        if (string != null) {
            attack.rejected.accept(string);
        }
        return string == null;
    }

    public static void flush() {
        InteractionController.B();
        if (!InteractionController.E() || ControlServices.cameraFree() && w.stream().noneMatch(use -> InteractionController.detachedAllowed(use.source))) {
            InteractionController.clear();
            return;
        }
        if (ControlServices.cameraFree()) {
            c.clear();
            s = null;
            w.removeIf(use -> !InteractionController.detachedAllowed(use.source));
            ControlServices.clearPlacementsForDetachedCamera();
        }
        if (!InteractionController.ready()) {
            c.clear();
            s = null;
            ControlServices.clearPlacementsForScreen();
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        c.sort(Comparator.comparingInt(attack -> InteractionController.priority(attack.source.getName())).reversed());
        if (s != null) {
            boolean bl = !w.stream().anyMatch(use -> use.source.isRuntimeActive() && use.valid.getAsBoolean() && InteractionController.priority(use.source.getName()) > InteractionController.priority(InteractionController.k(s))) && InteractionController.O(s) && ControlServices.criticalContinues() && (minecraftClient.player.age == S || !minecraftClient.player.isOnGround()) && c.stream().noneMatch(attack -> InteractionController.O(attack) && InteractionController.priority(InteractionController.k(attack)) > InteractionController.priority(InteractionController.k(s)));
            switch (CriticalTiming.evaluate(minecraftClient.player.age - S, bl, ControlServices.criticalFalling())) {
                case CANCEL: {
                    InteractionController.s.rejected.accept("critical delay cancelled");
                    s = null;
                    break;
                }
                case READY: {
                    InteractionController.u(s);
                    s = null;
                    break;
                }
                case WAIT: {
                    c.clear();
                    w.clear();
                    return;
                }
            }
        }
        w.sort(Comparator.comparingInt(use -> InteractionController.priority(use.source.getName())).reversed());
        for (Attack record : List.copyOf(c)) {
            if (w.stream().anyMatch(use -> use.source.isRuntimeActive() && use.valid.getAsBoolean() && InteractionController.priority(use.source.getName()) > InteractionController.priority(InteractionController.k(record)))) {
                record.rejected.accept("interaction ownership");
                continue;
            }
            if (!InteractionController.D(InteractionController.k(record), record.target) || Z.size() >= record.limit) {
                record.rejected.accept("interaction ownership");
                continue;
            }
            if (!InteractionController.O(record)) continue;
            if (InteractionController.o(record)) break;
            InteractionController.u(record);
        }
        c.clear();
        if (s == null && !O) {
            for (Use use2 : List.copyOf(w)) {
                if (!InteractionController.allowed(use2.source) || !use2.source.isRuntimeActive() || !use2.valid.getAsBoolean() || u != null && !u.equals(use2.source.getName())) continue;
                u = use2.source.getName();
                O = true;
                N = true;
                try {
                    use2.action.run();
                    break;
                }
                finally {
                    N = false;
                }
            }
        }
        w.clear();
    }

    private static String k(Attack attack) {
        return attack.source == null ? "Manual" : attack.source.getName();
    }

    private static boolean o(Attack attack) {
        if (!(attack.target instanceof LivingEntity) || !ControlServices.criticalDelay()) {
            return false;
        }
        attack.rejected.accept("critical delay");
        s = attack;
        S = MinecraftClient.getInstance().player.age;
        return true;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void u(Attack attack) {
        if (!InteractionController.O(attack)) {
            return;
        }
        if (Z.size() >= attack.limit || !InteractionController.I(InteractionController.k(attack), attack.target)) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        boolean bl = attack.aim != null;
        p = true;
        try {
            if (bl) {
                float[] fArray = attack.aim.get();
                minecraftClient.player.networkHandler.sendPacket((Packet)new PlayerMoveC2SPacket.LookAndOnGround(fArray[0], fArray[1], minecraftClient.player.isOnGround(), minecraftClient.player.horizontalCollision));
            }
            minecraftClient.interactionManager.attackEntity((PlayerEntity)minecraftClient.player, attack.target);
            Swings.attack((LivingEntity)minecraftClient.player, Hand.field_5808);
            attack.completed.run();
        }
        finally {
            p = false;
            if (bl) {
                minecraftClient.player.networkHandler.sendPacket((Packet)new PlayerMoveC2SPacket.LookAndOnGround(minecraftClient.player.getYaw(), minecraftClient.player.getPitch(), minecraftClient.player.isOnGround(), minecraftClient.player.horizontalCollision));
            }
        }
    }

    private static boolean D(String string, Entity entity) {
        return (u == null || u.equals(string)) && !Z.contains(entity.getId());
    }

    private static boolean I(String string, Entity entity) {
        if (!InteractionController.D(string, entity)) {
            return false;
        }
        u = string;
        Z.add(entity.getId());
        return true;
    }

    public static boolean beforeAttack(Entity entity) {
        if (!p) {
            ControlServices.beforeManualAttack();
        }
        if (p) {
            return true;
        }
        if (!InteractionController.eligible(entity, Double.MAX_VALUE)) {
            return false;
        }
        InteractionController.B();
        if (s != null) {
            return false;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Attack attack = new Attack(null, entity, minecraftClient.player.getEntityInteractionRange(), true, () -> {
            EntityHitResult entityHitResult;
            HitResult hitResult;
            return minecraftClient.options.attackKey.isPressed() && (hitResult = minecraftClient.crosshairTarget) instanceof EntityHitResult && (entityHitResult = (EntityHitResult)hitResult).getEntity() == entity;
        }, 1);
        if (!InteractionController.D("Manual", entity) || InteractionController.o(attack)) {
            return false;
        }
        return InteractionController.I("Manual", entity);
    }

    public static boolean criticalPending() {
        return s != null;
    }

    public static boolean automatedAttack() {
        return p;
    }

    private InteractionController() {
    }

    static {
        c = new ArrayList<Attack>();
        t = Long.MIN_VALUE;
        Z = new HashSet<Integer>();
    }

    private record Use(Module source, Runnable action, BooleanSupplier valid) {
    }

    private record Attack(Module source, Entity target, double range, boolean cooldown, BooleanSupplier valid, int limit, Supplier<float[]> aim, Runnable completed, Consumer<String> rejected) {
        Attack(Module module, Entity entity, double d, boolean bl, BooleanSupplier booleanSupplier, int n) {
            this(module, entity, d, bl, booleanSupplier, n, null, () -> {}, string -> {});
        }
    }
}

