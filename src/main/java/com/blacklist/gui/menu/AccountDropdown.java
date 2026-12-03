/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.input.CharInput
 *  net.minecraft.client.input.KeyInput
 *  net.minecraft.client.gui.Click
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.client.session.Session
 *  net.minecraft.client.gui.DrawContext
 *  net.minecraft.client.gui.screen.Screen
 *  net.minecraft.text.StringVisitable
 *  net.minecraft.text.OrderedText
 */
package com.blacklist.gui.menu;

import com.blacklist.account.AccountVault;
import com.blacklist.account.MicrosoftAccounts;
import com.blacklist.control.KeyCodes;
import com.blacklist.gui.MainMenuLayout;
import com.blacklist.gui.MenuServices;
import com.blacklist.gui.component.TextField;
import com.blacklist.proxy.ProxyRoute;
import com.blacklist.proxy.ProxySettings;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.Render2D;
import com.blacklist.render.Theme;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.gui.Click;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.session.Session;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.StringVisitable;
import net.minecraft.text.OrderedText;

public final class AccountDropdown {
    static final UUID NO_PROXY = new UUID(0L, 0L);
    private static final int A = -2;
    private static final int o = 20;
    private final Screen t;
    private final MicrosoftAccounts W = MicrosoftAccounts.INSTANCE;
    private final Animation R = new Animation(0.0);
    private final TextField u;
    private final TextField g;
    private final TextField E;
    private final TextField F;
    private MainMenuLayout.Box L = new MainMenuLayout.Box(8, 8, 120, 22);
    private View C = View.ACCOUNTS;
    private ProxySettings.Type V = ProxySettings.Type.SOCKS5;
    private boolean z;
    private boolean p;
    private boolean x;
    private int H;
    private int T;
    private int Q;
    private int j;
    private int Z;
    private int X = Integer.MIN_VALUE;
    private int l;
    private String h = "";
    private UUID P;
    private Session D;

    public AccountDropdown(Screen screen) {
        this.t = screen;
        this.u = new TextField("Paste access token", string -> {
            this.h = "";
        }, 8192).secret().onSubmit(this::t);
        this.g = new TextField("Proxy host:port", this::C, 300).onSubmit(this::f);
        this.E = new TextField("Username (optional)", string -> {
            this.h = "";
        }, 255).onSubmit(this::f);
        this.F = new TextField("Password (optional)", string -> {
            this.h = "";
        }, 255).secret().onSubmit(this::f);
    }

    public boolean opened() {
        return this.z;
    }

    public void anchor(MainMenuLayout.Box box) {
        this.L = box;
    }

    public void toggle() {
        if (this.z) {
            this.close();
            return;
        }
        this.z = true;
        this.x = false;
        this.P = null;
        this.p = false;
        this.Q = 0;
        this.T = 0;
        this.C = View.ACCOUNTS;
        this.u();
        this.D = MinecraftClient.getInstance().getSession();
        this.R.reset(0.0);
        this.W.open(this.t);
    }

    public void close() {
        if (this.z) {
            this.W.cancel(this.t);
        }
        this.z = false;
        this.x = false;
        this.P = null;
        this.C = View.ACCOUNTS;
        this.u();
    }

    public static List<Row> rows(Session session, Session session2, List<AccountVault.Entry> list, boolean bl) {
        LinkedHashMap<UUID, Row> linkedHashMap = new LinkedHashMap<UUID, Row>();
        AccountVault.Entry entry2 = list.stream().filter(entry -> entry.id().equals(session.getUuidOrNull())).findFirst().orElse(null);
        linkedHashMap.put(session.getUuidOrNull(), new Row(session.getUuidOrNull(), session.getUsername(), true, entry2 != null, false, entry2 == null ? "" : AccountDropdown.Y(entry2)));
        for (AccountVault.Entry entry3 : list) {
            linkedHashMap.putIfAbsent(entry3.id(), new Row(entry3.id(), entry3.name(), false, true, false, AccountDropdown.Y(entry3)));
        }
        if (bl && session2 != null) {
            linkedHashMap.putIfAbsent(session2.getUuidOrNull(), new Row(session2.getUuidOrNull(), session2.getUsername(), false, false, true, ""));
        }
        return List.copyOf(linkedHashMap.values());
    }

    public static List<Row> proxyRows(List<ProxySettings> list, UUID uUID) {
        ArrayList<Row> arrayList = new ArrayList<Row>();
        arrayList.add(new Row(NO_PROXY, "No proxy", uUID == null, false, false, "Direct"));
        for (ProxySettings proxySettings : list) {
            arrayList.add(new Row(proxySettings.id(), proxySettings.label(), proxySettings.id().equals(uUID), true, false, proxySettings.authenticated() ? "Login" : ""));
        }
        return List.copyOf(arrayList);
    }

