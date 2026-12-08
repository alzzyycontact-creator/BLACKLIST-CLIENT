/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.screen.Screen
 */
package com.blacklist.gui;

import com.blacklist.gui.SettingPresentation;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.module.Module;
import com.blacklist.module.setting.Setting;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.gui.screen.Screen;

interface ClickGuiModulePages {
    public static final ClickGuiModulePages NONE = new ClickGuiModulePages(){};

    default public boolean clientTool(Module module) {
        return false;
    }

    default public boolean donutRig(Module module) {
        return false;
    }

    default public boolean companion(Module module) {
        return false;
    }

    default public String section(Module module) {
        return "";
    }

    default public void groups(Module module, List<SettingPresentation.Group> list, Set<Setting<?>> set) {
    }

    default public List<SettingPresentation.Group> trailingGroups(Module module) {
        return List.of();
    }

    default public boolean widePage(Module module) {
        return false;
    }

    default public boolean standingPicture(Component component) {
        return false;
    }

    default public void placePicture(Component component, int n, int n2, int n3, int n4) {
    }

    default public Page page(Module module) {
        return null;
    }

    public static interface Page {
        default public void select() {
        }

        default public void beforeSettings(Inspector inspector) {
        }

        default public boolean setting(Inspector inspector, Setting<?> setting) {
            return false;
        }

        default public void afterSettings(Inspector inspector) {
        }

        default public void reset() {
        }

        default public void tick() {
        }
    }

    public static interface Inspector {
        public Screen screen();

        public void text(String var1);

        public void text(Supplier<String> var1);

        public Button command(String var1, Runnable var2);

        public void add(Component var1);

        public void rebuild();
    }
}

