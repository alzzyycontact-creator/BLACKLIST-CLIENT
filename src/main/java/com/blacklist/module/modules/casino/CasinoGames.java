/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.donut.ArmorGameRigFactory
 *  com.blacklist.loader.features.donut.ArrowRigFactory
 *  com.blacklist.loader.features.donut.BaccaratRigFactory
 *  com.blacklist.loader.features.donut.BlackjackForceRigFactory
 *  com.blacklist.loader.features.donut.BlackjackRigFactory
 *  com.blacklist.loader.features.donut.EvenOddRigFactory
 *  com.blacklist.loader.features.donut.FiftyFiftyRigFactory
 *  com.blacklist.loader.features.donut.FishingRigFactory
 *  com.blacklist.loader.features.donut.FortyFiveTenRigFactory
 *  com.blacklist.loader.features.donut.HigherLowerRigFactory
 *  com.blacklist.loader.features.donut.HorseRaceRigFactory
 *  com.blacklist.loader.features.donut.MexicanJackRigFactory
 *  com.blacklist.loader.features.donut.PaperRigFactory
 *  com.blacklist.loader.features.donut.RouletteRigFactory
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.util.math.BlockPos
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.block.NoteBlock
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.component.type.MapIdComponent
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.module.modules.casino;

import com.blacklist.loader.ArmorGameRig;
import com.blacklist.loader.ArrowRig;
import com.blacklist.loader.BaccaratRig;
import com.blacklist.loader.BlackjackForceRig;
import com.blacklist.loader.BlackjackRig;
import com.blacklist.loader.CasinoGameRig;
import com.blacklist.loader.CasinoRig;
import com.blacklist.loader.EquipmentRig;
import com.blacklist.loader.EvenOddRig;
import com.blacklist.loader.FiftyFiftyRig;
import com.blacklist.loader.FishingRig;
import com.blacklist.loader.FortyFiveTenRig;
import com.blacklist.loader.HigherLowerRig;
import com.blacklist.loader.HorseRaceRig;
import com.blacklist.loader.MexicanJackRig;
import com.blacklist.loader.PaperRig;
import com.blacklist.loader.RouletteRig;
import com.blacklist.module.modules.casino.CasinoGameModule;
import com.blacklist.module.modules.casino.CasinoLogScreen;
import com.blacklist.module.modules.casino.CasinoPicker;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.StringSetting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.rig.RigMode;
import com.blacklist.rig.RigTable;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.hit.HitResult;
import net.minecraft.block.NoteBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.component.type.MapIdComponent;
import net.minecraft.component.DataComponentTypes;

public final class CasinoGames {
    private static final String[] g = new String[]{"Player", "Hand 2", "Hand 3", "Dealer"};
    private static final String[] o = new String[]{"", "Helmet", "Chestplate", "Leggings", "Boots"};

    private CasinoGames() {
    }

    private static String S(String string) {
        return string.isEmpty() ? string : string.substring(0, 1).toUpperCase(Locale.ROOT) + string.substring(1).toLowerCase(Locale.ROOT);
    }

    private static int M(String string) {
        return switch (string) {
            case "Hand 2" -> 1;
            case "Hand 3" -> 2;
            case "Dealer" -> -1;
            default -> 0;
        };
    }

    private static String I(int n) {
        return n < 0 ? "Dealer" : (n == 1 ? "Hand 2" : (n == 2 ? "Hand 3" : "Player"));
    }

    private static void c(BlackjackRig blackjackRig, List<String[]> list, int n) {
        int n2;
        for (n2 = 0; n2 < n; ++n2) {
            list.add(new String[]{n == 1 ? "Player" : "Hand " + (n2 + 1), blackjackRig.handText(n2)});
        }
        list.add(new String[]{"Dealer", blackjackRig.handText(-1)});
        n2 = blackjackRig.countTemplates();
        list.add(new String[]{"Cards learned", n2 == 0 ? "None, open the table once" : Integer.toString(n2)});
    }

    public static final class Fishing
    extends CasinoGameModule {
        @Override
        public String setupSummary() {
            FishingRig fishingRig = this.S();
            if (fishingRig == null) {
                return "Turn the game on to set it up";
            }
            int n = fishingRig.rodSlot();
            return n < 0 ? "No lure 3 rod in your inventory" : "Rig rod in inventory slot " + (n + 1);
        }

        public Fishing() {
            super("Fishing Game", "Secretly casts a Lure 3 rod from your inventory any time you use a rod", RigMode.OFF);
            this.action("Hide Rod Bind", "Hide or show the rig rod in your inventory display", this::f);
            this.setup("Hide or show rig rod", this::f, () -> {
                FishingRig fishingRig = this.S();
                return fishingRig != null && fishingRig.rodHidden() ? "Rig rod hidden: press to show" : "Hide rig rod";
            });
            this.setup("Open game log", CasinoLogScreen::openFromMenu);
            this.logBind();
            this.panicBind();
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<FishingRig> supplier, Supplier<FishingRig> supplier2) {
            Fishing.bindStreamed(Fishing.class, supplier, supplier2);
        }

        private FishingRig S() {
            return (FishingRig)this.game();
        }

        private void f() {
            FishingRig fishingRig = this.S();
            if (fishingRig == null) {
                Fishing.say("Turn the game on to set it up");
                return;
            }
            fishingRig.toggleRodHidden();
            Fishing.say("Fishing Game: rod " + (fishingRig.rodHidden() ? "hidden" : "visible"));
        }

        @Override
        protected void start(CasinoRig casinoRig) {
            super.start(casinoRig);
            FishingRig fishingRig = this.S();
            if (fishingRig != null) {
                fishingRig.setRigOn(true);
            }
        }

        @Override
        protected void releaseExtra(CasinoRig casinoRig) {
            FishingRig fishingRig = (FishingRig)this.attachedGame();
            if (fishingRig != null) {
                fishingRig.setRigOn(false);
            }
        }

        @Override
        protected void applySettings() {
        }

        @Override
        public String getStatus() {
            FishingRig fishingRig = this.S();
            return fishingRig != null && fishingRig.rigOn() ? "Rig on" : "Rig paused";
        }

        @Override
        public String setupHint() {
            return "Keep a lure 3 rod anywhere in your inventory, then cast with any rod.";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            FishingRig fishingRig = this.S();
            int n = fishingRig.rodSlot();
            list.add(new String[]{"Rig", fishingRig.rigOn() ? "On" : "Paused"});
            list.add(new String[]{"Lure 3 rod", n < 0 ? "Not found" : "Slot " + (n + 1)});
            list.add(new String[]{"Rod display", fishingRig.rodHidden() ? "Hidden" : "Visible"});
        }
    }

