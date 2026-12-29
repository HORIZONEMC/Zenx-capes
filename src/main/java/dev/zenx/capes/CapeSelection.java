package dev.zenx.capes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Local selection only; not yet connected to the game renderer. */
public final class CapeSelection {
    private final Path file;
    private String selected = "";
    public CapeSelection(Path file) { this.file = file; }
    public void load() throws IOException {
        if (!Files.exists(file)) return;
        Properties p = new Properties();
        try (var in = Files.newInputStream(file)) { p.load(in); }
        String id = p.getProperty("cape", "");
        selected = CapeCatalog.find(id) == null ? "" : id;
    }
    public String selected() { return selected; }
    public void select(String id) throws IOException {
        if (!id.isEmpty() && CapeCatalog.find(id) == null)
            throw new IllegalArgumentException("Unknown cape");
        Properties p = new Properties();
        p.setProperty("cape", id);
        Files.createDirectories(file.getParent());
        try (var out = Files.newOutputStream(file)) { p.store(out, "ZENX Capes"); }
        selected = id;
    }
}
