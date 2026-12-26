package dev.flickcape;

import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    public static final CapeSim.Settings VALUES = load();
    /** Leave the cape alone if another mod already animates it. */
    public static final boolean OTHER_CAPE_MOD = FabricLoader.getInstance().isModLoaded("waveycapes");

    private static CapeSim.Settings load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve("flickcape.json");
        var gson = new GsonBuilder().setPrettyPrinting().create();
        try {
            if (Files.exists(file)) {
                CapeSim.Settings read = gson.fromJson(Files.readString(file), CapeSim.Settings.class);
                if (read != null) return read;
            } else {
                Files.writeString(file, gson.toJson(new CapeSim.Settings()));
            }
        } catch (Exception e) {
            System.err.println("[flickcape] Bad config, using defaults: " + e);
        }
        return new CapeSim.Settings();
    }
}