    static abstract class EquipmentModule
    extends CasinoGameModule {
        private final boolean i;
        private final int z;
        private final ModeSetting Y;

        EquipmentModule(String string2, String string3, RigMode rigMode, boolean bl, int n, RigTable rigTable) {
            super(string2, string3, rigMode);
            this.i = bl;
            this.z = n;
            String[] stringArray = new String[n];
            for (int i = 0; i < n; ++i) {
                stringArray[i] = Integer.toString(i + 1);
            }
            this.Y = this.addSetting(new ModeSetting("Winner", "Which piece is shown as the winner", "1", stringArray){

                @Override
                public String getModeLabel(String string) {
                    return EquipmentModule.this.T(Integer.parseInt(string));
                }
            });
            this.action("Side Bind", "Advance to the next winner", this::U);
            this.assignBind("Dispenser Bind", rigTable);
            this.tableSetup("Select table", rigTable);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.commonSetup();
            this.Y.onChange(string -> this.applySettings());
        }

        private EquipmentRig n() {
            return (EquipmentRig)this.game();
        }

        private String T(int n) {
            String string;
            if (this.i) {
                EquipmentRig equipmentRig = MinecraftClient.getInstance() == null || MinecraftClient.getInstance().world == null ? null : this.n();
                string = equipmentRig == null ? "" : equipmentRig.choiceName(n);
            } else {
                String string2 = string = n >= 1 && n < o.length ? o[n] : "";
            }
            return string == null || string.isBlank() ? (this.i ? "Horse " + n : Integer.toString(n)) : string;
        }

        private void U() {
            this.Y.setValue(Integer.toString(Integer.parseInt((String)this.Y.getValue()) % this.z + 1));
            EquipmentModule.say(this.getName() + " winner: " + this.Y.getModeLabel((String)this.Y.getValue()));
        }

        @Override
        protected void applySettings() {
            EquipmentRig equipmentRig = this.n();
            if (!this.isEnabled() || equipmentRig == null) {
                return;
            }
            equipmentRig.choose(Integer.parseInt((String)this.Y.getValue()));
        }

        @Override
        protected String targetName() {
            return "Winner";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            list.add(new String[]{"Table", this.n().status()});
        }
    }

    public static final class ArmorGame
    extends EquipmentModule {
        public ArmorGame() {
            super("Armor Game", "Makes the armor piece you pick look like the winner", RigMode.ARMOR_GAME, false, 4, RigTable.ARMOR_GAME);
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<ArmorGameRig> supplier, Supplier<ArmorGameRig> supplier2) {
            ArmorGame.bindStreamed(ArmorGame.class, supplier, supplier2);
        }
    }

    public static final class HorseRacing
    extends EquipmentModule {
        public HorseRacing() {
            super("Horse Racing", "Makes the horse armor you pick look like the winner", RigMode.HORSE_RACING, true, 3, RigTable.HORSE_RACING);
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<HorseRaceRig> supplier, Supplier<HorseRaceRig> supplier2) {
            HorseRacing.bindStreamed(HorseRacing.class, supplier, supplier2);
        }
    }

    public static final class ArrowGameModule
    extends CasinoGameModule {
        private final ModeSetting M = this.addSetting(new ModeSetting("Target", "Whether the shot is shown as a win or a loss", "Win", "Win", "Lose"));

        @Override
        public String setupSummary() {
            ArrowRig arrowRig = this.W();
            if (arrowRig == null) {
                return super.setupSummary();
            }
            return super.setupSummary() + "\nX map: " + (arrowRig.hasXMap() ? "selected" : "none");
        }

        public ArrowGameModule() {
            super("Arrow Game", "Makes the arrow dispenser and item frames show a win or a loss. Only on your screen", RigMode.ARROW);
            this.action("Side Bind", "Switch between win and lose", this::t);
            this.action("Note Block Bind", "Look at a note block and press to bind it as the fake press trigger", this::K);
            this.action("X Map Bind", "Hold the filled map used as the X mark and press to store it", () -> {
                ArrowRig arrowRig = this.W();
                if (arrowRig == null) {
                    ArrowGameModule.say("Turn the game on to set it up");
                    return;
                }
                arrowRig.storeHeldXMap();
                ArrowGameModule.say("Arrow Game: X map stored");
            });
            this.action("Clear X Map Bind", "Forget the stored X map", this::N);
            this.assignBind("Dispenser Bind", RigTable.ARROW);
            this.tableSetup("Select table", RigTable.ARROW);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.itemSetup("Select X map", "filled map used as the X mark", itemStack -> itemStack.isOf(Items.FILLED_MAP) && itemStack.get(DataComponentTypes.MAP_ID) != null, "Pick a filled map", itemStack -> {
                ArrowRig arrowRig = this.W();
                if (arrowRig == null) {
                    return "Turn the game on to set it up";
                }
                int n = ((MapIdComponent)itemStack.get(DataComponentTypes.MAP_ID)).id();
                arrowRig.setXMapId(n);
                return "Arrow Game X map: map #" + n;
            }, () -> {
                ArrowRig arrowRig = this.W();
                return arrowRig != null && arrowRig.hasXMap() ? "" : null;
            });
            this.setup("Select note block", () -> CasinoPicker.pickBlock("Right-click the note block that fires the shot (Esc cancels)", blockState -> blockState.getBlock() instanceof NoteBlock, "That is not a note block", blockPos -> {
                ArrowRig arrowRig = this.W();
                if (arrowRig == null) {
                    return "Turn the game on to set it up";
                }
                arrowRig.bindNoteBlock((BlockPos)blockPos);
                return "Arrow Game note block selected";
            }), () -> {
                int n;
                ArrowRig arrowRig = this.W();
                int n2 = n = arrowRig == null ? 0 : arrowRig.noteBlockCount();
                return n == 0 ? "Select note block" : (n == 1 ? "Note block selected" : n + " note blocks selected");
            });
            this.setup("Clear X map", this::N, () -> {
                ArrowRig arrowRig = this.W();
                return arrowRig != null && arrowRig.hasXMap() ? "Clear X map" : "No X map to clear";
            });
            this.commonSetup();
            this.M.onChange(string -> this.applySettings());
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<ArrowRig> supplier, Supplier<ArrowRig> supplier2) {
            ArrowGameModule.bindStreamed(ArrowGameModule.class, supplier, supplier2);
        }

        private ArrowRig W() {
            return (ArrowRig)this.game();
        }

        private void N() {
            ArrowRig arrowRig = this.W();
            if (arrowRig == null) {
                ArrowGameModule.say("Turn the game on to set it up");
                return;
            }
            arrowRig.clearXMap();
            ArrowGameModule.say("Arrow Game: X map cleared");
        }

        private void K() {
            BlockHitResult blockHitResult;
            HitResult hitResult;
            MinecraftClient minecraftClient = MinecraftClient.getInstance();
            ArrowRig arrowRig = this.W();
            if (arrowRig == null) {
                ArrowGameModule.say("Turn the game on to set it up");
            } else if (minecraftClient.world != null && (hitResult = minecraftClient.crosshairTarget) instanceof BlockHitResult && (blockHitResult = (BlockHitResult)hitResult).getType() == HitResult.Type.BLOCK && minecraftClient.world.getBlockState(blockHitResult.getBlockPos()).getBlock() instanceof NoteBlock) {
                arrowRig.bindNoteBlock(blockHitResult.getBlockPos());
                ArrowGameModule.say("Arrow Game: note block bound");
            } else {
                ArrowGameModule.say("Look at a note block first");
            }
        }

        private void t() {
            this.M.setValue(this.M.is("Win") ? "Lose" : "Win");
            ArrowGameModule.say("Arrow Game: " + (String)this.M.getValue());
        }

        @Override
        protected void applySettings() {
            ArrowRig arrowRig = this.W();
            if (this.isEnabled() && arrowRig != null) {
                arrowRig.setTarget(((String)this.M.getValue()).toLowerCase(Locale.ROOT));
            }
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            ArrowRig arrowRig = this.W();
            int n = arrowRig.noteBlockCount();
            list.add(new String[]{"Note block", n == 0 ? "Not selected" : (n == 1 ? "Selected" : n + " selected")});
            list.add(new String[]{"X map", arrowRig.hasXMap() ? "Selected" : "Not selected"});
        }
    }

