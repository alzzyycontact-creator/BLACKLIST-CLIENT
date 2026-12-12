/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.config.UiState
 *  com.blacklist.gui.HudOverlay
 *  com.blacklist.gui.HudOverlay$BotCard
 *  com.blacklist.gui.HudOverlay$Element
 *  com.blacklist.gui.HudOverlay$Rendered
 *  com.blacklist.gui.HudPlacement
 *  com.blacklist.gui.HudPlacement$Bounds
 *  com.blacklist.gui.HudRenderFeature
 *  com.blacklist.gui.HudServices
 *  com.blacklist.gui.KeystrokesHud
 *  com.blacklist.gui.BlacklistHud
 *  com.blacklist.gui.BlacklistHud$Panel
 *  com.blacklist.gui.BlacklistHudLoadout
 *  com.blacklist.gui.BlacklistHudLoadout$Card
 *  com.blacklist.gui.ModuleLabelCache
 *  com.blacklist.gui.ModuleLabelCache$Label
 *  com.blacklist.gui.ModuleListCard
 *  com.blacklist.gui.ModuleListCard$Layout
 *  com.blacklist.gui.ReferenceHud
 *  com.blacklist.gui.SpeedHistory
 *  com.blacklist.gui.UiServices
 *  com.blacklist.module.modules.render.HudModule
 *  com.blacklist.render.Animation
 *  com.blacklist.render.ColorUtil
 *  com.blacklist.render.FontManager
 *  com.blacklist.render.GlassUi
 *  com.blacklist.render.BlacklistLog
 *  com.blacklist.render.Render2D
 *  com.blacklist.render.RenderProfiler
 *  com.blacklist.render.Theme
 */
package com.blacklist.loader.features.hud;

