import luna.ClientConfiguration;

/**
 * Supersamples the world viewport: the world pass draws into a buffer {@code factor} times the viewport's width and
 * height, and each {@code factor} x {@code factor} block is then averaged into one viewport pixel. Overlays and
 * interfaces stay at native size. State is static and belongs to the game thread.
 */
public final class SceneSupersampler {

    /**
     * Largest factor this platform draws and {@link #setFactor(int)} accepts. The browser allows less than the
     * {@code supersample} setting does, and a larger saved value is lowered to it.
     */
    static final int MAX_FACTOR = ParallelRasterizer.MAX_SUPERSAMPLE_FACTOR;

    /**
     * Largest high resolution buffer, in pixels. A viewport whose scaled size exceeds it is drawn at the largest
     * smaller factor that fits.
     */
    static final long MAX_PIXELS = 4096L * 4096L;

    private static int factor = Math.min(MAX_FACTOR,
            ClientConfiguration.get().integer("supersample", 1, ClientConfiguration.MAX_SUPERSAMPLE));
    private static int[] pixels;
    private static int[] lineOffsets;
    private static int bufferWidth;
    private static int bufferHeight;
    private static boolean active;
    private static boolean limitReported;

    private SceneSupersampler() {
    }

    /**
     * Returns the selected factor, where one means off.
     */
    static int factor() {
        return factor;
    }

    /**
     * Selects the factor for following frames. Factor one releases the high resolution buffer.
     */
    static void setFactor(int value) {
        if (value < 1 || value > MAX_FACTOR)
            throw new IllegalArgumentException("Supersampling factor must be between 1 and " + MAX_FACTOR);
        factor = value;
        limitReported = false;
        if (value == 1)
            release();
    }

    /**
     * Returns the factor to draw a viewport of this size with: the selected factor, or the largest smaller one whose
     * buffer stays within {@link #MAX_PIXELS}, down to one. The first fallback after each factor change is logged.
     */
    static int factorFor(int width, int height) {
        int fitted = factor;
        while (fitted > 1 && (long) width * height * fitted * fitted > MAX_PIXELS)
            fitted--;
        if (fitted == factor)
            return fitted;
        if (fitted == 1)
            release();
        if (!limitReported) {
            limitReported = true;
            System.err.println("World supersampling at " + factor + "x would exceed " + MAX_PIXELS + " pixels for a "
                    + width + "x" + height + " viewport; drawing at " + fitted + "x.");
        }
        return fitted;
    }

    /**
     * Reports whether a high resolution world pass is running.
     */
    static boolean isActive() {
        return active;
    }

    /**
     * Runs {@code worldPass} at {@code scale} times the size of the bound viewport, then averages the result into the
     * viewport's pixels. {@link Drawable} must be bound to {@code viewport}. For the pass, the drawing target, line
     * offsets, projection centre, projection scale, model mouse point and tile click point are scaled; all of them are
     * restored and the viewport is bound again afterwards, also when the pass throws.
     */
    static void render(JagImageProducer viewport, int scale, Runnable worldPass) {
        int width = Drawable.width;
        int height = Drawable.height;
        if (scale < 2 || (long) width * height * scale * scale > MAX_PIXELS)
            throw new IllegalArgumentException("Unsupported supersampling of " + width + "x" + height + " at " + scale + "x");
        int scaledWidth = width * scale;
        int scaledHeight = height * scale;
        allocate(scaledWidth, scaledHeight);
        int[] offsets = ThreeDimensionalCanvas.lineOffsets;
        int centreX = ThreeDimensionalCanvas.halfParentWidth;
        int centreY = ThreeDimensionalCanvas.halfParentHeight;
        int projection = ThreeDimensionalCanvas.projectionScale;
        int mouseX = Model.mouseX;
        int mouseY = Model.mouseY;
        int clickX = SceneGraph.anInt483;
        int clickY = SceneGraph.anInt484;
        active = true;
        try {
            Drawable.putPixels(scaledWidth, scaledHeight, pixels);
            ThreeDimensionalCanvas.lineOffsets = lineOffsets;
            ThreeDimensionalCanvas.halfParentWidth = centreX * scale;
            ThreeDimensionalCanvas.halfParentHeight = centreY * scale;
            ThreeDimensionalCanvas.projectionScale = projection * scale;
            Model.mouseX = mouseX * scale;
            Model.mouseY = mouseY * scale;
            SceneGraph.anInt483 = clickX * scale;
            SceneGraph.anInt484 = clickY * scale;
            Drawable.clearScreen();
            worldPass.run();
        } finally {
            active = false;
            ThreeDimensionalCanvas.lineOffsets = offsets;
            ThreeDimensionalCanvas.halfParentWidth = centreX;
            ThreeDimensionalCanvas.halfParentHeight = centreY;
            ThreeDimensionalCanvas.projectionScale = projection;
            Model.mouseX = mouseX;
            Model.mouseY = mouseY;
            SceneGraph.anInt483 = clickX;
            SceneGraph.anInt484 = clickY;
            viewport.pushPixels();
        }
        long started = ClientPerformance.begin(ClientPerformance.SUPERSAMPLE_RESOLVE);
        resolve(pixels, viewport.pixels, width, height, scale);
        ClientPerformance.end(ClientPerformance.SUPERSAMPLE_RESOLVE, started);
    }

