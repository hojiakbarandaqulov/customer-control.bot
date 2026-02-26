package io.munkush.app.telegram;

import io.munkush.app.db.entities.BotUser;
import io.munkush.app.db.entities.Survey;
import io.munkush.app.db.entities.SurveyAnswer;
import io.munkush.app.enums.AdminState;
import io.munkush.app.enums.BotCommands;
import io.munkush.app.enums.UserState;
import io.munkush.app.services.BotUserService;
import io.munkush.app.services.ReportService;
import io.munkush.app.services.SurveyAnswerService;
import io.munkush.app.services.SurveyService;
import io.munkush.app.utils.Utils;
import org.glassfish.jersey.internal.inject.InjectionManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static io.munkush.app.CustomerControlApplication.ADMINS;
import static io.munkush.app.enums.AdminState.*;
import static io.munkush.app.enums.BotCommands.START;
import static io.munkush.app.enums.UserState.COMPLETED_SURVEY;
import static io.munkush.app.enums.UserState.NONE;
import static org.glassfish.jersey.internal.inject.Injections.getOrCreate;

@Component
public class BotHandler {

    private final BotService botService;
    private final BotUserService userService;
    private final SurveyService surveyService;
    private final SurveyAnswerService surveyAnswerService;
    private final ReportService reportService;

    public BotHandler(
            @Lazy BotService botService,
            @Autowired BotUserService userService,
            SurveyService surveyService,
            SurveyAnswerService surveyAnswerService, ReportService reportService) {
        this.botService = botService;
        this.userService = userService;
        this.surveyService = surveyService;
        this.surveyAnswerService = surveyAnswerService;
        this.reportService = reportService;
    }

    public void handleMessage(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        Long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText();

        BotUser user = userService.getById(chatId)
                .orElse(BotUser.builder()
                        .chatId(chatId)
                        .state(NONE)
                        .adminState(AdminState.NONE)
                        .build());

        // 🔐 если админ в процессе CRUD — обрабатываем отдельно
        if(text.equals(START.getCommand())){
            user.setState(NONE);
            user.setAdminState(AdminState.NONE);
            surveyService.clearTemp(chatId);
            userService.save(user);
        }

        if (ADMINS.contains(chatId) && user.getAdminState() != AdminState.NONE) {
            handleAdminMessage(user, text);
            return;
        }

        else if(text.equals("/admin Qwerty123")){
            ADMINS.add(chatId);
            botService.sendMessage(Utils.buildMessage(chatId, "Siz endi adminsiz!"));
            botService.sendMessage(Utils.buildAdminMenuMessage(chatId, "Amalni tanglang:"));
            return;
        }

        switch (user.getState()) {
            case NONE -> handleCommandOrText(user, text);
            case TAKING_SURVEY -> processSurvey(user, text);
        }

        userService.save(user);
    }

    private void handleCommandOrText(BotUser user, String text) {
        BotCommands command = Arrays.stream(BotCommands.values())
                .filter(c -> c.getCommand().equalsIgnoreCase(text))
                .findFirst()
                .orElse(null);

        if (command != null) {
            switch (command) {
                case START -> {
                    botService.sendMessage(Utils.buildGreetingMessage(user.getChatId()));
                    user.setState(UserState.CHOOSING_LANGUAGE);
                }
                case MENU -> botService.sendMessage(Utils.buildMenuMessage(user.getChatId(), "Выберите действие:"));
                case LANGUAGE -> botService.sendMessage(Utils.buildMessage(user.getChatId(), "Выберите язык:"));
                case ADMIN -> botService.sendMessage(Utils.buildMessage(user.getChatId(), "Админский раздел."));
                case ABOUT -> botService.sendMessage(Utils.buildMessage(user.getChatId(), "Помощь и информация о боте."));
            }
        } else {
            botService.sendMessage(Utils.buildMessage(user.getChatId(), "Вы написали: " + text));
        }
    }

    private void processSurvey(BotUser user, String text) {
        if (user.getCurrentSurvey() == null) {
            Survey first = surveyService.findFirstByOrderByIdAsc();
            if (first == null) {
                botService.sendMessage(Utils.buildMessage(user.getChatId(), "Savollar yo‘q"));
                user.setState(COMPLETED_SURVEY);
                return;
            }

            user.setCurrentSurvey(first);
            botService.sendMessage(Utils.buildSurveyMessage(
                    user.getChatId(), first, user.getLanguage()));
            return;
        }

        Survey current = user.getCurrentSurvey();

        SurveyAnswer answer = new SurveyAnswer();
        answer.setUser(user);
        answer.setSurvey(current);
        answer.setAnswer(text);

        surveyAnswerService.save(answer);

        Survey next = surveyService
                .findFirstByIdGreaterThanOrderByIdAsc(current.getId());

        if (next == null) {
            user.setCurrentSurvey(null);
            user.setState(COMPLETED_SURVEY);

            botService.sendMessage(Utils.buildSuccessfulMessage(
                    user.getChatId(), user.getLanguage()));
        } else {
            user.setCurrentSurvey(next);
            botService.sendMessage(Utils.buildSurveyMessage(
                    user.getChatId(), next, user.getLanguage()));
        }
    }

