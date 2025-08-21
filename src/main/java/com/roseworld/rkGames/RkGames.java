package com.roseworld.rkGames;

import com.roseworld.rkGames.ABBA.abbaEvents;
import org.bukkit.plugin.java.JavaPlugin;

public final class RkGames extends JavaPlugin {

    @Override
    public void onEnable() {
        new CommandManager(this);

        getServer().getPluginManager().registerEvents(new abbaEvents(), this);
    }

    @Override
    public void onDisable() {
        this.getLogger().info("Disabling RoseKingdom Games!");
    }
}
