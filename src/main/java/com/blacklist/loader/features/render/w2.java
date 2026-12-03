/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.gui.BlacklistHudLoadout
 *  com.blacklist.loader.StaffWatch
 *  com.blacklist.loader.StaffWatch$Alerts
 *  com.blacklist.module.modules.render.StaffList$Staff
 *  com.blacklist.module.modules.render.StaffList$Status
 *  com.blacklist.render.BlacklistLog
 */
package com.blacklist.loader.features.render;

import com.blacklist.gui.BlacklistHudLoadout;
import com.blacklist.loader.StaffWatch;
import com.blacklist.module.modules.render.StaffList;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.world.GameMode;
import net.minecraft.text.Text;
import net.minecraft.scoreboard.Team;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;

public final class w2
implements StaffWatch {
    private static final Pattern j = Pattern.compile("[.*]?[A-Za-z0-9_]{1,16}");
    private final f J = new f();
    private final Set<String> h = new HashSet<String>();
    private static final int X = 32;
    private static final int t = 20;
    private final Set<String> R = new HashSet<String>();
    private static final String u = "\u2605\u2606\u2726\u2727\u272a\u2729\u272b\u272c\u272d\u272e\u272f\u2b50\u2730\u2742\u269d\u2734\u2735\u2736\u2737\u2738\u2739\u235f";
    private int B;

    public List<StaffList.Staff> snapshot(Set<String> set) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ArrayList<StaffList.Staff> arrayList = new ArrayList<StaffList.Staff>();
        ClientPlayNetworkHandler clientPlayNetworkHandler = minecraftClient.getNetworkHandler();
        if (clientPlayNetworkHandler == null || minecraftClient.world == null) {
            return arrayList;
        }
        HashSet<String> hashSet = new HashSet<String>();
        for (PlayerListEntry object : clientPlayNetworkHandler.getPlayerList()) {
            String string = object.getProfile().name();
            hashSet.add(string.toLowerCase(Locale.ROOT));
            if (!j.matcher(string).matches() || !w2.Y(object, set)) continue;
            StaffList.Status string2 = object.getGameMode() == GameMode.SPECTATOR ? StaffList.Status.SPECTATOR : (minecraftClient.world.getPlayerByUuid(object.getProfile().id()) != null ? StaffList.Status.NEAR : StaffList.Status.ONLINE);
            arrayList.add(new StaffList.Staff(string, object, (StaffList.Status)string2));
        }
        if (!set.isEmpty()) {
            for (Team team : minecraftClient.world.getScoreboard().getTeams()) {
                for (String string2 : team.getPlayerList()) {
                    String string = string2.toLowerCase(Locale.ROOT);
                    if (!set.contains(string) || !hashSet.add(string)) continue;
                    arrayList.add(new StaffList.Staff(string2, null, StaffList.Status.VANISH));
                }
            }
        }
        arrayList.sort(Comparator.comparing(StaffList.Staff::name, String.CASE_INSENSITIVE_ORDER));
        return arrayList;
    }

    private static boolean Y(PlayerListEntry playerListEntry, Set<String> set) {
        if (set.contains(playerListEntry.getProfile().name().toLowerCase(Locale.ROOT))) {
            return true;
        }
        Team team = playerListEntry.getScoreboardTeam();
        if (team != null && (w2.Y(team.getPrefix().getString()) || w2.Y(team.getSuffix().getString()))) {
            return true;
        }
        String[] stringArray = w2.i(playerListEntry);
        return stringArray != null && (w2.Y(stringArray[0]) || w2.Y(stringArray[1]));
    }

    public static boolean Y(String string) {
        return BlacklistHudLoadout.staffPrefix((String)string) || w2.T(string);
    }

    public static boolean T(String string) {
        for (int i2 = 0; i2 < string.length(); ++i2) {
            char c2 = string.charAt(i2);
            if (u.indexOf(c2) < 0 && (c2 < '\ue000' || c2 > '\uf8ff')) continue;
            return true;
        }
        return false;
    }

    private static String[] i(PlayerListEntry playerListEntry) {
        Text text2 = playerListEntry.getDisplayName();
        return text2 == null ? null : w2.x(text2.getString(), playerListEntry.getProfile().name());
    }

    public static String[] x(String string, String string2) {
        int n2 = 0;
        while (n2 + string2.length() <= string.length()) {
            if (string.regionMatches(true, n2, string2, 0, string2.length())) {
                return new String[]{string.substring(0, n2), string.substring(n2 + string2.length())};
            }
            ++n2;
        }
        return null;
    }

    public static String N(String string, String string2) {
        String string3 = (string.strip() + " <name> " + string2.strip()).strip();
        return string3.equals("<name>") ? "" : string3.replaceAll("\\d+", "#");
    }

    private static List<String> a(PlayerListEntry playerListEntry) {
        String[] stringArray;
        ArrayList<String> arrayList = new ArrayList<String>(2);
        Team team = playerListEntry.getScoreboardTeam();
        if (team != null) {
            arrayList.add(w2.N(team.getPrefix().getString(), team.getSuffix().getString()));
        }
        if ((stringArray = w2.i(playerListEntry)) != null) {
            arrayList.add(w2.N(stringArray[0], stringArray[1]));
        }
        arrayList.removeIf(String::isEmpty);
        return arrayList;
    }

    public void reset() {
        this.J.reset();
        this.B = 0;
        this.h.clear();
        this.R.clear();
    }

    public StaffWatch.Alerts tick(List<StaffList.Staff> list, Set<String> set) {
        if (++this.B == 40) {
            this.I(list, set);
            this.v(list, set);
        } else if (this.B > 40 && this.B % 20 == 0) {
            this.b();
            this.v(list, set);
        }
        LinkedHashMap<String, Boolean> linkedHashMap = new LinkedHashMap<String, Boolean>();
        for (StaffList.Staff staff : list) {
            linkedHashMap.put(staff.name(), staff.vanished());
        }
        return this.J.w(linkedHashMap);
    }

    private void I(List<StaffList.Staff> list, Set<String> set) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        if (minecraftClient.getNetworkHandler() == null || minecraftClient.world == null) {
            return;
        }
        LinkedHashSet<String> linkedHashSet = new LinkedHashSet<String>();
        int n2 = 0;
        int n3 = 0;
        for (PlayerListEntry playerListEntry : minecraftClient.getNetworkHandler().getPlayerList()) {
            if (!j.matcher(playerListEntry.getProfile().name()).matches()) continue;
            ++n2;
            if (playerListEntry.getDisplayName() != null && w2.i(playerListEntry) == null) {
                ++n3;
            }
            linkedHashSet.addAll(w2.a(playerListEntry));
        }
        this.h.addAll(linkedHashSet);
        List<String> list2 = linkedHashSet.stream().limit(16L).map(string -> (w2.I(string) ? "+" : "-") + "'" + string + "'").toList();
        BlacklistLog.info((String)"StaffList", (String)"Detected {} staff ({} in Vanish) among {} players ({} real, {} with tab text that hides the name) with {} Staff Names; rank labels seen ({} total, + counts as staff): {}", (Object[])new Object[]{list.size(), list.stream().filter(StaffList.Staff::vanished).count(), minecraftClient.getNetworkHandler().getPlayerList().size(), n2, n3, set.size(), linkedHashSet.size(), list2});
    }

    private void b() {
        ClientPlayNetworkHandler clientPlayNetworkHandler = MinecraftClient.getInstance().getNetworkHandler();
        if (clientPlayNetworkHandler == null || this.h.size() >= 32) {
            return;
        }
        for (PlayerListEntry playerListEntry : clientPlayNetworkHandler.getPlayerList()) {
            if (!j.matcher(playerListEntry.getProfile().name()).matches()) continue;
            for (String string : w2.a(playerListEntry)) {
                if (!this.h.add(string)) continue;
                BlacklistLog.info((String)"StaffList", (String)"New rank label '{}' on {} (tab order {}, counts as staff: {})", (Object[])new Object[]{string, playerListEntry.getProfile().name(), playerListEntry.getListOrder(), w2.I(string) ? "yes" : "no"});
                if (this.h.size() < 32) continue;
                BlacklistLog.info((String)"StaffList", (String)"Rank label log limit of {} reached for this world", (Object[])new Object[]{32});
                return;
            }
        }
    }

    private static boolean I(String string) {
        String[] stringArray = w2.x(string, "<name>");
        return stringArray != null && (w2.Y(stringArray[0]) || w2.Y(stringArray[1]));
    }

    private void v(List<StaffList.Staff> list, Set<String> set) {
        for (StaffList.Staff staff : list) {
            if (this.R.size() >= 256) {
                return;
            }
            if (staff.info() == null || !this.R.add(staff.name().toLowerCase(Locale.ROOT))) continue;
            PlayerListEntry playerListEntry = staff.info();
            String string2 = set.contains(staff.name().toLowerCase(Locale.ROOT)) ? "Staff Names" : w2.a(playerListEntry).stream().filter(w2::I).findFirst().map(string -> (w2.T(string) ? "staff symbol in '" : "rank word in '") + string + "'").orElse("rank label");
            BlacklistLog.info((String)"StaffList", (String)"{} counts as staff by {}", (Object[])new Object[]{staff.name(), string2});
        }
    }

    public static final class f {
        public static final int z = 40;
        public static final int q = 40;
        private final Map<String, Boolean> j = new LinkedHashMap<String, Boolean>();
        private final Map<String, Integer> S = new HashMap<String, Integer>();
        private int x;

        public void reset() {
            this.j.clear();
            this.S.clear();
            this.x = 0;
        }

        public StaffWatch.Alerts w(Map<String, Boolean> map) {
            ArrayList arrayList = new ArrayList();
            ArrayList<String> arrayList2 = new ArrayList<String>();
            ArrayList<String> arrayList3 = new ArrayList<String>();
            ArrayList<String> arrayList4 = new ArrayList<String>();
            if (this.x < 40) {
                this.j.clear();
                this.j.putAll(map);
                this.S.clear();
                if (++this.x == 40) {
                    map.forEach((string, bl) -> (bl != false ? arrayList4 : arrayList).add(string));
                }
                return new StaffWatch.Alerts(arrayList, arrayList2, arrayList3, arrayList4);
            }
            for (String object : List.copyOf(this.j.keySet())) {
                if (map.containsKey(object)) continue;
                this.j.remove(object);
                arrayList3.add(object);
            }
            this.S.keySet().retainAll(map.keySet());
            for (Map.Entry entry : map.entrySet()) {
                String string2 = (String)entry.getKey();
                boolean bl2 = (Boolean)entry.getValue();
                Boolean bl3 = this.j.get(string2);
                if (bl3 == null && !bl2) {
                    this.S.remove(string2);
                    this.j.put(string2, false);
                    arrayList2.add(string2);
                    continue;
                }
                if (bl3 != null && bl3 == bl2) {
                    this.S.remove(string2);
                    continue;
                }
                if (this.S.merge(string2, 1, Integer::sum) < 40) continue;
                this.S.remove(string2);
                this.j.put(string2, bl2);
                if (!bl2) continue;
                arrayList4.add(string2);
            }
            return new StaffWatch.Alerts(arrayList, arrayList2, arrayList3, arrayList4);
        }
    }
}

