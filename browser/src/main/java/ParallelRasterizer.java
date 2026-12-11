/**
 * Keeps the shared software renderer on the browser's JavaScript execution thread.
 *
 * @author lare96
 */
public final class ParallelRasterizer {

    public static final int DEFAULT_THREAD_COUNT = 1;
    public static final int MIN_PARALLEL_PIXELS = 900 * 600;
    static final int MAX_THREADS = 16;
    /**
     * Largest world supersampling factor the browser draws. It rasterizes on one thread, so higher factors are too slow.
     */
    static final int MAX_SUPERSAMPLE_FACTOR = 2;
    static final int CLIPPED = 8;
    static final int JAGGED = 16;
    static final int LOW_MEMORY = 32;
    static final int OPAQUE_TEXTURE = 64;

    private ParallelRasterizer() {
    }

    public static void setThreadCount(int threads) {
        if (threads < 0 || threads > MAX_THREADS) throw new IllegalArgumentException("Invalid raster thread count");
    }

    public static int getThreadCount() {
        return 1;
    }

    static int autoThreadCount() {
        return 1;
    }

    public static boolean isActive() {
        return false;
    }

    public static void begin(boolean allowParallel, int[] pixels, int width, int height) {
    }

    static void begin(boolean allowParallel, int[] pixels, int width, int height, boolean force) {
    }

    public static void end() {
    }

    public static void flushBeforeTextureChange() {
    }

    interface RowTask {
        void run(int startRow, int endRow);
    }

    static void forEachRowRange(int rows, RowTask task) {
        task.run(0, rows);
    }

    public static void shutdown() {
    }

    static boolean recordGouraudTriangle(int[] pixels, int yA, int yB, int yC, int xA, int xB, int xC,
                                         int cA, int cB, int cC) {
        return false;
    }

    static boolean recordFlatTriangle(int[] pixels, int yA, int yB, int yC, int xA, int xB, int xC, int color) {
        return false;
    }

    static boolean recordTextureTriangle(int[] pixels, int[] texels, int yA, int yB, int yC, int xA, int xB, int xC,
                                         int cA, int cB, int cC,
                                         int u0, int dux, int duy, int v0, int dvx, int dvy, int w0, int dwx, int dwy) {
        return false;
    }

    static boolean recordGouraud(int[] pixels, int i, int j, int k, int l, int i1, int j1, int k1) {
        return false;
    }

    static boolean recordFlat(int[] pixels, int i, int j, int k, int l, int i1) {
        return false;
    }

    static boolean recordTexture(int[] pixels, int[] texels, int i, int j, int k, int l, int i1,
                                 int j1, int k1, int l1, int i2, int j2, int k2, int l2, int i3) {
        return false;
    }
}
