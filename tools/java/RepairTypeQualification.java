import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.tools.*;
import java.nio.file.*;
import java.util.*;

/** Qualify only proven nested-type names, never short identifiers in arbitrary expressions. */
public final class RepairTypeQualification {
    record Edit(int start, int end, String text) { }
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]);
        boolean apply = Arrays.asList(args).contains("--apply");
        List<Path> files;
        try (var paths = Files.walk(root)) { files = paths.filter(p -> p.toString().endsWith(".java")).sorted().toList(); }
        var compiler = ToolProvider.getSystemJavaCompiler();
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        Map<Path,String> rewritten = new LinkedHashMap<>();
        try (var manager = compiler.getStandardFileManager(diagnostics, Locale.ROOT, null)) {
            var task = (JavacTask)compiler.getTask(null, manager, diagnostics, List.of("--release","21","-proc:none"), null,
                manager.getJavaFileObjectsFromPaths(files));
            var units = new ArrayList<CompilationUnitTree>();
            task.parse().forEach(units::add);
            var positions = Trees.instance(task).getSourcePositions();
            Set<String> types = new HashSet<>();
            for (var unit : units) new TreeScanner<Void,String>() {
                @Override public Void visitClass(ClassTree tree, String owner) {
                    String name = owner + "." + tree.getSimpleName();
                    if (!tree.getSimpleName().isEmpty()) types.add(name);
                    return super.visitClass(tree,name);
                }
            }.scan(unit,unit.getPackageName().toString());
            int total = 0;
            for (var unit : units) {
                Path path=Path.of(unit.getSourceFile().toUri()); String source=Files.readString(path);
                Map<String,String> imports = new HashMap<>();
                for (var imp : unit.getImports()) {
                    String name=imp.getQualifiedIdentifier().toString();
                    imports.put(name.substring(name.lastIndexOf('.')+1),name);
                }
                Set<String> shadowNames = new HashSet<>();
                new TreeScanner<Void,Void>() {
                    @Override public Void visitVariable(VariableTree tree, Void unused) {
                        shadowNames.add(tree.getName().toString());
                        return super.visitVariable(tree,unused);
                    }
                }.scan(unit,null);
                Map<Integer,Edit> edits = new TreeMap<>(Comparator.reverseOrder());
                new TreePathScanner<Void,Void>() {
                    @Override public Void visitMemberSelect(MemberSelectTree tree, Void unused) {
                        if (tree.getExpression() instanceof IdentifierTree id) {
                            String name=id.getName().toString();
                            String full=imports.getOrDefault(name,unit.getPackageName()+"."+name);
                            Tree parent=getCurrentPath().getParentPath().getLeaf();
                            boolean namespace=(parent instanceof MemberSelectTree select && select.getExpression()==tree)
                                || (parent instanceof MemberReferenceTree reference && reference.getQualifierExpression()==tree);
                            if (namespace && shadowNames.contains(name) && types.contains(full+"."+tree.getIdentifier())) {
                                int start=(int)positions.getStartPosition(unit,id),end=(int)positions.getEndPosition(unit,id);
                                edits.put(start,new Edit(start,end,full));
                            }
                        }
                        return super.visitMemberSelect(tree,unused);
                    }
                    @Override public Void visitTypeCast(TypeCastTree tree, Void unused) {
                        if (source.contains("@Mixin(") && tree.getExpression() instanceof IdentifierTree id
                            && id.getName().contentEquals("this") && !tree.getType().toString().equals("Object")) {
                            int start=(int)positions.getStartPosition(unit,id),end=(int)positions.getEndPosition(unit,id);
                            edits.put(start,new Edit(start,end,"(Object)this"));
                        }
                        return super.visitTypeCast(tree,unused);
                    }
                    @Override public Void visitInstanceOf(InstanceOfTree tree, Void unused) {
                        ExpressionTree expression=tree.getExpression();
                        boolean mixinThis=source.contains("@Mixin(") && expression instanceof IdentifierTree id && id.getName().contentEquals("this");
                        boolean finalItemAccessor=tree.getType()!=null && Set.of("jn.e","wa.k").contains(tree.getType().toString());
                        if((mixinThis || finalItemAccessor) && !expression.toString().contains("(Object)")) {
                            int start=(int)positions.getStartPosition(unit,expression),end=(int)positions.getEndPosition(unit,expression);
                            edits.put(start,new Edit(start,end,"((Object)"+source.substring(start,end)+")"));
                        }
                        return super.visitInstanceOf(tree,unused);
                    }
                    @Override public Void visitBinary(BinaryTree tree, Void unused) {
                        if (source.contains("@Mixin(") && (tree.getKind()==Tree.Kind.EQUAL_TO || tree.getKind()==Tree.Kind.NOT_EQUAL_TO)) {
                            for (var operand : List.of(tree.getLeftOperand(),tree.getRightOperand())) {
                                if (operand instanceof IdentifierTree id && id.getName().contentEquals("this")) {
                                    int start=(int)positions.getStartPosition(unit,id),end=(int)positions.getEndPosition(unit,id);
                                    edits.put(start,new Edit(start,end,"(Object)this"));
                                }
                            }
                        }
                        return super.visitBinary(tree,unused);
                    }
                }.scan(unit,null);
                if (!edits.isEmpty()) {
                    StringBuilder result = new StringBuilder(source);
                    for (Edit edit : edits.values()) result.replace(edit.start,edit.end,edit.text);
                    rewritten.put(path,result.toString()); total+=edits.size();
                }
            }
            for (var diagnostic : diagnostics.getDiagnostics()) if (diagnostic.getKind()==Diagnostic.Kind.ERROR)
                throw new IllegalStateException("Parse error; no changes written: "+diagnostic);
            if(apply) for(var entry:rewritten.entrySet()) Files.writeString(entry.getKey(),entry.getValue());
            System.out.println((apply?"APPLIED ":"PROPOSED ")+total+" nested-type qualifications in "+rewritten.size()+" files");
        }
    }
}
