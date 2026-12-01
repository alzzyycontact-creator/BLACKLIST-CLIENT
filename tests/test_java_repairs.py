"""Regression coverage for recovered Java fixes, not a Fabric client build."""
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
JAVA = ROOT / 'src/main/java'


class JavaRepairTests(unittest.TestCase):
    def test_numeric_boolean_casts_do_not_regress(self):
        findings = []
        for path in JAVA.rglob('*.java'):
            for line, text in enumerate(path.read_text().splitlines(), 1):
                if re.search(r'\(boolean\)', text):
                    findings.append(f'{path.relative_to(ROOT)}:{line}')
        # All 1,953 casts in this recovered input were numeric or malformed
        # mixed-type expressions. None remain; new valid Boolean unboxing should
        # be reviewed explicitly rather than hiding it in the old decompiler form.
        self.assertEqual(findings, [])

    def test_recovered_type_placeholders_and_local_names_are_repaired(self):
        for path in JAVA.rglob('*.java'):
            text = path.read_text()
            with self.subTest(path=str(path.relative_to(JAVA))):
                self.assertNotIn('<unrepresentable>', text)
                self.assertIsNone(re.search(r'\b(?:record|class|interface|enum)\s+\d+[A-Za-z_]', text))
        echo = (JAVA / 'com/blacklistclient/module/EchoHandModule.java').read_text()
        self.assertIn('lo var11 = this.addSetting(new lo(', echo)
        self.assertIn('public String getValueAsString()', echo)

    @unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'JDK required; exercised in GitHub Maven CI')
    def test_repaired_fx_compiles_and_preserves_traversal(self):
        with tempfile.TemporaryDirectory() as directory:
            compiled = subprocess.run([
                'javac', '--release', '21', '-encoding', 'UTF-8', '-d', directory,
                str(JAVA / 'com/blacklistclient/fx.java'),
                str(ROOT / 'tests/java/FxSmoke.java'),
            ], capture_output=True, text=True)
            if compiled.returncode != 0:
                print('::error title=fx compile regression::' + (compiled.stdout + compiled.stderr).replace('%', '%25').replace('\n', '%0A').replace('\r', '%0D'), flush=True)
            self.assertEqual(compiled.returncode, 0, compiled.stdout + compiled.stderr)
            result = subprocess.run(['java', '-cp', directory, 'FxSmoke'], capture_output=True, text=True)
            if result.returncode != 0:
                print('::error title=fx behavior regression::' + (result.stdout + result.stderr).replace('%', '%25').replace('\n', '%0A').replace('\r', '%0D'), flush=True)
            self.assertEqual(result.returncode, 0, result.stdout + result.stderr)
            self.assertIn('PASS: fx traversal', result.stdout)


if __name__ == '__main__':
    unittest.main()
