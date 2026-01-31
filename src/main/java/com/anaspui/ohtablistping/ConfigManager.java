package com.anaspui.ohtablistping;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Configuration Manager for OhTabListPing
 * Handles loading, validation, and access to configuration values
 * 
 * @author anaspui
 * @version 1.0.0
 */
public class ConfigManager {
    
    private final JavaPlugin plugin;
    private FileConfiguration config;
    
    // Cached configuration values for performance
    private int updateInterval;
    private int updateThreshold;
    private String pingFormat;
    private boolean colorCodingEnabled;
    private String excellentColor;
    private String goodColor;
    private String acceptableColor;
    private String poorColor;
    private int excellentThreshold;
    private int goodThreshold;
    private int acceptableThreshold;
    private boolean asyncUpdates;
    private boolean debug;
    
    /**
     * Constructor - initializes the config manager
     * @param plugin The main plugin instance
     */
    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadConfiguration();
    }
    
    /**
     * Load and validate configuration from config.yml
     * Creates default config if it doesn't exist
     */
    public void loadConfiguration() {
        // Save default config if it doesn't exist
        plugin.saveDefaultConfig();
        
        // Reload config from disk
        plugin.reloadConfig();
        config = plugin.getConfig();
        
        // Load and validate all configuration values
        updateInterval = validatePositive(config.getInt("update-interval", 40), 40, "update-interval");
        updateThreshold = validateNonNegative(config.getInt("update-threshold", 5), 5, "update-threshold");
        pingFormat = config.getString("ping-format", "{player} §7[{color}{ping}ms§7]");
        
        // Color coding settings
        colorCodingEnabled = config.getBoolean("color-coding.enabled", true);
        excellentColor = config.getString("color-coding.colors.excellent", "§a");
        goodColor = config.getString("color-coding.colors.good", "§e");
        acceptableColor = config.getString("color-coding.colors.acceptable", "§6");
        poorColor = config.getString("color-coding.colors.poor", "§c");
        
        // Thresholds
        excellentThreshold = validatePositive(config.getInt("color-coding.thresholds.excellent", 50), 50, "excellent threshold");
        goodThreshold = validatePositive(config.getInt("color-coding.thresholds.good", 100), 100, "good threshold");
        acceptableThreshold = validatePositive(config.getInt("color-coding.thresholds.acceptable", 150), 150, "acceptable threshold");
        
        // Validate threshold ordering
        if (excellentThreshold >= goodThreshold || goodThreshold >= acceptableThreshold) {
            plugin.getLogger().warning("Invalid threshold ordering! Using defaults.");
            excellentThreshold = 50;
            goodThreshold = 100;
            acceptableThreshold = 150;
        }
        
        // Performance settings
        asyncUpdates = config.getBoolean("async-updates", true);
        debug = config.getBoolean("debug", false);
        
        if (debug) {
            plugin.getLogger().info("Configuration loaded:");
            plugin.getLogger().info("  Update Interval: " + updateInterval + " ticks");
            plugin.getLogger().info("  Update Threshold: " + updateThreshold + " ms");
            plugin.getLogger().info("  Format: " + pingFormat);
            plugin.getLogger().info("  Color Coding: " + colorCodingEnabled);
            plugin.getLogger().info("  Async Updates: " + asyncUpdates);
        }
    }
    
    /**
     * Reload configuration from disk
     */
    public void reload() {
        loadConfiguration();
        plugin.getLogger().info("Configuration reloaded successfully!");
    }
    
    /**
     * Validate that a value is positive, return default if invalid
     */
    private int validatePositive(int value, int defaultValue, String name) {
        if (value <= 0) {
            plugin.getLogger().warning("Invalid " + name + ": " + value + ". Using default: " + defaultValue);
            return defaultValue;
        }
        return value;
    }
    
    /**
     * Validate that a value is non-negative, return default if invalid
     */
    private int validateNonNegative(int value, int defaultValue, String name) {
        if (value < 0) {
            plugin.getLogger().warning("Invalid " + name + ": " + value + ". Using default: " + defaultValue);
            return defaultValue;
        }
        return value;
    }
    
    // ========================================
    // Getters for configuration values
    // ========================================
    
    public int getUpdateInterval() {
        return updateInterval;
    }
    
    public int getUpdateThreshold() {
        return updateThreshold;
    }
    
    public String getPingFormat() {
        return pingFormat;
    }
    
    public boolean isColorCodingEnabled() {
        return colorCodingEnabled;
    }
    
    public String getExcellentColor() {
        return excellentColor;
    }
    
    public String getGoodColor() {
        return goodColor;
    }
    
    public String getAcceptableColor() {
        return acceptableColor;
    }
    
    public String getPoorColor() {
        return poorColor;
    }
    
    public int getExcellentThreshold() {
        return excellentThreshold;
    }
    
    public int getGoodThreshold() {
        return goodThreshold;
    }
    
    public int getAcceptableThreshold() {
        return acceptableThreshold;
    }
    
    public boolean isAsyncUpdates() {
        return asyncUpdates;
    }
    
    public boolean isDebug() {
        return debug;
    }
    
    /**
     * Get the appropriate color code for a given ping value
     * @param ping The ping value in milliseconds
     * @return The color code string (e.g., "§a")
     */
    public String getColorForPing(int ping) {
        if (!colorCodingEnabled) {
            return "§f"; // White if color coding disabled
        }
        
        if (ping <= excellentThreshold) {
            return excellentColor;
        } else if (ping <= goodThreshold) {
            return goodColor;
        } else if (ping <= acceptableThreshold) {
            return acceptableColor;
        } else {
            return poorColor;
        }
    }
}
