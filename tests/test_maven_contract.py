"""Keep Maven source tests and the binary-readiness gate distinct."""
from pathlib import Path
import unittest
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
NS = {'m': 'http://maven.apache.org/POM/4.0.0'}


class MavenContractTests(unittest.TestCase):
    def setUp(self):
        self.pom = ET.parse(ROOT / 'pom.xml').getroot()
        self.executions = {
            node.findtext('m:id', namespaces=NS): node
            for node in self.pom.findall('m:build/m:plugins/m:plugin/m:executions/m:execution', NS)
        }

    def test_source_test_lifecycle_does_not_claim_to_compile_fabric(self):
        self.assertEqual(self.pom.findtext('m:packaging', namespaces=NS), 'pom')
        tests = self.executions['test-source-tools']
        self.assertEqual(tests.findtext('m:phase', namespaces=NS), 'test')
        args = [a.text for a in tests.findall('m:configuration/m:arguments/m:argument', NS)]
        self.assertEqual(args, ['-m', 'unittest', 'discover', '-s', 'tests', '-v'])
        gate = self.executions['reject-unverified-binary-build']
        self.assertEqual(gate.findtext('m:phase', namespaces=NS), 'prepare-package')
        self.assertEqual(gate.findtext('m:configuration/m:skip', namespaces=NS), '${skip.binary.check}')
        self.assertEqual(self.pom.findtext('m:properties/m:skip.binary.check', namespaces=NS), 'false')

    def test_real_javac_probe_is_explicit_opt_in(self):
        profiles = {p.findtext('m:id', namespaces=NS): p for p in self.pom.findall('m:profiles/m:profile', NS)}
        probe = profiles['compile-probe']
        execution = probe.find('m:build/m:plugins/m:plugin/m:executions/m:execution', NS)
        self.assertEqual(execution.findtext('m:phase', namespaces=NS), 'test')
        self.assertEqual(execution.findtext('m:configuration/m:arguments/m:argument', namespaces=NS), 'tools/source_compile_probe.py')
        self.assertIsNone(probe.find('m:activation', NS))
        self.assertIsNone(probe.find('m:properties/m:skip.binary.check', NS))
        self.assertEqual(profiles['source-bundle'].findtext('m:properties/m:skip.binary.check', namespaces=NS), 'true')


if __name__ == '__main__':
    unittest.main()
