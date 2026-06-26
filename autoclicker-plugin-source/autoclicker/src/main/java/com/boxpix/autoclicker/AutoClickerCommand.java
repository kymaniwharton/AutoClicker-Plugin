package com.boxpix.autoclicker;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Collections;
import java.util.List;

public class AutoClickerCommand implements CommandExecutor, TabCompleter {

    private static final String MSG_ENABLED = "&aAutoClicker &a&lEnabled";
    private static final String MSG_DISABLED = "&cAutoClicker &c&lDisabled";
    private static final String MSG_DELAY_SET = "&aAutoclick delay set to &f%d &aticks";

    private final AutoClickManager manager;

    public AutoClickerCommand(AutoClickManager manager) {
        this.manager = manager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("This command can only be used by players.");
            return true;
        }

        // /autoclicker (no args) -> toggle on/off
        if (args.length == 0) {
            toggle(player);
            return true;
        }

        // /autoclicker delay <5-50>
        if (args[0].equalsIgnoreCase("delay")) {
            if (args.length < 2) {
                player.sendMessage(color("&cUsage: /" + label + " delay <" +
                        AutoClickManager.MIN_DELAY_TICKS + "-" + AutoClickManager.MAX_DELAY_TICKS + ">"));
                return true;
            }

            int ticks;
            try {
                ticks = Integer.parseInt(args[1]);
            } catch (NumberFormatException e) {
                player.sendMessage(color("&cThat's not a valid number."));
                return true;
            }

            if (ticks < AutoClickManager.MIN_DELAY_TICKS || ticks > AutoClickManager.MAX_DELAY_TICKS) {
                player.sendMessage(color("&cDelay must be between " +
                        AutoClickManager.MIN_DELAY_TICKS + " and " + AutoClickManager.MAX_DELAY_TICKS + " ticks."));
                return true;
            }

            manager.setDelay(player, ticks);
            player.sendMessage(color(String.format(MSG_DELAY_SET, ticks)));
            return true;
        }

        player.sendMessage(color("&cUsage: /" + label + " [delay <" +
                AutoClickManager.MIN_DELAY_TICKS + "-" + AutoClickManager.MAX_DELAY_TICKS + ">]"));
        return true;
    }

    private void toggle(Player player) {
        if (manager.isEnabled(player.getUniqueId())) {
            manager.stop(player);
            player.sendMessage(color(MSG_DISABLED));
        } else {
            manager.start(player);
            player.sendMessage(color(MSG_ENABLED));
        }
    }

    private String color(String input) {
        return ChatColor.translateAlternateColorCodes('&', input);
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return Collections.singletonList("delay");
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("delay")) {
            return Collections.singletonList(String.valueOf(AutoClickManager.DEFAULT_DELAY_TICKS));
        }
        return Collections.emptyList();
    }
}
