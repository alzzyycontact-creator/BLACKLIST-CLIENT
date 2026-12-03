/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.util.PlayerInput
 *  net.minecraft.util.math.BlockPos
 */
package com.blacklist.loader;

import com.blacklist.module.Module;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.BlockPos;

public interface OrderRun
extends AutoCloseable {
    public void attach(Host var1, Object var2);

    public void enable();

    public void disable();

    public void tick();

    public void reset();

    public Object progress();

    public boolean running();

    public PlayerInput walkKeys();

    public void ordersMenuContent(int var1);

    public String visitLabel(BlockPos var1);

    @Override
    default public void close() {
        this.disable();
    }

    public static interface Host {
        public Module module();

        public boolean inGame();

        public boolean fill();

        public String mode();

        public String item();

        public int clickDelay();

        public int fillDelay();

        public boolean stopWhenHurt();

        public boolean afk();

        public List<BlockPos> shulkers();

        public Set<BlockPos> full();

        public Map<BlockPos, Integer> room();

        public Set<BlockPos> unavailable();

        public Map<BlockPos, Object> scannedBoxes();

        public boolean resumable();

        public void resumable(boolean var1);

        public void status(String var1);

        public void say(String var1);

        public void sayAlways(String var1);
    }
}