    public static final class RussianRouletteGame
    extends CasinoGameModule {
        @Override
        public String setupSummary() {
            RouletteRig rouletteRig = this.o();
            if (rouletteRig == null) {
                return super.setupSummary();
            }
            return super.setupSummary() + "\nNormal: " + RussianRouletteGame.itemName(rouletteRig.normalItem()) + ", trigger: " + RussianRouletteGame.itemName(rouletteRig.triggerItem()) + (rouletteRig.armed() ? " (armed)" : "");
        }

        private void N() {
            RouletteRig rouletteRig = this.o();
            if (rouletteRig == null) {
                RussianRouletteGame.say("Turn the game on to set it up");
                return;
            }
            boolean bl = rouletteRig.toggleArm();
            RussianRouletteGame.say("Russian Roulette: " + (bl ? "armed, the next pull shows the trigger item" : "disarmed"));
        }

        @Override
        protected String targetName() {
            return "Next pull";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            RouletteRig rouletteRig = this.o();
            list.add(new String[]{"Normal item", RussianRouletteGame.itemName(rouletteRig.normalItem())});
            list.add(new String[]{"Trigger item", RussianRouletteGame.itemName(rouletteRig.triggerItem())});
        }

        public RussianRouletteGame() {
            super("Russian Roulette", "Shows the trigger item instead of the normal one when armed. Only on your screen", RigMode.RUSSIAN);
            this.action("Arm Bind", "Arm or disarm the trigger item", this::N);
            this.action("From Hand Bind", "Store your hand item as the trigger item when armed, else the normal item", () -> {
                CasinoRig casinoRig = this.rig();
                RussianRouletteGame.say(casinoRig == null ? "Turn the game on to set it up" : casinoRig.fromHand(RigMode.RUSSIAN));
            });
            this.assignBind("Dispenser Bind", RigTable.RUSSIAN);
            this.tableSetup("Select table", RigTable.RUSSIAN);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.itemSetup("Select normal item", "normal item", itemStack -> true, "Pick an item", itemStack -> {
                RouletteRig rouletteRig = this.o();
                if (rouletteRig == null) {
                    return "Turn the game on to set it up";
                }
                rouletteRig.setNormalItem(itemStack.getItem());
                rouletteRig.engine().save();
                return "Russian Roulette normal item: " + itemStack.getName().getString();
            }, () -> {
                RouletteRig rouletteRig = this.o();
                return rouletteRig == null ? null : RussianRouletteGame.itemName(rouletteRig.normalItem());
            });
            this.itemSetup("Select trigger item", "trigger item", itemStack -> true, "Pick an item", itemStack -> {
                RouletteRig rouletteRig = this.o();
                if (rouletteRig == null) {
                    return "Turn the game on to set it up";
                }
                rouletteRig.setTriggerItem(itemStack.getItem());
                rouletteRig.engine().save();
                return "Russian Roulette trigger item: " + itemStack.getName().getString();
            }, () -> {
                RouletteRig rouletteRig = this.o();
                return rouletteRig == null ? null : RussianRouletteGame.itemName(rouletteRig.triggerItem());
            });
            this.setup("Arm or disarm", () -> {
                if (this.isEnabled()) {
                    this.N();
                } else {
                    RussianRouletteGame.say("Enable Russian Roulette first");
                }
            }, () -> {
                RouletteRig rouletteRig = this.o();
                return rouletteRig != null && rouletteRig.armed() ? "Armed: press to disarm" : "Arm trigger";
            });
            this.commonSetup();
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<RouletteRig> supplier, Supplier<RouletteRig> supplier2) {
            RussianRouletteGame.bindStreamed(RussianRouletteGame.class, supplier, supplier2);
        }

        private RouletteRig o() {
            return (RouletteRig)this.game();
        }

        @Override
        protected void applySettings() {
        }
    }

