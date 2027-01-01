# BlackList Client

Fabric client for Minecraft **1.21.11**, built with **Java 21**.

```sh
chmod +x gradlew
./gradlew build
./gradlew runClient
```

The mapped Minecraft/Fabric dependencies are fetched by Gradle. A successful build
is not proof that every recovered feature works on a server or physical GPU.
See [security review](SECURITY-REVIEW.md) before using a distribution.

## Source map

- `src/main/java/com/blacklist/module`: public modules, settings, stable profile identities.
- `src/main/java/com/blacklist/loader`: feature contracts and fixed bundled factory registry.
- `src/main/java/com/blacklist/loader/features`: implementations grouped by subsystem;
  named `*Runtime` classes implement the corresponding descriptive contract.
- `src/main/java/com/blacklist/control`, `world`, `bot`: input, world operations and automation.
- `src/main/java/com/blacklist/gui`, `render`: screens, presentation models and rendering.
- `src/main/java/com/blacklist/mixin`: Minecraft integration; names/configuration must stay aligned.
- `src/main/resources`: Fabric metadata, assets, mixins, shaders and access widener.
- `src/test/java`: JUnit regression tests (`./gradlew test`).
- `tools`: reproducible asset generation, evidence checks and source hygiene.
- `docs/history/SEMANTIC-PROGRESS.md`: historical recovery log, **not** current build status.

## Current change and verification

Latest: [live home-button accent fix and tests](docs/HOME-BUTTON-ACCENT.md),
version **0.2.7-preview.5**. Reference integration remains open; see
[Clarity/Purxiy source review and Corz retrieval status](docs/REFERENCE-INTEGRATION-REVIEW.md).
Latest reference-only work: [standalone JAR extraction and code-based Purxiy comparison](docs/REFERENCE-JAR-COMPARISON.md).
The 20 MB Clarity package is not accepted as the full original source; Corz content retrieval remains blocked.

Previous: [independent B/L balloon correction](docs/SEPARATE-LETTER-BALLOONS.md)
and [earlier balloon/background and cleanup notes](docs/BALLOON-AND-SOURCE-CLEANUP.md).
The previous selected-A evidence is preserved in `docs/SELECTED-A-TEST-RECEIPT.json`;
it must not be used as verification of subsequent changes.

```sh
python3 tools/test_source_cleanup.py
python3 tools/cleanup_client_sources.py --check
python3 tools/verify_source_refactor.py  # one-time comparison with pre-cleanup history
```

This dependency-free check keeps recovered decompiler headers, redundant imports,
and unused explicit imports from returning. It is not a compiler or static analysis
substitute. Local evidence goes in ignored `deliverables/`; do not commit recordings,
client runtime state, dependency caches or downloaded JARs.
