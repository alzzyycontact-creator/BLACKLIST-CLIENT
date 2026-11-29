#!/usr/bin/env python3
"""Port the Aslera-premium fork additions into the upstream source tree.

MUST run BEFORE rebrand.py (both the fork zip and the freshly checked-out
upstream tree are in ORIGINAL net.ccbluex name space; rebrand then renames
everything - paths, contents, Aslera -> Blacklist - in one pass).

  - seed set: every `Aslera*` class + the fork ModuleManager register() list
    (fork-added modules: Aura, Spotify, Cape, EnemyAura, GlassHud, ...)
  - closure: fork-only classes they import or reference from the same package
  - upstream classes (matched by name incl. Kotlin file-classes) are skipped
  - ModuleManager.registerInbuilt() is patched to register the fork modules
    in the fork's original order (rebrand renames the calls afterwards)

Usage: python3 port_aslera.py <lb-root> <fork-src-zip>
"""
import os
import re
import sys
import zipfile

lb = sys.argv[1]
zip_path = sys.argv[2]

z = zipfile.ZipFile(zip_path)
fork_paths = [n for n in z.namelist()
              if n.endswith(".java") and not n.endswith("package-info.java")]
by_base = {}
for n in fork_paths:
    by_base.setdefault(os.path.splitext(os.path.basename(n))[0], []).append(n)

# --- upstream class universe (FQNs: file stems, *Kt file-classes, declared types)
# Dedup is by FULL PATH (dir + name), not basename: the fork legitimately keeps
# same-named classes in different packages (e.g. render/ModuleAutoPearl vs the
# upstream misc/ModuleAutoPearl), which basename matching wrongly skipped and
# left the fork's imports unresolved.
up_fqn = set()
for root in ("src/main/kotlin", "src/main/java"):
    base = os.path.join(lb, root)
    for dirpath, _, files in os.walk(base):
        rel_dir = os.path.relpath(dirpath, base).replace(os.sep, "/")
        for f in files:
            if f.endswith((".kt", ".java")):
                b = os.path.splitext(f)[0]
                up_fqn.add(rel_dir + "/" + b)
                if f.endswith(".kt"):
                    up_fqn.add(rel_dir + "/" + b + "Kt")
for root in ("src/main/kotlin", "src/main/java"):
    base = os.path.join(lb, root)
    for dirpath, _, files in os.walk(base):
        rel_dir = os.path.relpath(dirpath, base).replace(os.sep, "/")
        for f in files:
            if not f.endswith(".kt"):
                continue
            with open(os.path.join(dirpath, f), encoding="utf-8") as fh:
                for line in fh:
                    m = re.match(r"\s*(?:@\w+(?:\([^)]*\))?\s+)*"
                                 r"(?:internal |private |public |protected )*"
                                 r"(?:abstract |sealed |open |data |enum |fun |value |inner |annotation )*"
                                 r"(?:class|object|interface) (\w+)", line)
                    if m:
                        up_fqn.add(rel_dir + "/" + m.group(1))
                        up_fqn.add(rel_dir + "/" + m.group(1) + "Kt")

# --- seed set
seed = set()
for n in fork_paths:
    b = os.path.splitext(os.path.basename(n))[0]
    if b.startswith("Aslera"):
        seed.add(n)
REGISTER_LIST = [
    "ModuleAura", "ModuleSpotify", "AsleraVisualClient", "AsleraSpaceColours",
    "ModuleCape", "ModuleEnemyAura", "ModuleItemGlint", "ModuleViewModel",
    "AsleraYoru", "ModuleJustHitbox", "ModuleShieldBreaker", "ModuleAutoTotem",
    "ModuleTriggerBot", "ModuleSpin360", "AsleraF5Fix", "ModuleAntiVanish",
    "ModuleCircleStrafe", "ModuleAutoMace", "ModuleBaseTool", "ModuleRelog",
    "Module3DMenu", "ModuleKarambit", "ModuleRenderChecker", "ModuleWetWorld",
    "ModuleGlassLook", "ModuleGlassHud", "ModuleTargetFx",
]
reg_final = []
for name in REGISTER_LIST:
    if name not in by_base:
        print("WARN: register module %s not in fork zip" % name, file=sys.stderr)
        continue
    seed.update(by_base[name])
    reg_final.append(name)

