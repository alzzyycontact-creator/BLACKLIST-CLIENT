/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.WaypointMarkerFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.server.integrated.IntegratedServer
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.util.WorldSavePath
 *  net.minecraft.client.render.RenderTickCounter
 */
package com.blacklist.waypoint;

import com.blacklist.protection.SignedBody;
import com.blacklist.control.InputBinding;
import com.blacklist.loader.WaypointMarkers;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.RenderServices;
import com.blacklist.render.streamproof.StreamProofRuntime;
import com.blacklist.waypoint.Waypoint;
import com.blacklist.waypoint.WaypointCoords;
import com.blacklist.waypoint.WaypointStore;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.integrated.IntegratedServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.WorldSavePath;
import net.minecraft.client.render.RenderTickCounter;

public final class Waypoints
extends Module {
    private static final boolean T = Waypoints.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<WaypointMarkers> v;
    private static final int[] j;
    private final BooleanSetting w = this.addSetting(new BooleanSetting("Beams", "Draw a vertical beam at each waypoint, visible through walls", true));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Tracers", "Draw a line from your view to each waypoint", false));
    private final BooleanSetting H = this.addSetting(new BooleanSetting("Labels", "Show each waypoint's name on screen", true));
    private final BooleanSetting t = this.addSetting(new BooleanSetting("Distance", "Show how far away each waypoint is", true));
    private final NumberSetting d = this.addSetting(new NumberSetting("Label Scale", "Size of the on-screen labels", 1.0, 0.5, 2.0, 0.1));
    private final KeybindSetting A = this.addSetting(new KeybindSetting("Add Waypoint Key", "Press in game to add a waypoint where you stand", -1));
    private final WaypointMarkers h = T ? null : new com.blacklist.loader.features.render.w9();
    private final View i = new View();
    private WaypointStore k;
    private boolean R;
    private Object B;
    private String b;

    public Waypoints() {
        super("Waypoints", "Save spots and see them marked in the world", Category.RENDER, -1);
        this.t.visibleWhen(this.H::getValue);
        this.d.visibleWhen(this.H::getValue);
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(worldRenderContext -> this.U());
        HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"waypoints"), this::b);
    }

    public List<Setting<?>> displaySettings() {
        return List.of(this.w, this.r, this.H, this.t, this.d);
    }

    public List<Setting<?>> shortcutSettings() {
        return List.of(this.A);
    }

    private WaypointStore T() {
        if (this.k == null) {
            this.k = new WaypointStore(FabricLoader.getInstance().getConfigDir().resolve("blacklist-client").resolve("waypoints.json"));
        }
        return this.k;
    }

    public String worldKey() {
        if (!this.isInGame()) {
            this.B = null;
            this.b = null;
            return null;
        }
        if (Waypoints.mc.world != this.B) {
            this.B = Waypoints.mc.world;
            IntegratedServer integratedServer = mc.getServer();
            this.b = integratedServer != null ? WaypointStore.worldKey(String.valueOf(integratedServer.getSavePath(WorldSavePath.ROOT).normalize().getFileName())) : WaypointStore.serverKey(mc.getCurrentServerEntry() == null ? null : Waypoints.mc.getCurrentServerEntry().address);
        }
        return this.b;
    }

    public boolean multiplayer() {
        return this.isInGame() && mc.getServer() == null;
    }

    public List<Waypoint> waypoints() {
        String string = this.worldKey();
        return string == null ? List.of() : this.T().in(string);
    }

    public Optional<Waypoint> find(String string) {
        String string2 = this.worldKey();
        return string2 == null ? Optional.empty() : this.T().find(string2, string);
    }

    public boolean full() {
        String string = this.worldKey();
        return string != null && this.T().full(string);
    }

    public String saveFailure() {
        return this.T().failure();
    }

    public int nextColor() {
        return j[this.waypoints().size() % j.length];
    }

    public String playerCoordinates() {
        return this.isInGame() ? WaypointCoords.format(this.e()) : "";
    }

    private WaypointCoords.Position e() {
        BlockPos blockPos = this.getPlayer().getBlockPos();
        return new WaypointCoords.Position(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    private String g() {
        return Waypoints.mc.world.getRegistryKey().getValue().toString();
    }

    public String add(String string, String string2, int n) {
        String string3 = this.worldKey();
        if (string3 == null) {
            return "Join a world first";
        }
        try {
            WaypointCoords.Position position = WaypointCoords.parse(string2, this.e());
            String string4 = Waypoint.cleanName(string);
            this.T().add(string3, new Waypoint(UUID.randomUUID().toString(), string4.isEmpty() ? this.t() : string4, position.x(), position.y(), position.z(), this.g(), n, true));
            BlacklistLog.info("Waypoints", "Added a waypoint in {}", this.g());
            return this.T().failure();
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return illegalArgumentException.getMessage();
        }
    }

    private String t() {
        HashSet<String> hashSet = new HashSet<String>();
        for (Waypoint waypoint : this.waypoints()) {
            hashSet.add(waypoint.name());
        }
        int n = this.waypoints().size() + 1;
        while (hashSet.contains("Waypoint " + n)) {
            ++n;
        }
        return "Waypoint " + n;
    }

    public String update(String string, String string2, String string3, int n) {
        String string4 = this.worldKey();
        Waypoint waypoint = this.find(string).orElse(null);
        if (string4 == null || waypoint == null) {
            return "That waypoint no longer exists";
        }
        String string5 = Waypoint.cleanName(string2);
        if (string5.isEmpty()) {
            return "Enter a name";
        }
        try {
            this.T().replace(string4, waypoint.edited(string5, WaypointCoords.parse(string3, waypoint.position()), n));
            BlacklistLog.info("Waypoints", "Edited a waypoint in {}", waypoint.dimension());
            return this.T().failure();
        }
        catch (IllegalArgumentException illegalArgumentException) {
            return illegalArgumentException.getMessage();
        }
    }

    public void setVisible(String string, boolean bl) {
        String string2 = this.worldKey();
        this.find(string).ifPresent(waypoint -> this.T().replace(string2, waypoint.withVisible(bl)));
    }

    public void delete(String string) {
        String string2 = this.worldKey();
        if (string2 != null && this.T().remove(string2, string)) {
            BlacklistLog.info("Waypoints", "Deleted a waypoint", new Object[0]);
        }
    }

    public String describe(Waypoint waypoint) {
        String string = WaypointCoords.format(waypoint.position());
        if (!this.isInGame()) {
            return string;
        }
        if (!waypoint.dimension().equals(this.g())) {
            return string + "  \u00b7  " + Waypoint.dimensionLabel(waypoint.dimension());
        }
        return string + "  \u00b7  " + WaypointCoords.distance(Math.sqrt(this.getPlayer().squaredDistanceTo((double)waypoint.x() + 0.5, (double)waypoint.y() + 0.5, (double)waypoint.z() + 0.5)));
    }

    @Override
    public void onDisable() {
        this.R = false;
    }

    @Override
    public void onTick() {
        boolean bl;
        int n = (Integer)this.A.getValue();
        boolean bl2 = bl = n != -1 && Waypoints.mc.currentScreen == null && mc.isWindowFocused() && InputBinding.down(mc.getWindow().getHandle(), n);
        if (bl && !this.R) {
            this.E();
        }
        this.R = bl;
    }

    private void E() {
        int n = this.waypoints().size();
        String string = this.add("", "", this.nextColor());
        if (!string.isEmpty()) {
            RenderServices.findingWarning("Waypoints", string);
            return;
        }
        List<Waypoint> list = this.waypoints();
        if (list.size() > n) {
            RenderServices.findingSuccess("Waypoint added", list.getLast().name());
        }
    }

    @SignedBody
    private void U() {
        if (!this.isOperational() || !this.isInGame() || !((Boolean)this.w.getValue()).booleanValue() && !((Boolean)this.r.getValue()).booleanValue()) {
            return;
        }
        WaypointMarkers waypointMarkers = this.a();
        if (waypointMarkers == null) {
            return;
        }
        long l = RenderProfiler.begin();
        waypointMarkers.drawWorld(this.i);
        RenderProfiler.end("Waypoints", l);
    }

    @SignedBody
    private void b(DrawContext drawContext, RenderTickCounter renderTickCounter) {
        if (!((Boolean)this.H.getValue()).booleanValue() || !this.isOperational() || !this.isInGame() || Waypoints.mc.options.hudHidden) {
            return;
        }
        if ((drawContext = StreamProofRuntime.route(drawContext, false, false)) == null) {
            return;
        }
        WaypointMarkers waypointMarkers = this.a();
        if (waypointMarkers == null) {
            return;
        }
        long l = RenderProfiler.begin();
        waypointMarkers.drawLabels(this.i, drawContext);
        RenderProfiler.end("Waypoints labels", l);
    }

    private WaypointMarkers a() {
        return T ? (v == null ? null : v.get()) : this.h;
    }

    public static void useStreamedMarkers(Supplier<WaypointMarkers> supplier) {
        if (!T) {
            throw new IllegalStateException("The streamed Waypoints host requires its bootstrap marker");
        }
        v = Objects.requireNonNull(supplier);
    }

    static {
        j = new int[]{-8600321, -30070, -7347266, -14249, -4291585, -24728, -723723};
    }

    private final class View
    implements WaypointMarkers.Host {
        private View() {
        }

        @Override
        public List<Waypoint> waypoints() {
            return Waypoints.this.waypoints();
        }

        @Override
        public String dimension() {
            return Waypoints.this.g();
        }

        @Override
        public boolean beams() {
            return (Boolean)Waypoints.this.w.getValue();
        }

        @Override
        public boolean tracers() {
            return (Boolean)Waypoints.this.r.getValue();
        }

        @Override
        public boolean distance() {
            return (Boolean)Waypoints.this.t.getValue();
        }

        @Override
        public float labelScale() {
            return ((Double)Waypoints.this.d.getValue()).floatValue();
        }
    }
}

