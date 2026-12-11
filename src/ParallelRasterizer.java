import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Distributes independent world triangles and scanlines across horizontal screen bands
 * while retaining exact painter order within every band. Recording, configuration and
 * frame completion belong to the game thread.
 *
 * @author lare96
 */
public final class ParallelRasterizer {

    static final int MAX_THREADS = 16;
    /**
     * Largest world supersampling factor this renderer draws: the full range of the {@code supersample} setting.
     */
    static final int MAX_SUPERSAMPLE_FACTOR = luna.ClientConfiguration.MAX_SUPERSAMPLE;
    public static final int DEFAULT_THREAD_COUNT = resolveDefaultThreadCount();
    public static final int MIN_PARALLEL_PIXELS = 900 * 600;
    private static final int TYPE_GOURAUD_SPAN = 1;
    private static final int TYPE_FLAT_SPAN = 2;
    private static final int TYPE_TEXTURE_SPAN = 3;
    private static final int TYPE_GOURAUD_TRI = 4;
    private static final int TYPE_FLAT_TRI = 5;
    private static final int TYPE_TEXTURE_TRI = 6;
    private static final int TYPE_MASK = 7;
    static final int CLIPPED = 8;
    static final int JAGGED = 16;
    static final int LOW_MEMORY = 32;
    static final int OPAQUE_TEXTURE = 64;
    private static final int HAS_ALPHA = 128;
    private static final int MAX_BANDS = 128;
    private static final int INITIAL_CMD_INTS = 64 * 1024;
    private static final int MAX_CMD_INTS = 4 * 1024 * 1024;
    private static final int INITIAL_TEXELS = 256;
    private static final int MAX_TEXELS = 256 * 1024;
    private static final int INITIAL_BAND_OFFSETS = 1024;
    private static final int MAX_BAND_OFFSETS = 512 * 1024;
    private static final int[] EMPTY_INTS = new int[0];

    private static int[] cmdData = new int[INITIAL_CMD_INTS];
    private static int cmdLength;
    private static int[][] cmdTexels = new int[INITIAL_TEXELS][];
    private static int cmdTexelCount;
    private static final BandQueue[] bands = new BandQueue[MAX_BANDS];
    private static final Worker[] workers = new Worker[MAX_THREADS];
    private static int threadCount = Math.min(DEFAULT_THREAD_COUNT,
            Math.max(1, Runtime.getRuntime().availableProcessors()));
    private static final Future<?>[] rowFutures = new Future<?>[MAX_THREADS - 1];
    private static ExecutorService executor;
    private static Frame frame;

    static {
        for (int index = 0; index < bands.length; index++) {
            bands[index] = new BandQueue();
        }
        for (int index = 0; index < workers.length; index++) {
            workers[index] = new Worker();
        }
    }

    private ParallelRasterizer() {
    }

    /**
     * Resolves {@code renderThreads=auto} to available virtual cores, clamped to {@code 1..MAX_THREADS}.
     */
    static int autoThreadCount() {
        return Math.clamp(Runtime.getRuntime().availableProcessors(), 1, MAX_THREADS);
    }

    private static int resolveDefaultThreadCount() {
        int configured = luna.ClientConfiguration.get().renderThreads(MAX_THREADS);
        return configured < 0 ? autoThreadCount() : configured;
    }

    /**
     * Chooses the total raster lanes, including the game thread. Zero and one select serial drawing.
     */
    public static void setThreadCount(int threads) {
        if (threads < 0 || threads > MAX_THREADS)
            throw new IllegalArgumentException("Raster thread count must be between 0 and " + MAX_THREADS);
        end();
        threadCount = threads;
    }

    /**
     * Returns the configured total raster lanes, before the available processor limit.
     */
    public static int getThreadCount() {
        return threadCount;
    }

    /**
     * Reports whether the current world frame is recording deferred raster work.
     */
    public static boolean isActive() {
        return frame != null;
    }

    /**
     * Starts optional world recording. Fixed mode and small viewports retain immediate drawing.
     */
    public static void begin(boolean allowParallel, int[] pixels, int width, int height) {
        begin(allowParallel, pixels, width, height, false);
    }

