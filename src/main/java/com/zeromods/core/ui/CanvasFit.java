package com.zeromods.core.ui;
/** One transform for drawing and every pointer input, independent of Minecraft GUI scale. */
public record CanvasFit(double scale, int width, int height) {
    public static CanvasFit fit(int screenWidth, int screenHeight, int panelWidth, int panelHeight, int margin) {
        if (screenWidth <= 0 || screenHeight <= 0 || panelWidth <= 0 || panelHeight <= 0 || margin < 0)
            throw new IllegalArgumentException("Positive viewport and panel dimensions required");
        double scale = Math.min(1, Math.min(Math.max(1, screenWidth - margin * 2.0) / panelWidth,
                Math.max(1, screenHeight - margin * 2.0) / panelHeight));
        return new CanvasFit(scale, (int)(screenWidth / scale), (int)(screenHeight / scale));
    }
    /** Visible whole-pixel bounds for recipe browser exclusions and drop targets. */
    public record Bounds(int x, int y, int width, int height) {}

    public static Bounds inside(double scale, int x, int y, int width, int height) {
        if (!Double.isFinite(scale) || scale <= 0 || width < 0 || height < 0)
            throw new IllegalArgumentException("Invalid fitted rectangle");
        int left = (int) Math.ceil(x * scale);
        int top = (int) Math.ceil(y * scale);
        int right = (int) Math.floor((x + (double) width) * scale);
        int bottom = (int) Math.floor((y + (double) height) * scale);
        return new Bounds(left, top, Math.max(0, right - left), Math.max(0, bottom - top));
    }

    public double pointer(double coordinate) { return coordinate / scale; }
}
