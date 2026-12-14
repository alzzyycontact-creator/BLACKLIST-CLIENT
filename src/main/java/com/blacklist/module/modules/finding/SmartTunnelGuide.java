package com.blacklist.module.modules.finding;



import com.blacklist.basefinding.HudElement;
import com.blacklist.basefinding.TunnelRoutePredictor;
import com.blacklist.basefinding.DonutGoliaths;
import com.blacklist.basefinding.SeedPockets;
import com.blacklist.basefinding.SeedCaves;
import com.blacklist.basefinding.HudBox;
import com.blacklist.basefinding.Notifications;
import com.blacklist.basefinding.Finds;
import com.blacklist.basefinding.Look;
import com.blacklist.module.Category;

import com.blacklist.basefinding.BaseModule;
import com.blacklist.basefinding.BaseSetting;





import com.blacklist.basefinding.Projector;

import com.blacklist.basefinding.WorldGfx;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.AbstractFurnaceBlock;
import net.minecraft.block.AbstractSignBlock;
import net.minecraft.block.AbstractTorchBlock;
import net.minecraft.block.AnvilBlock;
import net.minecraft.block.BarrelBlock;
import net.minecraft.block.BeaconBlock;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BellBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.BrewingStandBlock;
import net.minecraft.block.ChestBlock;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.EnchantingTableBlock;
import net.minecraft.block.EndPortalFrameBlock;
import net.minecraft.block.EnderChestBlock;
import net.minecraft.block.FallingBlock;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.block.SculkShriekerBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.SpawnerBlock;
import net.minecraft.block.TrialSpawnerBlock;
import net.minecraft.block.VaultBlock;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.Heightmap.Type;
import net.minecraft.world.chunk.ChunkSection;
import net.minecraft.world.chunk.WorldChunk;

