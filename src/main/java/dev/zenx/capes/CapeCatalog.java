package dev.zenx.capes;

import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Built-in ZENX capes plus user-supplied local official cape textures. */
public final class CapeCatalog {
    public record Cape(String id, String name, boolean animated, Path textureFile) {}
    public static final List<Cape> ALL = List.of(
        new Cape("cyber_glitch", "ZENX Cyber Glitch", true, null),
        new Cape("violet_pulse", "Violet Pulse", true, null),
        new Cape("crimson", "Crimson", false, null)
    );
    private static volatile List<Cape> cached = null;

    public static Path officialDirectory() {
        return FabricLoader.getInstance().getConfigDir().resolve("zenx-capes").resolve("official");
    }

    /** Refresh only when the gallery opens, not on every rendered frame. */
    public static List<Cape> all() {
        if (cached == null) refresh();
        return cached;
    }

    public static synchronized void refresh() {
        List<Cape> result = new ArrayList<>(ALL);
        Path directory = officialDirectory();
        try {
            Files.createDirectories(directory);
            try (var files = Files.list(directory)) {
                files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                    .sorted(Comparator.comparing(path -> path.getFileName().toString().toLowerCase(Locale.ROOT)))
                    .forEach(path -> {
                        String filename = path.getFileName().toString();
                        String base = filename.substring(0, filename.length() - 4);
                        String safeId = base.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_-]", "_");
                        String label = base.replace('_', ' ').replace('-', ' ');
                        result.add(new Cape("official_" + safeId, "Official: " + label, false, path));
                    });
            }
        } catch (IOException ignored) {
            // The built-in ZENX gallery remains available if local storage is unavailable.
        }
        cached = List.copyOf(result);
    }

    public static Cape find(String id) {
        return all().stream().filter(c -> c.id().equals(id)).findFirst().orElse(null);
    }
    private CapeCatalog() {}
}
