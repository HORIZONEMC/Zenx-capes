package dev.zenx.capes;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import java.io.IOException;
import java.util.List;

public final class CapeGalleryScreen extends Screen {
    private static final int PAGE_SIZE = 6;
    private int page = 0;

    public CapeGalleryScreen() {
        super(Component.literal("§lZENX // CAPE SYSTEM"));
    }

    @Override
    protected void init() {
        CapeCatalog.refresh();
        List<CapeCatalog.Cape> capes = CapeCatalog.all();
        int pageCount = Math.max(1, (capes.size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page, pageCount - 1));
        int x = width / 2 - 125;
        int y = Math.max(28, height / 2 - 96);
        int start = page * PAGE_SIZE;
        int end = Math.min(capes.size(), start + PAGE_SIZE);

        for (int i = start; i < end; i++) {
            CapeCatalog.Cape cape = capes.get(i);
            String prefix = cape.id().equals(ZenxCapes.selection().selected()) ? "§a[EQUIPPED] " : "";
            String color = cape.textureFile() == null ? "§5" : "§b";
            addRenderableWidget(Button.builder(
                Component.literal(prefix + color + cape.name()),
                b -> choose(cape.id())
            ).bounds(x, y, 250, 20).build());
            y += 23;
        }

        y += 3;
        addRenderableWidget(Button.builder(Component.literal("§7Disable"), b -> choose(""))
            .bounds(x, y, 78, 20).build());
        addRenderableWidget(Button.builder(Component.literal("§e<"), b -> changePage(-1))
            .bounds(x + 83, y, 35, 20).build());
        addRenderableWidget(Button.builder(Component.literal("§f" + (page + 1) + "/" + pageCount), b -> {})
            .bounds(x + 122, y, 48, 20).build());
        addRenderableWidget(Button.builder(Component.literal("§e>"), b -> changePage(1))
            .bounds(x + 174, y, 35, 20).build());
        addRenderableWidget(Button.builder(Component.literal("§aDone"), b -> onClose())
            .bounds(x + 211, y, 39, 20).build());
    }

    private void changePage(int amount) {
        int pages = Math.max(1, (CapeCatalog.all().size() + PAGE_SIZE - 1) / PAGE_SIZE);
        page = Math.max(0, Math.min(page + amount, pages - 1));
        clearWidgets();
        init();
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
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, Component.literal("§7Drop 64x32 PNG capes into config/zenx-capes/official"), width / 2, 14, 0xFFFFFFFF);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
