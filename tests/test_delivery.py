import contextlib
import hashlib
import importlib.util
import io
import json
from pathlib import Path
import subprocess
import tempfile
import unittest
from unittest.mock import patch
import zipfile

ROOT = Path(__file__).resolve().parents[1]


def module(name):
    spec = importlib.util.spec_from_file_location(name, ROOT / f'tools/{name}.py')
    result = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(result)
    return result


packager = module('package_sources')
probe = module('source_compile_probe')


class DeliveryTests(unittest.TestCase):
    def test_source_zip_is_deterministic_and_excludes_private_and_generated_files(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            entries = {
                'pom.xml': '<project/>', 'README.md': 'source only',
                'src/main/java/Example.java': 'class Example {}',
                '.github/workflows/build.yml': 'name: test',
                'tools/run.py': 'print("ok")',
                'src/main/java/Example.class': 'compiled bytes',
                'tools/__pycache__/run.pyc': 'cache', 'tools/.env': 'secret',
                '.git/config': 'credentials', '.venv/lib/private': 'private',
                'google_drive/private.zip': 'private', 'target/old.zip': 'old output',
                'deliverables/old.zip': 'old deliverable', '.env': 'secret',
            }
            for path, content in entries.items():
                file = root / path
                file.parent.mkdir(parents=True, exist_ok=True)
                file.write_text(content)
            a, b = root / 'target/a.zip', root / 'target/b.zip'
            manifest = packager.create_bundle(root, a)
            packager.create_bundle(root, b)
            self.assertEqual(a.read_bytes(), b.read_bytes())
            self.assertFalse(manifest['runnable_mod'])
            self.assertEqual(set(manifest['files']), {
                'pom.xml', 'README.md', 'src/main/java/Example.java',
                '.github/workflows/build.yml', 'tools/run.py',
            })
            with zipfile.ZipFile(a) as archive:
                for path, info in manifest['files'].items():
                    content = archive.read(f'{packager.PREFIX}/{path}')
                    self.assertEqual(hashlib.sha256(content).hexdigest(), info['sha256'])

    def test_full_source_zip_contains_workflow_and_sources_but_no_old_client_jar(self):
        with tempfile.TemporaryDirectory() as directory:
            output = Path(directory) / 'sources.zip'
            manifest = packager.create_bundle(ROOT, output)
            files = manifest['files']
            self.assertIn('.github/workflows/build.yml', files)
            self.assertIn('BUILD_INSTRUCTIONS.md', files)
            self.assertIn('tools/package_sources.py', files)
            self.assertIn('src/main/java/com/blacklistclient/module/CustomCrosshairModule.java', files)
            self.assertEqual(sum(p.startswith('src/main/java/') and p.endswith('.java') for p in files), 1009)
            jars = [p for p in files if p.endswith('.jar')]
            self.assertEqual(len(jars), 3)  # preserved third-party dependencies only
            self.assertTrue(all(p.startswith('src/main/resources/META-INF/jars/') for p in jars))
            with zipfile.ZipFile(output) as archive:
                self.assertIsNone(archive.testzip())
                archived = json.loads(archive.read(f'{packager.PREFIX}/BUNDLE_MANIFEST.json'))
                self.assertEqual(archived, manifest)

    def test_probe_reports_missing_compiler_without_claiming_a_build(self):
        with tempfile.TemporaryDirectory() as directory, patch.object(probe.shutil, 'which', return_value=None), contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(probe.run_probe(directory), 2)
            report = json.loads((Path(directory) / 'javac-probe.json').read_text())
            self.assertEqual(report['status'], 'compiler-unavailable')
            self.assertFalse(report['client_compilation_verified'])

    def test_probe_preserves_real_compiler_errors(self):
        compiler = subprocess.CompletedProcess([], 1, '', 'error: incompatible types: int cannot be converted to boolean\n')
        with tempfile.TemporaryDirectory() as directory, patch.object(probe.subprocess, 'run', return_value=compiler), contextlib.redirect_stdout(io.StringIO()):
            self.assertEqual(probe.run_probe(directory, javac='test-javac'), 1)
            self.assertIn('incompatible types', (Path(directory) / 'javac-probe.log').read_text())
            report = json.loads((Path(directory) / 'javac-probe.json').read_text())
            self.assertEqual(report['status'], 'compile-errors')


if __name__ == '__main__':
    unittest.main()
