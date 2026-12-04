/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.component;

import com.blacklist.gui.component.Component;
import com.blacklist.render.FontManager;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;

public final class SectionHeading
extends Component {
    private final String f;
    private final BooleanSupplier W;
    private final boolean j;
    private final boolean E;

    public SectionHeading(String string) {
        this(string, () -> true);
    }

    public SectionHeading(String string, BooleanSupplier booleanSupplier) {
        this(string, booleanSupplier, false);
    }

    public SectionHeading(String string, BooleanSupplier booleanSupplier, boolean bl) {
        this(string, booleanSupplier, bl, false);
    }

    private SectionHeading(String string, BooleanSupplier booleanSupplier, boolean bl, boolean bl2) {
        this.f = string;
        this.W = booleanSupplier;
        this.j = bl;
        this.E = bl2;
        this.height = bl ? 16 : (bl2 ? 26 : 22);
        this.enabled = false;
    }

    public static SectionHeading divider(String string) {
        return new SectionHeading(string, () -> true, false, true);
    }

    public boolean shown() {
        return this.W.getAsBoolean();
    }

    @Override
    public void render(DrawContext drawContext, int n, int n2) {
        if (!this.visible) {
            return;
        }
        if (this.E) {
            FontManager.Role role = FontManager.Role.NAVIGATION;
            String string = FontManager.uiEllipsis(this.f.toUpperCase(Locale.ROOT), this.width - 48, role);
            int n3 = FontManager.uiWidth(string, role);
            int n4 = this.x + (this.width - n3) / 2;
            int n5 = this.y + 11;
            FontManager.uiDraw(drawContext, string, n4, n5 - role.height() / 2, Theme.QUIET, role);
            Render2D.hairline(drawContext, this.x + 4, n5, n4 - 8 - (this.x + 4), false, Theme.EDGE);
            Render2D.hairline(drawContext, n4 + n3 + 8, n5, this.x + this.width - 4 - (n4 + n3 + 8), false, Theme.EDGE);
            return;
        }
        if (this.j) {
            FontManager.uiDraw(drawContext, FontManager.uiEllipsis(this.f, this.width, FontManager.Role.SECTION), this.x, this.y + 3, Theme.TEXT, FontManager.Role.SECTION);
            return;
        }
        FontManager.Role role = FontManager.Role.EYEBROW;
        String string = FontManager.uiEllipsis(this.f.toUpperCase(Locale.ROOT), this.width - 8, role);
        int n6 = this.y + this.height - role.height() - 2;
        FontManager.uiDraw(drawContext, string, this.x + 4, n6, Theme.QUIET, role);
        if (Theme.workspaceStyle()) {
            int n7 = this.x + 4 + FontManager.uiWidth(string, role) + 6;
            Render2D.hairline(drawContext, n7, n6 + role.height() / 2, this.x + this.width - 4 - n7, false, Theme.EDGE);
        }
    }
}

