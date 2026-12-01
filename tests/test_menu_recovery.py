from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/com/blacklistclient'


class MenuRecoveryTests(unittest.TestCase):
    def test_splash_is_presentation_only_and_cannot_cancel_vanilla_completion(self):
        source = (ROOT / 'src/main/java/com/blacklist/obf/q4031f93fe72647cb/q547eec88caa7047d.java').read_text()
        self.assertIn('@Inject(method = "method_25394", at = @At("TAIL"))', source)
        self.assertNotIn('cancellable = true', source)
        self.assertNotIn('.cancel()', source)
        self.assertNotIn('method_18502(', source)  # overlay removal belongs to Minecraft
        self.assertNotIn('method_74218', source)  # never override vanilla grace/error handling
        self.assertIn('catch (RuntimeException error)', source)

    def test_free_character_registered_and_name_hidden_without_disabling_profiles(self):
        self.assertIn('new FreeCharacterModule()', (JAVA / 'module/lr.java').read_text())
        module = (JAVA / 'module/FreeCharacterModule.java').read_text()
        self.assertIn('"Free Character"', module)
        self.assertIn('"Hide Name"', module)
        self.assertIn('"Show Character"', module)
        self.assertIn('instance.isOperational()', module)  # works out of world, honors module restrictions
        menu = (JAVA / 'hh.java').read_text()
        self.assertIn('FreeCharacterModule.nameHidden() ? "Profiles"', menu)
        self.assertIn('this.accountLabel()', menu)
        self.assertIn('new com.blacklistclient.account.OfflineAccountsScreen', menu)
        renderer = (JAVA / 'u_.java').read_text()
        self.assertIn('this.Z.setInteractionEnabled(FreeCharacterModule.canGrab())', renderer)
        self.assertIn('FreeCharacterModule.characterVisible()', renderer)

    def test_safe_menu_falls_back_for_initialization_and_render_errors(self):
        menu = (JAVA / 'hh.java').read_text()
        self.assertIn('Boolean.getBoolean("blacklist.safeMenu")', menu)
        self.assertIn('return !safeMenu &&', menu)
        self.assertIn('useSafeMenu(error)', menu)
        self.assertIn('new net.minecraft.class_442()', menu)
        hook = (ROOT / 'src/main/java/com/blacklist/obf/q4031f93fe72647cb/q877ac70aaf08ece3.java').read_text()
        self.assertIn('hh.useSafeMenu(error)', hook)
        self.assertIn('new class_442()', hook)

    @unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'JDK 21 runs this smoke test in CI')
    def test_real_java_timeline_share_codes_and_drag_physics(self):
        with tempfile.TemporaryDirectory() as directory:
            sources = [JAVA / f'{name}.java' for name in ('wo', 'c9', 'hc', 'ue', 'yx', 'qg', 'ProfileShareCode')]
            subprocess.run(['javac', '--release', '21', '-d', directory, *map(str, sources),
                            str(ROOT / 'tests/java/MenuRecoverySmoke.java')], check=True, capture_output=True, text=True)
            result = subprocess.run(['java', '-cp', directory, 'com.blacklistclient.MenuRecoverySmoke'],
                                    check=True, capture_output=True, text=True, timeout=30)
            self.assertIn('PASS:', result.stdout)
