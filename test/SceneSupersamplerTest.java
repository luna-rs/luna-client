import luna.ClientConfiguration;
import luna.ClientConfigurationFixture;

import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Properties;
import java.util.Random;

/**
 * Verifies world supersampling: the box filter, the factor one path, state restore, model and tile picking, near
 * plane clipping and the {@code supersample} setting.
 */
public final class SceneSupersamplerTest {

    private static final int WIDTH = 321;
    private static final int HEIGHT = 241;
    private static final int PROJECTION = 512;
    private static final int MODEL_ID = 0x40004001;
    private static final int FACE_COLOR = 0xffffff;
    private static final int TILE_PITCH = 256;
    private static final int[] FACTORS = {2, 3, 4};

    public static void main(String[] args) throws Exception {
        try (ClientConfigurationFixture configurationFixture = ClientConfigurationFixture.install()) {
            boolean previousPicking = Model.isPickingEnabled;
            int previousColor = Model.colorLookupTable[1];
            try {
                configuration(configurationFixture);
                resolve();
                factorSelection();
                stateRestore();
                Model.isPickingEnabled = true;
                Model.colorLookupTable[1] = FACE_COLOR;
                alignment();
                modelPicking();
                tilePicking();
                nearPlane();
                backfaceOverflow();
                oversizedTriangles();
                resolveCost();
            } finally {
                SceneSupersampler.setFactor(1);
                Model.isPickingEnabled = previousPicking;
                Model.colorLookupTable[1] = previousColor;
            }
            System.out.println("SceneSupersamplerTest passed");
        }
    }

    private static void configuration(ClientConfigurationFixture fixture) throws Exception {
        check(ClientConfigurationFixture.read(fixture.path()).getProperty("supersample") == null
                        && ClientConfiguration.get().integer("supersample", 1, ClientConfiguration.MAX_SUPERSAMPLE) == 1
                        && SceneSupersampler.factor() == 1,
                "a configuration without the supersample key selects factor one");
        Path file = fixture.directory().resolve("supersample.properties");
        for (String invalid : new String[] {"0", String.valueOf(ClientConfiguration.MAX_SUPERSAMPLE + 1), "x", ""}) {
            Properties properties = ClientConfigurationFixture.defaults();
            properties.setProperty("supersample", invalid);
            ClientConfigurationFixture.write(file, properties);
            try {
                ClientConfiguration.load(file);
                throw new AssertionError("supersample=" + invalid + " was accepted");
            } catch (IllegalArgumentException expected) {
                check(expected.getMessage().contains("Invalid client setting 'supersample'"),
                        "an invalid factor names the setting: " + expected.getMessage());
            }
        }
        for (int factor = 1; factor <= ClientConfiguration.MAX_SUPERSAMPLE; factor++) {
            Properties properties = ClientConfigurationFixture.defaults();
            properties.setProperty("supersample", Integer.toString(factor));
            ClientConfigurationFixture.write(file, properties);
            check(ClientConfiguration.load(file).integer("supersample", 1, ClientConfiguration.MAX_SUPERSAMPLE) == factor,
                    "every supported factor loads");
        }
        check(ClientConfiguration.MAX_SUPERSAMPLE == SceneSupersampler.MAX_FACTOR,
                "the setting and the renderer share one maximum");
    }

