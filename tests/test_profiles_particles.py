import importlib.util
import json
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/com/blacklistclient'
ASSETS = ROOT / 'src/main/resources/assets/blacklist-client'


class OfflineProfileTests(unittest.TestCase):
    @unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'JDK is not installed; storage tests run in GitHub CI')
    def test_real_java_offline_storage(self):
        with tempfile.TemporaryDirectory() as directory:
            classes = Path(directory) / 'classes'
            classes.mkdir()
            subprocess.run(['javac', '--release', '21', '-d', str(classes),
                            str(JAVA / 'account/OfflineProfiles.java'),
                            str(ROOT / 'tests/java/OfflineProfilesSmoke.java')], check=True, capture_output=True, text=True)
            result = subprocess.run(['java', '-cp', str(classes), 'OfflineProfilesSmoke', directory],
                                    check=True, capture_output=True, text=True)
            self.assertIn('PASS:', result.stdout)

    def test_menu_and_disconnect_actions_are_wired(self):
        menu = (JAVA / 'hh.java').read_text()
        self.assertIn('new com.blacklistclient.account.OfflineAccountsScreen(this, this.A::a)', menu)
        config = json.loads((ROOT / 'src/main/resources/blacklistclient.mixins.json').read_text())
        self.assertIn('BlackListDisconnectScreenMixin', config['client'])
        mixin = (ROOT / 'src/main/java/com/blacklist/obf/q4031f93fe72647cb/BlackListDisconnectScreenMixin.java').read_text()
        self.assertIn('@Mixin(class_419.class)', mixin)
        self.assertIn('AutoReconnectModule.reconnect(screen)', mixin)
        self.assertIn('new OfflineAccountsScreen(screen)', mixin)
        reconnect = (JAVA / 'module/AutoReconnectModule.java').read_text()
        manual = reconnect[reconnect.index('public static void reconnect('):reconnect.index('public static void A(')]
        self.assertIn('client.field_1755 == screen', manual)
        self.assertIn('client.field_1687 == null', manual)
        self.assertNotIn('randomName', reconnect)

    def test_offline_switch_uses_offline_services_and_guards_active_world(self):
        state = (JAVA / 'account/ClientAccountState.java').read_text()
        offline = state[state.index('static ClientAccountState prepareOffline'):state.index('static boolean outsideWorld')]
        self.assertIn('UserApiService.OFFLINE', offline)
        self.assertNotIn('fetchProfile', offline)
        self.assertNotIn('createUserApiService', offline)
        screen = (JAVA / 'account/OfflineAccountsScreen.java').read_text()
        self.assertIn('ClientAccountState.outsideWorld(this.field_22787)', screen)
        self.assertIn('MicrosoftAccounts.INSTANCE.busy()', screen)
        self.assertIn('state.install(this.field_22787)', screen)
        self.assertIn('MicrosoftAccounts.INSTANCE.cancel(this)', screen)
        self.assertNotIn('class_412', screen)  # profile use never auto-connects


@unittest.skipUnless(importlib.util.find_spec('PIL'), 'Install Pillow to inspect particle atlases')
class ParticleAtlasTests(unittest.TestCase):
    def test_generated_atlases_preserve_photo_pixels_and_nine_cell_uv_contract(self):
        from PIL import Image
        from tools import prepare_brand_assets as generator
        wordmark = generator.artwork('1796129042308.jpg')
        emblem = generator.artwork('lv_0_20261127153738.jpg')
        for filename, size, photo in [
            ('blacklist-wordmark.png', (256, 64), wordmark),
            ('blacklist-emblem.png', (128, 64), emblem),
            ('blacklist-on-top.png', (256, 96), None),
        ]:
            with self.subTest(filename=filename), Image.open(ASSETS / 'textures/particles' / filename) as image:
                self.assertEqual(image.mode, 'RGBA')
                self.assertEqual(image.size, (size[0] * 9, size[1]))
                tile = image.crop((0, 0, *size))
                alpha = tile.getchannel('A')
                self.assertEqual(alpha.getextrema(), (0, 255))
                self.assertIsNotNone(alpha.getbbox())
                self.assertEqual(alpha.getpixel((0, 0)), 0)
                if photo is not None:
                    self.assertEqual(tile.tobytes(), generator.fit(photo, size, 4).tobytes())
                else:
                    self.assertEqual(tile.crop((0, 0, 256, 60)).tobytes(), generator.fit(wordmark, (256, 60), 4).tobytes())
                    self.assertIsNotNone(tile.crop((0, 64, 256, 96)).getchannel('A').getbbox())
                for index in range(1, 9):
                    self.assertEqual(tile.tobytes(), image.crop((index * size[0], 0, (index + 1) * size[0], size[1])).tobytes())

    def test_presets_keep_cash_and_reset_atlas_for_trails(self):
        hit = (JAVA / 'module/HitFXModule.java').read_text()
        for option in ['Cash', 'BlackList', 'BL Emblem', 'BlackList on top']:
            self.assertIn(f'"{option}"', hit)
        for atlas in ['BLACKLIST', 'BL_EMBLEM', 'ON_TOP']:
            self.assertIn('ti.Atlas.' + atlas, hit)
        trails = hit[hit.index('if (this.A.getValue() && this.M.getValue()'):]
        self.assertLess(trails.index('this.k.p = var17 ? ti.Atlas.R : ti.Atlas.P;'), trails.index('this.Z('))
        self.assertIn('double var21 = var19.aspect;', (JAVA / 'f1.java').read_text())
        self.assertIn('this.L(-0.12, 0.12)', (JAVA / 'gd.java').read_text())
        for filename in ['blacklist-wordmark.png', 'blacklist-emblem.png', 'blacklist-on-top.png']:
            self.assertIn(filename, (JAVA / 'ti.java').read_text())
        self.assertTrue((ASSETS / 'textures/particles/cash.png').is_file())


if __name__ == '__main__':
    unittest.main()
