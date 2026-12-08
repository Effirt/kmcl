package cd.cc.effirt.kinastminecraftlauncher;

import cd.cc.effirt.kinastminecraftlauncher.auth.AccountRecord;
import cd.cc.effirt.kinastminecraftlauncher.auth.AccountStorage;
import cd.cc.effirt.kinastminecraftlauncher.command.AuthCommand;
import cd.cc.effirt.kinastminecraftlauncher.command.InstanceCommand;
import cd.cc.effirt.kinastminecraftlauncher.command.NoteCommand;
import cd.cc.effirt.kinastminecraftlauncher.command.VersionCommand;
import cd.cc.effirt.kinastminecraftlauncher.instance.launch.LaunchInstance;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Parameters;

import java.io.IOException;
import java.util.concurrent.Callable;

@Command(name = "kmcl",
        mixinStandardHelpOptions = true,
        subcommands = {
                InstanceCommand.class,
                AuthCommand.class,
                VersionCommand.class,
                NoteCommand.class
        },
        versionProvider = VersionProvider.class
)
public class Main implements Callable<Integer> {

    @Parameters(index = "0", arity = "0..1", paramLabel = "<instanceName>",
            description = "Instance name to launch")
    String instanceName;

    static void main(String[] args) {
        CommandLine cl = new CommandLine(new Main());
        cl.setParameterExceptionHandler((e, _) -> {
            KmclLogHelper.error(e.getMessage());
            e.getCommandLine().usage(System.err);
            return ExitCode.USAGE.getCode();
        });
        System.exit(cl.execute(args));
    }

    @Override
    public Integer call() {
        if (instanceName == null) {
            CommandLine.usage(this, System.err);
            return ExitCode.USAGE.getCode();
        }
        try {
            AccountRecord acc = AccountStorage.getAccount();
            KmclLogHelper.info("Using account: {}", acc);
            int code = LaunchInstance.launch(instanceName, acc);
            KmclLogHelper.info("Minecraft exit code: {}", code);
            return code == 0 ? ExitCode.SUCCESSFUL.getCode() : ExitCode.FAILED.getCode();
        } catch (IllegalArgumentException e) {
            KmclLogHelper.error(e.getMessage());
            return ExitCode.FAILED.getCode();
        } catch (IOException e) {
            KmclLogHelper.error("Failed to launch instance '{}'", instanceName, e);
            return ExitCode.FAILED.getCode();
        }
    }
}