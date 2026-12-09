# Semantic gate progress (ECJ)

Run command (from repo root, WeaponTrailGeometry must be quarantined — ECJ internal-errors on it):

```
mv src/main/java/com/blacklist/render/effect/weapon/WeaponTrailGeometry.java /tmp/qwt/
find src/main/java/com/blacklist -name "*.java" | grep -v WeaponTrailGeometry | sort > /tmp/ecj-list2.txt
/tmp/jvenv/lib/python3.11/site-packages/jdk4py/java-runtime/bin/java \
  -cp /tmp/ecjpkg/package/jar/ctxo-jdt-analyzer-17.jar \
  org.eclipse.jdt.internal.compiler.batch.Main -17 -nowarn -proc:none \
  -d /tmp/ecjout -classpath src/main/resources -sourcepath src/main/java \
  -encoding UTF-8 @/tmp/ecj-list2.txt > /tmp/ecj-roundN.log 2>&1
# restore WeaponTrailGeometry afterwards
```

Classifier: records → noise/real (see session; artifacts `/tmp/ecj-recsN.json`, `/tmp/ecj-realN.json`).

## Milestones (real errors)
- baseline (pre-repair): 39587 raw ERROR lines, ~2262 real after first classify
- after record-strip + enum conversion + package fixes + binary-name fixes:
  2004 → 1607 → 1354 → 1271 → 941 → 898 (current, round7)

Parse gate: 1431 files, 0 syntax errors.

## Completed campaigns
1. `extends Record` + ObjectMethods stripped (113+7 files) — plain classes, identity equality.
2. 162 degraded enums converted to real `enum` (constants to header, values/valueOf/synthetic-array/static-init removed, `final` from enum decls removed, qualified+comma case labels unqualified).
3. 10 appearance/* files had wrong package `com.blacklist.blacklist` → `com.blacklist.appearance`.
4. 161 binary-name (`Outer$Inner`) refs → `Outer.Inner` (code lines only).
5. Compact-ctor param renames: UiState (ClickGuiView/Position/HudStyle), ProxySettings (ProxySettings/Resolved), SpotifyPlayback, LyricsResult, Cue, Policy, Transfer, Snapshot, Layout, Waypoint, Mapart, ChinaHat.HornLook, TrailEngine.Profile (generic fixer + manual).
6. varN_M/undeclared-var declarations: automation/f, render/l, TunnelMotion, wf, wi, r7, rv, gr, rx, VolumetricWater, TokenLogin, SystemAccountProtection, StagedVertexBuffer, ModuleCategory, g8, bg, gj, ro, w1, MenuWallpaper, SkinChanger, RuntimeAgents, TokenLogin...
7. Setting overloads: BooleanSetting/ModeSetting/NumberSetting got `(Module, ...)` first-param ctors (18+7+16 call sites). requestUse(Module,Runnable) overload added.
8. Anon-class init blocks fixed (SkyControls, combat/b, combat/y, FakeSpawner): outer this refs + super-in-init removed.
9. Shadowing instance fields renamed: b7 u/w/g/j/s→uV/wV/gV/jV/sV (+f deleted), g.eatOwner, f.rM/gB, s2.dE, t.tickN — all with nested-type-repair passes.
10. Comma/arrow qualified case labels unqualified (g5, ModuleCategory, Render3D...).

## Remaining real families (898)
- member-missing 285: mostly `Object`-typed exprs (hasNext/next/get/getKey on Object) from CFR raw-typing — retype locals per site.
- type-mismatch 131 + array-object 62 + operator 16: same Object/raw root.
- arity 76: add(Class<OrderDropper>) x8, addAll x6, String.join x3, r(int)+lambda x3 (w has r(BooleanSupplier) — cascade), others.
- other 138: definite-assign locals (object, d10, spawnerDisguise...), `int of t has field p` type-shadow (automation/i, render/bk), SettingPresentation.Group ctor undefined, conditional NumberSetting/KeybindSetting, try-resource com2, infer-type failures.
- duplicate 51: dup methods (AuthScreen.Y, ClickGui.p/d, Pets.r, MainMenu.l, Aura.I, OrderDropper.q/v, StorageESP.b) + dup locals (object22, n72, object2...).
- abstract-real 48: anon `new X(){}` missing impls (ChunkScanCursor.Source x8, PlacementScene, MovementDelay.Host, e.r.V/P, wu.x.o...).
- redeclare 37: lambda params shadowing enclosing locals — rename lambda param.
- type-static 20: Integer.sum(Object,Object) raw merge (donut/l6 typed HashMap fixed? re-check), g.t/i(ItemStack), Module.setKeyBind(Object)...
- lambda-target 11, visibility 9, AutoCloseable 9, IOException 4, var-unres 1, ctor 1.

## Known quarantines
- WeaponTrailGeometry.java: ECJ internal error (exit 255 abort) — exclude from batch, file itself parses fine.
- OBJECTMETHODS 2 residual errors (site unknown — check round7 log).

## 2026-12-03 (session 2) — rounds 8–9, member-missing + merged-var + shadow-field campaigns

- Toolchain rebuilt (npm java-parser + @ctxo jar + jdk4py) — **/tmp wipes every turn; SEMANTIC-PROGRESS.md holds the ECJ invocation.**
- Round 8 (after member-missing fixes): **REAL 722** (member-missing 285→152, noise-ext-missing 1038 added as a family: `refers to the missing type <external>`).
- Round 9 (after merged-var array retypes + nested-type shadow-field renames): **REAL 650** — other 417, member-missing 152, type-static 75, array-object 6 (was 41).
- Campaigns completed this session:
  - member-missing batch 1: AccountVault/ModuleInspector/HudText/LoaderProfiles iterators + generics; LrcLibClient status cast; SettingPresentation; w1 JsonObject; MenuCosmetics MatrixStack/preview splits; DisplayNames StringBuilder/ArrayList split; MenuPreferences per-block JsonArray/JsonObject locals; Schematic/ze sort-lambda entry typing.
  - merged-var array retypes: TungTungMesh int[], ru int[], ClickGuiExit float[], h float[], ModuleLabelCache boolean[], wy pixels, GuiContainerInputMixin double[], SchematicPreview int[], z6 double[], combat/t dists, mb counts, mz/ra/wu/PropMesh/b/ls/m1/md/x iterators (java.util.Iterator<...> fresh locals).
  - **shadow-field renames (nested type + same-name field)**: automation/t static int `i`→`iV`,`w`→`wV` + `t$i`/`t$w` binary FQN→`t.i`/`t.w`; donut/mt `g`→`gV` + `mt$g`→`mt.g`; automation/v `s`→`sV`; render/bk instance int `t`→`tV`. Rule: when ECJ says "The primitive type int of X.y does not have a field Z", rename the field, never the nested type.
