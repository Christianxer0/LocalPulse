import java.nio.file.Files;
import java.nio.file.Path;

public final class NativeSensor {

    private static volatile boolean loaded = false;
    private static volatile boolean ready = false;
    private static String loadError = "";

    static {
        tryLoad();
    }

    private static String libName() {
        String os = System.getProperty("os.name", "").toLowerCase();
        if (os.contains("win")) return "sensor.dll";
        if (os.contains("mac")) return "libsensor.dylib";
        return "libsensor.so";
    }

    private static void tryLoad() {
        // 1) java.library.path
        try {
            System.loadLibrary("sensor");
            loaded = true;
            return;
        } catch (UnsatisfiedLinkError ignored) { }

        // 2) lib/native/<lib> relative to working directory
        try {
            Path p = Path.of(System.getProperty("user.dir", "."), "lib", "native", libName());
            if (Files.exists(p)) {
                System.load(p.toAbsolutePath().toString());
                loaded = true;
                return;
            }
            loadError = "Not found: " + p.toAbsolutePath();
        } catch (Throwable t) {
            loadError = t.toString();
        }
        loaded = false;
    }

    public static boolean isLoaded() { return loaded; }
    public static boolean isReady() { return ready; }
    public static String getLoadError() { return loadError; }

    public static synchronized boolean initIfNeeded() {
        if (!loaded) return false;
        if (ready) return true;
        try {
            int rc = nativeInit();
            ready = (rc == 0);
        } catch (Throwable t) {
            ready = false;
            loadError = t.toString();
        }
        return ready;
    }

    public static synchronized void shutdownIfNeeded() {
        if (!loaded || !ready) return;
        try { nativeShutdown(); } catch (Throwable ignored) { }
        ready = false;
    }

    public static native int nativeInit();
    public static native void nativeShutdown();
    public static native int nativeGetActiveWindow(ActiveWindow out);
    public static native long nativeGetIdleSeconds();
    public static native String nativeGetPlatformInfo();

    private NativeSensor() { }
}