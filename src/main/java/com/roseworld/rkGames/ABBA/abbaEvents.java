package com.roseworld.rkGames.ABBA;

import com.rosekingdom.rosekingdom.Core.Utils.Message;
import io.papermc.paper.connection.PlayerGameConnection;
import io.papermc.paper.dialog.DialogResponseView;
import io.papermc.paper.event.player.PlayerCustomClickEvent;
import net.kyori.adventure.key.Key;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class abbaEvents implements Listener, LobbyManager {
    HashMap<Location, Block> placedBlocks = new HashMap<>();
    final List<Material> ores = new ArrayList<>(List.of(
            Material.DEEPSLATE_DIAMOND_ORE,
            Material.DIAMOND_ORE,
            Material.DEEPSLATE_LAPIS_ORE,
            Material.LAPIS_ORE,
            Material.DEEPSLATE_EMERALD_ORE,
            Material.EMERALD_ORE,
            Material.DEEPSLATE_REDSTONE_ORE,
            Material.REDSTONE_ORE,
            Material.DEEPSLATE_GOLD_ORE,
            Material.GOLD_ORE,
            Material.DEEPSLATE_IRON_ORE,
            Material.IRON_ORE,
            Material.DEEPSLATE_COAL_ORE,
            Material.COAL_ORE,
            Material.DEEPSLATE_COPPER_ORE,
            Material.COPPER_ORE,
            Material.RAW_COPPER_BLOCK,
            Material.RAW_IRON_BLOCK,
            Material.RAW_GOLD_BLOCK));

    @EventHandler
    public void onMinedOre(BlockBreakEvent e){
        Player p = e.getPlayer();
        Lobby lobby = getPlayerLobby(p);
        if(lobby == null) return;
        if(lobby.isStarted() && placedBlocks.containsKey(e.getBlock().getLocation())){
            p.sendMessage(Message.Warning("You can't mine player placed ore blocks!"));
            placedBlocks.remove(e.getBlock().getLocation());
            return;
        }
        if(lobby.isStarted() && ores.contains(e.getBlock().getType())){
            int points = lobby.getOrePoints(e.getBlock().getType());
            lobby.addPoint(p, points);
        }
    }

    @EventHandler
    public void onPlacedOre(BlockPlaceEvent e){
        if(ores.contains(e.getBlock().getType()) && isPlayerInLobby(e.getPlayer())){
            placedBlocks.put(e.getBlock().getLocation(), e.getBlock());
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        LobbyManager.getLobbies().forEach(lobby -> {
            if(lobby.getPlayersUUIDs().contains(player.getUniqueId())) {
                lobby.resetPlayer(player);
            }
        });
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent e){
        Player player = e.getPlayer();
        LobbyManager.getLobbies().forEach(lobby -> {
            if(lobby.getPlayersUUIDs().contains(player.getUniqueId()) && lobby.isPlayerReady(player)) {
                lobby.setReady(player);
            }
        });
    }

    @SuppressWarnings("UnstableApiUsage")
    @EventHandler
    public void onPointChange(PlayerCustomClickEvent e){
        if (!e.getIdentifier().equals(Key.key("rkgames:abba_points/confirm"))) {
            return;
        }

        DialogResponseView view = e.getDialogResponseView();
        if (view == null) {
            return;
        }

        if (e.getCommonConnection() instanceof PlayerGameConnection conn) {
            Player player = conn.getPlayer();
            Lobby lobby = getPlayerLobby(player);
            Map<Material, Integer> points = new HashMap<>();
            for(Material material : lobby.getOres()){
                points.put(material, view.getFloat(material.name()).intValue());
            }
            points.keySet().forEach(key -> {
                lobby.changeOrePoints(key, points.get(key));
            });
        }
    }
}
