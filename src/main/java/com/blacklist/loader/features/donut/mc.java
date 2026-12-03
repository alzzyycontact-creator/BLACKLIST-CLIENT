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
import com.blacklist.loader.features.donut.b;
import com.blacklist.loader.features.donut.ma;
import com.blacklist.loader.features.donut.w;
import com.blacklist.loader.features.donut.x;
import com.blacklist.spawner.SpawnerFeedback;
import com.blacklist.spawner.SpawnerKind;
import net.minecraft.client.gui.Click;
import net.minecraft.util.Formatting;
import net.minecraft.inventory.SimpleInventory;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.slot.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.tooltip.TooltipSubmenuHandler;

public class mc
extends GenericContainerScreen {
    private final BlockPos o;
    private ItemStack r = ItemStack.EMPTY;
    private int w = -1;
    private long Y;
    private long P;
    private int q;
    private int K;
    private boolean R;
    private static final SimpleInventory G = new SimpleInventory(1);

    private void i() {
        if (!this.r.isEmpty()) {
            if (this.w < 54) {
                ((GenericContainerScreenHandler)this.handler).getSlot(this.w).setStackNoCallbacks(this.r);
            }
            this.r = ItemStack.EMPTY;
            this.w = -1;
        }
    }

    private void j(int n2) {
        this.w = n2;
        Slot slot = ((GenericContainerScreenHandler)this.handler).getSlot(n2);
        this.r = (n2 < 54 ? slot : com.blacklist.loader.features.donut.x.displaySlot(this.handler, slot)).getStack().copy();
        if (n2 < 54) {
            slot.setStackNoCallbacks(ItemStack.EMPTY);
        }
        ((GenericContainerScreenHandler)this.handler).setCursorStack(this.r);
        this.Y = System.currentTimeMillis() + 200L;
    }

    private int V(Item item) {
        int n2 = 0;
        for (int i2 = 0; i2 < 45; ++i2) {
            if (!((GenericContainerScreenHandler)this.handler).getSlot(i2).getStack().isOf(item)) continue;
            n2 += ((GenericContainerScreenHandler)this.handler).getSlot(i2).getStack().getCount();
        }
        return n2;
    }

    public mc(GenericContainerScreenHandler genericContainerScreenHandler, PlayerInventory playerInventory, Text text) {
        this(genericContainerScreenHandler, playerInventory, text, null);
    }

    public mc(GenericContainerScreenHandler genericContainerScreenHandler, PlayerInventory playerInventory, Text text, BlockPos blockPos) {
        super(genericContainerScreenHandler, playerInventory, text);
        this.o = blockPos == null ? null : blockPos.toImmutable();
    }

    @Override
    protected void addTooltipSubmenuHandler(TooltipSubmenuHandler tooltipSubmenuHandler) {
    }

    @Override
    public void render(DrawContext drawContext, int n2, int n3, float f2) {
        if (!this.r.isEmpty() && System.currentTimeMillis() >= this.Y) {
            this.i();
        }
        if (this.R && System.currentTimeMillis() >= this.P) {
            this.R = false;
            this.client.setScreen(new b(this.o, ma.Q().U(this.o), this.q, this.K));
            return;
        }
        if (this.client.player != null) {
            ((GenericContainerScreenHandler)this.handler).setCursorStack(this.r.isEmpty() ? this.client.player.playerScreenHandler.getCursorStack() : this.r);
        }
        super.render(drawContext, n2, n3, f2);
        this.drawMouseoverTooltip(drawContext, n2, n3);
    }

    @Override
    protected void drawSlot(DrawContext drawContext, Slot slot, int n2, int n3) {
        if (this.w >= 54 && slot.id == this.w && !this.r.isEmpty()) {
            Slot slot2 = new Slot(G, 0, slot.x, slot.y);
            slot2.id = slot.id;
            super.drawSlot(drawContext, slot2, n2, n3);
        } else {
            super.drawSlot(drawContext, slot, n2, n3);
        }
    }

    @Override
    public boolean mouseClicked(Click click, boolean bl) {
        if (!this.r.isEmpty() || this.R) {
            return true;
        }
        if (KeyCodes.button((Click)click) != 0 && KeyCodes.button((Click)click) != 1) {
            return true;
        }
        for (int i2 = 0; i2 < ((GenericContainerScreenHandler)this.handler).slots.size(); ++i2) {
            Slot slot = (Slot)((GenericContainerScreenHandler)this.handler).slots.get(i2);
            int n2 = this.x + slot.x;
            int n3 = this.y + slot.y;
            if (click.x() < (double)n2 || click.x() >= (double)(n2 + 16) || click.y() < (double)n3 || click.y() >= (double)(n3 + 16)) continue;
            ma ma2 = ma.Q();
            if (i2 < 45 && SpawnerKind.isLoot((Item)slot.getStack().getItem())) {
                int n4;
                boolean bl2;
                boolean bl3 = bl2 = this.client.options.sneakKey.isPressed() || this.client.player.isSneaking();
                int n5 = bl2 ? ma2.q(slot.getStack().getItem(), slot.getStack().getCount()) : (n4 = ma2.g(slot.getStack().getItem(), KeyCodes.button((Click)click) == 1 ? 1 : slot.getStack().getCount()));
                if (n4 > 0) {
                    slot.getStack().decrement(n4);
                }
            } else if ((i2 == 48 || i2 == 50) && this.client.player.playerScreenHandler.getCursorStack().isEmpty()) {
                int n6;
                SpawnerKind spawnerKind = ma2.U(this.o);
                int n7 = this.V(spawnerKind.primary);
                if (n7 + (n6 = this.V(spawnerKind.secondary)) == 0) {
                    this.j(i2);
                    if (i2 == 48) {
                        SpawnerFeedback.show((Text)Text.literal("Spawner has no loot").formatted(Formatting.RED), (boolean)true);
                    }
                } else if (i2 == 48) {
                    this.j(i2);
                    this.q = n7;
                    this.K = n6;
                    this.P = this.Y + 50L;
                    this.R = true;
                }
            } else if (i2 == 49 && this.client.player.playerScreenHandler.getCursorStack().isEmpty()) {
                this.j(i2);
            } else if (i2 < 54) {
                ma2.t(i2);
            } else if (i2 >= 54 && !com.blacklist.loader.features.donut.x.displaySlot(this.handler, slot).getStack().isEmpty() && this.client.player.playerScreenHandler.getCursorStack().isEmpty()) {
                this.j(i2);
            }
            if (this.client.player == null) break;
            ((GenericContainerScreenHandler)this.handler).setCursorStack(this.r.isEmpty() ? this.client.player.playerScreenHandler.getCursorStack() : this.r);
            break;
        }
        return true;
    }

    @Override
    protected void onMouseClick(Slot slot, int n2, int n3, SlotActionType slotActionType) {
    }

    @Override
    public void close() {
        this.client.setScreen(null);
        com.blacklist.loader.features.donut.w.o(this.o);
    }

    @Override
    public void removed() {
        this.i();
    }
}

