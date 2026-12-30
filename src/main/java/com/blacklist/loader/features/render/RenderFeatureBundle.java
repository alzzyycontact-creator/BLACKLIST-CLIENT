package com.blacklist.loader.features.render;

import com.blacklist.loader.BaseSurvey;
import com.blacklist.loader.BodyCurves;
import com.blacklist.loader.BoneSpike;
import com.blacklist.loader.ChamsModels;
import com.blacklist.loader.CharacterBody;
import com.blacklist.loader.CoinRing;
import com.blacklist.loader.CometTrails;
import com.blacklist.loader.Companion;
import com.blacklist.loader.CrosshairPainter;
import com.blacklist.loader.CrystalModels;
import com.blacklist.loader.CustomSkyPass;
import com.blacklist.loader.DamageLabels;
import com.blacklist.loader.DropHighlight;
import com.blacklist.loader.EmotePlayback;
import com.blacklist.loader.EntityHighlight;
import com.blacklist.loader.EntityTracers;
import com.blacklist.loader.FeatureBundle;
import com.blacklist.loader.FriendPair;
import com.blacklist.loader.GlyphField;
import com.blacklist.loader.HandEcho;
import com.blacklist.loader.HandFlames;
import com.blacklist.loader.Headwear;
import com.blacklist.loader.HugCompanion;
import com.blacklist.loader.ImpactBursts;
import com.blacklist.loader.JumpEffects;
import com.blacklist.loader.KillFinishers;
import com.blacklist.loader.KillMessages;
import com.blacklist.loader.KnifeSkins;
import com.blacklist.loader.BlacklistAppearance;
import com.blacklist.loader.BlacklistSkyPass;
import com.blacklist.loader.LightSurvey;
import com.blacklist.loader.LyricPlanes;
import com.blacklist.loader.MapartFaces;
import com.blacklist.loader.MotionBlurPass;
import com.blacklist.loader.MotionSurvey;
import com.blacklist.loader.NameplateLabels;
import com.blacklist.loader.OreMarkers;
import com.blacklist.loader.PassageScan;
import com.blacklist.loader.PearlField;
import com.blacklist.loader.PlayerTrails;
import com.blacklist.loader.RankStyle;
import com.blacklist.loader.RemovalPolicy;
import com.blacklist.loader.SelectionOverlay;
import com.blacklist.loader.ShoulderView;
import com.blacklist.loader.SkinSwap;
import com.blacklist.loader.SnowWeather;
import com.blacklist.loader.SpawnerSurvey;
import com.blacklist.loader.StaffWatch;
import com.blacklist.loader.StorageHighlight;
import com.blacklist.loader.SusSurvey;
import com.blacklist.loader.SwingPose;
import com.blacklist.loader.TargetEffect;
import com.blacklist.loader.TrainingDummy;
import com.blacklist.loader.WalkChoreography;
import com.blacklist.loader.WaypointMarkers;
import com.blacklist.loader.WingPair;
import com.blacklist.loader.WorldGrade;

