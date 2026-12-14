package com.zeromods.core.tutorial;

import java.util.*;

public final class PlaybackTest {
    private static void require(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        double[] durations = {1, 1, 1, 1, 1, 2};
        var player = new TutorialPlaybackController(durations, 4);
        durations[4] = 0;
        player.onFrame(0);
        player.onFrame(100_000_000L);
        require(player.elapsedSeconds() == .1);
        player.onFrame(50_000_000L);
        player.onFrame(200_000_000L);
        require(player.elapsedSeconds() == .2);
        player.seek(.9);
        player.onFrame(1);
        player.onFrame(5_000_000_001L);
        require(player.sceneIndex() == 5 && player.chapterPage(5) == 1);
        require(Math.abs(player.elapsedSeconds() - .15) < 1e-8);
        player.seekAndPause(1.5);
        player.onFrame(6_000_000_000L);
        player.onFrame(7_000_000_000L);
        require(player.paused() && player.progress() == .75);
        player.togglePaused();
        player.onFrame(15_000_000_000L);
        require(player.progress() == .75);
        player.advance(1);
        require(player.paused() && player.progress() == 1);
        player.togglePaused();
        require(player.sceneIndex() == 5 && player.progress() == 0 && !player.paused());
        player.previous();
        require(player.sceneIndex() == 4 && player.chapterPage(5) == 0);
        player.seekAndPause(Double.NaN);
        require(!player.paused());
        var progress = new TutorialProgress();
        progress.restore(Map.of("a:one", 2));
        try { progress.restore(Map.of("a:two", 0)); throw new AssertionError(); }
        catch (IllegalArgumentException expected) {}
        require(progress.completed("a:one", 2) && !progress.completed("a:one", 3));
    }
}
