package net.nobleclient.upstream.smp;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.hit.HitResult;
import net.minecraft.world.World;

public interface Host {
    public PlayerEntity player();

    public World level();

    public Iterable<? extends PlayerEntity> players();

    public HitResult crosshair();

    public void pick();

    public int missTime();

    public boolean menuOpen();

    public boolean inventoryOpen();

    public void closeInventory();

    public boolean focused();

    public void inventoryClick(int var1, int var2);

    public void apply(Controls var1);

    public long nanos();

    public float partialTick();

    public double sensitivity();
}
