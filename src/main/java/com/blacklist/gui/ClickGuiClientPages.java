/*
 * Decompiled with CFR 0.152.
 */
package com.blacklist.gui;

import com.blacklist.bot.AutoBuilder;
import com.blacklist.bot.SchematicPreview;
import com.blacklist.gui.ClickGuiModulePages;
import com.blacklist.gui.SettingPresentation;
import com.blacklist.gui.component.Button;
import com.blacklist.gui.component.Component;
import com.blacklist.gui.component.SectionHeading;
import com.blacklist.gui.component.TextField;
import com.blacklist.module.Module;
import com.blacklist.module.modules.casino.CasinoGameModule;
import com.blacklist.module.modules.finding.AutoSell;
import com.blacklist.module.modules.finding.HomeMacro;
import com.blacklist.module.modules.finding.OrderDropper;
import com.blacklist.module.modules.movement.AutoPearlCatch;
import com.blacklist.module.modules.movement.Scaffold;
import com.blacklist.module.modules.player.AutoArmor;
import com.blacklist.module.modules.player.AutoGG;
import com.blacklist.module.modules.player.FakeFriends;
import com.blacklist.module.modules.player.FakeGirlfriend;
import com.blacklist.module.modules.player.FakePay;
import com.blacklist.module.modules.player.FakePlayer;
import com.blacklist.module.modules.player.FakeSpawner;
import com.blacklist.module.modules.player.Performance;
import com.blacklist.module.modules.player.StreamProof;
import com.blacklist.module.modules.render.Mimic;
import com.blacklist.module.setting.Setting;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

