package com.example.server;

import com.example.JitsuFight;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class ServerOptimizationConfig {

    private static final String FILE_NAME = "jitsufight-server.properties";

    private static volatile ServerOptimizationConfig instance = new ServerOptimizationConfig();

    private int statSyncIntervalTicks = 20;
    private int techniquePacketCooldownTicks = 2;
    private int techniquePacketBurstLimit = 12;
    private int techniquePacketWindowTicks = 20;
    private int techniqueClashCheckIntervalTicks = 2;
    private int maxOwnedProjectilesPerPlayer = 8;
    private int maxClonesPerPlayer = 5;
    private boolean fireballBlockDamage = false;
    private double serverParticleMultiplier = 0.45d;
    private boolean secondaryServerParticles = false;

    private ServerOptimizationConfig() {
    }

    public static void load() {
        ServerOptimizationConfig loaded = new ServerOptimizationConfig();
        Path path = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
        Properties properties = new Properties();

        if (Files.exists(path)) {
            try (InputStream inputStream = Files.newInputStream(path)) {
                properties.load(inputStream);
            } catch (IOException exception) {
                JitsuFight.LOGGER.warn("Failed to read server config {}, using defaults", path, exception);
            }
        }

        loaded.statSyncIntervalTicks = loaded.readInt(properties, "stat_sync_interval_ticks", loaded.statSyncIntervalTicks, 5, 200);
        loaded.techniquePacketCooldownTicks = loaded.readInt(properties, "technique_packet_cooldown_ticks", loaded.techniquePacketCooldownTicks, 0, 20);
        loaded.techniquePacketBurstLimit = loaded.readInt(properties, "technique_packet_burst_limit", loaded.techniquePacketBurstLimit, 2, 100);
        loaded.techniquePacketWindowTicks = loaded.readInt(properties, "technique_packet_window_ticks", loaded.techniquePacketWindowTicks, 5, 200);
        loaded.techniqueClashCheckIntervalTicks = loaded.readInt(properties, "technique_clash_check_interval_ticks", loaded.techniqueClashCheckIntervalTicks, 1, 20);
        loaded.maxOwnedProjectilesPerPlayer = loaded.readInt(properties, "max_owned_projectiles_per_player", loaded.maxOwnedProjectilesPerPlayer, 1, 64);
        loaded.maxClonesPerPlayer = loaded.readInt(properties, "max_clones_per_player", loaded.maxClonesPerPlayer, 1, 16);
        loaded.fireballBlockDamage = loaded.readBoolean(properties, "fireball_block_damage", loaded.fireballBlockDamage);
        loaded.serverParticleMultiplier = loaded.readDouble(properties, "server_particle_multiplier", loaded.serverParticleMultiplier, 0.0d, 1.0d);
        loaded.secondaryServerParticles = loaded.readBoolean(properties, "secondary_server_particles", loaded.secondaryServerParticles);

        loaded.writeDefaults(path);
        instance = loaded;
        JitsuFight.LOGGER.info(
                "Loaded server optimization config: sync={}t, packetCooldown={}t, burst={}/{}t, clash={}t, projectiles={}, clones={}, fireballBlockDamage={}, particleMultiplier={}, secondaryParticles={}",
                loaded.statSyncIntervalTicks,
                loaded.techniquePacketCooldownTicks,
                loaded.techniquePacketBurstLimit,
                loaded.techniquePacketWindowTicks,
                loaded.techniqueClashCheckIntervalTicks,
                loaded.maxOwnedProjectilesPerPlayer,
                loaded.maxClonesPerPlayer,
                loaded.fireballBlockDamage,
                loaded.serverParticleMultiplier,
                loaded.secondaryServerParticles
        );
    }

    public static ServerOptimizationConfig get() {
        return instance;
    }

    public int statSyncIntervalTicks() {
        return statSyncIntervalTicks;
    }

    public int techniquePacketCooldownTicks() {
        return techniquePacketCooldownTicks;
    }

    public int techniquePacketBurstLimit() {
        return techniquePacketBurstLimit;
    }

    public int techniquePacketWindowTicks() {
        return techniquePacketWindowTicks;
    }

    public int techniqueClashCheckIntervalTicks() {
        return techniqueClashCheckIntervalTicks;
    }

    public int maxOwnedProjectilesPerPlayer() {
        return maxOwnedProjectilesPerPlayer;
    }

    public int maxClonesPerPlayer() {
        return maxClonesPerPlayer;
    }

    public boolean fireballBlockDamage() {
        return fireballBlockDamage;
    }

    public int scaleServerParticles(int baseCount) {
        return Math.max(0, (int) Math.round(baseCount * serverParticleMultiplier));
    }

    public boolean secondaryServerParticles() {
        return secondaryServerParticles;
    }

    private int readInt(Properties properties, String key, int defaultValue, int minValue, int maxValue) {
        String rawValue = properties.getProperty(key);
        if (rawValue == null || rawValue.isBlank()) {
            return defaultValue;
        }
        try {
            return Math.max(minValue, Math.min(maxValue, Integer.parseInt(rawValue.trim())));
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private double readDouble(Properties properties, String key, double defaultValue, double minValue, double maxValue) {
        String rawValue = properties.getProperty(key);
        if (rawValue == null || rawValue.isBlank()) {
            return defaultValue;
        }
        try {
            return Math.max(minValue, Math.min(maxValue, Double.parseDouble(rawValue.trim())));
        } catch (NumberFormatException exception) {
            return defaultValue;
        }
    }

    private boolean readBoolean(Properties properties, String key, boolean defaultValue) {
        String rawValue = properties.getProperty(key);
        if (rawValue == null || rawValue.isBlank()) {
            return defaultValue;
        }
        return Boolean.parseBoolean(rawValue.trim());
    }

    private void writeDefaults(Path path) {
        Properties properties = new Properties();
        properties.setProperty("stat_sync_interval_ticks", Integer.toString(statSyncIntervalTicks));
        properties.setProperty("technique_packet_cooldown_ticks", Integer.toString(techniquePacketCooldownTicks));
        properties.setProperty("technique_packet_burst_limit", Integer.toString(techniquePacketBurstLimit));
        properties.setProperty("technique_packet_window_ticks", Integer.toString(techniquePacketWindowTicks));
        properties.setProperty("technique_clash_check_interval_ticks", Integer.toString(techniqueClashCheckIntervalTicks));
        properties.setProperty("max_owned_projectiles_per_player", Integer.toString(maxOwnedProjectilesPerPlayer));
        properties.setProperty("max_clones_per_player", Integer.toString(maxClonesPerPlayer));
        properties.setProperty("fireball_block_damage", Boolean.toString(fireballBlockDamage));
        properties.setProperty("server_particle_multiplier", Double.toString(serverParticleMultiplier));
        properties.setProperty("secondary_server_particles", Boolean.toString(secondaryServerParticles));

        try {
            Files.createDirectories(path.getParent());
            try (OutputStream outputStream = Files.newOutputStream(path)) {
                properties.store(outputStream, "JitsuFight server optimization settings");
            }
        } catch (IOException exception) {
            JitsuFight.LOGGER.warn("Failed to write server config {}", path, exception);
        }
    }
}
