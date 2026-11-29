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
        ("        Object object = new KProperty[]{", "        KProperty[] object = new KProperty[]{"),
        ("""        object = INSTANCE;
        Consumer<Event> handler$iv = ModuleSpace::tickHandler$lambda$0;
        short priority$iv = 0;
        boolean $i$f$handler = false;
        tickHandler = EventListenerKt.handler($this$handler_u24default$iv, GameTickEvent.class, priority$iv, handler$iv);
        $this$handler_u24default$iv = INSTANCE;
        handler$iv = ModuleSpace::worldChangeHandler$lambda$0;
        priority$iv = 0;
        $i$f$handler = false;
        worldChangeHandler = EventListenerKt.handler($this$handler_u24default$iv, WorldChangeEvent.class, priority$iv, handler$iv);
        $this$handler_u24default$iv = INSTANCE;
        handler$iv = ModuleSpace::renderHandler$lambda$0;
        priority$iv = 0;
        $i$f$handler = false;
        renderHandler = EventListenerKt.handler($this$handler_u24default$iv, WorldRenderEvent.class, priority$iv, handler$iv);""",
         """        $this$handler_u24default$iv = INSTANCE;
        Consumer<GameTickEvent> tickConsumer = ModuleSpace::tickHandler$lambda$0;
        tickHandler = EventListenerKt.handler($this$handler_u24default$iv, GameTickEvent.class, (short)0, tickConsumer);
        $this$handler_u24default$iv = INSTANCE;
        Consumer<WorldChangeEvent> worldChangeConsumer = ModuleSpace::worldChangeHandler$lambda$0;
        worldChangeHandler = EventListenerKt.handler($this$handler_u24default$iv, WorldChangeEvent.class, (short)0, worldChangeConsumer);
        $this$handler_u24default$iv = INSTANCE;
        Consumer<WorldRenderEvent> renderConsumer = ModuleSpace::renderHandler$lambda$0;
        renderHandler = EventListenerKt.handler($this$handler_u24default$iv, WorldRenderEvent.class, (short)0, renderConsumer);"""),
        ("""        object = new double[3];
        object[0] = (KProperty)0.14;
        object[1] = (KProperty)0.16;
        object[2] = (KProperty)0.12;
        AURORA_RIBBON_WIDTHS = (double[])object;
        object = new double[3];
        object[0] = (KProperty)130.0;
        object[1] = (KProperty)118.0;
        object[2] = (KProperty)100.0;
        AURORA_RIBBON_STRENGTHS = (double[])object;""",
         """        AURORA_RIBBON_WIDTHS = new double[]{0.14, 0.16, 0.12};
        AURORA_RIBBON_STRENGTHS = new double[]{130.0, 118.0, 100.0};"""),
        ("        LANDING_FILL_COLOR = new Color4b(255, 255, 255, 0, 8, null);",
         "        LANDING_FILL_COLOR = new Color4b(255, 255, 255, 0);"),
        ("        LANDING_OUTLINE_COLOR = new Color4b(255, 255, 255, 0, 8, null);",
         "        LANDING_OUTLINE_COLOR = new Color4b(255, 255, 255, 0);"),
        ("""        catch (Throwable bl3) {
            throwable = bl3;
            throw bl3;
        }""",
         """        catch (Throwable bl3x) {
            throwable = bl3x;
            throw bl3x;
        }"""),
        ('                    RenderShortcutsKt.drawSquareTexture$default(environment, (AbstractTexture)INSTANCE.getGhostOrbitTexture(), size, INSTANCE.getGhostOrbitColor().alpha(alpha).argb(), AnchorPoint.CENTER, false, 16, null);',
         '                    RenderShortcutsKt.drawSquareTexture(environment, (AbstractTexture)INSTANCE.getGhostOrbitTexture(), size, INSTANCE.getGhostOrbitColor().alpha(alpha).argb(), AnchorPoint.CENTER, false);'),
        ('            RenderShortcutsKt.drawSquareTexture$default(environment, (AbstractTexture)this.getGhostOrbitTexture(), size, color.argb(), AnchorPoint.CENTER, false, 16, null);',
         '            RenderShortcutsKt.drawSquareTexture(environment, (AbstractTexture)this.getGhostOrbitTexture(), size, color.argb(), AnchorPoint.CENTER, false);'),
        ('auroraEnabled$delegate = ValueGroup.bool$default(INSTANCE, "Aurora", true, null, 4, null);\n        fogEnabled$delegate = ValueGroup.bool$default(INSTANCE, "Fog", true, null, 4, null);\n        ghostEnabled$delegate = ValueGroup.bool$default(INSTANCE, "Ghost", true, null, 4, null);\n',
         'auroraEnabled$delegate = INSTANCE.bool("Aurora", true);\n        fogEnabled$delegate = INSTANCE.bool("Fog", true);\n        ghostEnabled$delegate = INSTANCE.bool("Ghost", true);\n'),
        ('fogStart$delegate = ValueGroup.integer$default((ValueGroup)INSTANCE, "FogStart", 2, new IntRange(0, 16), "blocks", null, 16, null);\n        fogEnd$delegate = ValueGroup.integer$default((ValueGroup)INSTANCE, "FogEnd", 20, new IntRange(8, 64), "blocks", null, 16, null);\n',
         'fogStart$delegate = INSTANCE.integer("FogStart", 2, 0, 16, "blocks");\n        fogEnd$delegate = INSTANCE.integer("FogEnd", 20, 8, 64, "blocks");\n'),
        ('private static final class OrbitPlane\n    extends Enum<OrbitPlane> {\n        public static final /* enum */ OrbitPlane VERTICAL_XZ = new OrbitPlane();\n        public static final /* enum */ OrbitPlane VERTICAL_YZ = new OrbitPlane();\n        public static final /* enum */ OrbitPlane HORIZONTAL = new OrbitPlane();\n        private static final /* synthetic */ OrbitPlane[] $VALUES;\n        private static final /* synthetic */ EnumEntries $ENTRIES;\n\n        public static OrbitPlane[] values() {\n            return (OrbitPlane[])$VALUES.clone();\n        }\n\n        public static OrbitPlane valueOf(String value) {\n            return Enum.valueOf(OrbitPlane.class, value);\n        }\n\n        @NotNull\n        public static EnumEntries<OrbitPlane> getEntries() {\n            return $ENTRIES;\n        }\n\n        static {\n            $VALUES = orbitPlaneArray = new OrbitPlane[]{OrbitPlane.VERTICAL_XZ, OrbitPlane.VERTICAL_YZ, OrbitPlane.HORIZONTAL};\n            $ENTRIES = EnumEntriesKt.enumEntries((Enum[])$VALUES);\n        }\n    }\n',
         'private enum OrbitPlane {\n        VERTICAL_XZ,\n        VERTICAL_YZ,\n        HORIZONTAL\n    }\n'),
        ('Color4b y2 = LANDING_FILL_COLOR;\n                int a$iv = (int)((float)72 * fade);\n                r$iv = $this$iv.r();\n                g$iv = $this$iv.g();\n                b$iv = $this$iv.b();\n',
         'Color4b landingColor = LANDING_FILL_COLOR;\n                int a$iv = (int)((float)72 * fade);\n                int r$iv = landingColor.r();\n                int g$iv = landingColor.g();\n                int b$iv = landingColor.b();\n'),
        ('Object object = iterator3;\n        block10: while (object.hasNext()) {\n            int n;\n            LandingEffect effect = object.next();\n',
         'Iterator<LandingEffect> landingIterator = iterator3;\n        block10: while (landingIterator.hasNext()) {\n            int n;\n            LandingEffect effect = landingIterator.next();\n'),
        ('''            return;
        }
        object = environment;
        RenderPipeline pipeline$iv = ClientRenderPipelines.quads(false);''',
         '''            return;
        }
        RenderPipeline pipeline$iv = ClientRenderPipelines.quads(false);'''),
        ('''                int r$iv = landingColor.r();
                int g$iv = landingColor.g();
                int b$iv = landingColor.b();''',
         '''                int r$iv2 = landingColor.r();
                int g$iv2 = landingColor.g();
                int b$iv2 = landingColor.b();'''),
        ('''INSTANCE.drawBlockSurface($this$drawLandingHighlights_u24lambda_u240, pose, minX, minY, minZ, minX + 1.0, minY + 1.0, minZ + 1.0, new Color4b(r$iv, g$iv, b$iv, a$iv));''',
         '''INSTANCE.drawBlockSurface($this$drawLandingHighlights_u24lambda_u240, pose, minX, minY, minZ, minX + 1.0, minY + 1.0, minZ + 1.0, new Color4b(r$iv2, g$iv2, b$iv2, a$iv));'''),

        ('''    private final LivingEntityRenderState copyForAfterimage(LivingEntityRenderState $this$copyForAfterimage, Vec3 position) {
        Object obj = $this$copyForAfterimage.getClass().getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);''',
         '''    private final LivingEntityRenderState copyForAfterimage(LivingEntityRenderState $this$copyForAfterimage, Vec3 position) {
        try {
        Object obj = $this$copyForAfterimage.getClass().getDeclaredConstructor(new Class[0]).newInstance(new Object[0]);'''),
        ('''        snapshot.x = position.x;
        snapshot.y = position.y;
        snapshot.z = position.z;
        return snapshot;
    }''',
         '''        snapshot.x = position.x;
        snapshot.y = position.y;
        snapshot.z = position.z;
        return snapshot;
        }
        catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }
    }'''),
        ('''                        double distance = (normalizedElevation - centers[band]) / AURORA_RIBBON_WIDTHS[band];
                        d = AURORA_RIBBON_STRENGTHS[band] * Math.exp(-distance * distance);''',
         '''                        double distance = (normalizedElevation - centers[n2]) / AURORA_RIBBON_WIDTHS[n2];
                        d = AURORA_RIBBON_STRENGTHS[n2] * Math.exp(-distance * distance);'''),
        ('''        if (blocks.isEmpty()) {
            return;
        }
        RenderPipeline pipeline$iv = ClientRenderPipelines.quads(false);''',
         '''        if (blocks.isEmpty()) {
            return;
        }
        $this$drawCustomMesh_u24default$iv = environment;
        RenderPipeline pipeline$iv = ClientRenderPipelines.quads(false);'''),
        ('''            PoseStack.Pose reach = pose2;''',
         '''            pose = pose2;'''),
        ('''        boolean $i$f$addVertex = false;
        VertexConsumer var37_22 = $this$addVertex$iv;''',
         '''        boolean $i$f$addVertex = false;
        $this$addVertex$iv = $this$quad;
        pose$iv = pose2;
        x$iv = d;
        y$iv = d2;
        VertexConsumer var37_22 = $this$addVertex$iv;'''),
        ('''        boolean $i$f$addVertex = false;
        VertexConsumer var25_16 = $this$addVertex$iv;''',
         '''        boolean $i$f$addVertex = false;
        $this$addVertex$iv = $this$line;
        pose$iv = pose2;
        x$iv = d;
        y$iv = d2;
        VertexConsumer var25_16 = $this$addVertex$iv;'''),
        ('''        double z$iv$iv = z$iv;
        boolean $i$f$addVertex2 = false;
        VertexConsumer vertexConsumer2 = $this$addVertex$iv$iv.addVertex(pose$iv$iv, (float)x$iv$iv, (float)y$iv$iv, (float)z$iv$iv);''',
         '''        double z$iv$iv = z$iv;
        boolean $i$f$addVertex2 = false;
        $this$addVertex$iv$iv = $this$addVertex$iv;
        pose$iv$iv = pose$iv;
        x$iv$iv = x$iv;
        y$iv$iv = y$iv;
        VertexConsumer vertexConsumer2 = $this$addVertex$iv$iv.addVertex(pose$iv$iv, (float)x$iv$iv, (float)y$iv$iv, (float)z$iv$iv);'''),
        ('''        double z$iv$iv = z$iv;
        boolean $i$f$addVertex2 = false;
        VertexConsumer vertexConsumer2 = $this$addVertex$iv$iv.addVertex(pose$iv$iv, (float)x$iv$iv, (float)y$iv$iv, (float)z$iv$iv);''',
         '''        double z$iv$iv = z$iv;
        boolean $i$f$addVertex2 = false;
        $this$addVertex$iv$iv = $this$addVertex$iv;
        pose$iv$iv = pose$iv;
        x$iv$iv = x$iv;
        y$iv$iv = y$iv;
        VertexConsumer vertexConsumer2 = $this$addVertex$iv$iv.addVertex(pose$iv$iv, (float)x$iv$iv, (float)y$iv$iv, (float)z$iv$iv);'''),
        ('''        InputStream $this$readNativeImage$iv = LiquidBounce.resource("particles/glow.png");
        boolean $i$f$readNativeImage = false;
        NativeImage nativeImage2 = NativeImage.read((InputStream)$this$readNativeImage$iv);''',
         '''        InputStream $this$readNativeImage$iv = LiquidBounce.resource("particles/glow.png");
        boolean $i$f$readNativeImage = false;
        NativeImage nativeImage2;
        try {
            nativeImage2 = NativeImage.read((InputStream)$this$readNativeImage$iv);
        }
        catch (Throwable throwable) {
            throw new RuntimeException(throwable);
        }'''),

        ('''        pose$iv$iv = pose$iv;
        x$iv$iv = x$iv;''',
         '''        pose$iv$iv = pose$iv.pose();
        x$iv$iv = x$iv;'''),
        ('''        pose$iv$iv = pose$iv;
        x$iv$iv = x$iv;''',
         '''        pose$iv$iv = pose$iv.pose();
        x$iv$iv = x$iv;'''),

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
        ('        Object object2 = clientPacketListener.getOnlinePlayers().iterator();\n',
         ''),
        ('        while (object2.hasNext()) {\n            object = (PlayerInfo)object2.next();\n            String object3 = object.getProfile().name();\n            this.uuidNames.put(object.getProfile().id(), object3);',
         '        Iterator<PlayerInfo> playerInfoIterator = clientPacketListener.getOnlinePlayers().iterator();\n        while (playerInfoIterator.hasNext()) {\n            PlayerInfo playerInfo = playerInfoIterator.next();\n            String object3 = playerInfo.getProfile().name();\n            this.uuidNames.put(playerInfo.getProfile().id(), object3);'),
        ('while ((object2 = this.debugNotes.poll()) != null) {\n            if (((DebugNote)((Object)object2)).player() != null) {\n                object = this.uuidNames.getOrDefault(((DebugNote)((Object)object2)).player(), ((DebugNote)((Object)object2)).player().toString().substring(0, 8));\n            } else {\n                object = this.idNames.get(((DebugNote)((Object)object2)).entity());\n                if (object == null) continue;\n            }\n            this.debugLine(minecraft, (String)object, ((DebugNote)((Object)object2)).text() + (String)(((DebugNote)((Object)object2)).entity() >= 0 ? " (#" + ((DebugNote)((Object)object2)).entity() + ")" : "") + ".");\n        }\n',
         'DebugNote debugNote;\n        while ((debugNote = (DebugNote)this.debugNotes.poll()) != null) {\n            String label;\n            if (debugNote.player() != null) {\n                label = this.uuidNames.getOrDefault(debugNote.player(), debugNote.player().toString().substring(0, 8));\n            } else {\n                label = this.idNames.get(debugNote.entity());\n                if (label == null) continue;\n            }\n            this.debugLine(minecraft, label, debugNote.text() + (String)(debugNote.entity() >= 0 ? " (#" + debugNote.entity() + ")" : "") + ".");\n        }\n'),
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
        ("""                int n;
                Found found2;
                int n2;""",
         """                int n;
                int n2;"""),
        ('(Vec3)(n != 0 ? found2 : null)',
         '(Vec3)(n != 0 ? tracerTarget : null)'),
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
        ('LOG.warn("Module reset: cannot read LiquidBounce\'s local storage", throwable);\n',
         'LOG.warn("Module reset: cannot read Aslera\'s local storage", throwable);\n'),
        ('continue;\n            }\n            break;\n        }',
         'continue;\n            }\n        }'),
    ],
    "AsleraLoadingScreen.java": [
        ("        shown = new WeakReference<Object>(null);",
         "        shown = new WeakReference<Screen>(null);"),        ('''        Font font = new Font("Segoe UI", 1, 1);''',
         '''        Font font = AsleraLoadingScreen.baseAwtFont();'''),
        ('''    private static void buildPremiumHead(int n) {''',
         '''    private static Font baseAwtFont() {
        try (InputStream stream = AsleraLoadingScreen.class.getResourceAsStream("/resources/blacklist/themes/blacklist/fonts/Inter-Black.ttf")) {
            if (stream != null) {
                return Font.createFont(Font.TRUETYPE_FONT, stream).deriveFont(Font.BOLD);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return new Font("Segoe UI", 1, 1);
    }

    private static void buildPremiumHead(int n) {'''),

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
    "AsleraAura.java": [
        ("""            for (Object object22 : list5) {
                arrayList.add(wingPlane.at(object22[0], object22[1]));
            }
            Object object3 = wingShape.centre();
            object22 = wingPlane.at((double)object3[0], (double)object3[1]);""",
         """            for (double[] point22 : list5) {
                arrayList.add(wingPlane.at(point22[0], point22[1]));
            }
            double[] centre = wingShape.centre();
            Vec3 centrePos = wingPlane.at((double)centre[0], (double)centre[1]);"""),
        ("""                object = (Vec3)arrayList.get(j);
                Vec3 vec38 = (Vec3)arrayList.get((j + 1) % arrayList.size());
                list2.add(new Quad((Vec3)object22, (Vec3)object, vec38, vec38, n3, n4, n4, n4));""",
         """                Vec3 p0 = (Vec3)arrayList.get(j);
                Vec3 vec38 = (Vec3)arrayList.get((j + 1) % arrayList.size());
                list2.add(new Quad((Vec3)centrePos, p0, vec38, vec38, n3, n4, n4, n4));"""),
        ("""            object = wingShape.tips();
            for (int j = 0; j < ((Vec3)object).length; ++j) {
                Vec3 vec39 = object[j];""",
         """            double[][] tips = wingShape.tips();
            for (int j = 0; j < tips.length; ++j) {
                double[] tipPoint = tips[j];"""),
        ("wingPlane.at((double)vec39[0], (double)vec39[1])), 0.012 * d3, n2, 130, list3);",
         "wingPlane.at((double)tipPoint[0], (double)tipPoint[1])), 0.012 * d3, n2, 130, list3);"),
        ("""                Vec3 vec310 = wingPlane.at((double)(object3[0] + (vec39[0] - object3[0]) * 0.3), (double)(object3[1] + (vec39[1] - object3[1]) * 0.3));
                Vec3 vec311 = wingPlane.at((double)(object3[0] + (vec39[0] - object3[0]) * 0.9), (double)(object3[1] + (vec39[1] - object3[1]) * 0.9));""",
         """                Vec3 vec310 = wingPlane.at((double)(centre[0] + (tipPoint[0] - centre[0]) * 0.3), (double)(centre[1] + (tipPoint[1] - centre[1]) * 0.3));
                Vec3 vec311 = wingPlane.at((double)(centre[0] + (tipPoint[0] - centre[0]) * 0.9), (double)(centre[1] + (tipPoint[1] - centre[1]) * 0.9));"""),
        ('        Object object;\n        AsleraAura.ensurePipelines();',
         '        MeshBuildScope object;\n        AsleraAura.ensurePipelines();'),
        ('        if ((object = AsleraAura.glowTexture()) != null && !list4.isEmpty()) {\n            AsleraAura.drawSprites(worldRenderEnvironment, spritePipeline, (DynamicTexture)object, list4);',
         '        DynamicTexture glowTexture2 = AsleraAura.glowTexture();\n        if (glowTexture2 != null && !list4.isEmpty()) {\n            AsleraAura.drawSprites(worldRenderEnvironment, spritePipeline, glowTexture2, list4);'),
        ('        if ((object = AsleraAura.softGlowTexture()) != null && !list3.isEmpty()) {\n            AsleraAura.drawSprites(worldRenderEnvironment, glowSpritePipeline, (DynamicTexture)object, list3);',
         '        DynamicTexture softGlowTexture2 = AsleraAura.softGlowTexture();\n        if (softGlowTexture2 != null && !list3.isEmpty()) {\n            AsleraAura.drawSprites(worldRenderEnvironment, glowSpritePipeline, softGlowTexture2, list3);'),
        ('                    if (j == 0 || j == ((Vec3)object).length - 1) continue;',
         '                    if (j == 0 || j == tips.length - 1) continue;'),
        ('                    arrayList3.add(object22.add(vec310.subtract((Vec3)object22).scale(0.62)));',
         '                    arrayList3.add(centrePos.add(vec310.subtract(centrePos).scale(0.62)));'),
        ('try (MeshBuildScope meshBuildScope = worldRenderEnvironment.start(renderPipeline, (Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)dynamicTexture), Map.of());){',
         'try (MeshBuildScope meshBuildScope = worldRenderEnvironment.start(renderPipeline, Map.of("Sampler0", dynamicTexture), Map.of());){'),
        ('private static void flushGlow(WorldRenderEnvironment worldRenderEnvironment, List<Quad> list2, List<Sprite> list3) {\n        Object object;\n',
         'private static void flushGlow(WorldRenderEnvironment worldRenderEnvironment, List<Quad> list2, List<Sprite> list3) {\n        MeshBuildScope object;\n'),
        ('''list4.add(new Sprite((Vec3)object22, (float)(2.3 * d3), AsleraAura.light((int)(28.0f * f), n)));''',
         '''list4.add(new Sprite((Vec3)centrePos, (float)(2.3 * d3), AsleraAura.light((int)(28.0f * f), n)));'''),

    ],
    "ModuleSpotify.java": [
        ("""                this.helper = object = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-File", path.toString(), "-ParentPid", Long.toString(ProcessHandle.current().pid()), "-CoverFile", this.coverFile.toString()).redirectError(ProcessBuilder.Redirect.DISCARD).start();""",
         """                this.helper = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-ExecutionPolicy", "Bypass", "-WindowStyle", "Hidden", "-File", path.toString(), "-ParentPid", Long.toString(ProcessHandle.current().pid()), "-CoverFile", this.coverFile.toString()).redirectError(ProcessBuilder.Redirect.DISCARD).start();"""),
        ("                try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(((Process)object).getInputStream(), StandardCharsets.UTF_8));){",
         "                try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(this.helper.getInputStream(), StandardCharsets.UTF_8));){"),
        ('                object = Files.createTempDirectory("aslera-spotify", new FileAttribute[0]);\n                object.toFile().deleteOnExit();\n                this.coverFile = object.resolve("cover.png");',
         '                Path tempDir = Files.createTempDirectory("aslera-spotify", new FileAttribute[0]);\n                tempDir.toFile().deleteOnExit();\n                this.coverFile = tempDir.resolve("cover.png");'),
        ('''                    ((Process)object).destroy();''',
         '''                    this.helper.destroy();'''),
    ],
    "ModuleAutoPearl.java": [
        ("""        Minecraft minecraft;
        if (!this.throwing || this.resending || packetEvent.getOrigin() != TransferOrigin.OUTGOING || !((minecraft = packetEvent.getPacket()) instanceof ServerboundUseItemPacket) || (serverboundUseItemPacket = (ServerboundUseItemPacket)minecraft).xRot() == this.throwPitch && serverboundUseItemPacket.yRot() == this.throwYaw) {""",
         """        Minecraft minecraft;
        Object packet;
        if (!this.throwing || this.resending || packetEvent.getOrigin() != TransferOrigin.OUTGOING || !((packet = packetEvent.getPacket()) instanceof ServerboundUseItemPacket) || (serverboundUseItemPacket = (ServerboundUseItemPacket)packet).xRot() == this.throwPitch && serverboundUseItemPacket.yRot() == this.throwYaw) {"""),
    ],
    "ModuleAutoMace.java": [
        ("""            player = ModuleAutoMace.chest(livingEntity3).subtract(vec3);
            double d4 = player.length();
            double d5 = d4 < 1.0E-4 ? 0.0 : Math.acos(Mth.clamp((double)(player.dot(vec32) / d4), (double)-1.0, (double)1.0));""",
         """            Vec3 direction = ModuleAutoMace.chest(livingEntity3).subtract(vec3);
            double d4 = direction.length();
            double d5 = d4 < 1.0E-4 ? 0.0 : Math.acos(Mth.clamp((double)(direction.dot(vec32) / d4), (double)-1.0, (double)1.0));"""),
    ],
    "AsleraKarambitProperty.java": [
        ("    public static final MapCodec<AsleraKarambitProperty> MAP_CODEC = MapCodec.unit((Object)INSTANCE);",
         "    public static final MapCodec<AsleraKarambitProperty> MAP_CODEC = MapCodec.unit(INSTANCE);"),
    ],
    "AsleraOptimizer.java": [
        ('            jsonElement32 = new ArrayList();\n            if (Files.isRegularFile(path3, new LinkOption[0]) && (jsonObject = JsonParser.parseString((String)Files.readString(path3, StandardCharsets.UTF_8)).getAsJsonObject()).has("managed")) {\n                for (String string22 : jsonObject.getAsJsonArray("managed")) {\n                    jsonElement32.add(string22.getAsString());\n                }\n            }\n            jsonObject = new ArrayList(arrayList);\n            jsonObject.removeAll((Collection<?>)jsonElement32);\n            int n = Runtime.version().feature();\n            string22 = System.getProperty("os.arch", "");\n            long l2 = AsleraOptimizer.totalRamMb();\n            List<String> list2 = AsleraOptimizer.chooseFlags(n, string22, l, l2, (List<String>)jsonObject);\n            ArrayList<String> arrayList2 = new ArrayList<String>((Collection<String>)jsonObject);',
         '            List<String> managed = new ArrayList<String>();\n            if (Files.isRegularFile(path3, new LinkOption[0])) {\n                JsonObject managedCfg = JsonParser.parseString((String)Files.readString(path3, StandardCharsets.UTF_8)).getAsJsonObject();\n                if (managedCfg.has("managed")) {\n                    for (String string22 : managedCfg.getAsJsonArray("managed")) {\n                        managed.add(string22.getAsString());\n                    }\n                }\n            }\n            List<String> current = new ArrayList<String>(arrayList);\n            current.removeAll(managed);\n            int n = Runtime.version().feature();\n            string22 = System.getProperty("os.arch", "");\n            long l2 = AsleraOptimizer.totalRamMb();\n            List<String> list2 = AsleraOptimizer.chooseFlags(n, string22, l, l2, current);\n            ArrayList<String> arrayList2 = new ArrayList<String>(current);'),
        ('            if (!arrayList2.equals(arrayList)) {\n                jsonArray = new JsonArray();\n                for (String object : arrayList2) {\n                    jsonArray.add(object);\n                }\n                jsonObject3.add("jvmArgs", (JsonElement)jsonArray);\n                AsleraOptimizer.writeAtomically(path2, GSON.toJson((JsonElement)jsonObject2));\n            }\n            jsonArray = new JsonObject();\n            JsonArray jsonArray2 = new JsonArray();\n            for (String string : list2) {\n                jsonArray2.add(string);\n            }\n            jsonArray.add("managed", (JsonElement)jsonArray2);\n            AsleraOptimizer.writeAtomically(path3, GSON.toJson((JsonElement)jsonArray));',
         '            if (!arrayList2.equals(arrayList)) {\n                JsonArray jvmArgsJson = new JsonArray();\n                for (String flag : arrayList2) {\n                    jvmArgsJson.add(flag);\n                }\n                jsonObject3.add("jvmArgs", (JsonElement)jvmArgsJson);\n                AsleraOptimizer.writeAtomically(path2, GSON.toJson((JsonElement)jsonObject2));\n            }\n            JsonObject managedJson = new JsonObject();\n            JsonArray jsonArray2 = new JsonArray();\n            for (String string : list2) {\n                jsonArray2.add(string);\n            }\n            managedJson.add("managed", (JsonElement)jsonArray2);\n            AsleraOptimizer.writeAtomically(path3, GSON.toJson((JsonElement)managedJson));'),
        ('            List<String> managed = new ArrayList<String>();\n            if (Files.isRegularFile(path3, new LinkOption[0])) {\n                JsonObject managedCfg = JsonParser.parseString((String)Files.readString(path3, StandardCharsets.UTF_8)).getAsJsonObject();\n                if (managedCfg.has("managed")) {\n                    for (String string22 : managedCfg.getAsJsonArray("managed")) {\n                        managed.add(string22.getAsString());\n                    }\n                }\n            }\n            List<String> current = new ArrayList<String>(arrayList);\n            current.removeAll(managed);\n            int n = Runtime.version().feature();\n            string22 = System.getProperty("os.arch", "");\n            long l2 = AsleraOptimizer.totalRamMb();\n            List<String> list2 = AsleraOptimizer.chooseFlags(n, string22, l, l2, current);\n            ArrayList<String> arrayList2 = new ArrayList<String>(current);',
         '            List<String> managed = new ArrayList<String>();\n            if (Files.isRegularFile(path3, new LinkOption[0])) {\n                JsonObject managedCfg = JsonParser.parseString((String)Files.readString(path3, StandardCharsets.UTF_8)).getAsJsonObject();\n                if (managedCfg.has("managed")) {\n                    for (JsonElement managedEntry : managedCfg.getAsJsonArray("managed")) {\n                        managed.add(managedEntry.getAsString());\n                    }\n                }\n            }\n            List<String> current = new ArrayList<String>(arrayList);\n            current.removeAll(managed);\n            int javaFeature = Runtime.version().feature();\n            String arch = System.getProperty("os.arch", "");\n            long ramMb = AsleraOptimizer.totalRamMb();\n            List<String> list2 = AsleraOptimizer.chooseFlags(javaFeature, arch, l, ramMb, current);\n            ArrayList<String> arrayList2 = new ArrayList<String>(current);'),
        ('String string22;\n            JsonObject jsonObject;\n            JsonElement jsonElement32;\n            Path path = FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize();\n',
         'String string22;\n            JsonObject jsonObject;\n            Path path = FabricLoader.getInstance().getGameDir().toAbsolutePath().normalize();\n'),
        ('LOG.info("Java {} {}, {} MB of RAM, {} MB for the game: {} ({})", new Object[]{n, string22, l2, l, list2, bl ? "in use now" : "used from the next start"});\n',
         'LOG.info("Java {} {}, {} MB of RAM, {} MB for the game: {} ({})", new Object[]{javaFeature, arch, ramMb, l, list2, bl ? "in use now" : "used from the next start"});\n'),
    ],
    "AsleraDiscordProfile.java": [
        ("""        Set<String> set3 = set2 = AsleraDiscordProfile.tokens().has(string) ? AsleraDiscordProfile.text(AsleraDiscordProfile.tokens(), string) : null;
        if (set2 == null) {
            return;
        }
        Thread thread = new Thread(() -> AsleraDiscordProfile.take(AsleraDiscordProfile.post("/discord/refresh", "refresh_token", set2), false), "Aslera Discord Refresh");""",
         """        String token = AsleraDiscordProfile.tokens().has(string) ? AsleraDiscordProfile.text(AsleraDiscordProfile.tokens(), string) : null;
        if (token == null) {
            return;
        }
        Thread thread = new Thread(() -> AsleraDiscordProfile.take(AsleraDiscordProfile.post("/discord/refresh", "refresh_token", token), false), "Aslera Discord Refresh");"""),
        ("""        object = AsleraDiscordProfile.text(jsonObject, "code");
        if (object == null) {
            throw new IOException("AUTHORIZE gave no code");
        }
        return object;""",
         """        String code = AsleraDiscordProfile.text(jsonObject, "code");
        if (code == null) {
            throw new IOException("AUTHORIZE gave no code");
        }
        return code;"""),
        ('        Object object = new String[]{"id", "username", "global_name", "avatar"};\n        int n = ((String[])object).length;\n        for (int i = 0; i < n; ++i) {\n            String string = object[i];',
         '        String[] fields = new String[]{"id", "username", "global_name", "avatar"};\n        int n = fields.length;\n        for (int i = 0; i < n; ++i) {\n            String string = fields[i];'),
        ('if (jsonObject.has("avatar_decoration_data") && jsonObject.get("avatar_decoration_data").isJsonObject() && (object = AsleraDiscordProfile.text(jsonObject.getAsJsonObject("avatar_decoration_data"), "asset")) != null) {\n            jsonObject2.addProperty("decoration", (String)object);\n        }\n',
         'if (jsonObject.has("avatar_decoration_data") && jsonObject.get("avatar_decoration_data").isJsonObject() ) {\n            String decoration = AsleraDiscordProfile.text(jsonObject.getAsJsonObject("avatar_decoration_data"), "asset");\n            if (decoration != null) {\n                jsonObject2.addProperty("decoration", decoration);\n            }\n        }\n'),
        ('''object = new JsonArray();
                object.add("identify");
                jsonObject.add("scopes", (JsonElement)object);''',
         '''JsonArray jsonArray = new JsonArray();
                jsonArray.add("identify");
                jsonObject.add("scopes", jsonArray);'''),

    ],
    "AsleraEyeMark.java": [
        ('        VertexConsumer vertexConsumer;\n',
         '        VertexConsumer vertexConsumer;\n        MeshBuildScope meshBuildScope;\n'),
        ('(Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)this.glowTexture)',
         'Map.of("Sampler0", this.glowTexture)'),
        ('(Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)this.eyeTexture)',
         'Map.of("Sampler0", this.eyeTexture)'),
        ('if (d < 0.58) {\n                    var15_14 = d / 0.58;\n                    double d3 = 0.82 + 0.18 * Math.sin(d2 * 29.0 + Math.sin(d2 * 7.0) * 2.5) * Math.sin(d2 * 11.0 + var15_14 * 9.0);\n                    n7 = AsleraEyeMark.mix(n3, n2, Math.pow(var15_14, 2.0));\n                    n7 = AsleraEyeMark.scale(n7, d3);\n                    n7 = AsleraEyeMark.mix(n7, AsleraEyeMark.towardsWhite(n, 0.45), Math.exp(-Math.pow((var15_14 - 0.3) / 0.08, 2.0)) * 0.7);\n                    n7 = AsleraEyeMark.mix(n7, 393740, AsleraEyeMark.smooth01((var15_14 - 0.84) / 0.16) * 0.85);\n                } else {\n                    var15_14 = (d - 0.58) / 2.561592653589793;\n                    n7 = AsleraEyeMark.mix(n4, n, Math.exp(-var15_14 * 9.0) * 0.45);\n                    n7 = AsleraEyeMark.mix(n7, n6, AsleraEyeMark.smooth01((var15_14 - 0.35) / 0.65) * 0.75);\n                    float f = this.veins[i * 512 + j];\n                    if (f > 0.0f) {\n                        n7 = AsleraEyeMark.mix(n7, n5, (double)Math.min(1.0f, f) * (0.85 - 0.35 * var15_14) * AsleraEyeMark.smooth01(var15_14 / 0.18));\n                    }\n                }\n                bufferedImage.setRGB(j, i, 0xFF000000 | n7);\n',
         'if (d < 0.58) {\n                    double phase = d / 0.58;\n                    double d3 = 0.82 + 0.18 * Math.sin(d2 * 29.0 + Math.sin(d2 * 7.0) * 2.5) * Math.sin(d2 * 11.0 + phase * 9.0);\n                    n7 = AsleraEyeMark.mix(n3, n2, Math.pow(phase, 2.0));\n                    n7 = AsleraEyeMark.scale(n7, d3);\n                    n7 = AsleraEyeMark.mix(n7, AsleraEyeMark.towardsWhite(n, 0.45), Math.exp(-Math.pow((phase - 0.3) / 0.08, 2.0)) * 0.7);\n                    n7 = AsleraEyeMark.mix(n7, 393740, AsleraEyeMark.smooth01((phase - 0.84) / 0.16) * 0.85);\n                } else {\n                    phase = (d - 0.58) / 2.561592653589793;\n                    n7 = AsleraEyeMark.mix(n4, n, Math.exp(-phase * 9.0) * 0.45);\n                    n7 = AsleraEyeMark.mix(n7, n6, AsleraEyeMark.smooth01((phase - 0.35) / 0.65) * 0.75);\n                    float f = this.veins[i * 512 + j];\n                    if (f > 0.0f) {\n                        n7 = AsleraEyeMark.mix(n7, n5, (double)Math.min(1.0f, f) * (0.85 - 0.35 * phase) * AsleraEyeMark.smooth01(phase / 0.18));\n                    }\n                }\n                bufferedImage.setRGB(j, i, 0xFF000000 | n7);\n'),
        ('try (MeshBuildScope meshBuildScope = worldRenderEnvironment.start(this.addQuads, Map.of(), Map.of());){\n            double d13;\n            vertexConsumer = meshBuildScope.getConsumer();\n',
         'try (MeshBuildScope meshBuildScopeQuads = worldRenderEnvironment.start(this.addQuads, Map.of(), Map.of());){\n            double d13;\n            vertexConsumer = meshBuildScopeQuads.getConsumer();\n'),
        ('''if (d < 0.58) {
                    double phase = d / 0.58;''',
         '''double phase = d < 0.58 ? d / 0.58 : (d - 0.58) / 2.561592653589793;
                if (d < 0.58) {'''),
        ('''                } else {
                    phase = (d - 0.58) / 2.561592653589793;
                    n7 = AsleraEyeMark.mix(n4, n, Math.exp(-phase * 9.0) * 0.45);''',
         '''                } else {
                    n7 = AsleraEyeMark.mix(n4, n, Math.exp(-phase * 9.0) * 0.45);'''),
        ('''worldRenderEnvironment.start(this.addSprites, (Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)this.glowTexture), Map.of());''',
         '''worldRenderEnvironment.start(this.addSprites, Map.of("Sampler0", (AbstractTexture)this.glowTexture), Map.of());'''),

    ],
    "ModuleGlassHud.java": [
        ('        int n4;\n        Object object2;\n        boolean bl2 = this.showTags.get();\n        for (Object object2 : ModuleManager.INSTANCE) {\n            String string;\n            if (object2 == this) continue;\n            n4 = ((ToggleableValueGroup)object2).getEnabled() && !((ClientModule)object2).getHidden() ? 1 : 0;\n            Row row3 = this.rows.get(object2);\n            if (row3 == null) {\n                if (n4 == 0) continue;\n                row3 = new Row();\n                this.rows.put((ClientModule)object2, row3);\n            }\n            float f3 = n4 != 0 ? 1.0f : 0.0f;\n            row3.show = row3.show + (f3 - row3.show) * Math.min(1.0f, f2 * (n4 != 0 ? 11.0f : 13.0f));\n            if (Math.abs(f3 - row3.show) < 0.002f) {\n                row3.show = f3;\n            }\n            String string2 = ((Value)object2).getName();\n            String string3 = string = bl2 ? ((ClientModule)object2).getTag() : null;\n            if (string2.equals(row3.name) && Objects.equals(string, row3.tag) && row3.widthScale == n2 * 31 + n) continue;\n            row3.name = string2;\n            row3.tag = string;\n            row3.width = Math.round((float)font.width((FormattedText)ModuleGlassHud.label(string2, string, style)) * f);\n            row3.widthScale = n2 * 31 + n;\n        }\n        Iterator<Object> iterator2 = this.rows.entrySet().iterator();\n        while (iterator2.hasNext()) {\n            object2 = (Map.Entry)iterator2.next();\n            if (!(((Row)object2.getValue()).show <= 0.0f) || ((ClientModule)object2.getKey()).getEnabled()) continue;\n            iterator2.remove();\n        }\n        object2 = new ArrayList<Row>(this.rows.values());\n        object2.sort((row, row2) -> row2.width != row.width ? Integer.compare(row2.width, row.width) : row.name.compareTo(row2.name));',
         '        int n4;\n        boolean bl2 = this.showTags.get();\n        for (ClientModule module : ModuleManager.INSTANCE) {\n            String string;\n            if (module == this) continue;\n            n4 = module.getEnabled() && !module.getHidden() ? 1 : 0;\n            Row row3 = this.rows.get(module);\n            if (row3 == null) {\n                if (n4 == 0) continue;\n                row3 = new Row();\n                this.rows.put(module, row3);\n            }\n            float f3 = n4 != 0 ? 1.0f : 0.0f;\n            row3.show = row3.show + (f3 - row3.show) * Math.min(1.0f, f2 * (n4 != 0 ? 11.0f : 13.0f));\n            if (Math.abs(f3 - row3.show) < 0.002f) {\n                row3.show = f3;\n            }\n            String string2 = module.getName();\n            String string3 = string = bl2 ? module.getTag() : null;\n            if (string2.equals(row3.name) && Objects.equals(string, row3.tag) && row3.widthScale == n2 * 31 + n) continue;\n            row3.name = string2;\n            row3.tag = string;\n            row3.width = Math.round((float)font.width((FormattedText)ModuleGlassHud.label(string2, string, style)) * f);\n            row3.widthScale = n2 * 31 + n;\n        }\n        Iterator<Map.Entry<ClientModule, Row>> iterator2 = this.rows.entrySet().iterator();\n        while (iterator2.hasNext()) {\n            Map.Entry<ClientModule, Row> entry2 = iterator2.next();\n            if (!(entry2.getValue().show <= 0.0f) || entry2.getKey().getEnabled()) continue;\n            iterator2.remove();\n        }\n        ArrayList<Row> sortedRows = new ArrayList<Row>(this.rows.values());\n        sortedRows.sort((row, row2) -> row2.width != row.width ? Integer.compare(row2.width, row.width) : row.name.compareTo(row2.name));'),
        ('        Iterator iterator3 = object2.iterator();',
         '        Iterator<Row> iterator3 = sortedRows.iterator();'),
    ],
    "ModuleMotionBlur.java": [
        ('        super("MotionBlur", ModuleCategories.RENDER, 0, null, false, false, false, false, null, false, 1020, null);',
         '        super("MotionBlur", ModuleCategories.RENDER, 0, null, false, false, false, false, null, false);'),
        ('        Object object = new KProperty[]{new PropertyReference1Impl(ModuleMotionBlur.class, "strength", "getStrength()F", 0)};',
         '        KProperty[] object = new KProperty[]{new PropertyReference1Impl(ModuleMotionBlur.class, "strength", "getStrength()F", 0)};'),
        ('        object = INSTANCE;\n        Consumer<Event> handler$iv = ModuleMotionBlur::worldChangeHandler$lambda$0;\n        short priority$iv = 0;\n        boolean $i$f$handler = false;\n        worldChangeHandler = EventListenerKt.handler($this$handler_u24default$iv, WorldChangeEvent.class, priority$iv, handler$iv);\n        $this$handler_u24default$iv = INSTANCE;\n        handler$iv = ModuleMotionBlur::worldRenderHandler$lambda$0;\n        priority$iv = 0;\n        $i$f$handler = false;\n        worldRenderHandler = EventListenerKt.handler($this$handler_u24default$iv, WorldRenderEvent.class, priority$iv, handler$iv);',
         '        $this$handler_u24default$iv = INSTANCE;\n        Consumer<WorldChangeEvent> worldChangeConsumer = ModuleMotionBlur::worldChangeHandler$lambda$0;\n        worldChangeHandler = EventListenerKt.handler($this$handler_u24default$iv, WorldChangeEvent.class, (short)0, worldChangeConsumer);\n        $this$handler_u24default$iv = INSTANCE;\n        Consumer<WorldRenderEvent> renderConsumer = ModuleMotionBlur::worldRenderHandler$lambda$0;\n        worldRenderHandler = EventListenerKt.handler($this$handler_u24default$iv, WorldRenderEvent.class, (short)0, renderConsumer);'),
        ('        INSTANCE.blit(mainTarget, current);\n        if (historyValid) {\n            boolean read$iv$iv = false;\n            AutoCloseable $this$mapBuffer$iv$iv;\n            Object object;\n            blendUniform.rotate();\n            GpuBufferSlice it = object = blendUniform.currentBuffer().slice();\n            boolean bl = false;\n            Intrinsics.checkNotNull((Object)it);\n            GpuBufferSlice $this$writeStd140$iv = it;\n            boolean $i$f$writeStd140 = false;\n            GpuBufferSlice gpuBufferSlice = $this$writeStd140$iv;\n            boolean bl2 = false;\n            boolean write$iv$iv = true;\n            boolean $i$f$mapBuffer = false;\n            GpuBufferSlice.MappedView mappedView = $this$mapBuffer$iv$iv.map((boolean)read$iv$iv, write$iv$iv);\n            Intrinsics.checkNotNullExpressionValue((Object)mappedView, (String)"map(...)");\n            $this$mapBuffer$iv$iv = (AutoCloseable)mappedView;\n            Throwable throwable = null;\n            try {\n                GpuBufferSlice.MappedView it$iv = (GpuBufferSlice.MappedView)$this$mapBuffer$iv$iv;\n                boolean bl3 = false;\n                ByteBuffer byteBuffer = it$iv.data();\n                Intrinsics.checkNotNullExpressionValue((Object)byteBuffer, (String)"data(...)");\n                ByteBuffer $this$writeStd140$iv$iv = byteBuffer;\n                boolean $i$f$writeStd1402 = false;\n                Std140Builder $this$worldRenderHandler_u24lambda_u240_u240_u240 = Std140Builder.intoBuffer((ByteBuffer)$this$writeStd140$iv$iv);\n                boolean bl4 = false;\n                $this$worldRenderHandler_u24lambda_u240_u240_u240.putVec4(INSTANCE.getStrength(), 0.0f, 0.0f, 0.0f);\n                GpuBufferSlice gpuBufferSlice2 = $this$writeStd140$iv;\n            }\n            catch (Throwable throwable2) {\n                throwable = throwable2;\n                throw throwable2;\n            }\n            finally {\n                AutoCloseableKt.closeFinally((AutoCloseable)$this$mapBuffer$iv$iv, (Throwable)throwable);\n            }\n            GpuBufferSlice gpuBufferSlice3 = object;\n            Intrinsics.checkNotNullExpressionValue((Object)gpuBufferSlice3, (String)"also(...)");\n            GpuBufferSlice uniform = gpuBufferSlice3;\n            AutoCloseable autoCloseable = (AutoCloseable)RenderPassExtensionsKt.createRenderPass$default(mainTarget, ModuleMotionBlur::worldRenderHandler$lambda$0$1, null, null, false, 14, null);\n            object = null;\n            try {\n                RenderPass $this$setPipeline$iv = null;\n                RenderPass pass = (RenderPass)autoCloseable;\n                boolean bl5 = false;\n                $this$writeStd140$iv = pass;\n                RenderPipeline pipeline$iv = ClientRenderPipelines.MotionBlur;\n                boolean $i$f$setPipeline = false;\n                $this$setPipeline$iv.setPipeline(RenderSystem.getCompiledPipeline((RenderPipeline)pipeline$iv));\n                pass.setUniform("texture0", current.getColorTextureView(), sampler);\n                pass.setUniform("history", history.getColorTextureView(), sampler);\n                pass.setUniform(ClientUniformDefine.BLEND.getUboName(), uniform);\n                pass.draw(3, 1, 0, 0);\n                Unit unit = Unit.INSTANCE;\n            }\n            catch (Throwable throwable3) {\n                object = throwable3;\n                throw throwable3;\n            }\n            finally {\n                AutoCloseableKt.closeFinally((AutoCloseable)autoCloseable, (Throwable)object);\n            }\n        }\n        INSTANCE.blit(mainTarget, history);\n        historyValid = true;',
         '        INSTANCE.blit(mainTarget, current);\n        if (historyValid) {\n            blendUniform.rotate();\n            GpuBufferSlice uniform = blendUniform.currentBuffer().slice();\n            try (GpuBufferSlice.MappedView mappedView = uniform.map(false, true)) {\n                Std140Builder.intoBuffer(mappedView.data()).putVec4(INSTANCE.getStrength(), 0.0f, 0.0f, 0.0f);\n            }\n            try (RenderPass pass = RenderPassExtensionsKt.createRenderPass$default(mainTarget, ModuleMotionBlur::worldRenderHandler$lambda$0$1, null, null, false, 14, null)) {\n                pass.setPipeline(RenderSystem.getCompiledPipeline(ClientRenderPipelines.MotionBlur));\n                pass.setUniform("texture0", current.getColorTextureView(), sampler);\n                pass.setUniform("history", history.getColorTextureView(), sampler);\n                pass.setUniform(ClientUniformDefine.BLEND.getUboName(), uniform);\n                pass.draw(3, 1, 0, 0);\n            }\n        }\n        INSTANCE.blit(mainTarget, history);\n        historyValid = true;'),
        ('AutoCloseable autoCloseable = (AutoCloseable)RenderPassExtensionsKt.createRenderPass$default(destination, ModuleMotionBlur::blit$lambda$0, null, null, false, 14, null);\n        Throwable throwable = null;\n        try {\n            RenderPass $this$setPipeline$iv = null;\n            RenderPass pass = (RenderPass)autoCloseable;\n            boolean bl = false;\n            RenderPass renderPass = pass;\n            RenderPipeline pipeline$iv = ClientRenderPipelines.GuiBlurBlit;\n            boolean $i$f$setPipeline = false;\n            $this$setPipeline$iv.setPipeline(RenderSystem.getCompiledPipeline((RenderPipeline)pipeline$iv));\n',
         '        try (RenderPass pass = RenderPassExtensionsKt.createRenderPass(destination, ModuleMotionBlur::blit$lambda$0)) {\n            pass.setPipeline(RenderSystem.getCompiledPipeline(ClientRenderPipelines.GuiBlurBlit));\n'),
        ('Unit unit = Unit.INSTANCE;\n        }\n        catch (Throwable throwable2) {\n            throwable = throwable2;\n            throw throwable2;\n        }\n        finally {\n            AutoCloseableKt.closeFinally((AutoCloseable)autoCloseable, (Throwable)throwable);\n        }\n',
         '            }\n'),
        ('strength$delegate = ValueGroup.floating$default((ValueGroup)INSTANCE, "Strength", 0.65f, RangesKt.rangeTo((float)0.0f, (float)0.9f), null, null, 24, null);\n',
         '        strength$delegate = INSTANCE.floating("Strength", 0.65f, RangesKt.rangeTo((float)0.0f, (float)0.9f));\n'),
        ('blendUniform = ClientUniformDefine.createRingBuffer$default(ClientUniformDefine.BLEND, null, 1, null);\n',
         '        blendUniform = ClientUniformDefine.createRingBuffer(ClientUniformDefine.BLEND);\n'),
        ('try (RenderPass pass = RenderPassExtensionsKt.createRenderPass$default(mainTarget, ModuleMotionBlur::worldRenderHandler$lambda$0$1, null, null, false, 14, null)) {\n',
         'try (RenderPass pass = RenderPassExtensionsKt.createRenderPass(mainTarget, ModuleMotionBlur::worldRenderHandler$lambda$0$1)) {\n'),
        ('''blendUniform = ClientUniformDefine.createRingBuffer(ClientUniformDefine.BLEND);''',
         '''blendUniform = ClientUniformDefine.BLEND.createRingBuffer();'''),

    ],
    "AsleraLyrics.java": [
        ('double d7 = 0.0;\n        for (Object object2 : arrayList) {\n            double d8 = 0.0;\n            for (n3 = object2[0]; n3 < object2[1]; ++n3) {\n                d8 += placement.glyphWidths[n3] + (n3 > object2[0] ? 0.32 : 0.0);\n            }\n            d7 = Math.max(d7, d8);\n',
         'double d7 = 0.0;\n        for (int[] range2 : arrayList) {\n            double d8 = 0.0;\n            for (n3 = range2[0]; n3 < range2[1]; ++n3) {\n                d8 += placement.glyphWidths[n3] + (n3 > range2[0] ? 0.32 : 0.0);\n            }\n            d7 = Math.max(d7, d8);\n'),
        ('object2 = vec34.add(vec33.scale((double)n5 * (0.6 + d7 / 2.0)));\n',
         'Vec3 textOrigin = vec34.add(vec33.scale((double)n5 * (0.6 + d7 / 2.0)));\n'),
        ('placement.positions[j] = object2.add(vec33.scale(d10 + d12)).add(0.0, d11, 0.0);',
         'placement.positions[j] = textOrigin.add(vec33.scale(d10 + d12)).add(0.0, d11, 0.0);'),
        ('Vec3 vec36 = object2.add(vec33.scale(d14 + d16)).add(vec35.scale(d15));',
         'Vec3 vec36 = textOrigin.add(vec33.scale(d14 + d16)).add(vec35.scale(d15));'),
        ('double d17 = AsleraLyrics.surface(vec36.x, vec36.z, object2.y);',
         'double d17 = AsleraLyrics.surface(vec36.x, vec36.z, textOrigin.y);'),
        ('object2 = new ArrayList();\n        object = new HashSet();\n        Iterator iterator2 = arrayList.iterator();\n        while (iterator2.hasNext() && (ranked = (Ranked)((Object)iterator2.next())).off() <= l2 && object2.size() < 6) {\n            Lyrics lyrics;\n            String string6 = ranked.candidate().lrc().load();\n            if (string6 == null || string6.isBlank() || (lyrics = AsleraLyrics.parse(AsleraLyrics.withoutCredits(string6, string, string2))).lines().isEmpty() || !object.add(lyrics.lines().toString())) continue;\n            object2.add(lyrics);\n        }\n        if (object2.isEmpty()) {\n            return new Lyrics(List.of());\n        }\n        int n = 0;\n        double d = -1.0;\n        boolean bl = false;\n        while (var15_24 < object2.size()) {\n            double d2 = 0.0;\n            for (int i = 0; i < object2.size(); ++i) {\n                if (var15_24 == i) continue;\n                d2 += AsleraLyrics.agreement((Lyrics)((Object)object2.get((int)var15_24)), (Lyrics)((Object)object2.get(i)));\n            }\n            if (d2 > d + 1.0E-9) {\n                n = var15_24;\n                d = d2;\n            }\n            ++var15_24;\n        }\n        return (Lyrics)((Object)object2.get(n));\n',
         'List<Lyrics> agreedList = new ArrayList<Lyrics>();\n        Set<String> seenLines = new HashSet<String>();\n        Iterator iterator2 = arrayList.iterator();\n        while (iterator2.hasNext() && (ranked = (Ranked)((Object)iterator2.next())).off() <= l2 && agreedList.size() < 6) {\n            Lyrics lyrics;\n            String string6 = ranked.candidate().lrc().load();\n            if (string6 == null || string6.isBlank() || (lyrics = AsleraLyrics.parse(AsleraLyrics.withoutCredits(string6, string, string2))).lines().isEmpty() || !seenLines.add(lyrics.lines().toString())) continue;\n            agreedList.add(lyrics);\n        }\n        if (agreedList.isEmpty()) {\n            return new Lyrics(List.of());\n        }\n        int n = 0;\n        double d = -1.0;\n        boolean bl = false;\n        while (var15_24 < agreedList.size()) {\n            double d2 = 0.0;\n            for (int i = 0; i < agreedList.size(); ++i) {\n                if (var15_24 == i) continue;\n                d2 += AsleraLyrics.agreement((Lyrics)((Object)agreedList.get((int)var15_24)), (Lyrics)((Object)agreedList.get(i)));\n            }\n            if (d2 > d + 1.0E-9) {\n                n = var15_24;\n                d = d2;\n            }\n            ++var15_24;\n        }\n        return (Lyrics)((Object)agreedList.get(n));\n'),
        ('Object object;\n        IOException iOException = null;\n        try {\n            object = AsleraLyrics.fetchLrclib(string, string2, l);\n            if (!object.lines().isEmpty()) {\n                return object;\n            }\n        }\n        catch (IOException iOException2) {\n            iOException = iOException2;\n        }\n        object = AsleraLyrics.stripped(string).isEmpty() ? string : AsleraLyrics.stripped(string);\n        for (String[] stringArray : stringArrayArray = new String[][]{{(String)object + " " + AsleraLyrics.firstArtist(string2), AsleraLyrics.firstArtist(string2) + " - " + (String)object}, {object, object}}) {\n',
         'Object object;\n        IOException iOException = null;\n        try {\n            Lyrics first = AsleraLyrics.fetchLrclib(string, string2, l);\n            if (!first.lines().isEmpty()) {\n                return first;\n            }\n        }\n        catch (IOException iOException2) {\n            iOException = iOException2;\n        }\n        String cleanedTitle = AsleraLyrics.stripped(string).isEmpty() ? string : AsleraLyrics.stripped(string);\n        for (String[] stringArray : stringArrayArray = new String[][]{{cleanedTitle + " " + AsleraLyrics.firstArtist(string2), AsleraLyrics.firstArtist(string2) + " - " + cleanedTitle}, {cleanedTitle, cleanedTitle}}) {\n'),
        ('JsonElement jsonElement = AsleraLyrics.get("https://music.163.com/api/search/get?type=1&limit=20&s=" + AsleraLyrics.encode(string));\n        ArrayList<Candidate> arrayList = new ArrayList<Candidate>();\n        if (!(jsonElement != null && jsonElement.isJsonObject() && jsonElement.getAsJsonObject().has("result") && jsonElement.getAsJsonObject().get("result").isJsonObject())) {\n            return arrayList;\n        }\n        JsonObject jsonObject = jsonElement.getAsJsonObject().getAsJsonObject("result");\n        if (!jsonObject.has("songs") || !jsonObject.get("songs").isJsonArray()) {\n            return arrayList;\n        }\n        for (JsonElement jsonElement2 : jsonObject.getAsJsonArray("songs")) {\n            JsonObject jsonObject2 = jsonElement2.getAsJsonObject();\n            ArrayList<String> arrayList2 = new ArrayList<String>();\n            if (jsonObject2.has("artists") && jsonObject2.get("artists").isJsonArray()) {\n                for (JsonElement jsonElement3 : jsonObject2.getAsJsonArray("artists")) {\n                    arrayList2.add(jsonElement3.getAsJsonObject().get("name").getAsString());\n                }\n            }\n            long l = jsonObject2.get("id").getAsLong();\n            arrayList.add(new Candidate(jsonObject2.get("name").getAsString(), arrayList2, jsonObject2.has("duration") ? jsonObject2.get("duration").getAsLong() : -1L, () -> {\n                JsonElement jsonElement = AsleraLyrics.get("https://music.163.com/api/song/lyric?lv=1&id=" + l);\n                if (!(jsonElement != null && jsonElement.isJsonObject() && jsonElement.getAsJsonObject().has("lrc") && jsonElement.getAsJsonObject().get("lrc").isJsonObject())) {\n                    return null;\n                }\n                JsonObject jsonObject = jsonElement.getAsJsonObject().getAsJsonObject("lrc");\n                return jsonObject.has("lyric") && !jsonObject.get("lyric").isJsonNull() ? jsonObject.get("lyric").getAsString() : null;\n',
         'JsonElement fetched = AsleraLyrics.get("https://music.163.com/api/search/get?type=1&limit=20&s=" + AsleraLyrics.encode(string));\n        ArrayList<Candidate> arrayList = new ArrayList<Candidate>();\n        if (!(jsonElement != null && jsonElement.isJsonObject() && jsonElement.getAsJsonObject().has("result") && jsonElement.getAsJsonObject().get("result").isJsonObject())) {\n            return arrayList;\n        }\n        JsonObject jsonObject = jsonElement.getAsJsonObject().getAsJsonObject("result");\n        if (!jsonObject.has("songs") || !jsonObject.get("songs").isJsonArray()) {\n            return arrayList;\n        }\n        for (JsonElement jsonElement2 : jsonObject.getAsJsonArray("songs")) {\n            JsonObject jsonObject2 = jsonElement2.getAsJsonObject();\n            ArrayList<String> arrayList2 = new ArrayList<String>();\n            if (jsonObject2.has("artists") && jsonObject2.get("artists").isJsonArray()) {\n                for (JsonElement jsonElement3 : jsonObject2.getAsJsonArray("artists")) {\n                    arrayList2.add(jsonElement3.getAsJsonObject().get("name").getAsString());\n                }\n            }\n            long l = jsonObject2.get("id").getAsLong();\n            arrayList.add(new Candidate(jsonObject2.get("name").getAsString(), arrayList2, jsonObject2.has("duration") ? jsonObject2.get("duration").getAsLong() : -1L, () -> {\n                JsonElement jsonElement = AsleraLyrics.get("https://music.163.com/api/song/lyric?lv=1&id=" + l);\n                if (!(fetched != null && fetched.isJsonObject() && fetched.getAsJsonObject().get("lrc").isJsonObject())) {\n                    return null;\n                }\n                JsonObject lrcObj = fetched.getAsJsonObject().getAsJsonObject("lrc");\n                return lrcObj.has("lyric") && !lrcObj.get("lyric").isJsonNull() ? lrcObj.get("lyric").getAsString() : null;\n'),
        ('JsonElement jsonElement = AsleraLyrics.get("https://lyrics.kugou.com/download?ver=1&client=pc&fmt=lrc&charset=utf8&id=" + AsleraLyrics.encode(string2) + "&accesskey=" + AsleraLyrics.encode(string3));\n                if (jsonElement == null || !jsonElement.isJsonObject() || !jsonElement.getAsJsonObject().has("content")) {\n                    return null;\n                }\n                String string3 = jsonElement.getAsJsonObject().get("content").getAsString();\n                return string3.isEmpty() ? null : new String(Base64.getDecoder().decode(string3), StandardCharsets.UTF_8);\n',
         'JsonElement fetched2 = AsleraLyrics.get("https://lyrics.kugou.com/download?ver=1&client=pc&fmt=lrc&charset=utf8&id=" + AsleraLyrics.encode(string2) + "&accesskey=" + AsleraLyrics.encode(string3));\n                if (fetched2 == null || !fetched2.isJsonObject() || !fetched2.getAsJsonObject().has("content")) {\n                    return null;\n                }\n                String content = fetched2.getAsJsonObject().get("content").getAsString();\n                return content.isEmpty() ? null : new String(Base64.getDecoder().decode(content), StandardCharsets.UTF_8);\n'),
        ('object = string2.substring(n).strip();\n            String[] stringArray = arrayList2.iterator();\n            while (stringArray.hasNext()) {\n                long l = (Long)stringArray.next();\n                arrayList.add(new Stamp(l, (String)object));\n',
         'String text = string2.substring(n).strip();\n            Iterator<Long> stampIterator = arrayList2.iterator();\n            while (stampIterator.hasNext()) {\n                long l = (Long)stampIterator.next();\n                arrayList.add(new Stamp(l, text));\n'),
        ('object = new ArrayList();\n            for (String string4 : string3.split("\\\\s+")) {\n                if (string4.isBlank()) continue;\n                object.add(string4);\n            }\n            if (object.isEmpty() || l2 <= l) continue;\n            arrayList3.add(new Line(l, l2, (List<String>)object));\n',
         'ArrayList<String> words = new ArrayList<String>();\n            for (String string4 : string3.split("\\\\s+")) {\n                if (string4.isBlank()) continue;\n                words.add(string4);\n            }\n            if (words.isEmpty() || l2 <= l) continue;\n            arrayList3.add(new Line(l, l2, (List<String>)words));\n'),
        ('''if (placement.sky) {
                    meshBuildScope = worldRenderEnvironment.start(renderPipeline2, (Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)((Object)placement.textures[i])), Map.of());''',
         '''if (placement.sky) {
                    meshBuildScope = worldRenderEnvironment.start(renderPipeline2, Map.of("Sampler0", (AbstractTexture)placement.textures[i]), Map.of());'''),
        ('''meshBuildScope = worldRenderEnvironment.start(renderPipeline2, (Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)((Object)placement.textures[i])), Map.of());''',
         '''meshBuildScope = worldRenderEnvironment.start(renderPipeline2, Map.of("Sampler0", (AbstractTexture)placement.textures[i]), Map.of());'''),
        ('''import java.util.Locale;''',
         '''import java.util.Locale;
import java.util.Set;'''),
        ('''if (!(jsonElement != null && jsonElement.isJsonObject() && jsonElement.getAsJsonObject().has("result") && jsonElement.getAsJsonObject().get("result").isJsonObject())) {''',
         '''if (!(fetched != null && fetched.isJsonObject() && fetched.getAsJsonObject().has("result") && fetched.getAsJsonObject().get("result").isJsonObject())) {'''),
        ('''JsonObject jsonObject = jsonElement.getAsJsonObject().getAsJsonObject("result");''',
         '''JsonObject jsonObject = fetched.getAsJsonObject().getAsJsonObject("result");'''),

    ],
    "AsleraFocusModule.java": [
        ('(Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)dynamicTexture)',
         'Map.of("Sampler0", dynamicTexture)'),
        ('(Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)dynamicTexture)',
         'Map.of("Sampler0", dynamicTexture)'),
        ('ClientboundEntityEventPacket clientboundEntityEventPacket;\n            Minecraft minecraft;\n            if (!this.whiteTotem.get().booleanValue() || !((minecraft = packetEvent.getPacket()) instanceof ClientboundEntityEventPacket) || (clientboundEntityEventPacket = (ClientboundEntityEventPacket)minecraft).getEventId() != 35) {\n                return;\n            }\n            minecraft = Minecraft.getInstance();\n            if (minecraft.level == null) {\n                return;\n            }\n            Entity entity = clientboundEntityEventPacket.getEntity((Level)minecraft.level);\n            if (!(entity instanceof LivingEntity)) {\n                return;\n            }\n            LivingEntity livingEntity = (LivingEntity)entity;\n            entity = livingEntity.position();\n            ArrayList<Pop> arrayList = this.pops;\n            synchronized (arrayList) {\n                this.pops.add(new Pop(entity.x, entity.y + (double)livingEntity.getBbHeight() * 0.6, entity.z, System.nanoTime()));\n',
         'ClientboundEntityEventPacket clientboundEntityEventPacket;\n            Minecraft minecraft;\n            if (!this.whiteTotem.get().booleanValue() || !(packetEvent.getPacket() instanceof ClientboundEntityEventPacket)) {\n                return;\n            }\n            ClientboundEntityEventPacket clientboundEntityEventPacket = (ClientboundEntityEventPacket)packetEvent.getPacket();\n            if (clientboundEntityEventPacket.getEventId() != 35) {\n                return;\n            }\n            minecraft = Minecraft.getInstance();\n            if (minecraft.level == null) {\n                return;\n            }\n            Entity totemEntity = clientboundEntityEventPacket.getEntity((Level)minecraft.level);\n            if (!(totemEntity instanceof LivingEntity)) {\n                return;\n            }\n            LivingEntity livingEntity = (LivingEntity)totemEntity;\n            Vec3 popPos = livingEntity.position();\n            ArrayList<Pop> arrayList = this.pops;\n            synchronized (arrayList) {\n                this.pops.add(new Pop(popPos.x, popPos.y + (double)livingEntity.getBbHeight() * 0.6, popPos.z, System.nanoTime()));\n'),
        ('Object object;\n            Object obj;\n            try {\n                obj = value.getInner$net_ccbluex_liquidbounce();\n            }\n            catch (Throwable throwable) {\n                obj = null;\n            }\n            if (obj instanceof Color4b) {\n                object = (Color4b)((Object)obj);\n                this.savedColors.put(value, (Color4b)((Object)object));\n                AsleraFocusModule.setInner(value, new Color4b(255, 255, 255, ((Color4b)((Object)object)).a()));\n            }\n            if (!(value instanceof ValueGroup)) continue;\n            object = (ValueGroup)value;\n            this.whitenColors(((ValueGroup)object).getContainedValues());\n',
         '            try {\n                Color4b saved = (Color4b)value.getInner$net_ccbluex_liquidbounce();\n                this.savedColors.put(value, saved);\n                AsleraFocusModule.setInner(value, new Color4b(255, 255, 255, saved.a()));\n            }\n            catch (Throwable throwable) {\n                // empty catch block\n            }\n            if (!(value instanceof ValueGroup)) continue;\n            this.whitenColors(((ValueGroup)value).getContainedValues());\n'),
        ('private static void setInner(Object object, Color4b color4b) {\n        try {\n            ((Value)object).setInner$net_ccbluex_liquidbounce(color4b);\n',
         'private static void setInner(Value<?> value, Color4b color4b) {\n        try {\n            value.setInner$net_ccbluex_liquidbounce(color4b);\n'),
        ('''ClientboundEntityEventPacket clientboundEntityEventPacket = (ClientboundEntityEventPacket)packetEvent.getPacket();''',
         '''clientboundEntityEventPacket = (ClientboundEntityEventPacket)packetEvent.getPacket();'''),
        ('''AsleraFocusModule.setInner(entry.getKey(), entry.getValue());''',
         '''AsleraFocusModule.setInner((Value<?>)entry.getKey(), entry.getValue());'''),
        ('''Color4b saved = (Color4b)value.getInner$net_ccbluex_liquidbounce();''',
         '''Color4b saved = (Color4b)value.getInner$net_blacklist_blacklist();'''),
        ('''value.setInner$net_ccbluex_liquidbounce(color4b);''',
         '''value.setInner$net_blacklist_blacklist(color4b);'''),

        ('''                        try {
                Color4b saved = (Color4b)value.getInner$net_blacklist_blacklist();
                this.savedColors.put(value, saved);
                AsleraFocusModule.setInner(value, new Color4b(255, 255, 255, saved.a()));
            }''',
         '''                        try {
                Color4b saved = AsleraFocusModule.readInner(value);
                this.savedColors.put(value, saved);
                AsleraFocusModule.setInner(value, new Color4b(255, 255, 255, saved.a()));
            }'''),
        ('''    private static void setInner(Value<?> value, Color4b color4b) {
        try {
            value.setInner$net_blacklist_blacklist(color4b);
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }''',
         '''    private static void setInner(Value<?> value, Color4b color4b) {
        try {
            for (java.lang.reflect.Method method : Value.class.getDeclaredMethods()) {
                Class<?>[] parameterTypes = method.getParameterTypes();
                if (!method.getName().startsWith("setInner$") || parameterTypes.length != 1 || parameterTypes[0] != Color4b.class) continue;
                method.setAccessible(true);
                method.invoke(value, color4b);
                return;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static Color4b readInner(Value<?> value) {
        for (java.lang.reflect.Method method : Value.class.getDeclaredMethods()) {
            if (!method.getName().startsWith("getInner$") || method.getParameterCount() != 0) continue;
            try {
                method.setAccessible(true);
                return (Color4b)method.invoke(value, new Object[0]);
            }
            catch (Throwable throwable) {
                return null;
            }
        }
        return null;
    }'''),

    ],
    "ModuleCircleStrafe.java": [
        ('if ((d = ModuleCircleStrafe.horizontalDistance((LocalPlayer)(directionalInput = minecraft.player), livingEntity)) > 3.6) {\n            this.closingIn = true;\n        } else if (d < 3.0) {\n            this.closingIn = false;\n        }\n        boolean bl2 = bl = directionalInput.getAttackStrengthScale(0.0f) >= 0.85f;\n',
         'if ((d = ModuleCircleStrafe.horizontalDistance(minecraft.player, livingEntity)) > 3.6) {\n            this.closingIn = true;\n        } else if (d < 3.0) {\n            this.closingIn = false;\n        }\n        boolean bl2 = bl = minecraft.player.getAttackStrengthScale(0.0f) >= 0.85f;\n'),
    ],
    "AsleraFxDraw.java": [
        ('(Map<String, ? extends AbstractTexture>)Object2ObjectMaps.singleton((Object)"Sampler0", (Object)dynamicTexture)',
         'Map.of("Sampler0", dynamicTexture)'),
    ],
    "ModuleOpsec.java": [
        ('jsonObject = object.deepCopy();\n',
         'jsonObject = ((JsonElement)object).deepCopy();\n'),
        ('''import com.google.gson.JsonObject;''',
         '''import com.google.gson.JsonElement;
import com.google.gson.JsonObject;'''),

        ('''jsonObject = ((JsonElement)object).deepCopy();''',
         '''jsonObject = (JsonObject)((JsonElement)object).deepCopy();'''),
    ],

    "AsleraCapes.java": [
        ('''                inputStream.close();
            }
            return bufferedImage;''',
         '''                try {
                    inputStream.close();
                }
                catch (Throwable throwable) {
                    // empty catch block
                }
            }
            return bufferedImage;'''),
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
        Deque<String> messageQueue = this.messages;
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

# Applied to EVERY ported file: CFR emits .is((Object)X) for typed item
# predicates (ItemStack.is(Item), BlockState.is(TagKey)) - always illegal.
GLOBAL_REGEX_FIXUPS = [
    (r"\.is\(\(Object\)", ".is(", 0, 0),
]


def patch_upstream_kt(lb):
    # fork modules reference Color4b.ASLERA_PURPLE (aliased to LIQUID_BOUNCE in
    # the fork's Color4b); upstream dropped the alias - restore it so the rebrand
    # (ASLERA_PURPLE -> BLACKLIST_PURPLE) resolves.
    color4b = os.path.join(lb, "src", "main", "kotlin", "net", "ccbluex",
                           "liquidbounce", "render", "engine", "type", "Color4b.kt")
    with open(color4b, encoding="utf-8") as fh:
        c_src = fh.read()
    if "ASLERA_PURPLE" not in c_src:
        m4 = re.search(r"(@JvmField\s*\n\s*val LIQUID_BOUNCE = Color4b\([^)]*\)\n)", c_src)
        if m4:
            c_src = c_src[:m4.end()] + \
                "        @JvmField\n        val ASLERA_PURPLE = LIQUID_BOUNCE\n" + c_src[m4.end():]
        with open(color4b, "w", encoding="utf-8") as fh:
            fh.write(c_src)
        print("Color4b.kt: + ASLERA_PURPLE alias")

    """Re-add fork-only render-pipeline/shader additions that the
    upstream-dup skip removed: ClientRenderPipelines.{Aurora, MotionBlur}
    and ClientShaders.Fragment.MotionBlur (ported modules reference them)."""
    crp = os.path.join(lb, "src", "main", "kotlin", "net", "ccbluex",
                       "liquidbounce", "render", "ClientRenderPipelines.kt")
    with open(crp, encoding="utf-8") as fh:
        src = fh.read()
    if "val Aurora" not in src:
        addition = """
    // --- Aslera premium fork additions (restored from the decompiled fork) ---
    @JvmField
    val Aurora = newPipeline("aurora") {
        withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        withBindGroupLayout(BindGroupLayouts.PROJECTION)
        withVertexShader("core/position_color")
        withFragmentShader("core/position_color")
        withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        withPrimitiveTopology(PrimitiveTopology.QUADS)
        withCull(false)
        withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
        withDepthStencilState(DepthStencilState(CompareOp.LESS_THAN_OR_EQUAL, false))
    }

    @JvmField
    val MotionBlur = newPipeline("motion_blur") {
        screenQuadSnippet()
        withFragmentShader(ClientShaders.Fragment.MotionBlur)
        withBindGroupLayout {
            withSampler("texture0")
            withSampler("history")
            withUniformBuffer(ClientUniformDefine.BLEND)
        }
        withCull(false)
        withColorTargetState(ColorTargetState.DEFAULT)
        withDepthStencilState(optional())
    }
"""
        idx = src.rindex("\n}")
        src = src[:idx] + addition + src[idx:]
        if "import com.mojang.renderpearl.api.pipeline.CompareOp" not in src:
            src = src.replace(
                "import com.mojang.renderpearl.api.pipeline.DepthStencilState",
                "import com.mojang.renderpearl.api.pipeline.CompareOp\nimport com.mojang.renderpearl.api.pipeline.DepthStencilState")
        with open(crp, "w", encoding="utf-8") as fh:
            fh.write(src)
        print("ClientRenderPipelines.kt: + Aurora, MotionBlur")
    cs = os.path.join(lb, "src", "main", "kotlin", "net", "ccbluex",
                      "liquidbounce", "render", "ClientShaders.kt")
    with open(cs, encoding="utf-8") as fh:
        src = fh.read()
    if "MotionBlur" not in src:
        m = re.search(r"object Fragment : ClientShaders\(ShaderType\.FRAGMENT\) \{\n", src)
        if m:
            ins = '\n        @JvmField\n        val MotionBlur = "motion_blur"("shaders/motion_blur.frag")\n'
            src = src[:m.end()] + ins + src[m.end():]
            with open(cs, "w", encoding="utf-8") as fh:
                fh.write(src)
            print("ClientShaders.kt: + Fragment.MotionBlur")
    else:
        print("ClientShaders.kt: MotionBlur already present")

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
    for pat, repl, flags, count in GLOBAL_REGEX_FIXUPS:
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

# motion_blur.frag: ModuleMotionBlur's pipeline references
# ClientShaders.Fragment.MotionBlur = "shaders/motion_blur.frag"; upstream has
# no such resource (Aslera-only feature), so ship it here.
MOTION_BLUR_FRAG = """#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec2 texCoord0;
layout(location = 0) out vec4 fragColor;

uniform sampler2D texture0;
uniform sampler2D history;

layout(std140) uniform BlendData {
    vec4 blend;
};

void main() {
    vec4 current = textureLod(texture0, texCoord0, 0.0);
    vec4 previous = textureLod(history, texCoord0, 0.0);
    float amount = clamp(blend.x, 0.0, 1.0);
    fragColor = vec4(mix(current.rgb, previous.rgb, amount), current.a);
}
"""
frag_dir = os.path.join(lb, "src", "main", "resources", "resources", "blacklist",
                        "shaders")
os.makedirs(frag_dir, exist_ok=True)
with open(os.path.join(frag_dir, "motion_blur.frag"), "w", encoding="utf-8") as fh:
    fh.write(MOTION_BLUR_FRAG)
print("written %d fork sources into src/main/java (%d fixes, + premium-larp stub, + motion_blur.frag)"
      % (written, fixed_total))
patch_upstream_kt(lb)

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
    # Each fork register() is guarded: a failing module is logged and
    # skipped instead of aborting initializeClient with a fatal error
    # screen (ExceptionInInitializerError on Android launchers).
    lines = ["", "        // Fork module registrations (from the Aslera premium client)",
             "        // - each guarded so one broken module cannot kill the client"]
    for name in reg_final:
        lines.append("        try {")
        lines.append("            %s.register()" % name)
        lines.append("        } catch (t: Throwable) {")
        lines.append("            logger.error(\"[Fork] %s.register() failed - module skipped\", t)" % name)
        lines.append("        }")
    # modules the original extraction missed: same guarded pattern. The two
    # Kotlin-object modules have no register() helper - addModule directly.
    extra_reg = ["BlacklistFocusModule", "ModuleOnlineCounter", "ModuleOpsec",
                 "ModuleYoruSpace"]
    for name in extra_reg:
        lines.append("        try {")
        lines.append("            %s.register()" % name)
        lines.append("        } catch (t: Throwable) {")
        lines.append("            logger.error(\"[Fork] %s.register() failed - module skipped\", t)" % name)
        lines.append("        }")
    for name in ["ModuleSpace", "ModuleMotionBlur"]:
        lines.append("        try {")
        lines.append("            %s.INSTANCE.let {" % name)
        lines.append("                addModule(it)")
        lines.append("                it.walkKeyPath(null)")
        lines.append("                it.verifyFallbackDescription()")
        lines.append("            }")
        lines.append("        } catch (t: Throwable) {")
        lines.append("            logger.error(\"[Fork] %s registration failed - module skipped\", t)" % name)
        lines.append("        }")
    mm_src = mm_src.replace(ANCHOR, ANCHOR + "\n".join(lines) + "\n")
    # explicit imports (upstream uses per-class imports, no wildcards)
    import_lines = []
    for name in list(reg_final) + extra_reg + ["ModuleSpace", "ModuleMotionBlur"]:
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
