package cd.cc.effirt.kinastminecraftlauncher.command;

import cd.cc.effirt.kinastminecraftlauncher.ExitCode;
import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;
import cd.cc.effirt.kinastminecraftlauncher.note.NoteRecord;
import cd.cc.effirt.kinastminecraftlauncher.note.NoteStorage;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;
import picocli.CommandLine.Parameters;
import picocli.CommandLine.Spec;
import picocli.CommandLine.Model.CommandSpec;

import java.io.IOException;
import java.util.concurrent.Callable;

@Command(name = "note", description = "Note management",
        subcommands = {
                NoteCommand.List.class,
                NoteCommand.Add.class,
                NoteCommand.Show.class,
                NoteCommand.Del.class
        })
public class NoteCommand implements Callable<Integer> {
    @Spec
    CommandSpec spec;

    @Override
    public Integer call() {
        spec.commandLine().usage(System.err);
        return ExitCode.USAGE.getCode();
    }

    // ==================== list ====================

    @Command(name = "list", description = "List all notes")
    static class List implements Callable<Integer> {
        @Override
        public Integer call() {
            NoteStorage.list();
            return ExitCode.SUCCESSFUL.getCode();
        }
    }

    // ==================== add ====================

    @Command(name = "add", description = "Add a note")
    static class Add implements Callable<Integer> {
        @Parameters(index = "0", paramLabel = "<Title>", description = "Note title")
        String title;

        @Parameters(index = "1", arity = "1..*", paramLabel = "<context>",
                description = "Note content")
        String[] context;

        @Option(names = {"-f", "--force"}, description = "Overwrite if the note already exists")
        boolean force;

        @Override
        public Integer call() {
            String content = String.join(" ", context);
            try {
                if (!force && NoteStorage.exists(title)) {
                    KmclLogHelper.error("Note already exists: {} (use --force to overwrite)", title);
                    return ExitCode.FAILED.getCode();
                }
                NoteStorage.write(title, content);
                KmclLogHelper.info("Saved note '{}'", title.trim());
                return ExitCode.SUCCESSFUL.getCode();
            } catch (IllegalArgumentException e) {
                KmclLogHelper.error(e.getMessage());
                return ExitCode.USAGE.getCode();
            } catch (IOException e) {
                KmclLogHelper.error("Failed to write note '{}'", title, e);
                return ExitCode.FAILED.getCode();
            }
        }
    }

    // ==================== show ====================

    @Command(name = "show", description = "Show a note")
    static class Show implements Callable<Integer> {
        @Parameters(index = "0", paramLabel = "<Title>", description = "Note title")
        String title;

        @Override
        public Integer call() {
            try {
                if (!NoteStorage.exists(title)) {
                    KmclLogHelper.error("Note not found: {}", title);
                    return ExitCode.FAILED.getCode();
                }
                NoteRecord note = NoteStorage.load(title);
                IO.println(note.context().stripTrailing());
                return ExitCode.SUCCESSFUL.getCode();
            } catch (IllegalArgumentException e) {
                KmclLogHelper.error(e.getMessage());
                return ExitCode.USAGE.getCode();
            } catch (IOException e) {
                KmclLogHelper.error("Failed to read note '{}'", title, e);
                return ExitCode.FAILED.getCode();
            }
        }
    }

    // ==================== del ====================

    @Command(name = "del", description = "Delete a note")
    static class Del implements Callable<Integer> {
        @Parameters(index = "0", paramLabel = "<Title>", description = "Note title")
        String title;

        @Override
        public Integer call() {
            try {
                if (!NoteStorage.delete(title)) {
                    KmclLogHelper.error("Note not found: {}", title);
                    return ExitCode.FAILED.getCode();
                }
                KmclLogHelper.info("Deleted note '{}'", title.trim());
                return ExitCode.SUCCESSFUL.getCode();
            } catch (IllegalArgumentException e) {
                KmclLogHelper.error(e.getMessage());
                return ExitCode.USAGE.getCode();
            } catch (IOException e) {
                KmclLogHelper.error("Failed to delete note '{}'", title, e);
                return ExitCode.FAILED.getCode();
            }
        }
    }
}
