/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.text.Text
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui.component;

import com.blacklist.control.KeyCodes;
import com.blacklist.gui.ClientInterfaceScreen;
import com.blacklist.gui.component.Component;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.text.Text;
import net.minecraft.client.gui.screen.Screen;

public abstract class ComponentScreen
extends Screen
implements ClientInterfaceScreen {
    protected final List<Component> controls = new ArrayList<Component>();
    protected Component focused;
    protected Component dragged;

    protected ComponentScreen(String string) {
        super((Text)Text.literal((String)string));
    }

    protected void resetControls() {
        for (Component component : this.controls) {
            component.blur();
        }
        this.controls.clear();
        this.dragged = null;
        this.focused = null;
    }

    protected boolean accepts(Component component, double d, double d2) {
        return component.contains(d, d2);
    }

    public boolean mouseClicked(Click click2, boolean bl) {
        if (this.focused != null && this.focused.captureMouse(KeyCodes.button(click2))) {
            return true;
        }
        for (Component component : this.controls) {
            if (!this.accepts(component, click2.comp_4798(), click2.comp_4799())) continue;
            if (this.focused != null && this.focused != component) {
                this.focused.blur();
            }
            this.focused = component;
            component.focused = true;
            component.keyboardFocus = false;
            if (!component.click(click2.comp_4798(), click2.comp_4799(), KeyCodes.button(click2))) continue;
            this.dragged = component;
            return true;
        }
        if (this.focused != null) {
            this.focused.blur();
        }
        this.focused = null;
        return false;
    }

    public boolean mouseDragged(Click click2, double d, double d2) {
        if (this.dragged != null) {
            this.dragged.drag(click2.comp_4798(), click2.comp_4799());
            return true;
        }
        return false;
    }

    public boolean mouseReleased(Click click2) {
        if (this.dragged != null) {
            this.dragged.release();
        }
        this.dragged = null;
        return true;
    }

    public boolean keyPressed(KeyInput keyInput) {
        if (KeyCodes.key(keyInput) == 258) {
            int n;
            int n2;
            int n3 = n2 = (keyInput.comp_4797() & 1) != 0 ? -1 : 1;
            int n4 = this.focused == null ? (n2 > 0 ? -1 : 0) : (n = this.controls.indexOf(this.focused));
            if (this.focused != null) {
                this.focused.blur();
            }
            for (int i = 0; i < this.controls.size(); ++i) {
                n = Math.floorMod(n + n2, this.controls.size());
                Component component = this.controls.get(n);
                if (!component.enabled || !component.visible) continue;
                this.focused = component;
                component.focused = true;
                component.keyboardFocus = true;
                this.focusChanged(component);
                break;
            }
            return true;
        }
        if (this.focused != null && this.focused.key(KeyCodes.key(keyInput))) {
            return true;
        }
        return super.keyPressed(keyInput);
    }

    protected void focusChanged(Component component) {
    }

    public boolean charTyped(CharInput charInput) {
        return this.focused != null && this.focused.character(charInput.comp_4793());
    }

    public boolean shouldPause() {
        return false;
    }
}

