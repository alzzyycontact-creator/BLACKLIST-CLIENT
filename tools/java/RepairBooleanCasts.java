import com.sun.source.tree.*;
import com.sun.source.util.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import javax.tools.*;

/** Parse-only, conservative repairs. No regex replacement inside strings/comments. */
public final class RepairBooleanCasts {
   record Edit(int start, int end, String replacement) { }

   private static ExpressionTree unwrap(ExpressionTree expression) {
      while (expression instanceof ParenthesizedTree wrapped) expression = wrapped.getExpression();
      return expression;
   }

   private static Integer bit(ExpressionTree expression) {
      expression = unwrap(expression);
      if (expression instanceof LiteralTree literal && literal.getValue() instanceof Integer number
         && (number == 0 || number == 1)) return number;
      return null;
   }

   public static void main(String[] args) throws Exception {
      boolean apply = Arrays.asList(args).contains("--apply");
      Path root = Path.of(args[0]);
      List<Path> files;
      try (var paths = Files.walk(root)) {
         files = paths.filter(path -> path.toString().endsWith(".java")).sorted().toList();
      }
      JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
      if (compiler == null) throw new IllegalStateException("A full JDK is required");
      DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
      int total = 0;
      Map<Path, String> rewritten = new LinkedHashMap<>();
      try (StandardJavaFileManager manager = compiler.getStandardFileManager(diagnostics, Locale.ROOT, StandardCharsets.UTF_8)) {
         JavacTask task = (JavacTask)compiler.getTask(null, manager, diagnostics,
            List.of("--release", "21", "-proc:none"), null, manager.getJavaFileObjectsFromPaths(files));
         Trees trees = Trees.instance(task);
         for (CompilationUnitTree unit : task.parse()) {
            Path path = Path.of(unit.getSourceFile().toUri());
            String source = Files.readString(path);
            List<Edit> edits = new ArrayList<>();
            new TreeScanner<Void, Void>() {
               private int start(Tree tree) { return (int)trees.getSourcePositions().getStartPosition(unit, tree); }
               private int end(Tree tree) { return (int)trees.getSourcePositions().getEndPosition(unit, tree); }
               private String text(Tree tree) { return source.substring(start(tree), end(tree)); }

               @Override public Void visitTypeCast(TypeCastTree cast, Void ignored) {
                  if (cast.getType().toString().equals("boolean")) {
                     ExpressionTree value = unwrap(cast.getExpression());
                     Integer constant = bit(value);
                     String replacement = constant == null ? null : (constant == 0 ? "false" : "true");
                     if (value instanceof ConditionalExpressionTree conditional) {
                        Integer yes = bit(conditional.getTrueExpression());
                        Integer no = bit(conditional.getFalseExpression());
                        if (yes != null && no != null && !yes.equals(no)) {
                           replacement = (yes == 0 ? "!" : "") + "(" + text(conditional.getCondition()) + ")";
                        }
                     }
                     if (replacement != null) {
                        edits.add(new Edit(start(cast), end(cast), replacement));
                        return null; // Never emit overlapping edits; a second pass can handle a nested cast.
                     }
                  }
                  return super.visitTypeCast(cast, ignored);
               }
            }.scan(unit, null);
            if (!edits.isEmpty()) {
               edits.sort(Comparator.comparingInt(Edit::start).reversed());
               StringBuilder changed = new StringBuilder(source);
               for (Edit edit : edits) changed.replace(edit.start(), edit.end(), edit.replacement());
               rewritten.put(path, changed.toString());
               total += edits.size();
               System.out.println(path + ": " + edits.size() + " safe boolean repairs");
            }
         }
      }
      boolean failed = false;
      for (Diagnostic<?> diagnostic : diagnostics.getDiagnostics()) {
         if (diagnostic.getKind() == Diagnostic.Kind.ERROR) {
            System.err.println(diagnostic);
            failed = true;
         }
      }
      if (failed) throw new IllegalStateException("Parsing failed; no source files were modified");
      // Do not modify any file if parsing failed anywhere in the selected tree.
      if (apply) for (var entry : rewritten.entrySet()) Files.writeString(entry.getKey(), entry.getValue());
      System.out.println((apply ? "APPLIED " : "PROPOSED ") + total + " repairs in " + rewritten.size() + " files");
   }
}