    private static String Y(AccountVault.Entry entry) {
        if (!entry.token()) {
            return "";
        }
        Instant instant = entry.tokenExpiry();
        return instant != null && instant.isBefore(Instant.now()) ? "Expired" : "Token";
    }

    private List<Row> q() {
        if (this.C == View.PROXIES) {
            return AccountDropdown.proxyRows(this.W.proxies(), this.W.activeProxyId());
        }
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        return AccountDropdown.rows(minecraftClient.getSession(), this.W.launcher(), this.W.entries(), this.W.canReturn(minecraftClient));
    }

    private Page I() {
        if (this.x) {
            return Page.RESET;
        }
        if (this.W.busy()) {
            return this.W.code().isBlank() ? Page.BUSY : Page.CODE;
        }
        if (!this.W.unlocked()) {
            return Page.UNAVAILABLE;
        }
        return switch (this.C.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> Page.LIST;
            case 1 -> Page.TOKEN;
            case 2 -> Page.PROXIES;
            case 3 -> Page.PROXY_FORM;
        };
    }

    private static boolean h(Page page) {
        return page == Page.LIST || page == Page.PROXIES;
    }

    private static boolean D(Page page) {
        return page == Page.TOKEN || page == Page.PROXY_FORM;
    }

    public static Layout layout(int n, int n2, MainMenuLayout.Box box, int n3, int n4, Page page, boolean bl) {
        int n5 = Math.max(1, Math.min(280, n - 16));
        int n6 = AccountDropdown.h(page) && bl ? 28 : 0;
        int n7 = switch (page.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0, 6 -> Math.min(6, Math.max(1, n3)) * 32 + 46 + n6;
            case 2 -> 166;
            case 1 -> 94;
            case 3 -> 150;
            case 4 -> 124;
            case 5 -> 158;
            case 7 -> 200;
        };
        int n8 = Math.clamp((long)(box.x() + box.width() / 2 - n5 / 2), 8, Math.max(8, n - n5 - 8));
        int n9 = box.y() + box.height() + 4;
        int n10 = AccountDropdown.h(page) ? 78 + n6 : n7;
        int n11 = n2 - 8 - n9;
        int n12 = box.y() - 12;
        boolean bl2 = n11 < n10 && n12 > n11;
        int n13 = bl2 ? n12 : n11;
        int n14 = Math.max(1, Math.min(Math.min(n7, Math.max(n10, n13)), n2 - 16));
        int n15 = bl2 ? box.y() - n14 - 4 : n9;
        int n16 = Math.clamp((long)n15, 8, Math.max(8, n2 - n14 - 8));
        int n17 = Math.max(1, (n14 - 46 - n6) / 32);
        return new Layout(new MainMenuLayout.Box(n8, n16, n5, n14), new MainMenuLayout.Box(n8 + 6, n16 + n14 - 34, n5 - 12, 28), n17, Math.clamp((long)n4, 0, Math.max(0, n3 - n17)), n6);
    }

    public static MainMenuLayout.Box field(Layout layout, Page page, int n) {
        MainMenuLayout.Box box = layout.panel();
        int n2 = page == Page.PROXY_FORM ? 4 : 1;
        int n3 = box.y() + (page == Page.TOKEN ? 50 : 26);
        int n4 = layout.footer().y() - 4 - 20;
        int n5 = Math.max(12, Math.min(26, (n4 - n3) / n2));
        return new MainMenuLayout.Box(box.x() + 10, n3 + n * n5, box.width() - 20, Math.max(10, Math.min(20, n5 - 4)));
    }

    private Layout w(Page page, int n) {
        return AccountDropdown.layout(this.t.width, this.t.height, this.L, n, this.H, page, !this.q(page).isBlank());
    }

    private static boolean d(MainMenuLayout.Box box, double d, double d2) {
        return d >= (double)box.x() && d2 >= (double)box.y() && d < (double)(box.x() + box.width()) && d2 < (double)(box.y() + box.height());
    }

    private String q(Page page) {
        if (AccountDropdown.D(page)) {
            return !this.h.isEmpty() ? this.h : (this.W.error() ? this.W.status() : "");
        }
        if (page == Page.PROXIES && this.W.status().isBlank() && ProxyRoute.blocked() != null) {
            return ProxyRoute.blocked();
        }
        return this.W.status();
    }

    private boolean Q(Page page) {
        if (AccountDropdown.D(page)) {
            return true;
        }
        return page == Page.PROXIES && this.W.status().isBlank() ? ProxyRoute.blocked() != null : this.W.error();
    }

    private static boolean r() {
        return ProxyRoute.active() != null || ProxyRoute.blocked() != null;
    }