    static void begin(boolean allowParallel, int[] pixels, int width, int height, boolean force) {
        end();
        int lanes = force ? threadCount
                : Math.clamp(Runtime.getRuntime().availableProcessors(), 1, threadCount);
        if (!allowParallel || lanes < 2 || pixels == null || width <= 0 || height <= 0
                || (long) width * height > pixels.length
                || !force && (long) width * height < MIN_PARALLEL_PIXELS)
            return;
        reserveTextureBuffers();
        int endY = Drawable.endY;
        int[] offsets = ThreeDimensionalCanvas.lineOffsets;
        if (endY <= 0 || endY > height || !isLinearLineOffsets(offsets, width, height))
            return;
        frame = new Frame(pixels, width, endY, lanes, offsets);
    }

    private static boolean isLinearLineOffsets(int[] offsets, int width, int height) {
        if (offsets == null || offsets.length < height) {
            return false;
        }
        for (int row = 0, expected = 0; row < height; row++, expected += width) {
            if (offsets[row] != expected) {
                return false;
            }
        }
        return true;
    }

    /**
     * Completes all queued pixel writes before overlays, texture animation or presentation proceeds.
     */
    public static void end() {
        Frame current = frame;
        if (current == null) return;
        try {
            flush(current);
        } finally {
            frame = null;
        }
    }

    /**
     * Finishes pending commands before a texture or color lookup table is changed.
     */
    public static void flushBeforeTextureChange() {
        if (frame != null) flush(frame);
    }

    /**
     * Releases the daemon workers after pending writes have completed.
     */
    public static void shutdown() {
        end();
        if (executor != null) {
            executor.shutdown();
            executor = null;
        }
    }

    static boolean recordGouraudTriangle(int[] pixels, int yA, int yB, int yC, int xA, int xB, int xC,
                                         int cA, int cB, int cC) {
        Frame current = frame;
        if (current == null || !validFrame(current, pixels)) return false;
        int minY = Math.min(yA, Math.min(yB, yC));
        int maxY = Math.max(yA, Math.max(yB, yC));
        if (minY == maxY || minY >= current.endY || maxY <= 0) return true;
        int startY = Math.max(minY, 0);
        int stopY = Math.min(maxY, current.endY);
        if (startY >= stopY) return true;
        int alpha = ThreeDimensionalCanvas.anInt1531;
        if (!ThreeDimensionalCanvas.hClip) {
            int minX = Math.min(xA, Math.min(xB, xC));
            int maxX = Math.max(xA, Math.max(xB, xC));
            if (minX < 0 || maxX > current.width || (alpha != 0 && maxX >= current.width)) {
                flush(current);
                return false;
            }
        }
        int firstBand = startY >> current.bandShift;
        int lastBand = (stopY - 1) >> current.bandShift;
        int needed = alpha != 0 ? 11 : 10;
        ensureSpace(current, firstBand, lastBand, needed, 0);
        int at = reserveCmdInts(needed);
        int[] data = cmdData;
        data[at] = flags(TYPE_GOURAUD_TRI, alpha);
        data[at + 1] = yA;
        data[at + 2] = yB;
        data[at + 3] = yC;
        data[at + 4] = xA;
        data[at + 5] = xB;
        data[at + 6] = xC;
        data[at + 7] = cA;
        data[at + 8] = cB;
        data[at + 9] = cC;
        if (alpha != 0) data[at + 10] = alpha;
        appendToBands(firstBand, lastBand, at);
        current.pending = true;
        return true;
    }

