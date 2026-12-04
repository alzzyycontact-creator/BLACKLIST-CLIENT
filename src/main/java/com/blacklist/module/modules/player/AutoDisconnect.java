/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.Text
 */
package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.render.BlacklistLog;
import net.minecraft.text.Text;

public class AutoDisconnect
extends Module {
    private final NumberSetting A = this.addSetting(new NumberSetting("Health", "Disconnect below health", 4.0, 1.0, 20.0, 0.5));

    public AutoDisconnect() {
        super("AutoDisconnect", "Leaves the server when your health gets low", Category.PLAYER, -1);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        if ((double)AutoDisconnect.mc.player.getHealth() <= (Double)this.A.getValue() && AutoDisconnect.mc.player.getHealth() > 0.0f) {
            BlacklistLog.info("AutoDisconnect", "Health {} at or below {}; leaving the server", Float.valueOf(AutoDisconnect.mc.player.getHealth()), this.A.getValue());
            AutoDisconnect.mc.player.networkHandler.getConnection().disconnect((Text)Text.literal((String)"BlacklistClient AutoDisconnect - Health too low!"));
            this.disable();
        }
    }
}

