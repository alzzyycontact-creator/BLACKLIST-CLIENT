/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents
 *  net.minecraft.client.MinecraftClient
 */
package com.blacklist.loader;

import com.blacklist.auth.LoaderDelivery;
import com.blacklist.bot.AnchorHunter;
import com.blacklist.bot.AreaMiner;
import com.blacklist.bot.AutoBuilder;
import com.blacklist.bot.ElytraPilot;
import com.blacklist.cosmetic.CryptoPets;
import com.blacklist.cosmetic.CrystalChams;
import com.blacklist.cosmetic.Pets;
import com.blacklist.cosmetic.WalkStyle;
import com.blacklist.material.SnowGround;
import com.blacklist.world.AirPlace;
import com.blacklist.world.AutoFarm;
import com.blacklist.world.AutoTunnel;
import com.blacklist.loader.AirPlacement;
import com.blacklist.loader.AnchorCycle;
import com.blacklist.loader.AnchorHunt;
import com.blacklist.loader.AnchorPlanner;
import com.blacklist.loader.AnchorPress;
import com.blacklist.loader.AppleChoice;
import com.blacklist.loader.AreaDig;
import com.blacklist.loader.ArmorGameRig;
import com.blacklist.loader.ArmorSwap;
import com.blacklist.loader.ArmourVisibility;
import com.blacklist.loader.ArrowRig;
import com.blacklist.loader.AspectTransform;
import com.blacklist.loader.AuraControl;
import com.blacklist.loader.BaccaratRig;
import com.blacklist.loader.BaseSurvey;
import com.blacklist.loader.BlackjackForceRig;
import com.blacklist.loader.BlackjackRig;
import com.blacklist.loader.BoatSteering;
import com.blacklist.loader.BodyCurves;
import com.blacklist.loader.BoneSpike;
import com.blacklist.loader.BridgePlanner;
import com.blacklist.loader.BrightnessEffect;
import com.blacklist.loader.BucketLanding;
import com.blacklist.loader.BuildRun;
import com.blacklist.loader.CameraSmoothing;
import com.blacklist.loader.CartShot;
import com.blacklist.loader.ChamsModels;
import com.blacklist.loader.CharacterBody;
import com.blacklist.loader.ChargeHop;
import com.blacklist.loader.ChestLoot;
import com.blacklist.loader.ClickCadence;
import com.blacklist.loader.CoinRing;
import com.blacklist.loader.CollisionBoost;
import com.blacklist.loader.CometTrails;
import com.blacklist.loader.Companion;
import com.blacklist.loader.CriticalJump;
import com.blacklist.loader.CropHarvest;
import com.blacklist.loader.CrosshairPainter;
import com.blacklist.loader.CrystalModels;
import com.blacklist.loader.CrystalPlanner;
import com.blacklist.loader.CrystalRemoval;
import com.blacklist.loader.CrystalTaps;
import com.blacklist.loader.CustomSkyPass;
import com.blacklist.loader.DamageLabels;
import com.blacklist.loader.DetachedCamera;
import com.blacklist.loader.DropHighlight;
import com.blacklist.loader.ElytraHold;
import com.blacklist.loader.ElytraLaunch;
import com.blacklist.loader.ElytraMaceRun;
import com.blacklist.loader.ElytraSwapCycle;
import com.blacklist.loader.EmotePlayback;
import com.blacklist.loader.EntityHighlight;
import com.blacklist.loader.EntityTracers;
import com.blacklist.loader.EvenOddRig;
import com.blacklist.loader.FallReports;
import com.blacklist.loader.FeatureBundle;
import com.blacklist.loader.FeatureSlot;
import com.blacklist.loader.FiftyFiftyRig;
import com.blacklist.loader.FishingRig;
import com.blacklist.loader.FlightControl;
import com.blacklist.loader.FoodChoice;
import com.blacklist.loader.FortyFiveTenRig;
import com.blacklist.loader.ForwardTap;
import com.blacklist.loader.FovTransform;
import com.blacklist.loader.FpsDisplay;
import com.blacklist.loader.FreelookOrbit;
import com.blacklist.loader.FriendPair;
import com.blacklist.loader.GlyphField;
import com.blacklist.loader.HandEcho;
import com.blacklist.loader.HandFlames;
import com.blacklist.loader.Headwear;
import com.blacklist.loader.HigherLowerRig;
import com.blacklist.loader.HomeReplacer;
import com.blacklist.loader.HorseRaceRig;
import com.blacklist.loader.HugCompanion;
import com.blacklist.loader.ImpactBursts;
import com.blacklist.loader.InventoryWalk;
import com.blacklist.loader.ItemPoseModel;
import com.blacklist.loader.JumpEffects;
import com.blacklist.loader.JumpRearm;
import com.blacklist.loader.KillFinishers;
import com.blacklist.loader.KillMessages;
import com.blacklist.loader.KnifeSkins;
import com.blacklist.loader.KnockbackScale;
import com.blacklist.loader.BlacklistAppearance;
import com.blacklist.loader.BlacklistSkyPass;
import com.blacklist.loader.LightSurvey;
import com.blacklist.loader.LoaderWorkspace;
import com.blacklist.loader.LungeCycle;
import com.blacklist.loader.LyricPlanes;
import com.blacklist.loader.MaceAssist;
import com.blacklist.loader.MaceFallSpoof;
import com.blacklist.loader.MapartFaces;
import com.blacklist.loader.MexicanJackRig;
import com.blacklist.loader.ModelSpin;
import com.blacklist.loader.MotionBlurPass;
import com.blacklist.loader.MotionHold;
import com.blacklist.loader.MotionSurvey;
import com.blacklist.loader.MouseAssist;
import com.blacklist.loader.MovementDelay;
import com.blacklist.loader.NameplateLabels;
import com.blacklist.loader.OrderRun;
import com.blacklist.loader.OreMarkers;
import com.blacklist.loader.PacketBacktrack;
import com.blacklist.loader.PaperRig;
import com.blacklist.loader.ParticleGrouping;
import com.blacklist.loader.PassageScan;
import com.blacklist.loader.PaySimulation;
import com.blacklist.loader.PearlField;
import com.blacklist.loader.PearlThrows;
import com.blacklist.loader.PickMargin;
import com.blacklist.loader.PilotFlight;
import com.blacklist.loader.PlacementPick;
import com.blacklist.loader.PlayerTrails;
import com.blacklist.loader.PulseRings;
import com.blacklist.loader.RangeLease;
import com.blacklist.loader.RankStyle;
import com.blacklist.loader.RemovalPolicy;
import com.blacklist.loader.RetainedGroup;
import com.blacklist.loader.RodThrow;
import com.blacklist.loader.RouletteRig;
import com.blacklist.loader.SelectionOverlay;
import com.blacklist.loader.SellRun;
import com.blacklist.loader.ShieldSwap;
import com.blacklist.loader.ShoulderView;
import com.blacklist.loader.SidebarLines;
import com.blacklist.loader.SkinSwap;
import com.blacklist.loader.SlowdownRules;
import com.blacklist.loader.SnowWeather;
import com.blacklist.loader.SpawnerDisguise;
import com.blacklist.loader.SpawnerSurvey;
import com.blacklist.loader.SpeedBoost;
import com.blacklist.loader.StaffWatch;
import com.blacklist.loader.StorageHighlight;
import com.blacklist.loader.StrafeOrbit;
import com.blacklist.loader.SusSurvey;
import com.blacklist.loader.SwingPose;
import com.blacklist.loader.TargetEffect;
import com.blacklist.loader.ToolSwitch;
import com.blacklist.loader.TotemGuard;
import com.blacklist.loader.TotemHover;
import com.blacklist.loader.TotemSwap;
import com.blacklist.loader.TrainingDummy;
import com.blacklist.loader.TrapDenial;
import com.blacklist.loader.TrapPlan;
import com.blacklist.loader.TriggerAim;
import com.blacklist.loader.TunnelDig;
import com.blacklist.loader.UseInterval;
import com.blacklist.loader.VehicleBoost;
import com.blacklist.loader.WalkChoreography;
import com.blacklist.loader.WaterDrain;
import com.blacklist.loader.WaterSurface;
import com.blacklist.loader.WaypointMarkers;
import com.blacklist.loader.WeatherEffect;
import com.blacklist.loader.WebPlan;
import com.blacklist.loader.WingPair;
import com.blacklist.loader.WorldGrade;
import com.blacklist.loader.ZoomMotion;
import com.blacklist.mapart.BlacklistMaparts;
import com.blacklist.module.Module;
import com.blacklist.module.ModuleEnvironment;
import com.blacklist.module.modules.casino.CasinoGames;
import com.blacklist.module.modules.combat.AimAssist;
import com.blacklist.module.modules.combat.AnchorMacro;
import com.blacklist.module.modules.combat.AnchorTap;
import com.blacklist.module.modules.combat.AntiKnockback;
import com.blacklist.module.modules.combat.AntiTrap;
import com.blacklist.module.modules.combat.AutoAnchor;
import com.blacklist.module.modules.combat.AutoCart;
import com.blacklist.module.modules.combat.AutoClicker;
import com.blacklist.module.modules.combat.AutoCrystal;
import com.blacklist.module.modules.combat.AutoTotem;
import com.blacklist.module.modules.combat.AutoTrap;
import com.blacklist.module.modules.combat.AutoWeb;
import com.blacklist.module.modules.combat.Backtrack;
import com.blacklist.module.modules.combat.Criticals;
import com.blacklist.module.modules.combat.CrystalOptimizer;
import com.blacklist.module.modules.combat.CrystalTap;
import com.blacklist.module.modules.combat.ElytraMace;
import com.blacklist.module.modules.combat.HitBoxes;
import com.blacklist.module.modules.combat.HoverTotem;
import com.blacklist.module.modules.combat.IgnoreEntity;
import com.blacklist.module.modules.combat.LungeSwap;
import com.blacklist.module.modules.combat.Mace;
import com.blacklist.module.modules.combat.MaceExploit;
import com.blacklist.module.modules.combat.Reach;
import com.blacklist.module.modules.combat.RodSwap;
import com.blacklist.module.modules.combat.ShieldBreaker;
import com.blacklist.module.modules.combat.SpinBot;
import com.blacklist.module.modules.combat.TotemHit;
import com.blacklist.module.modules.combat.TriggerBot;
import com.blacklist.module.modules.combat.WTap;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.finding.AutoSell;
import com.blacklist.module.modules.finding.BaseFinder;
import com.blacklist.module.modules.finding.HolesESP;
import com.blacklist.module.modules.finding.HomeMacro;
import com.blacklist.module.modules.finding.LightDebug;
import com.blacklist.module.modules.finding.MotionScanner;
import com.blacklist.module.modules.finding.OrderDropper;
import com.blacklist.module.modules.finding.SpawnerFinder;
import com.blacklist.module.modules.finding.SusChunkFinder;
import com.blacklist.module.modules.movement.AirStuck;
import com.blacklist.module.modules.movement.AutoElytraSwap;
import com.blacklist.module.modules.movement.AutoMLG;
import com.blacklist.module.modules.movement.AutoPearlCatch;
import com.blacklist.module.modules.movement.BoatFly;
import com.blacklist.module.modules.movement.ElytraHelper;
import com.blacklist.module.modules.movement.ElytraMotion;
import com.blacklist.module.modules.movement.EntitySpeed;
import com.blacklist.module.modules.movement.Fly;
import com.blacklist.module.modules.movement.GrimSpeed;
import com.blacklist.module.modules.movement.InventoryMove;
import com.blacklist.module.modules.movement.Jesus;
import com.blacklist.module.modules.movement.NoFall;
import com.blacklist.module.modules.movement.NoJumpDelay;
import com.blacklist.module.modules.movement.NoSlowdown;
import com.blacklist.module.modules.movement.Scaffold;
import com.blacklist.module.modules.movement.Speed;
import com.blacklist.module.modules.movement.TargetStrafe;
import com.blacklist.module.modules.movement.WindChargeHop;
import com.blacklist.module.modules.player.AutoArmor;
import com.blacklist.module.modules.player.AutoDrain;
import com.blacklist.module.modules.player.AutoEat;
import com.blacklist.module.modules.player.AutoGG;
import com.blacklist.module.modules.player.AutoGap;
import com.blacklist.module.modules.player.AutoTool;
import com.blacklist.module.modules.player.ChestStealer;
import com.blacklist.module.modules.player.FakeFps;
import com.blacklist.module.modules.player.FakeFriends;
import com.blacklist.module.modules.player.FakeGirlfriend;
import com.blacklist.module.modules.player.FakeLag;
import com.blacklist.module.modules.player.FakePay;
import com.blacklist.module.modules.player.FakePlayer;
import com.blacklist.module.modules.player.FakeRank;
import com.blacklist.module.modules.player.FakeScoreboard;
import com.blacklist.module.modules.player.FakeSpawner;
import com.blacklist.module.modules.player.FastUse;
import com.blacklist.module.modules.player.Freecam;
import com.blacklist.module.modules.player.SmoothCamera;
import com.blacklist.module.modules.render.Animations;
import com.blacklist.module.modules.render.BlockOverlay;
import com.blacklist.module.modules.render.Boobs;
import com.blacklist.module.modules.render.Chams;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.ClickPulse;
import com.blacklist.module.modules.render.CustomCrosshair;
import com.blacklist.module.modules.render.CustomFOV;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.DamageMarkers;
import com.blacklist.module.modules.render.ESP;
import com.blacklist.module.modules.render.EchoHand;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.modules.render.FlameHands;
import com.blacklist.module.modules.render.Freelook;
import com.blacklist.module.modules.render.Fullbright;
import com.blacklist.module.modules.render.HeadlessKorblox;
import com.blacklist.module.modules.render.HideArmour;
import com.blacklist.module.modules.render.HitFX;
import com.blacklist.module.modules.render.ItemESP;
import com.blacklist.module.modules.render.ItemPhysic;
import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.module.modules.render.KillFX;
import com.blacklist.module.modules.render.Mimic;
import com.blacklist.module.modules.render.LineGlyphs;
import com.blacklist.module.modules.render.MotionBlur;
import com.blacklist.module.modules.render.Nametags;
import com.blacklist.module.modules.render.NoWeather;
import com.blacklist.module.modules.render.ParticleRemover;
import com.blacklist.module.modules.render.PearlParticles;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.modules.render.Removals;
import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.module.modules.render.StaffList;
import com.blacklist.module.modules.render.StorageESP;
import com.blacklist.module.modules.render.StretchedRes;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.TargetAura;
import com.blacklist.module.modules.render.Tracers;
import com.blacklist.module.modules.render.Trails;
import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.module.modules.render.WorldLyrics;
import com.blacklist.module.modules.render.XRay;
import com.blacklist.module.modules.render.Zoom;
import com.blacklist.render.BlacklistLog;
import com.blacklist.waypoint.Waypoints;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.ScheduledThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.MinecraftClient;

