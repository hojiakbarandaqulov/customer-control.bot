package io.munkush.app;

import io.munkush.app.db.entities.Survey;
import io.munkush.app.enums.Region;
import io.munkush.app.utils.Messages;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;

import java.util.ArrayList;
import java.util.List;

import static io.munkush.app.utils.Messages.*;

public class Utils {

    public static SendMessage buildReadyForSurveyMessage(Long chatId, String language) {
        String text=readyForSurveyUZ;
//        switch (language.toLowerCase()) {
//            case "ru" -> text = readyForSurveyRU;
//            default -> text = readyForSurveyEN;
//        }

        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);

        // создаём Inline-кнопки
        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();
        List<InlineKeyboardButton> row = new ArrayList<>();

        String buttonText = "";
        String callbackData = "";

        switch (language.toLowerCase()) {
            case "uz" -> {
                buttonText = "✅ Ha";
                callbackData = "SURVEY_YES";
            }
            case "ru" -> {
                buttonText = "✅ Да";
                callbackData = "SURVEY_YES";
            }
            default -> {
                buttonText = "✅ Yes";
                callbackData = "SURVEY_YES";
            }
        }

        row.add(InlineKeyboardButton.builder().text(buttonText).callbackData(callbackData).build());
        rows.add(row);
        keyboardMarkup.setKeyboard(rows);

        message.setReplyMarkup(keyboardMarkup);

