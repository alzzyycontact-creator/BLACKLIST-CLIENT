/*
 * Decompiled with CFR 0.152.
 */
package net.nobleclient.upstream.smp;

import java.lang.Double;
import java.lang.MatchException;
import java.lang.Math;
import java.lang.Object;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.PriorityQueue;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FluidFillable;
import net.minecraft.data.loottable.vanilla.VanillaChestLootTableGenerator;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.BlockView;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.nobleclient.upstream.smp.Aim;

final class Nav {
    Nav() {
    }

    static boolean hazard(BlockState s) {
        return s.isOf(Blocks.COBWEB) || s.isIn(BlockTags.FIRE) || s.isIn(BlockTags.CAMPFIRES) || s.isOf(Blocks.MAGMA_BLOCK) || s.isOf(Blocks.CACTUS) || s.isOf(Blocks.SWEET_BERRY_BUSH) || s.isOf(Blocks.POWDER_SNOW) || s.getFluidState().isIn(FluidTags.LAVA);
    }

    static boolean passable(BlockView w, BlockPos pos) {
        BlockState s = w.getBlockState(pos);
        return s.getCollisionShape(w, pos).isEmpty() && !Nav.hazard(s);
    }

    static boolean solid(BlockView w, BlockPos pos) {
        return !w.getBlockState(pos).getCollisionShape(w, pos).isEmpty();
    }

    static boolean clear(BlockView w, BlockPos feet) {
        return Nav.passable(w, feet) && Nav.passable(w, feet.up());
    }

    static boolean standable(BlockView w, BlockPos feet) {
        return Nav.clear(w, feet) && Nav.solid(w, feet.down()) && !Nav.hazard(w.getBlockState(feet.down()));
    }

    static boolean headroom(PlayerEntity p) {
        return Nav.passable((BlockView)p.getEntityWorld(), BlockPos.ofFloored((double)p.getX(), (double)(p.getY() + 2.1), (double)p.getZ()));
    }

    static BlockPos webAt(Entity e) {
        Box b = e.getBoundingBox().contract(0.001);
        for (BlockPos pos : BlockPos.iterate((int)MathHelper.floor((double)b.minX), (int)MathHelper.floor((double)b.minY), (int)MathHelper.floor((double)b.minZ), (int)MathHelper.floor((double)b.maxX), (int)MathHelper.floor((double)b.maxY), (int)MathHelper.floor((double)b.maxZ))) {
            if (!e.getEntityWorld().getBlockState(pos).isOf(Blocks.COBWEB)) continue;
            return pos.toImmutable();
        }
        return null;
    }

    static boolean inWeb(Entity e) {
        return Nav.webAt(e) != null;
    }

    static Vec3d safeDir(PlayerEntity p, double mx, double mz) {
        double len = Math.sqrt((double)(mx * mx + mz * mz));
        if (len < 1.0E-4) {
            return Vec3d.ZERO;
        }
        mx /= len;
        mz /= len;
        for (int turn : new int[]{0, 35, -35, 70, -70, 110, -110}) {
            double z;
            double s;
            double r = Math.toRadians((double)turn);
            double c = Math.cos((double)r);
            double x = mx * c - mz * (s = Math.sin((double)r));
            if (!Nav.safeAhead(p, x, z = mx * s + mz * c)) continue;
            return new Vec3d(x, 0.0, z);
        }
        return Vec3d.ZERO;
    }

    static boolean bodySafe(World w, double x, double y, double z) {
        return Nav.bodySafe(w, x, y, z, 0.4);
    }

    static boolean bodySafe(World w, double x, double y, double z, double halfWidth) {
        for (BlockPos b : BlockPos.iterate((int)MathHelper.floor((double)(x - halfWidth)), (int)MathHelper.floor((double)(y + 0.01)), (int)MathHelper.floor((double)(z - halfWidth)), (int)MathHelper.floor((double)(x + halfWidth)), (int)MathHelper.floor((double)(y + 1.8)), (int)MathHelper.floor((double)(z + halfWidth)))) {
            if (!Nav.hazard(w.getBlockState(b))) continue;
            return false;
        }
        return true;
    }

