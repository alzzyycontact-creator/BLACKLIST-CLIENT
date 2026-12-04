/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.FakeFriendsFactory
 *  net.minecraft.client.world.ClientWorld
 *  net.minecraft.client.network.ClientPlayerEntity
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.FriendPair;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.render.Emotes;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.client.network.ClientPlayerEntity;

public final class FakeFriends
extends Module {
    private static final boolean c = FakeFriends.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<FriendPair> p;
    private static Supplier<FriendPair> S;
    private static FakeFriends s;
    private final StringSetting Q = this.addSetting(FakeFriends.B("Friend 1", "Name shown above the friend on your left", "BlacklistFriend1"));
    private final StringSetting N = this.addSetting(FakeFriends.B("Friend 2", "Name shown above the friend on your right", "BlacklistFriend2"));
    private final ModeSetting M = this.addSetting(new ModeSetting("Skin", "Default gives each friend a vanilla skin, Yours dresses them like you, From Names copies the Minecraft account with each friend's name", "Default", "Default", "Yours", "From Names"));
    private final ModeSetting b = this.addSetting(new ModeSetting("Behavior", "Follow walks beside you and looks where you look; Stay keeps them where they spawned, facing you", "Follow", "Follow", "Stay"));
    private final NumberSetting j = this.addSetting(new NumberSetting("Spacing", "Blocks between you and each friend", 1.2, 0.8, 3.0, 0.1));
    private final BooleanSetting r = this.addSetting(new BooleanSetting("Copy Sneak", "Friends crouch when you crouch", true));
    private final BooleanSetting F = this.addSetting(new BooleanSetting("Copy Emotes", "Friends play your emote with you; held props come along, the Maybach and boulder stay yours", true));
    private final FriendPair z = c ? null : new com.blacklist.loader.features.render.wr();
    private final FriendPair.Choice u = new Live();
    private FriendPair o;

    public FakeFriends() {
        super("Fake Friends", "Spawns two fake friends beside you that follow you and copy your emotes", Category.PLAYER, -1);
        s = this;
        this.r.visibleWhen(() -> this.b.is("Follow"));
        this.Q.onChange(string -> this.H(0));
        this.N.onChange(string -> this.H(1));
        Emotes.addCompanions(object -> {
            FakeFriends fakeFriends = s;
            return fakeFriends != null && fakeFriends.isRuntimeActive() && (Boolean)fakeFriends.F.getValue() != false && fakeFriends.s(object);
        });
    }

    private static StringSetting B(String string2, String string3, String string4) {
        return new StringSetting(string2, string3, string4).refusing(string -> !SkinChanger.validUsername(string), "Use 1 to 16 letters, digits or underscores").placeholder("Name");
    }

    public List<Setting<?>> identitySettings() {
        return List.of(this.Q, this.N, this.M);
    }

    public List<Setting<?>> behaviorSettings() {
        return List.of(this.b, this.j, this.r, this.F);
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
        FriendPair friendPair = this.i();
        return friendPair == null || friendPair != this.o ? "" : friendPair.status(this.u);
    }

    public static boolean isFakeFriend(String string) {
        FakeFriends fakeFriends = s;
        if (fakeFriends == null || !fakeFriends.isRuntimeActive()) {
            return false;
        }
        FriendPair friendPair = fakeFriends.i();
        return friendPair != null && friendPair == fakeFriends.o && friendPair.isFriend(string);
    }

    private boolean s(Object object) {
        FriendPair friendPair = this.i();
        return friendPair != null && friendPair == this.o && friendPair.owns(object);
    }

    @Override
    public void onEnable() {
        this.T();
        if (this.o == null) {
            BlacklistLog.info("FakeFriends", "Enabled; the friends spawns once its implementation attaches", new Object[0]);
        }
    }

    @Override
    public void onDisable() {
        FriendPair friendPair = this.i();
        this.o = null;
        if (friendPair != null) {
            friendPair.remove();
        }
    }

    @Override
    public void onTick() {
        ClientPlayerEntity clientPlayerEntity = this.getPlayer();
        ClientWorld clientWorld = FakeFriends.getMc().world;
        if (clientPlayerEntity == null || clientWorld == null) {
            return;
        }
        this.T();
        if (this.o != null) {
            this.o.tick(clientPlayerEntity, clientWorld, this.u);
        }
    }

    private void T() {
        FriendPair friendPair = this.v();
        ClientPlayerEntity clientPlayerEntity = FakeFriends.getMc().player;
        if (friendPair == null || friendPair == this.o || clientPlayerEntity == null) {
            return;
        }
        if (this.o != null) {
            BlacklistLog.info("FakeFriends", "Implementation replaced; spawning again", new Object[0]);
            this.o.remove();
        }
        this.o = friendPair;
        friendPair.spawn(clientPlayerEntity, this.u);
    }

    private void H(int n) {
        if (this.o == null || !this.isRuntimeActive()) {
            return;
        }
        FriendPair friendPair = this.i();
        if (friendPair == this.o) {
            friendPair.rename(n, this.getPlayer(), this.u);
        }
    }

    private FriendPair v() {
        return c ? (p == null ? null : p.get()) : this.z;
    }

    private FriendPair i() {
        return c ? (S == null ? null : S.get()) : this.z;
    }

    public static void useStreamedPair(Supplier<FriendPair> supplier, Supplier<FriendPair> supplier2) {
        if (!c) {
            throw new IllegalStateException("The streamed Fake Friends host requires its bootstrap marker");
        }
        p = Objects.requireNonNull(supplier);
        S = Objects.requireNonNull(supplier2);
    }

    private final class Live
    implements FriendPair.Choice {
        private Live() {
        }

        @Override
        public String name(int n) {
            return (String)(n == 0 ? FakeFriends.this.Q : FakeFriends.this.N).getValue();
        }

        @Override
        public String skin() {
            return (String)FakeFriends.this.M.getValue();
        }

        @Override
        public String behavior() {
            return (String)FakeFriends.this.b.getValue();
        }

        @Override
        public double spacing() {
            return (Double)FakeFriends.this.j.getValue();
        }

        @Override
        public boolean copySneak() {
            return (Boolean)FakeFriends.this.r.getValue();
        }

        @Override
        public boolean copyEmotes() {
            return (Boolean)FakeFriends.this.F.getValue();
        }
    }
}

