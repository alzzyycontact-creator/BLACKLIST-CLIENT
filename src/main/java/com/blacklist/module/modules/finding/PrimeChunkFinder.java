/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.util.math.ChunkPos
 *  net.minecraft.world.LightType
 *  net.minecraft.block.AbstractPressurePlateBlock
 *  net.minecraft.block.Blocks
 *  net.minecraft.block.ButtonBlock
 *  net.minecraft.block.AbstractRedstoneGateBlock
 *  net.minecraft.block.DispenserBlock
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.HopperBlock
 *  net.minecraft.util.math.Box
 *  net.minecraft.util.math.Vec3i
 *  net.minecraft.block.LeverBlock
 *  net.minecraft.block.ObserverBlock
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.block.RedstoneWireBlock
 *  net.minecraft.block.RedstoneTorchBlock
 *  net.minecraft.text.Text
 *  net.minecraft.block.PistonBlock
 *  net.minecraft.block.BlockState
 *  net.minecraft.world.chunk.ChunkNibbleArray
 *  net.minecraft.world.chunk.WorldChunk
 *  net.minecraft.util.math.ChunkSectionPos
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.network.packet.s2c.play.LightData
 */
package com.blacklist.module.modules.finding;

import com.blacklist.finding.UndergroundActivity;
import com.blacklist.gui.NotificationManager;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.LightType;
import net.minecraft.block.AbstractPressurePlateBlock;
import net.minecraft.block.Blocks;
import net.minecraft.block.ButtonBlock;
import net.minecraft.block.AbstractRedstoneGateBlock;
import net.minecraft.block.DispenserBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.HopperBlock;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3i;
import net.minecraft.block.LeverBlock;
import net.minecraft.block.ObserverBlock;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.RedstoneWireBlock;
import net.minecraft.block.RedstoneTorchBlock;
import net.minecraft.text.Text;
import net.minecraft.block.PistonBlock;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.ChunkNibbleArray;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.LightData;

