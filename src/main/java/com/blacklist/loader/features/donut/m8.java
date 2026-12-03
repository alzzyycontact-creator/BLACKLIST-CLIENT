/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.rig.RigTable
 *  com.blacklist.rig.log.CardEventLog
 */
package com.blacklist.loader.features.donut;

import com.blacklist.loader.features.donut.lt;
import com.blacklist.loader.features.donut.mp;
import com.blacklist.rig.RigTable;
import com.blacklist.rig.log.CardEventLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.screen.Generic3x3ContainerScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Box;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.ObserverBlock;
import net.minecraft.block.NoteBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.RedstoneLampBlock;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.RepeaterBlock;
import net.minecraft.block.BlockState;
import net.minecraft.state.property.Properties;
import net.minecraft.block.enums.NoteBlockInstrument;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.sound.SoundCategory;
import net.minecraft.entity.SpawnReason;
import net.minecraft.util.math.random.Random;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

@Environment(value=EnvType.CLIENT)
public final class m8 {
    private static final m8 l = new m8();
    private static final double C = 0.5;
    private static final double k = 1.1;
    private static final double U = 0.85;
    private static final double m = 0.05;
    private static final double e = 0.99;
    private static final double Q = 11.7;
    private static final double K = 12.5;
    private static final int p = 120;
    private static final double v = 10.0;
    private static final double B = 4096.0;
    private static final double G = 64.0;
    private static final double x = 4.0;
    public boolean W;
    private l n = com.blacklist.loader.features.donut.m8.l.H;
    private final Random c = new Random();
    private final List<d> o = new ArrayList<d>();
    private BlockPos D;
    private BlockState j;
    private final List<o> R = new ArrayList<o>();
    private ClientWorld u;
    private long Z = -1L;
    private long O = -1L;
    private final Map<BlockPos, BlockState> F = new LinkedHashMap<BlockPos, BlockState>();
    private ClientWorld A;
    private int w = -2;
    private long J = -1L;
    private boolean b;
    private final Map<String, int[]> d = new LinkedHashMap<String, int[]>();
    private final Map<String, int[]> Y = new LinkedHashMap<String, int[]>();
    private final Map<String, Integer> P = new LinkedHashMap<String, Integer>();
    private final int[] M = new int[36];
    private final int[] V = new int[36];
    private int t = 0;
    private int r = 0;
    private ItemStack H = null;
    private ItemStack i = null;

    private static boolean p(ItemFrameEntity itemFrameEntity) {
        return itemFrameEntity.getHorizontalFacing() == Direction.field_11036;
    }

