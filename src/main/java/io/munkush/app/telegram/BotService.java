package io.munkush.app.telegram;

import io.munkush.app.db.entities.BotUser;
import io.munkush.app.enums.BotCommands;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendDocument;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.commands.scope.BotCommandScopeDefault;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.io.ByteArrayInputStream;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class BotService extends TelegramLongPollingBot {

    private final String username;
    private final BotHandler handler;

    @Autowired
    public BotService(
            @Value("${bot.token}") String token,
            @Value("${bot.username}") String username,
            @Autowired BotHandler handler
    ) {
        super(token);
        this.username = username;
        this.handler = handler;
    }

    @PostConstruct
    public void init() {
        try {
            var me = execute(new org.telegram.telegrambots.meta.api.methods.GetMe());
            setBotCommands();
            log.info("Bot successfully connected! Username: {}, Name: {}", me.getUserName(), me.getFirstName());
        } catch (TelegramApiException e) {
            log.error("Failed to connect to Telegram API", e);
        }
    }

    public void sendDocument(Long chatId, byte[] file, String filename) throws TelegramApiException {
        SendDocument doc = new SendDocument();
        doc.setChatId(chatId.toString());
        InputFile inputFile = new InputFile(new ByteArrayInputStream(file), filename);
        doc.setDocument(inputFile);
        execute(doc);
    }

    @Override
    public void onUpdateReceived(Update update) {
        log.info("Received update: {}", update.getUpdateId());
        if (update.hasMessage()) {
            if (update.getMessage().hasText()) {
                handler.handleMessage(update);
            }
        } else if (update.hasCallbackQuery()) {
            handler.handleCallbackQuery(update);
        }
    }

    @Override
    public String getBotUsername() {
        return this.username;
    }

    public void sendMessage(SendMessage sendMessage) {
        try {
            execute(sendMessage);
        } catch (TelegramApiException e) {
            log.error("Error sending sendMessage {}", sendMessage.getChatId(), e);
        }
    }

    private void setBotCommands() {
        try {
            List<BotCommand> commands = new ArrayList<>();
            for (BotCommands command : BotCommands.values()) {
                commands.add(command.buildTGCommand());
            }
            execute(new SetMyCommands(commands, new BotCommandScopeDefault(), null));
            log.info("Bot commands successfully set!");
        } catch (TelegramApiException e) {
            log.error("Failed to set bot commands", e);
        }
    }
}
