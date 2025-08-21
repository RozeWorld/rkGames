package com.roseworld.rkGames.ABBA.GUI.Dialog;

import com.rosekingdom.rosekingdom.Core.Utils.Message;
import com.roseworld.rkGames.ABBA.Lobby;
import io.papermc.paper.dialog.Dialog;
import io.papermc.paper.registry.data.dialog.ActionButton;
import io.papermc.paper.registry.data.dialog.DialogBase;
import io.papermc.paper.registry.data.dialog.action.DialogAction;
import io.papermc.paper.registry.data.dialog.body.DialogBody;
import io.papermc.paper.registry.data.dialog.input.DialogInput;
import io.papermc.paper.registry.data.dialog.type.DialogType;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;

import java.util.ArrayList;
import java.util.List;

@SuppressWarnings("UnstableApiUsage")
public class Points {
    public static Dialog getDialog(Lobby lobby, boolean editable) {
        List<DialogBody> body = new ArrayList<>();
        lobby.getOres().forEach(material -> body.add(DialogBody.plainMessage(Message.Gold(material.name().substring(0,material.name().length()-4)).append(Message.Gray(" : ")).append(Message.LightGray(lobby.getOrePoints(material))), 250)));
        body.add(0, DialogBody.plainMessage(Message.Gray("==========STONE VARIANT==========")));
        body.add(9, DialogBody.plainMessage(Message.Gray("========DEEPSLATE VARIANT========")));
        body.add(18, DialogBody.plainMessage(Message.Gray("========RAW ORE VARIANT========")));
        List<DialogInput> inputs = new ArrayList<>();
        lobby.getOres().forEach(material -> inputs.add(DialogInput.numberRange(material.name(), 250, Message.Gold(material.name().substring(0,material.name().length()-4)), "%s: %s", 0F, 50F, (float) lobby.getOrePoints(material), 1F)));
        return editable ? Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Message.Orange("Points Per Ore"))
                        .inputs(inputs).build())
                .type(DialogType.confirmation(
                        ActionButton.create(
                                Message.Green("Confirm"),
                                Message.Gray("Click to confirm your input."),
                                100,
                                DialogAction.customClick(Key.key("rkgames:abba_points/confirm"), null)
                        ),
                        ActionButton.create(
                                Message.Red("Discard"),
                                Message.Gray("Click to discard your input."),
                                100,
                                null
                        ))))
                : Dialog.create(builder -> builder.empty()
                .base(DialogBase.builder(Message.Orange("Points Per Ore"))
                        .body(body).build())
                .type(DialogType.notice()));
    }
}
