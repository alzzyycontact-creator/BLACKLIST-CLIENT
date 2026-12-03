/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.finding.ChunkScanCursor
 *  com.blacklist.finding.ChunkScanCursor$Source
 *  com.blacklist.loader.ChunkSurvey$Host
 *  com.blacklist.render.EspStyle
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.finding.ChunkScanCursor;
import com.blacklist.loader.ChunkSurvey;
import com.blacklist.loader.features.render.rd;
import com.blacklist.loader.features.render.w7;
import com.blacklist.loader.features.render.wl;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import java.lang.invoke.MethodHandle;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.BlockState;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

final class wu {
    private final x S;
    private ChunkSurvey.Host D;
    private final ChunkScanCursor<WorldChunk> h = new ChunkScanCursor();
    private final rd t = new rd();
    private final ArrayDeque<b> J = new ArrayDeque();
    private List<q> R = List.of();
    private final Map<Long, Long> Q = new HashMap<Long, Long>();
    private ClientWorld w;
    private long q;
    private int r;
    private int F;
    private int s;
    private int z;
    private int K;
    private final ChunkScanCursor.Source<WorldChunk> A = new ChunkScanCursor.Source<WorldChunk>(){

        public WorldChunk loaded(int n2, int n3) {
            return wu.this.w.getChunkManager().getWorldChunk(n2, n3);
        }

        public boolean due(int n2, int n3) {
            return wu.this.t.S(ChunkPos.toLong(n2, n3), wu.this.q, wu.this.D.rescanSeconds() * 20L);
        }

        public int sections(WorldChunk worldChunk) {
            return worldChunk.getSectionArray().length;
        }

        public void begin() {
            wu.this.s = 0;
            wu.this.F = 0;
            wu.this.r = 0;
            wu.this.z = Integer.MIN_VALUE;
            wu.this.S.E();
        }

        public void begin(WorldChunk worldChunk) {
            this.begin();
            wu.this.S.b(worldChunk);
        }

        public boolean candidate(WorldChunk worldChunk, int n2) {
            int n3 = worldChunk.getBottomY() + n2 * 16;
            return (long)n3 + 15L >= (long)wu.this.S.V() && n3 <= wu.this.S.w() && wu.this.S.X(worldChunk, n2);
        }

        public void scan(WorldChunk worldChunk, int n2) {
            int n3;
            int n4 = worldChunk.getBottomY() + n2 * 16;
            ChunkSection chunkSection = worldChunk.getSectionArray()[n2];
            int n5 = (int)Math.min(15L, (long)wu.this.S.w() - (long)n4);
            for (int i2 = n3 = (int)Math.max(0L, (long)wu.this.S.V() - (long)n4); i2 <= n5; ++i2) {
                for (int i3 = 0; i3 < 16; ++i3) {
                    for (int i4 = 0; i4 < 16; ++i4) {
                        wu.this.S.U(worldChunk, chunkSection.getBlockState(i3, i2, i4), i3, n4 + i2, i4);
                    }
                }
            }
        }

        public void finish(int n2, int n3) {
            rd.b b3 = wu.this.S.i();
            long l5 = ChunkPos.toLong(n2, n3);
            if (!wu.this.t.e(l5, b3, wu.this.S.h(b3), wu.this.q)) {
                return;
            }
            wu.this.i(l5, b3);
        }
    };

    wu(x x2) {
        this.S = x2;
    }

    void Y(ChunkSurvey.Host host) {
        this.D = host;
    }

    ChunkSurvey.Host x() {
        return this.D;
    }

    rd N() {
        return this.t;
    }

    long e() {
        return this.q;
    }

    int q() {
        return (int)this.D.radius();
    }

    int W() {
        return this.t.size();
    }

    void R(long l5) {
        ChunkPos chunkPos = new ChunkPos(l5);
        this.h.invalidate(chunkPos.x, chunkPos.z);
        this.t.x(l5);
    }

    void w(long l5, rd.b b3, boolean bl) {
        if (this.t.y(l5, b3, bl, this.q)) {
            this.i(l5, b3);
        }
    }

    boolean D(WorldChunk worldChunk, int n2, Predicate<BlockState> predicate) {
        ChunkSection chunkSection = worldChunk.getSectionArray()[n2];
        return !chunkSection.isEmpty() && chunkSection.hasAny(predicate);
    }

    rd.b c() {
        return new rd.b(this.r, this.F, this.s, this.z);
    }

    void N(int n2) {
        ++this.r;
        if (this.z == Integer.MIN_VALUE) {
            this.z = n2;
        }
    }

    void E() {
        ++this.F;
    }

    void B(int n2) {
        ++this.s;
        if (this.z == Integer.MIN_VALUE) {
            this.z = n2;
        }
    }

