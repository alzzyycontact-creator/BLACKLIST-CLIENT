/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.module;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import java.util.ArrayList;
import java.util.List;

public class ModuleRegistry {
    protected final List<Module> modules = new ArrayList<Module>();

    protected void register(Module module) {
        if (this.getModule(module.getName()) != null) {
            throw new IllegalArgumentException("Duplicate module " + module.getName());
        }
        this.modules.add(module);
    }

    public List<Module> getModules() {
        return this.modules;
    }

    public List<Module> getModulesByCategory(Category category) {
        return this.modules.stream().filter(module -> module.getCategory() == category).toList();
    }

    public List<Module> getEnabledModules() {
        return this.modules.stream().filter(Module::isEnabled).toList();
    }

    public Module getModule(String string) {
        for (Module module : this.modules) {
            if (!module.getName().equalsIgnoreCase(string)) continue;
            return module;
        }
        return null;
    }

    public <T extends Module> T getModule(Class<T> clazz) {
        for (Module module : this.modules) {
            if (!clazz.isInstance(module)) continue;
            return (T)((Module)clazz.cast(module));
        }
        return null;
    }
}

