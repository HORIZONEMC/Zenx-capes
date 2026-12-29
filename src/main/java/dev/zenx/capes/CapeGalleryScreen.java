package dev.zenx.capes;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import java.io.IOException;

public final class CapeGalleryScreen extends Screen {
    public CapeGalleryScreen() {
        super(Component.literal("§lZENX // CAPE SYSTEM"));
    }

    @Override
    protected void init() {
        int x = width / 2 - 104;
        int y = Math.max(34, height / 2 - 66);

        addRenderableWidget(Button.builder(
            Component.literal("§c§lZENX CYBER GLITCH" + mark("cyber_glitch")),
            b -> choose("cyber_glitch")
        ).bounds(x, y, 208, 22).build());
        y += 27;

        addRenderableWidget(Button.builder(
            Component.literal("§5§lVIOLET PULSE" + mark("violet_pulse")),
            b -> choose("violet_pulse")
        ).bounds(x, y, 208, 22).build());
        y += 27;

        addRenderableWidget(Button.builder(
            Component.literal("§4§lCRIMSON" + mark("crimson")),
            b -> choose("crimson")
        ).bounds(x, y, 208, 22).build());
        y += 31;

        addRenderableWidget(Button.builder(Component.literal("§7Disable cape"), b -> choose(""))
            .bounds(x, y, 101, 20).build());
        addRenderableWidget(Button.builder(Component.literal("§aDone"), b -> onClose())
            .bounds(x + 107, y, 101, 20).build());
    }

    private String mark(String id) {
        return id.equals(ZenxCapes.selection().selected()) ? "  [EQUIPPED]" : "";
    }

    private void choose(String id) {
        try {
            ZenxCapes.selection().select(id);
            clearWidgets();
            init();
            if (minecraft != null && minecraft.player != null) {
                String label = id.isEmpty() ? "Cape disabled" : "Selected " + id;
                minecraft.player.displayClientMessage(Component.literal("§c[ZENX] §f" + label), true);
            }
        } catch (IOException e) {
            if (minecraft != null && minecraft.player != null)
                minecraft.player.displayClientMessage(Component.literal("§c[ZENX] Could not save cape selection"), false);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
