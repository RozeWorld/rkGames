package com.roseworld.rkGames.Commands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.rosekingdom.rosekingdom.Core.Utils.Message;
import com.roseworld.rkGames.ABBA.GUI.Dialog.Points;
import com.roseworld.rkGames.ABBA.Lobby;
import com.roseworld.rkGames.ABBA.LobbyManager;
import com.roseworld.rkGames.ABBA.Timer;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;

@SuppressWarnings("UnstableApiUsage")
public class abba implements LobbyManager {
    Player player;
    Lobby lobby;

    public void register(Commands cm) {
        cm.register(Commands.literal("abba")
                .requires(source -> {
                    if(source.getExecutor() instanceof Player sender){
                        this.player = sender;
                        this.lobby = getPlayerLobby(sender);
                        return true;
                    }
                    return false;
                })
                .then(Commands.argument("inviteCode", StringArgumentType.string())
                        .executes(context -> {
                            String invite = StringArgumentType.getString(context, "inviteCode");
                            if(LobbyManager.getInvites().contains(invite)){
                                LobbyManager.acceptInvite(invite, player);
                                player.updateCommands();
                                return Command.SINGLE_SUCCESS;
                            }
                            player.sendMessage(Message.Info("Invalid invite code!"));
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("create")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return !isPlayerInLobby(sender);
                            }
                            return true;
                        })
                        .then(Commands.argument("name",  StringArgumentType.greedyString())
                                .executes(context -> {
                                    String name = StringArgumentType.getString(context, "name");
                                    addLobby(new Lobby(name, player));
                                    player.sendMessage(Message.Lime("A abba lobby "+ name +" has been created!"));
                                    Bukkit.getOnlinePlayers().forEach(p -> {
                                        if(!p.getUniqueId().equals(player.getUniqueId())) p.sendMessage(Message.Lime("A new abba lobby was created! ").append(Message.Gold("[Join now]").clickEvent(ClickEvent.runCommand("/abba join " + name))));
                                    });
                                    player.updateCommands();
                                    return Command.SINGLE_SUCCESS;
                                }))
                        .executes(context -> {
                            player.sendMessage(Message.Info("You need to name the lobby to create one!"));
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("lobby")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender);
                            }
                            return true;
                        })
                        .executes(context -> {
                            if(!isPlayerInLobby(player)){
                                player.sendMessage(Message.Warning("You're not in a lobby!"));
                                return Command.SINGLE_SUCCESS;
                            }
                            player.sendMessage(Message.Gray("============Players============"));
                            for(Player p : lobby.getPlayers()){
                                player.sendMessage(p.displayName());
                            }
                            player.sendMessage(Message.Gray("==============================="));
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("invite")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender) && !lobby.isStarted();
                            }
                            return true;
                        })
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(context -> {
                                    String invite = lobby.createInvite();
                                    Player target = context.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(context.getSource()).getFirst();
                                    target.sendMessage(Component.text("You are invited to join the ", TextColor.fromHexString("#5ae630"))
                                            .append(Component.text(lobby.getName(), TextColor.fromHexString("#5ae630")))
                                            .append(Component.text(" abba lobby! ", TextColor.fromHexString("#5ae630")))
                                            .append(Component.text("[Join]", TextColor.fromHexString("#e3af20"))
                                                    .hoverEvent(HoverEvent.showText(Component.text("Click to join!\n", TextColor.fromHexString("#e3af20"))
                                                            .append(Component.text("Invite Code: ", TextColor.fromHexString("#555555")))
                                                            .append(Component.text(invite, TextColor.fromHexString("#AAAAAA")))))
                                                    .clickEvent(ClickEvent.runCommand("/abba " + invite))));
                                    player.sendMessage(Component.text("Invite sent to ").append(Component.text(target.getName())).color(TextColor.fromHexString("#e3af20")));
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("points")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender);
                            }
                            return true;
                        })
                        .executes(context -> {
                            if(lobby.isLobbyCreator(player)){
                                player.showDialog(Points.getDialog(lobby, true));
                                return Command.SINGLE_SUCCESS;
                            }
                            player.showDialog(Points.getDialog(lobby, false));
//                            player.sendMessage(Message.Orange("=============Points============="));
//                            for(Material material : lobby.getOres()){
//                                player.sendMessage(Message.Gold(material.name().substring(0, material.name().length()-4)).append(Message.Gray(" : ").append(Message.LightGray(lobby.getOrePoints(material)))));
//                            }
//                            player.sendMessage(Message.Orange("================================"));

                            return Command.SINGLE_SUCCESS;
                        })
                        .then(Commands.argument("ore", StringArgumentType.word())
                                .requires(source -> {
                                    if(source.getExecutor() instanceof Player sender){
                                        return isPlayerInLobby(sender) && lobby.isLobbyCreator(sender) && !lobby.isStarted();
                                    }
                                    return true;
                                })
                                .suggests((context, builder) -> {
                                    if(lobby == null) return builder.buildFuture();
                                    lobby.getOres().forEach(ore -> builder.suggest(ore.name()));
                                    return builder.buildFuture();
                                })
                                .then(Commands.argument("amount", IntegerArgumentType.integer())
                                        .executes(context -> {
                                            if(!lobby.getCreator().equals(player.getUniqueId())) {
                                                player.sendMessage(Message.Warning("Only the lobby creator can change the points!"));
                                                return Command.SINGLE_SUCCESS;
                                            }
                                            Material ore = Material.matchMaterial(StringArgumentType.getString(context, "ore"));
                                            int amount = IntegerArgumentType.getInteger(context, "amount");
                                            lobby.changeOrePoints(ore, amount);
                                            Audience audience = Audience.audience(lobby.getPlayers());
                                            audience.sendMessage(Message.Info(ore.name() + " has been changed to " + amount + " points"));
                                            return Command.SINGLE_SUCCESS;
                                        }))))
                .then(Commands.literal("join")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return !isPlayerInLobby(sender);
                            }
                            return true;
                        })
                        .executes(context -> {
                            player.sendMessage(Message.Info("To join a lobby you need to select or create one!"));
                            return Command.SINGLE_SUCCESS;
                        })
                        .then(Commands.argument("name",StringArgumentType.greedyString())
                                .suggests((context, builder) -> {
                                    LobbyManager.getLobbies().forEach(lob -> {
                                        if(lob.isOpenLobby() && !lob.isStarted()) builder.suggest(lob.getName());
                                    });
                                    return builder.buildFuture();
                                })
                                .executes(context -> {
                                    String name = StringArgumentType.getString(context, "name");
                                    for(Lobby lobby : lobbies){
                                        if(lobby.getName().equals(name)){
                                            if(!lobby.isOpenLobby() && !lobby.isStarted()) {
                                                player.sendMessage(Message.Warning("There is no lobby with that name!"));
                                                return Command.SINGLE_SUCCESS;
                                            }
                                            lobby.addPlayer(player);
                                            player.updateCommands();
                                            return Command.SINGLE_SUCCESS;
                                        }
                                    }
                                    player.sendMessage(Message.Warning("There is no lobby with that name!"));
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("leave")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender) && !lobby.isStarted();
                            }
                            return true;
                        })
                        .executes(context -> {
                            if(lobby.getCreator().equals(player.getUniqueId())) {
                                lobby.getPlayers().forEach(player -> player.sendMessage(Message.Info("The abba lobby was disbanded")));
                                removeLobby(lobby);
                                return Command.SINGLE_SUCCESS;
                            }
                            lobby.removePlayer(player);
                            player.updateCommands();
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("ready")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender) && lobby.isUsingReadySystem() && !lobby.isPlayerReady(sender) && !lobby.isStarted();
                            }
                            return true;
                        })
                        .executes(context -> {
                            lobby.setReady(player);
                            player.updateCommands();
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("unready")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender) && lobby.isUsingReadySystem() && lobby.isPlayerReady(sender) && !lobby.isStarted();
                            }
                            return true;
                        })
                        .executes(context -> {
                            lobby.setReady(player);
                            player.updateCommands();
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("start")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender) return isPlayerInLobby(sender) && lobby.isLobbyCreator(sender) && !lobby.isStarted() && lobby.getPlayers().size() > 1;
                            return true;
                        })
                        .executes(context -> {
                            if(lobby != null && lobby.getPlayers().size() > 1){
                                if(lobby.isUsingReadySystem()){
                                    if(lobby.isEveryoneReady()){
                                        lobby.addTimer(new Timer(lobby, 30));
                                        player.sendMessage(Message.Info("The abba caving game is starting..."));
                                    }else {
                                        player.sendMessage(Message.Warning("Everyone has to be ready to start the game"));
                                    }
                                    return Command.SINGLE_SUCCESS;
                                }
                                lobby.addTimer(new Timer(lobby, 30));
                                player.sendMessage(Message.Info("The abba caving game is starting..."));
                                return Command.SINGLE_SUCCESS;
                            }
                            return Command.SINGLE_SUCCESS;
                        })
                        .then(Commands.argument("time", IntegerArgumentType.integer(1,120))
                                .executes(context -> {
                                    int time =  IntegerArgumentType.getInteger(context, "time");
                                    if(lobby != null && lobby.getPlayers().size() > 1){
                                        if(lobby.isUsingReadySystem()){
                                            if(lobby.isEveryoneReady()){
                                                lobby.addTimer(new Timer(lobby, time));
                                                player.sendMessage(Message.Info("The abba caving game is starting..."));
                                            }else {
                                                player.sendMessage(Message.Warning("Everyone has to be ready to start the game"));
                                            }
                                            return Command.SINGLE_SUCCESS;
                                        }
                                        lobby.addTimer(new Timer(lobby, time));
                                        player.sendMessage(Message.Info("The abba caving game is starting..."));
                                        return Command.SINGLE_SUCCESS;
                                    }
                                    player.sendMessage(Message.Warning("Insufficient number of players"));
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("stop")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender) && lobby.isLobbyCreator(sender) && lobby.isStarted();
                            }
                            return true;
                        })
                        .executes(context -> {
                            if(lobby != null && lobby.isStarted()) {
                                lobby.setStarted(false);
                                lobby.stopTimer();
                                return Command.SINGLE_SUCCESS;
                            }
                            player.sendMessage(Message.Info("The game hasn't started"));
                            return Command.SINGLE_SUCCESS;
                        }))
                .then(Commands.literal("kick")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender) && lobby.isLobbyCreator(sender) && !lobby.isStarted();
                            }
                            return false;
                        })
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .suggests((context, builder) -> {
                                    Bukkit.getOnlinePlayers().forEach(p -> {
                                        if(lobby.getPlayersUUIDs().contains(p.getUniqueId()) && !p.getUniqueId().equals(player.getUniqueId())) {
                                            builder.suggest(p.getName());
                                        }
                                    });
                                    return builder.buildFuture();
                                })
                                .executes(context -> {
                                    Player target = context.getArgument("player", PlayerSelectorArgumentResolver.class).resolve(context.getSource()).getFirst();
                                    if(lobby != null) {
                                        if(lobby.getPlayersUUIDs().contains(target.getUniqueId())) {
                                            lobby.removePlayer(target);
                                        }else {
                                            player.sendMessage(Message.Info(target.getName() + " is not in the lobby"));
                                        }
                                        return Command.SINGLE_SUCCESS;
                                    }
                                    return Command.SINGLE_SUCCESS;
                                })))
                .then(Commands.literal("continue")
                        .requires(source -> {
                            if(source.getExecutor() instanceof Player sender){
                                return isPlayerInLobby(sender) && lobby.isLobbyCreator(sender) && lobby.isDisbanding();
                            }
                            return false;
                        })
                        .executes(context -> {
                            if(lobby != null) {
                                lobby.continueLobby();
                                return Command.SINGLE_SUCCESS;
                            }
                            player.sendMessage(Message.Info("The game hasn't started"));
                            return Command.SINGLE_SUCCESS;
                        }))
                .build(), "Commands for starting and creating ABBA caving games");
    }
}
