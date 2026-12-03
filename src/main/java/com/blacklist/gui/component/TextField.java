/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  org.lwjgl.glfw.GLFW
 */
package com.blacklist.gui.component;

import com.blacklist.gui.GuiSounds;
import com.blacklist.gui.UiServices;
import com.blacklist.gui.component.Component;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import com.blacklist.render.TypedTextMotion;
import com.blacklist.render.UiIcons;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import org.lwjgl.glfw.GLFW;

public final class TextField
extends Component {
    public String value = "";
    private final String w;
    private final int l;
    private boolean E;
    private final Animation U = new Animation(0.0);
    private final TypedTextMotion W = new TypedTextMotion();
    private final Consumer<String> v;
    private Runnable a;
    private Function<String, List<String>> Z;
    private List<String> q = List.of();
    private String R;
    private int X;
    private boolean n;
    private boolean D;
    public String icon = "";
    public int radius = -1;

    public TextField secret() {
        this.D = true;
        return this;
    }

    public String displayedValue() {
        return this.D ? "*".repeat(this.value.codePointCount(0, this.value.length())) : this.value;
    }

    public TextField onAutocomplete(Function<String, List<String>> function) {
        this.Z = function;
        this.R = null;
        return this;
    }

    public String suggestion() {
        if (this.D || this.Z == null || this.value.isBlank()) {
            return "";
        }
        if (!this.value.equals(this.R)) {
            this.R = this.value;
            this.X = 0;
            this.n = false;
            this.q = this.Z.apply(this.value).stream().filter(string -> string.length() <= this.l).filter(string -> !string.equalsIgnoreCase(this.value)).limit(6L).toList();
        }
        return this.n || this.q.isEmpty() ? "" : this.q.get(this.X);
    }

    public boolean acceptCompletion() {
        if (!this.focused) {
            return false;
        }
        String string = this.suggestion();
        if (string.isEmpty()) {
            return false;
        }
        this.value = string;
        this.E = false;
        this.L();
        this.n = true;
        this.R = this.value;
        return true;
    }

    private void L() {
        this.R = null;
        this.n = false;
        this.v.accept(this.value);
    }

    private boolean d(int n) {
        if (n == 262) {
            return this.acceptCompletion();
        }
        if (n != 264 && n != 265 && n != 256 || this.suggestion().isEmpty()) {
            return false;
        }
        if (n == 256) {
            this.n = true;
        } else {
            this.X = Math.floorMod(this.X + (n == 265 ? -1 : 1), this.q.size());
        }
        return true;
    }

    public void selectContents() {
        this.E = true;
    }

    public TextField onSubmit(Runnable runnable) {
        this.a = runnable;
        return this;
    }

    public TextField(String string, Consumer<String> consumer) {
        this(string, consumer, 64);
    }

    public TextField(String string, Consumer<String> consumer, int n) {
        this.l = n;
        this.w = string;
        this.v = consumer;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        int n3;
        double d = UiServices.animateControl(this.U, this.focused ? 1.0 : 0.0, 180);
        if (this.radius < 0) {
            GlassUi.input(drawContext, this.x, this.y, this.width, this.height, d);
        } else {
            GlassUi.input(drawContext, this.x, this.y, this.width, this.height, this.radius, d);
        }
        String string = this.displayedValue();
        this.W.update(string, System.nanoTime(), !this.D && this.focused && UiServices.typingMotion());
        int n4 = this.y + (this.height - 9) / 2;
        int n5 = n3 = this.icon.isEmpty() ? 6 : 26;
        if (!this.icon.isEmpty()) {
            UiIcons.draw(drawContext, UiIcons.named(this.icon), this.x + 9, this.y + (this.height - 12) / 2, 12, ColorUtil.mix(Theme.QUIET, Theme.TEXT, d * 0.6));
        }
        drawContext.enableScissor(this.x + n3, this.y + 2, this.x + this.width - 6, this.y + this.height - 2);
        try {
            if (this.value.isEmpty()) {
                FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.w, this.width - n3 - 6), this.x + n3, n4, Theme.QUIET);
            } else {
                int n6 = FontManager.uiWidth(string);
                int n7 = this.x + n3 - Math.max(0, n6 + (this.focused ? FontManager.uiWidth("_") : 0) - (this.width - n3 - 6));
                if (!this.W.moving()) {
                    FontManager.uiDraw(drawContext, string, n7, n4, Theme.TEXT);
                } else {
                    int n8;
                    for (int i = 0; i < string.length(); i += Character.charCount(n8)) {
                        n8 = string.codePointAt(i);
                        String string2 = new String(Character.toChars(n8));
                        int n9 = n7 + FontManager.uiWidth(string.substring(0, i));
                        if (n9 + FontManager.uiWidth(string2) < this.x + n3 || n9 >= this.x + this.width - 6) continue;
                        drawContext.getMatrices().pushMatrix();
                        drawContext.getMatrices().translate(0.0f, (float)this.W.offset(i));
                        try {
                            FontManager.uiDraw(drawContext, string2, n9, n4, this.W.color(Theme.TEXT, i));
                            continue;
                        }
                        finally {
                            drawContext.getMatrices().popMatrix();
                        }
                    }
                }
                if (this.focused) {
                    String string3 = this.suggestion();
                    if (!string3.isEmpty()) {
                        if (string3.regionMatches(true, 0, this.value, 0, this.value.length())) {
                            FontManager.uiDraw(drawContext, string3.substring(this.value.length()), n7 + n6, n4, ColorUtil.fade(Theme.MUTED, 0.65));
                        } else {
                            String string4 = "Tab: " + string3;
                            int n10 = FontManager.uiWidth(string4, FontManager.Role.HELP);
                            if (n6 + n10 + 18 <= this.width) {
                                FontManager.uiDraw(drawContext, string4, this.x + this.width - n10 - 6, n4, Theme.MUTED, FontManager.Role.HELP);
                            }
                        }
                    }
                    Render2D.rect(drawContext, n7 + n6, n4, 1, 9, Theme.TEXT);
                }
            }
        }
        finally {
            drawContext.disableScissor();
        }
    }

    @Override
    public boolean click(double d, double d2, int n) {
        this.E = false;
        this.focused = n == 0 && this.contains(d, d2);
        return this.focused;
    }

    @Override
    public boolean character(int n) {
        if (!this.focused || Character.isISOControl(n)) {
            return false;
        }
        if (this.E) {
            this.value = "";
            this.E = false;
        }
        if (this.value.length() + Character.charCount(n) > this.l) {
            return false;
        }
        this.value = this.value + new String(Character.toChars(n));
        this.L();
        GuiSounds.play(GuiSounds.Cue.TYPING);
        return true;
    }

    @Override
    public boolean key(int n) {
        boolean bl;
        if (!this.focused) {
            return false;
        }
        if (this.d(n)) {
            return true;
        }
        if ((n == 257 || n == 335) && this.a != null) {
            this.a.run();
            return true;
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        long l = minecraftClient.getWindow().getHandle();
        boolean bl2 = bl = GLFW.glfwGetKey((long)l, (int)341) == 1 || GLFW.glfwGetKey((long)l, (int)345) == 1;
        if (bl && n == 86) {
            this.paste(minecraftClient.keyboard.getClipboard());
        } else if (bl && n == 65) {
            this.E = true;
        } else if (n == 259 && !this.value.isEmpty()) {
            GuiSounds.play(GuiSounds.Cue.TYPING);
            if (this.E) {
                this.value = "";
                this.E = false;
                this.L();
                return true;
            }
            this.value = this.value.substring(0, this.value.offsetByCodePoints(this.value.length(), -1));
            this.L();
        } else if (n == 256) {
            this.focused = false;
        }
        return true;
    }

    public void paste(String string) {
        int n;
        if (!this.focused || string == null) {
            return;
        }
        String string2 = string.replaceAll("[\\p{Cntrl}]", " ");
        if (this.E) {
            this.value = "";
            this.E = false;
        }
        if ((n = Math.min(string2.length(), Math.max(0, this.l - this.value.length()))) > 0 && n < string2.length() && Character.isHighSurrogate(string2.charAt(n - 1)) && Character.isLowSurrogate(string2.charAt(n))) {
            --n;
        }
        this.value = this.value + string2.substring(0, n);
        this.L();
        GuiSounds.play(GuiSounds.Cue.TYPING);
    }
}

