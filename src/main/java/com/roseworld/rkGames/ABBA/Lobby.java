package com.roseworld.rkGames.ABBA;

import com.rosekingdom.rosekingdom.Core.Utils.Message;
import com.roseworld.rkGames.ABBA.Runnables.CloseLobby;
import com.roseworld.rkGames.ABBA.Runnables.ReadyDisplay;
import com.roseworld.rkGames.RkGames;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class Lobby {
    final String lobbyName;
    UUID creator;
    HashMap<UUID, Player> players = new HashMap<>();
    HashMap<UUID, Integer> points = new HashMap<>();
    HashMap<UUID, Boolean> ready = new HashMap<>();
    LinkedHashMap<Material, Integer> pointsPerOre = new LinkedHashMap<>();
    Timer timer;
    boolean openLobby = true;
    boolean started = false;
    boolean usingReadySystem = true;
    int readyDisplay;
    int closureId;

    public boolean isOpenLobby() { return openLobby; }

    public void setOpenLobby(boolean open){
        this.openLobby = open;
    }

    public boolean isUsingReadySystem() { return usingReadySystem; }

    public void setUsingReadySystem(boolean usingReadySystem) {
        this.usingReadySystem = usingReadySystem;
    }

    public boolean isPlayerReady(Player sender) {
        return ready.get(sender.getUniqueId());
    }

    public void resetReady() {
        ready.forEach((uuid, bool) -> {
            ready.put(uuid, false);
        });
        readyDisplay = Bukkit.getServer().getScheduler().runTaskTimer(RkGames.getPlugin(RkGames.class), new ReadyDisplay(this), 0L, 20L).getTaskId();
    }

    public boolean isLobbyCreator(Player player){
        return player.getUniqueId().equals(creator);
    }

    public boolean isStarted() {
        return started;
    }

    public void setStarted(boolean started) {
        this.started = started;
    }

    public Lobby(String lobbyName, Player player) {
        this.lobbyName = lobbyName;
        this.creator = player.getUniqueId();
        players.put(player.getUniqueId(), player);
        points.put(player.getUniqueId(), 0);
        ready.put(player.getUniqueId(), true);

        pointsPerOre.put(Material.DIAMOND_ORE, 10);
        pointsPerOre.put(Material.EMERALD_ORE, 12);
        pointsPerOre.put(Material.LAPIS_ORE, 8);
        pointsPerOre.put(Material.REDSTONE_ORE, 4);
        pointsPerOre.put(Material.GOLD_ORE, 7);
        pointsPerOre.put(Material.IRON_ORE, 5);
        pointsPerOre.put(Material.COPPER_ORE, 2);
        pointsPerOre.put(Material.COAL_ORE, 3);
        pointsPerOre.put(Material.DEEPSLATE_DIAMOND_ORE, 10);
        pointsPerOre.put(Material.DEEPSLATE_EMERALD_ORE, 12);
        pointsPerOre.put(Material.DEEPSLATE_LAPIS_ORE, 8);
        pointsPerOre.put(Material.DEEPSLATE_REDSTONE_ORE, 4);
        pointsPerOre.put(Material.DEEPSLATE_GOLD_ORE, 7);
        pointsPerOre.put(Material.DEEPSLATE_IRON_ORE, 5);
        pointsPerOre.put(Material.DEEPSLATE_COPPER_ORE, 2);
        pointsPerOre.put(Material.DEEPSLATE_COAL_ORE, 3);
        pointsPerOre.put(Material.RAW_COPPER_BLOCK, 10);
        pointsPerOre.put(Material.RAW_IRON_BLOCK, 18);
        pointsPerOre.put(Material.RAW_GOLD_BLOCK, 20);

        readyDisplay = Bukkit.getScheduler().runTaskTimer(RkGames.getPlugin(RkGames.class), new ReadyDisplay(this), 0L, 20L).getTaskId();
    }

    public void resetPlayer(Player player) {
        players.put(player.getUniqueId(), player);
        player.sendMessage(Message.Info("You are in a abba lobby"));
        getPlayers().forEach(p -> p.sendMessage(Message.Gray(p.getName() + " has returned for the game")));
    }

    public void addPlayer(Player player) {
        getPlayers().forEach(p -> p.sendMessage(Message.Gray(player.getName() + " joined the lobby!")));
        players.put(player.getUniqueId(), player);
        ready.put(player.getUniqueId(), false);
        points.put(player.getUniqueId(), 0);
        player.sendMessage(Message.Lime("You joined the "+ lobbyName +" abba lobby!"));
        if(isUsingReadySystem()){
            player.sendMessage(Message.Gray("If you are ready to mine ").append(Message.Cyan("[Click here]").clickEvent(ClickEvent.runCommand("/abba ready"))));
        }
        getPlayer(getCreator()).updateCommands();
    }

    public boolean hasPlayer(Player player) {
        return players.containsKey(player.getUniqueId());
    }

    public void removePlayer(Player player) {
        players.remove(player.getUniqueId());
        points.remove(player.getUniqueId());
        ready.remove(player.getUniqueId());
        getPlayers().forEach(p -> {
            if(!player.getUniqueId().equals(p.getUniqueId())) p.sendMessage(Message.Gray(player.getName() + " left the lobby!"));
        });
        getPlayer(getCreator()).updateCommands();
        player.updateCommands();
        player.sendMessage(Message.Info("You left the "+ lobbyName +" abba lobby"));
    }

    public void setReady(Player player) {
        ready.put(player.getUniqueId(), !ready.get(player.getUniqueId()));
    }

    public boolean isEveryoneReady() {
        return !ready.containsValue(false);
    }

    public void addPoint(Player player, int point){
        UUID id = player.getUniqueId();
        if(points.containsKey(id)){
            points.compute(id, (k, a) -> a + point);
            return;
        }
        points.put(id, point);
    }

    public int getPlayerPoints(Player player){
        return points.get(player.getUniqueId());
    }

    public Player getPlayer(UUID uuid) {
        for(UUID player : players.keySet()) {
            if(player.equals(uuid)) return players.get(player);
        }
        return null;
    }

    public List<UUID> getPlayersUUIDs() {
        return players.keySet().stream().toList();
    }

    public List<Player> getPlayers() {
        return players.values().stream().toList();
    }

    public String getName() {
        return lobbyName;
    }

    public UUID getCreator() {
        return creator;
    }

    public void addTimer(Timer timer) {
        Bukkit.getScheduler().cancelTask(readyDisplay);
        this.timer = timer;
    }

    public Timer getTimer() {
        return timer;
    }

    public void stopTimer(){
        getPlayers().forEach(player -> {
            if(!creator.equals(player.getUniqueId())) player.sendMessage(Message.Warning("The game was stopped by the lobby creator!"));
            player.updateCommands();
        });
        timer.game.cancel();
        resetReady();
    }

    public void changeOrePoints(Material ore, int amount){
        pointsPerOre.put(ore, amount);
    }

    public Set<Material> getOres() {
        return pointsPerOre.keySet();
    }

    public int getOrePoints(Material ore){
        return pointsPerOre.get(ore);
    }

    public HashMap<Material, Integer> getPointsSet(){
        return pointsPerOre;
    }

    public String createInvite(){
        String abc123 = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
        StringBuilder invite = new StringBuilder();
        Random rnd = new Random();
        while (invite.length() < 10) { // length of the random string.
            invite.append(abc123.charAt(rnd.nextInt(36)));
        }
        LobbyManager.addInvite(this, invite.toString());
        return invite.toString();
    }

    public boolean isDisbanding(){
        return closureId != 0;
    }

    public void continueLobby(){
        Bukkit.getServer().getScheduler().cancelTask(closureId);
        closureId = 0;
        resetReady();
        points.forEach((uuid, bool) -> {
            points.put(uuid, 0);
        });
        getPlayers().forEach(player -> {
            player.sendMessage(Message.Info("The lobby was reset"));
            player.updateCommands();
        });
    }

    public void closeLobbyProtocol() {
        List<Map.Entry<UUID, Integer>> entries = new ArrayList<>(points.entrySet());
        entries.sort(Map.Entry.comparingByValue(Comparator.reverseOrder()));
        getPlayers().forEach(player -> {
            int place = 1;
            player.sendMessage(Message.Orange("===========").append(Message.Gold("Leaderboard").append(Message.Orange("==========="))));
            for(Map.Entry<UUID, Integer> entry : entries) {
                Player p = getPlayer(entry.getKey());
                switch (place) {
                    case 1 -> player.sendMessage(Message.Gold(place + "#").append(Message.Gray("\uDB00\uDC6F | ")).append(Message.Gold("Points: ").append(Message.Pink(pointsFormat(entry.getValue())).append(Message.Gold("\uDAFF\uDF68" + p.getName())))));
                    case 2 -> player.sendMessage(Message.LightGray(place + "#").append(Message.Gray("\uDB00\uDC6F | ")).append(Message.LightGray("Points: ").append(Message.Pink(pointsFormat(entry.getValue())).append(Message.LightGray("\uDAFF\uDF68" + p.getName())))));
                    case 3 -> player.sendMessage(Message.Bronze(place + "#").append(Message.Gray("\uDB00\uDC6F | ")).append(Message.Bronze("Points: ").append(Message.Pink(pointsFormat(entry.getValue())).append(Message.Bronze("\uDAFF\uDF68" + p.getName())))));
                    default -> player.sendMessage(Message.Gray(place + "#").append(Message.Gray("\uDB00\uDC6F | ")).append(Message.Gray("Points: ").append(Message.Pink(pointsFormat(entry.getValue())).append(Message.Gray("\uDAFF\uDF68" + p.getName())))));
                }
                place++;
            }
            player.sendMessage(Message.Orange("================================="));
        });
        getPlayer(getCreator()).sendMessage(Message.Red("The ABBA game was concluded! Auto-disbanding in 3 minutes"));
        getPlayer(getCreator()).sendMessage(Message.Orange("[Disband Lobby]").clickEvent(ClickEvent.runCommand("/abba leave"))
                .appendSpace()
                .append(Message.Gold("[Stop Disbanding]").clickEvent(ClickEvent.runCommand("/abba continue"))));
        for (Player player : getPlayers()) {
            if(player.getUniqueId().equals(getCreator())) continue;
            player.sendMessage(Message.Red("The ABBA game was concluded! ").append(Message.Orange("[Leave lobby]").clickEvent(ClickEvent.runCommand("/abba leave"))));
        }
        closureId = Bukkit.getServer().getScheduler().runTaskLater(JavaPlugin.getPlugin(RkGames.class), new CloseLobby(this), 3*60*20).getTaskId();
        getPlayer(getCreator()).updateCommands();
    }

    private String pointsFormat(int points){
        String space = "\uDAFF\uDFFA";
        String number = Integer.toString(points);
        return number + space.repeat(number.length());
    }

    public void skipProtocol() {
        Bukkit.getServer().getScheduler().cancelTask(readyDisplay);
        Bukkit.getServer().getScheduler().cancelTask(closureId);
    }

}
