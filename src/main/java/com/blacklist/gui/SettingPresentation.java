/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.bot.BotPanel;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.SkyControls;
import com.blacklist.cosmetic.CryptoPets;
import com.blacklist.cosmetic.CrystalChams;
import com.blacklist.cosmetic.Pets;
import com.blacklist.material.RealisticWater;
import com.blacklist.material.SnowGround;
import com.blacklist.material.WavingFoliage;
import com.blacklist.material.WetGround;
import com.blacklist.mapart.BlacklistMaparts;
import com.blacklist.module.Module;
import com.blacklist.module.modules.bot.CrystalPvPBot;
import com.blacklist.module.modules.bot.MacePvPBot;
import com.blacklist.module.modules.bot.SwordPvPBot;
import com.blacklist.module.modules.bot.UhcBot;
import com.blacklist.module.modules.combat.AutoAnchor;
import com.blacklist.module.modules.combat.AutoCart;
import com.blacklist.module.modules.combat.AutoClicker;
import com.blacklist.module.modules.combat.AutoCrystal;
import com.blacklist.module.modules.combat.AutoTrap;
import com.blacklist.module.modules.combat.RodSwap;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.modules.finding.BaseFinder;
import com.blacklist.module.modules.finding.ChunkFinderModule;
import com.blacklist.module.modules.finding.HolesESP;
import com.blacklist.module.modules.finding.LightDebug;
import com.blacklist.module.modules.finding.MotionScanner;
import com.blacklist.module.modules.render.AmbientParticles;
import com.blacklist.module.modules.render.Animations;
import com.blacklist.module.modules.render.AstralWeaponTrails;
import com.blacklist.module.modules.render.BlockOverlay;
import com.blacklist.module.modules.render.CelestialWeather;
import com.blacklist.module.modules.render.Chams;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.CustomCrosshair;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.DamageMarkers;
import com.blacklist.module.modules.render.DistanceFog;
import com.blacklist.module.modules.render.ESP;
import com.blacklist.module.modules.render.EchoHand;
import com.blacklist.module.modules.render.FlameHands;
import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.module.modules.render.HandChams;
import com.blacklist.module.modules.render.HeadlessKorblox;
import com.blacklist.module.modules.render.HitFX;
import com.blacklist.module.modules.render.HitSounds;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.ItemESP;
import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.module.modules.render.KillFX;
import com.blacklist.module.modules.render.MotionBlur;
import com.blacklist.module.modules.render.Nametags;
import com.blacklist.module.modules.render.ParticleRemover;
import com.blacklist.module.modules.render.PearlParticles;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.modules.render.Removals;
import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.module.modules.render.StorageESP;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.TargetAura;
import com.blacklist.module.modules.render.Tracers;
import com.blacklist.module.modules.render.Trails;
import com.blacklist.module.modules.render.ViewModel;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.module.modules.render.XRay;
import com.blacklist.module.modules.render.Zoom;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.block.PlacementHighlight;
import com.blacklist.waypoint.Waypoints;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

