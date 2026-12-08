/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.MotionSurvey
 *  com.blacklist.loader.MotionSurvey$Host
 *  com.blacklist.render.BlacklistLog
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.loader.features.render;

import com.blacklist.loader.MotionSurvey;
import com.blacklist.loader.features.render.wn;
import com.blacklist.render.BlacklistLog;
import java.util.BitSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.text.Text;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.render.Camera;
import net.minecraft.client.world.ClientWorld;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class rs
implements MotionSurvey {
    private final wn a = new wn();
    private Set<Long> C = Set.of();
    private ClientWorld H;
    private boolean n;

    public void reset(MotionSurvey.Host host, ClientWorld clientWorld) {
        this.R(clientWorld);
        host.dismissAlerts();
    }

    private void R(ClientWorld clientWorld) {
        this.a.clear();
        this.C = Set.of();
        this.n = false;
        this.H = clientWorld;
    }

    public void close() {
        this.R(null);
    }

    public int discoveries() {
        return this.C.size();
    }

    public int tracked() {
        return this.a.tracked();
    }

    public void sensitivityChanged() {
        this.n = true;
    }

    public void unload(ClientWorld clientWorld, WorldChunk worldChunk) {
        if (clientWorld != this.H) {
            return;
        }
        this.a.Y(worldChunk.getPos().toLong());
        this.n = true;
        this.C = this.a.r();
    }

    public void capture(MotionSurvey.Host host, ClientWorld clientWorld, int n2, int n3, BitSet bitSet, BitSet bitSet2, List<byte[]> list) {
        if (this.H != clientWorld) {
            this.reset(host, clientWorld);
        }
        if (clientWorld.getChunkManager().getWorldChunk(n2, n3) == null) {
            return;
        }
        try {
            List<wn.v> list2 = list.stream().map(wn::s).toList();
            boolean bl = this.a.S(n2, n3, clientWorld.countVerticalSections(), clientWorld.getBottomSectionCoord(), bitSet, bitSet2, list2);
            this.n |= bl;
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"BaseFinding", (String)"Motion Scanner packet classification failed; later light updates can recover", (Throwable)runtimeException);
        }
    }

    public void tick(MotionSurvey.Host host) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.H != minecraftClient.world) {
            this.reset(host, minecraftClient.world);
        }
        if (this.a.y(l5 -> {
            ChunkPos chunkPos = new ChunkPos(l5);
            return this.H.getChunkManager().getWorldChunk(chunkPos.x, chunkPos.z) != null;
        })) {
            this.C = this.a.r();
        }
        if (minecraftClient.player.getY() < 0.0 || !this.n) {
            return;
        }
        ChunkPos chunkPos = minecraftClient.player.getChunkPos();
        for (long l9 : this.a.P(host.sensitivity(), chunkPos.x, chunkPos.z)) {
            this.J(host, l9);
        }
        this.C = this.a.r();
        this.n = false;
    }

    private void J(MotionSurvey.Host host, long l5) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ChunkPos chunkPos = new ChunkPos(l5);
        int n2 = chunkPos.getStartX() + 8;
        int n3 = chunkPos.getStartZ() + 8;
        BlacklistLog.debug((String)"BaseFinding", (String)"Motion Scanner discovery: chunk [{}, {}], center {}, {}", (Object[])new Object[]{chunkPos.x, chunkPos.z, n2, n3});
        if (host.soundNotification()) {
            minecraftClient.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 1.2f, 1.2f);
        }
        if (host.chatNotifications()) {
            minecraftClient.getMessageHandler().onGameMessage(Text.literal("(Motion Scanner) Base detected" + (String)(host.showCoords() ? ": " + n2 + ", " + n3 : "")), false);
        }
        if (host.hudNotification()) {
            host.alert("Base detected");
        }
    }

    public void draw(MotionSurvey.Host host) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (this.H != minecraftClient.world) {
            return;
        }
        ChunkPos chunkPos = minecraftClient.player.getChunkPos();
        int n2 = host.highlightColor() & 0xFFFFFF | host.opacity() << 24;
        Camera camera = minecraftClient.gameRenderer.getCamera();
        Vector3f vector3f = new Vector3f(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)camera.getRotation());
        Vec3d vec3d = camera.getCameraPos().add((double)vector3f.x * 0.1, (double)vector3f.y * 0.1, (double)vector3f.z * 0.1);
        boolean bl = host.showTracers();
        double d2 = host.tracerAlpha();
        try {
            for (long l5 : this.C) {
                ChunkPos chunkPos2 = new ChunkPos(l5);
                if (Math.abs((long)chunkPos2.x - (long)chunkPos.x) > 17L || Math.abs((long)chunkPos2.z - (long)chunkPos.z) > 17L || this.H.getChunkManager().getWorldChunk(chunkPos2.x, chunkPos2.z) == null) continue;
                Box box = new Box(chunkPos2.getStartX(), -64.0, chunkPos2.getStartZ(), chunkPos2.getStartX() + 16, 320.0, chunkPos2.getStartZ() + 16);
                GizmoDrawing.box(box, DrawStyle.filled(n2)).ignoreOcclusion();
                if (!bl || !(d2 > 0.0)) continue;
                GizmoDrawing.line(vec3d, box.getCenter(), n2 & 0xFFFFFF | (int)d2 << 24, 1.0f).ignoreOcclusion();
            }
        }
        catch (RuntimeException runtimeException) {
            BlacklistLog.once((String)"BaseFinding", (String)"Motion Scanner render failed; evidence retained", (Throwable)runtimeException);
        }
    }
}