    private static Vec3d G(World world, BlockPos blockPos) {
        Vec3d vec3d = new Vec3d((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5);
        BlockState blockState = world.getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof DispenserBlock)) {
            return vec3d.add(0.0, 0.25, 0.0);
        }
        Direction direction = blockState.get(DispenserBlock.FACING);
        return vec3d.add((double)direction.getOffsetX() * 0.6, (double)direction.getOffsetY() * 0.6, (double)direction.getOffsetZ() * 0.6);
    }

    private m8() {
    }

    public static m8 X() {
        return l;
    }

    public void setTarget(String string) {
        this.n = string == null ? com.blacklist.loader.features.donut.m8.l.H : ("win".equalsIgnoreCase(string) ? com.blacklist.loader.features.donut.m8.l.t : ("lose".equalsIgnoreCase(string) ? com.blacklist.loader.features.donut.m8.l.P : com.blacklist.loader.features.donut.m8.l.H));
        if (this.n == com.blacklist.loader.features.donut.m8.l.H) {
            this.b = false;
        }
    }

    public void W() {
        switch (this.n.ordinal()) {
            default: {
                throw new MatchException(null, null);
            }
            case 0: {
                l l5 = com.blacklist.loader.features.donut.m8.l.t;
                break;
            }
            case 1: {
                l l5 = com.blacklist.loader.features.donut.m8.l.P;
                break;
            }
            case 2: {
                l l5 = this.n = com.blacklist.loader.features.donut.m8.l.H;
            }
        }
        if (this.n == com.blacklist.loader.features.donut.m8.l.H) {
            CardEventLog.game((String)"Arrow Game", (String)"Target off");
        } else {
            CardEventLog.game((String)"Arrow Game", (String)("Target " + this.n.B));
        }
    }

    public String M() {
        return this.n == null ? "off" : this.n.B;
    }

    public String Y() {
        return this.n == null ? "Off" : this.n.f;
    }

    public void U() {
        this.b = true;
    }

    public boolean G() {
        return this.b;
    }

    public void o() {
        this.b = false;
    }

    public boolean hasXMap() {
        return lt.J().hasXMap();
    }

    public boolean j(PlayerEntity playerEntity) {
        if (playerEntity == null) {
            return false;
        }
        ItemStack itemStack = playerEntity.getMainHandStack();
        if (itemStack == null || itemStack.isEmpty() || !itemStack.isOf(Items.field_8204)) {
            return false;
        }
        return itemStack.getComponents().get(DataComponentTypes.field_49646) != null;
    }

    public void g() {
        ClientPlayerEntity clientPlayerEntity;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity2 = clientPlayerEntity = minecraftClient != null ? minecraftClient.player : null;
        if (!this.j(clientPlayerEntity)) {
            CardEventLog.game((String)"Arrow Game", (String)"Hold a filled map in your hand to set the X map");
            return;
        }
        MapIdComponent mapIdComponent = clientPlayerEntity.getMainHandStack().getComponents().get(DataComponentTypes.field_49646);
        lt.J().setXMapId(mapIdComponent.comp_2315());
        this.b = false;
        CardEventLog.game((String)"Arrow Game", (String)("X map set to map #" + mapIdComponent.comp_2315() + " - frames holding this map are the LOSE target, any other item (elytra, block, ...) is the WIN target"));
    }

    public void clearXMap() {
        lt.J().setXMapId(-1);
        this.b = false;
        CardEventLog.game((String)"Arrow Game", (String)"X map cleared - falling back to filled=win, empty=lose");
    }

    private static boolean r(ItemFrameEntity itemFrameEntity) {
        return itemFrameEntity != null && itemFrameEntity.getHeldItemStack() != null && !itemFrameEntity.getHeldItemStack().isEmpty();
    }

    private static boolean N(ItemFrameEntity itemFrameEntity) {
        if (!m8.r(itemFrameEntity) || !itemFrameEntity.getHeldItemStack().isOf(Items.field_8204)) {
            return false;
        }
        return itemFrameEntity.getHeldItemStack().getComponents().get(DataComponentTypes.field_49646) != null;
    }

    private static boolean S(ItemFrameEntity itemFrameEntity) {
        if (!m8.N(itemFrameEntity)) {
            return false;
        }
        int n2 = lt.J().B();
        if (n2 < 0) {
            return false;
        }
        return itemFrameEntity.getHeldItemStack().getComponents().get(DataComponentTypes.field_49646).comp_2315() == n2;
    }

    private static boolean F(ItemFrameEntity itemFrameEntity) {
        if (!m8.r(itemFrameEntity)) {
            return false;
        }
        return !m8.S(itemFrameEntity);
    }

    public boolean p(MinecraftClient minecraftClient, BlockPos blockPos) {
        if (!this.W || this.n == com.blacklist.loader.features.donut.m8.l.H) {
            return false;
        }
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || blockPos == null) {
            return false;
        }
        BlockState blockState = minecraftClient.world.getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof LeverBlock)) {
            return false;
        }
        BlockPos blockPos2 = mp.c().j(RigTable.ARROW);
        if (blockPos2 == null) {
            return false;
        }
        if (m8.W(blockPos, blockPos2) > 4.0) {
            return false;
        }
        boolean bl = blockState.get(Properties.POWERED) == false;
        this.I(minecraftClient, blockPos, blockState);
        if (bl) {
            this.b(minecraftClient, blockPos2);
        }
        return true;
    }

    public boolean L(BlockPos blockPos) {
        return lt.J().l(blockPos);
    }

    public void c(MinecraftClient minecraftClient, BlockPos blockPos) {
        if (minecraftClient == null || minecraftClient.world == null || blockPos == null) {
            return;
        }
        BlockState blockState = minecraftClient.world.getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof NoteBlock)) {
            return;
        }
        lt.J().E(blockPos);
        CardEventLog.game((String)"Arrow Game", (String)("Bound noteblock at " + blockPos.toShortString()));
    }

    public void J() {
        lt.J().E(null);
    }

    public boolean D(MinecraftClient minecraftClient, BlockPos blockPos) {
        long l5;
        if (!this.W || this.n == com.blacklist.loader.features.donut.m8.l.H) {
            return false;
        }
        if (minecraftClient == null || minecraftClient.player == null || minecraftClient.world == null || blockPos == null) {
            return false;
        }
        if (!this.L(blockPos)) {
            return false;
        }
        BlockState blockState = minecraftClient.world.getBlockState(blockPos);
        if (!(blockState.getBlock() instanceof NoteBlock)) {
            return false;
        }
        BlockPos blockPos2 = mp.c().j(RigTable.ARROW);
        if (blockPos2 == null) {
            return false;
        }
        if (this.u != minecraftClient.world) {
            this.reset();
        }
        if ((l5 = minecraftClient.world.getTime()) < this.Z) {
            return true;
        }
        this.Z = l5 + 4L;
        this.N(minecraftClient, blockState, blockPos);
        this.W(minecraftClient, blockPos);
        this.u = minecraftClient.world;
        this.R.add(new o(blockPos2.toImmutable(), this.n, minecraftClient.world.getTime() + 6L));
        return true;
    }

    private void N(MinecraftClient minecraftClient, BlockState blockState, BlockPos blockPos) {
        float f2;
        if (minecraftClient.world == null || minecraftClient.player == null) {
            return;
        }
        NoteBlockInstrument noteBlockInstrument = blockState.get(NoteBlock.INSTRUMENT);
        int n2 = blockState.get(NoteBlock.NOTE);
        if (noteBlockInstrument.canBePitched()) {
            minecraftClient.world.addParticleClient(ParticleTypes.field_11224, (double)blockPos.getX() + 0.5, (double)blockPos.getY() + 1.2, (double)blockPos.getZ() + 0.5, (double)n2 / 24.0, 0.0, 0.0);
            f2 = NoteBlock.getNotePitch(n2);
        } else {
            f2 = 1.0f;
        }
        if (!noteBlockInstrument.hasCustomSound()) {
            RegistryEntry<SoundEvent> registryEntry = noteBlockInstrument.getSound();
            minecraftClient.world.playSound(minecraftClient.player, blockPos, registryEntry.comp_349(), SoundCategory.field_15247, 3.0f, f2);
        }
    }

    private void W(MinecraftClient minecraftClient, BlockPos blockPos) {
        this.z(minecraftClient);
        BlockPos blockPos2 = blockPos.method_10074();
        BlockState blockState = minecraftClient.world.getBlockState(blockPos2);
        if (!(blockState.getBlock() instanceof ObserverBlock) || blockState.get(ObserverBlock.FACING) != Direction.field_11036) {
            return;
        }
        this.A = minecraftClient.world;
        this.F.put(blockPos2, blockState);
        ArrayDeque<BlockPos> arrayDeque = new ArrayDeque<BlockPos>();
        BlockPos blockPos3 = blockPos2.method_10074();
        arrayDeque.add(blockPos3);
        for (Direction DirectionArray : Direction.values()) {
            arrayDeque.add(blockPos3.method_10093(DirectionArray));
        }
        while (!arrayDeque.isEmpty() && this.F.size() < 32) {
            BlockState blockState2;
            BlockState blockState3;
            BlockPos blockPos4 = (BlockPos)arrayDeque.removeFirst();
            if (this.F.containsKey(blockPos4)) continue;
            if (m8.W(blockPos4, blockPos2) > 256.0 || (blockState3 = m8.X(blockState2 = minecraftClient.world.getBlockState(blockPos4))) == null) continue;
            this.F.put(blockPos4, blockState2);
            for (Direction direction : Direction.values()) {
                arrayDeque.add(blockPos4.method_10093(direction));
            }
        }
        for (Map.Entry entry : this.F.entrySet()) {
            BlockState blockState4 = ((BlockState)entry.getValue()).getBlock() instanceof ObserverBlock ? (BlockState)((BlockState)entry.getValue()).with(Properties.POWERED, true) : m8.X((BlockState)entry.getValue());
            minecraftClient.world.setBlockState((BlockPos)entry.getKey(), blockState4, 2);
        }
        this.O = minecraftClient.world.getTime() + 4L;
    }

    static BlockState X(BlockState blockState) {
        if (blockState.getBlock() instanceof RedstoneWireBlock) {
            return (BlockState)blockState.with(RedstoneWireBlock.POWER, 15);
        }
        if (blockState.getBlock() instanceof RepeaterBlock) {
            return (BlockState)blockState.with(Properties.POWERED, true);
        }
        if (blockState.getBlock() instanceof RedstoneLampBlock) {
            return (BlockState)blockState.with(Properties.LIT, true);
        }
        return null;
    }

    private void z(MinecraftClient minecraftClient) {
        if (minecraftClient != null && minecraftClient.world != null && minecraftClient.world == this.A) {
            for (Map.Entry<BlockPos, BlockState> entry : this.F.entrySet()) {
                BlockState blockState = entry.getValue().getBlock() instanceof ObserverBlock ? (BlockState)entry.getValue().with(Properties.POWERED, true) : m8.X(entry.getValue());
                if (blockState == null || !minecraftClient.world.getBlockState(entry.getKey()).equals(blockState)) continue;
                minecraftClient.world.setBlockState(entry.getKey(), entry.getValue(), 2);
            }
        }
        this.F.clear();
        this.A = null;
        this.O = -1L;
    }

    private static Box g(Vec3d vec3d) {
        return new Box(vec3d.x - 64.0, vec3d.y - 64.0, vec3d.z - 64.0, vec3d.x + 64.0, vec3d.y + 64.0, vec3d.z + 64.0);
    }

    private Vec3d Z(ItemFrameEntity itemFrameEntity) {
        Box box = itemFrameEntity.getBoundingBox();
        double d2 = 0.2;
        double d3 = Math.max(0.0, box.getLengthX() - 2.0 * d2);
        double d4 = Math.max(0.0, box.getLengthY() - 2.0 * d2);
        double d5 = Math.max(0.0, box.getLengthZ() - 2.0 * d2);
        return new Vec3d(box.minX + d2 + this.c.nextDouble() * d3, box.minY + d2 + this.c.nextDouble() * d4, box.minZ + d2 + this.c.nextDouble() * d5);
    }

    public void tick(MinecraftClient minecraftClient) {
        long l5;
        long l9;
        com.blacklist.loader.features.donut.o.tick(minecraftClient);
        if (this.u != minecraftClient.world) {
            this.reset();
            this.u = minecraftClient.world;
        }
        if (minecraftClient.world == null) {
            return;
        }
        if (this.O >= 0L && minecraftClient.world.getTime() >= this.O) {
            this.z(minecraftClient);
        }
        if (!this.W) {
            this.b = false;
            this.t(minecraftClient);
        }
        Iterator<o> iterator = this.R.iterator();
        while (iterator.hasNext()) {
            o o2 = iterator.next();
            if (minecraftClient.world.getTime() < o2.w()) continue;
            iterator.remove();
            this.d(minecraftClient, o2.U(), o2.g());
        }
        if (!this.o.isEmpty() && (l9 = (l5 = minecraftClient.world.getTime()) - this.J) > 0L) {
            this.J = l5;
            for (long i2 = 0L; i2 < l9 && !this.o.isEmpty(); ++i2) {
                this.w(minecraftClient);
            }
        }
    }

    private void w(MinecraftClient minecraftClient) {
        Iterator<d> iterator = this.o.iterator();
        while (iterator.hasNext()) {
            d d2 = iterator.next();
            if (d2.P == null) {
                this.f(minecraftClient, d2);
                iterator.remove();
                continue;
            }
            if (d2.m > 0) {
                if (d2.B >= (double)d2.m) {
                    d2.Y = d2.Z;
                    d2.P.discard();
                    d2.P = null;
                    iterator.remove();
                    this.f(minecraftClient, d2);
                    continue;
                }
                Vec3d vec3d = d2.Z;
                d2.B = m8.o(d2.B, d2.m);
                int n2 = Math.min((int)d2.B, d2.m - 1);
                double d3 = d2.B - (double)n2;
                double[] dArray = n2 == 0 ? new double[3] : d2.I[n2 - 1];
                double[] dArray2 = d2.I[n2];
                d2.Z = new Vec3d(d2.e.x + dArray[0] + (dArray2[0] - dArray[0]) * d3, d2.e.y + dArray[1] + (dArray2[1] - dArray[1]) * d3, d2.e.z + dArray[2] + (dArray2[2] - dArray[2]) * d3);
                d2.y = d2.Z.x - vec3d.x;
                d2.i = d2.Z.y - vec3d.y;
                d2.F = d2.Z.z - vec3d.z;
                double d4 = Math.sqrt(d2.y * d2.y + d2.F * d2.F);
                float f2 = (float)Math.toDegrees(Math.atan2(d2.y, d2.F));
                float f3 = (float)Math.toDegrees(Math.atan2(d2.i, Math.max(d4, 1.0E-4)));
                d2.T = m8.Q(d2.T, f2);
                d2.u = m8.Q(d2.u, f3);
                d2.P.setYaw(d2.T);
                d2.P.setPitch(d2.u);
                d2.P.setPosition(d2.Z.x, d2.Z.y, d2.Z.z);
                ++d2.L;
                boolean bl = d2.B >= (double)d2.m || d2.Q != null && m8.A(vec3d, d2.Z, d2.Q) <= 0.5;
                if (!bl) continue;
                d2.Y = d2.Z;
                d2.P.discard();
                d2.P = null;
                iterator.remove();
                this.f(minecraftClient, d2);
                continue;
            }
            ++d2.L;
            d2.y *= 0.99;
            d2.i = d2.i * 0.99 - 0.05;
            d2.F *= 0.99;
            d2.Z = d2.Z.add(d2.y, d2.i, d2.F);
            double d5 = Math.sqrt(d2.y * d2.y + d2.F * d2.F);
            d2.P.setYaw((float)Math.toDegrees(Math.atan2(d2.y, d2.F)));
            d2.P.setPitch((float)Math.toDegrees(Math.atan2(d2.i, Math.max(d5, 1.0E-4))));
            d2.P.setPosition(d2.Z.x, d2.Z.y, d2.Z.z);
            if (d2.L < 120 && (d2.Q == null || !(m8.A(d2.Z.subtract(d2.y, d2.i, d2.F), d2.Z, d2.Q) <= 0.5))) continue;
            d2.Y = new Vec3d(d2.Z.x, d2.Z.y, d2.Z.z);
            d2.P.discard();
            d2.P = null;
            iterator.remove();
            this.f(minecraftClient, d2);
        }
    }

    static double o(double d2, int n2) {
        return Math.min(d2 + 0.85, (double)n2);
    }

    private void b(MinecraftClient minecraftClient, BlockPos blockPos) {
        this.d(minecraftClient, blockPos, this.n);
    }

    /*
     * WARNING - void declaration
     * Enabled aggressive block sorting
     */
    private void d(MinecraftClient minecraftClient, BlockPos blockPos, l l5) {
        int n2;
        Object object;
        Object object2;
        Object object3;
        boolean bl;
        Vec3d vec3d;
        ArrayList<Object> arrayList;
        ArrayList<Object> arrayList2;
        block16: {
            this.u = minecraftClient.world;
            arrayList2 = new ArrayList<Object>();
            arrayList = new ArrayList<Object>();
            vec3d = new Vec3d((double)blockPos.getX() + 0.5, (double)blockPos.getY() + 0.5, (double)blockPos.getZ() + 0.5);
            Box box = m8.g(vec3d);
            lt lt2 = lt.J();
            bl = lt2.hasXMap();
            CardEventLog.debug((String)("Arrow beginShot: dispenser " + String.valueOf(blockPos) + ", target " + l5.B + ", xMapSet=" + bl + ", xMapId=" + lt2.B() + ", serverKey=" + lt2.L()));
            if (minecraftClient.world == null) break block16;
            object3 = minecraftClient.world.getEntitiesByClass(ItemFrameEntity.class, box, itemFrameEntity -> !itemFrameEntity.isRemoved() && m8.p(itemFrameEntity)).iterator();
            while (object3.hasNext()) {
                String var13_14;
                boolean bl2;
                block15: {
                    boolean bl3;
                    block17: {
                        object2 = (ItemFrameEntity)object3.next();
                        if (((Entity)object2).squaredDistanceTo(vec3d) > 4096.0) continue;
                        if (!bl) break block17;
                        if (m8.S((ItemFrameEntity)object2)) {
                            bl2 = false;
                            var13_14 = "xMap";
                            break block15;
                        } else if (m8.r((ItemFrameEntity)object2)) {
                            bl2 = true;
                            var13_14 = "item";
                            break block15;
                        } else {
                            CardEventLog.debug((String)("Arrow frame " + String.valueOf(((Entity)object2).getBlockPos()) + " skipped (empty)"));
                            continue;
                        }
                    }
                    bl2 = bl3 = m8.r((ItemFrameEntity)object2);
                    var13_14 = "filled=" + bl3;
                }
                CardEventLog.debug((String)("Arrow frame " + String.valueOf(((Entity)object2).getBlockPos()) + " id=" + ((Entity)object2).getId() + " dist=" + String.format("%.1f", Math.sqrt(((Entity)object2).squaredDistanceTo(vec3d))) + " " + (String)var13_14 + " -> " + (bl2 ? "WIN" : "LOSE")));
                if (bl2) {
                    arrayList2.add(object2);
                    continue;
                }
                arrayList.add(object2);
            }
        }
        Object object4 = object3 = l5 == com.blacklist.loader.features.donut.m8.l.t ? arrayList2 : arrayList;
        if (object3.isEmpty()) {
            CardEventLog.game((String)"Arrow Game", (String)("No " + l5.B + " frames found near the dispenser (" + arrayList2.size() + (bl ? " item" : " filled") + ", " + arrayList.size() + (bl ? " x-map" : " empty") + ")"));
            return;
        }
        object2 = new ArrayList();
        for (d d2 : this.o) {
            object2.add(d2.w);
        }
        ArrayList arrayList3 = new ArrayList();
        Iterator iterator = object3.iterator();
        while (iterator.hasNext()) {
            ItemFrameEntity itemFrameEntity2 = (ItemFrameEntity)iterator.next();
            if (object2.contains(itemFrameEntity2.getId())) {
                CardEventLog.debug((String)("Arrow frame " + itemFrameEntity2.getId() + " already targeted, not re-firing"));
                continue;
            }
            arrayList3.add(itemFrameEntity2);
        }
        if (arrayList3.isEmpty()) {
            CardEventLog.game((String)"Arrow Game", (String)("Every reachable " + l5.B + " frame already has an arrow in flight; skipping this flick"));
            return;
        }
        object3 = arrayList3;
        boolean bl4 = false;
        if (minecraftClient.world != null) {
            double d3 = 64.0;
            object = new Box(vec3d.x - d3, vec3d.y - d3, vec3d.z - d3, vec3d.x + d3, vec3d.y + d3, vec3d.z + d3);
            n2 = minecraftClient.world.getEntitiesByClass(ItemFrameEntity.class, (Box)object, itemFrameEntity -> !itemFrameEntity.isRemoved() && m8.p(itemFrameEntity)).size();
        }
        CardEventLog.game((String)"Arrow Game", (String)("Scan found " + arrayList2.size() + (bl ? " item" : " filled") + " and " + arrayList.size() + (bl ? " x-map" : " empty") + " frames in range (" + (arrayList2.size() + arrayList.size()) + " total; " + n2 + " item frames within 64 blocks); target is " + l5.B));
        Vec3d vec3d2 = m8.G(minecraftClient.world, blockPos);
        ItemFrameEntity itemFrameEntity3 = (ItemFrameEntity)object3.get(this.c.nextInt(object3.size()));
        object = new d();
        ((d)object).w = itemFrameEntity3.getId();
        ((d)object).Z = vec3d2;
        ((d)object).Q = this.Z(itemFrameEntity3);
        ((d)object).e = ((d)object).Z;
        if (minecraftClient.world != null) {
            ((d)object).P = EntityType.field_6122.create(minecraftClient.world, SpawnReason.field_16462);
            if (((d)object).P != null) {
                ((d)object).P.setId(this.w--);
                ((d)object).P.setNoGravity(true);
                ((d)object).P.setNoClip(true);
                ((d)object).P.setPosition(((d)object).Z.x, ((d)object).Z.y, ((d)object).Z.z);
                this.G((d)object);
                minecraftClient.world.addEntity(((d)object).P);
            }
            minecraftClient.world.playSound(null, ((d)object).Z.x, ((d)object).Z.y, ((d)object).Z.z, SoundEvents.field_14600, SoundCategory.field_15254, 1.0f, 0.4f + this.c.nextFloat() * 1.2f);
        }
        this.o.add((d)object);
        this.H(minecraftClient, blockPos);
        if (minecraftClient.world != null) {
            this.J = minecraftClient.world.getTime();
        }
        CardEventLog.game((String)"Arrow Game", (String)("Firing at " + l5.B + " frame " + ((d)object).w));
    }

    private void G(d d2) {
        double d3;
        if (d2.Q == null) {
            return;
        }
        d2.e = d2.Z;
        d2.a = d3 = 11.7 + this.c.nextDouble() * 0.8000000000000007;
        if (this.n(d2)) {
            d2.B = 0.0;
            this.K(d2, d2.O[0][0], d2.O[0][1], d2.O[0][2]);
            CardEventLog.debug((String)("Arrow trajectory targetCrest=" + String.format("%.1f", d2.a) + " speed=" + String.format("%.2f", d2.h) + " pitch=" + String.format("%.1f", d2.q) + "deg crest=" + String.format("%.1f", d2.N) + " ticks=" + d2.m + " to " + String.valueOf(d2.Q)));
        } else {
            Vec3d vec3d = d2.Q.subtract(d2.Z).normalize();
            d2.y = vec3d.x * 1.1;
            d2.i = vec3d.y * 1.1;
            d2.F = vec3d.z * 1.1;
            this.K(d2, d2.y, d2.i, d2.F);
            CardEventLog.debug((String)("Arrow trajectory FAILED -> straight shot from " + String.valueOf(d2.Z) + " to " + String.valueOf(d2.Q)));
        }
    }

    private void K(d d2, double d3, double d4, double d5) {
        double d6 = Math.sqrt(d3 * d3 + d5 * d5);
        float f2 = (float)Math.toDegrees(Math.atan2(d3, d5));
        float f3 = (float)Math.toDegrees(Math.atan2(d4, d6));
        d2.T = f2;
        d2.u = f3;
        if (d2.P != null) {
            d2.P.setYaw(f2);
            d2.P.setPitch(f3);
            d2.P.lastYaw = f2;
            d2.P.lastPitch = f3;
        }
    }

    private boolean n(d d2) {
        double d3 = d2.Q.x - d2.Z.x;
        double d4 = d2.Q.y - d2.Z.y;
        double d5 = d2.Q.z - d2.Z.z;
        double d6 = Math.sqrt(d3 * d3 + d5 * d5);
        if (d6 < 0.001) {
            return false;
        }
        p.t t2 = com.blacklist.loader.features.donut.m8.p.a(d3, d4, d5, d2.a);
        if (t2 == null) {
            return false;
        }
        d2.I = t2.A;
        d2.O = t2.j;
        d2.m = t2.Y;
        d2.q = t2.x;
        d2.h = t2.M;
        d2.C = 0.0;
        d2.N = t2.k;
        d2.b = t2.Y;
        d2.y = t2.L;
        d2.i = t2.h;
        d2.F = t2.d;
        return true;
    }

    private static double A(Vec3d vec3d, Vec3d vec3d2, Vec3d vec3d3) {
        Vec3d vec3d4 = vec3d2.subtract(vec3d);
        Vec3d vec3d5 = vec3d3.subtract(vec3d);
        double d2 = vec3d4.dotProduct(vec3d4);
        double d3 = d2 > 1.0E-9 ? vec3d5.dotProduct(vec3d4) / d2 : 0.0;
        d3 = Math.max(0.0, Math.min(1.0, d3));
        return vec3d3.distanceTo(vec3d.add(vec3d4.multiply(d3)));
    }

    private static float Q(float f2, float f3) {
        float f4 = ((f3 - f2) % 360.0f + 540.0f) % 360.0f - 180.0f;
        return f2 + f4 * 0.2f;
    }

    private void f(MinecraftClient minecraftClient, d d2) {
        ItemFrameEntity itemFrameEntity;
        Entity entity;
        if (minecraftClient == null || minecraftClient.world == null) {
            return;
        }
        Vec3d vec3d = d2.Y != null ? d2.Y : d2.Z;
        Entity entity2 = minecraftClient.world.getEntityById(d2.w);
        Entity entity3 = entity = entity2 instanceof ItemFrameEntity && !(itemFrameEntity = (ItemFrameEntity)entity2).isRemoved() ? itemFrameEntity : null;
        if (entity == null) {
            CardEventLog.game((String)"Arrow Game", (String)"Arrow target unloaded before impact; no visual item dropped");
            return;
        }
        CardEventLog.debug((String)("Arrow landing target: id=" + entity.getId() + " at " + String.valueOf(entity.getBlockPos()) + " (arrow landed at " + String.format("%.1f,%.1f,%.1f", vec3d.x, vec3d.y, vec3d.z) + ")"));
        this.B(minecraftClient, (ItemFrameEntity)entity, vec3d);
        com.blacklist.loader.features.donut.o.B(minecraftClient, (ItemFrameEntity)entity);
        CardEventLog.game((String)"Arrow Game", (String)("Visual hit: item popped from frame " + entity.getId()));
    }

    private void B(MinecraftClient minecraftClient, ItemFrameEntity itemFrameEntity, Vec3d vec3d) {
        Vec3d vec3d2;
        if (minecraftClient == null || minecraftClient.world == null || itemFrameEntity == null) {
            return;
        }
        Vec3d vec3d3 = vec3d2 = vec3d != null ? vec3d : itemFrameEntity.getBoundingBox().getCenter();
        if (minecraftClient.getSoundManager() != null) {
            minecraftClient.getSoundManager().play(new PositionedSoundInstance(SoundEvents.field_15151.id(), SoundCategory.field_15254, 2.0f, 0.8f + this.c.nextFloat() * 0.4f, Random.create(), false, 0, SoundInstance$AttenuationType.field_5478, vec3d2.x, vec3d2.y, vec3d2.z, false));
        }
    }

    private boolean g(ItemFrameEntity itemFrameEntity) {
        if (itemFrameEntity == null) {
            return false;
        }
        if (lt.J().hasXMap()) {
            return this.n == com.blacklist.loader.features.donut.m8.l.t ? m8.F(itemFrameEntity) : m8.S(itemFrameEntity);
        }
        boolean bl = m8.r(itemFrameEntity);
        return this.n == com.blacklist.loader.features.donut.m8.l.t ? bl : !bl;
    }

    private void I(MinecraftClient minecraftClient, BlockPos blockPos, BlockState blockState) {
        boolean bl;
        this.D = blockPos.toImmutable();
        if (this.j == null) {
            this.j = blockState;
        }
        boolean bl2 = bl = blockState.get(Properties.POWERED) == false;
        if (minecraftClient.world != null) {
            minecraftClient.world.setBlockState(blockPos, (BlockState)blockState.with(Properties.POWERED, bl));
        }
        if (minecraftClient.player != null) {
            minecraftClient.player.playSound(SoundEvents.field_14962, 0.3f, bl ? 0.6f : 0.5f);
        }
    }

    private void t(MinecraftClient minecraftClient) {
        if (minecraftClient == null || minecraftClient.world == null || this.D == null) {
            return;
        }
        if (this.j != null) {
            minecraftClient.world.setBlockState(this.D, this.j);
        }
        this.D = null;
        this.j = null;
    }

    public void reset() {
        this.b = false;
        this.z(MinecraftClient.getInstance());
        for (d d2 : this.o) {
            if (d2.P == null) continue;
            d2.P.discard();
        }
        this.o.clear();
        this.R.clear();
        this.Z = -1L;
        this.J = -1L;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.t(minecraftClient);
    }

    public void H(MinecraftClient minecraftClient, BlockPos blockPos) {
        int n2;
        if (minecraftClient == null || minecraftClient.world == null || blockPos == null) {
            return;
        }
        String string = mp.c().m(minecraftClient, blockPos);
        int[] nArray = this.Y.get(string);
        if (nArray == null) {
            this.P.merge(string, 1, Integer::sum);
            return;
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (n2 = 0; n2 < nArray.length; ++n2) {
            if (nArray[n2] <= 0) continue;
            arrayList.add(n2);
        }
        if (arrayList.isEmpty()) {
            return;
        }
        n2 = (Integer)arrayList.get(this.c.nextInt(arrayList.size()));
        nArray[n2] = Math.max(0, nArray[n2] - 1);
    }

    public void T(MinecraftClient minecraftClient, Generic3x3ContainerScreenHandler generic3x3ContainerScreenHandler) {
        int n2;
        Object object;
        Object object22;
        if (minecraftClient == null || minecraftClient.world == null || generic3x3ContainerScreenHandler == null) {
            return;
        }
        this.t = 0;
        this.r = 0;
        int[] nArray = new int[9];
        boolean bl = false;
        for (Object object22 : generic3x3ContainerScreenHandler.slots) {
            if (((Slot)object22).inventory instanceof PlayerInventory || ((Slot)object22).getIndex() < 0 || ((Slot)object22).getIndex() > 8 || !((Slot)object22).hasStack() || !m8.c((ItemStack)(object = ((Slot)object22).getStack()))) continue;
            nArray[((Slot)object22).getIndex()] = ((ItemStack)object).getCount();
            bl = true;
        }
        if (!bl) {
            return;
        }
        String string = mp.c().d();
        if (string == null) {
            return;
        }
        object22 = this.d.get(string);
        this.d.put(string, nArray);
        object = this.Y.get(string);
        if (object == null) {
            object = (int[])nArray.clone();
            this.Y.put(string, (int[])object);
        }
        for (int i2 = 0; i2 < ((Object)object).length; ++i2) {
            object[i2] = nArray[i2] == 0 ? (Object)false : (object22 == null || object22[i2] == false ? (Object)nArray[i2] : (Object)Math.min((int)object[i2], nArray[i2]));
        }
        Integer n3 = this.P.remove(string);
        int n4 = n2 = n3 == null ? 0 : n3;
        while (n2 > 0) {
            int n5;
            ArrayList<Integer> arrayList = new ArrayList<Integer>();
            for (n5 = 0; n5 < ((Object)object).length; ++n5) {
                if (object[n5] <= 0) continue;
                arrayList.add(n5);
            }
            if (arrayList.isEmpty()) break;
            n5 = (Integer)arrayList.get(this.c.nextInt(arrayList.size()));
            object[n5] = Math.max(0, (int)(object[n5] - true));
            --n2;
        }
    }

    public void n(String string, int n2, ItemStack itemStack) {
        int n3;
        if (string == null) {
            return;
        }
        this.H = null;
        this.i = null;
        int n4 = n3 = m8.c(itemStack) ? itemStack.getCount() : 0;
        if (n2 >= 0 && n2 <= 8) {
            int[] nArray = this.d.get(string);
            int[] nArray2 = this.Y.get(string);
            if (nArray == null || nArray2 == null) {
                return;
            }
            int n5 = nArray[n2];
            int n6 = nArray2[n2];
            int n7 = this.X(n5, n6, n3);
            nArray[n2] = n3;
            nArray2[n2] = n7;
        } else if (n2 >= 9 && n2 <= 44) {
            int n8;
            int n9 = n8 = n2 >= 36 ? n2 - 36 : n2;
            if (n8 < 0 || n8 >= 36) {
                return;
            }
            int n10 = this.V[n8];
            int n11 = this.M[n8];
            int n12 = this.X(n10, n11, n3);
            this.V[n8] = n3;
            this.M[n8] = n12;
        }
    }

    public void E(int n2, ItemStack itemStack) {
        if (n2 < 0 || n2 >= 36) {
            return;
        }
        this.H = null;
        this.i = null;
        if (this.M[n2] == 0 && this.V[n2] == 0 && this.t == 0) {
            return;
        }
        int n3 = m8.c(itemStack) ? itemStack.getCount() : 0;
        int n4 = this.V[n2];
        int n5 = this.M[n2];
        this.V[n2] = n3;
        this.M[n2] = this.X(n4, n5, n3);
    }

    private int X(int n2, int n3, int n4) {
        if (n4 <= 0) {
            if (n2 > 0 && n3 > 0) {
                this.t += n2;
                this.r += Math.max(0, n2 - n3);
            }
            return 0;
        }
        if (n2 == n4) {
            return Math.min(n3, n4);
        }
        if (n4 > n2) {
            int n5;
            int n6 = n5 = n4 - n2;
            if (this.t > 0) {
                int n7 = Math.min(n5, this.t);
                int n8 = Math.round((long)this.r * (long)n7 / (long)Math.max(1, this.t));
                n6 = n5 - n8;
                this.t -= n7;
                this.r = Math.max(0, this.r - n8);
            }
            return Math.min(n3 + Math.max(0, n6), n4);
        }
        int n9 = n2 - n4;
        int n10 = Math.round((long)n3 * (long)n9 / (long)Math.max(1, n2));
        this.t += n9;
        this.r += Math.max(0, n9 - Math.min(n10, n9));
        return Math.max(0, n3 - n10);
    }

    public ItemStack v(MinecraftClient minecraftClient, int n2, ItemStack itemStack) {
        if (minecraftClient == null || minecraftClient.world == null || itemStack == null || itemStack.isEmpty()) {
            return null;
        }
        if (n2 < 0 || n2 > 8) {
            return null;
        }
        mp mp2 = mp.c();
        String string = mp2.d();
        if (string == null) {
            return null;
        }
        int[] nArray = this.Y.get(string);
        if (nArray == null) {
            return null;
        }
        int n3 = Math.min(nArray[n2], itemStack.getCount());
        if (n3 == itemStack.getCount()) {
            return null;
        }
        if (n3 <= 0) {
            return ItemStack.EMPTY;
        }
        return itemStack.copyWithCount(n3);
    }

    public ItemStack v(int n2, ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty() || !m8.c(itemStack)) {
            return null;
        }
        if (n2 < 0 || n2 >= 36) {
            return null;
        }
        int n3 = this.M[n2];
        if (n3 <= 0 || n3 >= itemStack.getCount()) {
            return null;
        }
        return itemStack.copyWithCount(n3);
    }

    public ItemStack b(ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty() || !m8.c(itemStack)) {
            return itemStack;
        }
        if (this.i != null && !this.i.isEmpty() && this.H != null && itemStack.isOf(this.H.getItem()) && itemStack.getCount() == this.H.getCount()) {
            return this.i.copy();
        }
        if (this.t <= 0 || this.r <= 0) {
            return itemStack;
        }
        int n2 = itemStack.getCount() - this.r;
        if (n2 >= itemStack.getCount()) {
            return itemStack;
        }
        if (n2 <= 0) {
            return ItemStack.EMPTY;
        }
        return itemStack.copyWithCount(n2);
    }

    public void W(ItemStack itemStack, ItemStack itemStack2) {
        if (itemStack == null || itemStack.isEmpty()) {
            this.H = null;
            this.i = null;
            return;
        }
        this.H = itemStack;
        this.i = itemStack2 == null || itemStack2.isEmpty() ? itemStack : itemStack2;
    }

    public boolean n() {
        return this.W && this.n != com.blacklist.loader.features.donut.m8.l.H;
    }

    private static boolean c(ItemStack itemStack) {
        return itemStack.isOf(Items.field_8107) || itemStack.isOf(Items.field_8236) || itemStack.isOf(Items.field_8087);
    }

    private static double W(BlockPos blockPos, BlockPos blockPos2) {
        int n2 = blockPos.getX() - blockPos2.getX();
        int n3 = blockPos.getY() - blockPos2.getY();
        int n4 = blockPos.getZ() - blockPos2.getZ();
        return n2 * n2 + n3 * n3 + n4 * n4;
    }

    public static enum l {

        H("off", "Off"),
        t("win", "Win (filled frames)"),
        P("lose", "Lose (empty frames)");
        public final String B;
        public final String f;

        private l(String string2, String string3) {
            this.B = string2;
            this.f = string3;
        }

    }

    private static final class o {
        private final BlockPos d;
        private final l s;
        private final long g;

        private o(BlockPos blockPos, l l5, long l9) {
            this.d = blockPos;
            this.s = l5;
            this.g = l9;
        }




        public BlockPos U() {
            return this.d;
        }

        public l g() {
            return this.s;
        }

        public long w() {
            return this.g;
        }
    }

    private static final class d {
        Vec3d Z;
        Vec3d Q;
        Vec3d Y;
        int w;
        int L;
        float T;
        float u;
        double y;
        double i;
        double F;
        ArrowEntity P;
        double[][] I;
        double[][] O;
        int m;
        double B;
        Vec3d e;
        double a;
        double q;
        double h;
        double C;
        double N;
        int b;

        private d() {
        }
    }

    private static final class p {
        static final int u = 24;
        static final int d = 80;

        private p() {
        }

        private static double P(int n2) {
            return 0.99 * (1.0 - Math.pow(0.99, n2)) / 0.010000000000000009;
        }

        static t a(double d2, double d3, double d4, double d5) {
            double d6;
            double d7;
            double d8;
            double d9;
            double d10;
            int n2;
            double d11 = Math.sqrt(d2 * d2 + d4 * d4);
            if (d11 < 0.001) {
                return null;
            }
            int n3 = 24;
            double d12 = Double.MAX_VALUE;
            double d13 = 0.0;
            for (n2 = 24; n2 <= 80; ++n2) {
                d10 = com.blacklist.loader.features.donut.m8.p.P(n2);
                d9 = (d3 + 0.05 * ((double)n2 - d10) / 0.010000000000000009) / d10;
                d8 = 0.0;
                d7 = d9;
                double d14 = 0.0;
                for (int i2 = 0; i2 < n2; ++i2) {
                    if (!((d8 += (d7 = d7 * 0.99 - 0.05)) > d14)) continue;
                    d14 = d8;
                }
                d6 = Math.abs(d14 - d5);
                if (!(d6 < d12 - 1.0E-9) && (!(Math.abs(d6 - d12) <= 1.0E-9) || n2 <= n3)) continue;
                d12 = d6;
                n3 = n2;
                d13 = d14;
            }
            n2 = n3;
            d10 = com.blacklist.loader.features.donut.m8.p.P(n2);
            d9 = d2 / d10;
            d8 = d4 / d10;
            d7 = (d3 + 0.05 * ((double)n2 - d10) / 0.010000000000000009) / d10;
            double[][] dArrayArray = new double[n2][];
            double[][] dArrayArray2 = new double[n2][];
            d6 = 0.0;
            double d15 = 0.0;
            double d16 = 0.0;
            double d17 = d9;
            double d18 = d7;
            double d19 = d8;
            for (int i3 = 0; i3 < n2; ++i3) {
                d18 = d18 * 0.99 - 0.05;
                dArrayArray[i3] = new double[]{d6 += (d17 *= 0.99), d15 += d18, d16 += (d19 *= 0.99)};
                dArrayArray2[i3] = new double[]{d17, d18, d19};
            }
            dArrayArray[n2 - 1][0] = d2;
            dArrayArray[n2 - 1][1] = d3;
            dArrayArray[n2 - 1][2] = d4;
            double d20 = Math.toDegrees(Math.atan2(d7, Math.hypot(d9, d8)));
            double d21 = Math.sqrt(d9 * d9 + d7 * d7 + d8 * d8);
            return new t(n2, dArrayArray, dArrayArray2, d9, d7, d8, d13, d20, d21);
        }

        static final class t {
            final int Y;
            final double[][] A;
            final double[][] j;
            final double L;
            final double h;
            final double d;
            final double k;
            final double x;
            final double M;

            t(int n2, double[][] dArray, double[][] dArray2, double d2, double d3, double d4, double d5, double d6, double d7) {
                this.Y = n2;
                this.A = dArray;
                this.j = dArray2;
                this.L = d2;
                this.h = d3;
                this.d = d4;
                this.k = d5;
                this.x = d6;
                this.M = d7;
            }
        }
    }
}

