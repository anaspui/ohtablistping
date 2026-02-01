package com.anaspui.ohtablistping;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Command Handler for OhTabListPing Configuration
 * Provides in-game commands to view and modify plugin configuration
 * 
 * Commands:
 * - /otlp help - Show command help
 * - /otlp reload - Reload configuration
 * - /otlp list - List all config values
 * - /otlp get <key> - Get specific config value
 * - /otlp set <key> <value> - Set config value
 * 
 * @author anaspui
 * @version 1.0.0
 */
public class ConfigCommand implements CommandExecutor, TabCompleter {
    
    private final OhTabListPing plugin;
    private final ConfigManager configManager;
    
    // Valid config keys for tab completion and validation
    private static final List<String> CONFIG_KEYS = Arrays.asList(
        "update-interval",
        "update-threshold",
        "ping-format",
        "color-coding.enabled",
        "color-coding.colors.excellent",
        "color-coding.colors.good",
        "color-coding.colors.acceptable",
        "color-coding.colors.poor",
        "color-coding.thresholds.excellent",
        "color-coding.thresholds.good",
        "color-coding.thresholds.acceptable",
        "async-updates",
        "debug"
    );
    
    private static final List<String> SUBCOMMANDS = Arrays.asList(
        "help", "reload", "list", "get", "set"
    );
    