        return message;
    }

    public static SendMessage buildChooseRegionMessage(Long chatId, String language) {
        String text=chooseRegionUZ;
        if (language.toLowerCase().equals("ru")) {
            text = chooseRegionRU;
        } else {
            text = chooseRegionUZ;
        }

        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text);

        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> currentRow = new ArrayList<>();
        int count = 0;

        for (Region r : Region.ALL) {
            String buttonText=r.uz();
            if (language.toLowerCase().equals("ru")) {
                buttonText = r.ru();
            } else {
                buttonText = r.uz();
            }

            currentRow.add(InlineKeyboardButton.builder()
                    .text(buttonText)
                    .callbackData("REG_" + r.code())
                    .build());

            count++;
            if (count % 2 == 0) {
                rows.add(currentRow);
                currentRow = new ArrayList<>();
            }
        }

        if (!currentRow.isEmpty()) {
            rows.add(currentRow);
        }

        keyboardMarkup.setKeyboard(rows);
        message.setReplyMarkup(keyboardMarkup);

        return message;
    }

    public static SendMessage buildSurveysNullMessage(Long chatId, String language) {
        String text;

        if (language.equalsIgnoreCase("ru")) {
            text = surveysNullRU;
        } else {
            text = surveysNullUZ;
        }

        return defaultFrom(chatId, text);
    }

    public static SendMessage buildGreetingMessage(Long chatId) {
        String text = chooseLanguage;

        SendMessage sendMessage = defaultFrom(chatId, text);

        InlineKeyboardMarkup keyboardMarkup = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row = new ArrayList<>();
        row.add(InlineKeyboardButton.builder().text("🇺🇿 O‘zbek").callbackData("LANG_UZ").build());
        row.add(InlineKeyboardButton.builder().text("🇷🇺 Русский").callbackData("LANG_RU").build());
        row.add(InlineKeyboardButton.builder().text("🇬🇧 English").callbackData("LANG_EN").build());
        rows.add(row);

        keyboardMarkup.setKeyboard(rows);
        sendMessage.setReplyMarkup(keyboardMarkup);

        return sendMessage;
    }

    public static SendMessage buildAdminSurveyItem(Long chatId, Survey s) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId.toString());
        msg.setText(s.getPosition() + ") " + s.getQuestionUZ()); // показываем вопрос на Узбек

        InlineKeyboardMarkup kb = new InlineKeyboardMarkup();
        kb.setKeyboard(List.of(
                List.of(
                        btn("✏ Tahrirlash", "ADMIN_SURVEY_EDIT_" + s.getId()),
                        btn("❌ O'chirish", "ADMIN_SURVEY_DELETE_" + s.getId())
                )
        ));
        msg.setReplyMarkup(kb);
        return msg;
    }

    private static InlineKeyboardButton btn(String t, String d) {
        return InlineKeyboardButton.builder().text(t).callbackData(d).build();
    }

    public static SendMessage buildAdminSurveyMenu(Long chatId) {
        SendMessage msg = new SendMessage();
        msg.setChatId(chatId.toString());
        msg.setText("⚙ Savollarni boshqarish");

        InlineKeyboardMarkup kb = new InlineKeyboardMarkup();
        kb.setKeyboard(List.of(
                List.of(btn("➕ Yangi yaratish", "ADMIN_SURVEY_CREATE")),
                List.of(btn("📋 Ro'yxat", "ADMIN_SURVEY_LIST"))
        ));
        msg.setReplyMarkup(kb);
        return msg;
    }

    public static SendMessage buildAdminMenuMessage(Long chatId, String text) {

        SendMessage message = new SendMessage();
        message.setChatId(chatId.toString());
        message.setText(text); // текст можно оставить динамический, например: "Amalni tanlang:"

        InlineKeyboardMarkup keyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        rows.add(List.of(
                InlineKeyboardButton.builder()
                        .text("📊 Hisobot olish")
                        .callbackData("ADMIN_REPORT")
                        .build()
        ));

        rows.add(List.of(
                InlineKeyboardButton.builder()
                        .text("⚙️ Savollarni sozlash")
                        .callbackData("ADMIN_SURVEYS")
                        .build()
        ));

        rows.add(List.of(
                InlineKeyboardButton.builder()
                        .text("📢 Hammaga xabar yuborish")
                        .callbackData("ADMIN_BROADCAST")
                        .build()
        ));

        keyboard.setKeyboard(rows);
        message.setReplyMarkup(keyboard);

        return message;
    }

    public static SendMessage buildMessage(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setChatId(chatId);
        message.setText(text);
        return message;
    }

    public static SendMessage buildMenuMessage(Long chatId, String text) {
        SendMessage sendMessage = defaultFrom(chatId, text);
        sendMessage.setText(text);

        InlineKeyboardMarkup inlineKeyboard = new InlineKeyboardMarkup();
        List<List<InlineKeyboardButton>> rows = new ArrayList<>();

        List<InlineKeyboardButton> row1 = new ArrayList<>();
        row1.add(InlineKeyboardButton.builder()
                .text("🌐 Выбор языка")
                .callbackData("LANGUAGE")
                .build());
        rows.add(row1);

        List<InlineKeyboardButton> row2 = new ArrayList<>();
        row2.add(InlineKeyboardButton.builder()
                .text("📍 Выбор региона")
                .callbackData("REGION")
                .build());
        rows.add(row2);

        List<InlineKeyboardButton> row3 = new ArrayList<>();
        row3.add(InlineKeyboardButton.builder()
                .text("📝 Пройти опрос")
                .callbackData("SURVEY")
                .build());
        rows.add(row3);

        inlineKeyboard.setKeyboard(rows);
        sendMessage.setReplyMarkup(inlineKeyboard);

        return sendMessage;
    }

    private static SendMessage defaultFrom(Long chatId, String text) {
        SendMessage message = new SendMessage();
        message.setText(text);
        message.setChatId(chatId.toString());
        return message;
    }

    public static SendMessage buildSurveyMessage(Long chatId, Survey survey, String language) {
        String text = survey.getQuestionByLanguage(language);
        return defaultFrom(chatId, text);
    }

    public static SendMessage buildSuccessfulMessage(Long chatId, String language) {
        String text;
        if (language.toLowerCase().equals("ru")) {
            text = surveyCompletedRU;
        } else {
            text = surveyCompletedUZ;
        }
        return defaultFrom(chatId, surveyCompletedUZ);
    }
}