    static Vec3d webPush(PlayerEntity p) {
        double px = 0.0;
        double pz = 0.0;
        for (BlockPos b : BlockPos.iterate((BlockPos)p.getBlockPos().add(-2, 0, -2), (BlockPos)p.getBlockPos().add(2, 1, 2))) {
            double dz;
            double dx;
            double dist;
            if (!p.getEntityWorld().getBlockState(b).isOf(Blocks.COBWEB) || !((dist = Math.sqrt((double)((dx = p.getX() - ((double)b.getX() + 0.5)) * dx + (dz = p.getZ() - ((double)b.getZ() + 0.5)) * dz))) < 2.2) || !(dist > 0.001)) continue;
            px += dx / dist * (2.2 - dist);
            pz += dz / dist * (2.2 - dist);
        }
        return new Vec3d(px, 0.0, pz);
    }

    private static boolean safeAhead(PlayerEntity p, double x, double z) {
        World w = p.getEntityWorld();
        for (double dist : new double[]{0.6, 1.2}) {
            if (!Nav.bodySafe(w, p.getX() + x * dist, p.getY(), p.getZ() + z * dist)) {
                return false;
            }
            BlockPos feet = BlockPos.ofFloored((double)(p.getX() + x * dist), (double)(p.getY() + 0.01), (double)(p.getZ() + z * dist));
            if (!Nav.passable((BlockView)w, feet)) {
                if (Nav.passable((BlockView)w, feet.up()) && Nav.passable((BlockView)w, feet.up(2))) continue;
                return false;
            }
            if (!Nav.passable((BlockView)w, feet.up())) {
                return false;
            }
            boolean floor = false;
            for (int k = 1; k <= 4 && !floor; ++k) {
                BlockPos b = feet.down(k);
                BlockState s = w.getBlockState(b);
                if (Nav.hazard(s)) {
                    return false;
                }
                floor = !s.getCollisionShape((BlockView)w, b).isEmpty();
            }
            if (floor) continue;
            return false;
        }
        return true;
    }

    static boolean walkLine(World w, Vec3d from, Vec3d to) {
        double dx = to.x - from.x;
        double dz = to.z - from.z;
        double len = Math.sqrt((double)(dx * dx + dz * dz));
        if (len < 0.001) {
            return true;
        }
        double sx = -dz / len * 0.3;
        double sz = dx / len * 0.3;
        int steps = Math.max((int)1, (int)((int)Math.ceil((double)(len / 0.4))));
        int y = MathHelper.floor((double)(from.y + 0.01));
        for (int i = 1; i <= steps; ++i) {
            double t = (double)i / (double)steps;
            double x = from.x + dx * t;
            double z = from.z + dz * t;
            BlockPos c = BlockPos.ofFloored((double)x, (double)y, (double)z);
            if (!Nav.standable((BlockView)w, c)) {
                if (Nav.standable((BlockView)w, c.up())) {
                    ++y;
                } else if (Nav.standable((BlockView)w, c.down())) {
                    --y;
                } else if (Nav.clear((BlockView)w, c) && Nav.standable((BlockView)w, c.down(2))) {
                    y -= 2;
                } else {
                    return false;
                }
            }
            for (int side = -1; side <= 1; side += 2) {
                BlockPos e = BlockPos.ofFloored((double)(x + sx * (double)side), (double)y, (double)(z + sz * (double)side));
                if (Nav.clear((BlockView)w, e) || Nav.standable((BlockView)w, e.up())) continue;
                return false;
            }
        }
        return true;
    }

