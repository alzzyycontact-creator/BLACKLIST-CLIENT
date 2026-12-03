/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.blacklist.control.KeyCodes
 *  com.blacklist.spawner.SpawnerFeedback
 *  com.blacklist.spawner.SpawnerKind
 */
package com.blacklist.loader.features.donut;

import com.blacklist.control.KeyCodes;
import com.blacklist.loader.features.donut.l2;
import com.blacklist.loader.features.donut.ma;
import com.blacklist.spawner.SpawnerFeedback;
import com.blacklist.spawner.SpawnerKind;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.util.Formatting;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.component.type.LoreComponent;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.client.gui.tooltip.TooltipSubmenuHandler;

public final class b
extends GenericContainerScreen {
    private final BlockPos M;
    private final SpawnerKind I;
    private final int U;
    private final int H;
    private final long v;
    private ItemStack g = ItemStack.EMPTY;
    private int y = -1;
    private long i;
    private boolean A;

    public b(BlockPos blockPos, SpawnerKind spawnerKind, int n2, int n3) {
        super(b.M(spawnerKind, n2, n3), MinecraftClient.getInstance().player.getInventory(), (Text)Text.literal("Confirm Sell"));
        this.M = blockPos == null ? null : blockPos.toImmutable();
        this.I = spawnerKind;
        this.U = n2;
        this.H = n3;
        ma ma2 = ma.Q();
        this.v = ma2.l(spawnerKind.primary, n2) + ma2.l(spawnerKind.secondary, n3);
    }

    private static GenericContainerScreenHandler M(SpawnerKind spawnerKind, int n2, int n3) {
        SimpleInventory simpleInventory = new SimpleInventory(27);
        simpleInventory.setStack(11, b.j(new ItemStack(Items.RED_STAINED_GLASS_PANE), Text.literal("Cancel").formatted(Formatting.field_1068), List.of(Text.literal("Click to cancel").formatted(Formatting.field_1080, Formatting.field_1056))));
        ArrayList<Text> arrayList = new ArrayList<Text>();
        if (n3 > 0) {
            arrayList.add(b.q(spawnerKind.secondary, n3));
        }
        if (n2 > 0) {
            arrayList.add(b.q(spawnerKind.primary, n2));
        }
        simpleInventory.setStack(13, b.j(spawnerKind.head(), Text.literal("Loot").formatted(Formatting.field_1068), arrayList));
        long l5 = ma.Q().l(spawnerKind.primary, n2) + ma.Q().l(spawnerKind.secondary, n3);
        simpleInventory.setStack(15, b.j(new ItemStack(Items.LIME_STAINED_GLASS_PANE), ma.Q().x(l5), List.of(Text.literal("Click to sell items").formatted(Formatting.field_1080, Formatting.field_1056))));
        return new GenericContainerScreenHandler(ScreenHandlerType.field_17326, 0, MinecraftClient.getInstance().player.getInventory(), simpleInventory, 3);
    }

    private static ItemStack j(ItemStack itemStack, Text text, List<Text> list) {
        itemStack.set(DataComponentTypes.field_49631, text.copy().styled(style -> style.withItalic(false)));
        if (!list.isEmpty()) {
            itemStack.set(DataComponentTypes.field_49632, new LoreComponent(list));
        }
        return itemStack;
    }

    private static Text q(Item item, int n2) {
        String string = item == Items.field_8511 ? "Rotten Flesh" : item.getName(new ItemStack(item)).getString() + "s";
        return Text.literal(n2 + " ").styled(style -> style.withColor(64648).withItalic(false)).append(Text.literal(string).formatted(Formatting.field_1068));
    }

    @Override
    protected void addTooltipSubmenuHandler(TooltipSubmenuHandler tooltipSubmenuHandler) {
    }

    private void n() {
        ((GenericContainerScreenHandler)this.handler).setCursorStack(ItemStack.EMPTY);
        this.client.setScreen(null);
        ma.Q().openSpawnerGui(this.M);
    }

    @Override
    public void render(DrawContext drawContext, int n2, int n3, float f2) {
        if (!this.g.isEmpty() && System.currentTimeMillis() >= this.i) {
            if (this.A) {
                this.n();
                return;
            }
            ((GenericContainerScreenHandler)this.handler).getSlot(this.y).setStackNoCallbacks(this.g);
            this.g = ItemStack.EMPTY;
        }
        ((GenericContainerScreenHandler)this.handler).setCursorStack(this.g.isEmpty() ? this.client.player.playerScreenHandler.getCursorStack() : this.g);
        super.render(drawContext, n2, n3, f2);
        this.drawMouseoverTooltip(drawContext, n2, n3);
    }

    @Override
    public boolean mouseClicked(Click click, boolean bl) {
        if (!this.g.isEmpty() || KeyCodes.button((Click)click) != 0 && KeyCodes.button((Click)click) != 1) {
            return true;
        }
        for (int n2 : new int[]{11, 13, 15}) {
            Slot slot = ((GenericContainerScreenHandler)this.handler).getSlot(n2);
            int n3 = this.x + slot.x;
            int n4 = this.y + slot.y;
            if (click.comp_4798() < (double)n3 || click.comp_4798() >= (double)(n3 + 16) || click.comp_4799() < (double)n4 || click.comp_4799() >= (double)(n4 + 16)) continue;
            if (n2 == 11) {
                this.n();
                return true;
            }
            if (n2 == 15) {
                if (this.v <= 0L) {
                    SpawnerFeedback.show((Text)Text.literal("Spawner loot price unavailable").formatted(Formatting.field_1061), (boolean)true);
                    return true;
                }
                ma.Q().y(this.M, this.I.primary, this.U);
                ma.Q().y(this.M, this.I.secondary, this.H);
                l2.I(this.v);
                this.A = true;
            }
            this.y = n2;
            this.g = slot.getStack().copy();
            slot.setStackNoCallbacks(ItemStack.EMPTY);
            ((GenericContainerScreenHandler)this.handler).setCursorStack(this.g);
            this.i = System.currentTimeMillis() + 200L;
            return true;
        }
        return true;
    }

    @Override
    protected void onMouseClick(Slot slot, int n2, int n3, SlotActionType slotActionType) {
    }

    @Override
    public void close() {
        this.n();
    }

    @Override
    public void removed() {
        ((GenericContainerScreenHandler)this.handler).setCursorStack(ItemStack.EMPTY);
    }
}