    static boolean recordFlatTriangle(int[] pixels, int yA, int yB, int yC, int xA, int xB, int xC, int color) {
        Frame current = frame;
        if (current == null || !validFrame(current, pixels)) return false;
        int minY = Math.min(yA, Math.min(yB, yC));
        int maxY = Math.max(yA, Math.max(yB, yC));
        if (minY == maxY || minY >= current.endY || maxY <= 0) return true;
        int startY = Math.max(minY, 0);
        int stopY = Math.min(maxY, current.endY);
        if (startY >= stopY) return true;
        int alpha = ThreeDimensionalCanvas.anInt1531;
        if (!ThreeDimensionalCanvas.hClip) {
            int minX = Math.min(xA, Math.min(xB, xC));
            int maxX = Math.max(xA, Math.max(xB, xC));
            if (minX < 0 || maxX > current.width || (alpha != 0 && maxX >= current.width)) {
                flush(current);
                return false;
            }
        }
        int firstBand = startY >> current.bandShift;
        int lastBand = (stopY - 1) >> current.bandShift;
        int needed = alpha != 0 ? 9 : 8;
        ensureSpace(current, firstBand, lastBand, needed, 0);
        int at = reserveCmdInts(needed);
        int[] data = cmdData;
        data[at] = flags(TYPE_FLAT_TRI, alpha);
        data[at + 1] = yA;
        data[at + 2] = yB;
        data[at + 3] = yC;
        data[at + 4] = xA;
        data[at + 5] = xB;
        data[at + 6] = xC;
        data[at + 7] = color;
        if (alpha != 0) data[at + 8] = alpha;
        appendToBands(firstBand, lastBand, at);
        current.pending = true;
        return true;
    }

    static boolean recordTextureTriangle(int[] pixels, int[] texels, int yA, int yB, int yC, int xA, int xB, int xC,
                                         int cA, int cB, int cC,
                                         int u0, int dux, int duy, int v0, int dvx, int dvy, int w0, int dwx, int dwy) {
        Frame current = frame;
        if (current == null || !validFrame(current, pixels)) return false;
        int minY = Math.min(yA, Math.min(yB, yC));
        int maxY = Math.max(yA, Math.max(yB, yC));
        if (minY == maxY || minY >= current.endY || maxY <= 0) return true;
        int startY = Math.max(minY, 0);
        int stopY = Math.min(maxY, current.endY);
        if (startY >= stopY) return true;
        if (!ThreeDimensionalCanvas.hClip) {
            int minX = Math.min(xA, Math.min(xB, xC));
            int maxX = Math.max(xA, Math.max(xB, xC));
            if (minX < 0 || maxX > current.width) {
                flush(current);
                return false;
            }
        }
        int firstBand = startY >> current.bandShift;
        int lastBand = (stopY - 1) >> current.bandShift;
        ensureSpace(current, firstBand, lastBand, 20, 1);
        int texelIdx = appendTexels(texels);
        int at = reserveCmdInts(20);
        int[] data = cmdData;
        data[at] = flags(TYPE_TEXTURE_TRI, 0);
        data[at + 1] = texelIdx;
        data[at + 2] = yA;
        data[at + 3] = yB;
        data[at + 4] = yC;
        data[at + 5] = xA;
        data[at + 6] = xB;
        data[at + 7] = xC;
        data[at + 8] = cA;
        data[at + 9] = cB;
        data[at + 10] = cC;
        data[at + 11] = u0;
        data[at + 12] = dux;
        data[at + 13] = duy;
        data[at + 14] = v0;
        data[at + 15] = dvx;
        data[at + 16] = dvy;
        data[at + 17] = w0;
        data[at + 18] = dwx;
        data[at + 19] = dwy;
        appendToBands(firstBand, lastBand, at);
        current.pending = true;
        return true;
    }

    static boolean recordGouraud(int[] pixels, int i, int j, int k, int l, int i1, int j1, int k1) {
        if (frame == null) return false;
        if (l >= i1) return true;
        int alpha = ThreeDimensionalCanvas.anInt1531;
        int needed = alpha != 0 ? 7 : 6;
        int band = prepareSpan(pixels, i, l, i1, alpha != 0, needed, 0);
        if (band < 0) return false;
        int at = reserveCmdInts(needed);
        int[] data = cmdData;
        data[at] = flags(TYPE_GOURAUD_SPAN, alpha);
        data[at + 1] = i;
        data[at + 2] = l;
        data[at + 3] = i1;
        data[at + 4] = j1;
        data[at + 5] = k1;
        if (alpha != 0) data[at + 6] = alpha;
        bands[band].append(at);
        return true;
    }

