import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.nio.file.*;
import java.util.*;
import javax.tools.*;

/** Inventory illegal return-type-only overloads without guessing which call sites to rename. */
public final class FindMethodCollisions {
   public static void main(String[] args) throws Exception {
      List<Path> files;
      try (var paths = Files.walk(Path.of(args[0]))) {
         files = paths.filter(path -> path.toString().endsWith(".java")).sorted().toList();
      }
      var compiler = ToolProvider.getSystemJavaCompiler();
      try (var manager = compiler.getStandardFileManager(null, Locale.ROOT, null)) {
         var task = (JavacTask)compiler.getTask(null, manager, null, List.of("--release", "21", "-proc:none"), null,
            manager.getJavaFileObjectsFromPaths(files));
         for (var unit : task.parse()) {
            new TreeScanner<Void, Void>() {
               @Override public Void visitClass(ClassTree tree, Void ignored) {
                  Map<String, MethodTree> methods = new LinkedHashMap<>();
                  for (Tree member : tree.getMembers()) {
                     if (member instanceof MethodTree method) {
                        String key = method.getName() + "(" + String.join(",", method.getParameters().stream()
                           .map(parameter -> parameter.getType().toString().replaceAll("<.*>", "")).toList()) + ")";
                        MethodTree previous = methods.putIfAbsent(key, method);
                        if (previous != null) {
                           System.out.println(unit.getSourceFile().getName() + "\t" + tree.getSimpleName() + "\t" + key
                              + "\t" + previous.getReturnType() + "\t" + method.getReturnType());
                        }
                     }
                  }
                  return super.visitClass(tree, ignored);
               }
            }.scan(unit, null);
         }
      }
   }
}
