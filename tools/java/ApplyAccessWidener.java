import java.nio.file.*;
import java.util.zip.*;
import net.fabricmc.accesswidener.AccessWidener;
import net.fabricmc.accesswidener.AccessWidenerReader;
import net.fabricmc.accesswidener.AccessWidenerClassVisitor;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;

/** Apply the exact runtime AW to the intermediary compile classpath, not the distributed game. */
public final class ApplyAccessWidener {
   public static void main(String[] args) throws Exception {
      AccessWidener widener = new AccessWidener();
      for (int i = 2; i < args.length; i++) {
         new AccessWidenerReader(widener).read(Files.readAllBytes(Path.of(args[i])), "intermediary");
      }
      try (ZipFile input = new ZipFile(args[0]); ZipOutputStream output = new ZipOutputStream(Files.newOutputStream(Path.of(args[1])))) {
         var entries = input.entries();
         while (entries.hasMoreElements()) {
            var entry = entries.nextElement();
            if (entry.isDirectory() || entry.getName().startsWith("META-INF/")) continue;
            byte[] bytes;
            try (var stream = input.getInputStream(entry)) { bytes = stream.readAllBytes(); }
            if (entry.getName().endsWith(".class")) {
               ClassReader reader = new ClassReader(bytes);
               ClassWriter writer = new ClassWriter(0);
               reader.accept(AccessWidenerClassVisitor.createClassVisitor(Opcodes.ASM9, writer, widener), 0);
               bytes = writer.toByteArray();
            }
            ZipEntry destination = new ZipEntry(entry.getName());
            destination.setTime(0);
            output.putNextEntry(destination);
            output.write(bytes);
            output.closeEntry();
         }
      }
   }
}
