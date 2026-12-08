package cd.cc.effirt.kinastminecraftlauncher.command;

import cd.cc.effirt.kinastminecraftlauncher.ExitCode;
import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;
import cd.cc.effirt.kinastminecraftlauncher.MinecraftLoaderEnum;
import cd.cc.effirt.kinastminecraftlauncher.download.AssetInstaller;
import cd.cc.effirt.kinastminecraftlauncher.download.LoaderInstaller;
import cd.cc.effirt.kinastminecraftlauncher.download.VersionInstaller;
import cd.cc.effirt.kinastminecraftlauncher.download.VersionJsonParser;
import cd.cc.effirt.kinastminecraftlauncher.exception.UnsupportedLoaderException;
import cd.cc.effirt.kinastminecraftlauncher.exception.VersionNotFoundException;
import cd.cc.effirt.kinastminecraftlauncher.instance.InstanceList;
import cd.cc.effirt.kinastminecraftlauncher.instance.InstanceManager;
import cd.cc.effirt.kinastminecraftlauncher.instance.InstanceRegistry;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;
import picocli.CommandLine.Model.CommandSpec;

import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.Callable;

@Command(name = "instance", aliases = {"inst"}, description = "Minecraft instance management",
        subcommands = {
                InstanceCommand.List.class,
                InstanceCommand.Add.class,
                InstanceCommand.Rename.class,
                InstanceCommand.Del.class
        }
)
public class InstanceCommand implements Callable<Integer> {
    @Spec
    CommandSpec spec;

    @Override
    public Integer call() {
        spec.commandLine().usage(System.err);
        return ExitCode.USAGE.getCode();
    }

    // ==================== list ====================

    @Command(name = "list", description = "List installed instances")
    static class List implements Callable<Integer> {
        @Override
        public Integer call() {
            InstanceList.list();
            return ExitCode.SUCCESSFUL.getCode();
        }
    }

    // ==================== create ====================

    @Command(name = "add", description = "Add a new instance")
    static class Add implements Callable<Integer> {
        @Parameters(index = "0", paramLabel = "<instanceName>", description = "Instance name")
        String name;

        @Option(names = {"-v", "--version"}, required = true, paramLabel = "<mcVersion>",
                description = "Minecraft version")
        String mcVersion;

        @Option(names = {"-l", "--loader"}, defaultValue = "vanilla", paramLabel = "<loader>",
                description = "Loader")
        String loaderToken;

        @Option(names = {"-lv", "--loader-version"}, paramLabel = "<loaderVersion>",
                description = "Loader version")
        String loaderVersion;

        @Option(names = {"--retry"}, defaultValue = "5",
                description = "Retry attempts on download failure")
        int retry;

        @Option(names = {"--thread"}, defaultValue = "64",
                description = "Download thread")
        int thread;

        @Option(names = {"--force", "-f"},
                description = "Force add instance")
        boolean force;

        @Override
        public Integer call() {
            MinecraftLoaderEnum loader;
            try {
                loader = MinecraftLoaderEnum.fromToken(loaderToken);
            } catch (IllegalArgumentException e) {
                KmclLogHelper.error(e.getMessage());
                return ExitCode.USAGE.getCode();
            }
            try {
                if (InstanceRegistry.get(name) != null && !force) {
                    KmclLogHelper.error("Instance already exists: {}", name);
                    return ExitCode.FAILED.getCode();
                }

                KmclLogHelper.info("Adding instance '{}' (Minecraft {}, {})...",
                        name, mcVersion, loader.displayName());

                Path jsonFile = LoaderInstaller.install(loader, mcVersion, loaderVersion, name);

                if (LoaderInstaller.installsClientJar(loader)) {
                    VersionInstaller.installClient(name, jsonFile, retry);
                }
                VersionInstaller.installLibraries(name, jsonFile, retry, thread);
                AssetInstaller.install(VersionJsonParser.parse(jsonFile), retry, thread);

                KmclLogHelper.info("Successfully added instance '{}' (Minecraft {})", name, mcVersion);
                return ExitCode.FAILED.getCode();
            } catch (VersionNotFoundException | UnsupportedLoaderException e) {
                KmclLogHelper.error(e.getMessage());
                return ExitCode.USAGE.getCode();
            } catch (IOException e) {
                KmclLogHelper.error("Failed to add '{}'", name, e);
                return ExitCode.FAILED.getCode();
            }
        }
    }

    // ==================== rename ====================

    @Command(name = "ren", description = "Rename an instance")
    static class Rename implements Callable<Integer> {
        @Parameters(index = "0", paramLabel = "<instanceName>", description = "Current name")
        String oldName;

        @Parameters(index = "1", paramLabel = "<newInstanceName>", description = "New name")
        String newName;

        @Override
        public Integer call() {
            try {
                InstanceManager.rename(oldName, newName);
                return ExitCode.SUCCESSFUL.getCode();
            } catch (IOException e) {
                KmclLogHelper.error("Failed to rename: {}", e.getMessage());
                return ExitCode.FAILED.getCode();
            }
        }
    }

    // ==================== delete ====================

    @Command(name = "del", description = "Delete an instance")
    static class Del implements Callable<Integer> {
        @Parameters(index = "0", paramLabel = "<instanceName>", description = "Instance name")
        String name;

        @Option(names = {"--data", "-d"},
                description = "Delete instances data")
        boolean data;

        @Override
        public Integer call() {
            try {
                InstanceManager.delete(name, data);
                return ExitCode.SUCCESSFUL.getCode();
            } catch (IOException e) {
                KmclLogHelper.error("Failed to delete: {}", e.getMessage(), e);
                return ExitCode.FAILED.getCode();
            }
        }
    }
}