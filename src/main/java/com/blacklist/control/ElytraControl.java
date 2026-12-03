/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Hand
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EquipmentSlot
 *  net.minecraft.entity.LivingEntity
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.entity.player.PlayerInventory
 *  net.minecraft.entity.projectile.FireworkRocketEntity
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.Items
 *  net.minecraft.util.hit.HitResult$Type
 *  net.minecraft.util.math.Vec3d
 *  net.minecraft.network.packet.Packet
 *  net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket
 *  net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket$Mode
 *  net.minecraft.client.option.KeyBinding
 *  net.minecraft.client.MinecraftClient
 *  net.minecraft.world.RaycastContext
 *  net.minecraft.world.RaycastContext$FluidHandling
 *  net.minecraft.world.RaycastContext$ShapeType
 *  net.minecraft.util.hit.BlockHitResult
 *  net.minecraft.client.network.ClientPlayerEntity
 *  net.minecraft.component.type.FireworksComponent
 *  net.minecraft.component.DataComponentTypes
 */
package com.blacklist.control;

import com.blacklist.control.CombatHotbarReturn;
import com.blacklist.control.CombatServices;
import com.blacklist.control.InteractionController;
import com.blacklist.control.MovementControl;
import com.blacklist.control.Swings;
import com.blacklist.mixin.LungeGameModeAccessor;
import com.blacklist.module.Module;
import com.blacklist.render.BlacklistLog;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.ToIntFunction;
import net.minecraft.util.Hand;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.entity.projectile.FireworkRocketEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.MinecraftClient;
import net.minecraft.world.RaycastContext;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.component.type.FireworksComponent;
import net.minecraft.component.DataComponentTypes;

public final class ElytraControl {
    public static final double NEAR_VIEW = 4.0;
    private final Module p;
    private KeyBinding m;
    private boolean z;
    private boolean s;
    private int W = Integer.MIN_VALUE;
    private Refusal R = Refusal.NONE;
    private int b;
    private boolean Q;
    private static Module U;
    private static Module L;
    private static Module G;
    private static final Item[] e;

    public ElytraControl(Module module) {
        this.p = module;
    }

    public ElytraControl holdRockets(boolean bl) {
        this.Q = bl;
        return this;
    }

