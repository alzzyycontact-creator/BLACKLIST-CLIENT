import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.nio.file.*;
import java.util.*;
import javax.tools.*;

public final class FindTypeFieldCollisions {
   public static void main(String[] args) throws Exception {
      List<Path> files;
      try (var paths = Files.walk(Path.of(args[0]))) {
         files = paths.filter(path -> path.toString().endsWith(".java")).sorted().toList();
      }
      var compiler = ToolProvider.getSystemJavaCompiler();
      try (var manager = compiler.getStandardFileManager(null, Locale.ROOT, null)) {
         var task = (JavacTask)compiler.getTask(null, manager, null, List.of("--release", "21", "-proc:none"), null,
            manager.getJavaFileObjectsFromPaths(files));
         for (var unit : task.parse()) new TreeScanner<Void, String>() {
            @Override public Void visitClass(ClassTree tree, String owner) {
               String name = owner == null ? tree.getSimpleName().toString() : owner + "." + tree.getSimpleName();
               var fields = new HashSet<String>();
               for (Tree member : tree.getMembers()) if (member instanceof VariableTree field) fields.add(field.getName().toString());
               for (Tree member : tree.getMembers()) if (member instanceof ClassTree nested && fields.contains(nested.getSimpleName().toString())) {
                  System.out.println(unit.getSourceFile().getName() + "\t" + name + "." + nested.getSimpleName() + "\t" + nested.getKind());
               }
               return super.visitClass(tree, name);
            }
         }.scan(unit, null);
      }
   }
}
