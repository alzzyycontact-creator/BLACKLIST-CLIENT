"""Full-file naming coverage and regression tests for symbol-resolved renaming."""
import base64
import json
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


class TypeNamingCoverageTests(unittest.TestCase):
    def test_inventory_accounts_for_every_source_without_claiming_original_names(self):
        inventory = json.loads((ROOT / 'recovery/type-names.json').read_text())
        self.assertEqual(inventory['source_files'], 1009)
        self.assertEqual(inventory['renamed_files'], 826)
        self.assertEqual(len(inventory['types']), 1009)
        self.assertIn('not recovered original', inventory['policy'])
        after = [row['after'] for row in inventory['types']]
        self.assertEqual(len(after), len(set(after)))
        self.assertTrue(any(row['classification'].startswith('provisional') for row in inventory['types']))
        if (ROOT / 'recovery/type-name-edits.tsv').exists():
            actual = {path.relative_to(ROOT / 'src/main/java').with_suffix('').as_posix().replace('/', '.')
                      for path in (ROOT / 'src/main/java').rglob('*.java')}
            self.assertEqual(actual, set(after))
            for name in after:
                self.assertNotRegex(name.rsplit('.', 1)[-1], r'^(?:[a-z][a-z0-9_]?|q[0-9a-f]{16})$')

    @unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'JDK 21 required')
    def test_attribution_preserves_same_named_fields_methods_comments_and_unicode(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            tool = root / 'tool'
            subprocess.run(['javac', '--release', '21', '-d', str(tool),
                            str(ROOT / 'tools/java/RenameSourceTypes.java')], check=True, capture_output=True, text=True)
            src = root / 'src/main/java/com/blacklistclient/a.java'
            src.parent.mkdir(parents=True)
            (root / 'tests/java').mkdir(parents=True)
            (root / 'target').mkdir()
            (root / 'recovery').mkdir()
            (root / 'target/compile-classpath.txt').write_text('')
            source = '''package com.blacklistclient;
// Türkçe 😀 a.name must remain a comment.
public class a {
    int a = 4;
    a a() { return this; }
    public a() { }
    public static class k { }
    public static void main(String[] args) throws Exception {
        a a = new a();
        if (a.a != 4 || a.a() != a) throw new AssertionError();
        String literal = "a";
        if (!literal.equals("a")) throw new AssertionError();
        if (Class.forName("com.blacklistclient.a") != a.class) throw new AssertionError();
        a.k nested = new a.k();
        System.out.println("PASS: unchanged behavior");
    }
}
'''
            src.write_text(source)
            mapping = root / 'mapping.tsv'
            mapping.write_text('com.blacklistclient.a\tcom.blacklistclient.NamedFixture\n')
            subprocess.run(['java', '-cp', str(tool), 'RenameSourceTypes', str(root), str(mapping)],
                           check=True, capture_output=True, text=True)
            renamed = src.with_name('NamedFixture.java')
            result = renamed.read_text()
            self.assertFalse(src.exists())
            self.assertIn('int a = 4;', result)
            self.assertIn('NamedFixture a()', result)
            self.assertIn('a.a() != a', result)
            self.assertIn('// Türkçe 😀 a.name must remain a comment.', result)
            self.assertIn('"com.blacklistclient.NamedFixture"', result)
            self.assertIn('NamedFixture.k nested = new NamedFixture.k()', result)
            replayed = source.encode()
            for line in (root / 'recovery/type-name-edits.tsv').read_text().splitlines():
                _, start, end, before, after = line.split('\t')
                start, end = int(start), int(end)
                self.assertEqual(replayed[start:end], base64.b64decode(before))
                replayed = replayed[:start] + base64.b64decode(after) + replayed[end:]
            self.assertEqual(replayed, renamed.read_bytes())
            classes = root / 'classes'
            subprocess.run(['javac', '--release', '21', '-d', str(classes), str(renamed)], check=True, capture_output=True, text=True)
            run = subprocess.run(['java', '-cp', str(classes), 'com.blacklistclient.NamedFixture'], check=True, capture_output=True, text=True)
            self.assertIn('PASS:', run.stdout)


if __name__ == '__main__':
    unittest.main()
