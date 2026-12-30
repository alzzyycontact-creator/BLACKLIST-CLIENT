package com.blacklist.loader.features;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** All renamed implementations remain loadable without initializing Minecraft. */
class RenamedFeatureTypesTest {
    @Test void renamedTypesRetainTheirPublicContracts() throws Exception {
        assertTrue(Class.forName("com.blacklist.loader.CropHarvest", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.automation.CropHarvestRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.automation.CropHarvestRuntime");
        assertTrue(Class.forName("com.blacklist.loader.BuildRun", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.automation.BuildRunRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.automation.BuildRunRuntime");
        assertTrue(Class.forName("com.blacklist.loader.CrystalPlanner", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.CrystalPlannerRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.CrystalPlannerRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ForwardTap", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.ForwardTapRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.ForwardTapRuntime");
        assertTrue(Class.forName("com.blacklist.loader.MaceFallSpoof", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.MaceFallSpoofRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.MaceFallSpoofRuntime");
        assertTrue(Class.forName("com.blacklist.loader.AnchorCycle", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.AnchorCycleRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.AnchorCycleRuntime");
        assertTrue(Class.forName("com.blacklist.loader.PlacementPick", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.PlacementPickRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.PlacementPickRuntime");
        assertTrue(Class.forName("com.blacklist.loader.FeatureBundle", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.CombatFeatureBundle", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.CombatFeatureBundle");
        assertTrue(Class.forName("com.blacklist.loader.MouseAssist", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.MouseAssistRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.MouseAssistRuntime");
        assertTrue(Class.forName("com.blacklist.loader.PickMargin", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.PickMarginRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.PickMarginRuntime");
        assertTrue(Class.forName("com.blacklist.loader.TotemGuard", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.TotemGuardRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.TotemGuardRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ModelSpin", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.ModelSpinRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.ModelSpinRuntime");
        assertTrue(Class.forName("com.blacklist.loader.RodThrow", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.RodThrowRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.RodThrowRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ShieldSwap", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.ShieldSwapRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.ShieldSwapRuntime");
        assertTrue(Class.forName("com.blacklist.loader.AnchorPress", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.AnchorPressRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.AnchorPressRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ClickCadence", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.ClickCadenceRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.ClickCadenceRuntime");
        assertTrue(Class.forName("com.blacklist.loader.CrystalRemoval", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.CrystalRemovalRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.CrystalRemovalRuntime");
        assertTrue(Class.forName("com.blacklist.loader.AuraControl", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.AuraControlRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.AuraControlRuntime");
        assertTrue(Class.forName("com.blacklist.loader.TotemHover", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.TotemHoverRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.TotemHoverRuntime");
        assertTrue(Class.forName("com.blacklist.loader.TrapPlan", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.TrapPlanRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.TrapPlanRuntime");
        assertTrue(Class.forName("com.blacklist.loader.CrystalTaps", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.combat.CrystalTapsRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.combat.CrystalTapsRuntime");
        assertTrue(Class.forName("com.blacklist.loader.SellRun", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.SellRunRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.SellRunRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ChestLoot", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.ChestLootRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.ChestLootRuntime");
        assertTrue(Class.forName("com.blacklist.loader.EvenOddRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.EvenOddRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.EvenOddRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.FortyFiveTenRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.FortyFiveTenRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.FortyFiveTenRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.PaySimulation", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.PaySimulationRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.PaySimulationRuntime");
        assertTrue(Class.forName("com.blacklist.loader.PaperRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.PaperRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.PaperRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.HigherLowerRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.HigherLowerRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.HigherLowerRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.FeatureBundle", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.DonutFeatureBundle", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.DonutFeatureBundle");
        assertTrue(Class.forName("com.blacklist.loader.FishingRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.FishingRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.FishingRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.BlackjackForceRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.BlackjackForceRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.BlackjackForceRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.HomeReplacer", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.HomeReplacerRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.HomeReplacerRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ArmorGameRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.ArmorGameRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.ArmorGameRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.MexicanJackRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.MexicanJackRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.MexicanJackRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ArrowRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.ArrowRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.ArrowRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.BaccaratRig", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.donut.BaccaratRigRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.donut.BaccaratRigRuntime");
        assertTrue(Class.forName("com.blacklist.loader.MovementDelay", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.gameplay.MovementDelayRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.gameplay.MovementDelayRuntime");
        assertTrue(Class.forName("com.blacklist.loader.InventoryWalk", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.gameplay.InventoryWalkRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.gameplay.InventoryWalkRuntime");
        assertTrue(Class.forName("com.blacklist.loader.FoodChoice", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.gameplay.FoodChoiceRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.gameplay.FoodChoiceRuntime");
        assertTrue(Class.forName("com.blacklist.loader.FallReports", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.gameplay.FallReportsRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.gameplay.FallReportsRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ArmorSwap", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.gameplay.ArmorSwapRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.gameplay.ArmorSwapRuntime");
        assertTrue(Class.forName("com.blacklist.loader.WaterDrain", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.gameplay.WaterDrainRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.gameplay.WaterDrainRuntime");
        assertTrue(Class.forName("com.blacklist.loader.VehicleBoost", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.gameplay.VehicleBoostRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.gameplay.VehicleBoostRuntime");
        assertTrue(Class.forName("com.blacklist.loader.DetachedCamera", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.gameplay.DetachedCameraRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.gameplay.DetachedCameraRuntime");
        assertTrue(Class.forName("com.blacklist.loader.GlyphField", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.GlyphFieldRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.GlyphFieldRuntime");
        assertTrue(Class.forName("com.blacklist.loader.RankStyle", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.RankStyleRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.RankStyleRuntime");
        assertTrue(Class.forName("com.blacklist.loader.StorageHighlight", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.StorageHighlightRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.StorageHighlightRuntime");
        assertTrue(Class.forName("com.blacklist.loader.SpawnerSurvey", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.SpawnerSurveyRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.SpawnerSurveyRuntime");
        assertTrue(Class.forName("com.blacklist.loader.PassageScan", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.PassageScanRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.PassageScanRuntime");
        assertTrue(Class.forName("com.blacklist.loader.SnowWeather", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.SnowWeatherRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.SnowWeatherRuntime");
        assertTrue(Class.forName("com.blacklist.loader.PearlField", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.PearlFieldRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.PearlFieldRuntime");
        assertTrue(Class.forName("com.blacklist.loader.Headwear", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.HeadwearRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.HeadwearRuntime");
        assertTrue(Class.forName("com.blacklist.loader.BaseSurvey", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.BaseSurveyRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.BaseSurveyRuntime");
        assertTrue(Class.forName("com.blacklist.loader.BodyCurves", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.BodyCurvesRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.BodyCurvesRuntime");
        assertTrue(Class.forName("com.blacklist.loader.LyricPlanes", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.LyricPlanesRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.LyricPlanesRuntime");
        assertTrue(Class.forName("com.blacklist.loader.TrainingDummy", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.TrainingDummyRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.TrainingDummyRuntime");
        assertTrue(Class.forName("com.blacklist.loader.SwingPose", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.SwingPoseRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.SwingPoseRuntime");
        assertTrue(Class.forName("com.blacklist.loader.HandEcho", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.HandEchoRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.HandEchoRuntime");
        assertTrue(Class.forName("com.blacklist.loader.LightSurvey", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.LightSurveyRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.LightSurveyRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ImpactBursts", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.ImpactBurstsRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.ImpactBurstsRuntime");
        assertTrue(Class.forName("com.blacklist.loader.CharacterBody", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.CharacterBodyRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.CharacterBodyRuntime");
        assertTrue(Class.forName("com.blacklist.loader.KillMessages", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.KillMessagesRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.KillMessagesRuntime");
        assertTrue(Class.forName("com.blacklist.loader.BlacklistSkyPass", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.BlacklistSkyPassRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.BlacklistSkyPassRuntime");
        assertTrue(Class.forName("com.blacklist.loader.JumpEffects", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.JumpEffectsRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.JumpEffectsRuntime");
        assertTrue(Class.forName("com.blacklist.loader.WalkChoreography", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.WalkChoreographyRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.WalkChoreographyRuntime");
        assertTrue(Class.forName("com.blacklist.loader.EmotePlayback", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.EmotePlaybackRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.EmotePlaybackRuntime");
        assertTrue(Class.forName("com.blacklist.loader.HandFlames", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.HandFlamesRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.HandFlamesRuntime");
        assertTrue(Class.forName("com.blacklist.loader.MotionBlurPass", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.MotionBlurPassRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.MotionBlurPassRuntime");
        assertTrue(Class.forName("com.blacklist.loader.SkinSwap", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.SkinSwapRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.SkinSwapRuntime");
        assertTrue(Class.forName("com.blacklist.loader.OreMarkers", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.OreMarkersRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.OreMarkersRuntime");
        assertTrue(Class.forName("com.blacklist.loader.Companion", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.CompanionRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.CompanionRuntime");
        assertTrue(Class.forName("com.blacklist.loader.WingPair", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.WingPairRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.WingPairRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ShoulderView", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.ShoulderViewRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.ShoulderViewRuntime");
        assertTrue(Class.forName("com.blacklist.loader.EntityTracers", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.EntityTracersRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.EntityTracersRuntime");
        assertTrue(Class.forName("com.blacklist.loader.NameplateLabels", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.NameplateLabelsRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.NameplateLabelsRuntime");
        assertTrue(Class.forName("com.blacklist.loader.SelectionOverlay", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.SelectionOverlayRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.SelectionOverlayRuntime");
        assertTrue(Class.forName("com.blacklist.loader.CustomSkyPass", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.CustomSkyPassRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.CustomSkyPassRuntime");
        assertTrue(Class.forName("com.blacklist.loader.WorldGrade", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.WorldGradeRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.WorldGradeRuntime");
        assertTrue(Class.forName("com.blacklist.loader.CometTrails", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.CometTrailsRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.CometTrailsRuntime");
        assertTrue(Class.forName("com.blacklist.loader.ChamsModels", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.ChamsModelsRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.ChamsModelsRuntime");
        assertTrue(Class.forName("com.blacklist.loader.MotionSurvey", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.MotionSurveyRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.MotionSurveyRuntime");
        assertTrue(Class.forName("com.blacklist.loader.CrosshairPainter", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.CrosshairPainterRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.CrosshairPainterRuntime");
        assertTrue(Class.forName("com.blacklist.loader.MapartFaces", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.MapartFacesRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.MapartFacesRuntime");
        assertTrue(Class.forName("com.blacklist.loader.BlacklistAppearance", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.BlacklistAppearanceRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.BlacklistAppearanceRuntime");
        assertTrue(Class.forName("com.blacklist.loader.StaffWatch", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.StaffWatchRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.StaffWatchRuntime");
        assertTrue(Class.forName("com.blacklist.loader.RemovalPolicy", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.RemovalPolicyRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.RemovalPolicyRuntime");
        assertTrue(Class.forName("com.blacklist.loader.HugCompanion", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.HugCompanionRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.HugCompanionRuntime");
        assertTrue(Class.forName("com.blacklist.loader.WaypointMarkers", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.WaypointMarkersRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.WaypointMarkersRuntime");
        assertTrue(Class.forName("com.blacklist.loader.EntityHighlight", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.EntityHighlightRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.EntityHighlightRuntime");
        assertTrue(Class.forName("com.blacklist.loader.CoinRing", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.CoinRingRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.CoinRingRuntime");
        assertTrue(Class.forName("com.blacklist.loader.FeatureBundle", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.RenderFeatureBundle", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.RenderFeatureBundle");
        assertTrue(Class.forName("com.blacklist.loader.FriendPair", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.FriendPairRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.FriendPairRuntime");
        assertTrue(Class.forName("com.blacklist.loader.PlayerTrails", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.render.PlayerTrailsRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.render.PlayerTrailsRuntime");
        assertTrue(Class.forName("com.blacklist.loader.BrightnessEffect", false, getClass().getClassLoader()).isAssignableFrom(
                Class.forName("com.blacklist.loader.features.brightness.BrightnessEffectRuntime", false, getClass().getClassLoader())), "com.blacklist.loader.features.brightness.BrightnessEffectRuntime");
    }
}