    static boolean webInPath(PlayerEntity p, double dx, double dz, double dist) {
        double len = Math.sqrt((double)(dx * dx + dz * dz));
        if (len > 1.0E-4) {
            dx /= len;
            dz /= len;
        }
        Box body = p.getBoundingBox().stretch(0.0, 1.3, 0.0);
        for (double s = 0.0; s <= dist; s += 0.25) {
            Box b = body.offset(dx * s, 0.0, dz * s);
            for (BlockPos pos : BlockPos.iterate((int)MathHelper.floor((double)b.minX), (int)MathHelper.floor((double)b.minY), (int)MathHelper.floor((double)b.minZ), (int)MathHelper.floor((double)b.maxX), (int)MathHelper.floor((double)b.maxY), (int)MathHelper.floor((double)b.maxZ))) {
                if (!p.getEntityWorld().getBlockState(pos).isOf(Blocks.COBWEB)) continue;
                return true;
            }
        }
        return false;
    }

    static BlockHitResult clip(PlayerEntity p, RaycastContext.FluidHandling fluid) {
        Vec3d eye = p.getEyePos();
        Vec3d end = eye.add(p.getRotationVec(1.0f).multiply(p.getBlockInteractionRange()));
        return p.getEntityWorld().raycast(new RaycastContext(eye, end, RaycastContext.ShapeType.OUTLINE, fluid, (Entity)p));
    }

    static Spot webSpot(PlayerEntity p, Entity t, double lead) {
        World w = p.getEntityWorld();
        Box body = t.getBoundingBox();
        Box tb = Nav.predicted(t, lead);
        int fy = MathHelper.floor((double)(tb.minY + 0.01));
        int midX = MathHelper.floor((double)((tb.minX + tb.maxX) / 2.0));
        int midZ = MathHelper.floor((double)((tb.minZ + tb.maxZ) / 2.0));
        Vec3d me = p.getEntityPos();
        Vec3d soon = me.add(p.getVelocity().multiply(6.0));
        Spot best = null;
        double bestAngle = Double.MAX_VALUE;
        for (int x = MathHelper.floor((double)tb.minX); x <= MathHelper.floor((double)tb.maxX); ++x) {
            for (int z = MathHelper.floor((double)tb.minZ); z <= MathHelper.floor((double)tb.maxZ); ++z) {
                double a;
                Spot s;
                BlockPos web = Nav.webBlock(w, x, fy, z);
                if (web == null || Nav.flat(web, me) < 1.8 || Nav.flat(web, soon) < 1.6 || Nav.washedAway(w, web) || (s = Nav.faceSpot(p, web.down(), Direction.UP, body.expand(0.05))) == null || !((a = Nav.angleTo(p, s.aim()) + (double)(x == midX && z == midZ ? 0 : 20)) < bestAngle)) continue;
                bestAngle = a;
                best = s;
            }
        }
        return best;
    }

    private static BlockPos webBlock(World w, int x, int fy, int z) {
        for (int dy = 0; dy >= -2; --dy) {
            BlockPos c = new BlockPos(x, fy + dy, z);
            if (!w.getBlockState(c).isReplaceable()) {
                return null;
            }
            if (!w.getBlockState(c.down()).isSideSolidFullSquare((BlockView)w, c.down(), Direction.UP)) continue;
            return c;
        }
        return null;
    }

    static Spot webSpotAt(PlayerEntity p, Vec3d feet, Box avoid) {
        World w = p.getEntityWorld();
        BlockPos web = Nav.webBlock(w, MathHelper.floor((double)feet.x), MathHelper.floor((double)(feet.y + 0.01)), MathHelper.floor((double)feet.z));
        if (web == null || Nav.flat(web, p.getEntityPos()) < 1.8 || Nav.washedAway(w, web)) {
            return null;
        }
        return Nav.faceSpot(p, web.down(), Direction.UP, avoid);
    }

    static boolean washedAway(World w, BlockPos pos) {
        if (!w.getFluidState(pos).isEmpty() || !w.getFluidState(pos.up()).isEmpty()) {
            return true;
        }
        for (Direction d : Direction.Type.HORIZONTAL) {
            if (w.getFluidState(pos.offset(d)).isEmpty()) continue;
            return true;
        }
        return false;
    }