    public static final class MexicanJackGame
    extends CasinoGameModule {
        private final ModeSetting o = this.addSetting(new ModeSetting(this, "Target", "Who takes the next cards after the first two. Player draws are counted; dealer draws are prepared to reach at least the player's total without going over 9", "Player", new String[]{"Player", "Dealer"}){

            @Override
            public String getModeLabel(String string) {
                return string.equals("Player") ? "Player (count)" : "Dealer (prepared)";
            }
        });

        public MexicanJackGame() {
            super("Mexican Jack", "Counts both hands and sets up the dealer's draws", RigMode.MEXICAN_JACK);
            this.o.label("Drawing");
            this.action("Side Bind", "Switch between player and dealer drawing", this::d);
            this.assignBind("Dispenser Bind", RigTable.MEXICAN_JACK);
            this.tableSetup("Select table", RigTable.MEXICAN_JACK);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.commonSetup();
            this.o.onChange(string -> this.applySettings());
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<MexicanJackRig> supplier, Supplier<MexicanJackRig> supplier2) {
            MexicanJackGame.bindStreamed(MexicanJackGame.class, supplier, supplier2);
        }

        private MexicanJackRig q() {
            return (MexicanJackRig)this.game();
        }

        private void d() {
            this.o.setValue(this.o.is("Player") ? "Dealer" : "Player");
            MexicanJackGame.say("Mexican Jack: " + this.o.getModeLabel((String)this.o.getValue()));
        }

        @Override
        protected void applySettings() {
            MexicanJackRig mexicanJackRig = this.q();
            if (this.isEnabled() && mexicanJackRig != null) {
                mexicanJackRig.setTarget(((String)this.o.getValue()).toLowerCase(Locale.ROOT));
            }
        }

        @Override
        protected String targetName() {
            return "Drawing";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            MexicanJackRig mexicanJackRig = this.q();
            list.add(new String[]{"Player", mexicanJackRig.playerLabel()});
            list.add(new String[]{"Dealer", mexicanJackRig.dealerLabel()});
            int n = mexicanJackRig.next();
            list.add(new String[]{"Next card", n < 1 ? "none" : Integer.toString(n)});
            int n2 = mexicanJackRig.countTemplates();
            list.add(new String[]{"Cards learned", n2 == 0 ? "None, open the table once" : Integer.toString(n2)});
        }
    }

    public static final class BaccaratGame
    extends CasinoGameModule {
        private final ModeSetting H = this.addSetting(new ModeSetting(this, "Target", "Which hand the automatic plan makes win. Off leaves the draws alone unless you queue a preset", "Player", new String[]{"Player", "Banker", "Off"}){

            @Override
            public String getModeLabel(String string) {
                return string.equals("Off") ? "Off (presets only)" : string;
            }
        });
        private final StringSetting[] L = new StringSetting[5];
        private final KeybindSetting[] n = new KeybindSetting[5];

        public BaccaratGame() {
            super("Baccarat", "Counts the hands and lines up card values for the next draws", RigMode.BACCARAT);
            this.action("Side Bind", "Switch between player and banker", this::B);
            this.assignBind("Player Dispenser Bind", RigTable.BACCARAT_PLAYER);
            this.tableSetup("Select player table", RigTable.BACCARAT_PLAYER);
            this.assignBind("Banker Dispenser Bind", RigTable.BACCARAT_BANKER);
            this.tableSetup("Select banker table", RigTable.BACCARAT_BANKER);
            this.removeBind();
            for (int i = 0; i < 5; ++i) {
                int n = i;
                this.L[i] = this.addSetting(new StringSetting("Preset " + (i + 1), "Up to three card values 1 to 9 separated by spaces, queued by the preset bind", ""));
                this.L[i].onChange(string -> this.applySettings());
                this.n[i] = this.action("Preset " + (i + 1) + " Bind", "Queue the values in Preset " + (i + 1), () -> this.s(n));
            }
            this.logBind();
            this.panicBind();
            this.commonSetup();
            this.H.onChange(string -> this.applySettings());
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<BaccaratRig> supplier, Supplier<BaccaratRig> supplier2) {
            BaccaratGame.bindStreamed(BaccaratGame.class, supplier, supplier2);
        }

        private BaccaratRig v() {
            return (BaccaratRig)this.game();
        }

        private static int[] E(String string) {
            int[] nArray = new int[3];
            int n = 0;
            if (string != null) {
                for (String string2 : string.trim().split("[\\s,]+")) {
                    if (n == nArray.length) break;
                    if (!string2.matches("[1-9]")) continue;
                    nArray[n++] = Integer.parseInt(string2);
                }
            }
            return Arrays.copyOf(nArray, n);
        }

        private void s(int n) {
            int[] nArray = BaccaratGame.E((String)this.L[n].getValue());
            if (nArray.length == 0) {
                BaccaratGame.say("Baccarat preset " + (n + 1) + " is empty");
                return;
            }
            BaccaratRig baccaratRig = this.v();
            if (baccaratRig == null) {
                BaccaratGame.say("Turn the game on to set it up");
                return;
            }
            if (baccaratRig.swapBusy()) {
                BaccaratGame.say("Baccarat preset " + (n + 1) + " not queued: a card is being swapped, press it again after this draw");
                return;
            }
            if (baccaratRig.queuePreset(n, nArray)) {
                BaccaratGame.say("Baccarat preset " + (n + 1) + " queued for the next draws: " + BaccaratGame.p(nArray));
            } else {
                BaccaratGame.say("Baccarat preset " + (n + 1) + " not queued: open a Baccarat table once so the cards are learned");
            }
        }

        private static String p(int[] nArray) {
            StringBuilder stringBuilder = new StringBuilder();
            for (int n : nArray) {
                stringBuilder.append(stringBuilder.isEmpty() ? "" : " ").append(n);
            }
            return stringBuilder.toString();
        }

        private static boolean I(String string) {
            if (string == null || string.isBlank()) {
                return true;
            }
            String[] stringArray = string.trim().split("[\\s,]+");
            if (stringArray.length > 3) {
                return false;
            }
            for (String string2 : stringArray) {
                if (string2.matches("[1-9]")) continue;
                return false;
            }
            return true;
        }

        @Override
        public String setupSummary() {
            StringBuilder stringBuilder = new StringBuilder(super.setupSummary());
            for (int i = 0; i < 5; ++i) {
                String string = (String)this.L[i].getValue();
                if (string == null || string.isBlank()) continue;
                int[] nArray = BaccaratGame.E(string);
                stringBuilder.append("\nPreset ").append(i + 1).append(": ").append(nArray.length == 0 ? "no valid values" : BaccaratGame.p(nArray)).append(BaccaratGame.I(string) ? "" : " (only values 1 to 9, at most three, are used)");
            }
            return stringBuilder.toString();
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            String[] stringArray;
            BaccaratRig baccaratRig = this.v();
            boolean bl = baccaratRig.dealtCards() > 0;
            list.add(new String[]{"Player", bl ? Integer.toString(baccaratRig.playerTotal()) : "-"});
            list.add(new String[]{"Banker", bl ? Integer.toString(baccaratRig.bankerTotal()) : "-"});
            String string = baccaratRig.presetText();
            if (string.isEmpty()) {
                String[] stringArray2 = new String[2];
                stringArray2[0] = "Next card";
                stringArray = stringArray2;
                stringArray2[1] = baccaratRig.pendingLabel();
            } else {
                String[] stringArray3 = new String[2];
                stringArray3[0] = "Preset queue";
                stringArray = stringArray3;
                stringArray3[1] = string;
            }
            list.add(stringArray);
            int n = baccaratRig.countTemplates();
            list.add(new String[]{"Cards learned", n == 0 ? "None, open a table once" : Integer.toString(n)});
        }

        private void B() {
            this.H.setValue(this.H.is("Player") ? "Banker" : "Player");
            BaccaratGame.say("Baccarat: " + (String)this.H.getValue());
        }

        @Override
        protected void applySettings() {
            BaccaratRig baccaratRig = this.v();
            if (!this.isEnabled() || baccaratRig == null) {
                return;
            }
            baccaratRig.setTarget(((String)this.H.getValue()).toLowerCase(Locale.ROOT));
            int[] nArray = new int[15];
            Arrays.fill(nArray, -1);
            for (int i = 0; i < 5; ++i) {
                int[] nArray2 = BaccaratGame.E((String)this.L[i].getValue());
                System.arraycopy(nArray2, 0, nArray, i * 3, nArray2.length);
            }
            baccaratRig.setPresetValues(nArray);
        }
    }

