/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.widget.TextFieldWidget
 *  net.minecraft.client.gui.Element
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.GameMenuScreen
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ingame.HandledScreen
 *  net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen
 */
package com.blacklist.module;

import com.blacklist.gui.ClickGui;
import com.blacklist.cosmetic.CryptoPets;
import com.blacklist.cosmetic.Pets;
import com.blacklist.cosmetic.WalkStyle;
import com.blacklist.material.RealisticWater;
import com.blacklist.material.SnowGround;
import com.blacklist.material.WavingFoliage;
import com.blacklist.material.WetGround;
import com.blacklist.module.Module;
import com.blacklist.module.modules.player.Performance;
import com.blacklist.module.modules.player.SmoothCamera;
import com.blacklist.module.modules.player.StreamProof;
import com.blacklist.module.modules.player.AntiInvLeak;
import com.blacklist.module.modules.player.NameProtect;
import com.blacklist.module.modules.player.DeathWaypoint;
import com.blacklist.module.modules.player.WeatherNotifier;
import com.blacklist.module.modules.render.SkinProtect;
import com.blacklist.module.modules.render.PearlTrajectory;
import com.blacklist.module.modules.render.CreamyKeys;
import com.blacklist.module.modules.render.AmbientParticles;
import com.blacklist.module.modules.render.Animations;
import com.blacklist.module.modules.render.AstralWeaponTrails;
import com.blacklist.module.modules.render.BlockOverlay;
import com.blacklist.module.modules.render.Capes;
import com.blacklist.module.modules.render.CelestialWeather;
import com.blacklist.module.modules.render.ChinaHat;
import com.blacklist.module.modules.render.ClickPulse;
import com.blacklist.module.modules.render.CustomCrosshair;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.DistanceFog;
import com.blacklist.module.modules.render.EchoHand;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.modules.render.FlameHands;
import com.blacklist.module.modules.render.Fullbright;
import com.blacklist.module.modules.render.CleanJoinScreen;
import com.blacklist.module.modules.render.ArmorTrimHider;
import com.blacklist.module.modules.render.GuiAnimation;
import com.blacklist.module.modules.render.HideArmour;
import com.blacklist.module.modules.render.HitFX;
import com.blacklist.module.modules.render.HitSounds;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.module.modules.render.IdleEmote;
import com.blacklist.module.modules.render.IslandLyrics;
import com.blacklist.module.modules.render.ItemPhysic;
import com.blacklist.module.modules.render.JumpFX;
import com.blacklist.module.modules.render.KillFX;
import com.blacklist.module.modules.render.Mimic;
import com.blacklist.module.modules.render.LineGlyphs;
import com.blacklist.module.modules.render.MenuWallpaper;
import com.blacklist.module.modules.render.MotionBlur;
import com.blacklist.module.modules.render.NoBlockRotation;
import com.blacklist.module.modules.render.PearlParticles;
import com.blacklist.module.modules.render.PlayerModel;
import com.blacklist.module.modules.render.SelfVisuals;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.module.modules.render.StretchedRes;
import com.blacklist.module.modules.render.SwordModels;
import com.blacklist.module.modules.render.TimeChanger;
import com.blacklist.module.modules.render.Trails;
import com.blacklist.module.modules.render.Ui3D;
import com.blacklist.module.modules.render.ViewModel;
import com.blacklist.module.modules.render.Wings;
import com.blacklist.module.modules.render.WorldColor;
import com.blacklist.module.modules.render.WorldLyrics;
import com.blacklist.module.modules.render.WorldMenu;
import com.blacklist.module.modules.render.YartHit;
import com.blacklist.module.modules.render.Zoom;
import java.util.Set;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;

public final class LegitMode {
    public static final int DEFAULT_KEY = 47;
    private static final Set<Class<? extends Module>> N = Set.of(com.blacklist.module.modules.render.VisualFusion.class, com.blacklist.module.modules.player.AntiFarmLag.class, Performance.class, SmoothCamera.class, StreamProof.class, AntiInvLeak.class, NameProtect.class, DeathWaypoint.class, WeatherNotifier.class, SkinProtect.class, PearlTrajectory.class, CreamyKeys.class, WorldLyrics.class, IslandLyrics.class, Fullbright.class, CleanJoinScreen.class, ArmorTrimHider.class, Zoom.class, NoBlockRotation.class, RealisticWater.class, WavingFoliage.class, WetGround.class, SnowGround.class, WalkStyle.class, Pets.class, CryptoPets.class, Emotes.class, IdleEmote.class, YartHit.class, TimeChanger.class, Animations.class, ViewModel.class, GuiAnimation.class, Ui3D.class, WorldMenu.class, LineGlyphs.class, PearlParticles.class, SkyShader.class, CustomSky.class, SwordModels.class, Trails.class, HitFX.class, KillFX.class, ItemPhysic.class, EchoHand.class, FlameHands.class, HitSounds.class, PlayerModel.class, SkinChanger.class, MenuWallpaper.class, Capes.class, JumpFX.class, BlockOverlay.class, SelfVisuals.class, WorldColor.class, MotionBlur.class, AmbientParticles.class, AstralWeaponTrails.class, CelestialWeather.class, DistanceFog.class, CustomCrosshair.class, ClickPulse.class, HudModule.class, StretchedRes.class, ChinaHat.class, Wings.class, HideArmour.class, Mimic.class);
    private static volatile boolean b;

    private LegitMode() {
    }

    public static boolean active() {
        return b;
    }

    public static void set(boolean bl) {
        b = bl;
    }

    public static boolean keeps(Module module) {
        return module instanceof com.blacklist.module.modules.render.Glass || module instanceof com.blacklist.module.modules.render.ShaderSkies || module instanceof com.blacklist.render.vamp.ExpandedVisuals.VisualEntry || N.contains(module.getClass());
    }

    public static boolean pauses(Module module) {
        return b && !LegitMode.keeps(module);
    }

    public static boolean acceptsKey(Screen screen) {
        if (screen == null) {
            return true;
        }
        if (screen instanceof ChatScreen) {
            TextFieldWidget textFieldWidget;
            Element element = screen.getFocused();
            return element instanceof TextFieldWidget && (textFieldWidget = (TextFieldWidget)element).getText().matches("/*");
        }
        if (screen instanceof ClickGui) {
            ClickGui clickGui = (ClickGui)screen;
            return !clickGui.typing();
        }
        return screen instanceof GameMenuScreen || screen instanceof HandledScreen && !(screen instanceof CreativeInventoryScreen);
    }

    public static final class TriplePress {
        public static final long WINDOW_MS = 400L;
        private int D;
        private long r;

        public boolean press(int n, int n2, long l) {
            if (n != n2) {
                if (n < 340 || n > 347) {
                    this.D = 0;
                }
                return false;
            }
            this.D = this.D > 0 && l - this.r <= 400L ? this.D + 1 : 1;
            this.r = l;
            if (this.D < 3) {
                return false;
            }
            this.D = 0;
            return true;
        }

        public void reset() {
            this.D = 0;
        }
    }
}

