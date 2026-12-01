import com.sun.source.tree.*;
import com.sun.source.util.*;
import javax.lang.model.element.*;
import javax.tools.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

/** Symbol-resolved top-level type renaming. Never guesses whether a field is a type. */
public final class RenameSourceTypes {
    record Edit(int start, int end, String before, String after) { }
    static final Map<String, String> names = new LinkedHashMap<>();
    static final Map<Path, TreeMap<Integer, Edit>> edits = new LinkedHashMap<>();
    static final Base64.Encoder BASE64 = Base64.getEncoder();
    static Trees trees;
    static SourcePositions positions;
    static String replacement(Element element) {
        return element instanceof TypeElement type ? names.get(type.getQualifiedName().toString()) : null;
    }
    static String simple(String name) { return name.substring(name.lastIndexOf('.') + 1); }
    static void add(Path file, String source, long start, long end, String after) {
        if (start < 0 || end < start || end > source.length()) throw new IllegalStateException("Invalid source range " + file);
        String before = source.substring((int)start, (int)end);
        if (before.equals(after)) return;
        Edit edit = new Edit((int)start, (int)end, before, after);
        Edit prior = edits.computeIfAbsent(file, key -> new TreeMap<>()).putIfAbsent(edit.start, edit);
        if (prior != null && !prior.equals(edit)) throw new IllegalStateException("Conflicting edits " + file + ":" + start);
    }
    static void declaration(CompilationUnitTree unit, Path file, String source, Tree node, String old, String after, boolean constructor) {
        int start = (int)positions.getStartPosition(unit, node);
        int end = (int)positions.getEndPosition(unit, node);
        Pattern pattern = Pattern.compile(constructor ? "\\b" + Pattern.quote(old) + "\\s*\\("
                : "\\b(?:class|interface|enum|record)\\s+(" + Pattern.quote(old) + ")\\b");
        Matcher matcher = pattern.matcher(source.substring(start, end));
        if (!matcher.find()) throw new IllegalStateException("Cannot find declaration " + old + " in " + file);
        int offset = constructor ? matcher.start() : matcher.start(1);
        add(file, source, start + offset, start + offset + old.length(), after);
    }
    static String literal(String value) {
        if (!value.contains("com.blacklist")) return value;
        String result = value;
        for (var entry : names.entrySet()) {
            String old = entry.getKey(), after = entry.getValue();
            for (String[] pair : new String[][]{{old, after}, {old.replace('.', '/'), after.replace('.', '/')}}) {
                // Exact type names, binary nested classes and JVM descriptors only.
                result = result.replaceAll("(?<![A-Za-z0-9_$])" + Pattern.quote(pair[0]) + "(?=$|[.$;/])", Matcher.quoteReplacement(pair[1]));
                result = result.replace("L" + pair[0] + ";", "L" + pair[1] + ";");
            }
        }
        return result;
    }
    public static void main(String[] args) throws Exception {
        Path root = Path.of(args[0]).toAbsolutePath().normalize();
        Path mapping = Path.of(args[1]);
        for (String line : Files.readAllLines(mapping)) {
            String[] fields = line.split("\t");
            if (!fields[0].equals(fields[1])) names.put(fields[0], fields[1]);
        }
        List<Path> files = new ArrayList<>();
        try (var stream = Files.walk(root.resolve("src/main/java"))) { stream.filter(p -> p.toString().endsWith(".java")).sorted().forEach(files::add); }
        try (var stream = Files.walk(root.resolve("tests/java"))) { stream.filter(p -> p.toString().endsWith(".java")).sorted().forEach(files::add); }
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        DiagnosticCollector<JavaFileObject> diagnostics = new DiagnosticCollector<>();
        try (StandardJavaFileManager manager = compiler.getStandardFileManager(diagnostics, null, StandardCharsets.UTF_8)) {
            String classpath = String.join(System.getProperty("path.separator"), Files.readAllLines(root.resolve("target/compile-classpath.txt")));
            JavacTask task = (JavacTask)compiler.getTask(null, manager, diagnostics,
                    List.of("--release", "21", "-proc:none", "-encoding", "UTF-8", "-cp", classpath), null,
                    manager.getJavaFileObjectsFromPaths(files));
            List<CompilationUnitTree> units = new ArrayList<>();
            task.parse().forEach(units::add);
            task.analyze();
            var errors = diagnostics.getDiagnostics().stream().filter(d -> d.getKind() == Diagnostic.Kind.ERROR).toList();
            if (!errors.isEmpty()) throw new IllegalStateException("Refusing rename with attribution errors: " + errors);
            trees = Trees.instance(task);
            positions = trees.getSourcePositions();
            for (CompilationUnitTree unit : units) {
                Path file = Path.of(unit.getSourceFile().toUri()).toAbsolutePath().normalize();
                String source = Files.readString(file);
                new TreePathScanner<Void, Void>() {
                    @Override public Void visitIdentifier(IdentifierTree node, Void unused) {
                        String after = replacement(trees.getElement(getCurrentPath()));
                        if (after != null) {
                            long start = positions.getStartPosition(unit, node), end = positions.getEndPosition(unit, node);
                            if (start >= 0 && end >= start && end <= source.length()
                                    && source.substring((int)start, (int)end).equals(node.getName().toString()))
                                add(file, source, start, end, simple(after));
                        }
                        return super.visitIdentifier(node, unused);
                    }
                    @Override public Void visitMemberSelect(MemberSelectTree node, Void unused) {
                        String after = replacement(trees.getElement(getCurrentPath()));
                        if (after != null) {
                            long end = positions.getEndPosition(unit, node);
                            long start = end - node.getIdentifier().length();
                            // Attribution synthesizes qualified inferred types for
                            // var/lambda locals; those nodes have no source token.
                            if (start >= 0 && end <= source.length()
                                    && source.substring((int)start, (int)end).equals(node.getIdentifier().toString()))
                                add(file, source, start, end, simple(after));
                        }
                        return super.visitMemberSelect(node, unused);
                    }
                    @Override public Void visitClass(ClassTree node, Void unused) {
                        String after = replacement(trees.getElement(getCurrentPath()));
                        if (after != null) declaration(unit, file, source, node, node.getSimpleName().toString(), simple(after), false);
                        return super.visitClass(node, unused);
                    }
                    @Override public Void visitMethod(MethodTree node, Void unused) {
                        Element element = trees.getElement(getCurrentPath());
                        if (element != null && element.getKind() == ElementKind.CONSTRUCTOR) {
                            String after = replacement(element.getEnclosingElement());
                            if (after != null && positions.getStartPosition(unit, node) >= 0 && positions.getEndPosition(unit, node) >= 0)
                                declaration(unit, file, source, node, element.getEnclosingElement().getSimpleName().toString(), simple(after), true);
                        }
                        return super.visitMethod(node, unused);
                    }
                    @Override public Void visitLiteral(LiteralTree node, Void unused) {
                        if (node.getValue() instanceof String value) {
                            String after = literal(value);
                            if (!value.equals(after)) {
                                long start = positions.getStartPosition(unit, node), end = positions.getEndPosition(unit, node);
                                String raw = source.substring((int)start, (int)end);
                                String updated = raw.equals("\"" + value + "\"") ? "\"" + after + "\"" : literal(raw);
                                if (raw.equals(updated)) throw new IllegalStateException("Escaped class literal needs review: " + file);
                                add(file, source, start, end, updated);
                            }
                        }
                        return super.visitLiteral(node, unused);
                    }
                }.scan(unit, null);
            }
        }
        List<String> replay = new ArrayList<>();
        int count = 0;
        for (var entry : edits.entrySet()) {
            Path file = entry.getKey();
            String source = Files.readString(file);
            int next = source.length();
            StringBuilder result = new StringBuilder(source);
            for (Edit edit : entry.getValue().descendingMap().values()) {
                if (edit.end > next) throw new IllegalStateException("Overlapping edits " + file);
                result.replace(edit.start, edit.end, edit.after);
                next = edit.start;
                // Java offsets are UTF-16; replay records codepoint-independent UTF-8 prefix offsets.
                int start = source.substring(0, edit.start).getBytes(StandardCharsets.UTF_8).length;
                int end = start + edit.before.getBytes(StandardCharsets.UTF_8).length;
                replay.add(root.relativize(file) + "\t" + start + "\t" + end + "\t" + BASE64.encodeToString(edit.before.getBytes(StandardCharsets.UTF_8)) + "\t" + BASE64.encodeToString(edit.after.getBytes(StandardCharsets.UTF_8)));
                count++;
            }
            Files.writeString(file, result);
        }
        Files.write(root.resolve("recovery/type-name-edits.tsv"), replay);
        for (var entry : names.entrySet()) {
            Path before = root.resolve("src/main/java/" + entry.getKey().replace('.', '/') + ".java");
            Path after = root.resolve("src/main/java/" + entry.getValue().replace('.', '/') + ".java");
            if (Files.exists(after)) throw new IllegalStateException("Name collision " + after);
            Files.move(before, after);
        }
        System.out.println("Renamed " + names.size() + " top-level types with " + count + " resolved source edits; fields and methods are untouched.");
    }
}
