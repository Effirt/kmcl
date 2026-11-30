package cd.cc.effirt.kinastminecraftlauncher;

import cd.cc.effirt.auroralib.log.Log;
import cd.cc.effirt.auroralib.log.Logger;

public class KmclLogHelper {
    private static final Logger LOGGER = Log.getLogger("kmcl");
    
    public static void info(String message) {
        LOGGER.info(message);
    }
    
    public static void info(String format, Object... args) {
        LOGGER.info(format, args);
    }
    
    public static void warn(String message) {
        LOGGER.warn(message);
    }
    
    public static void warn(String format, Object... args) {
        LOGGER.warn(format, args);
    }
    
    public static void error(String message) {
        LOGGER.error(message);
    }
    
    public static void error(String format, Object... args) {
        LOGGER.error(format, args);
    }
    
    public static void debug(String message) {
        LOGGER.debug(message);
    }
    
    public static void debug(String format, Object... args) {
        LOGGER.debug(format, args);
    }
}