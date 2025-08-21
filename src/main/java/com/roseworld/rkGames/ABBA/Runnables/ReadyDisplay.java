package com.roseworld.rkGames.ABBA.Runnables;

import com.rosekingdom.rosekingdom.Core.Utils.Message;
import com.roseworld.rkGames.ABBA.Lobby;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.entity.Player;

import java.awt.*;

public class ReadyDisplay implements Runnable {

    private final Lobby lobby;

    public ReadyDisplay(Lobby lobby) {
        this.lobby = lobby;
    }

    @Override
    public void run() {
        lobby.getPlayers().forEach(player -> player.sendActionBar(getReadyMessage()));
    }

    private Component getReadyMessage() {
        Component statues = Component.empty();
        int players = lobby.getPlayers().size();
        for(Player player : lobby.getPlayers()){
            statues = statues.append(Message.LightGray(player.getName()));
            if(lobby.isPlayerReady(player)) {
                statues = statues.append(Message.Lime(" [Ready]"));
            }else{
                statues = statues.append(Message.Orange(" [Not Ready]"));
            }
            if(players > 1){
                statues = statues.append(Message.White(" | "));
                players--;
            }
        }
        return statues;
    }
}