    void c(String string) {
        if (this.t.tracked() > 0 || !this.J.isEmpty()) {
            BlacklistLog.debug((String)"BaseFinding", (String)"{} cleanup: {} ({} flags)", (Object[])new Object[]{this.D.name(), string, this.t.size()});
        }
        this.h.reset();
        this.S.H();
        this.t.clear();
        this.J.clear();
        this.Q.clear();
        this.D.dismissAlerts();
        this.R = List.of();
        this.K = 0;
        this.q = 0L;
    }

    void X() {
        this.c("activation");
        this.w = MinecraftClient.getInstance().world;
    }

    void Q() {
        this.c("disable or world suspension");
        this.w = null;
    }

    void T() {
        if (this.D != null) {
            this.Q();
            return;
        }
        this.h.reset();
        this.t.clear();
        this.J.clear();
        this.Q.clear();
        this.R = List.of();
        this.K = 0;
        this.q = 0L;
        this.w = null;
    }

    void K() {
        this.J.clear();
        this.K = 0;
    }

    void m(ClientWorld clientWorld, WorldChunk worldChunk) {
        if (clientWorld != this.w) {
            return;
        }
        ChunkPos chunkPos = worldChunk.getPos();
        this.t.X(chunkPos.toLong());
        this.h.invalidate(chunkPos.x, chunkPos.z);
        this.J.removeIf(b3 -> b3.p() == chunkPos.toLong());
    }

    private void i(long l5, rd.b b3) {
        ChunkPos chunkPos = new ChunkPos(l5);
        BlacklistLog.debug((String)"BaseFinding", (String)"{} found chunk [{}, {}]: {}", (Object[])new Object[]{this.D.name(), chunkPos.x, chunkPos.z, this.S.S(b3)});
        if (!this.D.notifications()) {
            return;
        }
        if (this.J.size() < 64) {
            this.J.addLast(new b(l5, b3));
        } else {
            ++this.K;
        }
    }

