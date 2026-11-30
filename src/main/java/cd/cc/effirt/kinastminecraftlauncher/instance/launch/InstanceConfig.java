package cd.cc.effirt.kinastminecraftlauncher.instance.launch;

import cd.cc.effirt.kinastminecraftlauncher.KmclPath;
import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class InstanceConfig {
    private static final Properties p = new Properties();

    public static void load(String instanceName) {
        load(KmclPath.getKmclPath().resolve("instances").resolve(instanceName));
    }

    public static void load(Path gameDir) {
        Path config = gameDir.resolve("kmcl.properties");
        if (Files.exists(config)) {
            try (BufferedReader br = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
                p.load(br);
            } catch (IOException e) {
                KmclLogHelper.error("Failed to read instance config", e);
            }
        } else {
            p.setProperty("java", "");
            p.setProperty("jvmArguments", "");
            p.setProperty("arguments", "");
            p.setProperty("minMemoryByte", "");
            p.setProperty("maxMemoryByte", "");
            p.setProperty("defaultJvmArguments", "true");
            p.setProperty("inheritIO", "true");
            p.setProperty("waitForMinecraft", "true");
            try {
                Files.createDirectories(gameDir);
                try (Writer w = Files.newBufferedWriter(config, StandardCharsets.UTF_8)) {
                    p.store(w, null);
                }
            } catch (IOException e) {
                KmclLogHelper.error("Failed to write instance config", e);
            }
        }
    }

    public static String getJava() {
        return p.getProperty("java", null);
    }

    public static String getJvmArguments() {
        return p.getProperty("jvmArguments", null);
    }

    public static String getArguments() {
        return p.getProperty("arguments", null);
    }

    public static String getMinMemoryByte() {
        return p.getProperty("minMemoryByte", null);
    }

    public static String getMaxMemoryByte() {
        return p.getProperty("maxMemoryByte", null);
    }

    public static boolean getInheritIO() {
        String s = p.getProperty("inheritIO");
        return switch (s) {
            case "true" -> true;
            case "false" -> false;
            default -> {
                KmclLogHelper.warn("Invalid value '{}'", s);
                yield true;
            }
        };
    }

    public static boolean getWaitForMinecraft() {
        String s = p.getProperty("waitForMinecraft");
        return switch (s) {
            case "true" -> true;
            case "false" -> false;
            default -> {
                KmclLogHelper.warn("Invalid value '{}'", s);
                yield true;
            }
        };
    }

    public static boolean getDefaultJvmArguments() {
        String s = p.getProperty("defaultJvmArguments");
        return switch (s) {
            case "true" -> true;
            case "false" -> false;
            default -> {
                KmclLogHelper.warn("Invalid value '{}'", s);
                yield true;
            }
        };
    }

}
