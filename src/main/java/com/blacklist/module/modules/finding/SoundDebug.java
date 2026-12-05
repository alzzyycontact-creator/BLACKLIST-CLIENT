package com.blacklist.module.modules.finding;

import com.blacklist.finding.SoundClusters;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import java.util.Set;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.debug.gizmo.TextGizmo;

/** Local packet evidence only: it cannot receive a sound the server did not send. */
public final class SoundDebug extends Module {
    private static SoundDebug instance;
    private final SoundClusters clusters = new SoundClusters();
    private final NumberSetting range = addSetting(new NumberSetting("Range", "Maximum distance for received positional sounds", 64, 8, 128, 8));
    private final BooleanSetting debug = addSetting(new BooleanSetting("Debug Sounds", "Show recent relevant packet sound positions", false));
    private ClientWorld world;
    public SoundDebug() {
        super("Sound Debug", "Marks repeated received sounds as possible farm activity, not proof", Category.RENDER, -1);
        instance = this;
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(context -> draw());
    }
    @Override public Set<NetworkImpact> getNetworkImpacts() { return Set.of(NetworkImpact.RENDER_ONLY); }
    @Override public void onEnable() { reset(); }
    @Override public void onDisable() { reset(); }
    private void reset() { clusters.clear(); world = null; }
    @Override public void onTick() {
        MinecraftClient mc = getMc();
        if (world != mc.world) { clusters.clear(); world = mc.world; }
        clusters.expire(System.currentTimeMillis());
    }
    public static void receive(String id, double x, double y, double z) {
        MinecraftClient mc = MinecraftClient.getInstance();
        SoundDebug self = instance;
        if (!mc.isOnThread() || self == null || !self.isRuntimeActive() || mc.world == null || mc.player == null) return;
        if (self.world != mc.world) { self.clusters.clear(); self.world = mc.world; }
        double dx = x - mc.player.getX(), dy = y - mc.player.getY(), dz = z - mc.player.getZ();
        if (dx * dx + dy * dy + dz * dz > self.range.getValue() * self.range.getValue()) return;
        if (mc.world.getChunkManager().getWorldChunk((int)Math.floor(x / 16), (int)Math.floor(z / 16)) == null) return;
        self.clusters.add(id, x, y, z, System.currentTimeMillis());
    }
    private void draw() {
        if (!isRuntimeActive() || !isInGame() || world != getMc().world) return;
        long now = System.currentTimeMillis();
        for (var c : clusters.candidates(now)) {
            if (world.getChunkManager().getWorldChunk((int)Math.floor(c.x()/16), (int)Math.floor(c.z()/16)) == null) continue;
            Vec3d p = new Vec3d(c.x(), c.y(), c.z());
            GizmoDrawing.box(new Box(c.x()-.15, c.y()-.15, c.z()-.15, c.x()+.15, c.y()+.15, c.z()+.15), DrawStyle.filled(0xddbe67ff)).ignoreOcclusion();
            GizmoDrawing.text("Possible farm activity (" + c.count() + " sounds)", p.add(0, .3, 0), TextGizmo.Style.left(0xffe6b4ff).scaled(.35f)).ignoreOcclusion();
        }
        if (debug.getValue()) {
            var recent = clusters.recent(now);
            for (int i = Math.max(0, recent.size() - 40); i < recent.size(); i++) {
                var s = recent.get(i);
                GizmoDrawing.text(s.id(), new Vec3d(s.x(), s.y(), s.z()), TextGizmo.Style.left(0xffcfcfcf).scaled(.25f)).ignoreOcclusion();
            }
        }
    }
    @Override public String getStatus() { return clusters.candidates(System.currentTimeMillis()).size() + " possible areas"; }
}
