/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.Item
 *  net.minecraft.entity.player.ItemCooldownManager
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.item.ItemConvertible
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.network.PlayerListEntry
 *  net.minecraft.client.gui.PlayerSkinDrawer
 *  net.minecraft.entity.player.SkinTextures
 */
package com.blacklist.gui;

import com.blacklist.gui.HudServices;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.ReferenceHud;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.GlassUi;
import com.blacklist.render.HudText;
import com.blacklist.render.Render2D;
import com.blacklist.render.RoundedUi;
import com.blacklist.render.Theme;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.minecraft.item.Item;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.ItemConvertible;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.entity.player.SkinTextures;

public final class BlacklistHudLoadout {
    private static final List<String> G = List.of("helper", "admin", "owner", "founder", "manager", "curator", "developer", "staff", "\u043a\u0443\u0440\u0430\u0442\u043e\u0440", "\u0430\u0434\u043c\u0438\u043d", "\u0445\u0435\u043b\u043f\u0435\u0440", "\u043f\u043e\u043c\u043e\u0449\u043d", "\u0441\u0442\u0430\u0436", "\u0432\u043b\u0430\u0434\u0435\u043b", "\u0440\u0430\u0437\u0440\u0430\u0431");
    private static final String V = "\u1d00\u0299\u1d04\u1d05\u1d07\ua730\u0262\u029c\u026a\u1d0a\u1d0b\u029f\u1d0d\u0274\u1d0f\u1d18\u01eb\u0280\ua731\u1d1b\u1d1c\u1d20\u1d21\u028f\u1d22";
    private static final String m = "abcdefghijklmnopqrstuvwyz";
    private static final Pattern B = Pattern.compile("\u00a7.?");
    private static final Pattern e = Pattern.compile("[^\\p{L}]+");
    private static final Map<String, Boolean> c = new ConcurrentHashMap<String, Boolean>();
    private static final int o = 5;
    private static final int R = 22;
    private static final int k = 21;
    private static final int S = 20;
    private static final int u = 7;
    private static final int Z = 11;
    private static final float W = 1.25f;
    private static final int I = 197;
    private static final int r = 65;
    private static final int l = 20;
    private static final int j = 3;
    private static final int y = 6;
    private static final int M = 6;
    private static final int D = 5;
    private static final int Y = 14;
    private static final int v = 12;
    private static final int t = 140;
    private static final String a = "Staff";

    private BlacklistHudLoadout() {
    }

    public static boolean staffPrefix(String string) {
        if (string.isBlank()) {
            return false;
        }
        if (c.size() > 1024) {
            c.clear();
        }
        return c.computeIfAbsent(string, BlacklistHudLoadout::B);
    }

    private static boolean B(String string) {
        String string2 = Normalizer.normalize(B.matcher(string).replaceAll(""), Normalizer.Form.NFKC).toLowerCase(Locale.ROOT);
        StringBuilder stringBuilder = new StringBuilder(string2.length());
        for (int i = 0; i < string2.length(); ++i) {
            int n = V.indexOf(string2.charAt(i));
            stringBuilder.append(n < 0 ? string2.charAt(i) : m.charAt(n));
        }
        String string3 = stringBuilder.toString();
        if (G.stream().anyMatch(string3::contains)) {
            return true;
        }
        for (String string4 : e.split(string3)) {
            if (!string4.endsWith("mod") && !string4.endsWith("\u043c\u043e\u0434") && !string4.equals("mods") && !string4.equals("dev") && (!string4.contains("moder") || string4.contains("modern")) && (!string4.contains("\u043c\u043e\u0434\u0435\u0440") || string4.contains("\u043c\u043e\u0434\u0435\u0440\u043d"))) continue;
            return true;
        }
        return false;
    }

    private static int C(Row row) {
        boolean bl = !row.value().isEmpty();
        int n = BlacklistHudLoadout.c(row) + 12;
        if (bl && HudServices.staffHeads()) {
            n += 23;
        }
        if (bl) {
            n += 3 + BlacklistHud.textWidth(row.value(), 13.0) + 12;
        }
        return n;
    }

