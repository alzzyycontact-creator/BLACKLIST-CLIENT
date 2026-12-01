#!/usr/bin/env python3
"""Inventory every active Java file; assign explicit role-based or provisional names."""
import json
from pathlib import Path
import re

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'src/main/java'
OBFUSCATED = re.compile(r'(?:[a-z][a-z0-9_]?|q[0-9a-f]{16})\Z')
MANUAL = {
    'com.blacklistclient.a': ('SkyShaderUniformWriter', 'Writes SkyShaderModule values to shader uniform buffer.'),
    'com.blacklistclient.b': ('ProjectileTrajectorySolver', 'Computes ballistic launch angles and simulated projectile collision paths.'),
    'com.blacklistclient.fx': ('BuilderTraversalLayout', 'Computes strip, row and layer traversal of builder bounds.'),
    'com.blacklistclient.gp': ('FramebufferCaptureState', 'Tracks per-frame validity of color/depth captures.'),
    'com.blacklistclient.q8': ('ClientLog', 'SLF4J client logging facade.'),
    'com.blacklistclient.ti': ('ParticleSpawnParameters', 'Mutable particle parameters with Collision, Atlas, SpawnShape and Blend enums.'),
    'com.blacklistclient.gd': ('ParticleSimulation', 'Bounded particle storage, update and spawn simulation.'),
    'com.blacklistclient.f1': ('WorldEffectRenderer', 'World effect vertex emission with render pipelines and blend state.'),
    'com.blacklistclient.c': ('KillEffectRenderer', 'Draws the KillFX effect states and body-part effects.'),
    'com.blacklistclient.u8': ('KillEffectState', 'KillFX instance state and timed body-part animation.'),
    'com.blacklistclient.e6': ('WorldOutlineGeometry', 'Samples world outline segments used by JumpFX and related effects.'),
    'com.blacklistclient.yy': ('SharedOutlineGeometry', 'Shared outline geometry data.'),
    'com.blacklistclient.jb': ('HatEmbroideryRenderer', 'Draws themed hat embroidery including the BlackList emblem.'),
    'com.blacklistclient.f6': ('CrosshairRasterizer', 'Rasterizes configured crosshair shapes into textures.'),
    'com.blacklistclient.c9': ('StartupOverlayLayout', 'Startup title dimensions, glyph atlas contract and overlay rectangles.'),
    'com.blacklistclient.lr': ('GuiCloseSnapshotEffect', 'Captures GUI windows and animates their close effect.'),
    'com.blacklistclient.li': ('ToggleActionWidget', 'BooleanSupplier/Runnable toggle control with animated drawing.'),
    'com.blacklistclient.l3': ('PaletteColorWidget', 'Palette color picker with IntConsumer callback.'),
    'com.blacklistclient.module.lr': ('ModuleRegistry', 'Instantiates and indexes client modules.'),
    'com.blacklistclient.module.lb': ('Setting', 'Base generic setting API.'),
    'com.blacklistclient.module.lo': ('NumericSetting', 'Bounded numeric setting with compact-notation option.'),
    'com.blacklistclient.module.li': ('ChoiceSetting', 'Enumerated named setting values.'),
    'com.blacklistclient.module.l3': ('BooleanSetting', 'Boolean setting values.'),
}
MINECRAFT = {'class_310': 'MinecraftClient', 'class_425': 'SplashOverlay',
             'class_437': 'Screen', 'class_442': 'TitleScreen', 'class_922': 'LivingEntityRenderer',
             'class_746': 'ClientPlayerEntity', 'class_1309': 'LivingEntity', 'class_1297': 'Entity',
             'class_332': 'DrawContext', 'class_757': 'GameRenderer', 'class_761': 'WorldRenderer',
             'class_4184': 'Camera', 'class_636': 'ClientInteractionManager', 'class_634': 'ClientNetworkHandler'}

