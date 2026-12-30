package net.mergemc.utilities.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;
import net.mergemc.utilities.MergeMCUtilitiesClient;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.AtomicMoveNotSupportedException;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("mergemc-utilities.json");
    private static ModConfig config = new ModConfig();

    private ConfigManager() {
    }

    public static ModConfig config() {
        return config;
    }

    public static void load() {
        if (!Files.exists(CONFIG_PATH)) {
            save();
            return;
        }
        try {
            ModConfig loaded = GSON.fromJson(Files.readString(CONFIG_PATH), ModConfig.class);
            config = loaded == null ? new ModConfig() : loaded;
            validate();
        } catch (IOException | JsonParseException exception) {
            MergeMCUtilitiesClient.LOGGER.error("Could not read config at {}", CONFIG_PATH, exception);
            config = new ModConfig();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Path temporaryPath = CONFIG_PATH.resolveSibling(CONFIG_PATH.getFileName() + ".tmp");
            Files.writeString(temporaryPath, GSON.toJson(config));
            try {
                Files.move(temporaryPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(temporaryPath, CONFIG_PATH, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException exception) {
            MergeMCUtilitiesClient.LOGGER.error("Could not save config at {}", CONFIG_PATH, exception);
        }
    }

    public static void reset() {
        config = new ModConfig();
        save();
    }

    private static void validate() {
        config = config == null ? new ModConfig() : config;
        if (config.notificationPosition == null) {
            config.notificationPosition = ModConfig.NotificationPosition.TOP_RIGHT;
        }
        config.soundVolume = clamp(config.soundVolume, 0.0F, 1.0F);
        config.notificationDurationSeconds = clamp(config.notificationDurationSeconds, 2, 30);
        config.commandDelaySeconds = clamp(config.commandDelaySeconds, 0, 30);
        config.commandCooldownSeconds = clamp(config.commandCooldownSeconds, 5, 600);
        config.freecamSpeed = Math.max(0.05D, Math.min(config.freecamSpeed, 2.0D));
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(value, max));
    }

    private static float clamp(float value, float min, float max) {
        if (!Float.isFinite(value)) {
            return min;
        }
        return Math.max(min, Math.min(value, max));
    }
}
