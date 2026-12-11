/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.BaseSurveyFactory
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.block.BlockState
 *  net.minecraft.client.world.ClientWorld
 */
package com.blacklist.module.modules.finding;

import com.blacklist.loader.BaseSurvey;
import com.blacklist.loader.ChunkSurvey;
import com.blacklist.module.modules.finding.ChunkFinderModule;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.block.BlockState;
import net.minecraft.client.world.ClientWorld;

public final class BaseFinder
extends ChunkFinderModule {
    private static final boolean h = BaseFinder.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<BaseSurvey> Y;
    private static Supplier<BaseSurvey> P;
    private final ModeSetting R = this.addSetting(new ModeSetting("Detection", "Conservative: dedicated blocks. Balanced: storage plus utilities. Broad: more possible structures", "Balanced", "Conservative", "Balanced", "Broad"));
    private final NumberSetting z = this.addSetting(new NumberSetting("Min Storage", "Ordinary storage required in one 16-block height band; dedicated clues bypass this", 4.0, 1.0, 64.0, 1.0));
    private final NumberSetting D = this.addSetting(new NumberSetting("Min Utilities", "Crafting/workstation blocks supporting ordinary storage in Balanced detection", 2.0, 1.0, 32.0, 1.0));
    private final NumberSetting A = this.addSetting(new NumberSetting("Min Ender Chests", "Ender chests needed in one 16-block height band outside the End", 1.0, 1.0, 64.0, 1.0));
    private final NumberSetting M = this.addSetting(new NumberSetting("Min Scan Y", "Lowest received block height to inspect", -64.0, -64.0, 60.0, 1.0));
    private final NumberSetting g = this.addSetting(new NumberSetting("Max Scan Y", "Highest block height to inspect, capped at Y60", 60.0, -64.0, 60.0, 1.0));
    private final BooleanSetting G = this.addSetting(new BooleanSetting("Terrain Clues", "Include deepslate placement evidence in Broad detection; never proof on its own", true));
    private final BooleanSetting l = this.addSetting(new BooleanSetting("Base Boxes", "Outline the detected building evidence as well as its chunk", true));
    private final ModeSetting r = this.addSetting(new ModeSetting("Base Style", "Box style for the detected building evidence", "Box", "Box", "Corners", "Filled"));
    private final BooleanSetting U = this.addSetting(new BooleanSetting("Visibility Diagnostic", "Experimental received-data observations in latest.log; does not recover hidden blocks", false));
    private static BaseFinder m;
    private final BooleanSetting t = this.addSetting(new BooleanSetting("Honey Clues", "Full hives or nests after 10 seconds loaded; natural bee activity can qualify", true));
    // A second, independent read on the same chunks: how much of a real base is
    // sitting there, as a percentage. Storage, spawners, machines, lights and beds
    // each carry a weight, so three chests and a spawner outrank a handful of
    // torches. This is the percentage readout, kept inside Base Finding rather than
    // as a module of its own as the owner asked.
    private final BooleanSetting percentScore = this.addSetting(new BooleanSetting("Percent Score", "Score every chunk from its storage, spawners, machines, lights and beds", true));
    private final NumberSetting minPercent = this.addSetting(new NumberSetting("Min Percent", "Lowest chunk score that still draws", 35.0, 5.0, 100.0, 5.0));
    private final NumberSetting alertPercent = this.addSetting(new NumberSetting("Alert Percent", "Score that counts as a found base", 70.0, 20.0, 100.0, 5.0));
    private final BaseSurvey f = h ? null : new com.blacklist.loader.features.render.bt();
    private final View w = new View();

    public BaseFinder() {
        super("Base Finder", "Looks through loaded blocks for signs of a base");
        for (Setting<?> setting : this.detectionSettings()) {
            setting.onChange(object -> this.resetScan("detection changed"));
        }
        this.z.visibleWhen(() -> !((String)this.R.getValue()).equals("Conservative"));
        this.D.visibleWhen(() -> ((String)this.R.getValue()).equals("Balanced"));
        this.G.visibleWhen(() -> ((String)this.R.getValue()).equals("Broad"));
        this.r.visibleWhen(this.l::getValue);
        this.minPercent.visibleWhen(this.percentScore::getValue);
        this.alertPercent.visibleWhen(this.percentScore::getValue);
        m = this;
        this.U.onChange(bl -> {
            BaseSurvey baseSurvey = this.attachedSurvey();
            if (baseSurvey != null) {
                baseSurvey.diagnosticChanged(this.w);
            }
        });
        ClientChunkEvents.CHUNK_LOAD.register((clientWorld, worldChunk) -> {
            if (!this.C()) {
                return;
            }
            BaseSurvey baseSurvey = this.survey();
            if (baseSurvey != null) {
                baseSurvey.observeChunk(this.w, clientWorld, worldChunk);
            }
        });
    }

    @Override
    public List<Setting<?>> detectionSettings() {
        return List.of(this.R, this.z, this.D, this.A, this.M, this.g, this.G, this.t, this.percentScore, this.minPercent, this.alertPercent);
    }

    @Override
    public List<Setting<?>> markerSettings() {
        ArrayList arrayList = new ArrayList(super.markerSettings());
        arrayList.add(this.l);
        arrayList.add(this.r);
        return List.copyOf(arrayList);
    }

    public List<Setting<?>> diagnosticSettings() {
        return List.of(this.U);
    }

    /**
     * Observation used to be gated behind the visibility diagnostic, which is a debug
     * switch: with it off the finder never saw a single server update, so a base you
     * could see with your own eyes produced no score and no alert. Watching is not a
     * debug feature; it is the whole point of the module. The diagnostic now only adds
     * the extra logging.
     */
    private boolean C() {
        return this.isRuntimeActive();
    }

    public static void observeServerUpdate(ClientWorld clientWorld, BlockPos blockPos, BlockState blockState) {
        BaseFinder baseFinder = m;
        if (baseFinder == null || !baseFinder.C()) {
            return;
        }
        BaseSurvey baseSurvey = baseFinder.survey();
        if (baseSurvey != null) {
            baseSurvey.observeServerUpdate(baseFinder.w, clientWorld, blockPos, blockState);
        }
    }

    @Override
    public String getStatus() {
        BaseSurvey baseSurvey = this.attachedSurvey();
        boolean bl = baseSurvey != null && baseSurvey.diagnosticPaused();
        return super.getStatus() + (String)((Boolean)this.U.getValue() == false ? "" : (bl ? " \u00b7 diagnostic paused" : " \u00b7 diagnostic: " + (baseSurvey == null ? 0 : baseSurvey.diagnosticObservations()) + " observations"));
    }

    @Override
    protected BaseSurvey survey() {
        return h ? (Y == null ? null : Y.get()) : this.f;
    }

    @Override
    protected BaseSurvey attachedSurvey() {
        return h ? (P == null ? null : P.get()) : this.f;
    }

    @Override
    protected ChunkSurvey.Host view() {
        return this.w;
    }

    public static void useStreamedSurvey(Supplier<BaseSurvey> supplier, Supplier<BaseSurvey> supplier2) {
        if (!h) {
            throw new IllegalStateException("The streamed Base Finder host requires its bootstrap marker");
        }
        Y = Objects.requireNonNull(supplier);
        P = Objects.requireNonNull(supplier2);
    }

    private final class View
    extends ChunkFinderModule.SharedView
    implements BaseSurvey.Host {
        private View() {
            super();
        }

        @Override
        public String detection() {
            return (String)BaseFinder.this.R.getValue();
        }

        @Override
        public int minimumStorage() {
            return ((Double)BaseFinder.this.z.getValue()).intValue();
        }

        @Override
        public int minimumUtilities() {
            return ((Double)BaseFinder.this.D.getValue()).intValue();
        }

        @Override
        public int minimumEnderChests() {
            return ((Double)BaseFinder.this.A.getValue()).intValue();
        }

        @Override
        public int minimumScanY() {
            return ((Double)BaseFinder.this.M.getValue()).intValue();
        }

        @Override
        public int maximumScanY() {
            return ((Double)BaseFinder.this.g.getValue()).intValue();
        }

        @Override
        public boolean terrainClues() {
            return (Boolean)BaseFinder.this.G.getValue();
        }

        @Override
        public boolean honeyClues() {
            return (Boolean)BaseFinder.this.t.getValue();
        }

        @Override
        public boolean baseBoxes() {
            return (Boolean)BaseFinder.this.l.getValue();
        }

        @Override
        public String baseStyle() {
            return (String)BaseFinder.this.r.getValue();
        }

        @Override
        public boolean percentScore() {
            return (Boolean)BaseFinder.this.percentScore.getValue();
        }

        @Override
        public int minimumPercent() {
            return ((Double)BaseFinder.this.minPercent.getValue()).intValue();
        }

        @Override
        public int alertPercent() {
            return ((Double)BaseFinder.this.alertPercent.getValue()).intValue();
        }

        @Override
        public boolean visibilityDiagnostic() {
            return (Boolean)BaseFinder.this.U.getValue();
        }
    }
}

