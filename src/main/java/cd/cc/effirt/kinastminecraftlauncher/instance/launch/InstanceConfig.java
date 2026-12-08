package cd.cc.effirt.kinastminecraftlauncher.instance.launch;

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

    public static void load(Path gameDir) {
        Path config = gameDir.resolve("kmcl.properties");
        if (Files.exists(config)) {
            try (BufferedReader br = Files.newBufferedReader(config, StandardCharsets.UTF_8)) {
                p.load(br);
            } catch (IOException e) {
                KmclLogHelper.error("Failed to read instance config", e);
            }
        } else {
            p.setProperty("javaExecutable", "");
            p.setProperty("jvmArguments", "");
            p.setProperty("arguments", "");
            p.setProperty("minMemoryBytes", "");
            p.setProperty("maxMemoryBytes", "");
            p.setProperty("defaultJvmArgumentsForVersionJson", "true");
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

    public static String getJavaExecutable() {
        return p.getProperty("javaExecutable", null);
    }

    public static String getJvmArguments() {
        return p.getProperty("jvmArguments", null);
    }

    public static String getArguments() {
        return p.getProperty("arguments", null);
    }

    public static String getMinMemoryBytes() {
        return p.getProperty("minMemoryBytes", null);
    }

    public static String getMaxMemoryBytes() {
        return p.getProperty("maxMemoryBytes", null);
    }

    public static boolean getInheritIO() {
        return getBoolean(p.getProperty("inheritIO"));
    }

    public static boolean getWaitForMinecraft() {
        return getBoolean(p.getProperty("waitForMinecraft"));
    }

    public static boolean getDefaultJvmArgumentsForVersionJson() {
        return getBoolean(p.getProperty("defaultJvmArgumentsForVersionJson"));
    }

    private static boolean getBoolean(String s) {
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
