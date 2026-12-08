/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.SusSurveyFactory
 */
package com.blacklist.module.modules.finding;

import com.blacklist.finding.FindingLight;
import com.blacklist.loader.ChunkSurvey;
import com.blacklist.loader.SusSurvey;
import com.blacklist.module.modules.finding.ChunkFinderModule;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class SusChunkFinder
extends ChunkFinderModule {
    private static final boolean z = SusChunkFinder.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SusSurvey> x;
    private static Supplier<SusSurvey> j;
    private final NumberSetting b = this.addSetting(new NumberSetting("Max Scan Y", "Highest growth/light height to inspect, capped at Y80", 80.0, -64.0, 80.0, 1.0));
    private final NumberSetting K = this.addSetting(new NumberSetting("Min Mature Clusters", "Visible mature amethyst required per chunk; natural geodes can match", 8.0, 1.0, 128.0, 1.0));
    private final NumberSetting T = this.addSetting(new NumberSetting("Min Mature Percent", "Mature clusters as a share of clusters plus buds", 80.0, 50.0, 100.0, 5.0));
    private final NumberSetting w = this.addSetting(new NumberSetting("Sensitivity", "Higher requires more evidence: 5 points per step", 3.0, 1.0, 10.0, 1.0));
    private final NumberSetting F = this.addSetting(new NumberSetting("Min Scan Y", "Lowest growth/light height", -64.0, -64.0, 80.0, 1.0));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Amethyst Light", "Received amethyst light and low-light peaks, including hidden block clues", true));
    private final BooleanSetting D = this.addSetting(new BooleanSetting("Kelp", "Tall or max-age kelp columns", true));
    private final BooleanSetting C = this.addSetting(new BooleanSetting("Bamboo", "Bamboo columns at least 12 blocks tall", true));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Berries", "Fully mature sweet berry bushes", true));
    private final BooleanSetting f = this.addSetting(new BooleanSetting("Vines", "Hanging vines at least 7 blocks long", true));
    private final BooleanSetting m = this.addSetting(new BooleanSetting("Dripstone", "Downward spikes at least 5 blocks long", true));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Smart Mode", "Combine neighbouring clue chunks into scored zones", true));
    private final NumberSetting G = this.addSetting(new NumberSetting("Merge Radius", "Chunk distance linking clues into zones", 1.0, 1.0, 4.0, 1.0));
    private final BooleanSetting J = this.addSetting(new BooleanSetting("Centroid Marker", "Show the centre of qualifying zones", true));
    private final SusSurvey c = z ? null : new com.blacklist.loader.features.render.w();
    private final View S = new View();

    public SusChunkFinder() {
        super("SusChunkFinder", "Marks spots where players might have been, using growth and light clues");
        FindingLight.initialize();
        for (Setting<?> setting : this.detectionSettings()) {
            setting.onChange(object -> this.resetScan("detection changed"));
        }
        this.G.visibleWhen(this.A::getValue);
        this.J.visibleWhen(this.A::getValue);
    }

    @Override
    public List<Setting<?>> detectionSettings() {
        return List.of(this.b, this.K, this.T, this.w, this.F, this.r, this.D, this.C, this.M, this.f, this.m, this.A, this.G);
    }

    @Override
    public List<Setting<?>> markerSettings() {
        ArrayList arrayList = new ArrayList(super.markerSettings());
        arrayList.add(this.J);
        return List.copyOf(arrayList);
    }

    @Override
    protected SusSurvey survey() {
        return z ? (x == null ? null : x.get()) : this.c;
    }

    @Override
    protected SusSurvey attachedSurvey() {
        return z ? (j == null ? null : j.get()) : this.c;
    }

    @Override
    protected ChunkSurvey.Host view() {
        return this.S;
    }

    public static void useStreamedSurvey(Supplier<SusSurvey> supplier, Supplier<SusSurvey> supplier2) {
        if (!z) {
            throw new IllegalStateException("The streamed SusChunkFinder host requires its bootstrap marker");
        }
        x = Objects.requireNonNull(supplier);
        j = Objects.requireNonNull(supplier2);
    }

    private final class View
    extends ChunkFinderModule.SharedView
    implements SusSurvey.Host {
        private View() {
        }

        @Override
        public int maximumScanY() {
            return ((Double)SusChunkFinder.this.b.getValue()).intValue();
        }

        @Override
        public int minimumScanY() {
            return ((Double)SusChunkFinder.this.F.getValue()).intValue();
        }

        @Override
        public int minimumMatureClusters() {
            return ((Double)SusChunkFinder.this.K.getValue()).intValue();
        }

        @Override
        public int minimumMaturePercent() {
            return ((Double)SusChunkFinder.this.T.getValue()).intValue();
        }

        @Override
        public int sensitivity() {
            return ((Double)SusChunkFinder.this.w.getValue()).intValue();
        }

        @Override
        public boolean amethystLight() {
            return (Boolean)SusChunkFinder.this.r.getValue();
        }

        @Override
        public boolean kelp() {
            return (Boolean)SusChunkFinder.this.D.getValue();
        }

        @Override
        public boolean bamboo() {
            return (Boolean)SusChunkFinder.this.C.getValue();
        }

        @Override
        public boolean berries() {
            return (Boolean)SusChunkFinder.this.M.getValue();
        }

        @Override
        public boolean vines() {
            return (Boolean)SusChunkFinder.this.f.getValue();
        }

        @Override
        public boolean dripstone() {
            return (Boolean)SusChunkFinder.this.m.getValue();
        }

        @Override
        public boolean smartMode() {
            return (Boolean)SusChunkFinder.this.A.getValue();
        }

        @Override
        public int mergeRadius() {
            return ((Double)SusChunkFinder.this.G.getValue()).intValue();
        }

        @Override
        public boolean centroidMarker() {
            return (Boolean)SusChunkFinder.this.J.getValue();
        }
    }
}

