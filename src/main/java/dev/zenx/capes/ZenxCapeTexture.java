package dev.zenx.capes;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

/** Updates one small GPU texture on client ticks, never during the render pass. */
public final class ZenxCapeTexture {
    public static final Identifier TEXTURE_ID =
        Identifier.fromNamespaceAndPath("zenx_capes", "dynamic/cape");
    private static DynamicTexture texture;
    private static String lastCape = "";
    private static long lastFrame = Long.MIN_VALUE;

    public static void tick(Minecraft client) {
        if (client.player == null) return;
        String selected = ZenxCapes.selection() == null ? "" : ZenxCapes.selection().selected();
        if (selected.isEmpty()) return;

        CapeCatalog.Cape cape = CapeCatalog.find(selected);
        if (cape == null) return;

        long frame = cape.animated() ? client.player.tickCount / 4L : 0L;
        if (texture != null && selected.equals(lastCape) && frame == lastFrame) return;

        if (texture == null) {
            texture = new DynamicTexture("ZENX Capes", 64, 32, false);
            TextureManager manager = client.getTextureManager();
            manager.register(TEXTURE_ID, texture);
        }

        int[] pixels = CyberGlitch.frame(selected, frame);
        var image = texture.getPixels();
        if (image == null) return;
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                image.setPixel(x, y, pixels[y * 64 + x]);
            }
        }
        texture.upload();
        lastCape = selected;
        lastFrame = frame;
    }

    private ZenxCapeTexture() {}
}
