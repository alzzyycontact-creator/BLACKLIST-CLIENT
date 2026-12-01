"""Regression contracts for the unextended original particles and accounts."""
import hashlib
import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/com/blacklistclient'
ASSETS = ROOT / 'src/main/resources/assets/blacklist-client'


class OriginalSystemsTests(unittest.TestCase):
    def test_original_particle_presets_and_atlases_are_preserved(self):
        hit = (JAVA / 'module/HitFXModule.java').read_text()
        self.assertIn('"Clean", "Clean", "Energy", "Spark", "Petal", "Heavy", "Cash", "Bloom"', hit)
        for extra in ('isBrandPreset', 'BL Emblem', 'BlackList on top'):
            self.assertNotIn(extra, hit)
        atlas = (JAVA / 'ParticleSpawnParameters.java').read_text()
        for filename in ('effects.png', 'hitfx.png', 'bloom.png'):
            self.assertIn(filename, atlas)
        for filename in ('blacklist-wordmark.png', 'blacklist-emblem.png', 'blacklist-on-top.png'):
            self.assertFalse((ASSETS / 'textures/particles' / filename).exists())
            self.assertNotIn(filename, atlas)
        self.assertIn('double var21 = 1.0;', (JAVA / 'WorldEffectRenderer.java').read_text())
        self.assertNotIn('prepareOffline', (JAVA / 'account/ClientAccountState.java').read_text())

    def test_non_brand_original_assets_remain_byte_identical(self):
        files = json.loads((ROOT / 'recovery/upstream-manifest.json').read_text())['files']
        checked = 0
        # Every binary non-brand source asset must survive without modification.
        brand = {'icon.png', 'crosshair/crosshair.png', 'textures/gui/logo.png',
                 'textures/gui/logo-hd.png', 'textures/gui/startup-brand.png',
                 'textures/gui/startup-logo.png', 'textures/gui/wordmark.png',
                 'textures/gui/hud_sdf.png', 'textures/gui/star.png'}
        prefix = 'assets/larp-client/'
        for name, digest in files.items():
            if not name.startswith(prefix):
                continue
            rel = name[len(prefix):]
            if rel in brand or rel.startswith('updates/') or Path(rel).suffix not in ('.png', '.ogg', '.ttf', '.otf'):
                continue
            path = ASSETS / rel.replace('larp', 'blacklist')
            self.assertTrue(path.is_file(), rel)
            self.assertEqual(hashlib.sha256(path.read_bytes()).hexdigest(), digest, rel)
            checked += 1
        self.assertGreater(checked, 50)


if __name__ == '__main__':
    unittest.main()