    public boolean takeRocket(int n) {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null) {
            return false;
        }
        Rocket rocket = ElytraControl.choose(clientPlayerEntity, n).rocket();
        if (rocket == null) {
            return false;
        }
        if (rocket.hand() == Hand.OFF_HAND || rocket.slot() == clientPlayerEntity.getInventory().getSelectedSlot()) {
            return true;
        }
        if (!CombatHotbarReturn.available(this.p)) {
            return false;
        }
        clientPlayerEntity.getInventory().setSelectedSlot(rocket.slot());
        return true;
    }

    public static void claimFlight(Module module) {
        U = module;
    }

    public static void releaseFlight(Module module) {
        if (U == module) {
            U = null;
        }
    }

    public static Module flightClaimant() {
        Module module = U;
        return module != null && module.isRuntimeActive() ? module : null;
    }

    public static boolean flightClaimedByOther(Module module) {
        Module module2 = U;
        return module2 != null && module2 != module && module2.isRuntimeActive();
    }

    public static void holdChest(Module module) {
        L = module;
    }

    public static void releaseChest(Module module) {
        if (L == module) {
            L = null;
        }
    }

    public static boolean chestHeld() {
        Module module = L;
        return module != null && module.isRuntimeActive();
    }

    public static void holdArmor(Module module) {
        G = module;
    }

    public static void releaseArmor(Module module) {
        if (G == module) {
            G = null;
        }
    }

    public static boolean armorHeld() {
        Module module = G;
        return module != null && module.isRuntimeActive();
    }

    public static int chestRank(ItemStack itemStack) {
        for (int i = 0; i < e.length; ++i) {
            if (!itemStack.isOf(e[i])) continue;
            return e.length - i;
        }
        return 0;
    }

    public static int elytraScore(ItemStack itemStack) {
        return itemStack.isOf(Items.ELYTRA) && !itemStack.willBreakNextUse() ? itemStack.getMaxDamage() - itemStack.getDamage() : 0;
    }

    public static boolean wearingElytra(ClientPlayerEntity clientPlayerEntity) {
        return clientPlayerEntity.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA);
    }

    public static int bestSlot(ClientPlayerEntity clientPlayerEntity, ToIntFunction<ItemStack> toIntFunction, boolean bl) {
        int n = ElytraControl.B(clientPlayerEntity, toIntFunction, 0, 9);
        return n >= 0 || bl ? n : ElytraControl.B(clientPlayerEntity, toIntFunction, 9, 36);
    }

    private static int B(ClientPlayerEntity clientPlayerEntity, ToIntFunction<ItemStack> toIntFunction, int n, int n2) {
        PlayerInventory playerInventory = clientPlayerEntity.getInventory();
        int n3 = -1;
        int n4 = 0;
        for (int i = n; i < n2; ++i) {
            int n5 = toIntFunction.applyAsInt(playerInventory.getStack(i));
            if (n5 <= n4) continue;
            n4 = n5;
            n3 = i;
        }
        return n3;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static boolean wearFromHotbar(MinecraftClient minecraftClient, ClientPlayerEntity clientPlayerEntity, CombatHotbarReturn combatHotbarReturn, int n, int n2) {
        if (n < 0 || n >= 9) {
            return false;
        }
        if (n != clientPlayerEntity.getInventory().getSelectedSlot() && !combatHotbarReturn.take(clientPlayerEntity, n)) {
            return false;
        }
        try {
            boolean bl = minecraftClient.interactionManager.interactItem((PlayerEntity)clientPlayerEntity, Hand.MAIN_HAND).isAccepted();
            if (bl) {
                Swings.use((LivingEntity)clientPlayerEntity, Hand.MAIN_HAND);
            }
            boolean bl2 = bl;
            return bl2;
        }
        finally {
            int n3 = clientPlayerEntity.getInventory().getSelectedSlot();
            if (n2 >= 0) {
                combatHotbarReturn.take(clientPlayerEntity, n2);
            } else if (combatHotbarReturn.owned()) {
                combatHotbarReturn.drop(minecraftClient, true);
            }
            if (n3 != clientPlayerEntity.getInventory().getSelectedSlot()) {
                ((LungeGameModeAccessor)minecraftClient.interactionManager).blacklistSyncCarriedItem();
            }
        }
    }

    public static boolean plainRocket(ItemStack itemStack) {
        if (itemStack == null || !itemStack.isOf(Items.FIREWORK_ROCKET)) {
            return false;
        }
        FireworksComponent fireworksComponent = (FireworksComponent)itemStack.get(DataComponentTypes.FIREWORKS);
        return fireworksComponent == null || fireworksComponent.explosions().isEmpty();
    }

    public static int duration(ItemStack itemStack) {
        FireworksComponent fireworksComponent = itemStack == null ? null : (FireworksComponent)itemStack.get(DataComponentTypes.FIREWORKS);
        return fireworksComponent == null ? 0 : fireworksComponent.flightDuration();
    }

    public static Choice choose(ItemStack itemStack, List<ItemStack> list, int n, int n2) {
        boolean bl;
        boolean bl2 = bl = itemStack != null && itemStack.isOf(Items.FIREWORK_ROCKET) && !ElytraControl.plainRocket(itemStack);
        if (ElytraControl.plainRocket(itemStack)) {
            return new Choice(new Rocket(Hand.OFF_HAND, -1, ElytraControl.duration(itemStack)), false);
        }
        int n3 = -1;
        int n4 = Integer.MIN_VALUE;
        for (int i = 0; i < list.size() && i < 9; ++i) {
            ItemStack itemStack2 = list.get(i);
            if (itemStack2 != null && itemStack2.isOf(Items.FIREWORK_ROCKET) && !ElytraControl.plainRocket(itemStack2)) {
                bl = true;
            }
            if (!ElytraControl.plainRocket(itemStack2)) continue;
            int n5 = ElytraControl.duration(itemStack2);
            int n6 = (n2 > 0 ? (n5 == n2 ? 1000 : -Math.abs(n5 - n2)) : n5) * 10 + (i == n ? 1 : 0);
            if (n6 <= n4) continue;
            n4 = n6;
            n3 = i;
        }
        if (n3 < 0) {
            return new Choice(null, bl);
        }
        return new Choice(new Rocket(Hand.MAIN_HAND, n3, ElytraControl.duration(list.get(n3))), false);
    }

    public static Choice choose(ClientPlayerEntity clientPlayerEntity, int n) {
        PlayerInventory playerInventory = clientPlayerEntity.getInventory();
        ArrayList<ItemStack> arrayList = new ArrayList<ItemStack>(9);
        for (int i = 0; i < 9; ++i) {
            arrayList.add(playerInventory.getStack(i));
        }
        return ElytraControl.choose(clientPlayerEntity.getOffHandStack(), arrayList, playerInventory.getSelectedSlot(), n);
    }

    public static int usableRockets(ClientPlayerEntity clientPlayerEntity) {
        int n = ElytraControl.plainRocket(clientPlayerEntity.getOffHandStack()) ? clientPlayerEntity.getOffHandStack().getCount() : 0;
        for (int i = 0; i < 9; ++i) {
            ItemStack itemStack = clientPlayerEntity.getInventory().getStack(i);
            if (!ElytraControl.plainRocket(itemStack)) continue;
            n += itemStack.getCount();
        }
        return n;
    }

    public static boolean viewBlocked(ClientPlayerEntity clientPlayerEntity, double d) {
        if (d <= 0.0) {
            return false;
        }
        Vec3d vec3d = clientPlayerEntity.getEyePos();
        Vec3d vec3d2 = vec3d.add(clientPlayerEntity.getRotationVector().multiply(d));
        BlockHitResult blockHitResult = clientPlayerEntity.getEntityWorld().raycast(new RaycastContext(vec3d, vec3d2, RaycastContext.ShapeType.COLLIDER, RaycastContext.FluidHandling.NONE, (Entity)clientPlayerEntity));
        return blockHitResult.getType() == HitResult.Type.BLOCK;
    }

    public static boolean boosting(ClientPlayerEntity clientPlayerEntity) {
        return !clientPlayerEntity.getEntityWorld().getEntitiesByClass(FireworkRocketEntity.class, clientPlayerEntity.getBoundingBox().expand(3.0), value -> value.isAlive() && value.getOwner() == clientPlayerEntity && !value.wasShotAtAngle()).isEmpty();
    }

    public boolean hasUsableRocket() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        return clientPlayerEntity != null && ElytraControl.choose(clientPlayerEntity, 0).rocket() != null;
    }

    public void requestRocket(BooleanSupplier booleanSupplier, double d, int n, Runnable runnable) {
        InteractionController.requestUse(this.p, () -> this.useNow(d, n, runnable), booleanSupplier);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public Refusal useNow(double d, int n, Runnable runnable) {
        boolean bl;
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        ClientPlayerEntity clientPlayerEntity = minecraftClient.player;
        if (clientPlayerEntity == null || minecraftClient.interactionManager == null || !InteractionController.allowed(this.p) || clientPlayerEntity.isUsingItem()) {
            return this.r(Refusal.BUSY);
        }
        Choice choice = ElytraControl.choose(clientPlayerEntity, n);
        Rocket rocket = choice.rocket();
        if (rocket == null) {
            return this.r(choice.starsOnly() ? Refusal.STARS_ONLY : Refusal.NO_ROCKET);
        }
        if (ElytraControl.viewBlocked(clientPlayerEntity, d)) {
            return this.r(Refusal.VIEW_BLOCKED);
        }
        PlayerInventory playerInventory = clientPlayerEntity.getInventory();
        int n2 = playerInventory.getSelectedSlot();
        boolean bl2 = bl = rocket.hand() == Hand.MAIN_HAND && rocket.slot() != n2;
        if (bl && !CombatHotbarReturn.available(this.p)) {
            return this.r(Refusal.HOTBAR_BUSY);
        }
        if (bl) {
            playerInventory.setSelectedSlot(rocket.slot());
        }
        try {
            if (minecraftClient.interactionManager.interactItem((PlayerEntity)clientPlayerEntity, rocket.hand()).isAccepted()) {
                Swings.use((LivingEntity)clientPlayerEntity, rocket.hand());
                ++this.b;
                runnable.run();
            }
        }
        finally {
            if (bl && !this.Q && playerInventory.getSelectedSlot() == rocket.slot()) {
                playerInventory.setSelectedSlot(n2);
            }
        }
        if (this.R != Refusal.NONE) {
            BlacklistLog.debug("ElytraControl", "{}: rockets usable again", this.p.getName());
        }
        this.R = Refusal.NONE;
        return Refusal.NONE;
    }

    private Refusal r(Refusal refusal) {
        if (refusal != this.R && refusal != Refusal.BUSY) {
            BlacklistLog.debug("ElytraControl", "{}: no boost, {}", this.p.getName(), refusal.reason);
        }
        this.R = refusal;
        return refusal;
    }

    public Refusal lastRefusal() {
        return this.R;
    }

    public int rocketsUsed() {
        return this.b;
    }

    public void pressJump() {
        this.v(true);
    }

    public void holdJumpReleased() {
        this.v(false);
    }

    public boolean jumpPressedNow() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        return this.s && this.z && clientPlayerEntity != null && clientPlayerEntity.age == this.W;
    }

    public void tick() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (this.s && (clientPlayerEntity == null || clientPlayerEntity.age != this.W)) {
            this.releaseJump();
        }
    }

    private void v(boolean bl) {
        MinecraftClient minecraftClient = MinecraftClient.getInstance();
        this.m = minecraftClient.options.jumpKey;
        this.m.setPressed(bl);
        this.z = bl;
        this.s = true;
        this.W = minecraftClient.player == null ? Integer.MIN_VALUE : minecraftClient.player.age;
    }

    public void releaseJump() {
        if (this.s && this.m != null && this.m.isPressed() == this.z) {
            this.m.setPressed(MovementControl.physicalKeyDown(this.m));
        }
        this.s = false;
        this.m = null;
    }

    public boolean startGlideNow() {
        ClientPlayerEntity clientPlayerEntity = MinecraftClient.getInstance().player;
        if (clientPlayerEntity == null || !clientPlayerEntity.checkGliding()) {
            return false;
        }
        ClientCommandC2SPacket clientCommandC2SPacket = new ClientCommandC2SPacket((Entity)clientPlayerEntity, ClientCommandC2SPacket.Mode.START_FALL_FLYING);
        if (!CombatServices.holdGlideStart(clientCommandC2SPacket)) {
            clientPlayerEntity.networkHandler.sendPacket((Packet)clientCommandC2SPacket);
        }
        BlacklistLog.debug("ElytraControl", "{}: glide started directly", this.p.getName());
        return true;
    }

    public void reset() {
        this.releaseJump();
        this.R = Refusal.NONE;
        this.b = 0;
    }

    public static int ticks(double d) {
        return (int)Math.ceil(Math.max(0.0, d) / 50.0 - 1.0E-9);
    }

    static {
        e = new Item[]{Items.NETHERITE_CHESTPLATE, Items.DIAMOND_CHESTPLATE, Items.IRON_CHESTPLATE, Items.COPPER_CHESTPLATE, Items.GOLDEN_CHESTPLATE, Items.CHAINMAIL_CHESTPLATE, Items.LEATHER_CHESTPLATE};
    }

    public static enum Refusal {

        NONE("used"),
        NO_ROCKET("no rocket in the offhand or hotbar"),
        STARS_ONLY("only rockets with firework stars, which hurt when boosting"),
        VIEW_BLOCKED("a block is right in front of the view"),
        HOTBAR_BUSY("another module is using the hotbar"),
        BUSY("the hands or the world are busy");
        public final String reason;

        private Refusal(String string2) {
            this.reason = string2;
        }

    }

    public record Choice(Rocket rocket, boolean starsOnly) {
    }

    public record Rocket(Hand hand, int slot, int duration) {
    }
}

