package dev.zenx.capes;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.Component;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import com.mojang.brigadier.arguments.StringArgumentType;
import java.io.IOException;

public final class CapeCommands {
    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registry) ->
            dispatcher.register(literal("zenxcapes")
                .then(literal("gallery").executes(ctx -> {
                    var client = net.minecraft.client.Minecraft.getInstance();
                    client.execute(() -> client.setScreen(new CapeGalleryScreen()));
                    return 1;
                }))
                .executes(ctx -> {
                    ctx.getSource().sendFeedback(Component.literal("ZENX Capes: " +
                        CapeCatalog.all().stream().map(CapeCatalog.Cape::id).toList() +
                        " | Selected: " + ZenxCapes.selection().selected() +
                        " | /zenxcapes select <id> or /zenxcapes off"));
                    return 1;
                })
                .then(literal("select").then(argument("id", StringArgumentType.word())
                    .suggests((ctx, builder) -> {
                        CapeCatalog.all().forEach(c -> builder.suggest(c.id()));
                        return builder.buildFuture();
                    })
                    .executes(ctx -> select(ctx.getSource(), StringArgumentType.getString(ctx, "id")))))
                .then(literal("off").executes(ctx -> select(ctx.getSource(), "")))
            ));
    }
    private static int select(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, String id) {
        try {
            ZenxCapes.selection().select(id);
            source.sendFeedback(Component.literal("ZENX cape selection saved: " + (id.isEmpty() ? "off" : id)));
            return 1;
        } catch (IllegalArgumentException | IOException e) {
            source.sendError(Component.literal("Could not save cape: " + e.getMessage()));
            return 0;
        }
    }
    private CapeCommands() {}
}
