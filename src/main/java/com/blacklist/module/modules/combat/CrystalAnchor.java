package com.blacklist.module.modules.combat;

import com.blacklist.control.ControlServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/** Coordinates the existing combat modules without taking ownership of already-enabled modules. */
public final class CrystalAnchor extends Module {
    private final ModeSetting mode = addSetting(new ModeSetting("Mode", "Aggressive pushes speed and damage; Safe uses self protection", "Aggressive", "Aggressive", "Safe"));
    private final NumberSetting targetRange = addSetting(new NumberSetting("Target Range", "Search distance for opponents", 10.0, 2.0, 16.0, 0.5));
    private final NumberSetting anchorSpeed = addSetting(new NumberSetting("Anchor Speed", "Ticks between anchor steps", 0.0, 0.0, 20.0, 1.0));
    private final NumberSetting crystalSpeed = addSetting(new NumberSetting("Crystal Speed", "Ticks between crystal place and break actions", 2.0, 0.0, 10.0, 1.0));
    private final BooleanSetting safeAnchor = addSetting(new BooleanSetting("Safe Anchor", "Use an anchor shield in Safe mode", true));
    private final NumberSetting safeAnchorBlockSpeed = addSetting(new NumberSetting("Safe Anchor Block Speed", "Ticks between anchor steps when using a shield", 1.0, 0.0, 20.0, 1.0));
    private final BooleanSetting hitPlayer = addSetting(new BooleanSetting("Hit Player", "Also enable the kill aura", true));
    private final Map<Setting<?>, Object> previous = new LinkedHashMap<>();
    private final Map<Setting<?>, Object> lastWritten = new LinkedHashMap<>();
    private AutoCrystal crystal;
    private AutoAnchor anchor;
    private Aura aura;
    private boolean ownCrystal, ownAnchor, ownAura;

    public CrystalAnchor() {
        super("Crystal Anchor", "Combined crystal and anchor combat bot", Category.COMBAT, -1);
    }

    @Override public void onEnable() {
        crystal = Objects.requireNonNull(ControlServices.module(AutoCrystal.class), "AutoCrystal unavailable");
        anchor = Objects.requireNonNull(ControlServices.module(AutoAnchor.class), "AutoAnchor unavailable");
        aura = Objects.requireNonNull(ControlServices.module(Aura.class), "Aura unavailable");
        previous.clear();
        lastWritten.clear();
        ownCrystal = !crystal.isEnabled();
        ownAnchor = !anchor.isEnabled();
        ownAura = false;
        apply();
        if (ownCrystal) crystal.enable();
        if (ownAnchor) anchor.enable();
        updateAura();
    }

    @Override public void onTick() {
        if (crystal == null || anchor == null || aura == null) return;
        apply();
        updateAura();
    }

    @Override public void onDisable() {
        if (ownCrystal && crystal != null) crystal.disable();
        if (ownAnchor && anchor != null) anchor.disable();
        if (ownAura && aura != null) aura.disable();
        for (Map.Entry<Setting<?>, Object> entry : previous.entrySet()) {
            Setting<?> setting = entry.getKey();
            if (Objects.equals(setting.getValue(), lastWritten.get(setting))) restore(setting, entry.getValue());
        }
        previous.clear();
        lastWritten.clear();
        ownCrystal = ownAnchor = ownAura = false;
        crystal = null;
        anchor = null;
        aura = null;
    }

    private void updateAura() {
        if (hitPlayer.getValue() && !aura.isEnabled()) {
            ownAura = true;
            aura.enable();
        } else if (!hitPlayer.getValue() && ownAura) {
            aura.disable();
            ownAura = false;
        }
    }

    private void apply() {
        boolean safe = mode.is("Safe");
        boolean shield = safe && safeAnchor.getValue();
        put(crystal, "Target Range", targetRange.getValue());
        put(crystal, "Break Delay", crystalSpeed.getValue());
        put(crystal, "Place Delay", crystalSpeed.getValue());
        put(crystal, "Anti Self", safe);
        put(anchor, "Target Range", targetRange.getValue());
        put(anchor, "Delay", shield ? safeAnchorBlockSpeed.getValue() : anchorSpeed.getValue());
        put(anchor, "Safe Anchor", shield);
        put(anchor, "Anti Self", safe);
    }

    private <T> void put(Module module, String name, T value) {
        for (Setting<?> setting : module.getSettings()) {
            if (!setting.getName().equals(name)) continue;
            previous.putIfAbsent(setting, setting.getValue());
            if (!Objects.equals(setting.getValue(), value)) restore(setting, value);
            lastWritten.put(setting, setting.getValue()); // number settings may clamp to their own range
            return;
        }
        throw new IllegalStateException("Missing " + module.getName() + " setting: " + name);
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void restore(Setting setting, Object value) {
        setting.setValue(value);
    }
}