public final class RenderFeatureBundle
implements FeatureBundle {
    public <T extends AutoCloseable> T create(Class<T> clazz) {
        Object object = RenderFeatureBundle.d(clazz);
        return (T)(object == null ? null : (AutoCloseable)clazz.cast(object));
    }

    private static Object d(Class<?> clazz) {
        if (clazz == EntityHighlight.class) {
            return new EntityHighlightRuntime();
        }
        if (clazz == OreMarkers.class) {
            return new OreMarkersRuntime();
        }
        if (clazz == SnowWeather.class) {
            return new SnowWeatherRuntime();
        }
        if (clazz == EntityTracers.class) {
            return new EntityTracersRuntime();
        }
        if (clazz == NameplateLabels.class) {
            return new NameplateLabelsRuntime();
        }
        if (clazz == ChamsModels.class) {
            return new ChamsModelsRuntime();
        }
        if (clazz == CrystalModels.class) {
            return new c();
        }
        if (clazz == WalkChoreography.class) {
            return new WalkChoreographyRuntime();
        }
        if (clazz == EmotePlayback.class) {
            return new EmotePlaybackRuntime();
        }
        if (clazz == Companion.class) {
            return new CompanionRuntime();
        }
        if (clazz == CoinRing.class) {
            return new CoinRingRuntime();
        }
        if (clazz == DropHighlight.class) {
            return new x();
        }
        if (clazz == SwingPose.class) {
            return new SwingPoseRuntime();
        }
        if (clazz == RemovalPolicy.class) {
            return new RemovalPolicyRuntime();
        }
        if (clazz == ShoulderView.class) {
            return new ShoulderViewRuntime();
        }
        if (clazz == GlyphField.class) {
            return new GlyphFieldRuntime();
        }
        if (clazz == PearlField.class) {
            return new PearlFieldRuntime();
        }
        if (clazz == BlacklistSkyPass.class) {
            return new BlacklistSkyPassRuntime();
        }
        if (clazz == KnifeSkins.class) {
            return new o();
        }
        if (clazz == StorageHighlight.class) {
            return new StorageHighlightRuntime();
        }
        if (clazz == PlayerTrails.class) {
            return new PlayerTrailsRuntime();
        }
        if (clazz == ImpactBursts.class) {
            return new ImpactBurstsRuntime();
        }
        if (clazz == KillFinishers.class) {
            return new b();
        }
        if (clazz == DamageLabels.class) {
            return new u();
        }
        if (clazz == LyricPlanes.class) {
            return new LyricPlanesRuntime();
        }
        if (clazz == HandEcho.class) {
            return new HandEchoRuntime();
        }
        if (clazz == HandFlames.class) {
            return new HandFlamesRuntime();
        }
        if (clazz == CharacterBody.class) {
            return new CharacterBodyRuntime();
        }
        if (clazz == SkinSwap.class) {
            return new SkinSwapRuntime();
        }
        if (clazz == JumpEffects.class) {
            return new JumpEffectsRuntime();
        }
        if (clazz == SelectionOverlay.class) {
            return new SelectionOverlayRuntime();
        }
        if (clazz == TargetEffect.class) {
            return new g();
        }
        if (clazz == CometTrails.class) {
            return new CometTrailsRuntime();
        }
        if (clazz == WorldGrade.class) {
            return new WorldGradeRuntime();
        }
        if (clazz == MotionBlurPass.class) {
            return new MotionBlurPassRuntime();
        }
        if (clazz == StaffWatch.class) {
            return new StaffWatchRuntime();
        }
        if (clazz == CrosshairPainter.class) {
            return new CrosshairPainterRuntime();
        }
        if (clazz == CustomSkyPass.class) {
            return new CustomSkyPassRuntime();
        }
        if (clazz == Headwear.class) {
            return new HeadwearRuntime();
        }
        if (clazz == WingPair.class) {
            return new WingPairRuntime();
        }
        if (clazz == BoneSpike.class) {
            return new k();
        }
        if (clazz == BodyCurves.class) {
            return new BodyCurvesRuntime();
        }
        if (clazz == WaypointMarkers.class) {
            return new WaypointMarkersRuntime();
        }
        if (clazz == MapartFaces.class) {
            return new MapartFacesRuntime();
        }
        if (clazz == SusSurvey.class) {
            return new w();
        }
        if (clazz == SpawnerSurvey.class) {
            return new SpawnerSurveyRuntime();
        }
        if (clazz == BaseSurvey.class) {
            return new BaseSurveyRuntime();
        }
        if (clazz == LightSurvey.class) {
            return new LightSurveyRuntime();
        }
        if (clazz == MotionSurvey.class) {
            return new MotionSurveyRuntime();
        }
        if (clazz == PassageScan.class) {
            return new PassageScanRuntime();
        }
        if (clazz == BlacklistAppearance.class) {
            return new BlacklistAppearanceRuntime();
        }
        if (clazz == RankStyle.class) {
            return new RankStyleRuntime();
        }
        if (clazz == KillMessages.class) {
            return new KillMessagesRuntime();
        }
        if (clazz == TrainingDummy.class) {
            return new TrainingDummyRuntime();
        }
        if (clazz == FriendPair.class) {
            return new FriendPairRuntime();
        }
        if (clazz == HugCompanion.class) {
            return new HugCompanionRuntime();
        }
        return null;
    }
}

