/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.StorageEspFactory
 *  net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry
 *  net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents
 *  net.minecraft.block.ChestBlock
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.block.entity.BlockEntity
 *  net.minecraft.block.entity.BrewingStandBlockEntity
 *  net.minecraft.block.entity.ChestBlockEntity
 *  net.minecraft.block.entity.DispenserBlockEntity
 *  net.minecraft.block.entity.DropperBlockEntity
 *  net.minecraft.block.entity.EnderChestBlockEntity
 *  net.minecraft.block.entity.HopperBlockEntity
 *  net.minecraft.block.entity.JukeboxBlockEntity
 *  net.minecraft.block.entity.ShulkerBoxBlockEntity
 *  net.minecraft.block.entity.MobSpawnerBlockEntity
 *  net.minecraft.block.BlockState
 *  net.minecraft.block.enums.ChestType
 *  net.minecraft.state.property.Property
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.block.entity.BarrelBlockEntity
 *  net.minecraft.block.entity.BlastFurnaceBlockEntity
 *  net.minecraft.block.entity.SmokerBlockEntity
 *  net.minecraft.block.entity.FurnaceBlockEntity
 *  net.minecraft.block.entity.BeehiveBlockEntity
 *  net.minecraft.block.entity.ChiseledBookshelfBlockEntity
 *  net.minecraft.block.entity.DecoratedPotBlockEntity
 *  net.minecraft.block.entity.CrafterBlockEntity
 *  net.minecraft.client.render.RenderTickCounter
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 */
package com.blacklist.module.modules.render;

import com.blacklist.protection.SignedBody;
import com.blacklist.loader.StorageHighlight;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.EspStyle;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.block.ChestBlock;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.EnderChestBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.ChestType;
import net.minecraft.state.property.Property;
import net.minecraft.util.Identifier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.block.entity.BarrelBlockEntity;
import net.minecraft.block.entity.BlastFurnaceBlockEntity;
import net.minecraft.block.entity.SmokerBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.BeehiveBlockEntity;
import net.minecraft.block.entity.ChiseledBookshelfBlockEntity;
import net.minecraft.block.entity.DecoratedPotBlockEntity;
import net.minecraft.block.entity.CrafterBlockEntity;
import net.minecraft.client.render.RenderTickCounter;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

/*
 * Duplicate member names - consider using --renamedupmembers true
 */