    /**
     * Constructor
     * @param plugin The main plugin instance
     * @param configManager The configuration manager
     */
    public ConfigCommand(OhTabListPing plugin, ConfigManager configManager) {
        this.plugin = plugin;
        this.configManager = configManager;
    }
    
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // No arguments - show help
        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }
        
        String subCommand = args[0].toLowerCase();
        
        switch (subCommand) {
            case "help":
                sendHelp(sender);
                return true;
                
            case "reload":
                return handleReload(sender);
                
            case "list":
                return handleList(sender);
                
            case "get":
                return handleGet(sender, args);
                
            case "set":
                return handleSet(sender, args);
                
            default:
                sender.sendMessage("§cUnknown subcommand: " + subCommand);
                sender.sendMessage("§eUse §6/" + label + " help §efor available commands");
                return true;
        }
    }
    
    /**
     * Handle the reload command
     */
    private boolean handleReload(CommandSender sender) {
        if (!sender.hasPermission("ohtablistping.reload")) {
            sender.sendMessage("§cYou don't have permission to reload the configuration!");
            return true;
        }
        
        try {
            sender.sendMessage("§eReloading OhTabListPing configuration...");
            
            // Reload configuration
            configManager.reload();
            
            // Restart the update task with new settings
            plugin.reloadPlugin();
            
            sender.sendMessage("§a✓ Configuration reloaded successfully!");
            sender.sendMessage("§aUpdate task restarted with new settings.");
            
        } catch (Exception e) {
            sender.sendMessage("§c✗ Failed to reload configuration!");
            sender.sendMessage("§c" + e.getMessage());
            plugin.getLogger().severe("Error reloading config: " + e.getMessage());
            e.printStackTrace();
        }
        
        return true;
    }
    
    /**
     * Handle the list command - shows all config values
     */
    private boolean handleList(CommandSender sender) {
        if (!sender.hasPermission("ohtablistping.view")) {
            sender.sendMessage("§cYou don't have permission to view the configuration!");
            return true;
        }
        
        sender.sendMessage("§6§l╔════════════════════════════════╗");
        sender.sendMessage("§6§l║  §eOhTabListPing Configuration  §6§l║");
        sender.sendMessage("§6§l╚════════════════════════════════╝");
        sender.sendMessage("");
        
        Map<String, String> values = configManager.getAllValues();
        
        sender.sendMessage("§e§l▸ Update Settings:");
        sender.sendMessage("  §7update-interval: §f" + values.get("update-interval"));
        sender.sendMessage("  §7update-threshold: §f" + values.get("update-threshold"));
        sender.sendMessage("");
        
        sender.sendMessage("§e§l▸ Display Format:");
        sender.sendMessage("  §7ping-format: §f" + values.get("ping-format"));
        sender.sendMessage("");
        
        sender.sendMessage("§e§l▸ Color Coding:");
        sender.sendMessage("  §7enabled: §f" + values.get("color-coding.enabled"));
        sender.sendMessage("  §7excellent: §f" + values.get("color-coding.colors.excellent") + " §7(≤ " + values.get("color-coding.thresholds.excellent") + "ms)");
        sender.sendMessage("  §7good: §f" + values.get("color-coding.colors.good") + " §7(≤ " + values.get("color-coding.thresholds.good") + "ms)");
        sender.sendMessage("  §7acceptable: §f" + values.get("color-coding.colors.acceptable") + " §7(≤ " + values.get("color-coding.thresholds.acceptable") + "ms)");
        sender.sendMessage("  §7poor: §f" + values.get("color-coding.colors.poor") + " §7(> " + values.get("color-coding.thresholds.acceptable") + "ms)");
        sender.sendMessage("");
        
        sender.sendMessage("§e§l▸ Performance:");
        sender.sendMessage("  §7async-updates: §f" + values.get("async-updates"));
        sender.sendMessage("  §7debug: §f" + values.get("debug"));
        sender.sendMessage("");
        
        return true;
    }
    
    /**
     * Handle the get command - shows specific config value
     */
    private boolean handleGet(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ohtablistping.view")) {
            sender.sendMessage("§cYou don't have permission to view the configuration!");
            return true;
        }
        
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /otlp get <key>");
            sender.sendMessage("§eAvailable keys: " + String.join(", ", CONFIG_KEYS));
            return true;
        }
        
        String key = args[1].toLowerCase();
        
        if (!CONFIG_KEYS.contains(key)) {
            sender.sendMessage("§cInvalid config key: " + key);
            sender.sendMessage("§eUse §6/otlp list §eto see all available keys");
            return true;
        }
        
        String value = configManager.getValue(key);
        sender.sendMessage("§6" + key + ": §f" + value);
        
        return true;
    }
    
    /**
     * Handle the set command - modifies config value
     */
    private boolean handleSet(CommandSender sender, String[] args) {
        if (!sender.hasPermission("ohtablistping.set")) {
            sender.sendMessage("§cYou don't have permission to modify the configuration!");
            return true;
        }
        
        if (args.length < 3) {
            sender.sendMessage("§cUsage: /otlp set <key> <value>");
            sender.sendMessage("§eExample: §6/otlp set update-interval 60");
            return true;
        }
        
        String key = args[1].toLowerCase();
        
        if (!CONFIG_KEYS.contains(key)) {
            sender.sendMessage("§cInvalid config key: " + key);
            sender.sendMessage("§eUse §6/otlp list §eto see all available keys");
            return true;
        }
        
        // Join remaining args for values that might contain spaces
        String value = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        
        try {
            // Set the value
            configManager.setValue(key, value);
            
            sender.sendMessage("§a✓ Set §6" + key + " §ato: §f" + value);
            sender.sendMessage("§eRestarting update task with new settings...");
            
            // Restart the update task if needed
            plugin.reloadPlugin();
            
            sender.sendMessage("§a✓ Changes applied successfully!");
            sender.sendMessage("§7Note: Changes are saved to config.yml");
            
        } catch (IllegalArgumentException e) {
            sender.sendMessage("§c✗ Invalid value for " + key + ": " + e.getMessage());
        } catch (Exception e) {
            sender.sendMessage("§c✗ Failed to set value: " + e.getMessage());
            plugin.getLogger().severe("Error setting config value: " + e.getMessage());
            e.printStackTrace();
        }
        
        return true;
    }
    
    /**
     * Send help message
     */
    private void sendHelp(CommandSender sender) {
        sender.sendMessage("§6§l╔════════════════════════════════╗");
        sender.sendMessage("§6§l║     §eOhTabListPing Commands    §6§l║");
        sender.sendMessage("§6§l╚════════════════════════════════╝");
        sender.sendMessage("");
        sender.sendMessage("§e/otlp help §7- Show this help message");
        sender.sendMessage("§e/otlp reload §7- Reload configuration from disk");
        sender.sendMessage("§e/otlp list §7- List all configuration values");
        sender.sendMessage("§e/otlp get <key> §7- Get a specific config value");
        sender.sendMessage("§e/otlp set <key> <value> §7- Set a config value");
        sender.sendMessage("");
        sender.sendMessage("§7Examples:");
        sender.sendMessage("  §6/otlp get update-interval");
        sender.sendMessage("  §6/otlp set update-interval 60");
        sender.sendMessage("  §6/otlp set debug true");
        sender.sendMessage("");
    }
    
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();
        
        if (args.length == 1) {
            // Suggest subcommands
            return SUBCOMMANDS.stream()
                .filter(s -> s.startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
        }
        
        if (args.length == 2) {
            String subCommand = args[0].toLowerCase();
            
            // Suggest config keys for get and set commands
            if (subCommand.equals("get") || subCommand.equals("set")) {
                return CONFIG_KEYS.stream()
                    .filter(k -> k.startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
            }
        }
        
        if (args.length == 3 && args[0].equalsIgnoreCase("set")) {
            String key = args[1].toLowerCase();
            
            // Suggest boolean values for boolean keys
            if (key.equals("color-coding.enabled") || key.equals("async-updates") || key.equals("debug")) {
                return Arrays.asList("true", "false").stream()
                    .filter(v -> v.startsWith(args[2].toLowerCase()))
                    .collect(Collectors.toList());
            }
            
            // Suggest color codes for color keys
            if (key.contains("colors.")) {
                List<String> colorCodes = Arrays.asList("§a", "§e", "§6", "§c", "§b", "§d", "§f", "§7");
                return colorCodes.stream()
                    .filter(c -> c.startsWith(args[2]))
                    .collect(Collectors.toList());
            }
        }
        
        return completions;
    }
}