    static boolean recordFlat(int[] pixels, int i, int j, int k, int l, int i1) {
        if (frame == null) return false;
        if (l >= i1) return true;
        int alpha = ThreeDimensionalCanvas.anInt1531;
        int needed = alpha != 0 ? 6 : 5;
        int band = prepareSpan(pixels, i, l, i1, alpha != 0, needed, 0);
        if (band < 0) return false;
        int at = reserveCmdInts(needed);
        int[] data = cmdData;
        data[at] = flags(TYPE_FLAT_SPAN, alpha);
        data[at + 1] = i;
        data[at + 2] = j;
        data[at + 3] = l;
        data[at + 4] = i1;
        if (alpha != 0) data[at + 5] = alpha;
        bands[band].append(at);
        return true;
    }

    static boolean recordTexture(int[] pixels, int[] texels, int i, int j, int k, int l, int i1,
                                 int j1, int k1, int l1, int i2, int j2, int k2, int l2, int i3) {
        if (frame == null) return false;
        if (l >= i1) return true;
        int band = prepareSpan(pixels, k, l, i1, false, 15, 1);
        if (band < 0) return false;
        int texelIdx = appendTexels(texels);
        int at = reserveCmdInts(15);
        int[] data = cmdData;
        data[at] = flags(TYPE_TEXTURE_SPAN, 0);
        data[at + 1] = texelIdx;
        data[at + 2] = i;
        data[at + 3] = j;
        data[at + 4] = k;
        data[at + 5] = l;
        data[at + 6] = i1;
        data[at + 7] = j1;
        data[at + 8] = k1;
        data[at + 9] = l1;
        data[at + 10] = i2;
        data[at + 11] = j2;
        data[at + 12] = k2;
        data[at + 13] = l2;
        data[at + 14] = i3;
        bands[band].append(at);
        return true;
    }

    private static int flags(int type, int alpha) {
        return type | (ThreeDimensionalCanvas.hClip ? CLIPPED : 0)
                | (ThreeDimensionalCanvas.jagged ? JAGGED : 0)
                | (ThreeDimensionalCanvas.lowMemory ? LOW_MEMORY : 0)
                | (ThreeDimensionalCanvas.aBoolean1529 ? OPAQUE_TEXTURE : 0)
                | (alpha != 0 ? HAS_ALPHA : 0);
    }

    private static boolean validFrame(Frame current, int[] pixels) {
        if (pixels != current.pixels
                || ThreeDimensionalCanvas.lineOffsets != current.lineOffsets
                || Drawable.width != current.width
                || Drawable.endY != current.endY
                || Drawable.lastPixelX != current.lastPixelX
                || ThreeDimensionalCanvas.halfParentWidth != current.halfParentWidth
                || ThreeDimensionalCanvas.halfParentHeight != current.halfParentHeight
                || ThreeDimensionalCanvas.divTable != current.divTable
                || ThreeDimensionalCanvas.anIntArray1548 != current.palette) {
            flush(current);
            return false;
        }
        return true;
    }

    private static int prepareSpan(int[] pixels, int rowBase, int left, int right, boolean readsNeighbor,
                                   int neededInts, int neededTexels) {
        Frame current = frame;
        int row = rowBase / current.width;
        if (!validFrame(current, pixels) || row < 0 || row >= current.endY || row * current.width != rowBase
                || !ThreeDimensionalCanvas.hClip
                && (left < 0 || right > current.width || readsNeighbor && right >= current.width)) {
            flush(current);
            return -1;
        }
        int band = row >> current.bandShift;
        ensureSpace(current, band, band, neededInts, neededTexels);
        current.pending = true;
        return band;
    }

    private static void ensureSpace(Frame current, int firstBand, int lastBand, int neededInts, int neededTexels) {
        if (cmdLength + neededInts > MAX_CMD_INTS || cmdTexelCount + neededTexels > MAX_TEXELS) {
            flush(current);
            return;
        }
        for (int b = firstBand; b <= lastBand; b++) {
            if (bands[b].length >= MAX_BAND_OFFSETS) {
                flush(current);
                return;
            }
        }
    }

