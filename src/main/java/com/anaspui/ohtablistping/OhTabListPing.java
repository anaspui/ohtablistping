package com.anaspui.ohtablistping;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * OhTabListPing - Main Plugin Class
 * Displays player ping in the Minecraft tab list with color-coded formatting
 * 
 * Features:
 * - Real-time ping display in tab list
 * - Color-coded ping quality indicators
 * - Configurable update intervals and thresholds
 * - High-performance async updates
 * - Compatible with nickname and permission plugins
 * 
 * @author anaspui
 * @version 1.0.0
 * @see <a href="https://github.com/anaspui/ohtablistping">GitHub Repository</a>
 */
public class OhTabListPing extends JavaPlugin {
    
    // Plugin components
    private ConfigManager configManager;
    private TabListUpdater tabListUpdater;
    private PlayerEventListener eventListener;
    private ConfigCommand configCommand;
    
    // Plugin instance for static access
    private static OhTabListPing instance;
    
    /**
     * Plugin enable - called when the plugin is loaded
     * Initializes all components and starts the ping update system
     */
    @Override
    public void onEnable() {
        // Set instance
        instance = this;
        
        // ASCII art banner
        getLogger().info("╔═══════════════════════════════════╗");
        getLogger().info("║      OhTabListPing v1.0.0        ║");
        getLogger().info("║   Tab List Ping Display Plugin   ║");
        getLogger().info("║        by anaspui                ║");
        getLogger().info("╚═══════════════════════════════════╝");
        
        try {
            // Initialize configuration manager
            configManager = new ConfigManager(this);
            getLogger().info("✓ Configuration loaded successfully");
            
            // Initialize tab list updater
            tabListUpdater = new TabListUpdater(this, configManager);
            getLogger().info("✓ Tab list updater initialized");
            
            // Initialize and register event listener
            eventListener = new PlayerEventListener(this, tabListUpdater, configManager);
            Bukkit.getPluginManager().registerEvents(eventListener, this);
            getLogger().info("✓ Event listeners registered");
            
            // Register command executor
            configCommand = new ConfigCommand(this, configManager);
            getCommand("ohtablistping").setExecutor(configCommand);
            getCommand("ohtablistping").setTabCompleter(configCommand);
            getLogger().info("✓ Commands registered");
            
            // Start the scheduled ping update task
            tabListUpdater.startUpdateTask();
            getLogger().info("✓ Ping update task started");
            
            // Update ping for all currently online players
            // This handles server reloads where players are already connected
            Bukkit.getScheduler().runTaskLater(this, () -> {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    tabListUpdater.updatePlayerPing(player);
                }
                getLogger().info("✓ Updated ping for " + Bukkit.getOnlinePlayers().size() + " online player(s)");
            }, 20L);
            
            getLogger().info("╔═══════════════════════════════════╗");
            getLogger().info("║   OhTabListPing Enabled! ✓       ║");
            getLogger().info("╚═══════════════════════════════════╝");
            
        } catch (Exception e) {
            getLogger().severe("✗ Failed to enable OhTabListPing!");
            getLogger().severe("Error: " + e.getMessage());
            e.printStackTrace();
            
            // Disable plugin if initialization fails
            Bukkit.getPluginManager().disablePlugin(this);
        }
    }
    
    /**
     * Plugin disable - called when the plugin is unloaded
     * Cleans up all resources and resets player tab list names
     */
    @Override
    public void onDisable() {
        try {
            getLogger().info("Shutting down OhTabListPing...");
            
            // Stop the scheduled update task
            if (tabListUpdater != null) {
                tabListUpdater.stopUpdateTask();
                getLogger().info("✓ Stopped ping update task");
            }
            
            // Reset all player tab list names to default
            for (Player player : Bukkit.getOnlinePlayers()) {
                try {
                    if (tabListUpdater != null) {
                        tabListUpdater.resetPlayerName(player);
                    } else {
                        player.setPlayerListName(null); // Fallback reset
                    }
                } catch (Exception e) {
                    getLogger().warning("Failed to reset tab list for " + player.getName() + ": " + e.getMessage());
                }
            }
            getLogger().info("✓ Reset tab list for all players");
            
            // Clear cache
            if (tabListUpdater != null) {
                tabListUpdater.clearCache();
                getLogger().info("✓ Cleared ping cache");
            }
            
            getLogger().info("╔═══════════════════════════════════╗");
            getLogger().info("║   OhTabListPing Disabled! ✓      ║");
            getLogger().info("╚═══════════════════════════════════╝");
            
        } catch (Exception e) {
            getLogger().warning("Error during plugin shutdown: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Get the plugin instance
     * @return The plugin instance
     */
    public static OhTabListPing getInstance() {
        return instance;
    }
    
    /**
     * Get the configuration manager
     * @return The configuration manager
     */
    public ConfigManager getConfigManager() {
        return configManager;
    }
    
    /**
     * Get the tab list updater
     * @return The tab list updater
     */
    public TabListUpdater getTabListUpdater() {
        return tabListUpdater;
    }
    
    /**
     * Get the event listener
     * @return The event listener
     */
    public PlayerEventListener getEventListener() {
        return eventListener;
    }
    
    /**
     * Reload the plugin - stops update task, reloads config, and restarts task
     * Used by the reload command to apply new settings
     */
    public void reloadPlugin() {
        getLogger().info("Reloading plugin...");
        
        // Stop the current update task
        if (tabListUpdater != null) {
            tabListUpdater.stopUpdateTask();
        }
        
        // Reload configuration (already done by ConfigManager.reload())
        // Just need to restart the task with new settings
        
        // Restart the update task with new interval/async settings
        if (tabListUpdater != null) {
            tabListUpdater.startUpdateTask();
        }
        
        getLogger().info("Plugin reloaded successfully!");
    }
}