    void Z() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.w != minecraftClient.world) {
            this.c("world changed");
            this.w = minecraftClient.world;
        }
        ++this.q;
        this.Q.values().removeIf(l5 -> this.q - l5 >= 1200L);
        ChunkPos chunkPos = minecraftClient.player.getChunkPos();
        int n2 = this.q();
        int n3 = chunkPos.x;
        int n4 = chunkPos.z;
        this.t.z(l5 -> {
            int n5 = ChunkPos.getPackedX(l5);
            int n6 = ChunkPos.getPackedZ(l5);
            return Math.abs((long)n5 - (long)n3) <= (long)n2 && Math.abs((long)n6 - (long)n4) <= (long)n2 && this.w.getChunkManager().getWorldChunk(n5, n6) != null;
        }, this.q);
        this.S.A();
        this.h.step(this.A, n3, n4, n2, this.D.sectionsPerTick());
        this.S.O();
        Map<Long, rd.b> map = this.t.E();
        ArrayList<q> arrayList = new ArrayList<q>(map.size());
        for (Map.Entry<Long, rd.b> entry : map.entrySet()) {
            arrayList.add(new q(entry.getKey(), entry.getValue(), wu.K(entry.getKey())));
        }
        arrayList.sort(Comparator.comparingDouble(q2 -> q2.z));
        int n5 = Math.min(arrayList.size(), this.D.markerLimit());
        List<q> list = this.R = n5 == arrayList.size() ? arrayList : List.copyOf(arrayList.subList(0, n5));
        if (this.q % 20L == 0L) {
            this.Y();
        }
    }

    private static double K(long l5) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        double d2 = (double)(ChunkPos.getPackedX(l5) * 16) + 8.0 - clientPlayerEntity.getX();
        double d3 = (double)(ChunkPos.getPackedZ(l5) * 16) + 8.0 - clientPlayerEntity.getZ();
        return d2 * d2 + d3 * d3;
    }

    private void Y() {
        if (!this.D.notifications()) {
            return;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        Map<Long, rd.b> map = this.t.n();
        while (!this.J.isEmpty()) {
            b b4 = this.J.removeFirst();
            if (!map.containsKey(b4.p())) continue;
            ChunkPos chunkPos = new ChunkPos(b4.p());
            w7.h h3 = w7.H(map.keySet(), this.S.B()).stream().filter(h2 -> h2.M().contains(b4.p())).findFirst().orElseThrow();
            this.J.removeIf(b3 -> h3.M().contains(b3.p()));
            boolean bl = h3.M().stream().anyMatch(this.Q::containsKey);
            if (this.Q.size() + h3.M().size() > 1024) {
                this.Q.entrySet().stream().min(Map.Entry.comparingByValue()).ifPresent(entry -> this.Q.remove(entry.getKey()));
            }
            java.util.Iterator<Long> epochIt = h3.M().iterator();
            while (epochIt.hasNext()) {
                long l5 = epochIt.next();
                if (this.Q.size() >= 1024) continue;
                this.Q.put(l5, this.q);
            }
            if (bl) continue;
            wl object = this.S.o(chunkPos, b4.Y());
            if (h3.M().size() > 1) {
                object = ((wl)object).r((int)Math.round(h3.A()), (int)Math.round(h3.O()), h3.M().size());
            }
            double d2 = Math.hypot((double)((wl)object).g() + 0.5 - minecraftClient.player.getX(), (double)((wl)object).C() + 0.5 - minecraftClient.player.getZ());
            this.D.alert(((wl)object).Y(d2));
            if (this.D.chatAlerts()) {
                minecraftClient.getMessageHandler().onGameMessage(((wl)object).v(this.D.name(), ChunkPos.getPackedX(b4.p()), ChunkPos.getPackedZ(b4.p()), this.S.o(), d2), false);
            }
            if (this.D.alertSound()) {
                minecraftClient.player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1.0f, 1.0f);
            }
            return;
        }
        if (this.K > 0) {
            this.D.alert(this.K + " additional discoveries; see chunk markers");
            this.K = 0;
        }
    }

    void z() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.w != minecraftClient.world) {
            return;
        }
        try {
            Map<Long, rd.b> map = this.t.E();
            double d2 = Math.clamp(this.D.markerY(), (double)this.w.getBottomY(), (double)(this.w.getTopYInclusive() - 1));
            double d3 = Math.sqrt(2.0) * (this.D.radius() + 1.0) * 16.0;
            Vec3d vec3d = minecraftClient.gameRenderer.getCamera().getCameraPos();
            EspStyle espStyle = this.D.style();
            String string = this.D.markerStyle();
            boolean bl = this.D.tracers();
            boolean bl2 = this.D.labels();
            int n2 = 0;
            this.S.s();
            for (q q2 : this.R) {
                long l5 = q2.W;
                rd.b b3 = map.get(l5);
                ChunkPos chunkPos = new ChunkPos(l5);
                if (b3 == null || this.w.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z) == null) continue;
                double d4 = Math.sqrt(wu.K(l5));
                int n3 = espStyle.color(this.S.o(), d4, d3, 1.0, chunkPos.hashCode());
                Box box2 = new Box(chunkPos.getStartX(), d2, chunkPos.getStartZ(), chunkPos.getStartX() + 16, d2 + 0.35, chunkPos.getStartZ() + 16);
                this.S.K(chunkPos, b3, espStyle, n3);
                espStyle.box(box2, string, n3);
                Vec3d vec3d2 = new Vec3d(chunkPos.getStartX() + 8, d2 + 0.4, chunkPos.getStartZ() + 8);
                if (bl) {
                    espStyle.line(vec3d, vec3d2, n3);
                }
                if (!bl2 || n2++ >= 24) continue;
                espStyle.label(vec3d2.add(0.0, 0.8, 0.0), this.m(q2, b3), n3);
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"BaseFinding", (String)(this.D.name() + " marker rendering failed; scan remains active"), (Throwable)runtimeException);
        }
    }

    private String m(q q2, rd.b b3) {
        if (q2.x != b3) {
            return this.S.S(b3);
        }
        if (q2.C == null) {
            q2.C = this.S.S(b3);
        }
        return q2.C;
    }

    static interface x {
        public boolean X(WorldChunk var1, int var2);

        public void U(WorldChunk var1, BlockState var2, int var3, int var4, int var5);

        public rd.b i();

        public boolean h(rd.b var1);

        public String S(rd.b var1);

        public wl o(ChunkPos var1, rd.b var2);

        public int o();

        default public int V() {
            return Integer.MIN_VALUE;
        }

        default public int w() {
            return Integer.MAX_VALUE;
        }

        default public void E() {
        }

        default public void b(WorldChunk worldChunk) {
        }

        default public void A() {
        }

        default public void O() {
        }

        default public void s() {
        }

        default public int B() {
            return 0;
        }

        default public void H() {
        }

        default public void K(ChunkPos chunkPos, rd.b b3, EspStyle espStyle, int n2) {
        }
    }

    private static final class b {
        private final long t;
        private final rd.b r;

        private b(long l5, rd.b b3) {
            this.t = l5;
            this.r = b3;
        }




        public long p() {
            return this.t;
        }

        public rd.b Y() {
            return this.r;
        }
    }

    private static final class q {
        final long W;
        final rd.b x;
        final double z;
        String C;

        q(long l5, rd.b b3, double d2) {
            this.W = l5;
            this.x = b3;
            this.z = d2;
        }
    }
}

