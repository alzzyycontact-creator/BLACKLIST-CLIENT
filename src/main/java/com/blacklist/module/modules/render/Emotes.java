/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.EmotesFactory
 *  net.minecraft.client.render.entity.state.PlayerEntityRenderState
 *  net.minecraft.client.gl.RenderPipelines
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.entity.PlayerLikeEntity
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.client.render.entity.model.PlayerEntityModel
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.InputBinding;
import com.blacklist.loader.EmotePlayback;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.NetworkImpact;
import com.blacklist.module.modules.render.IdleEmote;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ColorSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render3D;
import com.blacklist.render.UiOpacity;
import com.blacklist.render.emote.EmoteCatalog;
import com.blacklist.render.emote.EmoteRenderState;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.render.entity.model.PlayerEntityModel;

public final class Emotes
extends Module {
    private static final boolean j = Emotes.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<EmotePlayback> r;
    private static Supplier<EmotePlayback> S;
    private static Emotes o;
    private static Predicate<Object> n;
    public final KeybindSetting wheelKey = this.addSetting(new KeybindSetting("Wheel Key", "Hold to open the emote wheel, release over an emote to play it", 66));
    private final ModeSetting[] J = new ModeSetting[]{this.addSetting(new SlotSetting("Slot 1", "Top emote on the wheel", "Maybach Bounce")), this.addSetting(new SlotSetting("Slot 2", "Right emote on the wheel", "Money Spread")), this.addSetting(new SlotSetting("Slot 3", "Bottom emote on the wheel", "Crypto Mining")), this.addSetting(new SlotSetting("Slot 4", "Left emote on the wheel", "Floss")), this.addSetting(new SlotSetting("Slot 5", "Top right emote on the wheel", "Take the L")), this.addSetting(new SlotSetting("Slot 6", "Bottom right emote on the wheel", "AK Spray")), this.addSetting(new SlotSetting("Slot 7", "Bottom left emote on the wheel", "Vape Hit")), this.addSetting(new SlotSetting("Slot 8", "Top left emote on the wheel", "Sad"))};
    public final BooleanSetting thirdPerson = this.addSetting(new BooleanSetting("Third Person", "Switch to third person while an emote plays, then switch back", true));
    public final NumberSetting musicVolume = this.addSetting(new NumberSetting(this, "Music Volume", "Loudness of your emote songs from the emote music resource pack; 0% is silent. Players and Master sliders also apply", 0.3, 0.0, 1.0, 0.05){

        @Override
        public String getEditValueAsString() {
            return Long.toString(Math.round((Double)this.getValue() * 100.0));
        }

        @Override
        public String getValueAsString() {
            return this.getEditValueAsString() + "%";
        }

        @Override
        public void setFromEditString(String string) {
            this.setValue(Double.parseDouble(string.trim().replace("%", "")) / 100.0);
        }
    });
    // --- Interaction and comfort -------------------------------------------------
    public final BooleanSetting wheelGate = this.addSetting(new BooleanSetting(
            "Wheel Needs Empty Hand",
            "Only open the wheel with an empty main hand, so it never fights with item use",
            false));
    public final BooleanSetting cancelOnDamage = this.addSetting(new BooleanSetting(
            "Cancel On Damage",
            "Stop the emote the moment you take damage",
            false));
    public final BooleanSetting cancelOnMove = this.addSetting(new BooleanSetting(
            "Cancel On Move",
            "Stop the emote as soon as you start walking",
            false));
    public final NumberSetting wheelScale = this.addSetting(new NumberSetting(
            "Wheel Scale", "Size of the emote wheel", 1.0, 0.6, 1.8, 0.05));
    public final NumberSetting wheelOpacity = this.addSetting(new NumberSetting(
            "Wheel Opacity", "Background opacity of the emote wheel, 0 to 255",
            210.0, 0.0, 255.0, 5.0));
    public final BooleanSetting showNames = this.addSetting(new BooleanSetting(
            "Wheel Names", "Print the emote name under each tile", true));
    public final BooleanSetting loopPreview = this.addSetting(new BooleanSetting(
            "Wheel Preview",
            "Play the hovered routine on your own character while the wheel is open",
            false));
    public final ColorSetting wheelAccent = this.addSetting(new ColorSetting(
            "Wheel Accent", "Colour of the hovered tile and its outline", -1381654));

    private boolean x;
    private final EmotePlayback C = j ? null : new com.blacklist.loader.features.render.r0();

    public Emotes() {
        super("Emotes", "Hold a key to pick an emote from a wheel, like in Fortnite", Category.RENDER, -1);
        o = this;
    }

    public static Emotes getInstance() {
        return o;
    }

    @Override
    public Set<NetworkImpact> getNetworkImpacts() {
        return Set.of(NetworkImpact.RENDER_ONLY);
    }

    public List<String> slotLabels() {
        return Arrays.stream(this.J).map(Setting::getValue).toList();
    }

    public int wheelKeyCode() {
        return (Integer)this.wheelKey.getValue();
    }

    public boolean isPlaying() {
        EmotePlayback emotePlayback = this.Y();
        return emotePlayback != null && emotePlayback.playing();
    }

    public boolean emoting() {
        EmotePlayback emotePlayback = this.Y();
        return emotePlayback != null && emotePlayback.emoting();
    }

    public boolean idling() {
        return this.isPlaying() && this.J();
    }

    private boolean J() {
        EmotePlayback emotePlayback = this.Y();
        return emotePlayback != null && emotePlayback.idle();
    }

    private boolean U() {
        if (this.isRuntimeActive()) {
            return true;
        }
        IdleEmote idleEmote = IdleEmote.getInstance();
        return this.J() && idleEmote != null && idleEmote.isRuntimeActive();
    }

    public boolean startIdle(EmoteCatalog.Entry entry) {
        if (entry == null || this.emoting() || !this.isInGame()) {
            return false;
        }
        EmotePlayback emotePlayback = this.r();
        return emotePlayback != null && emotePlayback.startIdle(entry);
    }

    public void tickIdlePlayback() {
        if (this.J() && !this.isRuntimeActive()) {
            this.I();
        }
    }

    public void stopIdle(String string) {
        EmotePlayback emotePlayback = this.Y();
        if (emotePlayback == null || !emotePlayback.emoting() || !emotePlayback.idle()) {
            return;
        }
        IdleEmote idleEmote = IdleEmote.getInstance();
        if (this.isRuntimeActive() || idleEmote != null && idleEmote.isRuntimeActive()) {
            emotePlayback.stop(string);
        } else {
            emotePlayback.end(string);
        }
    }

    public static void addCompanions(Predicate<Object> predicate) {
        if (predicate != null) {
            n = n.or(predicate);
        }
    }

    public String playingLabel() {
        EmotePlayback emotePlayback = this.Y();
        return emotePlayback != null && emotePlayback.playing() ? emotePlayback.label() : "";
    }

    @Override
    public void onEnable() {
        this.x = this.h();
        BlacklistLog.debug("Emotes", "Ready; wheel key={}, slots={}", this.wheelKey.getValue(), this.slotLabels());
    }

    @Override
    public void onDisable() {
        Object object;
        Object object2;
        object = IdleEmote.getInstance();
        if (this.J() && object != null && ((Module)object).isRuntimeActive()) {
            return;
        }
        object2 = this.Y();
        if (object2 != null) {
            ((EmotePlayback)object2).end("module disabled");
        }
    }

    @Override
    public void onTick() {
        boolean held = this.h();
        boolean wasHeld = this.x;
        this.x = held;
        this.I();
        // The Wheel Key setting says "Hold to open the emote wheel" but nothing ever
        // opened one: the screen was missing from the recovery source drop. Open on
        // the press edge; EmoteWheelScreen closes itself on release or click.
        if (held && !wasHeld) {
            this.openWheel();
        }
        if (this.isPlaying()) {
            this.applyCancelRules();
        }
    }

    /**
     * Honours "Cancel On Damage" and "Cancel On Move".
     *
     * <p>Both are opt-in because a routine under fire is perfectly reasonable; the
     * point is that the player decides, rather than the emote locking them in place.
     */
    private void applyCancelRules() {
        MinecraftClient client = Emotes.getMc();
        if (client.player == null) {
            return;
        }
        if (this.cancelOnDamage.getValue()
                && (client.player.hurtTime > 0 || client.player.isDead())) {
            this.stop("damage");
            return;
        }
        if (this.cancelOnMove.getValue()) {
            net.minecraft.util.PlayerInput input = client.player.input.playerInput;
            if (input.forward() || input.backward() || input.left() || input.right()
                    || input.jump() || input.sneak()) {
                this.stop("movement");
            }
        }
    }

    /** Opens the radial picker unless a screen is already up or there is no world. */
    private void openWheel() {
        MinecraftClient client = Emotes.getMc();
        if (client == null || !this.isRuntimeActive() || !this.isInGame() || client.currentScreen != null) {
            return;
        }
        // "Wheel Needs Empty Hand": with a sword or a pearl in hand the wheel key tends
        // to be pressed at exactly the wrong moment, so let the player require an empty
        // hand before it opens.
        if (this.wheelGate.getValue() && client.player != null
                && !client.player.getMainHandStack().isEmpty()) {
            return;
        }
        client.setScreen(new com.blacklist.gui.menu.EmoteWheelScreen(this));
    }

    private boolean h() {
        MinecraftClient minecraftClient = Emotes.getMc();
        return minecraftClient.getWindow() != null && InputBinding.down(minecraftClient.getWindow().getHandle(), (Integer)this.wheelKey.getValue());
    }

    public void play(int n) {
        EmotePlayback emotePlayback;
        if (n < 0 || n >= this.J.length || !this.isRuntimeActive() || !this.isInGame()) {
            return;
        }
        EmoteCatalog.Entry entry = EmoteCatalog.find((String)this.J[n].getValue());
        EmotePlayback emotePlayback2 = emotePlayback = entry == null ? null : this.r();
        if (emotePlayback != null) {
            emotePlayback.play(entry, n, (Boolean)this.thirdPerson.getValue(), this.musicVolume::getValue);
        }
    }

    public void stop(String string) {
        EmotePlayback emotePlayback = this.Y();
        if (emotePlayback != null) {
            emotePlayback.stop(string);
        }
    }

    private void I() {
        EmotePlayback emotePlayback = this.r();
        if (emotePlayback != null) {
            emotePlayback.tick();
        }
    }

    public static void extract(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f) {
        EmotePlayback emotePlayback;
        EmoteRenderState emoteRenderState = (EmoteRenderState)playerEntityRenderState;
        Emotes emotes = o;
        boolean bl = playerLikeEntity == Emotes.getMc().player;
        EmotePlayback emotePlayback2 = emotePlayback = emotes == null ? null : emotes.Y();
        if (emotePlayback == null || !emotePlayback.emoting() || !emotes.U() || !bl && !n.test(playerLikeEntity)) {
            emoteRenderState.blacklist$setEmoteWeight(0.0f);
            emoteRenderState.blacklist$setEmoteProp(null, 0.0f);
            return;
        }
        boolean bl2 = false;
        if (bl) {
            Screen screen = Emotes.getMc().currentScreen;
            bl2 = screen == null || screen instanceof ChatScreen;
        }
        emotePlayback.extract(playerEntityRenderState, f, bl, bl2);
    }

    public static void clearProps() {
        EmotePlayback emotePlayback;
        Emotes emotes = o;
        EmotePlayback emotePlayback2 = emotePlayback = emotes == null ? null : emotes.Y();
        if (emotePlayback != null) {
            emotePlayback.clearProps();
        }
    }

    public static void prepareProps(float f) {
        EmotePlayback emotePlayback;
        Emotes emotes = o;
        EmotePlayback emotePlayback2 = emotePlayback = emotes == null ? null : emotes.Y();
        if (emotePlayback != null) {
            emotePlayback.prepareProps(f, emotes.U());
        }
    }

    public static void renderProps(Render3D render3D, boolean bl) {
        EmotePlayback emotePlayback;
        Emotes emotes = o;
        EmotePlayback emotePlayback2 = emotePlayback = emotes == null ? null : emotes.Y();
        if (emotePlayback != null) {
            emotePlayback.renderProps(render3D, bl);
        }
    }

    public static boolean handProp(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n) {
        Emotes emotes = o;
        EmotePlayback emotePlayback = emotes == null ? null : emotes.Y();
        return emotePlayback != null && emotePlayback.handProp(playerEntityModel, playerEntityRenderState, matrixStack, orderedRenderCommandQueue, n);
    }

    public static boolean posing(PlayerEntityRenderState playerEntityRenderState) {
        EmoteRenderState emoteRenderState;
        return playerEntityRenderState instanceof EmoteRenderState && (emoteRenderState = (EmoteRenderState)playerEntityRenderState).blacklist$emoteWeight() > 0.0f;
    }

    @Override
    public String getStatus() {
        if (!this.isRuntimeActive()) {
            return "Idle";
        }
        int n = (Integer)this.wheelKey.getValue();
        if (this.isPlaying()) {
            return this.playingLabel();
        }
        return n < 0 ? "Wheel key unbound" : "Hold " + InputBinding.name(n);
    }

    private EmotePlayback r() {
        return j ? (r == null ? null : r.get()) : this.C;
    }

    private EmotePlayback Y() {
        return j ? (S == null ? null : S.get()) : this.C;
    }

    public static void useStreamedPlayback(Supplier<EmotePlayback> supplier, Supplier<EmotePlayback> supplier2) {
        if (!j) {
            throw new IllegalStateException("The streamed Emotes host requires its bootstrap marker");
        }
        r = Objects.requireNonNull(supplier);
        S = Objects.requireNonNull(supplier2);
    }

    static {
        n = object -> false;
    }

    static final class SlotSetting
    extends ModeSetting {
        SlotSetting(String string, String string2, String string3) {
            this(string, string2, string3, EmoteCatalog.choices());
        }

        SlotSetting(String string, String string2, String string3, String[] stringArray) {
            super(string, string2, string3, stringArray);
        }

        @Override
        public String normalizeStoredValue(String value) {
            return "Ride".equals(value) ? (this.r.contains(EmoteCatalog.EMPTY) ? EmoteCatalog.EMPTY : "Sad") : value;
        }

        @Override
        public int previewSize() {
            return 44;
        }

        @Override
        public void drawPreview(DrawContext drawContext, String string, int n, int n2, int n3) {
            EmoteCatalog.Entry entry = EmoteCatalog.find(string);
            if (entry == null) {
                return;
            }
            int n4 = 192;
            drawContext.drawTexture(RenderPipelines.GUI_TEXTURED, entry.icon(), n, n2, 0.0f, 0.0f, n3, n3, n4, n4, n4, n4, UiOpacity.color(-1));
        }
    }
}

