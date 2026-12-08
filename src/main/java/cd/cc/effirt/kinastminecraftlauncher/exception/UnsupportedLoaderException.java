package cd.cc.effirt.kinastminecraftlauncher.exception;

import cd.cc.effirt.kinastminecraftlauncher.MinecraftLoaderEnum;

import java.io.IOException;

public class UnsupportedLoaderException extends IOException {

    private final MinecraftLoaderEnum mle;

    public UnsupportedLoaderException(MinecraftLoaderEnum mle) {
        super("Unsupported loader for direct version-JSON download: " + mle);
        this.mle = mle;
    }

    public MinecraftLoaderEnum loader() {
        return mle;
    }
}