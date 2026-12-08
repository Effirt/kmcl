package cd.cc.effirt.kinastminecraftlauncher.instance;

import cd.cc.effirt.auroralib.Table;
import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;

import java.io.IOException;
import java.util.Map;

public class InstanceList {
    public static void list() {
        Map<String, InstanceInfoRecord> msiir;
        try {
            msiir = InstanceRegistry.loadAll();
        } catch (IOException e) {
            KmclLogHelper.error("Failed to read instances.json", e);
            return;
        }

        if (msiir.isEmpty()) {
            KmclLogHelper.info("No installed instance found");
            return;
        }

        Table t = new Table("#", "Name", "Minecraft", "Loader");
        int i = 0;
        for (var mesiir : msiir.entrySet().stream().sorted(Map.Entry.comparingByKey()).toList()) {
            t.row(String.valueOf(i), mesiir.getKey(),
                    mesiir.getValue().minecraftVersion(), formatLoader(mesiir.getValue()));
            i++;
        }
        IO.println(t.render());
    }

    private static String formatLoader(InstanceInfoRecord iir) {
        String s = iir.loader();
        if (s == null || s.isBlank() || s.equals("vanilla")) return "Vanilla";
        String s1 = iir.loaderVersion();
        String s2 = switch (s) {
            case "fabric" -> "Fabric";
            case "neoforge" -> "NeoForge";
            case "forge" -> "Forge";
            default -> s;
        };
        return s1 != null && !s1.isBlank() ? s2 + " " + s1 : s2;
    }
}