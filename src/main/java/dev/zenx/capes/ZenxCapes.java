package dev.zenx.capes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;
import java.io.IOException;
import java.util.logging.Logger;

public final class ZenxCapes implements ClientModInitializer {
    private static final Logger LOG = Logger.getLogger("ZENX Capes");
    private static CapeSelection selection;
    private static KeyMapping galleryKey;

    public static CapeSelection selection() { return selection; }

    @Override
    public void onInitializeClient() {
        selection = new CapeSelection(FabricLoader.getInstance().getConfigDir()
            .resolve("zenx-capes.properties"));
        try {
            selection.load();
        } catch (IOException e) {
            LOG.warning("Could not load cape selection: " + e.getMessage());
        }

        galleryKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.zenx_capes.gallery",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (galleryKey.consumeClick()) {
                if (client.screen == null) {
                    client.setScreen(new CapeGalleryScreen());
                } else if (client.screen instanceof CapeGalleryScreen) {
                    client.setScreen(null);
                }
            }
        });

        CapeCommands.register();
        LOG.info("ZENX Capes initialized. Press V to open the cape gallery.");
    }
}