# --- closure over fork-only imports + same-package references
ported = set()

def deps_of(path, src):
    out = set()
    for m in re.finditer(r"import\s+(net\.ccbluex\.liquidbounce\.[\w.]+);", src):
        b = m.group(1).rsplit(".", 1)[-1]
        for cand in by_base.get(b, []):
            out.add(cand)
    dirname = os.path.dirname(path)
    for b, cands in by_base.items():
        if b == "package-info":
            continue
        for cand in cands:
            if os.path.dirname(cand) == dirname and re.search(r"\b" + re.escape(b) + r"\b", src):
                out.add(cand)
    return out

work = list(seed)
while work:
    path = work.pop()
    if path in ported:
        continue
    src = z.read(path).decode("utf-8", "replace")
    ported.add(path)
    for dep in deps_of(path, src):
        if dep not in ported:
            work.append(dep)

final = []
skipped = 0
for path in sorted(ported):
    stem = path[:-len(".java")]
    if stem in up_fqn:
        skipped += 1
        continue
    final.append(path)

# --- targeted repairs for known CFR damage found by the CI compile loop.
# Exact (old, new) string replacements keyed by fork basename; they run BEFORE
# rebrand, i.e. in the original net.ccbluex / Aslera name space.
FILE_FIXUPS = {
    "ModuleSpace.java": [
        ("super(\"Space\", ModuleCategories.RENDER, 0, null, false, false, false, false, null, false, 1020, null);",
         "super(\"Space\", ModuleCategories.RENDER, 0, null, false, false, false, false, null, false);"),
        ("""        PlayerTrailPoint playerTrailPoint = (PlayerTrailPoint)CollectionsKt.lastOrNull((Iterable)playerTrail);
        if (playerTrailPoint == null || (playerTrailPoint = playerTrailPoint.getPosition()) == null) {
            playerTrail.addLast(new PlayerTrailPoint(position, System.currentTimeMillis()));
            return;
        }
        PlayerTrailPoint lastPosition = playerTrailPoint;""",
         """        PlayerTrailPoint playerTrailPoint = (PlayerTrailPoint)CollectionsKt.lastOrNull((Iterable)playerTrail);
        Vec3 lastPosition = playerTrailPoint == null ? null : playerTrailPoint.getPosition();
        if (lastPosition == null) {
            playerTrail.addLast(new PlayerTrailPoint(position, System.currentTimeMillis()));
            return;
        }"""),
        ("    private final Color4b getPlayerFillColor() {",
         "    private final Color4b getPlayerFillColorDelegate() {"),
        ("    private final Color4b getPlayerOutlineColor() {",
         "    private final Color4b getPlayerOutlineColorDelegate() {"),
        ("""        Object object;
        Intrinsics.checkNotNullParameter((Object)entity, (String)"entity");
        if (INSTANCE.getRunning() && entity == ModuleSpace.INSTANCE.getMc().player) {
            Afterimage afterimage = (Afterimage)CollectionsKt.elementAtOrNull((Iterable)afterimages, (int)index);
            object = afterimage != null ? afterimage.getPosition() : null;
        } else {
            object = null;
        }
        return object;""",
         """        Intrinsics.checkNotNullParameter((Object)entity, (String)"entity");
        Vec3 position;
        if (INSTANCE.getRunning() && entity == ModuleSpace.INSTANCE.getMc().player) {
            Afterimage afterimage = (Afterimage)CollectionsKt.elementAtOrNull((Iterable)afterimages, (int)index);
            position = afterimage != null ? afterimage.getPosition() : null;
        } else {
            position = null;
        }
        return position;"""),
    ],
    "ModuleAntiVanish.java": [
        ("this.debugLeaks.computeIfAbsent(leak.id(), n -> new TreeMap()).merge(leak.type(), 1, Integer::sum);",
         "this.debugLeaks.computeIfAbsent(leak.id(), n -> new TreeMap<String, Integer>()).merge(leak.type(), 1, Integer::sum);"),
        ("""            object = new ArrayList();
            for (ClientboundCommandSuggestionsPacket.Entry entry : clientboundCommandSuggestionsPacket.suggestions()) {
                object.add((String)entry.text());
            }
            this.completions.add((List<String>)object);""",
         """            List<String> suggestionList = new ArrayList<String>();
            for (ClientboundCommandSuggestionsPacket.Entry entry : clientboundCommandSuggestionsPacket.suggestions()) {
                suggestionList.add((String)entry.text());
            }
            this.completions.add(suggestionList);"""),
    ],
    "ModuleBaseTool.java": [
        ("""                    object = levelChunkSectionArray[n3];
                    if (object == null || object.hasOnlyAir() || !object.getStates().maybeHas(blockState -> this.kind((BlockState)blockState) != 0)) continue;""",
         """                    LevelChunkSection section = levelChunkSectionArray[n3];
                    if (section == null || section.hasOnlyAir() || !section.getStates().maybeHas(blockState -> this.kind((BlockState)blockState) != 0)) continue;"""),
        ("BlockState blockState2 = object.getBlockState(j, n, i);",
         "BlockState blockState2 = section.getBlockState(j, n, i);"),
        ("""                object = null;
                if (n3 != 0) {
                    object = new float[256];
                    for (n2 = 0; n2 < 16; ++n2) {
                        for (n = 0; n < 16; ++n) {
                            object[n2 * 16 + n] = (LevelChunkSection)this.groundTop(levelChunk, chunkPos.getMinBlockX() + n, chunkPos.getMinBlockZ() + n2, mutableBlockPos);
                        }
                    }
                }
                this.found.put(chunkPos.pack(), new Found(chunkPos.x(), chunkPos.z(), (float[])object, List.copyOf(arrayList), List.copyOf(arrayList2), List.copyOf(arrayList3)));""",
         """                float[] ground = null;
                if (n3 != 0) {
                    ground = new float[256];
                    for (n2 = 0; n2 < 16; ++n2) {
                        for (n = 0; n < 16; ++n) {
                            ground[n2 * 16 + n] = this.groundTop(levelChunk, chunkPos.getMinBlockX() + n, chunkPos.getMinBlockZ() + n2, mutableBlockPos);
                        }
                    }
                }
                this.found.put(chunkPos.pack(), new Found(chunkPos.x(), chunkPos.z(), ground, List.copyOf(arrayList), List.copyOf(arrayList2), List.copyOf(arrayList3)));"""),
        ("                found2 = vec32.scale(2.0);",
         "                Vec3 tracerTarget = vec32.scale(2.0);"),
    ],
    "ModuleShieldBreaker.java": [
        ("import net.minecraft.client.multiplayer.MultiPlayerGameMode;",
         "import net.minecraft.client.multiplayer.MultiPlayerGameMode;\nimport net.minecraft.world.entity.player.Inventory;"),
        ("        entity = minecraft.player.getInventory();",
         "        Inventory inventory = minecraft.player.getInventory();"),
        ("        if (ItemCategorizationsKt.isAxe((TypedInstance<Item>)entity.getSelectedItem())) {",
         "        if (ItemCategorizationsKt.isAxe((TypedInstance<Item>)inventory.getSelectedItem())) {"),
        ("            ItemStack itemStack = entity.getItem(i);",
         "            ItemStack itemStack = inventory.getItem(i);"),
    ],
    "AsleraWetWorld.java": [
        ("""        memoryStack = RenderSystem.getSamplerCache();
        std140Builder = commandEncoder.createRenderPass(() -> "Aslera wet world", renderTarget.getColorTextureView(), Optional.empty());
        try {
            std140Builder.setPipeline(RenderSystem.getCompiledPipeline((RenderPipeline)pipeline));
            RenderSystem.bindDefaultUniforms((RenderPass)std140Builder);
            std140Builder.setUniform("WetWorldConfig", config);
            std140Builder.setUniform("SceneSampler", scene.getColorTextureView(), memoryStack.getClampToEdge(FilterMode.LINEAR));
            std140Builder.setUniform("DepthSampler", renderTarget.getDepthTextureView(), memoryStack.getClampToEdge(FilterMode.NEAREST));
            std140Builder.setUniform("HeightSampler", heights.getTextureView(), memoryStack.getClampToEdge(FilterMode.NEAREST));
            std140Builder.draw(3, 1, 0, 0);
        }
        finally {
            if (std140Builder != null) {
                std140Builder.close();
            }
        }""",
         """        var samplerCache = RenderSystem.getSamplerCache();
        RenderPass renderPass = commandEncoder.createRenderPass(() -> "Aslera wet world", renderTarget.getColorTextureView(), Optional.empty());
        try {
            renderPass.setPipeline(RenderSystem.getCompiledPipeline((RenderPipeline)pipeline));
            RenderSystem.bindDefaultUniforms(renderPass);
            renderPass.setUniform("WetWorldConfig", config);
            renderPass.setUniform("SceneSampler", scene.getColorTextureView(), samplerCache.getClampToEdge(FilterMode.LINEAR));
            renderPass.setUniform("DepthSampler", renderTarget.getDepthTextureView(), samplerCache.getClampToEdge(FilterMode.NEAREST));
            renderPass.setUniform("HeightSampler", heights.getTextureView(), samplerCache.getClampToEdge(FilterMode.NEAREST));
            renderPass.draw(3, 1, 0, 0);
        }
        finally {
            if (renderPass != null) {
                renderPass.close();
            }
        }"""),
    ],
    "AsleraSky.java": [
        ("(Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)\"Sampler0\", (Object)dynamicTexture)",
         "Map.of(\"Sampler0\", dynamicTexture)"),
    ],
    "AsleraMenu3D.java": [
        ("worldRenderEnvironment.start(bl ? panelBgraPipeline : panelPipeline, (Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)\"Sampler0\", (Object)((Object)panelTexture)), Map.of())",
         "worldRenderEnvironment.start(bl ? panelBgraPipeline : panelPipeline, Map.of(\"Sampler0\", panelTexture), Map.of())"),
        ("        minecraft = drawnCentre.subtract(drawnCamera).add(right.scale((dArray[0] - 0.5) * 2.0 * drawnHalfWidth)).add(up.scale((0.5 - dArray[1]) * 2.0 * drawnHalfHeight)).add(normal.scale(0.003));",
         "        Vec3 pointerCentre = drawnCentre.subtract(drawnCamera).add(right.scale((dArray[0] - 0.5) * 2.0 * drawnHalfWidth)).add(up.scale((0.5 - dArray[1]) * 2.0 * drawnHalfHeight)).add(normal.scale(0.003));"),
        ("            AsleraMenu3D.quad(vertexConsumer, matrix4f, (Vec3)minecraft, right.scale(d2 * 3.0), up.scale(d2 * 3.0), n, n);",
         "            AsleraMenu3D.quad(vertexConsumer, matrix4f, pointerCentre, right.scale(d2 * 3.0), up.scale(d2 * 3.0), n, n);"),
        ("            AsleraMenu3D.quad(vertexConsumer, matrix4f, (Vec3)minecraft, right.scale(d2), up.scale(d2), n2, n2);",
         "            AsleraMenu3D.quad(vertexConsumer, matrix4f, pointerCentre, right.scale(d2), up.scale(d2), n2, n2);"),
        ("""            for (int i = 0; i < 4; ++i) {
                Vec3 vec37;
                Vec3 vec38;
                Vec3 vec39;
""",
         """            for (int i = 0; i < 4; ++i) {
                Vec3 vec37;
                Vec3 vec38;
                Vec3 vec39;
                double var21_21;
"""),
    ],
    "AsleraModuleReset.java": [
        ("            ModeValueGroup modeValueGroup = (ModeValueGroup)value;",
         "            ModeValueGroup<?> modeValueGroup = (ModeValueGroup<?>)value;"),
    ],
    "AsleraLoadingScreen.java": [
        ("        shown = new WeakReference<Object>(null);",
         "        shown = new WeakReference<Screen>(null);"),
    ],
    "ModuleOnlineCounter.java": [
        ("""        Object object;
        Path path = Minecraft.getInstance().gameDirectory.toPath().resolve("aslera-online-id");
        if (Files.isRegularFile(path, new LinkOption[0]) && ((String)(object = (Object)Files.readString(path, StandardCharsets.UTF_8).trim())).matches("[0-9a-f]{32}")) {
            return object;
        }
        object = new byte[16];
        new SecureRandom().nextBytes((byte[])object);
        String string = HexFormat.of().formatHex((byte[])object);""",
         """        Path path = Minecraft.getInstance().gameDirectory.toPath().resolve("aslera-online-id");
        if (Files.isRegularFile(path, new LinkOption[0])) {
            String existing = Files.readString(path, StandardCharsets.UTF_8).trim();
            if (existing.matches("[0-9a-f]{32}")) {
                return existing;
            }
        }
        byte[] randomBytes = new byte[16];
        new SecureRandom().nextBytes(randomBytes);
        String string = HexFormat.of().formatHex(randomBytes);"""),
    ],
}

