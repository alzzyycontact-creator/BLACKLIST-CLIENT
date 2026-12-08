/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.OreMarkerFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.fabricmc.loader.api.FabricLoader
 *  net.minecraft.block.Blocks
 *  net.minecraft.block.Block
 */
package com.blacklist.module.modules.render;

import com.blacklist.loader.OreMarkers;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.Blocks;
import net.minecraft.block.Block;

public class XRay
extends Module {
    private static final boolean f = XRay.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<OreMarkers> g;
    private static Supplier<OreMarkers> T;
    private static volatile XRay i;
    private static final Map<Block, Integer> Y;
    private static final Map<Block, String> C;
    private static final String M = "Base Blocks";
    private static volatile boolean j;
    private static volatile String r;
    private static volatile Set<Block> U;
    private static volatile boolean N;
    private final ModeSetting o = this.addSetting(new ModeSetting("Mode", "XRay rendering mode", "Both", "See Through", "ESP Outline", "Both"));
    private final NumberSetting d = this.addSetting(new NumberSetting("Range", "Scan radius", 32.0, 8.0, 64.0, 4.0));
    private final Map<String, BooleanSetting> h = new LinkedHashMap<String, BooleanSetting>();
    private final EspStyle k;
    private final BooleanSetting t;
    private final BooleanSetting l;
    private final ModeSetting B;
    private final NumberSetting H;
    private final OreMarkers.Settings A;
    private final OreMarkers R;
    private Set<Block> F;
    private int O;

    private static void b(String string, int n, Block ... BlockArray) {
        for (Block block2 : BlockArray) {
            Y.put(block2, n);
            C.put(block2, string);
        }
    }

    public XRay() {
        super("XRay", "Lets you see ores through blocks", Category.RENDER, -1);
        Object object = this;
        this.k = new EspStyle(arg_0 -> XRay.G((XRay)object, arg_0));
        this.t = this.addSetting(new BooleanSetting("Ore Colors", "Color each marker by what it is", true));
        this.l = this.addSetting(new BooleanSetting("Labels", "Name, vein size and distance above each vein", true));
        this.B = this.addSetting(new ModeSetting("Overlay Style", "Ore marker shape", "Box", "Box", "Corners", "Filled"));
        this.H = this.addSetting(new NumberSetting("Max Ores", "Nearest ore markers retained", 512.0, 64.0, 2048.0, 64.0));
        this.A = new OreMarkers.Settings(this.d, this.H, this.t, this.l, this.B, this.k, Y, C);
        this.R = f ? null : new com.blacklist.loader.features.render.r9();
        this.F = Set.of();
        this.O = -1;
        Set<String> defaults = Set.of("Coal", "Copper", "Quartz");
        for (String string : new LinkedHashSet<String>(C.values())) {
            this.h.put(string, this.addSetting(new BooleanSetting(string, "Show " + string.toLowerCase(Locale.ROOT), !defaults.contains(string))));
        }
        BooleanSupplier booleanSupplier = () -> !this.o.is("See Through");
        this.d.visibleWhen(booleanSupplier);
        this.H.visibleWhen(booleanSupplier);
        this.B.visibleWhen(booleanSupplier);
        this.t.visibleWhen(booleanSupplier);
        this.l.visibleWhen(booleanSupplier);
        this.k.visibility(() -> booleanSupplier.getAsBoolean() && (Boolean)this.t.getValue() == false, booleanSupplier, booleanSupplier, () -> booleanSupplier.getAsBoolean() && this.B.is("Filled"));
        this.r();
        WorldRenderEvents.BEFORE_DEBUG_RENDER.register(this::G);
        ClientTickEvents.END_CLIENT_TICK.register(minecraftClient -> XRay.M());
        i = this;
    }

    @Override
    public void onEnable() {
        r = (String)this.o.getValue();
        this.r();
        j = true;
        XRay.M();
        this.y();
        if (XRay.isSeeThrough()) {
            this.b();
        }
        String string = FabricLoader.getInstance().getModContainer("sodium").map(modContainer -> "Sodium " + modContainer.getMetadata().getVersion().getFriendlyString()).orElse("vanilla");
        BlacklistLog.info("XRay", "Enabled in {} mode, {} block types shown, {} terrain", r, U.size(), string);
    }

    public List<Setting<?>> modeSettings() {
        return List.of(this.o, this.B, this.d);
    }

    public List<Setting<?>> filterSettings() {
        return List.copyOf(this.h.values());
    }

    public List<Setting<?>> appearanceSettings() {
        ArrayList<Setting<?>> arrayList = new ArrayList<>(List.of(this.t, this.l));
        arrayList.addAll(this.k.paletteSettings());
        arrayList.addAll(this.k.lineSettings());
        arrayList.addAll(this.k.fillSettings());
        return List.copyOf(arrayList);
    }

    public List<Setting<?>> limitSettings() {
        return List.of(this.H);
    }

    @Override
    public void onDisable() {
        j = false;
        XRay.M();
        this.y();
        this.b();
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        String string = (String)this.o.getValue();
        boolean bl = XRay.isSeeThrough();
        boolean bl2 = this.r();
        if (!string.equals(r)) {
            r = string;
            this.y();
        }
        boolean bl3 = XRay.isSeeThrough();
        XRay.G(bl3);
        if (bl != bl3 || bl2 && bl3) {
            BlacklistLog.debug("XRay", "Rebuilding terrain: mode {}, filters changed {}", r, bl2);
            this.b();
        }
        if (XRay.isEspOverlay()) {
            OreMarkers oreMarkers = this.Y();
            if (oreMarkers != null) {
                oreMarkers.scan(this.A, this.F);
            }
        } else {
            this.y();
        }
    }

    private boolean r() {
        int n = 0;
        int n2 = 0;
        for (BooleanSetting object2 : this.h.values()) {
            if (((Boolean)object2.getValue()).booleanValue()) {
                n |= 1 << n2;
            }
            ++n2;
        }
        if (n == this.O) {
            return false;
        }
        this.O = n;
        HashSet hashSet = new HashSet();
        HashSet<Block> hashSet2 = new HashSet<Block>();
        for (Block block2 : Y.keySet()) {
            String string = C.get(block2);
            if (string == null) {
                hashSet.add(block2);
                continue;
            }
            if (!((Boolean)this.h.get(string).getValue()).booleanValue()) continue;
            hashSet.add(block2);
            hashSet2.add(block2);
        }
        U = Set.copyOf(hashSet);
        this.F = Set.copyOf(hashSet2);
        this.y();
        return true;
    }

    private void y() {
        OreMarkers oreMarkers = this.N();
        if (oreMarkers != null) {
            oreMarkers.reset();
        }
    }

    private void G(WorldRenderContext worldRenderContext) {
        if (!(this.isOperational() && this.isInGame() && XRay.isEspOverlay())) {
            return;
        }
        OreMarkers oreMarkers = this.Y();
        if (oreMarkers != null) {
            oreMarkers.render(this.A);
        }
    }

    private void b() {
        if (XRay.mc.world != null && XRay.mc.worldRenderer != null) {
            XRay.mc.worldRenderer.reload();
        }
    }

    private static void M() {
        XRay.G(XRay.isSeeThrough());
    }

    private static void G(boolean bl) {
        if (bl == N) {
            return;
        }
        N = bl;
        BlacklistLog.debug("XRay", "Terrain see-through {} for chunk rebuilds", bl ? "admitted" : "withdrawn");
    }

    private OreMarkers Y() {
        return f ? (g == null ? null : g.get()) : this.R;
    }

    private OreMarkers N() {
        return f ? (T == null ? null : T.get()) : this.R;
    }

    public static void useStreamedMarkers(Supplier<OreMarkers> supplier, Supplier<OreMarkers> supplier2) {
        if (!f) {
            throw new IllegalStateException("The streamed XRay host requires its bootstrap marker");
        }
        g = Objects.requireNonNull(supplier);
        T = Objects.requireNonNull(supplier2);
    }

    public static boolean isActive() {
        return j;
    }

    public static boolean isSeeThrough() {
        return j && (r.equals("See Through") || r.equals("Both"));
    }

    public static boolean terrainSeeThrough() {
        return N;
    }

    public static boolean isEspOverlay() {
        return j && (r.equals("ESP Outline") || r.equals("Both"));
    }

    public static boolean isVisibleBlock(Block block2) {
        return U.contains(block2);
    }

    private static /* synthetic */ void G(XRay xRay, Setting setting) {
        xRay.addSetting(setting);
    }

    static {
        Y = new HashMap<Block, Integer>();
        C = new LinkedHashMap<Block, String>();
        j = false;
        r = "Both";
        U = Set.of();
        XRay.b("Diamond", 4910553, Blocks.DIAMOND_ORE, Blocks.DEEPSLATE_DIAMOND_ORE);
        XRay.b("Emerald", 1564002, Blocks.EMERALD_ORE, Blocks.DEEPSLATE_EMERALD_ORE);
        XRay.b("Gold", 16570170, Blocks.GOLD_ORE, Blocks.DEEPSLATE_GOLD_ORE, Blocks.NETHER_GOLD_ORE);
        XRay.b("Iron", 14857359, Blocks.IRON_ORE, Blocks.DEEPSLATE_IRON_ORE);
        XRay.b("Redstone", 0xFF3030, Blocks.REDSTONE_ORE, Blocks.DEEPSLATE_REDSTONE_ORE);
        XRay.b("Lapis", 4025343, Blocks.LAPIS_ORE, Blocks.DEEPSLATE_LAPIS_ORE);
        XRay.b("Copper", 15764043, Blocks.COPPER_ORE, Blocks.DEEPSLATE_COPPER_ORE);
        XRay.b("Coal", 0xA4A4A4, Blocks.COAL_ORE, Blocks.DEEPSLATE_COAL_ORE);
        XRay.b("Ancient Debris", 12607548, Blocks.ANCIENT_DEBRIS);
        XRay.b("Quartz", 16052198, Blocks.NETHER_QUARTZ_ORE);
        XRay.b(M, 4910553, Blocks.DIAMOND_BLOCK);
        XRay.b(M, 1564002, Blocks.EMERALD_BLOCK);
        XRay.b(M, 16570170, Blocks.GOLD_BLOCK);
        XRay.b(M, 0xE6E6E6, Blocks.IRON_BLOCK);
        XRay.b(M, 0x9C8C8C, Blocks.NETHERITE_BLOCK);
        XRay.b(M, 16757820, Blocks.CHEST);
        XRay.b(M, 11554047, Blocks.ENDER_CHEST);
        XRay.b(M, 16727160, Blocks.SPAWNER);
        XRay.b(M, 0xFF5A5A, Blocks.TNT);
        for (Block block2 : new Block[]{Blocks.LAVA, Blocks.WATER, Blocks.OBSIDIAN, Blocks.BEDROCK}) {
            Y.put(block2, 0xFFFFFF);
        }
    }
}

