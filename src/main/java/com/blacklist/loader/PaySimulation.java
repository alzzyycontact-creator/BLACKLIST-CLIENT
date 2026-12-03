/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.text.Text
 *  net.minecraft.scoreboard.ScoreboardObjective
 *  net.minecraft.text.MutableText
 */
package com.blacklist.loader;

import com.blacklist.command.PayCommand;
import java.math.BigDecimal;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.text.MutableText;

public interface PaySimulation
extends AutoCloseable {
    public void attach(Host var1);

    public void display(PayCommand.Attempt var1);

    public void reset();

    public BigDecimal shownBalance(Object var1);

    public MutableText sidebarMoney(Object var1, MutableText var2, Text var3, String var4, String var5);

    public Text tabMoney(Object var1, Text var2);

    public Text balanceMessage(Object var1, Text var2, boolean var3);

    public void diagnoseSidebar(Object var1, ScoreboardObjective var2);

    @Override
    default public void close() {
        this.reset();
    }

    public static interface Host {
        public boolean spoofMoney();

        public boolean deductPayments();

        public boolean showTax();

        public boolean actionBar();

        public boolean sound();

        public BigDecimal configuredBalance();

        public BigDecimal taxOn(BigDecimal var1);

        public Text errorMessage(String var1);
    }
}

