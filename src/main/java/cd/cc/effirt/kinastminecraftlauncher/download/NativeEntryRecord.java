package cd.cc.effirt.kinastminecraftlauncher.download;

import java.nio.file.Path;

public record NativeEntryRecord(Path jar, VersionJsonParser.Extract extract) {
}