final class ClickGuiClientPages
implements ClickGuiModulePages {
    private static final ClickGuiModulePages y = new ClickGuiModulePages(){

        @Override
        public void groups(Module module, List<SettingPresentation.Group> list, Set<Setting<?>> set) {
            if (module instanceof Scaffold) {
                Scaffold scaffold = (Scaffold)module;
                list.add(new SettingPresentation.Group("Bridge", scaffold.bridgeSettings()));
            }
        }
    };
    private static final ClickGuiModulePages r = new ClickGuiModulePages(){

        @Override
        public void groups(Module module, List<SettingPresentation.Group> list, Set<Setting<?>> set) {
            Module module2;
            if (module instanceof AutoPearlCatch) {
                module2 = (AutoPearlCatch)module;
                list.add(new SettingPresentation.Group("Catch", ((AutoPearlCatch)module2).catchSettings()));
                list.add(new SettingPresentation.Group("Aim", ((AutoPearlCatch)module2).aimSettings()));
            }
            if (module instanceof AutoArmor) {
                module2 = (AutoArmor)module;
                list.add(new SettingPresentation.Group("Armor materials", ((AutoArmor)module2).materialSettings()));
            }
        }
    };
    private static final ClickGuiModulePages b = new ClickGuiModulePages(){

        @Override
        public boolean widePage(Module module) {
            return module instanceof AutoBuilder;
        }

        @Override
        public boolean standingPicture(Component component) {
            return component instanceof SchematicPreview;
        }

        @Override
        public void placePicture(Component component, int n, int n2, int n3, int n4) {
            ((SchematicPreview)component).pane(n, n2, n3, n4);
        }
    };
    private static final ClickGuiModulePages n = new ClickGuiModulePages(){

        @Override
        public boolean donutRig(Module module) {
            return module instanceof FakePay || module instanceof OrderDropper;
        }

        @Override
        public void groups(Module module, List<SettingPresentation.Group> list, Set<Setting<?>> set) {
            Module module2;
            if (module instanceof AutoSell) {
                module2 = (AutoSell)module;
                list.add(new SettingPresentation.Group("Items", ((AutoSell)module2).itemsSettings()));
                list.add(new SettingPresentation.Group("Sell menu", ((AutoSell)module2).menuSettings()));
                list.add(new SettingPresentation.Group("Timing", ((AutoSell)module2).timingSettings()));
                list.add(new SettingPresentation.Group("Feedback", ((AutoSell)module2).feedbackSettings()));
            }
            if (module instanceof HomeMacro) {
                module2 = (HomeMacro)module;
                list.add(new SettingPresentation.Group("Home replacement", ((HomeMacro)module2).macroSettings()));
            }
            if (module instanceof OrderDropper) {
                module2 = (OrderDropper)module;
                list.add(new SettingPresentation.Group("Orders", ((OrderDropper)module2).orderSettings()));
                list.add(new SettingPresentation.Group("Shulkers", ((OrderDropper)module2).shulkerSettings()));
                list.add(new SettingPresentation.Group("Timing and safety", ((OrderDropper)module2).safetySettings()));
            }
        }

        @Override
        public ClickGuiModulePages.Page page(Module module) {
            if (module instanceof AutoSell) {
                AutoSell autoSell = (AutoSell)module;
                return new SellPage(autoSell);
            }
            if (module instanceof OrderDropper) {
                OrderDropper orderDropper = (OrderDropper)module;
                return new OrderPage(orderDropper);
            }
            if (module instanceof FakePay) {
                FakePay fakePay = (FakePay)module;
                return new PayPage(fakePay);
            }
            return null;
        }
    };
    private static final ClickGuiModulePages Z = new ClickGuiModulePages(){

        @Override
        public boolean donutRig(Module module) {
            // The gambling rigs used to land in Bots through this hook, which put the
            // casino games next to the bots. They belong in Misc, so Bots is left for
            // the client's own bots only.
            return module instanceof FakeSpawner;
        }

        @Override
        public String section(Module module) {
            return module instanceof CasinoGameModule ? "DonutSmp Gambling Rigs" : "";
        }

        @Override
        public void groups(Module module, List<SettingPresentation.Group> list, Set<Setting<?>> set) {
            Module module2;
            if (module instanceof CasinoGameModule) {
                module2 = (CasinoGameModule)module;
                set.addAll(((CasinoGameModule)module2).bindSettings());
            }
            if (module instanceof FakeSpawner) {
                module2 = (FakeSpawner)module;
                list.add(new SettingPresentation.Group("Backing blocks", ((FakeSpawner)module2).blockSettings()));
                list.add(new SettingPresentation.Group("Appearance", ((FakeSpawner)module2).appearanceSettings()));
                list.add(new SettingPresentation.Group("Loot worth", ((FakeSpawner)module2).priceSettings()));
            }
        }

        @Override
        public List<SettingPresentation.Group> trailingGroups(Module module) {
            if (module instanceof CasinoGameModule) {
                CasinoGameModule casinoGameModule = (CasinoGameModule)module;
                return List.of(SettingPresentation.Group.advanced("Shortcuts", casinoGameModule.bindSettings()));
            }
            return List.of();
        }

        @Override
        public ClickGuiModulePages.Page page(Module module) {
            if (module instanceof CasinoGameModule) {
                CasinoGameModule casinoGameModule = (CasinoGameModule)module;
                return new CasinoPage(casinoGameModule);
            }
            if (module instanceof FakeSpawner) {
                FakeSpawner fakeSpawner = (FakeSpawner)module;
                return new SpawnerPage(fakeSpawner);
            }
            return null;
        }
    };
    private static final ClickGuiModulePages T = new ClickGuiModulePages(){

        @Override
        public boolean clientTool(Module module) {
            return module instanceof Performance || module instanceof StreamProof;
        }

        @Override
        public boolean companion(Module module) {
            return module instanceof FakePlayer || module instanceof FakeFriends || module instanceof FakeGirlfriend;
        }

        @Override
        public void groups(Module module, List<SettingPresentation.Group> list, Set<Setting<?>> set) {
            Module module2;
            if (module instanceof Performance) {
                module2 = (Performance)module;
                list.add(new SettingPresentation.Group("Render quality", ((Performance)module2).renderQualitySettings()));
                list.add(new SettingPresentation.Group("Chunks and frame rate", ((Performance)module2).policySettings()));
                list.add(new SettingPresentation.Group("Aggressive", ((Performance)module2).aggressiveSettings()));
            }
            if (module instanceof AutoGG) {
                module2 = (AutoGG)module;
                list.add(new SettingPresentation.Group("Messages", ((AutoGG)module2).messageSettings()));
                list.add(new SettingPresentation.Group("Timing", ((AutoGG)module2).timingSettings()));
            }
            if (module instanceof FakePlayer) {
                module2 = (FakePlayer)module;
                list.add(new SettingPresentation.Group("Identity", ((FakePlayer)module2).identitySettings()));
                list.add(new SettingPresentation.Group("Equipment", ((FakePlayer)module2).equipmentSettings()));
                list.add(new SettingPresentation.Group("Pose", ((FakePlayer)module2).poseSettings()));
            }
            if (module instanceof FakeFriends) {
                module2 = (FakeFriends)module;
                list.add(new SettingPresentation.Group("Identity", ((FakeFriends)module2).identitySettings()));
                list.add(new SettingPresentation.Group("Behavior", ((FakeFriends)module2).behaviorSettings()));
            }
            if (module instanceof FakeGirlfriend) {
                module2 = (FakeGirlfriend)module;
                list.add(new SettingPresentation.Group("Identity", ((FakeGirlfriend)module2).identitySettings()));
                list.add(new SettingPresentation.Group("Hugs", ((FakeGirlfriend)module2).hugSettings()));
                list.add(new SettingPresentation.Group("Extras", ((FakeGirlfriend)module2).extraSettings()));
            }
        }

        @Override
        public ClickGuiModulePages.Page page(Module module) {
            if (module instanceof Mimic) {
                Mimic blacklist = (Mimic)module;
                return new BlacklistPage(blacklist);
            }
            return null;
        }
    };
    private static final List<ClickGuiModulePages> h = List.of(y, r, b, n, Z, T);
    static final ClickGuiClientPages INSTANCE = new ClickGuiClientPages();

    private ClickGuiClientPages() {
    }

    @Override
    public boolean clientTool(Module module) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            if (!clickGuiModulePages.clientTool(module)) continue;
            return true;
        }
        return false;
    }

    @Override
    public boolean donutRig(Module module) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            if (!clickGuiModulePages.donutRig(module)) continue;
            return true;
        }
        return false;
    }

    @Override
    public boolean companion(Module module) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            if (!clickGuiModulePages.companion(module)) continue;
            return true;
        }
        return false;
    }

    @Override
    public String section(Module module) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            String string = clickGuiModulePages.section(module);
            if (string.isEmpty()) continue;
            return string;
        }
        return "";
    }

    @Override
    public void groups(Module module, List<SettingPresentation.Group> list, Set<Setting<?>> set) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            clickGuiModulePages.groups(module, list, set);
        }
    }

    @Override
    public List<SettingPresentation.Group> trailingGroups(Module module) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            List<SettingPresentation.Group> list = clickGuiModulePages.trailingGroups(module);
            if (list.isEmpty()) continue;
            return list;
        }
        return List.of();
    }

    @Override
    public boolean widePage(Module module) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            if (!clickGuiModulePages.widePage(module)) continue;
            return true;
        }
        return false;
    }

    @Override
    public boolean standingPicture(Component component) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            if (!clickGuiModulePages.standingPicture(component)) continue;
            return true;
        }
        return false;
    }

    @Override
    public void placePicture(Component component, int n, int n2, int n3, int n4) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            if (!clickGuiModulePages.standingPicture(component)) continue;
            clickGuiModulePages.placePicture(component, n, n2, n3, n4);
            return;
        }
    }

    @Override
    public ClickGuiModulePages.Page page(Module module) {
        for (ClickGuiModulePages clickGuiModulePages : h) {
            ClickGuiModulePages.Page page = clickGuiModulePages.page(module);
            if (page == null) continue;
            return page;
        }
        return null;
    }

    private static final class BlacklistPage
    implements ClickGuiModulePages.Page {
        private final Mimic u;
        private String w = "";
        private Button G;

        BlacklistPage(Mimic blacklist) {
            this.u = blacklist;
        }

        @Override
        public void afterSettings(ClickGuiModulePages.Inspector inspector) {
            TextField textField = new TextField("Minecraft username", string -> {
                this.w = string;
            }, 16);
            textField.value = this.w;
            inspector.add(textField);
            this.G = new Button("Start playing", () -> {
                if (!this.w.trim().matches("[A-Za-z0-9_]{1,16}")) {
                    this.u.report("Enter a Minecraft username");
                    return;
                }
                this.u.setEnabled(true);
                this.u.importUser(this.w.trim());
            });
            inspector.add(this.G);
        }

        @Override
        public void tick() {
            if (this.G != null) {
                this.G.enabled = !this.u.importing();
                this.G.label = this.G.enabled ? "Start playing" : "Starting...";
            }
        }
    }

    private static final class SpawnerPage
    implements ClickGuiModulePages.Page {
        private final FakeSpawner q;

        SpawnerPage(FakeSpawner fakeSpawner) {
            this.q = fakeSpawner;
        }

        @Override
        public void reset() {
            this.q.resetLocalControls();
        }
    }

    private static final class CasinoPage
    implements ClickGuiModulePages.Page {
        private final CasinoGameModule L;
        private final Map<Button, CasinoGameModule.SetupAction> b = new IdentityHashMap<Button, CasinoGameModule.SetupAction>();

        CasinoPage(CasinoGameModule casinoGameModule) {
            this.L = casinoGameModule;
        }

        @Override
        public void beforeSettings(ClickGuiModulePages.Inspector inspector) {
            this.b.clear();
            inspector.add(new SectionHeading("Setup"));
            inspector.text(this.L::setupSummary);
            inspector.text(this.L::setupHint);
            for (CasinoGameModule.SetupAction setupAction : this.L.setupActions()) {
                Button button = inspector.command(setupAction.currentLabel(), setupAction.run());
                this.b.put(button, setupAction);
            }
        }

        @Override
        public void tick() {
            this.b.forEach((button, setupAction) -> {
                button.label = setupAction.currentLabel();
            });
        }
    }

    private static final class PayPage
    implements ClickGuiModulePages.Page {
        private final FakePay U;
        private String r = "";
        private String a = "";

        PayPage(FakePay fakePay) {
            this.U = fakePay;
        }

        @Override
        public void select() {
            this.r = this.U.balanceInput();
            this.a = "";
        }

        @Override
        public boolean setting(ClickGuiModulePages.Inspector inspector, Setting<?> setting) {
            if (setting == this.U.balanceSetting()) {
                inspector.add(new SectionHeading("Fake balance"));
                TextField textField = new TextField("Amount, e.g. 10T, 1B or 61.4", string -> {
                    this.r = string;
                    this.a = "";
                }, 40);
                textField.value = this.r;
                Runnable runnable = () -> {
                    String string = this.U.submitBalance(this.r);
                    this.a = string.isEmpty() ? "Balance submitted" : string;
                };
                textField.onSubmit(runnable);
                inspector.add(textField);
                inspector.command("Submit", runnable);
                inspector.text(() -> this.U.balanceStatus() + (String)(this.a.isEmpty() ? "" : "\n" + this.a));
                return true;
            }
            return false;
        }

        @Override
        public void reset() {
            this.r = this.U.balanceInput();
            this.a = "";
        }
    }

    private static final class OrderPage
    implements ClickGuiModulePages.Page {
        private final OrderDropper C;
        private String O = "";

        OrderPage(OrderDropper orderDropper) {
            this.C = orderDropper;
        }

        @Override
        public void select() {
            this.O = "";
        }

        @Override
        public void beforeSettings(ClickGuiModulePages.Inspector inspector) {
            inspector.text(this.C::selectionSummary);
            inspector.command("Use held item", () -> {
                try {
                    this.C.useHeldItem();
                    this.O = "Order item set from your hand.";
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    this.O = illegalArgumentException.getMessage();
                }
            });
            inspector.text(() -> "Hold the Select Shulker Key and sweep over boxes to select them; start on a selected box to remove. Or use Select shulkers: right-click adds, left-click removes, sneak-click covers an area, Esc finishes.");
            inspector.command("Select shulkers", () -> {
                try {
                    this.C.startSelecting();
                    this.O = "";
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    this.O = illegalArgumentException.getMessage();
                }
            });
            inspector.command("Clear selected shulkers", () -> {
                try {
                    this.C.clearShulkers();
                    this.O = "Shulker selection cleared.";
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    this.O = illegalArgumentException.getMessage();
                }
            });
            inspector.command("Rescan selected shulkers", () -> {
                try {
                    this.C.rescanShulkers();
                    this.O = "Shulkers will be scanned when enabled. Run progress retained.";
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    this.O = illegalArgumentException.getMessage();
                }
            });
            inspector.command("Reset run progress", () -> {
                try {
                    this.C.resetProgress();
                    this.O = "Run progress reset. Shulker selection retained.";
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    this.O = illegalArgumentException.getMessage();
                }
            });
            inspector.text(() -> this.O);
        }
    }

    private static final class SellPage
    implements ClickGuiModulePages.Page {
        private final AutoSell s;
        private String r = "";

        SellPage(AutoSell autoSell) {
            this.s = autoSell;
        }

        @Override
        public void select() {
            this.r = "";
        }

        @Override
        public void beforeSettings(ClickGuiModulePages.Inspector inspector) {
            inspector.text(this.s::selectionSummary);
            inspector.command("Choose items to sell", () -> this.s.openItemPicker(inspector.screen(), false));
            inspector.command("Choose excluded items", () -> this.s.openItemPicker(inspector.screen(), true));
            inspector.command("Add held item to selection", () -> {
                try {
                    this.s.addHeldItem(false);
                    this.r = "Held item added.";
                }
                catch (IllegalArgumentException illegalArgumentException) {
                    this.r = illegalArgumentException.getMessage();
                }
            });
            inspector.text(() -> this.r);
        }
    }
}

