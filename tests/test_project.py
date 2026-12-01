import importlib.util
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('validate_project', ROOT / 'tools/validate_project.py')
validator = importlib.util.module_from_spec(spec)
spec.loader.exec_module(validator)


class SourceMigrationTests(unittest.TestCase):
    def test_entire_tree_consistent(self):
        sources, edges = validator.check()
        self.assertEqual(sources, 1012)
        self.assertEqual(edges, 192)

    def test_numeric_casts_are_reported_not_silently_accepted(self):
        findings = validator.build_blockers()
        self.assertEqual(len(findings), 1589)
        self.assertIn('BlackListClient.java', findings[0])

    def test_package_guard_fails_instead_of_emitting_fake_mod(self):
        result = subprocess.run(
            [sys.executable, str(ROOT / 'tools/validate_project.py'), '--require-buildable'],
            capture_output=True, text=True, cwd=ROOT,
        )
        self.assertEqual(result.returncode, 2)
        self.assertIn('No JAR was produced', result.stderr)

    def test_old_brand_matching_includes_mixed_case_and_binary(self):
        prefix = b'l' + b'arp'
        for value in (prefix, prefix.upper(), prefix.title(), b'\x00' + prefix + b'Client\x00'):
            self.assertIsNotNone(validator.OLD.search(value))
        self.assertIsNone(validator.OLD.search(b'BlackListClient'))

    def test_blocker_detection_uses_supplied_tree(self):
        previous = validator.SRC
        previous_root = validator.ROOT
        try:
            with tempfile.TemporaryDirectory() as directory:
                validator.ROOT = Path(directory)
                validator.SRC = Path(directory)
                java = validator.SRC / 'java'
                java.mkdir()
                (java / 'Fixture.java').write_text('class Fixture { boolean ok = true; }')
                self.assertEqual(validator.build_blockers(), [])
                (java / 'Fixture.java').write_text('class Fixture { boolean ok = (boolean)1; }')
                self.assertEqual(len(validator.build_blockers()), 1)
        finally:
            validator.SRC = previous
            validator.ROOT = previous_root


if __name__ == '__main__':
    unittest.main()
