from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[1]


@unittest.skipUnless(shutil.which('javac') and shutil.which('java'), 'Full JDK required')
class RecoveryToolTests(unittest.TestCase):
    def compile_tools(self, directory, *names):
        subprocess.run(['javac', '--release', '21', '-d', str(directory),
                        *[str(ROOT / f'tools/java/{name}.java') for name in names]],
                       check=True, capture_output=True, text=True)

    def test_compiler_confirmed_numeric_conversions_and_stale_log_rejection(self):
        with tempfile.TemporaryDirectory() as directory:
            directory = Path(directory)
            tools = directory / 'tools'
            self.compile_tools(tools, 'RepairDiagnosticConversions')
            sources = directory / 'src/main/java'
            sources.mkdir(parents=True)
            source = sources / 'NumericBits.java'
            source.write_text('''class NumericBits {
  int calls;
  int number() { calls++; return 3; }
  boolean enabled() { calls++; return true; }
  boolean a = (boolean)number();
  int b = enabled();
  byte c = enabled();
  String text = "Türkçe 😀 (boolean)number()";
  public static void main(String[] args) {
    NumericBits n = new NumericBits();
    if (!n.a || n.b != 1 || n.c != 1 || n.calls != 3) throw new AssertionError();
  }
}''')
            compile_command = ['javac', '--release', '21', '-d', str(directory / 'classes'), str(source)]
            result = subprocess.run(compile_command, capture_output=True, text=True)
            self.assertNotEqual(result.returncode, 0)
            log = directory / 'compiler.log'
            log.write_text(result.stderr)
            command = ['java', '-cp', str(tools), 'RepairDiagnosticConversions', str(sources), str(log)]
            before = source.read_text()
            subprocess.run(command, check=True, capture_output=True, text=True)
            self.assertEqual(source.read_text(), before)
            subprocess.run(command + ['--apply'], check=True, capture_output=True, text=True)
            self.assertIn('Türkçe 😀 (boolean)number()', source.read_text())
            subprocess.run(compile_command, check=True, capture_output=True, text=True)
            subprocess.run(['java', '-cp', str(directory / 'classes'), 'NumericBits'],
                           check=True, capture_output=True, text=True)
            repaired = source.read_text()
            result = subprocess.run(command + ['--apply'], capture_output=True, text=True)
            self.assertNotEqual(result.returncode, 0)
            self.assertEqual(source.read_text(), repaired)

    def test_nested_qualification_and_mixin_object_bridge(self):
        with tempfile.TemporaryDirectory() as directory:
            directory = Path(directory)
            tools = directory / 'tools'
            self.compile_tools(tools, 'RepairTypeQualification')
            sources = directory / 'sources/demo'
            sources.mkdir(parents=True)
            source = sources / 'Fixture.java'
            source.write_text('''package demo;
@interface Mixin { Class<?> value(); }
class Owner { enum Kind { ON } }
class Worker { int Kind; int Kind() { return 1; } }
class Fixture {
  Worker Owner;
  Object value() { return Owner.Kind.ON; }
  Object field() { return Owner.Kind; }
  Object call() { return Owner.Kind(); }
  String text = "Owner.Kind.ON";
}
class Target { }
@Mixin(Target.class)
class Patch {
  Object target() { return (Target)this; }
  boolean same(Target target) { return this == target; }
}
''')
            subprocess.run(['java', '-cp', str(tools), 'RepairTypeQualification', str(sources), '--apply'],
                           check=True, capture_output=True, text=True)
            result = source.read_text()
            self.assertIn('return demo.Owner.Kind.ON;', result)
            self.assertIn('return Owner.Kind;', result)  # An instance field, not the nested enum.
            self.assertIn('return Owner.Kind();', result)  # An instance method, not a type name.
            self.assertIn('return (Target)(Object)this;', result)
            self.assertIn('return (Object)this == target;', result)
            self.assertIn('"Owner.Kind.ON"', result)
            subprocess.run(['javac', '--release', '21', '-d', str(directory / 'classes'), str(source)],
                           check=True, capture_output=True, text=True)

    def test_generic_recovery_is_separate_and_uses_concrete_types(self):
        with tempfile.TemporaryDirectory() as directory:
            directory = Path(directory)
            tools = directory / 'tools'
            self.compile_tools(tools, 'RecoverGenericLocals')
            sources = directory / 'sources'
            sources.mkdir()
            source = sources / 'Generics.java'
            source.write_text('''import java.util.*;
class Generics {
  static List<String> values() {
    ArrayList list = new ArrayList();
    list.add("x");
    return list;
  }
  static int counts() {
    HashMap map = new HashMap();
    map.merge("x", 1, Integer::sum);
    return (int)map.get("x");
  }
  public static void main(String[] args) {
    if (!values().equals(List.of("x")) || counts() != 1) throw new AssertionError();
  }
}''')
            before = source.read_text()
            proposal = directory / 'proposed'
            subprocess.run(['java', '-cp', str(tools), 'RecoverGenericLocals', str(sources), '', str(proposal)],
                           check=True, capture_output=True, text=True)
            self.assertEqual(source.read_text(), before)
            recovered = proposal / 'Generics.java'
            self.assertIn('ArrayList<java.lang.String>', recovered.read_text())
            self.assertIn('HashMap<java.lang.String, java.lang.Integer>', recovered.read_text())
            subprocess.run(['javac', '--release', '21', '-d', str(directory / 'classes'), str(recovered)],
                           check=True, capture_output=True, text=True)
            subprocess.run(['java', '-cp', str(directory / 'classes'), 'Generics'],
                           check=True, capture_output=True, text=True)

    def test_no_remaining_illegal_method_or_nested_type_field_collisions(self):
        with tempfile.TemporaryDirectory() as directory:
            self.compile_tools(directory, 'FindMethodCollisions', 'FindTypeFieldCollisions')
            for tool in ['FindMethodCollisions', 'FindTypeFieldCollisions']:
                result = subprocess.run(['java', '-cp', directory, tool, str(ROOT / 'src/main/java')],
                                        check=True, capture_output=True, text=True)
                self.assertEqual(result.stdout, '', tool)

    def test_recovered_module_static_string_initializers(self):
        expected = {
            'EmotesModule': ('c', '[Playing {} from slot {} (camera switch={}, prop={}), none, Emotes, none]'),
            'AnimationsModule': ('b', '[Mode 3, Normal, Swipe, Mode 2, Smooth, Mode 4, None, Module 6, Smooth 2, Spin, Twist, Default, Old, Mode 1, Mode 5]'),
        }
        with tempfile.TemporaryDirectory() as directory:
            directory = Path(directory)
            for name, (field, strings) in expected.items():
                source = (ROOT / f'src/main/java/com/blacklistclient/module/{name}.java').read_text()
                start = source.index('   static {')
                end = source.index('   private static final class Type_f', start) if name == 'EmotesModule' else source.rindex('}')
                # Compile and execute the actual initializer/decryptors, not a copied implementation.
                fixture = directory / f'{name}.java'
                fixture.write_text(f'public class {name} {{ private static final String[] {field};\n'
                                   + source[start:end]
                                   + f'public static void main(String[] args) {{ System.out.print(java.util.Arrays.toString({field})); }}\n}}')
                subprocess.run(['javac', '--release', '21', '-d', str(directory), str(fixture)],
                               check=True, capture_output=True, text=True)
                result = subprocess.run(['java', '-cp', str(directory), name], check=True,
                                        capture_output=True, text=True, timeout=15)
                self.assertEqual(result.stdout, strings)
