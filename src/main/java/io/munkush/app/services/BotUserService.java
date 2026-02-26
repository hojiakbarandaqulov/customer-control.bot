package io.munkush.app.services;

import io.munkush.app.db.entities.BotUser;
import io.munkush.app.db.entities.Survey;
import io.munkush.app.db.entities.SurveyAnswer;
import io.munkush.app.db.repositories.BotRepository;
import io.munkush.app.db.repositories.SurveyAnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BotUserService {
    private final BotRepository repository;
    private final SurveyService surveyService;
    private final SurveyAnswerRepository surveyAnswerRepository;


    public Optional<BotUser> getById(Long id) {
        return repository.findById(id);
    }

    public void save(BotUser user) {
        repository.save(user);
    }

    @Transactional
    public Survey initSurveysAndGet(BotUser user) {
        List<Survey> surveys = surveyService.getSurveys();
        if (surveys.isEmpty()) return null;

        // 1️⃣ Сохраняем опросы, чтобы Hibernate их видел
        surveys.forEach(surveyService::save);

        // 2️⃣ Создаём ответы для пользователя
        List<SurveyAnswer> answers = surveys.stream()
                .map(survey -> {
                    SurveyAnswer answer = new SurveyAnswer();
                    answer.setSurvey(survey);
                    answer.setUser(user);
                    return answer;
                })
                .toList();

        // 3️⃣ Сохраняем все ответы
        surveyAnswerRepository.saveAll(answers);

        // 4️⃣ Присваиваем ответы пользователю и сохраняем
        user.setAnswers(answers);
        Survey nextSurvey = surveys.stream()
                .min((a, b) -> a.getPosition().compareTo(b.getPosition()))
                .orElse(null);
        user.setCurrentSurvey(nextSurvey);

        repository.save(user);

        return nextSurvey;
    }

    public List<BotUser> findAll() {
        return repository.findAll();
    }
}