public final class SmartTunnelGuide extends BaseModule implements HudElement {
   private static final Direction[] DIRS = new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
   private static final int LANES = 16;
   private final BaseSetting.Num size = this.setting(new BaseSetting.Num("Tunnel size", 3.0, 2.0, 3.0, 1.0));
   private final BaseSetting.Num targetY = this.setting(new BaseSetting.Num("Target Y", -58.0, -64.0, 319.0, 1.0));
   private final BaseSetting.Bool useTarget = this.setting(new BaseSetting.Bool("Go to target", false));
   private final BaseSetting.Text targetX = this.setting(new BaseSetting.Text("Target X", v -> this.reanchorLater()).persistValue());
   private final BaseSetting.Text targetZ = this.setting(new BaseSetting.Text("Target Z", v -> this.reanchorLater()).persistValue());
   private final BaseSetting.Num lookahead = this.setting(new BaseSetting.Num("Scan ahead", 14.0, 6.0, 32.0, 1.0));
   private final BaseSetting.Num markAhead = this.setting(new BaseSetting.Num("Marked blocks ahead", 5.0, 2.0, 12.0, 1.0));
   private final BaseSetting.Bool avoidWater = this.setting(new BaseSetting.Bool("Avoid water", true));
   private final BaseSetting.Bool showLava = this.setting(new BaseSetting.Bool("Show lava", true));
   private final BaseSetting.Bool showPath = this.setting(new BaseSetting.Bool("Show route", true));
   private final BaseSetting.Num opacity = this.setting(new BaseSetting.Num("Overlay opacity", 50.0, 0.0, 160.0, 5.0));
   private final BaseSetting.Num thickness = this.setting(new BaseSetting.Num("Outline thickness", 1.0, 1.0, 3.0, 1.0));
   private final BaseSetting.Num pattern = this.setting(new BaseSetting.Num("Search pattern", 0.0, 0.0, 2.0, 1.0).labelled("Straight", "Zigzag", "Spiral"));
   private final BaseSetting.Num legLength = this.setting(new BaseSetting.Num("Leg length", 256.0, 32.0, 2048.0, 16.0));
   private final BaseSetting.Num laneSpacing = this.setting(new BaseSetting.Num("Lane spacing", 48.0, 8.0, 256.0, 8.0));
   private final BaseSetting.Bool baseSigns = this.setting(new BaseSetting.Bool("Base signs", true));
   private final BaseSetting.Num signRadius = this.setting(new BaseSetting.Num("Sign radius", 48.0, 16.0, 128.0, 8.0));
   private final BaseSetting.Bool signAlerts = this.setting(new BaseSetting.Bool("Sign alerts", true));
   private final BaseSetting.Num minEvidence = this.setting(new BaseSetting.Num("Base evidence needed", 8.0, 2.0, 40.0, 1.0));
   private final BaseSetting.Bool undergroundOnly = this.setting(new BaseSetting.Bool("Underground signs only", true));
   private final BaseSetting.Bool showHazards = this.setting(new BaseSetting.Bool("Show hazards", true));
   private final BaseSetting.Bool seedPockets = this.setting(new BaseSetting.Bool("Steer to seed pockets", true));
   private final BaseSetting.Text worldSeed = this.setting(new BaseSetting.Text("World seed", v -> this.pockets.stop()).persistValue());
   private final BaseSetting.Num pocketRange = this.setting(new BaseSetting.Num("Pocket range (chunks)", 6.0, 2.0, 10.0, 1.0));
   private final BaseSetting.Bool showPockets = this.setting(new BaseSetting.Bool("Show pockets", true));
   private final BaseSetting.Bool rememberTrail = this.setting(new BaseSetting.Bool("Remember dug areas", true));
   private final BaseSetting.Button forgetTrail = this.setting(new BaseSetting.Button("Forget dug areas", () -> {
      this.trail.clear();
      this.pocketsDone.clear();
      this.saveTrail();
   }));
   private final BaseSetting.Bool targetBeam = this.setting(new BaseSetting.Bool("Target beam", true));
   private final BaseSetting.Bool hud = this.setting(new BaseSetting.Bool("HUD", true));
   private final BaseSetting.Num x = this.setting(new BaseSetting.Num("HUD X", 12.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Num y = this.setting(new BaseSetting.Num("HUD Y", 220.0, 0.0, 4000.0, 1.0));
   private final BaseSetting.Bool areaAdvice = this.setting(new BaseSetting.Bool("RTP advice on wall", true));
   private final BaseSetting.Num giveUp = this.setting(new BaseSetting.Num("Give up after (m)", 400.0, 100.0, 3000.0, 50.0));
   private final BaseSetting.Num crowdedAt = this.setting(new BaseSetting.Num("Crowded at (tunnels)", 3.0, 1.0, 10.0, 1.0));
   private final ArrayList<BlockPos> targets = new ArrayList<>();
   private final ArrayList<BlockPos> lava = new ArrayList<>();
   private final ArrayList<BlockPos> route = new ArrayList<>();
   private final LinkedHashSet<Long> visited = new LinkedHashSet<>();
   private Direction direction;
   private BlockPos anchor;
   private World world;
   private String status = "Waiting for world";
   private String reason = "";
   private int lavaDistance = -1;
   private boolean detouring;
   private boolean paused;
   private int tick;
   private final SeedPockets pockets = new SeedPockets();
   private List<SeedPockets.Pocket> pocketList = List.of();
   private final Set<Long> pocketsDone = new HashSet<>();
   private long[] pocketTarget;
   private double pocketScore;
   private String pocketKind = "pocket";
   private long[] anchoredGoal;
   private final LinkedHashSet<Long> trail = new LinkedHashSet<>();
   private final ArrayDeque<BlockPos> recent = new ArrayDeque<>();
   private List<int[]> skirtPts;
   private int skirtIdx;
   private final Set<Long> skirtedCaves = new HashSet<>();
   private String trailKey;
   private int trailSaveTick;
   private boolean trailDirty;
   private BlockPos patternStart;
   private Direction patternDir;
   private int wpIndex = 1;
   private int lastPattern;
   private final Map<Long, String> signs = new LinkedHashMap<>();
   private final Set<Long> alertedChunks = new HashSet<>();
   private final ArrayDeque<Long> scanQueue = new ArrayDeque<>();
   private final ArrayList<BlockPos> hazards = new ArrayList<>();
   private long walked;
   private BlockPos lastPos;
   private static final Object[][] SIGN_TYPES = new Object[][]{
      {ShulkerBoxBlock.class, "Shulker", 8},
      {EnderChestBlock.class, "Ender chest", 6},
      {BeaconBlock.class, "Beacon", 8},
      {RespawnAnchorBlock.class, "Respawn anchor", 6},
      {EnchantingTableBlock.class, "Enchanting table", 5},
      {AbstractSignBlock.class, "Sign", 4},
      {HopperBlock.class, "Hopper", 3},
      {AnvilBlock.class, "Anvil", 3},
      {BedBlock.class, "Bed", 3},
      {BrewingStandBlock.class, "Brewing stand", 2},
      {BarrelBlock.class, "Barrel", 2},
      {ChestBlock.class, "Chest", 1},
      {AbstractFurnaceBlock.class, "Furnace", 1},
      {CraftingTableBlock.class, "Crafting table", 1},
      {AbstractTorchBlock.class, "Torch", 1}
   };
   private final Map<Long, SmartTunnelGuide.ChunkEvidence> evidence = new HashMap<>();
   private boolean reanchorPending;
   private double ratio;
   private boolean targetMode;
   private int floorY;
   private int areaTick;
   private long dryFrom;
   private BlockPos spotStart;
   private BlockPos areaLast;
   private int otherTunnels;
   private String verdict;
   private String verdictWhy;
   private String advice;
   private boolean verdictAnnounced;

   public SmartTunnelGuide() {
      super("Smart Tunnel Guide", "Guides along tunnels towards a likely base", Category.RENDER);
      this.setting(new BaseSetting.Button("Recalculate / resume", this::reanchor));
      this.setting(new BaseSetting.Button("Restart search pattern", () -> {
         this.patternStart = null;
         this.reanchor();
      }));
      this.setting(new BaseSetting.Button("Route to nearest sign", this::routeToNearestSign));
   }

   @Override
   public void onEnable() {
      this.world = mc.world;
      this.visited.clear();
      this.resetSession();
      this.reanchor();
   }

   @Override
   public void onDisable() {
      this.clearMarks();
      this.visited.clear();
      this.direction = null;
      this.world = null;
      this.resetSession();
   }

   private void clearMarks() {
      this.targets.clear();
      this.lava.clear();
      this.route.clear();
      this.hazards.clear();
      this.lavaDistance = -1;
      this.detouring = false;
   }

   private void remember(BlockPos p) {
      if (this.trail.add(BlockPos.asLong(p.getX() >> 2, 0, p.getZ() >> 2))) {
         this.trailDirty = true;
      }

      while (this.trail.size() > 40000) {
         this.trail.remove(this.trail.iterator().next());
      }

      if (this.recent.isEmpty() || this.recent.peekLast().getManhattanDistance(p) >= 2) {
         this.recent.addLast(p);

         while (this.recent.size() > 24) {
            this.recent.pollFirst();
         }
      }
   }

   private String currentTrailKey() {
      if (mc.world == null) {
         return null;
      } else {
         String server = mc.getCurrentServerEntry() != null
            ? mc.getCurrentServerEntry().address
            : (mc.getServer() != null ? "sp-" + mc.getServer().getSaveProperties().getLevelName() : "unknown");
         return (server + "_" + mc.world.getRegistryKey().getValue().getPath()).replaceAll("[^A-Za-z0-9._-]", "_");
      }
   }

   private Path trailFile(String key) {
      return FabricLoader.getInstance().getConfigDir().resolve("pameska").resolve("tunnel-trail").resolve(key + ".bin");
   }

   private void loadTrail() {
      this.trailKey = this.currentTrailKey();
      if (this.rememberTrail.value() && this.trailKey != null) {
         Path file = this.trailFile(this.trailKey);
         if (Files.exists(file)) {
            try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
               int n = in.readInt();

               for (int i = 0; i < n && i < 40000; i++) {
                  this.trail.add(in.readLong());
               }

               int m = in.readInt();

               for (int i = 0; i < m && i < 20000; i++) {
                  this.pocketsDone.add(in.readLong());
               }
            } catch (Exception var8) {
            }
         }
      }
   }

   private void saveTrail() {
      if (this.rememberTrail.value() && this.trailKey != null) {
         try {
            Path file = this.trailFile(this.trailKey);
            Files.createDirectories(file.getParent());

            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(file)))) {
               out.writeInt(this.trail.size());

               for (long l : this.trail) {
                  out.writeLong(l);
               }

               out.writeInt(this.pocketsDone.size());

               for (long l : this.pocketsDone) {
                  out.writeLong(l);
               }
            }

            this.trailDirty = false;
         } catch (Exception var8) {
         }
      }
   }

   private boolean explored(int x, int z, int r) {
      int gx = x >> 2;
      int gz = z >> 2;

      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            if (this.trail.contains(BlockPos.asLong(gx + dx, 0, gz + dz))) {
               return true;
            }
         }
      }

      return false;
   }

   private double[] heading() {
      if (this.recent.size() < 4) {
         return null;
      } else {
         BlockPos a = this.recent.peekFirst();
         BlockPos b = this.recent.peekLast();
         double dx = b.getX() - a.getX();
         double dz = b.getZ() - a.getZ();
         double len = Math.sqrt(dx * dx + dz * dz);
         return len < 6.0 ? null : new double[]{dx / len, dz / len};
      }
   }

   private boolean startSkirt(int x, int z) {
      SeedPockets.Skirt s = this.pockets.skirt(x, z);
      if (s != null && s.points().size() >= 3 && !this.skirtedCaves.contains(s.caveKey())) {
         this.skirtedCaves.add(s.caveKey());
         List<int[]> pts = new ArrayList<>(s.points());
         BlockPos me = mc.player.getBlockPos();
         int near = 0;
         double nd = Double.MAX_VALUE;

         for (int i = 0; i < pts.size(); i++) {
            double d = Math.hypot(pts.get(i)[0] - me.getX(), pts.get(i)[1] - me.getZ());
            if (d < nd) {
               nd = d;
               near = i;
            }
         }

         Collections.rotate(pts, -near);
         List<int[]> rev = new ArrayList<>(pts.subList(1, pts.size()));
         Collections.reverse(rev);
         rev.add(0, pts.get(0));
         int fwdSeen = 0;
         int revSeen = 0;

         for (int ix = 1; ix < Math.min(7, pts.size()); ix++) {
            if (this.explored(pts.get(ix)[0], pts.get(ix)[1], 1)) {
               fwdSeen++;
            }

            if (this.explored(rev.get(ix)[0], rev.get(ix)[1], 1)) {
               revSeen++;
            }
         }

         this.skirtPts = revSeen < fwdSeen ? rev : pts;
         this.skirtIdx = 0;
         Notifications.info("Tunnel Guide", "Cave ahead: circling it inside the rock (" + this.skirtPts.size() + " points)", true);
         return true;
      } else {
         return false;
      }
   }

   private String seedText() {
      if (this.worldSeed.value() != null && !this.worldSeed.value().isBlank()) {
         return this.worldSeed.value();
      } else {
         String shared = CaveAnalyzer.sharedSeed;
         return shared != null && !shared.isBlank() ? shared : "6608149111735331168";
      }
   }

   private void tickPockets() {
      if (!this.seedPockets.value()) {
         if (this.pockets.ready() || !this.pockets.status().isEmpty()) {
            this.pockets.stop();
         }

         this.pocketTarget = null;
         this.pocketList = List.of();
      } else {
         Long seed = SeedCaves.parseSeed(this.seedText());
         if (seed != null) {
            int ty = this.targetY.intValue();
            this.pockets.tick(mc.world, mc.player.getBlockPos(), seed, Math.max(mc.world.getBottomY(), ty - 8), ty + 16, this.pocketRange.intValue());
            if (this.tick % 20 == 0 && this.pockets.ready()) {
               BlockPos me = mc.player.getBlockPos();
               this.pockets.updateFilled(mc.world, me);
               this.pockets.dug().removeIf(k -> this.explored(BlockPos.unpackLongX(k), BlockPos.unpackLongZ(k), 1));
               if (this.skirtPts == null && this.direction != null && !this.useTarget.value()) {
                  for (int d = 4; d <= 10; d++) {
                     int ax = me.getX() + this.direction.getOffsetX() * d;
                     int az = me.getZ() + this.direction.getOffsetZ() * d;
                     if (Boolean.TRUE.equals(this.pockets.caveAtBlock(ax, az))) {
                        if (this.startSkirt(ax, az)) {
                           this.reanchor();
                           return;
                        }
                        break;
                     }
                  }
               }

               this.pocketList = this.pockets.pockets(me, this.pocketRange.intValue() * 16);
               String bestKind = "pocket";
               long[] best = null;
               double bestScore = Double.NEGATIVE_INFINITY;
               double currentScore = Double.NEGATIVE_INFINITY;

               for (SeedPockets.Pocket pk : this.pocketList) {
                  double dist = Math.sqrt(Math.pow(pk.x() - me.getX(), 2.0) + Math.pow(pk.z() - me.getZ(), 2.0));
                  if (!(dist < 5.0) && !this.pocketsDone.contains(BlockPos.asLong(pk.x(), 0, pk.z())) && !this.explored(pk.x(), pk.z(), 3)) {
                     double[] h = this.heading();
                     double behind = h == null ? 0.0 : ((pk.x() - me.getX()) * h[0] + (pk.z() - me.getZ()) * h[1]) / dist;
                     if (!(behind < -0.35)) {
                        double score = pk.sides() * 10
                           + behind * 6.0
                           + Math.min(4, pk.filledNear()) * 25
                           - dist / 6.0
                           + (this.visited.contains(ChunkPos.toLong(pk.x() >> 4, pk.z() >> 4)) ? 0 : 8);
                        if (this.pocketTarget != null && pk.x() == this.pocketTarget[0] && pk.z() == this.pocketTarget[1]) {
                           currentScore = score;
                        }

                        if (score > bestScore) {
                           bestScore = score;
                           best = new long[]{pk.x(), pk.z()};
                           bestKind = "pocket between caves";
                        }
                     }
                  }
               }

               List<Object[]> leads = new ArrayList<>();

               for (long k : this.pockets.dug()) {
                  leads.add(new Object[]{BlockPos.unpackLongX(k), BlockPos.unpackLongZ(k), 70.0, "dug tunnel"});
               }

               for (Finds.Find fnd : Finds.all()) {
                  double s = leadScore(fnd);
                  if (s > 0.0) {
                     leads.add(new Object[]{fnd.x(), fnd.z(), s, fnd.label()});
                  }
               }

               for (Object[] l : leads) {
                  int lx = (Integer)l[0];
                  int lz = (Integer)l[1];
                  double dist = Math.hypot(lx - me.getX(), lz - me.getZ());
                  if (!(dist < 5.0)
                     && !(dist > this.pocketRange.intValue() * 16 + 8)
                     && !this.pocketsDone.contains(BlockPos.asLong(lx, 0, lz))
                     && !this.explored(lx, lz, 1)) {
                     double[] h = this.heading();
                     double ahead = h == null ? 0.0 : ((lx - me.getX()) * h[0] + (lz - me.getZ()) * h[1]) / dist;
                     if (!(ahead < -0.35)) {
                        double scorex = (Double)l[2] + ahead * 6.0 - dist / 6.0;
                        if (this.pocketTarget != null && lx == this.pocketTarget[0] && lz == this.pocketTarget[1]) {
                           currentScore = scorex;
                        }

                        if (scorex > bestScore) {
                           bestScore = scorex;
                           best = new long[]{lx, lz};
                           bestKind = (String)l[3];
                        }
                     }
                  }
               }

               if (best == null) {
                  this.pocketTarget = null;
               } else {
                  if (this.pocketTarget == null || currentScore == Double.NEGATIVE_INFINITY || bestScore > currentScore + 15.0) {
                     boolean changed = this.pocketTarget == null || this.pocketTarget[0] != best[0] || this.pocketTarget[1] != best[1];
                     this.pocketTarget = best;
                     this.pocketScore = bestScore;
                     this.pocketKind = bestKind;
                     if (changed) {
                        Notifications.info("Tunnel Guide", "Heading to " + bestKind + " at " + best[0] + ", " + best[1], true);
                     }
                  }
               }
            }
         }
      }
   }

   private static double leadScore(Finds.Find f) {
      String var1 = f.source();

      return switch (var1) {
         case "Tunnel Guide" -> 60.0 + Math.min(30.0, f.score());
         case "Stash" -> 85.0;
         case "Base" -> f.score() >= 50.0 ? 50.0 + f.score() * 0.3 : 0.0;
         case "Trail" -> 40.0;
         case "Filled cave" -> 55.0 + Math.min(20.0, f.score() * 3.0);
         case "Drill tunnel" -> 50.0 + Math.min(15.0, f.score() / 4.0);
         default -> 0.0;
      };
   }

   private void resetSession() {
      this.pockets.stop();
      this.pocketTarget = null;
      this.pocketsDone.clear();
      this.pocketList = List.of();
      this.anchoredGoal = null;
      if (this.trailDirty) {
         this.saveTrail();
      }

      this.trail.clear();
      this.recent.clear();
      this.skirtPts = null;
      this.skirtedCaves.clear();
      this.loadTrail();
      if (this.worldSeed.value() == null || this.worldSeed.value().isBlank()) {
         this.worldSeed.value() = this.seedText();
      }

      this.patternStart = null;
      this.patternDir = null;
      this.wpIndex = 1;
      this.lastPattern = this.pattern.intValue();
      this.signs.clear();
      this.evidence.clear();
      this.alertedChunks.clear();
      this.scanQueue.clear();
      this.walked = 0L;
      this.lastPos = null;
      this.spotStart = null;
      this.verdict = null;
      Finds.set("Tunnel Guide", List.of());
   }

   private long[] waypoint(int i) {
      Direction d = this.patternDir;
      Direction s = d.rotateYClockwise();
      long x = this.patternStart.getX();
      long z = this.patternStart.getZ();
      int leg = this.legLength.intValue();
      int gap = this.laneSpacing.intValue();

      for (int k = 1; k <= i; k++) {
         Direction step;
         int len;
         if (this.pattern.intValue() == 1) {
            if (k % 2 == 1) {
               step = k / 2 % 2 == 0 ? d : d.getOpposite();
               len = leg;
            } else {
               step = s;
               len = gap;
            }
         } else {
            Direction[] cycle = new Direction[]{d, s, d.getOpposite(), s.getOpposite()};
            step = cycle[(k - 1) % 4];
            len = (k + 1) / 2 * gap;
         }

         x += (long)step.getOffsetX() * len;
         z += (long)step.getOffsetZ() * len;
      }

      return new long[]{x, z};
   }

   private boolean patternActive() {
      return !this.useTarget.value() && this.pattern.intValue() > 0;
   }

   private static boolean structureBlock(BlockState s) {
      Block b = s.getBlock();
      return b instanceof SpawnerBlock
         || b instanceof TrialSpawnerBlock
         || b instanceof VaultBlock
         || b instanceof SculkShriekerBlock
         || b instanceof EndPortalFrameBlock
         || b instanceof BellBlock
         || b == Blocks.REINFORCED_DEEPSLATE
         || b == Blocks.COBWEB
         || b == Blocks.MOSSY_COBBLESTONE
         || b == Blocks.MOSSY_STONE_BRICKS;
   }

   private static int signType(BlockState s) {
      Block b = s.getBlock();

      for (int i = 0; i < SIGN_TYPES.length; i++) {
         if (((Class)SIGN_TYPES[i][0]).isInstance(b)) {
            return i;
         }
      }

      return -1;
   }

   private static boolean strongType(int type) {
      return type >= 0 && (Integer)SIGN_TYPES[type][2] >= 4;
   }

   private void scanSigns() {
      if (this.baseSigns.value() && mc.player != null) {
         int r = this.signRadius.intValue() >> 4;
         ChunkPos c = mc.player.getChunkPos();
         if (this.scanQueue.isEmpty()) {
            for (int dx = -r; dx <= r; dx++) {
               for (int dz = -r; dz <= r; dz++) {
                  this.scanQueue.add(ChunkPos.toLong(c.x + dx, c.z + dz));
               }
            }
         }

         boolean changed = false;

         for (int n = 0; n < 3 && !this.scanQueue.isEmpty(); n++) {
            long key = this.scanQueue.poll();
            int cx = ChunkPos.getPackedX(key);
            int cz = ChunkPos.getPackedZ(key);
            WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(cx, cz, false);
            if (chunk != null) {
               this.signs.keySet().removeIf(p -> BlockPos.unpackLongX(p) >> 4 == cx && BlockPos.unpackLongZ(p) >> 4 == cz);
               int[] counts = new int[SIGN_TYPES.length];
               boolean structure = false;
               int bestW = 0;
               BlockPos where = null;
               ChunkSection[] sections = chunk.getSectionArray();

               for (int i = 0; i < sections.length; i++) {
                  ChunkSection section = sections[i];
                  if (section != null && !section.isEmpty()) {
                     if (!structure && section.hasAny(SmartTunnelGuide::structureBlock)) {
                        structure = true;
                     }

                     if (section.hasAny(st -> signType(st) >= 0)) {
                        int baseY = mc.world.sectionIndexToCoord(i) << 4;

                        for (int y = 0; y < 16; y++) {
                           for (int z = 0; z < 16; z++) {
                              for (int x = 0; x < 16; x++) {
                                 int type = signType(section.getBlockState(x, y, z));
                                 if (type >= 0) {
                                    int by = baseY + y;
                                    if (!this.undergroundOnly.value() || by < chunk.sampleHeightmap(Type.WORLD_SURFACE, x, z) - 4) {
                                       BlockPos pos = new BlockPos((cx << 4) + x, by, (cz << 4) + z);
                                       this.signs.put(pos.asLong(), (String)SIGN_TYPES[type][1]);
                                       counts[type]++;
                                       int w = (Integer)SIGN_TYPES[type][2];
                                       if (w > bestW) {
                                          bestW = w;
                                          where = pos;
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }

               double score = 0.0;
               boolean strong = false;
               StringBuilder sum = new StringBuilder();

               for (int t = 0; t < counts.length; t++) {
                  if (counts[t] != 0) {
                     score += ((Integer)SIGN_TYPES[t][2]) * Math.min(counts[t], 8);
                     if (strongType(t)) {
                        strong = true;
                     }

                     if (sum.length() < 60) {
                        sum.append(sum.length() == 0 ? "" : ", ").append(SIGN_TYPES[t][1]).append(counts[t] > 1 ? " x" + counts[t] : "");
                     }
                  }
               }

               if (structure && !strong) {
                  score *= 0.25;
               }

               SmartTunnelGuide.ChunkEvidence old = this.evidence.get(key);
               if (score <= 0.0) {
                  if (old != null) {
                     this.evidence.remove(key);
                     changed = true;
                  }
               } else {
                  SmartTunnelGuide.ChunkEvidence ev = new SmartTunnelGuide.ChunkEvidence(score, structure, strong, sum.toString(), where);
                  this.evidence.put(key, ev);
                  if (old == null || Math.abs(old.score - score) > 0.01) {
                     changed = true;
                  }

                  if (!(score < this.minEvidence.value())) {
                     boolean nearAlerted = false;

                     for (int ax = -2; ax <= 2 && !nearAlerted; ax++) {
                        for (int az = -2; az <= 2; az++) {
                           if (this.alertedChunks.contains(ChunkPos.toLong(cx + ax, cz + az))) {
                              nearAlerted = true;
                              break;
                           }
                        }
                     }

                     this.alertedChunks.add(key);
                     if (this.signAlerts.value() && !nearAlerted) {
                        Notifications.info(
                           "Possible base (" + Math.round(score) + ")", ev.summary + " at " + where.getX() + ", " + where.getY() + ", " + where.getZ(), true
                        );
                     }
                  }
               }
            }
         }

         if (changed || this.tick % 40 == 0) {
            this.publishEvidence();
         }
      }
   }

   private void publishEvidence() {
      List<Finds.Find> list = new ArrayList<>();
      Set<Long> done = new HashSet<>();

      for (long start : this.evidence.keySet()) {
         if (!done.contains(start)) {
            ArrayDeque<Long> q = new ArrayDeque<>();
            q.add(start);
            done.add(start);
            double total = 0.0;
            long best = start;

            while (!q.isEmpty()) {
               long k = q.poll();
               total += this.evidence.get(k).score;
               if (this.evidence.get(k).score > this.evidence.get(best).score) {
                  best = k;
               }

               for (int ax = -2; ax <= 2; ax++) {
                  for (int az = -2; az <= 2; az++) {
                     long o = ChunkPos.toLong(ChunkPos.getPackedX(k) + ax, ChunkPos.getPackedZ(k) + az);
                     if (this.evidence.containsKey(o) && done.add(o)) {
                        q.add(o);
                     }
                  }
               }
            }

            if (!(total < this.minEvidence.value())) {
               SmartTunnelGuide.ChunkEvidence ev = this.evidence.get(best);
               list.add(
                  new Finds.Find("Tunnel Guide", "Possible base: " + ev.summary, ev.where.getX(), ev.where.getY(), ev.where.getZ(), Math.min(100.0, total))
               );
            }
         }
      }

      list.sort(Comparator.comparingDouble(Finds.Find::score).reversed());
      Finds.set("Tunnel Guide", list.size() > 64 ? list.subList(0, 64) : list);
   }

   private void routeToNearestSign() {
      if (mc.player != null && !this.evidence.isEmpty()) {
         BlockPos me = mc.player.getBlockPos();
         BlockPos best = null;
         double bd = -Double.MAX_VALUE;

         for (SmartTunnelGuide.ChunkEvidence ev : this.evidence.values()) {
            double d = ev.score * 10.0 - Math.sqrt(ev.where.getSquaredDistance(me));
            if (d > bd) {
               bd = d;
               best = ev.where;
            }
         }

         this.targetX.value() = String.valueOf(best.getX());
         this.targetZ.value() = String.valueOf(best.getZ());
         this.useTarget.value() = true;
         this.reanchor();
         Notifications.info("Tunnel Guide", "Routing to " + this.signs.getOrDefault(best.asLong(), "sign") + " at " + best.getX() + ", " + best.getZ(), true);
      } else {
         Notifications.info("Tunnel Guide", "No base signs found yet", false);
      }
   }

   private void reanchorLater() {
      this.reanchorPending = true;
   }

   private long[] target() {
      if (!this.useTarget.value() && this.skirtPts != null && this.skirtIdx < this.skirtPts.size()) {
         return new long[]{this.skirtPts.get(this.skirtIdx)[0], this.skirtPts.get(this.skirtIdx)[1]};
      } else if (!this.useTarget.value() && this.pocketTarget != null) {
         return this.pocketTarget;
      } else if (this.patternActive() && this.patternStart != null && this.patternDir != null) {
         return this.waypoint(this.wpIndex);
      } else if (!this.useTarget.value()) {
         return null;
      } else {
         try {
            return new long[]{Long.parseLong(this.targetX.value().trim()), Long.parseLong(this.targetZ.value().trim())};
         } catch (Exception var2) {
            return null;
         }
      }
   }

   private void reanchor() {
      this.paused = false;
      this.clearMarks();
      if (mc.player != null && mc.world != null) {
         this.anchor = mc.player.getBlockPos();
         this.ratio = 0.0;
         this.targetMode = false;
         if (this.patternActive() && this.patternStart == null) {
            Direction first = this.pickDirection(this.anchor);
            if (first == null) {
               first = mc.player.getHorizontalFacing();
            }

            this.patternStart = this.anchor;
            this.patternDir = first;
            this.wpIndex = 1;
         }

         long[] t = this.target();
         this.anchoredGoal = t;
         if (t != null) {
            long dx = t[0] - this.anchor.getX();
            long dz = t[1] - this.anchor.getZ();
            if (Math.abs(dx) + Math.abs(dz) > 2L) {
               this.direction = Math.abs(dx) >= Math.abs(dz) ? (dx > 0L ? Direction.EAST : Direction.WEST) : (dz > 0L ? Direction.SOUTH : Direction.NORTH);
               Direction side = this.direction.rotateYClockwise();
               double fwd = dx * this.direction.getOffsetX() + dz * this.direction.getOffsetZ();
               double lat = dx * side.getOffsetX() + dz * side.getOffsetZ();
               this.ratio = fwd == 0.0 ? 0.0 : lat / fwd;
               this.targetMode = true;
               this.status = "Mining";
               this.reason = "Heading to target";
               return;
            }
         }

         this.direction = this.pickDirection(this.anchor);
         this.status = this.direction == null ? "No safe direction loaded" : "Mining";
      } else {
         this.direction = null;
      }
   }

   private int wantLane(int f) {
      return this.targetMode ? (int)Math.round(f * this.ratio) : 0;
   }

   private BlockState state(BlockPos pos) {
      WorldChunk chunk = mc.world.getChunkManager().getWorldChunk(pos.getX() >> 4, pos.getZ() >> 4, false);
      return chunk == null ? null : chunk.getBlockState(pos);
   }

   private boolean isLava(BlockState s) {
      return s != null && s.getFluidState().isIn(FluidTags.LAVA);
   }

   private boolean isBadFluid(BlockState s) {
      return s != null && (s.getFluidState().isIn(FluidTags.LAVA) || this.avoidWater.value() && s.getFluidState().isIn(FluidTags.WATER));
   }

   private BlockPos at(int f, int l, int h) {
      Direction side = this.direction.rotateYClockwise();
      return new BlockPos(
         this.anchor.getX() + this.direction.getOffsetX() * f + side.getOffsetX() * l,
         this.floorY + h,
         this.anchor.getZ() + this.direction.getOffsetZ() * f + side.getOffsetZ() * l
      );
   }

   private int cellCost(int f, int l, Set<Long> lavaOut) {
      int w = this.size.intValue();
      int half = (w - 1) / 2;
      int height = this.size.intValue();
      boolean bad = false;

      for (int df = -1; df <= 1; df++) {
         for (int dl = -half - 1; dl <= w - half; dl++) {
            for (int h = -1; h <= height; h++) {
               BlockPos pos = this.at(f + df, l + dl, h);
               BlockState s = this.state(pos);
               boolean inside = df == 0 && dl >= -half && dl < w - half && h >= 0 && h < height;
               if (s == null) {
                  if (inside) {
                     return -1;
                  }
               } else {
                  if (this.isLava(s)) {
                     lavaOut.add(pos.asLong());
                  }

                  if (this.isBadFluid(s)) {
                     bad = true;
                  }

                  if (inside && !s.isAir() && s.getHardness(mc.world, pos) < 0.0F) {
                     return -1;
                  }
               }
            }
         }
      }

      return bad ? -1 : 1;
   }

   private Direction pickDirection(BlockPos p) {
      Direction best = null;
      double bestScore = Double.NEGATIVE_INFINITY;
      Direction keep = this.direction;
      BlockPos keepAnchor = this.anchor;
      this.anchor = p;
      this.floorY = p.getY();

      for (Direction d : DIRS) {
         this.direction = d;
         Set<Long> found = new HashSet<>();
         int safe = 0;

         for (int f = 1; f <= 8 && this.cellCost(f, 0, found) >= 0; f++) {
            safe++;
         }

         if (safe != 0) {
            BlockPos next = p.offset(d, 2);
            long key = new ChunkPos(next).toLong();
            boolean evidence = false;

            for (Finds.Find fnd : Finds.all()) {
               if (!(leadScore(fnd) <= 0.0)) {
                  double dx = fnd.x() - next.getX();
                  double dz = fnd.z() - next.getZ();
                  if (dx * dx + dz * dz <= 4096.0) {
                     evidence = true;
                     break;
                  }
               }
            }

            BlockState st = this.state(next);
            double[] h = this.heading();
            BlockPos far = p.offset(d, 24);
            double score = TunnelRoutePredictor.score(this.visited.contains(key), st != null && !st.isAir(), evidence, evidence ? 1.0 : 0.0)
               + safe * 0.5
               - found.size() * 0.2
               - (h != null && d.getOffsetX() * h[0] + d.getOffsetZ() * h[1] < -0.5 ? 50 : 0)
               - (this.explored(far.getX(), far.getZ(), 2) ? 8 : 0);
            if (score > bestScore) {
               bestScore = score;
               best = d;
               this.reason = (this.visited.contains(key) ? "Visited area" : "New area")
                  + (evidence ? ", near finds" : "")
                  + (found.isEmpty() ? "" : ", lava nearby");
            }
         }
      }

      this.direction = keep;
      this.anchor = keepAnchor;
      return best;
   }

   private List<int[]> plan(int f0, int l0, Set<Long> lavaFound) {
      int ahead = this.lookahead.intValue();
      int width = 33;
      int[][] cost = new int[ahead + 1][width];
      double[][] dist = new double[ahead + 1][width];
      int[][] prev = new int[ahead + 1][width];

      for (int i = 0; i <= ahead; i++) {
         Arrays.fill(dist[i], Double.MAX_VALUE);
         Arrays.fill(prev[i], -1);
      }

      for (int i = 0; i <= ahead; i++) {
         for (int j = 0; j < width; j++) {
            cost[i][j] = Integer.MIN_VALUE;
         }
      }

      PriorityQueue<double[]> open = new PriorityQueue<>(Comparator.comparingDouble(a -> a[0]));
      int start = 16;
      dist[0][start] = 0.0;
      open.add(new double[]{0.0, 0.0, start});
      int bestI = -1;
      int bestJ = -1;
      double bestEnd = Double.MAX_VALUE;

      while (!open.isEmpty()) {
         double[] cur = open.poll();
         int i = (int)cur[1];
         int j = (int)cur[2];
         if (!(cur[0] > dist[i][j])) {
            double end = -i * 100 + Math.abs(l0 + j - 16 - this.wantLane(f0 + i)) * 2 + dist[i][j] * 0.01;
            if (end < bestEnd) {
               bestEnd = end;
               bestI = i;
               bestJ = j;
            }

            int[][] moves = new int[][]{{1, 0}, {0, 1}, {0, -1}};

            for (int[] m : moves) {
               int ni = i + m[0];
               int nj = j + m[1];
               if (ni <= ahead && nj >= 0 && nj < width) {
                  if (cost[ni][nj] == Integer.MIN_VALUE) {
                     cost[ni][nj] = this.cellCost(f0 + ni, l0 + nj - 16, lavaFound);
                  }

                  if (cost[ni][nj] >= 0) {
                     double step = m[0] == 1 ? 1.0 : 1.5;
                     double nd = dist[i][j] + step + Math.abs(l0 + nj - 16 - this.wantLane(f0 + ni)) * 0.6;
                     if (nd < dist[ni][nj]) {
                        dist[ni][nj] = nd;
                        prev[ni][nj] = i * width + j;
                        open.add(new double[]{nd, ni, nj});
                     }
                  }
               }
            }
         }
      }

      LinkedList<int[]> path = new LinkedList<>();
      if (bestI <= 0) {
         return path;
      } else {
         int i = bestI;
         int j = bestJ;

         while (i >= 0 && j >= 0 && (i != 0 || j != start)) {
            path.addFirst(new int[]{f0 + i, l0 + j - 16});
            int p = prev[i][j];
            if (p < 0) {
               break;
            }

            i = p / width;
            j = p % width;
         }

         return path;
      }
   }

   @Override
   public void onTick() {
      if (mc.world != this.world) {
         this.clearMarks();
         this.visited.clear();
         this.world = mc.world;
         this.direction = null;
         this.anchor = null;
         this.paused = false;
      }

      if (mc.player != null && mc.world != null) {
         if (!Objects.equals(this.trailKey, this.currentTrailKey())) {
            if (this.trailDirty) {
               this.saveTrail();
            }

            this.trail.clear();
            this.pocketsDone.clear();
            this.loadTrail();
         }

         if (this.trailDirty && ++this.trailSaveTick >= 1200) {
            this.trailSaveTick = 0;
            this.saveTrail();
         }

         this.scanSigns();
         this.tickPockets();
         this.tickArea();
         if (this.direction == null) {
            if (this.paused
               && mc.currentScreen == null
               && mc.options != null
               && mc.options.attackKey.isPressed()
               && mc.crosshairTarget instanceof BlockHitResult hit
               && hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
               BlockPos dug = hit.getBlockPos();
               BlockPos player = mc.player.getBlockPos();
               BlockState s = this.state(dug);
               int dx = dug.getX() - player.getX();
               int dz = dug.getZ() - player.getZ();
               if (s != null && !s.isAir() && mc.player.squaredDistanceTo(dug.getX() + 0.5, dug.getY() + 0.5, dug.getZ() + 0.5) <= 36.0 && (dx != 0 || dz != 0)
                  )
                {
                  this.reanchor();
                  this.direction = Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.EAST : Direction.WEST) : (dz > 0 ? Direction.SOUTH : Direction.NORTH);
                  this.anchor = player;
                  this.reason = "Resumed from your mining position";
                  this.status = "Mining";
               }
            } else if (!this.paused && ++this.tick % 20 == 0) {
               this.reanchor();
            }
         } else {
            if (this.reanchorPending) {
               this.reanchorPending = false;
               if (this.useTarget.value()) {
                  this.reanchor();
                  return;
               }
            }

            if (++this.tick % 4 == 0 || this.targets.isEmpty()) {
               BlockPos p = mc.player.getBlockPos();
               if (this.lastPos != null && (this.lastPos.getX() != p.getX() || this.lastPos.getZ() != p.getZ())) {
                  this.walked++;
               }

               this.lastPos = p;
               this.remember(p);
               this.visited.add(mc.player.getChunkPos().toLong());

               while (this.visited.size() > 512) {
                  this.visited.remove(this.visited.iterator().next());
               }

               if (this.pattern.intValue() != this.lastPattern) {
                  this.lastPattern = this.pattern.intValue();
                  this.patternStart = null;
                  this.reanchor();
                  if (this.direction == null) {
                     return;
                  }
               }

               if (this.target() != null != this.targetMode) {
                  this.reanchor();
                  if (this.direction == null) {
                     return;
                  }
               }

               long[] wanted = this.target();
               if (wanted != null && this.anchoredGoal != null && !Arrays.equals(wanted, this.anchoredGoal)) {
                  this.reanchor();
                  if (this.direction == null) {
                     return;
                  }
               }

               long[] goal = this.targetMode ? this.target() : null;
               if (goal != null
                  && !this.useTarget.value()
                  && this.skirtPts != null
                  && this.skirtIdx < this.skirtPts.size()
                  && goal[0] == this.skirtPts.get(this.skirtIdx)[0]
                  && goal[1] == this.skirtPts.get(this.skirtIdx)[1]) {
                  long gx = goal[0] - p.getX();
                  long gz = goal[1] - p.getZ();
                  if (gx * gx + gz * gz <= 9L) {
                     this.skirtIdx++;

                     while (this.skirtIdx < this.skirtPts.size() && this.explored(this.skirtPts.get(this.skirtIdx)[0], this.skirtPts.get(this.skirtIdx)[1], 0)) {
                        this.skirtIdx++;
                     }

                     if (this.skirtIdx >= this.skirtPts.size()) {
                        this.skirtPts = null;
                        Notifications.info("Tunnel Guide", "Cave circled, moving on", true);
                     }

                     this.reanchor();
                     return;
                  }
               } else if (goal != null && !this.useTarget.value() && this.pocketTarget != null && Arrays.equals(goal, this.pocketTarget)) {
                  long gx = goal[0] - p.getX();
                  long gz = goal[1] - p.getZ();
                  if (gx * gx + gz * gz <= 9L) {
                     this.pocketsDone.add(BlockPos.asLong((int)goal[0], 0, (int)goal[1]));
                     Notifications.info("Tunnel Guide", "Reached " + this.pocketKind + ": check the walls around you", true);
                     this.pocketTarget = null;
                     if (!this.startSkirt((int)goal[0], (int)goal[1])) {
                     }

                     this.reanchor();
                     return;
                  }
               } else if (goal != null && this.patternActive()) {
                  long gx = goal[0] - p.getX();
                  long gz = goal[1] - p.getZ();
                  long along = gx * this.direction.getOffsetX() + gz * this.direction.getOffsetZ();
                  long across = Math.abs(gx * this.direction.rotateYClockwise().getOffsetX() + gz * this.direction.rotateYClockwise().getOffsetZ());
                  if (gx * gx + gz * gz <= 4L || along <= 0L && across <= 3L) {
                     this.wpIndex++;
                     long[] next = this.waypoint(this.wpIndex);
                     Notifications.info("Tunnel Guide", "Turn: next point " + next[0] + ", " + next[1], true);
                     this.reanchor();
                     return;
                  }
               } else if (goal != null) {
                  long gx = goal[0] - p.getX();
                  long gz = goal[1] - p.getZ();
                  if (gx * gx + gz * gz <= 4L) {
                     this.clearMarks();
                     this.direction = null;
                     this.paused = true;
                     this.status = "Target reached";
                     this.reason = goal[0] + ", " + goal[1];
                     Notifications.info("Tunnel Guide", "Target reached", true);
                     this.useTarget.value() = false;
                     return;
                  }
               }

               Direction side = this.direction.rotateYClockwise();
               int progress = (p.getX() - this.anchor.getX()) * this.direction.getOffsetX() + (p.getZ() - this.anchor.getZ()) * this.direction.getOffsetZ();
               int lane = (p.getX() - this.anchor.getX()) * side.getOffsetX() + (p.getZ() - this.anchor.getZ()) * side.getOffsetZ();
               this.floorY = p.getY();
               Set<Long> lavaFound = new HashSet<>();
               this.lavaDistance = -1;

               for (int f = 1; f <= this.lookahead.intValue(); f++) {
                  if (this.cellCost(progress + f, this.targetMode ? this.wantLane(progress + f) : lane, lavaFound) < 0) {
                     this.lavaDistance = f;
                     break;
                  }
               }

               List<int[]> path = this.plan(progress, lane, lavaFound);
               this.clearMarksKeepLava();
               this.lava.clear();

               for (long l : lavaFound) {
                  this.lava.add(BlockPos.fromLong(l));
               }

               if (path.isEmpty()) {
                  this.status = this.lava.isEmpty() ? "Blocked: unbreakable or not loaded" : "Lava all around, turn or go up";
                  this.reason = "No safe route in " + this.lookahead.intValue() + " blocks";
               } else {
                  int off = 0;

                  for (int[] c : path) {
                     off = Math.max(off, Math.abs(c[1] - this.wantLane(c[0])));
                  }

                  this.detouring = off > 0 || Math.abs(lane - this.wantLane(progress)) > 1;
                  int w = this.size.intValue();
                  int half = (w - 1) / 2;
                  int height = this.size.intValue();
                  int marked = 0;

                  for (int[] c : path) {
                     this.route.add(this.at(c[0], c[1], 0));
                     if (marked < this.markAhead.intValue()) {
                        boolean any = false;

                        for (int dl = -half; dl < w - half; dl++) {
                           for (int h = 0; h < height; h++) {
                              BlockPos pos = this.at(c[0], c[1] + dl, h);
                              BlockState s = this.state(pos);
                              if (s != null && !s.isAir() && !this.targets.contains(pos)) {
                                 this.targets.add(pos);
                                 any = true;
                              }
                           }
                        }

                        for (int dl = -half; dl < w - half; dl++) {
                           BlockPos roof = this.at(c[0], c[1] + dl, height);
                           BlockPos floor = this.at(c[0], c[1] + dl, -1);
                           BlockState rs = this.state(roof);
                           BlockState fs = this.state(floor);
                           if (rs != null && rs.getBlock() instanceof FallingBlock) {
                              this.hazards.add(roof);
                           }

                           if (fs != null && fs.getCollisionShape(mc.world, floor).isEmpty() && !this.isBadFluid(fs)) {
                              this.hazards.add(floor);
                           }
                        }

                        if (any) {
                           marked++;
                        }
                     }
                  }

                  int dy = this.targetY.intValue() - p.getY();
                  String toGoal = goal == null
                     ? null
                     : Math.round(Math.sqrt(Math.pow(goal[0] - p.getX(), 2.0) + Math.pow(goal[1] - p.getZ(), 2.0))) + "m to target";
                  if (this.lavaDistance > 0 && this.detouring) {
                     this.status = "Lava " + this.lavaDistance + "m ahead, going around";
                     int first = 0;

                     for (int[] cx : path) {
                        if (cx[1] != this.wantLane(cx[0])) {
                           first = cx[1] - this.wantLane(cx[0]);
                           break;
                        }
                     }

                     this.reason = first == 0 ? "Follow the marks" : "Step " + (first > 0 ? "right" : "left") + " " + Math.abs(first) + ", then back";
                  } else if (this.detouring) {
                     this.status = goal != null ? "Back to the target line" : "Back to your line";
                     int miss = lane - this.wantLane(progress);
                     this.reason = Math.abs(miss) + " block" + (Math.abs(miss) == 1 ? "" : "s") + " " + (miss > 0 ? "left" : "right");
                  } else {
                     if (this.targets.isEmpty() && goal == null) {
                        this.status = "Open area, mine to resume";
                        this.direction = null;
                        this.paused = true;
                        this.clearMarks();
                        return;
                     }

                     this.status = goal != null
                        ? "Diagonal to target" + (dy == 0 ? "" : ", " + (dy < 0 ? "down " + -dy : "up " + dy))
                        : (dy == 0 ? "Mining" : "Mining, " + (dy < 0 ? "go down " + -dy : "go up " + dy));
                     this.reason = goal != null
                        ? toGoal + (this.lava.isEmpty() ? "" : ", lava nearby")
                        : (this.lava.isEmpty() ? "No lava in " + this.lookahead.intValue() + " blocks" : "Lava nearby, not in the way");
                  }
               }
            }
         }
      }
   }

   private void clearMarksKeepLava() {
      this.targets.clear();
      this.route.clear();
      this.hazards.clear();
   }

   @Override
   public void onWorld() {
      int a = this.opacity.intValue();

      for (BlockPos p : this.targets) {
         WorldGfx.box(
            p.getX(),
            p.getY(),
            p.getZ(),
            p.getX() + 1,
            p.getY() + 1,
            p.getZ() + 1,
            this.detouring ? -14249 : -4161281,
            a << 24 | (this.detouring ? 16762967 : 12615935),
            this.thickness.intValue(),
            false
         );
      }

      if (this.showLava.value()) {
         for (BlockPos p : this.lava) {
            WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, -46546, 1090472494, 1, true);
         }
      }

      if (this.showHazards.value()) {
         for (BlockPos p : this.hazards) {
            WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, -26052, 822057532, 1, true);
         }
      }

      if (this.showPockets.value() && this.seedPockets.value()) {
         int fy = mc.player == null ? 0 : mc.player.getBlockPos().getY();
         int shown = 0;

         for (SeedPockets.Pocket pk : this.pocketList) {
            if (++shown > 60) {
               break;
            }

            boolean tgt = this.pocketTarget != null && pk.x() == this.pocketTarget[0] && pk.z() == this.pocketTarget[1];
            int col = tgt ? -41006 : (pk.filledNear() > 0 ? -28752 : -5210881);
            WorldGfx.square(pk.x() - 2, pk.z() - 2, pk.x() + 2, pk.z() + 2, fy + 0.03, col, (tgt ? 80 : 40) << 24 | col & 16777215, tgt ? 2 : 1);
         }

         if (this.skirtPts != null) {
            for (int i = this.skirtIdx; i < this.skirtPts.size(); i++) {
               int[] s = this.skirtPts.get(i);
               int col = i == this.skirtIdx ? -10493441 : -12939344;
               WorldGfx.square(
                  s[0] - 1, s[1] - 1, s[0] + 1, s[1] + 1, fy + 0.04, col, 809144240 | (i == this.skirtIdx ? 1342177280 : 0), i == this.skirtIdx ? 2 : 1
               );
            }
         }

         for (long f : this.pockets.dug()) {
            BlockPos p = BlockPos.fromLong(f);
            WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, -13377328, 1345577168, 2, true);
         }

         for (long f : this.pockets.filled()) {
            BlockPos p = BlockPos.fromLong(f);
            WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, -50325, 1358904171, 2, true);
         }
      }

      if (this.baseSigns.value()) {
         for (Entry<Long, String> e : this.signs.entrySet()) {
            BlockPos p = BlockPos.fromLong(e.getKey());
            SmartTunnelGuide.ChunkEvidence ev = this.evidence.get(ChunkPos.toLong(p.getX() >> 4, p.getZ() >> 4));
            boolean base = ev != null && ev.score >= this.minEvidence.value();
            if (base) {
               WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, -11803766, 1078715274, 2, true);
            } else {
               WorldGfx.box(p.getX(), p.getY(), p.getZ(), p.getX() + 1, p.getY() + 1, p.getZ() + 1, 1884021642, 0, 1, false);
            }
         }
      }

      long[] goal = this.anchoredGoal != null ? this.anchoredGoal : this.pocketTarget;
      if (this.targetBeam.value() && goal != null && mc.player != null) {
         double gx = goal[0] + 0.5;
         double gz = goal[1] + 0.5;
         double gy = this.targetY.intValue();
         double pulse = 0.6 + 0.4 * Math.sin(System.currentTimeMillis() / 300.0);
         WorldGfx.line(gx, gy, gz, gx, gy + 40.0, gz, (int)(150.0 * pulse) << 24 | 8381360, 2, true);
         WorldGfx.square(gx - 1.0, gz - 1.0, gx + 1.0, gz + 1.0, gy + 0.02, -1065360464, 813687728, 1);
      }

      if (this.showPath.value()) {
         for (BlockPos p : this.route) {
            WorldGfx.square(p.getX() + 0.3, p.getZ() + 0.3, p.getX() + 0.7, p.getZ() + 0.7, p.getY() + 0.02, -1056964609, 1090519039, 1);
         }
      }
   }

   private void resetSpot(BlockPos p) {
      this.spotStart = p;
      this.dryFrom = this.walked;
      this.otherTunnels = 0;
      this.verdict = null;
      this.verdictWhy = null;
      this.advice = null;
      this.verdictAnnounced = false;
   }

   private void tickArea() {
      if (!this.areaAdvice.value()) {
         this.verdict = null;
      } else if (++this.areaTick % 20 == 0) {
         BlockPos p = mc.player.getBlockPos();
         if (this.spotStart == null || this.areaLast == null || this.areaLast.getManhattanDistance(p) > 200) {
            this.resetSpot(p);
         }

         this.areaLast = p;
         boolean found = false;

         for (SmartTunnelGuide.ChunkEvidence ev : this.evidence.values()) {
            if (ev.score >= this.minEvidence.value()) {
               found = true;
               break;
            }
         }

         if (!found) {
            for (Finds.Find f : Finds.all()) {
               if (("Stash".equals(f.source()) || "Base".equals(f.source()) && f.score() >= 50.0) && Math.hypot(f.x() - p.getX(), f.z() - p.getZ()) < 128.0) {
                  found = true;
                  break;
               }
            }
         }

         if (found) {
            this.dryFrom = this.walked;
            this.verdict = null;
            this.verdictAnnounced = false;
         } else {
            List<int[]> spots = new ArrayList<>();

            for (long k : this.pockets.dug()) {
               spots.add(new int[]{BlockPos.unpackLongX(k), BlockPos.unpackLongZ(k)});
            }

            for (Finds.Find fx : Finds.all()) {
               if ("Drill tunnel".equals(fx.source()) && !this.explored(fx.x(), fx.z(), 1)) {
                  spots.add(new int[]{fx.x(), fx.z()});
               }
            }

            List<int[]> clusters = new ArrayList<>();

            for (int[] s : spots) {
               if (!(Math.hypot(s[0] - p.getX(), s[1] - p.getZ()) > 96.0)) {
                  boolean joined = false;

                  for (int[] c : clusters) {
                     if (Math.abs(c[0] - s[0]) <= 16 && Math.abs(c[1] - s[1]) <= 16) {
                        joined = true;
                        break;
                     }
                  }

                  if (!joined) {
                     clusters.add(s);
                  }
               }
            }

            this.otherTunnels = clusters.size();
            long dry = this.walked - this.dryFrom;
            String v = null;
            String why = null;
            if (this.otherTunnels >= this.crowdedAt.intValue()) {
               v = "TOO CROWDED";
               why = this.otherTunnels + " other tunnels nearby, someone already dug here";
            } else if (dry >= this.giveUp.intValue()) {
               v = "NOTHING HERE";
               why = "Dug " + dry + "m and found no base signs";
            }

            this.verdict = v;
            this.verdictWhy = why;
            this.advice = v == null ? null : this.rtpAdvice(p);
            if (v != null && !this.verdictAnnounced) {
               this.verdictAnnounced = true;
               Notifications.info("Tunnel Guide", why + ". " + this.advice, true);
            }
         }
      }
   }

   private String rtpAdvice(BlockPos p) {
      boolean overworld = mc.world != null && mc.world.getRegistryKey() == World.OVERWORLD;
      DonutGoliaths.Goliath here = overworld ? DonutGoliaths.at(p.getX(), p.getZ()) : null;
      if (here != null && here.region() == 4) {
         int column = (int)Math.floor((p.getX() + 225000.0) / 12500.0);
         return column < 26 ? "Type /rtp east again, aim for the right side" : "Type /rtp east for a fresh spot";
      } else {
         return "Type /rtp east (NA East)";
      }
   }

   private void drawVerdict(DrawContext g) {
      if (this.verdict != null && !mc.options.hudHidden) {
         int sx = Projector.width() / 2;
         int sy = Projector.height() / 2 - 40;
         if (mc.crosshairTarget instanceof BlockHitResult hit && hit.getType() == net.minecraft.util.hit.HitResult.Type.BLOCK) {
            Vec3d at = hit.getPos();
            double[] s = new double[2];
            if (Projector.project(at.x, at.y, at.z, s)) {
               sx = (int)s[0];
               sy = (int)s[1];
            }
         }

         String[] lines = new String[]{this.verdict, this.verdictWhy, this.advice};
         int[] colors = new int[]{-43928, -1644818, -11870592};
         int w = 0;

         for (int i = 0; i < 3; i++) {
            w = Math.max(w, (int)(mc.textRenderer.getWidth(lines[i]) * (i == 0 ? 1.5F : 1.0F)));
         }

         int h = 48;
         int x1 = sx - w / 2 - 8;
         int y1 = sy - h / 2;
         Look.panel(g, x1, y1, x1 + w + 16, y1 + h, -43928);
         g.getMatrices().pushMatrix();
         g.getMatrices().translate(sx, y1 + 5);
         g.getMatrices().scale(1.5F, 1.5F);
         g.drawText(mc.textRenderer, lines[0], -mc.textRenderer.getWidth(lines[0]) / 2, 0, colors[0], true);
         g.getMatrices().popMatrix();
         g.drawCenteredTextWithShadow(mc.textRenderer, lines[1], sx, y1 + 22, colors[1]);
         g.drawCenteredTextWithShadow(mc.textRenderer, lines[2], sx, y1 + 34, colors[2]);
      }
   }

   @Override
   public void onHud(DrawContext g) {
      if (mc.player != null) {
         this.drawVerdict(g);
         if (this.hud.value()) {
            int px = this.drawX();
            int py = this.drawY();
            HudBox.frame(g, px, py, this.hudW(), this.hudH(), "Tunnel Guide", this.direction == null ? "paused" : this.direction.getId());
            int color = this.lavaDistance > 0 ? -43928 : (this.detouring ? -14249 : -920584);
            HudBox.row(g, px, py, 0, mc.textRenderer.trimToWidth(this.status, this.hudW() - 14), color);
            HudBox.row(g, px, py, 1, mc.textRenderer.trimToWidth(this.reason, this.hudW() - 14), -7432797);
            int dy = this.targetY.intValue() - mc.player.getBlockPos().getY();
            HudBox.row(
               g,
               px,
               py,
               2,
               "Y " + mc.player.getBlockPos().getY(),
               -7432797,
               dy == 0 ? "on target" : "target " + this.targetY.intValue(),
               dy == 0 ? -11870592 : -14249
            );
            HudBox.row(
               g,
               px,
               py,
               3,
               "Walked " + this.walked + "m, " + this.visited.size() + " chunks",
               -7432797,
               this.signs.size() + " signs" + (this.hazards.isEmpty() ? "" : ", " + this.hazards.size() + " hazards"),
               this.signs.isEmpty() ? -7432797 : -11870592
            );
            int row = 4;
            if (this.seedPockets.value()) {
               String seedRow = !this.pockets.status().isEmpty()
                  ? "Seed: " + this.pockets.status()
                  : (
                     this.skirtPts != null
                        ? "Circling cave " + Math.min(this.skirtIdx + 1, this.skirtPts.size()) + "/" + this.skirtPts.size()
                        : (
                           this.pocketTarget != null
                              ? (this.pocketKind.startsWith("pocket") ? "Pocket " : this.pocketKind + " ") + this.pocketTarget[0] + ", " + this.pocketTarget[1]
                              : (this.pockets.ready() ? "No pockets in range" : "Seed: starting")
                        )
                  );
               HudBox.row(
                  g,
                  px,
                  py,
                  row++,
                  seedRow,
                  this.pocketTarget != null ? -11870592 : -7432797,
                  this.pocketList.size() + " pockets, " + this.pockets.filled().size() + " filled, " + this.pockets.dug().size() + " dug",
                  this.pockets.filled().isEmpty() ? -7432797 : -14249
               );
            }

            long[] goal = this.anchoredGoal != null ? this.anchoredGoal : this.pocketTarget;
            if (goal != null) {
               BlockPos me = mc.player.getBlockPos();
               double gx = goal[0] - me.getX();
               double gz = goal[1] - me.getZ();
               double dist = Math.hypot(gx, gz);
               double yaw = Math.toRadians(mc.player.getYaw());
               double fx = -Math.sin(yaw);
               double fz = Math.cos(yaw);
               double ang = Math.toDegrees(Math.atan2(fx * gz - fz * gx, fx * gx + fz * gz));
               String turn = dist < 3.0
                  ? "here"
                  : (Math.abs(ang) < 20.0 ? "ahead" : (Math.abs(ang) > 150.0 ? "behind you" : (ang > 0.0 ? "turn left" : "turn right")));
               HudBox.row(
                  g, px, py, row++, "Goal " + goal[0] + ", " + goal[1], -7432797, Math.round(dist) + "m, " + turn, Math.abs(ang) < 20.0 ? -11870592 : -14249
               );
            }

            if (this.patternActive() && this.patternStart != null && this.pocketTarget == null) {
               long[] wp = this.waypoint(this.wpIndex);
               BlockPos p = mc.player.getBlockPos();
               long left = Math.round(Math.sqrt(Math.pow(wp[0] - p.getX(), 2.0) + Math.pow(wp[1] - p.getZ(), 2.0)));
               HudBox.row(g, px, py, row, (this.pattern.intValue() == 1 ? "Zigzag" : "Spiral") + " leg " + this.wpIndex, -7432797, left + "m to turn", -920584);
            }
         }
      }
   }

   @Override
   public BaseSetting.Num hudX() {
      return this.x;
   }

   @Override
   public BaseSetting.Num hudY() {
      return this.y;
   }

   @Override
   public int hudW() {
      return 240;
   }

   @Override
   public int hudH() {
      return HudBox.height(
         4
            + (this.anchoredGoal == null && this.pocketTarget == null ? 0 : 1)
            + (this.seedPockets.value() ? 1 : 0)
            + (this.patternActive() && this.pocketTarget == null ? 1 : 0)
      );
   }

   @Override
   public String hudName() {
      return this.getName();
   }

   private record ChunkEvidence(double score, boolean structure, boolean strong, String summary, BlockPos where) {
   }
}
