import java.io.*;
import java.nio.file.*;
import java.util.jar.*;
import java.util.*;

public class JarBuilder {
    public static void main(String[] args) throws Exception {
        if (args.length < 3) {
            System.err.println("Usage: JarBuilder <outputJar> <baseDir> <mainClass>");
            System.exit(2);
        }
        Path jarPath = Paths.get(args[0]).toAbsolutePath();
        Path baseDir = Paths.get(args[1]).toAbsolutePath();
        String mainClass = args[2];

        if (!Files.isDirectory(baseDir)) {
            throw new IllegalArgumentException("Base dir not found: " + baseDir);
        }
        Files.createDirectories(jarPath.getParent());

        Manifest manifest = new Manifest();
        Attributes attrs = manifest.getMainAttributes();
        attrs.put(Attributes.Name.MANIFEST_VERSION, "1.0");
        attrs.put(Attributes.Name.MAIN_CLASS, mainClass);

        try (JarOutputStream jos = new JarOutputStream(Files.newOutputStream(jarPath), manifest)) {
            // Walk files
            Files.walk(baseDir).forEach(p -> {
                try {
                    if (Files.isDirectory(p)) return;
                    Path rel = baseDir.relativize(p);
                    String entryName = rel.toString().replace('\\', '/');
                    // Skip existing manifest if any
                    if (entryName.equalsIgnoreCase("META-INF/MANIFEST.MF")) return;
                    JarEntry entry = new JarEntry(entryName);
                    entry.setTime(Files.getLastModifiedTime(p).toMillis());
                    jos.putNextEntry(entry);
                    Files.copy(p, jos);
                    jos.closeEntry();
                } catch (IOException e) {
                    throw new UncheckedIOException(e);
                }
            });
        }
        System.out.println("Created JAR: " + jarPath);
    }
}