    private static int reserveCmdInts(int count) {
        int at = cmdLength;
        int end = at + count;
        if (end > cmdData.length) {
            int capacity = Math.min(MAX_CMD_INTS, Math.max(end, cmdData.length * 2));
            cmdData = Arrays.copyOf(cmdData, capacity);
        }
        cmdLength = end;
        return at;
    }

    private static int appendTexels(int[] texels) {
        int index = cmdTexelCount;
        if (index == cmdTexels.length) {
            int capacity = Math.min(MAX_TEXELS, cmdTexels.length * 2);
            cmdTexels = Arrays.copyOf(cmdTexels, capacity);
        }
        cmdTexels[index] = texels;
        cmdTexelCount = index + 1;
        return index;
    }

    private static void appendToBands(int firstBand, int lastBand, int offset) {
        for (int band = firstBand; band <= lastBand; band++) {
            bands[band].append(offset);
        }
    }

    private static void reserveTextureBuffers() {
        int target = ThreeDimensionalCanvas.activeTexels.length;
        if (ThreeDimensionalCanvas.texelPool == null) {
            ThreeDimensionalCanvas.initTextureBufferPool(target);
            return;
        }
        if (ThreeDimensionalCanvas.texelPool.length < target)
            ThreeDimensionalCanvas.texelPool = Arrays.copyOf(ThreeDimensionalCanvas.texelPool, target);
        int allocated = ThreeDimensionalCanvas.textureBufferSize;
        for (int[] texels : ThreeDimensionalCanvas.activeTexels) if (texels != null) allocated++;
        while (allocated < target) {
            ThreeDimensionalCanvas.texelPool[ThreeDimensionalCanvas.textureBufferSize++] =
                    new int[ThreeDimensionalCanvas.lowMemory ? 16384 : 65536];
            allocated++;
        }
    }

    /**
     * Work over a range of rows that is independent of every other row.
     */
    interface RowTask {
        void run(int startRow, int endRow);
    }

    /**
     * Splits {@code rows} into contiguous ranges, one per raster lane, runs them on the raster workers and the game
     * thread, and returns once all are done. Runs one serial call when parallel drawing is off, only one processor is
     * available, or a world frame is still recording. Game thread only.
     */
    static void forEachRowRange(int rows, RowTask task) {
        int lanes = Math.min(Math.min(threadCount, Runtime.getRuntime().availableProcessors()), rows);
        if (lanes < 2 || frame != null) {
            task.run(0, rows);
            return;
        }
        Throwable failure = null;
        int submitted = 0;
        try {
            for (int lane = 1; lane < lanes; lane++) {
                int start = rows * lane / lanes;
                int end = rows * (lane + 1) / lanes;
                rowFutures[lane - 1] = executor().submit(() -> task.run(start, end));
                submitted++;
            }
        } catch (Throwable exception) {
            failure = exception;
        }
        try {
            task.run(0, rows / lanes);
        } catch (Throwable exception) {
            if (failure == null) failure = exception;
        }
        throwIfFailed(awaitFutures(rowFutures, submitted, failure));
    }

    private static ExecutorService executor() {
        if (executor == null) {
            AtomicInteger index = new AtomicInteger();
            ThreadFactory factory = task -> {
                Thread worker = new Thread(task, "Luna raster " + index.incrementAndGet());
                worker.setDaemon(true);
                worker.setPriority(Thread.NORM_PRIORITY);
                return worker;
            };
            executor = Executors.newFixedThreadPool(MAX_THREADS - 1, factory);
        }
        return executor;
    }

