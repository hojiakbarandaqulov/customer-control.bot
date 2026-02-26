package io.munkush.app.services;

import io.munkush.app.db.entities.BotUser;
import io.munkush.app.db.entities.Survey;
import io.munkush.app.db.entities.SurveyAnswer;
import io.munkush.app.db.repositories.SurveyAnswerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SurveyAnswerService {

    private final SurveyAnswerRepository repository;

    public SurveyAnswer getBySurvey(Survey survey) {
        return repository.findBySurvey(survey);
    }
    public SurveyAnswer getNotAnsweredSurveyByUser(BotUser user){
        return repository.findAllByUserAndAnswerIsNull(user).getFirst();
    }

    public void save(SurveyAnswer surveyAnswer){
        repository.save(surveyAnswer);
    }
    public void saveBySurvey(Survey survey, BotUser user){
        SurveyAnswer surveyAnswer = new SurveyAnswer();
        surveyAnswer.setSurvey(survey);
        surveyAnswer.setUser(user);
        repository.save(surveyAnswer);
    }

    public void saveAll(List<SurveyAnswer> answers) {

    }

    public Survey getNextByUser(BotUser user) {
        List<SurveyAnswer> answers = repository.findAllByUserAndAnswerIsNull(user);
        return answers.stream().map(SurveyAnswer::getSurvey)
                .min(Comparator.comparing(Survey::getPosition)).orElse(null);
    }

}
