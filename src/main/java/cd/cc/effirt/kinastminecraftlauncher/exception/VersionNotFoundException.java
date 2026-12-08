package cd.cc.effirt.kinastminecraftlauncher.exception;

import java.io.IOException;

public class VersionNotFoundException extends IOException {

    private final String s;

    public VersionNotFoundException(String s) {
        super("Unknown Minecraft version: " + s);
        this.s = s;
    }

    public String version() {
        return s;
    }
}
