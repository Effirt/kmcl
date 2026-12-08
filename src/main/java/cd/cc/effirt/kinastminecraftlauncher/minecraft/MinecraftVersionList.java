package cd.cc.effirt.kinastminecraftlauncher.minecraft;

import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;
import cd.cc.effirt.kinastminecraftlauncher.download.VersionManifest;
import cd.cc.effirt.auroralib.Table;

import java.util.Set;

public class MinecraftVersionList {
    public static void print(String[][] s) {
        if (s == null) {
            KmclLogHelper.error("Failed to fetch version manifest from Mojang");
            return;
        }
        if (s.length == 0) {
            KmclLogHelper.error("Version manifest contained no matching entries");
            return;
        }

        Table t = new Table("ID", "Type", "Release Time");
        for (String[] s1 : s) {
            t.row(
                    s1[VersionManifest.ID],
                    s1[VersionManifest.TYPE],
                    s1[VersionManifest.RELEASE_TIME]
            );
        }
        IO.println(t.render());
    }

    public static void printByTypes(Set<String> ss) {
        print(VersionManifest.getAllTyped(ss));
    }

    public static void printLatestByTypes(Set<String> ss) {
        print(VersionManifest.getLatestTyped(ss));
    }
}