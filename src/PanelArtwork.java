import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Prepares resizable panel artwork with stronger local detail before it is scaled.
 *
 * @author lare96
 */
final class PanelArtwork {
    private static final int RGB_MASK = 0xffffff;
    private static final int OPAQUE_BLACK = 0xff000000;
    private final Map<IndexedSprite, RgbSprite> backdrops = new HashMap<>();
    private final Map<JagImageProducer, BufferedImage> framePieces = new HashMap<>();
    private final Map<RgbSprite, RgbSprite> sprites = new LinkedHashMap<>();

    void drawIndexed(IndexedSprite original, int x, int y, boolean parchment) {
        RgbSprite variant = backdrops.computeIfAbsent(original, sprite -> createBackdrop(sprite, parchment));
        variant.method461(y, x, -488);
    }

    void drawFrameRegion(Graphics2D target, JagImageProducer source, int x, int y, int left, int width) {
        BufferedImage variant = framePieces.computeIfAbsent(source, PanelArtwork::createFramePiece);
        target.drawImage(variant, x, y, x + width, y + source.height, left, 0, left + width, source.height, null);
    }

    RgbSprite sharpenedSprite(RgbSprite original) {
        RgbSprite variant = sprites.get(original);
        if (variant != null) return variant;
        variant = new RgbSprite(original.width_1490, original.height_1491);
        variant.attrib_492 = original.attrib_492;
        variant.attrib_1493 = original.attrib_1493;
        variant.width_1494 = original.width_1494;
        variant.height_1495 = original.height_1495;
        System.arraycopy(original.pixels_1489, 0, variant.pixels_1489, 0, variant.pixels_1489.length);
        sharpen(variant.pixels_1489, original.pixels_1489, variant.width_1490, variant.height_1491, false);
        if (sprites.size() >= 128) sprites.remove(sprites.keySet().iterator().next());
        sprites.put(original, variant);
        return variant;
    }

    private static RgbSprite createBackdrop(IndexedSprite source, boolean parchment) {
        RgbSprite variant = new RgbSprite(source.width_1518, source.height_1519);
        variant.attrib_492 = source.offsetX_1520;
        variant.attrib_1493 = source.offsetY_1521;
        for (int i = 0; i < source.pixels_1516.length; i++) {
            int index = source.pixels_1516[i] & 255;
            if (index != 0) variant.pixels_1489[i] = OPAQUE_BLACK | source.pixelColours_1517[index];
        }
        sharpen(variant.pixels_1489, variant.pixels_1489.clone(), variant.width_1490, variant.height_1491, parchment);
        return variant;
    }

    private static BufferedImage createFramePiece(JagImageProducer source) {
        BufferedImage image = new BufferedImage(source.width, source.height, BufferedImage.TYPE_INT_RGB);
        int[] output = ((DataBufferInt) image.getRaster().getDataBuffer()).getData();
        System.arraycopy(source.pixels, 0, output, 0, output.length);
        sharpen(output, source.pixels, source.width, source.height, false);
        return image;
    }

    private static void sharpen(int[] output, int[] original, int width, int height, boolean parchment) {
        int[] light = new int[width * height];
        for (int i = 0; i < light.length; i++) {
            light[i] = (channel(original[i], 16) + 2 * channel(original[i], 8) + channel(original[i], 0)) / 4;
        }
        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                int i = x + y * width;
                int color = original[i];
                int center = light[i];
                int left = light[i - 1], right = light[i + 1], above = light[i - width], below = light[i + width];
                if (color == 0 || original[i - 1] == 0 || original[i + 1] == 0
                        || original[i - width] == 0 || original[i + width] == 0) continue;
                int strongestEdge = Math.max(Math.max(Math.abs(center - left), Math.abs(center - right)),
                        Math.max(Math.abs(center - above), Math.abs(center - below)));
                // Taper the contrast gain near hard edges to avoid bright or dark halos.
                int edgeWeight = Math.clamp(60 - strongestEdge, 0, 30);
                int detail = 4 * center - left - right - above - below;
                int amount = parchment ? Math.clamp(detail * edgeWeight / 240, -6, 6)
                        : Math.clamp(detail * edgeWeight / 160, -12, 12);
                int shaded = (color & ~RGB_MASK) | level(color, 16, amount) | level(color, 8, amount) | level(color, 0, amount);
                output[i] = shaded == 0 ? 1 : shaded;
            }
        }
    }

    private static int channel(int color, int shift) {
        return color >>> shift & 255;
    }

    private static int level(int color, int shift, int amount) {
        return Math.clamp(channel(color, shift) + amount, 0, 255) << shift;
    }
}
