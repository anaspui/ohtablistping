# AI Prompt: Minecraft Tab List Ping Display Plugin

## Project Overview
Create a Minecraft server plugin for version 1.21.11 (compatible with Spigot/Paper) that displays each player's ping (latency) next to their username in the tab list when players press the Tab key.

---

## Phase 1: Project Setup and Dependencies

**Objective**: Set up the plugin structure with proper dependencies and configuration.

**Instructions**:
1. Create a Maven or Gradle project with the following structure:
   - `src/main/java/` - Source code directory
   - `src/main/resources/` - Resource files directory
   - `plugin.yml` - Plugin configuration file

2. Add dependencies in your build file:
   - Spigot API version 1.21.11 (or Paper API for better performance)
   - Use the repository: `https://hub.spigotmc.org/nexus/content/repositories/snapshots/`
   - Dependency: `org.spigotmc:spigot-api:1.21.11-R0.2-SNAPSHOT`

3. Create the `plugin.yml` with these required fields:
   - name: OhTabListPing
   - version: 1.0.0
   - main: [your main class path]
   - api-version: 1.21
   - description: Displays player ping in the tab list
   - author: anaspui
   - Optional: Add softdepend for compatibility with other tab-modifying plugins

---

## Phase 2: Main Plugin Class

**Objective**: Create the main plugin class that will serve as the entry point.

**Instructions**:
1. Create a main class that extends `JavaPlugin`
2. Implement the `onEnable()` method to:
   - Log a startup message to console
   - Initialize the tab list updater
   - Register event listeners if needed
   - Start scheduled tasks for updating ping values

3. Implement the `onDisable()` method to:
   - Cancel all running tasks
   - Clear any modified tab list entries
   - Log a shutdown message

4. Create instance getters for accessing the plugin from other classes

---

## Phase 3: Tab List Update Mechanism

**Objective**: Create the core functionality to update player ping in the tab list.

**Instructions**:
1. Create a class/method to handle tab list updates with these features:
   - Get all online players using `Bukkit.getOnlinePlayers()`
   - For each player, retrieve their ping using the `Player.getPing()` method
   - Format the display name with ping information

2. Implement the display format:
   - Show username followed by ping in milliseconds
   - Example format: `PlayerName [45ms]` or `PlayerName §7(45ms)`
   - Use color codes to indicate ping quality:
     - Green (§a) for excellent ping: 0-50ms
     - Yellow (§e) for good ping: 51-100ms
     - Gold (§6) for acceptable ping: 101-150ms
     - Red (§c) for poor ping: 151+ms

3. Update the tab list display name:
   - Use `Player.setPlayerListName(String)` to modify the display
   - Ensure the name doesn't exceed Minecraft's character limits (16 characters for legacy, more for components)

---

## Phase 4: Scheduled Task Implementation

**Objective**: Create a repeating task that updates ping values at regular intervals.

**Instructions**:
1. Use Bukkit's scheduler to create a repeating task:
   - Use `Bukkit.getScheduler().runTaskTimer()` or `runTaskTimerAsynchronously()`
   - Run asynchronously to avoid server lag
   - Set update interval (recommended: every 20-40 ticks, which is 1-2 seconds)

2. In the scheduled task:
   - Iterate through all online players
   - Get current ping for each player
   - Update their tab list display name with new ping value
   - Handle any exceptions that might occur

3. Store the task ID to cancel it on plugin disable

---

## Phase 5: Event Listeners (Optional but Recommended)

**Objective**: Handle player join/quit events for proper tab list management.

**Instructions**:
1. Create a listener class that implements `Listener`
2. Create event handlers for:
   - `PlayerJoinEvent`: Set initial tab list name with ping when player joins
   - `PlayerQuitEvent`: Clean up any stored data for the player (if applicable)

3. Register the listener in your main class using:
   - `Bukkit.getPluginManager().registerEvents(listener, this)`

---

## Phase 6: Configuration File (Optional Enhancement)

**Objective**: Allow server administrators to customize plugin behavior.

**Instructions**:
1. Create a `config.yml` in `src/main/resources/` with options:
```yaml
   update-interval: 20 # Ticks between updates
   ping-format: "&7[{ping}ms]" # Format string
   color-coding:
     enabled: true
     excellent: 50 # Green threshold
     good: 100 # Yellow threshold
     acceptable: 150 # Gold threshold
```

2. Load configuration in `onEnable()`:
   - Use `saveDefaultConfig()` to create config if it doesn't exist
   - Use `getConfig()` to access values

3. Apply configuration values to your update logic

---

## Phase 7: Performance Optimization

**Objective**: Ensure the plugin runs efficiently without causing server lag.

**Instructions**:
1. Run ping updates asynchronously when possible
2. Avoid updating if ping hasn't changed significantly (threshold: 5-10ms difference)
3. Use efficient data structures if caching ping values
4. Limit string operations and color code applications
5. Test with multiple players to ensure no performance degradation

---

## Phase 8: Error Handling and Edge Cases

**Objective**: Make the plugin robust and stable.

**Instructions**:
1. Handle potential errors:
   - Null checks for player objects
   - Handle players who disconnect during updates
   - Catch exceptions in ping retrieval
   - Validate configuration values

2. Edge cases to consider:
   - Players with extremely high ping (999+ ms)
   - Display name length limits
   - Compatibility with nickname plugins
   - Server versions and API changes

---

## Phase 9: Testing

**Objective**: Verify the plugin works correctly.

**Instructions**:
1. Test scenarios:
   - Single player joining and checking tab list
   - Multiple players with varying ping values
   - Player disconnection during updates
   - Plugin reload/restart
   - Different Paper/Spigot versions

2. Verify:
   - Ping values update correctly
   - No console errors
   - No server lag
   - Color coding works properly
   - Tab list displays correctly

---

## Phase 10: Documentation and Deployment

**Objective**: Prepare the plugin for use and distribution.

**Instructions**:
1. Create documentation including:
   - Installation instructions
   - Configuration guide
   - Permissions list (if any)
   - Known compatibility issues
   - Troubleshooting section

2. Build the plugin:
   - Use Maven: `mvn clean package`
   - Use Gradle: `gradle build`
   - Locate the .jar file in `target/` or `build/libs/`

3. Test the compiled .jar on a test server before production use

---

## Additional Notes for the AI:

- **Minecraft Version**: Target 1.21.11 specifically
- **API Choice**: Prefer Paper API over Spigot when available for better performance
- **Thread Safety**: Be careful with concurrent modifications to player lists
- **Packet-based Alternative**: For advanced implementation, consider using ProtocolLib for packet-level tab list manipulation
- **Modern Components**: Use Adventure API components (if available) instead of legacy chat formatting for better compatibility

This prompt should guide the AI to build a complete, functional plugin step-by-step.