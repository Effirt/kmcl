package cd.cc.effirt.kinastminecraftlauncher.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class JavaFinder {
    public static String javaExeName() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win")
                ? "java.exe" : "java";
    }

    public static Path findAny() throws IOException {
        String s = javaExeName();

        String s1 = System.getenv("JAVA_HOME");
        if (s1 != null && !s1.isBlank()) {
            Path p = Path.of(s1, "bin", s);
            if (Files.isRegularFile(p)) return p;
        }

        String s2 = System.getenv("PATH");
        if (s2 != null) {
            for (String s3 : s2.split(File.pathSeparator)) {
                if (s3.isBlank()) continue;
                Path p = Path.of(s3, s);
                if (Files.isRegularFile(p)) return p;
            }
        }

        String s4 = System.getProperty("java.home");
        if (s4 != null && !s4.isBlank()) {
            Path p = Path.of(s4, "bin", s);
            if (Files.isRegularFile(p)) return p;
        }

        throw new IOException("No 'java' executable found");
    }
}