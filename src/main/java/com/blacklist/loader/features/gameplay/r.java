/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraMovement
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.CameraState$Owner
 *  com.blacklist.control.MovementControl
 *  com.blacklist.control.PlacementControl
 *  com.blacklist.control.PlacementControl$AimSource
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.loader.BridgePlanner
 *  com.blacklist.loader.BridgePlanner$Host
 *  com.blacklist.mixin.CombatLivingEntityAccessor
 *  com.blacklist.module.Module
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.block.PlacementHighlight
 */
package com.blacklist.loader.features.gameplay;

import com.blacklist.control.CameraMovement;
import com.blacklist.control.CameraState;
import com.blacklist.control.MovementControl;
import com.blacklist.control.PlacementControl;
import com.blacklist.control.RotationController;
import com.blacklist.loader.BridgePlanner;
import com.blacklist.loader.features.gameplay.mz;
import com.blacklist.mixin.CombatLivingEntityAccessor;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.block.PlacementHighlight;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import net.minecraft.util.PlayerInput;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.BlockView;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FallingBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.TntBlock;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.resource.featuretoggle.ToggleableFeature;

public final class r
implements BridgePlanner {
    private BridgePlanner.Host n;
    private BlockPos x;
    private BlockPos r;
    private float[] T;
    private int L;
    private int Z;
    private int R;
    private int X;
    private int l;
    private boolean G;
    private String O = "Inactive";
    private String M = "";
    private long U;
    private int P;
    private int F;
    private int B;
    private int Q;
    private int E;
    private int d;
    private int J;
    private float N = Float.NaN;
    private boolean y;
    private long v;
    private float f = Float.NaN;
    private float Y;
    private boolean q;
    private String k = "";
    private boolean t;
    private boolean W;
    private boolean g;
    private double V;
    private int p;
    private long i;
    private static final double e = 0.026;

    public void attach(BridgePlanner.Host host) {
        this.n = host;
    }

    private static MinecraftClient G() {
        return MinecraftClient.getInstance();
    }

    private String K() {
        return this.n.module().getName();
    }

    public String status() {
        return this.O;
    }

    public void enable() {
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        this.n();
        this.R = 0;
        this.Z = this.l = mz.Q(minecraftClient.player.getY());
        this.O = "Ready";
        this.M = "";
        this.U = 0L;
        this.J = 0;
        this.d = 0;
        this.E = 0;
        this.Q = 0;
        this.p = 0;
        this.B = 0;
        this.F = 0;
        this.P = 0;
        this.y = false;
        this.i = 0L;
        this.v = 0L;
        this.f = Float.NaN;
        this.q = false;
        this.t = false;
        this.k = "";
        this.n.highlight().onEnable();
    }

    public void disable() {
        if (this.n == null) {
            return;
        }
        this.n();
        this.R = 0;
        this.O = "Inactive";
        this.y = false;
        this.t = false;
        if (this.P > 0 || this.F > 0 || this.B > 0 || this.p > 0) {
            BlacklistLog.info((String)this.K(), (String)"Disabled after {} placed blocks ({} mid-air, {} of those below the feet's layer to support the jump); clicks waited {} ticks for the look already sent; Safe Walk sneaked at a ledge {} times; walked off a ledge unsneaked {} times; the body faced straight back on {} of {} turned ticks (the rest alternate two key combinations to walk along your view)", (Object[])new Object[]{this.P, this.Q, this.E, this.F, this.B, this.p, this.J, this.d});
        }
        BlacklistLog.debug((String)this.K(), (String)"Released placement, independent camera and ledge protection", (Object[])new Object[0]);
    }

    public void settingChanged(boolean bl) {
        this.n();
        if (bl) {
            this.Z = mz.Q(com.blacklist.loader.features.gameplay.r.G().player.getY());
        }
    }

    private void n() {
        this.r = null;
        this.x = null;
        this.T = null;
        this.L = 0;
        this.G = false;
        this.n.highlight().clear();
        PlacementControl.cancel((Module)this.n.module());
        CameraState.release((CameraState.Owner)CameraState.Owner.SCAFFOLD);
        this.C("placement paused or ended");
    }

    public float heading() {
        return this.f;
    }

    public boolean ledgeSneaking() {
        return this.y;
    }

    public void outerCameraReleased() {
        this.C("the outer camera ended");
    }

    private void N() {
        String string;
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        this.f = minecraftClient.player.getYaw();
        this.Y = minecraftClient.player.getPitch();
        String string2 = string = CameraState.owner() == CameraState.Owner.FREECAM ? "Freecam" : "Freelook";
        if (!this.q) {
            this.q = true;
            BlacklistLog.info((String)this.K(), (String)"Bridging behind {}: the body turns to place while your keys keep walking toward {} degrees; it faces that way again when bridging pauses or the camera returns", (Object[])new Object[]{string, Math.round(MathHelper.wrapDegrees(this.f))});
        } else {
            BlacklistLog.debug((String)this.K(), (String)"Holding walking heading {} behind {}", (Object[])new Object[]{Math.round(MathHelper.wrapDegrees(this.f)), string});
        }
    }

    private void C(String string) {
        ClientPlayerEntity clientPlayerEntity;
        if (Float.isNaN(this.f)) {
            return;
        }
        float f2 = this.f;
        float f3 = this.Y;
        this.f = Float.NaN;
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        ClientPlayerEntity clientPlayerEntity2 = clientPlayerEntity = minecraftClient == null ? null : minecraftClient.player;
        if (clientPlayerEntity == null || clientPlayerEntity != this.n.player() || !clientPlayerEntity.isAlive()) {
            return;
        }
        float f4 = clientPlayerEntity.getYaw() + MathHelper.wrapDegrees(f2 - clientPlayerEntity.getYaw());
        clientPlayerEntity.setYaw(f4);
        clientPlayerEntity.setPitch(f3);
        clientPlayerEntity.setHeadYaw(f4);
        clientPlayerEntity.lastYaw = f4;
        clientPlayerEntity.lastPitch = f3;
        BlacklistLog.debug((String)this.K(), (String)"Body faces the walking heading again: {}", (Object[])new Object[]{string});
    }

    public boolean wantsView() {
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        return this.x != null || this.G && minecraftClient.player.age - this.X >= 0 && minecraftClient.player.age - this.X <= 3;
    }

    private float D() {
        return mz.a(MovementControl.bodyDirection(), com.blacklist.loader.features.gameplay.r.G().player.getYaw());
    }

    private Vec3d t() {
        ClientPlayerEntity clientPlayerEntity = com.blacklist.loader.features.gameplay.r.G().player;
        Vec3d vec3d = clientPlayerEntity.getVelocity();
        Vec3d vec3d2 = mz.v(vec3d, MovementControl.bodyDirection(), clientPlayerEntity.isOnGround() ? com.blacklist.loader.features.gameplay.r.C(clientPlayerEntity) : 0.026);
        double d2 = mz.U(vec3d.y, clientPlayerEntity.isOnGround(), clientPlayerEntity.input.playerInput.comp_3163(), clientPlayerEntity.getAttributeValue(EntityAttributes.field_23728));
        return clientPlayerEntity.getEyePos().add(vec3d2.x, d2, vec3d2.z);
    }

    private float[] z(BlockPos blockPos) {
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        Module module = this.n.module();
        Vec3d vec3d3 = this.t();
        double d2 = this.n.range();
        this.N = this.D();
        return mz.w(blockPos, minecraftClient.player.getEyePos(), this.N, minecraftClient.player.getYaw(), minecraftClient.player.getPitch(), vec3d2 -> PlacementControl.supportHit((Module)module, (BlockPos)blockPos, (Vec3d)vec3d2, (double)d2) != null && PlacementControl.supportHitFrom((Module)module, (Vec3d)vec3d3, (BlockPos)blockPos, (Vec3d)vec3d2, (double)d2) != null, vec3d -> PlacementControl.supportHit((Module)module, (BlockPos)blockPos, (Vec3d)vec3d, (double)d2) != null);
    }

    private float[] s(BlockPos blockPos, Direction direction, boolean bl) {
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        Module module = this.n.module();
        BlockPos blockPos2 = blockPos.method_10093(direction);
        Vec3d vec3d3 = this.t();
        double d2 = this.n.range();
        Predicate<Vec3d> predicate = vec3d -> {
            BlockHitResult blockHitResult = PlacementControl.supportHit((Module)module, (BlockPos)blockPos, (Vec3d)vec3d, (double)d2);
            return blockHitResult != null && blockHitResult.getSide() == direction;
        };
        this.N = this.D();
        return mz.C(blockPos, direction, PlacementControl.faceSamples((BlockPos)blockPos, (Direction)direction), minecraftClient.player.getEyePos(), this.N, minecraftClient.player.getYaw(), minecraftClient.player.getPitch(), vec3d2 -> predicate.test((Vec3d)vec3d2) && (PlacementControl.supportHitFrom((Module)module, (Vec3d)vec3d3, (BlockPos)blockPos, (Vec3d)vec3d2, (double)d2) != null || mz.d(blockPos2, vec3d3, vec3d2, d2)), predicate, bl);
    }

    private static double C(PlayerEntity playerEntity) {
        double d2 = playerEntity.getAttributeValue(EntityAttributes.field_23719);
        return playerEntity.isSprinting() ? d2 : d2 * 1.3;
    }

    public void aim(float f2, float f3) {
        float[] fArray;
        Module module = this.n.module();
        float[] fArray2 = fArray = this.r != null ? this.z(this.r) : this.T;
        if (fArray != null) {
            f2 = fArray[0];
            f3 = fArray[1];
        }
        boolean bl = this.n.outerView();
        RotationController.request((Module)module, (RotationController.Owner)RotationController.Owner.PLACEMENT, (float)f2, (float)f3, (double)1.0);
        if (!RotationController.owns((RotationController.Owner)RotationController.Owner.PLACEMENT)) {
            this.G = false;
            if (!bl) {
                CameraState.release((CameraState.Owner)CameraState.Owner.SCAFFOLD);
            }
            return;
        }
        if (bl) {
            if (Float.isNaN(this.f)) {
                this.N();
            }
        } else {
            CameraState.acquire((CameraState.Owner)CameraState.Owner.SCAFFOLD);
        }
        this.G = true;
        this.X = com.blacklist.loader.features.gameplay.r.G().player.age;
        ++this.d;
        if (fArray != null && Math.abs(MathHelper.wrapDegrees(f2 - this.N)) < 0.01f) {
            ++this.J;
        }
    }

    public PlayerInput assistInput(ClientPlayerEntity clientPlayerEntity, PlayerInput playerInput, boolean bl, String string) {
        boolean bl2;
        boolean bl3 = bl2 = playerInput.comp_3163() && mz.S(((CombatLivingEntityAccessor)clientPlayerEntity).blacklistNoJumpDelay());
        if (bl) {
            this.t = true;
            this.W = clientPlayerEntity.isOnGround();
            boolean bl4 = this.g = playerInput.sneak() || bl2;
        }
        if (playerInput.sneak() || bl2 || string != null) {
            this.y = false;
            this.k = playerInput.sneak() ? "the body already sneaks" : (bl2 ? "a jump" : string);
            return playerInput;
        }
        Vec2f vec2f = clientPlayerEntity.input.movementVector;
        float f2 = CameraMovement.usesView() && !CameraMovement.steersKeys() ? CameraState.movementYaw() : clientPlayerEntity.getYaw();
        double d2 = Math.toRadians(f2);
        Vec3d vec3d = new Vec3d((double)vec2f.x * Math.cos(d2) - (double)vec2f.y * Math.sin(d2), 0.0, (double)vec2f.y * Math.cos(d2) + (double)vec2f.x * Math.sin(d2));
        Vec3d vec3d2 = mz.v(clientPlayerEntity.getVelocity(), vec3d, com.blacklist.loader.features.gameplay.r.C(clientPlayerEntity));
        boolean bl5 = mz.y(clientPlayerEntity.getBoundingBox(), vec3d2, clientPlayerEntity.getStepHeight(), box -> clientPlayerEntity.getEntityWorld().isSpaceEmpty(clientPlayerEntity, (Box)box));
        this.s(bl5);
        this.k = bl5 ? "sneaked" : "the step looked safe";
        this.V = vec3d2.horizontalLength();
        return bl5 ? new PlayerInput(playerInput.comp_3159(), playerInput.comp_3160(), playerInput.comp_3161(), playerInput.comp_3162(), playerInput.comp_3163(), true, playerInput.comp_3165()) : playerInput;
    }

    private void s(boolean bl) {
        if (bl && !this.y) {
            ++this.B;
            long l5 = System.nanoTime();
            if (l5 - this.v >= 2000000000L) {
                this.v = l5;
                BlacklistLog.info((String)this.K(), (String)"Safe Walk sneaked at a ledge ({} times since enable); vanilla sneak keeps you on the edge until a block is placed", (Object[])new Object[]{this.B});
            }
        }
        this.y = bl;
    }

    public static boolean v(ItemStack itemStack, BlockView blockView, BlockPos blockPos) {
        ToggleableFeature toggleableFeature;
        if (itemStack.isEmpty() || !((toggleableFeature = itemStack.getItem()) instanceof BlockItem)) {
            return false;
        }
        BlockItem blockItem = (BlockItem)toggleableFeature;
        toggleableFeature = blockItem.getBlock();
        BlockState blockState = ((Block)toggleableFeature).getDefaultState();
        return !(toggleableFeature instanceof FallingBlock) && !(toggleableFeature instanceof TntBlock) && toggleableFeature != Blocks.field_10092 && toggleableFeature != Blocks.field_23152 && toggleableFeature != Blocks.field_9980 && toggleableFeature != Blocks.field_16329 && toggleableFeature != Blocks.field_16331 && toggleableFeature != Blocks.field_10179 && !blockState.hasBlockEntity() && blockState.isFullCube(blockView, blockPos);
    }

    private List<Item> J() {
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        LinkedHashSet<Item> linkedHashSet = new LinkedHashSet<Item>();
        PlayerInventory playerInventory = minecraftClient.player.getInventory();
        ItemStack itemStack2 = minecraftClient.player.getMainHandStack();
        ItemStack itemStack3 = minecraftClient.player.getOffHandStack();
        if (com.blacklist.loader.features.gameplay.r.v(itemStack2, minecraftClient.world, minecraftClient.player.getBlockPos())) {
            linkedHashSet.add(itemStack2.getItem());
        }
        if (com.blacklist.loader.features.gameplay.r.v(itemStack3, minecraftClient.world, minecraftClient.player.getBlockPos())) {
            linkedHashSet.add(itemStack3.getItem());
        }
        if (this.n.autoSwitch()) {
            ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>();
            for (int i2 = 0; i2 < 9; ++i2) {
                ItemStack itemStack4 = playerInventory.getStack(i2);
                if (!com.blacklist.loader.features.gameplay.r.v(itemStack4, minecraftClient.world, minecraftClient.player.getBlockPos())) continue;
                arrayList.add(itemStack4);
            }
            arrayList.sort(Comparator.comparingInt(ItemStack::getCount).reversed());
            arrayList.forEach(itemStack -> linkedHashSet.add(itemStack.getItem()));
        }
        return List.copyOf(linkedHashSet);
    }

    private List<List<BlockPos>> j() {
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        Vec3d vec3d = MovementControl.bodyDirection().multiply(this.n.lookAhead());
        Vec3d vec3d2 = minecraftClient.player.getVelocity().multiply(1.0, 0.0, 1.0);
        int n2 = mz.Q(minecraftClient.player.getY());
        return mz.o(minecraftClient.player.getEntityPos(), minecraftClient.player.getBoundingBox(), vec3d.add(vec3d2), this.n.keepHeight() ? List.of(Integer.valueOf(this.Z)) : mz.d(n2, this.l), !minecraftClient.player.isOnGround(), PlacementControl::replaceable, PlacementControl::usableSupport);
    }

    private boolean Z(BlockPos blockPos) {
        return this.j().stream().anyMatch(list -> list.contains(blockPos));
    }

    private void t(String string) {
        this.O = string;
        long l5 = System.nanoTime();
        if (!string.equals(this.M) && l5 - this.U >= 2000000000L) {
            this.M = string;
            this.U = l5;
            BlacklistLog.debug((String)this.K(), (String)"{}; will retry when the current placement conditions permit", (Object[])new Object[]{string});
        }
    }

    private void u() {
        if (!this.t) {
            return;
        }
        this.t = false;
        ClientPlayerEntity clientPlayerEntity = com.blacklist.loader.features.gameplay.r.G().player;
        if (clientPlayerEntity == null || clientPlayerEntity != this.n.player() || !this.W || this.g || clientPlayerEntity.isOnGround() || clientPlayerEntity.getVelocity().y >= 0.0 || !this.n.walking() || this.k.equals("Safe Walk is off")) {
            return;
        }
        ++this.p;
        long l5 = System.nanoTime();
        if (l5 - this.i < 2000000000L) {
            return;
        }
        this.i = l5;
        BlacklistLog.info((String)this.K(), (String)"Walked off a ledge without the Safe Walk sneak ({} times since enable): {}{}; camera={}, status={}", (Object[])new Object[]{this.p, this.k, this.k.equals("the step looked safe") ? String.format(Locale.ROOT, " (travel bound %.3f blocks)", this.V) : "", CameraState.owner(), this.O});
    }

    public void tick() {
        Object object;
        int n2;
        MinecraftClient minecraftClient = com.blacklist.loader.features.gameplay.r.G();
        Module module = this.n.module();
        PlacementHighlight placementHighlight = this.n.highlight();
        this.u();
        if (minecraftClient.player.isOnGround()) {
            this.l = mz.Q(minecraftClient.player.getY());
        }
        if (!Float.isNaN(this.f) && !this.n.outerView()) {
            this.C("the outer camera ended");
        }
        BlockPos blockPos3 = this.x;
        PlacementControl.cancel((Module)module);
        this.r = null;
        this.x = null;
        this.T = null;
        this.N = Float.NaN;
        if (!this.n.ready()) {
            this.n();
            this.t("Paused: screen, movement, item use or another camera owns control");
            return;
        }
        if (!this.n.wantsFreeView()) {
            CameraState.release((CameraState.Owner)CameraState.Owner.SCAFFOLD);
            this.C("no block to aim at");
        }
        if (minecraftClient.player.age < this.R) {
            placementHighlight.select(null);
            this.O = "Placement delay";
            return;
        }
        List<Item> list = this.J();
        if (list.isEmpty()) {
            this.n();
            this.t("No suitable blocks in held hands or hotbar");
            return;
        }
        List<List<BlockPos>> list2 = this.j();
        ArrayList<p> arrayList = new ArrayList<p>();
        double d2 = this.n.range();
        boolean bl = this.n.autoSwitch();
        block0: for (List<BlockPos> object22 : list2) {
            block1: for (BlockPos blockPos2 : object22) {
                if (!PlacementControl.replaceable((BlockPos)blockPos2)) continue;
                for (Item item2 : list) {
                    BlockHitResult blockHitResult = PlacementControl.placementHit((Module)module, (BlockPos)blockPos2, (Item)item2, (double)d2, (boolean)true, (boolean)bl);
                    if (blockHitResult == null) continue;
                    boolean bl2 = PlacementControl.sentLookReaches((Module)module, (BlockPos)blockHitResult.getBlockPos(), (double)d2);
                    arrayList.add(new p(blockPos2, item2, blockHitResult.getBlockPos(), blockHitResult.getSide(), bl2));
                    if (!bl2) continue block1;
                    break block0;
                }
            }
            if (arrayList.isEmpty()) continue;
            break;
        }
        if ((n2 = mz.L(arrayList.stream().map(p::A).toList(), arrayList.stream().map(p::O).toList().indexOf(blockPos3))) >= 0) {
            BlockPos blockPos2;
            p p2 = (p)arrayList.get(n2);
            object = p2.O();
            blockPos2 = p2.A() ? this.s(p2.h(), p2.Z(), this.L > 0) : null;
            boolean bl3 = blockPos2 != null;
            this.x = object;
            boolean bl4 = PlacementControl.requestPlace((Module)module, (BlockPos)object, (Item)p2.K(), (double)d2, (boolean)true, (boolean)bl, () -> this.W((BlockPos)object), () -> bl3, arg_0 -> this.q(minecraftClient, (BlockPos)object, arg_0));
            if (bl4) {
                placementHighlight.select((BlockPos)object);
                if (bl3) {
                    this.T = (float[])blockPos2;
                    this.L = 0;
                } else {
                    ++this.F;
                    this.r = p2.h();
                    if (p2.A()) {
                        ++this.L;
                    }
                }
                this.O = bl3 ? "Aiming at bridge block" : "Turning before the click";
                return;
            }
            this.x = null;
        }
        placementHighlight.select(null);
        BlockPos blockPos4 = mz.H(list2.stream().flatMap(Collection::stream).toList(), PlacementControl::replaceable, PlacementControl::usableSupport, blockPos -> PlacementControl.supportHit((Module)module, (BlockPos)blockPos, (Vec3d)Vec3d.ofCenter(blockPos).subtract(minecraftClient.player.getEyePos()), (double)d2) != null);
        if (blockPos4 != null) {
            this.r = blockPos4;
            object = RotationController.toward((Vec3d)minecraftClient.player.getEyePos(), (Vec3d)Vec3d.ofCenter(blockPos4));
            ((PlacementControl.AimSource)module).aimPlacement((float)object[0], (float)object[1]);
            this.O = "Looking at the next support";
            return;
        }
        this.t("Waiting for a reachable support face beneath your path");
    }

    private /* synthetic */ void q(MinecraftClient minecraftClient, BlockPos blockPos, Boolean bl) {
        this.R = minecraftClient.player.age + this.n.delay() + 1;
        if (bl.booleanValue()) {
            ++this.P;
            if (!minecraftClient.player.isOnGround()) {
                ++this.Q;
                if (blockPos.getY() < mz.Q(minecraftClient.player.getY())) {
                    ++this.E;
                }
            }
        }
        this.O = bl != false ? "Bridging" : "Placement rejected; retrying";
    }

    private /* synthetic */ boolean W(BlockPos blockPos) {
        return this.n.ready() && blockPos.equals(this.x) && this.Z(blockPos);
    }

    private static final class p {
        private final BlockPos L;
        private final Item b;
        private final BlockPos g;
        private final Direction j;
        private final boolean t;

        private p(BlockPos blockPos, Item item2, BlockPos blockPos2, Direction direction, boolean bl) {
            this.L = blockPos;
            this.b = item2;
            this.g = blockPos2;
            this.j = direction;
            this.t = bl;
        }




        public BlockPos O() {
            return this.L;
        }

        public Item K() {
            return this.b;
        }

        public BlockPos h() {
            return this.g;
        }

        public Direction Z() {
            return this.j;
        }

        public boolean A() {
            return this.t;
        }
    }
}