    public void handleCallbackQuery(Update update) {
        if (!update.hasCallbackQuery()) return;

        String callbackData = update.getCallbackQuery().getData();
        Long chatId = update.getCallbackQuery().getMessage().getChatId();

        if (callbackData.startsWith("LANG_")) {
            String lang = callbackData.substring("LANG_".length());
            saveUserLanguage(chatId, lang);
            botService.sendMessage(Utils.buildChooseRegionMessage(chatId, lang));
        } else if (callbackData.startsWith("REG_")) {
            String regionCode = callbackData.substring("REG_".length());
            saveUserRegion(chatId, regionCode);
            BotUser user = userService.getById(chatId).orElse(null);
            if(user == null) return;

            Survey survey = userService.initSurveysAndGet(user);
            if(survey == null) {
                botService.sendMessage(Utils.buildMessage(chatId, "Savollar hali mavjud emas"));
            } else {
                botService.sendMessage(Utils.buildSurveyMessage(chatId, survey, user.getLanguage()));
                saveUserSurvey(chatId);
            }
        } else if(callbackData.startsWith("SURVEY_")) {
            // Тут можно добавить будущую логику запуска опроса
        } else if (callbackData.startsWith("ADMIN_")) {

            if (callbackData.equals("ADMIN_SURVEYS")) {
                botService.sendMessage(Utils.buildAdminSurveyMenu(chatId));
            } else if(callbackData.equals("ADMIN_REPORT")){
                byte[] file = reportService.generateExcelReport();
                try {
                    botService.sendDocument(chatId, file, "hisobot.xlsx");
                } catch (TelegramApiException e) {
                    throw new RuntimeException(e);
                }
            }

            else if (callbackData.equals("ADMIN_SURVEY_CREATE")) {
                BotUser user = userService.getById(chatId)
                        .orElse(BotUser.builder()
                                .chatId(chatId)
                                .state(NONE)
                                .adminState(AdminState.NONE)
                                .build());
                user.setAdminState(CREATING_SURVEY_UZ);
                userService.save(user);
                botService.sendMessage(Utils.buildMessage(chatId, "Savolni kiriting (UZ)"));
            }

            else if (callbackData.equals("ADMIN_SURVEY_LIST")) {
                List<Survey> surveys = surveyService.findAllOrdered();
                if (surveys.isEmpty()){
                    SendMessage sendMessage = Utils.buildMessage(chatId, "Savollar hali mavjud emas");
                    botService.sendMessage(sendMessage);
                    return;
                }
                for (Survey s : surveys) {
                    botService.sendMessage(Utils.buildAdminSurveyItem(chatId, s));
                }
            }

            else if (callbackData.startsWith("ADMIN_SURVEY_DELETE_")) {
                surveyService.delete(
                        Long.valueOf(callbackData.replace("ADMIN_SURVEY_DELETE_", ""))
                );

                botService.sendMessage(Utils.buildMessage(chatId, "🗑 Savol o‘chirildi"));
                SendMessage sendMessage = Utils.buildAdminMenuMessage(chatId, "Amalni tanlang:");
                botService.sendMessage(sendMessage);

            }
            else if (callbackData.startsWith("ADMIN_SURVEY_EDIT_")) {
                Long id = Long.parseLong(callbackData.replace("ADMIN_SURVEY_EDIT_", ""));
                BotUser user = userService.getById(chatId)
                        .orElse(BotUser.builder()
                                .chatId(chatId)
                                .state(NONE)
                                .adminState(AdminState.NONE)
                                .build());
                user.setEditingSurveyId(id);
                user.setAdminState(EDITING_SURVEY_UZ);
                userService.save(user);
                botService.sendMessage(Utils.buildMessage(chatId, "Yangi savolni kiriting (UZ)"));
            }
            else if (callbackData.equals("ADMIN_BROADCAST")) {

                BotUser user = userService.getById(chatId)
                        .orElse(BotUser.builder()
                                .chatId(chatId)
                                .state(NONE)
                                .adminState(AdminState.NONE)
                                .build());

                user.setAdminState(SENDING_BROADCAST);
                userService.save(user);

                botService.sendMessage(
                        Utils.buildMessage(chatId, "📝 Yubormoqchi bo'lgan xabarni yozing:")
                );
            }
        } else {
            botService.sendMessage(Utils.buildMessage(chatId, "Noma’lum tugma bosildi"));
        }
    }