    public static final class HigherOrLower
    extends CasinoGameModule {
        private final ModeSetting u = this.addSetting(new ModeSetting("Target", "Whether the next card is made to read higher or lower", "Higher", "Higher", "Lower"));

        public HigherOrLower() {
            super("Higher or Lower", "Sets up the next card to be higher or lower than the reference card", RigMode.HIGHER_LOWER);
            this.action("Side Bind", "Switch between higher and lower", this::H);
            this.assignBind("Dispenser Bind", RigTable.HIGHER_LOWER);
            this.tableSetup("Select table", RigTable.HIGHER_LOWER);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.commonSetup();
            this.u.onChange(string -> this.applySettings());
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<HigherLowerRig> supplier, Supplier<HigherLowerRig> supplier2) {
            HigherOrLower.bindStreamed(HigherOrLower.class, supplier, supplier2);
        }

        private HigherLowerRig L() {
            return (HigherLowerRig)this.game();
        }

        private void H() {
            this.u.setValue(this.u.is("Higher") ? "Lower" : "Higher");
            HigherOrLower.say("Higher or Lower: " + (String)this.u.getValue());
        }

        @Override
        protected void applySettings() {
            HigherLowerRig higherLowerRig = this.L();
            if (this.isEnabled() && higherLowerRig != null) {
                higherLowerRig.setTarget(((String)this.u.getValue()).toLowerCase(Locale.ROOT));
            }
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            HigherLowerRig higherLowerRig = this.L();
            int n = higherLowerRig.referenceValue();
            list.add(new String[]{"Shown card", n < 1 ? "-" : Integer.toString(n)});
            list.add(new String[]{"Next card", higherLowerRig.pendingLabel()});
            int n2 = higherLowerRig.countTemplates();
            list.add(new String[]{"Cards learned", n2 == 0 ? "None, open the table once" : Integer.toString(n2)});
        }
    }

    public static final class EvenOrOdd
    extends CasinoGameModule {
        private final ModeSetting z = this.addSetting(new ModeSetting("Parity", "Which parity is shown as the result", "Odd", "Odd", "Even"));

        public EvenOrOdd() {
            super("Even or Odd", "Swaps the dealt map card for an even or odd one, whichever you picked", RigMode.ODD_EVEN);
            this.action("Side Bind", "Switch between odd and even", this::c);
            this.assignBind("Dispenser Bind", RigTable.ODD_EVEN);
            this.tableSetup("Select table", RigTable.ODD_EVEN);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.commonSetup();
            this.z.onChange(string -> this.applySettings());
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<EvenOddRig> supplier, Supplier<EvenOddRig> supplier2) {
            EvenOrOdd.bindStreamed(EvenOrOdd.class, supplier, supplier2);
        }

        private EvenOddRig x() {
            return (EvenOddRig)this.game();
        }

        private void c() {
            this.z.setValue(this.z.is("Odd") ? "Even" : "Odd");
            EvenOrOdd.say("Even or Odd: " + (String)this.z.getValue());
        }

        @Override
        protected void applySettings() {
            EvenOddRig evenOddRig = this.x();
            if (!this.isEnabled() || evenOddRig == null) {
                return;
            }
            evenOddRig.setParity(this.z.is("Even"));
            evenOddRig.engine().save();
        }

        @Override
        protected String targetName() {
            return "Result";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            EvenOddRig evenOddRig = this.x();
            list.add(new String[]{"Next card", evenOddRig.pendingLabel()});
            int n = evenOddRig.countTemplates();
            list.add(new String[]{"Cards learned", n == 0 ? "None, open the table once" : Integer.toString(n)});
        }
    }

