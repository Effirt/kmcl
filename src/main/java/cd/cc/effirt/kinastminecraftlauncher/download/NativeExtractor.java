package cd.cc.effirt.kinastminecraftlauncher.download;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.zip.ZipFile;

public class NativeExtractor {
    public static void extract(Path p, Path p1, VersionJsonParser.Extract vjpe) throws IOException {
        var als = new ArrayList<String>();
        als.add("META-INF/");
        if (vjpe != null) als.addAll(vjpe.exclude());

        Files.createDirectories(p1);

        try (var zf = new ZipFile(p.toFile())) {
            var it = zf.entries();
            while (it.hasMoreElements()) {
                var eze = it.nextElement();
                if (eze.isDirectory()) continue;

                var s = eze.getName();
                if (als.stream().anyMatch(s::startsWith)) continue;

                int i = s.lastIndexOf('/');
                var s1 = i >= 0 ? s.substring(i + 1) : s;
                if (s1.isEmpty() || s1.equals(".") || s1.equals("..")) continue;

                var p2 = p1.resolve(s1).normalize();
                if (!p2.startsWith(p1)) continue;

                try (var is = zf.getInputStream(eze);
                     var os = Files.newOutputStream(p2)) {
                    is.transferTo(os);
                }
            }
        }
    }
}