    /**
     * Box filters {@code source}, which is {@code scale} times as wide and tall as {@code target}, into
     * {@code target}, splitting the rows across the raster lanes. Each channel of a {@code 0xRRGGBB} pixel is averaged
     * separately and rounded to nearest. The top byte of the source is ignored and written as zero. Channel sums are
     * packed two to an int, which holds up to 16 x 16 samples.
     */
    static void resolve(int[] source, int[] target, int width, int height, int scale) {
        ParallelRasterizer.forEachRowRange(height, (startRow, endRow) ->
                resolveRows(source, target, width, scale, startRow, endRow));
    }

    private static void resolveRows(int[] source, int[] target, int width, int scale, int startRow, int endRow) {
        int sourceWidth = width * scale;
        int out = startRow * width;
        if (scale == 2) {
            for (int y = startRow; y < endRow; y++) {
                int top = y * 2 * sourceWidth;
                int bottom = top + sourceWidth;
                for (int x = 0; x < width; x++, top += 2, bottom += 2) {
                    int a = source[top];
                    int b = source[top + 1];
                    int c = source[bottom];
                    int d = source[bottom + 1];
                    int redBlue = (a & 0xff00ff) + (b & 0xff00ff) + (c & 0xff00ff) + (d & 0xff00ff) + 0x20002;
                    int green = (a & 0xff00) + (b & 0xff00) + (c & 0xff00) + (d & 0xff00) + 0x200;
                    target[out++] = (redBlue >>> 2 & 0xff00ff) | (green >>> 2 & 0xff00);
                }
            }
            return;
        }
        int samples = scale * scale;
        int half = samples / 2;
        int shift = Integer.bitCount(scale) == 1 ? Integer.numberOfTrailingZeros(samples) : -1;
        for (int y = startRow; y < endRow; y++) {
            int row = y * scale * sourceWidth;
            for (int x = 0; x < width; x++) {
                int redBlue = 0;
                int green = 0;
                for (int line = 0, at = row + x * scale; line < scale; line++, at += sourceWidth) {
                    for (int column = 0; column < scale; column++) {
                        int pixel = source[at + column];
                        redBlue += pixel & 0xff00ff;
                        green += pixel & 0xff00;
                    }
                }
                if (shift >= 0) {
                    target[out++] = (redBlue + (half << 16 | half)) >>> shift & 0xff00ff
                            | (green + (half << 8)) >>> shift & 0xff00;
                } else {
                    target[out++] = ((redBlue >>> 16) + half) / samples << 16
                            | ((green >>> 8) + half) / samples << 8 | ((redBlue & 0xffff) + half) / samples;
                }
            }
        }
    }

    /**
     * Binds a buffer of at least {@code width * height} pixels. A buffer that is large enough is kept, so resizing a
     * window does not allocate on every frame; only the line offsets follow the new size.
     */
    private static void allocate(int width, int height) {
        if (pixels != null && bufferWidth == width && bufferHeight == height)
            return;
        if (pixels == null || pixels.length < width * height) {
            pixels = null;
            pixels = new int[width * height];
        }
        lineOffsets = new int[height];
        for (int row = 0; row < height; row++)
            lineOffsets[row] = row * width;
        bufferWidth = width;
        bufferHeight = height;
    }

    private static void release() {
        pixels = null;
        lineOffsets = null;
        bufferWidth = 0;
        bufferHeight = 0;
    }
}
