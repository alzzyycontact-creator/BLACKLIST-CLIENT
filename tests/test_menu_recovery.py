"""Clean restart contract: retain the supplied menu and splash behavior."""
import hashlib
import importlib.util
import json
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java/com/blacklistclient'


class CleanRestartTests(unittest.TestCase):
    def test_verified_original_inputs_and_complete_restoration(self):
        manifest = json.loads((ROOT / 'recovery/upstream-manifest.json').read_text())
        sources = list((ROOT / 'upstream/java').rglob('*.java'))
        self.assertEqual(len(sources), 1007)
        for path in sources:
            rel = path.relative_to(ROOT / 'upstream/java').as_posix()
            self.assertEqual(hashlib.sha256(path.read_bytes()).hexdigest(), manifest['files'][rel], rel)
        self.assertEqual(len(list((ROOT / 'src/main/java').rglob('*.java'))), 1009)

    def test_original_splash_injection_contract_preserved(self):
        original = (ROOT / 'upstream/java/com/larp/obf/q4031f93fe72647cb/q547eec88caa7047d.java').read_text()
        source = (ROOT / 'src/main/java/com/blacklist/obf/q4031f93fe72647cb/StartupOverlayMixin.java').read_text()
        import re
        self.assertEqual(re.findall(r'@Inject\([^\n]+', source), re.findall(r'@Inject\([^\n]+', original))
        self.assertEqual(source.count('.cancel()'), original.count('.cancel()'))
        self.assertIn('@Mixin(class_425.class)', source)
        self.assertIn('StartupOverlayRenderer.z(', source)
        self.assertIn('StartupTimeline.K.', source)
        self.assertIn('method_18502(', source)

    def test_no_previous_feature_or_safe_menu_code_is_carried_forward(self):
        for path in ('module/FreeCharacterModule.java', 'account/OfflineProfiles.java',
                     'account/OfflineAccountsScreen.java', 'ProfileShareCode.java'):
            self.assertFalse((JAVA / path).exists(), path)
        menu = (JAVA / 'AnimatedMainMenuScreen.java').read_text()
        self.assertIn('Switch Microsoft account:', menu)
        self.assertIn('this.A::a', menu)
        self.assertNotIn('safeMenu', menu)
        self.assertNotIn('FreeCharacter', menu)
        self.assertNotIn('OfflineAccountsScreen', menu)
        self.assertNotIn('BlackListDisconnectScreenMixin', (ROOT / 'src/main/resources/blacklistclient.mixins.json').read_text())

    def test_semantic_names_are_resolved_in_java_and_mixin_resources(self):
        mapping = json.loads((ROOT / 'recovery/semantic-names.json').read_text())['classes']
        import re
        sources = '\n'.join(p.read_text() for p in (ROOT / 'src/main/java').rglob('*.java'))
        for before, after in mapping.items():
            self.assertTrue((ROOT / 'src/main/java' / (after.replace('.', '/') + '.java')).exists())
            self.assertNotRegex(sources, r'\b' + re.escape(before.rsplit('.', 1)[-1]) + r'\b')
        self.assertIn('StartupOverlayMixin', (ROOT / 'src/main/resources/blacklistclient.mixins.json').read_text())

    def test_source_restoration_is_byte_reproducible(self):
        expected = {p.relative_to(ROOT / 'src/main/java').as_posix(): hashlib.sha256(p.read_bytes()).hexdigest()
                    for p in (ROOT / 'src/main/java').rglob('*.java')}
        subprocess.run(['python3', str(ROOT / 'tools/restore_clean_sources.py')], check=True, capture_output=True)
        actual = {p.relative_to(ROOT / 'src/main/java').as_posix(): hashlib.sha256(p.read_bytes()).hexdigest()
                  for p in (ROOT / 'src/main/java').rglob('*.java')}
        self.assertEqual(actual, expected)

    @unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'JDK 21 required')
    def test_real_original_timeline_with_longer_blacklist_title(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run(['javac', '--release', '21', '-d', directory,
                            str(JAVA / 'StartupTimeline.java'), str(ROOT / 'tests/java/CleanStartupSmoke.java')],
                           check=True, capture_output=True, text=True)
            result = subprocess.run(['java', '-cp', directory, 'com.blacklistclient.CleanStartupSmoke'],
                                    check=True, capture_output=True, text=True)
            self.assertIn('PASS:', result.stdout)


if __name__ == '__main__':
    unittest.main()