# Regex-based repairs; (pattern, replacement, flags, count). The AntiVanish
# tick() method is rewritten wholesale: CFR merged four different value types
# into three Object locals, which javac cannot recover from.
TICK_BODY = """        Minecraft minecraft = Minecraft.getInstance();
        ClientPacketListener clientPacketListener = minecraft.getConnection();
        if (minecraft.player == null || clientPacketListener == null) {
            return;
        }
        long l = System.currentTimeMillis();
        String string = minecraft.player.getGameProfile().name().toLowerCase(Locale.ROOT);
        if (minecraft.level != null) {
            IntOpenHashSet intOpenHashSet = new IntOpenHashSet();
            for (Entity entity : minecraft.level.entitiesForRendering()) {
                intOpenHashSet.add(entity.getId());
            }
            this.knownIds = intOpenHashSet;
            this.selfId = minecraft.player.getId();
            for (AbstractClientPlayer abstractClientPlayer : minecraft.level.players()) {
                if (abstractClientPlayer == minecraft.player) continue;
                this.idNames.put(abstractClientPlayer.getId(), abstractClientPlayer.getGameProfile().name());
            }
            if (this.packetLeak.get().booleanValue() || this.debug.get().booleanValue()) {
                this.collectLeaks(minecraft, l);
            } else {
                this.leaks.clear();
                this.waiting.clear();
                this.hidden.clear();
            }
        }
        if (minecraft.level != null) {
            for (AbstractClientPlayer abstractClientPlayer : minecraft.level.players()) {
                if (abstractClientPlayer == minecraft.player) continue;
                String string2 = abstractClientPlayer.getGameProfile().name();
                this.lastSeen.put(string2.toLowerCase(Locale.ROOT), new Seen(string2, abstractClientPlayer.position(), l));
            }
        }
        Map<String, String> map = new HashMap<String, String>();
        for (PlayerInfo playerInfo : clientPacketListener.getListedOnlinePlayers()) {
            String string3 = playerInfo.getProfile().name();
            map.put(string3.toLowerCase(Locale.ROOT), string3);
        }
        if (this.leaveCheck.get().booleanValue() && l >= this.quietUntil && !this.listed.isEmpty()) {
            ArrayList<String> arrayList = new ArrayList<String>();
            for (String string4 : this.listed.keySet()) {
                if (map.containsKey(string4) || string4.equals(string)) continue;
                arrayList.add(string4);
            }
            if (arrayList.size() <= 3) {
                for (String string5 : arrayList) {
                    this.pending.add(new Pending(this.listed.get(string5), l, false));
                }
            }
            for (Map.Entry<String, String> entry : map.entrySet()) {
                if (this.listed.containsKey(entry.getKey()) || !this.vanished.contains(entry.getKey())) continue;
                this.pending.add(new Pending(entry.getValue(), l, true));
            }
        }
        this.listed = map;
        Iterator<Pending> iterator = this.pending.iterator();
        while (iterator.hasNext()) {
            Pending pending = iterator.next();
            if (l - pending.at() < 1500L) continue;
            iterator.remove();
            String string4 = pending.name().toLowerCase(Locale.ROOT);
            boolean bl = this.mentioned(string4, pending.at() - 3000L, pending.at() + 1500L);
            if (this.debug.get().booleanValue() && bl) {
                this.debugLine(minecraft, pending.name(), pending.returning() ? " tab'a d\\u00f6nd\\u00fc, giri\\u015f mesaj\\u0131 vard\\u0131: normal giri\\u015f say\\u0131ld\\u0131." : " tab'dan \\u00e7\\u0131kt\\u0131, \\u00e7\\u0131k\\u0131\\u015f mesaj\\u0131 vard\\u0131: normal \\u00e7\\u0131k\\u0131\\u015f say\\u0131ld\\u0131.");
            }
            if (!(pending.returning() || bl || map.containsKey(string4))) {
                if (!this.vanished.add(string4)) continue;
                Seen seen = this.lastSeen.get(string4);
                boolean bl2 = seen != null && pending.at() - seen.at() <= 2000L;
                if (bl2) {
                    this.vanishedAt.put(string4, seen.pos());
                }
                if (bl2 && this.nearbyAlert.get().booleanValue() && this.near(minecraft, seen.pos())) {
                    this.watchTold.add(string4);
                    this.watching(minecraft, pending.name(), " yan\\u0131nda vanish'e girdi, seni izliyor (" + Math.round(seen.pos().distanceTo(minecraft.player.position())) + " blok).");
                    continue;
                }
                this.alert(minecraft, pending.name(), " vanish'e girdi (tab listesinden \\u00e7\\u0131kt\\u0131, \\u00e7\\u0131k\\u0131\\u015f mesaj\\u0131 yok).");
                continue;
            }
            if (!pending.returning()) continue;
            boolean bl3 = this.vanished.remove(string4);
            this.vanishedAt.remove(string4);
            this.watchTold.remove(string4);
            AbstractClientPlayer abstractClientPlayer = ModuleAntiVanish.body(minecraft, string4);
            if (!bl3 || bl) continue;
            if (abstractClientPlayer != null && this.near(minecraft, abstractClientPlayer.position())) {
                this.alert(minecraft, pending.name(), " yan\\u0131nda vanish'ten \\u00e7\\u0131kt\\u0131 (" + Math.round(abstractClientPlayer.distanceTo((Entity)minecraft.player)) + " blok).");
                continue;
            }
            this.alert(minecraft, pending.name(), " vanish'ten \\u00e7\\u0131kt\\u0131.");
        }
        if (this.completionCheck.get().booleanValue()) {
            if (l - this.lastCompletion >= 15000L && l >= this.quietUntil) {
                this.lastCompletion = l;
                clientPacketListener.send((Packet)new ServerboundCommandSuggestionPacket(4281164, "/msg "));
            }
            List<String> completions;
            while ((completions = this.completions.poll()) != null) {
                if (this.debug.get().booleanValue()) {
                    ArrayList<String> unmatched = new ArrayList<String>();
                    for (String string5 : completions) {
                        if (map.containsKey(string5.toLowerCase(Locale.ROOT))) continue;
                        unmatched.add(string5);
                    }
                    if (!unmatched.isEmpty()) {
                        this.debugLine(minecraft, "/msg", " \\u00f6nerisinde var, tab'da yok: " + String.join(", ", unmatched));
                    }
                }
                for (String string6 : completions) {
                    String string5 = string6.toLowerCase(Locale.ROOT);
                    if (!PLAYER_NAME.matcher(string6).matches() || string5.equals(string) || map.containsKey(string5) || !this.vanished.add(string5)) continue;
                    this.alert(minecraft, string6, " vanish'te (komut \\u00f6nerilerinde var, tab listesinde yok).");
                }
            }
        }
        this.findNearby(minecraft, map, string);
        this.debugTick(minecraft, clientPacketListener, map, l);
        Deque<Long> messageQueue = this.messages;
        synchronized (messageQueue) {
            while (!this.messageTimes.isEmpty() && l - this.messageTimes.peekFirst() > 12000L) {
                this.messageTimes.pollFirst();
                this.messages.pollFirst();
            }
        }"""