public final class PrimeChunkFinder
extends Module {
    private static PrimeChunkFinder z;
    private final NumberSetting J = this.addSetting(new NumberSetting("Scan Radius", "Loaded chunk radius", 8.0, 1.0, 12.0, 1.0));
    private final BooleanSetting m = this.addSetting(new BooleanSetting("Tracers", "Draw lines to detected chunks", true));
    private final BooleanSetting C = this.addSetting(new BooleanSetting("Labels", "Show the received activity signal", true));
    private final BooleanSetting d = this.addSetting(new BooleanSetting("Notifications", "Notify once per discovered chunk", true));
    private final BooleanSetting k = this.addSetting(new BooleanSetting("Chat Alerts", "Report discovery coordinates in local chat", true));
    private final EspStyle H;
    private final UndergroundActivity c;
    private final LinkedHashMap<Long, String> b;
    private final Set<Long> u;
    private final LinkedHashMap<Long, Long> f;
    private final ArrayDeque<ChunkPos> W;
    private ClientWorld g;
    private long O;
    private long s;
    private final ArrayDeque<Long> v;

    public PrimeChunkFinder() {
        super("Prime Chunk Finder", "Finds light and redstone activity underground", Category.RENDER, -1);
        PrimeChunkFinder primeChunkFinder = this;
        this.H = new EspStyle(setting -> primeChunkFinder.addSetting(setting));
        this.c = new UndergroundActivity();
        this.b = new LinkedHashMap();
        this.u = new HashSet<Long>();
        this.f = new LinkedHashMap();
        this.W = new ArrayDeque();
        this.s = -20L;
        this.v = new ArrayDeque();
        z = this;
        this.J.onChange(d -> {
            if (this.g != null) {
                this.I(PrimeChunkFinder.getMc().world);
            }
        });
        this.k.visibleWhen(this.d::getValue);
        this.d.onChange(bl -> this.v.clear());
        ClientChunkEvents.CHUNK_UNLOAD.register((clientWorld, worldChunk) -> {
            if (clientWorld != this.g) {
                return;
            }
            long l = worldChunk.getPos().toLong();
            this.c.unload(l);
            this.b.remove(l);
            this.u.remove(l);
            this.v.remove(l);
        });
        WorldRenderEvents.END_MAIN.register(worldRenderContext -> this.v());
    }

    private void I(ClientWorld clientWorld) {
        this.c.clear();
        this.b.clear();
        this.u.clear();
        this.f.clear();
        this.W.clear();
        this.v.clear();
        this.g = clientWorld;
        this.O = 0L;
        this.s = -20L;
        NotificationManager.getInstance().dismiss(this.getName());
        if (clientWorld != null && PrimeChunkFinder.getMc().player != null) {
            ChunkPos chunkPos = PrimeChunkFinder.mc.player.getChunkPos();
            int n = ((Double)this.J.getValue()).intValue();
            ArrayList<ChunkPos> arrayList = new ArrayList<ChunkPos>();
            for (int i = -n; i <= n; ++i) {
                for (int j = -n; j <= n; ++j) {
                    arrayList.add(new ChunkPos(chunkPos.x + i, chunkPos.z + j));
                }
            }
            arrayList.sort(Comparator.comparingLong(bitSet -> (long)(bitSet.x - chunkPos.x) * (long)(bitSet.x - chunkPos.x) + (long)(bitSet.z - chunkPos.z) * (long)(bitSet.z - chunkPos.z)));
            this.W.addAll(arrayList);
        }
    }

    @Override
    public void onEnable() {
        this.I(PrimeChunkFinder.getMc().world);
        BlacklistLog.info("BaseFinding", "Prime Chunk Finder active: received light/redstone changes below Y0, loaded radius {}, initial light is baseline", this.J.getValue());
    }

    @Override
    public void onDisable() {
        BlacklistLog.debug("BaseFinding", "Prime Chunk Finder cleanup: {} light histories, {} findings", this.c.tracked(), this.b.size());
        this.I(null);
    }

    private boolean n(int n, int n2) {
        if (this.g == null || PrimeChunkFinder.mc.player == null) {
            return false;
        }
        ChunkPos chunkPos = PrimeChunkFinder.mc.player.getChunkPos();
        int n3 = ((Double)this.J.getValue()).intValue();
        return Math.abs((long)n - (long)chunkPos.x) <= (long)n3 && Math.abs((long)n2 - (long)chunkPos.z) <= (long)n3 && this.g.getChunkManager().getWorldChunk(n, n2) != null;
    }

    public static void capture(ClientWorld clientWorld, int n, int n2, LightData lightData, boolean bl) {
        PrimeChunkFinder primeChunkFinder = z;
        if (primeChunkFinder == null || !primeChunkFinder.isRuntimeActive() || clientWorld == null || clientWorld != PrimeChunkFinder.getMc().world || !mc.isOnThread() || PrimeChunkFinder.mc.player == null) {
            return;
        }
        if (primeChunkFinder.g != clientWorld) {
            primeChunkFinder.I(clientWorld);
        }
        if (!primeChunkFinder.n(n, n2)) {
            return;
        }
        try {
            primeChunkFinder.c.ingest(n, n2, clientWorld.getChunkManager().getLightingProvider().getBottomY(), lightData.getInitedBlock(), lightData.getUninitedBlock(), lightData.getBlockNibbles(), bl);
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once("BaseFinding", "Prime light capture failed; later received packets can recover", runtimeException);
        }
    }

    public static boolean redstone(BlockState blockState) {
        return blockState.getBlock() instanceof RedstoneWireBlock || blockState.getBlock() instanceof AbstractRedstoneGateBlock || blockState.getBlock() instanceof PistonBlock || blockState.getBlock() instanceof ObserverBlock || blockState.getBlock() instanceof LeverBlock || blockState.getBlock() instanceof ButtonBlock || blockState.getBlock() instanceof AbstractPressurePlateBlock || blockState.getBlock() instanceof HopperBlock || blockState.getBlock() instanceof DispenserBlock || blockState.getBlock() instanceof RedstoneTorchBlock || blockState.isOf(Blocks.REDSTONE_LAMP) || blockState.isOf(Blocks.TRIPWIRE) || blockState.isOf(Blocks.TRIPWIRE_HOOK);
    }

    public static void blockUpdate(ClientWorld clientWorld, BlockPos blockPos, BlockState blockState) {
        PrimeChunkFinder primeChunkFinder = z;
        if (!(primeChunkFinder != null && primeChunkFinder.isRuntimeActive() && primeChunkFinder.g == clientWorld && clientWorld == PrimeChunkFinder.getMc().world && mc.isOnThread() && blockPos.getY() < 0 && primeChunkFinder.n(blockPos.getX() >> 4, blockPos.getZ() >> 4))) {
            return;
        }
        BlockState blockState2 = clientWorld.getBlockState(blockPos);
        if (blockState2.equals((Object)blockState)) {
            return;
        }
        if (blockState2.getLuminance() > blockState.getLuminance()) {
            primeChunkFinder.f.put(blockPos.asLong(), primeChunkFinder.O + 100L);
            while (primeChunkFinder.f.size() > 256) {
                primeChunkFinder.f.remove(primeChunkFinder.f.keySet().iterator().next());
            }
        }
        if (PrimeChunkFinder.redstone(blockState2) || PrimeChunkFinder.redstone(blockState)) {
            primeChunkFinder.S(blockPos, "Redstone activity");
        }
    }

    private boolean F(long l) {
        return this.u.contains(l) || PrimeChunkFinder.mc.player != null && PrimeChunkFinder.mc.player.getChunkPos().toLong() == l;
    }

    private void S(BlockPos blockPos, String string) {
        long l = ChunkPos.toLong((int)(blockPos.getX() >> 4), (int)(blockPos.getZ() >> 4));
        if (this.F(l) || this.b.containsKey(l)) {
            return;
        }
        this.b.put(l, string);
        while (this.b.size() > 256) {
            long l2 = this.b.keySet().iterator().next();
            this.b.remove(l2);
            this.v.remove(l2);
        }
        BlacklistLog.debug("BaseFinding", "Prime discovery: chunk [{}, {}], {}", blockPos.getX() >> 4, blockPos.getZ() >> 4, string);
        if (((Boolean)this.d.getValue()).booleanValue()) {
            this.v.add(l);
        }
    }

    private BlockState Z(BlockPos blockPos) {
        WorldChunk worldChunk = this.g.getChunkManager().getWorldChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        return worldChunk == null ? Blocks.AIR.getDefaultState() : worldChunk.getBlockState(blockPos);
    }

    private boolean K(UndergroundActivity.Change change) {
        int n = Math.max(change.before(), change.after());
        BlockPos blockPos = change.pos();
        int n2 = Math.max(5, 15 - n);
        for (int i = -n2; i <= n2; ++i) {
            for (int j = -n2 + Math.abs(i); j <= n2 - Math.abs(i); ++j) {
                int n3 = n2 - Math.abs(i) - Math.abs(j);
                for (int k = -n3; k <= n3; ++k) {
                    int n4 = Math.abs(i) + Math.abs(j) + Math.abs(k);
                    BlockState blockState = this.Z(blockPos.add(i, j, k));
                    if (blockState.getLuminance() >= n + n4) {
                        return true;
                    }
                    if (n <= 5 && n4 <= 5 && (blockState.isOf(Blocks.AMETHYST_BLOCK) || blockState.isOf(Blocks.BUDDING_AMETHYST) || blockState.isOf(Blocks.AMETHYST_CLUSTER) || blockState.isOf(Blocks.SMALL_AMETHYST_BUD) || blockState.isOf(Blocks.MEDIUM_AMETHYST_BUD) || blockState.isOf(Blocks.LARGE_AMETHYST_BUD))) {
                        return true;
                    }
                    if (n > 9 || n4 > 9 - n || !blockState.isOf(Blocks.REDSTONE_ORE) && !blockState.isOf(Blocks.DEEPSLATE_REDSTONE_ORE)) continue;
                    return true;
                }
            }
        }
        for (Map.Entry<Long, Long> entry : this.f.entrySet()) {
            if (blockPos.getManhattanDistance((Vec3i)BlockPos.fromLong((long)entry.getKey())) > 15 - n) continue;
            return true;
        }
        return false;
    }

    @Override
    public void onTick() {
        long l2;
        Object object;
        Object object2;
        if (!this.isInGame()) {
            return;
        }
        if (this.g != PrimeChunkFinder.mc.world) {
            this.I(PrimeChunkFinder.mc.world);
        }
        ++this.O;
        ChunkPos chunkPos = PrimeChunkFinder.mc.player.getChunkPos();
        if (PrimeChunkFinder.mc.player.getY() < 0.0) {
            this.u.add(chunkPos.toLong());
            this.b.remove(chunkPos.toLong());
            this.v.remove(chunkPos.toLong());
        }
        if (this.O % 20L == 0L) {
            this.c.prune(l -> {
                ChunkPos chunkPos2d = new ChunkPos(l);
                return this.n(chunkPos2d.x, chunkPos2d.z);
            });
            this.b.keySet().removeIf(l -> {
                ChunkPos chunkPos2d = new ChunkPos(l.longValue());
                return !this.n(chunkPos2d.x, chunkPos2d.z);
            });
            this.u.removeIf(l -> {
                ChunkPos chunkPos2d = new ChunkPos(l.longValue());
                return !this.n(chunkPos2d.x, chunkPos2d.z);
            });
            this.f.values().removeIf(l -> l < this.O);
        }
        for (int i = 0; i < 8 && !this.W.isEmpty(); ++i) {
            ChunkPos object3 = this.W.remove();
            if (!this.n(object3.x, object3.z) || this.c.contains(object3.toLong())) continue;
            var lighting = this.g.getChunkManager().getLightingProvider();
            BitSet bitSet = new BitSet();
            List<byte[]> sections = new ArrayList<>();
            for (int j = Math.max(-4, this.g.getBottomSectionCoord()); j < 0; ++j) {
                ChunkNibbleArray chunkNibbleArray = lighting.get(LightType.BLOCK).getLightSection(ChunkSectionPos.from(object3.x, j, object3.z));
                if (chunkNibbleArray == null) continue;
                bitSet.set(j - lighting.getBottomY());
                sections.add(chunkNibbleArray.asByteArray());
            }
            this.c.ingest(object3.x, object3.z, lighting.getBottomY(), bitSet, new BitSet(), sections, true);
        }
        for (UndergroundActivity.Change change : this.c.drain(8)) {
            BlockPos position = change.pos();
            long l3 = ChunkPos.toLong(position.getX() >> 4, position.getZ() >> 4);
            if (this.F(l3) || this.b.containsKey(l3) || !this.n(position.getX() >> 4, position.getZ() >> 4) || this.K(change)) continue;
            this.S(position, "Underground light changed");
        }
        if (this.O - this.s >= 20L && !this.v.isEmpty() && (object2 = this.b.get(l2 = this.v.remove().longValue())) != null && ((Boolean)this.d.getValue()).booleanValue()) {
            ChunkPos bitSet = new ChunkPos(l2);
            object = (String)object2 + ": " + (bitSet.getStartX() + 8) + ", " + (bitSet.getStartZ() + 8);
            NotificationManager.getInstance().push(this.getName(), (String)object, NotificationManager.NotifType.INFO);
            if (((Boolean)this.k.getValue()).booleanValue()) {
                mc.getMessageHandler().onGameMessage((Text)Text.literal((String)("(Prime Chunk Finder) " + (String)object)), false);
            }
            this.s = this.O;
        }
    }

    private void v() {
        if (!this.isRuntimeActive() || !this.isInGame() || this.g != PrimeChunkFinder.mc.world) {
            return;
        }
        int n = 0;
        for (Map.Entry<Long, String> entry : this.b.entrySet()) {
            ChunkPos chunkPos = new ChunkPos(entry.getKey().longValue());
            if (!this.n(chunkPos.x, chunkPos.z)) continue;
            Vec3d vec3d = new Vec3d((double)(chunkPos.getStartX() + 8), 63.0, (double)(chunkPos.getStartZ() + 8));
            int n2 = this.H.color(-10101600, vec3d.distanceTo(PrimeChunkFinder.mc.player.getEntityPos()), ((Double)this.J.getValue() + 1.0) * 16.0, 1.0, chunkPos.hashCode());
            this.H.box(new Box((double)chunkPos.getStartX(), 62.9, (double)chunkPos.getStartZ(), (double)(chunkPos.getStartX() + 16), 63.1, (double)(chunkPos.getStartZ() + 16)), "Filled", n2);
            if (((Boolean)this.m.getValue()).booleanValue()) {
                // Same reason as Cave Analyzer: the player's eye is steady, the camera's
                // render position is not, and a tracer drawn from the camera shivers.
                net.minecraft.client.network.ClientPlayerEntity player = PrimeChunkFinder.mc.player;
                if (player == null) {
                    continue;
                }
                this.H.line(player.getEntityPos().add(0.0, player.getStandingEyeHeight(), 0.0), vec3d, n2);
            }
            if (!((Boolean)this.C.getValue()).booleanValue() || n++ >= 24) continue;
            this.H.label(vec3d.add(0.0, 1.0, 0.0), entry.getValue(), n2);
        }
    }

    @Override
    public String getStatus() {
        return this.b.size() + " activity chunks";
    }
}

