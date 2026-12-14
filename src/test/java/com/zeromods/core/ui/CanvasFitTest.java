package com.zeromods.core.ui;

public final class CanvasFitTest {
    public static void main(String[] args) {
        for (int width : new int[]{320, 427, 511, 540, 720, 1280}) {
            var fit = CanvasFit.fit(width, width * 9 / 16, 540, 344, 4);
            double scale = fit.scale();
            for (int x = 0; x < 500; x++) {
                var r = CanvasFit.inside(scale, x, 7, 23, 21);
                if (r.x() < x * scale || r.x() + r.width() > (x + 23) * scale
                        || r.y() < 7 * scale || r.y() + r.height() > 28 * scale
                        || Math.abs(fit.pointer(x * scale) - x) > 1e-8) throw new AssertionError();
            }
        }
    }
}