    public void handleAdminMessage(BotUser user, String text) {

        Survey survey=new Survey();

        switch (user.getAdminState()) {

            // ========== CREATE ==========
            case CREATING_SURVEY_UZ -> {
                survey.setQuestionUZ(text);
                surveyService.tempSave(user.getChatId(), survey);

                user.setAdminState(CREATING_SURVEY_RU);
                botService.sendMessage(Utils.buildMessage(user.getChatId(), "Savolni kiriting (RU)"));
            }

            case CREATING_SURVEY_RU -> {

                survey = surveyService.getTemp(user.getChatId());
                survey.setQuestionRU(text);

                user.setAdminState(CREATING_SURVEY_POSITION);
                botService.sendMessage(Utils.buildMessage(user.getChatId(), "Pozitsiyani kiriting"));            }


            case CREATING_SURVEY_POSITION -> {
                survey = surveyService.getTemp(user.getChatId());
                survey.setPosition(Integer.parseInt(text));
                surveyService.save(survey);
                surveyService.clearTemp(user.getChatId());

                user.setAdminState(AdminState.NONE);
                botService.sendMessage(Utils.buildMessage(user.getChatId(), "✅ Savol yaratildi"));
                SendMessage sendMessage = Utils.buildAdminMenuMessage(user.getChatId(), "Amalni tanlang:");
                botService.sendMessage(sendMessage);
            }

            // ========== EDIT ==========
            case EDITING_SURVEY_UZ -> {
                survey = surveyService.getById(user.getEditingSurveyId());
                survey.setQuestionUZ(text);

                user.setAdminState(EDITING_SURVEY_RU);
                botService.sendMessage(Utils.buildMessage(user.getChatId(), "Savolni RU tilida yangilang"));
            }

            case EDITING_SURVEY_RU -> {
                survey = surveyService.getById(user.getEditingSurveyId());
                survey.setQuestionRU(text);

                user.setAdminState(EDITING_SURVEY_POSITION);
                botService.sendMessage(Utils.buildMessage(user.getChatId(), "Pozitsiyani yangilang"));
            }

            case EDITING_SURVEY_POSITION -> {
                survey = surveyService.getById(user.getEditingSurveyId());
                survey.setPosition(Integer.parseInt(text));
                surveyService.save(survey);

                user.setEditingSurveyId(null);
                user.setAdminState(AdminState.NONE);
                botService.sendMessage(Utils.buildMessage(user.getChatId(), "✏ Savol yangilandi"));
                SendMessage sendMessage = Utils.buildAdminMenuMessage(user.getChatId(), "Amalni tanlang:");
                botService.sendMessage(sendMessage);
            }
            case SENDING_BROADCAST -> {

                List<BotUser> users = userService.findAll();

                new Thread(() -> {
                    int success = 0;
                    int failed = 0;

                    for (BotUser u : users) {
                        try {
                            botService.sendMessage(
                                    Utils.buildMessage(u.getChatId(), text)
                            );
                            success++;
                            Thread.sleep(50); // rate limit
                        } catch (Exception e) {
                            failed++;
                        }
                    }

                    botService.sendMessage(
                            Utils.buildMessage(user.getChatId(),
                                    "✅ Broadcast tugadi\n\nSuccess: " + success +
                                            "\nFailed: " + failed)
                    );

                }).start();

                user.setAdminState(AdminState.NONE);
            }
        }

        userService.save(user);
    }

    private void saveUserSurvey(Long chatId) {
        BotUser user = userService.getById(chatId)
                .orElse(BotUser.builder()
                        .chatId(chatId)
                        .build());
        user.setState(UserState.TAKING_SURVEY);
        userService.save(user);
    }

    private void saveUserRegion(Long chatId, String regionCode) {
        BotUser user = userService.getById(chatId)
                .orElse(BotUser.builder()
                        .chatId(chatId)
                        .build());
        user.setRegion(regionCode);
        user.setState(UserState.REGISTERED);
        userService.save(user);
    }

    private void saveUserLanguage(Long chatId, String language) {
        BotUser user = userService.getById(chatId)
                .orElse(BotUser.builder()
                        .chatId(chatId)
                        .build());
        user.setLanguage(language);
        user.setState(UserState.CHOOSING_REGION);
        userService.save(user);
    }

}