def infer(source, index):
    mixin = re.search(r'@Mixin\s*\((.*?)\)\s*(?:public\s+)?(?:abstract\s+)?(?:class|interface)', source, re.S)
    if mixin:
        targets = re.findall(r'(class_\d+)\.class', mixin[1])
        target = MINECRAFT.get(targets[0], 'Minecraft' + targets[0].split('_')[1]) if targets else 'ClientTarget'
        role = 'Accessor' if '@Accessor' in source or '@Invoker' in source else 'Mixin'
        return f'{target}{role}{index:03d}', 'annotation-target', f'Mixin annotation target: {mixin[1].strip()[:180]}; ordinal disambiguates hooks.'
    rules = [
        ('RenderPipeline', 'RenderPipelineSupport', 'Uses RenderPipeline API.'),
        ('ByteBuffer', 'BinaryBufferSupport', 'Uses byte-buffer storage/serialization.'),
        ('java.net.http', 'HttpTransportSupport', 'Uses JDK HTTP transport API.'),
        ('JsonObject', 'JsonConfigurationSupport', 'Reads/writes Gson JSON objects.'),
        ('JsonElement', 'JsonValueSupport', 'Uses Gson JSON values.'),
        ('BooleanSupplier', 'BooleanControlSupport', 'Uses boolean callback/control state.'),
        ('RenderSystem', 'RenderSystemSupport', 'Uses render-system state API.'),
        ('class_332', 'GuiDrawingSupport', 'Uses Minecraft DrawContext.'),
        ('class_4588', 'VertexDrawingSupport', 'Uses Minecraft vertex consumer API.'),
        ('class_243', 'VectorGeometrySupport', 'Uses Minecraft 3D vector API.'),
        ('class_238', 'BoundingBoxSupport', 'Uses Minecraft bounding-box API.'),
        ('class_310', 'MinecraftClientSupport', 'Uses Minecraft client state.'),
        ('java.nio.file', 'FileStorageSupport', 'Uses filesystem API.'),
        ('InputStream', 'ResourceLoadingSupport', 'Uses stream-based resource IO.'),
        ('class_2960', 'ResourceIdentifierSupport', 'Uses Minecraft resource identifiers.'),
        ('java.awt', 'AwtGeometrySupport', 'Uses AWT image/shape API.'),
        ('CompletableFuture', 'AsyncTaskSupport', 'Uses CompletableFuture.'),
    ]
    for token, role, evidence in rules:
        if token in source:
            return f'{role}{index:03d}', 'provisional-api-role', evidence + ' Provisional role label, not an original-name recovery.'
    if re.search(r'\binterface\s+\w+', source):
        role = 'ClientContract'
    elif re.search(r'\benum\s+\w+', source):
        role = 'ClientState'
    elif re.search(r'\brecord\s+\w+', source):
        role = 'ClientData'
    else:
        role = 'ClientSupport'
    return f'{role}{index:03d}', 'provisional-unresolved', 'No narrower role established; explicitly provisional, not a claim of semantic deobfuscation.'

def main():
    if (ROOT / 'recovery/type-name-edits.tsv').exists():
        raise SystemExit('All file names have already been assigned. Use the existing map and restore_clean_sources.py; do not overwrite the attributed replay inventory.')
    rows = []
    used = set()
    index = 0
    for path in sorted(BASE.rglob('*.java')):
        source = path.read_text()
        package = re.search(r'^package\s+([\w.]+);', source, re.M)[1]
        old = package + '.' + path.stem
        if OBFUSCATED.fullmatch(path.stem):
            index += 1
            if old in MANUAL:
                name, evidence = MANUAL[old]
                confidence = 'reviewed-role'
            else:
                name, confidence, evidence = infer(source, index)
            new = package + '.' + name
        else:
            new, confidence, evidence = old, 'existing-readable-name', 'Existing readable top-level class filename is retained.'
        assert new not in used, new
        used.add(new)
        rows.append({'before': old, 'after': new, 'classification': confidence, 'evidence': evidence})
    output = {'format': 1, 'scope': 'Every active top-level Java source filename; fields, methods and external Minecraft names are not renamed.',
              'policy': 'All obfuscated filenames receive names. Reviewed roles and annotation targets are distinguished from provisional API-role/unknown labels. These are newly assigned names, not recovered original proprietary names.',
              'source_files': len(rows), 'renamed_files': index, 'types': rows}
    (ROOT / 'recovery/type-names.json').write_text(json.dumps(output, indent=2) + '\n')
    (ROOT / 'recovery/type-names.tsv').write_text(''.join(f'{row["before"]}\t{row["after"]}\n' for row in rows))
    print(f'Inventoried {len(rows)} Java files; planned {index} symbol-resolved type/file renames.')

if __name__ == '__main__':
    main()
