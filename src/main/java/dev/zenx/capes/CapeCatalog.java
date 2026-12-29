package dev.zenx.capes;

import java.util.List;

/** Original cape designs; official artwork requires appropriate rights. */
public final class CapeCatalog {
    public record Cape(String id, String name, boolean animated) {}
    public static final List<Cape> ALL = List.of(
        new Cape("cyber_glitch", "ZENX Cyber Glitch", true),
        new Cape("violet_pulse", "Violet Pulse", true),
        new Cape("crimson", "Crimson", false)
    );
    public static Cape find(String id) {
        return ALL.stream().filter(c -> c.id().equals(id)).findFirst().orElse(null);
    }
    private CapeCatalog() {}
}