- **WeaponTrailGeometry quarantine**: must `rm` it before EACH ECJ run (ECJ internal error otherwise); /tmp backup lost between turns — recopy from repo first. Round-8 first attempt forgot it → 2 internal errors; re-run clean.
- Remaining REAL = 650: other 417 (uninitialized locals, void→X mismatches, `resource type Object implements AutoCloseable`, `|=` boolean-int, hierarchy-inconsistent screens, functional-interface lambda targets, duplicate locals, `Cannot cast from X to Y` merged remnants), member-missing 152 (wr/g4/rr/LoaderProfiles/Object-field sites), type-static 75 (static-ref-to-instance-field: rename instance field).

## 2026-12-03 (session 2, cont.) — rounds 9–10, noise rules v7

- **Round 9 REAL = 650**; **Round 10 REAL = 543** after: overload-duplication renames (AutoTrap `void o()`→`oRelease`, StorageESP getter `b()`→`bPlan`, AutoClicker `C()`→`CPlan`, LinuxTerminal `O()`→`OPlan`), try-with-resource retypes (Stream<Path>/InputStream/BuiltBuffer), LoaderHooks `HashSet<Class<? extends Module>>`, instance-field shadow renames for type-static family (12 pairs: a.r,i.e,i.h,j.t,y.j,x.w,l.j,ml.y,m.e,j.n,w6.h,wf.b → *V), our-class binary refs `com.blacklist.X$Y`→`X.Y` (code lines only), ModuleInspector/WorkspaceView lambda fixes, regression repairs (b/ra merged iterator reverts, h/ClickGuiExit/ru fresh-local renames).
- Trajectory: 2262→2004→1607→1354→1271→941→896→722→650→589→**543**.
- **Noise rules v7 in force** (all justified): v6 rules + `refers to the missing type <external>` (1037) + `hierarchy of the type X is inconsistent` (10 — superclass = external Screen/Texture) + **`The method <mcApi>() undefined for the type <ours>` where mcApi ∈ {addDrawableChild,getX/Y/Z,getWidth/Height,isFocused,isHovered,getEntityPos,expand,getAbsorptionAmount,setBodyYaw/setSneaking/setHeadYaw/setDone/getId/setId,getGameProfile,getEntityWorld,getInterpolator,getParent,getPointerArray,getHealth,setAbsorptionAmount,getPitch,updateTrackedHeadRotation,intersects,...}` = receiver extends external MC/widget/entity type (46)**.
- Round-10 REAL = 543: other 357, member-missing 106 (close 14, get 10, discard 5, size 4, preview 2, …), type-static 74 (post-rename stragglers + remaining pairs), array-object 6, funcif 10 (JNA/Win32 lambda targets → pending noise split or retype).
- Next: fix remaining mm close/get/discard/size case-by-case; uninitialized-local + dup-local + redeclare batches; Object→String retypes; Integer.sum map retypes; then ECJ round 11.

## Further compile-repair checkpoint

- The latest GitHub Actions javac run before this checkpoint reported 3,592 errors; it is the authoritative build, not the local approximation.
- With the published compile classpath, the local ECJ diagnostic pass decreased from 1,526 to 1,390 reported errors. This is a Java 17 ECJ approximation, excludes `WeaponTrailGeometry.java`, and is not a successful build or a substitute for Java 21 javac.
- Repairs include iterator and decompiler-merged local splits, framebuffer and smoke-trail type corrections, typed comparator lambdas, enum switch labels, the signed loader payload, kill-effect pose types, and the menu button's shadowed Minecraft Text type. All 1,430 files in the syntax gate parse without errors.
- Many type, API, and decompiler errors remain. Next: inspect this checkpoint's Actions javac diagnostics and continue repairs; verify the built mod before treating it as a release.

- GitHub Actions run 47145069777 at `b6be57d` failed with **1,330 javac errors** (down from 3,592 in the preceding run). No jar was produced.
- Follow-up local fixes correct widget casts, typed segment arrays and marketplace labels, lore iteration, and a recording iterator reused as a path. Syntax gate remains green; the local ECJ diagnostic count is **1,348**, still excluding `WeaponTrailGeometry.java`. A new CI run is needed for the follow-up checkpoint.
- A subsequent local pass corrected the shadowed `m8` enum and a combat damage-array reuse; syntax gate still passes, local ECJ diagnostics: **1,330**.

## Further repair checkpoint (continued)

- GitHub Actions at `649591f` failed with **1,268 javac errors**; no jar was produced.
- Rebuilt the temporary ECJ environment and published compile classpath. Repairs include typed merged variables and collection maps, resource/render-pass scopes, Minecraft 1.21.11 registry lookups, font initialization, menu motion arguments, and legacy configuration migration. Local ECJ diagnostics decreased from 1,330 to **1,116**, excluding `WeaponTrailGeometry.java`; this is not a successful build.
- Syntax gate passes all 1,430 included files; Java 21 GitHub Actions remains the authoritative compilation test. Continue fixing diagnostics and verify runtime before publishing a jar.
- Additional pass corrected mixin target casts through `Object` (the runtime object is the mixin target), the handled-screen drag flag, and two mixed target/local variables. Local ECJ now reports **1,017** diagnostics; syntax gate still passes.
- Java 21 Actions run 47157538656 at `6a8db0e` failed with **961 javac errors**. Further local work repairs decompiler `CallSite` casts in string collections and merged array locals; local ECJ now reports **986** errors, with the same excluded source. A new CI build is needed for ground truth.
- Java 21 Actions run 47158420576 at `a64d178` failed with **931 javac errors**. Follow-up local fixes include map-target selection, typed local values, refraction pass lifetime, and terrain geometry arrays; ECJ reports **929** errors and syntax gate remains green. The latest follow-up has not yet been measured by CI.
- Follow-up repairs split dispenser screen handlers from rig types, restored mesh normal and account-button locals, and corrected item-stack mixin flag checks. Syntax gate passes and local ECJ reports **897** diagnostics; CI is still required.

## Next repair pass

- Authoritative Java 21 Actions run 47159288215 at `a08eee9` failed with **842** javac errors. The older concurrent `7b4aa10` run finished later and overwrote the shared `build-artifacts` log, so always check the artifact commit subject for the source SHA.
- Local pass repaired placement highlight geometry types, walk rig vertices, menu cosmetics, casino selection, setting controls and module inspector. Syntax gate passes; local ECJ reports **818** diagnostics excluding `WeaponTrailGeometry.java`. This is not a build success; CI must verify the checkpoint.
- Actions run 47165010113 (`643295b`) failed with **765 javac errors**. Further repairs cover automation class/type shadowing, typed path and inventory state, schematic rotation, UI state, and definite assignment. Local ECJ: **741** diagnostics; syntax gate still passes. Latest fixes need CI verification.
- Java 21 Actions run 47165755769 at `153733e` failed with **705 javac errors**. Follow-up pass restored resource-stream lifetimes and error handling, including trust-key reading and signed-session verification failure handling; local ECJ reports **717** diagnostics and syntax gate passes. Run CI for the new checkpoint.
- Actions run `47166209646` at `a36a68c` failed with **705 javac errors**. Repaired decompiled automation builder state, spawner persistence/iteration, wardrobe preview render submissions and profile JSON/resource handling. The local ECJ approximation now reports **611 diagnostics**; parse gate remains 1,430 files with 0 syntax errors. CI remains the authoritative check, and neither syntax parsing nor ECJ demonstrates runtime correctness.
- Actions run `47167303534` for `bcbd2bd` failed with **596 javac errors**. A further underground-light scanner repair reduced the local ECJ approximation to **604 diagnostics** (not directly comparable to javac); parse gate remains 1,430 files and 0 syntax errors. No verified jar has been produced. Review AuthManager.L carefully before release: the recovered decompiler output has commented monitor operations, so its original synchronization and error paths have not been verified.
- Actions `47207593748` at `77aa217` failed with 565 javac errors. Subsequent reconstruction fixed crystal planner candidate selection, miner path/coordinate locals and articulated mesh seam typing. Local ECJ batch compiler currently reports 520 errors; CI javac remains authoritative, and recovered runtime logic requires validation.
- GitHub Actions run `47208705094` for `4abbbbb` failed with 402 javac errors. Further repairs include NBT array decoding, feature lifecycle cleanup, settings generics, vault handling, and rendering data flows; local ECJ batch compiler now reports 318 errors. The decompiled code and security/lifecycle behavior still require careful runtime testing.
- Actions run `47210498970` at `e52294b` failed with 53 javac errors. Subsequent repairs reduced the local ECJ approximation to zero diagnostics, but it excludes `WeaponTrailGeometry.java` and is not proof of a Java 21 build. The recovered `b7` camera-follow smoothing field was missing; a configurable provisional rate of 2.5 was reconstructed from the neighboring yaw smoothing and must be validated against original behavior. Security-sensitive `AuthManager.L` synchronization and overall runtime behavior remain unverified.
- Actions run `47211854694` at `3350558` succeeded, including Java 21 compilation and remapping, but has no tests. Its `BlackList-0.0.1.jar` passed ZIP integrity and entrypoint/mixin-file presence checks (SHA-256 `ed237931b81224c71c6b490b82c3f968f0f9c9319039fed2315bf93d7e197172`). This does not establish client startup or feature correctness. A headless client smoke workflow was added to investigate startup. AuthManager currently returns unconditional authentication and placeholder platform credentials, and its dormant signed-auth path contains decompiler-commented monitor operations; it must not be represented as verified secure authentication.
- Initial client smoke run `47212542577` failed; its log was uploaded as a GitHub Actions artifact, but downloading Actions logs is blocked in this environment. The smoke step now publishes its log alongside build artifacts for inspection. Six recovered methods still explicitly throw `IllegalStateException("Decompilation failed")`, including wallpaper, mapart image decode, Windows Spotify, and loader/auth routines; compile success does not mean full-feature readiness.
- Smoke run `47213127958` failed before initialization: `GuiChatAnimationMixin` targeted nonexistent `net/minecraft/ChatHud$1`. Corrected the target to the named `net.minecraft.client.gui.hud.ChatHud$1`; further startup failures may be revealed on retry. The development-client smoke test is not yet a packaged-jar or feature test.
- Smoke run `47215503041` got to the main menu with bundled feature groups, but exposed missing rebranded resources (`blacklist-client` lookups while assets were stored under `assets/blacklist`). Added a build-time resource namespace alias. The smoke test previously required an audio initialization message that is unavailable on a headless runner; it now checks for the main menu and missing rebranded assets instead. This is still not a full feature or security test. Six explicit decompilation-failure methods remain, and the current authentication is an unconditional local bypass.
- Java 21 build `47217383184` compiled and passed two new Prism image tests, and its dev client reached the startup-intro completion log with rebranded resources loaded. The smoke gate incorrectly required a menu log emitted only on the previous fallback path; corrected the checkpoint and configured a null audio backend for CI. Mapart image decoding was also reconstructed with bounded input and dimensions. Three explicit decompilation-failure methods remain (Windows Spotify, HWID helper and legacy loader wire); authentication remains a local bypass, and full-feature/runtime verification is incomplete.
- Imported the emote catalog/ride assets and Crystal Anchor addition from `af6252d` on the user's referenced branch, alongside the signature naming changes, without removing the recovered license file. Replaced the copied former flag shader with original dark BL monogram artwork (not a rename of the flag), changed the signature preset to neutral crown/ripple effects, and added legacy profile setting migrations. New emote placeholder images were replaced with transparent previews; Ride now loops, and vape/yart are handled as hand props. Crystal Anchor restores prior settings/enabled state when it owns the changes. These changes and the packaged jar require CI/runtime verification; pre-existing authentication bypass and three decompiler-failure stubs remain.

### Release versioning
Increment `mod_version` in `gradle.properties` once for each user-facing update. The Fabric manifest, in-client version properties, and CI JAR filename are generated from that one value; do not increment on individual test builds.

## 2026-12-09 — devir turu: offline derleme + test kapısı kuruldu

- GitHub Actions artefakt deposu kotası dolduğu için `build-artifacts` içindeki `release/cp.tgz` (109 JAR: Minecraft-mapped, Fabric API, Gson, JOML) alındı ve **Java 21 araç zinciri olmadan** çalışan bir yerel doğrulama hattı kuruldu:
  - JDK 25 runtime: `pip download jdk4py` (runtime-only; javac yok).
  - ECJ: `npm pack @ctxo/lang-java-analyzer@0.13.0` → `ctxo-jdt-analyzer-17.jar` (`org.eclipse.jdt.internal.compiler.batch.Main`).
  - **Tüm `src/main/java` (1494 dosya) 0 hata ile derlendi**, 2569 class üretildi. (Bu, Minecraft 1.21.11 + Yarn build.6'ya karşı gerçek tip kontrolüdür; javac değildir ama ECJ Java 17 dil seviyesindedir ve Java 21 API'leri yerine Java 17 kütüphanesi üzerinde çalışır — yine de içerik doğrulaması için güçlü bir kapıdır.)
- Testler: JUnit 5 repoda yok; `org.junit.jupiter.api` için minimal offline shim + reflection runner yazıldı (`Test`, `Assertions`, `@TempDir`, `@EnabledOnOs`). 78 testin tamamı derlendi; **73'ü geçti**.
  - Kalan 5 başarısızlık ortam kaynaklı: `ProfileFileTest` (`@TempDir` alanı runner'da enjekte edilmiyor), `MapartImageDecodeTest` (LWJGL native kütüphanesi yok), `WindowsSpotifyTest` (`combase` Windows native'i Linux'ta yok).
  - Not: `CillopsRig` içinde eklenen aşırı yükleme (`apply` ↔ `applyPosed` çakışması) bu hat sayesinde yakalandı ve düzeltildi.
- Derleme sırasında yakalanan gerçek hatalar (hepsi düzeltildi): nitelikli `case` etiketleri (`InputUtil.Type.*`, `Direction.Axis.*`, `Config.Reaction.*`) — ECJ'de Java 17 kuralı; javac 21 bunları kabul etse de ECJ tabanlı kapı için geçerli düzeltme.
- Test altyapısı (bu tur yeniden kullanılabilir): `pip download jdk4py` → `/tmp/jdk4py_pkg/jdk4py/java-runtime`; `npm pack @ctxo/lang-java-analyzer@0.13.0` → `package/jar/ctxo-jdt-analyzer-17.jar`; mini JUnit shim `org/junit/jupiter/api/{Test,Assertions}.java` + `runner/Runner`; sınıf yolu `build-artifacts:release/cp.tgz`. Ana derleme: `java -cp ctxo-jdt-analyzer-17.jar org.eclipse.jdt.internal.compiler.batch.Main -17 -nowarn -proc:none -d out -classpath "<cp>:src/main/resources" -sourcepath src/main/java -encoding UTF-8 @file-list`.
- Ayrıntılı iş panosu: `docs/DEVIR-DURUM.md`.