    private static String d() {
        return ProxyRoute.active() != null ? "Proxy: On" : (ProxyRoute.blocked() != null ? "Proxy: Paused" : "Proxy: Off");
    }

    private int T(Layout layout, int n, int n2, int n3) {
        for (int i = layout.scroll(); i < Math.min(n, layout.scroll() + layout.capacity()); ++i) {
            if (!AccountDropdown.d(layout.row(i), n2, n3)) continue;
            return i;
        }
        return -1;
    }

    private static List<MainMenuLayout.Box> e(MainMenuLayout.Box box, int n) {
        int n2 = (box.width() - 4 * (n - 1)) / n;
        ArrayList<MainMenuLayout.Box> arrayList = new ArrayList<MainMenuLayout.Box>();
        for (int i = 0; i < n; ++i) {
            arrayList.add(new MainMenuLayout.Box(box.x() + i * (n2 + 4), box.y(), i == n - 1 ? box.x() + box.width() - (box.x() + i * (n2 + 4)) : n2, box.height()));
        }
        return arrayList;
    }

    private List<Command> i(Layout layout, Page page, List<Row> list, int n) {
        ArrayList<Command> arrayList = new ArrayList<Command>();
        MainMenuLayout.Box box = layout.footer();
        MainMenuLayout.Box box2 = new MainMenuLayout.Box(box.x(), box.y() - 30, box.width(), 24);
        switch (page.ordinal()) {
            case 2: {
                List<MainMenuLayout.Box> list2 = AccountDropdown.e(box2, 2);
                arrayList.add(new Command(list2.get(0), "Open Microsoft", this.W::openBrowser, false, false, 0));
                arrayList.add(new Command(list2.get(1), "Copy code", this.W::copyCode, false, false, 0));
                arrayList.add(new Command(box, "Cancel", () -> this.W.cancel(this.t), false, false, 0));
                break;
            }
            case 1: {
                arrayList.add(new Command(box, "Cancel", () -> this.W.cancel(this.t), false, false, 0));
                break;
            }
            case 4: {
                List<MainMenuLayout.Box> list3 = AccountDropdown.e(box, 2);
                arrayList.add(new Command(list3.get(0), "Start new list", () -> {
                    this.x = false;
                    this.W.archive(this.t);
                }, true, false, 0));
                arrayList.add(new Command(list3.get(1), "Cancel", () -> {
                    this.x = false;
                }, false, false, 0));
                break;
            }
            case 3: {
                List<MainMenuLayout.Box> list4 = AccountDropdown.e(box2, 2);
                arrayList.add(new Command(list4.get(0), "Retry", () -> this.W.open(this.t), false, false, 0));
                if (this.W.exists()) {
                    arrayList.add(new Command(list4.get(1), "Start new list", () -> {
                        this.x = true;
                    }, false, false, 0));
                }
                if (AccountDropdown.r()) {
                    List<MainMenuLayout.Box> list5 = AccountDropdown.e(box, 2);
                    arrayList.add(new Command(list5.get(0), "Proxy off", () -> this.W.proxyOff(this.t), false, false, 0));
                    arrayList.add(new Command(list5.get(1), "Close", this::close, false, false, 0));
                    break;
                }
                arrayList.add(new Command(box, "Close", this::close, false, false, 0));
                break;
            }
            case 5: {
                List<MainMenuLayout.Box> list6 = AccountDropdown.e(box, 3);
                arrayList.add(new Command(list6.get(0), "Paste", this::h, false, false, 0));
                arrayList.add(new Command(list6.get(1), "Sign in", this::t, false, false, 0));
                arrayList.add(new Command(list6.get(2), "Cancel", () -> this.g(View.ACCOUNTS), false, false, 0));
                break;
            }
            case 7: {
                List<MainMenuLayout.Box> list7 = AccountDropdown.e(AccountDropdown.field(layout, page, 0), 3);
                for (ProxySettings.Type type : ProxySettings.Type.values()) {
                    arrayList.add(new Command(list7.get(type.ordinal()), type.label, () -> {
                        this.V = type;
                        this.h = "";
                    }, false, type == this.V, -2));
                }
                List<MainMenuLayout.Box> list8 = AccountDropdown.e(box, 2);
                arrayList.add(new Command((MainMenuLayout.Box)list8.get(0), "Save and use", this::f, false, false, 0));
                arrayList.add(new Command((MainMenuLayout.Box)list8.get(1), "Cancel", () -> this.g(View.PROXIES), false, false, 0));
                break;
            }
            case 0: 
            case 6: {
                Object object;
                boolean bl;
                boolean bl2 = bl = page == Page.PROXIES;
                if (n >= layout.scroll() && n < Math.min(list.size(), layout.scroll() + layout.capacity())) {
                    object = list.get(n);
                    MainMenuLayout.Box box3 = layout.row(n);
                    int n2 = box3.x() + box3.width() - 4;
                    if (((Row)object).id().equals(this.P)) {
                        arrayList.add(new Command(new MainMenuLayout.Box(n2 - 124, box3.y() + 4, 64, 24), "Remove?", () -> this.y(bl, (Row)object), true, false, n));
                        arrayList.add(new Command(new MainMenuLayout.Box(n2 - 56, box3.y() + 4, 56, 24), "Cancel", () -> {
                            this.P = null;
                        }, false, false, n));
                    } else {
                        if (!((Row)object).current()) {
                            arrayList.add(new Command(new MainMenuLayout.Box(n2 - (((Row)object).saved() ? 124 : 56), box3.y() + 4, 56, 24), bl ? "Use" : "Switch", () -> this.T(bl, (Row)object), false, false, n));
                        }
                        if (((Row)object).saved()) {
                            arrayList.add(new Command(new MainMenuLayout.Box(n2 - 64, box3.y() + 4, 64, 24), "Remove", () -> this.A((Row)object), true, false, n));
                        }
                    }
                }
                if (bl) {
                    object = AccountDropdown.e(box, 2);
                    arrayList.add(new Command(object.get(0), "+ Add proxy", () -> this.g(View.PROXY_FORM), false, false, list.size()));
                    arrayList.add(new Command((MainMenuLayout.Box)object.get(1), "Back", () -> this.g(View.ACCOUNTS), false, false, list.size()));
                    break;
                }
                object = AccountDropdown.e(box, 3);
                arrayList.add(new Command(object.get(0), "+ Microsoft", () -> {
                    this.P = null;
                    this.W.add(this.t);
                }, false, false, list.size()));
                arrayList.add(new Command((MainMenuLayout.Box)object.get(1), "+ Token", () -> this.g(View.TOKEN), false, false, list.size()));
                arrayList.add(new Command((MainMenuLayout.Box)object.get(2), AccountDropdown.d(), () -> this.g(View.PROXIES), false, AccountDropdown.r(), list.size()));
            }
        }
        return arrayList;
    }

