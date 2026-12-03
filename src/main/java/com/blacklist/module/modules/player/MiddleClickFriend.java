/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.PlayerEntity
 *  net.minecraft.util.hit.HitResult
 *  net.minecraft.text.Text
 *  net.minecraft.util.hit.EntityHitResult
 *  org.lwjgl.glfw.GLFW
 */
package com.blacklist.module.modules.player;

import com.blacklist.control.CombatServices;
import com.blacklist.module.Category;
import com.blacklist.module.Module;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class MiddleClickFriend
extends Module {
    private final Set<String> v = new HashSet<String>();
    private boolean O = false;

    public MiddleClickFriend() {
        super("MCFriend", "Middle click a player to add them as a friend", Category.PLAYER, -1);
    }

    @Override
    public void onTick() {
        EntityHitResult entityHitResult;
        Object object;
        HitResult hitResult;
        boolean bl;
        if (!this.isInGame()) {
            return;
        }
        long l = mc.getWindow().getHandle();
        boolean bl2 = bl = GLFW.glfwGetMouseButton((long)l, (int)2) == 1;
        if (bl && !this.O && MiddleClickFriend.mc.currentScreen == null && (hitResult = MiddleClickFriend.mc.crosshairTarget) instanceof EntityHitResult && (object = (entityHitResult = (EntityHitResult)hitResult).getEntity()) instanceof PlayerEntity) {
            PlayerEntity player = (PlayerEntity)object;
            if (this.v.contains(object = player.getName().getString())) {
                this.v.remove(object);
                MiddleClickFriend.mc.player.sendMessage((Text)Text.literal((String)("\u00a78[\u00a7d\u00a7lBlacklist\u00a78] \u00a7cRemoved friend: \u00a7f" + (String)object)), true);
            } else {
                this.v.add((String)object);
                MiddleClickFriend.mc.player.sendMessage((Text)Text.literal((String)("\u00a78[\u00a7d\u00a7lBlacklist\u00a78] \u00a7aAdded friend: \u00a7f" + (String)object)), true);
            }
        }
        this.O = bl;
    }

    public boolean isFriend(String string) {
        if (CombatServices.fakeFriend(string)) {
            return true;
        }
        return this.v.contains(string);
    }

    public Set<String> getFriends() {
        return this.v;
    }
}

