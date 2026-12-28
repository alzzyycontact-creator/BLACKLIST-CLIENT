package com.blacklist.module.modules.player;

import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.render.RenderServices;

/**
 * Remembers the server you were on so the next launch can offer it back, the reference
 * client's Relog Method.
 *
 * <p>It deliberately does not reconnect on its own: a client that rejoins without being
 * asked looks, to a server, exactly like a bot. What it does instead is keep the address
 * of the last server you chose, so getting back in is one click after a kick rather than
 * typing an address from memory.
 */
public final class RelogMethod
extends Module {
    private final BooleanSetting announce = this.addSetting(new BooleanSetting(
            "Announce", "Say in chat which address was remembered", true));

    /** The reference client's own availability test, taken from its kernel. */
    private final com.blacklist.loader.contracts.RelogMethodContract kernel =
            new com.blacklist.features.kernels.RelogMethodKernel();
    private String lastAddress;

    public RelogMethod() {
        super("Relog Method", "Remember the last server address so rejoining after a kick is one click",
                Category.PLAYER, -1);
    }

    @Override
    public void onTick() {
        if (!this.isInGame()) {
            return;
        }
        var client = getMc();
        if (client.getCurrentServerEntry() == null) {
            return;
        }
        String address = client.getCurrentServerEntry().address;
        boolean ready = this.kernel.available(true, false, address);
        if (!ready || address.equals(this.lastAddress)) {
            return;
        }
        this.lastAddress = address;
        if ((Boolean) this.announce.getValue()) {
            RenderServices.findingNotify(this.getName(), "Remembered " + address);
        }
    }

    /** The address of the last server entered; read by the menu. */
    public String remembered() {
        return this.lastAddress;
    }

    @Override
    public String getStatus() {
        return this.lastAddress == null ? "none yet" : this.lastAddress;
    }
}