    static boolean sourceNextTo(World w, BlockPos pos) {
        if (!w.getFluidState(pos.up()).isEmpty()) {
            return true;
        }
        for (Direction d : Direction.Type.HORIZONTAL) {
            if (!w.getFluidState(pos.offset(d)).isStill()) continue;
            return true;
        }
        return false;
    }

    static Box predicted(Entity t, double ticks) {
        if (!t.isOnGround()) {
            return Nav.landing(t);
        }
        return t.getBoundingBox().offset((t.getX() - t.lastX) * ticks, 0.0, (t.getZ() - t.lastZ) * ticks);
    }

    static Box landing(Entity t) {
        Box box = t.getBoundingBox();
        if (t.isOnGround()) {
            return box;
        }
        Vec3d v = new Vec3d(t.getX() - t.lastX, t.getY() - t.lastY, t.getZ() - t.lastZ);
        for (int i = 0; i < 30; ++i) {
            v = new Vec3d(v.x * 0.91, (v.y - 0.08) * 0.98, v.z * 0.91);
            Box next = box.offset(v);
            if (!t.getEntityWorld().isSpaceEmpty(t, next)) {
                return box.offset(v.x, 0.0, v.z);
            }
            box = next;
        }
        return box;
    }

    static Spot intoSpot(PlayerEntity p, BlockPos fluid, Box avoid) {
        Spot best = null;
        for (Direction d : Direction.values()) {
            Spot f;
            BlockPos n = fluid.offset(d);
            BlockState s = p.getEntityWorld().getBlockState(n);
            if (s.isReplaceable() || s.getBlock() instanceof FluidFillable || (f = Nav.faceSpot(p, n, d.getOpposite(), avoid)) == null || best != null && !(Nav.angleTo(p, f.aim()) < Nav.angleTo(p, best.aim()))) continue;
            best = f;
        }
        return best;
    }

    static BlockPos cover(PlayerEntity p, Entity t) {
        BlockHitResult h = p.getEntityWorld().raycast(new RaycastContext(p.getEyePos(), t.getEyePos(), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, (Entity)p));
        if (h.getType() != HitResult.Type.BLOCK || h.getPos().distanceTo(p.getEyePos()) >= p.getBlockInteractionRange() - 0.3) {
            return null;
        }
        BlockState s = p.getEntityWorld().getBlockState(h.getBlockPos());
        boolean theirWeb = s.isOf(Blocks.COBWEB) && t.getBoundingBox().intersects(new Box(h.getBlockPos()));
        return s.isIn(BlockTags.LEAVES) || theirWeb ? h.getBlockPos() : null;
    }

    static boolean clearShot(PlayerEntity p, Entity t) {
        return p.getEntityWorld().raycast(new RaycastContext(p.getEyePos(), t.getEyePos(), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, (Entity)p)).getType() == HitResult.Type.MISS;
    }

    static Spot lavaSpot(PlayerEntity p, BlockPos web) {
        if (!p.getEntityWorld().getBlockState(web.up()).isAir()) {
            return null;
        }
        return Nav.faceSpot(p, web, Direction.UP, null);
    }