REGEX_FIXUPS = {
    "ModuleBaseTool.java": [
        (r"\.is\(\(Object\)", ".is(", 0, 0),
        (r"\(Vec3\)\(n != 0 \? found2 : null\)", "(Vec3)(n != 0 ? tracerTarget : null)", 0, 0),
    ],
    "ModuleAutoTotem.java": [
        (r"\.is\(\(Object\)", ".is(", 0, 0),
    ],
    "ModuleRenderChecker.java": [
        (r"optionInstance\.set\(\(Object\)", "optionInstance.set(", 0, 0),
    ],
    "ModuleAntiVanish.java": [
        (r"    private void tick\(\) \{.*?\n    \}\n\n    private void findNearby",
         "    private void tick() {\n" + TICK_BODY + "\n    }\n\n    private void findNearby",
         re.S, 1),
    ],
}
fixed_total = 0

# The premium LB-side hook imports com.larpclient.AsleraPremiumLarp (used by
# ModuleViewModel.streamHandPass + MixinGui.screenGraphics); the real premium
# core is not part of the fork zip, so ship a minimal no-op stand-in so the
# module tree compiles. Rebrand relocates it to com.blacklist together with
# the cosmetics.
STUB_PREMIUM_LARP = """package com.larpclient;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Minimal stand-in for the premium core hook (the decompiled fork references
 * two statics; they are no-ops here so the LB-side module tree compiles).
 */
public final class AsleraPremiumLarp {
    private AsleraPremiumLarp() {
    }

    public static boolean streamHandPass() {
        return false;
    }

    public static GuiGraphicsExtractor screenGraphics(GuiGraphicsExtractor graphics) {
        return graphics;
    }
}
"""

