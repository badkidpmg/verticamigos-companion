package com.verticamigos.companion.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CompanionConfigManager {
    public static final String FILE_NAME = "verticamigos-companion.json";
    private static final Logger LOGGER = LoggerFactory.getLogger("verticamigoscompanion");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static CompanionConfig config = new CompanionConfig();

    private CompanionConfigManager() {
    }

    public static void load() {
        Path path = configPath();
        if (!Files.exists(path)) {
            config = new CompanionConfig();
            save();
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            config = sanitize(GSON.fromJson(reader, CompanionConfig.class));
        } catch (Exception exception) {
            LOGGER.warn("Could not read {}; using default companion config", path, exception);
            config = new CompanionConfig();
        }
    }

    public static CompanionConfig get() {
        return config;
    }

    public static void save() {
        Path path = configPath();
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                GSON.toJson(config, writer);
            }
        } catch (IOException exception) {
            LOGGER.error("Could not save companion config to {}", path, exception);
        }
    }

    public static Path configPath() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    static CompanionConfig sanitize(CompanionConfig loaded) {
        if (loaded == null) {
            return new CompanionConfig();
        }
        if (loaded.slide == null) {
            loaded.slide = new CompanionConfig.Slide();
        }
        if (loaded.slide.hudMode == null) {
            loaded.slide.hudMode = SlideHudMode.CONTEXTUAL;
        }
        return loaded;
    }
}
