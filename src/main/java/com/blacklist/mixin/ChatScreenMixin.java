/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.font.DrawnTextConsumer
 *  net.minecraft.client.font.DrawnTextConsumer$ClickHandler
 *  net.minecraft.text.Text
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.widget.TextFieldWidget
 *  net.minecraft.client.gui.screen.ChatScreen
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.client.gui.screen.ChatInputSuggestor
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin;

import com.blacklist.control.KeyCodes;
import com.blacklist.gui.ChatLifecycle;
import com.blacklist.gui.HandEditor;
import com.blacklist.gui.HudEditor;
import com.blacklist.gui.HudOverlay;
import com.blacklist.render.BlacklistLog;
import java.util.List;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.font.DrawnTextConsumer;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ChatScreen.class})
public abstract class ChatScreenMixin
extends Screen implements ChatLifecycle {
    @Shadow
    protected TextFieldWidget chatField;
    @Shadow
    private ChatInputSuggestor chatInputSuggestor;
    @Unique
    private final HudEditor o = new HudEditor();
    @Unique
    private final HandEditor Z = new HandEditor();

    // tick() override'i NoChatReports ile cakisir ve ChatScreen tick'i
    // declare etmedigi icin buraya @Inject de calismaz. ScreenTickMixin,
    // Screen.tick TAIL'den bu metodu ChatLifecycle uzerinden cagirir.
    @Override
    public void blacklist$tickLifecycle() {
        this.o.lifecycle(this.client.isWindowFocused(), this.p == this.client.world);
        this.Z.lifecycle(this.client.isWindowFocused());
    }
    @Unique
    private Object p;

    protected ChatScreenMixin(Text text) {
        super(text);
    }

    @Unique
    private boolean k() {
        return ((Object)((Object)this)).getClass() == ChatScreen.class && this.client.player != null && this.client.world != null;
    }

    @Unique
    private boolean q(double d, double d2) {
        if (d2 >= (double)(this.height - 14) || this.chatField.isMouseOver(d, d2)) {
            return true;
        }
        if (this.chatInputSuggestor.window != null && this.chatInputSuggestor.window.area.contains((int)d, (int)d2)) {
            return true;
        }
        DrawnTextConsumer.ClickHandler clickHandler = new DrawnTextConsumer.ClickHandler(this.getTextRenderer(), (int)d, (int)d2).insert(true);
        this.client.inGameHud.getChatHud().render((DrawnTextConsumer)clickHandler, this.height, this.client.inGameHud.getTicks(), true);
        return clickHandler.getStyle() != null;
    }

    @Inject(method={"init"}, at={@At(value="HEAD")})
    private void blacklistResizeRelease(CallbackInfo callbackInfo) {
        this.o.lifecycle(this.client.isWindowFocused(), this.p == null || this.p == this.client.world);
        this.o.close();
        this.Z.close();
    }

    @Inject(method={"init"}, at={@At(value="TAIL")})
    private void blacklistStart(CallbackInfo callbackInfo) {
        this.p = this.client.world;
        if (this.k()) {
            BlacklistLog.debug("HUD editor", "Chat mouse editing ready", new Object[0]);
        }
    }

    @Inject(method={"mouseClicked"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistCapture(Click click2, boolean bl, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        this.o.lifecycle(this.client.isWindowFocused(), this.p == this.client.world);
        if (this.k() && (this.o.gesturing() || this.Z.gesturing())) {
            callbackInfoReturnable.setReturnValue(true);
        } else if (this.k() && this.q(click2.x(), click2.y())) {
            this.o.dismissMenu();
            this.Z.deselect();
        }
    }

    @Inject(method={"mouseClicked"}, at={@At(value="RETURN")}, cancellable=true)
    private void blacklistClick(Click click2, boolean bl, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (((Boolean)callbackInfoReturnable.getReturnValue()).booleanValue() || !this.k() || !this.client.isWindowFocused()) {
            return;
        }
        List<HudOverlay.Rendered> list = HudOverlay.rendered();
        boolean bl2 = this.q(click2.x(), click2.y());
        if (!bl2 && !this.o.claims(click2.x(), click2.y(), this.width, this.height, list) && this.Z.click(click2.x(), click2.y(), KeyCodes.button(click2))) {
            this.o.select(null);
            callbackInfoReturnable.setReturnValue(true);
            return;
        }
        this.Z.deselect();
        if (this.o.click(click2.x(), click2.y(), KeyCodes.button(click2), this.width, this.height, list, bl2)) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }

    public boolean mouseDragged(Click click2, double d, double d2) {
        this.o.lifecycle(this.client.isWindowFocused(), this.p == this.client.world);
        if (this.k() && this.Z.drag(click2.x(), click2.y(), KeyCodes.button(click2))) {
            return true;
        }
        if (this.k() && this.o.drag(click2.x(), click2.y(), KeyCodes.button(click2), this.width, this.height, this.client.isAltPressed())) {
            return true;
        }
        return super.mouseDragged(click2, d, d2);
    }

    public boolean mouseReleased(Click click2) {
        this.o.lifecycle(this.client.isWindowFocused(), this.p == this.client.world);
        if (this.k() && this.Z.release(KeyCodes.button(click2))) {
            return true;
        }
        if (this.k() && this.o.release(KeyCodes.button(click2))) {
            return true;
        }
        return super.mouseReleased(click2);
    }

    @Inject(method={"mouseScrolled"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistPanelScroll(double d, double d2, double d3, double d4, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (!this.k() || !this.client.isWindowFocused()) {
            return;
        }
        boolean bl = this.q(d, d2);
        if (this.o.scroll(d, d2, d4, bl) || !bl && !this.o.claims(d, d2, this.width, this.height, HudOverlay.rendered()) && this.Z.scroll(d, d2, d4)) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }

    @Inject(method={"keyPressed"}, at={@At(value="HEAD")}, cancellable=true)
    private void blacklistPanelKey(KeyInput keyInput, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        if (this.k() && this.client.isWindowFocused() && this.o.panelKey(KeyCodes.key(keyInput))) {
            callbackInfoReturnable.setReturnValue(true);
        }
    }

    public boolean charTyped(CharInput charInput) {
        if (this.k() && this.client.isWindowFocused() && this.o.panelCharacter(charInput.codepoint())) {
            return true;
        }
        return super.charTyped(charInput);
    }

    @Inject(method={"render"}, at={@At(value="HEAD")})
    private void blacklistDecorations(DrawContext drawContext, int n, int n2, float f, CallbackInfo callbackInfo) {
        this.o.lifecycle(this.client.isWindowFocused(), this.p == this.client.world);
        if (this.k() && this.client.isWindowFocused()) {
            drawContext.createNewRootLayer();
            boolean bl = this.q(n, n2);
            this.Z.render(drawContext, n, n2, bl || this.o.claims(n, n2, this.width, this.height, HudOverlay.rendered()));
            this.o.render(drawContext, n, n2, this.width, this.height, bl);
            drawContext.createNewRootLayer();
        }
    }

    @Inject(method={"removed"}, at={@At(value="HEAD")})
    private void blacklistStop(CallbackInfo callbackInfo) {
        this.o.lifecycle(true, true);
        this.o.close();
        this.Z.close();
    }
}

