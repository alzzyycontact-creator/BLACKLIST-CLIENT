package com.blacklist.module.modules.finding;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;

/** Groups adjacent packed chunk coordinates without depending on Minecraft bootstrap. */
final class ChunkClusters {
    private ChunkClusters() {}
    static long pack(int x, int z) { return (x & 0xffffffffL) | ((long) z << 32); }
    static int x(long packed) { return (int) packed; }
    static int z(long packed) { return (int) (packed >> 32); }
    static Set<Long> merge(Set<Long> chunks, int radius) {
        Set<Long> remaining = new HashSet<>(chunks);
        Set<Long> result = new HashSet<>();
        ArrayDeque<Long> queue = new ArrayDeque<>();
        while (!remaining.isEmpty()) {
            long first = remaining.iterator().next();
            remaining.remove(first); queue.add(first);
            long sumX = 0, sumZ = 0; int size = 0;
            while (!queue.isEmpty()) {
                long key = queue.remove();
                int x = x(key), z = z(key);
                sumX += x; sumZ += z; size++;
                for (int dx = -radius; dx <= radius; dx++) for (int dz = -radius; dz <= radius; dz++) {
                    long neighbor = pack(x + dx, z + dz);
                    if (remaining.remove(neighbor)) queue.add(neighbor);
                }
            }
            result.add(pack((int)Math.round((double)sumX / size), (int)Math.round((double)sumZ / size)));
        }
        return Set.copyOf(result);
    }
}