    private static void flush(Frame current) {
        if (!current.pending) return;
        current.pending = false;
        current.nextBand.set(0);
        Throwable failure = null;
        int submitted = 0;
        int activeWorkers = Math.min(current.lanes - 1, current.bandCount - 1);
        try {
            try {
                for (int lane = 1; lane <= activeWorkers; lane++) {
                    Worker worker = workers[lane];
                    worker.executionFrame = current;
                    current.futures[lane - 1] = executor().submit(worker);
                    submitted++;
                }
            } catch (Throwable exception) {
                failure = exception;
            }
            try {
                workers[0].drain(current);
            } catch (Throwable exception) {
                if (failure == null) failure = exception;
            }
            failure = awaitFutures(current.futures, submitted, failure);
        } finally {
            for (int lane = 0; lane <= activeWorkers; lane++) {
                workers[lane].executionFrame = null;
            }
            for (int band = 0; band < current.bandCount; band++) {
                bands[band].length = 0;
            }
            if (cmdTexelCount > 0) {
                Arrays.fill(cmdTexels, 0, cmdTexelCount, null);
                cmdTexelCount = 0;
            }
            cmdLength = 0;
        }
        throwIfFailed(failure);
    }

    private static Throwable awaitFutures(Future<?>[] futures, int submitted, Throwable failure) {
        boolean interrupted = false;
        for (int task = 0; task < submitted; task++) {
            boolean complete = false;
            while (!complete) {
                try {
                    futures[task].get();
                    complete = true;
                } catch (InterruptedException exception) {
                    interrupted = true;
                } catch (ExecutionException exception) {
                    if (failure == null) failure = exception.getCause();
                    complete = true;
                }
            }
            futures[task] = null;
        }
        if (interrupted) Thread.currentThread().interrupt();
        return failure;
    }

    private static void throwIfFailed(Throwable failure) {
        if (failure instanceof Error) throw (Error) failure;
        if (failure instanceof RuntimeException) throw (RuntimeException) failure;
        if (failure != null) throw new IllegalStateException("Parallel rasterization failed", failure);
    }

    /**
     * Holds immutable frame configuration until all horizontal bands complete.
     *
     * @author lare96
     */
    private static final class Frame {
        private final int[] pixels;
        private final int width;
        private final int endY;
        private final int lanes;
        private final int bandShift;
        private final int bandCount;
        private final int[] lineOffsets;
        private final int lastPixelX = Drawable.lastPixelX;
        private final int halfParentWidth = ThreeDimensionalCanvas.halfParentWidth;
        private final int halfParentHeight = ThreeDimensionalCanvas.halfParentHeight;
        private final int[] divTable = ThreeDimensionalCanvas.divTable;
        private final int[] palette = ThreeDimensionalCanvas.anIntArray1548;
        private final AtomicInteger nextBand = new AtomicInteger();
        private final Future<?>[] futures = new Future<?>[MAX_THREADS - 1];
        private boolean pending;

        private Frame(int[] pixels, int width, int endY, int lanes, int[] lineOffsets) {
            this.pixels = pixels;
            this.width = width;
            this.endY = endY;
            this.lanes = lanes;
            this.lineOffsets = lineOffsets;
            int shift = 6;
            while (shift > 3 && ((endY + (1 << shift) - 1) >> shift) < lanes * 8) {
                shift--;
            }
            while (((endY + (1 << shift) - 1) >> shift) > MAX_BANDS) {
                shift++;
            }
            this.bandShift = shift;
            this.bandCount = Math.max(1, (endY + (1 << shift) - 1) >> shift);
        }
    }

    /**
     * Stores command indices overlapping one horizontal screen band in painter order.
     *
     * @author lare96
     */
    private static final class BandQueue {
        private int[] offsets = EMPTY_INTS;
        private int length;

        private void append(int offset) {
            int at = length;
            if (at == offsets.length) {
                int next = offsets.length == 0 ? INITIAL_BAND_OFFSETS : Math.min(MAX_BAND_OFFSETS, offsets.length * 2);
                offsets = Arrays.copyOf(offsets, next);
            }
            offsets[at] = offset;
            length = at + 1;
        }
    }

    /**
     * Claims horizontal bands dynamically and executes triangles and spans with worker-local state.
     *
     * @author lare96
     */
    private static final class Worker implements Runnable {
        private final SpanRasterizer rasterizer = new SpanRasterizer();
        private Frame executionFrame;