def apply_fixups(src, base):
    applied = 0
    for old, new in FILE_FIXUPS.get(base + ".java", []):
        if old in src:
            src = src.replace(old, new, 1)
            applied += 1
        else:
            print("WARN: fixup pattern not found in %s: %r" % (base, old[:64]),
                  file=sys.stderr)
    for pat, repl, flags, count in REGEX_FIXUPS.get(base + ".java", []):
        # lambda replacement: repl text is used literally (its backslash
        # sequences such as the java \uXXXX escapes must not be re-processed)
        src, n = re.subn(pat, lambda _m, _r=repl: _r, src,
                         count=count, flags=flags)
        applied += n
    return src, applied

# CFR cannot type Kotlin inline-extension receivers / untyped locals and emits
# illegal `void x;` declarations. Map each known pattern to its real type
# (derived from the upstream extension signatures) in a deterministic order.
VOID_FIXES = [
    (r"\bvoid (\$this\$drawCustomMesh[\w$]*)\s*;", "WorldRenderEnvironment \\1 = null;"),
    (r"\bvoid (\$this\$setPipeline[\w$]*)\s*;", "RenderPass \\1 = null;"),
    (r"\bvoid (\$this\$addVertex[\w$]*)\s*=", "VertexConsumer \\1 ="),
    (r"\bvoid (\$this\$addVertex[\w$]*)\s*;", "VertexConsumer \\1 = null;"),
    (r"\bvoid (read\$iv\$iv)\s*;", "boolean \\1 = false;"),
    (r"\bvoid (pose\d+)\s*;", "PoseStack.Pose \\1 = null;"),
    (r"\bvoid (center)\s*;", "double \\1 = 0.0;"),
    (r"\bvoid (var\d+_\d+)\s*=\s*(\$this\$addVertex[\w$]*)\s*;", "VertexConsumer \\1 = \\2;"),
    (r"\bvoid (var\d+_\d+)\s*=\s*(x\$iv|y\$iv)\s*;", "double \\1 = \\2;"),
    (r"\bvoid (var15_24)\s*;", "int \\1 = 0;"),
    (r"\bvoid ([\w$]+)\s*;", "Object \\1 = null;"),
    (r"\bvoid ([\w$]+)\s*=", "Object \\1 ="),
]
fixed_total = 0