public class StorageESP
extends Module {
    private static final boolean i = StorageESP.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<StorageHighlight> L;
    private static Supplier<StorageHighlight> F;
    private final BooleanSetting k = this.addSetting(new BooleanSetting("Chests", "Highlight regular and trapped chests", true));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Ender Chests", "Highlight ender chests", true));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Shulkers", "Highlight shulker boxes", true));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Barrels", "Highlight barrels", false));
    private final BooleanSetting t = this.addSetting(new BooleanSetting("Spawners", "Highlight mob spawners", true));
    private final BooleanSetting S = this.addSetting(new BooleanSetting("Hoppers", "Highlight hoppers", false));
    private final BooleanSetting J = this.addSetting(new BooleanSetting("Furnaces", "Highlight furnaces", false));
    private final BooleanSetting O = this.addSetting(new BooleanSetting("Blast Furnaces", "Highlight blast furnaces", false));
    private final BooleanSetting h = this.addSetting(new BooleanSetting("Smokers", "Highlight smokers", false));
    private final BooleanSetting P = this.addSetting(new BooleanSetting("Dispensers", "Highlight dispensers", false));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Droppers", "Highlight droppers", false));
    private final BooleanSetting d = this.addSetting(new BooleanSetting("Crafters", "Highlight crafters", false));
    private final BooleanSetting u = this.addSetting(new BooleanSetting("Brewing Stands", "Highlight brewing stands", false));
    private final BooleanSetting w = this.addSetting(new BooleanSetting("Beehives", "Highlight beehives", false));
    private final BooleanSetting R = this.addSetting(new BooleanSetting("Decorated Pots", "Highlight decorated pots", false));
    private final BooleanSetting j = this.addSetting(new BooleanSetting("Chiseled Bookshelves", "Highlight chiseled bookshelves", false));
    private final BooleanSetting v = this.addSetting(new BooleanSetting("Jukeboxes", "Highlight jukeboxes", false));
    private final NumberSetting Y = this.addSetting(new NumberSetting("Range", "Loaded storage scan radius", 64.0, 16.0, 128.0, 8.0));
    private final NumberSetting G = this.addSetting(new NumberSetting("Max Blocks", "Nearest storage blocks drawn", 256.0, 16.0, 512.0, 16.0));
    private final ModeSetting H = this.addSetting(new ModeSetting("Mode", "Storage highlight style", "Filled", "Box", "Corners", "Filled"));
    private final BooleanSetting g = this.addSetting(new BooleanSetting("Labels", "Show storage names above highlighted blocks", true));
    private final NumberSetting N = this.addSetting(new NumberSetting("Label Range", "Maximum name-tag distance, within the storage scan range", 128.0, 16.0, 128.0, 8.0));
    private final NumberSetting T = this.addSetting(new NumberSetting("Max Labels", "Nearest storage name tags drawn", 64.0, 1.0, 128.0, 1.0));
    private final NumberSetting B = this.addSetting(new NumberSetting("Label Scale", "Name-tag size on screen, the same at every distance", 1.0, 0.5, 2.0, 0.1));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Label Icons", "Show the block item beside each storage name", true));
    private final BooleanSetting m = this.addSetting(new BooleanSetting("Hide Overlaps", "Skip farther name tags that would cover nearer ones", true));
    private final BooleanSetting o = this.addSetting(new BooleanSetting("Boxes", "Draw storage highlight boxes", true));
    private final BooleanSetting C = this.addSetting(new BooleanSetting("Tracers", "Draw lines to selected storage blocks", false));
    private final ModeSetting U = this.addSetting(new ModeSetting("Tracer Origin", "Start at the camera crosshair or player feet", "Crosshair", "Crosshair", "Feet"));
    private final NumberSetting n = this.addSetting(new NumberSetting("Tracer Range", "Maximum line distance, within scan range", 64.0, 16.0, 128.0, 8.0));
    private final NumberSetting K = this.addSetting(new NumberSetting("Max Tracers", "Nearest selected storage lines drawn", 64.0, 1.0, 128.0, 1.0));
    private final EspStyle c;
    private final StorageHighlight.Settings W;
    private final StorageHighlight Q;
    private static StorageESP l;
    private static boolean x;

    public StorageESP() {
        super("StorageESP", "Highlights chests and other storage blocks", Category.RENDER, -1);
        this.c = new EspStyle(arg_0 -> StorageESP.U(this, arg_0));
        this.W = new StorageHighlight.Settings(this::Q, this.Y, this.G, this.H, this.g, this.N, this.T, this.B, this.r, this.m, this.o, this.C, this.U, this.n, this.K, this.c);
        this.Q = i ? null : new com.blacklist.loader.features.render.bc();
        for (Setting setting : List.of(this.N, this.T, this.B, this.r, this.m)) {
            setting.visibleWhen(this.g::getValue);
        }
        for (Setting setting : List.of(this.U, this.n, this.K)) {
            setting.visibleWhen(this.C::getValue);
        }
        this.H.visibleWhen(this.o::getValue);
        this.c.visibility(() -> (Boolean)this.o.getValue() != false || (Boolean)this.C.getValue() != false || (Boolean)this.g.getValue() != false, () -> (Boolean)this.o.getValue() != false || (Boolean)this.C.getValue() != false, () -> (Boolean)this.o.getValue() != false || (Boolean)this.C.getValue() != false || (Boolean)this.g.getValue() != false, () -> (Boolean)this.o.getValue() != false && this.H.is("Filled"));
        for (Setting setting : this.typeSettings()) {
            ((BooleanSetting)setting).onChange(bl -> this.E());
        }
        this.Y.onChange(d -> this.E());
        this.G.onChange(d -> this.E());
        WorldRenderEvents.END_MAIN.register(worldRenderContext -> this.b());
        l = this;
        if (!x) {
            x = true;
            HudElementRegistry.addLast((Identifier)Identifier.of((String)"blacklist-client", (String)"storage_esp_labels"), (drawContext, renderTickCounter) -> l.L(drawContext, renderTickCounter));
        }
    }

    @Override public String getDisplayName() { return "Storage ESP"; }
    @Override public List<String> getSearchAliases() { return List.of("storageesp", "Storage ESP bf"); }

    @Override
    public void onEnable() {
        StorageHighlight storageHighlight = this.Y();
        if (storageHighlight != null) {
            storageHighlight.reset();
        }
        BlacklistLog.debug("ESP", "StorageESP enabled; received loaded storage only, tracers={}", this.C.getValue());
    }

    @Override
    public void onDisable() {
        StorageHighlight storageHighlight = this.Y();
        if (storageHighlight != null) {
            storageHighlight.clear();
        }
    }

    public List<Setting<?>> typeSettings() {
        return List.of(this.k, this.A, this.M, this.D, this.t, this.S, this.J, this.O, this.h, this.P, this.p, this.d, this.u, this.w, this.R, this.j, this.v);
    }

    public List<Setting<?>> scanSettings() {
        return List.of(this.Y, this.G);
    }

    public List<Setting<?>> basicSettings() {
        return List.of(this.Y, this.o, this.H, this.g, this.C, this.U);
    }

    public List<Setting<?>> limitSettings() {
        return List.of(this.G, this.N, this.T, this.n, this.K);
    }

    public List<Setting<?>> tracerSettings() {
        return List.of(this.C, this.U, this.n, this.K);
    }

    public List<Setting<?>> highlightSettings() {
        return List.of(this.o, this.H);
    }

    public List<Setting<?>> appearanceSettings() {
        ArrayList arrayList = new ArrayList(this.c.paletteSettings());
        arrayList.addAll(this.c.lineSettings());
        arrayList.addAll(this.c.fillSettings());
        arrayList.addAll(List.of(this.B, this.r, this.m));
        return List.copyOf(arrayList);
    }

    private void E() {
        StorageHighlight storageHighlight = this.Y();
        if (storageHighlight != null) {
            storageHighlight.invalidate();
        }
    }

    public static Vec3d tracerStart(Vec3d vec3d, Quaternionf quaternionf, Vec3d vec3d2, String string) {
        if (string.equals("Feet")) {
            return vec3d2.add(0.0, 0.1, 0.0);
        }
        Vector3f vector3f = new Vector3f(0.0f, 0.0f, -1.0f).rotate((Quaternionfc)quaternionf);
        return vec3d.add((double)vector3f.x * 0.5, (double)vector3f.y * 0.5, (double)vector3f.z * 0.5);
    }

    public List<Setting<?>> labelSettings() {
        return List.of(this.g, this.N, this.T, this.B, this.r, this.m);
    }

    public static String storageName(BlockEntity blockEntity) {
        return blockEntity.getCachedState().getBlock().getName().getString();
    }

    public static BlockPos chestPartner(BlockEntity blockEntity) {
        BlockState blockState = blockEntity.getCachedState();
        if (!(blockState.getBlock() instanceof ChestBlock) || !blockState.contains((Property)ChestBlock.CHEST_TYPE) || blockState.get((Property)ChestBlock.CHEST_TYPE) == ChestType.SINGLE) {
            return null;
        }
        return ChestBlock.getPosInFrontOf((BlockPos)blockEntity.getPos(), (BlockState)blockState);
    }

    public static String tagName(BlockEntity blockEntity, boolean bl) {
        return bl ? StorageESP.storageName(blockEntity) + " x2" : StorageESP.storageName(blockEntity);
    }

    public static String tagDetail(String string, double d) {
        String string2 = (int)d + "m";
        return string == null || string.isBlank() ? string2 : string + " \u00b7 " + string2;
    }

    private boolean Q(BlockEntity blockEntity) {
        if (blockEntity instanceof DropperBlockEntity) {
            return (Boolean)this.p.getValue();
        }
        if (blockEntity instanceof DispenserBlockEntity) {
            return (Boolean)this.P.getValue();
        }
        return blockEntity instanceof ChestBlockEntity && (Boolean)this.k.getValue() != false || blockEntity instanceof EnderChestBlockEntity && (Boolean)this.A.getValue() != false || blockEntity instanceof ShulkerBoxBlockEntity && (Boolean)this.M.getValue() != false || blockEntity instanceof BarrelBlockEntity && (Boolean)this.D.getValue() != false || blockEntity instanceof MobSpawnerBlockEntity && (Boolean)this.t.getValue() != false || blockEntity instanceof HopperBlockEntity && (Boolean)this.S.getValue() != false || blockEntity instanceof FurnaceBlockEntity && (Boolean)this.J.getValue() != false || blockEntity instanceof BlastFurnaceBlockEntity && (Boolean)this.O.getValue() != false || blockEntity instanceof SmokerBlockEntity && (Boolean)this.h.getValue() != false || blockEntity instanceof CrafterBlockEntity && (Boolean)this.d.getValue() != false || blockEntity instanceof BrewingStandBlockEntity && (Boolean)this.u.getValue() != false || blockEntity instanceof BeehiveBlockEntity && (Boolean)this.w.getValue() != false || blockEntity instanceof DecoratedPotBlockEntity && (Boolean)this.R.getValue() != false || blockEntity instanceof ChiseledBookshelfBlockEntity && (Boolean)this.j.getValue() != false || blockEntity instanceof JukeboxBlockEntity && (Boolean)this.v.getValue() != false;
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        StorageHighlight storageHighlight = this.bPlan();
        if (storageHighlight != null) {
            storageHighlight.tick(this.W);
        }
    }

    @SignedBody
    private void b() {
        if (!this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        StorageHighlight storageHighlight = this.bPlan();
        if (storageHighlight != null) {
            storageHighlight.draw(this.W);
        }
    }

    private void L(DrawContext drawContext, RenderTickCounter renderTickCounter) {
        if (!(((Boolean)this.g.getValue()).booleanValue() && this.isRuntimeActive() && this.isInGame())) {
            return;
        }
        StorageHighlight storageHighlight = this.bPlan();
        if (storageHighlight == null || !storageHighlight.scanned(StorageESP.mc.world) || StorageESP.mc.options.hudHidden) {
            return;
        }
        if ((drawContext = StreamProofRuntime.route(drawContext, true, false)) == null) {
            return;
        }
        storageHighlight.renderLabels(this.W, drawContext);
    }

    private StorageHighlight bPlan() {
        return i ? (L == null ? null : L.get()) : this.Q;
    }

    private StorageHighlight Y() {
        return i ? (F == null ? null : F.get()) : this.Q;
    }

    public static void useStreamedHighlight(Supplier<StorageHighlight> supplier, Supplier<StorageHighlight> supplier2) {
        if (!i) {
            throw new IllegalStateException("The streamed StorageESP host requires its bootstrap marker");
        }
        L = Objects.requireNonNull(supplier);
        F = Objects.requireNonNull(supplier2);
    }

    private static /* synthetic */ void U(StorageESP storageESP, Setting setting) {
        storageESP.addSetting(setting);
    }
}

