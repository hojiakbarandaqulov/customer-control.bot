package io.munkush.app.enums;

import lombok.Getter;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;

@Getter
public enum BotCommands {
    START("/start", "Запустить"),
    LANGUAGE("/language", "Язык"),
    MENU("/menu", "Меню"),
    ADMIN("/admin", "Админ"),
    ABOUT("/about", "Помощь");

    final String command;
    final String description;
    public BotCommand buildTGCommand(){
        return new BotCommand(this.getCommand(), this.getDescription());
    }
    BotCommands(String command, String desc) {
        this.command = command;
        this.description = desc;
    }
}
