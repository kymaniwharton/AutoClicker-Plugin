package com.boxpix.autoclicker;

import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.RayTraceResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Tracks which players have autoclick enabled, their configured tick delay,
 * and runs the actual repeating click action for each of them.
 */
public class AutoClickManager {

    public static final int DEFAULT_DELAY_TICKS = 10;
    public static final int MIN_DELAY_TICKS = 5;
    public static final int MAX_DELAY_TICKS = 50;

    private final AutoClickerPlugin plugin;

    // Per-player configured delay (ticks). Defaults to DEFAULT_DELAY_TICKS if absent.
    private final Map<UUID, Integer> delays = new HashMap<>();

    // Per-player active task, if autoclick is currently enabled for them.
    private final Map<UUID, BukkitTask> activeTasks = new HashMap<>();

    public AutoClickManager(AutoClickerPlugin plugin) {
        this.plugin = plugin;
    }

    public boolean isEnabled(UUID playerId) {
        return activeTasks.containsKey(playerId);
    }

    public int getDelay(UUID playerId) {
        return delays.getOrDefault(playerId, DEFAULT_DELAY_TICKS);
    }

    /**
     * Sets the click delay (in ticks) for a player. If autoclick is currently
     * running for them, the running task is restarted with the new delay.
     */
    public void setDelay(Player player, int ticks) {
        UUID id = player.getUniqueId();
        delays.put(id, ticks);

        if (isEnabled(id)) {
            stop(player, false);
            start(player);
        }
    }

    /**
     * Turns autoclick on for the given player using their currently configured delay.
     */
    public void start(Player player) {
        UUID id = player.getUniqueId();
        int delayTicks = getDelay(id);

        BukkitTask task = plugin.getServer().getScheduler().runTaskTimer(
                plugin,
                () -> performClick(player),
                delayTicks,
                delayTicks
        );

        activeTasks.put(id, task);
    }

    /**
     * Turns autoclick off for the given player.
     *
     * @param removeFromMap whether to remove the player's entry from the active task map.
     *                       Pass false when this is called as part of a restart (setDelay).
     */
    public void stop(Player player, boolean removeFromMap) {
        UUID id = player.getUniqueId();
        BukkitTask task = removeFromMap ? activeTasks.remove(id) : activeTasks.get(id);
        if (task != null) {
            task.cancel();
        }
        if (removeFromMap) {
            activeTasks.remove(id);
        }
    }

    /** Convenience overload for normal toggle-off calls. */
    public void stop(Player player) {
        stop(player, true);
    }

    /**
     * The actual "click" action performed each interval: swings the player's
     * arm and, if they're looking at an entity within reach, attacks it.
     */
    private void performClick(Player player) {
        if (!player.isOnline()) {
            stop(player);
            return;
        }

        player.swingMainHand();

        RayTraceResult result = player.rayTraceEntities(player.getAttribute(
                org.bukkit.attribute.Attribute.PLAYER_ENTITY_INTERACTION_RANGE) != null
                ? (int) player.getAttribute(org.bukkit.attribute.Attribute.PLAYER_ENTITY_INTERACTION_RANGE).getValue()
                : 4);

        if (result != null) {
            Entity hit = result.getHitEntity();
            if (hit instanceof LivingEntity target && hit != player) {
                player.attack(target);
            }
        }
    }

    /** Cancels all running tasks. Call this from onDisable(). */
    public void shutdown() {
        for (BukkitTask task : activeTasks.values()) {
            task.cancel();
        }
        activeTasks.clear();
    }
}