    private static int c(Row row) {
        return Math.min(140, BlacklistHud.textWidth(row.label(), 13.0));
    }

    private static int l() {
        return 23 + BlacklistHud.textWidth(a, 13.0) + 6;
    }

    private static Card N(List<Row> list) {
        int n = BlacklistHudLoadout.l();
        for (Row row : list) {
            n = Math.max(n, BlacklistHudLoadout.C(row));
        }
        int n2 = 26 + list.size() * 20 + Math.max(0, list.size() - 1) * 3;
        return new Card(a, "shield", n, n2, List.copyOf(list));
    }

    public static Card card(String string, boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        HudModule hudModule = HudModule.getInstance();
        ArrayList<Row> arrayList = new ArrayList<Row>();
        switch (string) {
            case "cooldowns": {
                if (minecraftClient.player != null) {
                    HashSet<Identifier> hashSet = new HashSet<Identifier>();
                    ItemCooldownManager itemCooldownManager = minecraftClient.player.getItemCooldownManager();
                    for (int i = 0; i < minecraftClient.player.getInventory().size(); ++i) {
                        ItemStack itemStack = minecraftClient.player.getInventory().getStack(i);
                        if (itemStack.isEmpty() || hudModule != null && hudModule.cooldownItems.is("Combat") && !CombatItems.VALUES.contains(itemStack.getItem()) || !itemCooldownManager.isCoolingDown(itemStack) || !hashSet.add(itemCooldownManager.getGroup(itemStack))) continue;
                        arrayList.add(new Row(itemStack.getName().getString(), String.format(Locale.ROOT, "%.1fs", Float.valueOf(itemCooldownManager.getCooldownProgress(itemStack, 0.0f) * 3.0f)), itemStack.copy(), null, -1250068));
                    }
                }
                if (bl && arrayList.isEmpty()) {
                    arrayList.add(new Row("Ender Pearl", "1.8s", new ItemStack((ItemConvertible)Items.ENDER_PEARL), null, -1250068));
                }
                return BlacklistHudLoadout.E("Cooldowns", "gauge", arrayList, 23);
            }
            case "staffs": {
                arrayList.addAll(HudServices.staffRows());
                if (bl && arrayList.isEmpty()) {
                    arrayList.add(new Row(a, "Online", ItemStack.EMPTY, null, -10551483));
                }
                if (arrayList.isEmpty()) {
                    arrayList.add(new Row("No staff online", "", ItemStack.EMPTY, null, -7697772));
                }
                return BlacklistHudLoadout.N(arrayList);
            }
            case "inventory": {
                return BlacklistHudLoadout.u(hudModule);
            }
        }
        throw new IllegalArgumentException(string);
    }

    private static int A(boolean bl) {
        return bl ? 24 : 5;
    }

    private static Card u(HudModule hudModule) {
        boolean bl = hudModule == null || (Boolean)hudModule.inventoryHeader.getValue() != false;
        return new Card("Inventory", "panels-top-left", 207, BlacklistHudLoadout.A(bl) + 65 + 5, List.of());
    }

    private static Card E(String string, String string2, List<Row> list, int n) {
        int n2 = 168;
        for (Row row : list) {
            n2 = Math.max(n2, Math.min(300, BlacklistHud.textWidth(row.label(), 13.0) + BlacklistHud.textWidth(row.value(), 13.0) + 64));
        }
        return new Card(string, string2, n2, 48 + list.size() * n, List.copyOf(list));
    }

    public static boolean content(String string, Card card) {
        return switch (string) {
            case "cooldowns" -> {
                if (card != null && !card.rows().isEmpty()) {
                    yield true;
                }
                yield false;
            }
            default -> true;
        };
    }