    public static final class BlackjackForceOnlyGame
    extends CasinoGameModule {
        private final NumberSetting R = this.addSetting(new NumberSetting("Hands", "Number of player hands at the table", 1.0, 1.0, 3.0, 1.0));
        private final ModeSetting O = this.addSetting(new ModeSetting("Draw For", "Auto prepares the player's safe draws at 12 to 16, then the dealer's losing draw once the player stands at 17. Player or Dealer keeps one side", "Auto", "Auto", "Player", "Dealer"));

        public BlackjackForceOnlyGame() {
            super("Blackjack Force Only", "Sets up the dispenser for the draw you want, but the server still decides what drops", RigMode.BLACKJACK_FO);
            this.action("Side Bind", "Cycle Auto, Player and Dealer", this::c, true);
            this.action("Import Hotbar Bind", "Read the card map templates from your hotbar", this::L);
            this.assignBind("Dispenser Bind", RigTable.BLACKJACK_FO);
            this.tableSetup("Select table", RigTable.BLACKJACK_FO);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.setup("Import hotbar cards", this::L, () -> {
                BlackjackForceRig blackjackForceRig = this.h();
                return blackjackForceRig != null && blackjackForceRig.hasImportedTemplates() ? "Hotbar cards imported" : "Import hotbar cards";
            });
            this.commonSetup();
            this.O.onChange(string -> this.applySettings());
            this.R.onChange(d -> this.applySettings());
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<BlackjackForceRig> supplier, Supplier<BlackjackForceRig> supplier2) {
            BlackjackForceOnlyGame.bindStreamed(BlackjackForceOnlyGame.class, supplier, supplier2);
        }

        private BlackjackForceRig h() {
            return (BlackjackForceRig)this.game();
        }

        @Override
        protected String targetName() {
            return "Drawing";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            BlackjackForceRig blackjackForceRig = this.h();
            CasinoGames.c(blackjackForceRig, list, (int)Math.round((Double)this.R.getValue()));
            list.add(new String[]{"Card values", blackjackForceRig.hasImportedTemplates() ? "From hotbar" : "From table slots"});
        }

        private void L() {
            BlackjackForceRig blackjackForceRig = this.h();
            if (blackjackForceRig == null) {
                BlackjackForceOnlyGame.say("Turn the game on to set it up");
                return;
            }
            String string = blackjackForceRig.importHotbar();
            BlackjackForceOnlyGame.say((String)(string == null ? "Blackjack Force Only: hotbar card maps imported" : "Hotbar import failed: " + string));
            if (string == null) {
                blackjackForceRig.engine().save();
            }
        }

        private void c() {
            this.O.cycle();
            BlackjackForceOnlyGame.say("Blackjack Force Only draws for: " + (String)this.O.getValue());
        }

        @Override
        protected void applySettings() {
            BlackjackForceRig blackjackForceRig = this.h();
            if (!this.isEnabled() || blackjackForceRig == null) {
                return;
            }
            blackjackForceRig.setHandCount((int)Math.round((Double)this.R.getValue()));
            blackjackForceRig.setForceOnlySide((String)this.O.getValue());
        }

        @Override
        public void onDisable() {
            super.onDisable();
            BlackjackForceRig blackjackForceRig = (BlackjackForceRig)this.attachedGame();
            if (blackjackForceRig != null) {
                blackjackForceRig.setForceOnlySide("auto");
            }
        }

        @Override
        protected boolean screenAllowsBinds(MinecraftClient minecraftClient) {
            BlackjackForceRig blackjackForceRig = this.h();
            return blackjackForceRig != null && blackjackForceRig.visibleScreen(minecraftClient);
        }
    }

    public static final class BlackjackGame
    extends CasinoGameModule {
        private final NumberSetting U = this.addSetting(new NumberSetting("Hands", "Number of player hands at the table", 1.0, 1.0, 3.0, 1.0));
        private final ModeSetting n = this.addSetting(new ModeSetting("Side", "Who takes the next cards. Player hands are counted; dealer draws are prepared to beat the best hand. Starts each round on the first hand", "Player", g){

            @Override
            public List<String> getVisibleModes() {
                int n = BlackjackGame.this.t();
                return Arrays.stream(g).filter(string -> string.equals("Dealer") || CasinoGames.M(string) < n).toList();
            }

            @Override
            public String getModeLabel(String string) {
                return string.equals("Player") && BlackjackGame.this.t() > 1 ? "Hand 1" : string;
            }
        });

        public BlackjackGame() {
            super("Blackjack", "Counts every hand and sets up the dealer's draws to beat the best player", RigMode.BLACKJACK);
            this.action("Side Bind", "Move to the next hand, then the dealer", this::D);
            this.assignBind("Dispenser Bind", RigTable.BLACKJACK);
            this.tableSetup("Select table", RigTable.BLACKJACK);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.commonSetup();
            this.n.onChange(string -> this.applySettings());
            this.U.onChange(d -> {
                if (CasinoGames.M((String)this.n.getValue()) >= this.t()) {
                    this.n.setValue("Player");
                }
                this.applySettings();
            });
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<BlackjackRig> supplier, Supplier<BlackjackRig> supplier2) {
            BlackjackGame.bindStreamed(BlackjackGame.class, supplier, supplier2);
        }

        private BlackjackRig F() {
            return (BlackjackRig)this.game();
        }

        private int t() {
            return (int)Math.round((Double)this.U.getValue());
        }

        private void D() {
            this.n.cycle();
            BlackjackGame.say("Blackjack: " + this.n.getModeLabel((String)this.n.getValue()) + " draws next");
        }

        @Override
        protected void applySettings() {
            BlackjackRig blackjackRig = this.F();
            if (!this.isEnabled() || blackjackRig == null) {
                return;
            }
            blackjackRig.setHandCount(this.t());
            blackjackRig.selectHand(CasinoGames.M((String)this.n.getValue()));
        }

        @Override
        protected void afterTick(MinecraftClient minecraftClient) {
            BlackjackRig blackjackRig = this.F();
            if (blackjackRig == null) {
                return;
            }
            String string = CasinoGames.I(blackjackRig.selectedHand());
            if (!this.n.is(string) && this.n.acceptsValue(string)) {
                this.n.setValue(string);
            }
        }

        @Override
        protected String targetName() {
            return "Drawing";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            BlackjackRig blackjackRig = this.F();
            CasinoGames.c(blackjackRig, list, this.t());
            list.add(new String[]{"Dealer plan", blackjackRig.planText()});
        }
    }

