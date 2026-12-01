import org.objectweb.asm.*;
import org.objectweb.asm.commons.*;
import java.nio.file.*;
import java.util.*;
import java.util.jar.*;

/**
 * Analysis-only bytecode normalization before source recovery. This does not build
 * or package the client. Exact JVM descriptors disambiguate Java-illegal methods;
 * all method instructions, handles and invokedynamic bootstrap arguments are
 * remapped together by ASM. The output must never be used as a mod deliverable.
 */
public final class NormalizeReferenceSymbols {
    record Method(String owner, String name, String descriptor) { }
    record Info(String parent, List<String> interfaces, Map<String, Integer> methods) { }
    static final Map<String, Info> classes = new LinkedHashMap<>();
    static final Map<Method, String> methods = new LinkedHashMap<>();
    static final Map<String, String> types = new LinkedHashMap<>();

    static Method declaration(String owner, String name, String descriptor, Set<String> seen) {
        if (!seen.add(owner)) return null;
        Info info = classes.get(owner);
        if (info == null) return null;
        if (info.methods.containsKey(name + descriptor)) return new Method(owner, name, descriptor);
        if (info.parent != null) {
            Method found = declaration(info.parent, name, descriptor, seen);
            if (found != null) return found;
        }
        for (String parent : info.interfaces) {
            Method found = declaration(parent, name, descriptor, seen);
            if (found != null) return found;
        }
        return null;
    }

    static String suffix(String descriptor) {
        Type result = Type.getReturnType(descriptor);
        if (result.getSort() == Type.ARRAY) return "Array" + suffix("()" + result.getElementType().getDescriptor());
        String name = result.getClassName();
        return name.substring(name.lastIndexOf('.') + 1).replace('$', '_');
    }

    static String sourceOwner(String file, String owner) {
        String path = file.substring(file.indexOf("com/"), file.length() - 5);
        path = path.replace("com/blacklistclient/", "com/larpclient/").replace("com/blacklist/", "com/larp/");
        String outer = path.substring(path.lastIndexOf('/') + 1);
        if (owner.equals(outer)) return path;
        String prefix = path.substring(0, path.lastIndexOf('/') + 1);
        if (owner.startsWith(outer + ".")) return prefix + owner.replace('.', '$');
        // The inventory's method owner is a simple name for a nested class.
        for (String candidate : classes.keySet())
            if (candidate.startsWith(path + "$") && candidate.endsWith("$" + owner)) return candidate;
        throw new IllegalArgumentException("Cannot resolve " + file + ": " + owner);
    }

    public static void main(String[] args) throws Exception {
        Path input = Path.of(args[0]), output = Path.of(args[1]);
        Map<String, byte[]> content = new LinkedHashMap<>();
        try (JarFile jar = new JarFile(input.toFile())) {
            for (var entry : Collections.list(jar.entries())) {
                if (!entry.getName().endsWith(".class")) continue;
                byte[] bytes = jar.getInputStream(entry).readAllBytes();
                ClassReader reader = new ClassReader(bytes);
                Map<String, Integer> declared = new LinkedHashMap<>();
                reader.accept(new ClassVisitor(Opcodes.ASM9) {
                    @Override public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
                        declared.put(name + descriptor, access);
                        return null;
                    }
                }, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
                classes.put(reader.getClassName(), new Info(reader.getSuperName(), Arrays.asList(reader.getInterfaces()), declared));
                content.put(reader.getClassName(), bytes);
            }
        }
        Set<String> selected = new HashSet<>();
        for (String line : Files.readAllLines(Path.of(args[2]))) {
            String[] fields = line.split("\t");
            selected.add(sourceOwner(fields[0], fields[1]) + "." + fields[2].substring(0, fields[2].indexOf('(')));
        }
        for (var entry : classes.entrySet()) {
            Map<String, List<String>> groups = new LinkedHashMap<>();
            for (var method : entry.getValue().methods.entrySet()) {
                String key = method.getKey();
                if ((method.getValue() & (Opcodes.ACC_BRIDGE | Opcodes.ACC_SYNTHETIC)) != 0) continue;
                groups.computeIfAbsent(key.substring(0, key.indexOf(')') + 1), ignored -> new ArrayList<>()).add(key);
            }
            for (var group : groups.values()) {
                if (group.size() < 2) continue;
                for (String key : group) {
                    int opening = key.indexOf('(');
                    String name = key.substring(0, opening), descriptor = key.substring(opening);
                    if (selected.contains(entry.getKey() + "." + name))
                        methods.put(new Method(entry.getKey(), name, descriptor), name + "$as" + suffix(descriptor));
                }
            }
        }
        // Preserve overriding relationships, including calls typed as an ancestor.
        boolean changed;
        do {
            changed = false;
            for (var entry : classes.entrySet()) {
                for (var declared : entry.getValue().methods.entrySet()) {
                    if ((declared.getValue() & (Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC)) != 0) continue;
                    String key = declared.getKey();
                    int opening = key.indexOf('(');
                    Method child = new Method(entry.getKey(), key.substring(0, opening), key.substring(opening));
                    List<String> parents = new ArrayList<>(entry.getValue().interfaces);
                    if (entry.getValue().parent != null) parents.add(entry.getValue().parent);
                    for (String parentName : parents) {
                        Method parent = declaration(parentName, child.name, child.descriptor, new HashSet<>());
                        if (parent == null) continue;
                        String rename = methods.getOrDefault(child, methods.get(parent));
                        if (rename == null) continue;
                        if (methods.putIfAbsent(child, rename) == null) changed = true;
                        if (methods.putIfAbsent(parent, rename) == null) changed = true;
                    }
                }
            }
        } while (changed);
        for (String line : Files.readAllLines(Path.of(args[3]))) {
            String[] fields = line.split("\t");
            String original = sourceOwner(fields[0], fields[1]);
            int inner = original.lastIndexOf('$');
            types.put(original, original.substring(0, inner + 1) + "Type_" + original.substring(inner + 1));
        }
        Remapper remapper = new Remapper() {
            @Override public String map(String internalName) {
                if (types.containsKey(internalName)) return types.get(internalName);
                int inner = internalName.lastIndexOf('$');
                return inner < 0 ? internalName : map(internalName.substring(0, inner)) + internalName.substring(inner);
            }
            @Override public String mapMethodName(String owner, String name, String descriptor) {
                Method target = declaration(owner, name, descriptor, new HashSet<>());
                return target == null ? name : methods.getOrDefault(target, name);
            }
            @Override public String mapRecordComponentName(String owner, String name, String descriptor) { return name; }
        };
        Files.createDirectories(output.toAbsolutePath().getParent());
        try (JarOutputStream jar = new JarOutputStream(Files.newOutputStream(output))) {
            for (var entry : content.entrySet()) {
                ClassWriter writer = new ClassWriter(0);
                new ClassReader(entry.getValue()).accept(new ClassRemapper(writer, remapper), 0);
                jar.putNextEntry(new JarEntry(remapper.map(entry.getKey()) + ".class"));
                jar.write(writer.toByteArray());
                jar.closeEntry();
            }
        }
        List<String> report = new ArrayList<>();
        methods.forEach((method, name) -> report.add("METHOD\t" + method.owner + "\t" + method.name + method.descriptor + "\t" + name));
        types.forEach((original, name) -> report.add("TYPE\t" + original + "\t" + name));
        Files.write(Path.of(args[4]), report);
        System.out.println("Analysis only: " + methods.size() + " methods, " + types.size() + " nested types normalized");
    }
}
