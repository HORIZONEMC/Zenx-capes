package dev.zenx.capes;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import java.io.IOException;

public final class CapeGalleryScreen extends Screen {
    public CapeGalleryScreen() { super(Component.literal("ZENX Cape Gallery")); }
    @Override protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 65;
        for (CapeCatalog.Cape cape : CapeCatalog.ALL) {
            String mark = cape.id().equals(ZenxCapes.selection().selected()) ? " [ON]" : "";
            addRenderableWidget(Button.builder(Component.literal(cape.name() + mark), b -> choose(cape.id()))
                .bounds(x, y, 200, 20).build());
            y += 24;
        }
        addRenderableWidget(Button.builder(Component.literal("Disable cape"), b -> choose(""))
            .bounds(x, y, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
            .bounds(x, y + 24, 200, 20).build());
    }
    private void choose(String id) {
        try {
            ZenxCapes.selection().select(id);
            clearWidgets();
            init();
        } catch (IOException e) {
            if (minecraft != null && minecraft.player != null)
                minecraft.player.displayClientMessage(Component.literal("Could not save cape selection"), false);
        }
    }
    @Override public boolean isPauseScreen() { return false; }
}
