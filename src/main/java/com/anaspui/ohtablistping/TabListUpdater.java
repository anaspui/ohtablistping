package com.anaspui.ohtablistping;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tab List Updater for OhTabListPing
 * Handles the core functionality of updating player ping displays in the tab list
 * 
 * Features:
 * - Retrieves ping for all online players
 * - Applies color-coded formatting based on thresholds
 * - Caches previous values to avoid unnecessary updates
 * - Handles name length limits gracefully
 * 
 * @author anaspui
 * @version 1.0.0
 */
public class TabListUpdater {
    
    private final OhTabListPing plugin;
    private final ConfigManager config;
    
    // Cache of previous ping values to avoid unnecessary updates
    // Key: Player UUID, Value: Last displayed ping value
    private final Map<UUID, Integer> pingCache;
    
    // Scheduled task reference for cleanup
    private BukkitTask updateTask;
    
    /**
     * Constructor - initializes the tab list updater
     * @param plugin The main plugin instance
     * @param config The configuration manager
     */
    public TabListUpdater(OhTabListPing plugin, ConfigManager config) {
        this.plugin = plugin;
        this.config = config;
        this.pingCache = new HashMap<>();
    }
    
    /**
     * Start the scheduled ping update task
     */
    public void startUpdateTask() {
        int interval = config.getUpdateInterval();
        boolean async = config.isAsyncUpdates();
        
        if (async) {
            // Run asynchronously to prevent main thread blocking
            updateTask = Bukkit.getScheduler().runTaskTimerAsynchronously(plugin, 
                this::updateAllPlayers, 20L, interval);
            plugin.getLogger().info("Started async ping updates (interval: " + interval + " ticks)");
        } else {
            // Run synchronously (not recommended for production)
            updateTask = Bukkit.getScheduler().runTaskTimer(plugin, 
                this::updateAllPlayers, 20L, interval);
            plugin.getLogger().info("Started sync ping updates (interval: " + interval + " ticks)");
        }
    }
    
    /**
     * Stop the scheduled ping update task
     */
    public void stopUpdateTask() {
        if (updateTask != null) {
            updateTask.cancel();
            updateTask = null;
            plugin.getLogger().info("Stopped ping update task");
        }
    }
    
    /**
     * Update ping display for all online players
     * This method is called periodically by the scheduled task
     */
    private void updateAllPlayers() {
        try {
            // Get all online players
            for (Player player : Bukkit.getOnlinePlayers()) {
                updatePlayerPing(player);
            }
        } catch (Exception e) {
            // Catch any exceptions to prevent task from breaking
            plugin.getLogger().warning("Error updating player pings: " + e.getMessage());
            if (config.isDebug()) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Update the tab list display for a specific player
     * @param player The player to update
     */
    public void updatePlayerPing(Player player) {
        if (player == null || !player.isOnline()) {
            return; // Skip null or offline players
        }
        
        try {
            UUID uuid = player.getUniqueId();
            int currentPing = player.getPing();
            
            // Check if update is needed based on threshold
            if (shouldUpdate(uuid, currentPing)) {
                // Generate formatted display name
                String displayName = formatDisplayName(player, currentPing);
                
                // Update tab list display name (must be done on main thread)
                Bukkit.getScheduler().runTask(plugin, () -> {
                    try {
                        player.setPlayerListName(displayName);
                        
                        if (config.isDebug()) {
                            plugin.getLogger().info("Updated " + player.getName() + ": " + currentPing + "ms");
                        }
                    } catch (Exception e) {
                        plugin.getLogger().warning("Failed to update tab list for " + player.getName() + ": " + e.getMessage());
                    }
                });
                
                // Update cache
                pingCache.put(uuid, currentPing);
            }
        } catch (Exception e) {
            plugin.getLogger().warning("Error updating ping for " + player.getName() + ": " + e.getMessage());
            if (config.isDebug()) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Determine if a player's display should be updated
     * @param uuid Player UUID
     * @param currentPing Current ping value
     * @return true if update is needed, false otherwise
     */
    private boolean shouldUpdate(UUID uuid, int currentPing) {
        // Always update if no cached value exists
        if (!pingCache.containsKey(uuid)) {
            return true;
        }
        
        int cachedPing = pingCache.get(uuid);
        int threshold = config.getUpdateThreshold();
        
        // Update if ping changed by more than threshold
        return Math.abs(currentPing - cachedPing) >= threshold;
    }
    
    /**
     * Format the display name with ping information
     * @param player The player
     * @param ping The ping value
     * @return Formatted display name string
     */
    private String formatDisplayName(Player player, int ping) {
        String format = config.getPingFormat();
        String color = config.getColorForPing(ping);
        String playerName = player.getName();
        
        // Replace placeholders
        String displayName = format
            .replace("{player}", playerName)
            .replace("{ping}", String.valueOf(ping))
            .replace("{color}", color);
        
        // Ensure display name doesn't exceed Minecraft's limits
        // Tab list names have a soft limit around 16 characters for legacy formatting
        // Modern servers support longer names, but we'll truncate if needed
        if (displayName.length() > 64) {
            displayName = displayName.substring(0, 64);
            if (config.isDebug()) {
                plugin.getLogger().warning("Display name truncated for " + playerName + " (too long)");
            }
        }
        
        return displayName;
    }
    
    /**
     * Reset a player's tab list name to default
     * @param player The player to reset
     */
    public void resetPlayerName(Player player) {
        if (player != null && player.isOnline()) {
            try {
                player.setPlayerListName(null); // Reset to default (player's username)
                pingCache.remove(player.getUniqueId());
                
                if (config.isDebug()) {
                    plugin.getLogger().info("Reset tab list name for " + player.getName());
                }
            } catch (Exception e) {
                plugin.getLogger().warning("Failed to reset tab list for " + player.getName() + ": " + e.getMessage());
            }
        }
    }
    
    /**
     * Clear all cached data
     */
    public void clearCache() {
        pingCache.clear();
        if (config.isDebug()) {
            plugin.getLogger().info("Cleared ping cache");
        }
    }
    
    /**
     * Get the number of cached players
     * @return Cache size
     */
    public int getCacheSize() {
        return pingCache.size();
    }
}