public final class StreamedVisuals
implements AutoCloseable {
    private final ScheduledThreadPoolExecutor b;
    private final List<Binding<?>> k = new ArrayList();
    private final List<Bundle> S = new ArrayList<Bundle>();
    private Object j;
    private Member<Headwear> Z;
    private static volatile long w;

    public StreamedVisuals(LoaderWorkspace loaderWorkspace) {
        this.b = new ScheduledThreadPoolExecutor(2, runnable -> {
            Thread thread = new Thread(runnable, "Blacklist-visual-delivery");
            thread.setDaemon(true);
            return thread;
        });
        this.b.setRemoveOnCancelPolicy(true);
        Binding<FovTransform> binding = this.E(loaderWorkspace.getModule(CustomFOV.class), "custom-fov", FovTransform.class);
        Binding<WeatherEffect> binding2 = this.E(loaderWorkspace.getModule(NoWeather.class), "no-weather", WeatherEffect.class);
        Binding<BrightnessEffect> binding3 = this.E(loaderWorkspace.getModule(Fullbright.class), "fullbright", BrightnessEffect.class);
        CustomFOV.useStreamedTransform(binding::current);
        NoWeather.useStreamedEffect(binding2::current);
        Fullbright.useStreamedEffect(binding3::current, binding3::suspend);
        Bundle bundle = this.q("visuals");
        ItemPhysic.useStreamedPose(bundle.member(loaderWorkspace.getModule(ItemPhysic.class), ItemPoseModel.class)::current);
        StretchedRes.useStreamedTransform(bundle.member(loaderWorkspace.getModule(StretchedRes.class), AspectTransform.class)::current);
        ParticleRemover.useStreamedGrouping(bundle.member(loaderWorkspace.getModule(ParticleRemover.class), ParticleGrouping.class)::current);
        HideArmour.useStreamedVisibility(bundle.member(loaderWorkspace.getModule(HideArmour.class), ArmourVisibility.class)::current);
        FakeFps.useStreamedDisplay(bundle.member(loaderWorkspace.getModule(FakeFps.class), FpsDisplay.class)::current);
        FakeScoreboard.useStreamedLines(bundle.member(loaderWorkspace.getModule(FakeScoreboard.class), SidebarLines.class)::current);
        Zoom.useStreamedMotion(bundle.member(loaderWorkspace.getModule(Zoom.class), ZoomMotion.class)::current);
        ClickPulse.useStreamedRings(bundle.member(loaderWorkspace.getModule(ClickPulse.class), PulseRings.class)::current);
        Freelook.useStreamedOrbit(bundle.member(loaderWorkspace.getModule(Freelook.class), FreelookOrbit.class)::current);
        SmoothCamera.useStreamedMotion(bundle.member(loaderWorkspace.getModule(SmoothCamera.class), CameraSmoothing.class)::current);
        Bundle bundle2 = this.q("gameplay");
        TriggerBot.useStreamedAim(bundle2.member(loaderWorkspace.getModule(TriggerBot.class), TriggerAim.class)::current);
        NoSlowdown.useStreamedRules(bundle2.member(loaderWorkspace.getModule(NoSlowdown.class), SlowdownRules.class)::current);
        AirStuck.useStreamedHold(bundle2.member(loaderWorkspace.getModule(AirStuck.class), MotionHold.class)::current);
        EntitySpeed.useStreamedBoost(bundle2.member(loaderWorkspace.getModule(EntitySpeed.class), VehicleBoost.class)::current);
        NoJumpDelay.useStreamedRearm(bundle2.member(loaderWorkspace.getModule(NoJumpDelay.class), JumpRearm.class)::current);
        Jesus.useStreamedSurface(bundle2.member(loaderWorkspace.getModule(Jesus.class), WaterSurface.class)::current);
        Member<FlightControl> member = bundle2.member(loaderWorkspace.getModule(Fly.class), FlightControl.class);
        Fly.useStreamedFlight(member::current, member::attached);
        FastUse.useStreamedInterval(bundle2.member(loaderWorkspace.getModule(FastUse.class), UseInterval.class)::current);
        AntiKnockback.useStreamedScaling(bundle2.member(loaderWorkspace.getModule(AntiKnockback.class), KnockbackScale.class)::current);
        this.x(loaderWorkspace, bundle2);
        Bundle bundle3 = this.q("combat");
        this.C(loaderWorkspace, bundle3);
        this.i(loaderWorkspace, this.q("render"));
        this.N(loaderWorkspace, this.q("automation"));
        this.L(loaderWorkspace, this.q("donut"));
        ClientLifecycleEvents.CLIENT_STOPPING.register(minecraftClient -> this.close());
    }

    private void x(LoaderWorkspace loaderWorkspace, Bundle bundle) {
        Member<SpeedBoost> member = bundle.member(loaderWorkspace.getModule(Speed.class), SpeedBoost.class);
        Speed.useStreamedBoost(member::current, member::attached);
        Member<CollisionBoost> member2 = bundle.member(loaderWorkspace.getModule(GrimSpeed.class), CollisionBoost.class);
        GrimSpeed.useStreamedBoost(member2::current, member2::attached);
        Member<StrafeOrbit> member3 = bundle.member(loaderWorkspace.getModule(TargetStrafe.class), StrafeOrbit.class);
        TargetStrafe.useStreamedOrbit(member3::current, member3::attached);
        Member<BridgePlanner> member4 = bundle.member(loaderWorkspace.getModule(Scaffold.class), BridgePlanner.class);
        Scaffold.useStreamedPlanner(member4::current, member4::attached);
        Member<FallReports> member5 = bundle.member(loaderWorkspace.getModule(NoFall.class), FallReports.class);
        NoFall.useStreamedReports(member5::current, member5::attached);
        Member<InventoryWalk> member6 = bundle.member(loaderWorkspace.getModule(InventoryMove.class), InventoryWalk.class);
        InventoryMove.useStreamedWalk(member6::current, member6::attached);
        Member<BoatSteering> member7 = bundle.member(loaderWorkspace.getModule(BoatFly.class), BoatSteering.class);
        BoatFly.useStreamedSteering(member7::current, member7::attached);
        Member<ElytraHold> member8 = bundle.member(loaderWorkspace.getModule(ElytraMotion.class), ElytraHold.class);
        ElytraMotion.useStreamedHold(member8::current, member8::attached);
        Member<ElytraLaunch> member9 = bundle.member(loaderWorkspace.getModule(ElytraHelper.class), ElytraLaunch.class);
        ElytraHelper.useStreamedLaunch(member9::current, member9::attached);
        Member<PearlThrows> member10 = bundle.member(loaderWorkspace.getModule(AutoPearlCatch.class), PearlThrows.class);
        AutoPearlCatch.useStreamedThrows(member10::current, member10::attached);
        Member<ElytraSwapCycle> member11 = bundle.member(loaderWorkspace.getModule(AutoElytraSwap.class), ElytraSwapCycle.class);
        AutoElytraSwap.useStreamedCycle(member11::current, member11::attached);
        Member<ChargeHop> member12 = bundle.member(loaderWorkspace.getModule(WindChargeHop.class), ChargeHop.class);
        WindChargeHop.useStreamedHop(member12::current, member12::attached);
        Member<BucketLanding> member13 = bundle.member(loaderWorkspace.getModule(AutoMLG.class), BucketLanding.class);
        AutoMLG.useStreamedLanding(member13::current, member13::attached);
        Member<DetachedCamera> member14 = bundle.member(loaderWorkspace.getModule(Freecam.class), DetachedCamera.class);
        Freecam.useStreamedCamera(member14::current, member14::attached);
        Member<MovementDelay> member15 = bundle.member(loaderWorkspace.getModule(FakeLag.class), MovementDelay.class);
        FakeLag.useStreamedLag(member15::current, member15::attached);
        Member<ArmorSwap> member16 = bundle.member(loaderWorkspace.getModule(AutoArmor.class), ArmorSwap.class);
        AutoArmor.useStreamedSwap(member16::current, member16::attached);
        Member<FoodChoice> member17 = bundle.member(loaderWorkspace.getModule(AutoEat.class), FoodChoice.class);
        AutoEat.useStreamedFood(member17::current);
        Member<AppleChoice> member18 = bundle.member(loaderWorkspace.getModule(AutoGap.class), AppleChoice.class);
        AutoGap.useStreamedApple(member18::current);
        Member<WaterDrain> member19 = bundle.member(loaderWorkspace.getModule(AutoDrain.class), WaterDrain.class);
        AutoDrain.useStreamedDrain(member19::current, member19::attached);
    }

    private void C(LoaderWorkspace loaderWorkspace, Bundle bundle) {
        Member<AuraControl> member = bundle.member(loaderWorkspace.getModule(Aura.class), AuraControl.class);
        Aura.useStreamedControl(member::current, member::attached);
        Member<PacketBacktrack> member2 = bundle.member(loaderWorkspace.getModule(Backtrack.class), PacketBacktrack.class);
        Backtrack.useStreamedBacktrack(member2::current, member2::attached);
        Criticals.useStreamedJump(bundle.member(loaderWorkspace.getModule(Criticals.class), CriticalJump.class)::current);
        Member<TotemGuard> member3 = bundle.member(loaderWorkspace.getModule(AutoTotem.class), TotemGuard.class);
        AutoTotem.useStreamedGuard(member3::current, member3::attached);
        HoverTotem.useStreamedHover(bundle.member(loaderWorkspace.getModule(HoverTotem.class), TotemHover.class)::current);
        Member<MaceAssist> member4 = bundle.member(loaderWorkspace.getModule(Mace.class), MaceAssist.class);
        Mace.useStreamedAssist(member4::current, member4::attached);
        Member<ElytraMaceRun> member5 = bundle.member(loaderWorkspace.getModule(ElytraMace.class), ElytraMaceRun.class);
        ElytraMace.useStreamedRun(member5::current, member5::attached);
        Member<LungeCycle> member6 = bundle.member(loaderWorkspace.getModule(LungeSwap.class), LungeCycle.class);
        LungeSwap.useStreamedCycle(member6::current, member6::attached);
        TotemHit.useStreamedSwap(bundle.member(loaderWorkspace.getModule(TotemHit.class), TotemSwap.class)::current);
        Member<ShieldSwap> member7 = bundle.member(loaderWorkspace.getModule(ShieldBreaker.class), ShieldSwap.class);
        ShieldBreaker.useStreamedSwap(member7::current, member7::attached);
        Member<RodThrow> member8 = bundle.member(loaderWorkspace.getModule(RodSwap.class), RodThrow.class);
        RodSwap.useStreamedThrow(member8::current, member8::attached);
        Member<RangeLease> member9 = bundle.member(loaderWorkspace.getModule(Reach.class), RangeLease.class);
        Reach.useStreamedLease(member9::current, member9::attached);
        HitBoxes.useStreamedMargin(bundle.member(loaderWorkspace.getModule(HitBoxes.class), PickMargin.class)::current);
        Member<ClickCadence> member10 = bundle.member(loaderWorkspace.getModule(AutoClicker.class), ClickCadence.class);
        AutoClicker.useStreamedCadence(member10::current, member10::attached);
        Member<CrystalPlanner> member11 = bundle.member(loaderWorkspace.getModule(AutoCrystal.class), CrystalPlanner.class);
        AutoCrystal.useStreamedPlanner(member11::current, member11::attached);
        CrystalOptimizer.useStreamedRemoval(bundle.member(loaderWorkspace.getModule(CrystalOptimizer.class), CrystalRemoval.class)::current);
        Member<AnchorCycle> member12 = bundle.member(loaderWorkspace.getModule(AnchorTap.class), AnchorCycle.class);
        AnchorTap.useStreamedCycle(member12::current, member12::attached);
        Member<AnchorPress> member13 = bundle.member(loaderWorkspace.getModule(AnchorMacro.class), AnchorPress.class);
        AnchorMacro.useStreamedPress(member13::current, member13::attached);
        Member<AnchorPlanner> member14 = bundle.member(loaderWorkspace.getModule(AutoAnchor.class), AnchorPlanner.class);
        AutoAnchor.useStreamedPlanner(member14::current, member14::attached);
        Member<CartShot> member15 = bundle.member(loaderWorkspace.getModule(AutoCart.class), CartShot.class);
        AutoCart.useStreamedShot(member15::current, member15::attached);
        AntiTrap.useStreamedDenial(bundle.member(loaderWorkspace.getModule(AntiTrap.class), TrapDenial.class)::current);
        AutoWeb.useStreamedPlan(bundle.member(loaderWorkspace.getModule(AutoWeb.class), WebPlan.class)::current);
        Member<TrapPlan> member16 = bundle.member(loaderWorkspace.getModule(AutoTrap.class), TrapPlan.class);
        AutoTrap.useStreamedPlan(member16::current, member16::attached);
        IgnoreEntity.useStreamedPick(bundle.member(loaderWorkspace.getModule(IgnoreEntity.class), PlacementPick.class)::current);
        Member<MouseAssist> member17 = bundle.member(loaderWorkspace.getModule(AimAssist.class), MouseAssist.class);
        AimAssist.useStreamedAssist(member17::current, member17::attached);
        Member<ForwardTap> member18 = bundle.member(loaderWorkspace.getModule(WTap.class), ForwardTap.class);
        WTap.useStreamedTap(member18::current, member18::attached);
        MaceExploit.useStreamedSpoof(bundle.member(loaderWorkspace.getModule(MaceExploit.class), MaceFallSpoof.class)::current);
        SpinBot.useStreamedSpin(bundle.member(loaderWorkspace.getModule(SpinBot.class), ModelSpin.class)::current);
        Member<CrystalTaps> member19 = bundle.member(loaderWorkspace.getModule(CrystalTap.class), CrystalTaps.class);
        CrystalTap.useStreamedTaps(member19::current, member19::attached);
    }

    private void i(LoaderWorkspace loaderWorkspace, Bundle bundle) {
        Member<EntityHighlight> member = bundle.member(loaderWorkspace.getModule(ESP.class), EntityHighlight.class);
        ESP.useStreamedHighlight(member::current, member::attached);
        Member<OreMarkers> member2 = bundle.member(loaderWorkspace.getModule(XRay.class), OreMarkers.class);
        XRay.useStreamedMarkers(member2::current, member2::attached);
        Member<SnowWeather> member3 = bundle.member(loaderWorkspace.getModule(SnowGround.class), SnowWeather.class);
        SnowGround.useStreamedWeather(member3::current, member3::attached);
        Tracers.useStreamedTracers(bundle.member(loaderWorkspace.getModule(Tracers.class), EntityTracers.class)::current);
        Member<NameplateLabels> member4 = bundle.member(loaderWorkspace.getModule(Nametags.class), NameplateLabels.class);
        Nametags.useStreamedLabels(member4::current, member4::attached);
        Member<ChamsModels> member5 = bundle.member(loaderWorkspace.getModule(Chams.class), ChamsModels.class);
        Chams.useStreamedModels(member5::current, member5::attached);
        Member<CrystalModels> member6 = bundle.member(loaderWorkspace.getModule(CrystalChams.class), CrystalModels.class);
        CrystalChams.useStreamedModels(member6::current, member6::attached);
        WalkStyle.useStreamedChoreography(bundle.member(loaderWorkspace.getModule(WalkStyle.class), WalkChoreography.class)::current);
        Member<EmotePlayback> member7 = bundle.member(loaderWorkspace.getModule(Emotes.class), EmotePlayback.class);
        Emotes.useStreamedPlayback(member7::current, member7::attached);
        Member<Companion> member8 = bundle.member(loaderWorkspace.getModule(Pets.class), Companion.class);
        Pets.useStreamedCompanion(member8::current, member8::attached);
        Member<CoinRing> member9 = bundle.member(loaderWorkspace.getModule(CryptoPets.class), CoinRing.class);
        CryptoPets.useStreamedRing(member9::current, member9::attached);
        ItemESP.useStreamedDrops(bundle.member(loaderWorkspace.getModule(ItemESP.class), DropHighlight.class)::current);
        Member<SwingPose> member10 = bundle.member(loaderWorkspace.getModule(Animations.class), SwingPose.class);
        Animations.useStreamedPose(member10::current, member10::attached);
        Removals.useStreamedPolicy(bundle.member(loaderWorkspace.getModule(Removals.class), RemovalPolicy.class)::current);
        Ui3D.useStreamedView(bundle.member(loaderWorkspace.getModule(Ui3D.class), ShoulderView.class)::current);
        Member<GlyphField> member11 = bundle.member(loaderWorkspace.getModule(LineGlyphs.class), GlyphField.class);
        LineGlyphs.useStreamedField(member11::current, member11::attached);
        Member<PearlField> member12 = bundle.member(loaderWorkspace.getModule(PearlParticles.class), PearlField.class);
        PearlParticles.useStreamedField(member12::current, member12::attached);
        Member<BlacklistSkyPass> member13 = bundle.member(loaderWorkspace.getModule(SkyShader.class), BlacklistSkyPass.class);
        SkyShader.useStreamedPass(member13::current, member13::attached);
        Member<KnifeSkins> member14 = bundle.member(loaderWorkspace.getModule(SwordModels.class), KnifeSkins.class);
        SwordModels.useStreamedKnives(member14::current, member14::attached);
        Member<StorageHighlight> member15 = bundle.member(loaderWorkspace.getModule(StorageESP.class), StorageHighlight.class);
        StorageESP.useStreamedHighlight(member15::current, member15::attached);
        Member<PlayerTrails> member16 = bundle.member(loaderWorkspace.getModule(Trails.class), PlayerTrails.class);
        Trails.useStreamedTrails(member16::current, member16::attached);
        Member<ImpactBursts> member17 = bundle.member(loaderWorkspace.getModule(HitFX.class), ImpactBursts.class);
        HitFX.useStreamedBursts(member17::current, member17::attached);
        Member<KillFinishers> member18 = bundle.member(loaderWorkspace.getModule(KillFX.class), KillFinishers.class);
        KillFX.useStreamedFinishers(member18::current, member18::attached);
        Member<DamageLabels> member19 = bundle.member(loaderWorkspace.getModule(DamageMarkers.class), DamageLabels.class);
        DamageMarkers.useStreamedLabels(member19::current, member19::attached);
        Member<LyricPlanes> member20 = bundle.member(loaderWorkspace.getModule(WorldLyrics.class), LyricPlanes.class);
        WorldLyrics.useStreamedPlanes(member20::current, member20::attached);
        Member<HandEcho> member21 = bundle.member(loaderWorkspace.getModule(EchoHand.class), HandEcho.class);
        EchoHand.useStreamedEcho(member21::current, member21::attached);
        Member<HandFlames> member22 = bundle.member(loaderWorkspace.getModule(FlameHands.class), HandFlames.class);
        FlameHands.useStreamedFlames(member22::current, member22::attached);
        PlayerModel.useStreamedBody(bundle.member(loaderWorkspace.getModule(PlayerModel.class), CharacterBody.class)::current);
        Member<SkinSwap> member23 = bundle.menuMember(loaderWorkspace.getModule(SkinChanger.class), SkinSwap.class, false);
        SkinChanger.useStreamedSwap(member23::current, member23::attached);
        Member<JumpEffects> member24 = bundle.member(loaderWorkspace.getModule(JumpFX.class), JumpEffects.class);
        JumpFX.useStreamedEffects(member24::current, member24::attached);
        Member<SelectionOverlay> member25 = bundle.member(loaderWorkspace.getModule(BlockOverlay.class), SelectionOverlay.class);
        BlockOverlay.useStreamedOverlay(member25::current, member25::attached);
        Member<TargetEffect> member26 = bundle.member(loaderWorkspace.getModule(TargetAura.class), TargetEffect.class);
        TargetAura.useStreamedEffect(member26::current, member26::attached);
        Member<CometTrails> member27 = bundle.member(loaderWorkspace.getModule(SelfVisuals.class), CometTrails.class);
        SelfVisuals.useStreamedComets(member27::current, member27::attached);
        Member<WorldGrade> member28 = bundle.member(loaderWorkspace.getModule(WorldColor.class), WorldGrade.class);
        WorldColor.useStreamedGrade(member28::current, member28::attached);
        Member<MotionBlurPass> member29 = bundle.member(loaderWorkspace.getModule(MotionBlur.class), MotionBlurPass.class);
        MotionBlur.useStreamedPass(member29::current, member29::attached);
        Member<StaffWatch> member30 = bundle.member(loaderWorkspace.getModule(StaffList.class), StaffWatch.class);
        StaffList.useStreamedWatch(member30::current, member30::attached);
        Member<CrosshairPainter> member31 = bundle.member(loaderWorkspace.getModule(CustomCrosshair.class), CrosshairPainter.class);
        CustomCrosshair.useStreamedPainter(member31::current, member31::attached);
        Member<CustomSkyPass> member32 = bundle.member(loaderWorkspace.getModule(CustomSky.class), CustomSkyPass.class);
        CustomSky.useStreamedPass(member32::current, member32::attached);
        Member<Headwear> member33 = bundle.menuMember(loaderWorkspace.getModule(ChinaHat.class), Headwear.class, true);
        ChinaHat.useStreamedHats(member33::current, member33::attached);
        this.Z = member33;
        Member<WingPair> member34 = bundle.menuMember(loaderWorkspace.getModule(Wings.class), WingPair.class, false);
        Wings.useStreamedPair(member34::current, member34::attached);
        HeadlessKorblox.useStreamedSpike(bundle.menuMember(loaderWorkspace.getModule(HeadlessKorblox.class), BoneSpike.class, false)::current);
        Member<BodyCurves> member35 = bundle.menuMember(loaderWorkspace.getModule(Boobs.class), BodyCurves.class, false);
        Boobs.useStreamedCurves(member35::current, member35::attached);
        Waypoints.useStreamedMarkers(bundle.member(loaderWorkspace.getModule(Waypoints.class), WaypointMarkers.class)::current);
        Member<MapartFaces> member36 = bundle.member(loaderWorkspace.getModule(BlacklistMaparts.class), MapartFaces.class);
        BlacklistMaparts.useStreamedFaces(member36::current, member36::attached);
        Member<SusSurvey> member37 = bundle.member(loaderWorkspace.getModule(SusChunkFinder.class), SusSurvey.class);
        SusChunkFinder.useStreamedSurvey(member37::current, member37::attached);
        Member<SpawnerSurvey> member38 = bundle.member(loaderWorkspace.getModule(SpawnerFinder.class), SpawnerSurvey.class);
        SpawnerFinder.useStreamedSurvey(member38::current, member38::attached);
        Member<BaseSurvey> member39 = bundle.member(loaderWorkspace.getModule(BaseFinder.class), BaseSurvey.class);
        BaseFinder.useStreamedSurvey(member39::current, member39::attached);
        Member<LightSurvey> member40 = bundle.member(loaderWorkspace.getModule(LightDebug.class), LightSurvey.class);
        LightDebug.useStreamedSurvey(member40::current, member40::attached);
        Member<MotionSurvey> member41 = bundle.member(loaderWorkspace.getModule(MotionScanner.class), MotionSurvey.class);
        MotionScanner.useStreamedSurvey(member41::current, member41::attached);
        Member<PassageScan> member42 = bundle.member(loaderWorkspace.getModule(HolesESP.class), PassageScan.class);
        HolesESP.useStreamedScan(member42::current, member42::attached);
        Member<BlacklistAppearance> member43 = bundle.setupMember(loaderWorkspace.getModule(Blacklist.class), BlacklistAppearance.class);
        Blacklist.useStreamedAppearance(member43::current, member43::attached);
        Member<RankStyle> member44 = bundle.member(loaderWorkspace.getModule(FakeRank.class), RankStyle.class);
        FakeRank.useStreamedStyle(member44::current, member44::attached);
        Member<KillMessages> member45 = bundle.member(loaderWorkspace.getModule(AutoGG.class), KillMessages.class);
        AutoGG.useStreamedMessages(member45::current, member45::attached);
        Member<TrainingDummy> member46 = bundle.member(loaderWorkspace.getModule(FakePlayer.class), TrainingDummy.class);
        FakePlayer.useStreamedDummy(member46::current, member46::attached);
        Member<FriendPair> member47 = bundle.member(loaderWorkspace.getModule(FakeFriends.class), FriendPair.class);
        FakeFriends.useStreamedPair(member47::current, member47::attached);
        Member<HugCompanion> member48 = bundle.member(loaderWorkspace.getModule(FakeGirlfriend.class), HugCompanion.class);
        FakeGirlfriend.useStreamedCompanion(member48::current, member48::attached);
    }

    private void N(LoaderWorkspace loaderWorkspace, Bundle bundle) {
        Member<ToolSwitch> member = bundle.member(loaderWorkspace.getModule(AutoTool.class), ToolSwitch.class);
        AutoTool.useStreamedSwitch(member::current, member::attached);
        Member<AreaDig> member2 = bundle.setupMember(loaderWorkspace.getModule(AreaMiner.class), AreaDig.class);
        AreaMiner.useStreamedDig(member2::current, member2::attached);
        Member<PilotFlight> member3 = bundle.setupMember(loaderWorkspace.getModule(ElytraPilot.class), PilotFlight.class);
        ElytraPilot.useStreamedFlight(member3::current, member3::attached);
        Member<AnchorHunt> member4 = bundle.setupMember(loaderWorkspace.getModule(AnchorHunter.class), AnchorHunt.class);
        AnchorHunter.useStreamedHunt(member4::current, member4::attached);
        Member<BuildRun> member5 = bundle.setupMember(loaderWorkspace.getModule(AutoBuilder.class), BuildRun.class);
        AutoBuilder.useStreamedRun(member5::current, member5::attached);
        Member<AirPlacement> member6 = bundle.member(loaderWorkspace.getModule(AirPlace.class), AirPlacement.class);
        AirPlace.useStreamedPlacement(member6::current, member6::attached);
        Member<CropHarvest> member7 = bundle.member(loaderWorkspace.getModule(AutoFarm.class), CropHarvest.class);
        AutoFarm.useStreamedHarvest(member7::current);
        Member<TunnelDig> member8 = bundle.member(loaderWorkspace.getModule(AutoTunnel.class), TunnelDig.class);
        AutoTunnel.useStreamedDig(member8::current, member8::attached);
    }

    private void L(LoaderWorkspace loaderWorkspace, Bundle bundle) {
        Member<ChestLoot> member = bundle.member(loaderWorkspace.getModule(ChestStealer.class), ChestLoot.class);
        ChestStealer.useStreamedLoot(member::current, member::attached);
        Member<SellRun> member2 = bundle.member(loaderWorkspace.getModule(AutoSell.class), SellRun.class);
        AutoSell.useStreamedRun(member2::current, member2::attached);
        Member<HomeReplacer> member3 = bundle.member(loaderWorkspace.getModule(HomeMacro.class), HomeReplacer.class);
        HomeMacro.useStreamedReplacer(member3::current, member3::attached);
        Member<OrderRun> member4 = bundle.member(loaderWorkspace.getModule(OrderDropper.class), OrderRun.class);
        OrderDropper.useStreamedRun(member4::current, member4::attached);
        Member<PaySimulation> member5 = bundle.member(loaderWorkspace.getModule(FakePay.class), PaySimulation.class);
        FakePay.useStreamedSimulation(member5::current, member5::attached);
        Member<SpawnerDisguise> member6 = bundle.member(loaderWorkspace.getModule(FakeSpawner.class), SpawnerDisguise.class).whenReleased(FakeSpawner::disguiseReleased);
        FakeSpawner.useStreamedDisguise(member6::current, member6::attached);
        Member<PaperRig> member7 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.Paper.class), PaperRig.class);
        CasinoGames.Paper.useStreamedRig(member7::current, member7::attached);
        Member<FortyFiveTenRig> member8 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.FortyFiveTenGame.class), FortyFiveTenRig.class);
        CasinoGames.FortyFiveTenGame.useStreamedRig(member8::current, member8::attached);
        Member<FiftyFiftyRig> member9 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.FiftyFiftyGame.class), FiftyFiftyRig.class);
        CasinoGames.FiftyFiftyGame.useStreamedRig(member9::current, member9::attached);
        Member<BlackjackRig> member10 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.BlackjackGame.class), BlackjackRig.class);
        CasinoGames.BlackjackGame.useStreamedRig(member10::current, member10::attached);
        Member<BlackjackForceRig> member11 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.BlackjackForceOnlyGame.class), BlackjackForceRig.class);
        CasinoGames.BlackjackForceOnlyGame.useStreamedRig(member11::current, member11::attached);
        Member<EvenOddRig> member12 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.EvenOrOdd.class), EvenOddRig.class);
        CasinoGames.EvenOrOdd.useStreamedRig(member12::current, member12::attached);
        Member<HigherLowerRig> member13 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.HigherOrLower.class), HigherLowerRig.class);
        CasinoGames.HigherOrLower.useStreamedRig(member13::current, member13::attached);
        Member<BaccaratRig> member14 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.BaccaratGame.class), BaccaratRig.class);
        CasinoGames.BaccaratGame.useStreamedRig(member14::current, member14::attached);
        Member<MexicanJackRig> member15 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.MexicanJackGame.class), MexicanJackRig.class);
        CasinoGames.MexicanJackGame.useStreamedRig(member15::current, member15::attached);
        Member<RouletteRig> member16 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.RussianRouletteGame.class), RouletteRig.class);
        CasinoGames.RussianRouletteGame.useStreamedRig(member16::current, member16::attached);
        Member<ArrowRig> member17 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.ArrowGameModule.class), ArrowRig.class);
        CasinoGames.ArrowGameModule.useStreamedRig(member17::current, member17::attached);
        Member<HorseRaceRig> member18 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.HorseRacing.class), HorseRaceRig.class);
        CasinoGames.HorseRacing.useStreamedRig(member18::current, member18::attached);
        Member<ArmorGameRig> member19 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.ArmorGame.class), ArmorGameRig.class);
        CasinoGames.ArmorGame.useStreamedRig(member19::current, member19::attached);
        Member<FishingRig> member20 = bundle.setupMember(loaderWorkspace.getModule(CasinoGames.Fishing.class), FishingRig.class);
        CasinoGames.Fishing.useStreamedRig(member20::current, member20::attached);
    }

    private <T extends AutoCloseable> Binding<T> E(Module module, String string, Class<T> clazz) {
        Binding<T> binding = new Binding<T>(module, string, clazz);
        this.k.add(binding);
        return binding;
    }

    private Bundle q(String string) {
        Bundle bundle = new Bundle(string);
        this.S.add(bundle);
        return bundle;
    }

    public void tick(MinecraftClient minecraftClient) {
        if (this.j != minecraftClient.world) {
            this.k.forEach(Binding::suspend);
            this.j = minecraftClient.world;
        }
        for (Binding<?> object : this.k) {
            object.update();
        }
        for (Bundle bundle : this.S) {
            bundle.update();
        }
    }

    public String status(Module module) {
        for (Binding<?> object : this.k) {
            if (object.t != module) continue;
            return StreamedVisuals.u(object.i.state(), false);
        }
        for (Bundle bundle : this.S) {
            for (Member<?> member : bundle.d) {
                if (member.M != module) continue;
                return StreamedVisuals.u(bundle.f.state(), member.P);
            }
        }
        return "";
    }

    private static String u(FeatureSlot.State state, boolean bl) {
        if (bl) {
            return "Unavailable";
        }
        return switch (state) {
            case FETCHING -> "Loading";
            case FAILED -> "Unavailable";
            case ACTIVE -> "Ready";
            default -> "";
        };
    }

    @Override
    public void close() {
        try {
            this.k.forEach(Binding::close);
            this.S.forEach(Bundle::close);
        }
        finally {
            this.b.shutdownNow();
        }
    }

    private static boolean L() {
        return LoaderDelivery.authorization().allowed();
    }

    private static boolean i(Module module) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return module.isRuntimeActive() && minecraftClient.world != null && minecraftClient.player != null;
    }

    private static boolean I(Module module, boolean bl) {
        if (!ModuleEnvironment.permits(module)) {
            return false;
        }
        if (bl && StreamedVisuals.u()) {
            return true;
        }
        return module.isOperational() && MinecraftClient.getInstance().world == null;
    }

    private static boolean u() {
        long l = w;
        return l != 0L && System.nanoTime() - l < TimeUnit.SECONDS.toNanos(1L);
    }

    public boolean hatCatalogDrawing() {
        boolean bl = !StreamedVisuals.u();
        w = System.nanoTime();
        if (bl) {
            BlacklistLog.info("Hats", "Hats catalog showing; China Hat's delivered hats stay attached while it draws", new Object[0]);
        }
        return this.Z != null && this.Z.current() != null;
    }

    private boolean v() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && minecraftClient.isOnThread() && this.j == minecraftClient.world;
    }

    private static boolean i() {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return minecraftClient != null && minecraftClient.isOnThread();
    }

    private final class Binding<T extends AutoCloseable> {
        private final Module t;
        private final Class<T> f;
        private final FeatureSlot<RetainedGroup> i;
        private RetainedGroup H;
        private T Z;
        private boolean k;
        private boolean B;

        Binding(Module module, String string, Class<T> clazz) {
            this.t = Objects.requireNonNull(module);
            this.f = Objects.requireNonNull(clazz);
            this.i = new FeatureSlot<RetainedGroup>(string, StreamedVisuals.this.b, LoaderDelivery::authorization, LoaderDelivery::fetch, featureGroup -> {
                BlacklistLog.info("Loader", "Feature group " + string + " ready; kept loaded while signed in", new Object[0]);
                return new RetainedGroup(featureGroup);
            }, failure -> BlacklistLog.error(module.getName(), "Feature " + String.valueOf((Object)failure.stage()) + " failed. Toggle to retry", failure.cause()));
        }

        boolean desired() {
            return StreamedVisuals.i(this.t);
        }

        void update() {
            boolean bl = this.desired();
            if (!bl) {
                this.E(true);
            }
            if (bl && !this.B && this.i.state() == FeatureSlot.State.FAILED) {
                this.i.retry();
            }
            this.B = bl;
            this.i.update(StreamedVisuals.L());
            if (this.Z != null && this.H != this.i.active()) {
                this.E(false);
            }
        }

        T current() {
            if (!StreamedVisuals.this.v() || !this.desired() || this.k) {
                return null;
            }
            RetainedGroup retainedGroup = this.i.active();
            if (retainedGroup == null) {
                return null;
            }
            if (this.Z == null || this.H != retainedGroup) {
                this.E(false);
                try {
                    this.Z = Objects.requireNonNull((AutoCloseable)retainedGroup.create(this.f), "The group has no " + this.f.getSimpleName());
                    this.H = retainedGroup;
                    BlacklistLog.info(this.t.getName(), "Feature ready", new Object[0]);
                }
                catch (Exception | LinkageError throwable) {
                    this.k = true;
                    BlacklistLog.error(this.t.getName(), "Feature attach failed. Toggle to retry", throwable);
                    return null;
                }
            }
            return this.Z;
        }

        void suspend() {
            this.E(true);
            this.B = false;
        }

        private void E(boolean bl) {
            T t = this.Z;
            this.Z = null;
            this.H = null;
            if (bl) {
                this.k = false;
            }
            if (t == null) {
                return;
            }
            try {
                t.close();
            }
            catch (Exception exception) {
                BlacklistLog.error(this.t.getName(), "Feature cleanup failed", exception);
            }
        }

        void close() {
            this.E(true);
            this.i.close();
        }
    }

    private final class Bundle {
        private final String V;
        private final FeatureSlot<FeatureBundle> f;
        private final List<Member<?>> d = new ArrayList();

        Bundle(String string) {
            this.V = string;
            this.f = new FeatureSlot<FeatureBundle>(string, StreamedVisuals.this.b, LoaderDelivery::authorization, LoaderDelivery::fetch, featureGroup -> {
                FeatureBundle featureBundle = featureGroup.createFactory(FeatureBundle.class);
                BlacklistLog.info("Loader", "Feature bundle " + string + " ready", new Object[0]);
                return featureBundle;
            }, failure -> BlacklistLog.error("Loader", "Feature bundle " + string + " " + String.valueOf((Object)failure.stage()) + " failed. Toggle a module that uses it to retry", failure.cause()));
        }

        <T extends AutoCloseable> Member<T> member(Module module, Class<T> clazz) {
            return this.x(module, clazz, false, false);
        }

        <T extends AutoCloseable> Member<T> setupMember(Module module, Class<T> clazz) {
            Member<T> member = this.x(module, clazz, false, false);
            member.V = true;
            return member;
        }

        <T extends AutoCloseable> Member<T> menuMember(Module module, Class<T> clazz, boolean bl) {
            return this.x(module, clazz, true, bl);
        }

        private <T extends AutoCloseable> Member<T> x(Module module, Class<T> clazz, boolean bl, boolean bl2) {
            Member<T> member = new Member<T>(StreamedVisuals.this, this, Objects.requireNonNull(module), clazz, bl, bl2);
            this.d.add(member);
            return member;
        }

        void update() {
            boolean bl = false;
            for (Member<?> member2 : this.d) {
                boolean bl2 = member2.desired();
                if (!bl2) {
                    member2.release(true);
                }
                bl |= bl2 && !member2.p;
                member2.p = bl2;
            }
            if (bl && this.f.state() == FeatureSlot.State.FAILED) {
                this.f.retry();
            }
            if (!StreamedVisuals.L()) {
                this.d.forEach(member -> member.release(true));
            }
            this.f.update(StreamedVisuals.L());
            FeatureBundle featureBundle = this.f.active();
            for (Member member3 : this.d) {
                if (member3.b == null || member3.b == featureBundle) continue;
                member3.release(false);
            }
        }

        void close() {
            this.d.forEach(member -> member.release(true));
            this.f.close();
        }

        public String toString() {
            return this.V;
        }
    }

    private final class Member<T extends AutoCloseable> {
        private final Bundle g;
        private final Module M;
        private final Class<T> s;
        private final boolean R;
        private final boolean f;
        private FeatureBundle b;
        private T X;
        private boolean P;
        private boolean p;
        private boolean V;
        private Runnable x;

        Member(StreamedVisuals streamedVisuals, Bundle bundle, Module module, Class<T> clazz, boolean bl, boolean bl2) {
            this.g = bundle;
            this.M = module;
            this.s = clazz;
            this.R = bl;
            this.f = bl2;
        }

        boolean desired() {
            return this.V || this.M.isEnabled() || this.R && StreamedVisuals.I(this.M, this.f);
        }

        Member<T> whenReleased(Runnable runnable) {
            this.x = Objects.requireNonNull(runnable);
            return this;
        }

        T current() {
            if (!StreamedVisuals.i() || !this.desired() || this.P) {
                return null;
            }
            FeatureBundle featureBundle = this.g.f.active();
            if (featureBundle == null) {
                return null;
            }
            if (this.X == null || this.b != featureBundle) {
                this.release(false);
                try {
                    this.X = (AutoCloseable)Objects.requireNonNull(featureBundle.create(this.s), "The bundle has no " + this.s.getSimpleName());
                    this.b = featureBundle;
                    BlacklistLog.info(this.M.getName(), "Feature ready from bundle " + String.valueOf(this.g), new Object[0]);
                }
                catch (LinkageError | RuntimeException throwable) {
                    this.P = true;
                    BlacklistLog.error(this.M.getName(), "Feature attach from bundle " + String.valueOf(this.g) + " failed. Toggle to retry", throwable);
                    return null;
                }
            }
            return this.X;
        }

        T attached() {
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            return minecraftClient != null && minecraftClient.isOnThread() ? (T)this.X : null;
        }

        void release(boolean bl) {
            T t = this.X;
            this.X = null;
            this.b = null;
            if (bl) {
                this.P = false;
            }
            if (t == null) {
                return;
            }
            try {
                t.close();
            }
            catch (Exception exception) {
                BlacklistLog.error(this.M.getName(), "Feature cleanup failed", exception);
            }
            BlacklistLog.debug(this.M.getName(), "Delivered instance closed from bundle {}", this.g);
            if (this.x != null) {
                try {
                    this.x.run();
                }
                catch (RuntimeException runtimeException) {
                    BlacklistLog.error(this.M.getName(), "Feature release notice failed", runtimeException);
                }
            }
        }
    }
}

