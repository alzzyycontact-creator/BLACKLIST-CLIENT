/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.CameraMovement
 *  com.blacklist.control.CameraState
 *  com.blacklist.control.InteractionController
 *  com.blacklist.control.MovementControl
 *  com.blacklist.control.RotationController
 *  com.blacklist.control.RotationController$Owner
 *  com.blacklist.finding.ChunkScanCursor
 *  com.blacklist.finding.ChunkScanCursor$Source
 *  com.blacklist.gui.NotificationManager
 *  com.blacklist.gui.NotificationManager$NotifType
 *  com.blacklist.world.AutoTunnel
 *  com.blacklist.world.NativeMining
 *  com.blacklist.world.TunnelMotion
 *  com.blacklist.world.WorldAutomation
 *  com.blacklist.loader.TunnelDig
 *  com.blacklist.loader.TunnelDig$Settings
 *  com.blacklist.module.Module
 *  com.blacklist.module.setting.BooleanSetting
 *  com.blacklist.module.setting.ModeSetting
 *  com.blacklist.module.setting.NumberSetting
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.automation;

import com.blacklist.control.CameraMovement;
import com.blacklist.control.CameraState;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.control.RotationController;
import com.blacklist.finding.ChunkScanCursor;
import com.blacklist.gui.NotificationManager;
import com.blacklist.world.AutoTunnel;
import com.blacklist.world.NativeMining;
import com.blacklist.world.TunnelMotion;
import com.blacklist.world.WorldAutomation;
import com.blacklist.loader.TunnelDig;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import java.io.IOException;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.SplittableRandom;
import java.util.TreeMap;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.util.PlayerInput;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.FallingBlock;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.text.Text;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.MathHelper;
import net.minecraft.fluid.FluidState;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.registry.Registries;

