#!/usr/bin/env python3
"""Small dependency-free regressions for the source hygiene tool."""
import unittest
from cleanup_client_sources import clean

class SourceCleanupTest(unittest.TestCase):
    def test_keeps_ordinary_copyright_header(self):
        source='/* Copyright: retain this license. */\npackage example;\nclass A {}\n'
        self.assertEqual(source,clean(source)[0])

    def test_generated_diagnostics_and_unused_imports_only(self):
        source='/*\n * Decompiled with CFR 0.152.\n */\npackage x;\n\nimport java.util.List;\nimport java.util.Map;\n\nclass A { List<String> names; }\n'
        expected='package x;\n\nimport java.util.List;\n\nclass A { List<String> names; }\n'
        self.assertEqual((expected,1),clean(source))

    def test_comments_and_literals_are_not_import_usages(self):
        source='package x;\nimport java.util.Map;\nclass A { String s="Map"; /* Map */ // Map\n}\n'
        result,count=clean(source)
        self.assertEqual(1,count)
        self.assertIn('String s="Map"; /* Map */ // Map',result)

    def test_keeps_nested_type_import_and_used_static_import(self):
        source='package x;\nimport x.Outer.Inner;\nimport static java.lang.Math.max;\nclass A { Inner i; int n=max(1,2); }\n'
        self.assertEqual(source,clean(source)[0])

    def test_removes_duplicate_and_same_package_imports(self):
        source='package x;\nimport java.util.List;\nimport java.util.List;\nimport x.B;\nclass A { List<B> items; }\n'
        result,count=clean(source)
        self.assertEqual(2,count)
        self.assertEqual(1,result.count('import java.util.List;'))
        self.assertIn('List<B> items',result)

    def test_idempotent_and_preserves_wildcard_imports(self):
        source='package x;\nimport java.util.*;\nimport java.util.List;\nclass A {}\n'
        first,_=clean(source)
        self.assertEqual((first,0),clean(first))
        self.assertIn('import java.util.*;',first)

if __name__=='__main__': unittest.main()
