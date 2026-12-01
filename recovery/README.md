# Clean restart from NewBlacklist.zip

Input SHA-256: `cba3e6c51702ace0568d9a7e253a1cdb78a48924be2de20d0cb5df510ef447a4`.
The 1,007 Java files in `upstream/java` are byte-identical to that archive. They
are audit inputs, not compiled or packaged. Their original names are intentional.
`upstream-manifest.json` also records the original resources for preservation checks.

Run `python3 tools/restore_clean_sources.py` to reproduce `src/main/java`:

1. Verify the original Java SHA-256 inventory.
2. Canonicalize the owned namespace/product name to BlackList.
3. Apply `source-restoration.patch` with zero fuzz. This explicit delta contains
   JVM return-type collision recovery, boolean representations, erased generics,
   synthetic string initializers, compiler-confirmed bridge/capture/qualification
   repairs and requested BlackList geometry substitutions. Its compiler repairs
   reuse prior verified recovery research, not the previously modified client tree.
4. Apply `semantic-names.json` consistently, including constructors and references.

The semantic map records six demonstrated class roles, **not** a claim to have
recovered all original unobfuscated proprietary names. JVM method distinctions
retain `$as<ReturnType>` suffixes; confidently recovered nested API roles retain
names such as `Shape`, `Atlas`, `Blend`, and `SpawnShape`. Unknown symbols remain
unchanged instead of receiving speculative names. Minecraft intermediary names
are compatibility contracts and are not arbitrarily renamed.

The clean implementation excludes previously added Free Character, offline
account UI/store, manual disconnect actions, share-code migration extensions,
safe-menu rewrite, and branded HitFX presets. The ZIP's original startup mixin
injection/cancellation points and animation state machine are retained. Startup
uses generated BlackList glyphs and a correctly sized logo; the atlas tracks the
16-character title. Requested artwork substitutions retain original effect
selection/lifetime paths. Original non-brand binary assets are hash-tested.

Automatic upstream installer and unowned update/Discord identities are disabled,
not redirected to somebody else's service. An owned service configuration would
be required to restore those integrations. Original license attribution is
preserved and is not considered product UI branding.

`mvn package` compiles **all** active Java sources against real Minecraft/Fabric
APIs before packaging. No reference-client classes, stubs or stripped module set
are permitted. A successful build does not establish Minecraft/Aerix/GPU runtime
compatibility; that requires a real game launch test.

## All active Java filenames assigned (follow-up)

`type-names.json` inventories **all 1,009 active Java files**. The remaining
**826 obfuscated top-level filenames** have now been renamed; 183 already-readable
names are retained. Classification is explicit:

- 23 reviewed implementation roles;
- 237 names based on the actual mixin annotation target/accessor role;
- 341 provisional names based on APIs used by the implementation;
- 225 unresolved-role types with explicit provisional support/data/contract names.

The last two categories are assigned maintenance names, **not a claim that their
original proprietary names or full semantics have been recovered**. The inventory
includes evidence and a reversible old/new mapping. Original archive audit input
filenames remain unchanged under `upstream/java` by design.

`RenameSourceTypes.java` ran against the complete real Minecraft/Fabric classpath
using javac's `Trees.getElement`, applying **27,177 attributed source edits**.
This includes constructors, imported/qualified type references, Java smoke tests,
and class-name reflection literals. Same-spelled fields and methods are not
renamed. `type-name-edits.tsv` is an exact UTF-8-offset/old-byte-checked replay;
`restore_clean_sources.py` applies it after the initial restoration. The replay
lets an offline source restoration reproduce the named source without re-inferring
or guessing types. Resources use the corresponding binary names, including
`RenamedOuter$OriginalNested` mixins. Nested type/member names and Minecraft
intermediary symbols are outside the top-level filename naming scope.

`verify_named_jar.py` checks the actual compiled JAR for all 1,009 new top-level
class entries, every registered nested mixin, and absence of renamed old class
entries before CI uploads it.
