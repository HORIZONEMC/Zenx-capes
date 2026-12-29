package dev.zenx.capes;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.nio.file.Files;

/** Updates the cape GPU texture on client ticks, never during the render pass. */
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

        int[] pixels;
        if (cape.textureFile() != null) {
            try (var input = Files.newInputStream(cape.textureFile());
                 NativeImage source = NativeImage.read(input)) {
                if (source.getWidth() != 64 || source.getHeight() != 32) {
                    lastCape = "";
                    return;
                }
                pixels = new int[64 * 32];
                for (int y = 0; y < 32; y++) {
                    for (int x = 0; x < 64; x++) {
                        pixels[y * 64 + x] = source.getPixel(x, y);
                    }
                }
            } catch (IOException e) {
                lastCape = "";
                return;
            }
        } else {
            pixels = CyberGlitch.frame(selected, frame);
        }

        var target = texture.getPixels();
        if (target == null) return;
        for (int y = 0; y < 32; y++) {
            for (int x = 0; x < 64; x++) {
                target.setPixel(x, y, pixels[y * 64 + x]);
            }
        }
        texture.upload();
        lastCape = selected;
        lastFrame = frame;
    }

    private ZenxCapeTexture() {}
}
