import importlib.util
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/com/blacklistclient'
ASSETS = ROOT / 'src/main/resources/assets/blacklist-client'
HAS_PILLOW = importlib.util.find_spec('PIL') is not None


class BrandWiringTests(unittest.TestCase):
    def test_no_legacy_emblem_modes_remain(self):
        former_mode = 'Star of ' + 'David'
        for path in (ROOT / 'src/main/java').rglob('*.java'):
            self.assertNotIn(former_mode, path.read_text(), str(path))

    def test_crosshair_choices_and_fallback_use_brand_shapes(self):
        module = (JAVA / 'module/CustomCrosshairModule.java').read_text()
        rasterizer = (JAVA / 'CrosshairRasterizer.java').read_text()
        self.assertIn('"Crosshair geometry", "BlackList"', module)
        self.assertIn('case "BlackList" -> R(BlackListBrandShape.emblem(), var1)', rasterizer)
        self.assertIn('case "BlackList Text" -> R(BlackListBrandShape.wordmark(), var1)', rasterizer)
        self.assertIn('this.X.G("BlackList Image") ? "BlackList"', module)
        self.assertIn('"67", "BlackList Text"', module)
        self.assertNotIn('case "67"', rasterizer)
        self.assertNotIn('Math.sqrt(3.0)', rasterizer)

    def test_effects_draw_geometry_not_only_renamed_labels(self):
        for file in ['KillEffectRenderer.java', 'module/TargetAuraModule.java']:
            self.assertIn('for (WorldOutlineGeometry.e edge : BlackListBrandGeometry.EDGES)', (JAVA / file).read_text())
        self.assertIn('for (BlackListBrandShape.Run run : BlackListBrandShape.EMBLEM_RUNS)', (JAVA / 'HatEmbroideryRenderer.java').read_text())
        shader = (ASSETS / 'shaders/jump/jumpring.fsh').read_text()
        self.assertIn('sdBlackList(q)', shader)
        self.assertNotIn('sdTri(', shader)

    @unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'JDK is not installed; AWT smoke test runs in GitHub CI')
    def test_standalone_java_awt_brand_shapes(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([
                'javac', '--release', '21', '-d', directory,
                str(JAVA / 'BlackListBrandShape.java'), str(ROOT / 'tests/java/BrandShapeSmoke.java'),
            ], check=True, capture_output=True, text=True)
            result = subprocess.run([
                'java', '-Djava.awt.headless=true', '-cp', directory, 'BrandShapeSmoke',
            ], check=True, capture_output=True, text=True)
            self.assertIn('PASS:', result.stdout)


@unittest.skipUnless(HAS_PILLOW, 'Install tools/requirements.txt to test photo-derived assets')
class PhotoDerivedBrandTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        from tools import prepare_brand_assets
        cls.generator = prepare_brand_assets

    def test_crosshair_and_old_sprite_are_rebuilt_from_supplied_bl_photo(self):
        from PIL import Image
        generator = self.generator
        emblem = generator.artwork('lv_0_20261127153738.jpg')
        for file, size, padding in [
            ('crosshair/crosshair.png', (256, 128), 8),
            ('textures/gui/star.png', (100, 100), 6),
        ]:
            expected = generator.fit(emblem, size, padding)
            actual = Image.open(ASSETS / file).convert('RGBA')
            self.assertEqual(actual.tobytes(), expected.tobytes(), file)
            self.assertEqual(actual.getpixel((0, 0))[3], 0)

    def test_startup_uses_real_glyph_rows_and_matches_runtime_uv_contract(self):
        from PIL import Image
        generator = self.generator
        expected, logo = generator.startup_images()
        actual = Image.open(ASSETS / 'textures/gui/startup-brand.png').convert('RGBA')
        self.assertEqual(actual.size, (512, (len(generator.STARTUP_TITLE) + 1) * 96 + 256))
        self.assertEqual(actual.tobytes(), expected.tobytes())
        self.assertIsNone(actual.crop((0, 0, 512, 96)).getbbox())
        for count in range(1, len(generator.STARTUP_TITLE) + 1):
            self.assertIsNotNone(actual.crop((0, count * 96, 512, (count + 1) * 96)).getbbox())
        self.assertEqual(Image.open(ASSETS / 'textures/gui/startup-logo.png').convert('RGBA').tobytes(), logo.tobytes())
        glow = actual.crop((0, generator.STARTUP_GLOW_Y, 256, generator.STARTUP_GLOW_Y + 256))
        self.assertEqual(glow.getpixel((0, 0))[3], 0)
        self.assertGreater(glow.getpixel((128, 128))[3], 150)
        loader = (JAVA / 'StartupBrandResources.java').read_text()
        self.assertIn('"textures/gui/startup-logo.png"', loader)
        self.assertNotIn('"textures/gui/logo-hd.png"', loader)

    def test_generated_awt_runs_match_both_photo_masks(self):
        generator = self.generator
        source = (JAVA / 'BlackListBrandShape.java').read_text()
        cases = [
            ('EMBLEM_RUNS', 'lv_0_20261127153738.jpg', (72, 30)),
            ('WORDMARK_RUNS', '1796129042308.jpg', (144, 36)),
        ]
        for name, filename, size in cases:
            body = source.split(f'{name} = List.of(', 1)[1].split('   );', 1)[0]
            actual = [tuple(map(float, row.split(','))) for row in re.findall(r'new Run\(([^)]+)\)', body)]
            mask = generator.fit(generator.artwork(filename), size, 2).getchannel('A')
            expected = generator.filled_runs(mask)
            self.assertEqual(len(actual), len(expected), name)
            for a, b in zip(actual, expected):
                for x, y in zip(a, b):
                    self.assertAlmostEqual(x, y, places=8)


if __name__ == '__main__':
    unittest.main()
