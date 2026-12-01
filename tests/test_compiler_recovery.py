import contextlib
import importlib.util
import io
import json
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest
from unittest.mock import patch

ROOT = Path(__file__).resolve().parents[1]
HAS_JDK = bool(shutil.which('javac') and shutil.which('java'))


@unittest.skipUnless(HAS_JDK, 'A JDK is required; GitHub CI uses JDK 21')
class CompilerRecoveryTests(unittest.TestCase):
    def test_builder_layout_real_compilation_and_traversal(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run(['javac', '--release', '21', '-d', directory,
                            str(ROOT / 'src/main/java/com/blacklistclient/BuilderTraversalLayout.java'),
                            str(ROOT / 'tests/java/BuilderLayoutSmoke.java')], check=True, capture_output=True, text=True)
            result = subprocess.run(['java', '-cp', directory, 'BuilderLayoutSmoke'], check=True, capture_output=True, text=True)
            self.assertIn('PASS:', result.stdout)

    def test_recovered_capture_state_and_numeric_settings(self):
        with tempfile.TemporaryDirectory() as directory:
            files = ['src/main/java/com/blacklistclient/FramebufferCaptureState.java',
                     'src/main/java/com/blacklistclient/module/Setting.java',
                     'src/main/java/com/blacklistclient/module/NumericSetting.java', 'tests/java/RecoveredCoreSmoke.java']
            subprocess.run(['javac', '--release', '21', '-d', directory, *[str(ROOT / file) for file in files]],
                           check=True, capture_output=True, text=True)
            result = subprocess.run(['java', '-cp', directory, 'RecoveredCoreSmoke'], check=True, capture_output=True, text=True)
            self.assertIn('PASS:', result.stdout)
        self.assertIn('!var8.usesCompactNotation()', (ROOT / 'src/main/java/com/blacklistclient/GuiDrawingSupport529.java').read_text())
        self.assertIn('RenderSystemSupport425::releaseUnused', (ROOT / 'src/main/java/com/blacklistclient/RenderSystemSupport765.java').read_text())

    def test_safe_repair_preserves_strings_comments_side_effects_and_unicode_offsets(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            classes = root / 'classes'
            classes.mkdir()
            subprocess.run(['javac', '--release', '21', '-d', str(classes), str(ROOT / 'tools/java/RepairBooleanCasts.java')],
                           check=True, capture_output=True, text=True)
            fixture = root / 'fixtures'
            fixture.mkdir()
            source = fixture / 'Fixture.java'
            source.write_text('''class Fixture {
  String text = "Türkçe 😀 (boolean)1"; // (boolean)0 must stay in a comment
  int calls = 0;
  boolean call() { calls++; return true; }
  boolean a = (boolean)1;
  boolean b = (boolean)0;
  boolean c = (boolean)(call() ? 1 : 0);
  boolean d = (boolean)(call() ? 0 : 1);
  public static void main(String[] args) {
    Fixture f = new Fixture();
    if (!f.a || f.b || !f.c || f.d || f.calls != 2) throw new AssertionError();
  }
}''')
            command = ['java', '-cp', str(classes), 'RepairBooleanCasts', str(fixture)]
            before = source.read_text()
            subprocess.run(command, check=True, capture_output=True, text=True)
            self.assertEqual(source.read_text(), before)
            result = subprocess.run(command + ['--apply'], check=True, capture_output=True, text=True)
            self.assertIn('APPLIED 4 repairs', result.stdout)
            self.assertIn('Türkçe 😀 (boolean)1', source.read_text())
            self.assertIn('// (boolean)0 must stay', source.read_text())
            subprocess.run(['javac', '--release', '21', '-d', str(classes), str(source)], check=True, capture_output=True, text=True)
            subprocess.run(['java', '-cp', str(classes), 'Fixture'], check=True, capture_output=True, text=True)
            repaired = source.read_text()
            (fixture / 'Broken.java').write_text('class Broken { <unrepresentable> value; }')
            result = subprocess.run(command + ['--apply'], capture_output=True, text=True)
            self.assertNotEqual(result.returncode, 0)
            self.assertEqual(source.read_text(), repaired)
            subprocess.run(['java', '-cp', str(classes), 'RepairBooleanCasts', str(ROOT / 'src/main/java')],
                           check=True, capture_output=True, text=True)  # Parse the entire real source tree, not only fixtures.


class FullBuildSafetyTests(unittest.TestCase):
    def load_builder(self):
        spec = importlib.util.spec_from_file_location('build_client', ROOT / 'tools/build_client.py')
        module = importlib.util.module_from_spec(spec)
        spec.loader.exec_module(module)
        return module

    def test_failed_compilation_never_packages_partial_classes(self):
        builder = self.load_builder()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            (root / 'src/main/java').mkdir(parents=True)
            (root / 'src/main/java/Bad.java').write_text('class Bad {}')
            (root / 'target/diagnostics').mkdir(parents=True)
            result = subprocess.CompletedProcess([], 1, '', 'a real compiler error')
            with patch.object(builder, 'ROOT', root), patch.object(builder, 'TARGET', root / 'target'), \
                 patch.object(builder, 'DIAGNOSTICS', root / 'target/diagnostics'), \
                 patch.object(builder.subprocess, 'run', return_value=result):
                with self.assertRaisesRegex(RuntimeError, 'No mod JAR was produced'), contextlib.redirect_stdout(io.StringIO()):
                    builder.compile_sources('javac', [])
                self.assertIn('a real compiler error', (root / 'target/diagnostics/client-javac.log').read_text())
                self.assertFalse(list((root / 'target').glob('*.jar')))

    @unittest.skipUnless(HAS_JDK, 'A JDK is required')
    def test_flow_errors_in_all_sources_are_reported_and_still_fail(self):
        builder = self.load_builder()
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            sources = root / 'src/main/java'
            sources.mkdir(parents=True)
            for name in ['First', 'Second']:
                (sources / f'{name}.java').write_text(f'class {name} {{ final int uninitialized; }}')
            diagnostics = root / 'target/diagnostics'
            diagnostics.mkdir(parents=True)
            with patch.object(builder, 'ROOT', root), patch.object(builder, 'TARGET', root / 'target'), \
                 patch.object(builder, 'DIAGNOSTICS', diagnostics), contextlib.redirect_stdout(io.StringIO()):
                with self.assertRaisesRegex(RuntimeError, 'No mod JAR was produced'):
                    builder.compile_sources(shutil.which('javac'), [])
            errors = json.loads((diagnostics / 'client-errors.json').read_text())
            self.assertEqual(errors['count'], 2)
            self.assertEqual(set(errors['by_file']), {'First.java', 'Second.java'})
            self.assertFalse(json.loads((diagnostics / 'client-compile.json').read_text())['client_compilation_verified'])
            self.assertFalse(list((root / 'target').glob('*.jar')))

    def test_preparation_failure_clears_stale_jar_and_success_report(self):
        builder = self.load_builder()
        with tempfile.TemporaryDirectory() as directory:
            target = Path(directory) / 'target'
            diagnostics = target / 'diagnostics'
            diagnostics.mkdir(parents=True)
            output = target / 'BlackListClient-1.21.11-2.3.1.jar'
            output.write_bytes(b'stale artifact')
            (diagnostics / 'client-compile.json').write_text('{"client_compilation_verified": true}')
            (diagnostics / 'client-javac.log').write_text('old success')
            with patch.object(builder, 'TARGET', target), patch.object(builder, 'DIAGNOSTICS', diagnostics), \
                 patch.object(builder.shutil, 'which', return_value=None), patch('sys.argv', ['build_client.py']), \
                 contextlib.redirect_stderr(io.StringIO()):
                self.assertEqual(builder.main(), 1)
            self.assertFalse(output.exists())
            self.assertFalse((diagnostics / 'client-javac.log').exists())
            self.assertFalse(json.loads((diagnostics / 'client-compile.json').read_text())['client_compilation_verified'])

    def test_no_old_reference_bytecode_used_as_compile_classpath(self):
        script = (ROOT / 'tools/build_client.py').read_text()
        self.assertNotIn('client.jar\'', script.replace("'minecraft-client.jar'", "'game.jar'"))
        self.assertNotIn('.arena/input', script)
        pom = (ROOT / 'pom.xml').read_text()
        self.assertIn('tools/build_client.py', pom)
        self.assertNotIn('reject-unverified-binary-build', pom)


if __name__ == '__main__':
    unittest.main()
