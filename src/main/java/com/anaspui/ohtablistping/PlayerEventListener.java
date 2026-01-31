package com.anaspui.ohtablistping;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Event Listener for OhTabListPing
 * Handles player join and quit events for proper tab list management
 * 
 * @author anaspui
 * @version 1.0.0
 */
public class PlayerEventListener implements Listener {
    
    private final OhTabListPing plugin;
    private final TabListUpdater tabListUpdater;
    private final ConfigManager config;
    
    /**
     * Constructor - initializes the event listener
     * @param plugin The main plugin instance
     * @param tabListUpdater The tab list updater instance
     * @param config The configuration manager
     */
    public PlayerEventListener(OhTabListPing plugin, TabListUpdater tabListUpdater, ConfigManager config) {
        this.plugin = plugin;
        this.tabListUpdater = tabListUpdater;
        this.config = config;
    }
    
    /**
     * Handle player join events
     * Set initial tab list display with ping when player joins
     * 
     * Priority: MONITOR - execute after other plugins to avoid conflicts
     * 
     * @param event The player join event
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerJoin(PlayerJoinEvent event) {
        try {
            // Schedule initial ping update after a short delay
            // This allows the player to fully connect and get accurate ping
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (event.getPlayer().isOnline()) {
                    tabListUpdater.updatePlayerPing(event.getPlayer());
                    
                    if (config.isDebug()) {
                        plugin.getLogger().info("Initial ping display set for " + event.getPlayer().getName());
                    }
                }
            }, 20L); // Wait 1 second (20 ticks) after join
            
        } catch (Exception e) {
            plugin.getLogger().warning("Error handling player join for " + event.getPlayer().getName() + ": " + e.getMessage());
            if (config.isDebug()) {
                e.printStackTrace();
            }
        }
    }
    
    /**
     * Handle player quit events
     * Clean up cached ping data when player leaves
     * 
     * Priority: MONITOR - execute after other plugins
     * 
     * @param event The player quit event
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        try {
            // Reset the player's tab list name (cleanup)
            tabListUpdater.resetPlayerName(event.getPlayer());
            
            if (config.isDebug()) {
                plugin.getLogger().info("Cleaned up ping data for " + event.getPlayer().getName());
            }
            
        } catch (Exception e) {
            plugin.getLogger().warning("Error handling player quit for " + event.getPlayer().getName() + ": " + e.getMessage());
            if (config.isDebug()) {
                e.printStackTrace();
            }
        }
    }
}
