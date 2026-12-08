package cd.cc.effirt.kinastminecraftlauncher;

import cd.cc.effirt.auroralib.log.Log;
import cd.cc.effirt.auroralib.log.Logger;

public class KmclLogHelper {
    private static final Logger L = Log.getLogger("kmcl");

    public static void info(String s) {
        L.info(s);
    }
    
    public static void info(String s, Object... o) {
        L.info(s, o);
    }
    
    public static void warn(String s) {
        L.warn(s);
    }
    
    public static void warn(String s, Object... o) {
        L.warn(s, o);
    }
    
    public static void error(String s) {
        L.error(s);
    }
    
    public static void error(String s, Object... o) {
        L.error(s, o);
    }
    
    public static void debug(String s) {
        L.debug(s);
    }
    
    public static void debug(String s, Object... o) {
        L.debug(s, o);
    }
}