    public static final class FiftyFiftyGame
    extends CasinoGameModule {
        private final ModeSetting R = this.addSetting(new ModeSetting(this, "Winner", "Which of the two items is shown as the winner", "1", new String[]{"1", "2"}){

            @Override
            public String getModeLabel(String string) {
                return "1".equals(string) ? "First item" : "Second item";
            }
        });

        @Override
        public String getDisplayName() {
            return "50/50";
        }

        @Override
        public List<String> getSearchAliases() {
            return List.of("50/50", "fifty fifty");
        }

        public FiftyFiftyGame() {
            super("50-50", "Makes your pick look like the 50/50 winner without touching the real pull", RigMode.FIFTY_FIFTY);
            this.action("Side Bind", "Switch the winning item", this::o, true);
            this.assignBind("Dispenser Bind", RigTable.FIFTY_FIFTY);
            this.tableSetup("Select table", RigTable.FIFTY_FIFTY);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.commonSetup();
            this.R.onChange(string -> this.applySettings());
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<FiftyFiftyRig> supplier, Supplier<FiftyFiftyRig> supplier2) {
            FiftyFiftyGame.bindStreamed(FiftyFiftyGame.class, supplier, supplier2);
        }

        private FiftyFiftyRig V() {
            return (FiftyFiftyRig)this.game();
        }

        private void o() {
            this.R.setValue(this.R.is("1") ? "2" : "1");
            FiftyFiftyGame.say("50/50 winner: " + this.R.getModeLabel((String)this.R.getValue()));
        }

        @Override
        protected void applySettings() {
            FiftyFiftyRig fiftyFiftyRig = this.V();
            if (this.isEnabled() && fiftyFiftyRig != null) {
                fiftyFiftyRig.choose(Integer.parseInt((String)this.R.getValue()));
            }
        }

        @Override
        protected String targetName() {
            return "Winner";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            list.add(new String[]{"Table screen", this.V().connected() ? "Open" : "Closed"});
        }

        @Override
        protected boolean screenAllowsBinds(MinecraftClient minecraftClient) {
            FiftyFiftyRig fiftyFiftyRig = this.V();
            return fiftyFiftyRig != null && fiftyFiftyRig.connected();
        }
    }

    public static final class FortyFiveTenGame
    extends CasinoGameModule {
        private final ModeSetting G = this.addSetting(new ModeSetting("Winner", "Which item is shown as the winning one", "First", "First", "Second", "Middle"));
        private final StringSetting n = this.addSetting(new StringSetting("Slot Targets", "Nine digits, one per dispenser slot from top left: 1 first item, 2 second item, 3 middle item", "112132122").placeholder("112132122"));

        @Override
        public String setupSummary() {
            String string;
            String string2;
            FortyFiveTenRig fortyFiveTenRig = this.t();
            if (fortyFiveTenRig == null) {
                return super.setupSummary();
            }
            String string3 = string2 = this.n.getValue() == null ? "" : ((String)this.n.getValue()).trim();
            if (FortyFiveTenGame.o(string2)) {
                string = "Slot targets: " + string2.substring(0, 3) + " / " + string2.substring(3, 6) + " / " + string2.substring(6);
            } else {
                int[] nArray = fortyFiveTenRig.slotTargets();
                StringBuilder stringBuilder = new StringBuilder();
                for (int i = 0; i < 9; ++i) {
                    stringBuilder.append(i > 0 && i % 3 == 0 ? " / " : "").append(nArray[i]);
                }
                string = "Slot Targets needs exactly 9 digits, each 1, 2 or 3. Still using " + String.valueOf(stringBuilder);
            }
            return super.setupSummary() + "\nFirst: " + FortyFiveTenGame.itemName(fortyFiveTenRig.item(0)) + ", second: " + FortyFiveTenGame.itemName(fortyFiveTenRig.item(1)) + ", middle: " + FortyFiveTenGame.itemName(fortyFiveTenRig.item(2)) + "\n" + string;
        }

        @Override
        public String getDisplayName() {
            return "45/45/10";
        }

        @Override
        public List<String> getSearchAliases() {
            return List.of("45/45/10", "forty five");
        }

        private static boolean o(String string) {
            return string.matches("[123]{9}");
        }

        public FortyFiveTenGame() {
            super("45-45-10", "Makes the item you pick look like the winner on the 45/45/10 table. Only on your screen", RigMode.FORTY_FIVE_TEN);
            this.action("Side Bind", "Cycle first, second and middle winner", this::A);
            this.action("From Hand Bind", "Store the item in your hand as the item of the current Winner", () -> this.h());
            this.assignBind("Dispenser Bind", RigTable.FORTY_FIVE_TEN);
            this.tableSetup("Select table", RigTable.FORTY_FIVE_TEN);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.itemSetup("Select first item", "first (45%) item", itemStack -> true, "Pick an item", itemStack -> this.X(0, (ItemStack)itemStack, "first"), () -> this.u(0));
            this.itemSetup("Select second item", "second (45%) item", itemStack -> true, "Pick an item", itemStack -> this.X(1, (ItemStack)itemStack, "second"), () -> this.u(1));
            this.itemSetup("Select middle item", "middle (10%) item", itemStack -> true, "Pick an item", itemStack -> this.X(2, (ItemStack)itemStack, "middle"), () -> this.u(2));
            this.commonSetup();
            this.G.onChange(string -> this.applySettings());
            this.n.onChange(string -> this.applySettings());
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return null;
        }

        public static void useStreamedRig(Supplier<FortyFiveTenRig> supplier, Supplier<FortyFiveTenRig> supplier2) {
            FortyFiveTenGame.bindStreamed(FortyFiveTenGame.class, supplier, supplier2);
        }

        private FortyFiveTenRig t() {
            return (FortyFiveTenRig)this.game();
        }

        private String X(int n, ItemStack itemStack, String string) {
            FortyFiveTenRig fortyFiveTenRig = this.t();
            if (fortyFiveTenRig == null) {
                return "Turn the game on to set it up";
            }
            fortyFiveTenRig.setItem(n, itemStack.getItem());
            fortyFiveTenRig.engine().save();
            return "45/45/10 " + string + " item: " + itemStack.getName().getString();
        }

        private String u(int n) {
            FortyFiveTenRig fortyFiveTenRig = this.t();
            return fortyFiveTenRig == null ? null : FortyFiveTenGame.itemName(fortyFiveTenRig.item(n));
        }

        private void h() {
            CasinoRig casinoRig = this.rig();
            FortyFiveTenGame.say(casinoRig == null ? "Turn the game on to set it up" : casinoRig.fromHand(RigMode.FORTY_FIVE_TEN));
        }

        private void A() {
            this.G.setValue(this.G.is("First") ? "Second" : (this.G.is("Second") ? "Middle" : "First"));
            FortyFiveTenGame.say("45/45/10 winner: " + (String)this.G.getValue());
        }

        @Override
        protected void applySettings() {
            String string;
            FortyFiveTenRig fortyFiveTenRig = this.t();
            if (!this.isEnabled() || fortyFiveTenRig == null) {
                return;
            }
            fortyFiveTenRig.setWinner((String)this.G.getValue());
            String string2 = string = this.n.getValue() == null ? "" : ((String)this.n.getValue()).trim();
            if (FortyFiveTenGame.o(string)) {
                int[] nArray = new int[9];
                for (int i = 0; i < 9; ++i) {
                    nArray[i] = string.charAt(i) - 48;
                }
                fortyFiveTenRig.applySlotTargets(nArray);
            }
            fortyFiveTenRig.engine().save();
        }

        @Override
        protected String targetName() {
            return "Winner";
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            FortyFiveTenRig fortyFiveTenRig = this.t();
            list.add(new String[]{"Winner item", FortyFiveTenGame.itemName(fortyFiveTenRig.winnerItem())});
            if (!FortyFiveTenGame.o(this.n.getValue() == null ? "" : ((String)this.n.getValue()).trim())) {
                list.add(new String[]{"Slot Targets", "Invalid, see settings"});
            }
        }
    }

