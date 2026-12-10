/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.DrawContext
 */
package com.blacklist.gui.component;

import com.blacklist.render.Render2D;
import net.minecraft.client.gui.DrawContext;

public abstract class Component {
    public int x;
    public int y;
    public int width;
    public int height = 24;
    public boolean visible = true;
    public boolean enabled = true;
    public boolean focused;
    public boolean keyboardFocus;
    private int column = -1;

    /** Column index used by the column-based settings layout, -1 for the flat stack. */
    public final void column(int n) {
        this.column = n;
    }

    public final int column() {
        return this.column;
    }

    public void bounds(int n, int n2, int n3) {
        this.x = n;
        this.y = n2;
        this.width = n3;
    }

    public boolean contains(double d, double d2) {
        return this.visible && this.enabled && Render2D.contains(d, d2, this.x, this.y, this.width, this.height);
    }

    public abstract void render(DrawContext var1, int var2, int var3);

    public boolean click(double d, double d2, int n) {
        return false;
    }

    public void drag(double d, double d2) {
    }

    public void release() {
    }

    public boolean key(int n) {
        return false;
    }

    public boolean character(int n) {
        return false;
    }

    public boolean captureMouse(int n) {
        return false;
    }

    public void blur() {
        this.focused = false;
        this.keyboardFocus = false;
        this.release();
    }
}