    private List<TextField> Y(Page page) {
        return page == Page.TOKEN ? List.of(this.u) : (page == Page.PROXY_FORM ? List.of(this.g, this.E, this.F) : List.of());
    }

    private List<Object> f(Page page, List<Command> list) {
        ArrayList<Object> arrayList = new ArrayList<Object>();
        for (Command command : list) {
            if (command.line() != -2) continue;
            arrayList.add(command);
        }
        arrayList.addAll(this.Y(page));
        for (Command command : list) {
            if (command.line() == -2) continue;
            arrayList.add(command);
        }
        return arrayList;
    }

    private void T(Layout layout, Page page) {
        List<TextField> list = this.Y(page);
        for (int i = 0; i < list.size(); ++i) {
            MainMenuLayout.Box box = AccountDropdown.field(layout, page, page == Page.PROXY_FORM ? i + 1 : i);
            list.get(i).bounds(box.x(), box.y(), box.width());
            list.get((int)i).height = box.height();
        }
    }

    private void V(List<Object> list) {
        for (TextField textField : List.of(this.u, this.g, this.E, this.F)) {
            textField.focused = this.j >= 0 && this.j < list.size() && list.get(this.j) == textField;
        }
    }

    private void g(View view) {
        Page page;
        this.C = view;
        this.P = null;
        this.H = 0;
        this.T = 0;
        this.Q = 0;
        this.h = "";
        this.W.clearMessage();
        if (view == View.ACCOUNTS || view == View.PROXIES) {
            this.u();
        }
        if (AccountDropdown.D(page = this.I())) {
            List<Object> list = this.f(page, this.i(this.w(page, 0), page, List.of(), -1));
            this.j = list.indexOf(this.Y(page).getFirst());
            this.V(list);
        }
    }

    private void u() {
        for (TextField textField : List.of(this.u, this.g, this.E, this.F)) {
            textField.value = "";
            textField.blur();
        }
        this.Z = 0;
        this.j = 0;
        this.h = "";
        this.V = ProxySettings.Type.SOCKS5;
    }

    private void t() {
        if (this.I() != Page.TOKEN) {
            return;
        }
        this.h = "";
        this.W.addToken(this.t, this.u.value, () -> {
            this.u.value = "";
            this.g(View.ACCOUNTS);
        });
    }

    private void h() {
        String string = MinecraftClient.getInstance().keyboard.getClipboard();
        this.u.value = "";
        this.u.focused = true;
        this.u.paste(string);
        Page page = this.I();
        List<Object> list = this.f(page, this.i(this.w(page, 0), page, List.of(), -1));
        this.j = list.indexOf(this.u);
        this.V(list);
    }

