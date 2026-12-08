package cd.cc.effirt.kinastminecraftlauncher;

public enum ExitCode {
    SUCCESSFUL(0),
    USAGE(2),
    FAILED(3);

    private final int i;

    ExitCode(int i) {
        this.i = i;
    }

    public int getCode() {
        return i;
    }
}
