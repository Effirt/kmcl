package cd.cc.effirt.kinastminecraftlauncher;

import java.nio.file.Path;

public class KmclPath {
    private static final String S = System.getenv("KMCL_PATH");

    public static Path getKmclPath() {
        Path p;
        if (S == null) {
            p = Path.of(System.getProperty("user.home")).resolve(".kmcl").toAbsolutePath().normalize();
        } else {
            p = Path.of(S).resolve(".kmcl").toAbsolutePath().normalize();
        }
        KmclLogHelper.debug("Kmcl path in '{}'", p);
        return p;
    }
}
