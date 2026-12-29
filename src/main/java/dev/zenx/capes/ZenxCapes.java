package dev.zenx.capes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRenderEvents;
import java.io.IOException;
import java.util.logging.Logger;

public final class ZenxCapes implements ClientModInitializer {
    private static final Logger LOG = Logger.getLogger("ZENX Capes");
    private static CapeSelection selection;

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
        LOG.info("ZENX Capes initialized. Use /zenxcapes gallery to open the cape gallery.");
    }
}
