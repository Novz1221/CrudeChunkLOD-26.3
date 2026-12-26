package com.novz1221.crude_chunks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class CrudeChunksConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("crude_chunks.json");
    private static CrudeChunksConfig instance;

    /** Master switch for the temporary coarse chunk rendering. */
    public boolean enabled = true;

    /** How long (in seconds) a newly loaded section renders as coarse 4x4x4 voxels. */
    public double crudeDurationSeconds = 3.0;

    /** Extra duration (in seconds) applied right after a teleport or dimension change. */
    public double teleportDurationSeconds = 5.0;

    /** Voxel downsample factor (4 = 4x4x4 blocks per coarse cube). Must be a power of two > 1. */
    public int voxelSize = 4;

    /** Pixelate block textures directly in the atlas (works with Sodium and vanilla). */
    public boolean pixelateBlocks = true;

    /** Resolution of each block face texture: 1 = single 1x1 pixel color, 16 = original. */
    public int blockTextureResolution = 1;

    /** Apply pixelation only to block/* sprites, leaving items/particles untouched. */
    public boolean pixelateOnlyBlocks = true;

    public static CrudeChunksConfig getInstance() {
        if (instance == null) {
            instance = load();
        }
        return instance;
    }

    private static CrudeChunksConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                CrudeChunksConfig config = GSON.fromJson(Files.readString(CONFIG_PATH), CrudeChunksConfig.class);
                if (config != null) {
                    config.voxelSize = Math.max(2, Math.min(8, config.voxelSize));
                    CrudeChunksMod.LOGGER.info("Loaded config from {}", CONFIG_PATH);
                    return config;
                }
            } catch (IOException | RuntimeException e) {
                CrudeChunksMod.LOGGER.error("Failed to load config", e);
            }
        }
        CrudeChunksConfig config = new CrudeChunksConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(this));
            CrudeChunksMod.LOGGER.info("Saved config to {}", CONFIG_PATH);
        } catch (IOException e) {
            CrudeChunksMod.LOGGER.error("Failed to save config", e);
        }
    }

    public long getDurationMs() {
        double seconds = enabled
                ? (CrudeChunkState.isTeleportRecovery() ? teleportDurationSeconds : crudeDurationSeconds)
                : 0.0;
        return (long) Math.max(0.0, seconds * 1000.0);
    }

    public int getCellShift() {
        return Integer.numberOfTrailingZeros(voxelSize);
    }

    public int getTextureResolution() {
        return Math.max(1, Math.min(16, blockTextureResolution));
    }
}