    private void f() {
        ProxySettings proxySettings;
        if (this.I() != Page.PROXY_FORM) {
            return;
        }
        try {
            proxySettings = ProxySettings.parse(this.V, this.g.value, this.E.value, this.F.value);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            this.h = illegalArgumentException.getMessage();
            return;
        }
        this.h = "";
        this.W.saveProxy(this.t, proxySettings, () -> this.g(View.PROXIES));
    }

    private void C(String string) {
        this.h = "";
        int n = this.Z;
        this.Z = string.length();
        if (string.length() - n <= 1) {
            return;
        }
        ProxySettings.Pasted pasted = ProxySettings.split(string, this.V);
        if (pasted == null) {
            return;
        }
        this.V = pasted.type();
        this.g.value = pasted.address();
        this.Z = this.g.value.length();
        if (!pasted.username().isEmpty() || !pasted.password().isEmpty()) {
            this.E.value = pasted.username();
            this.F.value = pasted.password();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(DrawContext drawContext, int n, int n2) {
        int n3;
        boolean bl;
        if (!this.z) {
            return;
        }
        if (!this.W.busy() && MinecraftClient.getInstance().getSession() != this.D) {
            this.close();
            return;
        }
        Page page = this.I();
        List<Row> list = this.q();
        Layout layout = this.w(page, list.size());
        this.H = layout.scroll();
        if (n != this.X || n2 != this.l) {
            this.p = false;
            this.X = n;
            this.l = n2;
        }
        int n4 = !(bl = AccountDropdown.h(page)) ? -1 : (n3 = this.p ? this.T : this.T(layout, list.size(), n, n2));
        if (bl && this.P != null) {
            for (int i = 0; i < list.size(); ++i) {
                if (!list.get(i).id().equals(this.P)) continue;
                n3 = i;
            }
        }
        List<Command> list2 = this.i(layout, page, list, n3);
        List<Object> list3 = AccountDropdown.D(page) ? this.f(page, list2) : List.of();
        boolean bl2 = MenuServices.preferences().motion;
        double d = bl2 ? this.R.to(1.0, 140) : 1.0;
        MainMenuLayout.Box box = layout.panel();
        String string = this.q(page);
        drawContext.createNewRootLayer();
        GlassUi.round(drawContext, box.x(), box.y(), box.width(), box.height(), 5, ColorUtil.fade(-99347436, d));
        GlassUi.border(drawContext, box.x(), box.y(), box.width(), box.height(), 5, ColorUtil.fade(-13290187, d));
        drawContext.enableScissor(box.x(), box.y(), box.x() + box.width(), box.y() + box.height());
        try {
            int n5;
            int n6;
            boolean bl3;
            int n7;
            if (bl) {
                for (n7 = this.H; n7 < Math.min(list.size(), this.H + layout.capacity()); ++n7) {
                    int n8;
                    Row row = list.get(n7);
                    MainMenuLayout.Box box2 = layout.row(n7);
                    bl3 = n7 == n3;
                    n6 = n7;
                    int n9 = n5 = bl3 && list2.stream().anyMatch(command -> command.line() == n6) ? 1 : 0;
                    if (bl3) {
                        GlassUi.round(drawContext, box2.x(), box2.y(), box2.width(), box2.height(), 3, ColorUtil.fade(-14342875, d));
                    }
                    String string2 = row.current() ? (page == Page.PROXIES ? "Active" : "Current") : row.note();
                    int n10 = n8 = string2.isEmpty() || n5 != 0 ? 14 : FontManager.width(string2) + 18;
                    if (n5 != 0) {
                        for (Command command2 : list2) {
                            if (command2.line() != n7) continue;
                            n8 = Math.max(n8, box2.x() + box2.width() - command2.box().x() + 8);
                        }
                    }
                    FontManager.draw(drawContext, FontManager.ellipsis(row.name(), box2.width() - n8), box2.x() + 8, box2.y() + 11, ColorUtil.fade(row.current() ? Theme.TEXT : Theme.MUTED, d), row.current() ? FontManager.Weight.MEDIUM : FontManager.Weight.REGULAR);
                    if (string2.isEmpty() || n5 != 0) continue;
                    FontManager.draw(drawContext, string2, box2.x() + box2.width() - 8 - FontManager.width(string2), box2.y() + 11, ColorUtil.fade("Expired".equals(string2) ? -24915 : Theme.QUIET, d));
                }
                if (list.size() > layout.capacity()) {
                    n7 = layout.capacity() * 32;
                    int n11 = Math.max(8, n7 * layout.capacity() / list.size());
                    int n12 = (n7 - n11) * this.H / (list.size() - layout.capacity());
                    Render2D.rect(drawContext, box.x() + box.width() - 3, box.y() + 6 + n12, 1, n11, ColorUtil.fade(Theme.MUTED, d));
                }
                if (layout.statusHeight() > 0) {
                    AccountDropdown.d(drawContext, string, box.x() + 10, layout.footer().y() - layout.statusHeight() + 1, box.width() - 20, 2, this.Q(page) ? -24915 : Theme.QUIET, d);
                }
                Render2D.rect(drawContext, box.x() + 6, layout.footer().y() - 3, box.width() - 12, 1, ColorUtil.fade(-13619152, d));
            } else if (AccountDropdown.D(page)) {
                this.T(layout, page);
                n7 = page == Page.TOKEN ? 1 : 0;
                AccountDropdown.d(drawContext, n7 != 0 ? "Sign in with a token" : "Add a proxy for server traffic", box.x() + 10, box.y() + 10, box.width() - 20, 1, Theme.TEXT, d);
                if (n7 != 0) {
                    AccountDropdown.d(drawContext, "Paste a Minecraft access token. It is checked with Minecraft and saved encrypted until it expires.", box.x() + 10, box.y() + 24, box.width() - 20, 2, Theme.MUTED, d);
                }
                this.V(list3);
                for (TextField textField : this.Y(page)) {
                    textField.render(drawContext, n, n2);
                }
                if (!string.isBlank()) {
                    AccountDropdown.d(drawContext, string, box.x() + 10, layout.footer().y() - 4 - 20, box.width() - 20, 2, this.Q(page) ? -24915 : Theme.QUIET, d);
                }
                Render2D.rect(drawContext, box.x() + 6, layout.footer().y() - 3, box.width() - 12, 1, ColorUtil.fade(-13619152, d));
            } else if (page == Page.CODE) {
                AccountDropdown.d(drawContext, "Microsoft sign-in", box.x() + 10, box.y() + 12, box.width() - 20, 1, Theme.TEXT, d);
                AccountDropdown.d(drawContext, "microsoft.com/link", box.x() + 10, box.y() + 30, box.width() - 20, 1, Theme.MUTED, d);
                FontManager.centered(drawContext, this.W.code(), box.x() + box.width() / 2, box.y() + 49, ColorUtil.fade(Theme.TEXT, d));
                AccountDropdown.d(drawContext, "Approve only the code shown here.", box.x() + 10, box.y() + 69, box.width() - 20, 2, Theme.MUTED, d);
            } else if (page == Page.RESET) {
                AccountDropdown.d(drawContext, "Start a new saved list?", box.x() + 10, box.y() + 12, box.width() - 20, 1, Theme.TEXT, d);
                AccountDropdown.d(drawContext, "The old encrypted file will be kept for recovery. Add your accounts again.", box.x() + 10, box.y() + 34, box.width() - 20, 3, Theme.MUTED, d);
            } else {
                AccountDropdown.d(drawContext, this.W.status().isBlank() ? "Loading saved accounts..." : this.W.status(), box.x() + 10, box.y() + 12, box.width() - 20, Math.max(1, (layout.footer().y() - box.y() - (page == Page.UNAVAILABLE ? 46 : 18)) / 10), this.W.error() ? -24915 : Theme.MUTED, d);
            }
            for (n7 = 0; n7 < list2.size(); ++n7) {
                Command command3 = list2.get(n7);
                MainMenuLayout.Box box3 = command3.box();
                bl3 = this.p && this.z(page, list2, list3, n7);
                int n13 = n6 = !this.p && AccountDropdown.d(box3, n, n2) ? 1 : 0;
                if (command3.selected() || bl3 || n6 != 0) {
                    GlassUi.round(drawContext, box3.x(), box3.y(), box3.width(), box3.height(), 3, ColorUtil.fade(command3.selected() ? -13882324 : -13421773, d));
                }
                if (bl3) {
                    GlassUi.border(drawContext, box3.x(), box3.y(), box3.width(), box3.height(), 3, ColorUtil.fade(Theme.MUTED, d));
                }
                n5 = FontManager.width(command3.label());
                float f = AccountDropdown.labelScale(n5, box3.width() - 12);
                drawContext.getMatrices().pushMatrix();
                try {
                    drawContext.getMatrices().translate((float)box3.x() + ((float)box3.width() - (float)n5 * f) / 2.0f, (float)box3.y() + ((float)box3.height() - 9.0f * f) / 2.0f);
                    drawContext.getMatrices().scale(f, f);
                    FontManager.draw(drawContext, command3.label(), 0, 0, ColorUtil.fade(command3.destructive() ? -24915 : (command3.selected() || n6 != 0 || bl3 ? Theme.TEXT : Theme.MUTED), d));
                    continue;
                }
                finally {
                    drawContext.getMatrices().popMatrix();
                }
            }
        }
        finally {
            drawContext.disableScissor();
        }
    }

    private boolean z(Page page, List<Command> list, List<Object> list2, int n) {
        if (AccountDropdown.D(page)) {
            return this.j >= 0 && this.j < list2.size() && list2.get(this.j) == list.get(n);
        }
        if (!AccountDropdown.h(page)) {
            return this.Q == n;
        }
        int n2 = list.get(n).line();
        int n3 = 0;
        if (n2 != this.T) {
            return false;
        }
        for (int i = 0; i < n; ++i) {
            if (list.get(i).line() != n2) continue;
            ++n3;
        }
        return n3 == this.Q;
    }

    public static float labelScale(int n, int n2) {
        return Math.min(1.0f, (float)Math.max(1, n2) / (float)Math.max(1, n));
    }

    private static void d(DrawContext drawContext, String string, int n, int n2, int n3, int n4, int n5, double d) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        List list = minecraftClient.textRenderer.wrapLines((StringVisitable)FontManager.text(string, FontManager.Weight.REGULAR), n3);
        for (int i = 0; i < Math.min(n4, list.size()); ++i) {
            drawContext.drawText(minecraftClient.textRenderer, (OrderedText)list.get(i), n, n2 + i * 10, ColorUtil.fade(n5, d), false);
        }
    }

    public boolean click(Click click2) {
        int n;
        List<Row> list;
        if (!this.z) {
            return false;
        }
        Page page = this.I();
        Layout layout = this.w(page, (list = this.q()).size());
        if (!AccountDropdown.d(layout.panel(), click2.comp_4798(), click2.comp_4799())) {
            this.close();
            return true;
        }
        if (KeyCodes.button(click2) != 0) {
            return true;
        }
        this.p = false;
        boolean bl = AccountDropdown.h(page);
        int n2 = n = bl ? this.T(layout, list.size(), (int)click2.comp_4798(), (int)click2.comp_4799()) : -1;
        if (bl && this.P != null) {
            for (int i = 0; i < list.size(); ++i) {
                if (!list.get(i).id().equals(this.P)) continue;
                n = i;
            }
        }
        List<Command> list2 = this.i(layout, page, list, n);
        for (Command object : list2) {
            if (!AccountDropdown.d(object.box(), click2.comp_4798(), click2.comp_4799())) continue;
            object.action().run();
            return true;
        }
        if (AccountDropdown.D(page)) {
            this.T(layout, page);
            List<Object> list3 = this.f(page, list2);
            for (TextField textField : this.Y(page)) {
                if (!textField.contains(click2.comp_4798(), click2.comp_4799())) continue;
                this.j = list3.indexOf(textField);
            }
            this.V(list3);
        }
        if (n >= 0) {
            this.T = n;
            this.Q = 0;
        }
        return true;
    }

    public boolean character(CharInput charInput) {
        if (!this.z) {
            return false;
        }
        for (TextField textField : this.Y(this.I())) {
            if (!textField.focused) continue;
            textField.character(charInput.comp_4793());
        }
        return true;
    }

    public boolean scroll(double d, double d2, double d3) {
        if (!this.z) {
            return false;
        }
        Page page = this.I();
        List<Row> list = this.q();
        Layout layout = this.w(page, list.size());
        if (AccountDropdown.h(page) && AccountDropdown.d(layout.panel(), d, d2) && d3 != 0.0) {
            this.H = Math.clamp((long)(layout.scroll() + (d3 > 0.0 ? -1 : 1)), 0, Math.max(0, list.size() - layout.capacity()));
            this.P = null;
        }
        return true;
    }

    public boolean key(KeyInput keyInput) {
        boolean bl;
        if (!this.z) {
            return false;
        }
        int n = KeyCodes.key(keyInput);
        Page page = this.I();
        if (n == 256) {
            if (this.x) {
                this.x = false;
            } else if (this.P != null) {
                this.P = null;
            } else if (page == Page.TOKEN || page == Page.PROXIES) {
                this.g(View.ACCOUNTS);
            } else if (page == Page.PROXY_FORM) {
                this.g(View.PROXIES);
            } else {
                this.close();
            }
            return true;
        }
        this.p = true;
        List<Row> list = this.q();
        Layout layout = this.w(page, list.size());
        boolean bl2 = (keyInput.comp_4797() & 1) != 0;
        boolean bl3 = bl = n == 257 || n == 335 || n == 32;
        if (AccountDropdown.h(page)) {
            this.T = Math.clamp((long)this.T, 0, list.size());
            int n2 = list.size() + 1;
            int n3 = AccountDropdown.s(this.i(layout, page, list, this.T), this.T);
            if (n == 264 || n == 265) {
                this.T = Math.floorMod(this.T + (n == 265 ? -1 : 1), n2);
                this.Q = 0;
                this.P = null;
            } else if (n == 258 && !bl2) {
                if (this.Q < n3 - 1) {
                    ++this.Q;
                } else {
                    this.T = Math.floorMod(this.T + 1, n2);
                    this.Q = 0;
                    this.P = null;
                }
            } else if (n == 258) {
                if (this.Q > 0) {
                    --this.Q;
                } else {
                    this.T = Math.floorMod(this.T - 1, n2);
                    this.P = null;
                    this.Q = Math.max(0, AccountDropdown.s(this.i(layout, page, list, this.T), this.T) - 1);
                }
            } else if (n == 268) {
                this.T = 0;
                this.Q = 0;
            } else if (n == 269) {
                this.T = list.size();
                this.Q = 0;
            } else if (n == 263 || n == 262) {
                this.Q = Math.clamp((long)(this.Q + (n == 262 ? 1 : -1)), 0, Math.max(0, n3 - 1));
            }
            if (this.T < list.size()) {
                this.H = Math.clamp(this.T < this.H ? (long)this.T : (this.T >= this.H + layout.capacity() ? (long)(this.T - layout.capacity() + 1) : (long)this.H), 0, Math.max(0, list.size() - layout.capacity()));
            }
            if (bl) {
                layout = this.w(page, list.size());
                int n4 = 0;
                for (Command command : this.i(layout, page, list, this.T)) {
                    if (command.line() != this.T || n4++ != this.Q) continue;
                    command.action().run();
                    break;
                }
            }
            return true;
        }
        List<Command> list2 = this.i(layout, page, list, -1);
        if (AccountDropdown.D(page)) {
            List<Object> list3 = this.f(page, list2);
            this.j = Math.clamp((long)this.j, 0, list3.size() - 1);
            Object object = list3.get(this.j);
            if (n == 258) {
                this.j = Math.floorMod(this.j + (bl2 ? -1 : 1), list3.size());
                this.V(list3);
                return true;
            }
            if (object instanceof TextField) {
                TextField textField = (TextField)object;
                textField.focused = true;
                textField.key(n);
                return true;
            }
            if (n == 264 || n == 262 || n == 265 || n == 263) {
                this.j = Math.floorMod(this.j + (n == 265 || n == 263 ? -1 : 1), list3.size());
                this.V(list3);
            } else if (bl && object instanceof Command) {
                Command command = (Command)object;
                command.action().run();
            }
            return true;
        }
        if (n == 258 || n == 264 || n == 265) {
            this.Q = Math.floorMod(this.Q + (n == 265 || bl2 ? -1 : 1), Math.max(1, list2.size()));
        }
        if (bl && this.Q >= 0 && this.Q < list2.size()) {
            list2.get(this.Q).action().run();
        }
        return true;
    }

    private static int s(List<Command> list, int n) {
        int n2 = 0;
        for (Command command : list) {
            if (command.line() != n) continue;
            ++n2;
        }
        return n2;
    }

    private /* synthetic */ void A(Row row) {
        this.P = row.id();
    }

    private /* synthetic */ void T(boolean bl, Row row) {
        if (bl) {
            if (row.id().equals(NO_PROXY)) {
                this.W.proxyOff(this.t);
            } else {
                this.W.useProxy(this.t, row.id());
            }
        } else if (row.launcher()) {
            this.W.returnToLauncher(this.t);
        } else {
            this.W.switchTo(this.t, row.id());
        }
    }

    private /* synthetic */ void y(boolean bl, Row row) {
        this.P = null;
        if (bl) {
            this.W.removeProxy(this.t, row.id());
        } else {
            this.W.remove(this.t, row.id());
        }
    }

    private static enum View {

        ACCOUNTS,
        TOKEN,
        PROXIES,
        PROXY_FORM;

    }

    public record Row(UUID id, String name, boolean current, boolean saved, boolean launcher, String note) {
    }

    public static enum Page {

        LIST,
        BUSY,
        CODE,
        UNAVAILABLE,
        RESET,
        TOKEN,
        PROXIES,
        PROXY_FORM;

    }

    public record Layout(MainMenuLayout.Box panel, MainMenuLayout.Box footer, int capacity, int scroll, int statusHeight) {
        public MainMenuLayout.Box row(int n) {
            return new MainMenuLayout.Box(this.panel.x() + 6, this.panel.y() + 6 + (n - this.scroll) * 32, this.panel.width() - 12, 32);
        }
    }

    private record Command(MainMenuLayout.Box box, String label, Runnable action, boolean destructive, boolean selected, int line) {
    }
}

