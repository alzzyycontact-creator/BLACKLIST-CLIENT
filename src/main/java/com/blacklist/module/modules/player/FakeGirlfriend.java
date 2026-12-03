/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.FakeGirlfriendFactory
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.HugCompanion;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class FakeGirlfriend
extends Module {
    private static final boolean d = FakeGirlfriend.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<HugCompanion> i;
    private static Supplier<HugCompanion> m;
    public static final String[] SKINS;
    public static final String FROM_NAME = "From Name";
    private static FakeGirlfriend W;
    private final StringSetting B = this.addSetting(new StringSetting("Name", "Name shown above her head and in her chat lines", "BlacklistGF").refusing(string -> !SkinChanger.validUsername(string), "Use 1 to 16 letters, digits or underscores").placeholder("Name"));
    private final ModeSetting o = this.addSetting(new ModeSetting("Skin", "A vanilla slim skin, or From Name to copy the Minecraft account with her name", "Alex", FakeGirlfriend.E()));
    private final NumberSetting f = this.addSetting(new NumberSetting("Height", "Her size next to yours", 93.0, 80.0, 100.0, 1.0).decimalUnit("%"));
    private final NumberSetting u = this.addSetting(new NumberSetting("Hug Every", "Time between the hugs she asks for; she waits until you stand still", 20.0, 5.0, 120.0, 1.0).decimalUnit("s"));
    private final NumberSetting A = this.addSetting(new NumberSetting("Hug Length", "How long each hug lasts", 3.0, 1.0, 10.0, 0.5).decimalUnit("s"));
    private final KeybindSetting T = this.addSetting(new KeybindSetting("Hug Key", "Press to ask her for a hug; she comes over as soon as you stand still", -1));
    private final BooleanSetting H = this.addSetting(new BooleanSetting("Hug Back", "Your own avatar hugs her back, seen in third person", true));
    private final BooleanSetting M = this.addSetting(new BooleanSetting("Hearts", "Hearts float up while you hug", true));
    private final BooleanSetting p = this.addSetting(new BooleanSetting("Messages", "She says cute things in your chat; only you see them", true));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Copy Emotes", "She dances along when you play an emote; held props come along", true));
    private final HugCompanion v = FakeGirlfriend.d ? null : new com.blacklist.loader.features.render.w6();
    private final HugCompanion.Choice g = new Live();
    private HugCompanion w;

    public FakeGirlfriend() {
        super("Fake Girlfriend", "Spawns a fake girlfriend who follows you around and keeps wanting to hug you", Category.PLAYER, -1);
        W = this;
        this.B.onChange(string -> this.q());
        this.f.onChange(d -> {
            HugCompanion hugCompanion = this.v();
            if (hugCompanion != null) {
                hugCompanion.resize(this.g);
            }
        });
        this.u.onChange(d -> {
            HugCompanion hugCompanion = this.v();
            if (hugCompanion != null) {
                hugCompanion.hugEveryChanged(this.g);
            }
        });
        Emotes.addCompanions(object -> {
            FakeGirlfriend fakeGirlfriend = W;
            if (fakeGirlfriend == null || !fakeGirlfriend.isRuntimeActive() || !((Boolean)fakeGirlfriend.r.getValue()).booleanValue()) {
                return false;
            }
            HugCompanion hugCompanion = fakeGirlfriend.v();
            return hugCompanion != null && hugCompanion.owns(object);
        });
    }

    private static String[] E() {
        String[] stringArray = Arrays.copyOf(SKINS, SKINS.length + 1);
        stringArray[FakeGirlfriend.SKINS.length] = FROM_NAME;
        return stringArray;
    }

    public List<Setting<?>> identitySettings() {
        return List.of(this.B, this.o, this.f);
    }

    public List<Setting<?>> hugSettings() {
        return List.of(this.u, this.A, this.T, this.H);
    }

    public List<Setting<?>> extraSettings() {
        return List.of(this.M, this.p, this.r);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "";
        }
        HugCompanion hugCompanion = this.v();
        return hugCompanion == null ? "" : hugCompanion.status();
    }

    public static boolean isFakeGirlfriend(String string) {
        FakeGirlfriend fakeGirlfriend = W;
        if (fakeGirlfriend == null || !fakeGirlfriend.isRuntimeActive()) {
            return false;
        }
        HugCompanion hugCompanion = fakeGirlfriend.v();
        return hugCompanion != null && hugCompanion.isGirlfriend(string);
    }

    @Override
    public void onEnable() {
        this.S();
        if (this.w == null) {
            BlacklistLog.info("FakeGirlfriend", "Enabled; the girlfriend spawns once its implementation attaches", new Object[0]);
        }
    }

    @Override
    public void onDisable() {
        HugCompanion hugCompanion = this.A();
        this.w = null;
        if (hugCompanion != null) {
            hugCompanion.remove();
        }
    }

    @Override
    public void onTick() {
        ClientPlayerEntity clientPlayerEntity = this.getPlayer();
        ClientWorld clientWorld = FakeGirlfriend.getMc().world;
        if (clientPlayerEntity == null || clientWorld == null) {
            return;
        }
        this.S();
        if (this.w != null) {
            this.w.tick(clientPlayerEntity, clientWorld, this.g);
        }
    }

    private void S() {
        HugCompanion hugCompanion = this.b();
        ClientPlayerEntity clientPlayerEntity = FakeGirlfriend.getMc().player;
        if (hugCompanion == null || hugCompanion == this.w || clientPlayerEntity == null) {
            return;
        }
        if (this.w != null) {
            BlacklistLog.info("FakeGirlfriend", "Implementation replaced; spawning again", new Object[0]);
            this.w.remove();
        }
        this.w = hugCompanion;
        hugCompanion.spawn(clientPlayerEntity, this.g);
    }

    private void q() {
        if (!this.isRuntimeActive()) {
            return;
        }
        HugCompanion hugCompanion = this.v();
        if (hugCompanion != null) {
            hugCompanion.rename(this.getPlayer(), this.g);
        }
    }

    public static void extract(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f) {
        FakeGirlfriend fakeGirlfriend = W;
        if (fakeGirlfriend == null || !fakeGirlfriend.isRuntimeActive()) {
            return;
        }
        HugCompanion hugCompanion = fakeGirlfriend.v();
        if (hugCompanion != null) {
            hugCompanion.extract(playerLikeEntity, playerEntityRenderState, f, fakeGirlfriend.g);
        }
    }

    private HugCompanion v() {
        HugCompanion hugCompanion = this.A();
        return hugCompanion != null && hugCompanion == this.w ? hugCompanion : null;
    }

    private HugCompanion b() {
        return d ? (i == null ? null : i.get()) : this.v;
    }

    private HugCompanion A() {
        return d ? (m == null ? null : m.get()) : this.v;
    }

    public static void useStreamedCompanion(Supplier<HugCompanion> supplier, Supplier<HugCompanion> supplier2) {
        if (!d) {
            throw new IllegalStateException("The streamed Fake Girlfriend host requires its bootstrap marker");
        }
        i = Objects.requireNonNull(supplier);
        m = Objects.requireNonNull(supplier2);
    }

    static {
        SKINS = new String[]{"Alex", "Ari", "Efe", "Makena", "Noor", "Sunny", "Zuri"};
    }

    private final class Live
    implements HugCompanion.Choice {
        private Live() {
        }

        @Override
        public String name() {
            return (String)FakeGirlfriend.this.B.getValue();
        }

        @Override
        public String skin() {
            return (String)FakeGirlfriend.this.o.getValue();
        }

        @Override
        public double height() {
            return (Double)FakeGirlfriend.this.f.getValue();
        }

        @Override
        public double hugEvery() {
            return (Double)FakeGirlfriend.this.u.getValue();
        }

        @Override
        public double hugLength() {
            return (Double)FakeGirlfriend.this.A.getValue();
        }

        @Override
        public int hugKey() {
            return (Integer)FakeGirlfriend.this.T.getValue();
        }

        @Override
        public boolean hugBack() {
            return (Boolean)FakeGirlfriend.this.H.getValue();
        }

        @Override
        public boolean hearts() {
            return (Boolean)FakeGirlfriend.this.M.getValue();
        }

        @Override
        public boolean messages() {
            return (Boolean)FakeGirlfriend.this.p.getValue();
        }

        @Override
        public boolean copyEmotes() {
            return (Boolean)FakeGirlfriend.this.r.getValue();
        }
    }
}

