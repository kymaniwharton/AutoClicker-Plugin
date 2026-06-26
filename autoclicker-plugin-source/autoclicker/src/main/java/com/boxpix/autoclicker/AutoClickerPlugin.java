package com.boxpix.autoclicker;

import org.bukkit.plugin.java.JavaPlugin;

public final class AutoClickerPlugin extends JavaPlugin {

    private AutoClickManager manager;

    @Override
    public void onEnable() {
        this.manager = new AutoClickManager(this);
        AutoClickerCommand command = new AutoClickerCommand(manager);
        getCommand("autoclicker").setExecutor(command);
        getCommand("autoclicker").setTabCompleter(command);
    }

    @Override
    public void onDisable() {
        if (manager != null) {
            manager.shutdown();
        }
    }
}
