package com.blacklist.module.modules.combat;

import com.blacklist.control.ControlServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.modules.combat.aura.Aura;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;

/**
 * Crystal Anchor bot.
 *
 * Runs AutoCrystal and AutoAnchor together as one crystal-PvP bot and (optionally) the
 * kill aura to swing on the target. All the heavy lifting (anchor charging/detonation,
 * crystal placement/break, target scoring, rotation and slot handling) is done by those
 * mature modules; this module only orchestrates them and forwards the bot's settings
 * into theirs so they stay in sync and run side by side.
 */
public final class CrystalAnchor extends Module {
    private final ModeSetting mode = this.addSetting(new ModeSetting("Mode", "Aggressive pushes speed and damage; Safe keeps you protected with a safe anchor and stricter self damage", "Aggressive", "Aggressive", "Safe"));
    private final NumberSetting targetRange = this.addSetting(new NumberSetting("Target Range", "Search distance for opponents the bot fights", 10.0, 2.0, 16.0, 0.5));
    private final NumberSetting anchorSpeed = this.addSetting(new NumberSetting("Anchor Speed", "Ticks between anchor steps (charging and detonation)", 0.0, 0.0, 20.0, 1.0));
    private final NumberSetting crystalSpeed = this.addSetting(new NumberSetting("Crystal Speed", "Ticks between crystal place and break actions", 2.0, 0.0, 10.0, 1.0));
    private final BooleanSetting safeAnchor = this.addSetting(new BooleanSetting("Safe Anchor", "Place a block between you and the anchor before detonating", true));
    private final NumberSetting safeAnchorBlockSpeed = this.addSetting(new NumberSetting("Safe Anchor Block Speed", "Ticks between safe-anchor block placements", 1.0, 0.0, 20.0, 1.0));
    private final BooleanSetting hitPlayer = this.addSetting(new BooleanSetting("Hit Player", "Also swing with the kill aura while the bot anchors and crystals", true));

    private boolean auraManaged = false;

    public CrystalAnchor() {
        super("Crystal Anchor", "Combined crystal + anchor PvP bot: runs AutoCrystal and AutoAnchor together and hits the target", Category.COMBAT, -1);
    }

    @Override
    public void onEnable() {
        AutoCrystal autoCrystal = ControlServices.module(AutoCrystal.class);
        AutoAnchor autoAnchor = ControlServices.module(AutoAnchor.class);
        autoCrystal.setEnabled(true);
        autoAnchor.setEnabled(true);
        this.auraManaged = false;
        if (this.hitPlayer.getValue()) {
            Aura aura = ControlServices.module(Aura.class);
            aura.setEnabled(true);
            this.auraManaged = true;
        }
        this.apply(autoCrystal, autoAnchor);
    }

    @Override
    public void onDisable() {
        ControlServices.module(AutoCrystal.class).setEnabled(false);
        ControlServices.module(AutoAnchor.class).setEnabled(false);
        if (this.auraManaged) {
            ControlServices.module(Aura.class).setEnabled(false);
            this.auraManaged = false;
        }
    }

    private void apply(AutoCrystal autoCrystal, AutoAnchor autoAnchor) {
        double target = this.targetRange.getValue();
        double crystal = this.crystalSpeed.getValue();
        double anchorDelay = this.safeAnchor.getValue() ? this.safeAnchorBlockSpeed.getValue() : this.anchorSpeed.getValue();
        boolean aggressive = this.mode.getValue().equals("Aggressive");

        this.push(autoCrystal, "Target Range", target);
        this.push(autoCrystal, "Break Delay", crystal);
        this.push(autoCrystal, "Place Delay", crystal);
        this.push(autoCrystal, "Anti Self", !aggressive);

        this.push(autoAnchor, "Target Range", target);
        this.push(autoAnchor, "Delay", Math.max(anchorDelay, 0.0));
        this.push(autoAnchor, "Safe Anchor", aggressive ? false : this.safeAnchor.getValue());

        if (this.auraManaged) {
            this.push(ControlServices.module(Aura.class), "Players", true);
        }
    }

    private void push(Module module, String name, Object value) {
        for (Setting<?> setting : module.getSettings()) {
            if (setting.getName().equals(name)) {
                ((Setting) setting).setValue(value);
                return;
            }
        }
    }
}