    private static void resolve() {
        int[][] blocks = {
                {0xff0000, 0x00ff00, 0x0000ff, 0xffffff}, {0, 0, 0, 0}, {0xffffff, 0xffffff, 0xffffff, 0xffffff},
                {0xff123456, 0x7f123456, 0x00123456, 0x80123456}, {1, 0, 0, 0}, {2, 0, 0, 0}, {3, 3, 3, 2}};
        int[] expected = {0x808080, 0, 0xffffff, 0x123456, 0, 1, 3};
        for (int index = 0; index < blocks.length; index++) {
            int[] target = {0x7f7f7f7f};
            SceneSupersampler.resolve(blocks[index], target, 1, 1, 2);
            check(target[0] == expected[index], "a 2x2 block averages each channel with rounding: block " + index
                    + " gave " + Integer.toHexString(target[0]));
        }
        for (int scale : new int[] {3, 4, 5, 8, 16}) {
            for (int value : new int[] {0xffffffff, 0xffffff, 0xff00ff, 0x00ff00, 0}) {
                int[] block = new int[scale * scale];
                Arrays.fill(block, value);
                int[] target = {0x7f7f7f7f};
                SceneSupersampler.resolve(block, target, 1, 1, scale);
                check(target[0] == (value & 0xffffff), "a uniform " + scale + "x block keeps its colour without "
                        + "carrying between channels: " + Integer.toHexString(value) + " gave " + Integer.toHexString(target[0]));
            }
        }
        Random random = new Random(377);
        int previousThreads = ParallelRasterizer.getThreadCount();
        try {
            for (int threads : new int[] {1, 4}) {
                ParallelRasterizer.setThreadCount(threads);
                for (int[] size : new int[][] {{1, 1}, {7, 5}, {3, 9}, {WIDTH, HEIGHT}}) {
                    for (int scale : new int[] {2, 3, 4, 5, 8}) {
                        int[] source = new int[size[0] * scale * size[1] * scale];
                        for (int index = 0; index < source.length; index++) source[index] = random.nextInt();
                        int[] target = new int[size[0] * size[1]];
                        Arrays.fill(target, 0x7f000000);
                        SceneSupersampler.resolve(source, target, size[0], size[1], scale);
                        check(Arrays.equals(target, reference(source, size[0], size[1], scale)),
                                "the filter matches a per-channel average at " + size[0] + "x" + size[1] + " and "
                                        + scale + "x with " + threads + " lanes");
                    }
                }
            }
        } finally {
            ParallelRasterizer.setThreadCount(previousThreads);
        }
    }

