/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module.modules.player;

import com.blacklist.cosmetic.WalkStyle;
import com.blacklist.material.RealisticWater;
import com.blacklist.material.SnowGround;
import com.blacklist.material.WavingFoliage;
import com.blacklist.material.WetGround;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.Animations;
import com.blacklist.module.modules.render.AstralWeaponTrails;
import com.blacklist.module.modules.render.Boobs;
import com.blacklist.module.modules.render.Capes;
import com.blacklist.module.modules.render.CelestialWeather;
import com.blacklist.module.modules.render.EchoHand;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.modules.render.FlameHands;
import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.module.modules.render.HeadlessKorblox;
import com.blacklist.module.modules.render.HideArmour;
import com.blacklist.module.modules.render.IdleEmote;
import com.blacklist.module.modules.render.ItemPhysic;
import com.blacklist.module.modules.render.MotionBlur;
import com.blacklist.module.modules.render.NoBlockRotation;
import com.blacklist.module.modules.render.NoWeather;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.modules.render.Removals;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.module.modules.render.StretchedRes;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.module.modules.render.ViewModel;
import com.blacklist.module.modules.render.XRay;
import com.blacklist.module.modules.render.YartHit;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.streamproof.StreamProofRuntime;
import java.util.Set;

public final class StreamProof
extends Module {
    public static final String HIDE_EVERYTHING = "Hide Everything";
    public static final String KEEP_VISUALS = "Keep Visuals";
    private static StreamProof v;
    public final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "Hide Everything also hides ESP, tracers, nametags, trails and other effects drawn over the world. Keep Visuals hides menus, HUD and notifications but lets viewers see world effects", "Hide Everything", "Hide Everything", "Keep Visuals"));
    public static final String PAUSE_SCENE = "Pause";
    public static final String SHOW_SCENE = "Show";
    public final ModeSetting sceneVisuals = this.addSetting(new ModeSetting("Scene Visuals", "Fullbright, Time Changer, water and terrain looks, item animations, skins and capes cannot be split from the stream. Pause turns them off while hidden so viewers see vanilla; Show keeps them on and viewers see them too", "Pause", "Pause", "Show"));
    public static final Set<Class<? extends Module>> HAND_VISUALS;
    public static final Set<Class<? extends Module>> PAUSED_IN_HIDE_EVERYTHING;

    public StreamProof() {
        super("Stream Proof", "Hides the client from OBS and Discord screen capture, but you can still see and use it. Needs Windows 10 2004 or newer, or Linux on X11 or XWayland", Category.PLAYER, -1);
        v = this;
        this.mode.onChange(string -> BlacklistLog.info("StreamProof", "Mode selected: {}", string));
        this.sceneVisuals.visibleWhen(this::hidesWorldEffects);
        this.sceneVisuals.onChange(string -> BlacklistLog.info("StreamProof", "Scene visuals: {}", string));
    }

    public static StreamProof getInstance() {
        return v;
    }

    public boolean hidesWorldEffects() {
        return this.mode.is(HIDE_EVERYTHING);
    }

    public boolean pausesSceneVisuals() {
        return this.hidesWorldEffects() && this.sceneVisuals.is(PAUSE_SCENE);
    }

    @Override
    public String getStatus() {
        return StreamProofRuntime.status(this.hidesWorldEffects());
    }

    static {
        HAND_VISUALS = Set.of(ViewModel.class, Animations.class, SwordModels.class, AstralWeaponTrails.class, FlameHands.class);
        PAUSED_IN_HIDE_EVERYTHING = Set.of(XRay.class, NoBlockRotation.class, NoWeather.class, Removals.class, GuiAnimation.class, Ui3D.class, ItemPhysic.class, EchoHand.class, PlayerModel.class, SkinChanger.class, Capes.class, MotionBlur.class, StretchedRes.class, HeadlessKorblox.class, HideArmour.class, Boobs.class, CelestialWeather.class, Emotes.class, IdleEmote.class, YartHit.class, RealisticWater.class, WavingFoliage.class, WetGround.class, SnowGround.class, WalkStyle.class);
    }
}