public final class d
implements TunnelDig {
    private BooleanSetting u;
    private ModeSetting c;
    private NumberSetting M;
    private BooleanSetting r;
    private NumberSetting a;
    private BooleanSetting i;
    private BooleanSetting Y;
    private BooleanSetting C;
    private BooleanSetting X;
    private NumberSetting f;
    private BooleanSetting A;
    private BooleanSetting q;
    private BooleanSetting g;
    private BooleanSetting h;
    private BooleanSetting n;
    private BooleanSetting p;
    private NumberSetting N;
    private BooleanSetting H;
    private NumberSetting j;
    private ModeSetting z;
    private BooleanSetting k;
    private NumberSetting I;
    private NumberSetting o;
    private final ChunkScanCursor<WorldChunk> t = new ChunkScanCursor();
    private final Map<Long, b> b = new HashMap<Long, b>();
    private final List<BlockPos> F = new ArrayList<BlockPos>();
    private final ArrayDeque<BlockPos> E = new ArrayDeque();
    private ClientWorld G;
    private BlockPos Z;
    private Vec3d v;
    private Direction e;
    private Direction x;
    private BlockPos O;
    private BlockPos W;
    private final TunnelMotion L = new TunnelMotion();
    private final SplittableRandom s = new SplittableRandom();
    private Vec3d R = Vec3d.ZERO;
    private boolean P;
    private boolean w;
    private int J;
    private BlockPos m;
    private Vec3d l = Vec3d.ZERO;
    private double S = this.s.nextDouble(0.35, 1.1);
    private AutoTunnel B;
    private final MinecraftClient V = MinecraftClient.getInstance();
    private final ChunkScanCursor.Source<WorldChunk> D = new ChunkScanCursor.Source<WorldChunk>(){

        public WorldChunk e(int n2, int n3) {
            return d.this.G.method_2935().getWorldChunk(n2, n3);
        }

        public boolean due(int n2, int n3) {
            b b3 = d.this.b.get(ChunkPos.toLong(n2, n3));
            return b3 == null || (long)d.this.V.player.age - b3.N >= 80L;
        }

        public int u(WorldChunk worldChunk) {
            return worldChunk.getSectionArray().length;
        }

        /*
         * Enabled force condition propagation
         * Lifted jumps to return sites
         */
        public boolean M(WorldChunk worldChunk, int n2) {
            ChunkSection chunkSection = worldChunk.getSectionArray()[n2];
            if (chunkSection.isEmpty()) return false;
            if (!chunkSection.hasAny(d.this::O)) return false;
            return true;
        }

        public void begin() {
            d.this.F.clear();
        }

        public void B(WorldChunk worldChunk, int n2) {
            ChunkSection chunkSection = worldChunk.getSectionArray()[n2];
            for (int i2 = 0; i2 < 16; ++i2) {
                for (int i3 = 0; i3 < 16; ++i3) {
                    for (int i4 = 0; i4 < 16; ++i4) {
                        BlockPos blockPos;
                        BlockState blockState = chunkSection.getBlockState(i4, i2, i3);
                        if (!d.this.O(blockState) || d.this.F.size() >= 256 || d.this.Z.getSquaredDistance(blockPos = new BlockPos(worldChunk.getPos().getStartX() + i4, worldChunk.getBottomY() + n2 * 16 + i2, worldChunk.getPos().getStartZ() + i3)) < (Double)d.this.j.getValue() * (Double)d.this.j.getValue() || ((Boolean)d.this.H.getValue()).booleanValue() && blockState.isOf(Blocks.field_10260) && d.this.L(blockPos)) continue;
                        d.this.F.add(blockPos);
                    }
                }
            }
        }

        public void finish(int n2, int n3) {
            d.this.b.put(ChunkPos.toLong(n2, n3), new b(List.copyOf(d.this.F), d.this.V.player.age));
        }
    };

    public void attach(AutoTunnel autoTunnel, TunnelDig.Settings settings) {
        this.B = autoTunnel;
        this.u = settings.legit();
        this.c = settings.width();
        this.M = settings.reach();
        this.r = settings.baseFinder();
        this.a = settings.hazardScan();
        this.i = settings.avoidLava();
        this.Y = settings.avoidWater();
        this.C = settings.avoidDrops();
        this.X = settings.avoidGravel();
        this.f = settings.detour();
        this.A = settings.chests();
        this.q = settings.barrels();
        this.g = settings.enderChests();
        this.h = settings.hoppers();
        this.n = settings.spawners();
        this.p = settings.shulkers();
        this.N = settings.blocksToFlag();
        this.H = settings.skipDungeons();
        this.j = settings.ignoreStart();
        this.z = settings.onFind();
        this.k = settings.logFinds();
        this.I = settings.saveTool();
        this.o = settings.stopHealth();
    }

    public void storageChanged() {
        this.t.reset();
        this.b.clear();
        this.F.clear();
    }

    public void close() {
        if (this.B == null) {
            return;
        }
        if (this.G != null) {
            BlacklistLog.info((String)this.G(), (String)"Dig closed; mining and queued intents released", (Object[])new Object[0]);
        }
        this.reset();
    }

    private boolean d() {
        return this.B.ready();
    }

    private void z(String string) {
        this.B.status(string);
    }

    private String G() {
        return this.B.getName();
    }

    private boolean T() {
        return this.B.isRuntimeActive();
    }

    public void aimAt(Vec3d vec3d, float f2) {
        Object object;
        if (this.w) {
            return;
        }
        double d2 = Math.min((Double)this.M.getValue(), this.V.player.getBlockInteractionRange());
        Object object2 = vec3d;
        if (this.W != null) {
            if (!this.W.equals(this.m)) {
                this.m = this.W;
                this.l = new Vec3d(this.s.nextDouble(-0.22, 0.22), this.s.nextDouble(-0.22, 0.22), this.s.nextDouble(-0.22, 0.22));
            }
            if (NativeMining.rayHits((BlockPos)this.W, (Vec3d)(object = (Object)vec3d.add(this.l)), (double)d2)) {
                object2 = object;
            }
        }
        object = RotationController.toward((Vec3d)this.V.player.getEyePos(), (Vec3d)object2);
        boolean bl = this.W == null || NativeMining.currentHit((BlockPos)this.W, (double)d2) != null;
        float[] fArray = this.L.turn(this.V.player.getYaw(), this.V.player.getPitch(), object[0], object[1], bl);
        RotationController.request((Module)this.B, (RotationController.Owner)RotationController.Owner.TUNNEL, (float)fArray[0], (float)fArray[1], (double)1.0);
    }

    public void reset() {
        InteractionController.cancel((Module)this.B);
        NativeMining.release((Module)this.B);
        this.w = false;
        this.P = false;
        this.e = null;
        this.x = null;
        this.Z = null;
        this.v = null;
        this.m = null;
        this.W = null;
        this.O = null;
        this.R = Vec3d.ZERO;
        this.L.reset();
        this.S = this.s.nextDouble(0.35, 1.1);
        this.E.clear();
        this.t.reset();
        this.b.clear();
        this.F.clear();
        this.G = null;
        this.J = 0;
    }

    public void tick() {
        this.P = false;
        this.R = Vec3d.ZERO;
        if (!this.d() || this.o()) {
            NativeMining.release((Module)this.B);
            this.L.reset();
            this.W = null;
            this.z(this.o() ? "Paused for manual movement" : "Waiting for world or interaction control");
            return;
        }
        boolean bl = this.h();
        if (bl != this.w) {
            this.w = bl;
            BlacklistLog.info((String)this.G(), (String)(bl ? "Inventory menu open; holding position and facing, mining only the block under the crosshair" : "Inventory menu closed; resuming walking and aiming"), (Object[])new Object[0]);
            if (!bl) {
                this.L.reset();
            }
        }
        if (this.G != this.V.world || this.v != null && this.V.player.getEntityPos().squaredDistanceTo(this.v) > 64.0) {
            this.reset();
            this.G = this.V.world;
            this.Z = this.V.player.getBlockPos();
            this.e = Direction.fromHorizontalDegrees(this.V.player.getYaw());
        }
        Direction direction = this.e;
        if ((Double)this.o.getValue() > 0.0 && (double)this.V.player.getHealth() <= (Double)this.o.getValue()) {
            this.B("Low health");
            return;
        }
        if (this.c.is("1x1") && !this.V.player.isCrawling()) {
            NativeMining.release((Module)this.B);
            this.L.reset();
            this.W = null;
            this.z("Waiting: 1x1 needs a crawling start, such as under a trapdoor");
            return;
        }
        if (((Boolean)this.r.getValue()).booleanValue()) {
            this.K();
            if (!this.T()) {
                return;
            }
            direction = this.w();
            if (direction == null) {
                return;
            }
        }
        if (this.x != direction || this.O == null) {
            this.x = direction;
            this.O = this.V.player.getBlockPos().method_10093(direction);
            this.W = null;
            this.L.reset();
            BlacklistLog.info((String)this.G(), (String)"Following {} through lane {}, {} at Y {} ({})", (Object[])new Object[]{direction, this.O.getX(), this.O.getZ(), this.O.getY(), this.c.getValue()});
        }
        this.O = AutoTunnel.advancePlane((BlockPos)this.O, (Vec3d)this.V.player.getEntityPos(), (Direction)direction, (boolean)this.Y(this.O, direction));
        String string = this.e(this.O, direction);
        if (string != null) {
            NativeMining.release((Module)this.B);
            this.L.reset();
            this.W = null;
            this.z("Waiting: " + string);
            return;
        }
        double d2 = Math.min((Double)this.M.getValue(), this.V.player.getBlockInteractionRange());
        BlockPos blockPos = this.H(direction, d2);
        if (blockPos != null) {
            if (this.A(blockPos)) {
                this.B("Tool nearly broken");
                return;
            }
            BlockPos blockPos2 = blockPos;
            Direction direction2 = direction;
            BlockPos blockPos3 = this.O;
            boolean bl2 = NativeMining.request((WorldAutomation)this.B, (BlockPos)blockPos, (double)d2, (boolean)true, (float)12.0f, ((Boolean)this.u.getValue() != false || (Boolean)this.r.getValue() != false ? 1 : 0) != 0, () -> !this.o() && this.e(blockPos3, direction2) == null && ((Boolean)this.r.getValue() == false || !this.V.world.getBlockState(blockPos2).hasBlockEntity()));
            if (!bl2) {
                this.z("Waiting for a reachable tunnel face");
            }
        } else {
            NativeMining.release((Module)this.B);
        }
        this.I(direction, blockPos);
    }

    private void I(Direction direction, BlockPos blockPos) {
        Vec3d vec3d = Vec3d.ofBottomCenter(this.O);
        boolean bl = this.Y(this.O, direction);
        double d2 = TunnelMotion.forwardDistance((Vec3d)this.V.player.getEntityPos(), (Vec3d)vec3d, (Direction)direction) - (bl ? -0.5 : 0.85);
        Vec3d vec3d2 = this.V.player.getVelocity();
        double d3 = vec3d2.x * (double)direction.getOffsetX() + vec3d2.z * (double)direction.getOffsetZ();
        Vec3d vec3d3 = TunnelMotion.pursuit((Vec3d)this.V.player.getEntityPos(), (Vec3d)vec3d, (Direction)direction);
        boolean bl2 = this.L.walking();
        boolean bl3 = InteractionController.canAim((Module)this.B) && !this.w && !CameraMovement.usesView() && this.n(d.s(vec3d3));
        this.P = this.L.walk(d2, d3, bl3);
        Vec3d vec3d4 = this.R = this.P ? vec3d3 : Vec3d.ZERO;
        if (this.P != bl2) {
            BlacklistLog.debug((String)this.G(), (String)(this.P ? "Walk keys pressed; {} clear ahead" : "Walk keys released; {} clear ahead"), (Object[])new Object[]{String.format(Locale.ROOT, "%.2f", d2)});
        }
        if (blockPos == null && InteractionController.canAim((Module)this.B)) {
            Vec3d vec3d5 = vec3d.add(direction.getOffsetX() * 6, 0.0, direction.getOffsetZ() * 6);
            if (this.V.player.age % 60 == 0 && this.s.nextInt(4) == 0) {
                this.S = this.s.nextDouble(0.35, 1.1);
            }
            this.aimAt(new Vec3d(vec3d5.x, this.V.player.getEyeY() - this.S, vec3d5.z), 12.0f);
        }
        this.J = this.v != null && this.V.player.getEntityPos().squaredDistanceTo(this.v) < 1.0E-4 && this.P && blockPos == null ? ++this.J : 0;
        this.v = this.V.player.getEntityPos();
        if (blockPos == null) {
            this.z(this.w ? "Holding still while an inventory menu is open" : (this.P ? (((Boolean)this.r.getValue()).booleanValue() ? "Searching for bases" : "Following the cleared tunnel") : "Waiting at a protected or unreachable obstruction"));
        }
        if (this.J > 160) {
            this.B("Movement blocked; clear the route or choose a new heading");
        }
    }

    private boolean h() {
        return this.V.currentScreen instanceof HandledScreen;
    }

    private boolean o() {
        return this.V != null && this.V.player != null && this.V.isWindowFocused() && this.V.currentScreen == null && (MovementControl.physicalKeyDown((KeyBinding)this.V.options.forwardKey) || MovementControl.physicalKeyDown((KeyBinding)this.V.options.backKey) || MovementControl.physicalKeyDown((KeyBinding)this.V.options.leftKey) || MovementControl.physicalKeyDown((KeyBinding)this.V.options.rightKey) || MovementControl.physicalKeyDown((KeyBinding)this.V.options.jumpKey) || MovementControl.physicalKeyDown((KeyBinding)this.V.options.sneakKey));
    }

    private List<BlockPos> p(BlockPos blockPos, Direction direction) {
        return AutoTunnel.tunnelCells((BlockPos)blockPos, (Direction)direction, (String)((String)this.c.getValue()));
    }

    private BlockPos H(Direction direction, double d2) {
        int n2 = 0;
        while ((double)n2 < Math.ceil(d2)) {
            BlockPos blockPos2 = this.O.method_10079(direction, n2);
            if (!this.E.isEmpty() && TunnelMotion.forwardDistance((Vec3d)Vec3d.ofBottomCenter(blockPos2), (Vec3d)Vec3d.ofBottomCenter(this.E.peekFirst()), (Direction)direction) < -0.01 || this.e(blockPos2, direction) != null) break;
            List<BlockPos> list = this.p(blockPos2, direction).stream().filter(blockPos -> this.c((BlockPos)blockPos, d2)).toList();
            if (list.isEmpty()) {
                if (!this.Y(blockPos2, direction)) {
                    break;
                }
            } else {
                if (this.W != null && list.contains(this.W)) {
                    return this.W;
                }
                this.W = list.stream().min(Comparator.comparingDouble(this::q)).orElseThrow();
                return this.W;
            }
            ++n2;
        }
        this.W = null;
        return null;
    }

    private boolean c(BlockPos blockPos, double d2) {
        return NativeMining.breakable((BlockPos)blockPos) && this.V.player.getEyePos().squaredDistanceTo(Vec3d.ofCenter(blockPos)) <= d2 * d2 && ((Boolean)this.r.getValue() == false || !this.V.world.getBlockState(blockPos).hasBlockEntity()) && NativeMining.visibleHit((WorldAutomation)this.B, (BlockPos)blockPos, (double)d2) != null;
    }

    private double q(BlockPos blockPos) {
        float[] fArray = RotationController.toward((Vec3d)this.V.player.getEyePos(), (Vec3d)Vec3d.ofCenter(blockPos));
        return Math.hypot(MathHelper.wrapDegrees(fArray[0] - this.V.player.getYaw()), fArray[1] - this.V.player.getPitch());
    }

    private boolean Y(BlockPos blockPos, Direction direction) {
        for (BlockPos blockPos2 : this.p(blockPos, direction)) {
            if (this.V.world.isChunkLoaded(blockPos2) && this.V.world.getBlockState(blockPos2).getCollisionShape(this.V.world, blockPos2).isEmpty()) continue;
            return false;
        }
        return true;
    }

    private static Vec3d s(Vec3d vec3d) {
        return vec3d.normalize().multiply(0.55);
    }

    private boolean n(Vec3d vec3d) {
        Vec3d vec3d2 = vec3d.multiply(0.65);
        Box box = this.V.player.getBoundingBox().stretch(vec3d2);
        if (!this.V.world.isSpaceEmpty(this.V.player, box)) {
            return false;
        }
        BlockPos blockPos = BlockPos.ofFloored(this.V.player.getEntityPos().add(vec3d2));
        return this.i(blockPos) && this.e(blockPos, this.x) == null;
    }

    private boolean A(BlockPos blockPos) {
        if ((Double)this.I.getValue() <= 0.0) {
            return false;
        }
        BlockState blockState = this.V.world.getBlockState(blockPos);
        ItemStack itemStack = this.V.player.getMainHandStack();
        float f2 = itemStack.getMiningSpeedMultiplier(blockState) + (float)(itemStack.isSuitableFor(blockState) ? 1000 : 0);
        for (int i2 = 0; (((Boolean)this.u.getValue()).booleanValue() || ((Boolean)this.r.getValue()).booleanValue()) && i2 < 9; ++i2) {
            ItemStack itemStack2 = this.V.player.getInventory().getStack(i2);
            float f3 = itemStack2.getMiningSpeedMultiplier(blockState) + (float)(itemStack2.isSuitableFor(blockState) ? 1000 : 0);
            if (!(f3 > f2)) continue;
            itemStack = itemStack2;
            f2 = f3;
        }
        return itemStack.isDamageable() && (double)(itemStack.getMaxDamage() - itemStack.getDamage()) <= (Double)this.I.getValue();
    }

    private boolean i(BlockPos blockPos) {
        if (!this.V.world.isChunkLoaded(blockPos)) {
            return false;
        }
        int n2 = Math.min(AutoTunnel.tunnelHeight((String)((String)this.c.getValue())), 2);
        for (int i2 = 0; i2 < n2; ++i2) {
            if (this.V.world.getBlockState(blockPos.up(i2)).getCollisionShape(this.V.world, blockPos.up(i2)).isEmpty()) continue;
            return false;
        }
        return true;
    }

    private String e(BlockPos blockPos, Direction direction) {
        if (!this.V.world.isChunkLoaded(blockPos)) {
            return "Waiting for loaded terrain";
        }
        for (BlockPos blockPos2 : this.p(blockPos, direction)) {
            for (Direction direction2 : Direction.values()) {
                BlockPos blockPos3 = blockPos2.method_10093(direction2);
                if (!this.V.world.isChunkLoaded(blockPos3)) {
                    return "Waiting for loaded terrain";
                }
                FluidState fluidState = this.V.world.getFluidState(blockPos3);
                if (((Boolean)this.i.getValue()).booleanValue() && fluidState.isIn(FluidTags.field_15518)) {
                    return "Lava";
                }
                if (!((Boolean)this.Y.getValue()).booleanValue() || !fluidState.isIn(FluidTags.field_15517)) continue;
                return "Water";
            }
            FluidState fluidState2 = this.V.world.getFluidState(blockPos2);
            if (((Boolean)this.i.getValue()).booleanValue() && fluidState2.isIn(FluidTags.field_15518)) {
                return "Lava";
            }
            if (!((Boolean)this.Y.getValue()).booleanValue() || !fluidState2.isIn(FluidTags.field_15517)) continue;
            return "Water";
        }
        if (((Boolean)this.C.getValue()).booleanValue() && AutoTunnel.dangerousDrop((boolean)this.V.world.getBlockState(blockPos.method_10074()).getCollisionShape(this.V.world, blockPos.method_10074()).isEmpty(), (boolean)this.V.world.getBlockState(blockPos.method_10087(2)).getCollisionShape(this.V.world, blockPos.method_10087(2)).isEmpty())) {
            return "Deep drop";
        }
        if (((Boolean)this.X.getValue()).booleanValue()) {
            for (BlockPos blockPos2 : this.p(blockPos, direction)) {
                if (!(this.V.world.getBlockState(blockPos2.up()).getBlock() instanceof FallingBlock)) continue;
                return "Falling sand or gravel";
            }
        }
        return null;
    }

    private Direction w() {
        int n2;
        BlockPos blockPos = this.V.player.getBlockPos();
        while (!this.E.isEmpty() && this.V.player.getEntityPos().multiply(1.0, 0.0, 1.0).squaredDistanceTo(Vec3d.ofBottomCenter(this.E.peekFirst()).multiply(1.0, 0.0, 1.0)) < 0.08) {
            this.E.removeFirst();
        }
        if (!this.E.isEmpty()) {
            Direction direction = blockPos.equals(this.E.peekFirst()) ? this.x : d.z(blockPos, this.E.peekFirst());
            String string = this.e(blockPos.method_10093(direction), direction);
            if (string != null) {
                this.B("Detour blocked by " + string.toLowerCase(Locale.ROOT));
                return null;
            }
            return direction;
        }
        String string = null;
        for (n2 = 1; n2 <= ((Double)this.a.getValue()).intValue() && (string = this.e(blockPos.method_10079(this.e, n2), this.e)) == null; ++n2) {
        }
        if (string == null) {
            return this.e;
        }
        if (string.equals("Waiting for loaded terrain")) {
            NativeMining.release((Module)this.B);
            this.z(string);
            return null;
        }
        for (n2 = 1; n2 <= ((Double)this.f.getValue()).intValue(); ++n2) {
            for (Direction direction2 : List.of(this.e.rotateYClockwise(), this.e.rotateYCounterclockwise())) {
                int n3 = ((Double)this.a.getValue()).intValue() + 2;
                BlockPos blockPos2 = blockPos.method_10079(direction2, n2);
                BlockPos blockPos3 = blockPos2.method_10079(this.e, n3);
                if (!this.s(blockPos, direction2, n2) || !this.s(blockPos2, this.e, n3) || !this.s(blockPos3, direction2.getOpposite(), n2)) continue;
                this.E.add(blockPos2);
                this.E.add(blockPos3);
                this.E.add(blockPos.method_10079(this.e, n3));
                BlacklistLog.info((String)this.G(), (String)"Routing {} blocks around {} using {}", (Object[])new Object[]{n2, string, direction2});
                this.z("Detouring around " + string.toLowerCase(Locale.ROOT));
                return direction2;
            }
        }
        this.B("No safe detour around " + string.toLowerCase(Locale.ROOT));
        return null;
    }

    private boolean s(BlockPos blockPos, Direction direction, int n2) {
        for (int i2 = 1; i2 <= n2; ++i2) {
            if (this.e(blockPos.method_10079(direction, i2), direction) == null) continue;
            return false;
        }
        return true;
    }

    private static Direction z(BlockPos blockPos, BlockPos blockPos2) {
        int n2 = blockPos2.getX() - blockPos.getX();
        int n3 = blockPos2.getZ() - blockPos.getZ();
        return Math.abs(n2) > Math.abs(n3) ? (n2 > 0 ? Direction.field_11034 : Direction.field_11039) : (n3 > 0 ? Direction.field_11035 : Direction.field_11043);
    }

    public PlayerInput steeringKeys() {
        d d2 = this;
        if (!d2.d() || !d2.P || d2.w || d2.x == null || CameraState.free() || CameraMovement.usesView() || d2.o()) {
            return null;
        }
        if (d2.G != this.V.world || d2.R.lengthSquared() < 1.0E-6 || !d2.n(d.s(d2.R)) || RotationController.hasOwner() && !RotationController.owns((RotationController.Owner)RotationController.Owner.TUNNEL)) {
            return null;
        }
        PlayerInput playerInput = d2.L.keys(this.V.player.getYaw(), d2.R);
        return playerInput.comp_3160() ? null : playerInput;
    }

    private boolean O(BlockState blockState) {
        Block block2 = blockState.getBlock();
        return (Boolean)this.A.getValue() != false && (block2 == Blocks.field_10034 || block2 == Blocks.field_10380) || (Boolean)this.q.getValue() != false && block2 == Blocks.field_16328 || (Boolean)this.g.getValue() != false && block2 == Blocks.field_10443 || (Boolean)this.h.getValue() != false && block2 == Blocks.field_10312 || (Boolean)this.n.getValue() != false && block2 == Blocks.field_10260 || (Boolean)this.p.getValue() != false && block2 instanceof ShulkerBoxBlock;
    }

    private boolean L(BlockPos blockPos) {
        BlockState blockState = this.V.world.getBlockState(blockPos.method_10074());
        if (blockState.isOf(Blocks.field_10445) || blockState.isOf(Blocks.field_9989)) {
            return true;
        }
        for (BlockPos blockPos2 : BlockPos.iterate(blockPos.method_10069(-2, -1, -2), blockPos.method_10069(2, 1, 2))) {
            if (!this.V.world.isChunkLoaded(blockPos2) || !this.V.world.getBlockState(blockPos2).isOf(Blocks.field_10343)) continue;
            return true;
        }
        return false;
    }

    private void K() {
        ChunkPos chunkPos = this.V.player.getChunkPos();
        int n2 = Math.clamp((long)this.V.options.getClampedViewDistance(), 1, 12);
        this.b.entrySet().removeIf(entry -> {
            ChunkPos chunkPos2 = new ChunkPos((Long)entry.getKey());
            return Math.abs(chunkPos2.x - chunkPos.x) > n2 || Math.abs(chunkPos2.z - chunkPos.z) > n2 || this.G.method_2935().getWorldChunk(chunkPos2.x, chunkPos2.z) == null;
        });
        this.t.step(this.D, chunkPos.x, chunkPos.z, n2, 2);
        if (this.V.player.age % 10 != 0) {
            return;
        }
        ArrayList<BlockPos> arrayList = new ArrayList<BlockPos>();
        block0: for (b iterator : this.b.values()) {
            for (BlockPos blockPos : iterator.r) {
                if (arrayList.size() >= 4096) continue block0;
                if (!this.V.world.isChunkLoaded(blockPos) || !this.O(this.V.world.getBlockState(blockPos)) || !(this.Z.getSquaredDistance(blockPos) >= (Double)this.j.getValue() * (Double)this.j.getValue()) || ((Boolean)this.H.getValue()).booleanValue() && this.V.world.getBlockState(blockPos).isOf(Blocks.field_10260) && this.L(blockPos)) continue;
                arrayList.add(blockPos);
            }
        }
        HashMap hashMap = new HashMap();
        for (Object object : arrayList) {
            hashMap.computeIfAbsent(d.B(((Vec3i)object).getX(), ((Vec3i)object).getY(), ((Vec3i)object).getZ()), string -> new ArrayList()).add(object);
        }
        for (Object object : arrayList) {
            ArrayList<BlockPos> arrayList2 = new ArrayList<BlockPos>();
            int n3 = Math.floorDiv(((Vec3i)object).getX(), 12);
            int n4 = Math.floorDiv(((Vec3i)object).getY(), 12);
            int n5 = Math.floorDiv(((Vec3i)object).getZ(), 12);
            for (int i2 = n3 - 1; i2 <= n3 + 1; ++i2) {
                for (int i3 = n4 - 1; i3 <= n4 + 1; ++i3) {
                    for (int i4 = n5 - 1; i4 <= n5 + 1; ++i4) {
                        for (BlockPos blockPos2 : hashMap.getOrDefault(i2 + ":" + i3 + ":" + i4, List.of())) {
                            if (!AutoTunnel.clusterNeighbor((BlockPos)object, (BlockPos)blockPos2)) continue;
                            arrayList2.add(blockPos2);
                        }
                    }
                }
            }
            if (!((double)arrayList2.size() >= (Double)this.N.getValue())) continue;
            this.K((BlockPos)object, arrayList2);
            return;
        }
    }

    private static String B(int n2, int n3, int n4) {
        return Math.floorDiv(n2, 12) + ":" + Math.floorDiv(n3, 12) + ":" + Math.floorDiv(n4, 12);
    }

    private void K(BlockPos blockPos, List<BlockPos> list) {
        TreeMap<String, Integer> treeMap = new TreeMap<String, Integer>();
        for (BlockPos object2 : list) {
            treeMap.merge(Registries.BLOCK.getId(this.V.world.getBlockState(object2).getBlock()).getPath(), 1, Integer::sum);
        }
        String string = blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ();
        String string2 = (String)string + " (" + treeMap.entrySet().stream().map(entry -> String.valueOf(entry.getValue()) + " " + (String)entry.getKey()).collect(Collectors.joining(", ")) + ")";
        this.V.player.sendMessage(Text.literal("Blacklist Auto Tunnel: base found at " + string2), false);
        NotificationManager.getInstance().push("Base found", string2, NotificationManager.NotifType.SUCCESS, 10000L);
        this.V.getSoundManager().play(PositionedSoundInstance.ui(SoundEvents.field_14709, 1.4f));
        BlacklistLog.info((String)this.G(), (String)"Base found at {}", (Object[])new Object[]{string2});
        if (((Boolean)this.k.getValue()).booleanValue()) {
            Path bl = FabricLoader.getInstance().getConfigDir().resolve("blacklist-client/bases.txt");
            ServerInfo serverInfo = this.V.getCurrentServerEntry();
            String string3 = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "  " + (serverInfo == null ? "singleplayer" : serverInfo.address) + "  " + String.valueOf(this.V.world.getRegistryKey().getValue()) + "  " + string2 + System.lineSeparator();
            try {
                Files.createDirectories(bl.getParent(), new FileAttribute[0]);
                Files.writeString(bl, (CharSequence)string3, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
            catch (IOException iOException) {
                BlacklistLog.error((String)this.G(), (String)("Could not append base find to " + String.valueOf(bl)), (Throwable)iOException);
            }
        }
        boolean bl = this.z.is("Leave");
        this.B.disable();
        if (bl) {
            this.V.disconnect(Text.literal("Blacklist Auto Tunnel found a base at " + string2));
        }
    }

    private void B(String string) {
        BlacklistLog.info((String)this.G(), (String)"Stopped: {}", (Object[])new Object[]{string});
        this.V.player.sendMessage(Text.literal("Blacklist Auto Tunnel stopped: " + string), false);
        NotificationManager.getInstance().push("Auto Tunnel stopped", string, NotificationManager.NotifType.WARNING);
        this.B.disable();
        this.z(string);
    }

    private static final class b {
        private final List<BlockPos> r;
        private final long N;

        private b(List<BlockPos> list, long l5) {
            this.r = list;
            this.N = l5;
        }




        public List<BlockPos> Z() {
            return this.r;
        }

        public long tick() {
            return this.N;
        }
    }
}

