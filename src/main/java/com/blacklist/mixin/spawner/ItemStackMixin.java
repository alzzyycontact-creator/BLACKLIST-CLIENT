/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.item.Item$TooltipContext
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.tooltip.TooltipType
 *  net.minecraft.text.Text
 *  net.minecraft.component.DataComponentTypes
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package com.blacklist.mixin.spawner;

import com.blacklist.spawner.RealItemProtection;
import com.blacklist.spawner.ShulkerPreviewContext;
import com.blacklist.spawner.SpawnerHooks;
import com.blacklist.spawner.SpawnerKind;
import com.blacklist.spawner.VisibleBoneStacks;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.component.DataComponentTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={ItemStack.class})
public abstract class ItemStackMixin
implements RealItemProtection.StackFlag,
VisibleBoneStacks.Flag {
    @Unique
    private boolean c;
    @Unique
    private boolean d;
    @Unique
    private boolean s;

    @Override
    public boolean fakeSpawner$isPreview() {
        return this.s;
    }

    @Override
    public void fakeSpawner$setPreview(boolean bl) {
        this.s = bl;
    }

    @Override
    public boolean fakeElytra$isRealPurchase() {
        return this.c;
    }

    @Override
    public void fakeElytra$setRealPurchase(boolean bl) {
        this.c = bl;
    }

    @Override
    public boolean fakeSpawner$isWithdrawnBone() {
        return this.d;
    }

    @Override
    public void fakeSpawner$setWithdrawnBone(boolean bl) {
        this.d = bl;
    }

    @Inject(method={"copy", "copyWithCount", "split"}, at={@At(value="RETURN")})
    private void fakeSpawner$copyFlags(CallbackInfoReturnable<ItemStack> callbackInfoReturnable) {
        RealItemProtection.mark((ItemStack)callbackInfoReturnable.getReturnValue(), this.c);
        VisibleBoneStacks.mark((ItemStack)callbackInfoReturnable.getReturnValue(), this.d);
        if (this.s) {
            RealItemProtection.preview((ItemStack)callbackInfoReturnable.getReturnValue());
        }
    }

    @Inject(method={"getName"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$name(CallbackInfoReturnable<Text> callbackInfoReturnable) {
        ItemStack itemStack = (ItemStack)(Object)this;
        if (SpawnerHooks.spoofs(itemStack)) {
            callbackInfoReturnable.setReturnValue(SpawnerHooks.spawnerName(itemStack));
        }
    }

    @Inject(method={"hasGlint"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$glint(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
        // Custom Glint runs first: it is a cosmetic the player asked for explicitly, and a
        // spoofed spawner keeps its own answer only when the module is off. Both read the
        // live module state, so toggling either in-game takes effect on the next frame.
        Boolean glint = com.blacklist.render.ItemGlint.glintOverride((ItemStack)(Object)this);
        if (glint != null) {
            callbackInfoReturnable.setReturnValue(glint);
            return;
        }
        if (SpawnerHooks.spoofs((ItemStack)(Object)this)) {
            callbackInfoReturnable.setReturnValue(SpawnerHooks.showsGlint());
        }
    }

    @Inject(method={"getTooltip"}, at={@At(value="HEAD")}, cancellable=true)
    private void fakeSpawner$tooltip(Item.TooltipContext tooltipContext, PlayerEntity playerEntity, TooltipType tooltipType, CallbackInfoReturnable<List<Text>> callbackInfoReturnable) {
        ItemStack itemStack = (ItemStack)(Object)this;
        if (SpawnerHooks.spoofs(itemStack)) {
            ArrayList<Text> arrayList = new ArrayList<Text>();
            arrayList.add(SpawnerHooks.spawnerName(itemStack));
            arrayList.addAll(SpawnerHooks.spoofedLore(itemStack, !ShulkerPreviewContext.isRenderingPreviewTooltip(), tooltipType != null && tooltipType.isAdvanced()));
            callbackInfoReturnable.setReturnValue(arrayList);
        } else if (SpawnerHooks.spoofsContainerWorth(itemStack)) {
            callbackInfoReturnable.setReturnValue(SpawnerHooks.containerWorthTooltip(itemStack, false));
        }
    }

    @Inject(method={"getTooltip"}, at={@At(value="RETURN")}, cancellable=true)
    private void fakeSpawner$worth(Item.TooltipContext tooltipContext, PlayerEntity playerEntity, TooltipType tooltipType, CallbackInfoReturnable<List<Text>> callbackInfoReturnable) {
        long l;
        ItemStack itemStack = (ItemStack)(Object)this;
        if (!SpawnerHooks.active() || SpawnerHooks.auctionHouseItem(itemStack) || ShulkerPreviewContext.isRenderingPreviewTooltip()) {
            return;
        }
        l = SpawnerHooks.sellButton(itemStack) ? SpawnerHooks.sellValue() : (SpawnerKind.isLoot(itemStack.getItem()) || itemStack.contains(DataComponentTypes.CONTAINER) ? SpawnerHooks.itemWorth(itemStack) : 0L);
        if (l <= 0L) {
            return;
        }
        ArrayList<Text> arrayList = new ArrayList<Text>((Collection)callbackInfoReturnable.getReturnValue());
        arrayList.removeIf(text -> {
            String string = text.getString().trim().toLowerCase(Locale.ROOT);
            return string.startsWith("worth:") || string.startsWith("~$") || string.contains("$");
        });
        arrayList.add(Math.min(1, arrayList.size()), SpawnerHooks.preciseWorthLore(l));
        callbackInfoReturnable.setReturnValue(arrayList);
    }
}

