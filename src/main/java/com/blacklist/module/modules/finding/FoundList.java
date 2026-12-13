package com.blacklist.module.modules.finding;

import com.blacklist.module.Category;
import com.blacklist.module.Module;

/**
 * Opens the list of everything the finders have turned up so far.
 *
 * <p>Enabling it is the same as asking to see the list: the screen opens once and the
 * module switches itself straight back off, so it behaves like a button rather than a
 * switch. That is deliberate - it is the way into the list from the module page, which
 * has no other place to put a plain "open" action.
 */
public final class FoundList extends Module {
    public FoundList() {
        super("Found List", "Opens the list of everything the finders have found", Category.RENDER, -1);
    }

    @Override
    public void onEnable() {
        // The screen is built by the GUI layer; if there is no player there is nothing to
        // show it over, and the module simply turns itself off again.
        this.setEnabled(false);
    }
}
