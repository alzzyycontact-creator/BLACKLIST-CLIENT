package com.blacklist.basefinding;

import com.google.gson.GsonBuilder;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public final class Diagnostics {
   private static boolean recording;
   private static long receivedChunks;
   private static long unloadedChunks;
   private static final ArrayDeque<Map<String, Object>> renderSamples = new ArrayDeque<>();
   private static String label;
   private static long started;
   private static long ticks;
   private static long packets;
   private static long blocked;
   private static long corrections;
   private static long inventoryUpdates;
   private static long pings;
   private static double tickTotalMs;
   private static double tickMaxMs;
   private static long lastFrame;
   private static long frames;
   private static double frameTotalMs;
   private static double frameMaxMs;
   private static final Map<String, double[]> moduleTimings = new LinkedHashMap<>();
   private static final long[] histogram = new long[6];
   private static final ArrayDeque<Map<String, Object>> events = new ArrayDeque<>();

   private Diagnostics() {
   }

   public static synchronized void start(String name) {
      if (recording) {
         throw new IllegalStateException("Stop the current recording first");
      } else {
         label = name == null ? "manual" : name.substring(0, Math.min(80, name.length()));
         started = System.nanoTime();
         pings = 0L;
         inventoryUpdates = 0L;
         corrections = 0L;
         blocked = 0L;
         packets = 0L;
         ticks = 0L;
         frameMaxMs = 0.0;
         frameTotalMs = 0.0;
         tickMaxMs = 0.0;
         tickTotalMs = 0.0;
         frames = 0L;
         lastFrame = 0L;
         moduleTimings.clear();
         Arrays.fill(histogram, 0L);
         events.clear();
         renderSamples.clear();
         unloadedChunks = 0L;
         receivedChunks = 0L;
         recording = true;
      }
   }

   public static synchronized boolean active() {
      return recording;
   }

   public static synchronized void tick(long nanos) {
      if (recording) {
         double ms = Math.max(0L, nanos) / 1000000.0;
         ticks++;
         tickTotalMs += ms;
         tickMaxMs = Math.max(tickMaxMs, ms);
         int bucket = ms <= 5.0 ? 0 : (ms <= 10.0 ? 1 : (ms <= 20.0 ? 2 : (ms <= 50.0 ? 3 : (ms <= 100.0 ? 4 : 5))));
         histogram[bucket]++;
         if (ticks % 20L == 0L) {
            Map<String, Object> sample = new LinkedHashMap<>();
            sample.put("elapsedMs", (System.nanoTime() - started) / 1000000L);
            sample.put("receivedChunks", receivedChunks);
            sample.put("unloadedChunks", unloadedChunks);
            if (renderSamples.size() == 120) {
               renderSamples.removeFirst();
            }

            renderSamples.addLast(sample);
         }
      }
   }

   public static synchronized void packet(boolean rejected) {
      if (recording) {
         packets++;
         if (rejected) {
            blocked++;
            event("invalid-outbound");
         }
      }
   }

   public static synchronized void frame() {
      if (recording) {
         long now = System.nanoTime();
         if (lastFrame != 0L) {
            double ms = (now - lastFrame) / 1000000.0;
            frames++;
            frameTotalMs += ms;
            frameMaxMs = Math.max(frameMaxMs, ms);
         }

         lastFrame = now;
      }
   }

   public static synchronized void timing(String name, long nanos) {
      if (recording) {
         if (moduleTimings.containsKey(name) || moduleTimings.size() < 1024) {
            double[] stats = moduleTimings.computeIfAbsent(name, key -> new double[3]);
            double ms = Math.max(0L, nanos) / 1000000.0;
            stats[0]++;
            stats[1] += ms;
            stats[2] = Math.max(stats[2], ms);
         }
      }
   }

   public static synchronized void chunk(boolean received) {
      if (recording) {
         if (received) {
            receivedChunks++;
         } else {
            unloadedChunks++;
         }
      }
   }

   public static synchronized void correction() {
      if (recording) {
         corrections++;
         event("server-position-correction");
      }
   }

   public static synchronized void inventory() {
      if (recording) {
         inventoryUpdates++;
      }
   }

   public static synchronized void ping() {
      if (recording) {
         pings++;
      }
   }

   public static synchronized void event(String type) {
      if (recording) {
         if (events.size() == 256) {
            events.removeFirst();
         }

         events.addLast(Map.of("elapsedMs", (System.nanoTime() - started) / 1000000L, "type", type));
      }
   }

   public static synchronized String snapshot(boolean stop) {
      if (!recording) {
         throw new IllegalStateException("No active recording");
      } else {
         Map<String, Object> report = new LinkedHashMap<>();
         report.put("schema", 1);
         report.put("label", label);
         report.put("minecraft", "1.21.11");
         report.put(
            "clientVersion", ((ModContainer)FabricLoader.getInstance().getModContainer("blacklist-client").orElseThrow()).getMetadata().getVersion().getFriendlyString()
         );
         report.put("exportedAt", Instant.now().toString());
         report.put("durationMs", (System.nanoTime() - started) / 1000000L);
         report.put("ticks", ticks);
         report.put("tickMeanMs", ticks == 0L ? 0.0 : tickTotalMs / ticks);
         report.put("tickMaxMs", tickMaxMs);
         report.put("tickBucketsMs", List.of("<=5", "<=10", "<=20", "<=50", "<=100", ">100"));
         report.put("tickHistogram", histogram.clone());
         report.put("outboundObserved", packets);
         report.put("invalidOutboundBlocked", blocked);
         report.put("frameIntervalScope", "RenderProfiler.beginFrame wall-clock intervals; includes CPU/GPU waits and frame cap, not GPU execution time");
         report.put("worldHudFrameIntervals", frames);
         report.put("worldHudFrameMeanMs", frames == 0L ? 0.0 : frameTotalMs / frames);
         report.put("worldHudFrameMaxMs", frameMaxMs);
         report.put("moduleTimingColumns", List.of("calls", "totalMs", "maxMs"));
         report.put("moduleTimings", moduleTimings);
         report.put("serverPositionCorrections", corrections);
         report.put("inventoryUpdates", inventoryUpdates);
         report.put("pingsReceived", pings);
         report.put("receivedChunks", receivedChunks);
         report.put("unloadedChunks", unloadedChunks);
         report.put("renderSamples", List.copyOf(renderSamples));
         report.put("renderState", "unavailable");
         report.put("events", List.copyOf(events));
         report.put("antiCheatVerdict", "UNVERIFIED: attach server logs; corrections alone are not flags");
         if (stop) {
            recording = false;
         }

         return new GsonBuilder().setPrettyPrinting().create().toJson(report);
      }
   }

   public static Path path() {
      return FabricLoader.getInstance().getConfigDir().resolve("pameska/reports/session-" + UUID.randomUUID() + ".json");
   }
}