    public static void background(DrawContext drawContext, int n, int n2, int n3, int n4, String string, String string2, boolean bl) {
        BlacklistHudLoadout.G(drawContext, n, n2, n3, n4, string, string2, bl ? 32 : 0, 12, 13);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void G(DrawContext drawContext, int n, int n2, int n3, int n4, String string, String string2, int n5, int n6, int n7) {
        if (NovaHud.active()) {
            NovaHud.panel(drawContext, n, n2, n3, n4, string, string2, n5, n7);
            return;
        }
        if (WyvernHud.active()) {
            WyvernHud.panel(drawContext, n, n2, n3, n4, string, string2, n5, n7);
            return;
        }
        GlassUi.hudBlurBehind(drawContext, n, n2, n3, n4, n6);
        Render2D.rounded(drawContext, n, n2, n3, n4, n6, -603321844);
        if (n5 > 0) {
            drawContext.enableScissor(n, n2, n + n3, n2 + n5);
            try {
                Render2D.rounded(drawContext, n, n2, n3, n4, n6, -267645934);
            }
            finally {
                drawContext.disableScissor();
            }
        }
        ReferenceHud.panelGlow(drawContext, n, n2, n3, n4, n6);
        ReferenceHud.lightSweep(drawContext, n, n2, n3, n4, n6);
        if (n5 > 0) {
            int n8 = Math.max(6, n6);
            int n9 = n7 + 1;
            RoundedUi.round(drawContext, n + 2, n2 + n5, n3 - 4, 1.0f, 0.5f, 675036230);
            BlacklistHud.text(drawContext, string, n + n8, HudText.centered(n2, n5, n7), n7, -1250068);
            BlacklistHud.vectorIcon(drawContext, string2, n + n3 - n8 - n9, n2 + (n5 - n9) / 2, n9, Theme.accent);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void draw(DrawContext drawContext, String string, Card card, int n, int n2, boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        HudModule hudModule = HudModule.getInstance();
        switch (string) {
            case "staffs": {
                BlacklistHudLoadout.T(drawContext, card, n, n2);
                break;
            }
            case "inventory": {
                boolean bl2 = hudModule == null || (Boolean)hudModule.inventoryHeader.getValue() != false;
                BlacklistHudLoadout.G(drawContext, n, n2, card.width(), card.height(), card.title(), card.icon(), bl2 ? 20 : 0, 7, 11);
                int n3 = n2 + BlacklistHudLoadout.A(bl2);
                float f = 0.5f;
                for (int i = 0; i < 27; ++i) {
                    ItemStack itemStack;
                    int n4 = n + 5 + i % 9 * 22;
                    int n5 = n3 + i / 9 * 22;
                    ItemStack itemStack2 = itemStack = minecraftClient.player == null ? ItemStack.EMPTY : minecraftClient.player.getInventory().getStack(i + 9);
                    if (bl && itemStack.isEmpty() && i < 3) {
                        itemStack = new ItemStack((ItemConvertible)(i == 0 ? Items.ENDER_PEARL : (i == 1 ? Items.DIAMOND_SWORD : Items.GOLDEN_APPLE)));
                    }
                    Render2D.rounded(drawContext, n4, n5, 21.0f, 21.0f, 3.0f, itemStack.isEmpty() ? 0x1AFFFFFF : 0x2EFFFFFF);
                    if (itemStack.isEmpty()) continue;
                    drawContext.getMatrices().pushMatrix();
                    try {
                        drawContext.getMatrices().translate((float)n4 + f, (float)n5 + f);
                        drawContext.getMatrices().scale(1.25f, 1.25f);
                        drawContext.drawItem(itemStack, 0, 0);
                        drawContext.drawStackOverlay(minecraftClient.textRenderer, itemStack, 0, 0);
                        continue;
                    }
                    finally {
                        drawContext.getMatrices().popMatrix();
                    }
                }
                break;
            }
            default: {
                BlacklistHudLoadout.background(drawContext, n, n2, card.width(), card.height(), card.title(), card.icon(), true);
                int n6 = 23;
                int n7 = n2 + 39;
                for (Row row : card.rows()) {
                    int n8 = n + 12;
                    if (!row.item().isEmpty()) {
                        drawContext.drawItem(row.item(), n8, n7 + (n6 - 16) / 2);
                        n8 += 22;
                    }
                    double d = HudText.centered(n7, n6, 13.0);
                    int n9 = row.value().isEmpty() ? 0 : BlacklistHud.textWidth(row.value(), 13.0) + 8;
                    BlacklistHud.text(drawContext, BlacklistHud.ellipsis(row.label(), n + card.width() - 12 - n9 - n8, 13.0), n8, d, 13.0, row.value().isEmpty() ? row.tint() : -1250068);
                    BlacklistHud.text(drawContext, row.value(), n + card.width() - 12 - BlacklistHud.textWidth(row.value(), 13.0), d, 13.0, row.tint());
                    n7 += n6;
                }
            }
        }
    }

    private static void X(DrawContext drawContext, PlayerListEntry playerListEntry, int n, int n2) {
        PlayerSkinDrawer.draw((DrawContext)drawContext, (SkinTextures)playerListEntry.getSkinTextures(), (int)n, (int)n2, (int)14);
    }

    private static void z(DrawContext drawContext, int n, int n2, int n3) {
        GlassUi.hudBlurBehind(drawContext, n, n2, n3, 20.0f, 5.0f);
        Render2D.rounded(drawContext, n, n2, n3, 20.0f, 5.0f, -603321844);
        ReferenceHud.panelGlow(drawContext, n, n2, n3, 20.0f, 5.0f);
        ReferenceHud.lightSweep(drawContext, n, n2, n3, 20, 5);
    }

    private static void T(DrawContext drawContext, Card card, int n, int n2) {
        boolean bl = HudServices.staffHeads();
        BlacklistHudLoadout.z(drawContext, n, n2, BlacklistHudLoadout.l());
        BlacklistHud.vectorIcon(drawContext, card.icon(), n + 6, n2 + 4, 12, Theme.accent);
        BlacklistHud.text(drawContext, card.title(), n + 6 + 12 + 5, HudText.centered(n2, 20.0, 13.0), 13.0, -1250068);
        int n3 = n2 + 20 + 6;
        for (Row row : card.rows()) {
            int n4;
            boolean bl2 = !row.value().isEmpty();
            double d = HudText.centered(n3, 20.0, 13.0);
            int n5 = n;
            if (bl2 && bl) {
                BlacklistHudLoadout.z(drawContext, n5, n3, 20);
                n4 = 3;
                if (row.player() != null) {
                    BlacklistHudLoadout.X(drawContext, row.player(), n5 + n4, n3 + n4);
                } else {
                    BlacklistHud.vectorIcon(drawContext, "user", n5 + 4, n3 + 4, 12, -7697772);
                }
                n5 += 23;
            }
            n4 = BlacklistHudLoadout.c(row);
            BlacklistHudLoadout.z(drawContext, n5, n3, n4 + 12);
            BlacklistHud.text(drawContext, BlacklistHud.ellipsis(row.label(), n4, 13.0), n5 + 6, d, 13.0, bl2 ? -1250068 : row.tint());
            n5 += n4 + 12 + 3;
            if (bl2) {
                int n6 = BlacklistHud.textWidth(row.value(), 13.0);
                BlacklistHudLoadout.z(drawContext, n5, n3, n6 + 12);
                BlacklistHud.text(drawContext, row.value(), n5 + 6, d, 13.0, row.tint());
            }
            n3 += 23;
        }
    }

    public record Row(String label, String value, ItemStack item, PlayerListEntry player, int tint) {
    }

    public record Card(String title, String icon, int width, int height, List<Row> rows) {
    }

    private static final class CombatItems {
        static final Set<Item> VALUES = Set.of(Items.ENDER_PEARL, Items.CHORUS_FRUIT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.SHIELD);

        private CombatItems() {
        }
    }
}