print("seed=%d closure=%d ported=%d upstream-dupes-skipped=%d"
      % (len(seed), len(ported), len(final), skipped))

# --- write ported sources (original names; rebrand renames them later)
out_root = os.path.join(lb, "src", "main", "java")
written = 0
for path in final:
    src = z.read(path).decode("utf-8", "replace")
    # strip the CFR banner (license/attribution headers are absent in the
    # decompile; the GPL notice lives in LICENSE + upstream headers)
    src = re.sub(r"^/\*\*+.*?\*\*/\s*", "", src, count=1, flags=re.S)
    for pat, repl in VOID_FIXES:
        src, n = re.subn(pat, repl, src)
        fixed_total += n
    src, applied = apply_fixups(src, os.path.splitext(os.path.basename(path))[0])
    fixed_total += applied
    dst = os.path.join(out_root, path)
    os.makedirs(os.path.dirname(dst), exist_ok=True)
    with open(dst, "w", encoding="utf-8") as fh:
        fh.write(src)
    written += 1

stub_path = os.path.join(out_root, "com", "larpclient", "AsleraPremiumLarp.java")
os.makedirs(os.path.dirname(stub_path), exist_ok=True)
with open(stub_path, "w", encoding="utf-8") as fh:
    fh.write(STUB_PREMIUM_LARP)
