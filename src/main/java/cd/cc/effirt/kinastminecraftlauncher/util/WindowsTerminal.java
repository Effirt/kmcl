package cd.cc.effirt.kinastminecraftlauncher.util;

import cd.cc.effirt.kinastminecraftlauncher.KmclLogHelper;

import java.lang.foreign.*;
import java.lang.invoke.MethodHandle;

public class WindowsTerminal {
    private static final String S = "kernel32.dll";
    private static final int I = codePage();

    private static int codePage() {
        try (Arena a = Arena.ofConfined()) {
            Linker l = Linker.nativeLinker();
            SymbolLookup sl = SymbolLookup.libraryLookup(S, a);
            FunctionDescriptor fd = FunctionDescriptor.of(ValueLayout.JAVA_INT);
            MethodHandle mh = l.downcallHandle(sl.findOrThrow("GetConsoleOutputCP"), fd);
            return (int) mh.invoke();
        } catch (Throwable t) {
            KmclLogHelper.debug("Failed to windows terminal", t);
            return 0;
        }
    }

    public static int getCodePage() {
        return I;
    }
}