    private static int[] reference(int[] source, int width, int height, int scale) {
        int[] result = new int[width * height];
        int samples = scale * scale;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int[] sums = new int[3];
                for (int dy = 0; dy < scale; dy++) {
                    for (int dx = 0; dx < scale; dx++) {
                        int pixel = source[(y * scale + dy) * width * scale + x * scale + dx];
                        for (int channel = 0; channel < 3; channel++) sums[channel] += pixel >> (16 - channel * 8) & 0xff;
                    }
                }
                int value = 0;
                for (int channel = 0; channel < 3; channel++)
                    value = value << 8 | Math.round(sums[channel] / (float) samples);
                result[y * width + x] = value;
            }
        }
        return result;
    }

    private static void factorSelection() throws Exception {
        check(SceneSupersampler.factorFor(WIDTH, HEIGHT) == 1 && buffer() == null,
                "factor one keeps the original world pass and allocates nothing");
        check(SceneSupersampler.MAX_FACTOR == 4, "the desktop draws every factor the setting accepts");
        SceneSupersampler.setFactor(2);
        check(SceneSupersampler.factorFor(WIDTH, HEIGHT) == 2, "factor two applies to ordinary viewports");
        check(SceneSupersampler.factorFor(2048, 2048) == 2, "a scaled buffer at the pixel limit is allowed");
        check(SceneSupersampler.factorFor(2049, 2048) == 1, "a viewport above the pixel limit draws at factor one");
        SceneSupersampler.setFactor(4);
        int[][] ladder = {{WIDTH, HEIGHT, 4}, {1024, 1024, 4}, {1210, 833, 4}, {1400, 900, 3}, {1500, 1400, 2},
                {2560, 1369, 2}, {2049, 2048, 1}};
        for (int[] viewport : ladder)
            check(SceneSupersampler.factorFor(viewport[0], viewport[1]) == viewport[2],
                    "4x falls back to the largest factor that fits a " + viewport[0] + "x" + viewport[1] + " viewport");
        check(SceneSupersampler.factor() == 4, "a fallback keeps the selected factor");
        for (int invalid : new int[] {0, -1, SceneSupersampler.MAX_FACTOR + 1}) {
            try {
                SceneSupersampler.setFactor(invalid);
                throw new AssertionError("factor " + invalid + " was accepted");
            } catch (IllegalArgumentException expected) {
                check(SceneSupersampler.factor() == 4, "an invalid factor keeps the current one");
            }
        }
        SceneSupersampler.setFactor(1);
    }

    private static void stateRestore() throws Exception {
        JagImageProducer viewport = new JagImageProducer(WIDTH, HEIGHT, null);
        prepare(viewport);
        int[] offsets = ThreeDimensionalCanvas.lineOffsets;
        Model.mouseX = 17;
        Model.mouseY = -1;
        SceneGraph.anInt483 = 31;
        SceneGraph.anInt484 = 37;
        check(ThreeDimensionalCanvas.halfParentWidth == WIDTH / 2 && ThreeDimensionalCanvas.halfParentHeight == HEIGHT / 2,
                "the native projection centre is the viewport centre");
        boolean[] observed = new boolean[2];
        for (int pass = 0; pass < 2; pass++) {
            int current = pass;
            SceneSupersampler.render(viewport, 2, () -> {
                observed[current] = Drawable.width == WIDTH * 2 && Drawable.height == HEIGHT * 2
                        && Drawable.lastPixelX == WIDTH * 2 - 1 && Drawable.pixels != viewport.pixels
                        && ThreeDimensionalCanvas.lineOffsets[HEIGHT * 2 - 1] == (HEIGHT * 2 - 1) * WIDTH * 2
                        && ThreeDimensionalCanvas.halfParentWidth == WIDTH / 2 * 2
                        && ThreeDimensionalCanvas.halfParentHeight == HEIGHT / 2 * 2
                        && ThreeDimensionalCanvas.projectionScale == PROJECTION * 2
                        && Model.mouseX == 34 && Model.mouseY == -2
                        && SceneGraph.anInt483 == 62 && SceneGraph.anInt484 == 74
                        && SceneSupersampler.isActive()
                        && Arrays.stream(Drawable.pixels).allMatch(pixel -> pixel == 0);
                Arrays.fill(Drawable.pixels, 0x404040);
            });
            checkRestored(viewport, offsets);
            check(observed[current], "the pass sees a cleared, consistently scaled screen space (pass " + pass + ")");
            check(Arrays.stream(viewport.pixels).allMatch(pixel -> pixel == 0x404040),
                    "the filter writes every viewport pixel");
        }
        check(buffer().length == WIDTH * HEIGHT * 4, "the buffer is four times the viewport at 2x");
        try {
            SceneSupersampler.render(viewport, 2, () -> {
                throw new IllegalStateException("injected world failure");
            });
            throw new AssertionError("a failing world pass was hidden");
        } catch (IllegalStateException expected) {
            check(expected.getMessage().equals("injected world failure"), "the world failure reaches the caller");
        }
        checkRestored(viewport, offsets);

        int[] full = buffer();
        JagImageProducer resized = new JagImageProducer(100, 61, null);
        prepare(resized);
        boolean[] smaller = new boolean[1];
        SceneSupersampler.render(resized, 2, () -> smaller[0] = Drawable.width == 200 && Drawable.height == 122
                && ThreeDimensionalCanvas.lineOffsets.length == 122 && ThreeDimensionalCanvas.lineOffsets[121] == 121 * 200);
        check(buffer() == full && smaller[0] && Drawable.pixels == resized.pixels,
                "a smaller viewport reuses the buffer with line offsets for its own width");
        JagImageProducer larger = new JagImageProducer(WIDTH + 10, HEIGHT, null);
        prepare(larger);
        SceneSupersampler.render(larger, 2, () -> {
        });
        check(buffer().length == (WIDTH + 10) * HEIGHT * 4, "a larger viewport grows the buffer");
        prepare(resized);
        SceneSupersampler.setFactor(2);
        SceneSupersampler.setFactor(1);
        check(buffer() == null, "selecting factor one releases the buffer");

        prepare(viewport);
        int[] nativeOffsets = ThreeDimensionalCanvas.lineOffsets;
        boolean[] quadruple = new boolean[1];
        SceneSupersampler.render(viewport, 4, () -> quadruple[0] = Drawable.width == WIDTH * 4
                && Drawable.height == HEIGHT * 4 && ThreeDimensionalCanvas.lineOffsets[1] == WIDTH * 4
                && ThreeDimensionalCanvas.halfParentWidth == WIDTH / 2 * 4
                && ThreeDimensionalCanvas.halfParentHeight == HEIGHT / 2 * 4
                && ThreeDimensionalCanvas.projectionScale == PROJECTION * 4
                && Model.mouseX == 68 && Model.mouseY == -4 && SceneGraph.anInt483 == 124 && SceneGraph.anInt484 == 148);
        checkRestored(viewport, nativeOffsets);
        check(quadruple[0] && buffer().length == WIDTH * HEIGHT * 16, "a 4x pass scales screen space by four");
        prepare(resized);
        for (int scale : new int[] {0, 1}) {
            try {
                SceneSupersampler.render(resized, scale, () -> {
                });
                throw new AssertionError("render accepted factor " + scale);
            } catch (IllegalArgumentException expected) {
                check(Drawable.pixels == resized.pixels, "a rejected factor leaves the viewport bound");
            }
        }
    }

    private static void checkRestored(JagImageProducer viewport, int[] offsets) {
        check(Drawable.pixels == viewport.pixels && Drawable.width == WIDTH && Drawable.height == HEIGHT
                        && Drawable.lastPixelX == WIDTH - 1 && Drawable.halfWidthX == WIDTH / 2
                        && Drawable.endY == HEIGHT,
                "the native viewport is bound again");
        check(ThreeDimensionalCanvas.lineOffsets == offsets
                        && ThreeDimensionalCanvas.halfParentWidth == WIDTH / 2
                        && ThreeDimensionalCanvas.halfParentHeight == HEIGHT / 2
                        && ThreeDimensionalCanvas.projectionScale == PROJECTION,
                "line offsets, projection centre and projection scale are restored");
        check(Model.mouseX == 17 && Model.mouseY == -1 && SceneGraph.anInt483 == 31 && SceneGraph.anInt484 == 37,
                "the model mouse point and tile click point are restored");
        check(!SceneSupersampler.isActive(), "the pass is no longer active");
    }

    /**
     * Compares the area and centroid of a white triangle drawn natively and supersampled. The native projection
     * truncates each vertex by up to one pixel and the supersampled one by up to half a pixel, so centroids may differ
     * by less than one pixel.
     */
    private static void alignment() {
        JagImageProducer viewport = new JagImageProducer(WIDTH, HEIGHT, null);
        Model model = triangle(new int[] {-220, 0, 220}, new int[] {-220, 220, -220}, new int[] {0, 0, 0});
        for (int[] offset : new int[][] {{0, 0}, {-300, 100}, {350, -200}}) {
            double[] reference = null;
            for (int scale : new int[] {1, 2, 3, 4}) {
                prepare(viewport);
                Model.mouseX = -1;
                Model.mouseY = -1;
                draw(viewport, scale, () -> model.render(0, 0, 65536, 0, 65536, offset[0], offset[1], 1500, MODEL_ID));
                double[] moments = moments(viewport.pixels);
                if (reference == null) {
                    reference = moments;
                    check(reference[0] > 1000, "the alignment triangle is visible");
                    continue;
                }
                check(Math.abs(moments[0] - reference[0]) < reference[0] * 0.03,
                        "supersampling at " + scale + "x keeps the covered area: " + reference[0] + " and " + moments[0]);
                check(Math.abs(moments[1] - reference[1]) < 1 && Math.abs(moments[2] - reference[2]) < 1,
                        "supersampling at " + scale + "x keeps the triangle in place: " + Arrays.toString(reference)
                                + " and " + Arrays.toString(moments));
            }
        }
    }

    private static double[] moments(int[] pixels) {
        double area = 0;
        double x = 0;
        double y = 0;
        for (int index = 0; index < pixels.length; index++) {
            double weight = (pixels[index] & 0xff) / 255.0;
            area += weight;
            x += weight * (index % WIDTH);
            y += weight * (index / WIDTH);
        }
        return new double[] {area, x / area, y / area};
    }

    private static void modelPicking() {
        JagImageProducer viewport = new JagImageProducer(WIDTH, HEIGHT, null);
        Model large = triangle(new int[] {-500, 0, 500}, new int[] {-500, 500, -500}, new int[] {0, 0, 0});
        Model small = triangle(new int[] {-60, 0, 60}, new int[] {-60, 60, -60}, new int[] {0, 0, 0});
        int[][] corners = {{0, 0}, {WIDTH - 1, 0}, {0, HEIGHT - 1}, {WIDTH - 1, HEIGHT - 1}, {WIDTH / 2, 0},
                {0, HEIGHT / 2}, {WIDTH - 1, HEIGHT / 2}, {WIDTH / 2, HEIGHT - 1}};
        for (int[] point : corners) {
            for (int scale : new int[] {1, 2, 3, 4}) {
                check(hovered(viewport, large, 0, 100, 300, point[0], point[1], scale),
                        "a model covering the viewport is hovered at " + point[0] + "," + point[1] + " at " + scale + "x");
                check(!hovered(viewport, small, 0, 0, 1000, point[0], point[1], scale),
                        "a central model is not hovered at " + point[0] + "," + point[1] + " at " + scale + "x");
            }
        }
        for (int scale : new int[] {1, 2, 3, 4})
            check(hovered(viewport, small, 0, 0, 1000, WIDTH / 2, HEIGHT / 2 - 10, scale),
                    "a central model is hovered at the centre at " + scale + "x");
        for (int[] point : new int[][] {{-1, -1}, {-20, HEIGHT / 2}, {WIDTH + 20, HEIGHT / 2}, {WIDTH / 2, HEIGHT + 20}})
            for (int scale : FACTORS)
                check(hovered(viewport, large, 0, 100, 300, point[0], point[1], 1)
                                == hovered(viewport, large, 0, 100, 300, point[0], point[1], scale),
                        "a mouse outside the viewport picks alike at " + point[0] + "," + point[1] + " at " + scale + "x");

        // Models are picked only above their origin, so horizontal sweeps run 10 pixels above it.
        int depth = 1000;
        int[][] edges = {{8, HEIGHT / 2, 1, 0}, {WIDTH - 9, HEIGHT / 2, -1, 0}, {WIDTH / 2, 8, 0, 1},
                {WIDTH / 2, HEIGHT - 9, 0, -1}};
        for (int[] edge : edges) {
            int offsetX = (edge[0] - WIDTH / 2) * depth / PROJECTION;
            int offsetY = (edge[1] - HEIGHT / 2) * depth / PROJECTION;
            int hits = 0;
            int misses = 0;
            for (int step = -40; step <= 60; step++) {
                int x = edge[0] - 8 * edge[2] + step * edge[2];
                int y = edge[3] == 0 ? edge[1] - 10 : edge[1] - 8 * edge[3] + step * edge[3];
                boolean expected = hovered(viewport, small, offsetX, offsetY, depth, x, y, 1);
                if (expected != hovered(viewport, small, offsetX, offsetY, depth, x - 1, y, 1)
                        || expected != hovered(viewport, small, offsetX, offsetY, depth, x + 1, y, 1)
                        || expected != hovered(viewport, small, offsetX, offsetY, depth, x, y - 1, 1)
                        || expected != hovered(viewport, small, offsetX, offsetY, depth, x, y + 1, 1))
                    continue;
                for (int scale : FACTORS)
                    check(hovered(viewport, small, offsetX, offsetY, depth, x, y, scale) == expected,
                            "a model near the viewport edge is picked alike at " + x + "," + y + " at " + scale + "x");
                if (expected) hits++;
                else misses++;
            }
            check(hits > 5 && misses > 5, "edge picking covers hits and misses: " + hits + "/" + misses);
        }
    }

    private static boolean hovered(JagImageProducer viewport, Model model, int offsetX, int offsetY, int depth,
                                   int mouseX, int mouseY, int scale) {
        prepare(viewport);
        Model.mouseX = mouseX;
        Model.mouseY = mouseY;
        Model.hoveredCount = 0;
        Arrays.fill(Model.hoveredModels, -1);
        draw(viewport, scale, () -> model.render(0, 0, 65536, 0, 65536, offsetX, offsetY, depth, MODEL_ID));
        return Model.hoveredCount == 1 && Model.hoveredModels[0] == MODEL_ID;
    }

    private static void tilePicking() {
        JagImageProducer viewport = new JagImageProducer(WIDTH, HEIGHT, null);
        SceneGraph scene = new SceneGraph(new int[4][105][105], 104, 4, 104, (byte) 5);
        ScenegraphMember3 floor = new ScenegraphMember3(100, 100, 100, 100, -1, 0, true);
        check(scene.method285(300, 300, 0, 0, 1000, 0, 1000, 0),
                "the tile hit test survives cross products above the int range");

        SceneGraph.anInt470 = 52 * 128 + 64;
        SceneGraph.anInt471 = -600;
        SceneGraph.anInt472 = 48 * 128;
        int[][] grid = new int[17 * 15][];
        for (int x = 44, index = 0; x <= 60; x++)
            for (int y = 48; y <= 62; y++) grid[index++] = new int[] {x, y};
        int stable = 0;
        for (int[] point : edgePoints()) {
            long expected = clickedTile(viewport, scene, floor, grid, point[0], point[1], 1);
            check(expected != -1, "the tile grid covers the viewport at " + point[0] + "," + point[1]);
            if (expected != clickedTile(viewport, scene, floor, grid, point[0] - 1, point[1], 1)
                    || expected != clickedTile(viewport, scene, floor, grid, point[0] + 1, point[1], 1)
                    || expected != clickedTile(viewport, scene, floor, grid, point[0], point[1] - 1, 1)
                    || expected != clickedTile(viewport, scene, floor, grid, point[0], point[1] + 1, 1))
                continue;
            stable++;
            for (int scale : FACTORS)
                check(clickedTile(viewport, scene, floor, grid, point[0], point[1], scale) == expected,
                        "a tile near the viewport edge is clicked alike at " + point[0] + "," + point[1] + " at "
                                + scale + "x");
        }
        check(stable >= 20, "edge tile clicks are compared at enough points: " + stable);

        SceneGraph.anInt471 = -200;
        SceneGraph.anInt472 = 52 * 128 - 136;
        int[][] near = {{52, 52}};
        long tile = 52L << 32 | 52;
        int[] projected = projectedTileWidth(scene, floor);
        check(projected[0] > 250, "the near tile is large on screen: " + projected[0] + " native pixels");
        int clicks = 0;
        for (int y = projected[1] + 6; y < projected[2] - 6; y += 7) {
            for (int x = WIDTH / 2 - 60; x <= WIDTH / 2 + 60; x += 13) {
                for (int scale : new int[] {1, 2, 3, 4}) {
                    check(clickedTile(viewport, scene, floor, near, x, y, scale) == tile,
                            "a large tile close to the camera is clicked at " + x + "," + y + " at " + scale + "x");
                }
                clicks++;
            }
        }
        check(clicks > 100, "the near tile is clicked at many points: " + clicks);
    }

    private static int[][] edgePoints() {
        int[] xs = {0, 2, WIDTH / 4, WIDTH / 2, WIDTH * 3 / 4, WIDTH - 3, WIDTH - 1};
        int[] ys = {0, 2, HEIGHT / 4, HEIGHT / 2, HEIGHT * 3 / 4, HEIGHT - 3, HEIGHT - 1};
        int[][] points = new int[xs.length * 4 + ys.length * 4][];
        int index = 0;
        for (int x : xs) {
            points[index++] = new int[] {x, 0};
            points[index++] = new int[] {x, 2};
            points[index++] = new int[] {x, HEIGHT - 3};
            points[index++] = new int[] {x, HEIGHT - 1};
        }
        for (int y : ys) {
            points[index++] = new int[] {0, y};
            points[index++] = new int[] {2, y};
            points[index++] = new int[] {WIDTH - 3, y};
            points[index++] = new int[] {WIDTH - 1, y};
        }
        return points;
    }

    /**
     * Returns the near tile's widest projected row and its top and bottom rows, in native pixels.
     */
    private static int[] projectedTileWidth(SceneGraph scene, ScenegraphMember3 floor) {
        int[] pixels = new int[WIDTH * HEIGHT];
        Drawable.putPixels(WIDTH, HEIGHT, pixels);
        ThreeDimensionalCanvas.init3D(WIDTH, HEIGHT);
        ThreeDimensionalCanvas.projectionScale = PROJECTION;
        int[] palette = ThreeDimensionalCanvas.anIntArray1548;
        int[] previous = palette.clone();
        Arrays.fill(palette, FACE_COLOR);
        try {
            scene.method282(floor, 0, Model.sineTable[TILE_PITCH], Model.cosineTable[TILE_PITCH], 0, 65536, 52, 52);
        } finally {
            System.arraycopy(previous, 0, palette, 0, palette.length);
        }
        int widest = 0;
        int top = HEIGHT;
        int bottom = -1;
        for (int y = 0; y < HEIGHT; y++) {
            int count = 0;
            for (int x = 0; x < WIDTH; x++) if (pixels[y * WIDTH + x] == FACE_COLOR) count++;
            if (count > 0) {
                top = Math.min(top, y);
                bottom = Math.max(bottom, y);
            }
            widest = Math.max(widest, count);
        }
        return new int[] {widest, top, bottom};
    }

    private static long clickedTile(JagImageProducer viewport, SceneGraph scene, ScenegraphMember3 floor, int[][] tiles,
                                    int clickX, int clickY, int scale) {
        prepare(viewport);
        SceneGraph.aBoolean482 = true;
        SceneGraph.anInt483 = clickX;
        SceneGraph.anInt484 = clickY;
        SceneGraph.anInt485 = -1;
        SceneGraph.anInt486 = -1;
        int sine = Model.sineTable[TILE_PITCH];
        int cosine = Model.cosineTable[TILE_PITCH];
        draw(viewport, scale, () -> {
            for (int[] tile : tiles) scene.method282(floor, 0, sine, cosine, 0, 65536, tile[0], tile[1]);
        });
        SceneGraph.aBoolean482 = false;
        return SceneGraph.anInt485 == -1 ? -1 : (long) SceneGraph.anInt485 << 32 | SceneGraph.anInt486;
    }

    /**
     * Draws faces clipped at the near plane at 2x and compares them with the native frame. {@link Model#processFaces}
     * only draws models whose depth range fits its 1500 depth bins, about 530 units in every direction or 740 for a
     * flat model, which bounds how far to the side a clipped vertex can land. The last cases are models at that limit,
     * entirely off screen to the right. At an offset of 1050 the clipped edge is 33206 pixels wide at 2x, beyond the
     * 16.16 edge walkers, and without {@link ThreeDimensionalCanvas#MAX_EDGE_X} splitting it filled 35917 pixels.
     */
    private static void nearPlane() {
        JagImageProducer viewport = new JagImageProducer(WIDTH, HEIGHT, null);
        int[][] cases = {{100, 700, 200}, {300, 700, 200}, {500, 700, 200}, {700, 700, 200}, {700, 1000, 260},
                {700, 1050, 260}};
        for (int[] face : cases) {
            int reach = face[0];
            int offsetX = face[1];
            int depth = face[2];
            Model model = triangle(new int[] {-700, reach, -700}, new int[] {40, 0, -40},
                    new int[] {100, 10 - depth, 100});
            int[] reference = frame(viewport, model, offsetX, 0, depth, 1);
            int covered = 0;
            for (int pixel : reference) if ((pixel & 0xff) != 0) covered++;
            String name = "a near plane face reaching " + (offsetX + reach) + " units to the side";
            check(offsetX == 700 ? covered > WIDTH * HEIGHT / 10 : covered == 0,
                    name + " covers the expected native area: " + covered);
            for (int scale : FACTORS) {
                int different = strongDifferences(reference, frame(viewport, model, offsetX, 0, depth, scale));
                check(different <= 2 * (WIDTH + HEIGHT),
                        name + " has no stretched triangles at " + scale + "x: " + different + " pixels differ");
            }
        }
    }

    /**
     * Draws a large face beside the camera whose screen area at 4x is too big for an int cross product, which the model
     * back face test computes, and checks it covers what it covers natively. Two vertices are 1400 units to the side at
     * depth 50 and one is 400 units to the side at depth 500, so twice its area is about 1.43e8 at 1x and 2.28e9 at 4x,
     * above the 2.147e9 int limit. Only a strip near the right edge of the 1210x833 viewport is visible.
     */
    private static void backfaceOverflow() {
        int width = 1210;
        int height = 833;
        JagImageProducer viewport = new JagImageProducer(width, height, null);
        Model model = triangle(new int[] {500, -500, 500}, new int[] {-500, 500, 500}, new int[] {-225, 225, -225});
        int[] reference = frame(viewport, model, 900, -400, 275, 1);
        int covered = 0;
        for (int pixel : reference) if ((pixel & 0xff) != 0) covered++;
        check(covered > 5000, "the face beside the camera is visible natively: " + covered);
        for (int scale : FACTORS) {
            int different = strongDifferences(reference, frame(viewport, model, 900, -400, 275, scale));
            check(different <= covered / 10, "the face beside the camera keeps its facing at " + scale + "x: "
                    + different + " of " + covered + " pixels differ");
        }
    }

    private static int[] frame(JagImageProducer viewport, Model model, int offsetX, int offsetY, int depth, int scale) {
        prepare(viewport);
        Model.mouseX = -1;
        Model.mouseY = -1;
        draw(viewport, scale, () -> model.render(0, 0, 65536, 0, 65536, offsetX, offsetY, depth, MODEL_ID));
        return viewport.pixels.clone();
    }

    private static int strongDifferences(int[] reference, int[] frame) {
        int different = 0;
        for (int index = 0; index < reference.length; index++)
            if (Math.abs((reference[index] & 0xff) - (frame[index] & 0xff)) > 128) different++;
        return different;
    }

    /**
     * Draws a triangle with two vertices 40000 pixels off screen, wider than the 16.16 edge walkers hold, serially and
     * through the parallel rasterizer, and checks each row against the exact edge.
     */
    private static void oversizedTriangles() {
        int width = 400;
        int height = 240;
        int[] palette = ThreeDimensionalCanvas.anIntArray1548;
        int previousColor = palette[100];
        int previousThreads = ParallelRasterizer.getThreadCount();
        palette[100] = FACE_COLOR;
        try {
            for (int threads : new int[] {1, 4}) {
                for (boolean gouraud : new boolean[] {false, true}) {
                    int[] pixels = new int[width * height];
                    Drawable.putPixels(width, height, pixels);
                    ThreeDimensionalCanvas.init3D(width, height);
                    ThreeDimensionalCanvas.hClip = true;
                    ThreeDimensionalCanvas.anInt1531 = 0;
                    ParallelRasterizer.setThreadCount(threads);
                    ParallelRasterizer.begin(true, pixels, width, height, true);
                    if (gouraud)
                        ThreeDimensionalCanvas.gouraudTriangle(0, 0, 240, -40000, 300, 300, 100, 100, 100);
                    else
                        ThreeDimensionalCanvas.flatTriangle(0, 0, 240, -40000, 300, 300, FACE_COLOR);
                    ParallelRasterizer.end();
                    for (int y = 0; y < height; y++) {
                        int left = Math.max(0, -40000 + 40300 * y / 240);
                        int count = 0;
                        for (int x = 0; x < width; x++) if (pixels[y * width + x] == FACE_COLOR) count++;
                        check(Math.abs(count - (300 - left)) <= 2 && pixels[y * width + 300] != FACE_COLOR,
                                "an oversized " + (gouraud ? "Gouraud" : "flat") + " triangle covers row " + y
                                        + " with " + threads + " lanes: " + count + " pixels, expected " + (300 - left));
                    }
                }
            }
        } finally {
            palette[100] = previousColor;
            ParallelRasterizer.shutdown();
            ParallelRasterizer.setThreadCount(previousThreads);
        }
    }

    private static void resolveCost() {
        int width = 1280;
        int height = 720;
        int[] target = new int[width * height];
        Random random = new Random(1);
        int previousThreads = ParallelRasterizer.getThreadCount();
        try {
            for (int scale : FACTORS) {
                int[] source = new int[width * height * scale * scale];
                for (int index = 0; index < source.length; index++) source[index] = random.nextInt();
                for (int threads : new int[] {1, previousThreads}) {
                    ParallelRasterizer.setThreadCount(threads);
                    for (int warmup = 0; warmup < 20; warmup++)
                        SceneSupersampler.resolve(source, target, width, height, scale);
                    int runs = 50;
                    long started = System.nanoTime();
                    for (int run = 0; run < runs; run++) SceneSupersampler.resolve(source, target, width, height, scale);
                    double milliseconds = (System.nanoTime() - started) / 1_000_000.0 / runs;
                    System.out.printf("SceneSupersamplerTest: %dx resolve of 1280x720 with %d lanes takes %.3f ms%n",
                            scale, threads, milliseconds);
                }
            }
        } finally {
            ParallelRasterizer.setThreadCount(previousThreads);
            ParallelRasterizer.shutdown();
        }
    }

    private static Model triangle(int[] x, int[] y, int[] z) {
        Model model = new Model(-1);
        model.verticesCount = 3;
        model.verticesX = x;
        model.verticesY = y;
        model.verticesZ = z;
        model.faceCount = 1;
        model.faceIndicesX = new int[] {0};
        model.faceIndicesY = new int[] {1};
        model.faceIndicesZ = new int[] {2};
        model.faceRenderTypes = new int[] {1};
        model.faceColorsA = new int[] {1};
        model.faceColorsB = new int[] {1};
        model.faceColorsC = new int[] {1};
        model.calculateRadius();
        return model;
    }

    /**
     * Binds the viewport the way {@code client.drawGameViewport} does before the world pass.
     */
    private static void prepare(JagImageProducer viewport) {
        viewport.pushPixels();
        ThreeDimensionalCanvas.init3D(viewport.width, viewport.height);
        ThreeDimensionalCanvas.projectionScale = PROJECTION;
    }

    /**
     * Runs a world pass the way {@code client.drawGameViewport} does for the given factor.
     */
    private static void draw(JagImageProducer viewport, int scale, Runnable worldPass) {
        if (scale == 1) {
            Drawable.clearScreen();
            worldPass.run();
        } else {
            SceneSupersampler.render(viewport, scale, worldPass);
        }
    }

    private static int[] buffer() throws ReflectiveOperationException {
        Field pixels = SceneSupersampler.class.getDeclaredField("pixels");
        pixels.setAccessible(true);
        return (int[]) pixels.get(null);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
}
