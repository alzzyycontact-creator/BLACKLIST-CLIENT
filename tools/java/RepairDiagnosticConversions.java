import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.tools.*;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/**
 * Repair decompiler boolean/int representation errors using javac's actual types.
 * Only the exact diagnosed source revision is accepted. Does not guess method
 * signatures, suppress errors, or alter control flow/side-effect evaluation counts.
 */
public final class RepairDiagnosticConversions {
    record Problem(int line,int column,String message,String source) { }
    record Node(Tree tree,int start,int end) { }
    record Edit(int start,int end,String replacement) { }
    static final Set<String> NUMBERS=Set.of("byte","short","int","long","float","double","char");
    public static void main(String[] args) throws Exception {
        Path root=Path.of(args[0]); boolean apply=Arrays.asList(args).contains("--apply");
        String log=Files.readString(Path.of(args[1]));
        Pattern diagnostic=Pattern.compile("(?m)^.*?src/main/java/(.*?\\.java):(\\d+): error: ([^\\n]+)\\n([^\\n]*)\\n( *)\\^");
        Map<Path,List<Problem>> problems=new LinkedHashMap<>(); Matcher matcher=diagnostic.matcher(log);
        while(matcher.find()) {
            Path path=root.resolve(matcher.group(1));
            problems.computeIfAbsent(path,ignored->new ArrayList<>()).add(new Problem(
                Integer.parseInt(matcher.group(2)),matcher.group(5).length(),matcher.group(3),matcher.group(4)));
        }
        var compiler=ToolProvider.getSystemJavaCompiler(); var diagnostics=new DiagnosticCollector<JavaFileObject>();
        Map<Path,String> rewritten=new LinkedHashMap<>(); int count=0;
        try(var manager=compiler.getStandardFileManager(diagnostics,Locale.ROOT,null)) {
            var task=(JavacTask)compiler.getTask(null,manager,diagnostics,List.of("--release","21","-proc:none"),null,
                manager.getJavaFileObjectsFromPaths(problems.keySet()));
            var positions=Trees.instance(task).getSourcePositions();
            for(var unit:task.parse()) {
                Path path=Path.of(unit.getSourceFile().toUri());String source=Files.readString(path);
                List<Node> nodes=new ArrayList<>();
                new TreeScanner<Void,Void>() {
                    @Override public Void scan(Tree tree,Void unused) {
                        if(tree!=null) {
                            int start=(int)positions.getStartPosition(unit,tree),end=(int)positions.getEndPosition(unit,tree);
                            if(start>=0&&end>=start) nodes.add(new Node(tree,start,end));
                        }
                        return super.scan(tree,unused);
                    }
                }.scan(unit,null);
                List<Edit> edits=new ArrayList<>(); String[] lines=source.split("\n",-1);
                for(Problem problem:problems.getOrDefault(root.resolve(root.toAbsolutePath().relativize(path)),List.of())) {
                    if (!problem.message.matches("incompatible types: (boolean|Boolean|byte|short|int|long|float|double|char) cannot be converted to (boolean|byte|short|int|long|float|double|char)")
                        && !problem.message.matches("incomparable types: (boolean and (byte|short|int|long)|(byte|short|int|long) and boolean)")) continue;
                    if(problem.line>lines.length||!lines[problem.line-1].equals(problem.source))
                        throw new IllegalStateException("Stale diagnostics for "+path+":"+problem.line+"; no changes written");
                    int offset=0;for(int i=0;i<problem.line-1;i++) offset+=lines[i].length()+1;offset+=problem.column;
                    final int at=offset;
                    List<Node> containing=nodes.stream().filter(n->n.start<=at&&n.end>at)
                        .sorted(Comparator.comparingInt(n->n.end-n.start)).toList();
                    if (problem.message.startsWith("incomparable types:")) {
                        for (Node node : containing) if (node.tree instanceof BinaryTree binary) {
                            Tree operand = problem.message.startsWith("incomparable types: boolean") ? binary.getLeftOperand() : binary.getRightOperand();
                            int start=(int)positions.getStartPosition(unit,operand),end=(int)positions.getEndPosition(unit,operand);
                            Edit edit=new Edit(start,end,"(("+source.substring(start,end)+") ? 1 : 0)");
                            if(edits.stream().noneMatch(e->edit.start<e.end&&e.start<edit.end))edits.add(edit);
                            break;
                        }
                        continue;
                    }
                    Matcher conversion=Pattern.compile("incompatible types: (boolean|Boolean|byte|short|int|long|float|double|char) cannot be converted to (boolean|byte|short|int|long|float|double|char)").matcher(problem.message);
                    if(!conversion.matches())continue;
                    String from=conversion.group(1),to=conversion.group(2);
                    boolean toBoolean=to.equals("boolean")&&NUMBERS.contains(from);
                    boolean fromBoolean=(from.equals("boolean")||from.equals("Boolean"))&&NUMBERS.contains(to);
                    if(!toBoolean&&!fromBoolean)continue;
                    Node expression=null;
                    for(Node node:containing) {
                        if(node.tree instanceof ExpressionTree&&!(node.tree instanceof LambdaExpressionTree)) {expression=node;break;}
                    }
                    if(expression==null)continue;
                    // Replace an illegal primitive cast as a whole, not just its operand.
                    for(Node node:containing) {
                        if(node.tree instanceof TypeCastTree cast&&cast.getType().toString().equals(to)) {expression=node;break;}
                        if(node.tree instanceof StatementTree)break;
                    }
                    String value=source.substring(expression.start,expression.end);
                    if(expression.tree instanceof TypeCastTree cast) value=source.substring(
                        (int)positions.getStartPosition(unit,cast.getExpression()),(int)positions.getEndPosition(unit,cast.getExpression()));
                    String replacement=toBoolean?"(("+value+") != 0)":"(("+value+") ? 1 : 0)";
                    if(fromBoolean&&!to.equals("int")) replacement="("+to+")"+replacement;
                    Edit edit=new Edit(expression.start,expression.end,replacement);
                    if(edits.stream().noneMatch(e->edit.start<e.end&&e.start<edit.end))edits.add(edit);
                }
                if(!edits.isEmpty()) {
                    edits.sort(Comparator.comparingInt(Edit::start).reversed());StringBuilder result=new StringBuilder(source);
                    for(Edit edit:edits)result.replace(edit.start,edit.end,edit.replacement);
                    rewritten.put(path,result.toString());count+=edits.size();
                    System.out.println(path+": "+edits.size()+" compiler-confirmed conversions");
                }
            }
            for(var d:diagnostics.getDiagnostics())if(d.getKind()==Diagnostic.Kind.ERROR)
                throw new IllegalStateException("Parse error; no changes written: "+d);
        }
        if(apply)for(var e:rewritten.entrySet())Files.writeString(e.getKey(),e.getValue());
        System.out.println((apply?"APPLIED ":"PROPOSED ")+count+" conversions in "+rewritten.size()+" files");
    }
}
