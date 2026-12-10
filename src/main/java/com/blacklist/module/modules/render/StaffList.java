/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.StaffWatchFactory
 *  net.minecraft.client.network.PlayerListEntry
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.ControlServices;
import com.blacklist.loader.StaffWatch;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.RenderServices;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.network.PlayerListEntry;

public final class StaffList
extends Module {
    private static final boolean k = StaffList.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<StaffWatch> D;
    private static Supplier<StaffWatch> L;
    public final BooleanSetting heads = this.addSetting(new BooleanSetting("Player Heads", "Show staff player heads", true));
    public final BooleanSetting alerts = this.addSetting(new BooleanSetting("Alerts", "Notify when staff join, leave or go into Vanish", true));
    public final StringSetting names = this.addSetting(new StringSetting("Staff Names", "Players who always count as staff, separated by commas or spaces. Needed for Vanish and for servers that hide staff ranks", ""));
    private static volatile Names Q;
    private final StaffWatch H = k ? null : new com.blacklist.loader.features.render.w2();

    public StaffList() {
        super("Staff List", "Lists staff by checking ranks and symbols in the tab list, plus anyone on your Staff Names list", Category.RENDER, -1);
        this.names.placeholder("Name1, Name2");
    }

    private static StaffList g() {
        return ControlServices.module(StaffList.class);
    }

    public static boolean active() {
        StaffList staffList = StaffList.g();
        return staffList != null && staffList.isOperational() && staffList.e() != null;
    }

    public static boolean showHeads() {
        StaffList staffList = StaffList.g();
        return staffList == null || (Boolean)staffList.heads.getValue() != false;
    }

    public static Set<String> listedNames() {
        StaffList staffList = StaffList.g();
        String string = staffList == null ? "" : (String)staffList.names.getValue();
        Names names = Q;
        if (!names.raw().equals(string)) {
            Q = names = new Names(string, StaffList.parseNames(string));
        }
        return names.lowerCase();
    }

    public static Set<String> parseNames(String string) {
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        for (String string2 : string.split("[\\s,]+")) {
            if (string2.isEmpty()) continue;
            linkedHashSet.add(string2.toLowerCase(Locale.ROOT));
        }
        return Collections.unmodifiableSet(linkedHashSet);
    }

    public static List<Staff> snapshot() {
        StaffList staffList = StaffList.g();
        StaffWatch staffWatch = staffList == null ? null : staffList.e();
        return staffWatch == null ? new ArrayList() : staffWatch.snapshot(StaffList.listedNames());
    }

    @Override
    public void onEnable() {
        this.k();
    }

    @Override
    public void onDisable() {
        this.k();
    }

    private void k() {
        StaffWatch staffWatch = this.h();
        if (staffWatch != null) {
            staffWatch.reset();
        }
    }

    @Override
    public void onTick() {
        StaffWatch staffWatch = this.e();
        if (staffWatch == null) {
            return;
        }
        Set<String> set = StaffList.listedNames();
        StaffWatch.Alerts alerts = staffWatch.tick(staffWatch.snapshot(set), set);
        if (!((Boolean)this.alerts.getValue()).booleanValue()) {
            return;
        }
        StaffList.H("Staff online", alerts.online(), "WARNING", 5000L);
        StaffList.H("Staff joined", alerts.joined(), "WARNING", 5000L);
        StaffList.H("Staff left", alerts.left(), "INFO", 4000L);
        StaffList.H("Staff in Vanish", alerts.vanished(), "DANGER", 6000L);
    }

    private static void H(String string, List<String> list, String string2, long l) {
        if (list.isEmpty()) {
            return;
        }
        String string3 = list.size() <= 3 ? String.join((CharSequence)", ", list) : String.join((CharSequence)", ", list.subList(0, 3)) + " +" + (list.size() - 3);
        BlacklistLog.info("StaffList", "{}: {}", string, String.join((CharSequence)", ", list));
        RenderServices.notify(string, string3, string2, l);
    }

    private StaffWatch e() {
        return k ? (D == null ? null : D.get()) : this.H;
    }

    private StaffWatch h() {
        return k ? (L == null ? null : L.get()) : this.H;
    }

    public static void useStreamedWatch(Supplier<StaffWatch> supplier, Supplier<StaffWatch> supplier2) {
        if (!k) {
            throw new IllegalStateException("The streamed Staff List host requires its bootstrap marker");
        }
        D = Objects.requireNonNull(supplier);
        L = Objects.requireNonNull(supplier2);
    }

    static {
        Q = new Names("", Set.of());
    }

    private record Names(String raw, Set<String> lowerCase) {
    }

    public record Staff(String name, PlayerListEntry info, Status status) {
        public boolean vanished() {
            return this.status == Status.VANISH;
        }
    }

    public static enum Status {

        ONLINE("Online", -10551483),
        NEAR("Near", -15821),
        SPECTATOR("Spectator", -44462),
        VANISH("Vanish", -44462);
        public final String label;
        public final int tint;

        private Status(String string2, int n2) {
            this.label = string2;
            this.tint = n2;
        }

    }
}

