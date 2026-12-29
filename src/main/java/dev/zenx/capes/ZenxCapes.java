package dev.zenx.capes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRenderEvents;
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

        LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
            if (entityRenderer instanceof AvatarRenderer<?> avatarRenderer) {
                registrationHelper.register(new ZenxCapeLayer(avatarRenderer, context.getModelSet()));
            }
        });
        LivingEntityFeatureRenderEvents.ALLOW_CAPE_RENDER.register(state ->
            ZenxCapes.selection() == null || ZenxCapes.selection().selected().isEmpty()
        );

        ClientTickEvents.END_CLIENT_TICK.register(ZenxCapeTexture::tick);

        CapeCommands.register();
        LOG.info("ZENX Capes initialized. Press V to open the cape gallery.");
    }
}
