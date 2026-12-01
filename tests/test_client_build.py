import contextlib
import importlib.util
import io
import json
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
spec = importlib.util.spec_from_file_location('build_client', ROOT / 'tools/build_client.py')
builder = importlib.util.module_from_spec(spec)
spec.loader.exec_module(builder)


class FabricBuildTests(unittest.TestCase):
    def test_identity_mapping_retains_descriptors_and_intermediary_symbols(self):
        tiny = (b'tiny\t2\t0\tofficial\tintermediary\n'
                b'c\ta\tnet/minecraft/class_1\n'
                b'\tf\tLa;\tb\tfield_1\n'
                b'\tm\t(La;)V\tc\tmethod_1\n')
        mapped = builder.identity_named_mapping(tiny).decode().splitlines()
        self.assertEqual(mapped, [
            'tiny\t2\t0\tofficial\tintermediary\tnamed',
            'c\ta\tnet/minecraft/class_1\tnet/minecraft/class_1',
            '\tf\tLa;\tb\tfield_1\tfield_1',
            '\tm\t(La;)V\tc\tmethod_1\tmethod_1',
        ])
        with self.assertRaises(ValueError):
            builder.identity_named_mapping(b'tiny\t2\t0\tofficial\tnamed\n')
        with self.assertRaises(ValueError):
            builder.identity_named_mapping(b'tiny\t2\t0\tofficial\tintermediary\n\tp\t1\tfoo\n')

    def test_development_aw_changes_only_the_namespace_header(self):
        original = 'accessWidener\tv2\tintermediary\naccessible\tclass\tnet/minecraft/class_310\n'
        self.assertEqual(builder.development_access_widener(original),
                         original.replace('v2\tintermediary', 'v2\tnamed', 1))
        with self.assertRaises(ValueError):
            builder.development_access_widener('accessWidener v2 named\n')

    def test_missing_gradle_fails_without_claiming_a_binary(self):
        with tempfile.TemporaryDirectory() as directory, patch.object(builder, 'ROOT', Path(directory)), patch.object(builder.shutil, 'which', return_value=None), contextlib.redirect_stderr(io.StringIO()), contextlib.redirect_stdout(io.StringIO()):
            self.assertNotEqual(builder.main(), 0)
            report = json.loads((Path(directory) / 'target/diagnostics/fabric-build.json').read_text())
            self.assertFalse(report['compiled'])
            self.assertFalse(report['remapped'])
            self.assertFalse(report['game_launch_tested'])

    def test_maven_build_profile_replaces_guard_with_real_compilation(self):
        ns = {'m': 'http://maven.apache.org/POM/4.0.0'}
        pom = ET.parse(ROOT / 'pom.xml').getroot()
        profiles = {p.findtext('m:id', namespaces=ns): p for p in pom.findall('m:profiles/m:profile', ns)}
        profile = profiles['client-build']
        execution = profile.find('m:build/m:plugins/m:plugin/m:executions/m:execution', ns)
        self.assertEqual(execution.findtext('m:phase', namespaces=ns), 'compile')
        self.assertEqual(execution.findtext('m:configuration/m:arguments/m:argument', namespaces=ns), 'tools/build_client.py')
        self.assertIsNone(profile.find('m:activation', ns))
        for filename in ('build.gradle', 'tools/build_client.py'):
            text = (ROOT / filename).read_text()
            self.assertNotIn('LarpClient-1.21.11-2.3.1-recovered.jar', text)
        self.assertIn('target/fabric/libs/BlackListClient-1.21.11-2.3.1.jar', (ROOT / 'tools/build_client.py').read_text())


if __name__ == '__main__':
    unittest.main()