        @Override
        public void run() {
            drain(executionFrame);
        }

        private void drain(Frame current) {
            int[] data = cmdData;
            int[][] texels = cmdTexels;
            int[] pixels = current.pixels;
            int bandCount = current.bandCount;
            int bandShift = current.bandShift;
            int bandHeight = 1 << bandShift;
            int frameEndY = current.endY;
            boolean configured = false;
            while (true) {
                int band = current.nextBand.getAndIncrement();
                if (band >= bandCount) {
                    return;
                }
                BandQueue queue = bands[band];
                int count = queue.length;
                if (count == 0) {
                    continue;
                }
                if (!configured) {
                    rasterizer.configure(current.width, frameEndY, current.lastPixelX, current.halfParentWidth,
                            current.halfParentHeight, current.lineOffsets, current.divTable, current.palette);
                    configured = true;
                }
                int minY = band << bandShift;
                int maxY = Math.min(frameEndY, minY + bandHeight);
                int[] offsets = queue.offsets;
                for (int i = 0; i < count; i++) {
                    int at = offsets[i];
                    int flags = data[at];
                    switch (flags & TYPE_MASK) {
                        case TYPE_GOURAUD_TRI: {
                            int alpha = (flags & HAS_ALPHA) != 0 ? data[at + 10] : 0;
                            rasterizer.state(flags, alpha);
                            rasterizer.gouraudTriangle(pixels, minY, maxY,
                                    data[at + 1], data[at + 2], data[at + 3],
                                    data[at + 4], data[at + 5], data[at + 6],
                                    data[at + 7], data[at + 8], data[at + 9]);
                            break;
                        }
                        case TYPE_FLAT_TRI: {
                            int alpha = (flags & HAS_ALPHA) != 0 ? data[at + 8] : 0;
                            rasterizer.state(flags, alpha);
                            rasterizer.flatTriangle(pixels, minY, maxY,
                                    data[at + 1], data[at + 2], data[at + 3],
                                    data[at + 4], data[at + 5], data[at + 6], data[at + 7]);
                            break;
                        }
                        case TYPE_TEXTURE_TRI: {
                            rasterizer.state(flags, 0);
                            rasterizer.textureTriangle(pixels, texels[data[at + 1]], minY, maxY,
                                    data[at + 2], data[at + 3], data[at + 4],
                                    data[at + 5], data[at + 6], data[at + 7],
                                    data[at + 8], data[at + 9], data[at + 10],
                                    data[at + 11], data[at + 12], data[at + 13],
                                    data[at + 14], data[at + 15], data[at + 16],
                                    data[at + 17], data[at + 18], data[at + 19]);
                            break;
                        }
                        case TYPE_GOURAUD_SPAN: {
                            int alpha = (flags & HAS_ALPHA) != 0 ? data[at + 6] : 0;
                            rasterizer.state(flags, alpha);
                            rasterizer.gouraudRaster(pixels, data[at + 1], 0, 0,
                                    data[at + 2], data[at + 3], data[at + 4], data[at + 5]);
                            break;
                        }
                        case TYPE_FLAT_SPAN: {
                            int alpha = (flags & HAS_ALPHA) != 0 ? data[at + 5] : 0;
                            rasterizer.state(flags, alpha);
                            rasterizer.flatRaster(pixels, data[at + 1], data[at + 2], 0,
                                    data[at + 3], data[at + 4]);
                            break;
                        }
                        case TYPE_TEXTURE_SPAN: {
                            rasterizer.state(flags, 0);
                            rasterizer.textureRaster(pixels, texels[data[at + 1]],
                                    data[at + 2], data[at + 3], data[at + 4],
                                    data[at + 5], data[at + 6], data[at + 7],
                                    data[at + 8], data[at + 9], data[at + 10],
                                    data[at + 11], data[at + 12], data[at + 13], data[at + 14]);
                            break;
                        }
                        default:
                            throw new IllegalStateException("Unknown raster command: " + (flags & TYPE_MASK));
                    }
                }
            }
        }
    }
}