    public static final class Paper
    extends CasinoGameModule {
        private final ModeSetting m = this.addSetting(new ModeSetting(this, "Target", "Which table is shown drawing the higher item", "Host", new String[]{"Host", "Viewer"}){

            @Override
            public String getModeLabel(String string) {
                return string + " table";
            }
        });
        private final BooleanSetting A = this.addSetting(new BooleanSetting("Universal Items", "Items learned from either table are used for both. Turn off only if the two tables hold different items", true));

        public Paper() {
            super("Paper", "Makes the table you pick look like it drew the higher item. Only on your screen", RigMode.PAPER);
            this.m.label("Winner");
            this.A.label("Same items on both tables");
            this.action("Side Bind", "Switch the winner between the host and viewer table", this::h);
            this.assignBind("Host Dispenser Bind", RigTable.PAPER_HOST);
            this.tableSetup("Select host table", RigTable.PAPER_HOST);
            this.assignBind("Viewer Dispenser Bind", RigTable.PAPER_VIEWER);
            this.tableSetup("Select viewer table", RigTable.PAPER_VIEWER);
            this.removeBind();
            this.logBind();
            this.panicBind();
            this.commonSetup();
            this.m.onChange(string -> this.applySettings());
            this.A.onChange(bl -> {
                this.applySettings();
                if (this.isEnabled()) {
                    BlacklistLog.info("Rig", "Paper: Universal Items {}", bl != false ? "on" : "off");
                }
            });
        }

        @Override
        protected CasinoGameRig newLocalRig() {
            return Paper.ownEngine();
        }

        static CasinoGameRig ownEngine() {
            return null;
        }

        public static void useStreamedRig(Supplier<PaperRig> supplier, Supplier<PaperRig> supplier2) {
            Paper.bindStreamed(Paper.class, supplier, supplier2);
        }

        private PaperRig X() {
            return (PaperRig)this.game();
        }

        private void h() {
            this.m.setValue(this.m.is("Host") ? "Viewer" : "Host");
            Paper.say("Paper winner: " + this.m.getModeLabel((String)this.m.getValue()));
        }

        @Override
        public String setupSummary() {
            String string = super.setupSummary();
            PaperRig paperRig = this.X();
            if (Paper.getMc() == null || Paper.getMc().world == null || paperRig == null) {
                return string;
            }
            boolean bl = paperRig.engine().assignedCount(RigTable.PAPER_HOST) > 0;
            boolean bl2 = paperRig.engine().assignedCount(RigTable.PAPER_VIEWER) > 0;
            boolean bl3 = paperRig.hasLearnedItems(true);
            boolean bl4 = paperRig.hasLearnedItems(false);
            Object object = !bl && !bl2 ? "Next: select both tables" : (!bl ? "Next: select the host table" : (!bl2 ? "Next: select the viewer table" : ((Boolean)this.A.getValue() != false && !bl3 ? "Next: open either table once so its items are learned" : (!bl3 ? "Next: open the host table once so its items are learned" : (!bl4 ? "Next: open the viewer table once so its items are learned" : "Ready. " + this.m.getModeLabel((String)this.m.getValue()) + " wins on your screen")))));
            return string + "\n" + (String)object;
        }

        @Override
        public String setupHint() {
            return "Both tables are needed. Press a Select button, then right-click that dispenser. Only what you see changes; the server result does not.";
        }

        @Override
        protected String targetName() {
            return "Winner";
        }

        @Override
        protected void applySettings() {
            PaperRig paperRig = this.X();
            if (!this.isEnabled() || paperRig == null) {
                return;
            }
            if (paperRig.setUniversalItems((Boolean)this.A.getValue())) {
                paperRig.engine().save();
            }
            paperRig.setTarget(((String)this.m.getValue()).toLowerCase(Locale.ROOT));
        }

        @Override
        protected void addHudRows(List<String[]> list) {
            list.add(new String[]{"Items", (Boolean)this.A.getValue() != false ? "Same for both tables" : "Per table"});
        }
    }
}

