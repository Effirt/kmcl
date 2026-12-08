package cd.cc.effirt.kinastminecraftlauncher.util;

import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

public class FilesUtil {
    public static void deleteRecursively(Path p) throws IOException {
        try (Stream<Path> sp = Files.walk(p)) {
            sp.sorted(Comparator.reverseOrder()).forEach(p1 -> {
                try {
                    Files.deleteIfExists(p1);
                } catch (IOException e) {
                    KmclLogHelper.error("Failed to delete file", e);
                }
            });
        }
    }
}