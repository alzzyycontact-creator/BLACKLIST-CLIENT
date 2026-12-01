import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.lang.model.element.*;
import javax.lang.model.type.*;
import javax.lang.model.util.*;
import javax.tools.*;
import java.nio.file.*;
import java.util.*;

/** Analysis only: infer erased local collection arguments from attributed source usages.
 * Writes proposals under a separate output directory; never edits build inputs.
 */
public final class RecoverGenericLocals {
    record Edit(int start,int end,String replacement) { }
    static final Set<String> LISTS=Set.of("List","ArrayList","LinkedList","Collection","Set","HashSet","LinkedHashSet","TreeSet","Deque","ArrayDeque","Queue","PriorityQueue","Iterable");
    static final Set<String> MAPS=Set.of("Map","HashMap","LinkedHashMap","TreeMap","ConcurrentHashMap","NavigableMap","SortedMap");
    static final class Local {
        VariableTree tree; TreePath path; String raw; int arity; List<TypeMirror> arguments; int priority;
        Local(VariableTree tree,TreePath path,String raw,int arity){this.tree=tree;this.path=path;this.raw=raw;this.arity=arity;}
    }
    static boolean usable(TypeMirror t) {
        if(t instanceof DeclaredType d && d.getTypeArguments().stream().anyMatch(a -> !usable(a))) return false;
        return t!=null&&t.getKind()!=TypeKind.ERROR&&t.getKind()!=TypeKind.NULL&&t.getKind()!=TypeKind.NONE
            &&t.getKind()!=TypeKind.TYPEVAR&&t.getKind()!=TypeKind.WILDCARD
            &&t.getKind()!=TypeKind.VOID&&!t.toString().contains("capture#")&&!t.toString().contains("<anonymous")
            &&!t.toString().equals("java.lang.Object")&&!t.toString().contains("?");
    }
    public static void main(String[] args)throws Exception {
        Path root=Path.of(args[0]).toAbsolutePath(),output=Path.of(args[2]).toAbsolutePath();
        List<Path> files;try(var paths=Files.walk(root)){files=paths.filter(p->p.toString().endsWith(".java")).sorted().toList();}
        var compiler=ToolProvider.getSystemJavaCompiler();var diagnostics=new DiagnosticCollector<JavaFileObject>();
        try(var manager=compiler.getStandardFileManager(diagnostics,Locale.ROOT,null)) {
            var task=(JavacTask)compiler.getTask(null,manager,diagnostics,List.of("--release","21","-proc:none","-Xmaxerrs","20000","-classpath",args[1]),null,
                manager.getJavaFileObjectsFromPaths(files));
            List<CompilationUnitTree> units=new ArrayList<>();task.parse().forEach(units::add);
            try{task.analyze();}catch(RuntimeException e){System.err.println("Attribution incomplete: "+e);}
            Trees trees=Trees.instance(task);Types types=task.getTypes();var positions=trees.getSourcePositions();
            Map<Element,Local> locals=new LinkedHashMap<>();
            for(var unit:units)new TreePathScanner<Void,Void>() {
                @Override public Void visitVariable(VariableTree tree,Void unused) {
                    Element element=trees.getElement(getCurrentPath());
                    if(element!=null&&element.getKind()==ElementKind.LOCAL_VARIABLE&&tree.getInitializer()!=null) {
                        String raw=tree.getType().toString();String simple=raw.substring(raw.lastIndexOf('.')+1);
                        int arity=LISTS.contains(simple)?1:MAPS.contains(simple)?2:0;
                        if(arity>0)locals.put(element,new Local(tree,getCurrentPath(),raw,arity));
                    }
                    return super.visitVariable(tree,unused);
                }
            }.scan(unit,null);
            class Infer extends TreePathScanner<Void,Void> {
                TypeMirror type(Tree tree){return trees.getTypeMirror(TreePath.getPath(getCurrentPath().getCompilationUnit(),tree));}
                Element element(Tree tree){return trees.getElement(TreePath.getPath(getCurrentPath().getCompilationUnit(),tree));}
                TypeMirror box(TypeMirror t){return t!=null&&t.getKind().isPrimitive()?types.boxedClass((PrimitiveType)t).asType():t;}
                void constrain(Local local,List<? extends TypeMirror> arguments,int priority) {
                    if(local==null||arguments.size()!=local.arity||arguments.stream().anyMatch(t->!usable(t)))return;
                    List<TypeMirror> boxed=arguments.stream().map(this::box).toList();
                    if(local.arguments==null||priority>local.priority){local.arguments=boxed;local.priority=priority;return;}
                    if(priority<local.priority)return;
                    List<TypeMirror> combined=new ArrayList<>();
                    for(int i=0;i<boxed.size();i++) {
                        TypeMirror a=local.arguments.get(i),b=boxed.get(i);
                        if(types.isAssignable(b,a))combined.add(a);
                        else if(types.isAssignable(a,b))combined.add(b);
                        else return; // Conflicting observations: keep a previous stronger constraint; never invent a cast.
                    }
                    local.arguments=combined;
                }
                void fromType(Local local,TypeMirror t,int priority) {
                    if(t instanceof DeclaredType d)constrain(local,d.getTypeArguments(),priority);
                }
                @Override public Void visitVariable(VariableTree tree,Void unused) {
                    Local local=locals.get(element(tree));
                    if(local!=null)fromType(local,type(tree.getInitializer()),3);
                    else if(tree.getInitializer()!=null) {
                        Local source=locals.get(element(tree.getInitializer()));
                        if(source!=null)fromType(source,type(tree.getType()),4);
                    }
                    return super.visitVariable(tree,unused);
                }
                @Override public Void visitReturn(ReturnTree tree,Void unused) {
                    if(tree.getExpression()!=null) {
                        Local local=locals.get(element(tree.getExpression()));
                        if(local!=null)for(TreePath p=getCurrentPath();p!=null;p=p.getParentPath())if(p.getLeaf() instanceof MethodTree method) {
                            if(method.getReturnType()!=null)fromType(local,type(method.getReturnType()),5);break;
                        }
                    }
                    return super.visitReturn(tree,unused);
                }
                @Override public Void visitEnhancedForLoop(EnhancedForLoopTree tree,Void unused) {
                    Local local=locals.get(element(tree.getExpression()));
                    if(local!=null&&local.arity==1)constrain(local,List.of(type(tree.getVariable().getType())),4);
                    return super.visitEnhancedForLoop(tree,unused);
                }
                @Override public Void visitMethodInvocation(MethodInvocationTree tree,Void unused) {
                    if(tree.getMethodSelect() instanceof MemberSelectTree select) {
                        Local local=locals.get(element(select.getExpression()));String name=select.getIdentifier().toString();
                        var arguments=tree.getArguments();
                        if(local!=null&&local.arity==1&&Set.of("add","offer","push","addFirst","addLast").contains(name)&&arguments.size()==1)
                            constrain(local,List.of(type(arguments.get(0))),2);
                        if(local!=null&&local.arity==2&&Set.of("put","putIfAbsent","merge").contains(name)&&arguments.size()>=2)
                            constrain(local,List.of(type(arguments.get(0)),type(arguments.get(1))),2);
                        // A typed callee supplies stronger generic parameter information.
                        Element called=element(select);
                        if(called instanceof ExecutableElement method)for(int i=0;i<Math.min(arguments.size(),method.getParameters().size());i++) {
                            Local source=locals.get(element(arguments.get(i)));
                            if(source!=null)fromType(source,method.getParameters().get(i).asType(),4);
                        }
                    }
                    return super.visitMethodInvocation(tree,unused);
                }
            }
            for(var unit:units)new Infer().scan(unit,null);
            int total=0;
            for(var unit:units) {
                Path path=Path.of(unit.getSourceFile().toUri());String source=Files.readString(path);List<Edit> edits=new ArrayList<>();
                for(Local local:locals.values())if(local.arguments!=null&&local.path.getCompilationUnit()==unit) {
                    String suffix="<"+String.join(", ",local.arguments.stream().map(Object::toString).toList())+">";
                    Tree type=local.tree.getType();int start=(int)positions.getStartPosition(unit,type),end=(int)positions.getEndPosition(unit,type);
                    if(start<0||end<start)continue;
                    edits.add(new Edit(start,end,local.raw+suffix));
                    if(local.tree.getInitializer() instanceof NewClassTree init && init.getIdentifier() instanceof IdentifierTree id) {
                        int location=(int)positions.getEndPosition(unit,id);edits.add(new Edit(location,location,"<>"));
                    }
                    total++;System.out.println(path.getFileName()+": "+local.tree.getName()+" -> "+local.raw+suffix);
                }
                if(!edits.isEmpty()) {
                    edits.sort(Comparator.comparingInt(Edit::start).reversed());StringBuilder result=new StringBuilder(source);
                    for(Edit edit:edits)result.replace(edit.start,edit.end,edit.replacement);
                    Path destination=output.resolve(root.relativize(path));Files.createDirectories(destination.getParent());Files.writeString(destination,result.toString());
                }
            }
            System.out.println("Proposed "+total+" typed collection locals. Compile proposals before accepting them.");
        }
    }
}
