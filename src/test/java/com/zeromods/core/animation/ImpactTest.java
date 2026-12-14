package com.zeromods.core.animation;

import java.util.*;

public final class ImpactTest {
    public static void main(String[] args) {
        var style = HexFieldPattern.Style.FIELD;
        var list = new ArrayList<>(List.of(new ImpactWaves.Wave(0, 0, 5)));
        var wave = new ImpactWaves(list);
        list.clear();
        float peak = wave.sample(5 * style.speed(), 0, style);
        if (peak != 1 - 5 / style.lifetime() || wave.sample(2, 2, style) != 0) throw new AssertionError();
        if (ImpactWaves.single(32, 0, 0).sample(0, 0, style) != 0) throw new AssertionError();
        int[] calls = {0};
        wave.rings(-1, 1, -1, 1, 5, style, (x,y,u,v,w,c,a) -> {
            if (!Float.isFinite(x + y + u + v) || a <= 0 || a > 1 || c != 5) throw new AssertionError();
            calls[0]++;
        });
        if (calls[0] != HexFieldPattern.RING_SEGMENTS * 2) throw new AssertionError();
        for (var mode : SphereFormation.values()) {
            if (PlanarProjection.style(mode.ordinal() + PlanarProjection.FIRST_PRESET) != mode) throw new AssertionError();
            for (boolean horizontal : List.of(false, true)) {
                var frame = new PlanarProjection.Frame(-4, 6, -5, 5, -4, -5, horizontal);
                if (PlanarProjection.coverage(mode, frame, 0, 0, 0) != 0
                        || PlanarProjection.coverage(mode, frame, 0, 0, 1) != 1) throw new AssertionError();
            }
        }
    }
}