print("written %d fork sources into src/main/java (%d fixes, + premium-larp stub)"
      % (written, fixed_total))

# every registered fork module must have landed on disk
missing_on_disk = []
for name in reg_final:
    hits = [p for p in final if os.path.splitext(os.path.basename(p))[0] == name]
    if not hits:
        missing_on_disk.append(name)
    for h in hits:
        if not os.path.exists(os.path.join(out_root, h)):
            missing_on_disk.append(name + " (not written)")
if missing_on_disk:
    print("ERROR: registered modules missing: %s" % missing_on_disk, file=sys.stderr)
    sys.exit(1)
print("all %d registered fork modules present on disk" % len(reg_final))

# --- register the fork modules in ModuleManager.registerInbuilt()
mm = os.path.join(lb, "src", "main", "kotlin", "net", "ccbluex", "liquidbounce",
                  "features", "module", "ModuleManager.kt")
with open(mm, encoding="utf-8") as fh:
    mm_src = fh.read()
ANCHOR = ("        builtin.forEach { module ->\n"
          "            addModule(module)\n"
          "            module.walkKeyPath()\n"
          "            module.verifyFallbackDescription()\n"
          "        }\n")
if "Fork module registrations" in mm_src:
    print("ModuleManager fork registrations already present")
elif ANCHOR in mm_src:
    lines = ["", "        // Fork module registrations (from the Aslera premium client)"]
    for name in reg_final:
        lines.append("        %s.register()" % name)
    mm_src = mm_src.replace(ANCHOR, ANCHOR + "\n".join(lines) + "\n")
    # explicit imports (upstream uses per-class imports, no wildcards)
    import_lines = []
    for name in reg_final:
        hits = [p for p in final
                if os.path.splitext(os.path.basename(p))[0] == name]
        for h in hits:
            fqn = h[:-len(".java")].replace("/", ".")
            import_lines.append("import %s" % fqn)
    if import_lines:
        mm_lines = mm_src.splitlines(keepends=True)
        last_import = max(i for i, l in enumerate(mm_lines) if l.startswith("import "))
        existing = {l.strip() for l in mm_lines if l.startswith("import ")}
        new_imports = [l + "\n" for l in import_lines if l not in existing]
        mm_lines[last_import + 1:last_import + 1] = new_imports
        mm_src = "".join(mm_lines)
        print("ModuleManager: added %d imports" % len(new_imports))
    with open(mm, "w", encoding="utf-8") as fh:
        fh.write(mm_src)
    print("ModuleManager: registered %d fork modules" % len(reg_final))
else:
    print("WARN: ModuleManager anchor not found", file=sys.stderr)

import collections
pkgs = collections.Counter(os.path.dirname(p) for p in final)
for pkg, cnt in sorted(pkgs.items()):
    print("  %4d  %s" % (cnt, pkg))