    private static Spot faceSpot(PlayerEntity p, BlockPos block, Direction face, Box avoid) {
        Vec3d eye = p.getEyePos();
        double reach = p.getBlockInteractionRange() - 0.1;
        Spot best = null;
        double bestAngle = Double.MAX_VALUE;
        for (int i = 0; i < 4; ++i) {
            for (int k = 0; k < 4; ++k) {
                double a;
                Vec3d pt;
                double u = 0.14 + (double)i * 0.24;
                double v = 0.14 + (double)k * 0.24;
                switch (face.getAxis()) {
                    default: {
                        throw new MatchException(null, null);
                    }
                    case Y: {
                        Vec3d VanillaChestLootTableGenerator = new Vec3d((double)block.getX() + u, (double)(block.getY() + (face == Direction.UP ? 1 : 0)), (double)block.getZ() + v);
                        break;
                    }
                    case X: {
                        Vec3d VanillaChestLootTableGenerator = new Vec3d((double)(block.getX() + (face == Direction.EAST ? 1 : 0)), (double)block.getY() + u, (double)block.getZ() + v);
                        break;
                    }
                    case Z: {
                        Vec3d VanillaChestLootTableGenerator = pt = new Vec3d((double)block.getX() + u, (double)block.getY() + v, (double)(block.getZ() + (face == Direction.SOUTH ? 1 : 0)));
                    }
                }
                if (pt.distanceTo(eye) > reach || avoid != null && avoid.raycast(eye, pt).isPresent()) continue;
                Vec3d past = pt.add(pt.subtract(eye).normalize().multiply(0.05));
                BlockHitResult h = p.getEntityWorld().raycast(new RaycastContext(eye, past, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, (Entity)p));
                if (h.getType() != HitResult.Type.BLOCK || !h.getBlockPos().equals((Object)block) || h.getSide() != face || !((a = Nav.angleTo(p, pt)) < bestAngle)) continue;
                bestAngle = a;
                best = new Spot(block, face, pt);
            }
        }
        return best;
    }

    private static double flat(BlockPos b, Vec3d v) {
        return Math.sqrt((double)(MathHelper.square((double)((double)b.getX() + 0.5 - v.x)) + MathHelper.square((double)((double)b.getZ() + 0.5 - v.z))));
    }

    private static double angleTo(PlayerEntity p, Vec3d pt) {
        float[] a = Aim.angles(p.getEyePos(), pt);
        return Math.abs((float)MathHelper.wrapDegrees((float)(a[0] - p.getYaw()))) + Math.abs((float)(a[1] - p.getPitch()));
    }

    record Spot(BlockPos click, Direction face, Vec3d aim) {
    }

    static final class Path {
        private List<BlockPos> nodes = List.of();
        private int index;
        private int madeAt = -1000;
        private BlockPos goal = BlockPos.ORIGIN;

        Path() {
        }

        void reset() {
            this.nodes = List.of();
            this.madeAt = -1000;
        }

        Vec3d next(PlayerEntity p, Entity target, int now) {
            return this.nextTo(p, target.getBlockPos(), now);
        }

        Vec3d nextTo(PlayerEntity p, BlockPos spot, int now) {
            World w = p.getEntityWorld();
            BlockPos to = Path.ground(w, spot);
            if (now - this.madeAt > 20 || to.getManhattanDistance((Vec3i)this.goal) > 2) {
                this.nodes = Path.find(w, Path.ground(w, p.getBlockPos()), to, 2500);
                this.index = 0;
                this.madeAt = now;
                this.goal = to;
            }
            if (this.nodes.isEmpty()) {
                return null;
            }
            while (this.index < this.nodes.size() - 1 && Path.reached(p, (BlockPos)this.nodes.get(this.index))) {
                ++this.index;
            }
            int pick = this.index;
            int j = this.index + 1;
            while (j < Math.min((int)this.nodes.size(), (int)(this.index + 5)) && ((BlockPos)this.nodes.get(j)).getY() == ((BlockPos)this.nodes.get(this.index)).getY() && Nav.walkLine(w, p.getEntityPos(), Vec3d.ofBottomCenter((Vec3i)((Vec3i)this.nodes.get(j))))) {
                pick = j++;
            }
            return Vec3d.ofBottomCenter((Vec3i)((Vec3i)this.nodes.get(pick)));
        }

        boolean wantsJump(PlayerEntity p) {
            if (this.nodes.isEmpty() || this.index >= this.nodes.size()) {
                return false;
            }
            BlockPos n = (BlockPos)this.nodes.get(this.index);
            double dx = (double)n.getX() + 0.5 - p.getX();
            double dz = (double)n.getZ() + 0.5 - p.getZ();
            return (double)n.getY() > p.getY() + 0.5 && dx * dx + dz * dz < 2.6;
        }

