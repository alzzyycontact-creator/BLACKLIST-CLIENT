/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.config.MenuPreferences;
import com.blacklist.module.Module;
import com.blacklist.module.modules.render.CustomSky;
import com.blacklist.module.modules.render.SkyShader;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;

public final class SkyControls
extends Module {
    private final CustomSky D;
    private final SkyShader M;
    private final MenuPreferences S;
    private final ModeSetting R;
    private static SkyControls J;
    private static List<Module> F;
    private static List<Module> b;

    public SkyControls(final CustomSky customSky, final SkyShader skyShader, final MenuPreferences menuPreferences) {
        super(customSky.getName(), "Pick a sky and change how it looks", customSky.getCategory(), -1);
        this.D = customSky;
        this.M = skyShader;
        this.S = menuPreferences;
        ArrayList arrayList = new ArrayList();
        customSky.styleSelector().getModes().forEach(string -> arrayList.add("World: " + string));
        skyShader.styleSelector().getModes().forEach(string -> arrayList.add("Shader: " + string));
        this.R = new ModeSetting(this, "Style", "Choose a sky. Classic and shader skies retain their own appearance settings", "World: Nebula", (String[])arrayList.toArray(String[]::new)){
            final /* synthetic */ SkyControls this$0;
            {
                this.this$0 = SkyControls.this;
            }

            @Override
            public String getValue() {
                return this.this$0.f() + ": " + (String)(this.this$0.f().equals("World") ? customSky.styleSelector() : skyShader.styleSelector()).getValue();
            }

            @Override
            public String getModeLabel(String string) {
                String string2 = string.substring(string.indexOf(": ") + 2);
                return string.startsWith("World:") ? string2 + " (Classic)" : string2;
            }

            @Override
            public boolean isSearchable() {
                return true;
            }

            @Override
            public void setValue(String string) {
                if (!this.acceptsValue(string)) {
                    throw new IllegalArgumentException("Unknown sky: " + string);
                }
                boolean bl = this.this$0.isEnabled();
                boolean bl2 = string.startsWith("World:");
                (bl2 ? customSky.styleSelector() : skyShader.styleSelector()).setValue(string.substring(string.indexOf(": ") + 2));
                String string2 = menuPreferences.skySource = bl2 ? "World" : "Shader";
                if (bl) {
                    this.this$0.L(bl2);
                }
                BlacklistLog.info("Sky", "Selected {}; enabled={}", string, bl);
            }
        };
    }

    private static KeybindSetting i(String string, Module module) {
        KeybindSetting keybindSetting = new KeybindSetting(string, "Retains the original sky shortcut. Takes a key or mouse button; for left or right click, click this field again. Escape/Delete clears it", module.getKeyBind());
        keybindSetting.onChange(module::setKeyBind);
        return keybindSetting;
    }

    private String f() {
        if (this.D.isEnabled()) {
            this.S.skySource = "World";
        } else if (this.M.isEnabled()) {
            this.S.skySource = "Shader";
        }
        return this.S.skySource;
    }

    private void L(boolean bl) {
        if (bl) {
            this.M.disable();
            this.D.enable();
        } else {
            this.D.disable();
            this.M.enable();
        }
    }

    public ModeSetting style() {
        return this.R;
    }

    public List<Setting<?>> bindings() {
        return List.of(SkyControls.i("Classic sky keybind", this.D), SkyControls.i("Blacklist sky keybind", this.M));
    }

    public Module appearanceOwner() {
        return this.f().equals("World") ? this.D : this.M;
    }

    public List<Setting<?>> appearance() {
        Module module = this.f().equals("World") ? this.D : this.M;
        ModeSetting modeSetting = module == this.D ? this.D.styleSelector() : this.M.styleSelector();
        return module.getSettings().stream().filter(setting2 -> setting2 != modeSetting).toList();
    }

    @Override
    public String getDisplayName() {
        return "Sky";
    }

    @Override
    public boolean hasSettings() {
        return true;
    }

    @Override
    public List<Setting<?>> getSettings() {
        ArrayList arrayList = new ArrayList(this.D.getSettings());
        arrayList.addAll(this.M.getSettings());
        return arrayList;
    }

    @Override
    public boolean isEnabled() {
        return this.D.isEnabled() || this.M.isEnabled();
    }

    @Override
    public boolean isOperational() {
        return this.D.isOperational() || this.M.isOperational();
    }

    @Override
    public boolean isRuntimeActive() {
        return this.D.isRuntimeActive() || this.M.isRuntimeActive();
    }

    @Override
    public void toggle() {
        this.setEnabled(!this.isEnabled());
    }

    @Override
    public void setEnabled(boolean bl) {
        if (bl) {
            this.enable();
        } else {
            this.disable();
        }
    }

    @Override
    public void enable() {
        this.L(this.f().equals("World"));
    }

    @Override
    public void disable() {
        this.f();
        this.D.disable();
        this.M.disable();
    }

    public static List<Module> present(List<Module> list, MenuPreferences menuPreferences) {
        if (J != null && SkyControls.J.S == menuPreferences && F.equals(list)) {
            return b;
        }
        CustomSky customSky = null;
        SkyShader module = null;
        for (Module object : list) {
            SkyShader skyShader;
            if (object instanceof CustomSky) {
                CustomSky customSky2;
                customSky = customSky2 = (CustomSky)object;
            }
            if (!(object instanceof SkyShader)) continue;
            module = skyShader = (SkyShader)object;
        }
        if (customSky == null || module == null) {
            return list;
        }
        if (J == null || SkyControls.J.D != customSky || SkyControls.J.M != module || SkyControls.J.S != menuPreferences) {
            J = new SkyControls(customSky, module, menuPreferences);
        }
        ArrayList arrayList = new ArrayList(list.size() - 1);
        for (Module module2 : list) {
            if (module2 == customSky) {
                arrayList.add(J);
                continue;
            }
            if (module2 == module) continue;
            arrayList.add(module2);
        }
        F = List.copyOf(list);
        b = List.copyOf(arrayList);
        return b;
    }

    public static Module restore(Module module2, List<Module> list, MenuPreferences menuPreferences) {
        if (!(module2 instanceof CustomSky) && !(module2 instanceof SkyShader)) {
            return module2;
        }
        return SkyControls.present(list, menuPreferences).stream().filter(module -> module instanceof SkyControls).findFirst().orElse(module2);
    }

    static {
        F = List.of();
        b = List.of();
    }
}

