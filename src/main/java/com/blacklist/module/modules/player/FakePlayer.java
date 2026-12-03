/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.FakePlayerFactory
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.registry.Registries
 */
package com.blacklist.module.modules.player;

import com.blacklist.loader.TrainingDummy;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.render.SkinChanger;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;

public final class FakePlayer
extends Module {
    private static final boolean j = FakePlayer.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<TrainingDummy> P;
    private static Supplier<TrainingDummy> s;
    private static final String U = "BLACKLIST_NPC";
    private static FakePlayer R;
    private final StringSetting S = this.addSetting(new StringSetting("Name", "Name shown above the player", "BLACKLIST_NPC").refusing(string -> !SkinChanger.validUsername(string), "Use 1 to 16 letters, digits or underscores").placeholder("Name"));
    private final ModeSetting d = this.addSetting(new ModeSetting("Skin", "Default is the vanilla skin, Yours mirrors your current skin, Player copies a Minecraft account", "Default", "Default", "Yours", "Player"));
    private final StringSetting t = this.addSetting(new StringSetting("Skin Player", "Username to copy; empty uses the Name", "").refusing(string -> !string.isEmpty() && !SkinChanger.validUsername(string), "Use 1 to 16 letters, digits or underscores").placeholder("Same as Name"));
    private final ModeSetting A = this.addSetting(new ItemChoice("Main Hand", "Item held in the main hand", "minecraft:netherite_sword"));
    private final ModeSetting H = this.addSetting(new ItemChoice("Off Hand", "Item held in the off hand; a totem pops at low health", "minecraft:totem_of_undying"));
    private final ModeSetting p = this.addSetting(new ModeSetting("Armor", "Armor set worn by the player", "None", "None", "Leather", "Chainmail", "Iron", "Golden", "Copper", "Diamond", "Netherite"));
    private final BooleanSetting b = this.addSetting(new BooleanSetting("Glint", "Show the enchantment shimmer on armor and held items", false));
    private final ModeSetting z = this.addSetting(new ModeSetting("Facing", "Which way the player looks", "South", "South", "Spawn Direction", "Face You"));
    private final BooleanSetting w = this.addSetting(new BooleanSetting("Sneak", "Crouch in place", false));
    private final TrainingDummy n = j ? null : new com.blacklist.loader.features.render.g4();
    private final TrainingDummy.Choice O = new Live();
    private TrainingDummy f;

    public FakePlayer() {
        super("Fake Player", "Spawns a fake player on your end to test combat and effects on", Category.PLAYER, -1);
        R = this;
        this.t.visibleWhen(() -> this.d.is("Player"));
        this.b.visibleWhen(() -> !this.p.is("None") || !this.A.is("minecraft:air") || !this.H.is("minecraft:air"));
        this.S.onChange(string -> this.R());
        this.A.onChange(string -> this.T());
        this.H.onChange(string -> this.T());
        this.p.onChange(string -> this.T());
        this.b.onChange(bl -> this.T());
    }

    public List<Setting<?>> identitySettings() {
        return List.of(this.S, this.d, this.t);
    }

    public List<Setting<?>> equipmentSettings() {
        return List.of(this.A, this.H, this.p, this.b);
    }

    public List<Setting<?>> poseSettings() {
        return List.of(this.z, this.w);
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    @Override
    public String getStatus() {
        if (!this.d.is("Player")) {
            return "";
        }
        TrainingDummy trainingDummy = this.q();
        return trainingDummy == null ? "" : trainingDummy.status();
    }

    public static void onAttack(Entity entity) {
        FakePlayer fakePlayer = R;
        if (fakePlayer == null || !fakePlayer.isRuntimeActive() || fakePlayer.f == null) {
            return;
        }
        TrainingDummy trainingDummy = fakePlayer.q();
        if (trainingDummy == fakePlayer.f) {
            trainingDummy.attacked(entity, fakePlayer.getPlayer());
        }
    }

    @Override
    public void onEnable() {
        this.e();
        if (this.f == null) {
            BlacklistLog.info("FakePlayer", "Enabled; the player spawns once its implementation attaches", new Object[0]);
        }
    }

    @Override
    public void onDisable() {
        TrainingDummy trainingDummy = this.q();
        this.f = null;
        if (trainingDummy != null) {
            trainingDummy.remove();
        }
    }

    @Override
    public void onTick() {
        ClientPlayerEntity clientPlayerEntity = this.getPlayer();
        if (clientPlayerEntity == null) {
            return;
        }
        this.e();
        if (this.f != null) {
            this.f.tick(clientPlayerEntity, this.O);
        }
    }

    private void e() {
        TrainingDummy trainingDummy = this.t();
        ClientPlayerEntity clientPlayerEntity = FakePlayer.getMc().player;
        if (trainingDummy == null || trainingDummy == this.f || clientPlayerEntity == null) {
            return;
        }
        if (this.f != null) {
            BlacklistLog.info("FakePlayer", "Implementation replaced; spawning again", new Object[0]);
            this.f.remove();
        }
        this.f = trainingDummy;
        trainingDummy.spawn(clientPlayerEntity, this.O);
    }

    private void R() {
        if (this.f == null || !this.isRuntimeActive()) {
            return;
        }
        TrainingDummy trainingDummy = this.q();
        if (trainingDummy == this.f) {
            trainingDummy.rename(this.O);
        }
    }

    private void T() {
        TrainingDummy trainingDummy = this.q();
        if (trainingDummy != null && trainingDummy == this.f) {
            trainingDummy.equip(this.O);
        }
    }

    private TrainingDummy t() {
        return j ? (P == null ? null : P.get()) : this.n;
    }

    private TrainingDummy q() {
        return j ? (s == null ? null : s.get()) : this.n;
    }

    public static void useStreamedDummy(Supplier<TrainingDummy> supplier, Supplier<TrainingDummy> supplier2) {
        if (!j) {
            throw new IllegalStateException("The streamed Fake Player host requires its bootstrap marker");
        }
        P = Objects.requireNonNull(supplier);
        s = Objects.requireNonNull(supplier2);
    }

    private static Item X(String string) {
        Identifier identifier = Identifier.tryParse((String)string);
        return identifier == null ? Items.AIR : (Item)Registries.ITEM.get(identifier);
    }

    private static final class ItemChoice
    extends ModeSetting {
        private static List<String> e;
        private final Map<String, ItemStack> u = new HashMap<String, ItemStack>();

        ItemChoice(String string, String string2, String string3) {
            super(string, string2, string3, ItemChoice.y());
        }

        private static String[] y() {
            if (e == null) {
                ArrayList<String> arrayList = new ArrayList<String>();
                arrayList.add("minecraft:air");
                Registries.ITEM.stream().filter(item -> item != Items.AIR).map(item -> Registries.ITEM.getId(item).toString()).sorted().forEach(arrayList::add);
                e = List.copyOf(arrayList);
            }
            return (String[])e.toArray(String[]::new);
        }

        @Override
        public boolean isSearchable() {
            return true;
        }

        @Override
        public String getModeLabel(String string2) {
            if (string2.equals("minecraft:air")) {
                return "Empty";
            }
            String string3 = string2.startsWith("minecraft:") ? string2.substring("minecraft:".length()) : string2;
            return Arrays.stream(string3.replace('_', ' ').split(" ")).map(string -> string.isEmpty() ? string : Character.toUpperCase(string.charAt(0)) + string.substring(1)).collect(Collectors.joining(" "));
        }

        @Override
        public ItemStack getModeIcon(String string2) {
            Item item = FakePlayer.X(string2);
            if (item == Items.AIR) {
                return ItemStack.EMPTY;
            }
            return this.u.computeIfAbsent(string2, string -> item.getDefaultStack());
        }
    }

    private final class Live
    implements TrainingDummy.Choice {
        private Live() {
        }

        @Override
        public String name() {
            return (String)FakePlayer.this.S.getValue();
        }

        @Override
        public String skin() {
            return (String)FakePlayer.this.d.getValue();
        }

        @Override
        public String skinPlayer() {
            return (String)FakePlayer.this.t.getValue();
        }

        @Override
        public String mainHand() {
            return (String)FakePlayer.this.A.getValue();
        }

        @Override
        public String offHand() {
            return (String)FakePlayer.this.H.getValue();
        }

        @Override
        public String armor() {
            return (String)FakePlayer.this.p.getValue();
        }

        @Override
        public boolean glint() {
            return (Boolean)FakePlayer.this.b.getValue();
        }

        @Override
        public String facing() {
            return (String)FakePlayer.this.z.getValue();
        }

        @Override
        public boolean sneak() {
            return (Boolean)FakePlayer.this.w.getValue();
        }
    }
}

