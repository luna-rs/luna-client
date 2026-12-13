import java.awt.Rectangle;

/**
 * Maps resizable interface geometry to a full-resolution drawable window.
 *
 * @author lare96
 */
record GameCanvasSize(int displayWidth, int displayHeight, int renderWidth, int renderHeight) {

    static GameCanvasSize fit(int width, int height, int percentage) {
        return fit(width, height, width, height, percentage);
    }

    static GameCanvasSize fit(int width, int height, int layoutWidth, int layoutHeight, int percentage) {
        double scale = Math.min(percentage / 100.0, Math.min(layoutWidth / (double) ClientLayout.FIXED_WIDTH,
                layoutHeight / (double) ClientLayout.FIXED_HEIGHT));
        if (scale <= 1.0) return new GameCanvasSize(width, height, layoutWidth, layoutHeight);

        int renderWidth = Math.max(ClientLayout.FIXED_WIDTH, (int) (layoutWidth / scale));
        int renderHeight = Math.max(ClientLayout.FIXED_HEIGHT, (int) (layoutHeight / scale));
        return new GameCanvasSize(width, height, renderWidth, renderHeight);
    }

    boolean scaled() {
        return renderWidth != displayWidth || renderHeight != displayHeight;
    }

    int renderX(int x) {
        return (int) Math.floorDiv((long) x * renderWidth, displayWidth);
    }

    int renderY(int y) {
        return (int) Math.floorDiv((long) y * renderHeight, displayHeight);
    }

    int displayX(int x) {
        return (int) Math.floorDiv((long) x * displayWidth + renderWidth - 1, renderWidth);
    }

    int displayY(int y) {
        return (int) Math.floorDiv((long) y * displayHeight + renderHeight - 1, renderHeight);
    }

    Rectangle displayArea(Rectangle logical) {
        int left = displayX(logical.x);
        int top = displayY(logical.y);
        return new Rectangle(left, top, displayX(logical.x + logical.width) - left,
                displayY(logical.y + logical.height) - top);
    }
}