public final class SettingPresentation {
    /*
     * WARNING - void declaration
     */
    public static List<Group> groups(Module module) {
        List<Setting<?>> list;
        Object object;
        if (module instanceof SkyControls) {
            SkyControls skyControls = (SkyControls)module;
            ArrayList<Group> arrayList = new ArrayList<Group>();
            arrayList.add(new Group("Sky", List.of(skyControls.style())));
            Module module2 = skyControls.appearanceOwner();
            if (module2 instanceof CustomSky) {
                CustomSky customSky = (CustomSky)module2;
                arrayList.addAll(SettingPresentation.J(customSky));
            } else {
                Module object2 = skyControls.appearanceOwner();
                if (object2 instanceof SkyShader) {
                    SkyShader skyShader = (SkyShader)object2;
                    arrayList.addAll(SettingPresentation.V(skyShader));
                }
            }
            arrayList.add(Group.advanced("Existing keybinds", skyControls.bindings()));
            return List.copyOf(arrayList);
        }
        ArrayList<Group> arrayList = new ArrayList<Group>();
        Set<Setting<?>> set = Collections.newSetFromMap(new IdentityHashMap());
        if (module.keybindMode() != null) {
            set.add(module.keybindMode());
        }
        if (module instanceof AutoClicker) {
            object = (AutoClicker)module;
            arrayList.add(new Group("Click controls", ((AutoClicker)object).inputSettings()));
            arrayList.add(new Group("Timing", ((AutoClicker)object).timingSettings()));
            arrayList.add(new Group("Targets and mining", ((AutoClicker)object).targetSettings()));
        }
        if (module instanceof RodSwap) {
            object = (RodSwap)module;
            arrayList.add(new Group("Rod controls", ((RodSwap)object).actionSettings()));
            arrayList.add(new Group("Range and timing", ((RodSwap)object).timingSettings()));
        }
        if (module instanceof Zoom) {
            object = (Zoom)module;
            arrayList.add(new Group("Zoom controls", ((Zoom)object).inputSettings()));
            arrayList.add(new Group("View", ((Zoom)object).viewSettings()));
        }
        if (module instanceof Removals) {
            object = (Removals)module;
            arrayList.add(new Group("Effects", ((Removals)object).effectSettings(), true));
            arrayList.add(new Group("Sounds", ((Removals)object).soundSettings(), true));
        }
        if (module instanceof ParticleRemover) {
            object = (ParticleRemover)module;
            arrayList.add(new Group("Particles", ((ParticleRemover)object).particleSettings(), true));
        }
        if (module instanceof AutoCrystal) {
            object = (AutoCrystal)module;
            arrayList.add(new Group("Actions", ((AutoCrystal)object).actionSettings()));
            arrayList.add(new Group("Obsidian bases", ((AutoCrystal)object).supportSettings()));
            arrayList.add(new Group("Hit crystal", ((AutoCrystal)object).dTapSettings()));
            arrayList.add(new Group("Targets", ((AutoCrystal)object).targetSettings()));
            arrayList.add(new Group("Aim", ((AutoCrystal)object).aimSettings()));
            arrayList.add(new Group("Damage and pauses", ((AutoCrystal)object).safetySettings()));
        }
        if (module instanceof AutoAnchor) {
            object = (AutoAnchor)module;
            arrayList.add(new Group("Actions", ((AutoAnchor)object).actionSettings()));
            arrayList.add(new Group("Targets", ((AutoAnchor)object).targetSettings()));
            arrayList.add(new Group("Aim", ((AutoAnchor)object).aimSettings()));
            arrayList.add(new Group("Damage and pauses", ((AutoAnchor)object).safetySettings()));
        }
        if (module instanceof AutoCart) {
            object = (AutoCart)module;
            arrayList.add(new Group("Aim", ((AutoCart)object).aimSettings()));
            arrayList.add(new Group("Shot", ((AutoCart)object).shotSettings()));
            arrayList.add(new Group("Targets", ((AutoCart)object).targetSettings()));
            arrayList.add(new Group("Damage", ((AutoCart)object).safetySettings()));
        }
        if (module instanceof Aura) {
            object = (Aura)module;
            arrayList.add(new Group("Rotation", ((Aura)object).rotationSettings()));
            arrayList.add(new Group("Attack", ((Aura)object).attackSettings()));
            arrayList.add(new Group("Targets", ((Aura)object).targetChoices(), true));
            arrayList.add(new Group("Selection", ((Aura)object).selectionSettings()));
            arrayList.add(new Group("Utils", ((Aura)object).utilitySettings(), true));
            arrayList.add(new Group("No Attack When", ((Aura)object).pauseSettings(), true));
            arrayList.add(new Group("Indicators", ((Aura)object).indicatorSettings()));
        }
        if (module instanceof HitSounds) {
            object = (HitSounds)module;
            arrayList.add(new Group("Custom sound", ((HitSounds)object).soundSettings()));
            arrayList.add(new Group("Behavior", ((HitSounds)object).behaviorSettings()));
        }
        if (module instanceof HitFX) {
            object = (HitFX)module;
            arrayList.add(new Group("Impact style", ((HitFX)object).impactSettings()));
            arrayList.add(new Group("Hit rings", ((HitFX)object).ringSettings()));
            arrayList.add(new Group("Colors", ((HitFX)object).colorSettings()));
            arrayList.add(Group.advanced("Advanced", ((HitFX)object).advancedSettings()));
        }
        if (module instanceof KillFX) {
            object = (KillFX)module;
            arrayList.add(new Group("Finisher", ((KillFX)object).effectSettings()));
            arrayList.add(new Group("Feedback", ((KillFX)object).feedbackSettings()));
            arrayList.add(Group.advanced("Distance", ((KillFX)object).advancedSettings()));
        }
        if (module instanceof CustomSky) {
            object = (CustomSky)module;
            arrayList.add(new Group("Sky", List.of(((CustomSky)object).styleSelector())));
            arrayList.addAll(SettingPresentation.J((CustomSky)object));
        }
        if (module instanceof SkyShader) {
            object = (SkyShader)module;
            arrayList.add(new Group("Sky", List.of(((SkyShader)object).styleSelector())));
            arrayList.addAll(SettingPresentation.V((SkyShader)object));
        }
        if (module instanceof WorldColor) {
            object = (WorldColor)module;
            arrayList.add(new Group("World ambience", List.of(((WorldColor)object).ambientStrength, ((WorldColor)object).ambient)));
            arrayList.add(new Group("Color grading", List.of(((WorldColor)object).saturation, ((WorldColor)object).exposure, ((WorldColor)object).tint)));
            arrayList.add(Group.advanced("Fine grading", List.of(((WorldColor)object).contrast, ((WorldColor)object).gamma, ((WorldColor)object).shadows, ((WorldColor)object).highlights, ((WorldColor)object).vignette)));
        }
        if (module instanceof MotionBlur) {
            object = (MotionBlur)module;
            arrayList.add(new Group("Motion blur", List.of(((MotionBlur)object).mode, ((MotionBlur)object).strength)));
            arrayList.add(Group.advanced("Streaks", List.of(((MotionBlur)object).quality, ((MotionBlur)object).maxLength)));
        }
        if (module instanceof AmbientParticles) {
            object = (AmbientParticles)module;
            arrayList.add(new Group("World particles", List.of(((AmbientParticles)object).style, ((AmbientParticles)object).radius, ((AmbientParticles)object).height, ((AmbientParticles)object).size, ((AmbientParticles)object).density, ((AmbientParticles)object).lifetime)));
            arrayList.add(new Group("Floating motion", List.of(((AmbientParticles)object).speed, ((AmbientParticles)object).verticalTravel, ((AmbientParticles)object).sidewaysTravel, ((AmbientParticles)object).motionPeriod)));
            arrayList.add(new Group("Flying comets", List.of(((AmbientParticles)object).comets, ((AmbientParticles)object).trailLength, ((AmbientParticles)object).trailWidth)));
            arrayList.add(new Group("Appearance", List.of(((AmbientParticles)object).theme, ((AmbientParticles)object).color, ((AmbientParticles)object).tailColor, ((AmbientParticles)object).opacity, ((AmbientParticles)object).bloom)));
            arrayList.add(Group.advanced("Particle limit", List.of(((AmbientParticles)object).maximum)));
        }
        if (module instanceof Wings) {
            object = (Wings)module;
            arrayList.add(new Group("Wearers", ((Wings)object).wearerSettings(), true));
            arrayList.add(new Group("Appearance", ((Wings)object).appearanceSettings()));
        }
        if (module instanceof HeadlessKorblox) {
            object = (HeadlessKorblox)module;
            arrayList.add(new Group("Wearers", List.of(((HeadlessKorblox)object).self, ((HeadlessKorblox)object).others), true));
            arrayList.add(new Group("Headless head", List.of(((HeadlessKorblox)object).headless, ((HeadlessKorblox)object).hideHelmets)));
            arrayList.add(new Group("Korblox leg", List.of(((HeadlessKorblox)object).korblox, ((HeadlessKorblox)object).leg, ((HeadlessKorblox)object).length, ((HeadlessKorblox)object).thickness)));
            arrayList.add(new Group("Spike colors", List.of(((HeadlessKorblox)object).hipColor, ((HeadlessKorblox)object).tipColor, ((HeadlessKorblox)object).glow)));
        }
        if (module instanceof ChinaHat) {
            object = (ChinaHat)module;
            arrayList.add(new Group("Hats", ((ChinaHat)object).styleSettings(), true));
            arrayList.add(new Group("Wearers", ((ChinaHat)object).wearerSettings(), true));
            arrayList.add(new Group("Appearance", ((ChinaHat)object).appearanceSettings()));
            arrayList.add(Group.advanced("Shape", ((ChinaHat)object).geometrySettings()));
        }
        if (module instanceof Trails) {
            object = (Trails)module;
            arrayList.add(new Group("Trail", ((Trails)object).styleSettings()));
            arrayList.add(new Group("Appearance", ((Trails)object).appearanceSettings()));
            arrayList.add(new Group("Motion", ((Trails)object).motionSettings()));
            arrayList.add(Group.advanced("History and limits", ((Trails)object).limitSettings()));
        }
        if (module instanceof AstralWeaponTrails) {
            object = (AstralWeaponTrails)module;
            arrayList.add(new Group("Effect", ((AstralWeaponTrails)object).effectSettings()));
            arrayList.add(new Group("Appearance", ((AstralWeaponTrails)object).appearanceSettings()));
            arrayList.add(Group.advanced("Advanced", ((AstralWeaponTrails)object).advancedSettings()));
        }
        if (module instanceof CelestialWeather) {
            object = (CelestialWeather)module;
            arrayList.add(new Group("Effect", ((CelestialWeather)object).effectSettings()));
            arrayList.add(new Group("Appearance", ((CelestialWeather)object).appearanceSettings()));
            arrayList.add(Group.advanced("Advanced", ((CelestialWeather)object).advancedSettings()));
        }
        if (module instanceof DistanceFog) {
            object = (DistanceFog)module;
            arrayList.add(new Group("Distance", ((DistanceFog)object).distanceSettings()));
            arrayList.add(new Group("Atmosphere", ((DistanceFog)object).atmosphereSettings()));
            arrayList.add(new Group("Sky", ((DistanceFog)object).skySettings()));
            arrayList.add(Group.advanced("Where", ((DistanceFog)object).advancedSettings()));
        }
        if (module instanceof SelfVisuals) {
            object = (SelfVisuals)module;
            arrayList.add(new Group("Body effect", ((SelfVisuals)object).styleSettings()));
            arrayList.add(new Group("Appearance", ((SelfVisuals)object).appearanceSettings()));
            arrayList.add(new Group("Motion", ((SelfVisuals)object).motionSettings()));
            arrayList.add(Group.advanced("Refraction", ((SelfVisuals)object).glassSettings()));
        }
        if (module instanceof JumpFX) {
            object = (JumpFX)module;
            arrayList.add(new Group("Jump effect", ((JumpFX)object).triggerSettings()));
            arrayList.add(new Group("Shape and timing", ((JumpFX)object).shapeSettings()));
            arrayList.add(new Group("Appearance", ((JumpFX)object).appearanceSettings()));
        }
        if (module instanceof TargetAura) {
            object = (TargetAura)module;
            arrayList.add(new Group("Target effect", ((TargetAura)object).effectSettings()));
            arrayList.add(new Group("Colors", ((TargetAura)object).colorSettings()));
        }
        if (module instanceof CustomCrosshair) {
            object = (CustomCrosshair)module;
            arrayList.add(new Group("Shape", ((CustomCrosshair)object).shapeSettings()));
            arrayList.add(new Group("Appearance", ((CustomCrosshair)object).appearanceSettings()));
        }
        if (module instanceof EchoHand) {
            object = (EchoHand)module;
            arrayList.add(new Group("Hand effect", ((EchoHand)object).materialSettings()));
            arrayList.add(new Group("Appearance", ((EchoHand)object).appearanceSettings()));
            arrayList.add(Group.advanced("History and motion", ((EchoHand)object).tuningSettings()));
        }
        if (module instanceof FlameHands) {
            object = (FlameHands)module;
            arrayList.add(new Group("Hand flames", ((FlameHands)object).emissionSettings()));
            arrayList.add(new Group("Colors", ((FlameHands)object).colorSettings()));
            arrayList.add(new Group("Motion", ((FlameHands)object).motionSettings()));
        }
        if (module instanceof PearlParticles) {
            object = (PearlParticles)module;
            arrayList.add(new Group("Pearl trail", ((PearlParticles)object).emissionSettings()));
            arrayList.add(new Group("Colors", ((PearlParticles)object).colorSettings()));
            arrayList.add(Group.advanced("Drift and fade", ((PearlParticles)object).motionSettings()));
        }
        if (module instanceof DamageMarkers) {
            object = (DamageMarkers)module;
            arrayList.add(new Group("Damage sources", ((DamageMarkers)object).sourceSettings(), true));
            arrayList.add(new Group("Labels", ((DamageMarkers)object).appearanceSettings()));
        }
        if (module instanceof PlayerModel) {
            object = (PlayerModel)module;
            arrayList.add(new Group("Character", ((PlayerModel)object).appearanceSettings()));
            arrayList.add(Group.advanced("Diagnostics", ((PlayerModel)object).diagnosticSettings()));
        }
        if (module instanceof GuiAnimation) {
            object = (GuiAnimation)module;
            arrayList.add(new Group("Interface", ((GuiAnimation)object).interfaceSettings(), true));
            arrayList.add(new Group("Camera", ((GuiAnimation)object).cameraSettings(), true));
            arrayList.add(new Group("World and timing", ((GuiAnimation)object).chunkSettings()));
        }
        if (module instanceof Chams) {
            object = (Chams)module;
            arrayList.add(new Group("Entities", ((Chams)object).targetSettings(), true));
            arrayList.add(new Group("Style", List.of(((Chams)object).style, ((Chams)object).styleOpacity, ((Chams)object).patternScale)));
            arrayList.add(new Group("Colors", ((Chams)object).materialSettings()));
            arrayList.add(new Group("Outline and fill", ((Chams)object).appearance.shape()));
            arrayList.add(new Group("Glow", ((Chams)object).appearance.glow()));
            arrayList.add(new Group("Motion", ((Chams)object).appearance.motion()));
            arrayList.add(new Group("Occlusion", ((Chams)object).occlusionSettings()));
            arrayList.add(Group.advanced("Distance and limits", ((Chams)object).limitSettings()));
        }
        if (module instanceof HandChams) {
            object = (HandChams)module;
            arrayList.add(new Group("Colors", ((HandChams)object).appearance.colors()));
            arrayList.add(new Group("Outline and fill", ((HandChams)object).appearance.shape()));
            arrayList.add(new Group("Glow", ((HandChams)object).appearance.glow()));
            arrayList.add(new Group("Gradient motion", ((HandChams)object).appearance.motion()));
        }
        if (module instanceof ESP) {
            object = (ESP)module;
            arrayList.add(new Group("Entities", ((ESP)object).targetSettings(), true));
            arrayList.add(new Group("Highlight", ((ESP)object).shapeSettings()));
            arrayList.add(new Group("Colors", ((ESP)object).colorSettings()));
            arrayList.add(new Group("Stroke", ((ESP)object).strokeSettings()));
            arrayList.add(new Group("Health", ((ESP)object).healthSettings()));
            arrayList.add(Group.advanced("Limits and alerts", ((ESP)object).limitSettings()));
        }
        if (module instanceof ItemESP) {
            object = (ItemESP)module;
            arrayList.add(new Group("Drops", ((ItemESP)object).dropSettings()));
            arrayList.add(new Group("Appearance", ((ItemESP)object).appearanceSettings()));
            arrayList.add(Group.advanced("Item limit", ((ItemESP)object).limitSettings()));
        }
        if (module instanceof Tracers) {
            object = (Tracers)module;
            arrayList.add(new Group("Entities", ((Tracers)object).targetSettings(), true));
            arrayList.add(new Group("Lines", ((Tracers)object).appearanceSettings()));
            arrayList.add(Group.advanced("Entity limit", ((Tracers)object).limitSettings()));
        }
        if (module instanceof Nametags) {
            object = (Nametags)module;
            arrayList.add(new Group("Entities", ((Nametags)object).targetSettings(), true));
            arrayList.add(new Group("Label content", ((Nametags)object).contentSettings(), true));
            arrayList.add(new Group("Placement", ((Nametags)object).layoutSettings()));
        }
        if (module instanceof XRay) {
            object = (XRay)module;
            arrayList.add(new Group("Ore view", ((XRay)object).modeSettings()));
            arrayList.add(new Group("Show", ((XRay)object).filterSettings(), true));
            arrayList.add(new Group("Markers", ((XRay)object).appearanceSettings()));
            arrayList.add(Group.advanced("Marker limit", ((XRay)object).limitSettings()));
        }
        if (module instanceof CrystalChams) {
            object = (CrystalChams)module;
            arrayList.add(new Group("Crystal", ((CrystalChams)object).modelSettings()));
            arrayList.add(new Group("Appearance", ((CrystalChams)object).appearanceSettings()));
            arrayList.add(new Group("Motion", ((CrystalChams)object).motionSettings()));
        }
        if (module instanceof Pets) {
            object = (Pets)module;
            arrayList.add(new Group("Companion", ((Pets)object).companionSettings()));
            arrayList.add(new Group("Follow", ((Pets)object).followSettings()));
            arrayList.add(new Group("Finish", ((Pets)object).finishSettings()));
            arrayList.add(new Group("Glow", ((Pets)object).glowSettings()));
        }
        if (module instanceof CryptoPets) {
            object = (CryptoPets)module;
            arrayList.add(new Group("Coins", ((CryptoPets)object).coinSettings(), true));
            arrayList.add(new Group("Ring", ((CryptoPets)object).ringSettings()));
        }
        if (module instanceof RealisticWater) {
            object = (RealisticWater)module;
            arrayList.add(new Group("Surface", List.of(((RealisticWater)object).intensity, ((RealisticWater)object).waves, ((RealisticWater)object).reflections, ((RealisticWater)object).foam, ((RealisticWater)object).caustics)));
            arrayList.add(new Group("Water view", List.of(((RealisticWater)object).underwater, ((RealisticWater)object).volumetric)));
        }
        if (module instanceof WavingFoliage) {
            object = (WavingFoliage)module;
            arrayList.add(new Group("Foliage", List.of(((WavingFoliage)object).leaves, ((WavingFoliage)object).trees, ((WavingFoliage)object).plants), true));
            arrayList.add(new Group("Wind", List.of(((WavingFoliage)object).strength, ((WavingFoliage)object).speed, ((WavingFoliage)object).gusts)));
        }
        if (module instanceof WetGround) {
            object = (WetGround)module;
            arrayList.add(new Group("Puddles", List.of(((WetGround)object).style, ((WetGround)object).puddles, ((WetGround)object).wetness, ((WetGround)object).shine, ((WetGround)object).reflections)));
            arrayList.add(new Group("Rain", List.of(((WetGround)object).raindrops, ((WetGround)object).wetterInRain), true));
        }
        if (module instanceof SnowGround) {
            object = (SnowGround)module;
            arrayList.add(new Group("Ground", List.of(((SnowGround)object).coverage, ((SnowGround)object).depth, ((SnowGround)object).sparkle, ((SnowGround)object).quality)));
            arrayList.add(new Group("Snowfall", List.of(((SnowGround)object).snowfall, ((SnowGround)object).density, ((SnowGround)object).wind, ((SnowGround)object).radius)));
            arrayList.add(new Group("Footsteps", List.of(((SnowGround)object).footsteps, ((SnowGround)object).trailTime)));
        }
        if (module instanceof BlockOverlay) {
            object = (BlockOverlay)module;
            arrayList.add(new Group("Appearance", ((BlockOverlay)object).appearanceSettings()));
            arrayList.add(new Group("Animation", ((BlockOverlay)object).motionSettings()));
        }
        if (module instanceof ChunkFinderModule) {
            object = (ChunkFinderModule)module;
            arrayList.add(new Group("Detection", ((ChunkFinderModule)object).detectionSettings()));
            if (object instanceof BaseFinder) {
                arrayList.add(new Group("Diagnostics", ((BaseFinder)object).diagnosticSettings()));
            }
            arrayList.add(new Group("Scanning", ((ChunkFinderModule)object).scanSettings()));
            arrayList.add(new Group("Markers", ((ChunkFinderModule)object).markerSettings()));
            arrayList.add(new Group("Alerts", ((ChunkFinderModule)object).alertSettings()));
        }
        if (module instanceof MotionScanner) {
            object = (MotionScanner)module;
            arrayList.add(new Group("Detection", ((MotionScanner)object).detectionSettings()));
            arrayList.add(new Group("Alerts", ((MotionScanner)object).alertSettings()));
            arrayList.add(new Group("Appearance", ((MotionScanner)object).visualSettings()));
        }
        if (module instanceof CrystalPvPBot crystalBot) {
            arrayList.add(new Group("Combat", crystalBot.combatSettings()));
            arrayList.add(new Group("Safety", crystalBot.safetySettings()));
            arrayList.add(Group.advanced("Advanced Noble engine", crystalBot.advancedSettings()));
        }
        if (module instanceof SwordPvPBot swordBot) {
            arrayList.add(new Group("Combat", swordBot.combatSettings()));
            arrayList.add(new Group("Targeting", swordBot.targetingSettings()));
            arrayList.add(Group.advanced("Advanced Noble engine", swordBot.advancedSettings()));
        }
        if (module instanceof MacePvPBot maceBot) {
            arrayList.add(new Group("Style", maceBot.styleSettings()));
            arrayList.add(new Group("Combat", maceBot.combatSettings()));
            arrayList.add(new Group("Movement", maceBot.movementSettings()));
        }
        if (module instanceof UhcBot uhcBot) {
            arrayList.add(new Group("Combat profile", uhcBot.profileSettings()));
            arrayList.add(new Group("Arena", uhcBot.arenaSettings()));
        }
        if (module instanceof BotPanel) {
            object = (BotPanel)((Object)module);
            for (BotPanel.Group group : ((BotPanel)object).settingGroups()) {
                arrayList.add(group.advanced() ? Group.advanced(group.title(), group.settings()) : new Group(group.title(), group.settings()));
            }
        }
        if (module instanceof Waypoints) {
            object = (Waypoints)module;
            arrayList.add(new Group("Display", ((Waypoints)object).displaySettings()));
            arrayList.add(new Group("Shortcut", ((Waypoints)object).shortcutSettings()));
        }
        if (module instanceof BlacklistMaparts) {
            object = (BlacklistMaparts)module;
            arrayList.add(new Group("Display", ((BlacklistMaparts)object).displaySettings()));
        }
        if (module instanceof LightDebug) {
            object = (LightDebug)module;
            arrayList.add(new Group("Scanning", ((LightDebug)object).scanSettings()));
            arrayList.add(new Group("Appearance", ((LightDebug)object).visualSettings()));
        }
        if (module instanceof HolesESP) {
            object = (HolesESP)module;
            arrayList.add(new Group("Passage colors", ((HolesESP)object).appearanceSettings()));
            arrayList.add(new Group("Rendering", ((HolesESP)object).limitSettings()));
        }
        if (module instanceof StorageESP) {
            object = (StorageESP)module;
            arrayList.add(new Group("Storage types", ((StorageESP)object).typeSettings(), true));
            arrayList.add(new Group("Highlights", ((StorageESP)object).basicSettings()));
            arrayList.add(new Group("Appearance", ((StorageESP)object).appearanceSettings()));
            arrayList.add(Group.advanced("Distance and limits", ((StorageESP)object).limitSettings()));
        }
        if (module instanceof HudModule) {
            object = (HudModule)module;
            return List.of(new Group("Widgets", ((HudModule)object).widgetSettings(), true), new Group("Panels", ((HudModule)object).sharedSettings()));
        }
        if (module instanceof Animations) {
            object = (Animations)module;
            arrayList.add(new Group("Swing", ((Animations)object).swingSettings()));
            arrayList.add(Group.advanced("Fine tuning", ((Animations)object).tuningSettings()));
        }
        if (module instanceof ViewModel) {
            object = (ViewModel)module;
            arrayList.add(new Group("Swing", ((ViewModel)object).swingSettings()));
            arrayList.add(new Group("Main hand", ((ViewModel)object).mainHandSettings()));
            arrayList.add(new Group("Offhand", ((ViewModel)object).offHandSettings()));
        }
        if (module instanceof SwordModels) {
            object = (SwordModels)module;
            arrayList.add(new Group("Appearance", List.of(((SwordModels)object).model, ((SwordModels)object).finish, ((SwordModels)object).glint)));
            arrayList.add(new Group("Inspect", List.of(((SwordModels)object).inspectKey, ((SwordModels)object).inspectSpeed, ((SwordModels)object).idle)));
            arrayList.add(Group.advanced("Hand placement", List.of(((SwordModels)object).scale, ((SwordModels)object).x, ((SwordModels)object).y, ((SwordModels)object).z)));
        }
        MenuServices.modulePages().groups(module, arrayList, set);
        if (module instanceof AutoTrap) {
            object = (AutoTrap)module;
            arrayList.add(new Group("Trap", ((AutoTrap)object).trapSettings()));
            arrayList.add(Group.advanced("Advanced", ((AutoTrap)object).advancedSettings()));
        }
        if ((object = PlacementHighlight.of(module)) != null) {
            arrayList.add(module instanceof AutoTrap ? Group.advanced("Highlight", ((PlacementHighlight)object).settings()) : new Group("Highlight", ((PlacementHighlight)object).settings()));
        }
        for (Group group : arrayList) {
            set.addAll(group.settings());
        }
        list = module.getSettings().stream().filter(setting -> !set.contains(setting)).toList();
        if (!list.isEmpty()) {
            String var5_12;
            if (module instanceof BaseFinder || module instanceof StorageESP) {
                var5_12 = "Appearance";
            } else if (arrayList.isEmpty()) {
                var5_12 = "Settings";
            } else if (module instanceof CustomSky) {
                var5_12 = "General";
            } else {
                var5_12 = "Defaults";
            }
            arrayList.add(new Group(var5_12, list));
        }
        arrayList.addAll(MenuServices.modulePages().trailingGroups(module));
        return List.copyOf(arrayList);
    }

    private static List<Group> J(CustomSky customSky) {
        return List.of(new Group("Appearance", customSky.appearanceSettings()), new Group("Motion", customSky.motionSettings()), new Group("Atmosphere", customSky.atmosphereSettings()), Group.advanced("Detail and placement", customSky.tuningSettings()));
    }

    private static List<Group> V(SkyShader skyShader) {
        return List.of(new Group("Appearance", skyShader.appearanceSettings()), new Group("Motion and pattern", skyShader.motionSettings()));
    }

    public record Group(String title, List<Setting<?>> settings, boolean chips, boolean collapsed) {
        public Group(String string, List<Setting<?>> list) {
            this(string, list, false, false);
        }

        public Group(String string, List<Setting<?>> list, boolean bl) {
            this(string, list, bl, false);
        }

        public static Group advanced(String string, List<Setting<?>> list) {
            return new Group(string, list, false, true);
        }
    }
}

