package com.zeromods.core.client;

import com.zeromods.core.tutorial.TutorialPlaybackController;
import java.net.URI;
import java.util.Objects;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Optional external help supplied by the mod that owns the lesson. */
public record GuideLink(Component label, URI destination) {
    public GuideLink {
        Objects.requireNonNull(label);
        if (!"https".equalsIgnoreCase(destination.getScheme()) || destination.getHost() == null) {
            throw new IllegalArgumentException("Expected an HTTPS help link");
        }
    }

    Button button(Screen guide, TutorialPlaybackController playback, int x, int y) {
        return Button.builder(label, ignored -> confirm(guide, playback))
                .bounds(x, y, 68, 22)
                .tooltip(Tooltip.create(Component.literal(destination.toString())))
                .build();
    }

    private void confirm(Screen guide, TutorialPlaybackController playback) {
        Minecraft client = Minecraft.getInstance();
        boolean wasPaused = playback.paused();
        playback.setPaused(true);
        client.setScreen(new ConfirmLinkScreen(open -> {
            if (open) {
                Util.getPlatform().openUri(destination);
            } else {
                playback.setPaused(wasPaused);
            }
            client.setScreen(guide);
        }, destination.toString(), false));
    }
}
