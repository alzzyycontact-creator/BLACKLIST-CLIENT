package com.blacklist.module.modules.bot;

import com.blacklist.control.ControlServices;
import com.blacklist.mixin.CombatKeyAccessor;
import com.blacklist.module.modules.player.MiddleClickFriend;
import java.lang.reflect.Field;
import java.lang.reflect.Proxy;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.screen.slot.SlotActionType;

/** Shared reflective adapter for Noble's intermediary-namespace upstream engines. */
final class NobleBotSupport {
    private NobleBotSupport() {}

    static boolean packagedRuntime() {
        // Loom remaps this class literal in the distributed JAR. In a named dev
        // runtime the bundled intermediary classes cannot link, so fail closed.
        // This check prevents a NoClassDefFoundError from taking down a world.
        return MinecraftClient.class.getName().equals("net.minecraft.class_310");
    }

    static Class<?> load(String name) throws ClassNotFoundException {
        return Class.forName(name, true, NobleBotSupport.class.getClassLoader());
    }

    static Object enumValue(Class<?> enumType, String name) {
        for (Object constant : enumType.getEnumConstants()) {
            if (((Enum<?>) constant).name().equalsIgnoreCase(name)) return constant;
        }
        throw new IllegalArgumentException("Unknown " + enumType.getSimpleName() + ": " + name);
    }

    static void set(Object target, String field, Object value) throws ReflectiveOperationException {
        Field declared = target.getClass().getField(field);
        declared.set(target, value);
    }

    static Object get(Object target, String field) throws ReflectiveOperationException {
        return target.getClass().getField(field).get(target);
    }

    static void setEnum(Object target, String field, String value) throws ReflectiveOperationException {
        Field declared = target.getClass().getField(field);
        declared.set(target, enumValue(declared.getType(), value));
    }

    static void setBoolean(Object target, String field, boolean value) throws ReflectiveOperationException {
        set(target, field, value);
    }

    static void key(KeyBinding binding, boolean pressed) {
        if (binding != null) binding.setPressed(pressed);
    }

    static void click(KeyBinding binding) {
        if (binding == null) return;
        CombatKeyAccessor accessor = (CombatKeyAccessor) binding;
        accessor.blacklistSetClickCount(accessor.blacklistClickCount() + 1);
    }

    static void releaseInputs(MinecraftClient client) {
        if (client == null || client.options == null) return;
        key(client.options.forwardKey, false);
        key(client.options.backKey, false);
        key(client.options.leftKey, false);
        key(client.options.rightKey, false);
        key(client.options.jumpKey, false);
        key(client.options.sneakKey, false);
        key(client.options.sprintKey, false);
        key(client.options.useKey, false);
        key(client.options.attackKey, false);
    }

    static Object createHost(ClassLoader loader, Class<?> hostType) {
        MiddleClickFriend friends = ControlServices.module(MiddleClickFriend.class);
        return Proxy.newProxyInstance(loader, new Class<?>[]{hostType}, (proxy, method, args) -> {
            String name = method.getName();
            if (name.equals("toString")) return "BlackList Noble host";
            if (name.equals("hashCode")) return System.identityHashCode(proxy);
            if (name.equals("equals")) return proxy == args[0];
            MinecraftClient client = MinecraftClient.getInstance();
            ClientPlayerEntity player = client.player;
            return switch (name) {
                case "player" -> player;
                case "level" -> client.world;
                case "players" -> {
                    if (client.world == null || player == null) yield List.of();
                    yield client.world.getPlayers().stream()
                            .filter(other -> other != player && other.isAlive() && !other.isSpectator())
                            .filter(other -> friends == null || !friends.isFriend(other.getName().getString()))
                            .toList();
                }
                case "crosshair" -> client.crosshairTarget;
                case "pick" -> {
                    client.gameRenderer.updateCrosshairTarget(1.0f);
                    yield null;
                }
                case "missTime" -> player == null ? Integer.MAX_VALUE
                        : (int) Math.ceil((1.0 - player.getAttackCooldownProgress(0.0f)) * 20.0);
                case "menuOpen" -> client.currentScreen != null;
                case "inventoryOpen" -> player != null && client.currentScreen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen;
                case "closeInventory" -> {
                    if (player != null) player.closeHandledScreen();
                    yield null;
                }
                case "focused" -> client.isWindowFocused();
                case "inventoryClick" -> {
                    if (client.interactionManager != null && player != null && args != null && args.length == 2
                            && client.currentScreen instanceof net.minecraft.client.gui.screen.ingame.InventoryScreen) {
                        int slot = (Integer) args[0];
                        int button = (Integer) args[1];
                        client.interactionManager.clickSlot(player.currentScreenHandler.syncId, slot, button,
                                SlotActionType.SWAP, player);
                    }
                    yield null;
                }
                case "apply" -> {
                    applyControls(client, args == null ? null : args[0]);
                    yield null;
                }
                case "nanos" -> System.nanoTime();
                case "partialTick" -> client.getRenderTickCounter().getTickProgress(false);
                case "sensitivity" -> client.options.getMouseSensitivity().getValue();
                default -> throw new UnsupportedOperationException("Noble host method " + name);
            };
        });
    }

    private static void applyControls(MinecraftClient client, Object controls) {
        if (controls == null || client.options == null) return;
        try {
            key(client.options.forwardKey, bool(controls, "forward"));
            key(client.options.backKey, bool(controls, "back"));
            key(client.options.leftKey, bool(controls, "left"));
            key(client.options.rightKey, bool(controls, "right"));
            key(client.options.jumpKey, bool(controls, "jump"));
            key(client.options.sneakKey, bool(controls, "sneak"));
            key(client.options.sprintKey, bool(controls, "sprint"));
            key(client.options.useKey, bool(controls, "use"));
            key(client.options.attackKey, bool(controls, "attack"));
            if (client.currentScreen != null || client.player == null || client.interactionManager == null) return;
            int attacks = integer(controls, "attackClicks");
            int uses = integer(controls, "useClicks");
            for (int i = 0; i < attacks; i++) client.doAttack();
            for (int i = 0; i < uses; i++) client.doItemUse();
            if (bool(controls, "swapHands")) click(client.options.swapHandsKey);
            if (bool(controls, "openInventory")) click(client.options.inventoryKey);
        } catch (ReflectiveOperationException error) {
            throw new IllegalStateException("Cannot read Noble controls", error);
        }
    }

    private static Field controlField(Object controls, String name) throws ReflectiveOperationException {
        Field field = controls.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static boolean bool(Object controls, String name) throws ReflectiveOperationException {
        return controlField(controls, name).getBoolean(controls);
    }

    private static int integer(Object controls, String name) throws ReflectiveOperationException {
        return controlField(controls, name).getInt(controls);
    }
}
