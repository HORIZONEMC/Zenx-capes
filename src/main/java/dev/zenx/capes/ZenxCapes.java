package dev.zenx.capes;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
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
        CapeCommands.register();
        LOG.info("ZENX Capes initialized");
    }
}
