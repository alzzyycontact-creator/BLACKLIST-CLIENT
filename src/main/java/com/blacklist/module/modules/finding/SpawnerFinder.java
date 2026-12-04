/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.SpawnerSurveyFactory
 */
package com.blacklist.module.modules.finding;

import com.blacklist.loader.ChunkSurvey;
import com.blacklist.loader.SpawnerSurvey;
import com.blacklist.module.modules.finding.ChunkFinderModule;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.Setting;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public final class SpawnerFinder
extends ChunkFinderModule {
    private static final boolean t = SpawnerFinder.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<SpawnerSurvey> g;
    private static Supplier<SpawnerSurvey> U;
    private final BooleanSetting c = this.addSetting(new BooleanSetting("Trial Spawners", "Also find received trial spawners", false));
    private final BooleanSetting A = this.addSetting(new BooleanSetting("Spawner Boxes", "Outline exact received spawner positions", true));
    private final BooleanSetting Y = this.addSetting(new BooleanSetting("Spawner Labels", "Received mob type, coordinates and distance", true));
    private final BooleanSetting K = this.addSetting(new BooleanSetting("Range Rings", "16-block reference ring; server activation ranges can differ", true));
    private final BooleanSetting f = this.addSetting(new BooleanSetting("Spawner Tracers", "Lines from the camera to exact spawner positions", false));
    private final SpawnerSurvey p = t ? null : new com.blacklist.loader.features.render.bh();
    private final View l = new View();

    public SpawnerFinder() {
        super("SpawnerFinder", "Highlights loaded spawners and shows what mob they spawn");
        this.c.onChange(bl -> this.resetScan("spawner types changed"));
    }

    @Override
    public List<Setting<?>> detectionSettings() {
        return List.of(this.c);
    }

    @Override
    public List<Setting<?>> markerSettings() {
        ArrayList arrayList = new ArrayList(super.markerSettings());
        arrayList.addAll(List.of(this.A, this.Y, this.K, this.f));
        return List.copyOf(arrayList);
    }

    @Override
    protected SpawnerSurvey survey() {
        return t ? (g == null ? null : g.get()) : this.p;
    }

    @Override
    protected SpawnerSurvey attachedSurvey() {
        return t ? (U == null ? null : U.get()) : this.p;
    }

    @Override
    protected ChunkSurvey.Host view() {
        return this.l;
    }

    public static void useStreamedSurvey(Supplier<SpawnerSurvey> supplier, Supplier<SpawnerSurvey> supplier2) {
        if (!t) {
            throw new IllegalStateException("The streamed SpawnerFinder host requires its bootstrap marker");
        }
        g = Objects.requireNonNull(supplier);
        U = Objects.requireNonNull(supplier2);
    }

    private final class View
    extends ChunkFinderModule.SharedView
    implements SpawnerSurvey.Host {
        private View() {
        }

        @Override
        public boolean trialSpawners() {
            return (Boolean)SpawnerFinder.this.c.getValue();
        }

        @Override
        public boolean spawnerBoxes() {
            return (Boolean)SpawnerFinder.this.A.getValue();
        }

        @Override
        public boolean spawnerLabels() {
            return (Boolean)SpawnerFinder.this.Y.getValue();
        }

        @Override
        public boolean rangeRings() {
            return (Boolean)SpawnerFinder.this.K.getValue();
        }

        @Override
        public boolean spawnerTracers() {
            return (Boolean)SpawnerFinder.this.f.getValue();
        }
    }
}