        private static boolean reached(PlayerEntity p, BlockPos n) {
            double dz;
            double dx = (double)n.getX() + 0.5 - p.getX();
            return dx * dx + (dz = (double)n.getZ() + 0.5 - p.getZ()) * dz < 0.36 && Math.abs((double)((double)n.getY() - p.getY())) < 1.2;
        }

        private static BlockPos ground(World w, BlockPos pos) {
            for (int k = 0; k < 3; ++k) {
                if (!Nav.standable((BlockView)w, pos.down(k))) continue;
                return pos.down(k);
            }
            return pos;
        }

        static List<BlockPos> find(World w, BlockPos start, BlockPos goal, int maxNodes) {
            PriorityQueue open = new PriorityQueue(Comparator.comparingDouble(Node::f));
            HashMap best = new HashMap();
            Node first = new Node(start, null, 0.0, Path.h(start, goal));
            open.add((Object)first);
            best.put((Object)start.asLong(), (Object)0.0);
            Node closest = first;
            int expanded = 0;
            while (!open.isEmpty() && expanded++ < maxNodes) {
                Node n = (Node)((Object)open.poll());
                if (n.g > (Double)best.getOrDefault((Object)n.pos.asLong(), (Object)Double.MAX_VALUE)) continue;
                if (Path.horizontal(n.pos, goal) <= 2.25 && Math.abs((int)(n.pos.getY() - goal.getY())) <= 1) {
                    return Path.build(n);
                }
                if (Path.h(n.pos, goal) < Path.h(closest.pos, goal)) {
                    closest = n;
                }
                for (int dx = -1; dx <= 1; ++dx) {
                    for (int dz = -1; dz <= 1; ++dz) {
                        double g;
                        boolean diagonal;
                        if (dx == 0 && dz == 0) continue;
                        boolean bl = diagonal = dx != 0 && dz != 0;
                        if (diagonal && (!Nav.clear((BlockView)w, n.pos.add(dx, 0, 0)) || !Nav.clear((BlockView)w, n.pos.add(0, 0, dz)))) continue;
                        BlockPos side = n.pos.add(dx, 0, dz);
                        double cost = diagonal ? 1.414 : 1.0;
                        BlockPos m = null;
                        if (Nav.standable((BlockView)w, side)) {
                            m = side;
                        } else if (Nav.passable((BlockView)w, n.pos.up(2)) && Nav.standable((BlockView)w, side.up())) {
                            m = side.up();
                            cost += 0.8;
                        } else if (Nav.clear((BlockView)w, side)) {
                            for (int k = 1; k <= 3; ++k) {
                                if (Nav.standable((BlockView)w, side.down(k))) {
                                    m = side.down(k);
                                    cost += 0.4 * (double)k;
                                    break;
                                }
                                if (!Nav.passable((BlockView)w, side.down(k))) break;
                            }
                        }
                        if (m == null) continue;
                        if (w.getBlockState(m).getFluidState().isIn(FluidTags.WATER)) {
                            cost += 3.0;
                        }
                        if ((g = n.g + cost) >= (Double)best.getOrDefault((Object)m.asLong(), (Object)Double.MAX_VALUE)) continue;
                        best.put((Object)m.asLong(), (Object)g);
                        open.add((Object)new Node(m, n, g, g + Path.h(m, goal)));
                    }
                }
            }
            return closest == first ? List.of() : Path.build(closest);
        }

        private static double horizontal(BlockPos a, BlockPos b) {
            double dx = a.getX() - b.getX();
            double dz = a.getZ() - b.getZ();
            return dx * dx + dz * dz;
        }

        private static double h(BlockPos a, BlockPos b) {
            return Math.sqrt((double)Path.horizontal(a, b)) + (double)Math.abs((int)(a.getY() - b.getY())) * 0.5;
        }

        private static List<BlockPos> build(Node n) {
            ArrayList out = new ArrayList();
            while (n != null) {
                out.add((Object)n.pos);
                n = n.parent;
            }
            Collections.reverse((List)out);
            return out;
        }

        private record Node(BlockPos pos, Node parent, double g, double f) {
        }
    }
}
