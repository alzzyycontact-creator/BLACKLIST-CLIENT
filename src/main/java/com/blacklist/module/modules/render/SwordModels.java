/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.loader.features.render.SwordModelsFactory
 *  net.minecraft.client.render.command.OrderedRenderCommandQueue
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.Identifier
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.registry.tag.ItemTags
 *  net.minecraft.client.util.math.MatrixStack
 *  net.minecraft.registry.entry.RegistryEntry$Reference
 *  net.minecraft.client.network.AbstractClientPlayerEntity
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.registry.Registries
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.module.modules.render;

import com.blacklist.control.Swings;
import com.blacklist.loader.KnifeKind;
import com.blacklist.loader.KnifeSkins;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import com.blacklist.module.setting.BooleanSetting;
import com.blacklist.module.setting.KeybindSetting;
import com.blacklist.module.setting.ModeSetting;
import com.blacklist.module.setting.NumberSetting;
import com.blacklist.module.setting.Setting;
import com.blacklist.render.BlacklistLog;
import com.blacklist.render.VisualClock;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.util.Hand;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Identifier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.registry.Registries;
import net.minecraft.component.DataComponentTypes;

public final class SwordModels
extends Module {
    public final ModeSetting model;
    public final ModeSetting finish;
    public final NumberSetting scale;
    public final NumberSetting x;
    public final NumberSetting y;
    public final NumberSetting z;
    public final KeybindSetting inspectKey;
    public final NumberSetting inspectSpeed;
    public final BooleanSetting idle;
    public final BooleanSetting glint;
    private final BooleanSetting m;
    private static final boolean R = SwordModels.class.getResource("/blacklist-visuals-streamed.marker") != null;
    private static Supplier<KnifeSkins> g;
    private static Supplier<KnifeSkins> Y;
    private static SwordModels F;
    private final KnifeSkins b;

    public SwordModels() {
        super("Sword Models", "Replaces your first-person sword with a knife or novelty model", Category.VISUALS, -1);
        this.model = this.addSetting(new ModeSetting(this, "Model", "First-person sword replacement", "Bayonet", new String[]{"Bayonet", "M9 Bayonet", "Stiletto", "Butterfly", "Karambit", "Luxury Watch", "Ledger Nano S", KnifeKind.SILICONE.label}){

            @Override
            public String getModeLabel(String string) {
                return KnifeKind.SILICONE.label.equals(string) ? "Pink Silicone" : string;
            }
        });
        this.finish = this.addSetting(new ModeSetting("Finish", "Blade finish; Original uses the model's texture", "Galaxy", "Galaxy", "Violet", "Rose", "Ice", "Steel", "Emerald", "Original"));
        this.scale = this.addSetting(new NumberSetting("Model Scale", "Size of the held model or watch case", 1.0, 0.7, 1.3, 0.05));
        this.x = this.addSetting(new NumberSetting("Hand X", "Horizontal hand offset", 0.0, -0.2, 0.2, 0.01));
        this.y = this.addSetting(new NumberSetting("Hand Y", "Vertical hand offset", 0.0, -0.2, 0.2, 0.01));
        this.z = this.addSetting(new NumberSetting("Hand Z", "Depth of the hand", 0.0, -0.2, 0.15, 0.01));
        this.inspectKey = this.addSetting(new KeybindSetting("Inspect Key", "Inspect main-hand knife or watch, or offhand if main hand is not a sword", 71));
        this.inspectSpeed = this.addSetting(new NumberSetting("Inspect Speed", "2 matches the reference showcase tempo", 2.0, 0.5, 2.0, 0.05));
        this.idle = this.addSetting(new BooleanSetting("Idle Motion", "Subtle breathing motion", true));
        this.glint = this.addSetting(new BooleanSetting("Enchantment Glint", "Always show the shimmer on the model geometry, no enchantment needed", true));
        this.m = this.addSetting(new BooleanSetting("Reset Defaults", "Restore all Sword Skins settings", false));
        this.b = R ? null : new com.blacklist.loader.features.render.o();
        F = this;
        this.finish.visibleWhen(() -> !this.kind().nativeSwing());
        this.m.visibleWhen(() -> false);
        this.inspectKey.visibleWhen(() -> this.kind().inspects());
        this.inspectSpeed.visibleWhen(() -> this.kind().inspects());
        this.idle.visibleWhen(() -> !this.kind().nativeSwing());
        this.glint.visibleWhen(() -> this.kind() != KnifeKind.SILICONE);
        this.model.onChange(string -> this.G());
        this.m.onChange(bl -> {
            if (bl.booleanValue()) {
                for (Setting<?> setting : this.getSettings()) {
                    setting.reset();
                }
                this.G();
            }
        });
    }

    @Override
    public String getDisplayName() {
        return "Sword Skins";
    }

    @Override
    public List<String> getSearchAliases() {
        return List.of("CS:GO Swords", "Knives", "Weapon Inspector");
    }

    public static SwordModels getInstance() {
        return F;
    }

    public static boolean eligible(ItemStack itemStack) {
        return itemStack != null && !itemStack.isEmpty() && (itemStack.isIn(ItemTags.SWORDS) || SwordModels.F(itemStack) != null);
    }

    private static Identifier F(ItemStack itemStack) {
        if (itemStack.isIn(ItemTags.SWORDS)) {
            return null;
        }
        Identifier identifier = (Identifier)itemStack.get(DataComponentTypes.ITEM_MODEL);
        if (identifier == null) {
            return null;
        }
        Optional optional = Registries.ITEM.getEntry(identifier);
        return optional.isPresent() && ((RegistryEntry.Reference)optional.get()).isIn(ItemTags.SWORDS) ? identifier : null;
    }

    public static boolean borrowsSwordModel(ItemStack itemStack) {
        return SwordModels.F(itemStack) != null;
    }

    public static boolean continues(ItemStack itemStack, ItemStack itemStack2) {
        return SwordModels.eligible(itemStack) && SwordModels.eligible(itemStack2) && (ItemStack.areItemsEqual((ItemStack)itemStack, (ItemStack)itemStack2) || SwordModels.F(itemStack) != null || SwordModels.F(itemStack2) != null);
    }

    public KnifeKind kind() {
        return KnifeKind.named((String)this.model.getValue());
    }

    public boolean replaces(ItemStack itemStack) {
        if (!this.isOperational() || !SwordModels.eligible(itemStack)) {
            return false;
        }
        KnifeSkins knifeSkins = this.H();
        return knifeSkins != null && knifeSkins.available(this.kind());
    }

    public int finishIndex() {
        return switch ((String)this.finish.getValue()) {
            case "Violet" -> 1;
            case "Rose" -> 2;
            case "Ice" -> 3;
            case "Steel" -> 4;
            case "Emerald" -> 5;
            case "Original" -> 6;
            default -> 0;
        };
    }

    private void G() {
        KnifeSkins knifeSkins = this.I();
        if (knifeSkins != null) {
            knifeSkins.clear();
        }
    }

    @Override
    public void onEnable() {
        KnifeSkins knifeSkins = this.I();
        if (knifeSkins != null) {
            knifeSkins.clear();
            knifeSkins.forgetSwaps();
        }
    }

    @Override
    public void onDisable() {
        this.G();
    }

    @Override
    public void onTick() {
        ClientPlayerEntity clientPlayerEntity = this.getPlayer();
        if (clientPlayerEntity == null) {
            this.G();
            return;
        }
        KnifeSkins knifeSkins = this.H();
        if (knifeSkins != null) {
            knifeSkins.tick(clientPlayerEntity);
        }
    }

    public static boolean render(AbstractClientPlayerEntity abstractClientPlayerEntity, Hand hand2, ItemStack itemStack, float f, float f2, float f3, MatrixStack matrixStack, OrderedRenderCommandQueue orderedRenderCommandQueue, int n) {
        SwordModels swordModels = F;
        if (swordModels == null || !swordModels.isOperational() || !SwordModels.eligible(itemStack) || abstractClientPlayerEntity != MinecraftClient.getInstance().player || abstractClientPlayerEntity.isUsingSpyglass()) {
            return false;
        }
        KnifeSkins knifeSkins = swordModels.H();
        return knifeSkins != null && knifeSkins.render(abstractClientPlayerEntity, hand2, itemStack, f, f2, f3, matrixStack, orderedRenderCommandQueue, n, new KnifeSkins.Look(swordModels.kind(), swordModels.finishIndex(), ((Double)swordModels.scale.getValue()).floatValue(), ((Double)swordModels.x.getValue()).floatValue(), ((Double)swordModels.y.getValue()).floatValue(), ((Double)swordModels.z.getValue()).floatValue(), (Boolean)swordModels.idle.getValue(), (Boolean)swordModels.glint.getValue()));
    }

    public static void reloadResources() {
        KnifeSkins knifeSkins;
        SwordModels swordModels = F;
        KnifeSkins knifeSkins2 = knifeSkins = swordModels == null ? null : swordModels.I();
        if (knifeSkins != null) {
            knifeSkins.reload();
        }
    }

    public boolean startInspect(Hand hand2) {
        KnifeSkins knifeSkins = this.H();
        return knifeSkins != null && knifeSkins.inspect(hand2, VisualClock.time(), (Double)this.inspectSpeed.getValue());
    }

    public void inspectPressed(int n) {
        boolean bl;
        MinecraftClient minecraftClient = SwordModels.getMc();
        boolean bl2 = bl = n == (Integer)this.inspectKey.getValue() && this.isOperational() && minecraftClient.player != null && minecraftClient.currentScreen == null && minecraftClient.isWindowFocused() && !minecraftClient.isPaused();
        if (bl) {
            Hand hand2;
            ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
            Hand hand3 = hand2 = SwordModels.eligible(clientPlayerEntity.getMainHandStack()) ? Hand.MAIN_HAND : Hand.OFF_HAND;
            if (this.kind().inspects() && this.replaces(clientPlayerEntity.getStackInHand(hand2)) && !Swings.swinging((LivingEntity)clientPlayerEntity) && !clientPlayerEntity.isUsingItem() && this.startInspect(hand2) && this.kind() == KnifeKind.WATCH) {
                BlacklistLog.debug("SwordModels", "Watch inspect started in {} at speed {}", hand2, this.inspectSpeed.getValue());
            }
        }
    }

    private KnifeSkins H() {
        return R ? (g == null ? null : g.get()) : this.b;
    }

    private KnifeSkins I() {
        return R ? (Y == null ? null : Y.get()) : this.b;
    }

    public static void useStreamedKnives(Supplier<KnifeSkins> supplier, Supplier<KnifeSkins> supplier2) {
        if (!R) {
            throw new IllegalStateException("The streamed Sword Models host requires its bootstrap marker");
        }
        g = Objects.requireNonNull(supplier);
        Y = Objects.requireNonNull(supplier2);
    }
}

