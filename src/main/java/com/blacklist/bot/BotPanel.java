/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.bot;

import com.blacklist.gui.HudServices;
import com.blacklist.gui.component.Component;
import com.blacklist.module.Module;
import com.blacklist.module.ModuleRegistry;
import com.blacklist.module.setting.Setting;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public interface BotPanel {
    default public HudCard hudCard() {
        return null;
    }

    public List<Command> commands();

    public String summary();

    default public String detail() {
        return "";
    }

    default public Component preview() {
        return null;
    }

    default public Status status() {
        return null;
    }

    default public void panelTick() {
    }

    public List<Group> settingGroups();

    default public Action action(String string, String string2) {
        return this.commands().stream().filter(command -> command.label().equals(string2)).findFirst().map(command -> new Action(string, command.run())).orElseThrow();
    }

    public static String duration(long l) {
        long l2 = Math.max(0L, l / 1000L);
        return l2 >= 3600L ? l2 / 3600L + "h " + l2 % 3600L / 60L + "m" : (l2 >= 60L ? l2 / 60L + "m " + l2 % 60L + "s" : l2 + "s");
    }

    public static String running(Module module) {
        ModuleRegistry moduleRegistry = HudServices.registry();
        if (moduleRegistry == null) {
            return null;
        }
        for (Module module2 : moduleRegistry.getModules()) {
            if (module2 == module || !(module2 instanceof BotPanel) || !module2.isRuntimeActive()) continue;
            return module2.getName();
        }
        return null;
    }

    public record Action(String label, Supplier<String> run, BooleanSupplier available) {
        public Action(String string, Supplier<String> supplier) {
            this(string, supplier, () -> true);
        }

        public Action availableWhen(BooleanSupplier booleanSupplier) {
            return new Action(this.label, this.run, booleanSupplier);
        }
    }

    public record Command(String section, String label, Supplier<String> run) {
    }

    public record HudCard(String headline, String value, String action, String time, double progress, boolean alert) {
        public HudCard(String string, String string2, String string3, String string4, double d) {
            this(string, string2, string3, string4, d, false);
        }
    }

    public record Status(String text, boolean problem) {
    }

    public record Group(String title, List<Setting<?>> settings, boolean advanced, Setup setup) {
        public Group(String string, List<Setting<?>> list) {
            this(string, list, false, null);
        }

        public static Group advanced(String string, List<Setting<?>> list) {
            return new Group(string, list, true, null);
        }

        public Group with(Setup setup) {
            return new Group(this.title, this.settings, this.advanced, setup);
        }
    }

    public record Setup(Supplier<String> value, List<List<Action>> rows, Supplier<Component> picture, boolean settingsFirst) {
        public Setup(Supplier<String> supplier, List<List<Action>> list) {
            this(supplier, list, () -> null, false);
        }
    }
}