import com.blacklist.config.UiState;
import com.blacklist.gui.HudOverlay;
import com.blacklist.gui.HudPlacement;
import com.blacklist.gui.HudRenderFeature;
import com.blacklist.gui.HudServices;
import com.blacklist.gui.KeystrokesHud;
import com.blacklist.gui.BlacklistHud;
import com.blacklist.gui.BlacklistHudLoadout;
import com.blacklist.gui.ModuleLabelCache;
import com.blacklist.gui.ModuleListCard;
import com.blacklist.gui.ReferenceHud;
import com.blacklist.gui.SpeedHistory;
import com.blacklist.gui.UiServices;
import com.blacklist.module.modules.render.HudModule;
import com.blacklist.render.Animation;
import com.blacklist.render.ColorUtil;
import com.blacklist.render.FontManager;
import com.blacklist.render.GlassUi;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.Render2D;
import com.blacklist.render.RenderProfiler;
import com.blacklist.render.Theme;
import java.lang.invoke.LambdaMetafactory;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public final class j
implements HudRenderFeature {
    public static final HudRenderFeature B = new j();
    private final ModuleLabelCache x = new ModuleLabelCache();
    private final Animation T = new Animation(0.0);
    private long a = Long.MIN_VALUE;
    private boolean l;
    private static final int F = 21;
    private static final int E = 17;
    private static final EquipmentSlot[] G = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
    private final SpeedHistory v = new SpeedHistory();
    private List<ItemStack> p;

    private static boolean e(HudOverlay.Element element, boolean bl, boolean bl2, HudOverlay.Element element2) {
        boolean bl3 = HudOverlay.gameplayVisible((HudOverlay.Element)element);
        return bl ? HudPlacement.previewEligible((boolean)bl3, (boolean)bl2, (element2 == element ? 1 : 0) != 0) : bl3;
    }

    private static boolean z(HudModule hudModule, PlayerEntity playerEntity) {
        return hudModule != null && (Boolean)hudModule.armorLowHealth.getValue() != false && playerEntity != null && playerEntity.isAlive() && (double)(playerEntity.getHealth() + Math.max(0.0f, playerEntity.getAbsorptionAmount())) <= (Double)hudModule.armorLowHealthHearts.getValue() * 2.0;
    }

    public void close() {
        this.v.clear();
        BlacklistHud.clear();
        ModuleListCard.clear();
        HudOverlay.clearWorkspacePreview();
    }

    public void tick(MinecraftClient minecraftClient) {
        HudModule hudModule = HudModule.getInstance();
        if (minecraftClient.world == null || minecraftClient.player == null || hudModule == null || !hudModule.isOperational()) {
            this.v.clear();
            return;
        }
        if (minecraftClient.isPaused() || !minecraftClient.world.getTickManager().shouldTick()) {
            this.v.pause();
            return;
        }
        this.v.sample((Object)minecraftClient.world, (Object)minecraftClient.player, minecraftClient.player.getX(), minecraftClient.player.getZ(), (double)minecraftClient.world.getTickManager().getTickRate());
    }

    private List<ItemStack> E() {
        if (this.p == null) {
            this.p = List.of(new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS));
        }
        return this.p;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Could not resolve type clashes
     * Unable to fully structure code
     */
    public void render(DrawContext var1_1, boolean var2_2, HudOverlay.Element var3_3, boolean var4_4) {
        MinecraftClient var5_5 = MinecraftClient.getInstance();
        if (var5_5.player == null && !var2_2) {
            return;
        }
        ArrayList<HudOverlay.Rendered> var6_6 = var2_2 ? new ArrayList<HudOverlay.Rendered>() : null;
        if (var2_2) {
            HudOverlay.clearWorkspacePreview();
        }
        long var7_7 = RenderProfiler.begin();
        HudModule var9_8 = HudModule.getInstance();
        int var10_9 = var5_5.getWindow().getScaledWidth();
        int var11_10 = var5_5.getWindow().getScaledHeight();
        boolean var12_11 = var2_2 == false && HudOverlay.chatPreviews() != false;
        if (!var2_2 && var12_11 != this.l) {
            this.l = var12_11;
            BlacklistLog.debug((String)"HUD", (String)(var12_11 != false ? "Chat open; enabled overlays without content show samples" : "Chat closed; overlay samples removed"), (Object[])new Object[0]);
        }
        List<ModuleLabelCache.Label> var13_12 = this.x.prepare(HudServices.displayedModules(), (Object)var5_5.textRenderer, FontManager.layoutGeneration(), UiServices.resourceGeneration(), (ToIntFunction<String>)BlacklistHud::textWidth);
        boolean var14_13 = (var2_2 || var12_11) && var13_12.isEmpty();
        if (var14_13) {
            var13_12 = List.of(new ModuleLabelCache.Label("Sprint", BlacklistHud.textWidth((String)"Sprint")), new ModuleLabelCache.Label("Fullbright", BlacklistHud.textWidth((String)"Fullbright")));
        }
        HudOverlay.Element var15_14 = HudOverlay.element((String)"modules");
        double var16_15 = var15_14.requestedScale();
        int var18_16 = Math.max(1, (int)((double)(var11_10 - 24) / var16_15 / 17.0));
        int var19_17 = Math.max(1, (var13_12.size() + var18_16 - 1) / var18_16);
        int var20_18 = Math.max(20, var13_12.stream().mapToInt((ToIntFunction<ModuleLabelCache.Label>)j::r).max().orElse(0));
        ModuleListCard.Layout var21_19 = var9_8 == null || var9_8.moduleCard() ? ModuleListCard.layout(var13_12, (boolean)(var2_2 || var14_13), (int)ModuleListCard.maxRows(var11_10, var16_15)) : null;
        if (var21_19 != null) {
            var15_14.width = var21_19.width();
            var15_14.height = var21_19.height();
        } else {
            var15_14.width = var19_17 * var20_18 + (var19_17 - 1) * 8;
            var15_14.height = Math.max(20, Math.min(var18_16, var13_12.size()) * 17);
        }
        var15_14.limitFitScale(Math.max(0.1, Math.min(4.0, Math.min(((double)var10_9 - 16.0) / (double)var15_14.width, ((double)var11_10 - 16.0) / (double)var15_14.height))));
        ArrayList<ItemStack> var22_20 = new ArrayList<ItemStack>();
        if (var5_5.player != null && var9_8 != null) {
            for (EquipmentSlot var26_25 : j.G) {
                ItemStack var27_27;
                if ((var26_25 == EquipmentSlot.MAINHAND || var26_25 == EquipmentSlot.OFFHAND) && !((Boolean)var9_8.armorHands.getValue()).booleanValue() || (var27_27 = var5_5.player.getEquippedStack(var26_25)).isEmpty() && !((Boolean)var9_8.armorEmpty.getValue()).booleanValue()) continue;
                var22_20.add(var27_27);
            }
            if (((Boolean)var9_8.armorReverse.getValue()).booleanValue()) {
                Collections.reverse(var22_20);
            }
        }
        if ((var2_2 || var12_11) && var22_20.stream().allMatch((Predicate<ItemStack>)ItemStack::isEmpty)) {
            var22_20.clear();
            var22_20.addAll(this.E());
            if (var9_8 != null && ((Boolean)var9_8.armorReverse.getValue()).booleanValue()) {
                Collections.reverse(var22_20);
            }
        }
        int var23_22 = var9_8 != null && var9_8.armorDurability.is("Remaining") != false ? 46 : 26;
        int var24_23 = var9_8 != null && var9_8.armorDurability.is("Off") == false ? 37 : 27;
        int var25_24 = var9_8 == null ? 5 : ((Double)var9_8.armorSpacing.getValue()).intValue();
        boolean var26_26 = var9_8 != null && var9_8.armorLayout.is("Vertical") != false;
        if (var26_26 && var9_8 != null && !var9_8.armorDurability.is("Off")) {
            var23_22 += 38;
            var24_23 = 26;
        }
        int var27_28 = Math.max(1, var22_20.size());
        boolean var28_29 = var9_8 != null && (Boolean)var9_8.armorLowHealth.getValue() != false;
        boolean var29_30 = var28_29 && (var2_2 || var12_11 || j.z(var9_8, var5_5.player));
        int var30_31 = var28_29 ? var25_24 + 21 : 0;
        HudOverlay.element((String)"armor").width = 6 + (var26_26 != false ? Math.max(var23_22, var28_29 != false ? 21 : 0) : var27_28 * (var23_22 + var25_24) - var25_24 + var30_31);
        HudOverlay.element((String)"armor").height = 6 + (var26_26 != false ? var27_28 * (var24_23 + var25_24) - var25_24 + var30_31 : var24_23);
        String var31_32 = HudServices.displayedFps((int)var5_5.getCurrentFps()) + " fps";
        String var32_33 = var5_5.player == null ? "Player" : HudServices.displayedName((UUID)var5_5.player.getUuid(), (String)var5_5.player.getName().getString());
        var32_33 = BlacklistHud.ellipsis((String)var32_33, (double)130.0, (double)13.0);
        String var33_34 = var5_5.isIntegratedServerRunning() || var5_5.getCurrentServerEntry() == null ? "singleplayer" : var5_5.getCurrentServerEntry().address;
        var33_34 = BlacklistHud.ellipsis((String)var33_34, (double)154.0, (double)13.0);
        String var34_35 = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        String var35_36 = var5_5.player == null ? "128.0, 64.0, -32.0" : String.format(Locale.ROOT, "%.1f, %.1f, %.1f", new Object[]{var5_5.player.getX(), var5_5.player.getY(), var5_5.player.getZ()});
        HudOverlay.element((String)"info").width = ReferenceHud.infoWidth((String)var35_36);
        HudOverlay.Element var36_37 = HudOverlay.element((String)"watermark");
        HudOverlay.Element var37_38 = HudOverlay.element((String)"info");
        boolean var38_39 = j.e(var36_37, var2_2, var4_4, var3_3);
        boolean var39_40 = var38_39 && j.e(var37_38, var2_2, var4_4, var3_3) && (HudOverlay.docked(var37_38) || HudOverlay.dockCandidate() == var37_38);
        if (this.a != UiState.hudRevision) {
            this.a = UiState.hudRevision;
            this.T.reset(var39_40 != false ? 1.0 : 0.0);
        }
        double var40_41 = Math.clamp(this.T.to(var39_40 ? 1.0 : 0.0, 220), 0.0, 1.0);
        HudOverlay.markDockHostDrawn((boolean)var38_39);
        boolean var42_42 = var9_8 != null && var9_8.watermarkLogo.is("Right") != false;
        HudPlacement.Bounds var43_43 = null;
        var36_37.width = ReferenceHud.dockedWidth((int)ReferenceHud.watermarkWidth((String)var32_33, (String)var33_34, (String)var31_32, (String)var34_35), (String)var35_36, (double)var40_41);
        var36_37.height = ReferenceHud.watermarkHeight((double)var40_41);
        boolean var44_44 = var12_11 && HudServices.targetSample();
        HashMap<String, BlacklistHudLoadout.Card> var45_45 = new HashMap<String, BlacklistHudLoadout.Card>();
        for (String var47_47 : List.of("cooldowns", "staffs", "inventory")) {
            BlacklistHudLoadout.Card var48_48 = BlacklistHudLoadout.card((String)var47_47, (boolean)var2_2);
            var45_45.put(var47_47, var48_48);
            HudOverlay.element((String)var47_47).width = var48_48.width();
            HudOverlay.element((String)var47_47).height = var48_48.height();
        }
        if (var9_8 != null) {
            HudOverlay.element((String)"keystrokes").width = KeystrokesHud.width((HudModule)var9_8);
            HudOverlay.element((String)"keystrokes").height = KeystrokesHud.height((HudModule)var9_8);
        }
        BlacklistHud.Panel var46_46 = BlacklistHud.keybinds((boolean)var2_2);
        BlacklistHud.Panel var47_47 = BlacklistHud.potions((boolean)var2_2);
        BlacklistHud.Panel var48_48 = BlacklistHud.casino((boolean)var2_2);
        HudOverlay.element((String)"casino").width = var48_48.width();
        HudOverlay.element((String)"casino").height = var48_48.height();
        for (HudOverlay.BotCard var50_51 : HudServices.botCards()) {
            var50_51.update(var2_2);
        }
        boolean var49_50 = var12_11 && (var5_5.player == null || var5_5.player.getStatusEffects().isEmpty());
        if (var49_50) {
            var47_47 = BlacklistHud.potions(true);
        }
        HudOverlay.element((String)"keybinds").width = var46_46.width();
        HudOverlay.element((String)"keybinds").height = var46_46.height();
        HudOverlay.element((String)"effects").width = var47_47.width();
        HudOverlay.element((String)"effects").height = var47_47.height();
        boolean var50_52 = var9_8 != null && var9_8.blurPanels() && !HudServices.interfaceOpen();
        block49: for (HudOverlay.Element var52_55 : HudOverlay.editable()) {
            var52_55.fit(var10_9, var11_10);
            // layoutX/layoutY include the merged strip offset, so an attached card is
            // drawn under the one above it in the same block.
            int var53_56 = var52_55.layoutX(var10_9, var11_10);
            int var54_59 = var52_55.layoutY(var10_9, var11_10);
            boolean var55_62 = HudOverlay.gameplayVisible(var52_55);
            if (var2_2 == false ? var55_62 == false : HudPlacement.previewEligible((boolean)var55_62, (boolean)var4_4, (boolean)(var3_3 == var52_55)) == false) continue;
            if (!var2_2) {
                if (var52_55.id.equals("modules") && (var21_19 != null ? var21_19.empty() != false : var13_12.isEmpty() != false)) continue;
                if (var52_55.id.equals("armor") && !HudOverlay.armorHasContent(var22_20) && !var29_30) continue;
            }
            if (!var2_2 && !var12_11 && var45_45.containsKey(var52_55.id) && !BlacklistHudLoadout.content((String)var52_55.id, (BlacklistHudLoadout.Card)((BlacklistHudLoadout.Card)var45_45.get(var52_55.id))) || !var2_2 && !var49_50 && var52_55.id.equals("effects") && (var5_5.player == null || var5_5.player.getStatusEffects().isEmpty())) continue;
            boolean var56_63 = var2_2 || var12_11 && !HudServices.islandContent();
            if (!var2_2 && var52_55.id.equals("island") && !var56_63 && !HudServices.islandContent()) continue;
            boolean var57_64 = var52_55.id.equals("notifications") || var52_55.id.equals("crosshair");
            if (var57_64 && !var2_2) continue;
            if (var52_55 == var37_38 && var39_40) {
                if (var43_43 == null) continue;
                if (var2_2) {
                    var6_6.add(new HudOverlay.Rendered((HudOverlay.Element)var52_55, var43_43));
                    continue;
                }
                HudOverlay.recordRendered((HudOverlay.Element)var52_55, var43_43);
                continue;
            }
            var52_55.begin(var1_1, var53_56, var54_59);
            GlassUi.HudBlurScope var58_65 = GlassUi.hudBlur(var50_52);
            try {
                String var59_66 = var52_55.id;
                int var60_67 = -1;
                switch (var59_66.hashCode()) {
                    case 250472040: {
                        if (!var59_66.equals("cooldowns")) break;
                        var60_67 = 0;
                        break;
                    }
                    case -892495469: {
                        if (!var59_66.equals("staffs")) break;
                        var60_67 = 1;
                        break;
                    }
                    case -2020599460: {
                        if (!var59_66.equals("inventory")) break;
                        var60_67 = 2;
                        break;
                    }
                    case -1179387371: {
                        if (!var59_66.equals("island")) break;
                        var60_67 = 3;
                        break;
                    }
                    case 1123654140: {
                        if (!var59_66.equals("keystrokes")) break;
                        var60_67 = 4;
                        break;
                    }
                    case 1272354024: {
                        if (!var59_66.equals("notifications")) break;
                        var60_67 = 5;
                        break;
                    }
                    case 1397962786: {
                        if (!var59_66.equals("crosshair")) break;
                        var60_67 = 6;
                        break;
                    }
                    case -213424028: {
                        if (!var59_66.equals("watermark")) break;
                        var60_67 = 7;
                        break;
                    }
                    case 109641799: {
                        if (!var59_66.equals("speed")) break;
                        var60_67 = 8;
                        break;
                    }
                    case 103900799: {
                        if (!var59_66.equals("miner")) break;
                        var60_67 = 9;
                        break;
                    }
                    case 230944667: {
                        if (!var59_66.equals("builder")) break;
                        var60_67 = 10;
                        break;
                    }
                    case 106669752: {
                        if (!var59_66.equals("pilot")) break;
                        var60_67 = 11;
                        break;
                    }
                    case -1206091904: {
                        if (!var59_66.equals("hunter")) break;
                        var60_67 = 12;
                        break;
                    }
                    case 3237038: {
                        if (!var59_66.equals("info")) break;
                        var60_67 = 13;
                        break;
                    }
                    case 1227433863: {
                        if (!var59_66.equals("modules")) break;
                        var60_67 = 14;
                        break;
                    }
                    case -880905839: {
                        if (!var59_66.equals("target")) break;
                        var60_67 = 15;
                        break;
                    }
                    case 503572695: {
                        if (!var59_66.equals("keybinds")) break;
                        var60_67 = 16;
                        break;
                    }
                    case -1833928446: {
                        if (!var59_66.equals("effects")) break;
                        var60_67 = 17;
                        break;
                    }
                    case -1367569419: {
                        if (!var59_66.equals("casino")) break;
                        var60_67 = 18;
                        break;
                    }
                    case 93086015: {
                        if (!var59_66.equals("armor")) break;
                        var60_67 = 19;
                    }
                }
                switch (var60_67) {
                    case 0: 
                    case 1: 
                    case 2: {
                        BlacklistHudLoadout.draw((DrawContext)var1_1, (String)var52_55.id, (BlacklistHudLoadout.Card)((BlacklistHudLoadout.Card)var45_45.get(var52_55.id)), (int)var53_56, (int)var54_59, (boolean)var2_2);
                        break;
                    }
                    case 3: {
                        HudServices.island((DrawContext)var1_1, (int)var53_56, (int)var54_59, (int)var52_55.width, (boolean)var56_63);
                        break;
                    }
                    case 4: {
                        if (var9_8 == null) continue block49;
                        KeystrokesHud.draw((DrawContext)var1_1, (HudModule)var9_8, (int)var53_56, (int)var54_59, (boolean)var2_2);
                        break;
                    }
                    case 5: {
                        HudServices.notifications((DrawContext)var1_1, (int)var53_56, (int)var54_59);
                        break;
                    }
                    case 6: {
                        HudServices.crosshair((DrawContext)var1_1, (int)(var53_56 + var52_55.width / 2), (int)(var54_59 + var52_55.height / 2));
                        break;
                    }
                    case 7: {
                        if (!var2_2 && !var9_8.showWatermark()) continue block49;
                        ReferenceHud.watermark((DrawContext)var1_1, (int)var53_56, (int)var54_59, (int)var52_55.width, (String)var32_33, (String)var33_34, (String)var31_32, (String)var34_35, (String)var35_36, (double)var40_41);
                        if (!var39_40) break;
                        HudPlacement.Bounds var61_68 = ReferenceHud.dockRow(var53_56, var54_59, var52_55.width, var42_42, var35_36);
                        var43_43 = new HudPlacement.Bounds(var53_56 + (int)Math.floor((double)(var61_68.x() - var53_56) * var52_55.scale()), var54_59 + (int)Math.floor((double)(var61_68.y() - var54_59) * var52_55.scale()), (int)Math.ceil((double)var61_68.width() * var52_55.scale()), (int)Math.ceil((double)var61_68.height() * var52_55.scale()));
                        break;
                    }
                    case 8: {
                        ReferenceHud.speed((DrawContext)var1_1, (int)var53_56, (int)var54_59, (SpeedHistory)this.v, (boolean)var2_2);
                        break;
                    }
                    case 9: 
                    case 10: 
                    case 11: 
                    case 12: {
                        HudOverlay.BotCard var61_69 = HudOverlay.botCard(var52_55.id);
                        if (var61_69.card == null) continue block49;
                        BlacklistHud.progress((DrawContext)var1_1, (int)var53_56, (int)var54_59, (int)var52_55.width, (String)var61_69.title, (String)"scan", (String)var61_69.card.headline(), (String)var61_69.card.value(), (String)var61_69.card.action(), (String)var61_69.card.time(), (double)var61_69.bar, (boolean)var61_69.card.alert());
                        break;
                    }
                    case 13: {
                        if (!var2_2 && !var9_8.showInfo()) continue block49;
                        ReferenceHud.info((DrawContext)var1_1, (int)var53_56, (int)var54_59, (int)var52_55.width, (String)var35_36);
                        break;
                    }
                    case 14: {
                        if (!var2_2 && !var9_8.showModuleList()) continue block49;
                        if (var21_19 != null) {
                            ModuleListCard.draw((DrawContext)var1_1, (ModuleListCard.Layout)var21_19, (int)var53_56, (int)var54_59);
                            if (!var2_2) {
                                HudOverlay.recordRendered((HudOverlay.Element)var52_55, (HudPlacement.Bounds)var52_55.bounds(var10_9, var11_10));
                            }
                        } else {
                            int var61_70;
                            for (var61_70 = 0; var61_70 < var13_12.size(); ++var61_70) {
                                String var62_73 = var13_12.get(var61_70).name();
                                int var63_77 = var61_70 / var18_16;
                                int var64_81 = var61_70 % var18_16;
                                boolean var65_85 = var53_56 + var52_55.scaledWidth() / 2 > var10_9 / 2;
                                int var66_86 = var65_85 ? var53_56 + var52_55.width - var63_77 * (var20_18 + 8) : var53_56 + var63_77 * (var20_18 + 8) + ReferenceHud.rowWidth(var13_12.get(var61_70).width());
                                int var67_89 = var13_12.get(var61_70).width();
                                int var68_91 = ReferenceHud.rowWidth(var67_89);
                                int var69_92 = var66_86 - var68_91;
                                int var70_93 = var54_59 + var64_81 * 17;
                                ReferenceHud.moduleRow((DrawContext)var1_1, (String)var62_73, (int)var67_89, (int)var66_86, (int)var70_93, (boolean)var65_85);
                                if (var2_2) continue;
                                HudOverlay.recordRendered((HudOverlay.Element)var52_55, (HudPlacement.Bounds)new HudPlacement.Bounds(var53_56 + (int)Math.floor((double)(var69_92 - var53_56) * var52_55.scale()), var54_59 + (int)Math.floor((double)(var70_93 - var54_59) * var52_55.scale()), (int)Math.ceil((double)var68_91 * var52_55.scale()), (int)Math.ceil(17.0 * var52_55.scale())));
                            }
                        }
                        if (!var2_2 || !var13_12.isEmpty() || var21_19 != null) break;
                        FontManager.draw((DrawContext)var1_1, (String)"No active modules", (int)(var53_56 + 4), (int)(var54_59 + 5), (int)Theme.MUTED);
                        break;
                    }
                    case 15: {
                        HudServices.target((DrawContext)var1_1, (int)var53_56, (int)var54_59, (boolean)(var2_2 != false || var44_44 != false));
                        break;
                    }
                    case 16: 
                    case 17: 
                    case 18: {
                        BlacklistHud.Panel var61_71 = var52_55.id.equals("keybinds") ? var46_46 : (var52_55.id.equals("casino") ? var48_48 : var47_47);
                        boolean var62_74 = var53_56 + var52_55.scaledWidth() / 2 > var10_9 / 2;
                        BlacklistHud.draw((DrawContext)var1_1, (BlacklistHud.Panel)var61_71, (int)var53_56, (int)var54_59, (boolean)var62_74);
                        if (var2_2) break;
                        for (HudPlacement.Bounds var64_82 : BlacklistHud.regions((BlacklistHud.Panel)var61_71, (int)var53_56, (int)var54_59, (boolean)var62_74)) {
                            HudOverlay.recordRendered((HudOverlay.Element)var52_55, (HudPlacement.Bounds)new HudPlacement.Bounds(var53_56 + (int)Math.floor((double)(var64_82.x() - var53_56) * var52_55.scale()), var54_59 + (int)Math.floor((double)(var64_82.y() - var54_59) * var52_55.scale()), (int)Math.ceil((double)var64_82.width() * var52_55.scale()), (int)Math.ceil((double)var64_82.height() * var52_55.scale())));
                        }
                        break;
                    }
                    case 19: {
                        if (!var2_2 && !var9_8.showArmor()) continue block49;
                        if (((Boolean)var9_8.armorBackground.getValue()).booleanValue() && (HudOverlay.armorHasContent(var22_20) || var29_30)) {
                            GlassUi.hudBlurBehind((DrawContext)var1_1, (float)var53_56, (float)var54_59, (float)var52_55.width, (float)var52_55.height, (float)6.0f);
                            Render2D.rounded((DrawContext)var1_1, (float)var53_56, (float)var54_59, (float)var52_55.width, (float)var52_55.height, (float)6.0f, (int)ReferenceHud.moduleBackground());
                            ReferenceHud.panelGlow((DrawContext)var1_1, (float)var53_56, (float)var54_59, (float)var52_55.width, (float)var52_55.height, (float)6.0f);
                            ReferenceHud.lightSweep((DrawContext)var1_1, (int)var53_56, (int)var54_59, (int)var52_55.width, (int)var52_55.height, (int)6);
                        }
                        int var61_72;
                        for (var61_72 = 0; var61_72 < var22_20.size(); ++var61_72) {
                            ItemStack var62_75 = (ItemStack)var22_20.get(var61_72);
                            int var63_79 = var53_56 + 3 + (var26_26 ? 0 : var61_72 * (var23_22 + var25_24));
                            int var64_83 = var54_59 + 3 + (var26_26 ? var61_72 * (var24_23 + var25_24) : 0);
                            if (var62_75.isEmpty()) continue;
                            int var65_85 = var26_26 ? var63_79 : var63_79 + (var23_22 - 21) / 2;
                            var1_1.getMatrices().pushMatrix();
                            var1_1.getMatrices().translate((float)var65_85, (float)var64_83).scale(1.3125f);
                            var1_1.drawItem(var62_75, 0, 0);
                            var1_1.getMatrices().popMatrix();
                            if (!var62_75.isDamageable()) continue;
                            int var66_87 = Math.max(0, var62_75.getMaxDamage() - var62_75.getDamage());
                            double var67_90 = (double)var66_87 / (double)Math.max(1, var62_75.getMaxDamage());
                            int var69_92 = ColorUtil.mix((int)-43434, (int)-8790368, var67_90);
                            if (((Boolean)var9_8.armorBars.getValue()).booleanValue()) {
                                Render2D.rect((DrawContext)var1_1, (int)(var63_79 + 2), (int)(var64_83 + 23), (int)(var23_22 - 4), (int)2, (int)0x70000000);
                                Render2D.rect((DrawContext)var1_1, (int)(var63_79 + 2), (int)(var64_83 + 23), (int)((int)Math.round((double)(var23_22 - 4) * var67_90)), (int)2, (int)var69_92);
                            }
                            if (var9_8.armorDurability.is("Off")) continue;
                            String var70_94 = var9_8.armorDurability.is("Percent") ? (int)Math.ceil(var67_90 * 100.0) + "%" : Integer.toString(var66_87);
                            int var71_95 = var26_26 ? var63_79 + 28 : var63_79 + (var23_22 - BlacklistHud.textWidth(var70_94, 10.4)) / 2;
                            BlacklistHud.text((DrawContext)var1_1, (String)var70_94, (double)var71_95, (double)(var64_83 + (var26_26 != false ? 7 : 28)), (double)10.4, (int)var69_92);
                        }
                        if (!var29_30) break;
                        var61_72 = 2;
                        int var62_76 = var53_56 + 3 + var61_72 + (var26_26 ? 0 : var27_28 * (var23_22 + var25_24));
                        int var63_80 = var54_59 + 3 + var61_72 + (var26_26 ? var27_28 * (var24_23 + var25_24) : 0);
                        double var64_84 = (double)(System.nanoTime() % 1000000000L) / 1.0E9;
                        double var66_88 = var2_2 ? 1.0 : 0.8 + 0.2 * Math.cos(var64_84 * 3.141592653589793 * 2.0);
                        BlacklistHud.vectorIcon((DrawContext)var1_1, (String)"triangle-alert", (int)var62_76, (int)var63_80, (int)17, (int)((int)Math.round(var66_88 * 255.0) << 24 | 0xFF5656));
                        break;
                    }
                    default:

                    break;
                }
            }
            finally {
                var58_65.close();
                var52_55.end(var1_1);
            }
            if (!var2_2 && (var52_55.id.equals("target") != false ? var44_44 != false : var52_55.id.equals("modules") == false && var52_55.id.equals("keybinds") == false && var52_55.id.equals("effects") == false && var52_55.id.equals("casino") == false)) {
                HudOverlay.recordRendered((HudOverlay.Element)var52_55, (HudPlacement.Bounds)var52_55.bounds(var10_9, var11_10));
            }
            if (var2_2) {
                var6_6.add(new HudOverlay.Rendered((HudOverlay.Element)var52_55, var52_55.bounds(var10_9, var11_10)));
            }
            if (!var2_2 || var55_62) continue;
            HudPlacement.Bounds var72_96 = var52_55.bounds(var10_9, var11_10);
            Render2D.rect((DrawContext)var1_1, var72_96.x(), var72_96.y(), var72_96.width(), var72_96.height(), (int)1882207290);
        }
        if (var2_2) {
            HudOverlay.submitPreview(var6_6);
        }
        if (!var2_2 && Boolean.getBoolean("blacklist.debug")) {
            int var51_54 = var11_10 - 15;
            for (Map.Entry var53_57 : RenderProfiler.counts().entrySet()) {
                String var54_60 = var53_57.getKey() + " " + String.valueOf(var53_57.getValue());
                FontManager.draw((DrawContext)var1_1, (String)var54_60, (int)(var10_9 - FontManager.width((String)var54_60) - 5), (int)var51_54, (int)Theme.MUTED);
                var51_54 -= 11;
            }
            for (Map.Entry var53_58 : RenderProfiler.times().entrySet()) {
                String var54_61 = String.format(Locale.ROOT, "%s %.2f ms CPU", new Object[]{var53_58.getKey(), var53_58.getValue()});
                FontManager.draw((DrawContext)var1_1, (String)var54_61, (int)(var10_9 - FontManager.width((String)var54_61) - 5), (int)var51_54, (int)Theme.MUTED);
                var51_54 -= 11;
            }
        }
        RenderProfiler.end((String)"HUD", (long)var7_7);
    }

    private static /* synthetic */ int r(ModuleLabelCache.Label label) {
        return ReferenceHud.rowWidth((int)label.width());
    }
}

