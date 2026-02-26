package io.munkush.app.db.repositories;

import io.munkush.app.db.entities.BotUser;
import io.munkush.app.db.entities.Survey;
import io.munkush.app.db.entities.SurveyAnswer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SurveyAnswerRepository extends JpaRepository<SurveyAnswer, Long> {
    void deleteAllBySurveyId(Long survey_id);
    List<SurveyAnswer> findAll();
    SurveyAnswer findBySurvey(Survey survey);
    List<SurveyAnswer> findAllByUserAndAnswerIsNull(BotUser user);
}
