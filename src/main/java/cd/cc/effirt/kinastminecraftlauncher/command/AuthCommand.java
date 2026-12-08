package cd.cc.effirt.kinastminecraftlauncher.command;

import cd.cc.effirt.kinastminecraftlauncher.ExitCode;
import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;
import cd.cc.effirt.kinastminecraftlauncher.auth.AccountRecord;
import cd.cc.effirt.kinastminecraftlauncher.auth.AccountStorage;
import cd.cc.effirt.kinastminecraftlauncher.auth.MicrosoftAuthManager;
import cd.cc.effirt.kinastminecraftlauncher.KmclPath;
import cd.cc.effirt.auroralib.Table;
import picocli.CommandLine.ArgGroup;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;
import picocli.CommandLine.Model.CommandSpec;

import java.util.concurrent.Callable;

@Command(name = "auth", description = "Auth management",
        subcommands = {
                AuthCommand.Add.class,
                AuthCommand.Del.class,
                AuthCommand.List.class,
                AuthCommand.Use.class
        })
public class AuthCommand implements Callable<Integer> {
    @Spec
    CommandSpec spec;

    @Override
    public Integer call() {
        spec.commandLine().usage(System.err);
        return ExitCode.USAGE.getCode();
    }

    @Command(name = "add", description = "Add an account")
    static class Add implements Callable<Integer> {
        @ArgGroup(multiplicity = "1")
        Target target;

        static class Target {
            @Option(names = {"-m", "--microsoft"}, description = "Microsoft account (device code flow)")
            boolean microsoft;

            @Parameters(index = "0", paramLabel = "<player>", description = "Offline player name")
            String player;
        }

        @Override
        public Integer call() {
            try {
                AccountStorage storage = new AccountStorage(KmclPath.getKmclPath().resolve("accounts"));

                AccountRecord acc = target.microsoft
                        ? MicrosoftAuthManager.login()
                        : AccountRecord.offline(target.player);
                KmclLogHelper.info("Adding {} account: {} ({})", acc.type(), acc.name(), acc.uuid());
                storage.save(acc);
                return ExitCode.SUCCESSFUL.getCode();
            } catch (Exception e) {
                KmclLogHelper.error("Failed to add account", e);
                return ExitCode.FAILED.getCode();
            }
        }
    }

    @Command(name = "del", description = "Delete an account")
    static class Del implements Callable<Integer> {
        @Parameters(index = "0", paramLabel = "<player>", description = "Player name")
        String player;

        @Override
        public Integer call() {
            try {
                AccountStorage storage = new AccountStorage(KmclPath.getKmclPath().resolve("accounts"));
                boolean wasCurrent = storage.getCurrent()
                        .map(n -> n.equals(player)).orElse(false);

                if (!storage.delete(player)) {
                    KmclLogHelper.error("No such account: {}", player);
                    return ExitCode.FAILED.getCode();
                }
                if (wasCurrent) {
                    storage.clearCurrent();
                    KmclLogHelper.info("Deleted account and cleared default: {}", player);
                } else {
                    KmclLogHelper.info("Deleted account: {}", player);
                }
                return ExitCode.SUCCESSFUL.getCode();
            } catch (Exception e) {
                KmclLogHelper.error("Failed to delete account", e);
                return ExitCode.FAILED.getCode();
            }
        }
    }

    @Command(name = "list", description = "List accounts")
    static class List implements Callable<Integer> {
        @Override
        public Integer call() {
            try {
                AccountStorage storage = new AccountStorage(KmclPath.getKmclPath().resolve("accounts"));
                var accounts = storage.list();
                if (accounts.isEmpty()) {
                    KmclLogHelper.info("No account");
                    return ExitCode.SUCCESSFUL.getCode();
                }
                var current = storage.getCurrent();
                Table table = new Table("#", "Name", "Type", "UUID");
                for (AccountRecord a : accounts) {
                    String marker = current.filter(n -> n.equals(a.name())).isPresent() ? ">" : ".";
                    table.row(marker, a.name(), a.type().toString(), a.uuid().toString());
                }
                IO.println(table.render());
                return ExitCode.SUCCESSFUL.getCode();
            } catch (Exception e) {
                KmclLogHelper.error("Failed to list accounts", e);
                return ExitCode.FAILED.getCode();
            }
        }
    }

    @Command(name = "use", description = "Set or show the default account")
    static class Use implements Callable<Integer> {
        @Parameters(index = "0", paramLabel = "<player>", arity = "0..1", description = "Account name")
        String player;

        @Override
        public Integer call() {
            try {
                AccountStorage storage = new AccountStorage(KmclPath.getKmclPath().resolve("accounts"));
                if (player == null) {
                    storage.getCurrent().ifPresentOrElse(
                            name -> KmclLogHelper.info("Current account: {}", name),
                            () -> KmclLogHelper.info("No account in use")
                    );
                    return ExitCode.SUCCESSFUL.getCode();
                }
                storage.setCurrent(player);
                KmclLogHelper.info("Now using account: {}", player);
                return ExitCode.SUCCESSFUL.getCode();
            } catch (Exception e) {
                KmclLogHelper.error("Failed to set current account", e);
                return ExitCode.FAILED.getCode();
            }
        }
    }
}